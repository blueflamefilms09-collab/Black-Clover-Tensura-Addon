# The 57 old attacks that get a sound of their own (order and ticks of new_effects_1.md): Ember Archmage, Fenrir, Grace of the First Dawn, Clockwork Golem. Read by make_sounds_old1.py. All times in ticks; db is relative.
# They belong to the sounds these four already have in recipes.py: ember = the phoenix's cry, wing beats, deep fire, a chord on 233 Hz; Fenrir = chains, wolf, storm, ice; Grace = drops, silk, bowls and glass in D, the held voices; Clockwork = ratchets, brass, steam, the low bell.
# Where the table gives only a first and a last landing ("24 to 48"), the blows in between are spread evenly.
W = lambda **k: k
TICKS = dict(ember_phoenix_dart=36, ember_crown_flare=44, ember_pyre_lance=46, ember_meteor_rain=70, ember_phoenix_dive=52, ember_flame_wall=62, ember_phoenix_tears=60, ember_inferno_chain=46, ember_phoenix_nova=66, ember_rebirth_flame=72,
    gleipnir_chain_lash=30, gleipnir_rending_pounce=32, gleipnir_frost_howl=50, gleipnir_storm_fang=40, gleipnir_snap=48, gleipnir_lightning_maw=52, gleipnir_glacial_claw=38, gleipnir_aurora_howl=64, gleipnir_fang_storm=44,
    gleipnir_gjallar_howl=54, gleipnir_iron_fang_bite=34, gleipnir_skolls_chase=34, gleipnir_ice_spear_rain=56, gleipnir_chain_web=58, gleipnir_chain_snap_nova=72, gleipnir_fenrir_unleashed=60, gleipnir_storm_and_blizzard=86, gleipnir_ragnarok_bolts=70, gleipnir_world_ending_howl=90,
    firstdawn_dewdrop_mending=48, firstdawn_sepal_shelter=56, firstdawn_ribbon_glide=36, firstdawn_glass_petal_fan=42, firstdawn_six_slow_feathers=58, firstdawn_lily_pad_path=56, firstdawn_rosy_horizon=50, firstdawn_undertow_of_roots=58, firstdawn_morning_bell=62, firstdawn_quiet_pond=74, firstdawn_the_hour_before_sunrise=100,
    firstdawn_one_petal_each=56, firstdawn_crown_of_cut_glass=48, firstdawn_wings_drawn_close=56, firstdawn_slow_sunrise=66, firstdawn_lantern_for_the_lost=60, firstdawn_season_of_falling_petals=70, firstdawn_stillness_of_the_pond=72, firstdawn_the_dawn_waits_for_you=72, firstdawn_nightfall_undone=72, firstdawn_arms_of_the_morning=78,
    piston_punch=36, steam_vent_burst=50, clock_face_ram=38, gear_barrage=46, overclock=62, titans_descent=84, winding_wall=76)
BIG = ("ember_phoenix_nova", "ember_rebirth_flame", "gleipnir_chain_snap_nova", "gleipnir_world_ending_howl", "firstdawn_the_hour_before_sunrise", "firstdawn_arms_of_the_morning", "titans_descent")

