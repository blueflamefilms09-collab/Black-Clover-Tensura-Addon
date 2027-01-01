# The 57 moves (order of FollowerFx.TABLE), then the bows, the trees and the book. Read by make_sounds.py, which has all the tools used here. All times in ticks; db is relative.
W = lambda **k: k

# ---- Aurora Maid: silk, glass, cold bright air
@move("hall", .7, (14,), "Ribbon cracks")
def ribbon_lash():
    m.put(c("satin", 0, .9, 1.1), 0, -6, .3); air(5, -9, 300, 1400, 11, .7); hum(330, 0, 15, -13, "glass_rub", .85)
    air(12, -3, 500, 2600, 9, .75, r=1.2); boom(14, -3, (120, 55), .4, (("cloth", 1, W(r=1.5)), ("bow_a", -3, W(r=1.3, high=300)), ("glass_a", -10, W(r=.8, low=6000))))
    for t, r in ((16.5, 1.3), (18.5, 1.15), (20.5, 1.)): m.strike(c("cloth", r=r), t, -8, .4)
    shimmer(660, 13, 27, 9, -13, "light", .7, 0); grains("satin cloth", 23, 33, 8, -13, (1.1, 1.6), .7)
@move("hall", .8, (14, 28), "Silk curtain falls")
def aurora_curtain():
    bed("satin", 0, 15, -5, .7, .75); air(9, -8, 200, 900, 18, .7); hum(294, 0, 30, -9, "glass_rub", .5, (1, 1.5))
    boom(14, -3, (90, 45), .7, (("wing_a", 1, W(r=.8)), ("bowl_high", -9, W(r=.75, low=5000))), thud=-6); air(19, -7, 900, 300, 12, .3); shimmer(587, 12, 30, 12, -13, "light", .8, 0)
    boom(28, -7, (110, 60), .4, (("cloth", 0, W(r=.9)), ("shatter", -11, W(r=1.2, low=6500))), .5, thud=None); grains("satin cloth page_c", 28, 39, 10, -11, (.9, 1.5), .6)
@move("vault", 1., (12, 38), "Aurora glows")
def aurora_borealis_blessing():
    choir(0, 50, -5, 1.335, .45, notes=(1, 1.5)); breath(0, 12, -7, 250, 1800); hum(392, 0, 46, -10, "glass_rub", .5, (1, 1.25))
    boom(12, -6, (80, 42), .9, (("bowl_high", -1, W(r=.89, low=6000)), ("cloth", -6, W(r=.6))), thud=None, duck=.4)
    for i, r in enumerate((1, 1.125, 1.25, 1.5, 1.875)): m.put(tone("glass_b", 784 * r, a=.02, low=6500), 15 + i * 2.6, -8 - i * .4, .8)
    air(24, -10, 400, 1500, 30, .5); shimmer(784, 10, 44, 18, -14, "light", .9, 0); boom(38, -9, (90, 55), .4, (("satin", 0, W(s=.5, d=.8, r=1.2)), ("shatter", -8, W(r=.8, low=5000))), .6, thud=None); air(43, -11, 1600, 400, 14, .3)

# ---- Cinder Sage: paper, old wood, embers
@move("small", .8, (22, 28), "Burning pages fly")
def burning_pages():
    m.strike(c("page_b", r=.7), 2, -4); m.put(c("creak_b", r=.8), 1, -10); bed("crackle", 2, 44, -8, .5, .9); breath(0, 9, -9, 180, 900, "torch")
    for i, t in enumerate((9.5, 11, 12.5, 14)): m.put(c("page_c", r=1.2 + .1 * i), t - 3, -7, .4); m.put(c("wing_b", (.1, .85, 1.6, 2.4)[i], .55, 1.5 + .1 * i), t + 2, -7, .4)
    air(18, -5, 300, 1200, 16, .7, "torch")
    for i, t in enumerate((22, 24, 26, 28)): boom(t, -5 + 1.6 * i, (120, 60), .35, (("fire_hit", 0, W(d=.7, r=1.25 - .08 * i)), ("page_a", -7, W(r=1.2))), .6 if i % 3 else .25, thud=-8)
    m.strike(c("page_b", r=.6), 34, -7); m.strike(c("thump_a", r=1.1, low=1500), 34, -9); grains("page_c crackle", 31, 43, 8, -14, (.8, 1.2))
@move("cave", 1.2, (24,), "Library burns")
def pyre_of_the_last_library():
    for i in range(5): t = 1 + i * 3.8; m.put(c(("creak_a", "creak_c", "creak_b")[i % 3], 0, 1, .6 + .06 * i), t - 1, -8, .3); m.strike(c("thump_b", r=.6 + .05 * i, low=700), t + 2.5, -7)
    rumble(0, 24, -6, .9, .7); breath(6, 24, -5, 110, 700, "fire_bush"); m.put(c("creak_a", .8, 1.5, .5), 17, -5, .3); hum(110, 2, 24, -9, "bowl_low", .9, (1, 1.2))
    boom(24, 1, (85, 30), 1.3, (("collapse", 0, W(s=0, d=2.6, r=.8)), ("fire_hit", 1, W(r=.7)), ("tree_hit", -3, W(r=.8))), .15)
    bed("fire_bush", 23, 64, 0, .15, .8); bed("torch", 24, 60, -6, .2, .6, low=2500); grains("splinter crackle", 25, 50, 18, -10, (.6, 1.1), .7, low=6000); choir(22, 62, -11, .5, .3, low=1200)
    m.strike(c("collapse", 1.5, 2, .9), 38, -6); m.strike(c("tree_hit", r=.9), 38, -7); grains("page_c page_a", 40, 62, 9, -14, (.7, 1.1), .8)
@move("cave", .9, (14, 40), "Hearth smoulders")
def smoulder_ward():
    for i in range(10): t = 1 + i * 1.25; m.put(c("fire_hit", 0, .5, 1.5 - .06 * i, low=5000), t, -11 + i * .3, .3); m.put(c("brick", .03, .3, .9 + .05 * (i % 3)), t, -14)
    boom(14, 0, (75, 40), .9, (("fire_hit", 1, W(r=.8)), ("fire_whoosh", -2, W(r=.85)), ("thump_a", -2, W(r=.8))), .25); bed("fire_bush", 6, 44, -4, .4, .7); bed("crackle", 4, 50, -9, .5, .8)
    for t in (18, 24, 30, 36): m.put(sub(.5, 62, 44), t, -11, .1); m.put(sub(.4, 56, 42), t + 2, -14, .1)
    breath(29, 40, -5, 130, 800, "torch"); boom(40, 1, (90, 34), .9, (("fire_hit", 2, W(r=.75)), ("stones", -4, W(d=1.2, r=1.1)), ("swing_b", -4, W(r=.6)))); grains("brick slide", 42, 55, 10, -10, (.8, 1.3), .6)

# ---- Clockwork Golem: ratchets, brass, bells
@move("small", 1., (13, 50), "Clock face locks")
def clockface_bulwark():
    m.put(c("clock_wind", 0, .8, .9), 0, -12, .2)
    for k in range(12): t = 1 + k * .98; m.strike(c(("metal_a", "metal_b", "gate")[k % 3], 0, .35, (.7, .8, 1.5)[k % 3] - .01 * k, low=6000), t, -9 + k * .25, .3)
    hum(147, 0, 50, -12, "bowl_low", .5, (1, 1.5)); boom(13, -1, (85, 42), .7, (("gate", 1, W(r=.8)), ("sword_ring", -5, W(r=.6))), .5)
    for i, t in enumerate((20, 27, 34, 41)): m.strike(c("ratchet", .08, .22, .8), t, -7, .3); m.strike(tone("bowl_high", 588 * (1, 1.125)[i % 2], d=1.2), t, -10, .6)
    for i in range(17): m.put(c("clock_box", .02 + .02 * (i % 3), .06, .7), 15 + 2 * i, -15, .3)
    breath(41, 50, -9, 200, 900); boom(50, -1, (100, 40), .6, (("door", 0, W(r=1.1)), ("sword_clash", -6, W(r=.7))))
    for i in range(9): m.strike(c(("metal_b", "gate", "metal_a")[i % 3], 0, .5, rng.uniform(.6, 1.1), low=6500), 51.5 + i * 1.45, -8 - i * .6, .4)
@move("vault", 1.4, (16, 23, 30), "Great bell tolls")
def grand_chime():
    for k in range(10): m.strike(c("thump_b", r=.9 + .03 * k, low=1600), .6 + k * .7, -11 + .3 * k)
    m.put(c("clock_wind", .5, .8, .7), 1, -10); m.put(c("creak_a", 0, 1.2, .6), 5, -9); breath(3, 16, -9, 120, 500)
    for i, t in enumerate((16, 23, 30)):
        boom(t, 1 + .4 * i, (82, 36), 1., (("bell", 2, W(d=4.2, r=.5, low=4200)), ("bell", -4, W(d=3, r=.75, low=5000)), ("gate", -7, W(r=.6))), .4, wet=.45); m.put(c("swing_a", r=.55), t - 5, -9); m.put(c("clock_box", .1, .5, .6), t + 2, -14)
        air(t + 1.5, -10, 900, 300, 5, .2, "torch")
    boom(41, -5, (80, 40), .6, (("collapse", 0, W(d=1.5, r=1.)), ("bell", -9, W(d=1.5, r=.6))), .6); grains("metal_a metal_b brick", 42, 56, 9, -12, (.6, 1.), .6)
@move("small", .8, (14,), "Mainspring snaps loose")
def mainspring_release():
    m.put(c("clock_wind", 0, 1.1, 1.), 0, -7, .2)
    for i, t in enumerate(np.cumsum([1, 1.9, 1.7, 1.6, 1.4, 1.3, 1.2, 1.1, 1.0])): m.strike(c("ratchet", .05, .3, .7 + .05 * i), t, -6, .2)
    m.put(c("creak_c", .1, .7, 1.4), 5, -9); hum(196, 0, 14, -12, "glass_rub", .95)
    boom(14, 1, (140, 48), .6, (("sword_ring", 2, W(r=.55)), ("bow_a", 0, W(r=.6)), ("gate", -4, W(r=1.2))), .15)
    for i, t in enumerate((15.5, 17.2, 19.2, 21.5, 24.2)): m.put(c("sword_slide", .02, .5, .55 + .09 * i, low=6000), t, -8 - i, .5); m.put(c("swing_a", r=1.2 - .1 * i), t - 3, -7 - i, .3)
    air(18, -4, 1800, 300, 14, .15, "torch"); grains("metal_a metal_b sword_clash", 27, 39, 11, -10, (.8, 1.4), .6)

