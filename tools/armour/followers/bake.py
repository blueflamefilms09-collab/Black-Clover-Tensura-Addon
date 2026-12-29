"""Puts the 46 follower armours into the mod: the worn files and cloth pictures of all of them, and for the 39 new sets item models, tags, advancements and texts; icons for all.
Run from the repo root: python3 -B tools/armour/followers/bake.py   (prints the lines for ArmorEngravings, which are pasted by hand). Read by vfx/client/follower/FollowerWornData."""
import gzip, json, os, re, struct, sys
import numpy as np
from multiprocessing import Pool
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from wear import PARTS, PIV, RR, armour, band, cloth, follower
from skin_render import draw
A, DATA, J = RR + "/src/main/resources/assets/anime_multiverse", RR + "/src/main/resources/data", RR + "/src/main/java/com/newuniverse/nusmp/"
SLOT = dict(head=1, body=2, legs=3, feet=4); LIMB = dict(arm_r=0, arm_l=1, leg_r=2, leg_l=3, head=4, body=5); ENDS = ("_hood", "", "_leggings", "_boots")
# card: name of the set | helmet | chest | legs | boots | what it is | what the follower says when it gives it away
TEXT = """
hearthguard|Hearthguard|Headband|Plate|Greaves|Boots|Steel over wool, and a red cape that smells of woodsmoke.|Keep it near the fire. It rusts when it is lonely.
thornbow|Thornbow|Rose Band|Jerkin|Skirt|Boots|Grey leather, a blue scarf and one red rose with every thorn left on.|The rose stays. The rose is not up for discussion.
dusk_acolyte|Dusk Acolyte|Veil|Robe|Skirts|Shoes|Evening blue, a long veil and a small moon on the back.|Wear it when the day ends badly.
ironvine|Ironvine|Leaf Band|Breastplate|Coat Tails|Boots|Bright steel with a green vine that never stops growing.|It bites whoever hits you. Good girl.
sparkwright|Sparkwright|Goggles|Harness|Apron|Boots|Two coils on the back, a tool for everything and one scorch mark.|Do not press the left one. Or the right one.
mistwalker|Mistwalker|Straw Hat|Reed Cloak|Kilt|Sandals|A wide straw hat and a cloak that looks like rain.|Walk slowly. The mist does the rest.
moonblade|Moonblade|Headband|Haori|Hakama|Tabi|White and night blue, tied with a red cord.|Now you only have to learn the other nine hundred steps.
stonehide|Stonehide|Headband|Stoneplate|Kilt|Boots|Slabs of rock on straps. Some of them would rather float.|HEAVY. GOOD.
aurora_maid|Aurora|Lace Headdress|Dress|Petticoat|Shoes|White lace, green silk and a ribbon of northern light.|I pressed it myself. Please do not bleed on it.
cinder_sage|Cinder Sage|Circlet|Robe|Skirts|Boots|Black cloth with embers in the hem and burning pages round it.|I have read it. It is mostly warnings.
gale_lancer|Gale Lancer|Feathered Circlet|Jacket|Skirt|Boots|White and green, with feathers that pull towards the sky.|Jump first. You can ask questions on the way down.
emberwing_knight|Emberwing|Circlet|Winged Plate|Tassets|Boots|Dark plate and two wings of fire that fly, if you do not ask too much of them.|They keep you warm. That is something.
frostweaver|Frostweaver|Ice Crown|Mantle|Gown|Shoes|A crown of icicles and a coat of white feathers.|It never melts. Neither do I.
sunpetal_cleric|Sunpetal|Sunflower Crown|Vestment|Skirts|Sandals|A whole sunflower behind the head, and it turns.|It follows the sun. On bad days it follows you.
ravenshot|Ravenshot|Circlet|Feather Cloak|Skirt|Boots|Black feathers, violet silk and a quiver nobody ever sees you reach for.|The birds agreed to it. I asked twice.
granite_warden|Granite Warden|Cowl|Plate|Tabard|Sabatons|Grey plate under a purple hood, with crystals on the shoulders.|I stood in this for ninety years. My knees say hello.
tempest_dancer|Tempest Dancer|Tiara|Bodice|Veils|Anklets|Purple silk, gold bells and rings of wind.|One, two, and on the third they fall over.
runebound_scholar|Runebound|Circlet|Robe|Skirts|Shoes|Violet cloth with a gold ribbon of writing that keeps correcting itself.|There is a spelling mistake in it. I will not say where.
void_fletcher|Void Fletcher|Hood|Vest|Skirt|Boots|A deep violet hood with crystals growing out of the seams.|If it whispers, nod.
war_doll|War-Doll|Halo|Plate|Skirt|Sabatons|White porcelain, gold joints and a halo of blades.|Unit wishes you a long operating life.
clockwork|Clockwork|Boiler Head|Boiler Plate|Tassets|Treads|A brass helmet with two lamps and a chimney. It ticks.|TICK. YOU ARE. TOCK. A FRIEND.
abyss_harpooner|Abyss Harpooner|Lantern Hat|Oilcoat|Skirts|Sea Boots|A coat of sea green, fish bones and a light from very far down.|Everything the sea drops is ours. That is the law.
stormcaller_regent|Stormcaller|Crown|Royal Coat|Skirts|Boots|Red, gold and black, for somebody the thunder waits for.|Do not run when it thunders. It is only applause.
phoenix_vestal|Phoenix Vestal|Flame Tiara|Shrine Robe|Skirts|Sandals|Red and gold shrine silk that has burned down nine times.|If it burns, wait a moment. It comes back.
obsidian_juggernaut|Obsidian|Helm|Plate|Tassets|Sabatons|Volcanic glass with the volcano still in it.|HIT IT. GO ON. SEE WHO REGRETS.
shadow_ronin|Shadow Ronin|Headband|War Coat|Hakama|War Sandals|Black and red lacquer, tied for the road.|Draw once. If you need a second time, you were not ready.
starforge_artificer|Starforge|Circlet|Coat|Apron|Boots|A master smith's coat with a small sun on the buckle.|Every patron asks for more gold. You asked how I was.
dawnbreaker|Dawnbreaker|Winged Helm|Sunplate|Tassets|Sabatons|Golden plate with a rising sun on the chest and a ring of light behind it.|Morning comes for everyone. Today you carry it.
dragonbane_templar|Dragonbane|Dragon Skull|Plate|Tabard|Sabatons|White plate, and the green hide of the last one that tried.|She was the size of a church. I miss her.
tempest_archon|Tempest Archon|Storm Crown|Regalia|Skirts|Boots|Blue and white silk under four golden drums.|I lend you the sky. Bring it back in one piece.
verdant_oracle|Verdant Oracle|Antler Wreath|Leaf Mantle|Gown|Sandals|A cloak of living leaves and white flowers that open for good news.|They opened when you came. They never do that.
nightfall_huntress|Nightfall|Hood|Garb|Skirts|Boots|Midnight feathers and a thin gold moon.|You will hear nothing. Neither will they.
titan_of_ash|Titan of Ash|Stone Crown|Slate Plate|Kilt|Sabatons|Grey stone, a tower for a crown and ash in every joint.|I WAS A MOUNTAIN. IT WAS LONELY.
celestial_lancer|Celestial Lancer|Winged Tiara|Cuirass|Skirt|Boots|White and gold with a blue sash that has its own wind.|Point it at the sky and mean it.
eclipse_queen|Eclipse|Eclipse Crown|Royal Robe|Gown|Shoes|Black and gold, with the sun going out behind the head.|Kneel or dance. I accept both.
grace_of_the_first_dawn|First Dawn|Halo|Winged Robe|Gown|Sandals|White silk, six wings and the first light there ever was.|I kept this for whoever would not ask for it.
heavenpiercer|Heavenpiercer|Circlet|Feather Mantle|War Skirt|Boots|A mantle of gold feathers and stars that circle the archer.|There is a hole in the moon. That was me, aged six.
primordial_dragon|Primordial Dragon|Dragon Head|Scales|Scale Tassets|Claws|Black scales, gold horns and two wings older than the sky.|MY SKIN. MY HORNS. MY TRUST. DO NOT LOSE ONE OF THEM.
world_tree_guardian|World-Tree|Branch Crown|Bark Plate|Root Skirt|Root Boots|Living bark with a whole small forest on the head.|Water it. Talk to it. It knew your grandmother."""
TEXT = {l.split("|")[0]: l.split("|")[1:] for l in TEXT.strip().split("\n")}