def beat(what, t0, t1, db, hz, r=1., low=None, peak=.4, wet=.4, hz2=None, s=0):
    """a steady recording that flutters or whirls; hz = beats a second, hz2 = at the end"""
    x = loop(what, (t1 - t0) / 20, r, s); x = lp(x, low) if low else x; n = len(x); f = np.linspace(hz, hz2 or hz, n); m.put(x * (.12 + .88 * np.abs(np.sin(np.pi * np.cumsum(f) / SR)) ** 3) * curve(n, (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def rise_(what, hz0, hz1, t0, t1, db, notes=(1,), low=2600, wet=.3):
    """a held tone that is wound up (or down) from hz0 to hz1 and stops there"""
    x = src(what); n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n)
    for k, q in enumerate(notes): y = np.interp((np.cumsum(hz0 * (hz1 / hz0) ** (u ** 1.4)) * q / pitch(what)) % (len(x) - 9000) + 4000, np.arange(len(x)), x); m.put(ends(lp(y, low) * (.1 + .9 * u ** 1.5), .05, .03), t0, db - 2 * k, wet)
def bowl(hz, t, db, d=2.4, wet=.7, what="bowl_low", low=3500): m.put(tone(what, hz, d=d, low=low), t, db, wet)

# ---- Ember Archmage: long feathered flames, the phoenix's cry, black stone, white-hot iron
def cry(t, db, r=2.3, d=1.5, wet=.7): x = c("howl", .1, d, r, low=6000); m.put(x * curve(len(x), (0, 0), (.2, 1), (1, 0)), t, db, wet)
def flap(t, db, r=.6): m.strike(c("wing_a", r=r, low=4500), t, db, .4); m.put(c("fire_whoosh", .1, .7, 1.2 * r + .35, low=4500), t - 1.5, db - 3, .3)
def feathers(t0, t1, n, db): grains("satin", t0, t1, n, db, (.9, 1.3), .8, .5, 5000, .35); grains("crackle", t0, t1, n // 2 + 1, db - 3, (.8, 1.2), .8, low=5000)
@move("open", .8, (14, 15.6), "Two firebirds hatch and strike")
def ember_phoenix_dart():
    m.put(c("match", .95, .6, 1., low=5500, a=.02), .2, -4, .4); bed("torch", 0, 10, -5, .6, 1.2); [m.strike(c("glass_b", 0, .3, .8 + .2 * i, low=4500), 3.4 + 1.4 * i, -10, .5) for i in range(2)]
    cry(5, -7, 3., 1.3); cry(7, -8, 3.5, 1.4); beat("wing_b", 4, 14, -5, 9, 1.4, 5000, .7, .4, 13); air(11.5, -4, 500, 1800, 7, .6, "torch"); air(13.4, -5, 700, 2100, 6, .6, "torch")
    boom(14, 1, (112, 46), .5, (("fire_hit", 2, W(r=.95)), ("wing_a", 0, W(r=.95)), ("fire_whoosh", -1, W(r=1.15))), .25); boom(15.6, -1.4, (120, 52), .4, (("fire_hit", 2, W(r=1.15, d=.8)), ("wing_a", 0, W(r=1.1))), 1, thud=-5)
    bed("fire_bush", 14, 30, -6, .2, 1.); feathers(18, 34, 9, -9); [m.put(tone("bowl_high", 466 * q, d=1.3, low=4500), 17 + 2 * i, -11 - i, .8) for i, q in enumerate((1.5, 1.2, 1))]
@move("hall", .9, (16,), "Crown of fire lashes out")
def ember_crown_flare():
    bed("fire_bush", 0, 15, -6, .7, 1.); hum(233, 0, 16, -8, "glass_rub", .8, (1, 1.2, 1.5), low=3000)
    for i in range(7): m.strike(c("sword_ring", 0, .8, .62 + .06 * i, low=4500), .8 + 1.25 * i, -7 + .3 * i, .5); m.put(c("fire_whoosh", .1, .4, 1.3 + .06 * i, low=4000), .5 + 1.25 * i, -10, .3)      # seven spikes grow
    breath(9, 15.5, -4, 1700, 220, "torch"); m.strike(c("stove", 0, .5, .8, low=1500), 11, -9)
    boom(16, 2, (92, 36), .9, (("fire_whoosh", 3, W(r=.7)), ("fire_hit", 2, W(r=.75)), ("sword_ring", -5, W(r=.5, low=4000))), .15)
    for i in range(6): t = 17.6 + 1.1 * i; m.strike(c("fire_whoosh", .05, .6, 1.25 - .06 * i, low=4500), t, -4 - .7 * i, .35); m.strike(c("coal", 0, .3, .8, low=3000), t + .3, -9 - .5 * i, .3)      # petals along the ground
    air(21, -1, 1300, 200, 20, .2, "torch", .35, 1.8); bed("fire_bush", 17, 40, -4, .25, .8); grains("crackle fire_hit", 26, 42, 9, -12, (.8, 1.2), .8, low=4500); bowl(116.5, 17, -8, 2.5)
@move("open", 1., (16,), "White-hot lance is forged and flies")
def ember_pyre_lance():
    bed("stove", 0, 15, -4, .7, .9, low=2500); bed("torch", 0, 16, -6, .8, .9)
    for i, t in enumerate((1.4, 4.2, 6.8, 9)): m.strike(c("iron_bar", 0, .7, .9 + .06 * i, low=5000), t, -4, .5); m.strike(c("metal_b", 0, .5, .75 + .07 * i, low=4500), t, -7, .5); grains("fuse", t + .2, t + 1.8, 2, -11, (.9, 1.2), .7, d=.2, low=5000)      # hammered from the tip back
    m.strike(c("wing_a", r=.75), 11, -5, .4); rise_("glass_rub", 233, 932, 7, 15.6, -7, (1, 1.5), 4000); breath(8, 15.4, -5, 300, 1900, "torch")
    boom(16, 2, (102, 36), .8, (("sword_ring", 2, W(r=.55, low=5000)), ("fire_hit", 2, W(r=.7)), ("bow_a", 0, W(r=.45)), ("arrow_c", 1, W(r=.5))), .12)
    air(18.6, 2, 2100, 260, 13, .2, "torch", .4, 1.6); m.put(c("sword_slide", 0, 1.1, .7, low=5000), 16.6, -3, .5); m.strike(c("tree_hit", r=.8, low=3000), 21, -5, .4)
    for i in range(7): m.put(c("fire_whoosh", .1, .5, 1.05 + .04 * i, low=4000), 20 + 1.7 * i, -6 - .5 * i, .35)      # flames stand up along the furrow
    bed("fire_bush", 18, 44, -3, .3, .75); bed("stove", 20, 46, -9, .3, .7, low=1200); m.put(c("steam", .3, 1.2, .6, low=2500), 30, -12, .4)
@move("cave", 1., (24, 28, 32, 36, 40, 44, 48), "Meteors fall")
def ember_meteor_rain():
    m.strike(c("coal", 0, .5, .7, low=2500), .5, -8, .4); rumble(0, 60, -4, .5, .6); breath(0, 22, -6, 90, 700, "fire_bush", 1.6); hum(116.5, 0, 24, -9, "bowl_low", .9, (1, 1.2)); m.strike(c("thunder_far", 0, 2., .8, low=1500), 5, -8, .5)
    for i, t in enumerate((24, 28, 32, 36, 40, 44, 48)):
        big = (1, .3, .7, .1, .85, .2, .6)[i]; air(t - 1, -5 + big, 1900, 260, 9 if not i else 5, .85, "torch", .4)
        boom(t, -2.2 + 3 * big, (96 - 18 * big, 34), .6 + .5 * big, (("tree_hit", 1, W(r=.85 - .3 * big, low=3500)), ("fire_hit", 1, W(r=1. - .35 * big)), ("stones", -2, W(s=.4 * (i % 4), d=1.2, r=.85))), .35); grains("brick stones coal", t + 1, t + 3.4, 3, -9, (.6, 1.), d=.3, low=3000)
    bed("fire_bush", 24, 68, -4, .55, .65); grains("brick stones crackle", 50, 66, 10, -11, (.6, 1.), .7, low=3000); air(53, -6, 700, 140, 22, .2, "torch"); bowl(116.5, 50, -10, 3)
@move("open", 1., (20,), "Phoenix folds its wings and strikes")
def ember_phoenix_dive():
    breath(0, 8, -8, 150, 800, "torch"); flap(3.4, -3, .5); flap(8, -1, .46); cry(8.6, -5, 1.95, 1.5); choir(0, 18, -11, .795, .7, low=2400, notes=(1, 1.2, 1.5))
    m.strike(c("cloth", r=.6), 12, -4, .3); m.put(c("satin", .2, .5, .8, low=5000), 12, -5, .3); air(18.8, 1, 500, 2300, 13, .9, "wind", .3, 1.4); air(19.2, -2, 300, 1500, 9, .9, "torch")      # wings folded, only the wind
    boom(20, 4, (90, 28), 1.2, (("wing_a", 4, W(r=.42, low=4000)), ("fire_whoosh", 3, W(r=.6)), ("fire_hit", 1, W(r=.6))), .08)
    m.strike(c("wing_a", r=.5, low=4000), 23.4, -2, .45); air(24, 0, 1200, 200, 22, .2, "torch", .4, 1.8); bed("fire_bush", 20, 46, -4, .15, .8); cry(27, -13, 1.7, 1.4, 1.); feathers(28, 48, 11, -9); bowl(233, 24, -10, 2.5)
@move("small", 1., (14, 18), "Burning columns rise")
def ember_flame_wall():
    rumble(0, 20, -4, .6, .7); bed("grind", 0, 14, -2, .7, .6, low=2200)
    for i in range(4): t = 2 + 2.6 * i; m.strike(c(("thump_a", "brick")[i % 2], r=.55 + .04 * i, low=2200), t, -5 + .5 * i, .4); m.strike(c("gate", 0, .6, .8 + .05 * i, low=3500), t + 1.1, -9, .4)
    breath(5, 13.4, -7, 130, 700, "fire_bush")
    boom(14, 2, (76, 32), 1., (("tree_hit", 1, W(r=.55, low=3000)), ("brick", 2, W(r=.5)), ("stones", -2, W(d=1.2, r=.75)), ("gate", -3, W(r=.6, d=1., low=3000))), .18)
    boom(18, -1.5, (100, 42), .6, (("fire_whoosh", 3, W(r=.65)), ("fire_hit", 1, W(r=.7))), .5)      # the baskets catch
    bed("fire_bush", 15, 56, 0, .25, .75); beat("torch", 17, 56, -3, 1.6, .85, 4500, .3, .3, 1.2); [air(t, -6 - i, 250, 900, 12, .5, "torch", .35) for i, t in enumerate((25, 34, 43))]      # curtains in the wind
    m.put(c("hinge", 0, .8, .5, low=2000), 27, -12, .4); m.put(c("hinge", .2, .8, .42, low=1800), 38, -13, .4); hum(116.5, 16, 54, -10, "bowl_low", .3); bed("grind", 50, 64, -8, .4, .5, low=1500); grains("stones coal", 50, 62, 6, -11, (.6, .9), .8, low=2500)
@move("vault", 1.2, (22,), "Phoenix weeps golden tears")
def ember_phoenix_tears():
    choir(0, 58, -4, .795, .42, low=2800, notes=(1, 1.2, 1.5)); bed("fire_bush", 0, 50, -13, .4, .6, low=1200); m.strike(c("wing_a", r=.45, low=2000), 3, -7, .5); cry(6, -10, 1.45, 1.9, .9); hum(233, 2, 50, -8, "bowl_sing", .45, (1, 1.5), low=2200); breath(10, 21.4, -9, 200, 900, "torch", fall=0)
    for i in range(3): m.put(tone("cave_drop", 932 * (1, 1.2, 1.5)[i], d=.9), 11 + 3 * i, -9 + i, .9)
    boom(22, 0, (80, 46), .9, (("drop", 3, W(r=.4)), ("blop", 2, W(r=.5)), ("bowl_low", -3, W(r=.93, d=4)), ("bowl_high", -2, W(r=.75, d=3, low=5000))), .35, thud=-8, wet=.55)
    for i, t in enumerate((25, 28, 31, 34)): m.strike(c("drop", r=.48 + .05 * i), t, -4 - .7 * i, .7); m.put(c("blop", 0, .6, .6 + .06 * i, low=2500), t, -7 - i, .5); [m.put(tone("glass_b", 466 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i + j], d=1.2, low=5500, a=.012), t + .5 + .8 * j, -9 - j - .5 * i, .9) for j in range(3)]      # a crown of light opens on each
    m.put(c("fire_whoosh", 0, 1.4, .55, low=1800), 38, -11, .5); m.strike(c("wing_a", r=.42, low=1800), 48, -10, .5); bowl(116.5, 40, -9, 3)
@move("open", .9, (14, 19, 24, 29), "Burning chain leaps")
def ember_inferno_chain():
    m.put(c("chain_b", 0, 1.1, .85, low=5000), 0, -5, .3); bed("torch", 0, 13, -4, .7, 1.); [m.strike(c("metal_a", 0, .4, .6 + .06 * i, low=4500), 2 + 1.6 * i, -8 + .4 * i, .4) for i in range(6)]; x = c("tiger", .1, .9, 1.3, low=4000); m.put(x * curve(len(x), (0, 0), (.4, 1), (1, 0)), 8, -11, .5)
    breath(5, 13.4, -6, 250, 1500, "torch"); air(12.8, -4, 400, 1700, 6, .8, "torch")
    for i, t in enumerate((14, 19, 24, 29)):
        boom(t, 1 - .8 * i, (108 - 4 * i, 44), .5, ((("chain_a", "chain_c")[i % 2], 1, W(d=.8, s=0 if i % 2 == 0 else .7, r=.72 + .05 * i, low=5000)), ("fire_hit", 2, W(r=.85 + .08 * i)), ("gate", -5, W(r=.9 + .06 * i, d=.6, low=3500))), .3)
        i < 3 and (air(t + 2.8, -3, 350, 1300 + 150 * i, 5, .55, "torch"), m.put(c("chain_b", .2 * i, .45, 1. + .06 * i, low=5000), t + 1.2, -7, .4))      # the high arc to the next one
    bed("fire_bush", 13, 42, -5, .5, .9); grains("chain_a chain_b chain_c", 31, 42, 7, -9, (.7, 1.), .7, low=4500); grains("crackle", 30, 45, 5, -11, (.8, 1.2)); hum(116.5, 12, 40, -12, "bowl_low", .5, (1, 1.2))
@move("vault", 1.2, (26,), "Phoenix feathers unfold and sweep")
def ember_phoenix_nova():
    choir(0, 26, -5, .795, .9, low=2800, notes=(1, 1.2, 1.5)); air(4, -5, 130, 600, 12, .6, "torch", .4, 1.7); m.strike(c("wing_a", r=.45, low=3000), 3, -4, .5)
    for i in range(12): t = 5 + 1.05 * i; m.put(c("satin", .2 * i, .5, .75 + .03 * i, low=5000), t - .5, -7 + .2 * i, .4); m.put(tone("bowl_high", 233 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i % 6] * (1 if i < 6 else 2), d=1.4, low=4500), t, -9 + .2 * i, .7)      # twelve feathers, one by one
    beat("satin", 14, 25.5, -5, 11, 1., 5000, .85, .4, 17); breath(12, 25.4, -2, 160, 1500, "torch", 2.); cry(19, -8, 2.1, 1.1)
    boom(26, 5, (82, 26), 1.6, (("fire_whoosh", 4, W(r=.5)), ("wing_a", 3, W(r=.38, low=3500)), ("fire_hit", 2, W(r=.5)), ("gong", -7, W(r=.7, d=3.5, low=1800))), .07, wet=.45)
    for i in range(4): m.strike(c("wing_a", r=.55 + .05 * i, low=3500), 28.6 + 1.7 * i, -4 - 1.2 * i, .4)
    air(33, 1, 1300, 160, 32, .22, "torch", .4, 1.9); bed("fire_bush", 26, 60, -3, .15, .7); choir(26, 64, -9, .5305, .25, low=2000, notes=(1, 1.5)); feathers(38, 62, 14, -9); shimmer(466, 34, 58, 9, -14, "minor", .8, 0); bowl(116.5, 40, -9, 3)
@move("hall", 1.3, (30,), "Phoenix egg breaks open")
def ember_rebirth_flame():
    m.strike(c("coal", 0, .5, .7, low=2500), .5, -9, .4); grains("coal leaves", 0, 8, 5, -11, (.6, .8), d=.4, low=2200); bed("stove", 0, 30, -5, .7, .7, low=1200); hum(116.5, 0, 30, -7, "bowl_sing", .9, (1, 1.5, 2), low=1800)
    for i, t in enumerate((3, 8, 12.4, 16.2, 19.4, 22.2, 24.6, 26.6)): m.strike(lp(c("thump_b", r=.62), 500), t, -5 + .4 * i, .3); m.strike(lp(c("thump_a", r=.6), 420), t + 1.1, -9 + .4 * i, .3)      # a heart in the shell, quicker and quicker
    for i, t in enumerate((10, 17, 21, 24, 26, 27.6, 28.6)): m.strike(c(("ice_crack", "brick", "ice_rock")[i % 3], 0, .4, .7 + .05 * i, low=4000), t, -8 + .7 * i, .4); m.put(tone("glass_a", 466 * (1, 1.2, 1.5, 1.8, 2, 2.4, 3)[i], d=.8, low=4500), t + .2, -11 + .3 * i, .7)
    breath(20, 29.4, -5, 150, 1100, "torch")
    boom(30, 2, (82, 38), 1.2, (("ice_break", 0, W(r=.6, low=4000)), ("fire_whoosh", 3, W(r=.6, low=4000)), ("bowl_low", -4, W(r=.93, d=4)), ("wing_a", 1, W(r=.5, low=3500))), .15, wet=.5)
    cry(32, -9, 3.6, .9); cry(35.4, -9, 3.1, 1.1); cry(39.5, -9, 2.3, 1.6, .9)      # a chick, and it grows
    for i, t in enumerate((37, 42.5, 48.5)): m.strike(c("wing_a", r=.8 - .14 * i, low=3500), t, -5 - .5 * i, .45); m.put(c("fire_whoosh", 0, 1.1, .8 - .1 * i, low=2800), t - 1, -8, .4)
    choir(28, 76, -3, .795, .45, low=3000, notes=(1, 1.26, 1.5, 2)); bed("fire_bush", 30, 70, -8, .3, .7, low=3000)
    for i, h in enumerate((466, 587, 699, 932, 699, 587)): m.put(tone("bowl_high", h, d=2.2, low=4500), 36 + 4 * i, -9 - .4 * i, .8)
    air(54, -8, 700, 200, 20, .35, "torch", .5)

# ---- Fenrir: broken chains, storm, wolf, ice
def growl(t, db, r=.55, s=0, d=1.2, low=1800, wet=.35): x = c("tiger", s, d, r, low=low, a=.04); m.put(x * curve(len(x), (0, .2), (.4, 1), (1, 0)), t, db, wet)
def howl_(t, db, r=.75, s=.2, d=2.4, low=5000, wet=.7): m.put(ends(lp(rate(src("howl")[int(s * SR):int((s + d) * SR)], r), low), .12, .7), t, db, wet)
def links(t0, t1, n, db, r=(.7, 1.1), dense=1., swell=0.): grains("chain_a chain_b chain_c", t0, t1, n, db, r, dense, .35, 5000, .5, swell)
def bolt(t, db, r=1., d=1.2, k=0, extra=(), duck=.4): m.put(c("arc", .3 + .5 * k, .35, .9, low=6500), t - .8, db - 7, .4); boom(t, db, (94, 38), .7, ((("thunder_b", "thunder_a")[k % 2], 2, W(d=d, r=r)), ("shock_b", -5, W(r=.8, d=.6, low=5000))) + tuple(extra), duck, thud=-4)
def horn(hz, t0, t1, db, peak=.25, wet=.7):
    """a great war horn, made by calculation: a lip that speaks late and grows brighter the harder it is blown"""
    n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n); s = np.arange(n) / SR; e = curve(n, (0, 0), (.03, .5), (peak, 1), (.7, .8), (1, 0)); f = hz * (1 - .05 * np.exp(-s * 14)) * (1 + .004 * np.sin(2 * np.pi * 4.6 * s) * np.minimum(1, s * 2)); ph = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * ph + .3 * k * k) * np.exp(-k / (1.6 + 5.5 * e)) for k in range(1, 22)) * e; x += lp(rng.standard_normal(n), 900) * .05 * e; m.put(ends(lp(x, 2600), .02, .08), t0, db, wet)
@move("open", .8, (10,), "Broken chain cracks")
def gleipnir_chain_lash():
    m.put(c("chain_b", 0, .9, .8), 0, -3, .3); growl(0, -10, .7, .2, .6); m.put(c("creak_c", 0, .4, .7, low=3000), 2, -10); air(8.6, 0, 250, 2100, 9, .85); links(4, 9, 5, -8, (.9, 1.3), 1.3)
    boom(10, 1.5, (118, 44), .5, (("bow_a", 3, W(r=.7)), ("chain_a", 2, W(r=.75)), ("sword_clash", -2, W(r=.75, low=5000)), ("brick", -1, W(r=.7))), .15); bowl(294, 10.5, -8, 1.6, .7, "bowl_high")
    m.put(c("chain_b", .2, 1.5, .75, low=4500), 13, -3, .35); m.put(c("slide", .1, 1., .7, low=2500), 14, -5, .3); links(15, 26, 6, -9, (.7, 1.), .8); m.strike(c("gate", 0, .7, .85, low=3500), 22, -8, .4)
@move("open", .8, (10,), "Wolf claws tear")
def gleipnir_rending_pounce():
    growl(0, -2, .62, 0, .8, 2200); m.strike(c("thump_b", r=.8, low=1500), 3.4, -5); air(7.6, -1, 200, 1100, 9, .7, "wind_howl"); m.put(c("cloth", r=.8), 3.5, -8, .3)
    boom(10, 2, (104, 38), .7, (("tiger", 2, W(s=.55, d=.6, r=.8, low=4000)), ("thump_a", 1, W(r=.6)), ("splinter", 0, W(r=.9, d=.5, low=4500))), .15)
    for i in range(4): t = 10.8 + 1. * i; m.strike(c("sword_slide", .02 + .1 * i, .45, .62 + .05 * i, low=4500), t, -3 - .8 * i, .35); m.put(c("satin", .4 * i, .35, .6, low=4000), t, -5 - .8 * i, .3); air(t + .3, -7, 400, 1500, 3, .5)      # four claw tracks
    growl(16, -7, .5, .8, .9, 1500); hum(98, 11, 30, -9, "bowl_low", .3, (1, 1.0667), low=1200); grains("coal stones drop", 16, 29, 8, -11, (.5, .8), .8, low=2500)
