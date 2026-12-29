#!/usr/bin/env python3
"""The 48 card creatures as creature_designer designs (the tool the older follower models were made with), coloured from the card sheets.
  python tools/creature_designs/make_designs.py --out DIR [id ...]   preview sheet only
  python tools/creature_designs/make_designs.py --install [id ...]   write models, textures, animations and card pictures into the mod
Writes tools/creature_designs/designs/<id>.json. Each model is scaled to its rank's height."""
import argparse, json, os, sys
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "../.."))
sys.path[:0] = [os.path.join(ROOT, "docs/owner/summoner_pack/creature_designer"), os.path.join(ROOT, "tools/creature_voxel")]
import creature_designer as cd
from skin_render import geo_quads
from build_parts import portrait, shot
from build_models import RES, SHEETS, HEIGHT_PX, info

def C(main, accent, belly, dark, eye, **k): return dict(main="#" + main, accent="#" + accent, belly="#" + belly, dark="#" + dark, eye="#" + eye, glow="#" + eye, horn=k.pop("horn", "#f2e8d0"), membrane=k.pop("membrane", "#" + belly), shell="#" + main, leaf=k.pop("leaf", "#4f9a35"), **k)
def P(main, accent, dark, eye, skin="f2c9a2", hair="3a2a30", **k):
    d = dict(main="#" + main, accent="#" + accent, dark="#" + dark, eye="#" + eye, glow="#" + eye, skin="#" + skin, hair="#" + hair, brow="#" + hair, cloth="#" + main, gold="#e2ba4d", metal="#c5c9d3", belly="#" + accent, horn="#d3a33d", paper="#f4ecd8", steel="#c5c9d3", stone="#8d8e9d", white="#f3f1f4", sash="#e2ba4d", cape="#" + main, pants="#" + dark, chest="#" + main, ribbon="#" + accent, lip="#a33a3a", bone="#e8dfc8", lace="#f3f1f4", red="#a41d22", obi="#ab8eca", hem="#e2ba4d", wax="#f4ecd8", joint="#" + dark); d.update({a: "#" + b for a, b in k.items()}); return d
def X(kind, bone, at, **k): return dict(kind=kind, bone=bone, at=at, **k)
def limb(bone, a, b, w, d, color): return {"kind": "limb", "bone": bone, "from": a, "to": b, "w": w, "d": d, "color": color}

def bug(h, ab, L, hd, **o): return dict(height=h, abdomen=ab, length=L, head=hd, wings=o.pop("wings", False), **o)
def bird(**o): return o
D = {}
def add(i, plan, material, colors, options=None, extras=(), **k): D[i] = dict(id=i, plan=plan, material=material, colors=colors, options=options or {}, extras=list(extras), **k)

# insects
add("denka", "insect", "chitin", C("91bd45", "639324", "f3ecc5", "1d423b", "eeff1e"), bug(12, 8, 12, 9, reach=11))
add("hopper", "insect", "chitin", C("268b72", "bcea4a", "e6ddbc", "225d5c", "eeff1e"), bug(12, 11, 12, 11, reach=14))
add("sucker", "insect", "chitin", C("246465", "943047", "efe9ca", "26292c", "eeff1e", horn="#d3ccab", membrane="#efe9ca"), bug(13, 12, 12, 8, wings=True, span=14, reach=11), [limb("head", [0, 12, -12], [0, 9, -20], 1.6, 1.6, "horn")])
add("pion", "insect", "chitin", C("256b5c", "489679", "e3ddc6", "1c2b2a", "eeff1e", horn="#e3ddc6", sting="#eeff1e"), bug(9, 11, 6, 8, reach=13, stinger=False),
    [limb("body", [0, 10, 9], [0, 14, 17], 4.6, 4.6, "main"), limb("body", [0, 14, 17], [0, 24, 17], 4, 4, "accent"), limb("body", [0, 24, 17], [0, 29, 9], 3.6, 3.6, "main"), limb("body", [0, 29, 9], [0, 26, 1], 3, 3, "eye"),
     *[limb("body", [k * 4, 9, -5], [k * 13, 8, -12], 2.6, 2.6, "main") for k in (-1, 1)], *[limb("body", [k * 13, 8, -12], [k * 12, 8, -21], 5, 4, "horn") for k in (-1, 1)]])
