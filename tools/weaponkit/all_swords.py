"""Big redesign, part 1: swords, greatswords, rapiers, sabres, cleavers, daggers. PREVIEW ONLY."""
from arms import *
import samples
R = {}
G = lambda *a, **k: sword(*a, **{**dict(L=236, k=11, y=58, th=2.8), **k})            # greatsword
S_ = lambda *a, **k: sword(*a, **{**dict(L=150, k=6.5, y=42), **k})                   # shortsword
D = lambda *a, **k: sword(*a, **{**dict(L=104, k=6, y=36, th=1.7), **k})              # dagger
def add(**k): R.update(k)
def x(*fs): return lambda w: [f(w) for f in fs]

# ---------------------------------------------------------------- greatswords
def gunblade(w, rifle=False, coilon=False):
    w.pole(58, 150 if not rifle else 226, 5, "1E2A24", "4C6456", "0C120F", x=6 if not rifle else 0); w.band(60, 22, 17, M("26352D"), d=9); w.gem(71, 9, "6CFFB0", "F0FFF6")
def rifle():
    w = Weapon(75); w.pole(0, 64, 11, "1E2A24", "4C6456", "0C120F", part="stock"); curve(w, [(0, 40), (-7, 26), (-13, 14)], 6, "2A3A32", "even", th=4); w.grip(12, 34, 12, ("3E5A4A", "26382E"), ("0C1410", "1F3A2C", "4F8F6C"))
    w.band(62, 34, 15, M("26352D"), d=11); w.gem(79, 10, "6CFFB0", "F0FFF6"); w.pole(96, 210, 7, "26342C", "5A7466", "101814"); w.pole(96, 176, 4, "3A5044", "7A9888", "17211C", x=7)
    for q in (110, 134, 158, 182): w.band(q, 5, 10, M("3F5648"))
    blade(w, 118, 236, 8, "24382E", "falchion", kb=0, glow="6CFFB0", aura="1E8F58", lore=veins("6CFFB0"), mote=("eye", "6CFFB0"), n=4, x=-4, edge="a"); w.gem(212, 8, "6CFFB0", "F0FFF6"); return w, 238
add(black_gunblade_of_envy_rifle=rifle,
 blackrazor=lambda: G("taper", "2A1648", g=("horns", 22, "3A2A58", ), h=("1A1026", "6A5A88"), gem="B47CFF", pom="gem", glow="9A5CFF", aura="4A18B0", lore=both(spots("6A3AC8", .1), stars("C79BFF", "FFFFFF", 13)), mote=("star", "C79BFF"), n=8),
 buster_sword=lambda: G("cut", "98A2B4", k=17, g=("bar", 15, "6E7688"), h=("A02028", "8A92A4"), kb=17, edge="a", hamon=4, lore=both(emblem("dot", "2FE08A", "C8FFE4", .1, .34, 3), emblem("dot", "FF9A30", "FFE8C0", .1, .68, 3)), glow="BFD4FF",
    extra=lambda w: [w.band(58, 9, 36, M("7C8598"), d=7), *[w.gem(62.5, 3, "3A4050", "8A92A4", x=q, glow=False) for q in (-14, 14)]]),
 death_gaze=lambda: G("straight", "3A3644", k=10, g=("skull", 25, BONE), h=("201A2A", "B08A3A"), pom="skull", glow="C85CFF", aura="6A14C0", lore=bars("C85CFF", 26, 4), mote=("flame", "C85CFF"), n=9),
 demon_destroyer_sword=lambda: G("chip", "2A2630", k=15, g=("flower", 19, "38323E", None, "57202A"), h=("2A1A1E", "4A4450"), gem="FF2A3A", glow="E01828", aura="80000C", lore=both(spots("4A1820", .1, 4), veins("E01828", n_=1)), mote=("clover", "E01828"), n=5),
 demon_dweller_sword=lambda: G("straight", "302C38", k=11, g=("bar", 20, "7A1420"), h=("6A1018", "3A3440"), gem="FF3040", pom="gem", glow="FF2A3A", aura="80000C", lore=both(*[emblem("clover", "C01828", "FF7A80", .12 + .19 * i, .5, 2) for i in range(5)]), mote=("spark", "FF2A3A")),
 dragon_slayer=lambda: G("saw", "4A4E5C", k=12, g=("claws", 24, "A02A22"), h=("7A1C18", "3A3C48"), pom="spike", glow="FF4A2A", aura="901808", lore=both(mid("FF4A2A", a0=0, a1=.75), scales("2E303A")), edge="ab", mote=("flame", "FF5A2A")),
 drakefang_greatsword=lambda: G("taper", "8A8478", k=11, g=("crescent", 23, BONE), h=("6A3A1E", "B0A070"), pom="spike", lore=both(scales("5A5448"), mid("FF9A50", a1=.55)), glow="FFB070", extra=lambda w: [teeth(w, 72, 200, 10, 6, 9, BONE, s) for s in (-1, 1)]),
 dream_glass=lambda: G("leaf", "4FB8E8", k=12, g=("disc", 12, "C9A24A"), h=("6A2030", "C9A24A"), pom="ring", glow="8FE4FF", aura="2A78E0", lore=lambda a, g, R: [draw([(i / 9, .02 if i % 2 else .98), ((i + 1) / 9, .98 if i % 2 else .02)], ["2A5CC8", "B878F0", "7FF0D8"][i % 3], None, 1)(a, g, R) for i in range(9)], mote=("shard", "BFF0FF"), n=8),
 elsdocia=lambda: G("leaf", "2A6CE0", k=13, g=("cross", 25, "B0762A"), h=("5A3418", "B0762A"), gem="7FE8FF", pom="gem", glow="6FC8FF", aura="1E50E0", lore=lambda a, g, R: [draw([(i / 12, (i * 37 % 10) / 10), (i / 12 + .1, (i * 53 % 10) / 10)], "BFE8FF", "6FC8FF", 1)(a, g, R) for i in range(12)], mote=("star", "9FD8FF"), n=8,
    extra=lambda w: [w.band(60, 22, 24, M("B0762A"), d=8), spr(w, 0, 71, "clover", "4A2A78", 1.8, 160, 4.6), spr(w, 0, 71, "clover", "4A2A78", 1.8, 160, -4.6)]),
 elsdocia_legacy=lambda: G("broad", "BFE4FF", k=13, g=("curl", 24, "D9A93F"), h=("26304A", "D9A93F"), gem="4FD8FF", pom="gem", glow="7FDCFF", aura="3A8CF0", lore=lambda a, g, R: [draw([(i / 14, 0), (i / 14 + .04, .5), (i / 14, 1)], "4A9CF0", "7FDCFF", 1)(a, g, R) for i in range(1, 13)], mote=("spark", "9FE8FF"),
    extra=lambda w: [w.band(60, 14, 26, M("D9A93F"), d=8), w.gem(67, 9, "1E3A7A", "6FB8FF")]),
 giant_jawblade=lambda: G("", "D2BE8C", g=("bone", 14, "A89058"), h=("4A3220", "8A7444", 9), pom="skull", y=62, extra=jaw),
 krakeblade=lambda: G("chip", "3E7A62", k=12, g=("vine", 19, "A0563A", None, "C87A50"), h=("7A4028", "A0563A"), pom="claw", gem="6FF0C8", glow="5FE8B0", aura="0E6A5A", lore=both(spots("9FD8A8", .13), spots("2A5548", .12, 3)), mote=("bubble", "9FF0E0"), n=8, extra=lambda w: coil(w, 58, 130, 13, "B0603E", 2, 1, 2.4)),
 licht_destroyer_sword=lambda: G("chip", "E4E0EC", k=15, g=("flower", 19, "D9A93F", None, "FFE9A0"), h=("E8E0C8", "D9A93F"), gem="FFFFFF", glow="FFE890", aura="E0A830", lore=both(spots("B8B0C8", .08, 5), veins("FFE890", n_=1)), mote=("clover", "FFE890"), n=5),
 licht_dweller_sword=lambda: G("straight", "F0ECD8", k=11, g=("bar", 20, "C8C4D8"), h=("E0C060", "B0ACC4"), gem="FFF4B0", pom="gem", glow="FFF0A0", aura="E8B840", lore=both(*[emblem("clover", "F0D040", "FFFFFF", .12 + .19 * i, .5, 2) for i in range(5)]), mote=("spark", "FFF0A0")),
 moonfang_zangetsu=lambda: G("cut", "23283A", k=14, kb=6, edge="a", hamon=4.4, g=None, h=("E4DECE", "3A4058"), pom="ring", glow="8FB0FF", aura="1A2A80", bend=8, mote=("moon", "9FC0FF"), n=6, extra=lambda w: [curve(w, loops(-8, -46, 7, 1.2, 14)[::1], 2, "E4DECE", "even", th=.8, seg=12), w.band(52, 8, 12, M("3A4058"), d=8)]),
 null_blade=lambda: G("flame", "14161E", k=9, g=("wings", 24, "1C2430", None, "2FB8B0"), h=("0E1016", "2A3440"), glow="2FE0D0", aura="06403E", lore=runes("2FE0D0", step=13), mote=("eye", "2FE0D0"), n=5, extra=lambda w: [spr(w, 0, 58, "eye", "2FE0D0", 1.6, 220, z) for z in (5, -5)]),
 rimeheart_greatblade=lambda: G("taper", "9FC8E0", k=11, g=("wings", 20, "4A80A8", None, "E8FAFF"), h=("24486A", "7FB0D0"), pom="spike", glow="BFF0FF", aura="4A9CE0", lore=mid("E8FCFF"), mote=("snow", "D8F6FF"), n=9, extra=lambda w: [teeth(w, 70, 215, 10, 8, 10, "D0F0FF", s, .8, "BFF0FF") for s in (1, -1)]),
 rimeheart_runeblade=lambda: G("leaf", "5AA8C8", k=14, g=("bar", 23, "8FC0D4"), h=("16222E", "8FC0D4"), gem="4FF4FF", pom="gem", glow="4FF4FF", aura="1A8CC8", lore=runes("4FF4FF", "E8FFFF", 15), mote=("snow", "9FF4FF")),
 seifort_holy_sword_sent=lambda: G("taper", "E8DEC0", k=6, y=62, g=("ring", 19, "D9A93F", None, "C9B890"), h=("8A7A68", "C0AC88"), pom="ball", glow="FFF4C0", aura="E8C050", lore=mid("FFF8D0"), mote=("feather", "FFF0B0"), extra=lambda w: [blade(w, y, y + 58, 2.4, "E0B040", "leaf", x=s * q, glow="FFF0A0", seg=6) for y, q in ((96, 17), (126, 12)) for s in (1, -1)]),
 severing_greatsword=lambda: samples.severing_greatsword()[:2],
 shadow_burn=lambda: G("cut", "7A7F92", k=11, g=("down", 23, "D0983A"), h=("8A2430", "D0983A"), gem="FF9AE0", pom="gem", glow="E0B8FF", aura="3A1060", lore=both(lambda a, g, R: draw([(.05, .2), (.4, .2), (.4, .8), (.05, .8), (.05, .2)], "A0401E", "FF7A3A", 1)(a, g, R), lambda a, g, R: draw([(.12, .95), (.3, .4), (.36, .1)], "F4E0FF", "E0B8FF", 1)(a, g, R), fade("2A1040", .6)), mote=("flame", "9A4AE0")),
 soul_shatter_blade=lambda: G("taper", "5A141A", k=7, g=("claws", 25, "8A1E22"), h=("2E0C10", "6A1A1E"), pom="claw", gem="FF7A4A", glow="FF9A5A", aura="A01810", lore=mid("FFB070"), mote=("skull", "FF6A50"), n=6, extra=lambda w: [teeth(w, 80, 200, 6, 5, 8, "8A1E22", s, .9) for s in (1, -1)]),
 stegosaurus_greatsword=lambda: G("steps", "D8D0B4", k=8, g=("fan", 21, "E0485A", None, "FF8A90"), h=("1E5448", BONE), pom="ball", lore=bars("A8A080", 9, 2, False), extra=lambda w: [curve(w, [(s * 6, y), (s * 15, y + 9)], 6, "C8BE98" if i % 2 else "E0D8BC", "diamond", th=1.8, seg=4) for i, y in enumerate(range(74, 214, 14)) for s in (1, -1)]),
 thundercleave=lambda: G("broad", "1E3A4C", k=13, g=("cross", 23, "D9A93F"), h=("10202C", "D9A93F"), gem="6FF0FF", pom="gem", glow="5FF0FF", aura="1880E0", lore=lambda a, g, R: draw([(i / 10, .28 if i % 2 else .72) for i in range(11)], "CFFBFF", "5FF0FF", 2)(a, g, R), mote=("bolt", "7FF4FF"), n=9))

