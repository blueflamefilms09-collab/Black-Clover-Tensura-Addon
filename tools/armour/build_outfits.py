"""Puts the 30 avatar creator outfits into the mod as armour (classarmour): worn model and picture, icons, item models, recipes, tags, advancements, texts.
Run from the repo root: python3 -B tools/armour/build_outfits.py   (prints the Java lines for ClassArmourRules.SETS and ArmorEngravings, which are pasted by hand)"""
import json, os, re, sys, tempfile
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__))]
from outfit_armour import A, BOOT, LOOKS, NAMES, OWN, R, make
sys.path.insert(0, os.path.join(R, "tools/npc_skin_kit"))
from make_gacha_armour_item_icons import icon, PIECES
from skin_kit import ramp
from to_game import convert
from PIL import Image
DATA = os.path.join(R, "src/main/resources/data")
# outfit: weight, bonus, what the middle of the recipe is, names of the four pieces, what it is, what is said, engravings (None: those of the class armour with the same bonus)
SETS = {
    "Kimono": ("L", "KIMONO", "red_wool", "Headband|Robe|Hakama|Sandals", "A red silk kimono with a wide gold sash.", "I waited. That was the hard part.", (("vigor", 2), ("swift", 1))),
    "Knight": ("H", "KNIGHT", "lapis_block", "Circlet|Breastplate|Greaves|Sabatons", "Silver plate over a blue tabard, gold at every edge.", "Look me in the eye when you swing.", (("sturdy", 2), ("severance_protection", 1), ("vitality", 1))),
    "Noble coat": ("L", "NOBLE", "gold_ingot", "Circlet|Coat|Breeches|Boots", "Dark blue, gold braid, and not one crease.", "A lesson is only wasted on the dull.", (("magic_capacity", 1), ("vitality", 1), ("swift", 1))),
    "Mage robe": ("L", "MAGE_ROBE", "amethyst_shard", "Circlet|Robe|Skirts|Boots", "Violet cloth stitched so that no magicule leaks out.", "Waste nothing. Not even the spark.", (("magic_capacity", 2), ("magic_protection", 1))),
    "Rogue": ("L", "ROGUE", "flint", "Headband|Vest|Trousers|Boots", "Dark leather, a red scarf and a great many pockets.", "One good hit. Then I am gone.", (("vigor", 2), ("swift", 1))),
    "Fighter": ("M", "FIGHTER", "leather", "Headband|Gi|Trousers|Shoes", "A worn gi with the sleeves torn off long ago.", "One. Two. Good night.", (("vigor", 2), ("vitality", 1))),
    "Paladin": ("H", "PALADIN", "golden_apple", "Winged Circlet|Plate|Greaves|Sabatons", "White plate, a golden sun and a cape down to the heels.", "The light holds. So do I.", None),
    "Assassin": ("L", "ASSASSIN", "black_wool", "Hood|Garb|Trousers|Boots", "A deep hood, a red mask and two crossed knives.", "Do not turn round.", None),
    "Berserker": ("M", "BERSERKER", "bone", "Wolf Pelt|Hides|Kilt|Boots", "The wolf did not need it any more.", "Is that all? Is THAT all?", None),
    "Wizard": ("L", "MAGE", "lapis_lazuli", "Hat|Robe|Skirts|Boots", "A tall blue hat and a book on the belt.", "I read about this. Chapter nine. Duck.", None),
    "Samurai": ("H", "SAMURAI", "redstone", "Kabuto|Do|Haidate|War Sandals", "Red lacquer, black cord and a golden crest.", "Draw. Cut. Sheathe. You missed two of them.", None),
    "Druid": ("L", "DRUID", "moss_block", "Antlers|Mantle|Kilt|Boots", "A mantle of leaves that turns with the seasons.", "Shoes off, if you please. It can feel you.", None),
    "Archer": ("L", "ARCHER", "arrow", "Hat|Tunic|Skirt|Boots", "Forest green, a red feather and a full quiver.", "The wind told me where you would be.", None),
    "Ranger": ("L", "RANGER", "oak_leaves", "Hat|Cloak|Trousers|Boots", "A ragged cloak and a lantern for the long way home.", "There is no wrong path. There are slow ones.", None),
    "Warrior": ("H", "WARRIOR", "shield", "Horned Helmet|Mail|War Kilt|Boots", "Chain, fur, horns and a round shield on the back.", "Stand here. Do not move. Good.", None),
    "Sorcerer": ("L", "SORCERER", "amethyst_block", "Circlet|Robe|Skirts|Boots", "One bare arm, for the marks that glow.", "I never learned it. It learned me.", None),
    "Ninja": ("L", "NINJA", "string", "Mask|Garb|Trousers|Tabi", "Midnight blue with a long red scarf.", "You saw the scarf. That was the idea.", None),
    "Thief": ("L", "THIEF", "chest", "Bandana|Coat|Skirts|Boots", "An eyepatch, an orange bandana and other people's coins.", "It fell into my pocket. Twice.", None),
    "Rune sorcerer": ("L", "RUNE", "chiseled_stone_bricks", "Circlet|Robe|Skirts|Boots", "Stones with old letters turn slowly round it.", "The stone remembers every spell it broke.", (("magic_protection", 2), ("elemental_resistance", 1))),
    "Swarm sorcerer": ("L", "SWARM", "honeycomb", "Circlet|Vest|Skirt|Boots", "It hums. Do not lean on it.", "Go on, touch it. They like that.", (("elemental_resistance", 1), ("vitality", 1), ("swift", 1))),
    "Ember sorcerer": ("L", "EMBER", "magma_block", "Circlet|Collar|Skirts|Boots", "Hems that never stop glowing.", "Cold? I have not been cold in years.", (("elemental_resistance", 2), ("magic_capacity", 1))),
    "Storm sorcerer": ("L", "STORM", "lightning_rod", "Circlet|Robe|Skirts|Boots", "Small clouds follow it about.", "Count the seconds. You will not reach two.", (("elemental_resistance", 1), ("swift", 1), ("magic_capacity", 1))),
    "Star sorcerer": ("L", "STAR", "glow_ink_sac", "Circlet|Robe|Skirts|Boots", "A moon, two stars and a comet, on short leads.", "Wait until it is dark. Then ask me again.", (("magic_capacity", 2), ("spiritual_protection", 1))),
    "Hex sorcerer": ("L", "HEX", "fermented_spider_eye", "Circlet|Robe|Skirts|Boots", "Little skulls, and all of them talk.", "You feel weaker because you are.", (("magic_protection", 1), ("spiritual_protection", 2))),
    "Cleric": ("M", "CLERIC", "candle", "Mitre|Vestments|Skirts|Shoes", "White and gold, with a halo that came off nobody.", "Hold still. This part only tingles.", None),
    "Monk": ("M", "MONK", "bamboo_block", "Straw Hat|Robe|Skirt|Sandals", "A straw hat, orange cloth and a string of beads.", "The mountain did not hit back. You may.", None),
    "Bard": ("L", "BARD", "note_block", "Feathered Hat|Doublet|Skirt|Boots", "A lute on the back and a feather a whole goose long.", "You know this one. Sing up.", None),
    "Necromancer": ("L", "NECROMANCER", "bone_block", "Bone Crown|Robe|Skirts|Boots", "Somebody's spine runs down the back.", "Rest is for the living.", None),
    "Warlock": ("M", "WARLOCK", "ender_eye", "Horned Circlet|Robe|Skirts|Boots", "The eye on the brow is not yours. It blinks.", "It says yes. It always says yes.", None),
    "Artificer": ("M", "ARTIFICER", "clock", "Goggles|Apron|Skirts|Boots", "Goggles, a tool for everything and a small arm that helps.", "Do not touch that. Or that. That is fine.", None),
}
WORDS = {"KIMONO": "The first hit after 5 seconds without a fight does %s%% more", "KNIGHT": "%s%% less damage from whoever stands in front of you", "NOBLE": "%s%% more XP from kills",
         "MAGE_ROBE": "Skills cost %s%% less magicule", "ROGUE": "Critical hits do %s%% more", "FIGHTER": "Every third blow in a row does %s%% more", "RUNE": "%s%% less damage from magic",
         "SWARM": "Whoever hits you is poisoned for %s seconds", "EMBER": "%s%% more fire damage, %s%% less from burning", "STORM": "%s%% more lightning damage", "STAR": "%s%% more magic damage at night",
         "HEX": "Whoever you hit does %s%% less damage for %s seconds"}