# beasts
def beast(i, col, material="fur", extras=(), **o): add(i, "beast", material, col, o, extras)
beast("mousey", C("844129", "ab5c33", "f3d5a4", "4a2417", "ffcd19", pink="#f18c8a"), height=9, length=11, girth=9, leg=3.4, head=10, neck=1, muzzle=.5, teeth=0, ears=False, tail=18, tail_girth=1.4,
      extras=[X("box", "head", [k * 7, 22, -8], box=[8, 9, 1.6], color="main") for k in (-1, 1)] + [X("box", "head", [k * 7, 22, -9], box=[5, 6, .6], color="pink") for k in (-1, 1)])
beast("moley", C("532622", "8d4d39", "8d4d39", "2a1210", "ffcd19", claw="#faddac", pink="#e57c7b"), height=9, length=16, girth=15, leg=5.5, head=10, neck=0, muzzle=.6, muzzle_width=.45, teeth=0, ears=False, tail=3,
      extras=[limb("body", [k * 7, 6, -9], [k * 10, 1, -15], 6, 3, "claw") for k in (-1, 1)])
beast("pochi", C("a36536", "f8e2bd", "f8e2bd", "724121", "ffcd19", collar="#ad3224", gold="#ffcd19"), height=13, length=18, girth=9, head=10, neck=3, muzzle=.55, tail=13, tail_up=.9, bushy=True, socks=True, teeth=0)
beast("tama", C("eb9345", "633623", "fae6c4", "32211c", "ffcd19"), height=17, length=24, girth=11, head=11, neck=3, muzzle=.5, teeth=3, tail=18, tail_up=.7, marks="stripes", cheeks=True,
      extras=[limb("head", [k * 3, 20, -20], [k * 3, 13, -21], 1.6, 1.6, "horn") for k in (-1, 1)])
beast("teddy", C("58271e", "9a4525", "9a4525", "2e120e", "ffcd19"), height=17, length=22, girth=17, shoulder=1.35, leg=6.5, head=11, neck=3, neck_up=.8, muzzle=.5, muzzle_width=.6, teeth=1, tail=4, tail_girth=3)
beast("bacon", C("93442f", "523536", "e37662", "2e1b1d", "ffcd19", horn="#fce8c8"), height=14, length=24, girth=17, shoulder=1.3, leg=5, head=12, neck=1, muzzle=.6, muzzle_width=.7, horns="curved", teeth=2, mane=True, tail=8, tail_girth=2.4)
beast("dragon_h", C("22bba3", "0a5344", "3ce2b5", "0a5344", "c3ff35", shellw="#feeecb"), "scale", height=13, length=12, girth=9, head=11, neck=4, neck_up=.9, muzzle=.45, horns="back", teeth=1, tail=10,
      extras=[{"kind": "box", "bone": "body", "at": [0, 8, 0], "box": [15, 8, 16], "color": "shellw"}])
# birds
def brd(i, col, extras=(), **o): add(i, "bird", "feather", col, o, extras)
brd("kokko", C("fcf5f5", "e31d2e", "efdcca", "d8c4b0", "ffde39", horn="#ffb020", comb="#e31d2e"), height=11, girth=13, length=15, neck=2, head=9, beak=3.5, crest=3, span=10, feathers=5, feather_length=7, tail=7, tail_lift=6)
brd("chappy", C("c12728", "224382", "ee3d3e", "33333b", "ffde39", horn="#33333b", tip="#46dcc8"), height=12, girth=9, length=14, neck=2, head=8, beak=5, crest=4, span=16, tail=17, tail_color="mixed")
brd("poppo", C("646e8c", "b1b6ca", "eae7dd", "19464e", "ffde39", horn="#dc6a5c"), height=10, girth=11, length=15, neck=2, head=8, beak=3, span=15, feathers=7, tail=9)
brd("horo", C("34334a", "9b5a3e", "ded3c4", "22222f", "ffde39", horn="#cb8d56"), height=11, girth=13, length=14, neck=1, head=11, beak=2.5, span=17, tail=8,
    extras=[limb("head", [k * 4, 22, -9], [k * 7, 28, -8], 2.6, 1.6, "accent") for k in (-1, 1)])
