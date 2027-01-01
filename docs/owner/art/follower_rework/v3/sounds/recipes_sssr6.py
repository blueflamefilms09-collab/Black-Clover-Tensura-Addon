# The 60 attacks of the six newer SSSR kits (order and ticks of kits_sssr6.md), then the harpoon throw. Read by make_sounds_sssr6.py. All times in ticks; db is relative.
# Every follower has a family of its own: deep water, chain and reel, whale song, ship wood, bubbles / thunder, kettledrums, rain, wind, a creaking weathercock, hooves / soft fire, temple bells, paper, calm wings, a warm hum / ringing glass, thick lava, stone steps, kiln / silence, one sword, grass, bamboo, a wooden clapper, ink, a low drum / anvil, bellows, steam, wire, stars, chains.
# Where the table gives a first and a last landing ("20 to 38"), the blows in between are spread evenly: seven tail feathers, seven fountains, seven gates.
W = lambda **k: k
TICKS = dict(harpooner_fathomtooth=46, harpooner_anglers_lamp=62, harpooner_drift_net=54, harpooner_diving_bell=56, harpooner_manta_ride=34, harpooner_reef_in_bloom=52, harpooner_hook_and_line=48, harpooner_krakens_anchor=92, harpooner_whalefall=88, harpooner_the_wreck_sails_again=80,
    stormcaller_first_strike=42, stormcaller_a_cloud_each=50, stormcaller_kettledrum_march=50, stormcaller_gilded_cage=54, stormcaller_cloud_carriage=36, stormcaller_the_weathercock_turns=60, stormcaller_kite_and_key=46, stormcaller_coronation_storm=96, stormcaller_thrown_by_hand=74, stormcaller_throne_of_weather=80,
    vestal_house_call=56, vestal_burnt_offerings=46, vestal_temple_censer=62, vestal_burning_sleeves=42, vestal_lifted_by_the_shoulders=36, vestal_eggshell=56, vestal_sky_lanterns=56, vestal_ashes_sing_again=100, vestal_nest_of_a_thousand_years=84, vestal_seven_tail_feathers=78,
    juggernaut_kilnfist=42, juggernaut_aim_at_me=54, juggernaut_broken_shackles=52, juggernaut_blown_glass=58, juggernaut_red_river_road=38, juggernaut_thin_crust=50, juggernaut_lava_bomb=56, juggernaut_glass_mountain_fist=94, juggernaut_curtain_of_fire_fountains=78, juggernaut_seven_black_pillars=82,
    ronin_half_a_moon=40, ronin_tall_grass=60, ronin_the_shadow_leaves_first=32, ronin_the_mask_mends=52, ronin_five_cuts_one_sound=42, ronin_bamboo_waits=46, ronin_lilies_at_the_roadside=50, ronin_one_breath_one_cut=90, ronin_the_shadow_draws_too=84, ronin_thousand_gates=64,
    artificer_struck_while_hot=40, artificer_lucky_iron=44, artificer_the_quenching_trough=58, artificer_drawn_wire=44, artificer_pocket_observatory=58, artificer_bellows_jump=36, artificer_big_tongs=50, artificer_a_star_on_the_anvil=98, artificer_the_bull_steps_down=82, artificer_pour_the_night=80,
    harpoon_draw=16, harpoon_loose=12)
BIG = ("harpooner_krakens_anchor", "stormcaller_coronation_storm", "vestal_ashes_sing_again", "juggernaut_glass_mountain_fist", "ronin_one_breath_one_cut", "artificer_a_star_on_the_anvil")