# ---- Crimson Sovereign: steel, blood, dark choir
@move("vault", 1.2, (13, 64), "Swords rise")
def sovereign_court_of_blades():
    choir(0, 80, -5, .5, .35, low=1600, notes=(1, 1.2)); m.put(c("grind", 0, 1.1, .7, low=2500), 0, -7); rumble(0, 14, -7, .9); back("sword_draw", 13, -8, r=.7)
    boom(13, 1, (80, 32), 1.2, (("sword_draw", 1, W(r=.8, low=9000)), ("tree_hit", -2, W(r=.7)), ("gong", -5, W(d=4, r=.6))), .2)
    for i in range(9): m.strike(c(("sword_slide", "sword_draw", "sword_ring")[i % 3], 0, .8, rng.uniform(.75, 1.15), low=8000), 14.5 + i * 1.2, -8 - .3 * i, .45)
    for t in (24, 44): boom(t, -4, (66, 34), .9, (("slide", -2, W(r=.6)), ("sword_ring", -5, W(r=.5))), .5); air(t + 5, -9, 700, 200, 13, .2)
    for i in range(12): m.strike(c(("sword_clash", "metal_b", "sword_ring", "brick")[i % 4], 0, .6, rng.uniform(.6, 1.), low=7000), 64.5 + i * 1.3, -6 - .4 * i, .4)
    boom(64, -1, (90, 34), .9, (("sword_clash", 0, W(r=.6)), ("gate", -3, W(r=.8))), .3); m.strike(c("stones", 0, 1.5, .6, low=2500), 74, -8)
@move("vault", 1.1, (33, 48), "Great blade falls")
def sovereign_falling_decree():
    for i, t in enumerate((3, 7.5, 12, 16.5, 21)): m.put(c("sword_slide", 0, .7, .75 - .07 * i, low=7000), t - 3, -8 + i * .6, .4); m.strike(c("gate", 0, .7, 1.1 - .1 * i), t, -6 + i * .4, .4)
    choir(0, 34, -8, .445, .92, low=1400, notes=(1, 1.0667)); rumble(8, 34, -7, .95); air(31.5, 0, 160, 900, 15, .86, width=1.8); m.put(c("creak_a", .6, 1.2, .4), 20, -9)
    boom(33, 3, (78, 26), 1.6, (("thunder_a", -1, W(d=2.4, r=.8)), ("sword_ring", 1, W(r=.42)), ("gate", 0, W(r=.6)), ("tree_hit", -2, W(r=.6))), .08, wet=.4); grains("slide brick stones", 34, 46, 12, -9, (.6, 1.), .6)
    boom(48, 0, (90, 40), .6, (("sword_clash", 0, W(r=.55)), ("gate", -2, W(r=.95))), .5)
    for i in range(6): m.strike(c(("sword_ring", "gate", "sword_clash")[i % 3], 0, .8, .9 - .07 * i, low=6000), 51 + i * 3.2, -7 - .5 * i, .4)
@move("hall", .9, (28,), "Blade stair steps")
def sovereign_gravewalk():
    for i in range(7): m.put(c("sword_slide", 0, .6, 1.2 - .05 * i, low=8000), i * 1.05, -10, .4)
    choir(0, 28, -11, .6, .9, low=1500)
    for i in range(10): t = 8 + 2 * i; m.strike(c(("sword_ring", "metal_a")[i % 2], 0, .35, 1. + .055 * i, low=7000), t, -8 + .3 * i, .35); m.strike(c("thump_a", r=1.2 + .03 * i, low=1200), t, -10)
    air(26.5, -3, 250, 1100, 10, .8, "wind"); m.put(c("wing_a", r=.8), 23, -7); boom(28, 1, (92, 34), .9, (("gate", 0, W(r=.75)), ("sword_draw", -4, W(r=.8, low=8000)), ("bowl_low", -5, W(d=2, r=1.1)))); air(31, -8, 900, 250, 12, .2); grains("sword_clash metal_b brick", 33, 45, 9, -11, (.7, 1.2), .7)
@move("vault", 1.3, (36, 45, 54, 69), "Crown of blades rains")
def sovereign_sword_rain():
    hum(98, 0, 70, -7, "bowl_sing", .45, (1, 1.5, 1.8), low=2500); choir(0, 72, -8, .56, .5, low=1700); breath(0, 27, -9, 120, 900, power=1.2)
    for i in range(5): m.put(c("sword_slide", 0, .8, .8 + .07 * i, low=7000), 5 + i * 2.2, -10, .6)
    m.strike(tone("bell", 392, d=3, low=5000), 19, -6, .7)
    for i, t in enumerate((36, 45, 54)): back("swing_slow", t, -6, r=1.1); air(t - 1.2, -4, 300, 1700 - 200 * i, 9, .85); boom(t, -2 + i * .5, (95, 38), .8, (("sword_ring", 0, W(r=.62 - .04 * i)), ("tree_hit", -3, W(r=.95)), ("sword_draw", -7, W(r=1.1, low=8500))), .4); m.strike(c("thump_b", r=.8, low=900), t + 1.8, -6); m.strike(c("sword_clash", r=.7, low=6000), t + 1.8, -9)
    air(67.5, -1, 140, 700, 14, .88); boom(69, 3, (74, 27), 1.5, (("gong", 0, W(d=4, r=.72)), ("thunder_a", -4, W(d=2, r=.7)), ("gate", -1, W(r=.55))), .1, wet=.45); grains("metal_a metal_b sword_clash brick", 71, 88, 14, -9, (.6, 1.), .6)

# ---- Dawnbreaker: brass sunlight, feathers, warm voices
@move("hall", .9, (10, 31), "Feathers close")
def dawn_aegis_of_morning():
    for i, t in enumerate((1, 4, 7)): m.put(c("wing_b", (.1, .85, 1.6)[i], .6, 1.1 + .1 * i), t, -5, .3)
    choir(0, 36, -7, .84, .4, notes=(1, 1.5)); breath(0, 10, -9, 220, 1300)
    boom(10, 0, (96, 44), .7, (("sword_ring", -1, W(r=.8)), ("wing_a", 0, W(r=.75)), ("bowl_high", -6, W(r=.7, d=2.5))), .35); air(14, -6, 1500, 350, 13, .2); shimmer(523, 10, 31, 9, -15, "light", .9, 0)
    boom(31, -4, (90, 50), .5, (("wing_a", 0, W(r=1.)), ("flock", -3, W(r=.8, d=1.2))), .5, thud=None); bed("flock", 31, 44, -6, .2, 1.1)
@move("vault", 1.2, (15, 32, 42), "Sun rises")
def dawn_eternal_daybreak():
    choir(0, 58, -3, .75, .45, notes=(1, 1.26, 1.5)); breath(0, 15, -6, 120, 1100, "torch"); hum(131, 0, 44, -9, "bowl_low", .4)
    boom(15, 1, (72, 36), 1.3, (("gong", 1, W(d=5, r=.9)), ("fire_whoosh", -1, W(r=.7))), .3, wet=.45); shimmer(523, 14, 44, 12, -14, "light", .8, 0)
    for t in (18, 32): air(t + 4, -9, 1500, 300, 12, .35, "torch"); boom(t, -5 if t == 18 else 4, (86, 44), .7, (("bowl_high", 0, W(r=.84, d=2.2)), ("tree_hit", -1, W(r=.9)), ("fire_whoosh", -3, W(r=1.))), .7 if t == 18 else .3, thud=-3)
    boom(42, 1, (90, 40), .7, (("shatter", -4, W(r=.6, low=5500)), ("sword_ring", 0, W(r=.7)), ("fire_whoosh", -3, {})), .4); grains("glass_b shatter metal_b", 43, 57, 10, -13, (.5, .9), .6, low=6000)
@move("hall", 1., (20, 30), "Sun blade falls")
def dawn_judgement_beam():
    m.put(c("sword_draw", 0, 1.5, .6, low=8000), 0, -7, .5); breath(0, 14, -4, 150, 1600, "torch"); choir(0, 40, -8, .89, .45, notes=(1, 1.5)); shimmer(587, 2, 14, 8, -14)
    air(18.6, 0, 250, 1400, 12, .85, "torch"); boom(20, 3, (90, 30), 1.2, (("thunder_b", -2, W(d=1.6, r=.9)), ("sword_ring", 0, W(r=.6)), ("fire_hit", 1, W(r=.8))), .1); bed("torch", 20, 38, -8, .1, .9, low=5000); air(25, -7, 2000, 500, 14, .2)
    boom(30, 0, (90, 45), .5, (("fire_whoosh", 1, W(r=.8)), ("shatter", -5, W(r=.55, low=5000)), ("thump_a", 0, W(r=.8))), .3); air(33, -6, 400, 1500, 14, .4, "torch")
    for i in range(7): m.put(tone("glass_b", 587 * SCALE["light"][i % 6], low=6000, d=.8), 32 + i * 2.6, -10 - i * .5, .7)

# ---- Ember Archmage: lava, basalt, the phoenix
@move("cave", 1.2, (18, 40, 60, 80), "Caldera breaks open")
def ember_caldera_throne():
    rumble(0, 100, -3, .3, .65); bed("grind", 0, 18, -5, .8, .55, low=2600)
    for i in range(7): m.strike(c(("brick", "thump_a", "slide")[i % 3], r=.55 + .04 * i), 2 + i * 2.2, -6, .35)
    breath(4, 18, -6, 90, 500, "fire_bush"); boom(18, 2, (74, 27), 1.6, (("fire_hit", 1, W(r=.55)), ("tree_hit", 0, W(r=.6)), ("stones", -2, W(d=2, r=.7))), .15); bed("fire_bush", 18, 92, -2, .3, .55); bed("torch", 18, 84, -10, .3, .45, low=1800)
    choir(18, 90, -13, .42, .4, low=900)
    for i, t in enumerate((40, 60)): boom(t, -2, (70, 30), 1.1, (("fire_whoosh", 1, W(r=.75 - .06 * i)), ("thump_b", 0, W(r=.6))), .55); grains("drop splash", t + 1, t + 12, 6, -12, (.35, .6), .8, low=1800)
    grains("fire_hit", 24, 78, 7, -9, (.9, 1.4), 1, d=.5); boom(80, -3, (80, 32), 1., (("stones", 1, W(d=2.4, r=.75)), ("tree_hit", -2, W(r=.8))), .5); grains("brick slide thump_a", 82, 98, 12, -9, (.6, 1.), .8); air(84, -8, 1800, 300, 16, .1, "torch")
