"""5.33.0: writes the data and art of the realm gates (run from the repo root):  python3 tools/realm/gen_realm_assets.py

Dimension types and dimensions of the Witches' Forest and the Hidden Sea Temple, the two Gate Sigil recipes, item models, 16x16 textures (drawn with Pillow) and the Witch Queen's boss profile.
Everything is plain JSON/PNG, so a server owner can change it with a datapack. Idempotent.
"""
import json
import math
import os
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
RES = os.path.join(ROOT, "src", "main", "resources")
DATA = os.path.join(RES, "data", "anime_multiverse")
ASSETS = os.path.join(RES, "assets", "anime_multiverse")


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def dim_type(fixed_time=None, ambient=0.1):
    t = {
        "ultrawarm": False, "natural": True, "coordinate_scale": 1.0, "has_skylight": True, "has_ceiling": False, "ambient_light": ambient,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7}, "monster_spawn_block_light_limit": 0,
        "piglin_safe": False, "bed_works": False, "respawn_anchor_works": False, "has_raids": False,
        "logical_height": 384, "min_y": -64, "height": 384, "infiniburn": "#minecraft:infiniburn_overworld", "effects": "minecraft:overworld",
    }
    if fixed_time is not None:
        t["fixed_time"] = fixed_time
    return t


def dimension(name, biome):
    return {"type": "anime_multiverse:" + name, "generator": {"type": "minecraft:noise", "settings": "minecraft:overworld",
            "biome_source": {"type": "minecraft:fixed", "biome": biome}}}


write(os.path.join(DATA, "dimension_type", "witches_forest.json"), dim_type(fixed_time=13000, ambient=0.15))
write(os.path.join(DATA, "dimension_type", "sea_temple.json"), dim_type())
write(os.path.join(DATA, "dimension", "witches_forest.json"), dimension("witches_forest", "minecraft:dark_forest"))
write(os.path.join(DATA, "dimension", "sea_temple.json"), dimension("sea_temple", "minecraft:deep_lukewarm_ocean"))


def recipe(result, ingredients):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [{"item": i} for i in ingredients], "result": {"id": "anime_multiverse:" + result, "count": 1}}


write(os.path.join(DATA, "recipe", "witch_gate_sigil.json"), recipe("witch_gate_sigil", ["minecraft:ender_pearl", "minecraft:moss_block", "minecraft:fermented_spider_eye", "minecraft:amethyst_shard"]))
write(os.path.join(DATA, "recipe", "tide_gate_sigil.json"), recipe("tide_gate_sigil", ["minecraft:ender_pearl", "minecraft:prismarine_crystals", "minecraft:nautilus_shell", "minecraft:amethyst_shard"]))

for n in ("witch_gate_sigil", "tide_gate_sigil"):
    write(os.path.join(ASSETS, "models", "item", n + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "anime_multiverse:item/" + n}})


def sigil(path, ring, glow, core, wave):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - cx, y - cy)
            if 6.2 <= r <= 7.6:
                d.point((x, y), ring)
            elif 5.0 <= r < 6.2:
                d.point((x, y), glow)
            elif r < 5.0:
                shade = int(40 * (r / 5.0))
                d.point((x, y), (core[0] + shade, core[1] + shade, core[2] + shade, 255))
    if wave:
        for x in range(3, 13):
            y = 8 + int(round(1.6 * math.sin(x * 0.9)))
            d.point((x, y), (200, 255, 245, 255))
            d.point((x, y + 3), (120, 230, 220, 255))
    else:
        for i in range(0, 14):
            a = i * 0.55
            rr = 0.3 * i
            d.point((int(cx + rr * math.cos(a)), int(cy + rr * math.sin(a))), (200, 255, 150, 255))
        d.point((7, 7), (255, 255, 220, 255))
        d.point((8, 8), (255, 255, 220, 255))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path)


sigil(os.path.join(ASSETS, "textures", "item", "witch_gate_sigil.png"), (36, 14, 52, 255), (96, 50, 140, 255), (22, 60, 34), False)
sigil(os.path.join(ASSETS, "textures", "item", "tide_gate_sigil.png"), (10, 40, 70, 255), (30, 120, 150, 255), (14, 70, 90), True)

queen = {
    "side": "evil", "tier": 3, "variant": 1, "name": "The Witch Queen",
    "anime": ["Black Clover: the Queen of the Witches' Forest"],
    "dnd": ["Night Hag", "Archfey", "Sea Hag"],
    "forms": ["The Witch Queen", "The Forest Awake", "The Queen Unmasked"],
    "resistances": 3, "legendary_points": 3,
    "legendary_actions": [{"id": "mind_blast", "cost": 1}, {"id": "vampiric_bite", "cost": 1}, {"id": "dragon_breath", "cost": 2}],
    "lair_actions": ["necrotic_mist", "tremor"],
    "anti_magic_aura": False, "frightful_aura": True, "absorb_magic": False, "mythic": True, "execution": False,
    "breath": "poison", "reflective": False, "look": "witch_queen",
    "mega": {
        "damage": 1.3, "scale": 1.1,
        "intro": "The cauldrons stop boiling. Something old looks up from the throne and smiles with too many teeth.",
        "death": "The forest lets out a breath it has held for a hundred years.",
        "adds": "", "add_count": 0,
    },
}
write(os.path.join(DATA, "mega", "pockets", "bosses", "witch_queen.json"), queen)

lang = {
    "item.anime_multiverse.witch_gate_sigil": "Witch Gate Sigil",
    "item.anime_multiverse.tide_gate_sigil": "Tide Gate Sigil",
    "item.anime_multiverse.witch_gate_sigil.tip": "Ring eight dark oak logs round a block, then touch the middle one. A gate to the Witches' Forest opens for ten minutes.",
    "item.anime_multiverse.tide_gate_sigil.tip": "Ring eight prismarine bricks round a block, then touch the middle one. A gate to the Hidden Sea Temple opens for ten minutes.",
    "message.anime_multiverse.realm.tear.witches_forest": "The air thins nearby and smells of herbs and smoke. A tear has opened toward the Witches' Forest.",
    "message.anime_multiverse.realm.tear.sea_temple": "The sea goes quiet nearby. A tear has opened toward something sunken.",
}
write(os.path.join(ROOT, "tools", "lang", "realms.json"), lang)
print("realm assets written")