brd("fran", C("1b1a2d", "da0c3b", "3d3a4a", "14131f", "ffde39", horn="#3d3a4a", casque="#aa6e15", neckb="#0e35da"), height=20, girth=15, length=19, neck=12, head=7, beak=4, span=10, feathers=5, tail=7,
    extras=[limb("head", [0, 37, -18], [0, 43, -15], 2.6, 8, "casque"), limb("body", [0, 22, -10], [0, 35, -16], 4, 4, "neckb")] + [limb("body", [k * 1.8, 30, -17], [k * 1.8, 23, -16], 1.8, 1.4, "accent") for k in (-1, 1)])
# dragons and reptiles
def serp(i, col, extras=(), **o): add(i, "serpent", "scale", col, o, extras)
serp("kanahebi", C("75bd2e", "fcd42c", "feedc3", "55932e", "c3ff35"), height=9, girth=8, segments=8, step=4.6, turns=.6, head=10, legs=True, marks="stripes")
serp("upa", C("1b4445", "cc9d63", "ecd5ab", "12302f", "c3ff35"), height=8, girth=12, segments=6, step=4.6, turns=.4, head=12, legs=True, marks="spots")
beast("melon", C("239662", "d9e635", "92e4aa", "11553a", "c3ff35", orange="#f9ab63"), "scale", height=14, length=18, girth=10, head=10, neck=3, muzzle=.6, teeth=0, ears=False, tail=14, tail_girth=3.4, tail_up=1.0, marks="stripes",
      extras=[X("spikes", "body", [0, 20, -12], to=[0, 19, 8], count=4, size=3, color="orange")] + [X("orbs", "head", [0, 22, -15], count=2, radius=5, size=3.4, color="belly")])
beast("kodon", C("165c43", "deb23a", "33ba95", "0e3c2d", "c3ff35", horn="#deb23a"), "scale", height=16, length=26, girth=13, head=10, neck=8, muzzle=.8, horns="back", ears=False, teeth=2, tail=20, tail_blade=True,
      extras=[X("spikes", "body", [0, 24, -10], to=[0, 22, 14], count=5, size=3.4, color="accent")])
# fish, crabs, prawns
def fish(i, col, extras=(), **o): add(i, "fish", "scale", col, o, extras)
fish("belly", C("616e93", "424c74", "b5b4c2", "1b1a2a", "27f8ff"), height=12, length=36, width=15, tall=13, dorsal=11, fin=11, fluke=12, blunt=.7)
fish("kabayaki", C("273153", "f47b6b", "f1e6c4", "1a2240", "27f8ff"), height=10, length=30, width=17, tall=12, dorsal=7, fin=9, fluke=10, blunt=.9,
     extras=[limb("head", [k * 5, 8, -13], [k * 12, 3, -18], .9, .9, "accent") for k in (-1, 1)])
def crab(i, col, claws=6, eyes=True):
    add(i, "insect", "chitin", col, bug(8, 8, 3, 11, reach=12, stinger=False),
        [*[limb("body", [k * 6, 9, -6], [k * 12, 14, -10], 2, 2, "main") for k in (-1, 1)], *[limb("body", [k * 12, 13, -10], [k * 12, 21, -11], claws, claws * .7, "main") for k in (-1, 1)],
         *([limb("head", [k * 3, 11, -12], [k * 3.5, 19, -13], 1.2, 1.2, "main") for k in (-1, 1)] + [X("box", "head", [k * 3.5, 20, -13], box=[3.4, 3.4, 3], color="eye") for k in (-1, 1)] if eyes else [])])