@move("small", .9, (18, 38), "Fire crown closes")
def ember_cinder_ward():
    breath(0, 18, -6, 250, 1700, "torch", 1.4); hum(233, 0, 38, -10, "glass_rub", .5, (1, 1.2))
    for i in range(6): m.put(c("fire_hit", 0, .4, 1.6 - .1 * i), i * 1.5, -11 + i * .5, .3)
    boom(18, -2, (92, 46), .8, (("sword_ring", 0, W(r=.75)), ("fire_whoosh", 0, W(r=1.1))), .4); bed("fire_bush", 14, 40, -3, .4, 1.1); bed("torch", 18, 38, -9, .7, .8, low=4000)
    for t in (22, 26, 30, 34): m.put(c("swing_a", r=.9), t - 4, -11, .4)
    back("fire_hit", 38, -8, r=.9); boom(38, 2, (100, 36), .8, (("fire_hit", 2, W(r=.95)), ("wing_a", -2, W(r=.7)), ("sword_clash", -7, W(r=.8)))); air(41, -5, 1600, 300, 11, .25, "torch"); grains("crackle fire_hit", 40, 51, 8, -13, (.9, 1.4), .6)
@move("cave", 1.2, (34,), "Phoenix dives")
def ember_great_phoenix_dive():
    breath(0, 18, -6, 150, 1300, "torch"); choir(0, 34, -8, .795, .85, notes=(1, 1.2, 1.5)); m.strike(c("wing_a", r=.5), 7, -2); m.strike(c("wing_a", r=.55), 15, 0); x = c("howl", .1, 1.6, 2.3, low=6500); m.put(x * curve(len(x), (0, 0), (.2, 1), (1, 0)), 16, -9, .7)
    air(32, 0, 200, 1500, 20, .86, "torch", width=1.8); bed("fire_bush", 16, 36, -4, .9, 1.)
    for t in (20, 23.5, 26.5, 29, 31): m.put(c("fire_whoosh", .05, .6, 1.3), t, -8, .3)
    boom(34, 3, (88, 26), 1.7, (("fire_hit", 2, W(r=.6)), ("thunder_a", -3, W(d=2.5, r=.75)), ("tree_hit", -2, W(r=.7))), .08); bed("fire_bush", 34, 60, 0, .1, .8); m.strike(c("wing_a", r=.45), 39, -4); air(40, -7, 1200, 250, 18, .2, "torch"); grains("brick crackle", 40, 58, 9, -12, (.7, 1.1), .7)

# ---- Fenrir: broken chains, storm, wolf
@move("open", .9, (8, 18), "Wolf leaps")
def gleipnir_hunt_leap():
    m.put(c("chain_b", 0, .5, .8), 0, -7); m.put(c("creak_a", 0, .5, .5), 1, -10); x = c("tiger", .1, .55, .62, low=1800); m.put(x, 0, -8, .3)
    boom(8, -2, (110, 50), .5, (("chain_a", 1, W(r=.8)), ("gate", -3, W(r=1.2))), .3); air(12.5, -4, 250, 1000, 12, .5); m.put(c("chain_b", .1, .6, 1.1), 11, -9)
    boom(18, 2, (88, 32), 1., (("tree_hit", 0, W(r=.85)), ("chain_c", 0, W(s=.75, d=.8, r=.7)), ("slide", -3, W(r=.7))), .12)
    for t in (19, 20.6, 22.2): m.strike(c("sword_slide", .02, .4, .6, low=4500), t, -7, .3)
    grains("slide brick chain_b", 23, 38, 11, -9, (.7, 1.1), .7)
@move("open", 1.2, (16, 27, 34, 57), "Storm wolf howls")
def gleipnir_ragnarok_hunt():
    for i in range(11): m.strike(c(("chain_a", "chain_c")[i % 2], 0, .5, .65 + .03 * i, low=6000), .8 + i * 1.35, -9 + .3 * i, .3)
    bed("wind_howl", 0, 76, -4, .4, .8); rumble(0, 60, -5, .4)
    boom(16, 0, (78, 34), 1.1, (("thunder_far", 0, W(d=2.4, r=.8)), ("tiger", 1, W(s=0, d=1.5, r=.5, low=2600))), .25); x = src("howl")[int(.2 * SR):int(3.2 * SR)]; x = rate(x, .72); m.put(ends(x, .15, .8), 24, -5, .7); m.put(ends(rate(x, .75), .2, .8), 27, -10, .8)
    for i, t in enumerate((20, 27, 34, 41, 48, 55)): m.strike(c("arc", .3 + .5 * i, .3, .9, low=7000), t, -8, .4); boom(t, -5 + (i % 3), (92, 40), .7, ((("thunder_b", "thunder_a")[i % 2], 1, W(d=1.1, r=1.05 - .07 * (i % 3))),), .6, thud=-8); m.strike(c("ice_break", r=.8, low=7000), t + 1, -10, .4)
    boom(57, 4, (84, 30), 1.2, (("thunder_b", 1, W(d=2.2, r=.8)), ("chain_c", -2, W(s=.75, d=.8, r=.8)), ("tree_hit", 0, W(r=.8))), .15); grains("chain_a chain_b chain_c", 61, 78, 10, -9, (.7, 1.1), .7); air(63, -7, 900, 200, 20, .2, "wind_howl")
@move("open", 1., (15, 29), "Wolf breaks its chains")
def gleipnir_spectral_lunge():
    m.put(c("creak_c", 0, 1.2, .5), 0, -7); m.put(c("chain_b", 0, 1.5, .6), 0, -6); x = c("tiger", 0, 1.1, .5, low=1500); m.put(x, 0, -5, .3); m.put(c("creak_a", .7, .8, .6), 7, -7); rumble(0, 15, -8, .95)
    boom(15, 0, (110, 42), .7, (("chain_a", 2, W(r=.65)), ("gate", 0, W(r=.9)), ("bow_a", -4, W(r=.4))), .2)
    for i, t in enumerate((17.5, 19, 21.3, 22.8, 25, 26.4)): m.strike(c("thump_a", r=.6, low=700), t, -5 + .4 * i, .25)
    air(27.5, -2, 180, 900, 18, .86, "wind_howl"); boom(29, 2, (90, 32), 1., (("tiger", 1, W(s=.55, d=.7, r=.85, low=4000)), ("gate", 0, W(r=.7)), ("ice_break", -2, W(r=.6))), .1)
    boom(31.5, -5, (80, 40), .6, (("stones", 0, W(d=1.2, r=1.)),), 1); grains("chain_b chain_c ice_lake", 32, 47, 12, -9, (.7, 1.1), .7)

# ---- Gale Lancer: wind above all
@move("open", .8, (9,), "Wind horse charges")
def cavalry_charge():
    breath(0, 9, -3, 200, 1200, "wind_howl"); m.strike(c("wing_a", r=.8), 5, -6); boom(9, 0, (110, 45), .6, (("swing_b", 1, W(r=.6)), ("wing_a", 0, W(r=.9)), ("sword_ring", -8, W(r=1.1))), .25)
    for i in range(4):
        for j, q in enumerate((0, .9, 1.7)): m.strike(c("thump_a" if j % 2 else "thump_b", r=.95 + .1 * j, low=1500), 10 + i * 3.4 + q, -4 - j - max(0, i - 2) * 2, .25)
    m.put(c("gallop", 0, .75, 1.05), 9.5, -9); air(16, -2, 500, 1500, 16, .5, "wind"); air(24, -5, 1300, 300, 14, .15, "wind_howl"); grains("satin wing_b", 23, 33, 6, -10, (1.1, 1.5), .7)
@move("open", .8, (9,), "Wind bores forward")
def gale_spiral():
    air(6, -5, 200, 1000, 12, .75); m.put(c("sword_slide", 0, .7, .9, low=7000), 2, -11); boom(9, -1, (110, 45), .6, (("swing_a", 1, W(r=.7)), ("sword_ring", -4, W(r=.9))), .25)
    for i in range(9): air(9.5 + i * 1.75, -3 - .25 * i, 350 + 60 * i, 1000 + 150 * (i % 2), 3.6, .5, ("wind", "wind_howl")[i % 2], .2, 1.)      # each turn of the drill
    bed("wind_howl", 8, 30, -5, .4, 1.5); hum(220, 6, 27, -14, "glass_rub", .5); grains("foliage", 10, 26, 6, -12, (.9, 1.3)); air(27, -7, 1400, 250, 13, .15)
@move("open", 1., (17, 31), "Spear drops from the storm")
def tempest_impale():
    air(5, -3, 300, 1500, 8, .75); m.put(c("swing_a", r=1.), 1.5, -4); bed("wind_howl", 2, 32, -5, .5, .9); rumble(3, 17, -7, .9); air(15.8, 0, 250, 1700, 11, .86, "wind")
    boom(17, 3, (92, 30), 1.2, (("thunder_b", 0, W(d=1.7, r=.85)), ("tree_hit", 0, W(r=.75)), ("sword_ring", -3, W(r=.5))), .1); grains("slide stones", 18, 28, 9, -8, (.7, 1.1), .6)
    boom(31, -6, (90, 50), .5, (("wing_a", 0, W(r=.8)),), .6, thud=None); bed("flock", 31, 44, -8, .3, .9); air(35, -7, 900, 250, 15, .3)

# ---- Hollow Star: empty sky, glassy metal, deep pull
STAR = lambda t, hz, db: (m.put(tone("bowl_high", hz, d=1.6, low=6000), t, db, .8), m.put(tone("glass_b", hz * 2, d=.8, low=7000), t, db - 5, .8))
@move("vault", 1.3, (20, 40), "Galaxy cracks")
def hollow_galaxy_rain():
    hum(110, 0, 84, -5, "bowl_sing", .3, (1, 1.5, 2.25), low=2500); choir(0, 80, -9, .63, .3); breath(0, 20, -7, 110, 1100)
    boom(20, 2, (70, 28), 1.5, (("ice_break", 2, W(r=.5)), ("thunder_b", -3, W(d=2, r=.7)), ("shatter", -3, W(r=.5, low=6000))), .12); grains("ice_lake", 20, 27, 7, -7, (.4, .6))
    for k in range(9):
        t = 40 + 4.6 * k; hz = 440 * (1, 1.5, 1.125, 2, 1.333, 1.688, 1.5, 2.25, 1)[k]; air(t - 1, -11, 1800, 600, 8, .8, wet=.5); STAR(t, hz, -4); boom(t, -5 + (k in (0, 4, 8)) * 1.5, (90 - 3 * k, 40), .7, (("ice_break", -1, W(r=.75 + .05 * (k % 3), low=7000)),), .4, thud=-5)
    air(66, -9, 500, 150, 40, .3)