def heart():
    w = Weapon(87); guard(w, 58, "claws", 21, "9A9AAC"); hilt(w, "4A3A58", "8A8AA0", 8, 54, "FFB030", "gem")
    w.pole(60, 214, 2, "FFD060", "FFFFFF", "C07818", part="core")
    for i, (a, b, k) in enumerate(((66, 106, 14), (111, 151, 14), (156, 186, 12), (191, 236, 9))): blade(w, a, b, k, "E89A1E", "horn" if i == 3 else "even", glow="FFC840", aura="FF7A10", lore=emblem("sun", "FFF0B0", "FFFFFF", .5, .5, 2) if i < 2 else None, hamon=2.4, seg=6, mote=("flame", "FFB030"), n=3)
    return w, 238
add(heart_of_the_flame=heart)

# ---------------------------------------------------------------- longswords
def ea():
    w = Weapon(216); hilt(w, "8A2020", GOLDC, 8, 42, "FFD060", "ball"); guard(w, 46, "star", 17, GOLDC, "FF4A30", "FFE9A0")
    w.pole(48, 160, 8, "1A1418", "4A2A30", "08060A", part="drum"); coil(w, 50, 160, 8.5, "B02A28", 3, 2, 2.6, "FF4A30"); coil(w, 56, 166, 8.5, GOLDC, 3, 1, 1.8, "FFD060")
    for q in (50, 86, 122, 158): w.band(q, 7, 19, M(GOLDC), d=19)
    blade(w, 164, 190, 7, GOLDC, "horn", glow="FFE080"); about(w, 110, 22, 60, "spark", "FF5A40", 8); return w, 192
def mirrorb():
    w = Weapon(226); hilt(w, "2A2E3A", "8A92A8", 8, 42, "F4FAFF", "claw"); guard(w, 46, "cross", 17, "4A5266", "F4FAFF", "C8D4E8"); blade(w, 48, 190, 7.4, "5A6478", "taper", th=1.5, hamon=0, edge="")
    for a, b, k in ((54, 82, 5.4), (86, 116, 4.8), (120, 148, 4), (152, 180, 3)): blade(w, a, b, k, pal("8A9AB8", "E4F0FF", "FFFFFF", "FFFFFF"), "even", glow="E8F6FF", th=2.2, hamon=0, seg=4, lore=draw([(.1, .9), (.6, .1)], "A8C0E0", "FFFFFF", 2), part="mirror")
    for q in (84, 118, 150): w.band(q - 1, 3, 14 - (q - 84) * .07, M("6A748A"), d=6)
    about(w, 120, 18, 66, "shard", "E8F6FF", 6); spr(w, 0, 46, "crown", "F4FAFF", 1.6, 160, 5); spr(w, 0, 46, "crown", "F4FAFF", 1.6, 160, -5); return w, 192
