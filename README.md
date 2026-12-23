# 手机最强设置 ⚡

> 全机型 · 手机 / 平板 · 一键最优设置清单

**手机最强设置** 是一款纯本地、零权限、不联网的安卓工具应用：从 **19 个品牌、786 款手机与平板** 中选择你的机型（或一键自动识别本机系统），即可获得对应系统的完整优化清单——覆盖 **性能流畅、游戏、续航省电、显示屏幕、网络信号、隐私广告、电池健康、相机、音频、平板专属** 等场景。

其中 **小米 11 / 11 青春活力版 / 11 Pro / 11 Ultra、OPPO A5、三星 Galaxy Note 7（原版 / 改装版）** 七款机型默认进入专属的 **防爆炸模式** 清单（控温、限充满、拒绝劣质充电器、鼓包/异常发热应急处理等）。

每条设置都给出 **推荐值 + 设置路径 + 原因 + 设置内搜索词**，能跳转的直接点「打开设置」，不能跳转的一键复制路径与搜索词；进阶条目附带 ADB 命令一键复制；做完勾选，进度自动保存。

<p>
  <img src="docs/icon.svg" width="120" alt="icon" />
</p>

## 功能特性

- 🎯 **一键匹配我的机型**：读取 `Build.BRAND / MANUFACTURER / MODEL`，自动识别品牌与系统（澎湃OS、HarmonyOS、MagicOS、ColorOS、OriginOS、One UI、Flyme、RedMagic OS、MyOS、ZUI、原生 Android、iOS / iPadOS），未精确命中型号时按同品牌系统匹配。
- 📱 **全机型任选**：19 个品牌、786 款机型，手机与平板分开筛选、支持搜索。
- 🛡 **防爆炸模式**：小米 11、小米 11 青春活力版、小米 11 Pro、小米 11 Ultra、OPPO A5、三星 Galaxy Note 7（原版 / 改装版）七款机型切换为专属防爆炸清单（按澎湃OS / ColorOS / Note 7 原版 / Note 7 改装版分别定制，共 45 条安全充电与控温设置）。
- 🗂 **16 套设置库 · 330 条设置项**（12 套系统 + 4 套防爆炸模式）：每条含推荐值、路径、原因、搜索词；支持全文搜索与分类筛选。
- ⚙️ **快捷落地**：按条目跳转到对应的系统设置页（开发者选项 / 显示 / 电池 / WLAN / 隐私 / 应用 / 存储 / 位置等），失败自动回退到设置首页并提示搜索词。
- ✅ **进度持久化**：勾选状态按系统保存，可随时重置。
- 🧰 **进阶可选**：动画缩放三件套等 ADB 命令可一键复制（不需要 ADB 也能用，应用本身不执行任何命令）。
- 🔒 **安全透明**：不申请任何权限、不联网、不收集数据、不需要 ROOT，只提供建议与跳转入口。

## 下载

- 前往 [Releases](../../releases) 下载最新 `PhoneBestSettings-v1.0.4.apk` 安装（由 GitHub Actions 自动构建并上传）。
- 支持 Android 7.0（API 24）及以上。

## 界面结构

- **首页**：一键匹配本机 / 手动选机、当前设备进度、快捷入口、按品牌横向滑动、使用说明。
- **品牌页 → 机型页**：品牌卡片（手机 / 平板数量）→ 机型搜索、手机 / 平板筛选、当前设备标记。
- **设置清单页**：设备信息与进度条、分类筛选、条目卡片（必做 / 推荐 / 进阶 + 推荐值 + 路径 + 原因 + ADB 命令 + 打开设置 / 复制路径 / 复制命令 + 勾选）。
- **设置库**：跨分类全文搜索当前系统的全部设置项。
- **关于页**：功能说明、公开数据来源、声明与开源协议。

## 覆盖品牌

| 品牌 | 系统 | 手机 | 平板 | 设置项 |
| --- | --- | ---: | ---: | ---: |
| 小米 / 红米 | 澎湃OS | 101 | 16 | 31 |
| 华为 | HarmonyOS | 56 | 12 | 28 |
| 荣耀 | MagicOS | 49 | 10 | 27 |
| OPPO | ColorOS | 58 | 8 | 27 |
| 一加 | ColorOS（一加） | 25 | 3 | 27 |
| 真我 realme | realme UI | 24 | 1 | 27 |
| vivo | OriginOS | 66 | 8 | 27 |
| iQOO | OriginOS（iQOO） | 42 | 6 | 27 |
| 三星 Galaxy | One UI | 63 | 22 | 24 |
| 魅族 | Flyme | 21 | 0 | 20 |
| 红魔 REDMAGIC | RedMagic OS | 23 | 4 | 23 |
| 努比亚 | MyOS | 16 | 0 | 19 |
| 联想拯救者 / 小新 | ZUI | 3 | 11 | 20 |
| 摩托罗拉 | MYUI（贴近原生） | 26 | 0 | 18 |
| 谷歌 Pixel | 原生 Android | 19 | 1 | 18 |
| 华硕 ROG | ROG UI（贴近原生） | 17 | 0 | 18 |
| 索尼 Xperia | 原生 Android | 20 | 0 | 18 |
| Nothing | Nothing OS | 9 | 0 | 18 |
| 苹果 iPhone / iPad | iOS / iPadOS | 34 | 12 | 21 |