def write(path, d):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf8") as f: json.dump(d, f, indent=2, ensure_ascii=False); f.write("\n")


def worn(card):
    """slot of every quad of the look, the cloth shells in blocks of their limb, the cloth picture"""
    from picks import BAND, SHIFT
    L, sk, ps = follower(card); of = {id(p["src"]): SLOT[p["slot"]] for p in ps if not p["hair"]}
    slots = bytes(of.get(id(q), 0) for q in L["quads"]); sheet = Image.new("RGBA", (64, 64)); shells = []
    parts = cloth(sk, L["slim"], 5, card); limbs = []
    for n, (o, s, *_) in PARTS.items():                       # the limb of each quad: cloth() goes through PARTS in order
        c = 2 * (6 if n[:3] != "leg" else 10)
        limbs += [LIMB[n]] * (c if n != "head" else 12 if any(p[0] == "head" for p in parts) else 0)
    assert len(limbs) == len(parts), (card, len(limbs), len(parts))
    if card in BAND:
        b = band(card); sheet.paste(Image.fromarray(b[0][1][4], "RGBA"), (0, 0)); parts += b; limbs += [4] * len(b)
    px = np.asarray(sheet).copy()
    for (slot, (P, U, V, N, t, (x, y, w, h))), limb in zip(parts, limbs):
        if t.shape[0] == 64:
            cut = t[y:y + h, x:x + w]
            if not cut[..., 3].any(): continue                # nothing painted there
            px[y:y + h, x:x + w] = cut
        c = []
        for i, j in ((0, 0), (1, 0), (1, 1), (0, 1)):
            p = (P + U * i + V * j - np.array(PIV[limb])) / 16; c += [p[0], -p[1], p[2], (x + w * i) / 64, (y + h * j) / 64]
        shells.append((SLOT[slot], limb, *(round(k * 127) for k in (N[0], -N[1], N[2])), *c))
    out = struct.pack(">bfH", 1, -SHIFT.get(card, 0) / 16, len(slots)) + slots + struct.pack(">H", len(shells)) + b"".join(struct.pack(">5b20f", *s) for s in shells)
    os.makedirs(A + "/follower_worn", exist_ok=True); os.makedirs(A + "/textures/entity/gacha/worn", exist_ok=True)
    open(f"{A}/follower_worn/{card}.worn.gz", "wb").write(gzip.compress(out, 9, mtime=0)); Image.fromarray(px, "RGBA").save(f"{A}/textures/entity/gacha/worn/{card}.png", optimize=True)
    return len([s for s in slots if s]), len(shells)