@move("vault", 1.1, (28, 35, 43, 51, 58), "Sky closes")
def hollow_firmament():
    bed("grind", 0, 28, -10, .8, .5, low=1500); hum(98, 0, 62, -5, "bowl_low", .5, (1, 1.2, 1.8)); breath(0, 28, -10, 90, 600)
    for i in range(12): STAR(2 + i * 2.1, 392 * (1, 1.2, 1.5, 1.8, 2, 1.5, 1.2, 2.4, 1.8, 2, 1.5, 3)[i], -11 + .3 * i)
    boom(28, 0, (72, 32), 1.2, (("door", 0, W(r=.6)), ("gong", -3, W(d=3, r=.8))), .3)
    for i, t in enumerate((35, 43, 51)): air(t - 1, -7, 900, 250, 10, .85); boom(t, -1, (84 - 6 * i, 34), .9, (("ice_rock", 1, W(r=.6)), ("shatter", -5, W(r=.6, low=5500)), ("thump_b", 0, W(r=.6))), .4); STAR(t + .5, 294 * (1, 1.2, 1.5)[i], -7)
    boom(58, -1, (80, 34), .9, (("ice_break", 0, W(r=.55)), ("door", -3, W(r=.8))), .4); grains("ice_lake shatter ice_rock", 59, 78, 14, -8, (.45, .8), .6, low=6500)
@move("cave", 1.3, (72,), "Black sun pulls")
def hollow_hollow_sun_pull():
    hum(73.4, 0, 74, -3, "bowl_low", .85, (1, 1.0667, 1.5), low=1200); breath(0, 26, -8, 80, 500, power=1.2); bed("wind_howl", 14, 72, -5, .9, .55, low=1800); choir(10, 72, -8, .4, .92, low=1000)
    for i, t in enumerate((24, 32, 39.5, 46, 52, 57, 61.5, 65)): back("swing_slow", t, -8 + .5 * i, r=.8 + .06 * i); m.put(sub(.55, 40, 62), t - 4, -10, .1)       # the pull breathes, faster and faster
    grains("slide stones brick", 22, 66, 24, -9, (.5, .9), 1.7, low=3000, swell=5); breath(58, 72, 0, 120, 1500, "wind", 2.4); back("cymbal_rev", 72, -5, r=.6); shimmer(294, 40, 71, 10, -14, "dark", 2)
    boom(72, 4, (66, 24), 2., (("thunder_a", 0, W(d=3, r=.6)), ("ice_break", -1, W(r=.45)), ("gong", -2, W(d=3.5, r=.5))), .04, wet=.45)
    air(76, -3, 1100, 120, 20, .15); grains("ice_lake shatter metal_b", 74, 94, 14, -9, (.45, .8), .5, low=6000)
@move("vault", .9, (12, 34), "Star plates stand")
def hollow_orbit_ring_ward():
    m.put(c("sword_slide", 0, 1.2, .5, low=5000), 0, -7, .5); air(8, -8, 200, 800, 15, .7)
    for i in range(6): m.strike(c("ice_rock", r=.8 - .03 * i), 2 + i * 1.6, -9 + .4 * i, .4)
    hum(165, 0, 38, -7, "bowl_sing", .5, (1, 1.5)); boom(12, 2, (82, 40), .8, (("door", 0, W(r=.9)), ("bowl_high", -3, W(r=.6, d=2.5))), .35)
    for i, t in enumerate((16, 20.5, 25, 29.5)): STAR(t, 330 * (1, 1.5, 1.2, 1.8)[i], -8); air(t, -11, 300, 900, 8, .5)
    back("swing_slow", 34, -5, r=1.2); boom(34, 1, (96, 38), .8, (("ice_break", 0, W(r=.7)), ("swing_b", 0, W(r=.5)), ("sword_clash", -6, W(r=.6)))); air(38, -5, 1200, 250, 13, .25); grains("ice_rock shatter", 37, 47, 7, -11, (.6, .9), .7, low=6000)

# ---- Last Bulwark: walls, iron, oak
@move("small", 1., (8, 13, 16, 24, 31), "Gate slams shut")
def bulwark_gate_of_judgement():
    bed("grind", 0, 8, -6, .8, .9, low=3500); m.put(c("creak_a", 0, .9, .55), 0, -7); rumble(0, 9, -7, .9)
    boom(8, 2, (88, 34), 1., (("door", 2, W(r=.85)), ("tree_hit", -2, W(r=.9))), .2); m.put(c("chain_b", 0, .5, .8), 8.8, -7, .3); boom(13, 3, (92, 40), .7, (("gate", 2, W(r=.75)), ("chain_c", -5, W(d=.5))), .6)
    boom(16, 3, (100, 50), .5, (("tree_hit", 1, W(r=1.15)), ("thump_b", 0, W(r=1.))), .7); m.put(c("ratchet", 0, .5, .8), 18, -8); boom(24, 1, (110, 60), .35, (("metal_b", 0, W(r=.5)), ("gate", -2, W(r=1.4))), .7, thud=-5)
    boom(31, -1, (86, 34), .8, (("tree_hit", 1, W(r=.8)), ("stones", -1, W(d=1.4, r=.85))), .4); m.strike(c("gate", r=.8), 36, -4); grains("brick slide thump_a metal_b", 33, 45, 10, -9, (.6, 1.), .7)
@move("cave", 1.1, (22,), "Shield wall shakes earth")
def bulwark_sigil_shockwave():
    choir(0, 24, -8, .5, .9, low=1500, notes=(1, 1.5)); bed("grind", 0, 18, -6, .8, .6, low=2000); hum(98, 0, 22, -7, "bowl_low", .9); m.put(c("sword_draw", 0, 1.4, .5, low=6000), 5, -9, .5); air(20.8, -3, 160, 800, 8, .85)
    boom(22, 4, (76, 24), 1.8, (("gate", 0, W(r=.5)), ("thunder_a", 0, W(d=2.6, r=.75)), ("tree_hit", 0, W(r=.6))), .06)
    for i in range(8): m.strike(c(("stones", "tree_hit", "brick")[i % 3], 0, .7, .75 + .05 * (i % 4), low=5000), 23.5 + i * 1.7, -5 - .7 * i, .4)
    bed("stones", 22, 42, -4, .3, .65, low=3500); m.strike(c("sword_clash", r=.5), 30, -8); m.strike(c("gate", r=.7), 31.5, -7); grains("brick slide", 38, 50, 8, -13, (.6, .9), .8)
@move("cave", 1.1, (17, 21, 48), "Fortress rises")
def bulwark_fortress_stands():
    bed("grind", 0, 26, -3, .55, .7, low=3000); rumble(0, 28, -4, .6); hum(131, 6, 52, -10, "bowl_sing", .4, (1, 1.5), low=2000)
    for i, t in enumerate((8, 9.8, 11.6, 13.4, 15.2)): m.strike(c(("brick", "thump_a", "thump_b")[i % 3], r=.6 + .03 * i), t, -6 - 1.5 * i, .4); m.strike(c("stones", .2 * i, .5, .8, low=4000), t, -9)
    boom(17, 2, (84, 34), 1., (("tree_hit", 2, W(r=.75)), ("door", 0, W(r=.8))), .3); boom(21, 5, (76, 28), 1.3, (("door", 1, W(r=.55)), ("gate", -4, W(r=.5)), ("brick", 0, W(r=.6))), .5)
    m.strike(c("wing_a", r=.6), 26, -6); bed("satin", 25, 46, -13, .4, .7); choir(20, 52, -9, .56, .4, low=1500)
    boom(48, 0, (80, 30), 1.2, (("stones", 2, W(d=3, r=.75)), ("tree_hit", 0, W(r=.7))), .3); grains("brick thump_a stones", 50, 63, 14, -6, (.55, .95), .8)
@move("small", .9, (14, 31), "Shields burst")
def bulwark_tide_breaker():
    for i, t in enumerate((1.5, 3.4, 5.2, 6.8, 8.2, 9.6)): m.put(c("arrow_c", r=.8), t - 4, -10, .2); m.strike(c(("arrow_wood", "sword_clash", "gate")[i % 3], 0, .5, .8 + .05 * i), t, -5, .25); m.strike(c("thump_b", r=1., low=1500), t, -8)
    breath(4, 14, -6, 130, 900); m.put(c("creak_c", 0, .5, .6), 10, -7); boom(14, 3, (92, 30), 1.1, (("door", 1, W(r=.9)), ("sword_ring", -1, W(r=.55)), ("collapse", -2, W(d=1.4, r=1.1))), .1); air(17, -3, 1200, 250, 11, .25); rumble(14, 30, -5, .2)
    for i in range(6): m.strike(c(("tree_hit", "sword_clash", "brick")[i % 3], 0, .5, .9 + .06 * i), 17 + i * 1.6, -7 - .5 * i, .3)
    boom(31, -5, (90, 45), .5, (("gate", 0, W(r=1.)), ("sword_clash", -3, W(r=.7))), .7); grains("metal_a metal_b brick", 32, 41, 7, -10, (.6, 1.), .8)

# ---- Moonblade: a quick blade, night air
@move("hall", .8, (8, 12), "Blade dashes")
def eclipse_step():
    hum(247, 0, 9, -8, "glass_rub", .9, (1, 1.2)); breath(0, 8, -5, 250, 1800); m.strike(c("sword_slide", 0, .7, .9, low=8000), 2, -10)
    boom(8, -1, (120, 50), .5, (("swing_a", 2, W(r=.8)), ("cloth", -3, W(r=.8))), .3, thud=-8)
    for i, t in enumerate((9, 10, 11)): m.put(c("sword_draw", .02, .3, 1.2 + .12 * i, low=9000), t - 1, -7, .4)
    boom(12, 1, (100, 42), .6, (("sword_draw", 1, W(r=.95, d=1.4, low=9000)), ("thump_a", 0, W(r=.9)), ("swing_b", -3, {})), .5); air(16, -8, 1500, 350, 12, .2); shimmer(494, 13, 28, 9, -12, "minor", .7, 0)
@move("vault", 1.2, (29,), "The moon turns to blood")
def lunar_eclipse():
    hum(123.5, 0, 30, -4, "bowl_low", .9, (1, 1.2)); choir(0, 29, -6, .56, .9, low=2000, notes=(1, 1.189)); breath(0, 21, -8, 700, 130, power=.9); m.put(c("grind", 0, 1.1, .45, low=900), 4, -10); bed("torch", 0, 20, -12, .3, .6, low=1800)
    m.strike(c("gong", 0, 3, .55), 21, -9, .5); back("cymbal_rev", 28.6, -12, r=.8)
    boom(29, 5, (84, 26), 1.6, (("tree_hit", 1, W(r=.8)), ("shatter", 0, W(r=.45, low=6500)), ("ice_break", 1, W(r=.6)), ("thunder_b", 0, W(d=2, r=.8))), .05)
    for i, t in enumerate((34, 36.5, 39, 41.5, 44)): m.strike(tone("bowl_high", 494 * (1, 1.2, 1.5, .9, 1.2)[i], d=1.5, low=6000), t, -7 - i, .7); m.strike(c("ice_rock", r=.9), t, -10 - i, .4)
    air(33, -5, 1200, 200, 16, .2)