@move("cave", 1.2, (16,), "Howl freezes the ground")
def gleipnir_frost_howl():
    m.put(c("cloth", r=.7, low=3000), 0, -8, .4); breath(0, 7, -5, 700, 200, "wind_howl"); growl(0, -7, .5, 0, .6); howl_(7.4, -2, .8, .25, 2.2); bed("wind_howl", 6, 44, -5, .35, 1.1, low=3000); breath(8, 15.5, -7, 250, 1500)
    boom(16, 3, (86, 34), 1.1, (("ice_break", 3, W(r=.6)), ("ice_rock", 2, W(r=.55)), ("thump_a", 0, W(r=.55))), .3, wet=.45); howl_(17, -4, .6, .6, 1.6, 3500, .9)
    for i in range(8): t = 18 + 1.5 * i; m.strike(c(("ice_break", "ice_rock", "ice_crack")[i % 3], 0, .6, .85 - .05 * i, low=4500), t, -4 - .5 * i, .45); i % 2 or m.put(c("ice_lake", .5 * i, .7, .75, low=3500), t, -7, .5)      # wave behind wave stands up
    air(24, -3, 900, 170, 26, .25, "wind_howl", .5); grains("ice_crack glass_b", 32, 48, 8, -12, (.7, 1.1), .8, low=4500, wet=.6)
@move("open", 1., (14, 19, 24), "Jaws of thundercloud snap")
def gleipnir_storm_fang():
    m.strike(c("thunder_far", 0, 1.6, 1., low=1800), 1.5, -4, .4); bed("mains", 0, 14, -9, .8, .8, low=1800); growl(3, -4, .5, 0, .8, 1600); beat("arc", 5, 14, -7, 5, .8, 5000, .9, .4, 12); breath(5, 13.4, -7, 180, 1000)
    for i, t in enumerate((14, 19, 24)): m.strike(c("gate", 0, .5, 1. + .08 * i, low=4500), t, -1 - i, .3); bolt(t, 1.4 - 1.1 * i, 1. + .08 * i, 1., i, (("tiger", -1, W(s=.6, d=.5, r=.9 + .08 * i, low=3500)),), .25); i < 2 and (air(t + 3, -5, 400, 1500, 4, .7), m.put(c("arc", 1. + i, .3, 1.1, low=6000), t + 2, -8, .4))
    m.strike(c("thunder_far", .5, 2.2, .9, low=1500), 28, -6, .6); grains("arc shock_b", 26, 37, 5, -13, (.8, 1.2), .7, low=5000, d=.2); air(30, -8, 600, 160, 14, .3)
@move("open", 1., (18,), "Golden chains burst")
def gleipnir_snap():
    m.put(c("chain_b", 0, 1.7, .62, low=4500), 0, -2, .3); bed("grind", 0, 10, -10, .5, .7, low=1800); links(2, 12, 8, -7, (.55, .8), 1.); growl(5, -3, .48, 0, .8, 1500); m.put(c("creak_a", 0, 1.2, .5, low=2500), 7, -4, .3); rise_("bowl_sing", 147, 311, 4, 17.4, -6, (1, 1.5), 2400)
    for i, t in enumerate((9.4, 12, 14, 15.4, 16.4)): m.strike(c("metal_b", 0, .6, .6 + .07 * i, low=4500), t, -5 + .5 * i, .5); m.strike(c("ice_crack", 0, .3, .7, low=3500), t, -9, .3)      # one link after another
    boom(18, 4, (96, 32), 1., (("chain_a", 3, W(r=.6)), ("gate", 2, W(r=.7)), ("sword_ring", -1, W(r=.55, low=4500)), ("bow_a", 1, W(r=.4)), ("tiger", -1, W(s=.5, d=.7, r=.7, low=3000))), .1)
    for i, t in enumerate((21, 22.8, 24.2, 26, 27.8, 30)): m.strike(c(("iron_bar", "gate", "metal_a")[i % 3], 0, .7, .55 + .06 * (i * 2 % 5), low=4000), t, -3 - .7 * i, .4); m.strike(c("thump_b", r=.7, low=1200), t, -6 - .7 * i, .3)      # big links plough in
    links(24, 42, 9, -10, (.7, 1.), .8); air(22, -4, 900, 200, 16, .2); bowl(147, 19, -7, 3.5)
@move("open", 1.2, (20,), "Lightning leaves the wolf's jaw")
def gleipnir_lightning_maw():
    m.strike(c("thunder_far", 0, 2., .85, low=1500), 2, -4, .5); growl(2, -2, .42, 0, .85, 1400); m.put(c("creak_a", 0, .9, .42, low=1500), 8, -8, .4); bed("mains", 4, 20, -7, .95, .9, low=2200); rise_("bowl_sing", 98, 392, 8, 19.4, -5, (1, 1.5), 2800); beat("arc", 9, 20, -7, 6, .9, 5500, .95, .4, 16)
    boom(20, 4, (90, 30), 1.1, (("thunder_b", 3, W(d=2.2, r=.85)), ("tiger", 1, W(s=.5, d=.8, r=.6, low=2800)), ("shock", -3, W(r=.7, d=1., low=4500))), .1)
    beat("arc", 20, 37, 0, 14, .7, 4500, .1, .35, 9); bed("mains", 20, 36, -4, .15, .7, low=1600); bed("wind", 20, 38, -3, .2, 1.2, low=2500); [m.strike(c("thunder_b", 0, .7, 1.2 + .1 * i, low=4500), t, -5 - i, .4) for i, t in enumerate((24, 27.5, 31))]      # the stream, and its branches
    m.strike(c("gate", 0, .6, .7, low=2500), 38, -6, .4); m.strike(c("thunder_far", 1, 2.4, .8, low=1300), 40, -7, .6); grains("arc", 39, 50, 4, -14, (.8, 1.1), .8, d=.2, low=5000)
@move("open", .9, (12, 16, 20), "Ice claws swipe")
def gleipnir_glacial_claw():
    growl(0, -4, .7, .1, .6, 2400); m.put(c("ice_lake", .3, .8, 1., low=4500), 2, -6, .4); grains("ice_crack", 3, 11, 5, -8, (.7, 1.1), 1.2, low=4000)
    for i, t in enumerate((12, 16, 20)):
        air(t - .8, -1, 250, 1500 - 150 * i, 6, .8); boom(t, .3 + .5 * i, (108 - 7 * i, 40), .6, (("ice_break", 3, W(r=.95 - .13 * i)), ("ice_rock", 1, W(r=.85 - .1 * i)), ("sword_slide", 0, W(d=.6, r=.7 - .05 * i, low=5000)), ("tiger", -5, W(s=.5, d=.4, r=1. - .1 * i, low=3500))), .25)
    hum(311, 13, 28, -11, "glass_rub", .7, (1, 1.5), low=3000)
    for i, t in enumerate((25.4, 26.8, 28.4)): m.strike(c(("shatter", "ice_break", "shatter")[i], r=.7 + .08 * i, low=5000), t, -4 - i, .45)
    grains("ice_crack shatter glass_b ice_rock", 26, 38, 12, -9, (.8, 1.4), .7, low=5000)
@move("vault", 1.3, (22,), "Wolves answer under the aurora")
def gleipnir_aurora_howl():
    bed("grind", 0, 12, -5, .4, .55, low=1800); m.strike(c("thump_a", r=.55, low=1500), 2, -5); m.strike(c("thump_b", r=.5, low=1300), 11, -4); grains("stones", 3, 11, 4, -11, (.7, .9), low=2500); breath(12, 21, -7, 180, 800, "wind_howl")
    howl_(15.6, 0, .92, .15, 2.6); boom(22, 0, (76, 40), 1.1, (("bowl_low", 0, W(r=.94, d=4)), ("wing_a", 0, W(r=.42, low=2200)), ("gong", -7, W(r=.94, d=3.5, low=1600))), .5, thud=-3, wet=.55)
    hum(294, 20, 66, -4, "glass_rub", .4, (1, 1.2, 1.5), low=2800); choir(18, 66, -5, .561, .45, low=2200, notes=(1, 1.5, 2)); [air(t, -7, 300, 1100, 16, .5, wet=.5) for t in (26, 37, 48)]      # long folds of light
    for i, (t, r) in enumerate(((29, 1.12), (33.5, .8), (38, 1.), (43, .7))): howl_(t, -9 - .5 * i, r, .3, 1.7, 3500, 1.); m.put(c("gallop", .3 * i, .8, .9, low=1600), t + 1, -9, .4); m.strike(c("wing_a", r=.7, low=2500), t + 6, -9, .5)      # four ghost wolves
    shimmer(587, 24, 60, 12, -14, "minor", .9, 0)
@move("open", .9, (8, 14, 20, 26, 32), "Wolves whirl and snap")
def gleipnir_fang_storm():
    growl(0, -3, .72, .1, .6, 2600); breath(0, 7.4, -6, 200, 1100, "wind_howl"); beat("wind_howl", 4, 38, 0, 3.4, 1.3, 3500, .5, .35, 4.6); beat("satin", 6, 36, -9, 7, .7, 4000, .5)
    for i, t in enumerate((8, 14, 20, 26, 32)):
        r = (.95, .75, 1.08, .82, .68)[i]; boom(t, -.6 + .4 * i, (108 - 4 * i, 42), .5, (("gate", -1, W(r=1.15 * r, d=.4, low=4500)), ("tiger", 2, W(s=(.55, 0, .6, .3, .55)[i], d=.55, r=r, low=3800)), ("sword_slide", -1, W(s=.1, d=.4, r=.7, low=4500)), ("coal", -3, W(d=.5, r=.8, low=3000))), .35)
        m.strike(c("pruner_b", 0, .2, .7, low=3000), t + 2.2, -6, .3); air(t + 3, -5, 350, 1300, 5, .5); i < 4 and m.strike(c("pruner", 0, .2, .75, low=3000), t + 3.8, -7, .3)      # teeth by turns
    grains("coal stones leaves", 10, 42, 12, -10, (.7, 1.), low=3000); howl_(34, -9, 1., .3, 1.2, 3500, .9); air(38, -5, 900, 180, 14, .25, "wind_howl")
@move("vault", 1.4, (16, 28), "Gjallarhorn sounds")
def gleipnir_gjallar_howl():
    bed("grind", 0, 9, -6, .5, .6, low=1800); m.strike(c("metal_b", 0, .7, .6, low=4000), 3, -7, .5); m.put(c("chain_a", 0, .6, .8, low=4500), 5, -9); [bowl(147 * q, 6 + 2 * i, -10, 1.8) for i, q in enumerate((1, 1.2, 1.5))]; breath(8, 15.3, -3, 900, 200, "wind_howl", 1.5)
    for i, (t, hz) in enumerate(((16, 73.5), (28, 98))):
        horn(hz, t - .3, t + 22, 0 - i, .1); horn(hz * 1.5, t, t + 19, -7 - i, .12); boom(t, 3 - .5 * i, (78, 34), 1.2, (("gong", -3, W(r=.7 + .1 * i, d=3, low=1500)), ("wing_a", 2, W(r=.4, low=2500)), ("thump_a", 0, W(r=.55))), .3, wet=.5)
        howl_(t + .8, -6, .62 + .12 * i, .5, 1.6, 3000, .9); air(t + 4.5, -5, 1000, 160, 14, .25, "wind", .45, 1.8); m.put(c("steam", 0, 1., .5, low=1500), t + 1, -9, .4)      # pressed snow rolls out
    rumble(16, 50, -5, .3); bed("wind_howl", 26, 58, -8, .4, .9, low=2000); m.strike(c("metal_a", 0, .6, .6, low=3500), 49, -11, .6)
@move("open", .9, (12,), "Iron jaw slams shut")
def gleipnir_iron_fang_bite():
    m.put(c("hinge", 0, .9, .7, low=3000), 0, -4, .35); [m.strike(c("ratchet", .08, .2, .6 + .03 * i, low=3000), 1 + 1.7 * i, -5 + .4 * i, .3) for i in range(5)]; m.put(c("spring", 0, .6, .7, low=2500), 6, -9, .3); growl(4, -5, .48, 0, .7, 1500); air(11.2, -2, 250, 1200, 4.5, .85)
    boom(12, 3, (100, 34), .8, (("gate", 3, W(r=.62, d=1.4)), ("sword_clash", 1, W(r=.6, low=5000)), ("door_slam", 1, W(r=.8, d=.7, low=3000)), ("metal_b", 0, W(r=.5))), .1)
    grains("fuse", 12.6, 17, 4, -13, (.7, .9), .7, d=.25, low=3500); m.put(c("creak_b", 0, .7, .5, low=2500), 15, -7, .4)
    for i, t in enumerate((18, 22, 26)): m.strike(lp(c("thump_b", r=.62), 480), t, -3 - i, .3); m.strike(lp(c("thump_a", r=.6), 400), t + 1.2, -6 - i, .3)      # the thread of life beats back to him
    hum(147, 14, 34, -8, "bowl_sing", .5, (1, 1.2), low=1500); back("glass_rub", 29, -12, .5, low=2500, r=.8); growl(25, -9, .45, 1., .7, 1100)
