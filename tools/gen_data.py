# -*- coding: utf-8 -*-
"""生成 app/src/main/assets/data.json，并做完整性校验。"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from items_data import PROFILES  # noqa: E402
from models_data import BRANDS  # noqa: E402
import models_patch  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "data.json")

CATS = ["性能", "游戏", "续航", "显示", "网络", "隐私", "电池健康", "相机", "音频", "平板"]
LEVELS = (1, 2, 3)
SCOPES = ("all", "phone", "tablet")
ACTIONS = {"settings", "dev", "display", "battery", "wifi", "network", "privacy",
           "security", "location", "apps", "storage", "sound", ""}


def validate(profiles, brands):
    errors = []
    total_items = 0
    for pid, prof in profiles.items():
        if not prof.get("name") or not prof.get("items"):
            errors.append(f"profile {pid}: missing name/items")
        seen = set()
        for it in prof["items"]:
            total_items += 1
            for k in ("id", "cat", "level", "title", "value", "path", "reason", "search", "action", "scope"):
                if k not in it or it[k] in (None, "") and k not in ("adb", "action"):
                    errors.append(f"{pid}/{it.get('id')}: missing {k}")
            if it["id"] in seen:
                errors.append(f"{pid}: duplicate item id {it['id']}")
            seen.add(it["id"])
            if it["cat"] not in CATS:
                errors.append(f"{pid}/{it['id']}: bad cat {it['cat']}")
            if it["level"] not in LEVELS:
                errors.append(f"{pid}/{it['id']}: bad level {it['level']}")
            if it["scope"] not in SCOPES:
                errors.append(f"{pid}/{it['id']}: bad scope {it['scope']}")
            if it["action"] not in ACTIONS:
                errors.append(f"{pid}/{it['id']}: bad action {it['action']}")

    brand_ids = set()
    total_models = 0
    for b in brands:
        if b["id"] in brand_ids:
            errors.append(f"duplicate brand {b['id']}")
        brand_ids.add(b["id"])
        if b["profile"] not in profiles:
            errors.append(f"brand {b['id']}: unknown profile {b['profile']}")
        if not b["models"]:
            errors.append(f"brand {b['id']}: no models")
        names = set()
        for m in b["models"]:
            total_models += 1
            if len(m) not in (2, 3) or m[1] not in ("p", "t") or not m[0].strip():
                errors.append(f"brand {b['id']}: bad model {m}")
            elif len(m) == 3 and m[2] not in profiles:
                errors.append(f"brand {b['id']}/{m[0]}: unknown model profile {m[2]}")
            if m[0] in names:
                errors.append(f"brand {b['id']}: duplicate model {m[0]}")
            names.add(m[0])
    return errors, total_items, total_models


def main():
    models_patch.apply(BRANDS)
    errors, total_items, total_models = validate(PROFILES, BRANDS)
    if errors:
        print("VALIDATION ERRORS:")
        for e in errors:
            print(" -", e)
        sys.exit(1)

    payload = {
        "app": "手机最强设置",
        "version": 1,
        "profiles": PROFILES,
        "brands": BRANDS,
    }

    # 用户偏好：谈小米时不出现 MIUI 字样
    raw = json.dumps(payload, ensure_ascii=False, separators=(",", ":"))
    if "MIUI" in raw or "msa" in raw:
        print("ERROR: forbidden wording detected (MIUI/msa)")
        sys.exit(1)

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        f.write(raw)

    print(f"OK  brands={len(BRANDS)}  models={total_models}  profiles={len(PROFILES)}  items={total_items}")
    for b in BRANDS:
        p = sum(1 for m in b["models"] if m[1] == "p")
        t = sum(1 for m in b["models"] if m[1] == "t")
        print(f"  {b['name']:<16} {b['os']:<18} phone={p:<3} tablet={t:<3} items={len(PROFILES[b['profile']]['items'])}")
    print(f"data.json size = {os.path.getsize(OUT) / 1024:.1f} KB")


if __name__ == "__main__":
    main()