@move("hall", 1., (8, 24), "Moon petals open")
def moonlit_waltz():
    hum(185, 0, 30, -7, "glass_rub", .4, (1, 1.5)); breath(0, 8, -7, 250, 1200); boom(8, -3, (84, 44), .7, (("bowl_high", 0, W(r=.55, d=2.5)), ("wing_a", -1, W(r=.8))), .4, thud=-6)
    for i in range(6): air(9.5 + i * 2.4, -5, 400, 1500 + 200 * (i % 2), 4.5, .5, "wind", .35); m.put(c("sword_slide", .02, .35, 1. + .1 * (i % 2), low=8000), 8.5 + i * 2.4, -10, .5)
    shimmer(740, 9, 30, 12, -13, "minor", 1, 2); boom(24, 1, (96, 38), .8, (("sword_ring", 0, W(r=.75)), ("swing_b", 1, W(r=.55)), ("cloth", -2, W(r=.7)))); air(27, -5, 1500, 300, 12, .25); grains("satin cloth glass_b", 27, 39, 10, -11, (.9, 1.4), .7)

# ---- Stonehide: rock, clay, canyon
@move("cave", 1.1, (16, 27), "Canyon ledge falls")
def avalanche_fall():
    for i in range(8): m.strike(c(("brick", "thump_a", "thump_b", "slide")[i % 4], r=.95 - .05 * i), .8 + i * 1.3, -8 + .4 * i, .35)
    bed("grind", 0, 12, -5, .8, .8, low=3000); rumble(2, 17, -5, .95); air(15, -4, 130, 600, 7, .85)
    boom(16, 4, (80, 25), 1.5, (("tree_hit", 0, W(r=.55)), ("stones", 1, W(d=2.4, r=.75)), ("thunder_a", -4, W(d=1.6, r=.6))), .08)
    for i, t in enumerate((18, 19.6, 21.2, 22.8, 24)): boom(t, -4, (88, 40), .5, ((("brick", "tree_hit")[i % 2], 0, W(r=.65 + .06 * i)),), 1, thud=-1)
    boom(27, 4, (84, 38), .7, (("ice_break", 0, W(r=.5, low=4500)), ("tree_hit", 0, W(r=.7)), ("brick", 0, W(r=.6))), .3); bed("stones", 26, 46, -3, .15, .7, power=1.6); grains("slide brick", 30, 45, 9, -10, (.6, 1.), .7)
@move("cave", .9, (8, 17), "Ground splits")
def fault_line():
    grains("slide brick", 0, 8, 7, -13, (1., 1.5), 1.3); bed("grind", 0, 9, -7, .9, .5, low=1500); rumble(0, 28, -3, .4, .75)
    boom(8, 0, (96, 36), .9, (("ice_break", 0, W(r=.42, low=4000)), ("tree_hit", 0, W(r=.75))), .25)
    for i in range(6): m.strike(c(("brick", "ice_break", "stones")[i % 3], 0, .5, (.7, .45, .9)[i % 3] + .03 * i, low=4500), 9.4 + i * 1.25, -5 + .3 * i, .35)
    boom(17, 3, (84, 28), 1.2, (("tree_hit", 1, W(r=.6)), ("stones", 0, W(d=1.8, r=.8)), ("brick", 0, W(r=.6))), .3); bed("stones", 18, 34, -5, .15, .8); grains("slide brick thump_b", 20, 33, 8, -10, (.7, 1.), .7)
@move("small", 1., (4, 27), "Standing stones rise")
def monolith_stance():
    air(3, -6, 200, 700, 6, .8); boom(4, 2, (90, 32), 1., (("gate", -3, W(r=.7)), ("brick", 1, W(r=.55)), ("tree_hit", -2, W(r=.8))), .4); bed("grind", 4, 24, 0, .5, .65, low=3000); rumble(4, 26, -5, .4)
    for i, t in enumerate((8, 11, 14, 17, 20)): m.strike(c(("thump_a", "brick")[i % 2], r=.55 + .04 * i), t, -4, .4); m.strike(c("stones", .3 * i, .6, .75, low=3000), t - .5, -9)
    hum(110, 10, 30, -9, "bowl_low", .5); boom(27, 0, (84, 34), .9, (("stones", 1, W(d=2, r=.8)), ("tree_hit", -1, W(r=.85))), .4)
    for i, t in enumerate((30, 33, 36)): m.strike(c("brick", r=.7 + .06 * i), t, -5 - i, .4); m.strike(c("thump_b", r=.7), t, -7 - i, .4)

# ---- Veil-Dancer Empress: silk, petals, pearls, moonlight
@move("vault", 1.3, (17, 78), "Palace of veils rises")
def veil_palace_garden():
    choir(0, 92, -4, 1., .4, notes=(1, 1.5)); hum(220, 4, 84, -10, "glass_rub", .5, (1, 1.2, 1.5)); bed("grind", 1, 19, -12, .7, .8, low=1800); breath(0, 17, -8, 160, 1000)
    for i in range(6): t = 4 + i * 2.2; m.put(c("satin", .3 * i, .7, .85), t, -7, .4); m.strike(tone("glass_b", 440 * SCALE["minor"][i], d=1.2, low=6000), t + 2, -10, .8)
    boom(17, -1, (76, 38), 1.2, (("bowl_high", 0, W(r=.62, d=4)), ("wing_a", 0, W(r=.6))), .4, thud=-4, wet=.5)
    for i, t in enumerate((26, 36, 46, 57, 67)): m.put(c("satin", .35 * i, 1., .7), t - 6, -6, .4); air(t, -10, 250, 800, 18, .5); m.put(tone("cave_drop", 880 * (1, 1.2, 1.5, .9, 1.35)[i], d=1.2), t + 2, -12, .8)
    shimmer(880, 14, 80, 18, -15, "minor", 1, 0); boom(78, -1, (80, 36), .9, (("tree_hit", -4, W(r=1.)), ("cloth", 1, W(r=.6)), ("stones", -5, W(d=1.4, r=1.1, low=4000))), .4); bed("satin", 78, 99, -4, .4, 1.); bed("flock", 80, 99, -11, .5, 1.3); air(86, -7, 400, 1300, 22, .5)
@move("vault", 1.2, (14, 35, 46, 57), "Petal arrows rain")
def veil_petal_arrow_rain():
    m.put(c("creak_c", 0, 1., .9), 1, -9, .2); hum(247, 0, 14, -7, "glass_rub", .95, (1, 1.5)); breath(0, 13, -8, 250, 1500)
    boom(14, 0, (110, 50), .5, (("bow_b", 2, {}), ("bow_a", 0, W(r=.85)), ("arrow_c", -2, {})), .25); air(17, -4, 800, 2200, 9, .4, wet=.5); choir(20, 72, -5, 1.122, .35, notes=(1, 1.5)); m.strike(tone("bowl_high", 494, d=4, low=6000), 21, -4, .8)
    for w, t in enumerate((35, 46, 57)):
        air(t - 1, -4, 1900, 700, 12, .8, "wind", .4)
        for i in range(8): m.put(c(("arrow_b", "arrow_c")[i % 2], r=rng.uniform(.9, 1.3)), t - 7 + i * .75, -11, .4)
        boom(t, -2, (98, 46), .6, (("arrow_wood", 1, W(r=.8)), ("cloth", 0, W(r=.8)), ("bowl_high", -6, W(r=(.9, 1., .8)[w], d=1.5, low=5000))), .4, thud=-4)
        for i in range(6): m.strike(c("arrow_wood", 0, .4, rng.uniform(.9, 1.4), low=6000), t + .5 + i * .45, -9 - .4 * i, .4)
        shimmer(988, t + 1, t + 9, 5, -13, "minor", .7, 0)
    bed("satin", 60, 83, -10, .4, 1.); air(70, -10, 900, 300, 24, .4)
@move("vault", 1.1, (13, 54), "Veil of light unfolds")
def veil_veil_of_light():
    bed("satin", 0, 13, -5, .7, .8); choir(0, 62, -3, 1.26, .4, notes=(1, 1.5)); breath(0, 13, -6, 200, 1400); hum(277, 0, 58, -10, "bowl_sing", .4, (1, 1.5))
    boom(13, -1, (78, 40), 1.1, (("bowl_high", 1, W(r=.7, d=4, low=6000)), ("wing_a", 0, W(r=.55)), ("cloth", -2, W(r=.6))), .35, thud=-6, wet=.5)
    for i in range(6): m.put(tone("glass_b", 554 * SCALE["light"][i + 1], d=1.4, low=6000, a=.015), 16 + i * 3, -8, .9)
    m.put(c("satin", .4, 1.2, .75), 22, -7, .4); m.strike(tone("bowl_high", 831, d=2.5, low=6000), 32, -8, .8); shimmer(1108, 14, 54, 14, -16, "light", 1, 0); air(40, -11, 250, 700, 26, .5)
    boom(54, -4, (84, 46), .6, (("cloth", 0, W(r=.7)), ("bowl_high", -4, W(r=.94, d=2))), .5, thud=None); bed("satin", 54, 69, -5, .35, 1.1); air(59, -8, 500, 1500, 15, .4)
@move("hall", .8, (9, 23), "Veil slips away")
def veil_veil_step():
    m.put(c("satin", .2, .55, 1.), 0, -4, .3); hum(311, 0, 12, -10, "glass_rub", .8); breath(0, 9, -7, 250, 1500); boom(9, -2, (110, 52), .5, (("cloth", 2, W(r=.9)), ("swing_a", 0, W(r=1.))), .35, thud=-10); air(12, -2, 500, 1900, 9, .4)
    m.strike(c("cloth", r=.7), 15, -3, .4); shimmer(622, 9, 24, 8, -13, "minor", .8, 0)
    for t, r in ((18.5, 1.4), (20.5, 1.25)): m.strike(c("cloth", r=r), t, -7, .4)
    boom(23, -1, (105, 55), .4, (("cloth", 0, W(r=1.)), ("creak_c", -3, W(d=.3, r=1.4))), .6, thud=-6); m.put(c("satin", .8, 1.3, .8), 20, -8, .4); m.put(tone("glass_a", 1245, d=1, low=6500), 28, -11, .8)

# ---- Void Fletcher: dark stars, threads, torn night
@move("vault", .9, (19, 36), "Star arrows fly")
def cosmic_barrage():
    hum(147, 0, 34, -7, "bowl_sing", .4, (1, 1.2), low=3000); m.put(c("creak_c", .1, .8, .8), 2, -9); breath(0, 13, -7, 140, 1200)
    for i in range(8): m.put(tone("glass_a", 587 * SCALE["dark"][i % 7], d=.6, low=6000), 1 + i * 1.4, -12, .7)
    for i in range(8):
        t = 13 + i * 1.6; m.strike(c(("bow_b", "bow_a")[i % 2], r=1.1 - .02 * i), t, -5, .25); m.put(c(("arrow_b", "arrow_c")[i % 2], r=.75), t, -6, .4)
        boom(t + 6, -3, (108 - 3 * i, 46), .5, (("arrow_wood", 0, W(r=.6)), ("ice_rock", -2, W(r=.7))), .8 if i else .4, thud=-5)
    boom(36, -4, (90, 45), .6, (("shatter", 0, W(r=.6, low=5500)), ("bow_a", -2, W(r=.5))), .5); grains("shatter ice_rock glass_a", 37, 45, 6, -11, (.6, .9), .8, low=6000)
