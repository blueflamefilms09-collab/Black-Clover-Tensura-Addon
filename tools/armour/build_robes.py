"""Puts the Magic Knight robes of tools/armour/older/squads.py into the mod: worn model and picture, icons, item models, recipes, tags, texts, advancements.
Run from the repo root: python3 -B tools/armour/build_robes.py, then tools/lang/merge_fragment.py tools/lang/squad_robes.json. The five robes that existed keep their item ids; their icons of before are in
docs/owner/art/robe_icons_v1. Java side: item/RobeItem.Kind, item/NUItems, item/ArmorEngravings (by hand)."""
import json, os, shutil, sys, tempfile
H = os.path.dirname(os.path.abspath(__file__)); R = os.path.abspath(os.path.join(H, "..", "..")); sys.path[:0] = [os.path.join(H, "older"), os.path.join(R, "tools/npc_skin_kit"), os.path.join(R, "tools/npc_redo")]
from kit import hood
import kingdoms, lucifero, squads
from make_gacha_armour_item_icons import icon, PIECES
from to_game import convert
from PIL import Image
A, D = os.path.join(R, "src/main/resources/assets/anime_multiverse"), os.path.join(R, "src/main/resources/data"); M = "anime_multiverse:"; ENDS = ("_hood", "", "_leggings", "_boots")
SHAPES = (["MTM", "M M"], ["M M", "MTM", "MMM"], ["MMM", "MTM", "M M"], ["M M", "MTM"])
# cloth, middle of the recipe; the characters' robes are made from their squad's piece (last field) and what it is wrapped in
SQUAD = {"black_bull_robe": ("black_wool", "leather"), "golden_dawn_mantle": ("yellow_wool", "gold_ingot"), "silver_eagle_cloak": ("light_gray_wool", "feather"), "crimson_lion_mantle": ("red_wool", "blaze_powder"),
         "blue_rose_robe": ("blue_wool", "poppy"), "green_mantis_robe": ("green_wool", "flint"), "coral_peacock_robe": ("pink_wool", "prismarine_crystals"), "purple_orca_robe": ("purple_wool", "chain"),
         "aqua_deer_robe": ("cyan_wool", "painting")}
HERO = {"asta": ("iron_ingot", "black_bull_robe", "Asta's"), "noelle": ("prismarine_shard", "black_bull_robe", "Noelle's"), "vangeance": ("oak_sapling", "golden_dawn_mantle", "Vangeance's"), "nozel": ("quartz", "silver_eagle_cloak", "Nozel's"),
        "fuegoleon": ("gold_ingot", "crimson_lion_mantle", "Fuegoleon's"), "charlotte": ("lapis_lazuli", "blue_rose_robe", "Charlotte's"), "jack": ("chain", "green_mantis_robe", "Jack's"), "julius": ("red_wool", None, "The Magic Emperor's")}
KINGDOM = {"magic_knight_robe_junior": ("gray_wool", "book"), "magic_knight_robe_senior": ("white_wool", "+magic_knight_robe_junior"), "heart_kingdom_uniform": ("lime_wool", "glistering_melon_slice"), "diamond_mage_coat": ("black_wool", "diamond"),
           "spade_war_coat": ("blue_wool", "netherite_scrap"), "devil_bound_coat": ("gray_wool", "echo_shard")}      # "+": the piece of that set
OLD = set(KINGDOM) | {"black_bull_robe", "golden_dawn_mantle", "silver_eagle_cloak", "crimson_lion_mantle", "coral_peacock_robe"}
BADGE = {"silver_eagle_cloak": ["v.v", "vvv", ".v."], "crimson_lion_mantle": ["g.g", "ggg", ".g."], "aqua_deer_robe": ["d.d", "ddd", ".d."], "asta_robe": ["g.g", ".g.", "g.g"], "nozel_robe": ["v.v", "vvv", ".n."],
         "fuegoleon_robe": ["g.g", "gpg", ".g."], "julius_robe": ["g.g", ".g.", ".r."]}


def write(path, d):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf8") as f: json.dump(d, f, indent=2, ensure_ascii=False); f.write("\n")


def badge(a, art):
    """A robe without a hood: the head piece is its badge."""
    im = Image.new("RGBA", (16, 16)); on = {(2 + x * 4 + i, 2 + y * 4 + j): (art[y][x], i, j) for y in range(3) for x in range(3) if art[y][x] != "." for i in range(4) for j in range(4)}
    for (x, y) in on:
        for q in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if q not in on: im.putpixel(q, (18, 14, 24, 255))
    for q, (m, i, j) in on.items(): im.putpixel(q, (*a.mats[m][3 if i + j < 3 else 2 if i + j < 5 else 1], 255))
    return im