STATS = {"L": ("LIGHT, 1, 0, 20, 25", "leather"), "M": ("MEDIUM, 1, 0, 15, 28", "iron_ingot"), "H": ("HEAVY, 2, 0, 15, 33", "diamond")}
ENDS = ("_hood", "", "_leggings", "_boots"); SHAPES = (["MTM", "M M"], ["M M", "MTM", "MMM"], ["MMM", "MTM", "M M"], ["MTM", "M M"])


def write(path, d):
    with open(path, "w", encoding="utf8") as f: json.dump(d, f, indent=2, ensure_ascii=False); f.write("\n")


def band(geo, sheet, main, trim):
    """An outfit without anything on the head gets a band in its own colours, a stone at the front."""
    t, m = ramp("#%06x" % trim, 1), ramp("#%06x" % main, 1.1); im = Image.new("RGBA", (32, 9)); p = im.load()
    for x in range(32):
        p[x, 8] = (*t[3 if x % 4 else 2], 255)
    gem = Image.new("RGBA", (6, 3)); g = gem.load()
    for x in range(6):
        for y in range(3): g[x, y] = (*m[4 if (x + y) % 3 == 0 else 3], 255)
    geo["minecraft:geometry"][0]["bones"].append({"name": "armorHead", "pivot": [0, 24, 0], "cubes": [
        {"origin": [-4, 29.1, -4], "size": [8, 1, 8], "uv": sheet.add(im), "inflate": .62}, {"origin": [-1, 28.7, -5.3], "size": [2, 2, 1], "uv": sheet.add(gem), "inflate": 0}]})