L_ = lambda *a, **k: sword(*a, **{**dict(L=190, k=6.8, y=46), **k})
def jaw(w):
    w.blade([(0, 62), (0, 150), (0, 226)], lambda u: (9 + 27 * min(1, u * 1.5) ** 1.2) * (1 if u < .97 else .82), lambda u: 8 + 7 * min(1, u * 2), edge="a", th=6, seg=22, pal=C("D2BE8C"), hamon=2.4, lore=both(spots("A88C54", .14), draw([(.02, .74), (.96, .66)], "8A7040", None, 2), draw([(.2, .5), (.5, .42), (.9, .3)], "B49A60", None, 1)))
    curve(w, [(-26, 220), (-34, 232), (-28, 240)], 8, "D2BE8C", "horn", None, 5, 6); [curve(w, [(q, 222), (q + 1, 232)], 4, "E8D8AC", "tooth", None, 4, 3) for q in (-14, -4, 7)]
    teeth(w, 84, 122, 11, 3, 11, "F6F0DC", -1, .35, slope=11); teeth(w, 122, 164, 20, 3, 13, "F6F0DC", -1, .35, slope=13); teeth(w, 164, 222, 33, 5, 15, "F6F0DC", -1, .35); teeth(w, 96, 214, 13, 8, 9, "F6F0DC", 1, .5)
    w.blade([(0, 58), (0, 84), (0, 112)], lambda u: 13 - 1 * u, lambda u: 12 - 2 * u, edge="", th=7.4, seg=6, pal=C("3A3440"), hamon=0, lore=bars("6A6070", 9, 2, False)); w.band(108, 6, 31, M("8A7444"), d=17, x=-3)
add(
 apprentices_training_sword=lambda: L_("cut", "A07848", g=("cross", 15, "8A5A2E"), h=("6A4020", "8A5A2E"), pom="ball", hamon=0, lore=both(bars("7A5228", 30, 5, False), emblem("star", "E8D8A8", None, .12, .5, 1))),
 black_gunblade_of_envy=lambda: L_("falchion", "1E2E26", k=9, g=None, h=("2A5A40", "3F5648"), gem="6CFFB0", pom="gem", glow="6CFFB0", aura="1E8F58", lore=veins("6CFFB0"), mote=("eye", "6CFFB0"), n=4, edge="a", extra=lambda w: [gunblade(w), curve(w, [(-6, 56), (-15, 62), (-12, 74)], 2.4, "3F5648", "horn")]),
 black_gunblade_of_envy_coil=lambda: L_("falchion", "1E2E26", k=8, g=None, h=("2A5A40", "3F5648"), gem="6CFFB0", pom="gem", glow="6CFFB0", aura="1E8F58", lore=veins("6CFFB0", n_=1), mote=("eye", "6CFFB0"), n=4, edge="a", extra=lambda w: [gunblade(w), coil(w, 74, 176, 13, "3E8A62", 3, 1, 2.6, "6CFFB0"), curve(w, [(0, 176), (6, 184), (2, 194)], 5, "4FA878", "diamond", "6CFFB0", 3)]),
 black_sword_greed=lambda: L_("saw", "1A141E", k=10, g=("claws", 23, "2A2030"), h=("4A1C28", "2A2030"), gem="FF5AA8", pom="gem", glow="FF5AA8", aura="80104A", lore=veins("FF5AA8"), mote=("spark", "FF5AA8"), extra=lambda w: [spr(w, 0, 46, "eye", "FF5AA8", 1.7, 220, z) for z in (5, -5)]),
 deliverance=lambda: L_("taper", "3AA88C", g=("crescent", 18, "1E4A44"), h=("12302C", "2A6A60"), gem="7FFFD0", glow="6FFFC8", aura="10A078", mote=("flame", "6FFFC8"), n=8, extra=lambda w: coil(w, 80, 178, 11, "7FFFD8", 2.5, 1, 1.6, "7FFFD8", .5)),
 delvers_longsword=lambda: L_("chip", "8A92A0", k=6.5, g=("bar", 14, "5A5046"), h=("4A3828", "6A6056"), pom="ball", lore=spots("6A6E78", .1)),
 ea_sword_of_rupture=ea,
 flamecutter=lambda: L_("flame", "D8501C", k=8.5, g=("wings", 23, "D9A93F", None, "FF9A30"), h=("6A1E14", GOLDC), pom="claw", gem="FFB040", glow="FFA030", aura="FF4A08", wave=3, waves=2, lore=mid("FFE080", a1=.9), mote=("flame", "FF8A20"), n=10),
 holy_avenger=lambda: L_("taper", "E4E2D4", g=("wings", 20, "D9A93F", None, "FFF8E0"), h=("E8E0CC", GOLDC), gem="FFF0A0", pom="wing", glow="FFF4B8", aura="F0C850", lore=both(mid("FFF0A8", a1=.5), emblem("cross", "E0B040", "FFFFFF", .62, .5, 1)), mote=("cross", "FFF0A0"), n=6),
 humbling_longsword=lambda: L_("straight", "8892A6", k=6.2, g=("cross", 18, "6A7488"), h=("1E4AA0", "7A8498"), pom="ball", lore=draw([(.03, .5), (.35, .5)], "5A6478", None, 1)),
 legendary_sword=lambda: L_("broad", "B8C2D4", k=9, g=None, h=("20306A", GOLDC), gem="3FB0FF", pom="gem", glow="5FC0FF", aura="2A70E0", lore=both(draw([(.02, .5), (.62, .5)], "20306A", None, 5), runes("8FD8FF", step=13)), mote=("star", "9FD8FF"), n=7, extra=lsguard),
 liquid_sword=lambda: L_("leaf", "3FB8C8", k=7, g=("crescent", 15, "C8D8E0"), h=("8AB8C0", "C8D8E0"), pom="ball", wave=11, waves=1.4, glow="8FF4FF", aura="1A90C0", lore=lambda a, g, R: draw([(i / 16, .5 + .3 * math.sin(i)) for i in range(16)], "D8FCFF", "8FF4FF", 1)(a, g, R), mote=("drop", "8FF0FF"), n=10),
 magebane_longsword=lambda: L_("straight", "1F7F88", k=7, g=("bar", 19, "3A2E40"), h=("16121C", "4A3E54"), gem="FFD850", pom="gem", glow="FFE070", aura="107080", lore=both(*[emblem("x", "FFD850", "FFFFFF", .13 + .19 * i, .5, 2) for i in range(4)]), mote=("x", "6FE8F0"), n=6),
 magic_tool_sword=lambda: L_("broad", "B8C2D4", k=8, g=("bar", 17, "D9A93F"), h=("5A3A20", GOLDC), gem="4FE8FF", pom="gem", glow="4FE8FF", aura="1B9BD0", lore=fuller("2EA8D8", "C8F8FF"), mote=("spark", "6FF0FF")),
 palladion=lambda: L_("taper", "B4C0DC", k=5.6, g=("cross", 25, "D9A93F", None, "B4C0DC"), h=("1E2A5A", GOLDC), pom="ball", glow="C8DCFF", aura="4A70D0", lore=mid("E8F0FF", a1=.95), mote=("star", "D8E8FF"), extra=lambda w: [curve(w, [(s * 24, 46), (s * 28, 54), (s * 22, 60)], 1.6, "B4C0DC", "horn") for s in (1, -1)] + [chain(w, [(6, 4), (12, -6), (9, -18)], GOLDC, 4)]),
 prism_blade=lambda: L_("straight", "F0F4FF", k=7.5, g=("bar", 20, "D9A93F"), h=("1E2A4A", GOLDC), gem="FFB0E8", pom="gem", glow="FFFFFF", lore=rainbow(), mote=("spark", "FFC0F0"), n=9, extra=lambda w: [w.gem(46, 5, c, "FFFFFF", x=q) for q, c in ((-14, "FF6A7A"), (14, "6AA8FF"))]),
 reflected_kings_mirrorblade=mirrorb,
 sanguine_regalia=lambda: L_("taper", "9AA0AE", k=5, g=("curl", 17, "E0B040"), h=("6A1420", "E0B040"), gem="E01838", pom="gem", glow="FF2A4A", aura="8A0818", lore=mid("E01838", "FF6A7A", a1=.9), mote=("drop", "E01838"), extra=lambda w: [spr(w, 0, 52, "crown", "E0B040", 1.7, 90, z) for z in (3.4, -3.4)]),
 seifort_holy_sword=lambda: L_("leaf", "E0D6BC", k=9, g=("wings", 21, "C0A050", None, "F4ECD4"), h=("8A7A68", "C0AC88"), gem="FFE890", pom="ball", glow="FFF4C0", aura="E8C050", lore=lambda a, g, R: draw([(i / 9, .5 + (.2 if i % 2 else -.2)) for i in range(9)], "3A3028", "FFF4C0", 1)(a, g, R), mote=("feather", "FFF0C0")),
 seifort_holy_sword_radiant=lambda: L_("leaf", "F4ECD4", k=9, g=("wings", 25, "D9B050", None, "FFFFFF"), h=("8A7A68", "D9B050"), gem="FFF4B0", pom="wing", glow="FFF8D0", aura="FFD040", lore=mid("FFE070", a1=.85), mote=("feather", "FFF0C0"), n=8, extra=lambda w: [ring(w, 0, 54, 27, "FFD860", 1.3, "FFF0A0"), *[curve(w, [(27 * math.cos(t), 54 + 27 * math.sin(t)), (34 * math.cos(t), 54 + 34 * math.sin(t))], 1.6, "FFD860", "horn", "FFF0A0", 1.4, 2) for t in np.linspace(0, 2 * math.pi, 13)[:-1]]]),
 shishou=lambda: L_("broad", "9FB0B8", k=9, g=("wings", 21, "C8B460", None, "E8F4F4"), h=("8A9AA8", "C8B460"), gem="6FF0E8", pom="ball", glow="6FF0F0", aura="2A98A8", lore=both(draw([(0, .3), (.6, .3), (.72, .5)], "8FF4F0", None, 1), draw([(0, .7), (.6, .7), (.72, .5)], "8FF4F0", None, 1)), mote=("spark", "8FF4F0"), extra=lambda w: [spr(w, 0, 52, "paw", "C8B460", 2, 60, z) for z in (4, -4)]),
 spirit_of_zephyr=lambda: L_("taper", "6FD8A8", k=5, g=("ring", 15, "E8FFF4", None, "A8C8BC"), h=("1E5A48", "C8E8DC"), pom="ball", glow="8FFFD0", aura="20B888", mote=("leaf", "8FFFC8"), n=9, extra=lambda w: [ring(w, 0, 46, 21, "C8E8DC", .9, "8FFFD0", a0=20, a1=160), ring(w, 0, 46, 21, "C8E8DC", .9, "8FFFD0", a0=200, a1=340), coil(w, 70, 180, 9, "C8FFE8", 2, 1, .8, "8FFFD0", .5)]),
 sunbrand=lambda: L_("leaf", "D8D4C8", k=9, L=170, g=("star", 21, "D9A93F", None, "A8741E"), h=("5A3418", GOLDC), gem="FFD040", pom="ball", glow="FFD860", aura="FF9A18", lore=mid("FFE890", a1=.8, th=2), mote=("sun", "FFD040"), n=6),
 sunsword=lambda: L_("taper", pal("E8A020", "FFE070", "FFF8D0", "FFFFFF"), k=5.6, g=("bar", 11, "8A6A3A"), h=("6A4424", "A88448"), pom="ball", glow="FFF0A0", aura="FFB020", lore=mid("FFFFFF", a0=0, a1=.95), mote=("sun", "FFE070"), n=9),
 sword_of_the_first_dawn=lambda: L_("taper", pal("E08A60", "FFD8A0", "FFF4DC", "FFFFFF"), k=6.4, g=("crescent", 21, "E8C060"), h=("F0E4D0", "E8C060"), gem="FFB090", pom="gem", glow="FFE8B0", aura="FF8A60", lore=fade("FFFFFF", .3), mote=("sun", "FFD090"), n=6, extra=lambda w: [curve(w, [(-14, 134), (0, 137), (14, 134)], 1.8, "FFE0A0", "spindle", "FFF0C0", seg=8), ring(w, 0, 46, 13, "FFE0A0", 1, "FFE8B0", a0=0, a1=180)]),
 tripolar_sword=lambda: L_("saw", "5A5470", k=8, g=("star", 25, "8A84A0", None, "3A3650"), h=("2A2434", "8A84A0"), pom="spike", glow="C8B8F0", aura="4A3A80", lore=veins("D8D0F0", n_=3, amp=.6), mote=("star", "C8B8F0")),
 vorpal_sword=lambda: L_("taper", "C0CCE4", k=5, L=196, g=("crescent", 14, "2A3A6A"), h=("1A2448", "4A5E9A"), pom="ball", glow="E8F4FF", aura="5A8AF0", lore=mid("FFFFFF", a1=.98), th=1.2, mote=("x", "D8E8FF"), n=5),
 warmages_longsword=lambda: L_("straight", "A8B2C8", k=6, g=("cross", 21, "D9A93F", None, "B06AFF"), h=("22347A", GOLDC), gem="B06AFF", pom="gem", glow="C08AFF", aura="6A2AD0", lore=both(*[emblem("dot", "B06AFF", "F4E8FF", .1 + .15 * i, .5, 2) for i in range(5)]), mote=("rune", "C89AFF"), n=6),
 waxing_moonblade=lambda: L_("falchion", "E4DCC4", k=6.5, bend=14, g=("star", 16, "D9A93F", None, "FFE9A0"), h=("5A3A20", GOLDC), gem="FFF4C0", pom="ball", edge="a", glow="FFE8A0", aura="E0A830", lore=both(*[emblem("moon", "D0982A", "FFF0B0", .2 + .2 * i, .55, 1) for i in range(4)]), mote=("moon", "FFE8A0"), n=5),
 weapon_of_resurgence=lambda: L_("taper", "1E8A74", k=7, g=("wings", 22, "D9A93F", None, "FFE9A0"), h=("14403A", GOLDC), gem="FFF0A0", pom="wing", glow="8FFFD8", aura="10A088", lore=mid("C8FFE8", a1=.9), mote=("cross", "9FFFD8"), n=6, extra=lambda w: coil(w, 62, 170, 8.6, GOLDC, 3, 1, 1.4, "FFE080", .4)),
 windcutter=lambda: L_("taper", "C4CCD8", k=6, g=("wings", 25, "A8B4C4", None, "F0FAFF"), h=("8A94A8", "D0DAE8"), gem="A0F0FF", pom="ball", glow="D8F8FF", aura="6AB0D8", mote=("feather", "E0F8FF"), n=8, extra=lambda w: coil(w, 80, 186, 10, "D0E8F4", 1.5, 1, .9, "D8F8FF")))