crab("kanikama", C("e41b19", "fb6b54", "fdf4c5", "8f1010", "27f8ff"), 8)
crab("amaebi", C("f96b65", "aa2d49", "f9b5b9", "2b334b", "27f8ff"), 4)
crab("shrimp_e", C("fc7c5c", "c43c4d", "fef2db", "344255", "27f8ff"), 9)
# plants
def plant(i, col, extras=(), **o): add(i, "plant", "leaf", col, o, extras)
plant("appo", C("d61937", "8d0a27", "e8405a", "5d2b21", "72ffac", leaf="#7bbe35"), [limb("body", [0, 23, 0], [2, 29, 0], 2, 2, "dark")], height=5, width=17, tall=17, leaves=2, leaf=7, profile=[.7, .92, 1, 1, .95, .82], face=.5)
plant("kinton", C("79361e", "b2653c", "ddb48c", "4a2012", "72ffac", leaf="#548525"), height=5, width=18, tall=18, leaves=4, leaf=6, profile=[.8, 1, 1, .88, .68, .45, .2], face=.45)
plant("mametaro", C("b1db56", "27562c", "f9ec73", "1b3a1f", "72ffac", leaf="#6daa3d"), height=5, width=17, tall=18, leaves=5, leaf=9, profile=[.62, .9, 1, 1, .9, .66], face=.55)
plant("tater", C("cc8d3e", "834d25", "e8b468", "5c351f", "72ffac", leaf="#3d732b"), height=5, width=18, tall=17, leaves=2, leaf=12, profile=[.85, 1, 1, .96, .9, .8], face=.6)
plant("peachy", C("f99e8b", "f16c65", "fbb8a8", "1b2322", "72ffac", leaf="#94ca4e"), height=6, width=18, tall=19, leaves=7, leaf=9, profile=[.68, .95, 1, .86, .62, .66, .5], face=.72)
# stone
def golem(i, col, material="stone", extras=(), **o): add(i, "golem", material, col, o, extras)
golem("marusu", C("3d527d", "8d8e9d", "627baa", "2a395a", "12efff"), hip=6, width=22, tall=15, head=6, arm=4, leg=6)
golem("wally", C("844a2f", "c38252", "844a2f", "4a2416", "12efff", grass="#6c931d"), hip=9, width=28, tall=20, head=8, arm=7, leg=7, extras=[{"kind": "box", "bone": "body", "at": [0, 30, 0], "box": [27, 3, 12], "color": "grass"}])
golem("neba", C("4a637c", "6ca28d", "8ba4b5", "243244", "12efff"), "plain", hip=5, width=20, tall=15, head=8, arm=9, leg=9, extras=[X("orbs", "body", [0, 24, 3], count=3, radius=9, size=3, color="accent")])
golem("sando", C("cd9d5b", "c57322", "f2e0bc", "626472", "12efff"), "plain", hip=6, width=20, tall=16, head=7, arm=7, leg=6, extras=[{"kind": "box", "bone": "body", "at": [0, 17, 4], "box": [19, 15, 10], "color": "belly"}])
golem("dogu", C("c5634a", "8c342a", "ecc59d", "592b3d", "78ffcf"), hip=8, width=19, tall=14, head=11, arm=6, leg=8)
# floating things
add("obahiko", "jelly", "cloth", C("fcf4f6", "d4baf4", "a19dfc", "6144a2", "78ffcf"), dict(height=16, bell=15, arms=5))
# people and suits
def person(i, col, **o): add(i, "person", "cloth", col, dict(outfit=o.pop("outfit", "custom"), **o))
person("armor_c", P("f9ebd3", "f6c332", "1e2a41", "30ebff", metal="f9ebd3"), armour=True, hair="none", face="none", wings=13)
person("gaisei", P("f3ebe5", "f3b224", "1e2c53", "30ebff", metal="f3b224"), armour=True, hair="none", face="none", wings=24, horns="back", skirt=8)
person("bron", P("5b4533", "d2ac64", "33261c", "12efff", metal="9c5a32"), armour=True, hair="none", face="none")
person("steely", P("7c8ba9", "9ba5bb", "1c2233", "12efff", metal="7c8ba9"), armour=True, hair="none", face="none")
person("hagun", P("2d2543", "d3a33d", "1a1428", "ff4adc", skin="eadcc6", metal="443c62"), armour=True, face="calm", hair="short", horns="curved", skirt=8)
person("haori", P("261e3c", "e1bb55", "140f22", "ff4adc", skin="eee4e5", hair="eee4e5", cape="3b3155"), face="grin", hair="short", cape=True, skirt=9, horns="curved")
person("maria", P("4c2542", "cc9ad6", "2a1226", "78ffcf", skin="f9ece2", hair="cc9ad6"), outfit="doll")
person("matsuhime", P("95263d", "e2ba4d", "39263e", "78ffcf", skin="fcf1e3", hair="39263e", white="ab8eca"), outfit="kimono")
person("deku_doll", P("8d542d", "723681", "362c3c", "78ffcf", skin="d18a42", hair="8d542d"), face="doll", hair="none")
person("jack", P("3a1e42", "5a3265", "1e0f24", "78ffcf", skin="f1661b", hair="62a03a"), face="grin", hair="none", hat=False, cape=True)
# the two objects
add("ring_d", "jelly", "metal", C("e3a416", "fad264", "faeed4", "233263", "30ebff"), dict(height=20, bell=11, arms=2), [X("halo", "body", [0, 26, 0], radius=11, size=4, color="main"), X("orbs", "body", [0, 26, 0], count=2, radius=13, size=4, color="belly")])
add("weapon_b", "jelly", "metal", C("fcf5e9", "e9b233", "bcd1ed", "5c7294", "30ebff"), dict(height=24, bell=9, arms=1), [limb("body", [0, 24, 0], [0, 2, 0], 6, 2, "main"), limb("body", [0, 25, 0], [0, 38, 0], 2.6, 2.6, "accent"),
    *[limb("body", [k * 3, 27, 0], [k * 17, 33, 1], 7, 1.2, "belly") for k in (-1, 1)]])