if __name__ == "__main__":
    rules = open(os.path.join(R, "src/main/java/com/newuniverse/nusmp/classarmour/ClassArmourRules.java"), encoding="utf8").read(); engraved = open(os.path.join(R, "src/main/java/com/newuniverse/nusmp/item/ArmorEngravings.java"), encoding="utf8").read()
    old = {b: (i, stats) for i, stats, b in re.findall(r'new Set\("(?!outfit_)(\w+)", (.*?), Bonus\.(\w+)\)', rules)}; lang, java, engr, ids = {}, [], [], []; tmp = tempfile.mkdtemp()
    oldwords = json.load(open(os.path.join(R, "tools/lang/class_armour.json"), encoding="utf8")); hats = []
    assert list(SETS) == NAMES[1:], "an outfit of the creator is missing here"
    for name, (weight, bonus, token, pieces, about, said, gravings) in SETS.items():
        stem, geo, sheet = make(name, BOOT.get(name, 5)); sid = "outfit_" + stem; ids.append(sid); main, trim = OWN[NAMES.index(name)]
        if not any(b["name"] == "armorHead" for b in geo["minecraft:geometry"][0]["bones"]): band(geo, sheet, main, trim); hats.append(name)
        geo["minecraft:geometry"][0]["description"]["identifier"] = "geometry.class_" + sid
        src = os.path.join(tmp, f"class_{sid}.geo.json"); json.dump(geo, open(src, "w")); png = f"{A}/textures/entity/gacha/class_{sid}_armour.png"; sheet.img.save(png, optimize=True)
        convert(src, f"{A}/gacha_armour/class_{sid}.geo.json")
        stats = old[bonus][1] if bonus in old else STATS[weight][0]; metal = STATS[{"L": "L", "M": "M", "H": "H"}[stats[0]]][1]
        for k, (suffix, bones) in enumerate(PIECES):
            i = sid + ENDS[k]; assert suffix == ENDS[k]
            icon(sid, bones, src, png).save(f"{A}/textures/item/{i}.png", optimize=True)
            write(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "anime_multiverse:item/" + i}})
            write(f"{DATA}/anime_multiverse/recipe/{i}.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "key": {"M": {"item": "minecraft:" + metal}, "T": {"item": "minecraft:" + token}}, "pattern": SHAPES[k], "result": {"id": "anime_multiverse:" + i, "count": 1}})
            lang["item.anime_multiverse." + i] = {"Noble coat": "Noble", "Mage robe": "Mage"}.get(name, name.title()) + " " + pieces.split("|")[k]
        lang[f"item.anime_multiverse.{sid}.desc"] = about
        lang["tooltip.anime_multiverse.class_armour." + sid] = WORDS[bonus] if bonus in WORDS else oldwords["tooltip.anime_multiverse.class_armour." + old[bonus][0]]
        lang[f"advancement.anime_multiverse.skills.class_{sid}.title"] = "Dressed: " + name.title(); lang[f"advancement.anime_multiverse.skills.class_{sid}.desc"] = f'"{said}" Gather all four pieces of the {name} outfit.'
        t = open(f"{DATA}/anime_multiverse/advancement/skills/class_dawnward.json", encoding="utf8").read().replace("skills/class_armour", "skills/" + ("outfit_armour" if len(java) < 6 else "class_" + re.match(r'new Set\("(\w+)"', java[-6])[1])).replace("dawnward", sid)
        open(f"{DATA}/anime_multiverse/advancement/skills/class_{sid}.json", "w", encoding="utf8").write(t)
        java.append(f'new Set("{sid}", {stats}, Bonus.{bonus})')
        engr.append(f'Map.entry("{sid}", ' + (re.search(r'Map\.entry\("%s", (List\.of\(.*?\)\))\)' % old[bonus][0], engraved)[1] if gravings is None else "List.of(" + ", ".join(f'e("{a}", {n})' for a, n in gravings) + ")") + ")")
    first = json.load(open(f"{DATA}/anime_multiverse/advancement/skills/class_armour.json", encoding="utf8")); have = lambda i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "anime_multiverse:" + i}]}}
    first["parent"] = "anime_multiverse:skills/class_armour"; first["display"]["icon"]["id"] = "anime_multiverse:outfit_wizard"; first["criteria"] = {"have_" + i: have(i) for i in ids}; first["requirements"] = [["have_" + i for i in ids]]
    for k, w in (("title", "Off the Rack"), ("desc", '"You drew it. Now you may wear it." Make the chest piece of any avatar outfit.')): first["display"]["title" if k == "title" else "description"] = {"translate": "advancement.anime_multiverse.skills.outfit_armour." + k}; lang["advancement.anime_multiverse.skills.outfit_armour." + k] = w
    write(f"{DATA}/anime_multiverse/advancement/skills/outfit_armour.json", first)
    for k, t in enumerate(("head", "chest", "leg", "foot")):
        f = f"{DATA}/minecraft/tags/item/{t}_armor.json"; d = json.load(open(f)); d["values"] += [v for v in ("anime_multiverse:" + i + ENDS[k] for i in ids) if v not in d["values"]]; write(f, d)
    write(os.path.join(R, "tools/lang/outfit_armour.json"), lang)
    print("bands:", ", ".join(hats)); print(",\n".join("            " + ", ".join(java[i:i + 3]) for i in range(0, 30, 3))); print(",\n".join("            " + e for e in engr))
