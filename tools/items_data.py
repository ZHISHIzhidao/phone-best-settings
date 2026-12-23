# -*- coding: utf-8 -*-
"""手机最强设置 —— 设置项数据汇总入口。
part1 定义条目辅助函数与前 4 套系统（澎湃OS、HarmonyOS、MagicOS、ColorOS）；
part2 追加其余 8 套系统（OriginOS、One UI、Flyme、RedMagic OS、MyOS、ZUI、原生 Android、iOS / iPadOS）；
items_explosion 追加防爆炸模式专用设置库；items_note7 追加 Note 7 原版 / 改装版两套库。
"""
from items_part1 import PROFILES  # noqa: F401
import items_part2  # noqa: F401,E402  导入即向 PROFILES 追加剩余系统
import items_explosion  # noqa: F401,E402  追加防爆炸模式专用设置库
import items_note7  # noqa: F401,E402  追加 Note 7 原版 / 改装版专属设置库