@move("open", .9, (8,), "Wolf runs in ice and lightning")
def gleipnir_skolls_chase():
    growl(0, -5, .75, .2, .5, 2600); m.put(c("gallop", 0, 1.7, 1.15, low=3000), .2, -1, .25); breath(0, 7.4, -5, 200, 1300); m.strike(c("thump_b", r=.8, low=1500), 1.2, -5)
    boom(8, 2, (106, 40), .6, (("swing_b", 2, W(r=.65)), ("ice_break", 1, W(r=.85)), ("thunder_b", 0, W(d=.9, r=1.1)), ("tiger", -2, W(s=.5, d=.5, r=.9, low=3500))), .2)
    air(11.4, 1, 350, 1700, 14, .35); m.put(c("gallop", .6, 1.4, 1.2, low=2500), 9, -4, .3)
    for i in range(9): t = 9.6 + 1.25 * i; m.strike(c(("ice_break", "ice_crack", "ice_rock")[i % 3], 0, .5, 1.1 - .03 * i, low=5500), t, -4 - .5 * i, .4); i % 2 or m.put(c("arc", .4 * i, .25, 1., low=6000), t + .5, -9 - .3 * i, .4)      # blades of ice, lightning along them
    howl_(17, -9, 1.05, .3, 1.2, 4000, .9); bed("arc", 12, 32, -13, .4, .8, low=4000); grains("ice_crack glass_b", 22, 33, 7, -11, (.9, 1.3), .8, low=5000)
@move("hall", 1., (20, 23, 26, 29, 32, 35), "Ice spears rise and fly")
def gleipnir_ice_spear_rain():
    rumble(0, 18, -7, .6)
    for i in range(6): t = 1.2 + 2 * i; m.strike(c(("ice_break", "ice_rock")[i % 2], 0, .8, .6 + .05 * i, low=4000), t, -5 + .2 * i, .4); m.put(c("ice_lake", .6 * i, .7, .8 + .05 * i, low=4000), t + .2, -8, .4); m.put(tone("glass_a", 196 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i], d=1.2, low=4000), t, -9, .7)
    m.put(c("creak_b", 0, .8, .5, low=2500), 14, -7, .4); hum(196, 8, 36, -8, "glass_rub", .5, (1, 1.5), low=2600); breath(13, 19.4, -7, 250, 1300)
    for i, t in enumerate((20, 23, 26, 29, 32, 35)): m.put(c("arrow_c", r=.6 + .03 * i), t - 1.6, -4, .4); air(t - .5, -5, 600, 2000, 3.4, .8); boom(t, .8 - .5 * i, (106 + 3 * i, 44), .45, (("ice_rock", 3, W(r=.7 + .05 * (i * 2 % 5))), ("ice_break", 1, W(r=.75 + .05 * (i * 3 % 5), d=.8)), ("arrow_wood", 0, W(r=.55, low=3000))), .35)
    for i in range(6): m.put(tone("glass_a", 392 * (1, .9, .75, 1, .6, .5)[i], d=1.4, low=4000), 37 + 1.6 * i, -9 - .5 * i, .8)      # they ring where they stand
    bed("wind", 34, 58, -9, .4, 1., low=1800); m.put(c("satin", .3, .9, .7, low=3500), 41, -10, .4); grains("ice_crack", 40, 54, 5, -13, (.8, 1.2), low=4500)
@move("open", 1., (16,), "Chain web pulls tight")
def gleipnir_chain_web():
    for i, t in enumerate((1.6, 4, 6.2, 8.2)): m.strike(c("thump_a", r=.75 - .04 * i, low=2000), t, -2 - .3 * i, .35); m.strike(c("brick", 0, .5, .7, low=2800), t, -5, .3); m.put(c("grind", .7 * i, .35, 1., low=2500), t - 1, -7, .3); growl(t + .3, -11, .9 + .05 * i, .5, .35, 2500)      # four wolf stakes
    for i in range(4): t = 9.6 + 1.3 * i; m.put(c(("chain_a", "chain_b")[i % 2], .1, .7, 1. + .06 * i, low=5500), t, -4 + .4 * i, .35); air(t + .6, -7, 400, 1600, 3.5, .5)
    boom(16, 2.5, (98, 38), .8, (("chain_c", 2, W(s=.7, d=.9, r=.65)), ("gate", 1, W(r=.75, d=1.)), ("rope_slide", -4, W(r=.8, d=.5, low=3000)), ("metal_b", 0, W(r=.5, low=4000))), .15)
    for i, t in enumerate((18.4, 20.4, 22)): m.strike(c("chain_a", 0, .6, .75 + .08 * i, low=4500), t, -5 - i, .4); m.put(c("creak_c", .2 * i, .5, .55, low=2500), t, -8, .3)
    hum(147, 14, 56, -4, "bowl_sing", .3, (1, 1.5, 2), low=2200); hum(294, 16, 54, -10, "bowl_low", .4); [m.put(c("chain_b", .3 * i, .8, .6, low=3500), 27 + 7 * i, -8 - i, .4) for i in range(3)]; [m.put(tone("bowl_high", 294 * q, d=1.6, low=4000), 24 + 5 * i, -10, .8) for i, q in enumerate((1, 1.2, 1.5, 1.2, 1))]; links(47, 58, 7, -8, (.7, 1.), .8)
@move("vault", 1.4, (30,), "The last link breaks")
def gleipnir_chain_snap_nova():
    m.put(c("chain_b", 0, 1.8, .42, low=3000), 0, -1, .35); m.put(c("chain_c", 0, 1.6, .42, low=2800), 11, -2, .35); bed("grind", 1, 28, -6, .7, .45, low=1500); rumble(0, 32, -3, .8, .6)
    [m.strike(c("gate", 0, .9, .5 + .02 * i, low=2500), 3 + 3.4 * i, -5 + .4 * i, .4) for i in range(6)]; m.put(c("creak_a", 0, 2.2, .42, low=2000), 14, -3, .35); growl(18, -3, .42, 0, .8, 1300)
    rise_("bowl_sing", 98, 466, 10, 28, -4, (1, 1.5, 2), 3000); breath(16, 28.6, -4, 120, 900, power=2.); m.put(tone("glass_a", 932, d=1., low=5000), 27, -7, .8); m.strike(c("ice_crack", 0, .5, .5, low=3500), 28, -6, .4)      # one link glows white
    boom(30, 6, (86, 25), 1.7, (("gate", 3, W(r=.45, d=2.5)), ("chain_a", 3, W(r=.45)), ("sword_ring", 0, W(r=.42, low=4000)), ("thunder_b", 1, W(d=2., r=.75, low=4000)), ("bow_a", 1, W(r=.32)), ("gong", -6, W(r=.55, d=4, low=1500))), .06, wet=.45)
    beat("chain_b", 31, 52, -1, 5, .55, 3500, .15, .4, 2.5); air(37, 0, 900, 140, 30, .25, "wind_howl", .4, 1.8)      # the whole loop flies
    for i, t in enumerate((40, 43, 45.4, 48.6, 52, 56, 60)): m.strike(c(("iron_bar", "gate", "chain_c")[i % 3], 0, .9, .45 + .04 * (i * 2 % 5), low=2800), t, -4 - .9 * i, .5); m.strike(c("thump_a", r=.55, low=1000), t, -6 - .9 * i, .4)
    howl_(50, -10, .7, .2, 2., 3000, 1.); links(46, 70, 9, -12, (.55, .8), .8); bowl(98, 32, -6, 4.5)
@move("open", 1.2, (20, 23.6), "Collar falls, the wolf runs free")
def gleipnir_fenrir_unleashed():
    hum(147, 0, 20, -7, "bowl_sing", .9, (1, 1.5), low=2000); m.strike(c("metal_b", 0, .6, .6, low=3500), .5, -7, .5); m.put(c("hinge", 0, 1.1, .45, low=2200), 1, -4, .4); m.put(c("creak_a", .3, 1., .5, low=2500), 8, -6, .4); m.strike(c("metal_b", 0, .7, .55, low=4000), 6, -6, .5); m.strike(c("metal_b", 0, .7, .6, low=4000), 13, -5, .5); breath(9, 19.3, -5, 160, 1100, "wind_howl"); m.strike(c("ice_crack", 0, .4, .7, low=4000), 17.4, -6, .4)
    boom(20, 2.5, (88, 34), 1.1, (("gate", 2, W(r=.55, d=2.)), ("gong", -3, W(r=.8, d=3, low=2000)), ("thump_a", 1, W(r=.5))), .15); boom(23.6, -1.5, (84, 34), .8, (("gate", 1, W(r=.5, d=1.6)), ("bowl_low", -5, W(r=.75, d=3)), ("thump_b", 1, W(r=.55))), .6)      # one half, the other half
    howl_(22, -1, 1., .1, 2.6, 5000, .8)
    for i, t in enumerate((27, 33.5, 39.5, 45)): air(t, -1 - i, 220, 1400 - 120 * i, 9, .5, "wind_howl", .4, 1.6); m.put(c("gallop", .2 * i, 1.1, 1. + .04 * i, low=2200), t - 3, -5 - i, .35)      # round and through
    choir(20, 60, -9, .561, .4, low=1600, notes=(1, 1.5)); grains("ice_crack satin", 26, 52, 9, -12, (.9, 1.3), low=4500); howl_(44, -11, .8, .4, 1.5, 3000, 1.)
@move("cave", 1.3, (20, 31.5, 43, 54.5, 66), "Storm and blizzard take turns")
def gleipnir_storm_and_blizzard():
    bed("wind_howl", 0, 88, -2, .5, .8); m.strike(c("thunder_far", 0, 2.6, .8, low=1600), 2, -3, .5); growl(5, -5, .4, 0, .85, 1200); howl_(9, -8, .6, .5, 1.6, 2500, 1.); rumble(0, 80, -5, .5, .7); breath(8, 19.4, -5, 700, 150, "wind_howl")
    for i, t in enumerate((20, 43, 66)): bolt(t, 2.4 - .6 * i, .85 + .06 * i, 2., i, (("tiger", -2, W(s=.3, d=.9, r=.5, low=2200)),), .2); [m.strike(c("thunder_b", 0, .8, 1.15 + .1 * j, low=4500), t + 2.6 + 2.2 * j, -4 - 2 * j, .5) for j in range(2)]
    for i, t in enumerate((31.5, 54.5)):
        breath(t - 6, t - .6, -5, 900, 200, "wind"); boom(t, 1 - .3 * i, (76, 34), 1., (("wing_a", 3, W(r=.4, low=3000)), ("ice_break", 1, W(r=.6, low=4500)), ("splash_big", -3, W(s=.1, d=1., r=.5, low=2500))), .3); air(t + 3.4, 2, 1900, 350, 12, .25, "wind", .35, 1.9)
        grains("ice_rock ice_crack shatter", t + .6, t + 8, 14, -6 - i, (1., 1.6), .8, d=.25, low=5500, wet=.3)      # sheets of snow, hail
    m.strike(c("thunder_far", 1, 3., .8, low=1300), 74, -8, .6); air(76, -6, 500, 130, 20, .3, "wind", .5); m.strike(c("cloth", r=.45, low=1200), 80, -9, .4)
@move("vault", 1.2, (18, 24, 30, 36, 42, 48), "Spears of lightning strike")
def gleipnir_ragnarok_bolts():
    bed("wind_howl", 0, 60, -8, .4, .7, low=1500); rumble(0, 56, -6, .5, .7); howl_(0, -8, .75, .2, 1.3, 3000, 1.)
    for i, t in enumerate((3, 6.4, 9.2, 11.6, 13.6, 15.2)): m.strike(c(("ice_break", "ice_crack")[i % 2], 0, .8, .45 + .04 * i, low=3500), t, -5 + .7 * i, .6); m.put(c("ice_lake", .7 * i, .6, .55, low=2800), t + .3, -8, .5)      # the sky splits like ice
    breath(8, 17.4, -7, 200, 1100)
    for i, t in enumerate((18, 24, 30, 36, 42, 48)):
        m.put(c("arrow_c", r=.55 + .03 * i), t - 1.8, -5, .5); bolt(t, 2 - .45 * i, (.85, 1.05, .92, 1.15, .8, 1.)[i], 1.2, i, (("sword_ring", 1, W(r=.5 + .05 * (i * 2 % 5), low=4500)), ("iron_bar", -1, W(r=.5, low=3500))), .22); m.put(c("arc", .6 * (i % 6), .5, .8, low=5000), t + 2, -8, .4)      # it sticks and crackles
    bed("arc", 24, 68, -12, .6, .75, low=4000); bed("mains", 24, 70, -12, .5, .7, low=1200); m.strike(c("thunder_far", .5, 3., .8, low=1300), 54, -6, .6); [m.put(tone("sword_ring", h, d=1., low=3500), 53 + 4 * i, -11 - i, .8) for i, h in enumerate((880, 740, 587))]