@move("cave", 1.2, (24, 33, 38, 43, 48, 53), "Dark meteors fall")
def meteor_constellation():
    for i in range(7): STAR(1.5 + i * 2, 220 * (1, 1.5, 1.8, 2, 2.4, 3, 1.2)[i], -8 + .3 * i)
    hum(110, 0, 56, -6, "bowl_low", .4, (1, 1.2)); m.put(c("creak_a", 0, 2, .45), 9, -5, .3); breath(6, 24, -7, 90, 700)
    boom(24, 0, (120, 42), .8, (("bow_b", 2, W(r=.55)), ("sword_ring", -5, W(r=.4))), .2)
    for i, t in enumerate((33, 38, 43, 48, 53)): air(t - 1.8, -9, 1300 - 120 * i, 300, 7, .86, ("wind", "torch")[i % 2], width=1.6); boom(t, 2 + .6 * i, (88 - 4 * i, 30), .6, ((("tree_hit", "brick")[i % 2], 1, W(r=.6 + .03 * i)), ("stones", -5, W(d=.6, r=.8)), ("fire_hit", -4, W(r=.6, low=2500))), .3)
    grains("brick slide ice_rock", 56, 75, 13, -8, (.55, .9), .8); m.strike(c("stones", 0, 2, .7), 58, -5); air(62, -10, 500, 150, 24, .3)
@move("vault", .8, (9, 14), "Night tears open")
def rift_step():
    m.put(c("satin", .2, .6, .5), 0, -9, .4); air(5, -3, 500, 110, 11, .6, "wind", .5); m.put(c("cave_drop", 0, .8, .35), 1, -6, .6); choir(0, 12, -8, .47, .85, low=1500); back("cymbal_rev", 9, -9, r=1.); breath(0, 9, -5, 100, 900)
    boom(9, 0, (70, 120), .4, (("cloth", 1, W(r=.55)), ("swing_a", 1, W(r=.65))), .15, thud=None); m.put(c("arrow_b", r=.6), 9.5, -3, .5); air(11.5, -3, 400, 1800, 6, .5)
    boom(14, 1, (96, 38), .8, (("ice_break", 0, W(r=.55, low=7000)), ("thump_a", 1, W(r=.7)), ("satin", -3, W(s=1.2, d=.5, r=.8))), .4); grains("ice_rock shatter glass_b", 16, 26, 8, -10, (.6, .9), .7, low=6000)

# ---- War-Doll Seraph: porcelain, cathedral glass, a blue core
@move("vault", 1.2, (20, 39), "Great glaive falls")
def annihilation_glaive():
    choir(0, 44, -5, .707, .42, notes=(1, 1.5, 2)); m.put(c("sword_draw", 0, 1.4, .55, low=8000), 0, -7, .5); bed("arc", 3, 15, -15, .9, .6, low=3000)
    for i, t in enumerate((3, 7, 11)): m.strike(c("metal_a", r=.55 + .08 * i, low=6000), t, -7, .5)
    air(18.7, 0, 180, 1100, 11, .86, width=1.7); boom(20, 3, (80, 27), 1.4, (("gate", 0, W(r=.55)), ("sword_ring", 1, W(r=.5)), ("thunder_b", -2, W(d=1.8, r=.8))), .08)
    for i in range(5): t = 22 + i * 3.3; m.strike(tone("bell", 294 * (1, 1.125, 1.333, 1.5, 2)[i], d=2.5, low=5000), t, -5, .7); m.strike(c("door", 0, .6, 1. + .06 * i), t, -8, .4)
    for i in range(5): boom(39 + i * 2.4, 3 - 1.5 * i, (92, 45), .5, (("shatter", 1, W(r=.95 - .06 * i, low=8000)), ("brick", -3, W(r=.8))), .5, thud=-6)
    grains("shatter glass_b", 41, 57, 10, -12, (.7, 1.1), .7, low=7000)
@move("hall", 1., (12, 30), "Lance fires")
def judgement_lance():
    bed("arc", 0, 13, -12, .95, .7, low=4000); hum(220, 0, 14, -5, "bowl_sing", .97, (1, 1.5)); breath(0, 12, -4, 180, 2000, power=2.2)
    for i in range(6): m.strike(c("metal_b", 0, .3, .7 + .06 * i, low=6500), 1.5 + i * 1.5, -9, .4)
    boom(12, 2, (130, 40), .8, (("thunder_b", -1, W(d=1, r=1.15)), ("swing_b", 1, W(r=.6)), ("arc", -6, W(d=.5, r=.8, low=5000))), .08); air(17, -2, 1700, 500, 20, .2)
    for i, t in enumerate((16.5, 21, 25.5)): m.strike(tone("bowl_high", 440 * (1, 1.25, 1.5)[i], d=1.8, low=6000), t, -6, .7)
    boom(30, 2, (92, 34), 1., (("shatter", 0, W(r=.7, low=7500)), ("gate", 0, W(r=.8)), ("ice_rock", 0, W(r=.6))), .2); shimmer(880, 31, 43, 7, -12, "light", .7, 0); grains("shatter metal_a", 32, 43, 6, -11, (.7, 1.), .7)
@move("hall", .8, (10, 20), "Steel wings dive")
def wing_dive():
    m.strike(c("wing_a", r=.65), 4, 0, .3); m.strike(c("sword_slide", 0, .5, .8, low=7000), 4.5, -8, .4); choir(0, 22, -11, .944, .6); m.strike(c("wing_a", r=.75), 8.5, -3)
    boom(10, 0, (115, 48), .5, (("door", 0, W(r=1.2)), ("sword_ring", -4, W(r=1.))), .3); air(17, 0, 300, 1800, 16, .72, "wind", width=1.6); bed("arc", 9, 21, -16, .7, .8, low=4000)
    boom(20, 1, (98, 40), .8, (("wing_a", 2, W(r=.5)), ("gate", -4, W(r=.9))), .25); m.strike(c("wing_a", r=.6), 25, -5); bed("flock", 21, 34, -8, .3, .9); grains("shatter metal_a", 22, 32, 6, -13, (.8, 1.2), .7)

# ---- Winterfang: ice, breath, wolves
@move("open", .9, (18, 27), "Ice paw lands")
def winter_hoarfrost_leap():
    grains("ice_lake", 0, 8, 6, -8, (.8, 1.2)); breath(0, 8, -6, 150, 900, "wind_howl"); m.strike(c("swing_b", r=.7), 8, -1); m.strike(c("ice_crack", 0, .3, .7), 8, -5)
    for i, t in enumerate((10, 11.5, 13)): m.put(c("sword_slide", .02, .4, 1.1 + .1 * i, low=8000), t, -10, .4)
    air(16.6, -2, 250, 1200, 11, .85, "wind_howl"); boom(18, 3, (90, 31), 1.1, (("ice_rock", 2, W(r=.6)), ("ice_break", 0, W(r=.6)), ("tree_hit", 0, W(r=.75))), .1); grains("ice_lake ice_crack", 19, 25, 5, -9, (.5, .8), .6); boom(27, -2, (96, 44), .5, (("thump_a", 0, W(r=.8)),), .3)
    for i in range(5): m.strike(c(("ice_break", "ice_rock", "shatter")[i % 3], r=.8 + .05 * i, low=7500), 27 + i * 2.1, -1 - 1.2 * i, .4)
@move("cave", 1., (23, 29), "Ice maw bites")
def winter_maw_bite():
    rumble(0, 22, -5, .8); bed("ice_lake", 0, 19, -5, .7, .55, low=5000); x = c("tiger", 0, 1.6, .42, low=1700); m.put(x * curve(len(x), (0, 0), (.6, 1), (1, .1)), 2, -3, .4); breath(2, 21, -6, 110, 700, "wind_howl")
    for i in range(6): m.strike(c("ice_rock", r=.75 - .03 * i), 1.5 + i * 2.2, -8 + .3 * i, .4)
    air(21.6, -3, 200, 800, 8, .85); boom(23, 4, (86, 28), 1.2, (("ice_break", 2, W(r=.5)), ("gate", -2, W(r=.55)), ("tiger", 0, W(s=.55, d=.7, r=.65, low=3500))), .08)
    boom(29, 3, (88, 40), .7, (("shatter", 1, W(r=.55, low=6000)), ("ice_break", 0, W(r=.7))), .5); grains("ice_lake ice_rock shatter", 30, 45, 13, -8, (.5, .9), .6, low=7000)
@move("open", 1.2, (12, 64), "Winter pack hunts")
def winter_white_hunt():
    for i in range(8): m.strike(c(("ice_rock", "ice_crack", "ice_break")[i % 3], 0, .5, .8 - .03 * i), .8 + i * 1.35, -7 + .3 * i, .35)
    bed("wind_howl", 0, 78, -2, .4, 1.1); hum(175, 4, 70, -13, "glass_rub", .5, (1, 1.2)); boom(12, 0, (80, 34), 1.1, (("ice_break", 1, W(r=.45)), ("gate", -5, W(r=.5))), .3); y = src("howl")
    for t, r, g, s in ((14, 1.05, -4, .2), (24, .88, -7, .5), (33, 1.18, -8, .3)): x = rate(y[int(s * SR):int((s + 2.6) * SR)], r); m.put(ends(x, .12, .9), t, g, .8)
    for i in range(13): t = 17 + i * 3.4; [m.strike(c(("thump_a", "thump_b")[j % 2], r=1.15 + .1 * j, low=1300), t + q, -8 - 1.5 * j + 2 * np.sin(i), .3) for j, q in enumerate((0, .8, 1.5))]
    for t in (40, 52): x = c("tiger", .3, .8, .7, low=2200); m.put(x, t, -7, .4)
    grains("ice_lake", 14, 62, 9, -11, (.7, 1.1)); breath(54, 64, -5, 150, 900, "wind_howl"); boom(64, 2, (88, 32), 1., (("ice_break", 1, W(r=.6)), ("shatter", -1, W(r=.7, low=7500)), ("tree_hit", -2, W(r=.9))), .2); grains("ice_lake ice_rock shatter", 65, 79, 13, -8, (.6, 1.), .6, low=7500)