# ---------------------------------------------------------------- shortswords
def bottle():
    w = Weapon(280); g1 = "1E7A54"
    w.prism("glass", 0, 38, 18, 18, 4, w.metal(38, 18, g1, "6FE0A8", "0C4A30"), w.metal(18, 18, g1, "6FE0A8", "0C4A30")); w.prism("neck", 38, 50, 18, 18, 4, w.metal(12, 18, g1, "6FE0A8", "0C4A30"), w.metal(8, 8, g1, "6FE0A8", "0C4A30"), w1=8, d1=8); w.pole(50, 60, 8, g1, "6FE0A8", "0C4A30"); w.band(58, 5, 10, M("C8D4D0"))
    w.band(12, 18, 19, M("D8D0B8"), d=19); [spr(w, 0, 21, "drop", "2A6AB0", 1.6, 60, z) for z in (10, -10)]
    blade(w, 60, 150, 5.5, "3FC8E0", "leaf", wave=6, waves=1.6, glow="9FF8FF", aura="1A90D0", mote=("drop", "8FF0FF"), n=9); return w, 152
def crystal():
    w = Weapon(292); w.pole(0, 26, 15, "B87A5A", "E0A888", "7A4A34", part="arm"); blade(w, 16, 146, 15, "4FB4E8", "petal", th=6, hamon=2, glow="8FE4FF", aura="2A80E0", lore=lambda a, g, R: [draw([(.1 * i, .1), (.1 * i + .12, .9)], "BFF0FF", None, 1)(a, g, R) for i in range(9)], mote=("shard", "BFF0FF"))
    for s in (1, -1):
        for i in range(6): blade(w, 26 + i * 15, 48 + i * 17, 3.4, "8FDCFF", "diamond", x=s * (12 - i * .6), bend=s * 9, glow="BFF0FF", seg=5, th=2.4)
    return w, 150