# ---- touches so each one reads like its card
def boxc(i, at, size, color, bone="head"): D[i]["extras"].append({"kind": "box", "bone": bone, "at": at, "box": size, "color": color})
def face(i, y, z, w=1.9, color="eye", h=1.6):
    for k in (-1, 1): boxc(i, [k * w, y, z], [h, h * .8, .5], color)
for i, halo in (("armor_c", True), ("gaisei", True), ("bron", False), ("steely", False)):
    boxc(i, [0, 29.6, .2], [9.6, 7, 9.6], "metal"); boxc(i, [0, 25.6, .2], [9, 1.6, 9], "gold")
    boxc(i, [0, 28.6, -4.8], [7.4, 2.4, .5], "dark"); face(i, 28.6, -5.1); boxc(i, [0, 33.6, .2], [1.6, 1.6, 8], "gold")
    if halo: D[i]["extras"].append(X("halo", "head", [0, 37.5, 0], radius=5, size=2.2, color="gold"))
    if i == "bron": boxc(i, [0, 35, .6], [2, 3, 8.4], "metal"); D[i]["extras"].append({"kind": "box", "bone": "arm_l_low", "at": [8, 15, -2], "box": [1.4, 11, 9], "color": "gold"})
for k in (-1, 1): boxc("jack", [k * 3.2, 28.4, 0], [5.4, 9.6, 10], "skin")
boxc("jack", [0, 28.4, 0], [8.4, 10.6, 11.2], "skin"); face("jack", 30, -5.8, 2.4, h=2.4); boxc("jack", [0, 25.8, -5.8], [6, 1.5, .5], "eye"); boxc("jack", [0, 34.8, 0], [2, 3, 2], "hair")
boxc("deku_doll", [0, 29, 0], [11, 11, 10], "skin"); face("deku_doll", 29.6, -5.2, 2.7, h=2.8); face("deku_doll", 29.6, -5.5, 2.7, "dark", .9); boxc("deku_doll", [0, 26, -5.6], [2, 1.8, 1.4], "hair")
boxc("haori", [0, 28.4, -4.6], [8.4, 7.6, .8], "skin"); face("haori", 29, -5.2, 2); boxc("haori", [0, 27, -5.2], [1, 2.6, .5], "accent"); boxc("haori", [0, 14.6, -3.4], [6, 3, 1], "accent", "body")
for k in (-1, 1): D["haori"]["extras"].append(limb("head", [k * 2.6, 31.6, -4.4], [k * 4, 36, -4.4], 2.6, 1, "skin"))
for i, (y, z, x, r) in {"teddy": (25.5, -13, 4.6, 3.6), "pochi": (20.5, -11, 4, 0), "tama": (26, -15, 4.4, 3.4)}.items():
    D[i]["options"]["ears"] = False
    for k in (-1, 1):
        if r: D[i]["extras"].append({"kind": "box", "bone": "head", "at": [k * x, y, z], "box": [r, r, 2], "color": "accent"})
        else: D[i]["extras"].append(limb("head", [k * x, y - 1, z], [k * (x + 1), y + 4, z], 3.4, 1.8, "accent"))
