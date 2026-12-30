#!/usr/bin/env python3
"""Builds the stand-alone Epic Fight data pack from the Better Combat weapon list.
Usage: python tools/epicfight/gen_datapack.py <out.zip>
The format and the impact / max_strikes / armor_negation numbers are Epic Fight 21.18.0's own iron weapons."""
import glob, json, os, sys, zipfile

ROOT = os.path.join(os.path.dirname(__file__), "..", "..", "src", "main", "resources")

def both(one, two): return {"one_hand": one, "two_hand": two}
def common(**k): return {"common": k}

KINDS = {
    "sword": ("sword", common(impact=0.9, max_strikes=1)),
    "longsword": ("longsword", common(impact=2.0, max_strikes=2)),
    "greatsword": ("greatsword", common(impact=3.6, max_strikes=4)),
    "tachi": ("tachi", common(impact=2.0, max_strikes=2)),
    "spear": ("spear", both({"armor_negation": 12.0, "impact": 2.3, "max_strikes": 1}, {"armor_negation": 0.0, "impact": 1.6, "max_strikes": 3})),
    "dagger": ("dagger", both({"armor_negation": 10.0, "impact": 0.7, "max_strikes": 0}, {"armor_negation": 10.0, "impact": 0.7, "max_strikes": 1})),
    "axe": ("axe", common(armor_negation=20.0, impact=1.3)),
    "trident": ("trident", common(impact=1.3, max_strikes=3)),
    "bow": ("bow", common()),
    "fist": ("fist", common(impact=0.7)),
}
# Better Combat form -> Epic Fight weapon type (Epic Fight has no hammer, scythe or staff moves: the closest is used)
BY_FORM = {
    "sword": "sword", "cutlass": "sword", "rapier": "sword", "wand": "sword",
    "claymore": "greatsword", "heavy_axe": "greatsword", "double_axe": "greatsword", "hammer": "greatsword",
    "katana": "tachi", "scythe": "longsword", "twin_blade": "longsword",
    "spear": "spear", "glaive": "spear", "staff": "spear",
    "dagger": "dagger", "axe": "axe", "mace": "axe", "trident": "trident", "claw": "fist", "fist": "fist", "bow_two_handed_light": "bow",
}

def build(out):
    lang = json.load(open(os.path.join(ROOT, "assets/anime_multiverse/lang/en_us.json"), encoding="utf-8"))
    counts, skipped = {}, []
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("pack.mcmeta", json.dumps({"pack": {"pack_format": 48, "description": "Epic Fight moves for Multiverse of Anime weapons"}}, indent=2))
        for f in sorted(glob.glob(os.path.join(ROOT, "data/anime_multiverse/weapon_attributes/*.json"))):
            item = os.path.basename(f)[:-5]
            form = json.load(open(f, encoding="utf-8")).get("parent", "").split(":")[-1]
            if "item.anime_multiverse." + item not in lang or form not in BY_FORM:
                skipped.append(item + " (" + (form or "?") + ")")
                continue
            kind, attrs = KINDS[BY_FORM[form]]
            z.writestr("data/anime_multiverse/capabilities/weapons/" + item + ".json", json.dumps({"attributes": attrs, "type": "epicfight:" + kind}, indent=2))
            counts[kind] = counts.get(kind, 0) + 1
    print(sum(counts.values()), "weapons", counts, "skipped:", skipped)
    return counts

if __name__ == "__main__":
    build(sys.argv[1])