def hookp(two):
    w = Weapon(293 + two)
    if two:
        w.blade([(0, 46), (3, 80), (12, 108), (6, 134), (-14, 146), (-30, 134), (-28, 118)], W("taper", 6), W("taper", 5), edge="a", th=1.8, seg=26, pal=C("9AA6BC"), hamon=1.8, glow="BFE0FF", aura="4A80D0", lore=bars("5A6A90", 20, 2, False)); guard(w, 44, "cross", 13, "7A86A0"); hilt(w, "1E3A8A", "A8B4CC", 8, 40, "5AA8FF", "gem")
        return w, 150
    w.blade([(0, 44), (0, 90), (0, 130), (-6, 146), (-17, 142), (-17, 130)], W("taper", 4.6), edge="ab", th=1.7, seg=22, pal=C("A8B2C4"), hamon=1.4, glow="9FFFD0", aura="1E8A60")
    curve(w, [(-26, 30), (-31, 10), (-24, -4)], 0.1, "A8B2C4", "even") if 0 else None
    w.blade([(-14, 44), (-22, 26), (-14, 6)], W("spindle", 5), edge="a", th=1.6, seg=12, pal=C("A8B2C4"), hamon=1.4, glow="9FFFD0", part="moon")
    for q in (10, 40): curve(w, [(0, q), (-15, q)], 1.6, "7A86A0", "even", th=2, seg=3)
    hilt(w, "1E6A48", "A8B4CC", 8, 40, None, "spike"); curve(w, [(2, 8), (11, -4), (8, -18)], 2, "C83040", "petal", th=1); return w, 150
def lsguard(w):
    for s in (1, -1):
        for a, b, r in ((20, 34, 8), (30, 24, 8), (26, 10, 7)): curve(w, [(s * 6, 44 + (b - 24) * .4), (s * a * .7, 42 + b * .3), (s * (a + 4), 34 + b), (s * a * .9, 48 + b * 1.3)], r, "E0B040", "horn", None, 4, 11, part="guard")
        curve(w, [(s * 4, 40), (s * 18, 34), (s * 27, 40)], 4, "E0B040", "horn", None, 4, 8, part="guard")
    curve(w, [(0, 48), (0, 78)], 7, "E0B040", "horn", None, 5.2, 5, part="guard"); w.gem(44, 25, "D9A93F", "FFF0B0", glow=False); [(ring(w, 0, 44, 9.5, "FFE090", 1.6, None, 1.4, z=z), w.blade([(0, 35), (0, 44), (0, 53)], W("round", 9), edge="", th=3, seg=8, pal=pal("1A6AD0", "2FA8FF", "BFEFFF", "FFFFFF"), hamon=0, z=z, glow="3FB0FF", part="gem")) for z in (11.5, -11.5)]
def claw():
    w = Weapon(295); box(w, 0, 56, 26, 20, "4A3630", bars("8A6A50", 14, 3, False)); [w.band(q, 6, 29, M("8A92A4"), d=23) for q in (2, 14, 50)]; w.gem(32, 9, "FFD840", "FFFFFF", glow=True)
    for i, xx in enumerate((-10, -3.5, 3.5, 10)): blade(w, 54, 142 - abs(xx) * 2.4, 3.4, "9AA4B8", "horn", x=xx, bend=xx * 1.5 - 6, glow="FFE060", edge="a", hamon=1.4, lore=mid("FFE060", a1=.7) if i in (1, 2) else None, th=2.4)
    blade(w, 30, 72, 3.6, "9AA4B8", "horn", x=-14, bend=-14); return w, 146
add(
 anneal_blade=lambda: S_("straight", "6E84A8", g=("bar", 14, "6A4A2A"), h=("5A3820", "8A6438"), pom="ball", glow="8FB8FF", lore=draw([(.04, .5), (.7, .5)], "4A5E84", None, 2)),
 black_sword_greed_dual_blades=lambda: S_("taper", "1A141E", k=4.6, g=("claws", 17, "2A2030"), h=("4A1C28", "2A2030"), gem="FF5AA8", pom="gem", glow="FF5AA8", aura="80104A", lore=mid("FF5AA8", a1=.9), mote=("spark", "FF5AA8"), n=5, extra=lambda w: [spr(w, 0, 42, "eye", "FF5AA8", 1.4, 220, z) for z in (5, -5)]),
 bottle_blade=bottle,
 caesars_gladius=lambda: S_("leaf", "C0BEC4", k=9, g=("fan", 19, "A03A28", None, "D9A93F"), h=("E4DAC4", "8A2E1E"), pom="ball", lore=veins("8A8894", n_=3, amp=.6), glow="FFF0D0", mote=("feather", "E05A40"), n=4),
 druidic_blade=lambda: S_("petal", "1E7A80", k=8, g=("crescent", 15, "2A9A8A"), h=("0E3438", "2A9A8A"), gem="BFFFF0", pom="gem", glow="8FFFE0", aura="108A80", lore=both(*[emblem("leaf", "BFFFE8", None, .15 + .15 * i, .5, 1) for i in range(5)]), mote=("leaf", "8FFFC0"), n=8, extra=lambda w: coil(w, 44, 84, 7, "2E8A4A", 1.5, 1, 1, "8FFFC0")),
 duality_blade=lambda: S_("straight", "17141F", k=6, g=("crescent", 17, "2A2438"), h=("1E1A2A", "3A3450"), glow="FFFFFF", aura="5A4AA0", lore=lambda a, g, R: [draw([(i / 16, .5 + s * .38 * math.sin(i * .9)) for i in range(16)], c, c, 1)(a, g, R) for s, c in ((1, "FFFFFF"), (-1, "8A6AF0"))], mote=("spark", "C8C0F0")),
 encircled_blade=lambda: S_("leaf", "2FB0B8", k=7, g=("ring", 12, "E4F4F8", None, "1E3AA8"), h=("1E3AA8", "2A50D0"), glow="8FFCFF", aura="1080A8", lore=both(*[emblem("bubble", "10303C", "0A1820", .2 + .17 * i, .5, 1) for i in range(4)]), mote=("bubble", "8FF8FF"), extra=lambda w: orb(w, 42, 6, "141828")),
 jade_xiphos=lambda: S_("leaf", "28A858", k=9, g=("curl", 15, "D9A93F"), h=("C08A30", GOLDC), pom="ball", glow="7FFFA8", aura="10803A", lore=both(spots("7FF0A0", .1, 3), mid("C8FFD8", a1=.6)), mote=("shard", "8FFFB0"), n=6),
 last_word=lambda: S_("horn", "3A3250", k=5, g=("basket", 13, "D9A93F", None, "8A6A2A"), h=("1A1622", GOLDC), gem="FF3A3A", pom="gem", glow="C0A8FF", aura="3A2080", lore=runes("C0A8FF", step=9), mote=("rune", "C0A8FF"), n=5),
 luck_blade=lambda: S_("petal", "4A9A58", k=9, g=("disc", 12, "F0E080"), h=("245A30", "F0E080"), pom="ball", glow="C8FFB0", aura="30A040", lore=emblem("clover", "D8FFA0", "FFFFFF", .45, .5, 2), mote=("clover", "A8FF90"), n=7, extra=lambda w: [spr(w, 0, 42, "clover", "4FC860", 2.4, 160, z) for z in (6, -6)]),
 orc_tusk_cleaver=lambda: S_("falchion", "D6C8A0", k=11, kb=5, bend=-10, g=("bar", 9, "4A3424"), h=("7A5232", "3A2A1E"), pom="cap", edge="a", hamon=2.2, lore=both(bars("A8966A", 17, 1, False), spots("B0A074", .1)), extra=lambda w: coil(w, 42, 56, 9, "8A2A1E", 1.5, 1, 1.2)),
 sidras_swearing_sword=lambda: S_("chip", "B8A0D8", k=9, g=("cross", 15, "6A6478"), h=("3A2E48", "8A8498"), pom="gem", gem="E8C8FF", glow="E8D0FF", aura="8A5AD0", lore=lambda a, g, R: [draw([(.1 * i, .05), (.1 * i + .08, .95)], "F4E8FF", None, 1)(a, g, R) for i in range(9)], mote=("x", "FF8AC8"), n=6, extra=lambda w: [curve(w, [(s * 4, 44), (s * 13, 58)], 4, "C8B0E8", "diamond", "E8D0FF", 2.4, 4) for s in (1, -1)]),
 silvered_shortsword=lambda: S_("taper", "D4DCEC", k=6.4, g=("down", 13, "A8B4CC"), h=("24406A", "C0CCE0"), pom="gem", gem="E8F4FF", glow="F0F8FF", lore=emblem("moon", "8A9ABC", None, .12, .5, 1), mote=("spark", "E8F4FF"), n=5),
 spotlight=lambda: S_("even", pal("F0D870", "FFF8D0", "FFFFFF", "FFFFFF"), k=6, y=54, g=None, h=("6A4428", "2A2C38"), pom="claw", gem="FFF0A0", glow="FFFCE0", aura="FFE880", lore=None, mote=("star", "FFF4B0"), n=9, extra=lambda w: [w.band(48, 16, 20, M("2E303C"), d=20), w.band(62, 4, 23, M("5A5E70"), d=23), *[curve(w, [(s * 11, 64), (s * 17, 74)], 3, "2E303C", "even", th=3, seg=2) for s in (1, -1)]]),
 sword_crystal=crystal, twin_hook_swords=lambda: hookp(0), twin_swords_of_deflection=lambda: hookp(1), vassal_claw=claw,
 waning_moonblade=lambda: S_("horn", "2E2A5A", k=7, bend=-16, edge="a", g=("crescent", 18, "6A5A9A"), h=("1A1630", "8A7AC0"), gem="C8A8FF", pom="gem", glow="C0A8FF", aura="4A2AB0", lore=both(*[emblem("moon", "9A84E8", "F0E8FF", .15 + .18 * i, .55, 1) for i in range(4)]), mote=("moon", "C0A8FF"), n=5))

