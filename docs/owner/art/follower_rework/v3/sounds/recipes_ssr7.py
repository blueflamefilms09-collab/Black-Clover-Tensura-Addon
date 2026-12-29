# The 49 moves of the seven SSR kits (order and ticks of kits_ssr7.md), then the bow of the ravenshot. Read by make_sounds_ssr7.py. All times in ticks; db is relative.
# Every follower has a family of its own: fire breath, wings of flame, flint / taut threads, ice, glass, loom / honey, bees, leaves, warm bells / ravens, string, hush, coin / millstone, hammer, crystal, lion / silk, iron fans, gusts, ankle bells / quill, pages, ink, runes.
W = lambda **k: k
TICKS = dict(emberwing_trimmed_wick=34, emberwing_feather_fuses=44, emberwing_ember_wake=30, emberwing_flint_and_steel=38, emberwing_lantern_of_wings=50, emberwing_thermal=48, emberwing_falling_embers=76,
    frostweaver_running_stitch=36, frostweaver_snow_globe=62, frostweaver_cross_stitch=38, frostweaver_frost_shawl=50, frostweaver_skaters_figure=30, frostweaver_warp_and_weft=46, frostweaver_winters_weave=78,
    sunpetal_golden_pour=48, sunpetal_seed_spitter=36, sunpetal_turning_heads=58, sunpetal_bee_line=38, sunpetal_honeycomb_shelter=54, sunpetal_petal_parasol=48, sunpetal_sunflower_field=80,
    ravenshot_black_quill=32, ravenshot_thiefs_errand=46, ravenshot_one_feather_falls=54, ravenshot_dead_tree_roost=60, ravenshot_folded_cloak=30, ravenshot_shiny_thing=52, ravenshot_unkindness_of_ravens=78,
    granite_quarry_blow=36, granite_runaway_millstone=44, granite_keystone_drop=54, granite_purple_vein=44, granite_lions_greeting=50, granite_the_old_road=32, granite_lion_of_the_mountain=82,
    fandance_opening_bow=32, fandance_borrowed_fan=40, fandance_peacocks_eyes=44, fandance_sash_draw=42, fandance_behind_the_fan=46, fandance_turn_on_one_foot=30, fandance_nine_fan_waltz=78,
    runebound_underline=34, runebound_ink_blot=52, runebound_bookmark=30, runebound_in_brackets=38, runebound_dust_jacket=50, runebound_pop_up_chapter=56, runebound_unwritten_page=82,
    bow_raven_draw=16, bow_raven_loose=12)
BIG = ("emberwing_falling_embers", "frostweaver_winters_weave", "sunpetal_sunflower_field", "ravenshot_unkindness_of_ravens", "granite_lion_of_the_mountain", "fandance_nine_fan_waltz", "runebound_unwritten_page")