# the two objects: the bell is shrunk away, the shape is all extras
D["ring_d"]["options"] = dict(height=24, bell=3, arms=0); D["weapon_b"]["options"] = dict(height=24, bell=2, arms=0)
ring = [(0, 36), (8, 32), (11, 24), (8, 16), (0, 12), (-8, 16), (-11, 24), (-8, 32), (0, 36)]
D["ring_d"]["extras"] = [limb("body", [a[0], a[1], 0], [b[0], b[1], 0], 3.4, 3.4, "main") for a, b in zip(ring, ring[1:])] + [{"kind": "box", "bone": "body", "at": [0, 24, 0], "box": [10, 10, 5], "color": "dark"},
    {"kind": "box", "bone": "body", "at": [0, 24, -2.8], "box": [7, 4, .8], "color": "eye"}, {"kind": "box", "bone": "body", "at": [0, 24, -3.3], "box": [1.4, 4, .6], "color": "dark"},
    {"kind": "box", "bone": "body", "at": [0, 6, 0], "box": [4, 5, 3], "color": "eye"}, limb("body", [0, 12, 0], [0, 8, 0], 1.4, 1.4, "main"),
    *[limb("body", [k * 11, 27, 0], [k * 21, 31 - j * 4, 1], 3.6 - j * .4, 1.2, "belly") for k in (-1, 1) for j in range(3)]]

# ---- shapes of their own, on the same designer (boxes, patterns, textures)
def B(s, bone, c, size, mat="main", pat=None): s.box(bone, c, size, mat, pat)
def irongolem(s, o):
    """Minecraft's iron golem proportions (our own textures): long arms to the knees, wide chest, narrow waist, small head set forward."""
    s.bone("body", "root", (0, 16, 0)); B(s, "body", (0, 27, 0), (18, 12, 11)); B(s, "body", (0, 18.5, 0), (9, 5, 6), "dark", "stone")
    s.bone("head", "body", (0, 33, -2)); B(s, "head", (0, 38, -3.5), (8, 10, 8)); B(s, "head", (0, 35, -8.5), (2, 4, 2), "accent", "stone")
    for k in (-1, 1): B(s, "head", (k * 2, 39, -7.6), (2, 1.6, .5), "eye", "eye")
    for q, k in (("r", -1), ("l", 1)):
        a = s.bone("arm_" + q, "body", (k * 11, 31, 0)); B(s, a, (k * 11, 25, 0), (4, 16, 6)); low = s.bone("arm_%s_low" % q, a, (k * 11, 17, 0)); B(s, low, (k * 11, 10, 0), (4.4, 14, 6.4))
        g = s.bone("leg_" + q, "root", (k * 4, 16, 0)); B(s, g, (k * 4.2, 8, 0), (6, 16, 5))