# ---------------------------------------------------------------- rapiers, sabres, cleavers, dadao
P_ = lambda *a, **k: sword(*a, **{**dict(L=176, k=2.9, y=44, th=1.6, hamon=1), **k})
def sewing():
    w = Weapon(247); w.pole(44, 176, 3.4, "C8D0E0", "FFFFFF", "7A84A0", part="needle"); blade(w, 160, 180, 2.4, "E0E8F4", "horn", glow="FFB0F0"); ring(w, 0, 48, 4.5, "D0D8E8", 1.2)
    w.band(4, 5, 24, M(GOLDC), d=24); w.prism("spool", 9, 34, 18, 18, 4, w.metal(25, 18, "B03A7A", "FF8AC8", "6A1A48"), w.metal(18, 18, "B03A7A", "FF8AC8", "6A1A48")); w.band(34, 5, 24, M(GOLDC), d=24); w.band(39, 6, 8, M("C8D0E0"))
    coil(w, 50, 160, 8, "FF7AD8", 3.5, 1, 1, "FF9AE8", .5)
    for s in (1, -1): ring(w, -20 + s * 5, 8, 4.4, "8A94AA", 1.2); curve(w, [(-20 + s * 4, 12), (-20, 30), (-20 - s * 3, 62)], 2.4, "A8B2C8", "taper", "FFB0F0", 1.4, 8)
    about(w, 116, 16, 50, "heart", "FF8AD8", 5); return w, 182
add(
 cyclone_rapier=lambda: P_("spindle" if 0 else "straight", "8FD8E0", k=3.4, g=("curl", 18, "D9A93F"), h=("164048", GOLDC), gem="6FF4FF", pom="gem", glow="8FFCFF", aura="20A0C0", mote=("spark", "9FF8FF"), extra=lambda w: coil(w, 60, 170, 8, "C8F8FF", 4, 1, .8, "8FFCFF", .7)),
 eschaton=lambda: P_("taper", "B8C4CC", k=4, g=("vine", 13, "2E7A3E", None, "4FB85A"), h=("1E5A30", "C8D0D8"), gem="8FFFB0", pom="gem", glow="A0FFD0", aura="20A060", lore=both(*[emblem("dot", "8FFFC0", "FFFFFF", .1 + .14 * i, .5, 1) for i in range(6)]), mote=("star", "A0FFD0"), n=5),
 primal_chaos=lambda: P_("taper", pal("5AB8E0", "D8F6FF", "FFFFFF", "FFFFFF"), k=2.4, L=184, g=("ring", 9, "E8F4FF", None, "2A3A7A"), h=("1E2A6A", "D8E4F4"), pom="gem", gem="FFFFFF", glow="C8F4FF", aura="4AA0FF", mote=("spark", "D8F8FF"), n=9, extra=lambda w: [coil(w, 50, 160, 6, "D8F6FF", 5, 2, .6, "C8F4FF", .8), *[curve(w, [(s * 4, 46), (s * 14, 40), (s * 12, 28), (s * 5, 24)], 1.2, "E8F4FF", "even", "C8F4FF") for s in (1, -1)]]),
 quicklings_ivy=lambda: P_("taper", "3E8A3A", k=3.6, g=("basket", 12, "C09A3A", None, "4FA84A"), h=("1E4A20", "C09A3A"), gem="A8FF6A", pom="gem", glow="A8FF70", aura="3A9A20", lore=fade("E0F8C8", .6), mote=("leaf", "8FE060"), n=8, extra=lambda w: coil(w, 48, 140, 5.5, "2E7A2E", 4, 1, .9, None, .4)),
 rainbow_rapier=lambda: P_("taper", "FFFFFF", k=2.8, g=("basket", 14, "C0C8DC", None, "9A7AE0"), h=("4A4A68", "C0C8DC"), pom="ball", glow="FFFFFF", lore=rainbow(.85), mote=("star", "FFC8F0"), n=6, extra=lambda w: w.band(44, 8, 20, M("B8C0D8"), d=20)),
 spell_forged_rapier=lambda: P_("straight", "B0C4D4", k=3.8, g=("basket", 14, "D9A93F", None, "FFE9A0"), h=("4A2E1A", GOLDC), gem="4FD8FF", pom="gem", glow="5FE0FF", aura="1E88D0", lore=both(*[emblem("rune", "2A9AE0", "E8FCFF", .08 + .16 * i, .5, 1) for i in range(6)]), mote=("rune", "7FE8FF"), n=5),
 vassal_sewing_set=sewing,
 wizard_kings_vow=lambda: P_("taper", "F0F4F0", k=3, g=("fan", 14, "3EB870", None, "E8C860"), h=("1E6A48", "E8C860"), gem="FFF4C0", pom="ball", glow="D8FFE8", aura="50C080", mote=("clover", "8FF0A8"), n=5, extra=lambda w: [curve(w, [(-3, 10), (-12, 20), (-11, 36), (-3, 44)], 1.3, "E8C860", "even"), *[spr(w, 0, 46, "clover", "6FE898", 2, 180, z) for z in (5, -5)]]))
