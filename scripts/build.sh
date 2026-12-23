#!/usr/bin/env bash
# 手机最强设置 —— 无 Gradle 依赖的命令行构建脚本（aapt2 + javac + d8 + zipalign + apksigner）
# 依赖：Android SDK（platform android-34、build-tools 34.0.0）、JDK 11+、python3、zip
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP="$ROOT/app/src/main"
BUILD="$ROOT/build"
DIST="$ROOT/dist"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}"
BT_VERSION="${BUILD_TOOLS_VERSION:-34.0.0}"
BT="$SDK/build-tools/$BT_VERSION"
PLATFORM_JAR="${PLATFORM_JAR:-$SDK/platforms/android-34/android.jar}"

VERSION_NAME="${VERSION_NAME:-$(cat "$ROOT/VERSION" 2>/dev/null || echo 1.0.0)}"
VERSION_NAME="$(echo "$VERSION_NAME" | tr -d '[:space:]')"
VERSION_CODE="${VERSION_CODE:-$(echo "$VERSION_NAME" | awk -F. '{printf "%d%02d%02d", $1, $2, $3}')}"
[ -n "$VERSION_CODE" ] && [ "$VERSION_CODE" != "000" ] || VERSION_CODE=1
APK_NAME="PhoneBestSettings-v${VERSION_NAME}.apk"

KS_DIR="$ROOT/signing"
KS_FILE="$KS_DIR/release.keystore"
KS_ALIAS="${KS_ALIAS:-phonesettings}"
KS_PASS="${KS_PASS:-phonebestsettings}"

if [ -z "${JAVAC:-}" ]; then
  if command -v javac >/dev/null 2>&1; then JAVAC="javac"
  elif [ -x "$HOME/jdk17/bin/javac" ]; then JAVAC="$HOME/jdk17/bin/javac"
  else echo "未找到 javac，请安装 JDK 11+ 或设置 JAVA_HOME" >&2; exit 1; fi
fi
if [ -z "${KEYTOOL:-}" ]; then
  if command -v keytool >/dev/null 2>&1; then KEYTOOL="keytool"
  elif [ -x "$HOME/jdk17/bin/keytool" ]; then KEYTOOL="$HOME/jdk17/bin/keytool"
  else echo "未找到 keytool" >&2; exit 1; fi
fi

for f in "$BT/aapt2" "$BT/d8" "$BT/zipalign" "$BT/apksigner" "$PLATFORM_JAR"; do
  if [ ! -e "$f" ]; then
    echo "缺少构建依赖: $f" >&2
    echo "请安装 Android SDK platform android-34 与 build-tools $BT_VERSION，或设置 ANDROID_HOME / PLATFORM_JAR。" >&2
    exit 1
  fi
done

echo "==> [1/8] 生成数据（机型库 + 设置库）"
mkdir -p "$APP/assets"
python3 "$ROOT/tools/gen_data.py"

echo "==> [2/8] 准备资源与图标"
python3 "$ROOT/tools/gen_icon.py" >/dev/null
rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$DIST"

echo "==> [3/8] aapt2 compile"
"$BT/aapt2" compile --dir "$APP/res" -o "$BUILD/res.zip"

echo "==> [4/8] aapt2 link"
"$BT/aapt2" link \
  -o "$BUILD/base.apk" \
  -I "$PLATFORM_JAR" \
  --manifest "$APP/AndroidManifest.xml" \
  -R "$BUILD/res.zip" \
  --java "$BUILD/gen" \
  -A "$APP/assets" \
  --auto-add-overlay \
  --min-sdk-version 24 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME"

echo "==> [5/8] javac"
find "$APP/java" "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
"$JAVAC" -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
  -bootclasspath "$PLATFORM_JAR" -classpath "$PLATFORM_JAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

echo "==> [6/8] d8"
find "$BUILD/classes" -name '*.class' > "$BUILD/classlist.txt"
"$BT/d8" --release --min-api 24 --lib "$PLATFORM_JAR" --output "$BUILD/dex" @"$BUILD/classlist.txt"

cp "$BUILD/base.apk" "$BUILD/unaligned.apk"
(cd "$BUILD/dex" && zip -q -j "$BUILD/unaligned.apk" classes.dex)

echo "==> [7/8] zipalign + 签名"
"$BT/zipalign" -f -p 4 "$BUILD/unaligned.apk" "$BUILD/aligned.apk"

if [ ! -f "$KS_FILE" ] && [ -f "$KS_DIR/release.keystore.b64" ]; then
  echo "    从 signing/release.keystore.b64 解码签名密钥"
  mkdir -p "$KS_DIR"
  base64 --decode "$KS_DIR/release.keystore.b64" > "$KS_FILE" 2>/dev/null \
    || base64 -D "$KS_DIR/release.keystore.b64" > "$KS_FILE"
fi
if [ ! -f "$KS_FILE" ]; then
  echo "    未找到签名密钥，正在生成自签名密钥: $KS_FILE"
  mkdir -p "$KS_DIR"
  "$KEYTOOL" -genkeypair -keystore "$KS_FILE" -alias "$KS_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10950 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=Phone Best Settings, OU=OpenSource, O=ZHISHIzhidao, C=CN" >/dev/null 2>&1
fi

"$BT/apksigner" sign --ks "$KS_FILE" --ks-key-alias "$KS_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out "$DIST/$APK_NAME" "$BUILD/aligned.apk"

echo "==> [8/8] 校验"
# 先写入文件再 head，避免 set -o pipefail 下上游收到 SIGPIPE 导致脚本以 141 退出
"$BT/apksigner" verify --verbose --print-certs "$DIST/$APK_NAME" > "$BUILD/verify.txt"
head -n 12 "$BUILD/verify.txt"
"$BT/aapt2" dump badging "$DIST/$APK_NAME" > "$BUILD/badging.txt"
head -n 8 "$BUILD/badging.txt"
echo "APK: $DIST/$APK_NAME ($(du -h "$DIST/$APK_NAME" | cut -f1))"