> 机型库为「常见主流机型」整理而非全量数据库；找不到具体型号时，选同品牌同系统的最新机型即可，设置清单完全通用。
>
> 覆盖品牌表中的「设置项」列为该品牌默认设置库的条目数；防爆炸模式是独立设置库（11~12 项），不占用该列数字。

## 防爆炸模式（机型专属）

| 机型 | 设置库 | 条目数 |
| --- | --- | ---: |
| 小米 11、小米 11 青春活力版、小米 11 Pro、小米 11 Ultra | 防爆炸模式（澎湃OS） | 11 |
| OPPO A5 | 防爆炸模式（ColorOS） | 12 |
| 三星 Galaxy Note 7（原版，原装电池缺陷批次） | 防爆炸模式（Note 7 原版） | 11 |
| 三星 Galaxy Note 7（改装版，已更换 / 改装电池） | 防爆炸模式（Note 7 改装版） | 11 |

选取这些机型后，设置清单自动切换为对应防爆炸设置库；其他同品牌机型不受影响。

## 设置项分类

| 分类 | 典型条目 |
| --- | --- |
| 性能 | 三档动画缩放 0.5×、自启动管理、内存扩展 / RAM Plus / 内存融合（进阶） |
| 游戏 | 游戏空间 / 游戏助手性能模式、肩键、触控采样率、风扇与性能模式（红魔）、游戏主控板 |
| 续航 | 应用省电策略、后台耗电管理、通知精简、WLAN / 蓝牙扫描、系统更新改为手动 |
| 显示 | 屏幕刷新率最高档、屏幕分辨率、动作流畅度、自动亮度与休眠、息屏显示 |
| 网络 | 5G 按需关闭、WLAN 助理 / 自适应连接、双 WLAN 加速 |
| 隐私 | 关闭系统广告与个性化广告、权限收紧、限制广告跟踪 / 删除广告 ID、剪贴板与位置 |
| 电池健康 | 智能充电 / 优化夜间充电、充电上限 80%、充电分离（旁路供电）；防爆炸模式全部条目也归在此分类 |
| 相机 | HEVC / 高效格式、视频帧率、关闭水印与动态照片 |
| 音频 | 空间音频 / 杜比全景声 / Histen / Hi-Fi 耳机场景 |
| 平板 | 分屏与小窗、平行视界、多屏协同、手写笔、键盘触控板、电脑模式、台前调度（iPad） |

## 构建

项目不依赖 Gradle 与 AndroidX，使用 Android SDK 命令行工具直接构建（`aapt2 + javac + d8 + zipalign + apksigner`），产物可复现。

```bash
# 环境要求：JDK 11+、Android SDK（platforms;android-34、build-tools;34.0.0）、python3、Pillow、numpy
export ANDROID_HOME=$HOME/android-sdk
bash scripts/build.sh
# 产物：dist/PhoneBestSettings-v1.0.4.apk
```

- `tools/gen_data.py`：由 `tools/items_data.py`（汇总 `items_part1.py` + `items_part2.py` + `items_explosion.py` + `items_note7.py`）、`tools/models_data.py` 与 `tools/models_patch.py`（追加防爆炸机型映射）生成并校验 `app/src/main/assets/data.json`（校验字段、分类、重复 ID 等）。`data.json` 是构建产物，不入库。
- `tools/gen_icon.py`：生成各密度 PNG 启动图标（构建产物，不入库）。
- 签名：`signing/release.keystore.b64` 是项目自签名密钥（别名 `phonesettings`，口令 `phonebestsettings`）的 Base64 文本，构建时解码为 `signing/release.keystore`；仅用于保证各版本签名一致、可覆盖升级，欢迎自行替换为自己的密钥。
- 版本号：`VERSION` 文件（APK versionCode 由版本号自动换算，如 1.0.4 → 10004）。
- CI：`.github/workflows/release.yml` 在 PR / 手动触发时仅构建；推送 `VERSION` 或 `v*` 标签时自动构建并创建 / 更新对应 GitHub Release，上传 APK 资产。