Z_ = lambda *a, **k: sword(*a, **{**dict(L=172, k=6.4, y=44, edge="a", bend=20, kb=4), **k})
add(
 chronarchs_pendulum_sabre=lambda: Z_("falchion", "C09A50", g=("gearg", 13, "B0843A", None, "F4E8C8"), h=("3A2818", "C8A050"), gem="FFF0B0", pom="gem", glow="FFE090", aura="C08020", lore=both(*[emblem("gear", "7A5418", "FFF0B0", .15 + .2 * i, .55, 1) for i in range(4)]), mote=("gear", "FFD870"), n=5, extra=lambda w: chain(w, [(0, 2), (4, -10), (-2, -24)], "C8A050", 4)),
 east_blue_cutlass=lambda: Z_("falchion", "A4ACB8", k=7.5, bend=-18, g=("basket", 15, "C08A3A", None, "8A5E22"), h=("5A3418", "C08A3A"), pom="ball", lore=emblem("wave", "6A8AB0", "D0E4F4", .14, .5, 1), extra=lambda w: curve(w, [(3, 6), (10, -4), (7, -16)], 2.4, "C83030", "petal", th=1)),
 frostbrand=lambda: Z_("chip", "5A9AC0", g=("claws", 14, "D8F4FF"), h=("1E3E6A", "8FC0E0"), pom="gem", gem="E8FCFF", glow="C8F6FF", aura="3A8CE0", lore=spots("C8ECFF", .14), mote=("snow", "D8F6FF"), n=8, extra=lambda w: [curve(w, [(3 + 20 * u * u, 46 + 126 * u), (13 + 20 * u * u, 60 + 126 * u)], 2.6, "E0F8FF", "horn", "C8F6FF", 1.6, 3) for u in (.2, .35, .5, .65, .8)]),
 marids_valor=lambda: Z_("leaf", "5AB8E0", k=9, bend=34, g=("cross", 15, "A8B8C4"), h=("6A8A98", "B8C8D4"), pom="ring", glow="A8F0FF", aura="2A88D8", lore=lambda a, g, R: draw([(i / 18, .5 + .25 * math.sin(i * 1.1)) for i in range(18)], "E8FCFF", "A8F0FF", 1)(a, g, R), mote=("wave", "8FE4FF"), n=6),
 permafrost_sabre=lambda: Z_("straight", "9AC8E8", k=5.4, bend=-16, g=("basket", 14, "D9A93F", None, "FFE9A0"), h=("1E2E5A", GOLDC), pom="ball", glow="D0F4FF", aura="4A98E8", lore=both(spots("E8FAFF", .12), mid("FFFFFF", a1=.5)), mote=("snow", "C8F0FF"), n=7),
 scimitar_of_the_seasons=lambda: Z_("leaf", "2E9A7A", k=8, bend=36, g=("vine", 13, "6A3A28", None, "D04050"), h=("6A3E2A", "8A5438"), pom="claw", gem="FF8AA0", glow="8FFFD0", aura="1E9A70", lore=both(fade("E8C850", .35), fade("E0602A", .7)), mote=("leaf", "7FE0A0"), n=8, extra=lambda w: [spr(w, xx, yy, n_, c, 1.1) for xx, yy, n_, c in ((16, 60, "petal", "FFB0D0"), (-15, 84, "leaf", "6FE08A"), (26, 110, "leaf", "F09A3A"), (2, 142, "snow", "D8F4FF"))]),
 spider_sword=lambda: Z_("falchion", "2A2834", k=7.5, g=("disc", 12, "B02A1E"), h=("8A1E18", "C83A28"), pom="ball", glow="FF5A3A", aura="801008", lore=both(bars("C83A28", 22, 3), emblem("web", "E0D8E0", None, .12, .5, 1)), mote=("drop", "FF4A30"), n=6, extra=lambda w: [curve(w, [(s * 5, 46), (s * q, 56), (s * q * .9, 72)], 1.6, "B02A1E", "horn", th=1.6, seg=8) for s in (1, -1) for q in (15, 21)]),
 whirling_blades=lambda: Z_("horn", "E0703A", k=8, g=("ring", 9, "D9A93F", None, "4A3A34"), h=("2A2428", "D9A93F"), pom="spike", glow="FFC070", aura="FF5A10", lore=mid("FFE8A0", a1=.8), mote=("flame", "FF9A40"), n=8, extra=lambda w: [curve(w, [(18 * math.cos(t), 118 + 40 * math.sin(t)) for t in np.linspace(a, a + 2.1, 8)], 1.2, "FF9A50", "horn", "FFC070", .7, 10) for a in (0, 3.14)]))
def cleav(c, L, k, lore, **kw):
    return sword("cut", c, L=L, k=k, kb=k * .55, edge="a", th=2.4, hamon=3, lore=lore, **kw)
hole = emblem("dot", "0A0C12", "0A0C12", .88, .78, 3, 0)
add(butcher_cleaver=lambda: cleav("41607A", 132, 24, both(spots("2E4658", .14, 3), hole, veins("6FE8F0", n_=1)), y=40, g=("bar", 9, "8A6430"), h=("6A4420", "B08440"), pom="cap", glow="8FF0F0", mote=("drop", "8FE8F0"), n=5),
 hunter_exam_machete=lambda: cleav("8A94A0", 164, 10, both(spots("6A747E", .08), draw([(.03, .82), (.9, .82)], "5A646E", None, 1)), y=42, g=("bar", 9, "4A505A"), h=("2E6A3A", "5A626E"), pom="ball"),
 sanguine_wardens_cleaver=lambda: cleav("5A4448", 150, 21, both(hole, veins("FF8A80", n_=2), *[draw([(.12 + .06 * i, .7), (.12 + .06 * i, .92)], "E8D8C8", "FF8A80", 1) for i in range(7)]), y=44, g=("bone", 12, BONE), h=(BONE, "8A7A60"), pom="ball", glow="FF4A48", aura="90101A", mote=("drop", "FF3A40"), extra=lambda w: [teeth(w, 52, 144, 21, 9, 7, "A02028", -1, .5), chain(w, [(0, 2), (4, -12), (-3, -26)], "6A6470", 5)]),
 time_bender_dadao=lambda: sword("falchion", "1E2A34", L=182, k=11, kb=6, y=54, edge="a", bend=6, hamon=3, g=("gearg", 11, "8A92A0", None, "C8D0DC"), h=("D8DCE4", "2A3440"), pom="ring", glow="4FF0FF", aura="0E7A98", lore=veins("4FF0FF", n_=1, amp=.5), mote=("gear", "6FF4FF"), n=5))

# ---------------------------------------------------------------- daggers
def twin(f, d=17):
    """The same recipe twice, side by side."""
    def g():
        w = Weapon(9); L = 0
        for s in (-1, 1):
            n = len(w.q); L = f(w); w.q[n:] = [(p, l, st, [np.array(v) + (s * d, 0, 0) for v in q], uv) for p, l, st, q, uv in w.q[n:]]
        return w, L
    return g
def odm(w): blade(w, 38, 146, 4.6, "B0BACC", "cut", kb=2.4, edge="a", lore=both(*[draw([(i / 9, .95), (i / 9 + .05, .1)], "6A768C", None, 1) for i in range(1, 9)]), hamon=1.6); w.band(34, 5, 12, M("5A6274"), d=9); hilt(w, "26324A", "6A7488", 6, 33); curve(w, [(-4, 32), (-10, 24), (-5, 14)], 1.2, "8A94A8", "even"); return 148
def fang(w): blade(w, 34, 120, 7, "E8DCBC", "horn", bend=-14, edge="a", lore=spots("C0AE84", .1), glow="FFB060", mote=("flame", "FF7A30"), n=3); [curve(w, [(6 - 14 * u * u, 34 + 80 * u), (14 - 14 * u * u, 44 + 80 * u)], 2.2, "C8B88C", "horn", seg=3) for u in (.25, .45, .65)]; guard(w, 33, "disc", 7, GOLDC); hilt(w, "A01E24", GOLDC, 5, 30); curve(w, [(0, 2), (5, -8), (2, -20)], 2.4, "C02028", "petal", th=1); return 122
def fist(c, trim, glow, icon):
    def f(w):
        w.prism("cuff", 0, 34, 17, 15, 3, face(c, lt(c, .5), dk(c, .55), 3, 34, 17), face(c, lt(c, .5), dk(c, .55), 4, 34, 15), w1=20, d1=16); w.band(0, 5, 20, M(trim), d=18); w.band(31, 7, 24, M(trim), d=19)
        w.prism("hand", 38, 58, 22, 15, 3, face(c, lt(c, .5), dk(c, .55), 5, 20, 22), face(c, lt(c, .5), dk(c, .55), 6, 20, 15)); [spr(w, 0, 48, icon, glow, 1.9, 210, z) for z in (8, -8)]
        for i in range(4): w.prism("finger", 58, 69 - abs(i - 1.5), 4.6, 9, 1, w.metal(11, 5, *M(trim)), w.metal(9, 5, *M(trim)), cx=-8.2 + i * 5.5)
        curve(w, [(-11, 40), (-17, 50), (-14, 60)], 3.2, trim, "taper", th=3); [curve(w, [(q, 32), (q * 1.5, 16)], 4, trim, "horn", glow, 2, 4) for q in (-11, 11)]; about(w, 46, 17, 30, icon, glow, 4, .8, .4); return 72
    return twin(f, 20)