def icon(quads, slot):
    """as tools/npc_skin_kit/make_gacha_armour_item_icons.py: 14 pixels, a dark line round it; headgear and boots a little from above, legs pulled apart so they read as a pair"""
    if slot in ("legs", "feet"): quads = [(q[0] + np.array([1.5 if (q[0] + q[1] / 2 + q[2] / 2)[0] > 0 else -1.5, 0, 0]), *q[1:]) for q in quads]
    yaw, pitch = dict(head=(25, 22), feet=(20, 28)).get(slot, (0, 0))
    BG = (255, 0, 255); a = np.asarray(draw(quads, yaw=yaw, pitch=pitch, scale=20, size=(48, 52), center=(0, 18, 0), bg=BG)); m = ~np.all(a == np.array(BG), axis=2); ys, xs = np.where(m)
    # what sticks out far (wings, rings) would make the piece itself too small to read: the frame is at most 1.5 times the body's own width and height
    x0, x1, y0, y1 = max(xs.min(), 480 - 170), min(xs.max(), 480 + 170), ys.min(), ys.max(); y0 = max(y0, y1 - 340)
    c = Image.fromarray(np.dstack([a, m * 255]).astype(np.uint8)[y0:y1 + 1, x0:x1 + 1], "RGBA"); s = 14 / max(c.size)
    p = np.array(c, float); p[..., :3] *= p[..., 3:] / 255; k = np.array([[p[..., q]] for q in range(4)]); w, h = max(1, round(c.width * s)), max(1, round(c.height * s))
    r = np.stack([np.asarray(Image.fromarray(k[q][0].astype(np.float32), "F").resize((w, h), Image.BOX)) for q in range(4)], -1); al = np.maximum(r[..., 3:], 1e-3) / 255
    o = np.zeros((16, 16, 4), np.uint8); y, x = (16 - h) // 2, (16 - w) // 2; o[y:y + h, x:x + w, :3] = np.clip(r[..., :3] / al, 0, 255); o[y:y + h, x:x + w, 3] = np.where(r[..., 3] > 105, 255, 0)
    on = o[..., 3] > 0; edge = np.zeros_like(on)
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): edge |= np.roll(on, (dy, dx), (0, 1))
    o[edge & ~on] = (18, 14, 24, 255); o[~on & ~edge] = 0
    return Image.fromarray(o, "RGBA")


