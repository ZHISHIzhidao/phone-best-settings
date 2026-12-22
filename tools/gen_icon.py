# -*- coding: utf-8 -*-
"""生成传统 PNG 启动图标（Android 8.0 以下及部分启动器使用）。"""
import os

try:
    import numpy as np
    from PIL import Image, ImageDraw
except ImportError as e:  # pragma: no cover
    raise SystemExit("需要 Pillow 与 numpy: %s" % e)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
S = 512


def lerp(c1, c2, t):
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))


def make_icon():
    # 渐变底色：左上青 -> 右下紫
    c1, c2 = (0x22, 0xD3, 0xEE), (0x7C, 0x3A, 0xED)
    yy, xx = np.mgrid[0:S, 0:S].astype(np.float32)
    t = np.clip((xx + yy) / (2 * (S - 1)), 0, 1)
    arr = np.zeros((S, S, 3), dtype=np.uint8)
    for i in range(3):
        arr[:, :, i] = (c1[i] + (c2[i] - c1[i]) * t).astype(np.uint8)
    base = Image.fromarray(arr, "RGB").convert("RGBA")

    # 暗色外框 + 圆角裁剪（保持全幅渐变 + 内层深色描边感）
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * 0.225), fill=255)
    icon = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    icon.paste(base, (0, 0), mask)

    d = ImageDraw.Draw(icon)
    # 内侧深色圆角底板，增强层次
    inset = int(S * 0.075)
    d.rounded_rectangle([inset, inset, S - inset, S - inset], radius=int(S * 0.17),
                        outline=(7, 19, 31, 90), width=int(S * 0.012))

    # 闪电（与 vector 同一形状，按 108 视口映射到 512，中心裁剪放大 1.06 倍保证安全区）
    scale = S / 108.0

    def pt(x, y):
        return ((x - 54) * scale * 1.05 + S / 2, (y - 54) * scale * 1.05 + S / 2)

    bolt = [pt(61, 26), pt(40, 58), pt(53, 58), pt(46, 84), pt(70, 48), pt(56, 48)]
    # 轻微投影
    sh = [(x + S * 0.012, y + S * 0.016) for x, y in bolt]
    d.polygon(sh, fill=(7, 19, 31, 70))
    d.polygon(bolt, fill=(7, 19, 31, 255))

    # 火花
    for (cx, cy, r) in ((34, 32, 2.8), (75, 72, 2.2)):
        x, y = pt(cx, cy)
        rr = r * scale * 1.05
        d.ellipse([x - rr, y - rr, x + rr, y + rr], fill=(255, 255, 255, 220))

    return icon


def main():
    icon = make_icon()
    master = os.path.join(ROOT, "docs", "icon-master.png")
    os.makedirs(os.path.dirname(master), exist_ok=True)
    icon.save(master)
    for name, px in SIZES.items():
        out_dir = os.path.join(RES, "mipmap-" + name)
        os.makedirs(out_dir, exist_ok=True)
        icon.resize((px, px), Image.LANCZOS).save(os.path.join(out_dir, "ic_launcher.png"))
    # 应用商店 / README 用 512 图标
    icon.save(os.path.join(ROOT, "docs", "icon.png"))
    print("icons generated")


if __name__ == "__main__":
    main()