# ---- as in the earlier groups
def beat(what, t0, t1, db, hz, r=1., low=None, peak=.4, wet=.4, hz2=None, s=0):
    """a steady recording that flutters or whirls; hz = beats a second, hz2 = at the end"""
    x = loop(what, (t1 - t0) / 20, r, s); x = lp(x, low) if low else x; n = len(x); f = np.linspace(hz, hz2 or hz, n); m.put(x * (.12 + .88 * np.abs(np.sin(np.pi * np.cumsum(f) / SR)) ** 3) * curve(n, (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def rise_(what, hz0, hz1, t0, t1, db, notes=(1,), low=2600, wet=.3):
    """a held tone that is wound up (or down) from hz0 to hz1 and stops there"""
    x = src(what); n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n)
    for k, q in enumerate(notes): y = np.interp((np.cumsum(hz0 * (hz1 / hz0) ** (u ** 1.4)) * q / pitch(what)) % (len(x) - 9000) + 4000, np.arange(len(x)), x); m.put(ends(lp(y, low) * (.1 + .9 * u ** 1.5), .05, .03), t0, db - 2 * k, wet)
def bowl(hz, t, db, d=2.4, wet=.7, what="bowl_low", low=3500): m.put(tone(what, hz, d=d, low=low), t, db, wet)
def voices(t0, t1, db, peak=.5, hz=147., low=2200, notes=(1, 1.5, 2)): choir(t0, t1, db, hz / 219, peak, low=low, notes=notes)
def notes_(what, hz, qs, t, dt, db, fall=.4, d=1.4, low=5000, wet=.8): [m.put(tone(what, hz * q, d=d, low=low, a=.01), t + dt * i, db - fall * i, wet) for i, q in enumerate(qs)]
def wander(n, hz): k = max(4, int(n / SR * hz) + 3); return np.interp(np.arange(n) / SR * hz, np.arange(k), rng.standard_normal(k))      # a value that strays, hz new places a second
def pluck(hz, t, db, d=1., bend=1., soft=1.3, wet=.5, hit=False):
    """a taut string that is plucked, made by calculation; bend > 1: it starts sharp and falls to its note"""
    n = int(d * SR); s = np.arange(n) / SR; ph = 2 * np.pi * np.cumsum(hz * (1 + (bend - 1) * np.exp(-s * 9))) / SR; x = sum(np.sin(k * np.sqrt(1 + .0005 * k * k) * ph) * k ** -soft * np.sin(k * .7) * np.exp(-s * (2.5 + 1.1 * k) / d) for k in range(1, 18) if k * hz < 7500); m.put(ends(x, .002, .05), t, db, wet, hit=hit)

# ---- new here, made by calculation
KINDS = dict(anvil=((1, 1, .5), (1.58, .7, .42), (2.24, .8, .5), (2.92, .5, .3), (3.61, .45, .24), (4.75, .3, .16), (6.1, .15, .09)),      # (overtone, strength, seconds until it has faded to a third)
    kettledrum=((1, 1, .8), (1.503, .75, .65), (1.985, .5, .5), (2.44, .35, .32), (2.9, .25, .22), (3.6, .15, .1)),
    temple=((.5, .5, 2.6), (1, 1, 1.7), (1.006, .6, 1.6), (1.19, .6, 1.2), (1.5, .3, .9), (2, .55, .8), (2.01, .3, .8), (2.67, .3, .5), (3.4, .15, .3)),
    clapper=((1, 1, .035), (1.07, .7, .03), (2.41, .6, .02), (3.9, .3, .012)), taiko=((1, 1, .38), (1.59, .55, .22), (2.3, .35, .13), (3.1, .15, .07)), bamboo=((1, 1, .06), (2.02, .35, .035), (2.9, .5, .03), (5.1, .15, .012)))
def ring(kind, hz, t, db, d=None, wet=.5, hit=True, low=5500, long=1.):
    """a struck body built from its own overtones: anvil, kettledrum, temple bell, wooden clapper, great drum, bamboo"""
    ms = KINDS[kind]; n = int((d or min(4., 4 * long * max(q[2] for q in ms) + .08)) * SR); s = np.arange(n) / SR; bend = hz * (s + (.05 * .06 * (1 - np.exp(-s / .06)) if kind in ("taiko", "kettledrum") else 0))
    x = sum(a * np.sin(2 * np.pi * q * bend + 1.7 * i) * np.exp(-s / (k * long)) for i, (q, a, k) in enumerate(ms) if q * hz < 9000); m.put(ends(lp(x, low), .0012, .08), t, db, wet, hit=hit)
def vox(hz, steps, end, db, vowel="m", peak=.5, wet=.65, n=3):
    """a warm wordless hum of n voices: steps = (tick, note) of a slow melody, sung legato; m = closed lips, o = open"""
    t0 = steps[0][0]; L = int((end - t0) / 20 * SR); s = np.arange(L) / SR; f = hz * np.array([q for _, q in steps])[np.maximum(0, np.searchsorted([(t - t0) / 20 for t, _ in steps], s, "right") - 1)]; k = np.hanning(int(.16 * SR)); f = np.convolve(np.pad(f, len(k) // 2, mode="edge"), k / k.sum(), "same")[len(k) // 2:][:L]
    form = dict(m=((300, 150, 1), (950, 260, .14), (2300, 500, .03)), o=((430, 170, 1), (820, 220, .5), (2600, 500, .07)))[vowel]; y = np.zeros(L)
    for v in range(n):
        ph = 2 * np.pi * np.cumsum(f * (1 + rng.uniform(-.004, .004) + .005 * np.sin(2 * np.pi * rng.uniform(4.6, 5.4) * s + 6 * rng.random()) * np.minimum(1, s) + .002 * wander(L, 6))) / SR
        for h in range(1, int(3200 / f.max()) + 1): F = h * f; y += np.sin(h * ph + h * h + v) * h ** -.7 * sum(g * np.exp(-.5 * ((F - q) / b) ** 2) for q, b, g in form)
    y += lp(hp(rng.standard_normal(L), 400), 1500) * .012 * np.abs(y).max(); m.put(ends(y, .12, .25) * curve(L, (0, .1), (peak, 1), (1, 0)) ** .9, t0, db, wet)
def whale(t, db, pts, d, wet=1., low=1500):
    """the song of a whale: a very large throat that glides from note to note: pts = (share, hz)"""
    n = int(d * SR); s = np.arange(n) / SR; u = np.linspace(0, 1, n); f = np.exp(np.interp(u, [p[0] for p in pts], np.log([p[1] for p in pts]))); k = np.hanning(int(.12 * SR)); f = np.convolve(np.pad(f, len(k) // 2, mode="edge"), k / k.sum(), "same")[len(k) // 2:][:n]
    ph = 2 * np.pi * np.cumsum(f * (1 + .006 * np.sin(2 * np.pi * 5.2 * s) + .004 * wander(n, 8))) / SR; x = sum(np.sin(h * ph + .5 * h * h) * h ** -1.25 * (1 + .9 * np.exp(-.5 * ((h * f - 520) / 160) ** 2)) for h in range(1, 9)); m.put(ends(lp(x, low), .05, .2) * curve(n, (0, 0), (.18, 1), (.7, .75), (1, 0)), t, db, wet)
def whistle(t, db, pts, d, wet=.7): n = int(d * SR); f = np.interp(np.linspace(0, 1, n), [p[0] for p in pts], [p[1] for p in pts]); ph = 2 * np.pi * np.cumsum(f * (1 + .003 * wander(n, 12))) / SR; m.put(ends(np.sin(ph) + .12 * np.sin(2 * ph) + .05 * lp(hp(rng.standard_normal(n), 900), 3000), .03, .06), t, db, wet)
def cock(t, db, wet=.7):
    """the crow of a gilded cock: four calls of a small brass throat, the last one long and falling"""
    for a, d, f0, f1, f2 in ((0, .13, 480, 640, 600), (3.2, .11, 560, 700, 640), (5.8, .16, 640, 880, 800), (9.4, .62, 760, 940, 520)):
        n = int(d * SR); u = np.linspace(0, 1, n); f = np.interp(u, [0, .25, 1], [f0, f1, f2]); ph = 2 * np.pi * np.cumsum(f * (1 + .012 * wander(n, 40))) / SR; x = sum(np.sin(h * ph) * h ** -.6 * np.exp(-.5 * ((h * f - 1500) / 800) ** 2) + .4 * np.sin(h * ph) * (h == 1) for h in range(1, 7)); m.put(ends(lp(x, 3600), .015, .05) * curve(n, (0, .3), (.3, 1), (.7, .8), (1, 0)), t + a, db, wet)
def brush(t0, t1, db, big=1., wet=.4):
    """one stroke of a broad wet brush: it sets down with a small wet touch, runs, and gets dry at the end"""
    L = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, L); x = gainfft(rng.standard_normal(L), lambda h: np.exp(-.5 * (np.log2(np.maximum(h, 20) * big / 900) / .8) ** 2)); g = np.abs(wander(L, 120)) ** 1.6; m.put(ends(x * (1 - .75 * u + .75 * u * g) * curve(L, (0, .2), (.3, 1), (.8, .6), (1, 0)), .01, .05), t0, db, wet); m.put(c("blop", 0, .3, .8 / big, low=1800), t0 - .4, db - 5, wet)
def wire(hz, t0, t1, db, bend=1., peak=.15, wet=.6, low=4500):
    """a wire under tension that sings: many thin overtones, each beating a little against itself"""
    n = int((t1 - t0) / 20 * SR); s = np.arange(n) / SR; ph = 2 * np.pi * np.cumsum(hz * np.linspace(bend, 1, n) ** 1.) / SR; x = sum((np.sin(h * ph) + .8 * np.sin(h * 1.0018 * ph + h)) * h ** -1.1 * (1 + .5 * np.sin(2 * np.pi * (.6 + .37 * h) * s)) for h in (1, 2, 3, 4, 5, 7, 9) if h * hz < 7000); m.put(ends(lp(x, low), .01, .1) * curve(n, (0, .1), (peak, 1), (1, 0)), t0, db, wet)

# ---- Abyss Harpooner: deep water, chain and reel, whale song, ship wood, bubbles; notes on G
G2, G3 = 98., 196.
def sea(t0, t1, db, peak=.4): bed("deep", t0, t1, db, peak, .8, low=1100); bed("stream", t0, t1, db - 5, peak, .5, low=1400)
def bubble(t0, t1, n, db, r=(.7, 1.5), dense=1.): grains("blop blop_b drop cave_drop", t0, t1, n, db, r, dense, .6, 2600, .45)
def links(t0, t1, n, db, r=.8, dr=0., low=4500): [m.strike(c(("chain_a", "chain_b", "chain_c")[i % 3], .15 * (i % 4), .4, r + dr * i / n + .05 * (i % 2), low=low), t0 + (t1 - t0) * i / n, db - .3 * (i % 3), .35) for i in range(n)]
def reel(t0, t1, db, hz=14, hz2=None, r=.8): beat("ratchet", t0, t1, db, hz, r, 4000, .5, .25, hz2); bed("clock_wind", t0, t1, db - 4, .5, r * .8, low=2500)
def water(t, db, r=.7, big=True, wet=.4): m.strike(c("splash_big" if big else "splash", r=r, low=5000), t, db, wet)
@move("cave", 1.1, (10,), "Harpoon bites, chain snaps taut")
def harpooner_fathomtooth():
    m.strike(c("switch", 0, .4, .8, low=4000), .5, -8, .3); links(1, 6, 4, -10, .75); reel(2, 9, -9, 9, 16); sea(0, 40, -5, .3); breath(1, 9.4, -4, 150, 900, "stream", 1.6)      # the reel is unlocked, water gathers in the barbs
    boom(10, 3, (104, 36), .8, (("splash_big", 3, W(r=.6, d=1.4, low=4500)), ("bow_b", 2, W(r=.55)), ("chain_c", 1, W(r=.7, low=4000)), ("tree_hit", 1, W(r=.7, low=3000))), .12); air(12.5, 0, 1500, 260, 14, .25, "stream", .4, 1.8)
    beat("chain_b", 11, 20, -3, 15, .8, 4500, .4, .35, 22); boom(21, -1, (90, 46), .5, (("chain_c", 3, W(r=.6, low=4500)), ("metal_b", 0, W(r=.55, low=3500))), .4); pluck(G2, 21, -2, 1.4, 1.1, 1.2, .5)      # out on its whole chain, straight
    reel(25, 41, -3, 11, 19, .9); links(26, 40, 7, -7, .8, .3); bubble(16, 44, 9, -9); m.strike(c("switch", 0, .4, .7, low=3500), 42, -5, .3); whale(16, -11, ((0, 98), (.4, 147), (1, 82)), 1.8)
@move("cave", 1.2, (20,), "Something huge closes its jaws")
def harpooner_anglers_lamp():
    m.put(c("blop", 0, .6, .8, low=2500), 0, -6, .6); m.put(tone("glass_b", G3 * 4, d=1.2, low=4500), .3, -10, .9); shimmer(G3 * 2, 1, 17, 6, -13, "minor", 1., 0); sea(0, 60, -3, .32); hum(G2, 0, 19, -7, "bowl_sing", .9, (1, 1.2), low=900)      # a small light goes off alone
    voices(4, 22, -6, .9, G2, 900, (1, 1.07)); m.put(c("creak_a", 0, 1.4, .3, low=1200), 8, -4, .6); breath(9, 19.4, 0, 700, 90, "wind_howl", 2.)
    boom(20, 4, (76, 26), 1.3, (("tiger", 1, W(r=.36, low=1500)), ("barn_door", 3, W(r=.42, low=2500)), ("gate", 0, W(d=1.4, r=.5, low=2200)), ("splash_big", 1, W(r=.45, low=2800))), .06, wet=.5)
    [m.strike(c("scissors", 0, .4, .4 + .05 * i, low=3000), 20.6 + .7 * i, -5 - i, .5) for i in range(3)]; rumble(20, 46, -4, .2); bubble(24, 58, 14, -7, (.45, 1.1), .8); whale(28, -7, ((0, 70), (.3, 98), (1, 55)), 1.7, 1.2, 900); m.put(c("blop_b", r=.5, low=1500), 54, -7, .8)
@move("open", 1., (17,), "Weighted net falls and closes")
def harpooner_drift_net():
    m.put(c("rope_slide", 0, 1., .8, low=3000), 0, -4, .3); air(5, 0, 300, 1100, 9, .5, "wind", .3); air(10, 1, 350, 1500, 9, .55, "wind", .3); beat("satin", 2, 14, -6, 5, .7, 3500, .7, .3, 9); [m.strike(c("nuts", .4 * i, .3, .7, low=3500), 3 + 2 * i, -10, .3) for i in range(4)]; air(16, -2, 900, 250, 7, .8, "stream", .3)
    boom(17, 2, (96, 38), .7, (("cloth", 4, W(r=.4, low=3500)), ("splash", 2, W(r=.6, low=3500)), ("chain_c", 0, W(r=.55, low=3500)), ("stones", 0, W(d=.9, r=.8, low=3000))), .15)      # cork, rope and lead
    [m.strike(c("thump_b", r=.9 + .1 * i, low=1500), 18 + .8 * i, -6 - i, .3) for i in range(4)]; [(m.put(c("rope_slide", 0, .7, .62 + .05 * i, low=2600), 23 + 4 * i, -2 - .4 * i, .3), m.put(c("creak_a", .4 * i, .5, .6, low=2200), 24 + 4 * i, -6, .3)) for i in range(4)]      # hand over hand
    sea(10, 54, -6); bubble(26, 52, 9, -9); shimmer(G3 * 2, 32, 52, 8, -13, "minor", 1., 0); whale(38, -13, ((0, 147), (.5, 220), (1, 175)), 1.4)
@move("cave", 1.2, (14,), "Diving bell lands with a clang")
def harpooner_diving_bell():
    links(0, 13, 8, -5, .6, .1, 3500); [m.put(c("creak_a", .5 * i, .8, .42, low=1800), 1 + 5 * i, -5, .5) for i in range(2)]; air(12.6, -3, 500, 120, 10, .9)
    boom(14, 3, (82, 34), 1., (("gate", 2, W(d=1.8, r=.55, low=2800)), ("bell", 1, W(d=3, r=.5, low=2200)), ("brick", 0, W(r=.5))), .12, wet=.5); ring("temple", G2, 14, 0, 3.4, .8, True, 1800)
    bed("bubbles", 16, 50, 0, .3, .6, low=2200); bubble(17, 50, 16, -6, (.5, 1.2)); sea(14, 54, -5, .3); hum(G3, 16, 48, -9, "bowl_sing", .4, (1, 1.5), low=1500); [m.strike(c("metal_a", 0, .6, .5 + .05 * i, low=2500), 24 + 6 * i, -8, .7) for i in range(3)]      # knocks on the brass
    links(45, 57, 6, -7, .7, .2, 3500); water(46, -5, .7, False)
@move("open", 1., (8,), "Manta of water carries them")
def harpooner_manta_ride():
    m.put(c("blop_b", r=.6, low=2000), 0, -4, .5); sea(0, 34, -2, .3); breath(0, 7.5, 1, 130, 900, "stream", 1.6)
    boom(8, 3, (96, 34), .8, (("splash_big", 4, W(r=.62, d=1.6, low=4500)), ("wing_a", 3, W(r=.4, low=2500)), ("cloth", 1, W(r=.4, low=2500))), .15); air(12, 2, 280, 1500, 16, .35, "stream", .4, 1.9, f3=400)
    [(m.strike(c("wing_a", r=.4, low=2200), 14 + 6.5 * i, -4 - i, .4), air(15 + 6.5 * i, -3 - i, 700, 1900, 7, .4, "stream", .3)) for i in range(2)]; whale(11, -6, ((0, 130), (.35, 262), (.7, 196), (1, 147)), 1.3, .9)
    water(28, -1, .75); m.put(c("blop", 0, .6, .6, low=1800), 31, -5, .7); bubble(29, 40, 7, -8)
@move("cave", 1.1, (14,), "Coral reef breaks into bloom")
def harpooner_reef_in_bloom():
    m.strike(c("thump_a", r=.7, low=1600), 1, -5, .4); m.strike(c("tree_hit", 0, .5, .8, low=2500), 1, -5, .3); m.put(c("coal", .1, .9, .8, low=2500), 1.6, -6, .3); [m.strike(c("ice_crack", 0, .4, .7 + .06 * i, low=3500), 3.5 + 1.4 * i, -8 + .6 * i, .4) for i in range(7)]; breath(3, 13.4, -4, 200, 1000, "stream")
    boom(14, 2, (92, 36), .8, (("ice_break", 3, W(r=.6, low=4000)), ("stones", 2, W(d=1.3, r=.7, low=3500)), ("splash", 1, W(r=.55)), ("tree_hit", 0, W(r=.6, low=2500))), .12)
    grains("ice_crack ice_rock glass_b brick", 15, 27, 16, -5, (.6, 1.1), .8, low=4000, hit=False); notes_("glass_b", G3 * 2, (1, 1.2, 1.5, 1.8, 2, 2.4), 16, 2.1, -7, .3, 1., 4500); sea(12, 50, -4); bubble(20, 44, 9, -8); beat("stream", 24, 34, -6, 12, 1.2, 3500, .3)
    grains("glass_b ice_crack", 36, 48, 9, -11, (.9, 1.4), .8, low=4500); m.put(c("coal", .2, 1.1, .7, low=2800), 42, -5, .4); voices(16, 50, -11, .4, G3, 1500, (1, 1.2, 1.5))
@move("cave", 1., (15,), "Great hook jerks foes upward")
def harpooner_hook_and_line():
    whistle(.2, -5, ((0, 900), (.35, 1350), (1, 1050)), .35); m.put(c("drop", r=.6), 6, -5, .9); beat("stream", 4, 16, -5, 4, .8, 2200, .7, .5); reel(6, 14.2, -4, 13, 9, 1.); air(13, -4, 700, 250, 7, .8); m.put(c("creak_c", 0, .5, .7, low=2500), 10.5, -5, .3)
    boom(15, 2, (108, 42), .6, (("metal_b", 2, W(r=.55, low=3800)), ("rope_slide", 1, W(d=.5, r=1.2, low=4000)), ("splash", 3, W(r=.7, low=4500)), ("chain_c", 0, W(r=.8))), .12); pluck(G3, 15, 0, 1.4, 1.25, 1.1, .5, True)
    for i in range(3): m.strike(c("metal_b", 0, .5, .6 + .05 * i, low=3500), 17.2 + 2 * i, -4 - i, .4); pluck(G3 * (1.2, 1.5, 1.8)[i], 17.2 + 2 * i, -5 - i, 1.1, 1.15, 1.2, .5)      # the other three bite
    reel(22, 36, -5, 16, 24, 1.1); rise_("bowl_sing", G3, G3 * 2, 20, 37, -9, (1,), 2200, .5); m.strike(c("bow_a", r=.8), 37.5, -2, .4); pluck(G3 * 1.5, 37.5, -6, .7, 1.4); bubble(20, 46, 8, -9); water(42, -8, .9, False); sea(12, 48, -7)
@move("cave", 1.6, (34,), "Anchor falls, the kraken pulls")
def harpooner_krakens_anchor():
    [brush(.2 + 4.6 * i, 5 + 4.6 * i, -4, 1.6, .7) for i in range(4)]; whale(3, -4, ((0, 55), (.3, 82), (.6, 73), (1, 49)), 1.5, 1.2, 900); sea(0, 92, -1, .4); voices(4, 90, -10, .45, G2, 1100, (1, 1.2, 1.5)); hum(G2 / 1.5, 0, 33, -7, "bowl_low", .9, (1, 2), low=900)      # wet ink, black water
    bed("bubbles", 12, 33, -6, .8, .5, low=1800); links(16, 33, 10, -4, .5, .2, 3000); breath(20, 33.3, -1, 900, 110, "wind", 2.)
    boom(34, 6, (66, 24), 1.8, (("gate", 3, W(r=.42, low=2600)), ("bell", -4, W(d=2.4, r=.4, low=1800)), ("splash_big", 3, W(r=.45, low=3500)), ("tree_hit", 2, W(r=.45, low=2200))), .05, wet=.5); links(35, 40, 3, -1, .5)
    for i in range(6): t = 42 + 4.2 * i; water(t, -3 - .3 * i, .5 + .05 * (i % 3)); m.strike(c("wing_a", r=.3, low=1500), t + .5, -4, .5); m.put(c("creak_a", .3 * i, 1., .33 + .03 * i, low=1400), t + 1, -3, .5); m.put(c("rope_slide", 0, 1., .4, low=1500), t + 1.5, -5, .4)      # arm after arm
    whale(50, -5, ((0, 62), (.4, 98), (.7, 65), (1, 41)), 1.8, 1.2, 800); breath(60, 77, 0, 800, 100, "stream", 1.6, fall=5); rumble(38, 82, -3, .7, .6); links(70, 78, 5, -6, .5, -.1, 2500); m.strike(c("splash_big", r=.4, low=2500), 78, 0, .6); m.put(c("blop_b", r=.4, low=1400), 90, -2, 1.)
@move("cave", 1.6, (36,), "Whale breaches and falls")
def harpooner_whalefall():
    whale(0, -1, ((0, 82), (.25, 147), (.6, 123), (1, 73)), 1.5, 1.3); whale(17, -2, ((0, 98), (.3, 196), (.6, 165), (1, 262)), .8, 1.2, 1800); sea(0, 88, -1, .4); breath(0, 12, -4, 90, 400, "deep", fall=4); rumble(4, 36, -2, .7, .6)
    m.strike(c("splash_big", r=.5, low=3000), 19, -2, .5); air(23, -1, 200, 900, 14, .4, "stream", .5, 1.8); [m.put(c("drop", r=.6 + .1 * i, low=3000), 25 + 1.3 * i, -8, .8) for i in range(6)]; breath(28, 35.4, -1, 700, 120, "wind", 2.2)      # it hangs, it falls
    boom(36, 6, (62, 22), 2., (("splash_big", 5, W(r=.42, low=6500)), ("thunder_a", 0, W(d=2.2, r=.5, low=1800)), ("wing_a", 3, W(r=.28, low=1800)), ("collapse", 0, W(d=1.8, r=.5, low=1800))), .05, wet=.5)
    air(43, 4, 200, 1000, 36, .22, "stream", .4, 2.2, f3=180); bed("splash_big", 38, 62, -2, .25, .7, low=5000); bed("stream", 40, 88, -1, .25, .9, low=4500); [ring("taiko", 41, 48 + 9 * i, -4 - 2 * i, None, .7, False, 600) for i in range(3)]; whale(56, -7, ((0, 110), (.4, 82), (1, 49)), 1.8, 1.3, 900); bubble(52, 88, 14, -9)
@move("cave", 1.4, (22,), "Drowned warship ploughs through")
def harpooner_the_wreck_sails_again():
    m.strike(c("bell", d=3, r=.8, low=2800), .8, -3, .8); m.strike(c("bell", d=3, r=.8, low=2800), 9, -2, .8); sea(0, 80, -2, .4); [m.put(c(("creak_a", "creak_c", "wicker")[i], .1, 1.4, .36, low=1700), 2 + 5 * i, -2, .5) for i in range(3)]; voices(0, 78, -7, .4, G2, 1200, (1, 1.2, 1.5)); breath(8, 21.4, -1, 130, 700, "stream", 1.8); rumble(6, 24, -4, .9, .6)
    boom(22, 5, (72, 27), 1.5, (("collapse", 3, W(d=2.4, r=.6, low=3000)), ("tree_hit", 2, W(r=.5, low=2800)), ("splash_big", 3, W(r=.5, low=3500)), ("door_slam", 1, W(r=.4, low=1800))), .08, wet=.45)
    bed("stream", 24, 68, 2, .4, .7, low=2600); beat("splash_big", 24, 66, -2, 1.6, .7, 3000, .4, .4); [m.put(c(("creak_a", "creak_b", "splinter", "creak_c")[i], .2, 1.2, .4 + .03 * i, low=2200), 27 + 9 * i, -1, .5) for i in range(4)]; beat("satin", 26, 64, -5, 2.4, .5, 2500, .4)      # ropes, sails, bow wave
    m.strike(c("bell", d=3, r=.8, low=2400), 44, -6, 1.); links(50, 60, 4, -8, .55); boom(66, -2, (80, 30), .9, (("splash_big", 3, W(r=.5, low=2800)), ("barn_door", 0, W(r=.5, low=1800))), .5); bubble(68, 90, 12, -6, (.4, 1.)); m.strike(c("bell", d=2.4, r=.75, low=1200), 74, -10, 1.3)

# ---- Stormcaller Regent: rolling and cracking thunder, kettledrums, rain, wind; notes on F and C
F2, F3 = 87.3, 174.6
def rainfall(t0, t1, db, peak=.4, r=.9): bed("rain", t0, t1, db, peak, r, low=5500); bed("rain_drops", t0, t1, db - 4, peak, .8, low=4500)
def spark(t0, t1, db, hz=9, r=.8): beat("arc", t0, t1, db, hz, r, 4200, .5, .4)
def bolt(t, db, r=.85, d=2., duck=.08, extra=(), f=(92, 30)): boom(t, db, f, 1.1, (("thunder_b", 3, W(d=d, r=r, low=5200)), ("shock_b", -1, W(r=.7, low=4000)), ("thunder_a", 1, W(d=d + .4, r=r * .8, low=2600))) + tuple(extra), duck, wet=.45)
def far(t, db, r=.8, d=2.6): m.put(c("thunder_far", .4, d, r, low=1400), t, db, .6)
def kettle_(hz, t, db, wet=.45): ring("kettledrum", hz, t, db, 2., wet, True, 4000); m.strike(c("thump_a", r=1., low=3500), t, db - 1, .3); m.strike(c("arrow_wood", 0, .3, .7, low=5000), t, db - 2, .4)      # the skin, the felt
@move("open", 1.3, (15,), "Lightning melts the sand to glass")
def stormcaller_first_strike():
    far(0, -4, .9, 1.8); bed("wind", 0, 15, -5, .7, .8, low=1500); [m.put(c("shock", .3 * i, .12, .9 + .05 * i, low=4500), 2 + 1.5 * i, -11 + .8 * i, .5) for i in range(8)]; hum(F3, 1, 14.4, -8, "glass_rub", .95, (1, 1.5), low=3500)      # it feels its way down, step by step
    bolt(15, 4, .95, 2.4, .04, (("glass_a", -1, W(r=.7, low=5000)),)); far(20, -2, .7, 3.4); spark(17, 24, -8)
    [m.strike(c("glass_b", 0, .5, 1. + .12 * (i * 3 % 5), low=5000), 23 + 1.7 * i, -8 - .2 * i, .6) for i in range(7)]; bed("fuse", 20, 36, -10, .2, .7, low=4000); m.strike(c("shatter", r=.85, low=5500), 36, -3, .5); grains("glass_a glass_b", 36.5, 44, 5, -10, (1., 1.4), .7, low=5500)
@move("open", 1.1, (18, 20.4, 22.8, 25.2), "Four small clouds blink")
def stormcaller_a_cloud_each():
    beat("wind", 0, 9, -2, 3, .8, 1200, .6, .3, 5); [(m.put(c("thunder_far", .5 * i, .8, 1.3 + .1 * i, low=900), 3 + 3 * i, -6, .3), air(5 + 3 * i, -5, 250, 700, 7, .5)) for i in range(4)]; rainfall(7, 48, 0, .5, 1.1); breath(9, 17.4, -4, 180, 900)
    for i, t in enumerate((18, 20.4, 22.8, 25.2)): boom(t, 1.4 - .5 * i, (112 + 9 * i, 44), .5, (("thunder_b", 2, W(d=.9, r=1.12 + .06 * i, low=4800)), ("shock_b", 0, W(r=.85 + .05 * i, low=4200))), .4)
    far(24, -4, 1., 2.2); bubble(26, 48, 6, -10, (1., 1.6)); [m.put(c("drop", r=.9 + .15 * i, low=4000), 38 + 2.6 * i, -8 - i, .7) for i in range(5)]; hum(F3, 14, 44, -13, "glass_rub", .4, (1, 1.2), low=2500)
@move("hall", 1.3, (8, 15, 22), "Six kettledrums roll the storm")
def stormcaller_kettledrum_march():
    air(1.4, -3, 500, 1600, 4, .5); [m.put(c("blop", 0, .2, .5, low=900), .3 + 1.2 * i, -8, .4) for i in range(5)]; m.put(c("cymbal_rev", 1.5, 1., .9, low=4000), 1, -10, .4); breath(1, 7.6, -4, 150, 800)
    for i, t in enumerate((8, 15, 22)):
        boom(t, .4 + 1.3 * i, (98 - 8 * i, 34), .7 + .15 * i, (("thump_a", 1, W(r=.6, low=1200)), ("door_slam", 0, W(d=.7, r=.6, low=1500))) + ((("thunder_a", 0, W(d=2, r=.7, low=2200)),) if i == 2 else ()), .25); kettle_((F2 * 1.5, F2 * 1.333, F2)[i], t, 2 + 1.2 * i); ring("kettledrum", (F2 * 1.5, F2 * 1.333, F2)[i] * 1.5, t + .05, -1 + i, 1.8, .5, True, 2200)
        air(t + 2.4, -2 + i, 900, 160, 9, .22, "wind", .35, 1.8); m.put(c("shock", .3 * i, .3, .7, low=3500), t + .8, -10, .5)
        if i < 2: [ring("kettledrum", F2 * 1.5, t + 3.6 + .55 * k, -9 + .7 * k, .5, .4, False, 1600) for k in range(6)]      # the roll that leads on
    [ring("kettledrum", F2, 26 + .7 * k, -8 - .8 * k, .6, .5, False, 1200) for k in range(14)]; far(26, -3, .8, 3.); rainfall(28, 50, -9, .3)
@move("hall", 1.2, (14,), "Lightning runs down the gold cage")
def stormcaller_gilded_cage():
    m.strike(c("chain_a", 0, .5, 1., low=5000), .5, -6, .4); far(0, -5, .9, 1.6); [(m.strike(c("metal_a", 0, .5, .62 + .05 * i, low=4000), 2.4 + 1.35 * i, -11 + .5 * i, .6), m.put(tone("bowl_high", F3 * 2 * (1, 1.125, 1.25, 1.5, 1.667, 2, 2.25, 2.5)[i], d=1.4, low=4500), 2.4 + 1.35 * i, -12 + .3 * i, .8)) for i in range(8)]; breath(3, 13.4, -6, 200, 1200)
    bolt(14, 2, 1., 1.6, .08, (("gate", 0, W(d=1.2, r=.8, low=3200)), ("bowl_high", 0, W(d=3, r=.8, low=4000)))); spark(15, 28, -4, 11); wire(F3, 14.5, 40, -9, 1., .1, .7, 3000)
    rainfall(16, 48, -10, .4); [m.put(c("hinge", 0, 1., .8 + .1 * i, low=3000), 22 + 5 * i, -11, .5) for i in range(2)]; notes_("bowl_high", F3 * 2, (1.5, 1.25, 1.125), 24, 5, -11, .5, 2., 4000)      # the swing inside, all calm
    m.put(c("hinge", 0, 1., 1., low=3500), 42, -6, .5); [m.strike(c("metal_a", 0, .4, 1. - .06 * i, low=3500), 46 + 1.1 * i, -9 - .4 * i, .6) for i in range(7)]
@move("open", 1., (8,), "Horses of cloud thunder past")
def stormcaller_cloud_carriage():
    bed("gallop", 0, 8, -3, .95, 1., low=1500); far(0, -4, 1.); breath(0, 7.6, -1, 150, 900)
    boom(8, 3, (92, 34), .9, (("thunder_a", 2, W(d=1.8, r=.85, low=3000)), ("door_slam", 1, W(d=.8, r=.6)), ("swing_b", 1, W(r=.5))), .15)
    for i in range(13): m.strike(c(("thump_b", "thump_a", "thump_b")[i % 3], r=.95 - .1 * (i % 3 == 0), low=1700), 9.3 + 1.45 * i + (0, .1, -.35)[i % 3], -2 - .12 * i, .3)      # the hooves, close now
    bed("gallop", 9, 32, 1, .3, .95, low=3500); beat("ratchet", 9, 28, -7, 13, .5, 2500, .4); bed("wind", 9, 34, -1, .3, 1., low=2000); spark(10, 28, -9, 12, 1.); air(20, -3, 1500, 300, 16, .4); rainfall(24, 42, -5, .4); far(26, -4, .75, 2.)
@move("open", 1.2, (17,), "Weathercock swings the wind round")
def stormcaller_the_weathercock_turns():
    m.strike(c("brick", r=.7, low=3000), 1, -3, .4); m.put(c("grind", .3, .8, .8, low=2200), 1, -4, .3); m.put(c("slide", 0, 1., .7, low=2500), 4, -6, .4); [m.put(c("hinge", .05 * i, .6 + .1 * i, .62 + .06 * i, low=3000), 7 + 3 * i, -4 + .5 * i, .5) for i in range(3)]; breath(4, 16.4, 0, 160, 1500, "wind", 1.8)
    boom(17, 2, (94, 36), .8, (("swing_b", 3, W(r=.5)), ("hinge", 2, W(r=.75, low=3200)), ("thunder_a", 1, W(d=1.6, r=.9, low=2500)), ("cloth", 2, W(r=.45))), .12)
    for i, t in enumerate((20, 26.5, 32, 36.5)): air(t, 1 - i, (300, 1600)[i % 2], (1700, 260)[i % 2], 11, .45, "wind", .35, 1.7, f3=(1500, 300)[i % 2]); m.put(c("hinge", .1, .8, .8 + .1 * i, low=3200), t - 1, -4 - .5 * i, .5); air(t + .6, -4 - i, 700, 2200, 8, .4, "rain", .3, 2.)      # now from here, now from there
    grains("leaves foliage", 18, 44, 10, -7, (.9, 1.3), .8, low=4500); rainfall(18, 48, -5, .3); cock(41, -4); m.put(c("creak_b", r=.7, low=2500), 53, -5, .4); m.strike(c("metal_b", 0, .8, .5, low=3000), 57, -5, .6)
@move("open", 1.2, (18,), "Kite is struck, the string glows")
def stormcaller_kite_and_key():
    beat("satin", 0, 17, -3, 7, 1., 4500, .6, .3, 11); air(4, -2, 300, 1300, 10, .5); m.put(c("rope_slide", 0, 1., 1., low=3500), 2, -7, .3); [m.put(c("metal_a", 0, .5, 1.2 + .1 * (i % 2), low=5000), 8 + 1.9 * i, -11 + .6 * i, .6) for i in range(5)]; wire(F3 * 1.5, 6, 18, -7, .8, .95, .5); far(3, -6)      # the key swings and hums
    bolt(18, 3, 1.05, 1.8, .06, (("cloth", 1, W(r=.6)), ("metal_a", 0, W(r=.8, low=4500)))); wire(F3 * 3, 18.5, 40, -5, 1.3, .06, .7)
    for i in range(6): t = 20.5 + 2.2 * i; m.put(c("shock", .25 * i, .35, .8 + .06 * i, low=4200), t, -4 - .5 * i, .4); m.put(tone("glass_b", F3 * 2 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i], d=.8, low=5000), t, -8 - .3 * i, .8); air(t, -7, 600, 1900, 3.5, .5, "arc", .4)      # from foe to foe
    m.put(c("fire_whoosh", .1, 1.2, .9, low=4000), 32, -4, .4); bed("crackle", 32, 48, -8, .3, 1., low=4500); beat("satin", 32, 44, -8, 9, 1., 4000, .3, .3, 4); far(24, -3, .7, 3.)
@move("vault", 1.8, (40,), "The storm crowns the ground")
def stormcaller_coronation_storm():
    for i in range(7): t = .8 + 3.1 * i; m.strike(c("shock_b", 0, .6, .7 + .04 * i, low=3800), t, -6 + .3 * i, .6); m.put(c("thunder_far", .7 * i, 1., 1.1, low=1300), t + .4, -6, .5)      # the seal, line by line
    voices(0, 94, -3, .42, F2, 1800, (1, 1.5, 2, 2.4)); hum(F2, 0, 39, -6, "bowl_low", .85, (1, 1.5, 2), low=1200); bed("wind_howl", 0, 40, -4, .8, .7, low=1500); beat("wind", 8, 40, -3, .7, .8, 1000, .8, .4, 1.6); rumble(6, 40, -2, .85, .55)
    [(ring("anvil", 260 + 30 * i, 22 + 3 * i, -8, 1.4, .9, True, 2600), spark(22 + 3 * i, 25 + 3 * i, -9)) for i in range(4)]; [ring("kettledrum", F2, 30 + 1. * k, -11 + 1. * k, .6, .5, False, 1300) for k in range(9)]; back("cymbal_rev", 39.4, -5, .5, low=4000)      # forged, and it sinks
    bolt(40, 6, .72, 3.2, .04, (("gate", 1, W(r=.45, low=2500)), ("gong", 0, W(d=4, r=.6, low=2200))), (66, 23)); kettle_(F2 / 1.0, 40, 2, .6); [m.strike(c("thunder_b", 0, .8, 1. + .07 * i, low=4500), 41.6 + 1.1 * i, -4 - .6 * i, .5) for i in range(7)]
    vox(F3, ((42, 1), (52, 1.2), (60, 1.5), (68, 1.333)), 86, -6, "o", .4, .9); air(47, 1, 900, 150, 26, .25, "wind", .4, 1.9); far(48, -1, .65, 4.); spark(44, 76, -6, 7, .7); rainfall(66, 98, -3, .5); [kettle_(F2, 56 + 8 * i, -7 - 2 * i, .7) for i in range(2)]
@move("open", 1.5, (26,), "A bolt is thrown by hand")
def stormcaller_thrown_by_hand():
    far(0, -2, .7, 2.2); breath(0, 13, -2, 110, 700, "wind_howl", fall=4); m.put(c("creak_a", 0, 1.4, .3, low=900), 5, -5, .5); hum(F2, 0, 25, -7, "bowl_low", .9, (1, 1.5), low=1200); m.strike(c("thump_a", r=.45, low=800), 10, -3, .5); wire(F3, 10, 25.4, -5, .7, .95, .5, 3800); spark(10, 25, -4, 8, .9)      # the fist closes, the bolt grows
    air(18, -3, 600, 150, 9, .6); air(24.8, 1, 200, 1700, 7, .85, "wind", .3)
    bolt(26, 5, .9, 2.6, .05, (("swing_a", 2, W(r=.5)), ("arrow_c", 2, W(r=.5))), (84, 27)); air(29, 2, 2400, 350, 14, .2, "wind", .4, 1.6); m.put(c("shock", .1, 1.2, .8, low=4000), 27, -4, .4)
    bolt(33, 0, .75, 2.4, .5, (), (74, 26)); [m.put(c("shock", .3 * i, .4, .7 + .07 * i, low=3800), 35 + 1.6 * i, -6 - .6 * i, .5) for i in range(6)]; far(38, -1, .6, 4.); rainfall(48, 76, -3, .4); voices(26, 70, -9, .3, F2, 1400, (1, 1.2, 1.5))
@move("hall", 1.5, (28,), "Sheet light pours from the throne")
def stormcaller_throne_of_weather():
    breath(0, 14, -1, 100, 500, "wind", 1.3, fall=6); far(0, -4, .6, 2.6); [(ring("kettledrum", F2 * (1, 1.125, 1.25, 1.333, 1.5)[i], 3 + 3.4 * i, -6 + .5 * i, 1., .5, True, 1500), m.put(c("thunder_far", .8 * i, .7, 1., low=900), 3 + 3.4 * i, -4, .4)) for i in range(5)]; voices(2, 78, -4, .45, F2, 1800, (1, 1.25, 1.5, 2))      # five steps
    m.put(c("cloth", r=.4, low=2000), 21, -4, .4); m.strike(c("creak_b", r=.5, low=1600), 22, -5, .4); breath(20, 27.4, -4, 200, 1000)
    boom(28, 4, (74, 28), 1.4, (("thunder_a", 3, W(d=3, r=.75, low=3200)), ("door_slam", 1, W(r=.5, low=1600)), ("metal_b", 0, W(r=.4, low=2500)), ("gong", -1, W(d=3.4, r=.75, low=2200))), .06, wet=.5); kettle_(F2, 28, 1, .5)      # the sceptre knocks once
    air(35, 2, 1300, 200, 34, .22, "stream", .45, 2.2); spark(29, 58, -2, 6, .6); hum(F3 * 2, 29, 60, -8, "glass_rub", .15, (1, 1.25, 1.5), low=3200); [m.put(c("thunder_far", 1 + .8 * i, 1.4, .8, low=1100), 34 + 7 * i, -2 - i, .5) for i in range(4)]; bed("wind", 30, 64, -4, .3, .8, low=1500); rainfall(52, 84, -1, .5)

# ---- Phoenix Vestal: soft fire, temple bells, paper, large calm wings, a warm wordless hum; notes on F and C, light
V3, V4 = 174.6, 349.2
def fire(t0, t1, db, peak=.4, r=.7, low=2600): bed("fire_bush", t0, t1, db, peak, r, low=low, high=160); bed("torch", t0, t1, db - 4, peak, .5, low=1500, high=160)
def wings(t, db, r=.4, low=2600): m.strike(c("wing_a", r=r, low=low), t, db, .45); m.put(c("satin", .4, .8, r + .15, low=3200), t - 1.4, db - 5, .4); m.put(c("fire_whoosh", .2, .8, .55, low=1800), t - 1, db - 6, .4)
def toll(hz, t, db, long=1., wet=.8, hit=False): ring("temple", hz, t, db, min(4., 3.4 * long), wet, hit, 3000, long)
def paper(t, db, r=1., k=0, low=4500): m.put(c(("page_a", "page_b", "page_c")[k % 3], r=r, low=low), t, db, .35)
def chirp(t, db, hz=1500.): whistle(t, db, ((0, hz), (.4, hz * 1.35), (1, hz * 1.1)), .12, .8); whistle(t + 3, db - 2, ((0, hz * 1.2), (.5, hz * 1.5), (1, hz * 1.25)), .14, .8)      # the small bird
@move("hall", 1.4, (18,), "Little phoenix brings a feather")
def vestal_house_call():
    fire(0, 52, -5, .4); chirp(.4, -10); toll(V4 * 2, 3, -9, .6); [wings(5 + 3.6 * i, -7, .72, 4000) for i in range(3)]; vox(V3, ((3, 1), (12, 1.25), (18, 1.5), (27, 1.25), (34, 1.125), (41, 1)), 54, -1, "m", .45)
    boom(18, 0, (88, 50), .8, (("bowl_low", -4, W(d=3, r=.95)), ("wing_a", 2, W(r=.5, low=3000)), ("bowl_high", 0, W(d=3, r=.7, low=4200))), .4, thud=-9, wet=.55); toll(V3, 18, -6, .8, .9, True)      # the feather goes into the chest
    shimmer(V4 * 2, 19, 48, 10, -12, "light", .8, 0); [wings(25 + 6 * i, -9 - i, .72, 3500) for i in range(3)]; notes_("bowl_high", V4, (1.5, 1.25, 1.125, 1), 24, 5, -8, .5, 2.4, 4000); m.put(c("satin", .3, .6, 1.1, low=4500), 47, -9, .5); chirp(51, -14, 1300)
@move("hall", 1.1, (15,), "Paper strips wrap and burn")
def vestal_burnt_offerings():
    m.put(c("pages", 0, 1., 1., low=4500), 0, -3, .3); m.put(c("satin", .2, .8, .8, low=3500), 1.5, -5, .3); [(paper(4 + 2.2 * i, -4, .8 + .08 * i, i), air(6 + 2.2 * i, -4, 400, 1400, 6, .5, "grass")) for i in range(4)]; [m.put(tone("glass_b", V4 * 2 * q, d=.7, low=5000), 3 + 1.6 * i, -12, .8) for i, q in enumerate((1, 1.125, 1.25, 1.5, 1.667, 2))]
    boom(15, 2, (104, 46), .6, (("page_c", 3, W(r=.6, low=4000)), ("cloth", 3, W(r=.7)), ("fire_whoosh", 2, W(r=.75, low=3800))), .15); toll(V3 * 1.5, 15, -7, .5, .8, True)
    [m.strike(c("cloth", r=.85 + .06 * i, low=4000), 16.6 + 1.5 * i, -4 - .5 * i, .4) for i in range(3)]; fire(16, 42, 0, .35, .85, 3500); bed("crackle", 17, 44, -5, .4, .9, low=4500); [m.put(c("page_c", 0, .4, .75 - .05 * i, low=3500), 21 + 3.4 * i, -8 - .5 * i, .4) for i in range(6)]; vox(V3, ((14, 1.5), (24, 1.25), (32, 1)), 45, -5, "m", .4)
@move("vault", 1.5, (17,), "Bronze censer sets down, smoke rolls")
def vestal_temple_censer():
    [m.put(c("match", 1, .5, .9 + .08 * i, low=4500), .2 + 2.6 * i, -5, .4) for i in range(3)]; fire(1, 17, -8, .7); vox(V3 / 1, ((2, 1), (10, 1.125)), 20, -8, "m", .7); air(15.6, -4, 500, 130, 9, .9)
    boom(17, 4, (80, 34), 1.1, (("gate", 1, W(d=1.6, r=.5, low=2500)), ("gong", 1, W(d=4, r=.8, low=2600)), ("brick", 0, W(r=.5))), .1, wet=.55); toll(V3 / 1.5, 17, 3, 1.3, .9, True); toll(V3, 17.1, -2, 1.1, .9, True)
    air(25, -7, 260, 700, 30, .35, "steam", .5, 1.8, r=.45); bed("wind", 20, 58, -6, .35, .6, low=700); fire(20, 58, -6, .3, .5, 1500); [toll(V3 * q, 27 + 8 * i, -7 - i, .9) for i, q in enumerate((1.5, 1.25, 1))]; wings(36, -9, .38, 1600); vox(V3, ((24, 1), (32, 1.25), (40, 1.125), (47, 1)), 58, -6, "m", .4)
    m.strike(c("metal_b", 0, 1., .4, low=2200), 57, -5, .8)      # the lid
@move("hall", 1.1, (10, 18), "Silk sleeves turn to fire")
def vestal_burning_sleeves():
    chirp(.3, -11, 1400); m.put(c("satin", .1, .8, .7, low=3500), .6, -4, .3); fire(1, 9.6, -4, .9); air(8.6, -1, 300, 1300, 8, .85, "wind", .3)
    for i, t in enumerate((10, 18)): boom(t, 1 + 1.4 * i, (100 - 8 * i, 42), .7, (("cloth", 4, W(r=.42 - .03 * i, low=3500)), ("fire_whoosh", 3, W(r=.68 - .06 * i, low=3500)), ("wing_a", 1, W(r=.5, low=3000))), .2); air(t + 3.4, 0, 500, 1300, 13, .3, "torch", .35, 1.7, f3=260); toll(V3 * (1.25, 1)[i], t, -4, .7, .8, True)
    air(16.8, -2, 300, 1300, 7, .85, "wind", .3); fire(12, 42, -1, .35, .8, 3200); [m.put(c("satin", .5 * i, .9, .5, low=2800), 22 + 5 * i, -6 - i, .4) for i in range(4)]; notes_("bowl_high", V4, (1.5, 1.25, 1), 24, 4.5, -10, .5, 2., 4000); vox(V3, ((16, 1), (24, 1.25)), 42, -10, "m", .4)
@move("open", 1.2, (8,), "Great phoenix lifts them")
def vestal_lifted_by_the_shoulders():
    chirp(.2, -9); fire(0, 34, -3, .35); breath(0, 7.4, -1, 180, 1000, "fire_bush", 1.5); wings(3.4, -5, .55)
    boom(8, 3, (90, 36), .9, (("wing_a", 5, W(r=.34, low=3000)), ("cloth", 3, W(r=.38, low=2800)), ("fire_whoosh", 3, W(r=.55, low=3000))), .15); air(12, 2, 220, 1100, 18, .35, "wind", .4, 1.8, f3=300)
    vox(V3, ((6, 1), (12, 1.5), (19, 1.25), (25, 1)), 38, -4, "o", .4, .8); wings(19, -2, .36); wings(27, -7, .5); m.put(c("satin", .6, 1., .6, low=3500), 12, -5, .4); shimmer(V4 * 2, 12, 34, 7, -13, "light", .9, 0); m.strike(c("thump_b", r=.9, low=1200), 30, -8, .3); toll(V4, 30, -13, .6)
@move("hall", 1.4, (14,), "Painted eggshell closes")
def vestal_eggshell():
    rise_("glass_rub", V4, V4 * 1.5, 0, 8, -6, (1,), 3500, .5); [m.strike(c(("glass_b", "ice_rock")[i % 2], 0, .5, .8 + .04 * i, low=4000), 3 + 1.5 * i, -7 + .4 * i, .5) for i in range(7)]; breath(2, 13.4, -7, 200, 900)
    boom(14, 3, (96, 48), .7, (("ice_rock", 2, W(r=.55, low=3500)), ("bowl_low", -3, W(d=3, r=1.05)), ("thump_b", 1, W(r=.7, low=1500))), .2, thud=-6); toll(V3 * 1.25, 14, -6, .6, .9, True)
    vox(V3, ((14, 1), (21, 1.25), (27, 1.125), (33, 1)), 44, -3, "m", .4); fire(14, 44, -8, .4, .6, 1500); [m.strike(c("thump_a", r=.9, low=700), 18 + 6 * i, -8, .5) for i in range(4)]; wings(27, -10, .5, 1500)      # a heart and a wing inside
    m.strike(c("ice_rock", r=1., low=4500), 41, -5, .5); [m.strike(c("ice_crack", 0, .4, .9 + .05 * i, low=4500), 42.5 + .8 * i, -6, .4) for i in range(4)]; m.strike(c("shatter", r=.6, low=4000), 47, -3, .5); grains("ice_rock glass_b", 47.5, 56, 6, -8, (.7, 1.), .7, low=4000); chirp(51, -10)
@move("open", 1.4, (16,), "Sky lanterns rise")
def vestal_sky_lanterns():
    air(3, -1, 300, 900, 7, .5, "wind_howl", .3); fire(2, 50, -5, .4, .7, 3800); m.put(c("match", .95, .7, .8, low=3800), 5, -5, .4); [(paper(7 + 2.2 * i, -6, .6 + .05 * i, i, 3000), m.put(c("fire_whoosh", .2, .7, .7 + .05 * i, low=2400), 7.6 + 2.2 * i, -8, .4)) for i in range(4)]; vox(V3, ((4, 1), (10, 1.125), (16, 1.5), (24, 1.667), (31, 1.5), (39, 1.25)), 54, -3, "m", .45)
    boom(16, 3, (86, 48), .8, (("fire_whoosh", 3, W(r=.5, low=2800)), ("bowl_high", 1, W(d=3, r=.75, low=4000)), ("wing_a", 0, W(r=.45, low=2200))), .35, thud=-9, wet=.5); toll(V3 * 2, 16, -7, .7, .9, True)
    notes_("bowl_high", V4, (1, 1.125, 1.25, 1.5, 1.667, 2, 2.25), 20, 3.4, -7, .6, 2.2, 4000); [m.put(c("torch", .4 * i, .25, .7, low=2500), 42 + 3.6 * i, -10 - i, .8) for i in range(4)]; shimmer(V4 * 2, 24, 54, 9, -14, "light", 1., 0); air(28, -7, 200, 700, 30, .4)
@move("vault", 2., (44,), "The ashes hum, the phoenix rises")
def vestal_ashes_sing_again():
    fire(0, 12, -2, .1, .7); chirp(.3, -9, 1300); m.put(c("coal", .1, 1.1, .8, low=2500), 9, -6, .4)      # it bows and burns down
    vox(V3, ((8, 1), (15, 1.125), (20, 1.25), (26, 1), (31, 1.5), (37, 1.25)), 44, 0, "m", .8, .8, 4); bed("deep", 6, 44, -8, .5, .8, low=600); [m.put(tone("bowl_high", V4 * q, d=2, low=3800), 14 + 4.6 * i, -9 + .5 * i, .9) for i, q in enumerate((1, 1.25, 1.5, 1.125, 2, 1.5))]; breath(30, 43.4, 0, 130, 900, "fire_bush", 2.2); hum(V3 / 2, 20, 43.4, -6, "bowl_low", .95, (1, 1.5, 2), low=1400)      # the ash hums, line by line
    boom(44, 6, (70, 32), 1.6, (("wing_a", 5, W(r=.28, low=4500)), ("fire_whoosh", 4, W(r=.42, low=5000)), ("gong", 1, W(d=5, r=.7, low=2400)), ("bowl_low", 1, W(d=5, r=.75))), .12, thud=-5, wet=.6); toll(V3 / 1.5, 44, -1, 1.4, 1., True); toll(V3, 44.1, -4, 1.4, 1., True)
    vox(V3, ((43, 1), (51, 1.5), (58, 1.667), (65, 1.5), (72, 1.25), (80, 1.125), (87, 1)), 104, -2, "o", .3, .9, 4); vox(V3 * 1.5, ((46, 1), (58, 1.111), (70, 1), (84, 1)), 102, -9, "o", .3, .9, 3); voices(44, 100, -9, .3, V3, 2400, (.5, 1, 1.25, 1.5))
    [wings(56 + 12 * i, -3 - i, .3, 3000) for i in range(3)]; fire(44, 98, -4, .25, .7, 3800); notes_("bowl_high", V4, (2.5, 2.25, 2, 1.667, 1.5, 1.25, 1.125, 1), 50, 5, -9, .4, 2.6, 4200); shimmer(V4 * 2, 48, 96, 18, -13, "light", .8, 0); chirp(97, -13, 1200)
@move("hall", 1.5, (34,), "Great nest burns to its heart")
def vestal_nest_of_a_thousand_years():
    grains("creak_b leaves foliage arrow_wood", 0, 26, 26, -3, (.7, 1.2), 1., low=3200, d=.4); m.put(c("leaves", .2, .8, .9, low=3500), 0, -5, .3); bed("wicker", 2, 32, -1, .6, .7, low=2500); [air(3 + 4 * i, -5, 300, 1200, 6, .6) for i in range(5)]; [m.strike(c("jingle", 0, .9, .7 + .08 * i, low=4500), 6 + 5.5 * i, -10, .7) for i in range(4)]      # twigs, ribbons, small bells
    vox(V3, ((4, 1), (14, 1.2), (22, 1.5)), 33, -6, "m", .8); m.put(tone("bowl_high", V4 * 2, d=1.6, low=4000), 27, -7, .9); breath(28, 33.4, -2, 160, 900, "fire_bush", 2.)      # one ember falls
    boom(34, 4, (76, 30), 1.4, (("fire_whoosh", 4, W(r=.45, low=3200)), ("fire_hit", 2, W(r=.5, low=2600)), ("splinter", 0, W(d=1.2, r=.6, low=2800)), ("wing_a", 2, W(r=.35, low=2500))), .08, wet=.45); toll(V3 / 1.5, 34, -4, .9, .9, True)
    fire(34, 82, 2, .3, .6, 2800); bed("stove", 35, 78, -3, .35, .7, low=1500); air(43, 1, 200, 900, 36, .35, "torch", .4, 1.8); grains("crackle splinter arrow_wood", 38, 74, 14, -8, (.7, 1.1), .9, low=3500); vox(V3, ((36, 1), (46, 1.5), (56, 1.2), (64, 1)), 80, -5, "o", .35, .8); m.strike(c("collapse", .2, 1.8, .8, low=2500), 72, -4, .5); [m.strike(c("jingle", 0, .8, .8 - .1 * i, low=3500), 74 + 2 * i, -11, .8) for i in range(2)]
@move("open", 1.5, tuple(range(20, 39, 3)), "Seven plumes of fire settle")
def vestal_seven_tail_feathers():
    wings(2, -3, .3, 1800); wings(10.5, -2, .32, 2200); air(12, -2, 180, 700, 22, .6, "wind", .4, 1.8); fire(2, 74, -4, .45, .7, 4000); vox(V3, ((0, 1), (9, 1.25), (20, 1.5), (30, 1.667), (38, 1.5), (47, 1.25), (56, 1)), 74, -5, "o", .5, .8); m.put(c("fire_whoosh", .2, 1., .6, low=2400), 15, -4, .4)      # a wide shadow from behind
    for i, t in enumerate(range(20, 39, 3)): boom(t, 0 + .5 * i, (92 - 3 * i, 40), .55 + .06 * i, (("fire_whoosh", 3, W(r=.72 - .03 * i, low=5200)), ("cloth", 3, W(r=.48 - .015 * i, low=4500)), ("fire_hit", -1, W(r=.7, low=2500))), .45, thud=-4); ring("temple", V3 * (2, 1.875, 1.5, 1.25, 1.5, 1.125, 1)[i], t, -2 + .3 * i, 2.4, .8, True, 2800, .7)
    wings(29, -5, .32, 1800); wings(43, -4, .32, 1800); air(46, -2, 700, 200, 34, .3, "torch", .4, 1.8); shimmer(V4 * 2, 36, 74, 9, -14, "light", .9, 0); [m.put(c("torch", .5 * i, .5, .5, low=1800), 48 + 4 * i, -8 - .6 * i, .6) for i in range(6)]

# ---- Obsidian Juggernaut: cracking and ringing glass, thick lava, deep stone steps, kiln roar; notes on A, dark
A2, A3 = 110., 220.
def lava(t0, t1, db, peak=.4, n=8): bed("boil", t0, t1, db, peak, .32, low=1100); bed("stove", t0, t1, db - 3, peak, .55, low=900); grains("blop blop_b bubbles", t0, t1, n, db - 2, (.28, .5), 1., .35, 1100, .5)
def kiln(t0, t1, db, peak=.8): bed("stove", t0, t1, db, peak, .7, low=1500); bed("torch", t0, t1, db - 3, peak, .5, low=1200)
def pane(t, db, r=.7, k=0, low=4800): m.strike(c(("shatter", "ice_break", "glass_a")[k % 3], r=r, low=low), t, db, .55)
def glass(hz, t, db, d=2., wet=.8): m.put(tone("glass_a", hz, d=d, low=4500), t, db, wet); m.put(tone("bowl_high", hz / 2, d=d + .6, low=3000), t, db - 3, wet)
def step(t, db, r=.5): boom(t, db, (82, 34), .55, (("brick", 1, W(r=r, low=2400)), ("thump_a", 2, W(r=r, low=1000))), 1)
def shards(t0, t1, n, db, r=(.7, 1.2)): grains("shatter glass_a glass_b ice_break", t0, t1, n, db, r, .7, .6, 5000, .4)
@move("cave", 1.1, (13,), "Molten glass splashes and freezes")
def juggernaut_kilnfist():
    kiln(0, 12.6, 0, .9); lava(0, 13, -4, .8, 4); [m.put(c("blop", 0, .4, .45, low=1500), 3 + 3 * i, -6, .4) for i in range(3)]; m.put(c("grind", .5, .7, .5, low=1200), 5, -5, .3); breath(4, 12.4, -3, 130, 700, "torch")
    boom(13, 4, (80, 30), 1., (("fire_hit", 3, W(r=.55, low=3000)), ("splash_big", 2, W(r=.38, d=1.6, low=1800)), ("tree_hit", 2, W(r=.5, low=2200)), ("brick", 1, W(r=.45))), .08)
    [m.strike(c("ice_crack", 0, .5, .55 + .05 * i, low=4000), 17 + .9 * i, -4 + .2 * i, .5) for i in range(7)]; rise_("glass_rub", A3, A3 * 1.6, 15, 24, -7, (1, 1.5), 3500, .5); glass(A3 * 2, 24.5, -3, 2.2); pane(32, -1, .6, 0); pane(33, -4, .75, 1); shards(33, 44, 10, -7); lava(14, 30, -6, .2, 5)      # it freezes from the tips back
@move("cave", 1.2, (16,), "Furnace doors open")
def juggernaut_aim_at_me():
    step(.8, -4); m.put(c("grind", 0, 1.3, .42, low=1300), 3, -1, .3); m.put(c("gate", 0, 1., .4, low=1200), 9, -6, .4); kiln(4, 16, -4, .95); hum(A2 / 1.5, 0, 15.4, -7, "bowl_low", .9, (1, 1.5), low=900)
    boom(16, 4, (74, 28), 1.3, (("fire_hit", 3, W(r=.45, low=2800)), ("gate", 2, W(d=1.6, r=.42, low=2200)), ("tiger", 0, W(r=.35, low=1200)), ("brick", 1, W(r=.4))), .08, wet=.45)
    kiln(16, 44, 4, .15); air(21, 2, 900, 220, 30, .2, "torch", .35, 2., r=.8); bed("crackle", 18, 44, -6, .3, .8, low=3500); lava(17, 44, -4, .3, 6); voices(16, 46, -7, .3, A2, 1100, (1, 1.0667, 1.5)); shimmer(A3 * 2, 20, 42, 6, -14, "dark", 1., 0)
    boom(45, 0, (84, 34), .8, (("gate", 3, W(d=1.4, r=.45, low=2200)), ("door_slam", 2, W(r=.5, low=1800))), .3); glass(A3, 45.4, -8, 1.8)
@move("cave", 1.1, (18,), "Gold shackles snap shut and drag")
def juggernaut_broken_shackles():
    [m.strike(c(("chain_a", "chain_c", "chain_b")[i % 3], .1, .5, .5 + .03 * i, low=3000), .8 + 1.5 * i, -4 + .2 * i, .4) for i in range(6)]; kiln(0, 17, -7, .8); m.put(c("grind", 1, .9, .5, low=1400), 9, -5, .3); [m.put(c("hinge", .1, .7, .5 + .06 * i, low=2200), 11 + 1.3 * i, -6, .4) for i in range(3)]; back("metal_b", 17.4, -8, .4, r=.6)
    boom(18, 3, (86, 34), .9, (("gate", 2, W(d=1.4, r=.6, low=3000)), ("metal_b", 2, W(r=.5, low=3500)), ("iron_bar", 1, W(r=.5, low=3000)), ("brick", 1, W(r=.5))), .1); m.strike(c("metal_a", 0, .6, .6, low=3500), 19.6, -3, .5); m.strike(c("metal_b", 0, .6, .62, low=3500), 20.8, -4, .5)
    m.put(c("grind", 1.5, 1.3, .55, low=1700), 23, 0, .3); beat("chain_b", 22, 41, -1, 5, .6, 3200, .6, .35, 8); m.put(c("stones", .3, 1.6, .65, low=2500), 26, -3, .3); rumble(22, 42, -3, .5, .7); lava(22, 40, -7, .4, 4)
    boom(42, 0, (96, 40), .6, (("chain_c", 2, W(r=.6)), ("shatter", 1, W(r=.55, low=4000)), ("metal_a", 0, W(r=.55, low=3500))), .3); [m.strike(c("nuts", .5 * i, .4, .7, low=3500), 44 + 2 * i, -8 - i, .5) for i in range(4)]
@move("hall", 1.3, (16,), "A glass bubble is blown")
def juggernaut_blown_glass():
    lava(0, 14, -5, .3, 3); breath(0, 15.4, 0, 160, 700, "wind_howl", 1.2); kiln(0, 16, -6, .7); rise_("bowl_sing", A2, A3, 2, 15.6, -4, (1, 1.5), 1800, .5); beat("deep", 2, 16, -5, 3, .9, 700, .8, .3, 5)      # blown up, wobbling
    boom(16, 1, (84, 46), .9, (("bowl_low", 2, W(d=4.5, r=.85)), ("fire_whoosh", 1, W(r=.5, low=2200)), ("glass_a", 1, W(r=.5, low=3500))), .25, thud=-6, wet=.5); glass(A3, 16, -1, 2.8, .9)
    [m.strike(c("ice_crack", 0, .4, .8 + .06 * i, low=4000), 19 + 1.6 * i, -9, .6) for i in range(5)]; hum(A3, 16, 50, -8, "glass_rub", .3, (1, 1.5), low=2500); [(glass(A3 * (1.5, 2, 1.6)[i], 27 + 6 * i, -4 - i, 1.8), m.strike(c("thump_b", r=.8, low=1200), 27 + 6 * i, -6, .4)) for i in range(3)]      # blows only ring on it
    m.put(c("ice_lake", .5, 1., .8, low=4000), 44, -5, .5); boom(51, -1, (110, 44), .5, (("shatter", 3, W(r=.6, low=4800)), ("ice_break", 1, W(r=.7))), .3); shards(51.5, 62, 9, -7)
@move("cave", 1.1, (10,), "Heavy steps leave a river of lava")
def juggernaut_red_river_road():
    kiln(0, 9.6, -2, .9); lava(0, 10, -3, .7, 3); m.put(c("grind", .2, .6, .5, low=1200), 0, -4, .3); step(4.5, -5, .55)
    boom(10, 4, (78, 30), .9, (("brick", 2, W(r=.42)), ("fire_hit", 2, W(r=.55, low=2500)), ("splash_big", 1, W(r=.36, d=1.4, low=1500))), .12)
    [(step(14 + 4 * i, 0 - .8 * i, .48), m.strike(c("ice_break", r=.6, low=3000), 14.2 + 4 * i, -6 - i, .4)) for i in range(4)]; lava(10, 40, 2, .3, 14); air(16, -1, 260, 800, 18, .4, "torch", .35, 1.7); rumble(10, 34, -4, .4, .7)
    [m.strike(c("ice_crack", 0, .5, .5 + .05 * i, low=3500), 29 + 1.7 * i, -6 - .3 * i, .5) for i in range(6)]; m.put(c("steam", .2, 1.4, .6, low=2500), 30, -8, .5); glass(A3 * 1.5, 36, -10, 1.5)
@move("cave", 1.2, (14,), "Black glass crust breaks")
def juggernaut_thin_crust():
    m.put(c("grind", .5, .9, .4, low=1200), 0, -3, .3); kiln(1, 13.6, -5, .9); [m.strike(c("ice_crack", 0, .3, .6, low=2500), 6 + 2.4 * i, -10, .5) for i in range(3)]; air(12.6, -4, 500, 130, 6, .9)
    boom(14, 5, (70, 27), 1.2, (("ice_break", 3, W(r=.45, low=3500)), ("brick", 2, W(r=.4)), ("thunder_a", 0, W(d=1.4, r=.6, low=1600)), ("shatter", 1, W(r=.5, low=3500))), .07); glass(A2 * 1.5, 14.4, -5, 2.4)
    [m.put(c("ice_lake", .5 * i, 1., .62 + .05 * i, low=3500), 15.5 + 2.6 * i, -1 - .5 * i, .45) for i in range(5)]; [m.strike(c("ice_crack", 0, .5, .7 + .07 * (i * 3 % 5), low=4200), 16 + 1.1 * i, -5 - .2 * i, .5) for i in range(9)]; lava(16, 44, -1, .3, 9)
    [(m.put(c("slide", 0, 1.1, .45, low=2000), 25 + 4 * i, -3 - i, .4), glass(A3 * (1, 1.5, 1.0667)[i], 26 + 4 * i, -8, 1.8)) for i in range(3)]; pane(41, -5, .5, 1); [m.strike(c("ice_crack", 0, .4, .5, low=2500), 44 + 2.4 * i, -8 - 2 * i, .6) for i in range(3)]
@move("open", 1.1, (24,), "Lava loaf splits and bursts")
def juggernaut_lava_bomb():
    m.strike(c("ice_break", r=.6, low=3800), 1.2, -1, .4); [m.put(c("grind", .6 * i, .5, .55, low=1500), 3 + 2.6 * i, -4, .3) for i in range(3)]; kiln(3, 12, -5, .7); m.strike(c("swing_b", r=.45), 11.5, -2, .3); air(15, -1, 300, 1100, 14, .4, "torch", .4, 1.6, f3=250); [m.put(c("crackle", .6 * i, .4, .8, low=2800), 13 + 2.4 * i, -8, .4) for i in range(4)]
    boom(24, 4, (76, 29), 1.1, (("tree_hit", 2, W(r=.45, low=2000)), ("fire_hit", 3, W(r=.5, low=2800)), ("splash_big", 2, W(r=.34, low=1600)), ("brick", 1, W(r=.42))), .08); lava(24, 58, 1, .3, 16)
    m.put(c("creak_a", .2, .9, .4, low=1400), 27, -4, .3); boom(33, -.5, (92, 34), .8, (("blop_b", 3, W(r=.35, low=1500)), ("fire_whoosh", 2, W(r=.55, low=2500)), ("ice_break", 0, W(r=.5, low=2500))), .4)      # swells and pops open like a loaf
    [m.strike(c("blop_b", r=.4 + .04 * (i % 3), low=1500), 37 + 2.6 * i, -4 - .5 * i, .4) for i in range(6)]; m.put(c("steam", .2, 1.6, .55, low=2200), 44, -9, .5); glass(A3, 50, -11, 1.8)
@move("vault", 1.7, (40,), "A mountain of black glass falls")
def juggernaut_glass_mountain_fist():
    lava(0, 40, -1, .6, 14); hum(A2 / 1.5, 0, 39, -5, "bowl_low", .9, (1, 1.5, 2), low=1000); voices(2, 92, -5, .43, A2, 1300, (1, 1.0667, 1.5, 2)); [m.put(c("steam", .3, .8, .45, low=1800), 1 + 5 * i, -8, .5) for i in range(4)]; kiln(8, 39, 0, .9); rumble(4, 40, -2, .85, .55)
    [m.strike(c("ice_crack", 0, .6, .4 + .03 * i, low=2800), 20 + 2 * i, -7 + .4 * i, .5) for i in range(7)]; rise_("glass_rub", A3 / 1.5, A3 * 1.2, 18, 38.8, -7, (1, 1.5), 2600, .5); breath(30, 39.3, 0, 800, 90, "wind", 2.2)      # it cools, it falls
    boom(40, 6, (58, 22), 2.1, (("ice_break", 3, W(r=.35, low=3200)), ("thunder_a", 2, W(d=2.6, r=.5, low=2000)), ("collapse", 1, W(d=2., r=.5, low=2000)), ("shatter", 1, W(r=.38, low=3500))), .04, wet=.5)
    air(44, 2, 1200, 180, 20, .2, "splash_big", .4, 2., r=.6); [m.strike(c("ice_break", r=.4 + .04 * i, low=3500), 43 + 1.3 * i, -4, .5) for i in range(6)]      # splashes up and freezes
    ring("temple", A2 / 1.0, 54, 2, 4., 1., False, 3500, 1.3); glass(A3, 54, 0, 3.4, 1.); glass(A3 * 1.5, 54.2, -4, 3., 1.); hum(A3 * 2, 54, 74, -8, "glass_rub", .3, (1, 1.5), low=3500)
    boom(72, -.5, (78, 28), 1.1, (("shatter", 3, W(r=.45, low=4500)), ("collapse", 0, W(d=1.8, r=.7, low=2500))), .4); [pane(73.4 + 1.8 * i, -3 - .7 * i, .5 + .05 * i, i) for i in range(7)]; shards(74, 100, 16, -7)
@move("cave", 1.5, tuple(np.linspace(18, 34, 7).round(2)), "Fire fountains rise in a row")
def juggernaut_curtain_of_fire_fountains():
    step(1, -2, .45); m.put(c("grind", 0, 1.6, .4, low=1200), 2, 0, .3); [m.put(c("splinter", .3 * i, .7, .5, low=1800), 6 + 3.6 * i, -4, .4) for i in range(3)]; [m.strike(c("ice_break", r=.45 + .03 * i, low=2600), 9 + 1.6 * i, -5, .4) for i in range(5)]; rumble(4, 60, -1, .4, .6); kiln(6, 18, -3, .95)      # torn open like bread
    for i, t in enumerate(np.linspace(18, 34, 7)): boom(t, .3 + .5 * i, (90 - 4 * i, 34), .6 + .07 * i, (("fire_whoosh", 3, W(r=.62 - .03 * i, low=2800)), ("blop_b", 2, W(r=.4 - .015 * i, low=1500)), ("fire_hit", 1, W(r=.6 - .02 * i, low=2600)), ("splash_big", -1, W(d=.9, r=.4, low=1600))), .45)
    kiln(20, 66, 3, .35); lava(20, 74, 2, .35, 22); air(40, 0, 250, 800, 40, .3, "torch", .4, 1.9); voices(18, 74, -6, .35, A2, 1200, (1, 1.0667, 1.5)); [m.put(c("blop_b", r=.32, low=1200), 52 + 3.4 * i, -5 - .5 * i, .4) for i in range(6)]; boom(70, -4, (80, 34), .7, (("brick", 1, W(r=.45)), ("ice_break", 0, W(r=.45, low=2500))), .6); glass(A2 * 1.5, 71, -9, 2.4)
@move("cave", 1.5, (26,), "Black pillars wall them in")
def juggernaut_seven_black_pillars():
    m.strike(c("brick", r=.45, low=2200), 1, -2, .4); m.strike(c("glass_a", r=.5, low=3000), 1, -5, .6); hum(A2 / 1.5, 0, 25, -4, "bowl_low", .9, (1, 1.5), low=900); rumble(1, 28, 0, .85, .55); kiln(2, 26, -5, .8)
    for i in range(6): t = 5 + 3.1 * i; m.put(c("grind", .5 * i, .8, .42 + .03 * i, low=1400), t - .5, -2, .35); m.strike(c(("brick", "ice_rock", "ice_break")[i % 3], r=.42 + .03 * i, low=2600), t + 1.5, -3 + .3 * i, .45)      # one after another
    boom(26, 5, (66, 26), 1.5, (("tree_hit", 2, W(r=.42, low=2000)), ("ice_break", 3, W(r=.38, low=3200)), ("gate", 1, W(d=1.8, r=.4, low=1600)), ("thunder_a", 0, W(d=1.6, r=.55, low=1500))), .07, wet=.5)
    m.put(c("steam", 0, 1.8, .55, low=2500), 28, -5, .5); [glass(A3 * (1, 1.0667, 1.5, 1.6, 2, 1.5, 1)[i], 29 + 1.6 * i, -7, 2., .9) for i in range(7)]; hum(A3, 28, 66, -9, "glass_rub", .35, (1, 1.5), low=2200); lava(28, 66, -3, .4, 9); voices(26, 72, -9, .35, A2, 1100, (1, 1.5, 2))
    [(m.strike(c("thump_b", r=.7, low=1200), 40 + 7 * i, -5, .4), glass(A3 * (1.5, 2, 1.0667)[i], 40 + 7 * i, -6, 2.)) for i in range(3)]; [(m.put(c("grind", .4 * i, .7, .5 - .02 * i, low=1300), 62 + 2.8 * i, -4 - .4 * i, .35), m.strike(c("brick", r=.45, low=2000), 63.5 + 2.8 * i, -5 - .5 * i, .45)) for i in range(6)]

# ---- Shadow Ronin: silence, one clean draw, grass, bamboo, a wooden clapper, ink, a low drum; notes on B. Little happens at a time: the quiet is part of it
B2, B3 = 123.5, 246.9
def still(t0, t1, db=-16): bed("grass", t0, t1, db, .5, .5, low=900, high=120); bed("deep", t0, t1, db - 2, .5, .7, low=500)      # the held breath, never quite nothing
def clap(t, db, hz=980., wet=.8): ring("clapper", hz, t, db, .3, wet, True, 4200); m.strike(c("arrow_wood", 0, .15, 1.3, low=3500), t, db - 5, .5)
def drum(t, db, hz=62., wet=.6): ring("taiko", hz, t, db, 1.8, wet, True, 1200); m.strike(c("thump_a", r=.55, low=700), t, db - 2, .4)
def drip(t, db, r=.8): m.put(c("cave_drop", 0, 1.2, r, low=3200), t, db, .9); m.put(c("blop", 0, .4, r * .8, low=1600), t + .2, db - 5, .7)
def cut(t, db, r=1., duck=.05, extra=(), f=(100, 40)): boom(t, db, f, .6, (("sword_draw", 2, W(s=.15, d=1., r=r, low=6000)), ("swing_a", 3, W(r=.62 * r)), ("sword_ring", -1, W(r=.85 * r, low=5000))) + tuple(extra), duck, wet=.45)
def quiet(t, g=.4, hold=4.):
    """what comes before the cut is kept small, and in the last ticks almost nothing is heard"""
    i = np.arange(len(m.gain)) * 20 / SR; k = np.interp(i, [t - hold - 2, t - hold, t - .15, t], [g, g * .3, g * .3, 1]); m.gain *= k; m.gap *= k
def click(t, db, r=1.): m.strike(c("switch", 0, .25, 1.15 * r, low=4500), t, db, .5); ring("clapper", 1500 * r, t, db - 3, .2, .6, True, 4500)
@move("open", 1.2, (14,), "One draw cuts the red moon")
def ronin_half_a_moon():
    drum(.6, -5); still(0, 38, -13); hum(B2, 1, 13, -10, "bowl_sing", .8, (1, 1.0667), low=900); click(5, -9, .8); m.put(c("satin", .3, .4, .8, low=2500), 8, -11, .4)
    cut(14, 3, 1.05, .03); hum(B3 * 4, 14.4, 25, -13, "glass_rub", .1, (1,), low=4000); air(16.4, -3, 1900, 500, 7, .3, "wind", .3, 1.)
    click(23, -3); brush(26, 33, -4, 1.7, .6); m.put(c("slide", 0, 1.1, .42, low=1300), 26, -6, .5); drum(27, -5, 55); [drip(32 + 2.7 * i, -8 - i, .7 + .1 * i) for i in range(3)]
    quiet(14, 0.45, 3)
@move("open", 1.2, (16,), "Tall grass sways and closes")
def ronin_tall_grass():
    bed("grass", 0, 60, 2, .32, .9, low=3500); breath(0, 15.4, -1, 220, 1100, "grass", 1.7); m.put(c("creak_c", 0, .5, 1.1, low=2500), 4, -10, .3); grains("foliage leaves", 7, 16, 7, -6, (.8, 1.1), 1.4, low=3000); hum(B2, 0, 50, -11, "bowl_sing", .4, (1, 1.5), low=900)
    boom(16, 2, (92, 40), .7, (("swing_b", 3, W(r=.6)), ("foliage", 2, W(d=1., r=.8, low=4000)), ("sword_slide", 0, W(r=.8, d=.7, low=4500))), .12); drum(16, 0, 60)
    [air(t, 1 - i, 500, 1900, 10, .45, "grass", .4, 1.6) for i, t in enumerate((23, 30, 37))]; [m.put(c("swing_a", r=.9 - .06 * i, low=4000), t - 1, -5 - i, .4) for i, t in enumerate((24, 31))]; drum(33, -8)      # once round, twice round
    air(48, 1, 600, 2100, 13, .45, "wind", .4, 1.6, f3=900); grains("satin foliage", 46, 60, 9, -8, (.9, 1.3), .7, low=4000); clap(46.5, -8)
    quiet(16, 0.7, 1)
@move("open", 1., (7,), "The shadow runs ahead and cuts")
def ronin_the_shadow_leaves_first():
    drip(0, -5, .7); m.put(c("sword_slide", 0, .4, .6, low=2500), 2.4, -8, .5); breath(1, 6.6, -3, 800, 200, "wind_howl", 1.5); still(0, 32, -14)
    cut(7, 3, .9, .06, (("cloth", 1, W(r=.5)),)); drum(7, 0, 58); brush(8.5, 17, 0, 1.5, .5); air(11, -1, 300, 900, 12, .4, "grass", .4, 1.6); beat("satin", 8, 18, -7, 9, .8, 3000, .4)
    [m.put(c("swing_a", r=.7 + .1 * i, low=3500), 11 + 3 * i, -4 - i, .4) for i in range(2)]; drip(18, -5, .55); brush(19, 24, -6, 1.3, .5); click(26, -5, .9); hum(B2, 8, 30, -12, "bowl_sing", .3, (1, 1.0667), low=900)
    quiet(7, 0.6, 1)
@move("hall", 1.3, (14,), "Broken mask mends with gold")
def ronin_the_mask_mends():
    click(.6, -6, .7); hum(B2, 0, 13.4, -8, "bowl_low", .9, (1, 1.0667), low=1200); [(m.strike(c(("ice_rock", "arrow_wood", "glass_b")[i % 3], 0, .4, .65 + .04 * i, low=3200), 3 + 1.45 * i, -7 + .5 * i, .5)) for i in range(7)]; still(0, 50, -14)
    boom(14, 2, (84, 38), .8, (("tree_hit", 2, W(r=.6, low=2500)), ("ice_rock", 2, W(r=.45, low=3000)), ("tiger", 0, W(r=.42, low=1300))), .12, wet=.5); drum(14, 1, 56); clap(14, -2, 820)
    [m.put(tone("bowl_high", B3 * 2 * q, d=2., low=4000), 17 + 2.4 * i, -8 - .3 * i, .9) for i, q in enumerate((1, 1.0667, 1.333, 1.5, 1.6))]; shimmer(B3 * 2, 16, 34, 6, -14, "dark", 1., 0)      # gold runs into the cracks
    m.put(c("creak_a", .2, 1.2, .35, low=1300), 25, -4, .5); m.strike(c("barn_door", 0, .8, .5, low=1600), 31, -4, .5); m.put(c("tiger", 0, 1.6, .33, low=900), 31, -5, .6); drum(31, -5)
    [m.strike(c(("ice_rock", "glass_b", "arrow_wood")[i % 3], 0, .4, .8 - .04 * i, low=3200), 43 + 1.4 * i, -7 - .5 * i, .6) for i in range(6)]
    quiet(14, 0.5, 1)
@move("open", 1.2, (20,), "Five strokes, one sound")
def ronin_five_cuts_one_sound():
    m.put(c("wind_howl", 2, .5, 1.2, low=1800), 0, -8, .3); drip(1.4, -8, .6); still(0, 40, -13); [brush(4 + 2.5 * i, 6.4 + 2.5 * i, -5, 1.3 - .12 * (i * 2 % 5), .5) for i in range(5)]; m.put(c("cloth", r=.8, low=3000), 16.6, -9, .3)      # five brush strokes, then nothing
    cut(20, 4, 1., .02, (("shatter", -4, W(r=.8, low=4500)), ("tree_hit", 0, W(r=.8, low=2500))), (96, 34)); drum(20, 1, 58); clap(20, -1); [m.put(c("sword_slide", 0, .7, .85 + .08 * i, low=5000), 20.1 + .12 * i, -4, .6) for i in range(4)]
    hum(B3 * 2, 20.4, 40, -10, "glass_rub", .06, (1, 1.0667, 1.5), low=3500); [drip(27 + 2.3 * i, -7 - .8 * i, .6 + .08 * (i * 2 % 5)) for i in range(5)]; click(34, -8)
    quiet(20, 0.45, 3)
@move("open", 1.2, (19,), "Bamboo stands, then slides apart")
def ronin_bamboo_waits():
    for i in range(9): t = .5 + 1.15 * i; ring("bamboo", 420 + 45 * (i * 3 % 7), t, -7 + .25 * i, .3, .6, True, 3000); m.strike(c("splinter", .2 * i, .3, .9, low=2800), t, -9, .3)      # shoot behind shoot
    bed("foliage", 2, 46, -3, .3, 1., low=3500); breath(4, 14, -6, 250, 1100, "grass", fall=3); still(8, 44, -13)
    cut(19, 3, 1.1, .03, (("arrow_wood", 2, W(r=.7, low=3000)),)); drum(19, -1, 62)
    for i in range(8): t = 26 + 1.25 * i; ring("bamboo", 640 - 42 * i, t, -3 - .3 * i, .35, .6, True, 3200); m.put(c("slide", 0, .5, .8, low=2200), t - .6, -8, .3); ring("bamboo", 300 + 30 * (i * 3 % 5), t + 2.8, -6 - .3 * i, .3, .7, False, 2400)      # one top after another
    grains("foliage leaves", 27, 44, 9, -7, (.8, 1.1), .9, low=3500); drip(41, -8, .7); clap(43, -9)
    quiet(19, 0.5, 4)
@move("open", 1.2, (15,), "Red spider lilies burst open")
def ronin_lilies_at_the_roadside():
    m.strike(c("sword_ring", 0, .8, .7, low=3500), .8, -6, .6); m.put(c("sword_slide", 0, 1.2, .5, low=2200), 2.5, -4, .3); m.put(c("coal", .1, .8, .7, low=1800), 5, -7, .3); brush(6, 13, -4, 1.4, .4); grains("creak_b foliage", 7, 14.6, 7, -9, (1., 1.4), 1.4, low=3000); still(0, 48, -13)
    boom(15, 2, (98, 40), .7, (("satin", 3, W(s=.3, d=.7, r=.8, low=4500)), ("sword_draw", 2, W(d=.9, r=1.15, low=5500)), ("cloth", 2, W(r=.55))), .1); drum(15, 0, 60)
    [(m.put(c(("satin", "swing_a", "page_c")[i % 3], .1, .35, 1.1 + .06 * i, low=5000), 15.8 + 1.1 * i, -5 - .4 * i, .5), m.put(tone("glass_b", B3 * 2 * (1, 1.0667, 1.5, 1.6, 2, 2.133, 1.5, 1)[i], d=1., low=4500), 16.2 + 1.2 * i, -9 - .2 * i, .9)) for i in range(8)]; hum(B3, 15, 46, -11, "bowl_sing", .2, (1, 1.0667, 1.5), low=1500)
    air(30, -4, 300, 900, 18, .4, "grass", .4); [m.put(c("page_a", .1, .5, .5, low=1800), 38 + 2.6 * i, -9 - i, .5) for i in range(3)]; drum(40, -9, 55)
    quiet(15, 0.5, 1)
@move("vault", 2., (44,), "One breath, one cut")
def ronin_one_breath_one_cut():
    m.put(c("cloth", r=.55, low=2200), .3, -4, .4); [brush(3 + 6 * i, 8 + 6 * i, -5, 1.7, .7) for i in range(3)]; [drum(2 + 10 * i, -5 - .5 * i, 55, .8) for i in range(4)]; hum(B2, 0, 38, -10, "bowl_sing", .6, (1, 1.0667), low=800); still(0, 88, -10); m.put(c("wind_howl", 1, 1.4, .8, low=1000), 31, -5, .5); clap(24, -9)      # quieter and quieter, one white breath
    cut(44, 6, .92, .02, (("bow_a", 0, W(r=.6)),), (80, 30)); drum(44, 1, 50, .8); wire(B3 * 4, 44.3, 62, -9, 1., .02, 1., 5000)      # a hair-thin line; nothing moves
    click(58, -1, .9); m.put(c("slide", 0, 1.2, .35, low=1200), 61, -1, .6); m.put(c("grind", .5, 1.2, .35, low=800), 61, -4, .5); air(68, 1, 200, 800, 24, .35, "wind_howl", .5, 1.8); voices(60, 90, -4, .4, B2, 1300, (1, 1.0667, 1.5, 2)); drum(61, -2, 46, .9)      # the picture slips
    m.strike(c("thump_a", r=.4, low=600), 80, -5, .8); air(84, -7, 400, 1200, 12, .4, "grass"); drip(88, -9, .6)
    quiet(44, 0.42, 8)
@move("vault", 1.6, (36,), "Giant shadow cuts the moon")
def ronin_the_shadow_draws_too():
    drip(.2, -2, .5); drip(6, -6, .7); hum(B2 / 1.5, 2, 35, -7, "bowl_low", .85, (1, 1.5, 1.6), low=900); still(0, 80, -11); breath(6, 24, -3, 100, 500, "wind_howl", 1.5, fall=6); voices(6, 78, -8, .4, B2, 1000, (1, 1.0667, 1.5)); [drum(10 + 8 * i, -5 + i, 48, .8) for i in range(3)]; bed("stream", 6, 30, -8, .5, .5, low=900); m.put(c("creak_a", .1, 1.3, .3, low=900), 20, -6, .5); m.put(c("sword_slide", 0, 1.2, .35, low=1600), 27, -5, .5)      # both lay the hand on the hilt
    cut(36, 6, .6, .03, (("splash_big", 3, W(r=.45, low=3500)), ("tree_hit", 1, W(r=.5, low=2000))), (68, 25)); drum(36, 3, 46, .7); air(39, 2, 1200, 160, 16, .22, "wind", .4, 1.9)
    [water(42 + 6 * i, -3 - 2 * i, .5) for i in range(3)]; bed("stream", 38, 72, -1, .3, .6, low=2000); hum(B3, 37, 72, -8, "glass_rub", .2, (1, 1.0667, 1.5), low=2200); [drip(56 + 5 * i, -6 - i, .6 + .1 * i) for i in range(4)]; click(62, -4, .75); drum(72, -7, 46, .9)
    quiet(36, 0.5, 4)
@move("hall", 1.4, tuple(range(16, 35, 3)), "Gate after gate drops into place")
def ronin_thousand_gates():
    clap(.6, -1, 900, 1.); clap(6, 0, 900, 1.); m.put(c("page_c", 0, .5, .7, low=3000), 8.6, -8, .5); still(0, 60, -13); m.strike(c("barn_door", 0, .7, .6, low=1800), 9.5, -4, .5); breath(8, 15.5, -4, 180, 1000, "wind", 1.8)
    for i, t in enumerate(range(16, 35, 3)): boom(t, 0 + .45 * i, (98 - 3 * i, 40), .45 + .04 * i, (("door_slam", 2, W(d=.6, r=.72 - .02 * i, low=2200)), ("arrow_wood", 1, W(r=.55, low=2500)), ("sword_slide", 0, W(d=.4, r=1.1 + .04 * i, low=5000))), .35, thud=-3); clap(t, -3 + .3 * i, 700 + 40 * (i % 3)); m.put(c("swing_a", r=.9, low=3500), t + .8, -6, .4)      # a post, a flash
    [m.strike(c("thump_b", r=1.2, low=1200), 14 + 1.5 * i, -8, .3) for i in range(14)]; bed("wind", 14, 40, -3, .6, .9, low=1600); cut(36.5, -4, 1., .6); click(43, -5)
    [clap(47 + .75 * i, -7 + .3 * i, 640 + 45 * i, .7) for i in range(10)]; drum(55.5, -3, 55); hum(B2, 34, 62, -10, "bowl_sing", .3, (1, 1.0667), low=900)
    quiet(16, 0.7, 1)

# ---- Starforge Artificer: anvil, bellows, steam, wire, shimmering stars, chains; notes on E, open
E3, E4 = 164.8, 329.6
def hammer(t, db, hz=620., wet=.5, long=1.): ring("anvil", hz, t, db, None, wet, True, 4600, long); m.strike(c("metal_b", 0, .7, .7, low=4500), t, db - 3, .4); m.strike(c("iron_bar", 0, .5, .8, low=3500), t, db - 4, .3)
def sparks(t0, t1, n, db): grains("fuse crackle", t0, t1, n, db, (.8, 1.2), .6, .4, 5000, .25); grains("glass_b glass_a", t0, t1, max(2, n // 3), db - 2, (1., 1.5), .6, .8, 5500, .5)
def bellow(t0, t1, db, r=.6): breath(t0, t1, db, 130, 650, "wind", 1.2, r=r); m.put(c("creak_a", .2, min(1.2, (t1 - t0) / 24), .5, low=1600), t0 + 1, db - 6, .3)
def stars(t0, t1, n, db): shimmer(E4 * 2, t0, t1, n, db, "open", .9, 0)
def ping(hz, t, db, d=1.4): m.put(tone("glass_a", hz, d=d, low=5500), t, db, .9); ring("anvil", hz, t, db - 5, 1., .8, False, 4500)
@move("hall", 1.1, (13,), "Hammer blow throws star sparks")
def artificer_struck_while_hot():
    bed("fire_bush", 0, 13, -4, .7, .8, low=3000); m.strike(c("metal_a", 0, .4, .8, low=3500), .8, -7, .4); hum(E4, 2, 12.6, -8, "bowl_sing", .95, (1, 1.5), low=2500); beat("glass_rub", 3, 13, -9, 4, 1.2, 4000, .9, .5, 10); air(11.6, -2, 250, 1100, 7, .85)
    boom(13, 2, (106, 40), .7, (("metal_b", 2, W(r=.6, low=4200)), ("gate", 0, W(d=.9, r=.8, low=3000)), ("fire_hit", 1, W(r=.8, low=3500))), .06); hammer(13, 3, 560)
    air(16, -1, 1800, 500, 11, .22, "torch", .35, 1.5); sparks(14, 34, 22, -5); [m.put(tone("glass_b", E4 * 2 * q, d=.7, low=5000), 20 + 1.4 * i, -9 - .4 * i, .8) for i, q in enumerate((1, 1.5, 1.25, 2, 1.5, 2.25))]; hammer(29, -10, 760, .7); stars(22, 40, 6, -14)      # they bounce once
@move("hall", 1.1, (15, 17, 19, 21), "Horseshoes ring and clamp shut")
def artificer_lucky_iron():
    m.strike(c("chain_a", 0, .4, 1.2, low=5000), .4, -8, .4); ping(E4 * 2, 2, -5); [beat("swing_slow", 5 + 1.2 * i, 14 + 1.6 * i, -4, 5 + .6 * i, 1., 3000, .7, .3) for i in range(4)]; bed("fire_bush", 0, 14, -9, .6, .8, low=2500)
    for i, t in enumerate((15, 17, 19, 21)): boom(t, .8 + .3 * i, (116 - 5 * i, 46), .4, (("metal_a", 1, W(r=.6 - .03 * i, low=3000)), ("iron_bar", 2, W(r=.7 - .03 * i, low=3200))), .4, thud=-3); ring("anvil", E4 * 2 * (1, 1.125, 1.25, 1.5)[i], t, 1, 1.4, .6, True, 2400)
    [m.strike(c("metal_a", 0, .4, 1. + .05 * i, low=3600), 23.4 + 1.5 * i, -5 - .4 * i, .5) for i in range(4)]; [ping(E4 * 2 * (1, 1.25, 1.5, 2)[i], 25 + 1.5 * i, -10, 1.6) for i in range(4)]      # up again, and shut
    m.put(c("steam", .3, 1., .7, low=3000), 31, -9, .4); [m.strike(c("nuts", .6 * i, .5, .7, low=3500), 36 + 1.6 * i, -8 - i, .4) for i in range(4)]; stars(20, 42, 6, -14)
@move("cave", 1.3, (18,), "Star metal hisses in the trough")
def artificer_the_quenching_trough():
    m.strike(c("door_slam", r=.6, low=1800), 1, -1, .4); water(1.6, -5, .8, False); m.put(c("stream", 1, 1., .7, low=1800), 2, -6, .4); stars(2, 16, 5, -12); [m.strike(c("chain_c", .1 * i, .4, .7, low=3000), 8 + 2.6 * i, -7, .4) for i in range(3)]; hum(E4, 6, 17.4, -7, "bowl_sing", .95, (1, 1.5), low=2500)
    boom(18, 5, (88, 34), .8, (("splash", 3, W(r=.55, low=3800)), ("steam", 0, W(s=.6, d=.35, r=.7, low=3800)), ("metal_b", 0, W(r=.45, low=3000))), .08); air(20, -4, 1900, 500, 30, .1, "steam", .4, 2.2, r=.6); bed("steam", 19, 46, -4, .15, .5, low=3000)
    bed("boil", 18, 48, -10, .2, .6, low=1800); rise_("bowl_sing", E4 * 1.5, E3, 19, 32, -11, (1,), 2200, .5); [m.put(c("drop", r=.8 + .1 * (i * 3 % 5), low=4000), 32 + 1.9 * i, -8 - .3 * i, .8) for i in range(9)]; stars(30, 56, 9, -12); water(47, -8, .9, False); ping(E3 * 2, 50, -4, 2.2)      # it comes out dark blue
@move("hall", 1.3, (14,), "A wire of starlight sings")
def artificer_drawn_wire():
    m.strike(c("metal_b", 0, .8, .5, low=2800), .8, -5, .5); bed("fire_bush", 0, 13, -8, .7, .7, low=2200); m.put(c("creak_a", .1, .9, .5, low=2000), 4, -5, .3); wire(E3, 3, 14, -6, .55, .95, .4, 3000); breath(4, 13.4, -6, 200, 1000)
    boom(14, 2, (112, 44), .6, (("sword_ring", 2, W(r=.8, low=5000)), ("arrow_c", 2, W(r=.6)), ("metal_a", 1, W(r=.6, low=4000))), .08); pluck(E3 * 2, 14, 2, 2., 1.2, 1., .6, True); wire(E4, 14, 42, -1, 1.12, .06, .7, 4500); wire(E4 * 1.5, 14.4, 40, -7, 1.12, .1, .8, 4500); air(16.5, -2, 2200, 500, 10, .2)
    pluck(E3, 24, 0, 2.2, 1.04, .9, .7); [ping(E4 * 2 * q, 25.5 + 1.7 * i, -8 - .4 * i, 1.2) for i, q in enumerate((1, 1.125, 1.5, 1.125 * 1.5, 2, 2.25))]      # plucked once, a star at each knot
    m.strike(c("bow_a", r=.9, low=4500), 39, -4, .5); [m.strike(c("metal_a", 0, .3, 1.2 + .08 * i, low=5000), 40 + .9 * i, -8 - .5 * i, .6) for i in range(6)]
@move("hall", 1.3, (15,), "Copper dome folds shut")
def artificer_pocket_observatory():
    m.strike(c("metal_b", 0, .5, .6, low=3000), .8, -4, .4); m.strike(c("thump_b", r=.9, low=1500), 3, -4, .3); [(m.strike(c(("metal_a", "metal_b")[i % 2], 0, .5, .5 + .05 * i, low=3500), 4.5 + 1.4 * i, -5 + .3 * i, .5), m.put(c("hinge", .1 * i, .35, .9, low=3000), 4 + 1.4 * i, -9, .4)) for i in range(7)]; beat("clock_wind", 3, 15, -4, 8, .8, 3000, .7)
    boom(15, 2, (90, 38), .9, (("gate", 3, W(d=1.6, r=.6, low=2800)), ("gong", 0, W(d=3, r=1.1, low=2600)), ("metal_b", 0, W(r=.45, low=2800))), .1, wet=.5); hammer(15, -3, 410, .7, 1.3)
    [m.strike(c("nuts", .4 * i, .2, .8, low=3500), 18 + .9 * i, -9, .4) for i in range(5)]; m.put(c("clock_wind", .3, 1.6, .7, low=2600), 21, -4, .4); m.put(c("grind", 1, 1., .7, low=1500), 21, -8, .4); m.strike(c("switch", 0, .4, .8, low=3500), 31, -4, .5)      # the slot opens, the telescope turns
    notes_("bowl_high", E4, (1, 1.5, 2, 2.25, 1.5, 1), 22, 4.4, -8, .3, 2.4, 4200); stars(20, 52, 12, -12); voices(18, 50, -12, .4, E3, 1800, (1, 1.5, 2)); [m.strike(c("metal_a", 0, .4, .8 - .05 * i, low=3200), 50 + 1.1 * i, -7 - .4 * i, .5) for i in range(6)]
@move("open", 1., (9,), "Giant bellows blast them forward")
def artificer_bellows_jump():
    bellow(0, 8, 2, .7); m.put(c("creak_c", 0, .5, .5, low=1800), 0, -4, .3); beat("satin", 1, 8, -8, 6, .5, 2000, .8)
    boom(9, 3, (92, 32), .9, (("door_slam", 2, W(d=.8, r=.6, low=2000)), ("fire_whoosh", 4, W(r=.6, low=3500)), ("cloth", 3, W(r=.4)), ("fire_hit", 1, W(r=.6, low=3000))), .1); air(13, 4, 1600, 280, 24, .2, "torch", .35, 2.); air(13, 1, 900, 200, 22, .25, "wind", .35, 1.7)
    beat("satin", 11, 25, -5, 12, 1., 4000, .3); stars(11, 32, 10, -11); hum(E4, 9, 28, -9, "bowl_sing", .2, (1, 1.5), low=2500); m.strike(c("thump_a", r=.75, low=1500), 26, -2, .3); m.put(c("slide", 0, 1.1, .8, low=2800), 26.4, -4, .3); m.put(c("coal", .2, .8, .8, low=2800), 27, -6, .3)      # on one knee
@move("cave", 1.2, (19,), "Giant tongs crush and twist")
def artificer_big_tongs():
    [m.strike(c("pruner" if i else "pruner_b", r=.9, low=4500), .8 + 2.4 * i, -4, .4) for i in range(2)]; [(m.strike(c("scissors", 0, .5, .4, low=2200), 7 + 3 * i, -4, .6), m.strike(c("gate", 0, .8, .55, low=1800), 7 + 3 * i, -4, .6)) for i in range(2)]; m.put(c("hinge", 0, 1.2, .4, low=1600), 12, -3, .5); air(18, -1, 700, 130, 10, .88)      # something very large snaps too
    boom(19, 4, (78, 29), 1.1, (("gate", 3, W(d=1.8, r=.45, low=2600)), ("tree_hit", 1, W(r=.5, low=2200)), ("metal_b", 1, W(r=.4, low=2800)), ("stones", 0, W(d=1.2, r=.6, low=2500))), .08); hammer(19, 0, 330, .6, 1.3)
    m.put(c("creak_a", 0, 1.2, .3, low=1200), 23, -2, .4); m.put(c("grind", .5, 1.3, .5, low=1600), 24, -1, .3); bed("fire_bush", 20, 42, -3, .4, .7, low=2600); rise_("bowl_sing", E3, E3 * 2, 22, 33, -6, (1, 1.5), 2200, .4)      # pressed
    m.strike(c("hinge", 0, 1., .55, low=2600), 34, -3, .5); sparks(34, 46, 14, -5); hammer(34, -4, 520, .5); m.strike(c("gate", 0, 1., .6, low=2000), 42, -6, .5); [m.strike(c("chain_c", .1, .4, .6 + .1 * i, low=3000), 44 + 2 * i, -9, .4) for i in range(3)]
@move("vault", 1.8, (26, 38, 52), "Three blows, a star is born")
def artificer_a_star_on_the_anvil():
    [m.put(c(("sword_slide", "arrow_c", "page_a")[i % 3], .05, .5, .7 + .05 * i, low=4000), .3 + 1.9 * i, -7, .5) for i in range(8)]; [m.put(tone("glass_b", E4 * 2 * q, d=1.2, low=5000), 1 + 1.9 * i, -10, .9) for i, q in enumerate((1, 1.125, 1.5, 2, 1.5, 2.25, 2, 3))]; voices(0, 60, -9, .5, E3, 2000, (1, 1.5, 2, 2.25)); hum(E3 / 2, 0, 51, -7, "bowl_low", .9, (1, 1.5, 2), low=1200)      # the workshop drawing
    m.strike(c("gate", 0, 1.6, .4, low=1600), 16, -3, .6); m.strike(c("thump_a", r=.45, low=800), 16, -1, .5); bed("fire_bush", 16, 52, -5, .6, .6, low=2200); beat("torch", 18, 50, -5, 1.6, .6, 1800, .7, .4, 3.); air(24.6, -1, 200, 900, 9, .88)
    boom(26, 1.5, (86, 32), 1., (("gate", 1, W(d=1.4, r=.6, low=2800)), ("fire_hit", 1, W(r=.6, low=2800)), ("metal_b", 1, W(r=.5, low=3200))), .1); hammer(26, 2, 440, .7, 1.4); sparks(27, 36, 9, -7); air(36.8, 0, 220, 1000, 8, .88)
    boom(38, 1.8, (80, 30), 1.1, (("gate", 1, W(d=1.4, r=.55, low=2800)), ("fire_hit", 2, W(r=.55, low=2800)), ("metal_b", 1, W(r=.45, low=3200))), .1); hammer(38, 1, 392, .7, 1.4); air(41, 0, 1500, 300, 14, .2, "torch", .4, 1.8); sparks(39, 47, 14, -6); back("glass_a", 51.2, -5, .6, r=.6); breath(45, 51.2, -2, 1800, 200, "wind", 2.5)      # it draws in
    boom(52, 8, (60, 22), 2.2, (("thunder_a", 2, W(d=3, r=.6, low=3000)), ("fire_whoosh", 3, W(r=.4, low=3200)), ("gong", -2, W(d=4, r=.65, low=2600)), ("fire_hit", 2, W(r=.4, low=2600))), .03, wet=.55); hammer(52, 3, 330, .9, 1.8)
    air(57, -2, 1400, 170, 40, .18, "torch", .4, 2.); voices(52, 98, -15, .25, E3, 2600, (1, 1.25, 1.5, 2)); hum(E4, 52, 92, -9, "glass_rub", .15, (1, 1.25, 1.5), low=3200); notes_("bowl_high", E4, (2.5, 2.25, 2, 1.5, 1.25, 1.125, 1), 60, 4.6, -7, .4, 2.6, 4200); stars(56, 100, 22, -10); sparks(54, 80, 16, -9)
@move("open", 1.6, (30,), "Bull of stars charges")
def artificer_the_bull_steps_down():
    [(m.strike(c("nuts", .4 * i, .25, .9, low=4000), .4 + 1.7 * i, -8, .4), ping(E4 * 2 * (1, 1.5, 1.125, 2, 1.25, 2.25, 1.5)[i], 1.4 + 1.7 * i, -6, 1.5)) for i in range(7)]; [wire(E4 * (1, 1.125, 1.5)[i], 9 + 2.4 * i, 20 + 2.4 * i, -10, 1., .3, .7, 3000) for i in range(3)]; hum(E3 / 1.5, 8, 29, -7, "bowl_low", .9, (1, 1.5), low=1000)      # rivets, then lines between them
    m.strike(c("thump_a", r=.5, low=1000), 17, -2, .4); m.strike(c("metal_b", 0, .6, .5, low=2200), 17, -5, .4); m.put(c("tiger", 0, 1.6, .5, low=1500), 18.6, -4, .5); [m.put(c("coal", .2, .7, .6, low=1800), 22.5 + 2.6 * i, -3, .3) for i in range(2)]; breath(24, 29.4, -2, 150, 900)      # it scrapes
    boom(30, 5, (76, 29), 1.2, (("tiger", 1, W(r=.45, low=1800)), ("tree_hit", 2, W(r=.5, low=2200)), ("thunder_a", 1, W(d=2, r=.7, low=2200)), ("metal_b", 0, W(r=.45, low=2500))), .08)
    for i in range(14): m.strike(c(("thump_a", "thump_b")[i % 2], r=.6 + .05 * (i % 2), low=1300), 32.2 + 1.7 * i + (0, -.3)[i % 2], -.5 - .15 * i, .3); (i % 3 == 0) and m.put(tone("glass_b", E4 * 2 * (1, 1.5, 1.125, 2, 1.5)[i // 3], d=.8, low=5000), 32.2 + 1.7 * i, -9, .8)
    bed("gallop", 32, 58, 1, .4, .7, low=2000); rumble(30, 58, 0, .4, .7); air(38, 0, 250, 1100, 26, .4, "wind", .35, 1.7); air(58, -1, 400, 1500, 12, .4, "torch", .4); [ping(E4 * 2 * q, 60 + 2.6 * i, -6 - .7 * i, 1.8) for i, q in enumerate((2.25, 2, 1.5, 1.25, 1.125, 1, .75))]; stars(58, 84, 9, -12)
@move("cave", 1.6, (28,), "Liquid night pours into a star")
def artificer_pour_the_night():
    [m.strike(c(("chain_b", "chain_c", "chain_a")[i % 3], .1, .6, .55 + .03 * i, low=3500), .8 + 1.5 * i, -3 - .2 * i, .4) for i in range(7)]; m.put(c("hinge", .1, 1., .4, low=1500), 11, -4, .5); beat("chain_b", 10, 26, -8, 1.8, .5, 2200, .5); bed("fire_bush", 6, 28, -4, .8, .6, low=2000); m.put(c("creak_a", 0, 1.4, .3, low=1100), 18, -3, .4); hum(E3 / 1.5, 4, 27.4, -7, "bowl_sing", .95, (1, 1.5, 2), low=1200); breath(18, 27.3, -3, 120, 600, "stream", 1.8)      # it tips
    boom(28, 4, (70, 27), 1.4, (("splash_big", 4, W(r=.38, low=2200)), ("fire_hit", 2, W(r=.45, low=2600)), ("steam", 0, W(r=.5, low=2500)), ("gong", 0, W(d=3.5, r=.6, low=1800))), .07, wet=.45)
    lava(28, 60, 1, .3, 14); bed("stream", 29, 54, 0, .3, .45, low=1600); air(35, 0, 900, 220, 26, .25, "torch", .4, 1.8); stars(30, 60, 14, -9); voices(28, 78, -6, .5, E3, 1800, (1, 1.5, 2))
    rise_("bowl_sing", E3, E4, 40, 55.6, -5, (1, 1.5), 2400, .5); hammer(56, -1, E4, .9, 2.); ring("temple", E3, 56, 0, 4., 1., False, 3500, 1.2); ping(E4 * 2, 56, -3, 2.4)      # it sets, and rings
    [m.put(c("blop_b", r=.5 + .06 * i, low=1800), 60 + 4 * i, -7 - i, .6) for i in range(4)]; m.strike(c("ice_break", r=.6, low=3800), 71, -4, .5); m.strike(c("shatter", r=.6, low=4500), 72, -4, .5); grains("glass_b glass_a coal", 72, 90, 9, -9, (.8, 1.3), .7, low=5000)

# ---- The harpooner's ordinary throw (same format as bow_raven_draw / bow_raven_loose)
@move("small", .3, (), "Harpoon is raised")
def harpoon_draw(): links(.8, 14, 6, -6, .7, .12, 3000); m.put(c("creak_c", 0, .9, .7, low=3000), 0, -3, .15); reel(3, 14, -8, 8, 14, .7); breath(2, 16, -6, 160, 700, "stream"); bed("deep", 0, 20, -8, .7, .8, low=800); hum(G2, 2, 18, -10, "bowl_low", .9, (1, 1.2), low=1500); bubble(1, 14, 3, -10)
@move("cave", .8, (1,), "Harpoon flies")
def harpoon_loose(): boom(1, 1, (112, 44), .45, (("splash", 2, W(r=.75, low=4500)), ("bow_b", 2, W(r=.6)), ("chain_c", 0, W(d=.5, r=.85, low=4500))), 1, thud=-5); m.put(c("arrow_c", r=.6), 1.3, -1, .4); air(3.8, -2, 500, 1300, 9, .3, "stream", .4); beat("chain_b", 2, 13, -4, 16, .9, 4500, .3, .3, 11); reel(3, 13, -9, 18, 12); bubble(4, 16, 4, -10); bed("deep", 1, 16, -9, .3, .8, low=900)