TROUSERS = ["..............", "..mmmmmmmmmm..", "..MMMggggMMM..", "..tttttttttt..", "..tttttttttt..", "..ttttTTtttt..", "..tttt..tttt..", "..tttt..tttt..", "..tttt..tttt..", "..tttt..tttt..", "..tttt..tttt..", "..tttt..tttt..", "..mmmm..mmmm..", ".............."]
BOOTS = [".............."] * 3 + ["..mmmm..mmmm..", "..MMMM..MMMM..", "..bbbb..bbbb..", "..bbbb..bbbb..", "..bbbb..bbbb..", ".bbbbb..bbbbb.", "bbbbbb..bbbbbb", "BBBBBB..BBBBBB"] + [".............."] * 3
TRIM = {"black_bull_robe": "K", "golden_dawn_mantle": "G", "silver_eagle_cloak": "S", "crimson_lion_mantle": "r", "blue_rose_robe": "n", "green_mantis_robe": "m", "coral_peacock_robe": "p", "purple_orca_robe": "v", "aqua_deer_robe": "a",
        "asta_robe": "r", "noelle_robe": "c", "vangeance_robe": "y", "nozel_robe": "f", "fuegoleon_robe": "p", "charlotte_robe": "N", "jack_robe": "e", "julius_robe": "f", "magic_knight_robe_junior": "T", "magic_knight_robe_senior": "T", "heart_kingdom_uniform": "l", "diamond_mage_coat": "D", "spade_war_coat": "n", "devil_bound_coat": "u"}
WEAR = {"heart_kingdom_uniform": "dc", "diamond_mage_coat": "Wq", "spade_war_coat": "qL", "devil_bound_coat": "zq"}      # the materials of trousers and boots where they are not the plain clothes


def cloth_icon(a, rows, trim, wear="tb"):
    """Trousers and boots are the same plain clothes in every set: the trim of the picture tells them apart."""
    im = Image.new("RGBA", (16, 16)); on = {(x + 1, y + 1): c for y, r in enumerate(rows) for x, c in enumerate(r) if c != "."}; m, t, b, g = (a.mats[k] for k in (trim, *wear, "g"))
    for (x, y), c in on.items():
        side = x % 7 if x < 8 else (15 - x) % 7; shade = 3 if side in (2, 3) else 2 if side == 4 else 1
        im.putpixel((x, y), (*{"m": m[min(4, shade + 1)], "M": m[max(0, shade - 1)], "g": g[3], "t": t[shade], "T": t[0], "b": b[shade], "B": b[0]}[c], 255))
        for q in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if q not in on: im.putpixel(q, (18, 14, 24, 255))
    return im


LUCIFERO = {"helmet": [".a..........a.", "ao..........oa", "oa..a....a..ao", "ao..oa..ao..oa", ".oa.ao..oa.ao.", "..aowwwwwwoa..", "..wwwwwwwwww..", "..wwvwwwwvww..", "..wvw....wvw..", "..wv......vw..", "..ww......ww..", "..vw......wv..", "..wv......vw..", "...w......w..."],
            "leggings": ["..aaaaaaaaaa..", "..aacaaaacaa..", "..aaacaacaaa..", "..aacaaaacaa..", "..aaaaaaaaaa..", "..acaa..aaca..", "..aaza..azaa..", "..apaa..aapa..", "..lpap..papl..", "..plpp..pplp..", "..plpp..pplp..", "..pplp..plpp..", "..pppp..pppp..", ".............."],
            "boots": [".............."] * 3 + ["..pppp..pppp..", "..lppl..lppl..", "..plpp..pplp..", "..plpp..pplp..", "..pppp..pppp..", ".ppppp..ppppp.", "pppplp..plpppp", "zpzpzp..pzpzpz"] + [".............."] * 3}


def drawn(a, rows):
    """An icon drawn by hand, lit from the left, with the dark outline of the others."""
    im = Image.new("RGBA", (16, 16)); on = {(x + 1, y + 1): c for y, r in enumerate(rows) for x, c in enumerate(r) if c != "."}
    for (x, y), c in on.items():
        im.putpixel((x, y), (*a.mats[c][3 if (x - 1, y) not in on else 1 if (x + 1, y) not in on else 2], 255))
        for q in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if q not in on: im.putpixel(q, (18, 14, 24, 255))
    return im