@move("vault", 1.5, (36,), "A howl that ends everything")
def gleipnir_world_ending_howl():
    # night rises behind him; the ice complains
    rumble(0, 40, -1, .85, .55); choir(0, 35, -5, .42, .85, low=1100, notes=(1, 1.2, 1.5)); growl(2, -4, .36, 0, .8, 1000); bed("wind_howl", 0, 30, -4, .3, .7, low=1500); m.strike(c("ice_rock", r=.5, low=2500), .6, -5, .5); [m.put(c("ice_lake", .8 * i, 1.1, .5, low=2200), 5 + 5 * i, -6, .5) for i in range(5)]; m.strike(c("thunder_far", 0, 2.2, .7, low=1000), 8, -6, .6)
    # it breathes in: everything leans towards it
    breath(12, 34.4, 2, 1100, 120, "wind_howl", 1.8, 1.8); breath(18, 34.4, -2, 1800, 260, "wind", 2.2); grains("ice_crack stones", 18, 34, 12, -8, (.6, 1.), 1.5, low=3000, swell=5)
    boom(36, 7, (74, 23), 2., (("thunder_a", 1, W(d=3., r=.65, low=3000)), ("ice_break", 2, W(r=.4)), ("tiger", 2, W(s=.2, d=1.5, r=.38, low=2200)), ("gong", -5, W(r=.5, d=4.5, low=1300)), ("tree_hit", 0, W(r=.42, low=2500))), .06, wet=.45)
    howl_(36.4, 4, .5, .3, 2.2, 3000, .8); howl_(37.4, 0, .75, .3, 2.6, 4000, .9); howl_(38, 0, .375, .4, 1.6, 2000, .8); air(44, 0, 700, 100, 34, .25, "wind_howl", .4, 1.9)
    # rows of ice tilt up and are thrown out, wider and wider
    for i, t in enumerate((40, 44, 48, 52.6, 57.6, 63)): m.strike(c("ice_break", r=.62 - .04 * i, low=4000), t, -2 - 1.3 * i, .5); m.strike(c("ice_rock", r=.55 - .02 * i, low=3500), t + .5, -3 - 1.3 * i, .5); m.strike(c("tree_hit", r=.6, low=1800), t, -5 - 1.3 * i, .4); grains("ice_crack ice_rock shatter", t + .8, t + 3, 3, -9 - i, (.6, 1.), low=4000)
    bed("wind_howl", 50, 96, -7, .35, .7, low=1500); howl_(68, -13, .7, .2, 1.8, 2500, 1.); choir(40, 92, -9, .42, .3, low=900, notes=(1, 1.5))

# ---- Grace of the First Dawn: drops, silk, bowls and glass in D, held voices; slow and soft
D5 = 587
def dew(hz, t, db, wet=.9): m.put(tone("cave_drop", hz, d=.9, low=6000), t, db, wet)
def voices(t0, t1, db, peak=.5, r=1.122, low=4000): choir(t0, t1, db, r, peak, low=low, notes=(1, 1.26, 1.5))
def silk(t, db, r=.8, s=.3, d=.9, wet=.45): m.put(c("satin", s, d, r, low=5000), t, db, wet)
def soft(t, db, body=(), f=(74, 44), d=.9, duck=.45, thud=-9, wet=.6): boom(t, db, f, d, body, duck, thud=thud, wet=wet)      # a landing without a blow
def glassy(notes, t, step, db, hz=D5, fall=.6, what="glass_b", d=1.2): [m.put(tone(what, hz * q, d=d, low=5500, a=.012), t + step * i, db - fall * i, .85) for i, q in enumerate(notes)]
def high(hz, t, db, d=2.6): m.put(tone("bowl_high", hz, d=d, low=4500), t, db, .75)
@move("vault", 1.2, (20,), "Dew drops fall and mend")
def firstdawn_dewdrop_mending():
    m.put(c("creak_c", 0, .7, .75, low=2500), 1, -9, .4); m.put(c("foliage", .3, .6, .9, low=4000), 0, -9, .4); voices(0, 48, -5, .45); breath(4, 19, -10, 250, 1100)
    [dew(D5 * SCALE["light"][i], 3 + 2.4 * i, -10 + .8 * i) for i in range(6)]
    soft(20, 3, (("drop", 3, W(r=.45)), ("cave_drop", 1, W(r=.62)), ("bowl_low", -4, W(r=1.18, d=3.5)), ("bowl_high", -3, W(r=.67, d=3, low=5000))))
    for i, t in enumerate((23.4, 26.4, 29.6)): m.strike(c("drop", r=.55 + .07 * i), t, -7 - i, .8); glassy(((1, 1.5, 2), (1.25, 1.875, 2.5), (1.5, 2, 3))[i], t + .5, .7, -9 - i)      # tiny lights on the skin
    hum(294, 18, 46, -8, "bowl_sing", .4, (1, 1.5), low=2400); shimmer(1175, 22, 44, 9, -14, "light", .8, 0); dew(1175, 38, -12); dew(880, 43, -13)
@move("hall", 1.1, (14, 46), "Golden sepals close")
def firstdawn_sepal_shelter():
    rumble(0, 14, -9, .6); voices(4, 54, -6, .45, .561, 2600)
    for i in range(5): t = 1 + 2.2 * i; m.put(c("creak_c", .2 * i, .6, .6 + .05 * i, low=2600), t, -8, .4); m.strike(tone("bowl_low", 147 * (1, 1.25, 1.5, 1.875, 2)[i], d=2.4, low=3000), t + .8, -6, .6); m.strike(c("thump_b", r=.8 + .05 * i, low=1300), t + .6, -10, .4)
    breath(6, 13.4, -8, 180, 800); soft(14, 1, (("wing_a", 2, W(r=.5, low=3000)), ("gong", -4, W(r=1.02, d=3, low=2200)), ("bowl_low", -2, W(r=.59, d=4)), ("gate", -8, W(r=.6, d=1., low=2200))), (80, 40), 1., .3, -2)
    hum(147, 12, 48, -5, "bowl_sing", .45, (1, 1.5, 2), low=2200); [high(D5 * q, 19 + 4.4 * i, -10) for i, q in enumerate((1, 1.25, 1.5, 1.25, 1))]; air(28, -11, 250, 700, 16, .5)      # light through the gaps
    m.put(c("creak_c", .3, .9, .5, low=2400), 42, -8, .4); soft(46, -3, (("wing_a", 1, W(r=.65, low=3000)), ("bowl_low", -1, W(r=.89, d=3))), (84, 46), .7, .6, -8); glassy((2, 1.5, 1.25, 1), 47, 1.5, -10)
@move("open", 1., (8,), "Silk ribbons glide")
def firstdawn_ribbon_glide():
    silk(0, -3, .85, .1, .8); air(4, -6, 250, 900, 8, .7); hum(294, 0, 32, -8, "glass_rub", .4, (1, 1.5), low=2800); high(D5, 2, -9, 1.6)
    soft(8, 0, (("cloth", 3, W(r=.6)), ("wing_a", 2, W(r=.72, low=4000)), ("bowl_high", -3, W(r=.75, d=2.4, low=5000))), (92, 46), .6, .35, -8, .5)
    air(13, 0, 300, 1300, 18, .4, "wind", .45, 1.5); beat("satin", 8, 26, -3, 3.4, .7, 4500, .35, .45, 2.6)
    for i, t in enumerate((12, 15, 18, 21)): m.strike(c("cloth", r=.8 + .06 * i), t, -6 - i, .4); high(D5 * (1.125, 1.25, 1.5, 2)[i], t, -9 - .6 * i, 1.8)      # it brushes them, one after another
    silk(23, -5, .65, 1.2, 1.); voices(8, 38, -9, .4); shimmer(1175, 18, 34, 6, -14, "light", .8, 0)
@move("hall", 1.1, (14,), "Fan of cut glass sweeps")
def firstdawn_glass_petal_fan():
    m.put(tone("bowl_high", D5, d=1.6, low=5000), .3, -5, .7)
    for i in range(9): t = 1.4 + .75 * i; m.put(tone("glass_a", D5 * SCALE["light"][i % 8] / (1 if i < 8 else .5) / 1.5, d=.8, low=5500), t, -7 + .2 * i, .6); m.strike(c("pruner_b", 0, .12, 1.1, low=3500), t, -14, .3)      # nine petals on a rivet
    silk(8, -7, .9, .2, .5); breath(7, 13.3, -8, 300, 1300); air(13, -3, 450, 1700, 6, .8)
    boom(14, .5, (100, 46), .6, (("swing_b", 2, W(r=.7)), ("shatter", 0, W(r=.7, low=5000)), ("glass_a", 0, W(r=.5, low=5000)), ("bowl_high", -3, W(r=.67, d=2.5, low=5000))), .25, thud=-5, wet=.5)
    for i in range(9): t = 15 + .8 * i; m.strike(tone("glass_a", D5 * (3, 2.5, 2, 1.875, 1.5, 1.25, 1.125, 1, .75)[i], d=1.1, low=5500), t, -5 - .5 * i, .7); i % 3 or air(t, -7, 700, 2000, 4, .4)      # and slide out in one arc
    voices(14, 42, -8, .35); hum(294, 14, 38, -10, "glass_rub", .3, (1, 1.5), low=3000); shimmer(1175, 24, 42, 9, -13, "light", .8, 0)
@move("vault", 1.2, (26, 31, 36, 41), "Great feathers sink and open")
def firstdawn_six_slow_feathers():
    voices(0, 58, -6, .55); hum(147, 0, 50, -9, "bowl_sing", .5, (1, 1.5), low=1800); silk(0, -6, .7, .2, 1.)
    for i, t in enumerate((4, 8, 12, 16, 20, 23.6)): air(t, -3 - .3 * i, 260 if i % 2 else 360, 620 + 90 * (i % 2), 6.5, .5, "wind", .5, 1.4); silk(t - 1, -9, .8 + .06 * (i % 2), .4 * i, .5)      # they rock down the air
    for i, t in enumerate((26, 31, 36, 41)):
        soft(t, .6 - .7 * i, (("wing_a", 1, W(r=.7 + .05 * i, low=3500)), ("bowl_high", 0, W(r=(.67, .75, .84, 1.)[i], d=3, low=4800)), ("cloth", 0, W(r=.6))), (84 + 4 * i, 48), .6, .45, -8); glassy(((1, 1.5, 2), (1.125, 1.5, 2.25), (1.25, 1.875, 2.5), (1.5, 2, 3))[i], t + .8, .8, -8 - .5 * i); air(t + 2.6, -9, 500, 1300, 5, .4)      # upright a moment, then light
    shimmer(1175, 42, 56, 8, -14, "light", .8, 0); air(48, -10, 700, 300, 16, .3)
@move("vault", 1.1, (14,), "Lily pads unfold")
def firstdawn_lily_pad_path():
    dew(D5, .3, -5); bed("stream", 0, 52, -13, .4, .6, low=1500); voices(0, 54, -7, .5); m.put(c("splash_s", 0, 1., .6, low=2500), 4, -9, .5); breath(5, 13.3, -10, 200, 900)
    soft(14, 3, (("blop", 3, W(r=.48)), ("splash_s", -2, W(r=.6, low=3000)), ("foliage", -2, W(s=1.9, d=.5, r=.8, low=4000)), ("bowl_low", -4, W(r=1.18, d=3))), (82, 46), .7, .4, -8)
    for i in range(8): t = 17 + 2.9 * i; m.strike(c(("blop", "blop_b")[i % 2], 0, .7, .6 + .04 * i, low=3000), t, -6 - .5 * i, .6); m.put(c("foliage", 1.9, .3, 1. + .05 * i, low=5000), t + .2, -9 - .4 * i, .4); m.put(tone("glass_b", D5 * (1, 1.25, 1.5, 1.875, 2, 2.5, 2.25, 3)[i] / 1.5, d=1.2, low=5000, a=.012), t + .4, -7 - .5 * i, .85)      # step by step, always upward
    air(22, -8, 300, 1100, 24, .5); [dew(1175 * q, 40 + 4 * i, -13) for i, q in enumerate((1, 1.25, 1.5))]
@move("vault", 1.2, (18,), "Dawn opens like an eye")
def firstdawn_rosy_horizon():
    dew(D5, .2, -10); hum(294, 0, 18, -8, "glass_rub", .9, (1, 1.5), low=2600); voices(0, 20, -6, .9); breath(2, 17.4, -4, 140, 1300, power=1.7, width=1.8); [high(D5 * q / 2, 2 + 3.6 * i, -9 + i) for i, q in enumerate((1, 1.25, 1.5, 2))]; back("cymbal_rev", 17.6, -11, r=.75)
    soft(18, 2, (("gong", -1, W(r=1.02, d=4, low=3000)), ("bowl_low", -1, W(r=.59, d=4)), ("wing_a", 2, W(r=.45, low=3000)), ("bowl_high", -3, W(r=.67, d=3, low=5000))), (70, 36), 1.3, .3, -4)
    air(23, 0, 400, 1500, 24, .3, "wind", .5, 1.9); choir(18, 46, -2, 1.122, .25, low=5000, notes=(1, 1.26, 1.5, 2)); hum(147, 17, 46, -6, "bowl_sing", .3, (1, 1.5, 2), low=2600); glassy((1, 1.25, 1.5, 2, 2.5, 3), 20, 1.6, -9, fall=.4)      # light pours out along the line
    air(43, -5, 900, 150, 12, .5, "wind", .5); m.strike(c("cloth", r=.5, low=2000), 46, -8, .5); bowl(147, 45, -9, 2.4)
