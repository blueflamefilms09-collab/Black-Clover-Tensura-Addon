# The 42 moves of the six SR kits (order and ticks of kits_sr6.md), then the crossbow and the living bow. Read by "make_sounds.py sr6". All times in ticks; db is relative.
# Every follower has a family of its own: hearth and iron / bow and hedge / bells, moths and a music box / rapier and creaking iron / hum, coils and switches / rain and reeds.
W = lambda **k: k
TICKS = dict(hearthguard_open_grate=36, hearthguard_brick_by_brick=34, hearthguard_coal_scuttle=40, hearthguard_mind_the_door=30, hearthguard_chimney_smoke=60, hearthguard_red_poker=32, hearthguard_fireside_stand=70,
    thornbow_briar_shot=34, thornbow_three_wild_roses=40, thornbow_snare_root=50, thornbow_hedge_gap=30, thornbow_thistledown=44, thornbow_berry_poultice=46, thornbow_bramble_volley=74,
    dusk_moth_light=48, dusk_shepherds_hook=44, dusk_nine_candles=44, dusk_long_shadow=40, dusk_lullaby=56, dusk_stole_of_mercy=48, dusk_lantern_of_dusk=76,
    ironvine_riposte=24, ironvine_basket_guard=44, ironvine_trellis_step=30, ironvine_garden_shears=34, ironvine_creeping_runner=46, ironvine_wreath_of_blades=42, ironvine_iron_bloom=70,
    sparkwright_test_discharge=28, sparkwright_twin_coils=54, sparkwright_magnet_trick=50, sparkwright_loose_screws=36, sparkwright_short_circuit=40, sparkwright_spring_boots=28, sparkwright_overcharged_orb=74,
    mistwalker_rain_bolt=32, mistwalker_fog_bank=62, mistwalker_curtain_of_rain=50, mistwalker_reed_step=30, mistwalker_three_drops=40, mistwalker_heron_strike=52, mistwalker_fogline_shot=70,
    bow_rain_draw=16, bow_rain_loose=12, bow_briar_draw=16, bow_briar_loose=12)
BIG = ("hearthguard_fireside_stand", "thornbow_bramble_volley", "dusk_lantern_of_dusk", "ironvine_iron_bloom", "sparkwright_overcharged_orb", "mistwalker_fogline_shot")