# ---- The five great moves
@move("cave", 1.4, (7.5, 43), "World-Tree grows")
def wtree_the_tree_still_stands():
    # the shield is lifted, light runs out of the grass into it
    bed("foliage", 0, 7, -9, .7, .9); breath(0, 7, -5, 160, 900); m.put(c("creak_c", 0, .5, .7), 1, -10); hum(110, 0, 66, -7, "bowl_low", .45, (1, 1.5))
    # it bites: wood on earth, and roots run out
    boom(7.5, 3, (84, 28), 1.5, (("tree_hit", 1, W(r=.65)), ("door", 0, W(r=.6)), ("gong", -6, W(d=4, r=.6))), .12, wet=.4); m.duck(7.5, 1)
    for i in range(7): m.strike(c(("slide", "brick", "thump_a")[i % 3], r=.65 + .04 * (i % 4)), 9 + i * 1.5, -9 - .3 * i, .35)
    # the trunk climbs (11 to 28): slow, big creaks under a voice, sap ringing
    for t, n, s, r, g in ((10, "creak_a", 0, .34, -2), (14, "creak_c", 0, .42, -4), (18, "creak_a", .9, .38, -3), (22, "creak_b", 0, .4, -4), (25, "creak_c", .9, .5, -6)): m.put(c(n, s, 1., r, low=5000), t, g, .4)
    rumble(9, 32, -4, .6, .7); m.put(c("splinter", 0, 2., .55, low=4000), 12, -10, .4); choir(9, 74, -2, .5, .5, notes=(1, 1.5, 2)); choir(24, 72, -7, 1.5, .4)
    # the crown opens (25 to 38): leaves in gusts, small bells of light
    for i, t in enumerate((25, 28.5, 32, 35.5)): m.put(c("foliage", .3 + .8 * i, 1., .75 + .07 * i, low=9000), t - 3, -4 + .5 * (i == 3), .45); air(t, -8, 300, 1100, 9, .5)
    shimmer(440, 22, 46, 16, -11, "light", 1.4, 5)
    # the dome of leaf-light settles
    back("cymbal_rev", 43, -10, r=.8); boom(43, 1, (72, 34), 1.5, (("bowl_low", -7, W(r=1.02, d=2.8)), ("bowl_high", 1, W(r=.55, d=4, low=5000)), ("wing_a", 0, W(r=.5)), ("foliage", -1, W(s=1.9, d=.8, r=.8))), .45, thud=-3, wet=.55)
    for i in range(6): m.strike(c("arrow_wood", 0, .4, .7 + .05 * i, low=4000), 44 + i * 1.5, -11, .4); m.put(tone("glass_b", 440 * SCALE["light"][i % 7], d=1.2, low=6000), 44.5 + i * 1.7, -10, .8)
    bed("foliage", 40, 64, -11, .4, .7)
    # it lets go: a breath upwards, leaves and light
    air(68, -3, 250, 1300, 26, .35); bed("foliage", 60, 80, -4, .35, 1.1); shimmer(880, 60, 80, 14, -11, "light", .8, 0); m.put(c("creak_a", 0, 1.4, .45, low=3000), 60, -8, .4)