def files(one):
    card, sid, _ = one; q = armour(card)
    for k, slot in enumerate(("head", "body", "legs", "feet")): icon([p for s, p in q if s == slot], slot).save(f"{A}/textures/item/{sid}{ENDS[k]}.png", optimize=True)
    return (card, *worn(card))


def engravings(sets):
    """those of the class armours with the same bonuses, the best first: three, or four for two bonuses"""
    rules = open(J + "classarmour/ClassArmourRules.java", encoding="utf8").read(); src = open(J + "item/ArmorEngravings.java", encoding="utf8").read(); first = {}
    for i, b in re.findall(r'new Set\("(\w+)",.*?Bonus\.(\w+)\)', rules): first.setdefault(b, i)
    for card, sid, bonuses in sets:
        got = {}
        for b in bonuses:
            for e, n in re.findall(r'e\("(\w+)", (\d)\)', re.search(r'Map\.entry\("%s", (List\.of\(.*?\)\))' % first[b], src)[1]): got[e] = max(got.get(e, 0), int(n))
        best = sorted(got, key=lambda e: -got[e])[:2 + len(bonuses)]
        if f'"{sid}"' not in src: print(f'            Map.entry("{sid}", List.of(' + ", ".join(f'e("{e}", {got[e]})' for e in best) + ")),")


if __name__ == "__main__":
    table = re.search(r"TABLE = \{(.*?)\}\};", open(J + "gachaarmour/FollowerArmourRules.java", encoding="utf8").read(), re.S)[1]
    sets = [(c, s[1:] or "follower_" + c, b.split()) for c, s, b in re.findall(r'"(\w+?)(=\w+)? [LMH] ([A-Z_ ]+)"', table)]; assert len(sets) == 46
    assert {c for c, s, _ in sets if s.startswith("follower_")} == set(TEXT), "a set without its texts"
    lang, F = {"message.anime_multiverse.follower_armour": "%s trusts you with a piece of armour: %s"}, DATA + "/anime_multiverse/advancement/followers/"
    with Pool(4) as p:
        for r in p.map(files, sets, 2): print(*r)
    for card, sid, _ in sets:
        if card not in TEXT: continue
        name, *pieces, about, said = TEXT[card]
        for k, w in enumerate(pieces):
            i = sid + ENDS[k]; lang["item.anime_multiverse." + i] = name + " " + w
            write(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "anime_multiverse:item/" + i}})
        lang[f"item.anime_multiverse.{sid}.desc"] = about
        full = {l.split("|")[0]: l.split("|")[1] for l in open(D + "/cards.txt")}[card]; adv = json.load(open(F + "armour_fenrir.json", encoding="utf8")); sworn = json.load(open(F + card + "_sworn.json", encoding="utf8"))
        if sworn["parent"] != "anime_multiverse:followers/armour_" + card:       # it goes between the card (or its gift) and the last level of trust, so no tab grows a row
            adv["parent"] = sworn["parent"]; sworn["parent"] = "anime_multiverse:followers/armour_" + card; write(F + card + "_sworn.json", sworn)
        else: adv["parent"] = json.load(open(F + f"armour_{card}.json", encoding="utf8"))["parent"]
        for k in ("title", "desc"): adv["display"]["title" if k == "title" else "description"] = {"translate": f"advancement.anime_multiverse.followers.armour_{card}.{k}"}
        adv["display"]["icon"]["id"] = "anime_multiverse:" + sid; ids = [sid + e for e in ENDS]
        adv["criteria"] = {"have_" + i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "anime_multiverse:" + i}]}} for i in ids}; adv["requirements"] = [["have_" + i] for i in ids]
        write(F + f"armour_{card}.json", adv)
        lang[f"advancement.anime_multiverse.followers.armour_{card}.title"] = "Dressed: " + name; lang[f"advancement.anime_multiverse.followers.armour_{card}.desc"] = f'"{said}" Get all four pieces of {full}\'s armour: they come with trust.'
    for k, t in enumerate(("head", "chest", "leg", "foot")):
        f = f"{DATA}/minecraft/tags/item/{t}_armor.json"; d = json.load(open(f)); d["values"] += [v for v in ("anime_multiverse:" + s + ENDS[k] for _, s, _ in sets) if v not in d["values"]]; write(f, d)
    write(RR + "/tools/lang/follower_armour.json", lang); engravings(sets)