def bear(s, o):
    s.bone("body", "root", (0, 7, 0)); B(s, "body", (0, 15, 0), (16, 16, 11))
    for x, y in ((-5, 19), (-3, 17.4), (-1, 15.8), (1, 15.8), (3, 17.4), (5, 19)): B(s, "body", (x, y, -5.7), (2.2, 2.2, .5), "gold", "plain")
    B(s, "body", (0, 10, 6), (4, 4, 3), "accent")
    s.bone("head", "body", (0, 23, 0)); B(s, "head", (0, 28.5, -1), (12, 11, 10)); B(s, "head", (0, 26.6, -7), (6, 5, 2.6), "tan", "plain"); B(s, "head", (0, 28, -8.5), (2.4, 1.6, .5), "dark", "plain")
    for k in (-1, 1): B(s, "head", (k * 3, 30.6, -6.2), (2, 1.8, .5), "eye", "eye"); B(s, "head", (k * 5, 35, -1), (3.6, 3.6, 2.4), "accent")
    for q, k in (("r", -1), ("l", 1)):
        a = s.bone("arm_" + q, "body", (k * 9, 21, 0)); B(s, a, (k * 10.5, 17, 0), (6, 9, 8), "accent"); B(s, a, (k * 11.5, 10, -.5), (6, 9, 7.6))
        g = s.bone("leg_" + q, "root", (k * 4.5, 8, 0)); B(s, g, (k * 4.5, 3.5, 0), (6.5, 7, 8))
        for i in (-1, 0, 1): B(s, a, (k * 11.5 + i * 1.8, 5.8, -4.5), (1.1, 1.6, 1), "tan", "plain"); B(s, g, (k * 4.5 + i * 2, .8, -4.4), (1.1, 1.6, 1), "tan", "plain")
def hen(s, o):
    s.bone("body", "root", (0, 6, 0)); B(s, "body", (0, 8, 1), (12, 9, 13)); B(s, "body", (0, 10, 9), (8, 7, 3))
    s.bone("head", "body", (0, 12, -2)); B(s, "head", (0, 17, -3), (10, 10, 8)); B(s, "head", (0, 16, -8), (4, 2.6, 2.4), "horn", "plain"); B(s, "head", (0, 13.4, -7.6), (2.4, 3, 1.2), "comb", "plain")
    for h, z in ((2.4, -5.4), (3.6, -3), (2.4, -.6)): B(s, "head", (0, 22 + h / 2, z), (2.4, h, 2.2), "comb", "plain")
    for q, k in (("r", -1), ("l", 1)):
        B(s, "head", (k * 2.8, 18.4, -7.1), (1.4, 2.4, .4), "dark", "plain")
        w = s.bone("wing_" + q, "body", (k * 6, 11, 0)); B(s, w, (k * 7, 8.6, 1), (2, 6.4, 9))
        g = s.bone("leg_" + q, "root", (k * 3, 4, 0)); B(s, g, (k * 3, 2, 0), (1.8, 4, 1.8), "horn", "plain"); B(s, g, (k * 3, .6, -1.4), (3.6, 1.2, 4.4), "horn", "plain")
SHAPES = {i: irongolem for i in ("marusu", "wally", "neba", "sando", "dogu")}; SHAPES.update(teddy=bear, kokko=hen)
D["kokko"]["material"] = "plain"
D["teddy"]["colors"].update(main="#6b2f22", accent="#9a4525", gold="#ffcd19", tan="#f4dbb5"); D["teddy"]["material"] = "fur"
for i in SHAPES: D[i]["extras"] = []
# what makes each golem itself
def ebox(i, bone, at, size, color): D[i]["extras"].append({"kind": "box", "bone": bone, "at": at, "box": size, "color": color})
ebox("wally", "body", [0, 33.8, 0], [19, 2, 12], "grass"); ebox("wally", "head", [0, 43.6, -3.5], [9, 1.6, 9], "grass")
for x, y in ((-6, 24), (0, 30), (6, 24)): ebox("sando", "body", [x, y, -5.7], [5, 2.4, .5], "accent")
ebox("marusu", "body", [0, 27, -5.7], [3, 14, .5], "belly")
D["neba"]["extras"] = [X("orbs", "body", [0, 36, 3], count=3, radius=10, size=3, color="accent")]
for x in (-5, -1.7, 1.7, 5): ebox("dogu", "body", [x, 26 if abs(x) > 3 else 28, -5.7], [3.4, 2.2, .5], "belly")
ebox("dogu", "head", [0, 44.6, -3.5], [5, 3, 5], "accent")
D["weapon_b"]["extras"] += [limb("body", [-11, 27, -.4], [11, 27, -.4], 3, 3, "accent"), {"kind": "box", "bone": "body", "at": [0, 27, -1.6], "box": [7, 7, 2], "color": "dark"},
    {"kind": "box", "bone": "body", "at": [0, 27, -2.8], "box": [3.6, 2.4, .5], "color": "eye"}, X("halo", "body", [0, 42, 0], radius=5, size=2.4, color="accent")]