def main():
    lang = {"tooltip.anime_multiverse.robe.hood": "Pulls the robe's hood up", "tooltip.anime_multiverse.robe.no_hood": "This robe has no hood: shows nothing when worn"}; tmp = tempfile.mkdtemp(); ids = []; kept = os.path.join(R, "docs/owner/art/robe_icons_v1"); os.makedirs(kept, exist_ok=True)
    for name, title, make, up in squads.SQUADS + squads.HEROES + kingdoms.KINGDOMS:
        sid = name if name in SQUAD or name in KINGDOM else name + "_robe"; ids.append(sid); a = make()
        if up: hood(a, *up)
        a.save(os.path.join(tmp, "class_" + sid)); src, png = os.path.join(tmp, f"class_{sid}.geo.json"), f"{A}/textures/entity/gacha/class_{sid}_armour.png"
        a.img.save(png, optimize=True); convert(src, f"{A}/gacha_armour/class_{sid}.geo.json")
        cloth, token = SQUAD.get(name) or KINGDOM.get(name) or HERO[name][:2]; label = title.title() + " Robe" if name not in HERO else HERO[name][2] + " Robe"
        for k, (suffix, bones) in enumerate(PIECES):
            i = sid + ENDS[k]; pic = f"{A}/textures/item/{i}.png"
            if name in OLD and not os.path.exists(f"{kept}/{i}.png"): shutil.copy(pic, kept)
            (cloth_icon(a, (TROUSERS, BOOTS)[k - 2], TRIM[sid], WEAR.get(sid, "tb")) if k > 1 else icon(sid, bones + (("armorHoodDown", "armorRightTail", "armorLeftTail") if k == 1 else ()), src, png) if up or k or name in KINGDOM else badge(a, BADGE[sid])).save(pic, optimize=True)
            if name not in OLD:
                write(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": M + "item/" + i}})
                lang["item." + M.replace(":", ".") + i] = label + ("" if k == 1 else (" Hood" if up else " Badge") if k == 0 else (" Trousers", " Boots")[k - 2])
            middle = M + token[1:] + ENDS[k] if token and token[0] == "+" else "minecraft:" + token if name not in HERO else M + token + ENDS[k] if token else "minecraft:clock"
            write(f"{D}/anime_multiverse/recipe/{i}.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "key": {"M": {"item": "minecraft:" + cloth}, "T": {"item": middle}}, "pattern": SHAPES[k], "result": {"id": M + i, "count": 1}})
    for k, t in enumerate(("head", "chest", "leg", "foot")):
        f = f"{D}/minecraft/tags/item/{t}_armor.json"; d = json.load(open(f)); d["values"] += [M + i + ENDS[k] for i in ids if M + i + ENDS[k] not in d["values"]]; write(f, d)
    a, src, png = lucifero.lucifero(), os.path.join(tmp, "class_lucifero.geo.json"), f"{A}/textures/entity/gacha/class_lucifero_armour.png"          # Lucifero's armour: a boss drop with its own items, only the look comes from here
    a.save(src[:-9]); a.img.save(png, optimize=True); convert(src, f"{A}/gacha_armour/class_lucifero.geo.json")
    for (_, bones), end in zip(PIECES, ("helmet", "chestplate", "leggings", "boots")):
        pic = f"{A}/textures/item/lucifero_{end}.png"
        if not os.path.exists(f"{kept}/lucifero_{end}.png"): shutil.copy(pic, kept)
        (drawn(a, LUCIFERO[end]) if end in LUCIFERO else icon("lucifero", bones, src, png)).save(pic, optimize=True)
    nine, eight = ids[:9], ids[9:17]; have = lambda i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": M + i}]}}
    for key, parent, icon_, frame, xp, crit, any_, name, said in (
            ("robe_first", "joined", "black_bull_robe", "task", 20, nine, True, "One of Us", '"Wear it and you are one of us. Now surpass your limits." Get the robe of any Magic Knight squad.'),
            ("robe_captain", "robe_first", "vangeance_robe", "goal", 60, eight, True, "A Robe With a Name", '"I will become the Magic Emperor!" Get the robe of Asta, Noelle, a captain or the Magic Emperor.'),
            ("robe_all", "robe_first", "golden_dawn_mantle", "challenge", 150, nine, False, "All Nine Squads", '"Nine squads, one kingdom." Collect the robes of all nine Magic Knight squads.'),
            ("robe_kingdoms", "robe_first", "spade_war_coat", "goal", 100, ["heart_kingdom_uniform", "diamond_mage_coat", "spade_war_coat"], False, "Beyond the Clover Kingdom", '"The world is wider than our four leaves." Get the outfits of the Heart, Diamond and Spade Kingdoms.')):
        write(f"{D}/anime_multiverse/advancement/squads/{key}.json", {"parent": M + "squads/" + parent, "display": {"icon": {"id": M + icon_}, "title": {"translate": f"advancement.anime_multiverse.squads.{key}.title"},
              "description": {"translate": f"advancement.anime_multiverse.squads.{key}.desc"}, "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False}, "criteria": {"have_" + i: have(i) for i in crit},
              "requirements": [["have_" + i for i in crit]] if any_ else [["have_" + i] for i in crit], "rewards": {"experience": xp}})
        lang[f"advancement.anime_multiverse.squads.{key}.title"], lang[f"advancement.anime_multiverse.squads.{key}.desc"] = name, said
    write(os.path.join(R, "tools/lang/squad_robes.json"), lang)


if __name__ == "__main__": main()