@move("cave", 1.1, (20, 44), "Lotus roots pull")
def firstdawn_undertow_of_roots():
    m.put(c("splash_s", 0, 1.2, .5, low=2200), 0, -4, .5); bed("bubbles", 1, 46, -6, .4, .45, low=1500); bed("deep", 0, 48, -5, .5, .7, low=800); voices(0, 54, -9, .5, .561, 2000)
    for i in range(6): t = 3 + 2.6 * i; m.put(c(("creak_a", "creak_c")[i % 2], .2 * i, .7, .5 + .04 * i, low=2600), t, -5 + .3 * i, .4); m.strike(c("blop", 0, .7, .42 + .04 * i, low=2000), t + .8, -6, .5)
    breath(8, 19.3, -4, 900, 140, power=1.6)
    boom(20, .8, (74, 34), 1.1, (("splash_big", 0, W(s=.1, d=1.6, r=.5, low=2800)), ("blop", 3, W(r=.36)), ("bowl_low", -4, W(r=.59, d=3.5)), ("creak_b", -2, W(r=.45, low=2200))), .3, thud=-3, wet=.5)
    for i, t in enumerate((25, 30, 35, 40)): m.put(c("rope_slide", 0, 1., .6 + .04 * i, low=2200), t - 2, -6, .4); m.put(c("creak_a", .3 * i, .6, .55, low=2500), t, -7, .4); air(t, -6, 600, 160, 8, .7, "deep", .4, 1.8); bowl(147 * (1, 1.125, 1.25, 1.5)[i], t, -9, 1.8)      # winding towards the middle
    soft(44, -3, (("blop", 2, W(r=.55)), ("wing_a", 0, W(r=.6, low=2500)), ("bowl_high", -2, W(r=.67, d=2.5, low=4500))), (84, 46), .6, .5); glassy((2, 1.5, 1), 46, 1.8, -10); [dew(880, t, -13) for t in (51, 56)]
@move("vault", 1.7, (28,), "Morning bell rings once")
def firstdawn_morning_bell():
    m.put(c("creak_c", 0, 1.1, .6, low=2500), 0, -6, .4); m.put(c("rope_slide", 0, 1.1, .55, low=2000), 2, -9, .4); m.put(c("foliage", .3, 1., .8, low=3500), 1, -9, .4); voices(0, 28, -8, .8); m.put(tone("glass_a", D5, d=1., low=4500), 9, -10, .8)
    air(19, -5, 160, 420, 12, .6, wet=.4); m.put(c("creak_a", 0, .8, .5, low=2200), 15, -8, .4); breath(20, 27.4, -9, 180, 800); air(26.6, -4, 250, 800, 6, .8)      # it swings back once
    boom(28, 1, (72, 40), 1.4, (("bell", 2, W(d=5.2, r=.8, low=4500)), ("bowl_low", 0, W(r=.59, d=4.8)), ("glass_a", -3, W(r=.4, low=4500)), ("bowl_high", -3, W(r=.67, d=4, low=5000))), .25, thud=-4, wet=.6)
    hum(147, 28, 70, -4, "bowl_sing", .12, (1, 1.5, 2), low=2600); choir(28, 66, -5, 1.122, .3, low=4500, notes=(1, 1.26, 1.5)); air(34, -2, 500, 140, 24, .25, "grass", .4, 1.8); bed("grass", 30, 50, -7, .3, .9, low=3500); glassy((3, 2.5, 2, 1.5, 1.25, 1), 32, 2.2, -10, fall=.5)
@move("vault", 1.3, (20, 30, 40, 50, 60), "Koi rise in a still pond")
def firstdawn_quiet_pond():
    bed("stream", 0, 74, -11, .4, .65, low=1800); m.put(c("grind", .4, .7, .8, low=1600), 1, -11, .3); m.put(c("splash_s", 0, 1.4, .5, low=2200), 2, -6, .5); bed("grass", 2, 60, -15, .4, .8, low=3000); voices(0, 76, -5, .5, 1.122, 3000); hum(147, 4, 72, -8, "bowl_sing", .5, (1, 1.5), low=2000); [dew(D5 * q, 7 + 3.4 * i, -9) for i, q in enumerate((1, 1.25, 1.5))]
    for i, t in enumerate((20, 30, 40, 50, 60)):
        soft(t, .4 - .7 * i, (("splash_s", 0, W(r=.75 + .05 * (i % 3), low=4000)), ("blop_b", 2, W(r=.55 + .05 * (i * 2 % 5))), ("bowl_high", 0, W(r=(.67, .84, 1., .75, .67)[i], d=3, low=4800))), (82, 50), .5, .45)
        glassy(((1, 1.5), (1.25, 2), (1.5, 2.5), (1.125, 1.875), (1, 1.5))[i], t + 1.4, 1.6, -9); m.put(c("stream", .5 * i, .7, .8, low=2500), t + 3.4, -11, .5); dew(1175 * (1, 1.25, 1.5, 1.125, 1)[i], t + 5.6, -12)      # a koi rises, a ring spreads
@move("vault", 1.7, (40,), "The world holds its breath")
def firstdawn_the_hour_before_sunrise():
    # her lotus sigil draws itself; the night garden stands up
    choir(0, 42, -4, .561, .8, low=1700, notes=(1, 1.2, 1.5)); [m.put(tone("bowl_high", D5 / 2 * SCALE["minor"][i % 7], d=1.8, low=3800), .6 + 1.7 * i, -8, .8) for i in range(6)]; m.strike(c("glass_a", 0, .6, .6, low=3000), .5, -9, .8); hum(73.5, 0, 90, -9, "bowl_low", .35, (1, 1.5, 2), low=900)
    bed("grass", 6, 40, -11, .5, .6, low=1800); m.put(c("creak_c", 0, 1., .45, low=1800), 9, -9, .5); m.strike(c("thump_b", r=.5, low=800), 12, -8, .5); bed("wind", 8, 40, -9, .6, .6, low=700)
    # the lanterns go out one by one, lower and lower
    for i, t in enumerate((16, 20, 23.6, 27, 30.2, 33.2, 36)): m.put(rate(c("torch", .5 + .4 * i, .3, low=2200), 1.1 - .06 * i), t, -6, .5); air(t + .5, -9, 700 - 50 * i, 220, 4, .25, wet=.5); m.put(tone("glass_a", D5 * (1.5, 1.333, 1.2, 1, .9, .75, .6)[i], d=1.2, low=3500), t, -9, .9)
    breath(30, 39.3, -5, 500, 110, power=1.5)
    boom(40, 6, (66, 30), 1.8, (("gong", 0, W(r=.63, d=5, low=1500)), ("bowl_low", -7, W(r=.42, d=5, low=2500)), ("wing_a", 3, W(r=.38, low=2200)), ("cloth", 2, W(r=.4, low=2500))), .2, thud=1, wet=.65)
    # stillness: stars, one drop, a held breath
    choir(42, 84, -6, .561, .3, low=1500, notes=(1, 1.2, 1.5)); hum(294, 44, 86, -11, "glass_rub", .5, (1, 1.5), low=2000); [m.put(tone("glass_b", 1175 * q, d=1.2, low=5000, a=.02), 48 + 4.6 * i, -13, 1.) for i, q in enumerate((1, 1.5, 1.2, 2, 1.5))]; dew(D5 / 2, 57, -9, 1.); dew(D5 / 2, 69, -11, 1.); air(54, -10, 130, 320, 24, .5, wet=.5)
    # and a first gold line
    choir(72, 108, -5, 1.122, .55, low=4000, notes=(1, 1.26, 1.5)); breath(70, 86, -9, 200, 900, fall=12); [high(D5 * q, 78 + 3.4 * i, -8 - .5 * i, 3) for i, q in enumerate((.5, .625, .75, 1, 1.25))]
@move("vault", 1.1, (18, 23, 28, 33, 38), "Petals sail to the wounds")
def firstdawn_one_petal_each():
    silk(0, -7, .7, .2, 1.); voices(0, 54, -4, .45); high(D5 / 2, 2, -7); high(D5 * .75, 7, -8); hum(294, 2, 44, -11, "bowl_sing", .5, (1, 1.5), low=2200)
    for i, t in enumerate((18, 23, 28, 33, 38)):
        m.put(c("satin", .4 * i, .3, 1.1, low=5000), t - 7, -8, .5); air(t - 3, -5 - .4 * i, 280, 750 + 70 * i, 8, .55, "wind", .5, 1.3)      # lets go, sails
        soft(t, .2 - .5 * i, (("cloth", 2, W(r=.75 + .05 * i, low=4000)), ("bowl_high", 1, W(r=(.67, .75, .84, 1., 1.125)[i], d=2.8, low=4800)), ("drop", -4, W(r=.6))), (88, 52), .5, .5); glassy(((1.5, 2), (1.875, 2.25), (2, 2.5), (2.5, 3), (3, 2))[i], t + 1.2, 1., -10)      # folds over the wound
    shimmer(1175, 40, 54, 7, -14, "light", .8, 0); high(D5 / 2, 43, -9, 3)
@move("hall", 1.1, (18,), "Glass crown turns and falls")
def firstdawn_crown_of_cut_glass():
    m.put(tone("glass_a", D5 / 1.5, d=1.2, low=5000), .3, -5, .7); beat("glass_rub", 2, 16, -3, 1.6, D5 / pitch("glass_rub"), 3500, .8, .6, 3.4); [m.put(tone("glass_b", D5 * q, d=1.1, low=5500, a=.01), 2.6 + 1.5 * i, -8 + .3 * i, .8) for i, q in enumerate((1, 1.25, 1.5, 1.875, 2, 2.5, 3))]; voices(0, 17, -8, .85)
    m.strike(c("glass_a", 0, .4, 1., low=5000), 14, -8, .5); breath(8, 17.3, -7, 250, 1400); air(17, -3, 1900, 600, 6, .8)
    boom(18, .8, (106, 46), .5, (("shatter", 2, W(r=.75, low=5500)), ("glass_a", 1, W(r=.55, low=5000)), ("arrow_c", 1, W(r=.8)), ("ice_rock", -1, W(r=1.))), .2, thud=-4, wet=.45)
    for i in range(1, 4): t = 18 + 1.7 * i; air(t - .4, -7, 1800, 700, 3, .8); boom(t, -3 - 1.2 * i, (112, 52), .35, (("shatter", 2, W(r=.85 + .1 * i, low=5500)), ("glass_a", 1, W(r=.6 + .07 * i, low=5000))), 1, thud=None)
    grains("glass_b shatter", 25, 40, 11, -10, (.8, 1.3), .7, low=5000, wet=.7); glassy((2, 1.5, 1.25, 1), 26, 2.6, -9); hum(294, 18, 44, -11, "glass_rub", .3, (1, 1.5), low=2600); voices(20, 46, -10, .4)
@move("small", 1.1, (14, 46), "Wings close like a mantle")
def firstdawn_wings_drawn_close():
    m.strike(c("wing_a", r=.55, low=3500), 3, -5, .45); silk(1, -5, .6, .1, 1.1); beat("satin", 4, 14, -8, 6, .8, 4500, .7); m.strike(c("wing_a", r=.5, low=3500), 8, -4, .45); air(11, -4, 700, 220, 9, .6); voices(4, 52, -5, .5, .561, 2400)
    soft(14, 1.5, (("wing_a", 3, W(r=.42, low=2800)), ("cloth", 2, W(r=.45, low=2500)), ("bowl_low", -3, W(r=.89, d=3.5))), (78, 40), .9, .3, -3, .45)
    bed("satin", 14, 40, -11, .3, .5, low=2200); hum(147, 12, 46, -4, "bowl_sing", .45, (1, 1.5, 2), low=1700)
    for i, t in enumerate((19, 25, 31, 37)): m.strike(lp(c("thump_b", r=.6), 420), t, -8, .3); m.strike(lp(c("thump_a", r=.58), 360), t + 1.3, -11, .3); high(D5 * (.5, .625, .75, .625)[i], t + .5, -9, 2.2)      # warm inside, a quiet heart
    for i in range(4): m.strike(c("wing_b", .5 * i, .3, 1.1, low=4500), 43 + .7 * i, -8 + i, .4)
    soft(46, -2.5, (("wing_a", 3, W(r=.75, low=4000)), ("cloth", 1, W(r=.8))), (92, 50), .5, .55, -7, .45); grains("satin", 47, 58, 7, -10, (.9, 1.3), .8, .4, 4500, .4); glassy((2, 1.5, 1), 48, 2, -11)
@move("vault", 1.4, (30,), "Half sun rises slowly")
def firstdawn_slow_sunrise():
    bed("grind", 0, 28, -9, .5, .5, low=1300); rumble(0, 30, -7, .8, .7); choir(0, 30, -4, .561, .95, low=3000, notes=(1, 1.26, 1.5, 2)); rise_("bowl_sing", 73.5, 147, 0, 29, -5, (1, 1.5, 2, 3), 2400, .5)
    [m.strike(tone("bowl_low", 147 * SCALE["light"][i], d=2.6, low=3500), 2 + 3.5 * i, -8 + .5 * i, .7) for i in range(8)]; breath(12, 29.3, -4, 130, 1200, power=2., width=1.8)
    soft(30, 6, (("gong", -3, W(r=.8, d=2.4, low=2600)), ("bell", -7, W(r=.8, d=3, low=2200)), ("bowl_low", -7, W(r=.59, d=3)), ("wing_a", 3, W(r=.4, low=2500)), ("bowl_high", -3, W(r=.67, d=4, low=5000))), (66, 32), 1.6, .25, -1)
    air(37, -4, 700, 150, 34, .25, "wind", .5, 1.9); choir(29, 74, -5, 1.122, .2, low=4500, notes=(1, 1.26, 1.5)); hum(147, 30, 68, -7, "bowl_sing", .2, (1, 1.5, 2), low=2400); [high(D5 * q, 36 + 4 * i, -14 - .3 * i, 3) for i, q in enumerate((1, .75, .625, .5))]; shimmer(D5, 34, 58, 9, -14, "light", .8, 0)