def beat(what, t0, t1, db, hz, r=1., low=None, peak=.4, wet=.4, hz2=None, s=0):
    """a steady recording that flutters or whirls: moth wings, a spinning wreath; hz = beats a second, hz2 = at the end"""
    x = loop(what, (t1 - t0) / 20, r, s); x = lp(x, low) if low else x; n = len(x); f = np.linspace(hz, hz2 or hz, n); m.put(x * (.12 + .88 * np.abs(np.sin(np.pi * np.cumsum(f) / SR)) ** 3) * curve(n, (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def rise_(what, hz0, hz1, t0, t1, db, notes=(1,), low=2600, wet=.3):
    """a held tone that is wound up from hz0 to hz1 and stops there: the dynamo"""
    x = src(what); n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n)
    for k, q in enumerate(notes): y = np.interp((np.cumsum(hz0 * (hz1 / hz0) ** (u ** 1.4)) * q / pitch(what)) % (len(x) - 9000) + 4000, np.arange(len(x)), x); m.put(ends(lp(y, low) * (.1 + .9 * u ** 1.5), .05, .03), t0, db - 2 * k, wet)
def note(hz, t, db, d=1.6, wet=.6, low=6000): m.put(tone("mbox" if hz < 620 else "mbox_g", hz, d=d, low=low), t, db, wet)      # one tooth of the music box
def candle(t, db, r=1.): m.put(c("match", 1.0, .55, r, low=5500), t - 1.2, db, .4); m.put(c("fire_hit", 0, .35, 1.7 * r, low=3500), t, db - 3, .4)

# ---- Hearthguard Squire: house fire, brick, iron door, poker, kettle
@move("small", .9, (10,), "Grate swings open")
def hearthguard_open_grate():
    m.strike(c("breaker", r=.55, low=3500), 1.2, -7, .3); m.put(c("hinge", 0, 1.1, 1.33, low=4200), 2, -6, .4); bed("stove", 0, 12, -7, .8, 1., low=900); breath(1, 10, -6, 130, 800, "torch")
    boom(10, 1, (88, 38), .9, (("gate", 0, W(r=.7, d=1.6)), ("fire_whoosh", 2, W(r=.75)), ("fire_hit", 0, W(r=.7))), .2)
    air(15, -2, 700, 170, 18, .25, "torch", width=1.7); bed("fire_bush", 10, 33, -2, .22, .7); bed("stove", 10, 34, -6, .3, .8, low=700); m.strike(c("iron_bar", r=.45, low=3000), 13, -10, .5)
    grains("crackle fire_hit", 20, 36, 10, -13, (.8, 1.3), .7, low=5000); m.strike(c("hinge", 0, .5, .8, low=3000), 30, -13)
@move("small", .8, (9,), "Hot bricks jump up")
def hearthguard_brick_by_brick():
    air(7, -4, 200, 900, 10, .8, "wind"); m.put(c("cloth", r=.8), 1, -9); bed("stove", 0, 30, -9, .5, .9, low=800)
    boom(9, 2, (92, 34), .9, (("iron_bar", -1, W(r=.42, low=5000)), ("brick", 1, W(r=.7)), ("thump_a", 1, W(r=.7))), .2)
    for i in range(12): t = 10.6 + .85 * i; m.strike(c(("brick", "slide", "thump_b")[i % 3], 0, .35, .85 + .05 * i, low=5500), t, -6 - .15 * i, .35); m.put(c("fire_hit", 0, .3, 1.2 + .04 * i, low=3500), t, -13, .4)
    hum(147, 12, 26, -10, "bowl_low", .6, (1, 1.5)); air(17, -10, 200, 700, 14, .5, "torch")
    for i in range(6): m.strike(c("brick", 0, .5, .8 - .04 * i, low=4000), 25 + i * 1.1, -7 - .8 * i, .4)
    m.strike(c("stones", .1, 1.2, .9, low=4500), 27, -8); grains("crackle", 24, 36, 6, -14)
@move("small", .9, (14,), "Glowing coals burst")
def hearthguard_coal_scuttle():
    m.put(c("coal", 0, .9, .85, low=6000), .5, -4, .3); m.put(c("hinge", .1, .7, 1.2, low=4000), 1, -13, .3); grains("brick slide", 2, 6, 5, -10, (1.2, 1.7), d=.2); m.put(c("swing_a", r=.7), 5, -4, .3); air(8, -7, 300, 1100, 9, .5, "torch")
    for i, t in enumerate((10.6, 11.6)): m.strike(c("brick", .0, .22, 1.35 - .15 * i, low=4500), t, -10, .4)
    boom(14, 1, (100, 40), .7, (("fire_hit", 2, W(r=.8)), ("brick", -3, W(r=.8)), ("fire_whoosh", -2, W(r=1.))), .25)
    for i in range(6): t = 16.4 + i * 1.75; boom(t, -7 - .5 * i, (112 - 4 * i, 52), .3, (("fire_hit", 1, W(r=1. + .07 * (i * 5 % 6), d=.6)),), 1, thud=None)
    bed("fire_bush", 14, 38, -3, .45, .8); bed("crackle", 16, 41, -7, .5, .9); bed("stove", 14, 40, -9, .4, .8, low=700); grains("brick coal", 26, 40, 5, -13, (.8, 1.2), .7, d=.3, low=4000)
@move("small", .9, (8, 22), "House door charges")
def hearthguard_mind_the_door():
    m.put(c("barn_door", .55, .8, .9, low=5000), 0, -5, .3); breath(0, 8, -6, 180, 1000, "torch"); m.strike(c("thump_a", r=1.), 3, -8); m.strike(c("thump_b", r=1.05), 5.4, -7)
    boom(8, 2, (95, 36), .8, (("door_slam", 1, W(r=.75, d=1.1, low=5000)), ("tree_hit", 0, W(r=.9, d=.9)), ("iron_bar", -7, W(r=.5, low=4000))), .2)
    air(12.5, -2, 900, 260, 14, .3, "torch", width=1.7); bed("fire_bush", 7, 24, -3, .4, 1.)
    for i, t in enumerate((11, 13.6, 16.2, 18.8)): m.strike(c(("thump_a", "thump_b")[i % 2], r=.95, low=1500), t, -8)
    boom(22, -3, (84, 38), .6, (("door", 0, W(r=.8, d=1.2)), ("door_slam", -3, W(r=.9, d=.8, low=4500))), .4); grains("crackle splinter fire_hit", 23, 33, 9, -11, (.8, 1.3), .6, low=5000)
@move("open", 1.1, (14,), "Chimney smokes")
def hearthguard_chimney_smoke():
    for i in range(8): m.strike(c(("brick", "slide")[i % 2], 0, .4, .7 + .045 * i, low=4500), 1 + i * 1.45, -7 + .3 * i, .35)
    rumble(0, 14, -7, .8); breath(4, 14, -6, 90, 480, "fire_bush"); bed("grind", 0, 13, -12, .7, .8, low=2200)
    boom(14, 1.5, (74, 34), 1.1, (("fire_whoosh", 2, W(r=.5, low=2600)), ("wing_a", 0, W(r=.42, low=1500)), ("brick", -5, W(r=.6))), .25)
    air(22, -2, 420, 130, 26, .3, "torch", .4, 1.8); bed("wind", 14, 54, -3, .3, .55, low=850, wet=.4); bed("stove", 14, 50, -6, .3, .75, low=600); bed("crackle", 18, 48, -13, .4, .8, low=3500)
    for i, t in enumerate((23, 31, 39)): air(t, -7 - i, 160, 420, 13, .45, "torch", .4, 1.7)
    m.put(c("grind", .5, 1.6, .75, low=1800), 45, -8, .3)
    for i in range(5): m.strike(c("brick", 0, .4, .8 - .05 * i, low=3000), 46 + 2.2 * i, -10 - i, .4)
@move("small", .9, (9,), "Red-hot poker stabs")
def hearthguard_red_poker():
    m.put(c("sword_slide", 0, .8, .55, low=4200), 0, -5, .4); bed("stove", 0, 9, -8, .9, 1., low=1000); rise_("steam", 420, 880, 1, 8.6, -11, low=2200); breath(0, 9, -7, 250, 1500, "torch")
    air(8, -2, 350, 1500, 6, .8); boom(9, 1, (120, 44), .6, (("iron_bar", 1, W(r=.55, low=5000)), ("sword_ring", -3, W(r=.6, low=5000)), ("fire_hit", 1, W(r=.95))), .2)
    m.put(c("steam", .1, 1.5, .62, low=2600), 10, -10, .5); bed("boil", 9, 27, -5, .15, 1.2, high=500, low=5500); bed("torch", 9, 26, -4, .2, .9, low=3500); hum(196, 9, 30, -10, "bowl_low", .2, (1, 1.5)); m.strike(c("iron_bar", r=.8, low=5000), 20, -14, .6); grains("crackle", 16, 32, 8, -13, (.9, 1.3), .8)
@move("small", 1.2, (4, 22), "Hearth fire shelters friends")
def hearthguard_fireside_stand():
    # the shield is planted, the circle draws itself, a match is struck
    m.put(c("cloth", r=.8), 0, -7, .3); boom(4, -5, (84, 38), .7, (("gate", 0, W(r=.6, d=1.2)), ("brick", 0, W(r=.6))), 1); rumble(4, 22, -8, .8); m.put(c("match", .85, 1.2, .8, low=5000), 7, -5, .4); bed("crackle", 8, 70, -9, .4, .9)
    for i in range(8): m.strike(c(("brick", "slide", "thump_a")[i % 3], 0, .4, .65 + .04 * i, low=4500), 9.5 + i * 1.4, -9 + .4 * i, .35)
    breath(8, 22, -5, 110, 750, "torch"); hum(98, 5, 66, -8, "bowl_low", .4, (1, 1.5))
    # the fireplace stands behind them, the room of light closes
    boom(22, 2, (72, 32), 1.4, (("fire_whoosh", 2, W(r=.6, low=4500)), ("gong", -3, W(d=3.5, r=.71, low=2200)), ("door", -2, W(r=.55, d=1.4)), ("brick", 0, W(r=.55))), .2, wet=.45)
    bed("stove", 22, 68, -4, .25, .75, low=700); bed("fire_bush", 22, 60, -5, .15, .65); choir(20, 66, -5, .447, .35, low=2000, notes=(1, 1.5, 2))
    # the kettle over the fire begins to sing, a small flame settles over every friend
    m.put(lp(rate(src("kettle")[:int(2.6 * SR)], .392), 2500) * curve(int(int(2.6 * SR) / .392), (0, 0), (.45, 1), (1, 0)) ** 1.6, 27, -15, .7); bed("boil", 26, 60, -13, .6, .8, low=1800)
    for i, t in enumerate((28, 32, 36, 40)): candle(t, -9 - i * .5, .8); m.put(tone("bowl_high", 392 * (1, 1.25, 1.5, 2)[i], d=1.8, low=4500), t, -10, .7)
    m.strike(c("barn_door", 1.0, .5, .8, low=3000), 60, -11, .4); air(63, -11, 500, 160, 16, .3, "torch")

# ---- Thornbow Scout: bowstring, growing wood, leaves, thorns
def snaps(t0, t1, n, db, dense=1., r=(.9, 1.4)): grains("arrow_wood pruner pruner_b creak_b", t0, t1, n, db, r, dense, d=.22, low=5500, hit=True)
@move("open", .8, (8,), "Briar arrow flies")
def thornbow_briar_shot():
    m.put(c("creak_c", 0, .5, 1.1), 0, -4, .2); m.put(c("wicker", .3, .7, .7, low=5000), 1, -8, .2); breath(0, 8, -8, 300, 1500)
    boom(8, 1, (125, 48), .5, (("bow_b", 3, W(r=.85)), ("bow_a", 1, W(r=.8)), ("creak_b", -4, W(r=1.2, d=.5))), .2); m.put(c("arrow_b", r=.8), 8.4, 0, .5); air(11, -3, 700, 1900, 9, .3, wet=.4)
    bed("wicker", 9, 24, -4, .3, .75, low=6500); m.put(c("creak_a", 0, 1., .85), 10, -5, .3); snaps(10, 21, 12, -7, .8); grains("foliage", 11, 24, 7, -8, (.9, 1.3), 1, d=.5); grains("leaves", 24, 36, 7, -10, (.8, 1.2), .8, low=6000); bed("foliage", 20, 35, -9, .4, 1.2)
@move("open", 1., (12,), "Wild roses open")
def thornbow_three_wild_roses():
    m.put(c("creak_c", 0, .4, 1.2), 0, -7, .2); breath(1, 8, -10, 300, 1400); m.strike(c("bow_b", r=.95), 8, -4, .3); m.strike(c("bow_a", r=1.05), 8.3, -6, .3)
    for i in range(3): m.put(c(("arrow_b", "arrow_c", "arrow_b")[i], r=.8 + .1 * i), 8.2 + i * .5, -6, .5); air(10.8 + i * .3, -9, 500 + 150 * i, 1500, 5, .7)
    for i, (t, h) in enumerate(((12, 294), (14.4, 370), (16.8, 440))):
        boom(t, -2.2 * i, (104 - 6 * i, 48), .5, (("arrow_wood", 1, W(r=.8 + .06 * i)), ("foliage", 0, W(s=1.9, d=.8, r=.95))), .4 if not i else 1, thud=-5 if not i else None)
        for j in range(5): m.put(tone("bowl_high", h * SCALE["light"][(0, 2, 3, 5, 6)[j]], d=1.4, low=5000), t + 1.3 + j * 1.5, -8 - .5 * j, .7); m.put(c("satin", .3 * j, .35, 1.3, low=6000), t + 1 + j * 1.5, -12, .4)
    choir(10, 38, -9, .667, .5, notes=(1, 1.5)); grains("satin foliage", 28, 40, 7, -12, (.9, 1.3), .8)
@move("cave", 1., (13,), "Roots pull tight")
def thornbow_snare_root():
    m.put(c("creak_c", 0, .6, .85), 0, -5, .2); m.put(c("creak_a", 0, .4, .9), 4, -7, .2); breath(1, 10, -8, 200, 1000); m.strike(c("bow_b", r=.85), 10, -4, .3); m.put(c("arrow_c", r=.9), 10.2, -6, .4); rumble(8, 26, -5, .4); grains("ice_crack stones", 14, 19, 7, -8, (.45, .7), .7, low=2800)
    boom(13, 1, (84, 32), 1., (("splinter", 0, W(r=.7, d=.9, low=4500)), ("arrow_wood", 1, W(r=.6)), ("tree_hit", 0, W(r=.7)), ("stones", -3, W(d=1., r=.7))), .25)
    for i, t in enumerate((17, 22, 27)): m.put(c("rope_slide", 0, 1.2, .62 + .07 * i, low=3500), t - 1.5, -4, .3); m.put(c(("creak_a", "creak_c", "creak_a")[i], .1, .8, .5 + .05 * i, low=4500), t, -3, .35); m.strike(c("thump_a", r=.8, low=900), t + 5, -8); m.strike(c("creak_b", 0, .4, .8), t + 5, -7)
    hum(110, 10, 46, -10, "bowl_low", .5, (1, 1.2)); grains("leaves foliage", 30, 48, 8, -11, (.7, 1.1), .8, low=4500); m.put(c("creak_c", 0, .9, .45, low=3000), 38, -9)
@move("open", .8, (7,), "Hedges part")
def thornbow_hedge_gap():
    m.put(c("foliage", 0, .6, 1.2), 0, -3, .3); m.put(c("creak_b", 0, .6, 1.), 1, -6, .3); m.put(c("foliage", 1.2, .5, 1.05), 3.2, -2, .3); breath(0, 7, -7, 300, 1400)
    boom(7, 0, (110, 46), .5, (("foliage", 2, W(s=1.9, d=.8, r=.8)), ("wing_a", 0, W(r=.9)), ("swing_b", 0, W(r=.8))), .3); air(10, -1, 500, 2000, 12, .35, wet=.4)
    bed("foliage", 6, 24, -2, .35, 1.15); bed("leaves", 8, 26, -9, .4, 1.1, low=6000); snaps(8, 16, 6, -11); m.put(c("foliage", 2.6, 1., .85), 20, -7, .3); m.put(c("creak_c", 0, .6, .7, low=4000), 21, -10, .3); shimmer(587, 8, 24, 5, -16, "light", .8, 0)
@move("open", 1.1, (14,), "Thistle bursts")
def thornbow_thistledown():
    m.put(c("foliage", .3, .4, 1.2), 0, -8, .3); m.strike(c("arrow_wood", r=.75), 2, -7, .3); m.put(c("creak_a", 0, 1.1, .6, low=5000), 3, -4, .3); m.put(c("rope_slide", 0, 1.2, 1.33, low=3500), 6, -8, .3); breath(3, 14, -5, 160, 1200); bed("wicker", 3, 14, -9, .9, .9, low=5000)
    boom(14, 1, (108, 42), .7, (("splinter", -2, W(r=1.1, d=.6, low=5000)), ("wing_a", 2, W(r=.6)), ("cloth", 2, W(r=.7))), .15); air(18, -4, 1500, 420, 16, .2)
    # fifty small parachutes
    grains("satin", 15, 42, 22, -9, (1.2, 1.8), .8, .6, 6000, .3); shimmer(587, 15, 44, 14, -11, "light", .8, 0, back=.1); bed("wind", 15, 44, -8, .4, 1., low=2500, wet=.5); choir(14, 44, -10, 1.335, .4)
@move("small", 1., (14,), "Berry juice heals")
def thornbow_berry_poultice():
    for i, t in enumerate((1, 4.5, 8)): m.strike(c("blop", .15, .5, 1.25 - .12 * i), t + 1, -6, .3); m.put(c("splash_s", .05, .35, .75, low=3000), t, -10, .3); m.put(c("leaves", .1, .3, 1.2, low=5000), t, -12)
    hum(147, 0, 44, -9, "bowl_low", .45, (1, 1.5)); breath(4, 14, -8, 200, 900)
    boom(14, -1, (78, 42), .9, (("blop", 1, W(r=.55)), ("bowl_high", 1, W(r=.66, d=2.8, low=4000)), ("splash_s", -4, W(r=.6, low=2500))), .35, thud=-5, wet=.5)
    for i in range(6): m.put(tone("bowl_high", 440 * SCALE["light"][i], d=1.5, low=4500), 16 + i * 1.7, -8 - .4 * i, .7)
    for t in (22, 31): m.put(sub(.5, 62, 44), t, -11, .1); m.put(sub(.4, 56, 42), t + 2, -14, .1)
    choir(12, 46, -5, .667, .45, notes=(1, 1.5)); bed("wicker", 20, 34, -12, .5, .8, low=4000); bed("foliage", 20, 38, -9, .4, .95, low=5000); bed("stream", 14, 34, -12, .3, .8, low=1800)
@move("open", 1.3, (24,), "Thorns rain down")
def thornbow_bramble_volley():
    # drawn upward, one shot into the sky, a sign opens over there
    m.put(c("creak_c", 0, .7, .9), 0, -4, .2); m.put(c("creak_a", 0, .6, .75), 3, -5, .2); breath(0, 9, -8, 250, 1300); m.strike(c("bow_b", r=.75), 9, -3, .4); m.strike(c("bow_a", r=.8), 9, -4, .4); m.put(c("arrow_b", r=.65), 9.4, -4, .5); air(12, -6, 600, 1900, 9, .35, wet=.5)
    hum(220, 9, 28, -9, "glass_rub", .8, (1, 1.2, 1.5)); choir(9, 70, -7, .5, .35, low=2200, notes=(1, 1.5))
    for i in range(10): m.put(c(("arrow_b", "arrow_c")[i % 2], r=.6 + .03 * i), 16.5 + .6 * i, -12 + .4 * i, .5)
    air(23, -2, 1700, 500, 11, .85, wet=.4)
    # the hail (24 to 37)
    boom(24, 3, (88, 32), 1.1, (("tree_hit", 1, W(r=.75)), ("arrow_wood", 2, W(r=.6)), ("splinter", -3, W(r=.8, d=.8, low=5000))), .15)
    for i in range(14): t = 25.4 + .85 * i; m.strike(c("arrow_wood", 0, .4, .7 + .06 * (i * 5 % 8), low=5500), t, -6 - .15 * i, .4); i % 3 or m.strike(c("thump_b", r=.9, low=900), t, -9); i % 2 or m.put(c("arrow_c", r=.8), t - 2.6, -11, .4)
    # arches of bramble cross over them, tighten, and three roses open
    for t, n, r, g in ((32, "creak_a", .5, -3), (37, "creak_c", .48, -4), (42, "creak_a", .42, -4)): m.put(c(n, .1, 1., r, low=4500), t, g, .4)
    bed("wicker", 30, 54, -5, .5, .6, low=5000); rumble(26, 54, -7, .4); snaps(34, 50, 10, -9); m.strike(c("tree_hit", r=1., low=2500), 47, -7, .4); m.strike(c("creak_b", r=.7), 47, -6, .4)
    for i, t in enumerate((49, 52, 55)): m.put(tone("bowl_high", 440 * (1, 1.2, 1.5)[i], d=2, low=5000), t, -7, .8); m.put(c("satin", .4 * i, .5, 1.1, low=5000), t, -10, .4)
    bed("leaves", 58, 76, -9, .3, .8, low=4500); bed("foliage", 56, 76, -7, .4, .85); m.put(c("creak_c", 0, .8, .42, low=2500), 60, -9, .4)

# ---- Dusk Acolyte: soft bells, moth wings, candle flames, a music box, warm voices
@move("hall", 1.1, (16,), "Moths of light settle")
def dusk_moth_light():
    m.put(c("cloth", r=.9, low=4000), 0, -8, .4); beat("satin", 0, 40, -6, 9, 1.1, 5000, .4, .4); beat("wing_b", 4, 34, -9, 7, 1.5, 3500, .4, .4, 5); breath(2, 16, -9, 220, 900); choir(0, 46, -10, .447, .4, notes=(1, 1.5, 2))
    for i, h in enumerate((392, 494, 587, 740)): note(h, 2 + 3.2 * i, -9 + .4 * i)
    boom(16, 2, (80, 44), .9, (("mbox", 0, W(r=0.749, d=3, low=3500)), ("bowl_low", 0, W(r=1.263, d=1.6)), ("wing_a", -4, W(r=.9, low=3000))), .25, thud=-5, wet=.5)
    for i, t in enumerate((20, 24.5, 29, 33)): note((784, 587, 494, 392)[i], t, -9 - .5 * i); m.put(c("wing_b", .1, .4, 1.8, low=4500), t - 1, -9, .4)
    shimmer(784, 17, 46, 14, -11, "light", .8, 0, back=.15); hum(196, 10, 46, -13, "bowl_sing", .4, (1, 1.5), low=1800)
@move("hall", 1.1, (14,), "Crook of light gathers")
def dusk_shepherds_hook():
    hum(147, 0, 40, -7, "bowl_sing", .4, (1, 1.5), low=1800); breath(0, 14, -5, 160, 1000, width=1.7); air(8, -5, 200, 800, 15, .7); m.put(c("creak_c", 0, .6, .6, low=3000), 0, -10); note(294, 2, -9); note(440, 6, -8)
    boom(14, 0, (82, 38), 1., (("mbox", 1, W(r=0.841, d=3, low=3500)), ("bowl_low", 0, W(r=.947, d=3)), ("swing_slow", -1, W(r=.8))), .3, thud=-3, wet=.5)
    air(20, -3, 1000, 180, 18, .4, wet=.4, width=1.7); m.put(c("creak_a", 0, 1., .55, low=2500), 16, -9, .4)
    for i in range(9): m.put(tone("jingle", 1175 * SCALE["open"][i * 2 % 5] / (1 + (i % 3 == 0)), d=.9, low=6000), 17 + 1.7 * i, -9 - .35 * i, .7)
    for i, t in enumerate((20, 25, 30)): m.strike(tone("mbox", 294 * (1, 1.25, 1.5)[i], d=2, low=4000), t, -8 - i, .7)
    choir(8, 42, -8, .667, .5)
@move("hall", 1.1, (18,), "Nine candles flare")
def dusk_nine_candles():
    for i in range(9): t = 1.2 + 1.7 * i; candle(t, -8 + .3 * i, .8 + .03 * i); note(294 * (1, 1.125, 1.25, 1.5, 1.667, 2, 2.25, 2.5, 3)[i], t, -8 + .2 * i, 1.2)
    breath(5, 18, -5, 180, 1300, "torch"); choir(2, 36, -7, .667, .5, notes=(1, 1.5)); bed("fire_bush", 3, 30, -9, .5, 1.1, low=3500)
    boom(18, 1, (90, 40), .9, (("fire_whoosh", 2, W(r=.85, low=6000)), ("mbox", -1, W(r=0.562, d=3, low=3500)), ("fire_hit", -1, W(r=.8))), .25, wet=.45); air(22, -5, 1300, 350, 12, .2, "torch")
    for i in range(9): t = 28 + 1.4 * i; m.put(lp(c("steam", 1.2, .3, .5), 1500), t, -17, .5); m.put(c("cloth", r=1.2, low=1800), t, -13 - .3 * i, .5)      # wick after wick goes out
    note(587, 30, -11); note(440, 35, -11); note(294, 40, -11)
@move("vault", 1., (12,), "Evening shadow stretches")
def dusk_long_shadow():
    m.put(c("cloth", r=.75, low=3000), 0, -5, .4); m.strike(c("thump_a", r=.9, low=1500), 3, -5, .4); m.strike(tone("mbox", 196, d=3, low=2500), 3, -7, .7); hum(98, 0, 38, -5, "bowl_low", .4, (1, 1.2, 1.5)); breath(3, 12, -5, 110, 600)
    boom(12, 1.5, (78, 34), 1.1, (("gong", -5, W(r=.944, d=3, low=1800)), ("cloth", 0, W(r=.5)), ("wing_a", 0, W(r=.5, low=2200))), .3, wet=.5)
    air(15, -3, 700, 130, 18, .25, "wind_howl", .5, 1.6); m.put(c("satin", .2, 1.4, .5, low=3000), 12, -5, .4); choir(12, 38, -5, .447, .35, low=1300, notes=(1, 1.2, 1.5))
    for i, t in enumerate((19, 23, 27, 31)): air(t, -7 - i, 180, 520, 9, .4, "wind_howl", .5); m.put(c("satin", .4 * i, .5, .6, low=2500), t - 2, -9, .5); note((466, 392, 349, 294)[i], t, -12, 1.4)
@move("hall", 1.4, (14,), "Lullaby winds round")
def dusk_lullaby():
    # a tune of this file's own, in G: it climbs like a question and comes down like an answer; the key of the box is wound first
    m.put(c("clock_wind", 0, .5, 1.2, low=4000), 0, -14, .3); choir(0, 54, -5, .447, .45, low=2000, notes=(1, 1.5, 2)); hum(98, 2, 52, -9, "bowl_low", .4)
    for t, h in ((3, 294), (5.5, 392), (8, 440), (10.5, 494), (17, 587), (19.5, 494), (22, 440), (24.5, 392), (28, 494), (30.5, 440), (33, 330), (36.5, 392), (40, 294), (45, 392)): note(h, t, -4 - .11 * t, 2., .7); note(h * 2, t + .15, -13 - .1 * t, 1., .8)
    boom(14, -1, (74, 40), 1., (("bowl_low", 0, W(r=1.263, d=4)), ("mbox", 0, W(r=0.374, d=3, low=3500))), .55, thud=None, wet=.6)
    for i, h in enumerate((392, 494, 587, 784)): m.strike(tone("mbox", h, d=2.4, low=5000), 14 + .12 * i, -2 - i * .5, .7)
    air(20, -9, 200, 600, 22, .4); beat("satin", 26, 52, -12, 1.4, .7, 2500, .4, .5); air(44, -9, 500, 140, 18, .3, wet=.5)
@move("hall", 1., (12,), "Stole wraps round")
def dusk_stole_of_mercy():
    m.put(c("satin", 0, 1.1, .85), 0, -2, .3); m.put(c("satin", 1.3, 1., .95), 4, -3, .3); air(8, -5, 250, 900, 13, .7); breath(0, 12, -8, 200, 1000); note(392, 3, -10); note(494, 7, -9)
    boom(12, 0, (84, 42), .9, (("cloth", 2, W(r=.7)), ("wing_a", 1, W(r=.65)), ("bowl_low", -1, W(r=1.263, d=3))), .3, wet=.45)
    choir(8, 46, -3, .447, .4, notes=(1, 1.5, 2)); hum(196, 10, 44, -10, "bowl_sing", .4, low=1800)
    for i in range(8): m.put(tone("jingle", 784 * SCALE["light"][i * 3 % 7], d=.8, low=5500), 14 + 1.9 * i, -12, .7); i % 2 or m.put(c("cloth", r=.9, low=4000), 15 + 1.9 * i, -9, .4)
    beat("satin", 36, 49, -5, 6, 1.1, 5500, .35, .4, 9); air(41, -8, 400, 1300, 14, .4); note(784, 38, -12)
@move("vault", 1.5, (26,), "Great lantern is lit")
def dusk_lantern_of_dusk():
    # frame, glass, chain: piece by piece
    choir(0, 72, -8, .447, .36, low=2400, notes=(1, 1.5, 2)); hum(98, 0, 70, -10, "bowl_low", .45, (1, 1.5)); breath(6, 25, -6, 130, 850)
    for i, t in enumerate((2, 5, 8, 11)): m.strike(c(("iron_bar", "metal_b", "gate", "metal_a")[i], 0, .8, (.45, .5, .9, .55)[i], low=3500), t, -8, .6); note((196, 247, 294, 392)[i] * 1.5, t, -8)
    m.put(tone("glass_a", 784, d=1.2, low=5000), 14, -10, .7); m.put(tone("glass_a", 988, d=1.2, low=5000), 16, -10, .7); m.put(c("chain_b", 0, 1., .8, low=4000), 17, -9, .5); m.put(c("match", .85, .9, .75, low=5000), 21, -4, .5)
    # the wick takes: evening light
    boom(26, 6, (80, 36), 1.2, (("mbox", 2, W(r=.374, d=.7, low=3500)), ("fire_whoosh", 1, W(r=.8, low=4000)), ("mbox", 0, W(r=.749, d=1.4, low=3500)), ("gong", -12, W(r=.708, d=4, low=1800))), .25, thud=-3, wet=.35)
    bed("torch", 26, 66, -13, .15, .6, low=1500); air(29, -13, 900, 220, 20, .2, "torch", .4)
    # rings of light come down, a thread to every friend
    for i, t in enumerate((34, 42, 50, 60)): m.strike(tone("bowl_low", (196, 220, 247, 196)[i], d=3, low=3000), t, -5 - i, .7); air(t + 2, -11, 700, 250, 14, .3); [note((587, 740, 880, 784)[i] * q, t + 1.5 + 1.8 * j, -8 - .8 * i) for j, q in enumerate((1, .75))]
    shimmer(784, 28, 66, 16, -13, "light", .9, 0, back=.1); note(392, 66, -10, 2.4); m.put(c("cloth", r=.8, low=1500), 72, -12, .5)

# ---- Ironvine Duelist: rapier steel, creaking iron, shears
def leaf(t, db, r=1.): m.strike(c(("sword_ring", "metal_b")[int(t * 7) % 2], 0, .7, .8 * r, low=6000), t, db, .5)
@move("small", .7, (5, 9, 13), "Rapier thrusts")
def ironvine_riposte():
    m.put(c("sword_draw", .1, .45, 1.2, low=7000), 0, -5, .3); m.strike(c("thump_a", r=1.2, low=1200), 2.4, -9)
    for t, r, g in ((5, 1.12, -1.5), (9, .85, -.7), (13, .98, 1.5)): air(t - .8, -2, 600, 2100 * r, 4, .75, r=1.2); boom(t, g, (135 * r, 55), .3, (("sword_ring", 1, W(r=r, low=8000)), ("sword_slide", -1, W(r=1.2 * r, d=.4, low=8000)), ("arrow_c", 0, W(r=1.1 * r))), .4, thud=-5); m.put(c("creak_b", 0, .25, 1.4 * r), t + .8, -11, .3)
    m.strike(tone("bowl_high", 880, d=1.4, low=6000), 13.5, -9, .7); m.put(c("sword_slide", 0, .7, .8, low=6000), 16, -9, .4); shimmer(880, 14, 24, 4, -15, "open", .7, 0)
@move("small", .9, (12,), "Iron vines weave")
def ironvine_basket_guard():
    m.put(c("hinge", 0, 1.2, .55, low=3500), 0, -6, .4); m.put(c("creak_a", 0, .9, .8, low=4000), 2, -6); bed("grind", 0, 12, -9, .8, .9, low=2500)
    for i in range(7): m.strike(c(("pruner", "metal_a", "pruner_b")[i % 3], 0, .4, .7 + .04 * i, low=5500), 2 + i * 1.35, -8 + .4 * i, .35)
    boom(12, 0, (90, 40), .8, (("gate", 1, W(r=.8, d=1.4, low=6000)), ("iron_bar", -1, W(r=.5, low=4500)), ("sword_clash", -5, W(r=.6, low=5000))), .3)
    hum(165, 8, 40, -8, "bowl_sing", .4, (1, 1.5), low=2200)
    for i in range(8): leaf(15 + 1.8 * i, -9 - .2 * i, .9 + .07 * (i * 3 % 5))
    m.put(c("hinge", 0, .9, .42, low=2500), 25, -11, .5); boom(34, -5, (120, 60), .4, (("spring_b", 1, W(r=1.5, d=1.2, low=4000)), ("sword_ring", -3, W(r=.8, low=6000))), .6, thud=None); grains("metal_a metal_b", 35, 44, 6, -13, (.7, 1.1), .6, low=5500)
@move("small", .8, (8, 10, 12.3), "Iron trellis is cut")
def ironvine_trellis_step():
    m.put(c("hinge", .1, .5, .9, low=4500), 0, -7); m.put(c("sword_draw", 0, .5, 1., low=7000), 1, -5); air(6.5, -2, 300, 1500, 9, .8)
    for i in range(3): m.strike(c(("hinge", "gate", "metal_b")[i], 0, .3, 1.3, low=4500), 1.8 + 1.1 * i, -10, .3)      # the panels spring up
    for i, t in enumerate((8, 10, 12.3)): boom(t, (1.5, -.5, -1.5)[i], (112 - 8 * i, 46), .45, (("sword_ring", 1, W(r=.75 + .08 * i, low=7000)), ("scissors", -1, W(r=.8, low=6000)), ("gate", -2, W(r=1.05 + .08 * i, d=.8))), .35, thud=-5); air(t + 1.6, -6, 1700, 500, 5, .3); grains("metal_a metal_b iron_bar", t + 1, t + 6, 4, -11, (.8, 1.3), .7, low=5500, d=.4)
    grains("metal_a metal_b sword_clash", 15, 28, 10, -11, (.7, 1.2), .6, low=5500); hum(247, 8, 28, -13, "glass_rub", .4)
@move("small", .9, (12,), "Garden shears snap")
def ironvine_garden_shears():
    m.put(c("hinge", 0, 1.1, .75, low=4000), 0, -5, .4); m.put(c("sword_slide", 0, 1., .6, low=5000), 1, -4, .4); m.put(c("sword_draw", 0, 1., .65, low=5500), 3, -7, .4); breath(2, 12, -8, 200, 1000)
    air(10.8, -2, 400, 1700, 6, .8); boom(12, 2, (100, 40), .7, (("scissors", 1, W(r=.55, low=7000)), ("pruner", 1, W(r=.5)), ("sword_clash", 0, W(r=.62, low=6500)), ("gate", -3, W(r=.8, d=1.2))), .1)
    m.strike(c("sword_ring", r=.55, low=5000), 12.6, -5, .5); m.put(c("sword_slide", 0, .8, 1., low=6500), 13, -7, .5); air(15, -6, 1500, 400, 9, .25)
    hum(196, 12, 34, -10, "bowl_sing", .2, (1, 1.5), low=2200); grains("leaves foliage", 16, 30, 7, -10, (.9, 1.3), .7, low=6000); m.put(c("hinge", 0, .8, .6, low=2800), 22, -11, .5)
@move("cave", 1., (14,), "Iron runners sprout")
def ironvine_creeping_runner():
    m.put(c("sword_draw", 0, .5, 1., low=6500), 0, -6, .3); air(4.6, -6, 400, 1500, 5, .8); m.strike(c("sword_slide", 0, .4, .9, low=6000), 5.6, -3, .3); m.strike(c("thump_a", r=.9, low=1200), 5.6, -3); bed("grind", 5, 20, -5, .5, .6, low=1500); rumble(2, 22, -6, .5); grains("stones coal", 6, 13.5, 10, -9, (.6, .9), 1.2, d=.3, low=2600, swell=4); m.put(c("hinge", 0, 1.1, .5, low=2000), 4, -9)
    for i, t in enumerate((14, 15.6, 17.2)): boom(t, 1.5 - 2.2 * i, (100 - 6 * i, 42), .5, (("sword_draw", 1, W(r=.9 + .08 * i, d=.9, low=6500)), ("iron_bar", -1, W(r=.55 + .06 * i, low=5000)), ("stones", -3, W(d=.6, r=.9))), .3 if not i else 1, thud=-3 if not i else None)
    for i in range(6): leaf(20 + 2 * i, -10 - .4 * i, .8 + .06 * i)
    hum(131, 12, 42, -11, "bowl_sing", .4, low=1800); m.put(c("hinge", 0, 1., .45, low=2200), 30, -11, .5); m.put(c("coal", 0, .9, .7, low=2500), 36, -12)
@move("hall", .9, (9, 24), "Blade wreath spins")
def ironvine_wreath_of_blades():
    m.put(c("sword_draw", 0, .6, .9, low=7000), 0, -4, .3); beat("sword_slide", 2, 24, -5, 7, .8, 5500, .35, .4, 10); beat("swing_slow", 1, 38, -4, 5, 1.2, 4000, .4, .4, 8); breath(0, 9, -7, 250, 1500)
    boom(9, 1.5, (105, 42), .6, (("sword_ring", 1, W(r=.75, low=7000)), ("sword_clash", -1, W(r=.8, low=6500)), ("swing_b", 1, W(r=.7))), .3)
    for i in range(7): leaf(12 + 1.4 * i, -10, 1. + .08 * (i * 2 % 5))
    air(22.6, -2, 300, 1400, 10, .85); boom(24, 0, (96, 38), .7, (("sword_ring", 1, W(r=.6, low=6500)), ("gate", -3, W(r=.95, d=1.)), ("swing_a", 0, W(r=.7))), .3); beat("sword_slide", 25, 40, -9, 10, .75, 4500, .15, .4, 3); m.strike(c("sword_slide", 0, .8, .7, low=5500), 33, -8, .4); hum(220, 9, 40, -13, "glass_rub", .4, (1, 1.5))
@move("vault", 1.3, (22,), "Iron rose bursts")
def ironvine_iron_bloom():
    # the lunge, the bud, petal on petal, each a tone higher
    m.put(c("sword_draw", 0, .5, 1., low=7000), 0, -4, .3); m.strike(c("thump_a", r=1.), 3.5, -6); air(3.6, -3, 400, 1700, 6, .7); m.strike(c("sword_ring", r=1., low=7000), 4.4, -4, .5)
    m.put(c("hinge", 0, 1.2, .45, low=3000), 5, -7, .5); bed("torch", 5, 24, -9, .8, .8, low=2500); rumble(5, 22, -7, .9)
    for i in range(8): t = 6.4 + 1.7 * i; m.put(c("sword_slide", 0, .7, .5 + .05 * i, low=5500), t - 1, -8 + .4 * i, .5); m.strike(c(("iron_bar", "gate")[i % 2], 0, .7, (.42, .8)[i % 2] + .03 * i, low=4000), t, -9 + .4 * i, .5)
    breath(8, 21.6, -3, 140, 1400, power=2.2); hum(110, 4, 60, -7, "bowl_sing", .33, (1, 1.5, 2), low=2500)
    # full bloom
    boom(22, 4, (82, 28), 1.4, (("sword_clash", 1, W(r=.5, low=6500)), ("gate", 1, W(r=.55)), ("shatter", -2, W(r=.6, low=6000)), ("gong", -2, W(r=.8, d=3.5, low=3000))), .1, wet=.45)
    air(26, -3, 1700, 300, 14, .2); grains("sword_ring metal_a metal_b sword_clash", 23.5, 42, 18, -7, (.6, 1.15), .7, .6, 6000, .6, hit=True); choir(20, 62, -9, .5, .3, low=2000, notes=(1, 1.5))
    m.put(c("steam", .1, 1.6, .5, low=2000), 27, -15, .5); bed("boil", 24, 46, -12, .2, .9, high=400, low=4000)
    # one leaf floats down
    for i in range(6): m.put(tone("bowl_high", 880 * (1, .84, .94, .75, .84, .667)[i], d=1.4, low=5000), 44 + 3.4 * i, -8 - .6 * i, .8); air(45 + 3.4 * i, -13, 900 - 80 * i, 400, 6, .5)
    m.strike(c("metal_b", 0, .6, .9, low=5000), 65, -11, .7)

# ---- Sparkwright Apprentice: electric hum, coils, springs, screws, switches, a fuse
def zap(t, db, r=1., d=.6): m.strike(c("shock", 0, d, r, low=6500), t, db, .4); m.put(c("arc", .5, d, 1.1 * r, low=5500), t, db - 5, .4)
@move("small", .8, (7,), "Test bolt jumps")
def sparkwright_test_discharge():
    m.strike(c("switch", r=1.), 1, -4, .3); rise_("mains", 90, 260, 1, 7, -5); bed("arc", 2, 7, -12, .95, .8, low=4500); breath(0, 7, -8, 300, 1700)
    boom(7, 2, (130, 40), .7, (("thunder_b", 0, W(d=1., r=1.1)), ("shock", 1, W(d=.5, r=.7, low=6500)), ("breaker", 0, W(r=.6))), .15); bed("arc", 7, 17, -2, .12, .8, low=5000); hum(165, 7, 18, -6, "mains", .15, low=1500)
    for i in range(4): zap(9 + 1.7 * i, -8 - i, .9 + .1 * i, .35)
    m.strike(c("gate", 0, .7, 1.2, low=4000), 11.5, -9); m.put(lp(c("steam", .2, 1.4, .55), 1500), 14, -14, .5); air(17, -7, 1500, 500, 14, .25, "torch"); m.strike(c("switch", r=1.25), 24, -11)
@move("small", 1., (14, 40), "Coil towers arc")
def sparkwright_twin_coils():
    m.strike(c("switch", r=1.1), .5, -5, .3)
    for i, t in enumerate((0, 3)): m.put(c("driver", .7, 1.6, .62 + .08 * i, low=3800), t, -7, .3); m.strike(c("ratchet", .08, .3, .8), t + 5, -9)
    grains("stones coal", 1, 11, 6, -11, (.7, 1.), d=.3, low=2800); rise_("mains", 60, 200, 2, 14, -6)
    boom(14, 2, (105, 38), .8, (("thunder_b", 0, W(d=1.2, r=.95)), ("shock_b", 1, W(r=.7, low=6000)), ("gate", -3, W(r=.7, d=1.))), .2); hum(100, 12, 50, -7, "mains", .5, (1, 1.5), low=1200)
    for i, t in enumerate((14.2, 22.2, 30.8)):      # three arcs climb the ladder
        x = sweep(loop("arc", .4 * (1 - .04 * i), .8 + .1 * i), ((0, 500), (1, 2600)), 1.8, .1); m.put(x * curve(len(x), (0, .2), (.85, 1), (1, 0)), t, -3, .4); rise_("mains", 130, 330 + 40 * i, t, t + 7.6, -9); m.strike(c("shock", 1.32, .25, 1., low=6000), t + 7.6, -7)
    boom(40, -2.5, (110, 44), .6, (("thunder_b", 0, W(d=.9, r=1.2)), ("shock", -1, W(d=.4, r=.8, low=6000))), .3); rise_("mains", 190, 70, 41, 52, -11); grains("metal_a shock_b", 46, 56, 4, -13, (.8, 1.1), .8, low=5000)
@move("small", .9, (14, 40), "Magnet hums")
def sparkwright_magnet_trick():
    m.strike(c("switch", r=.8), 1, -4, .3); rise_("mains", 40, 120, 1, 14, -4, (1, 1.5), 900); m.put(c("creak_a", 0, 1., .5, low=2500), 3, -10); breath(3, 14, -7, 120, 700)
    boom(14, 1, (76, 34), 1.1, (("gate", 1, W(r=.5, d=2., low=3500)), ("iron_bar", -1, W(r=.38, low=3000)), ("gong", -4, W(r=.6, d=3, low=1500))), .25); hum(120, 13, 40, -4, "mains", .5, (1, .5, 1.5), low=900)
    for t in (19, 25, 31): air(t, -7, 900, 160, 9, .75, width=1.7); m.put(c("swing_slow", rev=True, r=1.2), t - 3, -12, .3)
    for i in range(16): t = 15.5 + 21 * (i / 16) ** 1.1; m.strike(c(("metal_a", "metal_b", "nuts", "sword_clash")[i % 4], 0, .3, .75 + .06 * (i * 5 % 9), low=5500), t, -8 - .1 * i, .35)
    boom(40, -5, (90, 48), .4, (("switch", 2, W(r=.75)),), .4, thud=None); rise_("mains", 120, 45, 40, 47, -10, low=800)
    for i in range(10): m.strike(c(("metal_a", "nuts", "metal_b", "gate")[i % 4], 0, .4, .7 + .07 * (i * 3 % 7), low=5000), 42.2 + .75 * i, -7 - .5 * i, .4)
@move("small", .8, (11,), "Charged screws bore")
def sparkwright_loose_screws():
    m.put(c("nuts", 0, .9, 1.1, low=5500), 0, -6, .3); grains("metal_a metal_b", .5, 4, 5, -10, (1., 1.4), d=.2, low=6000); m.strike(c("swing_a", r=1.), 5, -5)
    for i in range(4): m.put(c("driver", .7, .5, 1. + .12 * i, low=4500), 4.6 + i, -8, .3); m.put(c("arrow_c", r=.9 + .1 * i), 6 + i, -10, .4)
    rise_("mains", 110, 260, 2, 11, -10)
    for i, t in enumerate((11, 14, 17, 20)): boom(t, 1 - 1.9 * i, (125 - 5 * i, 52), .35, (("breaker", 1, W(r=.8 + .08 * i)), ("shock", -1, W(s=1.32, d=.3, r=.8 + .08 * i, low=6000)), ("fire_hit", -3, W(r=1.4, d=.4)), ("driver", -3, W(s=1.75, d=.5, r=.9 + .1 * i, low=4500))), .4 if not i else 1, thud=-4)
    m.put(c("nuts", 1.5, 1.4, 1.2, low=5000), 24, -10, .4); grains("metal_a metal_b", 23, 35, 6, -12, (1.1, 1.5), .7, d=.3, low=6000); hum(200, 11, 30, -13, "mains", .2, low=1500)
@move("small", .9, (12,), "Circuit blows its fuse")
def sparkwright_short_circuit():
    for i, t in enumerate(12 - 11 * (1 - np.arange(10) / 10) ** .8): m.strike(c(("breaker", "breaker_b", "pruner")[i % 3], 0, .25, 1. + .05 * i, low=6000), t, -8 + .3 * i, .3); m.put(tone("glass_b", 440 * 1.122 ** i, d=.5, low=5000), t, -13, .5)
    rise_("mains", 80, 320, 0, 12, -4, (1, 1.5)); bed("fuse", 2, 13, -9, .95, .9, low=6000)
    boom(12, 2, (112, 36), .8, (("thunder_b", -1, W(d=.9, r=1.)), ("shock_b", 1, W(r=.65, low=6000)), ("fire_hit", 1, W(r=.8)), ("switch", 0, W(r=.55))), .12)
    for i in range(8): t = 14.5 + 1.5 * i + .5 * (i % 2); m.strike(c("breaker_b", 0, .4, .75 + .05 * (i * 3 % 5), low=5000), t, -7 - .4 * i, .4); m.strike(c("fire_hit", 0, .4, 1.5, low=3500), t, -9 - .4 * i, .4)
    bed("fuse", 12, 32, -7, .15, .75, low=4500); rise_("mains", 240, 45, 13, 32, -8); air(24, -8, 500, 180, 22, .4, "torch", .4); m.strike(c("switch", r=.9, low=3000), 36, -12, .4)
@move("small", .8, (6,), "Spring boots let go")
def sparkwright_spring_boots():
    m.put(c("creak_c", 0, .35, 1.3), 0, -5, .2)
    for i in range(5): m.strike(c("ratchet", .05, .18, .9 + .08 * i), .6 + .95 * i, -7 + .4 * i, .2)
    boom(6, 1, (150, 52), .6, (("spring", 2, W(r=1.25, d=1.6, low=5500)), ("swing_b", 0, W(r=.9)), ("shock", -5, W(s=1.32, d=.3, low=5500))), .3); air(8.6, -2, 500, 1900, 10, .3)
    for i in range(6): t = 8 + 2 * i; m.strike(c(("spring_b", "spring")[i % 2], .08, .6, 1.4 + .13 * i, low=5000), t, -7 - .8 * i, .5); m.put(c("swing_a", r=1.2), t - 1, -11, .3)
    m.strike(c("thump_b", r=1.1, low=1500), 21, -7); m.strike(c("spring_b", 0, .8, 1.1, low=3500), 21.3, -10, .4); hum(200, 6, 20, -13, "mains", .2, low=1500)
@move("vault", 1.3, (26,), "Overcharged orb goes off")
def sparkwright_overcharged_orb():
    # wound up: three rings of gauges, needles into the red, a soft warning
    m.strike(c("switch", r=.9), .8, -5, .3); m.put(c("clock_wind", 0, .9, 1.), 1, -7, .2); m.put(c("clock_wind", .9, .8, 1.25), 7, -7, .2); rise_("mains", 55, 330, 1, 25, -3, (1, 1.5), 2200); bed("arc", 3, 25, -10, .95, .75, low=4500)
    for i in range(3): m.strike(c("ratchet", .05, .3, .8 + .12 * i), 3 + 3.2 * i, -8, .3); m.put(lp(c("buzz", 0, .35, .8 + .06 * i), 1500), 11 + 2 * i, -11, .4); note(440 * (1, 1.2, 1.5)[i], 4 + 3.2 * i, -11, .8)
    # thrown, it hangs, swells, swallows its light
    m.strike(c("swing_b", r=.75), 17, -3); air(18, -5, 300, 1300, 8, .4); breath(17, 25.3, 0, 120, 2100, power=2.4, width=1.7); back("cymbal_rev", 25.4, -7, r=1.); m.put(c("shock", rev=True, d=.8, low=5000), 21, -9)
    # and goes off
    boom(26, 5, (92, 25), 1.8, (("thunder_a", 2, W(d=3, r=.95)), ("shock_b", 0, W(r=.6, low=6000)), ("gate", -2, W(r=.5)), ("fire_hit", 0, W(r=.6))), .05, wet=.45)
    bed("arc", 26, 46, -3, .1, .75, low=5000); hum(110, 26, 50, -7, "mains", .1, (1, 1.5), low=1300)
    for i in range(7): zap(28 + 2 * i, -7 - i * .7, .7 + .08 * (i * 3 % 5), .45)
    rumble(27, 58, -2, .25, .7); m.put(c("thunder_far", .3, 2.4, .85), 29, -5, .4); air(36, -3, 380, 120, 32, .3, "torch", .4, 1.8); rise_("mains", 160, 40, 46, 62, -13, low=900); grains("metal_a shatter", 38, 54, 6, -13, (.7, 1.1), .8, low=5000)
    # one bolt nut drops
    for i, t in enumerate((52, 60, 64, 65.4, 66.2)): m.strike(c("metal_a", 0, .35, 1.25 + .02 * i, low=6500), t, -7 - 1.8 * i, .5)

# ---- Mistwalker Ranger: rain, water, the hush of fog, reeds, a heron, the string of a crossbow
def drip(t, db, r=1.): m.put(c(("drop", "blop_b", "cave_drop")[int(t * 3) % 3], 0, .6, r, low=6000), t, db, .6)
def crossbow(t, db, r=1., duck=.2, extra=()): boom(t, db, (125 * r, 44), .5, (("breaker", 1, W(r=.7 * r)), ("bow_b", 3, W(r=.75 * r)), ("bow_a", 1, W(r=.7 * r)), ("arrow_wood", -3, W(r=.7 * r, d=.4))) + tuple(extra), duck)
@move("open", .9, (7,), "Rain-soaked bolt flies")
def mistwalker_rain_bolt():
    m.put(c("creak_b", 0, .5, 1.2), 0, -7, .2); m.strike(c("ratchet", .08, .2, .9), 3, -8); bed("rain", 0, 30, -11, .3, 1., low=5000); breath(0, 7, -9, 250, 1200)
    crossbow(7, 1, 1., .2, (("splash_s", 0, W(r=.9)),)); m.put(c("arrow_b", r=.7), 7.3, -2, .5); air(10.5, 0, 800, 2000, 10, .3, "stream", .4, 1.6); air(12, -3, 1600, 500, 14, .3, "wind"); bed("stream", 7, 24, -4, .25, 1.15, high=250); m.put(c("splash_s", .1, 1., .8), 11, -6, .4)
    for i in range(10): drip(16 + 1.3 * i, -7 - .4 * i, .9 + .09 * (i * 3 % 7))
@move("open", 1.3, (14,), "Fog rolls in")
def mistwalker_fog_bank():
    m.put(c("cloth", r=.6, low=1500), 0, -6, .5); breath(0, 14, -2, 110, 620, power=1., fall=6, width=1.8); choir(0, 60, -7, .5, .4, low=1200, notes=(1, 1.5)); bed("deep", 4, 60, -7, .4, .6, low=700)
    boom(14, -1, (66, 34), 1.4, (("wing_a", 1, W(r=.35, low=1100)), ("swing_slow", 1, W(r=.55, low=1600)), ("bowl_low", -4, W(r=.71, d=4, low=1200))), .5, thud=None, wet=.6)
    for i, t in enumerate((20, 29, 38, 47)): air(t, -3 - i, 420, 150, 22, .4, ("wind", "wind_howl")[i % 2], .5, 1.8)
    for i, t in enumerate((19, 26, 32, 40, 47)): m.put(tone("glass_rub", 440 * (1, 1.2, .9, 1.5, 1)[i], d=1.8, a=.5, b=.8, low=3000), t, -12, .9)
    for i, t in enumerate((10, 23, 35, 44, 53)): drip(t, -12, .75 + .06 * i)
    m.put(rate(c("crow", .65, .5, low=1400), .42), 30, -17, 1.)
@move("small", 1., (12,), "Curtain of rain falls")
def mistwalker_curtain_of_rain():
    bed("rain", 0, 50, -1, .3, 1., high=200); bed("rain_drops", 8, 46, -6, .3, .95, low=7000); breath(0, 12, -7, 250, 1500, "rain"); hum(294, 4, 46, -10, "glass_rub", .5, (1, 1.5)); choir(6, 44, -10, .667, .5)
    boom(12, 1, (90, 44), .7, (("splash_big", 2, W(s=.15, d=1.6, r=.95)), ("blop", 0, W(r=.7)), ("splash", 0, W(r=.9))), .4, thud=-6)
    for i in range(12): t = 14.5 + 2 * i; m.put(c(("blop_b", "drop", "blop")[i % 3], 0, .6, .8 + .1 * (i * 3 % 5)), t, -7 - .2 * i, .5); i % 3 or m.put(tone("bowl_high", 587 * SCALE["open"][i // 3 % 5], d=1.3, low=5000), t, -9, .8)
    air(42, -4, 500, 1700, 14, .35, "rain", .4, 1.7); m.put(c("satin", .3, .8, 1., low=5000), 40, -9, .4); drip(47, -10); drip(49, -12, 1.2)
@move("open", .8, (7, 12, 17), "Steps ripple through reeds")
def mistwalker_reed_step():
    bed("grass", 0, 28, -4, .4, 1.1); breath(0, 7, -8, 250, 1300); m.put(c("foliage", .3, .4, 1.3), 1, -6, .3); m.put(c("stream", 0, .5, 1.), 1, -11)
    for i, t in enumerate((7, 12, 17)): boom(t, 1 - 1.6 * i, (118 - 6 * i, 52), .4, ((("splash_s", "splash", "splash_s")[i], 1, W(r=.85 + .08 * i, d=.9)), ("blop", 0, W(r=.8 + .12 * i)), ("foliage", -1, W(s=(.3, 1.9, 1.1)[i], d=.6, r=1.1))), .4, thud=-6); m.put(c("creak_b", 0, .35, 1.5 + .1 * i), t + .8, -9, .3); m.put(c("wicker", .3 + i, .4, 1.1, low=6000), t + 1, -10, .3)
    air(10, -2, 400, 1600, 14, .4); air(20, -6, 1200, 400, 14, .3, "grass")
    for i in range(5): drip(20 + 2 * i, -9 - .6 * i, 1. + .08 * i)
@move("open", 1., (13,), "Heavy drops fly")
def mistwalker_three_drops():
    drip(0, -9)
    for i, t in enumerate((.6, 3.2, 5.8)): m.put(c(("blop", "blop_b", "blop")[i], 0, .7, .5 + .06 * i), t, -4, .5); m.put(tone("glass_rub", 294 * (1, 1.2, 1.5)[i], d=1., a=.2, low=3500), t, -9, .7)
    beat("deep", 2, 13, -7, 8, 1.2, 1500, .8, .3, 14); breath(5, 13, -5, 200, 1500, "stream")
    for i, t in enumerate((13, 16, 19)): boom(t, 1 - 1.7 * i, (120 - 8 * i, 46), .45, (("splash_s", 1, W(r=.8 + .07 * i, d=.9)), ("arrow_c", 1, W(r=.75 + .07 * i)), ("blop_b", 0, W(r=.6 + .08 * i))), .35 if not i else .7, thud=-5); air(t + 2.2, -3 - i, 700, 1800, 7, .3, "stream", .5, 1.6); m.strike(tone("bowl_high", 440 * (1, 1.2, 1.5)[i], d=2.2, low=4500), t + 1.5, -7, .8)
    bed("rain", 18, 40, -12, .4, 1., low=5000); [drip(25 + 2.2 * i, -9 - .7 * i, .8 + .07 * i) for i in range(6)]; choir(12, 40, -11, .667, .4)
@move("cave", 1.2, (20,), "Mist heron stabs")
def mistwalker_heron_strike():
    # it stands up out of the pool, shakes its wings, calls once, looks
    bed("stream", 0, 14, -4, .5, .75, low=2500); m.put(c("bubbles", 0, 1., .6), 1, -9, .5); breath(0, 12, -6, 130, 700); choir(0, 46, -8, .667, .4, low=1500, notes=(1, 1.2)); m.put(c("wing_b", .1, .9, .8, low=4500), 5, -4, .4); m.put(rate(c("crow", .62, .55, low=3000), .52), 10.2, -2, .7); drip(15.5, -9); drip(17.4, -9, 1.2)
    # the stab
    air(19, -2, 500, 1900, 5, .8); boom(20, 4, (98, 32), 1., (("splash_big", 2, W(s=.1, d=2.4, r=.85)), ("splash", 1, W(r=.7)), ("arrow_wood", 0, W(r=.6)), ("thump_b", 0, W(r=.7))), .08, wet=.4)
    grains("splash_s drop blop_b", 22, 32, 10, -8, (.8, 1.3), .7, .5, 6000, .5); bed("rain_drops", 21, 34, -9, .2, 1., low=6000)
    # it opens its wings and goes up
    for i, t in enumerate((31, 36.5, 42)): m.strike(c("wing_a", r=.55 + .06 * i, low=4000), t, -3 - 1.5 * i, .5); air(t + 1, -8 - i, 200, 700, 9, .4)
    air(44, -7, 300, 1200, 20, .4); shimmer(587, 32, 50, 7, -13, "minor", .8, 0); drip(48, -11, .9)
@move("open", 1.4, (26,), "Fog line splits")
def mistwalker_fogline_shot():
    # they kneel, draw, wait; all the fog comes to one line
    m.put(c("cloth", r=.7), 0, -7, .3); m.put(c("creak_a", 0, .7, .8), 2, -5, .2)
    for i in range(4): m.strike(c("ratchet", .05, .22, .75 + .06 * i), 4 + 1.6 * i, -7, .3)
    breath(4, 24.6, -1, 120, 1100, power=1.8, width=1.7); bed("deep", 2, 26, -9, .8, .7, low=900); hum(220, 8, 26, -5, "glass_rub", .95, (1, 1.5)); choir(0, 26, -8, .5, .85, low=1500)
    for i in range(4): m.strike(c("clock_box", .02, .1, .8, low=5000), 13 + 2.7 * i, -10, .5); m.put(tone("bowl_high", 440 * (1, 1.2, 1.5, 2)[i], d=1.2, low=5000), 13 + 2.7 * i, -11, .8)
    drip(20.5, -8, .9)
    # one silver bolt
    crossbow(26, 4, .85, .06, (("sword_ring", -3, W(r=.7, low=6000)), ("thunder_b", -4, W(d=.8, r=.8, low=4000)))); m.put(c("arrow_b", r=.55), 26.5, 1, .5); air(29.5, 0, 700, 2100, 10, .3, "wind", .5, 1.6)
    # the line opens lengthwise like a cut in the weather
    m.put(c("satin", .2, 1.6, .45, low=4000), 29, -2, .5); boom(31, -3, (72, 32), 1.2, (("cloth", 2, W(r=.42)), ("swing_slow", 1, W(r=.6))), .7, thud=-5, wet=.5); air(37, -5, 700, 140, 22, .3, "wind_howl", .5, 1.7)
    # and rain falls out of it for a moment
    bed("rain", 32, 66, -2, .3, .95, high=150); bed("rain_drops", 36, 64, -7, .3, .9, low=6500); choir(30, 68, -7, .667, .35, notes=(1, 1.5)); [m.put(tone("bowl_high", 587 * (1, .84, .75, .667)[i], d=2, low=4500), 38 + 6 * i, -8 - i, .8) for i in range(4)]
    for i in range(6): drip(56 + 2.3 * i, -8 - .8 * i, .8 + .07 * i)

# ---- The crossbow of the mistwalker and the living bow of the thornbow
@move("open", .3, (), "Crossbow is drawn")
def bow_rain_draw():
    m.put(c("creak_b", 0, .7, .85), 0, -1, .15); m.put(c("rope_slide", 0, 1.1, .8, low=2200), 1, -2, .2)
    for i in range(6): m.strike(c("breaker", 0, .3, .42 + .03 * i, low=1300), 1.6 + 2.1 * i, -3 + .3 * i, .2)
    m.strike(c("breaker_b", r=.5, low=1800), 15, 0, .3); breath(1, 16, -9, 200, 900, "rain"); hum(147, 1, 18, -10, "bowl_low", .9)
@move("open", .8, (1,), "Rain bolt flies")
def bow_rain_loose(): crossbow(1, 1, 1.05, 1); m.put(c("arrow_c", r=.75), 1.2, -1, .4); air(4, -3, 700, 1800, 8, .3, "stream", .5, 1.6); m.put(c("splash_s", .1, .6, 1.1), 2, -8, .4); drip(6, -9); drip(8.5, -11, 1.2)
@move("small", .3, (), "Living bow draws")
def bow_briar_draw(): m.put(c("creak_c", 0, .8, .95), 0, 0, .15); m.put(c("creak_a", .1, .6, 1.05), 2, -4, .15); bed("wicker", 0, 17, -4, .8, .8, low=5500); m.put(c("foliage", .3, .6, 1.25), 1, -7, .2); breath(2, 16, -9, 250, 1200); snaps(5, 15, 4, -9); hum(196, 2, 18, -12, "bowl_low", .9)
@move("open", .8, (1,), "Thorn arrow flies")
def bow_briar_loose(): boom(1, 1, (138, 54), .4, (("bow_a", 3, W(r=.9)), ("bow_b", 1, W(r=.9)), ("creak_b", -4, W(r=1.4, d=.35))), 1, thud=-7); m.put(c("arrow_b", r=.85), 1.2, -1, .4); air(3.5, -4, 700, 2000, 8, .3, wet=.4); m.put(c("foliage", 1.9, .7, 1.1), 1.6, -5, .3); grains("leaves", 4, 12, 4, -10, (.9, 1.2), .8, low=6000)