_make = cd.make
def make_with_shape(path, out):
    i = json.load(open(path))["id"]
    if i not in SHAPES: return _make(path, out)
    plan = json.load(open(path))["plan"]; old = getattr(cd.Model, plan); setattr(cd.Model, plan, SHAPES[i])
    try: return _make(path, out)
    finally: setattr(cd.Model, plan, old)
cd.make = make_with_shape

def build(i, out):
    d = dict(D[i]); target = HEIGHT_PX[info(i)[0]]
    path = os.path.join(HERE, "designs", i + ".json"); os.makedirs(os.path.dirname(path), exist_ok=True)
    def run():
        json.dump(d, open(path, "w"), indent=1); cd.make(path, out)
        base = os.path.join(out, "assets/anime_multiverse"); gp = os.path.join(base, "geo/entity/summon_%s.geo.json" % i)
        tex = Image.open(os.path.join(base, "textures/entity/summon_%s.png" % i)).convert("RGBA"); q = geo_quads(gp, tex)
        V = np.array([p + a * u + b * v for p, u, v, *_ in q for a in (0, 1) for b in (0, 1)]); return base, q, float(V[:, 1].max())
    d["scale"] = 1; base, q, h = run()
    d["scale"] = round(target / h, 3); base, q, h = run()
    return base, q

if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("ids", nargs="*"); a.add_argument("--out"); a.add_argument("--install", action="store_true"); a = a.parse_args()
    assert a.install or a.out; tmp = a.out or os.path.join(HERE, "_out"); rows = []
    ids = a.ids or sorted(D)
    for i in ids:
        base, q = build(i, tmp)
        if a.install and i in ("mousey", "denka", "hopper", "amaebi", "chappy", "jack"): continue     # redone since: tools/blockbench/followers_v2
        if a.install:
            for kind, suf in (("geo", ".geo.json"), ("animations", ".animation.json"), ("textures", ".png"), ("textures", "_glowmask.png")):
                src = os.path.join(base, kind, "entity", "summon_" + i + suf); dst = os.path.join(RES, kind, "entity", "summon_" + i + "_new" + suf)
                if suf.endswith(".png"):
                    im = Image.open(src).convert("RGBA")
                    if suf == "_glowmask.png" and im.getbbox() is None: im.putpixel((im.width - 1, im.height - 1), (0, 0, 0, 4))
                    im.save(dst)
                else: open(dst, "w").write(open(src).read())     # geometry id and clip names are already summon_<id>
            portrait(q).save(os.path.join(RES, "textures/gui/summoner/portrait", i + ".png"))
        sheet = Image.open(os.path.join(SHEETS, i + ".png")).convert("RGB").crop((0, 0, 768, 768)).resize((300, 300)); row = Image.new("RGB", (900, 300), (58, 62, 72)); row.paste(sheet, (0, 0))
        for n, (yw, pt) in enumerate(((35, 16), (90, 6))): im = shot(q, yw, pt, 300); row.paste(im, (300 * (n + 1), 0), im)
        rows.append(row)
    W = Image.new("RGB", (900 * 4, 300 * ((len(rows) + 3) // 4)), (58, 62, 72)); [W.paste(r, (900 * (n % 4), 300 * (n // 4))) for n, r in enumerate(rows)]; W.save(os.path.join(tmp, "preview.png"))
    print(len(rows), "built")