def brooch():
    w, L = D("leaf", "C4CCDC", k=8, y=40, g=None, h=("7A1420", GOLDC), pom="gem", gem="E01830", glow="FFB0B0", lore=draw([(.05, .5), (.7, .5)], "8A94AC", None, 2)); ring(w, 0, 42, 13, GOLDC, 3, None, 2.6)
    for i in range(12): a = i * math.pi / 6; w.gem(42 + 16 * math.sin(a), 4, "F4F0E0", "FFFFFF", x=16 * math.cos(a), glow=False)
    orb(w, 42, 9.5, "D0142C"); return w, L
def requiem():
    w = Weapon(57); w.pole(10, 66, 3.4, GOLDC, "FFE9A0", "8A5F1C"); coil(w, 18, 66, 8, "FFF4C0", 3, 2, 1.3); w.grip(12, 34, 7, ("4F9A68", "2E6A44"), ("1E4A30", "3A8A58", "8FE0A8")); w.gem(8, 9, "4FC880", "E8FFF0")
    blade(w, 70, 112, 13, "E0B040", "leaf", th=3.4, glow="FFF0A0", aura="F0B020", hamon=2.4, mote=("star", "FFF0A0")); orb(w, 74, 9, "D09A30"); [w.gem(79, 3.4, "4FD890", "FFFFFF", x=q) for q in (-5, 5)]
    for s in (1, -1): [curve(w, [(s * 7, 70 + q), (s * 18, 74 + q), (s * 21, 66 + q * 1.8)], 1.6, "C08A28", "horn", th=2, seg=7) for q in (-6, 0, 7)]
    ring(w, 0, 92, 18, "FFF0A0", .8, "FFF0A0", .8, 200, 340); return w, 114
def shroom():
    w = Weapon(58); w.pole(4, 34, 9, "E0D4B4", "F8F0DC", "A89874", part="stem"); coil(w, 6, 34, 5.6, "C02A28", 2, 1, 1.4)
    for i, (a, b, c_) in enumerate(((30, 36, 30), (36, 41, 26), (41, 45, 18))): w.prism("cap", a, b, c_, c_ * .9, c_ * .28, w.metal(6, 12, "C8242A", "FF7A70", "7A1016"), w.metal(6, 12, "C8242A", "FF7A70", "7A1016"), w1=c_ - 4, d1=(c_ - 4) * .9)
    [w.gem(q, 4, "F4F0E4", "FFFFFF", x=xx, glow=False) for xx, q in ((-12, 34), (9, 38), (-4, 43), (14, 32))]; blade(w, 44, 104, 7, "58D030", "leaf", glow="B0FF60", aura="40C010", lore=both(mid("E8FFC0", a1=.8), spots("8FF050", .1)), mote=("dot", "B0FF60"), n=9); return w, 106
def vproj():
    w = Weapon(60); c = "1E9A90"; blade(w, 52, 122, 10, c, "leaf", th=3, glow="6FFFF0", aura="10A098", lore=lambda a, g, R: [draw([(i / 9, .1), (i / 9 + .06, .5), (i / 9, .9)], "0E3A3C", None, 2)(a, g, R) for i in range(1, 9)], mote=("spark", "6FFFF0")); guard(w, 52, "horns", 20, c, "8FFFF4", None, "6FFFF0")
    w.pole(24, 52, 5, "165A5C", "4FD8CC", "0A2A2E"); w.grip(26, 48, 7, ("4FD8CC", "1E7A78"), ("0A2A2E", "168A84", "8FFFF0")); ring(w, 0, 15, 9, c, 2.6, "6FFFF0", 2.4); w.gem(15, 7, "8FFFF4", "FFFFFF"); curve(w, [(0, 6), (6, -4), (2, -14), (8, -20)], 2, c, "horn", "6FFFF0")
    [blade(w, 84, 108, 2.4, c, "leaf", x=s * 17, glow="6FFFF0", seg=5) for s in (1, -1)]; return w, 124
add(
 ackerman_twin_blades=twin(odm, 15), brooch_pin=brooch,
 broodqueens_stinger=lambda: D("horn", "3E5A28", k=11, bend=-12, edge="a", kb=6, g=("claws", 20, "2E4420"), h=("26381A", "4A6A30"), gem="F0FFB0", pom="gem", glow="E0FF80", aura="6A9A20", lore=lambda a, g, R: [draw([(i / 9, .45), (i / 9 + .06, .45)], "F4FFC0", "E0FF80", 2)(a, g, R) for i in range(1, 8)], mote=("drop", "C8FF60"), n=6),
 contingency_plan=lambda: D("diamond", "C8602E", k=10, g=("wings", 21, "C890B8", None, "F4D8EC"), h=("C07A2A", GOLDC), pom="claw", gem="B07AFF", glow="C89AFF", aura="6A3AD0", lore=mid("9A6AF0", "E8D8FF", a1=.7, th=2), mote=("feather", "F0C8E8"), n=5),
 dragon_force_twin_fangs=twin(fang, 17), fairy_glitter_gauntlets=fist("E4E6F0", "F0D880", "FFF8C0", "star"), fairy_heart_gauntlets=fist("B02238", GOLDC, "FF9AB0", "heart"),
 gate_scavengers_knife=lambda: D("cut", "2E3348", k=7, kb=4, edge="a", g=("bar", 9, "4A5068"), h=("1C1E2A", "4A5068"), pom="ring", lore=both(draw([(.05, .75), (.6, .75)], "5A6484", None, 1), *[draw([(.62 + .06 * i, .98), (.62 + .06 * i, .8)], "0E1018", None, 1) for i in range(4)]), glow="8A9AD8"),
 genin_academy_kunai=lambda: D("diamond", "4A5264", k=9, y=40, g=None, h=("C8C0B0", "3A4050"), pom="ring", lore=draw([(.05, .5), (.95, .5)], "8A94A8", None, 1), hamon=2, extra=lambda w: [w.band(35, 6, 9, M("3A4050")), curve(w, [(0, -6), (8, -14), (5, -28)], 2.2, "C02A30", "petal", th=.9)]),
 primordial_hearth_blade=lambda: D("flame", "241A28", k=10, g=("cross", 17, "D9A93F"), h=("8A2A1E", GOLDC), pom="ball", gem="FFB040", glow="FFB040", aura="E05A10", lore=lambda a, g, R: [draw([(i / 14, .5 + s * .3 * math.sin(i * .9)) for i in range(14)], "FFE090", "FFA030", 1)(a, g, R) for s in (1, -1)], mote=("flame", "FF9A30"), n=8),
 requiem_stand_arrow=requiem, the_stabshroom=shroom,
 thorn_princess_stiletto=lambda: D("horn", "2A1E2A", k=5, g=("vine", 14, "2E5A30", None, "3E7A3E"), h=("1A1218", "8A2A40"), pom="gem", gem="FF9AB8", glow="FF5A80", aura="80102E", lore=mid("E03A60", a1=.7), mote=("petal", "E0284A"), n=7, extra=lambda w: [spr(w, 0, 37, "flame" if 0 else "petal", "E0284A", 3.2, 90, z) for z in (5, -5)] + [ring(w, 0, 37, 5, "C01E3A", 2.6, "FF5A80", 3)]),
 vassal_projectile=vproj)