@move("small", 1.1, (20,), "Lantern door opens")
def firstdawn_lantern_for_the_lost():
    m.strike(c("metal_b", 0, .6, .7, low=4000), 1.2, -4, .5); m.strike(c("thump_b", r=1., low=1500), 1.2, -7, .4); m.put(c("chain_a", 0, .5, 1.1, low=4500), 2, -11, .4); m.strike(c("glass_a", 0, .5, .8, low=4000), 4, -10, .5); voices(2, 58, -6, .5, 1.122, 3200); bed("fire_bush", 4, 54, -16, .5, .8, low=2000)
    m.strike(c("pruner_b", 0, .2, .9, low=3500), 9, -7, .4); m.put(c("hinge", 0, .8, .95, low=3500), 10.5, -8, .5); breath(12, 19.3, -8, 200, 900, "torch")
    soft(20, 1, (("fire_whoosh", 0, W(r=.75, low=3500)), ("bowl_low", -1, W(r=1.18, d=4)), ("bowl_high", -1, W(r=.67, d=3.5, low=5000)), ("glass_a", -5, W(r=.55, low=4500))), (78, 44), .9, .35)
    for i, t in enumerate((24.6, 29.2, 33.8)): m.put(c("hinge", .1, .5, 1.05 + .05 * i, low=3500), t - 2.4, -13, .5); m.put(c("fire_whoosh", 0, .9, .9 + .08 * i, low=3000), t - .6, -8, .4); high(D5 * (.625, .75, 1)[i] * 1., t, -5 - i, 3); air(t + 2, -9, 300, 900, 8, .5)      # one for each friend
    hum(294, 18, 56, -9, "bowl_sing", .5, (1, 1.25, 1.5), low=2400); glassy((1, 1.25, 1.5, 2), 39, 2., -9); m.strike(c("metal_b", 0, .4, .9, low=3500), 50, -12, .5)
@move("hall", 1.2, (28, 34, 40, 46), "Heavy petals swing down")
def firstdawn_season_of_falling_petals():
    m.put(c("creak_a", 0, 1.6, .5, low=2600), 0, -3, .4); m.put(c("creak_c", 0, 1.2, .5, low=2400), 9, -5, .4); bed("foliage", 0, 26, -6, .6, .8, low=4000); m.put(c("wicker", 0, 1.4, .7, low=3000), 4, -10, .4); voices(4, 66, -5, .55, .561, 2800); hum(147, 6, 60, -9, "bowl_sing", .5, (1, 1.5), low=1800); grains("satin foliage", 10, 26, 8, -10, (.8, 1.2), low=4500)
    for i, t in enumerate((28, 34, 40, 46)):
        m.put(c("creak_b", 0, .5, .6 + .04 * i, low=2600), t - 5, -9, .4); air(t - 1.2, -1, 180, 620, 9, .8, "wind", .4, 1.6)
        boom(t, 1.4 - .5 * i, (82 - 3 * i, 38), .9, (("wing_a", 3, W(r=.48 + .04 * (i % 2), low=3000)), ("thump_a", 0, W(r=.65, low=1800)), ("cloth", 1, W(r=.45, low=2500)), ("bowl_low", -3, W(r=(.59, .67, .75, .89)[i], d=3.5))), .35, thud=-2); glassy(((1, 1.5), (1.125, 1.875), (1.25, 2), (1.5, 2.5))[i], t + 1.6, 1.2, -9)      # like a shield of silk
    bed("foliage", 48, 70, -10, .3, .9, low=4000); choir(46, 74, -7, 1.122, .3, low=3500, notes=(1, 1.26, 1.5)); grains("satin", 50, 68, 7, -11, (.9, 1.2), .8, .4, 4500, .5); high(D5 / 2, 55, -9, 3)
@move("vault", 1.2, (20, 58), "Water stands still")
def firstdawn_stillness_of_the_pond():
    m.strike(c("drop", r=.6), .4, -6, .7); m.put(c("splash_s", 0, 1.2, .7, low=3000), 0, -3, .5); bed("stream", 0, 19, -5, .7, .8, low=2800); [dew(D5 * q, 4 + 2.2 * i, -9) for i, q in enumerate((2, 1.5, 1.25, 1))]; breath(6, 19.2, -6, 200, 1200); back("splash_big", 19.2, -4, .4, d=1., r=.8, low=3500)      # the splash runs backwards into the stop
    soft(20, 1.5, (("glass_a", 2, W(r=.42, low=4500)), ("cave_drop", 0, W(r=.45)), ("bowl_low", 0, W(r=.59, d=4.5)), ("ice_rock", -5, W(r=.6, low=2500))), (76, 40), 1., .1, -3)
    hum(D5, 20, 58, -6, "glass_rub", .3, (1, 1.5), low=2400, wet=.8); hum(147, 20, 58, -9, "bowl_sing", .4, (1, 1.5), low=1200); choir(20, 58, -10, 1.122, .5, low=1800, notes=(1, 1.5)); [m.put(tone("glass_b", 1175 * q, d=1.2, low=5000, a=.02), 27 + 6 * i, -13, 1.) for i, q in enumerate((1, 1.5, 1.25, 2, 1.125))]; m.strike(lp(c("thump_b", r=.55), 380), 34, -12, .4); m.strike(lp(c("thump_b", r=.55), 380), 46, -12, .4)
    soft(58, -1.5, (("splash_big", 2, W(s=0, d=2.2, r=.75, low=4000)), ("splash", 1, W(r=.8, low=4000)), ("blop", 1, W(r=.5))), (84, 42), .7, .5, -6); bed("rain_drops", 58, 72, -5, .15, .9, low=4000); [dew(D5 * q, 62 + 2.7 * i, -9 - i) for i, q in enumerate((2, 1.25, 1.5, 1))]; m.put(c("foliage", 1.9, .3, .9, low=3500), 65, -12, .5)
@move("vault", 1.4, (22,), "Golden gates open a crack")
def firstdawn_the_dawn_waits_for_you():
    bed("grind", 0, 13, -5, .6, .5, low=1500); m.strike(c("thump_a", r=.6, low=1200), .6, -6, .5); m.strike(c("thump_a", r=.5, low=1200), 5, -5, .5); m.strike(c("thump_b", r=.48, low=1100), 12.6, -3, .5); [m.strike(tone("bowl_low", 147 * q, d=2.4, low=3000), 4 + 4 * i, -8, .7) for i, q in enumerate((1, 1.5, 2))]
    m.put(c("hinge", 0, 1.2, .4, low=1500), 14, -5, .5); m.put(c("creak_a", 0, 1.1, .42, low=1800), 14.6, -5, .5); breath(12, 21.3, -7, 150, 900); choir(0, 22, -8, .561, .9, low=1800, notes=(1, 1.5))
    soft(22, 2.5, (("door", 0, W(r=.5, d=1.6, low=2200)), ("gong", 0, W(r=1.02, d=4.5, low=2800)), ("bowl_low", -1, W(r=.59, d=4.5)), ("wing_a", 1, W(r=.42, low=2500))), (70, 34), 1.4, .25, -1)
    choir(22, 80, 0, 1.122, .28, low=5000, notes=(1, 1.26, 1.5, 2)); hum(147, 22, 74, -6, "bowl_sing", .3, (1, 1.5, 2), low=2600); air(28, -4, 300, 1200, 24, .35, "wind", .5, 1.8)      # what waits behind them
    for i, t in enumerate((30, 34.4, 38.8, 43.2)): m.strike(c("cloth", r=.55 + .05 * i, low=3500), t, -5 - .6 * i, .5); silk(t - 1, -8 - .5 * i, .65, .5 * i, .8); high(D5 * (.5, .625, .75, 1)[i], t + .6, -7 - .5 * i, 3)      # a cloak for each friend
    m.strike(c("door", r=.5, low=1300, d=1.2), 64, -10, .7); shimmer(1175, 34, 60, 9, -14, "light", .8, 0)
@move("vault", 1.3, (32,), "Night cracks and breaks")
def firstdawn_nightfall_undone():
    choir(0, 31, -4, .4205, .75, low=1100, notes=(1, 1.2, 1.5)); rumble(0, 30, -8, .6)
    for i in range(6): t = 1.4 + 2.3 * i; m.strike(c("door_slam", 0, .8, .7 - .03 * i, low=1600), t, -5 + .3 * i, .5); m.put(c("grind", .6 * i, .4, .7, low=1500), t - 1, -9, .4); m.put(tone("glass_a", D5 / 2 * SCALE["minor"][i], d=1.2, low=3000), t + .3, -10, .9)      # shell after shell closes
    for i, t in enumerate((18, 21.6, 24.6, 27, 28.8, 30)): m.strike(c(("ice_crack", "brick", "ice_break")[i % 3], 0, .6, .5 + .05 * i, low=3500), t, -7 + .9 * i, .5); high(D5 * (.5, .625, .75, 1, 1.25, 1.5)[i], t + .2, -11 + .8 * i, 1.6)      # the crack of gold
    breath(20, 31.3, -5, 160, 1400)
    boom(32, 3.5, (80, 32), 1.3, (("shatter", 2, W(r=.55, low=4500)), ("ice_break", 1, W(r=.5, low=4000)), ("tree_hit", -1, W(r=.55, low=2500)), ("gong", -2, W(r=1.02, d=4, low=2600)), ("bowl_high", -2, W(r=.67, d=3.5, low=5000))), .12, wet=.5)
    for i in range(6): t = 34.4 + 1.8 * i; m.strike(c(("shatter", "brick", "glass_a")[i % 3], 0, .7, .6 + .05 * i, low=4000), t, -6 - .7 * i, .6)
    choir(32, 78, -2, 1.122, .25, low=5000, notes=(1, 1.26, 1.5, 2)); air(38, -2, 1000, 220, 26, .25, "wind", .5, 1.8); glassy((1, 1.25, 1.5, 1.875, 2, 2.5, 3), 37, 2.1, -8, fall=.4); hum(147, 32, 70, -9, "bowl_sing", .3, (1, 1.5, 2), low=2400); shimmer(1175, 44, 68, 9, -14, "light", .8, 0)
@move("vault", 1.5, (30, 60), "Two gentle arms gather")
def firstdawn_arms_of_the_morning():
    # wide sleeves come from both sides
    voices(0, 76, -4, .5, .561, 3200); silk(0, -3, .5, .1, 1.3); silk(5, -4, .55, 1.3, 1.4); [m.strike(c("wing_a", r=.4 + .03 * i, low=2200), 4 + 6 * i, -6 + i, .5) for i in range(3)]; hum(147, 0, 72, -7, "bowl_sing", .4, (1, 1.5, 2), low=2200); [high(D5 / 2 * q, 3 + 5 * i, -8, 3) for i, q in enumerate((1, 1.25, 1.5, 2))]
    # they scoop: everything slides together
    breath(12, 29.2, -1, 900, 160, power=1.7, width=1.8); m.put(c("satin", .2, 2., .5, low=3500), 14, -3, .5); m.put(c("grind", .5, 1., .6, low=1200), 17, -10, .4); bed("grass", 12, 30, -8, .8, .7, low=2500)
    soft(30, 6, (("wing_a", 3, W(r=.36, low=2200)), ("cloth", 2, W(r=.38, low=2200)), ("bowl_low", -6, W(r=.59, d=3)), ("gong", -8, W(r=.8, d=2.2, low=1800))), (66, 32), 1.5, .2, -1)
    # hands close over them, finger by finger, and stay
    for i in range(5): t = 34 + 2.3 * i; m.strike(c("cloth", r=.5 + .04 * i, low=2600), t, -6 - .4 * i, .5); high(D5 * (.5, .625, .75, 1, 1.25)[i], t + .4, -13 - .2 * i, 3)
    choir(30, 84, -7, 1.122, .35, low=4000, notes=(1, 1.26, 1.5)); [air(t, -8, 160, 420, 14, .5, wet=.5) for t in (44, 54)]; soft(60, -4, (("wing_a", 1, W(r=.5, low=2500)), ("bowl_low", 0, W(r=.89, d=3.5))), (78, 44), .7, .55); silk(60, -7, .6, .8, 1.4); shimmer(1175, 48, 74, 9, -14, "light", .8, 0); glassy((2, 1.5, 1.25, 1), 63, 2.6, -11)