def beat(what, t0, t1, db, hz, r=1., low=None, peak=.4, wet=.4, hz2=None, s=0):
    """a steady recording that flutters or whirls: moth wings, a spinning wreath; hz = beats a second, hz2 = at the end"""
    x = loop(what, (t1 - t0) / 20, r, s); x = lp(x, low) if low else x; n = len(x); f = np.linspace(hz, hz2 or hz, n); m.put(x * (.12 + .88 * np.abs(np.sin(np.pi * np.cumsum(f) / SR)) ** 3) * curve(n, (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def rise_(what, hz0, hz1, t0, t1, db, notes=(1,), low=2600, wet=.3):
    """a held tone that is wound up from hz0 to hz1 and stops there: the dynamo"""
    x = src(what); n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n)
    for k, q in enumerate(notes): y = np.interp((np.cumsum(hz0 * (hz1 / hz0) ** (u ** 1.4)) * q / pitch(what)) % (len(x) - 9000) + 4000, np.arange(len(x)), x); m.put(ends(lp(y, low) * (.1 + .9 * u ** 1.5), .05, .03), t0, db - 2 * k, wet)
# ---- made by calculation: a plucked string, bees, a nib on parchment
def wander(n, hz): k = max(4, int(n / SR * hz) + 3); return np.interp(np.arange(n) / SR * hz, np.arange(k), rng.standard_normal(k))      # a value that strays, hz new places a second
def pluck(hz, t, db, d=1., bend=1., soft=1.3, wet=.5, hit=False):
    """a taut thread or bowstring that is plucked; bend > 1: it starts sharp and falls to its note, < 1: it is pulled tighter as it rings"""
    n = int(d * SR); s = np.arange(n) / SR; ph = 2 * np.pi * np.cumsum(hz * (1 + (bend - 1) * np.exp(-s * 9))) / SR; x = sum(np.sin(k * np.sqrt(1 + .0005 * k * k) * ph) * k ** -soft * np.sin(k * .7) * np.exp(-s * (2.5 + 1.1 * k) / d) for k in range(1, 18) if k * hz < 7500); m.put(ends(x, .002, .05), t, db, wet, hit=hit)
def bees(hz, t0, t1, db, n=3, peak=.4, hz2=None, low=2400, wet=.3):
    """wings that hum: n of them, each a little off, never quite steady; hz2 = where the pitch ends (a bee that passes)"""
    L = int((t1 - t0) / 20 * SR); y = np.zeros(L); u = np.linspace(0, 1, L); f = hz * ((hz2 or hz) / hz) ** (1 / (1 + np.exp(-12 * (u - peak))))
    for _ in range(n): ph = 2 * np.pi * np.cumsum(f * (rng.uniform(.95, 1.06) + .014 * wander(L, 9))) / SR + 6 * rng.random(); y += sum(np.sin(k * ph + k * k) / k ** .8 for k in range(1, 13)) * (1 + .3 * wander(L, 14))
    m.put(ends(lp(hp(y, 130), low), .02, .05) * curve(L, (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def nib(t0, t1, db, press=.4, big=1., wet=.3):
    """one stroke of a quill: the dry scratch of the point over the grain of the parchment, thin, thick, thin; big > 1 = a larger, deeper quill"""
    L = int((t1 - t0) / 20 * SR); g = np.abs(wander(L, 95 / big)) ** 1.5; u = np.linspace(0, 1, L); x = gainfft(rng.standard_normal(L), lambda h: np.exp(-.5 * (np.log2(np.maximum(h, 20) * big / 2300) / .75) ** 2) + .55 * np.exp(-.5 * (np.log2(np.maximum(h, 20) * big / 620) / .5) ** 2)); m.put(ends(x * (.12 + g) * (.25 + curve(L, (0, 0), (press, 1), (1, 0)) ** .8), .008, .03), t0, db, wet)

# ---- Emberwing Knight: fire breath, wing beats of flame, flint
for n_ in ("torch", "fire_bush", "fire_whoosh", "fire_hit", "stove"): CACHE[n_] = hp(src(n_), 190)      # the fire of this group is breath, not rumble
def flap(t, db, r=.6, fire=0.): m.strike(c("wing_a", r=r, low=4500), t, db, .4); m.put(c("fire_whoosh", .1, .7, 1.2 * r + .35, low=4500), t - 1.5, db - 3 + fire, .3)      # one beat of a burning wing
def ignite(t, db, r=1.): m.put(c("match", .95, .6, r, low=5500), t - 1, db, .4); m.put(c("torch", .5, .4, 1.1 * r, low=4000), t, db - 4, .3)
@move("open", .9, (11,), "Pinched flame flares")
def emberwing_trimmed_wick():
    bed("torch", 0, 9, -3, .15, 1.1); rise_("glass_rub", 330, 880, 2.5, 8.6, -7, (1, 1.5), 4000); m.put(c("sword_slide", 0, .7, 1.15, low=6500), 2.5, -8, .4); breath(2, 10.4, -9, 1500, 260, "torch"); m.put(c("cloth", r=1.2), 1.5, -11)
    air(10, -2, 300, 1500, 7, .8, "torch"); boom(11, 1, (108, 40), .8, (("fire_whoosh", 3, W(r=.85)), ("fire_hit", 1, W(r=.75)), ("sword_ring", -8, W(r=.7, low=5000))), .12)
    air(14.5, 0, 1100, 200, 17, .25, "torch", width=1.8); bed("fire_bush", 11, 30, -2, .2, .8); grains("crackle fire_hit", 18, 33, 9, -11, (.8, 1.3), .8, low=5000); m.put(c("fire_whoosh", 0, .9, .75, low=2500), 24, -9, .4)
@move("open", 1., (14,), "Burning feathers fly")
def emberwing_feather_fuses():
    flap(2, -4, .6)
    for i in range(4): ignite(4.4 + 1.5 * i, -4 + .4 * i, .95 + .08 * i); m.put(tone("bowl_high", 330 * (1, 1.2, 1.5, 1.8)[i], d=1.2, low=4000), 4.4 + 1.5 * i, -11, .6)
    bed("fuse", 5, 14, -8, .85, .9, low=5000); breath(4, 11, -9, 200, 1000, "torch")
    for i in range(4): m.put(c(("arrow_b", "arrow_c")[i % 2], r=.62 + .06 * i), 10 + .5 * i, -5, .5)
    air(12.6, -4, 500, 1700, 7, .7, "torch")
    boom(14, 1, (112, 44), .6, (("fire_hit", 2, W(r=.85)), ("fire_whoosh", -1, W(r=1.05))), .25)
    for i in range(1, 4): boom(14 + 1.3 * i, -4 - i, (118 - 5 * i, 52), .35, (("fire_hit", 1, W(r=.95 + .1 * i, d=.7)),), 1, thud=None)
    bed("fire_bush", 14, 32, -4, .2, .9); bed("crackle", 18, 42, -8, .4, .9)
    for i in range(4): m.put(c("satin", .5 * i, .5, .9, low=4500), 27 + 2.4 * i, -11 - i, .4); m.put(c("steam", 1.2, .3, .5, low=1400), 28 + 2.4 * i, -16, .5)
@move("open", .8, (7,), "Wings of flame sweep")
def emberwing_ember_wake():
    m.put(c("cloth", r=.75), 0, -5, .3); breath(0, 6.4, -4, 130, 800, "torch"); m.put(c("satin", .2, .5, .8, low=5000), 1.5, -6)
    boom(7, 1.5, (98, 38), .7, (("wing_a", 3, W(r=.5, low=4500)), ("fire_whoosh", 1, W(r=.9)), ("stones", -8, W(d=.6, r=1.1))), .2)
    air(11, 0, 350, 1500, 16, .35, "torch", width=1.7); bed("torch", 8, 24, -5, .35, 1.1)
    for i, t in enumerate((9.5, 11.6, 13.7, 15.8)): m.put(c("fire_whoosh", .05, .8, 1.05 + .08 * i, low=5000), t, -5 - .6 * i, .4)
    bed("fire_bush", 9, 29, -3, .4, .85); grains("crackle", 14, 30, 8, -12, (.8, 1.2), .8); m.strike(c("thump_b", r=.9, low=1500), 18, -7)
@move("open", 1., (12,), "Flint lights a fuse")
def emberwing_flint_and_steel():
    m.put(c("sword_slide", .1, 1.1, .62, low=5500), 0, -2, .3); m.put(c("sword_draw", .2, .8, .75, low=5000), 1.5, -7, .3); grains("fuse arc", 1.5, 8, 9, -7, (.9, 1.3), 1.2, d=.25, low=6000); m.strike(c("metal_b", 0, .5, .8, low=5000), 7.6, -5, .4)
    m.put(c("match", .9, .6, 1.1, low=6000), 8, -3, .4); bed("fuse", 8, 14, -2, .8, 1., low=6000); breath(7, 11.6, -7, 260, 1700, "torch")
    boom(12, 1, (100, 38), .8, (("fire_whoosh", 3, W(r=.7)), ("fire_hit", 1, W(r=.7)), ("wing_a", -3, W(r=.6))), .15)
    air(16, 0, 260, 1300, 20, .3, "torch", width=1.8); bed("fire_bush", 12, 34, -2, .3, .75); bed("wind", 14, 36, -8, .4, .8, low=1500)
    for i in range(6): m.put(c("fire_hit", .02, .5, 1.1 - .06 * i, low=3500), 22 + 1.6 * i, -10 - .6 * i, .4)
    grains("crackle", 24, 38, 8, -13, (.8, 1.2), .8)
@move("hall", 1., (13, 41), "Wings fold to a lantern")
def emberwing_lantern_of_wings():
    m.put(c("satin", 0, .5, .9, low=5000), 0, -7, .35); m.put(c("cloth", r=.9), 0, -8, .3)
    for i in range(8): t = 2.4 + 1.25 * i; m.put(c("satin", .3 * (i % 7), .35, .85 + .04 * i, low=5000), t, -6 + .3 * i, .35); m.strike(c("metal_b" if i % 2 else "glass_b", 0, .5, .7 + .04 * i, low=4500), t + 1, -14, .5)
    breath(2, 13, -6, 130, 700, "torch"); hum(131, 3, 44, -8, "bowl_sing", .4, (1, 1.5), low=1700)
    boom(13, 0, (84, 40), .9, (("wing_a", 2, W(r=.55, low=4500)), ("fire_whoosh", 1, W(r=.65, low=4000)), ("bowl_low", -1, W(r=.75, d=3))), .3, wet=.45)
    bed("stove", 13, 42, -4, .3, .8, low=900); bed("fire_bush", 13, 40, -9, .3, .7, low=3500); choir(12, 42, -6, .5, .4, low=1800, notes=(1, 1.5)); [air(t, -12, 200, 480, 10, .5, "torch", .4) for t in (20, 27, 34)]
    breath(35, 40.6, -8, 160, 900, "torch"); boom(41, -2, (100, 42), .6, (("wing_a", 2, W(r=.7)), ("fire_whoosh", 1, W(r=1.)), ("fire_hit", -1, W(r=.9))), .4); grains("satin crackle", 43, 54, 8, -10, (.8, 1.2), .7, low=5000)
@move("open", 1.2, (14,), "Hot air rises")
def emberwing_thermal():
    m.strike(c("sword_ring", 0, .8, .55, low=3500), 1.4, -7, .3); m.strike(c("thump_a", r=.8, low=1500), 1.4, -5); grains("ice_crack brick", 3, 12, 10, -9, (.45, .75), 1.3, d=.3, low=2200, swell=5); rumble(1, 24, -4, .6); breath(1, 14, -3, 90, 420, "torch", width=1.8)
    boom(14, 2.5, (72, 32), 1.3, (("fire_whoosh", 2, W(r=.5, low=3500)), ("wing_a", -1, W(r=.4, low=1500))), .3)
    air(24, 0, 170, 900, 36, .35, "torch", .4, 1.9); bed("wind", 13, 46, -3, .35, .6, low=1100); choir(12, 48, -8, .5, .45, low=1500, notes=(1, 1.5)); hum(98, 10, 44, -9, "bowl_low", .4)
    for i, t in enumerate((19, 24.5, 30, 36)): m.put(c("fire_whoosh", 0, 1.1, .75 + .07 * i, low=3500), t, -6 - i, .5)
    grains("crackle satin", 18, 46, 13, -12, (1., 1.5), .9, low=5000)
@move("vault", 1.3, (28,), "Falling star of embers")
def emberwing_falling_embers():
    # the sigil of wings writes itself in fire; two beats carry them up
    choir(0, 27, -9, .5, .8, low=2000, notes=(1, 1.2, 1.5)); bed("fuse", 0, 14, -10, .5, .8, low=4500); m.put(c("satin", 0, .8, .8), 1, -7); [m.put(tone("bowl_low", 147 * (1, 1.2, 1.5, 2)[i], d=1.8, low=3000), 1 + 2.4 * i, -8, .6) for i in range(4)]
    flap(7, -1, .5, 1); air(9, -7, 200, 700, 9, .4, "torch"); flap(12.5, 0, .45, 2); air(15, -5, 200, 900, 10, .4, "torch")
    # they hang at the top: only the wings are heard; then they fold and dive
    bed("fire_bush", 13, 24, -8, .5, .7, low=2500); m.put(c("wing_a", r=.75, low=2500), 21, -8, .5); breath(19, 27.7, 1, 1900, 240, "torch", power=2., width=1.8); back("cymbal_rev", 27.6, -8, r=.9); rise_("glass_rub", 990, 330, 21, 27.5, -10, low=4000)
    boom(28, 5, (88, 26), 1.7, (("fire_hit", 2, W(r=.5)), ("fire_whoosh", 3, W(r=.55)), ("thunder_a", 0, W(d=2.5, r=.75, low=3500)), ("wing_a", 0, W(r=.4)), ("shatter", -9, W(r=.5, low=4000))), .07, wet=.45)
    air(33, 0, 1300, 160, 26, .2, "torch", .4, 1.8); bed("fire_bush", 28, 60, -1, .15, .65); rumble(28, 56, -4, .2, .7)
    # the feathers stand like swords, then burn down one by one
    for i in range(6): m.strike(c("sword_ring", 0, .8, .6 + .05 * i, low=4500), 30 + .8 * i, -8 - .3 * i, .6)
    for i in range(9): t = 42 + 3.1 * i; m.put(c("fire_whoosh", .1, .7, 1.1 - .05 * i, low=3500), t, -9 - .5 * i, .5); m.put(tone("bowl_high", 440 * (2, 1.8, 1.5, 1.2, 1, .9, .75, .6, .5)[i], d=1.5, low=4000), t + .4, -11 - .3 * i, .7)
    bed("crackle", 34, 78, -7, .3, .85); choir(30, 74, -10, .5, .3, low=1500, notes=(1, 1.5)); m.put(c("steam", 1.2, .5, .45, low=1200), 71, -16, .5)

# ---- Frostweaver: taut threads, creaking ice, glass, the clack of the loom
def clack(t, db, r=1.): m.strike(c("arrow_wood", 0, .3, .8 * r, low=3500), t, db, .3); m.strike(c("creak_b", 0, .2, 1.3 * r, low=4000), t, db - 5, .3)      # shuttle and batten
def ping(hz, t, db, d=1.2, wet=.7): m.put(tone("glass_a", hz, d=d, low=6000), t, db, wet)
def taut(t0, t1, db, r=.7): m.put(c("rope_slide", 0, 1.2, 1.2 / ((t1 - t0) / 20) * 1., low=3200) if r is None else c("rope_slide", 0, (t1 - t0) / 20 * r, r, low=3200), t0, db, .3)
@move("open", .9, (10, 19), "Ice needle sews")
def frostweaver_running_stitch():
    clack(.6, -5); taut(1, 6, -5, .9); rise_("glass_rub", 392, 784, 1, 8, -8, low=4500); m.put(c("ice_crack", 0, .5, 1.3, low=5500), 3, -9, .4); pluck(294, 4.5, -7, .8, .8); breath(3, 9.6, -9, 300, 1700)
    boom(10, 1, (118, 48), .5, (("ice_rock", 2, W(r=.9)), ("arrow_c", 1, W(r=.8)), ("ice_crack", 0, W(r=.8))), .25)
    for i in range(1, 5): t = 10 + 1.65 * i; m.strike(c(("ice_crack", "ice_rock")[i % 2], 0, .4, 1. + .06 * i, low=5500), t, -5 - .4 * i, .4); air(t - .6, -9, 600, 2200, 3, .6); pluck(294 * (1, 1.125, 1.2, 1.5, 1.8)[i], t, -7, .7)
    taut(15.5, 19, -4, .8); rise_("glass_rub", 294, 880, 15, 18.8, -8, low=4500)
    boom(19, -1, (105, 46), .5, (("ice_break", 1, W(r=.85)), ("shatter", -4, W(r=1.1, low=5500))), .4); pluck(196, 19, 0, 1.3, 1.12, 1.1, hit=True)
    grains("ice_crack ice_lake", 20, 33, 9, -9, (1., 1.5), .7, low=5500); shimmer(784, 20, 36, 9, -11, "minor", .8, 0)
@move("hall", 1.3, (15,), "Snow globe closes")
def frostweaver_snow_globe():
    for i, h in enumerate((784, 988, 1175)): m.put(tone("mbox_g", h, d=1.4, low=5500), .1 + 2.3 * i, -7, .7)
    m.put(c("swing_slow", 0, .8, 1.3), 6, -8, .4); m.strike(c("glass_b", r=.8, low=4500), 10.8, -6, .5); m.strike(c("thump_b", r=1., low=1500), 11, -6); hum(294, 9, 16, -8, "glass_rub", .9, (1, 1.5)); breath(8, 14.6, -7, 200, 1300)
    boom(15, 4, (76, 38), 1.1, (("glass_a", 2, W(r=.38, low=5000)), ("bowl_low", -6, W(r=.94, d=3)), ("creak_b", -3, W(r=.6)), ("ice_rock", -2, W(r=.6))), .25, wet=.5)
    bed("wind", 15, 54, -8, .4, 1.3, low=2600, wet=.5); air(26, -5, 500, 1300, 24, .45, "wind_howl", .5); choir(14, 56, -10, 1., .4, low=2400, notes=(1, 1.5))
    m.put(c("creak_a", 0, 1., .55, low=2800), 22, -7, .4); m.put(c("creak_c", 0, .9, .5, low=2600), 32, -9, .4)      # it is tipped once and set down again
    for i, (t, h) in enumerate(((20, 1175), (24, 988), (28, 784), (32, 880), (37, 740), (42, 587))): m.put(tone("mbox_g", h, d=1.6, low=5000), t, -8 - .5 * i, .8)
    shimmer(1175, 17, 50, 14, -14, "light", 1., 0)
    for i in range(7): m.put(c(("drop", "cave_drop", "blop_b")[i % 3], 0, .5, .9 + .08 * i, low=5500), 46 + 2.1 * i, -10 - .4 * i, .7)
    bed("stream", 46, 64, -15, .4, 1., low=2500)
@move("open", .9, (13, 23), "Ice threads cross")
def frostweaver_cross_stitch():
    for i in range(6): pluck(294 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i], .2 + 1.1 * i, -6 + .3 * i, .8, 1.03)
    taut(6, 10.5, -5, .8); air(9.6, -5, 500, 1800, 5, .6); air(11.4, -4, 500, 2000, 4, .7); m.put(c("satin", .3, .5, 1.1), 8.5, -8)
    boom(13, 1, (112, 46), .5, (("ice_rock", 1, W(r=.8)), ("rope_slide", -3, W(r=1.4, d=.5, low=4000)), ("scissors", -5, W(r=.6, low=5000))), .25); pluck(147, 13, 1, 1.2, .82, 1., hit=True); pluck(220, 13.8, -3, 1., .85, 1.)
    m.put(c("ice_lake", .4, 1., 1.1, low=5000), 15, -5, .4); rise_("glass_rub", 330, 700, 14, 22.6, -9, low=4000); taut(17, 22.5, -7, .75)
    boom(23, -.6, (105, 45), .5, (("ice_break", 2, W(r=.85)), ("shatter", 0, W(r=.9, low=6000)), ("ice_crack", 0, W(r=.7))), .35)
    grains("ice_crack shatter glass_b", 24.5, 37, 12, -9, (1.1, 1.6), .7, low=6000); shimmer(880, 25, 40, 10, -12, "minor", .8, 0)
@move("small", 1., (13, 41), "Frost shawl is woven")
def frostweaver_frost_shawl():
    for i in range(6): clack(1 + 1.7 * i, -5 + .4 * i, .9 + .05 * (i % 2)); m.put(c("rope_slide", .1, .35, 1.5, low=4500), 1.5 + 1.7 * i, -9, .3); pluck(196 * (1, 1.125, 1.2, 1.5, 1.8, 2)[i], 1 + 1.7 * i, -9, .8)
    bed("wicker", 0, 12, -13, .6, 1.3, low=4000); air(12.2, -2, 300, 1300, 8, .75)
    boom(13, 0, (92, 42), .8, (("cloth", 3, W(r=.6)), ("wing_a", 1, W(r=.7)), ("ice_crack", -1, W(r=.7, low=5000))), .3); m.put(c("satin", .2, 1.1, .8), 13.5, -4, .4)
    hum(220, 12, 42, -9, "glass_rub", .4, (1, 1.5), low=3000); choir(12, 44, -7, .667, .4, low=2000, notes=(1, 1.5)); bed("wind", 13, 40, -10, .4, 1., low=2000)
    for i in range(8): ping(784 * SCALE["minor"][i * 3 % 7] / 1.5, 17 + 2.6 * i, -12, 1.)
    m.put(c("satin", 1.4, .7, 1.), 37, -5, .4); boom(41, -2, (108, 48), .5, (("wing_a", 2, W(r=.8)), ("shatter", 0, W(r=1.1, low=5500)), ("cloth", 1, W(r=.7))), .4); grains("ice_crack glass_b shatter", 42.5, 54, 11, -10, (1.2, 1.7), .7, low=6000); shimmer(988, 42, 54, 7, -13, "minor", .8, 0)
@move("open", .8, (7, 16), "Skates cut the ice")
def frostweaver_skaters_figure():
    m.put(c("ice_lake", 1., 1.2, .85, low=4000), 0, -3, .4); m.put(c("creak_a", 0, .5, .7, low=3000), 1, -8); grains("ice_crack", 1, 6.5, 6, -8, (.7, 1.1), 1.2, low=4500); breath(1, 6.6, -9, 300, 1500)
    boom(7, 0, (115, 48), .5, (("sword_slide", 2, W(r=.95, low=6000)), ("ice_rock", 1, W(r=.9)), ("swing_b", 1, W(r=.8))), .3)
    m.put(c("sword_draw", .2, 1.1, 1.05, low=5500), 8, -4, .5); air(12, -1, 500, 1900, 14, .5, wet=.4); m.put(c("sword_slide", .1, .9, .7, low=5000), 10, -5, .5); hum(392, 7, 20, -10, "glass_rub", .5, (1, 1.5))
    boom(16, -1.5, (110, 50), .4, (("shatter", 1, W(r=.95, low=6000)), ("ice_break", 0, W(r=1.1)), ("steam", -5, W(d=.8, r=.8, low=4500))), .45); m.put(c("steam", .1, .9, .8, low=4500), 16.2, -9, .4)
    grains("ice_crack glass_b", 17.5, 29, 9, -10, (1.2, 1.7), .7, low=6000); m.put(c("ice_lake", 2.6, 1.2, 1., low=3500), 20, -9, .5)
@move("hall", 1., (16, 21), "Cloth of ice is torn")
def frostweaver_warp_and_weft():
    for i in range(9): pluck(196 * 1.0905 ** (i * 1.33), .6 + .42 * i, -6, .9, .93); i % 2 or m.put(c("ice_crack", 0, .3, 1.1 + .05 * i, low=5000), .6 + .42 * i, -11, .4)
    for i in range(5): clack(6.4 + 1.55 * i, -5 + .5 * i, 1 + .06 * (i % 2)); air(7 + 1.55 * i, -9, 500, 1700, 3, .5); m.put(c("rope_slide", .1, .3, 1.6, low=4500), 6.6 + 1.55 * i, -9, .3)
    breath(6, 15.6, -7, 200, 1500); hum(196, 4, 17, -8, "glass_rub", .9, (1, 1.5, 2), low=3500)
    boom(16, 2, (92, 38), .9, (("ice_rock", 2, W(r=.6)), ("ice_break", 1, W(r=.75)), ("glass_a", -2, W(r=.45, low=4500))), .15)
    for k, r in enumerate((.75, .95)): m.put(c("satin", .2 + k, 1., r, low=5500), 17 + k, -2 - 2 * k, .4)      # torn from top to bottom
    m.put(c("splinter", 0, .6, 1.2, low=5500), 17.6, -5, .4); boom(21, -2, (105, 44), .5, (("shatter", 2, W(r=.75, low=6000)), ("ice_break", 1, W(r=.65))), .6)
    [pluck(392 / 1.19 ** i, 18 + .8 * i, -6, .8, 1.25) for i in range(6)]
    m.put(c("ice_lake", 1.6, 1.8, .8, low=4000), 23, -7, .5); grains("ice_crack shatter glass_b", 23, 44, 14, -9, (.9, 1.5), .7, low=5500); shimmer(587, 24, 46, 9, -13, "minor", .8, 0)
@move("vault", 1.4, (28, 57), "Winter's net comes down")
def frostweaver_winters_weave():
    # the loom goes up; six arms of the snowflake are drawn, one after another
    clack(.8, -4); m.put(c("satin", 0, .7, .9), 1, -8); breath(1, 9, -8, 150, 900); choir(0, 30, -7, .667, .8, low=2200, notes=(1, 1.2, 1.5))
    for i in range(6): t = 8.5 + 1.75 * i; m.put(c("ice_lake", .5 * i, .6, 1.05 + .05 * i, low=4500), t - .6, -7, .5); ping(294 * SCALE["minor"][i], t, -5, 1.8); pluck(147 * SCALE["minor"][i], t, -6, 1.2, .9)
    for i in range(9): m.put(c("rope_slide", .1, .3, 1.3 + .05 * i, low=4000), 12.5 + 1.2 * i, -11, .4); pluck(294 * 1.08 ** i, 12.5 + 1.2 * i, -10, .7)
    breath(18, 27.6, -1, 1500, 200, "wind", power=1.8, width=1.7); m.put(c("satin", .2, 1.3, .7, low=4000), 19, -6, .5)
    # it lies down over them and freezes
    boom(28, 5, (76, 28), 1.6, (("ice_rock", 2, W(r=.45)), ("ice_break", 2, W(r=.55)), ("wing_a", 1, W(r=.4, low=3000)), ("glass_a", 0, W(r=.3, low=4000)), ("gong", -7, W(r=.8, d=3, low=1600))), .08, wet=.45)
    m.put(c("ice_lake", .2, 2.6, .6, low=4000), 29, -3, .5); m.put(c("ice_lake", 2.8, 2.2, .75, low=4000), 38, -7, .5); air(33, -4, 900, 180, 22, .25, "wind_howl", .5)
    # frost flowers open on the knots
    for i in range(10): t = 32 + 2.1 * i; ping(587 * SCALE["minor"][i * 2 % 7] / (1 + i % 2), t, -9 - .2 * i, 1.6, .8); m.put(c("ice_crack", 0, .35, 1.3 + .04 * i, low=5500), t, -11, .5)
    hum(196, 28, 58, -9, "glass_rub", .5, (1, 1.5), low=2600); taut(50, 56, -8, .7)
    # and it breaks softly
    boom(57, -4, (98, 44), .7, (("shatter", 2, W(r=.7, low=5500)), ("ice_break", -1, W(r=.8, low=5000))), .5); grains("shatter glass_b ice_crack", 58, 78, 18, -9, (.9, 1.5), .7, low=5500, wet=.7); shimmer(784, 58, 82, 13, -12, "minor", .8, 0); [pluck(294 / 1.2 ** i, 58 + 2 * i, -10, 1.2, 1.1) for i in range(4)]

# ---- Sunpetal Cleric: honey, bees, leaves, warm bells, pouring water
def warm(hz, t, db, d=2.4, wet=.7): m.put(tone("bowl_low", hz, d=d, low=3500), t, db, wet); m.put(tone("bowl_high", hz * 2, d=d * .7, low=4500), t + .1, db - 6, wet)      # a warm bell
def sprout(t, db, r=1.): m.put(c("blop", .1, .4, .9 * r), t, db - 2, .3); m.put(c("foliage", 1.9, .35, 1.2 * r, low=6000), t + .3, db, .3); m.put(c("creak_c", 0, .3, 1.3 * r, low=4500), t, db - 5, .3)
@move("small", 1.1, (15,), "Golden water pours")
def sunpetal_golden_pour():
    m.put(c("iron_bar", 0, .5, .6, low=2500), .4, -14, .5); m.put(c("creak_b", 0, .5, .8, low=3000), 1, -11); hum(147, 0, 46, -9, "bowl_sing", .45, (1, 1.5), low=1700); warm(294, 3, -9); warm(370, 6.5, -9)
    m.put(c("cave_drop", 0, .8, .7), 9.8, -1, .7); breath(6, 14, -9, 200, 900)
    boom(15, 0, (82, 44), .8, (("splash", 0, W(r=.75, low=4500)), ("blop", 2, W(r=.55)), ("bowl_low", -5, W(r=1.18, d=3))), .35, thud=-7, wet=.45)
    bed("stream", 14, 36, 0, .25, .8, high=150, low=4500); bed("bubbles", 14, 34, -7, .3, .7, low=3000); bed("stream", 22, 46, -8, .4, 1.15, high=400, low=5000)
    for i, t in enumerate((20, 23, 26, 29)): sprout(t, -7 - .3 * i, 1 + .08 * i); warm(294 * (1, 1.25, 1.5, 2)[i], t + .6, -6 - .4 * i)
    choir(14, 48, -7, .667, .5, low=2400, notes=(1, 1.25, 1.5)); grains("foliage", 26, 44, 6, -13, (.9, 1.2), .8, d=.4, low=5000)
@move("open", .8, (11, 12.55, 14.1, 15.65), "Sunflower spits seeds")
def sunpetal_seed_spitter():
    m.put(c("foliage", 0, .4, 1.1), 0, -6, .3); m.put(rate(c("wind", 1, .5, low=1800), 1.3), .5, -7, .2); breath(0, 4.6, -6, 250, 900); m.put(c("creak_c", 0, .35, 1.1, low=4000), 1.6, -8)
    for i in range(4): t = 5.4 + 1.55 * i; m.strike(c("blop", .1, .35, 1.25 - .06 * i), t, -4, .3); m.put(c("bow_a", r=1.3), t, -8, .3); m.put(c("arrow_c", r=.95 + .05 * i), t + .3, -10, .4)
    for i, t in enumerate((11, 12.55, 14.1, 15.65)): boom(t, 1 - 1.1 * i, (130 - 6 * i, 56), .35, (("arrow_wood", 2, W(r=.75 + .07 * i)), ("nuts", -8, W(s=4.4, d=.3, r=.7, low=4000)), ("pruner", -2, W(r=.8 + .06 * i))), .5 if not i else 1, thud=-4)
    for i in range(4): t = 18 + 1.8 * i; sprout(t, -5 - .5 * i, 1.05 + .1 * i); m.put(tone("bowl_high", 440 * (1, 1.25, 1.5, 2)[i], d=1.3, low=5000), t + .7, -7 - .5 * i, .7)
    bed("foliage", 17, 34, -9, .4, 1., low=5000); m.put(c("creak_c", 0, .4, 1.5, low=4000), 28, -12, .4)
@move("open", 1.2, (17,), "Giant sunflower looks down")
def sunpetal_turning_heads():
    m.put(c("cloth", r=1., low=5000), 0, -8, .3); m.put(c("foliage", .3, .3, 1.1), 0, -10, .3)
    m.strike(c("thump_b", r=.9, low=1500), 2, -5, .4); m.strike(c("arrow_wood", r=.6, low=3000), 2, -7, .4); grains("coal stones", 2.5, 7, 5, -11, (.7, 1.), d=.3, low=2500); sprout(3.6, -5)
    m.put(c("creak_a", 0, 1.3, .7, low=3800), 4, -4, .4); m.put(c("creak_c", 0, .9, .6, low=3500), 8, -6, .4); bed("foliage", 4, 17, -4, .7, .9); breath(4, 16.4, -4, 130, 900); bed("wicker", 4, 16, -10, .8, .8, low=4000)
    boom(17, 1, (74, 36), 1.2, (("bowl_low", -4, W(r=.94, d=3.6, low=3500)), ("wing_a", 3, W(r=.42, low=2500)), ("gong", -6, W(r=.94, d=3, low=1800))), .3, thud=-5, wet=.55)
    choir(15, 48, -2, .667, .35, low=2800, notes=(1, 1.25, 1.5, 2)); hum(147, 16, 48, -7, "bowl_sing", .35, (1, 1.5), low=2000); air(22, -7, 900, 300, 18, .3)
    for i, t in enumerate((25, 36)): m.put(c(("creak_a", "creak_c")[i], .1, .7, .6, low=3000), t - 1, -8, .4); warm(294 / (1 + .2 * i), t, -7 - i); m.put(c("foliage", 1.8, .6, .8, low=4500), t, -9, .4)
    m.put(c("creak_a", .4, 1.4, .45, low=2500), 44, -6, .4); bed("leaves", 46, 62, -8, .5, .8, low=4500); m.strike(c("cloth", r=.5, low=1800), 53, -6, .4); warm(220, 53, -10)
@move("open", .9, (11,), "Bees of light fly")
def sunpetal_bee_line():
    bees(205, 0, 11, -5, 3, .8, 235, 2000); bees(230, 3.5, 7, -7, 1, .5, 210, 3000); warm(294, 1, -11); breath(4, 10.6, -8, 250, 1300); m.put(c("foliage", .3, .4, 1.2), 7.5, -8, .3)
    boom(11, 0, (108, 46), .5, (("swing_b", 2, W(r=.8)), ("bowl_low", -1, W(r=1.42, d=2)), ("wing_b", 0, W(d=.5, r=1.2)), ("arrow_b", 1, W(r=.7))), .3, thud=-4)
    bees(262, 10.6, 23, 3, 6, .22, 205, 3000)      # the swarm goes through, its hum falls as it passes
    air(14, -3, 500, 1800, 13, .3)
    for i in range(6): t = 12.4 + 1.35 * i; m.strike(c("arrow_c", r=1. + .05 * i), t, -9, .4); m.put(tone("bowl_high", 587 * SCALE["light"][i * 2 % 8] / 1.5, d=1.1, low=5000), t, -9, .7)
    bees(290, 23, 36, -5, 1, .35, 215, 3200); m.put(tone("bowl_high", 880, d=1.2, low=5000), 30, -12, .8)      # the late one
@move("small", 1.1, (14,), "Honeycomb fills")
def sunpetal_honeycomb_shelter():
    nib(.8, 6, -9, .5, 1.4); hum(294, 0, 14, -10, "glass_rub", .7); bees(196, 0, 48, -11, 3, .4, None, 1200)
    for i in range(11): t = 1 + 13 * (i / 11) ** .75; m.strike(c(("brick", "arrow_wood")[i % 2], 0, .22, 1.1 + .05 * (i * 3 % 5), low=2600), t, -7 + .25 * i, .3); m.put(tone("bowl_high", 392 * SCALE["light"][i % 8] / (1 if i < 8 else .5), d=1., low=4500), t, -11, .6)
    boom(14, 0, (86, 42), .8, (("bowl_low", -4, W(r=1.18, d=3)), ("thump_a", 0, W(r=.8, low=2000)), ("blop", 0, W(r=.6))), .35, thud=-4, wet=.45)
    for i in range(6): m.put(c(("blop", "blop_b")[i % 2], 0, .7, .42 + .035 * i, low=2200), 15 + 1.9 * i, -5 - .3 * i, .3)      # honey climbs, thick and slow
    bed("bubbles", 14, 32, -8, .4, .5, low=1600); choir(13, 48, -5, .667, .4, low=2000, notes=(1, 1.25, 1.5)); warm(294, 24, -9); warm(440, 28, -10); m.put(c("stream", 0, 1.1, .5, low=1600), 27, -10, .4)
    for i in range(6): m.put(c("blop", 0, .6, .75 - .06 * i, low=2000), 43.5 + 1.9 * i, -8 - .6 * i, .4)
    warm(196, 46, -10)
@move("open", 1., (13,), "Petal parasol snaps open")
def sunpetal_petal_parasol():
    m.put(c("satin", .1, .7, 1.), 0, -6, .3); m.put(c("foliage", 0, .5, 1.1), 2, -7, .3)
    for i in range(5): m.put(c("cloth", r=1. + .08 * i), 5 + .8 * i, -8 + .5 * i, .3)
    m.put(c("creak_c", 0, .4, 1., low=4000), 8, -7); breath(5, 12.4, -7, 250, 1300)
    boom(13, 1, (100, 44), .6, (("wing_a", 3, W(r=.7)), ("cloth", 2, W(r=.55)), ("breaker", -4, W(r=.8, low=4000)), ("bowl_low", -1, W(r=1.42, d=2.4))), .2)
    for i in range(6): m.strike(c("pruner_b", 0, .2, .9 + .06 * i, low=3500), 13.4 + .35 * i, -12, .4)
    air(18, -4, 300, 1100, 16, .3); m.put(c("satin", .6, 1.6, .6, low=4500), 16, -5, .4); choir(13, 40, -7, .75, .4, low=2400, notes=(1, 1.25, 1.5))
    for i, h in enumerate((330, 415, 494, 660, 494, 660, 830)): warm(h, 16 + 2.9 * i, -7 - .5 * i, 1.8)      # sun spots
    for i in range(5): m.put(c("satin", .4 * i, .35, 1.1, low=5000), 37 + 1.2 * i, -8 - .4 * i, .3)
    m.strike(c("cloth", r=.8), 43, -7, .4)
@move("hall", 1.5, (30,), "Sunflowers turn to the sun")
def sunpetal_sunflower_field():
    # the sigil and its ring of seeds; the rows push up from the middle outwards
    m.strike(c("thump_b", r=.9, low=1200), 1, -7, .4); choir(0, 40, -9, .667, .8, low=2200, notes=(1, 1.5))
    for i in range(8): m.put(tone("bowl_high", 294 * SCALE["light"][i % 8], d=1.2, low=4500), 1.5 + 1.1 * i, -10, .7)
    grains("coal stones", 7, 22, 8, -13, (.7, 1.), d=.3, low=2200); [sprout(7 + 2.1 * i, -7 + .3 * i, .8 + .05 * (i * 3 % 5)) for i in range(8)]
    bed("foliage", 8, 30, -4, .75, .9); bed("wicker", 9, 28, -12, .7, .9, low=4000); m.put(c("creak_a", 0, 1.2, .8, low=3500), 12, -9, .4)
    # a small sun rises; bees wake
    hum(98, 14, 74, -6, "bowl_low", .4, (1, 1.5)); breath(14, 29.4, -2, 120, 1100, "wind", 1.7, 1.7); bees(196, 16, 66, -13, 4, .45, None, 1500); m.put(c("satin", .2, 1.4, .8, low=4500), 23, -8, .5)
    # every head turns up to it
    boom(30, 8, (70, 34), 1.5, (("bowl_low", -7, W(r=.94, d=4, low=4000)), ("wing_a", 4, W(r=.45, low=3500)), ("gong", -9, W(r=.94, d=4, low=2200)), ("foliage", 1, W(s=1.9, d=1., r=.75, low=4000)), ("thump_a", 3, W(r=.6, low=2500))), .15, thud=-3, wet=.55)
    [m.strike(tone("bowl_low", h, d=3.4, low=3800), 30 + .2 * i, -11 - i, .8) for i, h in enumerate((294, 370, 440))]
    choir(28, 76, -7, .667, .3, low=3000, notes=(1, 1.25, 1.5, 2))
    # light goes to the friends, and rolls over the field like wind through corn, twice
    for i, h in enumerate((587, 740, 880, 1175, 880, 740, 587)): warm(h / 2, 34 + 3.4 * i, -6 - .5 * i)
    for t in (40, 53): air(t, -5, 300, 1100, 20, .45, "grass", .5, 1.6); bed("grass", t - 8, t + 9, -7, .5, 1., 4000)
    # and goes down again from outside in
    bed("leaves", 58, 80, -9, .4, .8, low=4000); m.put(c("creak_c", 0, 1., .5, low=2500), 60, -10, .4); [m.strike(c("cloth", r=.8 - .07 * i, low=2500), 62 + 2.6 * i, -10 - .5 * i, .4) for i in range(5)]; warm(147, 68, -8, 3)

# ---- Ravenshot: raven wings and calls, the string, a dark hush, a coin
def caw(t, db, r=.8, b=False, wet=.5): m.strike(c("raven_b" if b else "raven_a", r=r, low=5000), t, db, wet)
def beatwing(t, db, r=1.): m.strike(c("wing_b", .1, .5, 1.2 * r, low=5000), t, db, .4)
def raven_shot(t, db, r=1., duck=.2, extra=()): boom(t, db, (120 * r, 44), .5, (("bow_b", 3, W(r=.75 * r)), ("bow_a", 2, W(r=.7 * r)), ("cloth", -2, W(r=.7))) + tuple(extra), duck); pluck(98 * r, t, db - 3, .9, 1.2, 1.2, .3, True); m.put(c("arrow_b", r=.6 * r), t + .4, db - 2, .5)
def hush(t0, t1, db, peak=.5): bed("deep", t0, t1, db, peak, .6, low=700); choir(t0, t1, db - 2, .447, peak, low=1000, notes=(1, 1.2, 1.5))
@move("open", 1.1, (8,), "Black feather arrow cuts")
def ravenshot_black_quill():
    m.put(c("satin", .2, .35, 1.2), 0, -5, .3); beatwing(1.2, -7, 1.3); m.put(c("rope_slide", 0, .4, 1.1, low=3000), 3, -6); m.put(c("creak_c", 0, .35, 1.), 3.6, -4, .2); breath(2, 6.6, -9, 250, 1300)
    raven_shot(7, -4, 1., .5); boom(8, 1, (100, 36), .7, (("arrow_c", 2, W(r=.55)), ("sword_draw", 0, W(r=.8, d=1., low=5000)), ("cloth", 1, W(r=.5))), .5)
    m.put(c("satin", .3, 1., .6, low=5000), 8.6, -1, .4); air(11, -1, 1400, 260, 14, .2, "wind_howl", .5, 1.6); hush(8, 34, -4, .3); shimmer(698, 10, 26, 7, -14, "dark", .9, 0)
    for i in range(7): m.put(c("rope_slide", .1, .25, 1.25 + .05 * i, low=3500), 16 + 1.9 * i, -9 - .3 * i, .4); pluck(147 * 1.06 ** i, 16.6 + 1.9 * i, -12, .6)
    m.put(c("cloth", r=.8, low=3000), 30, -9, .4)
@move("open", 1., (13, 18.5, 24, 29.6), "Raven steals light")
def ravenshot_thiefs_errand():
    # a whistle (made here), wings, the thief on its way
    n = int(.42 * SR); u = np.linspace(0, 1, n); f = np.interp(u, (0, .25, .5, .55, 1), (900, 1250, 1180, 1050, 1500)); m.put(ends(np.sin(2 * np.pi * np.cumsum(f) / SR) + .04 * rng.standard_normal(n), .03, .08) * np.interp(u, (0, .1, .48, .53, .6, 1), (.6, 1, .8, .2, 1, .7)), .6, -9, .7)
    beatwing(5, -3, .9); beatwing(6.8, -3, 1.); beatwing(8.6, -4, 1.1); caw(9.2, -5, .9); air(11.5, -4, 400, 1500, 9, .7)
    for i, t in enumerate((13, 18.5, 24, 29.6)):
        boom(t, 1 - 1.2 * i, (125 - 6 * i, 54), .4, (("arrow_wood", 1, W(r=.95 + .05 * i, d=.4)), ("glass_b", 1, W(r=.55 + .06 * i, low=5500)), ("wing_b", -1, W(s=.1, d=.4, r=1.1))), .35 if not i else .6, thud=-5)
        m.put(tone("glass_rub", 349 * (1, 1.2, 1.5, 1.6)[i], d=1.1, a=.15, low=3500), t + .5, -8, .8); i < 3 and [beatwing(t + 1.8 + 1.6 * k, -7 - k, 1.1 + .05 * i) for k in range(2)]; i < 3 and air(t + 3, -8, 350, 1200, 6, .5)
    hush(4, 44, -10, .5); beatwing(33, -6, 1.); beatwing(35.4, -7, .95); beatwing(38, -7, .85); m.strike(c("cloth", r=.8), 40, -6, .3); ping(698, 40.6, -10, 1.4); m.strike(rate(c("raven_a", .05, .35, low=2500), .75), 42.6, -10, .5)
@move("vault", 1.2, (8, 19), "One great feather falls")
def ravenshot_one_feather_falls():
    m.put(c("satin", .3, .4, 1.1), 0, -8); m.put(c("creak_c", 0, .6, .85), 2, -5, .2); m.put(c("rope_slide", 0, .6, 1., low=2500), 3, -8); raven_shot(8, -4, 1.05, .6); air(10, -8, 700, 2000, 6, .3)
    # the hush: only the feather rocking on the air
    for i, t in enumerate((12, 14.8, 17.2)): air(t, -7 + i, 260, 620 - 60 * i, 5, .5, "wind", .5)
    hush(9, 50, -5, .3); breath(12, 18.5, -8, 700, 130, "wind_howl")
    boom(19, 4, (80, 28), 1.4, (("sword_draw", 1, W(r=.55, d=1.2, low=4500)), ("wing_a", 1, W(r=.42, low=3000)), ("cloth", 1, W(r=.42)), ("gong", -10, W(r=.63, d=3, low=1500))), .1, wet=.5)
    air(23, 0, 1300, 220, 16, .2, "wind", .5, 1.5); m.put(c("sword_slide", 0, 1.1, .5, low=4500), 20, -4, .6); shimmer(523, 21, 38, 6, -15, "dark", .8, 0)
    m.put(c("wing_a", r=.6, low=3500), 35.5, -6, .5); grains("satin", 36, 52, 12, -9, (.8, 1.3), .7, .6, 5000, .4); m.strike(rate(c("raven_b", low=2500), .7), 45, -14, 1.)
@move("cave", 1.2, (16,), "Dead tree opens its eyes")
def ravenshot_dead_tree_roost():
    m.put(c("cloth", r=.8), 0, -6, .3); m.put(c("satin", .3, .3, 1.1), .1, -9, .3)
    m.put(c("creak_c", 0, .5, .95), 2, -6, .2); raven_shot(8, -7, 1., .8); m.strike(c("arrow_wood", r=.7), 10.4, -3, .4)
    m.put(c("creak_a", 0, 1., .55, low=4000), 10, -2, .4); m.put(c("wicker", .5, .7, .6, low=4000), 11, -5, .4); grains("creak_b arrow_wood", 10.5, 15.5, 7, -8, (.6, 1.), 1.2, d=.25, low=3500); breath(9, 15.6, -7, 110, 700)
    boom(16, 2, (74, 30), 1.2, (("tree_hit", 1, W(r=.55, low=3500)), ("splinter", 0, W(r=.6, d=.8, low=4000)), ("wing_a", -2, W(r=.45, low=2000))), .2)
    hush(14, 58, -3, .35); air(24, -6, 500, 200, 22, .4, "wind_howl", .5)
    for i, t in enumerate((20, 22.6, 25, 27.2, 29.2)): m.strike(c("creak_b", 0, .2, 1.5, low=3500), t, -10, .6); m.put(tone("glass_rub", 233 * (1, 1.2, 1.0667, 1.5, 1.6)[i], d=1.4, a=.2, b=.6, low=2600), t, -7, .9)      # eyes, pair by pair
    caw(33, -7, .72, True, .8); m.put(c("creak_a", .2, 1.2, .42, low=2500), 36, -9, .5); m.strike(rate(c("raven_a", low=3000), .6), 41, -12, 1.)
    m.put(c("creak_c", 0, 1.2, .4, low=2200), 47, -7, .5); air(51, -7, 400, 100, 16, .3, "wind", .4); rumble(46, 62, -8, .4)
@move("open", .9, (7,), "Cloak becomes a raven")
def ravenshot_folded_cloak():
    m.put(c("cloth", r=.7), 0, -4, .3); m.put(c("satin", 0, .7, .95), 1, -3, .3); m.put(c("page_a", 0, .4, .7, low=4500), 3, -8, .3); breath(0, 6.6, -6, 500, 140); hush(0, 30, -8, .4)
    boom(7, 1, (92, 36), .7, (("wing_a", 3, W(r=.48, low=4500)), ("cloth", 1, W(r=.5)), ("swing_b", 0, W(r=.65))), .2); caw(8.6, -3, .68)
    air(11, 0, 300, 1100, 15, .35, "wind", .4, 1.6)
    for i, t in enumerate((10.4, 13.6, 16.6)): m.strike(c("wing_a", r=.62 + .04 * i, low=4000), t, -5 - i, .4)
    grains("satin", 9, 24, 9, -10, (.9, 1.3), .9, d=.35, low=5000); m.put(c("satin", 1.2, 1., .75), 19, -5, .4); m.strike(c("cloth", r=.6), 22, -5, .4)
@move("hall", 1.1, (16, 38.2), "Gold coin glitters")
def ravenshot_shiny_thing():
    # the trinket spins on the arrow, then hangs over there on its chain
    [m.strike(c("metal_a", 0, .5, 1.1 + .1 * i, low=6000), 1 + 1.7 * i, -9, .5) for i in range(3)]; m.put(c("chain_a", 0, .5, 1.2, low=5000), 1.5, -11); m.put(c("creak_c", 0, .5, 1.), 5, -7, .2); raven_shot(10, -5, 1., .7); m.put(c("nuts", .2, .8, 1.15, low=5500), 10.6, -9, .5)
    breath(9, 15.6, -7, 900, 180)
    boom(16, 1, (84, 38), 1., (("metal_b", 3, W(r=.5, low=5000)), ("chain_a", 0, W(r=.85, low=4500)), ("bell", -3, W(r=1.1, d=2.6, low=3000)), ("glass_a", -4, W(r=.5, low=5000))), .25, wet=.5)
    x = loop("nuts", 1.15, 1., .3); m.put(lp(x, 5500) * curve(len(x), (0, .5), (.3, 1), (1, 0)), 17, -8, .5)
    for i in range(8): m.put(tone("glass_b", 698 * (1, 1.5, 1.2, 2, 1.6, 1.5, 1.0667, 1)[i], d=1.1, low=6000), 18 + 2.3 * i, -8 - .2 * i, .8)      # spots of light
    hush(14, 40, -5, .75); bed("wind", 17, 38, -4, .85, .7, low=900); m.put(c("cymbal_rev", 1.2, 1.4, .9, low=3500), 24, -14, .5); air(36.6, -3, 1000, 200, 9, .8, "wind_howl")
    boom(38.2, -.8, (95, 36), .7, (("chain_c", 0, W(d=.8, r=.8, low=4500)), ("wing_a", 1, W(r=.55, low=3500)), ("door_slam", -3, W(r=.9, d=.6, low=2000))), .25); m.strike(c("metal_a", 0, .5, .8, low=5000), 40, -9, .6); caw(43, -9, .75, True, .8)
@move("vault", 1.4, (28,), "Unkindness of ravens")
def ravenshot_unkindness_of_ravens():
    m.put(c("cloth", r=.8), 0, -7, .3); beatwing(.6, -9, 1.1)
    # the sigil opens before the bow, the string is drawn slowly
    hush(0, 72, -5, .4); hum(116.5, 0, 28, -8, "bowl_sing", .85, (1, 1.2, 1.5), low=1600)
    for i in range(6): m.put(tone("bowl_low", 116.5 * SCALE["dark"][i], d=2, low=2600), 2 + 2.9 * i, -9, .7)
    m.put(c("creak_c", 0, .9, .6), 8, -4, .2); m.put(c("creak_a", 0, .9, .65, low=4500), 15, -5, .2); m.put(c("rope_slide", 0, 1.2, .8, low=2500), 14, -8, .3)
    # the cloak comes apart, feather by feather, each a bird
    for i in range(13): t = 7 + 17 * (i / 13) ** .8; m.put(c("wing_b", .3 * (i % 9), .35, 1.2 + .04 * (i * 3 % 7), low=5000), t, -10 + .3 * i, .4)
    caw(13, -9, .85, wet=.8); caw(19, -7, .8, True, .8); caw(22.4, -8, .95, wet=.8); breath(16, 26, -2, 140, 1100, power=2.)
    raven_shot(26, -4, .95, .45); air(27.4, -5, 400, 1600, 4, .7)
    # the arrow lands, and they pour after it
    boom(28, 6, (88, 27), 1.5, (("wing_a", 3, W(r=.4, low=4000)), ("bow_b", 1, W(r=.5)), ("thunder_a", -2, W(d=2., r=.7, low=2500)), ("flock", 1, W(d=1.2, r=.7, low=5000))), .1, wet=.45)
    for k, (t, r) in enumerate(((29, .75), (31, .9), (35, .8))): x = loop("flock", 1.15, r, .2 * k); m.put(lp(x, 5000) * curve(len(x), (0, .3), (.35, 1), (1, 0)), t, -1 - 1.5 * k, .4)
    beat("wing_b", 28, 60, -4, 7, .8, 4000, .3, .4, 5); air(34, 0, 250, 1200, 26, .35, "wind_howl", .5, 1.7)
    for i, (t, r) in enumerate(((30.5, .72), (33, .9), (35, .8), (38, .68), (41, .86), (45, .76), (50, .82))): caw(t, -3 - i, r, i % 2 == 1, .6 + .05 * i)
    # they wheel up, and the last feathers settle
    air(52, -6, 300, 900, 24, .4, wet=.6); [beatwing(56 + 3 * i, -8 - i, 1. - .05 * i) for i in range(4)]; caw(60, -13, .7, True, 1.); grains("satin", 62, 78, 7, -10, (.9, 1.2), .8, .4, 4500, .4); m.strike(c("cloth", r=.65, low=3000), 72, -8, .4)

# ---- Granite Warden: millstone, hammer on stone, crystal, the deep lion
def slab(t, db, r=.7, wet=.35): m.strike(c("brick", 0, .7, r, low=1700), t, db, wet); m.strike(c("thump_a", r=r, low=1800), t, db - 1, wet)
def crystal(hz, t, db, d=2., wet=.7): m.put(tone("glass_a", hz, d=1.4, low=5500), t, db, wet); m.put(tone("bowl_high", hz, d=d, low=4500), t, db - 3, wet)
def grind(t0, t1, db, r=.7, peak=.6, low=2400): bed("grind", t0, t1, db, peak, r, low)
def roar(t, db, r=.5, wet=.45):
    """the lion: the tiger's recording, far deeper, two sizes on top of each other"""
    for q, g in ((r, 0), (r * .74, 1), (r * 1.4, -1)): x = c("tiger", 0, 1.75, q, low=3200, a=.05); m.put(x * curve(len(x), (0, .5), (.22, 1), (.6, .7), (1, 0)), t, db + g, wet)
@move("open", .9, (12,), "Stone slab splits")
def granite_quarry_blow():
    m.put(c("cloth", r=.8, low=4000), 0, -7, .3)
    boom(2, -7, (85, 40), .5, (("thump_a", 0, W(r=.75)),), 1); grind(2, 6, -5, .9); grains("stones coal", 2.5, 6, 5, -10, (.7, 1.), d=.3, low=3000)
    for t in (5.8, 7.8): m.strike(c("iron_bar", r=.75, low=5000), t, -4, .4); m.strike(c("brick", 0, .3, 1.2, low=4000), t, -5, .3)
    crystal(392, 7.8, -12); breath(7.6, 11.5, -6, 160, 900); air(11.2, -3, 200, 900, 5, .8)
    boom(12, 3, (90, 30), 1., (("iron_bar", 0, W(r=.42, low=4000)), ("tree_hit", 0, W(r=.6, low=3500)), ("brick", 2, W(r=.55)), ("thump_b", 1, W(r=.55))), .12)
    m.put(c("ice_crack", 0, .7, .4, low=3000), 12.3, -3, .3)
    for i in range(7): t = 14 + .75 * i; slab(t, -5 - .3 * i, .75 + .05 * (i * 3 % 5))
    m.strike(c("stones", 0, 2., .8, low=4000), 19, -6); air(18, -7, 500, 130, 18, .3); rumble(12, 30, -7, .2); grains("stones", 24, 36, 4, -13, (.8, 1.1), .8, low=3500)
@move("open", 1., (12, 19.6, 33), "Millstone rolls away")
def granite_runaway_millstone():
    grind(0, 9, -2, .6, .5); rumble(0, 10, -5, .6); grains("coal stones", 3, 8, 7, -9, (.6, .9), d=.3, low=2500); m.strike(c("thump_b", r=.9), 9, -3); breath(5, 11.4, -8, 120, 600)
    boom(12, 1.6, (82, 32), .9, (("thump_a", 2, W(r=.5)), ("gate", -4, W(r=.55, d=1., low=2500)), ("brick", 1, W(r=.5)), ("stones", -3, W(d=.9, r=.8))), .2)
    beat("grind", 11.6, 31, 0, 5.2, .55, 1900, .2, .25, 2.6); rumble(10, 32, -1, .25, 1.); m.put(c("creak_a", 0, 1., .5, low=1800), 14, -10)      # it turns, slower and slower
    boom(19.6, -1.6, (92, 36), .6, (("thump_b", 1, W(r=.6)), ("stones", -2, W(d=.8, r=.9)), ("gate", -7, W(r=.7, d=.8, low=2500))), .4)
    for i, t in enumerate((25, 27.6, 29.6, 31)): m.strike(c("slide", 0, .4, .6 + .06 * i, low=2500), t, -6, .3)
    boom(33, -1., (80, 32), .9, (("door", 0, W(r=.55, d=1.2, low=3000)), ("brick", 1, W(r=.5)), ("thump_a", 1, W(r=.6))), .3); grains("stones coal", 34.5, 44, 6, -10, (.7, 1.), .7, low=3000); air(37, -8, 400, 130, 12, .3)
@move("vault", 1., (13.2, 20), "Keystone drops")
def granite_keystone_drop():
    for i in range(7): t = 2 + 1.35 * i; slab(t, -7 + .4 * i, .85 - .03 * i); i % 2 or grind(t - 1.6, t + .3, -11, .9, .7)
    grind(8, 13.5, -4, .5, .8); boom(13.2, -5, (90, 42), .5, (("brick", 1, W(r=.55)), ("thump_b", 0, W(r=.6))), .6); hum(147, 11, 22, -8, "bowl_low", .5, (1, 1.5)); crystal(294, 14, -10); m.put(c("grind", .6, .9, .7, low=2600), 15, -3, .4)
    m.strike(c("slide", 0, .4, .5, low=2000), 17.2, -7); air(19.4, -4, 700, 160, 6, .85)
    boom(20, 5, (84, 26), 1.3, (("tree_hit", 1, W(r=.5, low=3000)), ("brick", 2, W(r=.42)), ("thump_a", 2, W(r=.45)), ("gong", -6, W(r=.6, d=2.6, low=1300))), .1, wet=.45)
    for i, t in enumerate((23.7, 24.5, 25.6, 26.4, 27.5, 28.3, 29.4, 30.2)): slab(t, -2.5 - .4 * i, .55 + .04 * (i * 3 % 5))      # stone by stone
    m.strike(c("collapse", .3, 2.4, .7, low=2500), 25, -5); rumble(20, 42, -4, .3); m.strike(c("stones", .1, 2.4, .7, low=3500), 31, -5); air(33, -7, 420, 120, 20, .3); grind(43, 54, -9, .45, .4, 1500); grains("stones", 38, 50, 5, -13, (.7, 1.), .8, low=3000)
@move("cave", 1.3, (4.4, 13), "Crystal vein lights up")
def granite_purple_vein():
    m.put(c("cloth", r=.7, low=2500), 0, -8); m.strike(c("iron_bar", 0, .8, .8, low=4500), 4.4, -4, .8); m.strike(c("brick", 0, .3, 1., low=3500), 4.4, -6, .6); crystal(392, 4.6, -7, 2.6, .9)
    for i in range(5): m.put(tone("glass_b", 392 * (1, 1.2, 1.5, 1.8, 2)[i], d=.8, low=5000), 6.4 + 1.2 * i, -10 + .5 * i, .8)
    rumble(6, 26, -5, .4); breath(6, 12.6, -5, 160, 1100); grains("ice_crack", 8, 12.8, 6, -9, (.5, .8), 1.3, low=3000, swell=4)
    boom(13, 2, (82, 32), 1., (("ice_break", 1, W(r=.5, low=4500)), ("glass_a", 1, W(r=.42, low=5000)), ("stones", -2, W(d=.8, r=.7)), ("thump_a", 1, W(r=.6))), .15, wet=.45)
    for i in range(12): t = 14.4 + 1. * i; m.strike(c(("ice_rock", "ice_crack", "shatter")[i % 3], 0, .5, .6 + .05 * (i * 5 % 7), low=5000), t, -5 - .25 * i, .5); i % 2 or crystal(294 * SCALE["minor"][i // 2], t, -6 - .2 * i, 2.4)
    hum(196, 13, 42, -6, "glass_rub", .35, (1, 1.2, 1.5), low=3200); choir(12, 42, -8, .667, .4, low=1800, notes=(1, 1.2)); grains("stones shatter coal", 31, 44, 10, -9, (.6, 1.), .8, d=.4, low=3500)
@move("open", 1.2, (15,), "Golden lion roars")
def granite_lions_greeting():
    m.put(c("gate", .1, .8, .7, low=2500), 0, -7, .4); m.put(c("hinge", 0, .5, .5, low=2000), 2, -11); [crystal(294 * q, 4 + 1.4 * i, -10, 1.6) for i, q in enumerate((1, 1.5))]; hum(98, 1, 40, -8, "bowl_low", .4, (1, 1.5))
    m.put(rate(c("tiger", .9, .8, low=900), .42), 3, -8, .3)      # a growl, half asleep
    breath(8, 14.2, 0, 700, 130, "wind_howl", 1.6, 1.8)
    boom(15, 1, (70, 34), 1.3, (("tiger", 2, W(r=.55, low=2600)), ("gong", -5, W(r=.75, d=3, low=1400)), ("thunder_far", -5, W(d=1.5, r=.9))), .15, thud=-4); roar(14.8, 4, .52)
    for i, t in enumerate((20, 24.6, 29.2, 33.8)): air(t, -2 - 1.4 * i, 130, 480 - 40 * i, 9, .4, "wind", .4, 1.8); bed("grass", t - 1, t + 7, -8 - i, .35, .9, low=3500)
    rumble(14, 36, -2, .2); choir(16, 46, -7, .5, .3, low=1500, notes=(1, 1.5)); m.put(rate(c("tiger", 1., .7, low=1100), .45), 36, -8, .6); crystal(294, 42, -12)
@move("open", .8, (8, 18), "Old road lays itself")
def granite_the_old_road():
    slab(2.2, -2, .6); grind(0, 3, -9, .8); rumble(2, 24, -6, .5); breath(2, 7.6, -7, 140, 800); slab(5, -5, .72)
    boom(8, 1.5, (88, 36), .7, (("thump_a", 1, W(r=.6)), ("brick", 1, W(r=.6)), ("gate", -5, W(r=.7, d=.8, low=3000))), .25)
    for i in range(6): t = 9.6 + 1.35 * i; slab(t, -3.5 - .2 * i, .62 + .05 * (i * 2 % 5)); m.strike(c(("gallop"), .1 + .3 * i, .25, .9, low=2500), t + .6, -8, .3)
    air(12.5, -2, 250, 1000, 14, .45); boom(18, -.8, (96, 40), .6, (("brick", 1, W(r=.5)), ("tree_hit", -1, W(r=.8, low=3000)), ("stones", -1, W(d=.8, r=.85))), .35)
    for i in range(6): slab(21 + 1.5 * i, -8 - .6 * i, .8 - .03 * i)
    grains("stones coal leaves", 20, 32, 7, -12, (.7, 1.1), .8, low=3500)
@move("vault", 1.4, (6.5, 10.4, 14.4, 30), "Mountain lion sits up")
def granite_lion_of_the_mountain():
    # three blows cut the square sigil into the ground
    m.put(c("cloth", r=.6, low=2500), 0, -8); hum(73.5, 2, 78, -7, "bowl_low", .4, (1, 1.5, 2)); breath(0, 6, -10, 120, 500)
    for i, t in enumerate((6.5, 10.4, 14.4)): boom(t, -5 + 1. * i, (92 - 4 * i, 40), .6, (("iron_bar", 1, W(r=.55 - .03 * i, low=4500)), ("brick", 1, W(r=.65 - .04 * i)), ("ice_crack", -3, W(r=.5, low=3000))), .8, thud=0); crystal(147 * (1, 1.2, 1.5)[i], t + .4, -9, 2.4); grains("stones brick", t + .6, t + 2.8, 3, -11, (.8, 1.2), d=.25, low=3500)
    # the ground swells and tears, it shakes the earth out of its mane
    rumble(12, 34, 0, .75, .7); grind(14, 29, -3, .45, .7, 1800); m.put(c("splinter", 0, 1., .5, low=2200), 17, -7, .4); grains("stones coal", 17, 28, 14, -7, (.55, .9), 1.2, d=.4, low=2800, swell=3); m.put(rate(c("tiger", .9, .9, low=800), .36), 18, -5, .4); breath(20, 29, -3, 90, 560, power=1.9)
    # both paws come down round everyone
    boom(30, 6, (68, 24), 1.8, (("thump_a", 2, W(r=.42)), ("tree_hit", 1, W(r=.45, low=2500)), ("brick", 1, W(r=.4)), ("gong", -3, W(r=.6, d=4, low=1500)), ("tiger", 0, W(r=.5, low=2200))), .08, wet=.45); roar(30.6, 0, .45, .6)
    for i in range(5): slab(33 + 1.4 * i, -8 - .6 * i, .6 + .04 * i)
    # it breathes warm light over them, three times
    choir(30, 74, -3, .447, .35, low=2000, notes=(1, 1.5, 2)); [air(t, -5 - i, 110, 330, 15, .5, "wind_howl", .4, 1.8) for i, t in enumerate((42, 53, 64))]; [m.put(rate(c("tiger", 1., .75, low=700), .34), t - 4, -9 - i, .5) for i, t in enumerate((44, 55))]
    for i, h in enumerate((294, 353, 441, 588, 441, 353)): crystal(h, 37 + 4.4 * i, -8 - .5 * i, 3)
    # and is a hill again
    grind(66, 82, -7, .4, .4, 1300); rumble(65, 84, -6, .4); grains("stones coal", 67, 80, 7, -11, (.6, .9), .8, d=.4, low=2500)

# ---- Tempest Dancer: silk, iron fans, gusts, small ankle bells
def anklet(t, db, n=3): [m.put(tone("jingle", (1480, 1760, 1976, 2217)[(i + int(t * 3)) % 4], d=.45, low=6500), t + .45 * i, db - 1.5 * i - 2 * rng.random(), .5) for i in range(n)]
def fan_rib(t, db, r=1.): m.strike(c("metal_b", 0, .25, .95 * r, low=5500), t, db, .3); m.put(c("cloth", 0, .15, 1.3 * r, low=6000), t, db - 2, .3)
def fan(t, db, r=1.):
    """an iron fan thrown open or shut: a quick run of ribs, then the leaf cracks"""
    for i in range(5): m.strike(c("pruner_b" if i % 2 else "metal_b", 0, .15, (.95 + .05 * i) * r, low=5500), t - 1.6 + .32 * i, db - 8 + i, .3)
    m.strike(c("wing_a", r=1.1 * r), t, db, .3); m.strike(c("sword_clash", 0, .4, .9 * r, low=5500), t, db - 5, .4)
def silk(t, db, r=1., s=.3, d=.8): m.put(c("satin", s, d, r, low=6000), t, db, .4)
@move("open", .9, (10,), "Fan of wind unfolds")
def fandance_opening_bow():
    silk(0, -7, .8, .1, .6); anklet(1, -8); [fan_rib(3.4 + .85 * i, -6 + .3 * i, .85 + .05 * i) for i in range(7)]; [air(4 + .85 * i, -11 + .4 * i, 500, 1300 + 100 * i, 3, .5) for i in range(7)]; breath(3, 9.6, -8, 250, 1300)
    boom(10, 1, (98, 42), .6, (("wing_a", 2, W(r=.6)), ("swing_b", 1, W(r=.65)), ("sword_clash", -5, W(r=.75, low=5000)), ("cloth", 1, W(r=.55))), .2)
    air(13.5, 1, 300, 1500, 17, .3, "wind", .4, 1.6); [silk(12 + 1.5 * i, -5 - .6 * i, .9 + .06 * i, .3 * i, .5) for i in range(6)]; hum(330, 9, 28, -11, "glass_rub", .4, (1, 1.5), low=3500)
    beat("satin", 16, 32, -6, 8, .9, 5000, .3, .4, 5); anklet(20, -10); anklet(27, -12, 2)
@move("open", .9, (10, 24), "Flying fan returns")
def fandance_borrowed_fan():
    m.strike(c("metal_b", 0, .6, .7, low=5000), 1, -7, .5); beat("sword_slide", 1.5, 10, -7, 4, .8, 5000, .9, .3, 11); beat("swing_slow", 2, 10, -7, 4, 1.3, 4500, .9, .3, 11); anklet(3, -9)
    boom(10, .8, (112, 46), .5, (("swing_a", 2, W(r=.75)), ("sword_ring", -1, W(r=.85, low=5500)), ("wing_a", 0, W(r=.8))), .3)
    beat("swing_slow", 10, 29, 0, 11, 1.15, 4500, .3, .4, 9); beat("sword_slide", 10, 29, -7, 11, .7, 4500, .3, .4, 9); air(13, -3, 500, 1700, 11, .35); air(23.6, -3, 1700, 500, 12, .5)      # it whirls out, round the bend, and back
    boom(24, -.3, (112, 46), .5, (("swing_b", 2, W(r=.7)), ("sword_ring", -1, W(r=.75, low=5500)), ("wing_a", 0, W(r=.75))), .4)
    m.strike(c("metal_a", 0, .5, .7, low=4500), 28.5, -5, .4); fan(30, -5, 1.05); anklet(31, -8, 4); silk(33, -8, .9, 1.2, .6); hum(392, 9, 34, -14, "glass_rub", .4)
@move("hall", 1., (14,), "Peacock feathers gaze")
def fandance_peacocks_eyes():
    for i in range(9): air(1.8 + .62 * i, -9 + .3 * i, 300, 900 + 90 * i, 4, .5, wet=.4); m.put(tone("bowl_high", 330 * SCALE["open"][i % 5] * (1 if i < 5 else 1.5), d=1.2, low=4500), 1.4 + .62 * i, -10, .7); i % 2 or silk(1.4 + .62 * i, -9, 1.1, .3 * i, .35)
    beat("satin", 5, 30, -5, 12, 1.05, 5500, .3, .4, 7); anklet(7.6, -8)      # the tail trembles
    [m.put(tone("glass_a", (660, 742, 880, 990)[i], d=.8, low=6000), 9.4 + .3 * i, -8, .7) for i in range(4)]; air(12.6, -3, 500, 1900, 7, .75)
    boom(14, 1, (102, 46), .6, (("wing_a", 2, W(r=.75)), ("glass_a", -1, W(r=.6, low=5500)), ("swing_b", 1, W(r=.8))), .3)
    for i in range(1, 4): boom(14 + 1.2 * i, -4.5 - i, (112, 52), .35, (("swing_a", 1, W(r=.85 + .1 * i)), ("wing_a", 0, W(r=.9 + .08 * i))), 1, thud=None); m.put(tone("bowl_high", 660 * (1, 1.125, 1.5, 1.333)[i], d=1.6, low=5000), 14 + 1.2 * i, -7, .8)
    air(19, -4, 1500, 350, 16, .25); choir(12, 40, -9, .75, .4, low=2400, notes=(1, 1.5)); shimmer(990, 16, 38, 10, -14, "open", .8, 0); silk(29, -7, .8, .2, 1.2); air(33, -8, 700, 220, 14, .4); anklet(38, -11)
@move("open", .9, (13,), "Silk bands knot")
def fandance_sash_draw():
    [silk(.5 + 2.2 * i, -6 + .5 * i, .75 + .1 * i, .6 * i, .7) for i in range(4)]; air(5, -8, 250, 700, 9, .6); anklet(2, -9); anklet(6.5, -9)
    m.strike(c("wing_a", r=1., low=5500), 9, -4, .3); air(10, -3, 500, 2000, 5, .6); m.strike(c("swing_a", r=.9), 10.6, -4)
    boom(13, 1, (112, 46), .5, (("cloth", 3, W(r=.6)), ("wing_a", 2, W(r=.85)), ("rope_slide", -2, W(r=1.3, d=.5, low=4500)), ("bow_a", 0, W(r=.6))), .25); pluck(165, 13.2, -4, .9, .85, 1.5)
    for i in range(4): t = 15 + 2.9 * i; m.put(c("rope_slide", 0, .7, .95 + .05 * i, low=3500), t - .6, -4 - .4 * i, .3); silk(t, -4 - .4 * i, .8 + .05 * i, .5 * i, .5); air(t + .6, -7, 350, 900, 5, .5); anklet(t + 1.4, -11, 2)      # hand over hand
    m.put(c("satin", .2, .7, 1.2, low=6000), 27.5, -5, .4); m.strike(c("cloth", r=.9), 28, -5, .3); air(31, -6, 900, 260, 14, .3); silk(33, -8, .7, 1.2, 1.); hum(330, 11, 32, -13, "glass_rub", .5, (1, 1.5), low=3000); anklet(39, -10)
@move("small", .9, (11, 38), "Screen of wind unfolds")
def fandance_behind_the_fan():
    fan(3, -5, 1.); fan(4.4, -6, 1.12); anklet(1, -9, 2); breath(3, 10.6, -8, 250, 1200)
    for i in range(4): t = 6 + 1.15 * i; m.strike(c("creak_b", 0, .3, 1. + .06 * i, low=4000), t, -7, .3); m.strike(c("cloth", r=.75 + .05 * i), t, -5 + .3 * i, .3); m.strike(c("arrow_wood", 0, .3, .8 + .04 * i, low=3500), t + .3, -8, .3)
    boom(11, 0, (95, 42), .7, (("wing_a", 2, W(r=.65)), ("arrow_wood", 0, W(r=.6, low=3500)), ("cloth", 2, W(r=.5))), .35)
    bed("wind", 11, 38, -3, .4, 1., low=2200, wet=.4); beat("satin", 11, 37, -8, 3, .7, 4000, .4, .4, 2.4); [air(t, -7, 350, 850, 11, .5, wet=.4) for t in (17, 24, 31)]
    [m.put(tone("bowl_high", 660 * (1, 1.125, 1.5, 1.333, 1)[i], d=1.8, low=4500), 15 + 4.4 * i, -10, .8) for i in range(5)]; anklet(21, -12, 2)
    for i in range(4): m.strike(c("cloth", r=.8 + .08 * i), 35.6 + .5 * i, -8 + i, .3)
    boom(38, -.8, (112, 48), .45, (("sword_clash", -1, W(r=.8, low=5500)), ("wing_a", 2, W(r=1.)), ("arrow_wood", 1, W(r=.8, low=4500))), .35); air(40.5, -5, 1300, 350, 9, .25); anklet(42, -10)
@move("open", .8, (7,), "Silk follows a turn")
def fandance_turn_on_one_foot():
    m.put(c("slide", .05, .3, 1.3, low=4000), .6, -8, .3); nib(.6, 3.6, -10, .5, 1.5); anklet(3.4, -6, 4); breath(2, 6.6, -7, 300, 1400); silk(3.5, -7, 1., .1, .5)
    boom(7, 0, (108, 46), .5, (("wing_a", 2, W(r=.75)), ("swing_b", 2, W(r=.7)), ("cloth", 2, W(r=.6))), .3)
    m.put(c("satin", .1, 1.6, .85, low=6000), 7.4, -1, .4); air(12, 0, 350, 1600, 18, .4, "wind", .4, 1.5); hum(494, 6, 24, -11, "glass_rub", .45, (1, 1.5), low=4000)
    [anklet(10 + 2.8 * i, -8 - i, 3) for i in range(3)]; silk(19, -5, .7, 1.4, 1.); m.strike(c("cloth", r=.8), 21, -8, .3); anklet(24, -11, 2)
@move("hall", 1.4, (26,), "Nine fans waltz")
def fandance_nine_fan_waltz():
    # the fan sigil draws itself, rib by rib; seven fans of wind open one after another
    choir(0, 28, -8, .75, .8, low=2400, notes=(1, 1.25, 1.5)); [fan_rib(1 + 1.1 * i, -9, .8 + .04 * i) for i in range(9)]; anklet(1.5, -9)
    for i in range(7): t = 2.9 + 1.45 * i; m.strike(c("wing_a", r=.75 + .05 * i), t, -6, .4); air(t + .8, -8, 400, 1200 + 80 * i, 4, .4)
    # a waltz: low, high, high, faster and faster until the clap (a figure of this file's own)
    for i, t in enumerate((8, 10.4, 12.6, 14.7, 16.6, 18.4, 20, 21.4, 22.7)): lo = i % 3 == 0; m.strike(tone("bowl_low" if lo else "bowl_high", (165, 494, 660, 185, 554, 740, 220, 660, 880)[i], d=1.8, low=4000), t, -4 if lo else -6, .6); anklet(t, -9 + .2 * i, 2); air(t + .6, -5 + .3 * i, 350, 1100 + 60 * i, 4.5, .45)
    beat("swing_slow", 8, 26, -3, 2.2, 1.1, 4000, .9, .4, 7); beat("satin", 8, 26, -7, 3, 1., 5500, .9, .4, 9); breath(14, 25.5, -2, 220, 1500, power=2.); back("cymbal_rev", 25.6, -9, r=1.1)
    # they close with one clap, and the gust goes out to all sides
    fan(26, -3, .8); boom(26, 5, (88, 30), 1.4, (("wing_a", 3, W(r=.45)), ("sword_clash", -1, W(r=.6, low=5000)), ("thunder_b", -3, W(d=1.2, r=.8, low=3500)), ("door_slam", -2, W(r=.9, d=.8, low=3000))), .08, wet=.45)
    air(30.5, 2, 1300, 180, 26, .2, "wind", .45, 1.8); air(38, -4, 600, 200, 30, .3, "wind_howl", .5); beat("satin", 27, 58, -6, 7, .8, 5000, .15, .4, 2.5)
    for i, h in enumerate((880, 660, 554, 494, 440, 330)): m.put(tone("bowl_high", h, d=2.4, low=4500), 32 + 3.4 * i, -6 - .7 * i, .8); i % 2 or anklet(33 + 3.4 * i, -10 - .5 * i)
    choir(26, 72, -6, .75, .3, low=2200, notes=(1, 1.25, 1.5)); fan(52, -9, 1.); silk(56, -8, .7, .2, 1.4); [air(58 + 4 * i, -10 - i, 500, 250, 9, .4) for i in range(3)]; anklet(66, -10, 4); anklet(73, -13, 2)

# ---- Runebound Scholar: quill on parchment, heavy pages, ink, the clap of a book, a low hum of runes
def leaf_(t, db, r=.8, k=0): m.put(c(("page_a", "page_b", "page_c")[k % 3], r=r, low=6000), t, db, .3)
def clap(t, db, r=1.): m.strike(c("door_slam", 0, .7, 1.15 * r, low=2800), t, db, .35); m.strike(c("page_c", 0, .4, .9 * r, low=5000), t, db - 3, .3); m.strike(c("thump_b", r=.9 * r, low=1600), t, db, .3)
def runes(t0, t1, db, hz=110, peak=.5): hum(hz, t0, t1, db, "bowl_sing", peak, (1, 1.5, 2), low=1300); choir(t0, t1, db - 2, hz / 220, peak, low=900, notes=(1, 1.5))
def ink(t, db, r=.7): m.put(c("blop", 0, .7, r, low=3000), t, db, .4)
@move("hall", 1., (11,), "Golden line is drawn")
def runebound_underline():
    m.put(c("cloth", r=1.2, low=5000), 0, -7, .3)
    leaf_(0, -8, 1.); ink(3, -5, .9); m.put(c("drop", r=.8), 4.2, -7, .5); ping(587, 4.4, -9, 1.4); m.put(c("cloth", r=1.1, low=5000), 6, -10); breath(5, 10.4, -9, 250, 1200); runes(2, 30, -6)
    nib(8.8, 11, -5, .8, 1.6)
    boom(11, 2.5, (92, 42), .7, (("sword_draw", -1, W(r=.7, d=.9, low=4500)), ("page_a", 1, W(r=.55, low=5000)), ("bowl_low", -7, W(r=.94, d=3))), .3, wet=.4)
    nib(11, 16, 0, .35, 1.9); air(14, -4, 1200, 300, 12, .3); bed("stream", 11, 18, -11, .3, .8, low=1800)
    for i in range(9): m.put(tone("glass_b", 440 * SCALE["open"][i % 5] * (1 if i < 5 else 1.5), d=1., low=5500), 15 + 1.05 * i, -7 - .3 * i, .8); i % 2 or nib(15 + 1.05 * i, 16.2 + 1.05 * i, -12, .4, .9)      # the script stands up as light
    choir(14, 34, -7, .667, .3, low=2600, notes=(1, 1.5)); air(26, -9, 700, 1500, 12, .4)
@move("cave", 1.1, (16,), "Great ink drop bursts")
def runebound_ink_blot():
    m.strike(c("glass_b", 0, .5, .6, low=3500), 1, -8, .4); ink(3.4, -6, .8); m.put(c("bubbles", 0, .9, .5, low=1800), 3, -8, .4); nib(4, 7.5, -13, .5, 1.6); runes(0, 48, -7, 98, .4); beat("deep", 5, 16, -5, 2, .8, 1100, .9, .3, 5); breath(9, 15.5, -7, 700, 130)
    boom(16, 2.5, (76, 30), 1.1, (("splash_big", 1, W(s=.1, d=1.8, r=.6, low=3500)), ("blop", 3, W(r=.4)), ("splash", 0, W(r=.6, low=3500)), ("thump_a", 0, W(r=.6, low=1500))), .15)
    for i in range(8): ink(18.4 + 1.6 * i, -4 - .5 * i, .5 + .06 * (i * 3 % 7))
    bed("bubbles", 18, 38, -8, .3, .5, low=1500); bed("stream", 17, 32, -9, .3, .55, low=1500); choir(14, 46, -6, .447, .4, low=1000, notes=(1, 1.2))
    for i in range(6): m.put(c(("page_c", "leaves")[i % 2], 0, .4, .9 + .06 * i, low=4500), 36 + 2.3 * i, -9 - .5 * i, .4)      # it dries and curls up
    air(46, -10, 600, 250, 14, .4)
@move("open", .8, (7,), "Bookmark pulls through")
def runebound_bookmark():
    leaf_(.5, -3, .95, 0); m.put(c("page_b", r=.55, low=4500), 1.8, -3, .4); m.put(c("pages", .2, .6, .7, low=4000), 2.4, -7, .3); breath(1, 6.6, -7, 220, 1200); runes(0, 28, -9)
    boom(7, 1, (95, 40), .6, (("page_a", 3, W(r=.45, low=5000)), ("wing_a", 1, W(r=.6)), ("swing_b", 0, W(r=.7))), .25)
    m.put(c("satin", .1, 1.3, .95, low=6000), 7.5, -4, .4); m.put(c("rope_slide", 0, .7, 1.1, low=4000), 8, -7, .3); air(11, -3, 400, 1600, 14, .35)
    m.strike(c("jingle", 0, .8, .6, low=5000), 9, -11, .5); clap(13.5, -5, 1.05); leaf_(17, -5, .6, 1); m.put(c("pages", 1.2, .9, .8, low=4500), 19, -7, .4); leaf_(23, -9, .8, 2); ping(587, 18, -11, 1.5)
@move("hall", .9, (13,), "Golden brackets snap")
def runebound_in_brackets():
    m.put(c("cloth", r=1.2, low=5000), 0, -7, .3)
    nib(1.4, 4.3, -2, .45, 1.1); nib(4.9, 7.8, -2, .45, 1.); ping(440, 4.2, -9); ping(660, 7.7, -9); runes(1, 34, -6); breath(6, 12.6, -7, 220, 1200)
    m.strike(c("gate", 0, .8, .7, low=3000), 9.6, -8, .4); air(12, -4, 300, 1200, 5, .8)
    boom(13, 1.5, (98, 40), .8, (("gate", 1, W(r=.65, d=1.2, low=4500)), ("sword_clash", 0, W(r=.55, low=5000)), ("metal_b", 0, W(r=.5, low=4500)), ("page_c", -2, W(r=.7))), .15)
    for i in range(1, 4): boom(13 + 1.5 * i, -5 - i, (112, 52), .35, (("metal_a", 1, W(r=.6 + .06 * i, low=4500)), ("gate", -2, W(r=.85 + .06 * i, d=.6, low=4000))), 1, thud=None)
    hum(220, 13, 32, -10, "bowl_low", .2, (1, 1.5))
    for i in range(12): t = 16 + 1.4 * i; m.put(tone("glass_b", 587 * SCALE["open"][i * 2 % 5], d=.7, low=6000), t, -9 - .3 * i, .7); i % 2 or m.put(c("page_c", .05, .2, 1.4, low=6000), t, -12, .3)      # small letters
@move("hall", 1., (4.6, 13, 43.5), "Great book closes round")
def runebound_dust_jacket():
    leaf_(.6, -5, 1.); clap(4.6, 0, 1.1); air(6.5, -10, 700, 300, 7, .3); m.put(c("creak_a", 0, 1., .65, low=3500), 5, -5, .4); m.put(c("wicker", 0, .8, .6, low=3000), 6.5, -8, .3); breath(5, 12.6, -8, 130, 800)
    boom(13, 1.5, (78, 34), 1., (("door_slam", 1, W(r=.65, d=1.2, low=3000)), ("door", -2, W(r=.6, d=1., low=2800)), ("page_a", 1, W(r=.45, low=4000)), ("thump_b", 0, W(r=.6))), .15, wet=.45)
    m.strike(c("breaker", r=.8, low=5000), 15.4, -4, .4); m.strike(c("metal_b", 0, .5, .8, low=5000), 15.5, -8, .5)      # the clasp
    runes(10, 44, -2, 110, .4); [nib(19 + 4.6 * i, 21.8 + 4.6 * i, -12, .4, 1.2) for i in range(4)]; [ping(440 * q, 20 + 5 * i, -12, 1.6) for i, q in enumerate((1, 1.5, 1.333, 1.125))]
    m.strike(c("breaker_b", r=.9, low=4500), 39.4, -7, .4); m.put(c("creak_c", 0, .6, .6, low=3000), 39.6, -7, .4); boom(43.5, -4, (88, 42), .6, (("door_slam", 0, W(r=.8, d=.9, low=2500)), ("page_b", 1, W(r=.55, low=4500))), .5); leaf_(46, -9, .8, 2); air(46, -9, 500, 180, 12, .3)
@move("hall", 1., (7, 18, 46), "Paper castle pops up")
def runebound_pop_up_chapter():
    air(5, -7, 800, 200, 8, .8); boom(7, -2.5, (85, 38), .7, (("door_slam", 1, W(r=.75, d=1., low=2800)), ("thump_a", 0, W(r=.7)), ("page_c", -2, W(r=.6))), .7); air(9, -9, 500, 200, 9, .3)
    m.put(c("creak_b", 0, .6, .6, low=3000), 12.6, -5, .4); m.put(c("page_b", r=.5, low=4500), 13, -3, .4); breath(10, 17.5, -7, 200, 1200); runes(4, 48, -7)
    boom(18, 2, (96, 38), .8, (("page_a", 3, W(r=.5, low=5500)), ("wing_a", 2, W(r=.6)), ("cloth", 1, W(r=.6)), ("spring_b", -9, W(r=1., d=.8, low=2500))), .15)
    for i in range(7): t = 19.4 + 1.05 * i; m.strike(c(("page_c", "page_a", "page_b")[i % 3], 0, .3, .85 + .08 * i, low=5500), t, -4 - .3 * i, .3); m.strike(c("arrow_wood", 0, .2, 1. + .06 * i, low=3500), t, -9, .3); m.put(tone("mbox_g", 587 * SCALE["light"][i] / 1.5, d=1.2, low=5000), t, -9, .7)      # tower on tower
    for i in range(3): m.put(c("pages", .4 + .7 * i, .4, .9, low=5000), 27 + 1.4 * i, -7, .3)
    m.put(rate(c("tiger", .1, .7, low=3000), .95), 31, -10, .6); beat("satin", 30, 40, -10, 6, .9, 5000, .4, .4)      # the paper dragon
    m.put(c("creak_b", 0, .5, .7, low=3000), 41, -9); air(45, -5, 300, 1000, 7, .85); boom(46, -.5, (90, 38), .7, (("door_slam", 1, W(r=.85, d=.9, low=3200)), ("page_c", 0, W(r=.6)), ("thump_b", 1, W(r=.7))), .3); air(49, -8, 600, 200, 12, .3); ping(440, 50, -13, 1.6)
@move("vault", 1.5, (32,), "Written rune comes true")
def runebound_unwritten_page():
    m.put(c("cloth", r=.8, low=4000), 0, -6, .3)
    # an empty page unrolls
    m.put(c("page_b", r=.4, low=3500), 0, -3, .4); m.put(c("pages", .2, 1.6, .5, low=3500), 1.5, -5, .4); m.put(c("rope_slide", 0, 1., .6, low=2500), 1, -10, .3); m.strike(c("thump_b", r=.7, low=1200), 8.4, -7, .4); runes(0, 25, -7, 98, .9)
    # five strokes of the great quill, each with its own tone
    for i, (a, b) in enumerate(((9.5, 12.6), (13.4, 16.3), (16.9, 19.4), (19.4, 22.), (22.6, 24.3))): nib(a, b, 5 + .3 * i, .45, 2.1); nib(a, b, 0, .45, 1.1); m.put(tone("bowl_low", 147 * (1, 1.2, 1.5, 1.8, 2)[i], d=2.4, low=3000), a, -8, .7); ping(294 * (1, 1.2, 1.5, 1.8, 2)[i], b, -10, 1.6)
    # a breath of silence, then it falls
    m.put(c("cloth", r=.6, low=2500), 25.6, -13, .6); air(31, -4, 1000, 150, 7, .9, "wind_howl", .3)
    boom(32, 8, (72, 24), 1.8, (("gong", -6, W(r=.75, d=4, low=2400)), ("thump_a", 3, W(r=.5, low=2500)), ("wing_a", 3, W(r=.45, low=3500)), ("bowl_low", -9, W(r=.47, d=4, low=3000)), ("page_a", 1, W(r=.35, low=4000)), ("tree_hit", -1, W(r=.45, low=2500)), ("thunder_a", -5, W(d=2., r=.75, low=2500))), .06, wet=.5)
    # the ground writes itself over in gold
    runes(31, 76, -9, 98, .25); choir(32, 78, -6, .667, .3, low=2600, notes=(1, 1.2, 1.5, 2)); air(38, -5, 200, 1300, 26, .35, "wind", .5, 1.8)
    for i in range(9): nib(34 + 1.7 * i, 36 + 1.7 * i, -8 - .3 * i, .4, 1.2); m.put(tone("glass_a", 294 * SCALE["minor"][i % 7] * (1 if i < 7 else 2), d=1.3, low=5500), 34 + 1.7 * i, -10 - .3 * i, .8)
    # the page burns away from its edge
    bed("fire_bush", 46, 74, -9, .35, .75, low=4000); bed("crackle", 47, 76, -8, .4, .9, low=5000); [m.put(c("page_c", 0, .4, .8 - .05 * i, low=3500), 49 + 3 * i, -11 - .5 * i, .4) for i in range(6)]; m.put(tone("bowl_low", 147, d=3.5, low=2500), 60, -8, .8); shimmer(587, 50, 82, 9, -15, "minor", .9, 0)

# ---- The bow of the ravenshot
@move("small", .3, (), "Raven bow draws")
def bow_raven_draw(): m.put(c("creak_c", 0, .9, .8), 0, 0, .15); m.put(c("creak_a", .1, .7, .8, low=4500), 3, -4, .15); m.put(c("rope_slide", 0, .8, .95, low=2600), 1, -4, .2); m.put(c("satin", .2, .4, 1.), 0, -7, .2); breath(2, 16, -8, 180, 800, "wind_howl"); hum(116.5, 2, 18, -9, "bowl_low", .9, (1, 1.2)); pluck(196, 14, -14, .4)
@move("open", .8, (1,), "Raven arrow flies")
def bow_raven_loose(): boom(1, 1, (124, 48), .45, (("bow_b", 3, W(r=.75)), ("bow_a", 2, W(r=.72)), ("wing_a", -3, W(r=1.))), 1, thud=-6); pluck(98, 1, -3, .8, 1.25, 1.2, .3, True); m.put(c("arrow_b", r=.65), 1.3, -1, .4); air(3.6, -3, 600, 1500, 8, .3, "wind_howl", .4); beatwing(5, -8, 1.3); beatwing(7, -11, 1.35); bed("deep", 1, 14, -9, .3, .7, low=900)