@move("vault", 1.4, (23, 64, 66), "Black sun fires")
def totality_path_of_totality():
    # threads of light wind into the sceptre, the sign writes itself stroke by stroke (1 to 20)
    breath(0, 21, -8, 160, 1100, power=1.2); hum(82.4, 0, 70, -7, "bowl_low", .85, (1, 1.0667, 1.5), low=1600); choir(4, 66, -6, .42, .9, low=1500, notes=(1, 1.5))
    for i in range(9): t = 2 + i * 2.1; m.put(c("sword_slide", .02, .35, .85 + .05 * (i % 4), low=6500), t, -13 + .3 * i, .7); i % 2 or m.put(tone("glass_b", 659 * SCALE["minor"][i // 2], d=1.1, low=6500), t + 1, -11, .8)
    air(16.5, -8, 200, 800, 11, .6)
    # the sky parts like a heavy curtain (23 to 35), cold air falls out of the depth
    m.put(c("creak_a", 0, 1., .35, low=1500), 17, -8, .3); boom(23, -1, (70, 34), 1.2, (("cloth", 1, W(r=.5)), ("ice_break", -3, W(r=.42, low=5000)), ("gong", -5, W(d=4, r=.55))), .35, thud=-3, wet=.5); m.put(c("satin", .2, 1.4, .45), 23, -3, .4); air(30, -7, 700, 120, 18, .3, "wind_howl", .5)
    # the black sun climbs up and catches fire (27 to 47)
    rumble(24, 66, -4, .55, .6); m.put(sub(1.1, 34, 58), 27, -7, .1); breath(27, 41, -5, 80, 600, "torch", 1.5, fall=10); m.strike(c("fire_whoosh", r=.62), 41, 0, .4); bed("fire_bush", 38, 74, -5, .4, .7); bed("torch", 40, 66, -13, .5, .5, low=1800)
    # five moons, each a tone higher, then they fall into line one after the other (51 to 62)
    for i in range(5):
        hz = 330 * (1, 1.2, 1.5, 1.8, 2)[i]; m.strike(tone("bowl_high", hz, d=2.4, low=5500), 36 + 2.4 * i, -7, .8); air(55 + .8 * i, -9, 250, 900 + 150 * i, 9, .5); m.strike(c("ice_rock", r=.62 + .05 * i), 58.5 + .8 * i, -8, .5); m.put(tone("glass_b", hz * 2, d=.9, low=6500), 58.5 + .8 * i, -11, .8)
    # the last light is drawn down to the sceptre: everything climbs and is cut off
    breath(50, 64, 0, 130, 2200, "wind", 2.4, 1.7); hum(165, 48, 64.4, -3, "bowl_sing", .98, (1, 1.5)); bed("arc", 53, 64, -11, .97, .6, low=4000); back("cymbal_rev", 63.8, -5, r=.9); shimmer(659, 50, 63, 11, -12, "minor", 2.2, 8)
    # the light leaves (64), goes through all five, strikes (66)
    boom(64, 3, (150, 50), .5, (("fire_hit", 1, W(r=.8, d=.6)), ("sword_ring", -3, W(r=.6)), ("swing_b", 0, W(r=.6))), .03, thud=None)
    for i in range(5): m.strike(tone("bowl_high", 330 * (1, 1.2, 1.5, 1.8, 2)[i], d=1.5, low=6500), 64.4 + .32 * i, -9, .6)
    boom(66, 6, (92, 23), 2., (("thunder_a", 2, W(d=3, r=.8)), ("ice_break", 0, W(r=.45)), ("gate", -1, W(r=.5)), ("shatter", -4, W(r=.5, low=6500))), .6, wet=.45)
    bed("torch", 64.5, 80, -1, .12, .7, low=5500); choir(64, 88, -5, .84, .15, notes=(1, 1.5)); bed("arc", 65, 78, -12, .2, .7, low=5000); rumble(66, 86, -3, .15, .7)
    for i, t in enumerate((69.7, 72.9, 76.1)): air(t + .8, -7 - i, 900, 200, 8, .2); m.put(sub(.7, 66, 34), t, -7 - i, .1)
    # the sun closes like an eye, embers
    back("swing_slow", 80, -7, r=.8); boom(80, -5, (60, 28), 1.2, (("door", 0, W(r=.5)), ("gong", -2, W(d=3, r=.5))), .6, wet=.5); air(84, -8, 700, 110, 18, .25); grains("crackle shatter ice_rock", 72, 89, 12, -13, (.5, .9), .8, low=5500)
@move("vault", 1.3, (14, 17.6, 43.4), "Heaven opens")
def heavenpiercer_breach_of_heaven():
    # drawn (6 to 11), held one breath, signs lock round it
    m.put(c("creak_c", 0, .6, .75), 4.5, -4, .2); m.put(c("creak_a", 0, .4, .7), 7, -7, .2); m.strike(c("swing_a", r=.8), 3, -8); breath(0, 13.4, -3, 180, 2100, "wind", 2., 1.5); hum(294, 1, 14, -5, "glass_rub", .95, (1, 1.5)); choir(0, 14, -7, .89, .95)
    for i in range(4): m.strike(tone("bowl_high", 587 * (1, 1.25, 1.5, 2)[i], d=1.5, low=6500), 4.6 + 1.7 * i, -9 + .5 * i, .6); m.strike(c("ratchet", .08, .15, .9 + .1 * i), 5 + 1.7 * i, -13, .4)
    # the shot
    boom(14, 3, (150, 42), .8, (("bow_b", 3, W(r=.75)), ("bow_a", 2, W(r=.8)), ("thunder_b", -2, W(d=.8, r=1.2)), ("arrow_c", 0, W(r=.9))), .05); air(15.6, 1, 900, 2400, 6, .4, "wind", .5, 1.6)
    # it goes in like a nail
    boom(17.6, 6, (96, 30), 1.3, (("ice_rock", 3, W(r=.6)), ("shatter", -1, W(r=.7, low=8000)), ("tree_hit", 1, W(r=.75))), .3, wet=.45)
    # heaven opens over that spot (18 to 27): the clouds are pushed apart, broad and slow, and the light behind them can be heard
    air(23, 0, 140, 800, 22, .45, "wind", .5, 1.8); m.put(c("thunder_far", .3, 2.4, .8), 18.5, -3, .3); bed("wind", 18, 44, -6, .35, .7, low=1200); choir(18, 47, 0, 1.335, .35, notes=(1, 1.5)); choir(18, 46, -5, .667, .4); hum(147, 18, 45, -8, "bowl_low", .4)
    for i in range(4): m.put(tone("bowl_high", 587 * (1, 1.25, 1.5, 2)[i], d=2, low=6000), 21 + 1.9 * i, -8, .8)
    # arrows of light rain through it
    for i in range(12): t = 27.8 + .9 * i + .25 * (i % 2); m.put(c(("arrow_b", "arrow_c")[i % 2], r=.75 + .03 * i), t - 3.4, -10, .4); m.strike(c(("ice_rock", "arrow_wood")[i % 2], r=.7 + .03 * (i % 5)), t, -7 + (i % 3 == 0), .4); m.strike(c("thump_b", r=.9, low=900), t, -10); (i % 3 == 0) and m.put(sub(.45, 95, 48), t, -8, .1)
    # the tower of signs folds upward into one star, the clouds go with it (38.5 to 44.5)
    air(42.4, -1, 250, 1700, 11, .8, "wind", .5); m.strike(c("wing_a", r=.55), 39, -6, .4); shimmer(1175, 36, 43, 8, -12, "light", 1.6, 5); back("satin", 43.2, -9, .4, s=.3, d=.7, r=1.)
    boom(43.4, 0, (84, 42), .9, (("bowl_high", 3, W(r=.7, d=3.5)), ("glass_a", -4, W(r=.8, low=6500)), ("cloth", -3, W(r=.6))), .3, thud=-6, wet=.6)
@move("cave", 1.3, (26,), "Dragon breathes first fire")
def primordial_first_fire_breath():
    # it draws breath (2 to 24): chest and throat, air pulled in over embers
    breath(1, 24, 1, 90, 1100, "wind", 1.7, 1.5); breath(6, 24, -5, 60, 260, "fire_bush", 1.6, 1.3); x = c("tiger", 0, 1.8, .36, low=900); m.put(x * curve(len(x), (0, 0), (.7, 1), (1, .2)), 0, -5, .3); rumble(2, 26, -5, .95, .6)
    for t, g in ((2, -9), (7, -8), (11.5, -7), (15.5, -6), (19, -5), (22, -4)): m.put(sub(.4, 58, 40), t, g, .1); m.put(sub(.3, 50, 38), t + 1.8, g - 3, .1)             # the heart
    grains("crackle fire_hit", 4, 24, 12, -10, (1., 1.6), 1.6, d=.3, swell=5); hum(73.4, 4, 26, -7, "bowl_low", .95, (1, 1.0667)); choir(8, 26, -9, .37, .96, low=900); m.put(c("creak_a", 0, 1., .3, low=1200), 12, -9, .3); back("fire_hit", 25, -4, r=.7)
    # the first fire: jaws open, the blast, and two different roars ride on it until 57
    boom(26, 5, (96, 25), 2., (("fire_hit", 2, W(r=.55)), ("thunder_a", 1, W(d=3, r=.72)), ("tree_hit", -2, W(r=.6))), .03, wet=.4); m.strike(c("tiger", .1, 1.7, .5, low=3200), 27, 0, .5); m.put(c("tiger", 0, 1.6, .37, low=1800), 27, -3, .5)
    x = loop("torch", 36 / 20, .55); u = np.linspace(0, 36, len(x)); x = lp(x, 5200) * (1 + .28 * np.sin(u * 1.9) + .15 * np.sin(u * 4.7 + 1)); m.put(x * curve(len(x), (0, 0), (.04, 1), (.8, .85), (1, 0)), 25.6, 2, .25)
    bed("fire_bush", 26, 62, 2, .1, .6); bed("wind_howl", 26, 60, -5, .3, .6, low=1500); rumble(26, 62, 0, .15, .7)
    for i, t in enumerate((30.5, 35, 39, 43.5, 48, 52.5)): m.put(c("fire_whoosh", 0, 1.1, .62 + .05 * (i % 3)), t - 3, -3, .3); (i in (1, 3, 5)) and m.put(sub(.6, 70, 34), t, -5, .1)     # billows roll away
    grains("fire_hit crackle", 30, 58, 12, -7, (.7, 1.1), 1, d=.5)
    # the last of the breath runs out, the lane keeps burning
    air(59, -3, 900, 130, 20, .15, "torch", .4); bed("fire_bush", 56, 84, -3, .2, .9); bed("crackle", 54, 84, -7, .4, .8); choir(56, 82, -13, .5, .3, low=1000); m.put(c("tiger", .7, 1., .4, low=900), 60, -10, .5)
@move("vault", 1.4, (9, 34.5), "Lotus of light opens")
def firstdawn_lotus_of_first_light():
    # dew gathers in the hands
    breath(0, 9, -9, 300, 1500, power=1.2); choir(0, 62, -3, 1.122, .52, notes=(1, 1.26, 1.5)); [m.put(tone("cave_drop", 1175 * SCALE["light"][i], d=.7), .8 + i * 1.5, -12 + i * .5, .9) for i in range(5)]
    # one drop falls: the pool opens
    boom(9, -1, (74, 46), 1., (("drop", 2, W(r=.42)), ("splash", -4, W(r=.55, low=4500)), ("bowl_low", -5, W(r=1.15, d=3))), .5, thud=None, wet=.6); m.strike(c("cave_drop", 0, 1.8, .6), 9, -3, .8)
    # three rings of petals unfold, broad and soft
    for i, t in enumerate((14, 18.5, 23)): m.put(c("satin", .3 + .6 * i, .9, .55 + .05 * i, low=6000), t - 4, -4, .45); air(t, -6, 200, 700 + 150 * i, 12, .5, width=1.6); m.strike(tone("bowl_high", 294 * (1, 1.25, 1.5)[i], d=3.5, low=5000), t, -5, .7)
    # the small sun climbs out (15 to 30): the chord opens upwards
    hum(147, 10, 50, -5, "bowl_sing", .55, (1, 1.5, 2)); choir(14, 60, -6, 2.244, .42, low=5000); choir(12, 44, -6, .561, .6); breath(15, 34, -7, 150, 1300, "wind", 1.5, fall=8); shimmer(587, 18, 36, 14, -12, "light", 1.6, 6); back("cymbal_rev", 34.5, -12, r=.7)
    # the wave of healing, and the ribbons reach the friends
    boom(34.5, 1, (66, 36), 1.8, (("bowl_high", 1, W(r=.56, d=4.8, low=5500)), ("gong", -8, W(d=3.2, r=1.02)), ("wing_a", 0, W(r=.45))), .5, thud=-5, wet=.6)
    for i, t in enumerate((37, 39.5, 42)):
        for j in range(4): m.put(tone("glass_b", 587 * SCALE["light"][(2 * i + 2 * j) % 8], d=1.3, low=6000, a=.015), t + j * 1.1, -9 - j, .9)
    # petals drift away, water rings out
    air(55, -8, 400, 1200, 24, .4); bed("satin", 48, 64, -10, .5, .9); shimmer(1175, 46, 64, 12, -13, "light", .8, 0); [m.put(tone("cave_drop", 1175 * (1.5, 1.25, 1)[i], d=.9), 51 + 4.5 * i, -11 - i, .9) for i in range(3)]

# ---- The bows: draw and loose are two files, the game plays them when it needs them
@move("small", .3, (), "Light bow draws")
def bow_feather_draw(): m.put(c("creak_c", 0, .75, 1.15), 0, 0, .15); m.put(c("wing_b", .1, .5, 1.6), 1, -7, .2); breath(1, 16, -6, 350, 1900); hum(392, 1, 18, -8, "glass_rub", .9, (1, 1.5)); shimmer(784, 4, 16, 5, -12)
@move("hall", .7, (1,), "Light arrow flies")
def bow_feather_loose(): boom(1, 1, (150, 60), .35, (("bow_a", 3, {}), ("bow_b", 1, {})), 1, thud=None); m.put(c("arrow_b", r=.95), 1.2, -1, .4); air(3.5, -2, 800, 2400, 8, .3, wet=.4); m.put(tone("glass_b", 1175, low=7000), 1.5, -9, .8); m.put(c("wing_b", .85, .5, 1.7), 2, -9, .3)
@move("vault", .3, (), "Void bow draws")
def bow_void_draw(): m.put(c("creak_a", 0, .65, .75), 0, 0, .2); m.put(c("creak_c", 0, .6, .6), 3, -5, .2); breath(0, 16, -4, 90, 700); hum(147, 0, 18, -5, "bowl_low", .9, (1, 1.2)); back("ice_rock", 16, -11, r=.6)
@move("vault", .8, (1,), "Void arrow flies")
def bow_void_loose(): boom(1, 2, (120, 38), .55, (("bow_b", 3, W(r=.65)), ("bow_a", 0, W(r=.7)), ("ice_rock", -5, W(r=.7))), 1, thud=-6); m.put(c("arrow_c", r=.62), 1.2, 0, .5); air(3.5, -3, 1300, 250, 9, .25, wet=.5); STAR(2, 293, -11)
@move("hall", .3, (), "Veil bow draws")
def bow_veil_draw(): m.put(c("satin", .2, .8, .95), 0, -1, .25); m.put(c("creak_b", 0, .8, 1.05), 1, -3, .15); breath(1, 16, -7, 250, 1300); hum(247, 1, 18, -6, "bowl_sing", .9, (1, 1.2)); shimmer(988, 5, 16, 4, -13, "minor")
@move("hall", .8, (1,), "Petal arrow flies")
def bow_veil_loose(): boom(1, 0, (135, 55), .4, (("bow_b", 2, W(r=.9)), ("bow_a", 0, W(r=1.15)), ("cloth", 0, W(r=1.2))), 1, thud=None); m.put(c("arrow_c", r=1.15), 1.2, -2, .5); air(4, -4, 1700, 600, 9, .3, wet=.5); shimmer(988, 2, 9, 4, -9, "minor", .7, 0); m.put(c("satin", 1.2, .5, 1.2), 2, -9, .4)
# ---- A tree that grows and goes, and a burning book
@move("small", .7, (3, 30), "Tree grows")
def tree_grow():
    boom(3, -2, (92, 40), .7, (("slide", 1, W(r=.7)), ("thump_a", 0, W(r=.7))), .7); m.put(c("creak_a", 0, 1.2, .6, low=7000), 4, -1, .25); m.put(c("creak_c", 0, .9, .65), 12, -3, .25); m.put(c("creak_b", 0, 1., .7), 20, -4, .25); m.put(c("splinter", 0, 1., .9, low=6000), 8, -10, .3); rumble(2, 28, -6, .5)
    for i, t in enumerate((17, 21, 25)): m.put(c("foliage", .3 + .8 * i, .7, 1.), t - 2, -5 + i, .3)
    breath(4, 30, -9, 150, 1000, "wind", 1.2); choir(3, 40, -11, 1., .7); boom(30, -3, (88, 48), .5, (("foliage", 1, W(s=1.9, d=.8, r=.9)), ("wing_a", -3, W(r=.7))), .7, thud=-6); shimmer(587, 24, 38, 5, -14, "light", .8, 0)
@move("hall", .8, (4,), "Tree fades away")
def tree_vanish():
    m.put(c("creak_c", 0, .5, .8), 0, -4, .3); boom(4, -4, (86, 44), .6, (("creak_b", 0, W(r=.8, low=5000)), ("foliage", 1, W(s=1.9, d=.8, r=1.))), .8, thud=-6); bed("foliage", 3, 28, 0, .25, 1.15); air(13, -3, 300, 1400, 24, .4); shimmer(784, 5, 27, 11, -9, "light", .8, 0); choir(2, 32, -8, 1.335, .35)
@move("small", .5, (2,), "Burning pages flutter")
def page_flutter():
    m.strike(c("page_b", r=.95), 2, 0, .2)
    for i, t in enumerate((5, 8, 10.5, 14, 17.5, 20.5)): m.put(c(("page_c", "page_a")[i % 2], .2 * (i % 2), .5, 1. + .12 * (i % 3)), t - 2, -3 - .5 * i, .2)
    m.put(c("wing_b", .1, 1.2, 1.7), 6, -8, .2); bed("crackle", 0, 30, -3, .35, 1.); air(8, -7, 250, 800, 18, .4, "fire_bush")