# ---- Clockwork Golem: ratchets, brass, steam, bells
def tick_(t, db, r=.8, k=0): m.strike(c("clock_box", .02 + .02 * (k % 3), .07, .75 * r, low=4500), t, db, .3); m.strike(c("ratchet", .08, .1, r, low=3300), t, db - 3, .3)
def cog(t, db, r=.7, k=0, wet=.35): m.strike(c(("metal_a", "metal_b", "gate")[k % 3], 0, .45, r * (1, 1.1, 1.6)[k % 3], low=5000), t, db, wet); m.strike(c("thump_b", r=.95, low=1400), t, db - 5, .3)
def hiss(t0, t1, db, peak=.2, r=.75, low=4500, wet=.3): bed("steam", t0, t1, db, peak, r, low, 150, wet)
def train(ts, db, r=.8, swell=0.): [tick_(t, db + swell * i / max(1, len(ts) - 1), r * (1, 1.12)[i % 2], i) for i, t in enumerate(ts)]
def faster(t0, t1, n, k=1.7): return [t0 + (t1 - t0) * (1 - (1 - i / n) ** k) for i in range(n)]      # moments that crowd towards the end
@move("small", .9, (12,), "Steam piston fires")
def piston_punch():
    m.put(c("hinge", 0, .5, .8, low=3500), 0, -7, .3); [m.strike(c("ratchet", .08, .2, .75 + .03 * i, low=4500), .8 + 1.5 * i, -5, .3) for i in range(5)]; m.put(c("slide", .1, .8, .65, low=2500), 2, -5, .3); hiss(3, 10.6, -4, .8, .8); m.put(c("creak_b", 0, .6, .5, low=2200), 7, -9, .3); rise_("bowl_sing", 98, 196, 3, 11.3, -8, low=1600)
    boom(12, 3.5, (108, 34), .8, (("gate", 2, W(r=.6, d=1.2, low=4500)), ("door", 1, W(r=.8, d=1., low=3500)), ("iron_bar", 1, W(r=.45, low=4000)), ("steam", -2, W(d=.8, r=.7, low=4000))), .1, wet=.35)
    air(14, 0, 900, 180, 9, .2, "wind", .3, 1.7); hiss(13, 28, 0, .12, .8); hiss(17, 34, -5, .15, .6, 3000); m.strike(c("metal_b", 0, .6, .55, low=3500), 20, -5, .4); m.put(c("slide", .2, .8, .55, low=2200), 21, -7, .3); [tick_(23 + 1.9 * i, -9 - .5 * i, .75, i) for i in range(5)]; bowl(147, 13, -10, 2.4)
@move("small", 1.1, (16,), "Steam vents burst")
def steam_vent_burst():
    for i in range(8): cog(.8 + 1. * i, -7 + .3 * i, .8 + .04 * (i * 3 % 5), i)      # eight pipes
    grains("pruner_b metal_a", 7, 15.4, 12, -7, (.8, 1.2), 1.5, d=.12, low=4500, swell=5, wet=.3); bed("boil", 2, 16, -5, .95, .7, low=2000); x = loop("kettle", .55, .62); m.put(lp(x, 3500) * curve(len(x), (0, 0), (.95, 1), (1, .5)), 4.6, -12, .4); [tick_(t, -8, .9, i) for i, t in enumerate(faster(6, 15, 9))]; hiss(8, 15.4, -6, .9, .9, 3500)
    boom(16, 3, (92, 32), 1., (("steam", 4, W(d=1.6, r=.6, low=4500)), ("gate", 1, W(r=.7, d=1., low=3500)), ("wing_a", 2, W(r=.45, low=3000)), ("door_slam", 0, W(r=.8, d=.7, low=2500))), .1, wet=.4)
    hiss(16, 46, 3, .1, .6, 3800, .4); hiss(17, 40, -1, .15, .85, 5000, .4); air(23, 0, 1100, 180, 26, .2, "wind", .4, 1.9); bed("boil", 18, 46, -8, .3, .5, low=1200)
    for i in range(6): m.strike(c("pruner_b", 0, .25, .7 + .04 * i, low=3000), 32 + 1.9 * i, -8 - .5 * i, .4); m.strike(c("metal_a", 0, .3, .7, low=3500), 32 + 1.9 * i, -11 - .5 * i, .4)
    grains("drop", 36, 50, 5, -12, (.7, 1.), low=4000)
@move("open", .9, (8,), "Clock-face ram charges")
def clock_face_ram():
    m.strike(c("gate", 0, .7, .75, low=4000), .8, -4, .3); train(faster(1, 7.6, 9), -7, .9, 3); m.put(c("clock_wind", .3, .5, 1.1, low=4500), 1, -7, .3); bed("grind", 0, 9, -5, .85, 1., low=2800); breath(1, 7.3, -7, 130, 700)
    boom(8, 2.5, (94, 34), .8, (("gate", 2, W(r=.58, d=1.4, low=4000)), ("bell", -2, W(d=2., r=.62, low=3500)), ("door", 1, W(r=.85, d=1., low=3500)), ("thump_a", 1, W(r=.55))), .15)
    beat("grind", 8, 27, 0, 7, .85, 2600, .25, .25, 4); rumble(7, 28, -1, .3, 1.); [m.strike(c("thump_b", r=.8, low=1500), 10 + 2. * i, -4 - .7 * i, .3) for i in range(7)]; grains("fuse arc", 9, 22, 6, -11, (.9, 1.2), .8, d=.2, low=5000)      # wheels down the lane
    for i, t in enumerate((13, 17.4)): m.strike(c("gate", 0, .8, .7 + .06 * i, low=3500), t, -2 - 1.5 * i, .4); m.strike(c("brick", r=.6, low=2500), t, -4 - i, .3)
    m.put(c("hinge", 0, .9, .6, low=2500), 25, -7, .4); hiss(26, 38, -8, .2, .7, 3000); [tick_(28 + 1.8 * i, -10 - .5 * i, .8, i) for i in range(5)]; bowl(147, 27, -9, 2.4)
@move("open", .9, (14, 18, 22, 26), "Loose gears whistle and bite")
def gear_barrage():
    for i in range(4): cog(1 + 1.5 * i, -5, .75 + .08 * i, i); m.put(c("spring_b", .1, .3, 1.1 + .1 * i, low=3000), 1.2 + 1.5 * i, -10, .3)
    rise_("bowl_high", 196, 784, 3, 13.4, -5, (1, 1.5), 3500); beat("driver", 4, 14, -11, 6, 1., 3000, .9, .3, 22); beat("sword_slide", 5, 14, -8, 6, .8, 4000, .9, .3, 16)
    for i, t in enumerate((14, 18, 22, 26)):
        boom(t, .8 - .5 * i, (106 - 5 * i, 42), .5, ((("metal_b", "gate", "metal_a", "iron_bar")[i], 3, W(r=(.6, .95, .55, .6)[i], d=.8, low=5000)), ("sword_clash", -1, W(r=.7 + .06 * i, low=4500)), ("brick", 0, W(r=.75))), .35); grains("fuse", t + .3, t + 2, 2, -10, (.9, 1.2), d=.2, low=5000)
        i < 3 and (m.strike(c("metal_a", 0, .3, .7 + .1 * i, low=4000), t + 1.7, -7, .3), m.strike(c("thump_b", r=1., low=1500), t + 1.7, -8, .3), beat("grind", t + 1, t + 4, -7, 14, 1.3, 3000, .7, .3))      # the next one rolls and bounces
    for i in range(9): m.strike(c("nuts", .3 * i, .1, .7, low=3500), 29 + 1.2 * i + .09 * i * i, -8 - .5 * i, .4)
    m.strike(c("metal_b", 0, .7, .6, low=3500), 31, -7, .5); x = loop("nuts", .8, .6); m.put(lp(x, 3000) * curve(len(x), (0, .4), (.5, 1), (1, 0)), 32, -9, .4); m.strike(c("metal_a", 0, .5, .6, low=3000), 42, -11, .5)
@move("hall", 1., (20,), "Gear train races")
def overclock():
    m.put(c("hinge", 0, .7, .7, low=3000), 0, -6, .3); m.strike(c("breaker_b", r=.9, low=4000), .5, -6, .4); [cog(2 + 1.6 * i, -7, .65 + .05 * i, i) for i in range(4)]; train(faster(2, 19.4, 24, 1.8), -13, .55, 3); m.put(c("clock_wind", .3, 1.6, .8, low=3000), 6, -9, .3); rise_("bowl_sing", 73.5, 294, 4, 19.4, -4, (1, 1.5, 2), 2600)
    boom(20, 1.5, (92, 38), .9, (("bell", -1, W(d=3.4, r=.75, low=4500)), ("gate", 0, W(r=.8, d=1., low=4000)), ("bowl_low", -1, W(r=1.18, d=3)), ("steam", -5, W(d=.8, r=.8, low=4000))), .25)
    train([20.8 + .72 * i for i in range(28)], -11, .72, -2); beat("clock_box", 20, 46, -11, 11, .55, 2600, .3, .3, 13); hum(294, 20, 50, -6, "bowl_sing", .3, (1, 1.25, 1.5), low=2600); bed("driver", 20, 48, -17, .3, .6, low=1500)      # everything runs too fast
    for j, t in enumerate((26, 32, 38)): [m.strike(c("ratchet", .08, .18, .75 + .04 * j, low=3000), t + .8 * i, -5 - j, .35) for i in range(4)]; m.strike(c("breaker_b", r=1., low=4000), t - .8, -7, .4); m.put(tone("bowl_high", 588 * (1, 1.25, 1.5)[j], d=2., low=4500), t + 3, -6 - .5 * j, .7)      # a key turns in each back
    hiss(44, 60, -7, .25, .7, 3000); [tick_(t, -9 - .5 * i, .8, i) for i, t in enumerate((44, 45.4, 47, 49, 51.5, 54.5, 58))]
@move("vault", 1.6, (34,), "The clock tower comes down")
def titans_descent():
    # the clock sigil: twelve strokes and a sweeping hand
    hum(73.5, 0, 34, -7, "bowl_low", .8, (1, 1.5, 2), low=1300)
    for i in range(12): tick_(1 + 1.35 * i, -6 + .2 * i, .75 - .01 * i, i); i % 3 or m.put(tone("bowl_low", 147 * (1, 1.2, 1.5, 2)[i // 3], d=2.2, low=3000), 1 + 1.35 * i, -8, .7)
    m.put(c("clock_wind", 0, 1.6, .55, low=3000), 3, -9, .3); m.put(c("creak_a", 0, 1.6, .42, low=1800), 14, -7, .5); m.strike(c("bell", 0, 1.8, .55, low=1800), 18, -10, .9)
    # its shadow grows, it falls
    breath(17, 33.2, 1, 1500, 100, "wind", 2., 1.8); breath(20, 33.2, -2, 500, 90, "wind_howl", 2.2); rumble(20, 34, -3, .95, .8)
    boom(34, 7, (72, 23), 2., (("tree_hit", 2, W(r=.45, low=2800)), ("collapse", 1, W(s=0, d=3., r=.65, low=3000)), ("thump_a", 3, W(r=.42)), ("gate", 0, W(r=.42, d=2.5, low=2500)), ("bell", 0, W(d=5, r=.42, low=2600)), ("brick", 1, W(r=.4))), .06, wet=.45)
    # faces crack, the bell clangs on, stones and gears fly
    [m.strike(c("shatter", r=.6 + .07 * i, low=4500), 37 + 2.2 * i, -6 - i, .5) for i in range(4)]; [m.strike(c("bell", 0, 3., r, low=3500), t, g, .7) for t, r, g in ((41, .5, -2), (49, .5, -5), (58, .5, -9))]
    for i in range(8): t = 38 + 2.3 * i; cog(t, -4 - .7 * i, .5 + .05 * (i * 3 % 5), i, .45); m.strike(c("stones", .3 * i, .7, .7, low=2500), t + 1, -6 - .7 * i, .4)
    air(42, -3, 600, 120, 26, .2, "wind", .4, 1.8); hiss(44, 64, -8, .3, .6, 2500)
    # and it sinks away
    bed("grind", 60, 86, -5, .4, .42, low=1300); rumble(58, 88, -5, .4, .7); [tick_(66 + 3.6 * i, -10 - i, .65, i) for i in range(5)]; grains("stones brick", 62, 82, 6, -12, (.6, .9), .8, low=2200)
@move("hall", 1.2, (20,), "Wall of gears locks")
def winding_wall():
    rumble(0, 20, -6, .6); bed("grind", 0, 16, -7, .5, .65, low=1800)
    for i in range(12): cog(.8 + 1.05 * i, -6 + .25 * i, .5 + .05 * (i * 5 % 7), i)      # twelve gears take hold
    [m.strike(c("clock_wind", .28 * i, .26, .6 + .03 * i, low=2800), 9 + 1.3 * i, -4 + .4 * i, .35) for i in range(8)]; m.put(c("creak_b", 0, .8, .45, low=2000), 13, -6, .4); rise_("bowl_sing", 73.5, 147, 6, 19.3, -6, (1, 1.5, 2), 1800)      # the key, click by click
    boom(20, 4, (80, 32), 1.1, (("gate", 2, W(r=.5, d=2., low=3500)), ("door", 1, W(r=.6, d=1.4, low=2500)), ("iron_bar", 0, W(r=.4, low=3000)), ("bell", -5, W(d=3, r=.5, low=2500))), .1)
    hum(147, 20, 54, -5, "bowl_low", .2, (1, 1.5), low=1800); hum(73.5, 20, 54, -5, "bowl_sing", .3, (1, 1.5, 2), low=1200)
    for i, (t, r) in enumerate(((28, .8), (37, .7), (45, .9))): m.strike(c("gate", 0, .9, r, low=3500), t, -4 - i, .4); m.strike(c("thump_a", r=.7, low=1500), t, -5 - i, .3); bowl(147 * (2, 1.5, 2.5)[i], t + .3, -9, 2.)      # they rebound
    m.strike(c("ratchet", .05, .5, .6, low=3500), 52, -5, .4); [tick_(52.6 + (22 * i / 14) ** 1.02, -6 - .3 * i, .9 - .03 * i, i) for i in range(14)]; m.put(rate(c("clock_wind", 0, 2.6, low=3500)[::-1], .9), 53, -9, .4); hiss(54, 72, -9, .3, .55, 2500); bed("grind", 56, 78, -9, .4, .5, low=1300); m.strike(c("thump_b", r=.55, low=1000), 74, -8, .4)
