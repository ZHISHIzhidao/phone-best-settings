# -*- coding: utf-8 -*-
"""在基础机型库(models_data.py)之上追加：机型专属防爆炸设置库映射 + 新增机型。

单独拆出此文件，避免为了几个特殊机型整体改写庞大的 models_data.py。
"""

# 品牌 id -> {机型名: 专属 profile id}
EXPLOSION_OVERRIDES = {
    "xiaomi": {
        "小米 11 Ultra": "explosion_hyperos",
        "小米 11 Pro": "explosion_hyperos",
        "小米 11": "explosion_hyperos",
        "小米 11 青春活力版": "explosion_hyperos",
    },
    "oppo": {
        "OPPO A5": "explosion_coloros",
    },
}

# 品牌 id -> 需要追加的机型 [[名称, 类型 p/t, 专属 profile id?]]
EXTRA_MODELS = {
    "samsung": [
        ["三星 Galaxy Note 7（原版）", "p", "explosion_oneui_original"],
        ["三星 Galaxy Note 7（改装版）", "p", "explosion_oneui_modified"],
    ],
}


def apply(brands):
    by_id = {b["id"]: b for b in brands}
    for bid, mapping in EXPLOSION_OVERRIDES.items():
        b = by_id[bid]
        hit = set()
        for model in b["models"]:
            if model[0] in mapping:
                model[:] = [model[0], model[1], mapping[model[0]]]
                hit.add(model[0])
        for name in mapping:
            if name not in hit:
                b["models"].append([name, "p", mapping[name]])
    for bid, extra in EXTRA_MODELS.items():
        b = by_id[bid]
        existing = {m[0] for m in b["models"]}
        for entry in extra:
            if entry[0] not in existing:
                b["models"].append(list(entry))