## 项目结构

```
phone-best-settings/
├── VERSION                         # 版本号（修改并推送即触发发布）
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── assets/                     # 构建时生成 data.json
│   ├── java/com/zhishi/phonesettings/
│   │   ├── MainActivity.java       # 首页 / 品牌 / 机型 / 清单 / 设置库 / 关于
│   │   ├── Data.java               # 数据加载、自动识别、进度持久化
│   │   └── Ui.java                 # 纯代码 UI 工具与配色
│   └── res/                        # 主题、字符串、矢量自适应图标（PNG 图标构建时生成）
├── tools/
│   ├── items_part1.py              # 设置库源数据：条目辅助函数 + 澎湃OS / HarmonyOS / MagicOS / ColorOS
│   ├── items_part2.py              # 设置库源数据：OriginOS / One UI / Flyme / RedMagic OS / MyOS / ZUI / 原生 Android / iOS
│   ├── items_data.py               # 设置库汇总入口
│   ├── items_explosion.py          # 防爆炸模式：澎湃OS / ColorOS 专属设置库
│   ├── items_note7.py              # 防爆炸模式：三星 Note 7 原版 / 改装版两套专属设置库
│   ├── models_data.py              # 19 个品牌、783 款基础机型源数据
│   ├── models_patch.py             # 追加 3 款机型并为 7 款机型绑定防爆炸 profile
│   ├── gen_data.py                 # 数据生成 + 校验
│   └── gen_icon.py                 # 图标生成
├── scripts/build.sh                # 一键构建脚本
├── signing/release.keystore.b64    # 自签名密钥（Base64 文本，公开）
├── docs/icon.svg                   # 应用图标
└── .github/workflows/release.yml   # CI 构建与自动 Release
```

## 数据来源（公开资料整理）

- 华为官方支持：[耗电快、待机时间短怎么办](https://consumer.huawei.com/cn/support/content/zh-cn00409892/)、[缓解卡顿的方法](https://consumer.huawei.com/cn/support/content/zh-cn15957267/)、[延长续航与电池保养](https://consumer.huawei.com/cn/support/content/zh-cn00409982/)
- OPPO 官方支持：应用耗电管理（[support.oppo.com](https://support.oppo.com/cn/answer/?aid=2116116)）、延长续航指南；OPPO 服务新机设置教程
- 三星官方支持：[电池保护小贴士](https://www.samsung.com.cn/support/galaxy-battery/battery-protection-tips/)；One UI 动画与扫描开关（Samsung Magazine）
- Apple 官方支持：[低电量模式](https://support.apple.com/zh-cn/101604)、[后台 App 刷新](https://support.apple.com/zh-cn/118408)、[电池耗电与洞察](https://support.apple.com/zh-cn/120745)
- vivo 官方支持：[系统升级后耗电快怎么办](https://www.vivo.com.cn/service/questions/all?categoryId=124&questionId=1027)
- 荣耀服务：[续航能力提升指南](http://service.hihonor.com/ctkbfm/applet/simulator/zh-cn15811305/index.html)；荣耀俱乐部 MagicOS 广告关闭教程
- 魅族开放平台：[屏幕亮度与刷新率](https://open.flyme.cn/docs?id=254)、[电池与耗电](https://open.flyme.cn/docs?id=325)；魅族官方待机耗电排查
- 红魔官方：[Game Space 文档](https://global.redmagic.gg/blogs/game-space/game-space-walkthrough-game-space-center-energy-cube-plugins-and-shoulder-trigger-customization)、[性能模式说明](https://mx.redmagic.gg/blogs/game-space/redmagic-performance-modes-guide/)
- Android 开发者文档：[配置设备上的开发者选项](https://developer.android.com/studio/debug/dev-options?hl=zh-cn)

## 声明

- 本应用仅提供设置建议、路径指引与系统设置页快捷跳转，**不会修改系统分区或系统参数**，不需要 ROOT，不申请任何权限，不联网、不收集、不上传任何个人信息。
- 不同系统版本（如澎湃OS、ColorOS、OriginOS、HarmonyOS、MagicOS、One UI 等）的菜单名称可能略有差异，请以设置内搜索关键词的结果为准。
- 标注「进阶」的条目可能增加耗电或发热（如开发者选项中的图形驱动、后台进程限制、暗黑性能模式、ADB 命令），请确认后再调整，遇到异常请改回默认值。
- 防爆炸模式仅为安全使用建议，不能替代厂商召回、官方检修或电池更换；若电池已鼓包、异常发烫或有异味，请立即停止使用并联系官方售后。

## License

[MIT](LICENSE) © ZHISHIzhidao
