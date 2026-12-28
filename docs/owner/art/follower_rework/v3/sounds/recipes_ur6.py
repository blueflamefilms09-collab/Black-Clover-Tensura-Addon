# The 60 attacks of the six UR kits (order and ticks of kits_ur6.md). Read by make_sounds_ur6.py. All times in ticks; db is relative.
# Every follower has a family of its own: thick oily dragonfire, winches, old wood and iron, rattling scales, a far dragon / wide winds, marble, lyre, rain, sails, a cloud's voice / sap, leaves, young wood, drops, small birds, an owl, a warm choir /
# bow wood and string, silver bells, bat wings, a big cat, a well crank, heavy cloth / stone steps, bronze knocks, sand and ash, chains, masonry, one huge syllable / glass chimes, music box, barrel organ, fireworks, carousel horses, satin, a fanfare.
# Where the table gives a first and a last landing ("18 to 26"), the blows in between are spread evenly over the things that land: five teeth, seven columns, five jars, six bats, four masks. All little melodies are made up here.
W = lambda **k: k
TICKS = dict(templar_the_shoulder_bites_first=44, templar_the_breath_in_the_box=54, templar_trap_for_something_bigger=58, templar_roll_call_of_the_order=64, templar_along_the_backbone=40, templar_one_barrel_of_dragon_oil=52, templar_the_string_breaks=46, templar_last_dragons_fall=110, templar_bolt_for_a_dragon=84, templar_every_scale_they_ever_took=80,
    archon_one_column_then_the_next=56, archon_it_rains_upwards=62, archon_storm_kept_in_jars=48, archon_rainbow_out_of_turn=38, archon_wool_of_the_golden_ram=60, archon_a_windmill_no_hill=64, archon_the_lyre_plays_itself=56, archon_eye_of_the_tempest=112, archon_serpent_made_of_weather=86, archon_old_north_wind=80,
    oracle_two_leaves_open=58, oracle_an_apple_each=52, oracle_maple_keys=50, oracle_fairy_ring_after_rain=64, oracle_beanstalk_in_a_hurry=50, oracle_one_leaf_carries=38, oracle_under_the_willow=64, oracle_garden_without_winter=116, oracle_something_hungry_grows_here=84, oracle_the_owl_already_knows=86,
    huntress_put_out_the_lanterns=46, huntress_a_bat_for_every_hat=46, huntress_snare_with_silver_bells=58, huntress_a_black_cat_crosses=38, huntress_hunters_blind=56, huntress_moon_in_the_well=62, huntress_twelve_arrows_at_midnight=54, huntress_night_without_moon=108, huntress_pull_down_the_sky=86, huntress_the_moon_swings_low=78,
    titan_the_hand_says_no=46, titan_ram_for_the_gate=54, titan_one_foot_of_the_colossus=52, titan_hourglass_of_ash=66, titan_drawbridge_up=58, titan_a_statue_falls_over=50, titan_masks_of_the_old_theatre=52, titan_the_walls_remember=114, titan_the_aqueduct_comes_down=88, titan_the_buried_head_speaks=84,
    lancer_twelve_paces_of_crystal=42, lancer_swan_in_a_paper_crown=40, lancer_handful_of_sugar_stars=44, lancer_the_music_box_opens=62, lancer_kaleidoscope=60, lancer_firework_with_a_heart=54, lancer_first_prize_for_everyone=54, lancer_comet_charge=104, lancer_the_chandelier_comes_down=86, lancer_last_ride_of_the_carousel=88)
BIG = ("templar_last_dragons_fall", "archon_eye_of_the_tempest", "oracle_garden_without_winter", "huntress_night_without_moon", "titan_the_walls_remember", "lancer_comet_charge")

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
def whistle(t, db, pts, d, wet=.7): n = int(d * SR); f = np.interp(np.linspace(0, 1, n), [p[0] for p in pts], [p[1] for p in pts]); ph = 2 * np.pi * np.cumsum(f * (1 + .003 * wander(n, 12))) / SR; m.put(ends(np.sin(ph) + .12 * np.sin(2 * ph) + .05 * lp(hp(rng.standard_normal(n), 900), 3000), .03, .06), t, db, wet)
def wire(hz, t0, t1, db, bend=1., peak=.15, wet=.6, low=4500):
    """a wire under tension that sings: many thin overtones, each beating a little against itself"""
    n = int((t1 - t0) / 20 * SR); s = np.arange(n) / SR; ph = 2 * np.pi * np.cumsum(hz * np.linspace(bend, 1, n) ** 1.) / SR; x = sum((np.sin(h * ph) + .8 * np.sin(h * 1.0018 * ph + h)) * h ** -1.1 * (1 + .5 * np.sin(2 * np.pi * (.6 + .37 * h) * s)) for h in (1, 2, 3, 4, 5, 7, 9) if h * hz < 7000); m.put(ends(lp(x, low), .01, .1) * curve(n, (0, .1), (peak, 1), (1, 0)), t0, db, wet)

# ---- new here, made by calculation
KINDS.update(silver=((1, 1, .55), (1.004, .5, .5), (2.74, .4, .25), (5.2, .15, .1)), bronze=((.5, .6, 1.3), (1, 1, .9), (1.48, .7, .7), (2.1, .55, .5), (2.74, .4, .32), (3.9, .22, .18), (5.2, .1, .1)),
    marble=((1, 1, .06), (1.83, .6, .045), (2.9, .4, .03), (4.4, .2, .018)), chime=((1, 1, 1.), (1.003, .6, .9), (2.32, .35, .4), (4.25, .18, .2), (6.6, .07, .1)), comb=((1, 1, .6), (2, .15, .35), (6.27, .16, .07)), kernel=((1, 1, .05), (2.3, .5, .03), (3.7, .25, .015)))
def glide(n, pts, k=.06):
    """a pitch that slides from place to place: pts = (share of the length, hz)"""
    f = np.exp(np.interp(np.linspace(0, 1, n), [p[0] for p in pts], np.log([p[1] for p in pts]))); w = np.hanning(int(k * SR)); return np.convolve(np.pad(f, len(w) // 2, mode="edge"), w / w.sum(), "same")[len(w) // 2:][:n]
def dragon(t, db, pts, d, wet=1., low=2200, rough=.5, at="start"):
    """the cry of a dragon, built from nothing: a long throat (overtones under two moving hollows), a second, broken voice an octave below and breath in it"""
    n = int(d * SR); s = np.arange(n) / SR; f = glide(n, pts); ph = 2 * np.pi * np.cumsum(f * (1 + .012 * np.sin(2 * np.pi * 6.1 * s) + .015 * wander(n, 28))) / SR; a, b = 420 + .7 * f, 1150 + 1.1 * f
    x = sum(np.sin(h * ph + .6 * h * h) * h ** -.6 * (np.exp(-.5 * ((h * f - a) / 210) ** 2) + .5 * np.exp(-.5 * ((h * f - b) / 330) ** 2) + .12) for h in range(1, 15)); x *= 1 + rough * np.sin(ph / 2 + .8 * wander(n, 40))
    y = sweep(rng.standard_normal(n), tuple((u, 3 * q) for u, q in pts), 1.6); x = np.tanh(1.2 * x / np.sqrt((x ** 2).mean()) * .5) + .3 * y / np.sqrt((y ** 2).mean()) * .4; m.put(ends(lp(x, low), .05, .2) * curve(n, (0, 0), (.12, .8), (.4, 1), (.7, .7), (1, 0)), t, db, wet, at)
def say(t, db, hz, d, mouth, bend=((0, 1), (1, 1)), wet=.9, n=3, low=2400, peak=.2, at="start", spread=.005, hit=False):
    """one sung or spoken vowel of a very large mouth: mouth = (share, first hollow, second hollow, how open)"""
    L = int(d * SR); s = np.arange(L) / SR; u = np.linspace(0, 1, L); f = hz * np.interp(u, [p[0] for p in bend], [p[1] for p in bend]); a, b, o = (np.interp(u, [p[0] for p in mouth], [p[i] for p in mouth]) for i in (1, 2, 3)); y = np.zeros(L)
    for v in range(n):
        ph = 2 * np.pi * np.cumsum(f * (1 + rng.uniform(-spread, spread) + .004 * np.sin(2 * np.pi * rng.uniform(4, 5) * s + 6 * rng.random()) + .003 * wander(L, 7))) / SR
        for h in range(1, int(min(low, 2400) / hz) + 1): F = h * f; y += np.sin(h * ph + h * h + 2 * v) * h ** -.45 * (np.exp(-.5 * ((F - a) / (70 + .12 * a)) ** 2) + .55 * o * np.exp(-.5 * ((F - b) / (90 + .1 * b)) ** 2) + .25 * np.exp(-(F / 260) ** 2) + .03 * o)
    y += .05 * np.abs(y).max() * sweep(rng.standard_normal(L), tuple((p[0], p[2]) for p in mouth), 1.5); m.put(ends(lp(y, low), .05, .25) * curve(L, (0, .05), (peak, 1), (peak + (1 - peak) * .65, .55), (1, 0)) * np.exp(-4.5 * u * hit), t, db, wet, at, hit)      # a struck voice (hit) fades from the start
OOH, AAH, OHM = ((0, 330, 700, .3), (.5, 380, 780, .5), (1, 300, 650, .2)), ((0, 420, 900, .4), (.35, 680, 1100, 1), (1, 450, 850, .3)), ((0, 330, 650, .3), (.12, 560, 900, 1), (.55, 440, 760, .8), (1, 260, 600, .05))
def warm(hz, t0, t1, db, notes=(1, 1.25, 1.5, 2), peak=.5, vowel=OOH, wet=.8, low=2000, n=2): [say(t0, db - 1.2 * k, hz * q, (t1 - t0) / 20, vowel, wet=wet, n=n, low=low, peak=peak) for k, q in enumerate(notes)]      # a calm warm choir pad, one part for each note
def sand(t0, t1, db, peak=.3, lo=1500, hi=5200, wet=.25):
    """sand or dry ash that trickles: thousands of grains, now thicker, now thinner"""
    n = int((t1 - t0) / 20 * SR); x = gainfft(rng.standard_normal(n), lambda h: 1 / (1 + (lo / np.maximum(h, 1)) ** 4) / (1 + (h / hi) ** 6)); g = np.abs(wander(n, 420)) ** 1.8 * (.6 + .4 * np.abs(wander(n, 9))); m.put(ends(x * g, .02, .05) * curve(n, (0, 0), (peak, 1), (1, 0)) ** 1.2, t0, db, wet)
def brass(hz, t, d, db, wet=.6, low=4200, hit=False):
    """a bright small trumpet: the louder, the more overtones"""
    n = int(d * SR); s = np.arange(n) / SR; a = curve(n, (0, 0), (min(.4, .035 / d), 1), (.35, .8), (.8, .7), (1, 0)); ph = 2 * np.pi * np.cumsum(hz * (1 - .02 * np.exp(-s / .02) + .004 * np.sin(2 * np.pi * 5.5 * s) * np.minimum(1, s * 4))) / SR; m.put(ends(lp(sum(np.sin(h * ph + .3 * h) * h ** -.75 * a ** (1 + .3 * h) for h in range(1, 13) if h * hz < 8000), low), .004, .04), t, db, wet, hit=hit)
def organ(hz, t, d, db, wet=.5, low=4200):
    """a barrel organ: a stopped pipe, its octave, a little puff of air at the start, the wind not quite steady"""
    n = int(d * SR); s = np.arange(n) / SR; ph = 2 * np.pi * np.cumsum(hz * (1 + .003 * np.sin(2 * np.pi * 6.3 * s + hz) + .002 * wander(n, 6))) / SR; x = sum(a * np.sin(h * ph + h) for h, a in ((1, 1), (2, .5), (3, .35), (4, .3), (5, .1), (6, .12), (8, .1))) + .4 * np.sin(2.006 * ph); c_ = lp(hp(rng.standard_normal(n), hz * 1.6), hz * 5) * np.exp(-s / .018); m.put(ends(lp(x + 1.2 * c_, low), .012, .05), t, db, wet)
def owl(t, db, hz=310., wet=1.1):
    """an owl: one call, a wait, two short ones and a long one that trembles"""
    for a, d, q in ((0, .34, 1), (11, .13, .97), (14.4, .13, 1), (18, .55, .98)): n = int(d * SR); s = np.arange(n) / SR; f = hz * q * (1 + .05 * np.sin(np.pi * np.minimum(1, s / d)) + (.018 * np.sin(2 * np.pi * 13 * s) if d > .5 else 0)); ph = 2 * np.pi * np.cumsum(f) / SR; m.put(ends(np.sin(ph) + .18 * np.sin(2 * ph + 1) + .06 * np.sin(3 * ph) + .06 * lp(hp(rng.standard_normal(n), 250), 900), .05, .09), t + a, db - (2 if d < .2 else 0), wet)
def purr(t0, t1, db, hz=24, wet=.3): n = int((t1 - t0) / 20 * SR); s = np.arange(n) / SR; x = loop("tiger", (t1 - t0) / 20, .42); m.put(lp(x, 900) * (.1 + np.maximum(0, np.sin(2 * np.pi * np.cumsum(hz * (1 + .06 * wander(n, 4))) / SR)) ** 2) * curve(n, (0, 0), (.3, 1), (.7, .8), (1, 0)), t0, db, wet)
def sparkle(t0, t1, n, db, low=5200, wet=.4, dense=.7):
    """crackling stars: dry little snaps, no two alike"""
    for u in np.sort(rng.random(n)) ** (1 / dense): d = rng.uniform(.006, .02); k = int(.09 * SR); s = np.arange(k) / SR; x = lp(hp(rng.standard_normal(k), rng.uniform(900, 2200)), low) * np.exp(-s / d); m.put(ends(x, .0008, .01), t0 + (t1 - t0) * u, db - 6 * rng.random(), wet)
def lyre(hz, qs, t, db, dt=.45, d=2., hit=False, wet=.7): [pluck(hz * q, t + dt * i, db - .5 * i, d, 1.01, 1.15, wet, hit) for i, q in enumerate(qs)]
def tune(play, hz, qs, ts, db, fall=0., **k): [play(hz * q, t, db - fall * i, **k) for i, (q, t) in enumerate(zip(qs, ts))]
chime = lambda hz, t, db, **k: ring("chime", hz, t, db, **W(hit=False, wet=.8) | k)
comb = lambda hz, t, db, **k: ring("comb", hz, t, db, **W(hit=False, wet=.45, low=6500) | k)
def cloth(t, db, r=.4, low=2500, wet=.35): m.strike(c("cloth", r=r, low=low), t, db, wet)
def links(t0, t1, n, db, r=.6, dr=0., low=3500): [m.strike(c(("chain_a", "chain_b", "chain_c")[i % 3], .15 * (i % 4), .4, r + dr * i / n + .05 * (i % 2), low=low), t0 + (t1 - t0) * i / n, db - .3 * (i % 3), .35) for i in range(n)]
def birdsong(t0, t1, db, r=1., low=7500): bed("birds", t0, t1, db, .4, r, low=low, wet=.6)

# ---- Dragonbane Templar: thick oily dragonfire, winches, old wood and iron, rattling scales, a far dragon; notes on D
D2, D3 = 73.4, 146.8
def oil(t0, t1, db, peak=.3, r=.55): bed("fire_bush", t0, t1, db, peak, r, low=2600); bed("mud", t0, t1, db - 4, peak, .6, low=1300); bed("torch", t0, t1, db - 5, peak, .55, low=1900)
def gush(t, db, d=16, hi=1200, pk=.25): air(t, db, 220, hi, d, pk, "fire_bush", .4, 2., .7); m.put(c("fire_whoosh", 0, 1.6, .55, low=2400), t - 2, db - 3, .4)
def winch(t0, t1, n, db, bend=1.4, r=.6): [(m.strike(c("switch", 0, .3, r + .03 * (i % 3), low=3800), t0 + (t1 - t0) * (i / n) ** (1 / bend), db - .5 * (i % 2), .3), i % 3 == 0 and m.put(c("creak_a", .3 * (i % 5), .5, .5 + .02 * i, low=1800), t0 + (t1 - t0) * (i / n) ** (1 / bend), db - 3, .35)) for i in range(n)]
def scales(t0, t1, n, db, r=(.5, .95), dense=1.): grains("nuts brick ice_rock chain_a metal_a", t0, t1, n, db, r, dense, .3, 3600, .16)
def old_oath(t0, t1, db, hz=D2, peak=.5): warm(hz, t0, t1, db, (1, 1.5, 2), peak, OOH, .8, 1300)
@move("open", 1.2, (15,), "Green dragon head bites shut")
def templar_the_shoulder_bites_first():
    m.strike(c("mud", 0, .6, .6, low=1500), .8, -4, .4);     m.put(c("blop_b", 0, .5, .5, low=1600), 0, -6, .4); m.put(c("maw", 0, 1.2, .8, low=1400), 0, -5, .3); scales(3, 13, 16, -8, dense=1.4); m.put(c("creak_a", .2, .9, .42, low=1500), 4, -4, .4); m.put(c("bison_a", 0, .9, .75, low=1300), 5, -4, .5); breath(6, 14.4, -1, 150, 900, "maw", 1.8)
    boom(15, 4, (92, 34), .8, (("barn_door", 3, W(r=.55, low=3000)), ("ice_rock", 1, W(r=.5, low=3500)), ("tiger", 1, W(r=.5, low=1800)), ("arrow_wood", 1, W(r=.55, low=3500))), .1); gush(17, 1, 16); [m.strike(c("ice_rock", r=.6 + .06 * i, low=3200), 15.7 + .7 * i, -5 - i, .3) for i in range(3)]      # the teeth cross
    oil(15, 36, -4, .15); m.put(c("bison_b", .1, 1., .65, low=1200), 25, -5, .5); m.put(c("blop", 0, .5, .55, low=1700), 29, -5, .4); scales(33, 42, 9, -10, dense=.7); m.put(c("maw", 1, .8, .9, low=1200), 38, -7, .4)
@move("cave", 1.2, (18,), "Iron-bound chest roars dragonfire")
def templar_the_breath_in_the_box():
    m.strike(c("door_slam", r=.6, low=2200), .8, 0, .3); links(1, 3, 2, -6, .6); [m.strike(c(("thump_a", "barn_door", "gate")[i % 3], 0, .5, .75, low=2200), 5 + 2.2 * i, -6 + i, .3) for i in range(5)]; m.put(c("maw", 2, 1.4, .8, low=900), 3, -4, .4); winch(12.5, 15.4, 4, -4, 1., .75); breath(9, 17.4, -3, 120, 700, "fire_bush", 2.)      # it rattles; one turn of a big key
    boom(18, 4, (84, 32), 1., (("barn_door", 2, W(r=.6, low=3000)), ("fire_hit", 4, W(r=.55, low=2800)), ("tiger", 1, W(d=1.3, r=.42, low=1500))), .08, wet=.45); dragon(18.5, -3, ((0, 130), (.2, 250), (.6, 210), (1, 92)), 1.3, .7, 1700)
    air(24, 3, 200, 1100, 26, .25, "fire_bush", .4, 2.1, .65, f3=260); oil(18, 46, 0, .25); m.put(c("grind", .4, 1.2, .8, low=1500), 21, -5, .3); m.strike(c("door_slam", r=.7, low=2400), 44, 1, .4); m.strike(c("switch", 0, .3, .7, low=3500), 45, -3, .3); m.put(c("torch", 0, .7, .8, low=2200), 49, -5, .4)
@move("open", 1.2, (18,), "Giant iron trap slams shut")
def templar_trap_for_something_bigger():
    links(.6, 9, 8, -3, .55); m.strike(c("chain_c", r=.55, low=3200), 9.5, -1, .3); bed("leaves", 0, 14, -9, .5, .8, low=3500); m.put(c("creak_b", 0, .9, .5, low=1800), 11, -5, .4); ring("kernel", 620, 15.4, -1, None, .3); m.strike(c("switch", 0, .3, .9, low=4200), 15.4, -2, .3)      # click
    boom(18, 5, (86, 32), .9, (("gate", 3, W(d=1.4, r=.6, low=3400)), ("metal_b", 2, W(r=.45, low=3000)), ("iron_bar", 1, W(r=.55, low=3200)), ("door_slam", 1, W(r=.5, low=2000))), .1); ring("bronze", D3 * 1.06, 18, -1, 1.6, .5, True, 2600)
    m.put(c("spring", .2, 1.4, .6, low=2200), 18.5, -4, .4); links(20, 27, 5, -4, .55, .2); [m.strike(c("metal_a", 0, .4, .5, low=2600), 22 + 2.4 * i, -6 - i, .3) for i in range(5)]; m.strike(c("spring_b", 0, .8, .6, low=2400), 45, -3, .4); m.put(c("grind", 1, 1.1, .6, low=1300), 46, -5, .3); bed("leaves", 46, 62, -7, .4, .7, low=3000)
@move("hall", 1.6, (16,), "Four dead knights lock shields")
def templar_roll_call_of_the_order():
    m.strike(c("sword_slide", r=.6, low=3500), .8, -3, .5); ring("bronze", D3, .8, -3, 1.8, .7, True, 2200); old_oath(0, 60, -4, D2, .3); breath(2, 15, -7, 200, 700); [m.strike(c("thump_b", r=.65, low=1500), 4 + 2.6 * i, -4 + .5 * i, .5) for i in range(4)]; [m.strike(c("chain_a", 0, .3, .6, low=2800), 5 + 2.6 * i, -9, .4) for i in range(4)]      # four pairs of iron shoes
    boom(16, 4, (88, 34), .8, (("gate", 2, W(d=1.2, r=.6, low=3000)), ("door_slam", 2, W(r=.55, low=2200)), ("metal_b", 1, W(r=.5, low=3000)), ("sword_clash", -1, W(r=.5, low=3200))), .1, wet=.5); bowl(D3 * 2, 17, -4, 3., 1.); warm(D3, 16, 48, -6, (1, 1.5, 2), .2, AAH, .9, 1900)      # one knock, the golden seam
    [(m.strike(c("sword_slide", 0, .5, .7, low=3200), 47 + 3.6 * i, -7 - i, .7), m.strike(c("thump_b", r=.8, low=1200), 48 + 3.6 * i, -8 - i, .7)) for i in range(4)]; air(56, -8, 500, 200, 16, .3)
@move("open", 1.1, (8, 13, 18), "Buried backbone rolls out of the earth")
def templar_along_the_backbone():
    m.put(c("grind", .5, .6, .7, low=1600), 0, -2, .3); [m.strike(c("stones", .3 * i, .4, .7, low=2500), 1.5 + 1.8 * i, -5, .3) for i in range(3)]; rumble(0, 34, 0, .3, .7); breath(1, 7.4, -3, 120, 600, "maw")
    for i, t in enumerate((8, 13, 18)): boom(t, 2 + 1.2 * i, (92 - 5 * i, 36), .6, (("tree_hit", 2, W(r=.55, low=2800)), ("stones", 1, W(d=.8, r=.65, low=3000)), ("brick", 0, W(r=.5, low=2500))), .4)
    [ring("bamboo", 210 - 9 * (i % 5), 9 + 1.25 * i, -5 - .2 * i, None, .4, False, 2600) for i in range(16)]; [m.strike(c("arrow_wood", 0, .3, .55 + .03 * (i % 4), low=2600), 9.6 + 1.9 * i, -6 - .3 * i, .3) for i in range(9)]; air(14, -1, 250, 1000, 16, .4, "fire_bush", .3); bed("coal", 18, 38, -4, .3, .6, low=2200); m.strike(c("tree_hit", 0, .5, .8, low=2200), 36, -5, .4)
@move("open", 1.2, (20,), "Barrel of dragon oil bursts into fire")
def templar_one_barrel_of_dragon_oil():
    m.strike(c("barn_door", 0, .8, .7, low=2200), .8, -1, .3); m.strike(c("thump_a", r=.6, low=1400), .8, -2, .3); m.put(c("mud", 1, 1.1, .6, low=1300), 2, -4, .3); m.put(c("sword_slide", 0, .7, .8, low=4000), 7, -6, .4); air(12.5, -2, 300, 1200, 7, .7); m.strike(c("splinter", 0, .7, .8, low=3500), 14.5, 0, .3); m.strike(c("splash", r=.5, low=2200), 15.2, -1, .3); m.put(c("maw", 0, .5, .6, low=600), 15.5, -7, .3)      # split; it hangs in the air
    boom(20, 5, (78, 30), 1.1, (("fire_hit", 5, W(r=.5, low=2600)), ("door", 1, W(d=1., r=.6, low=2200)), ("splash_big", 0, W(r=.45, d=1.2, low=1900))), .06); gush(23, 4, 26, 1300, .2); oil(20, 50, 1, .2)
    [m.strike(c("arrow_wood", 0, .4, .5 + .07 * i, low=3000), 24 + 1.7 * i, -5 - .5 * i, .4) for i in range(5)]; m.strike(c("iron_bar", r=.6, low=3000), 31, -5, .4); [gush(33 + 5 * i, -4 - i, 9, 800) for i in range(3)]
@move("open", 1.1, (18, 20, 22, 24, 26), "Dragon teeth tear off their string")
def templar_the_string_breaks():
    [ring("kernel", 480 + 60 * (i % 4), .4 + 1.5 * i, -5, None, .4, False, 4000) for i in range(7)]; m.put(c("rope_slide", 0, .9, .5, low=2200), 1, -5, .3); [m.put(c("creak_c", .3 * i, .5, .6 + .1 * i, low=2600), 7 + 2.6 * i, -3 + i, .3) for i in range(3)]; m.strike(c("bow_b", r=.7, low=3500), 15.6, 0, .3); pluck(D3, 15.6, -2, .7, 1.6)      # creaks, tears
    for i in range(5): t = 18 + 2 * i; boom(t, 1 + .8 * i, (112 - 5 * i, 46), .4, (("arrow_wood", 3, W(r=.6, low=3400)), ("ice_rock", 1, W(r=.6, low=3500)), ("tree_hit", 0, W(d=.5, r=.7, low=2600))), .55); air(t - .8, -3, 1400, 400, 4, .5, "fire_bush")
    [ring("chime", 1180 * q, 28 + 2.1 * i, -6 - .7 * i, .5, .5, False, 5000) for i, q in enumerate((1, 1.12, .94, 1.2, 1.05, 1.3, .9))]; oil(18, 40, -5, .3); m.put(c("rope_slide", 0, .6, .7, low=2000), 33, -8, .3)
@move("open", 2., (62,), "The last dragon falls")
def templar_last_dragons_fall():
    m.strike(c("sword_slide", r=.5, low=3000), .8, -3, .6); ring("bronze", D2 * 2, .8, -4, 3., .9, True, 1800); old_oath(0, 60, -5, D2, .7); [m.put(c("grind", .6 * i, .7, .8, low=1700), 3 + 5 * i, -8, .5) for i in range(4)]; bed("gale", 0, 60, -6, .7, .7, low=900)      # the sigil is drawn, scale by scale
    [air(12 + 9 * i, -4 + 1.3 * i, 130, 480 + 60 * i, 9, .5, "gale", .6, 1.6) for i in range(4)]; [m.strike(c("wing_a", r=.3, low=900 + 200 * i), 12 + 9 * i, -4 + i, .8) for i in range(4)]; dragon(33, 1, ((0, 150), (.18, 330), (.5, 400), (.75, 300), (1, 120)), 1.6, 1.4, 2000); m.put(c("maw", 1, 2, .6, low=900), 34, -4, .8)      # round after round, then it roars
    ring("temple", D3 * 2, 47, -2, 2.4, .9, True, 3500); m.strike(c("thunder_b", 0, .9, .8, low=3500), 47, -2, .6); dragon(48.5, -3, ((0, 300), (.3, 250), (1, 80)), .8, 1.2, 1500, .8); breath(49, 61.3, 1, 900, 110, "gale", 2.2); beat("satin", 49, 61, -5, 3, .35, 1600, .8)
    boom(62, 7, (58, 21), 2.2, (("thunder_a", 1, W(d=2.4, r=.45, low=1800)), ("collapse", 2, W(d=2.4, r=.5, low=2600)), ("fire_hit", 3, W(r=.42, low=2200)), ("tree_fall", 0, W(d=2., r=.5, low=1800))), .05, wet=.5); air(70, 4, 180, 900, 40, .2, "fire_bush", .4, 2.2, .55, f3=200); oil(62, 104, 0, .15, .5)
    rumble(62, 96, 0, .15, .6); scales(66, 84, 16, -7, (.4, .7), .7); m.put(c("maw", 0, 2.4, .5, low=700), 80, -3, .9); say(82, -6, D2 * .75, 1.8, OOH, ((0, 1), (1, .8)), 1., 2, 700); shimmer(D3 * 4, 88, 112, 14, -10, "open", .9, 0); bowl(D3, 104, -7, 3., 1.2)      # it lies there, goes out as sparks, the eye last
@move("open", 1.6, (40,), "Ballista looses a ship's mast")
def templar_bolt_for_a_dragon():
    bed("grind", 0, 13, -1, .5, .5, low=1300); [m.strike(c("thump_a", r=.5, low=1000), 1 + 3 * i, -2, .3) for i in range(4)]; [m.put(c(("creak_a", "wicker", "barn_door")[i], .1, .9, .4, low=1700), 3 + 3.5 * i, -4, .4) for i in range(3)]; m.strike(c("door_slam", r=.45, low=1500), 13.5, -1, .4)      # heavy wheels
    winch(15, 34, 14, -2, .8, .55); [m.put(c("rope_slide", .1, .9, .4 + .04 * i, low=1700), 16 + 6 * i, -4, .3) for i in range(3)]; m.put(c("creak_b", 0, 1.1, .36, low=1500), 27, -1, .5); rise_("bowl_sing", D2, D3, 18, 36, -8, (1, 1.5), 1300); m.put(c("maw", 0, .6, .6, low=500), 35.5, -8, .4)      # click by click, the arms bend
    boom(40, 6, (80, 27), 1.3, (("tree_hit", 3, W(r=.42, low=2600)), ("bow_b", 3, W(r=.32, low=2200)), ("door", 2, W(d=1.2, r=.55, low=2500)), ("gate", 0, W(d=1., r=.45, low=1800))), .06); pluck(D2, 40, 2, 1.8, 1.35, 1., .5, True); air(43, 4, 1500, 180, 20, .15, "gale", .35, 2.)
    boom(54, 0, (74, 30), .8, (("tree_hit", 2, W(r=.6, low=1900)), ("stones", 0, W(d=1., r=.6, low=1800))), .5, wet=.8); wire(D2, 55, 78, -4, 1.02, .05, .7, 1200); [m.put(c("rope_slide", 0, .5, .5, low=1400), 47 + 5 * i, -7 - i, .3) for i in range(3)]; bed("grind", 64, 84, -6, .4, .45, low=1000); [ring("bamboo", 190 - 14 * i, 70 + 2.4 * i, -6 - i, None, .5, False, 2000) for i in range(5)]
@move("open", 1.6, (26, 38, 50), "Storm of dragon scales grinds round")
def templar_every_scale_they_ever_took():
    bed("satin", 0, 18, -5, .7, .5, low=2200); scales(0, 24, 40, -5, (.5, .9), 1.5); beat("nuts", 2, 26, -5, 5, .6, 3200, .9, .3, 13); breath(6, 25.2, -1, 150, 800, "gale", 1.8); rumble(8, 30, -3, .8)
    for i, t in enumerate((26, 38, 50)):
        boom(t, 3 + 1.3 * i, (86 - 7 * i, 30), .9, (("stones", 3, W(d=1.2, r=.6, low=3200)), ("gate", 1, W(d=1., r=.5, low=2400)), ("ice_break", 1, W(r=.5, low=3200)), ("chain_c", 0, W(r=.55, low=2800))), .2); air(t + 3, 2, 200, 1000, 15, .25, "gale", .35, 1.8)
        scales(t + 1, t + 10, 18, -4, (.45, .85), .8); m.put(c("grind", .4 + i, .7, .75, low=2000), t + 2, -3, .3)
    dragon(51, -8, ((0, 110), (.3, 170), (1, 70)), 1.3, 1., 1100); air(63, -2, 900, 250, 14, .4, "gale"); [ring("kernel", 520 - 17 * i, 62 + 1. * i, -5 - .3 * i, None, .35, False, 3000) for i in range(12)]; m.strike(c("nuts", .5, .3, .7, low=3000), 79, -4, .5); ring("kernel", 330, 79, -3, None, .5)      # the last one a little late

# ---- Tempest Archon: wide winds, falling marble, lyre strings, rain, sails, a deep voice in the clouds; notes on A
A2, A3 = 110., 220.
def winds(t0, t1, db, peak=.5, r=.8, low=1500): bed("gale", t0, t1, db, peak, r, low=low); bed("wind_howl", t0, t1, db - 5, peak, .7, low=low * .7)
def drum_(t, db, r=.6, hz=300, wet=.35): m.strike(c("stones", rng.random(), .9, r, low=3200), t, db, wet); m.strike(c("brick", r=r, low=2800), t, db - 1, wet); ring("marble", hz, t, db - 1, None, wet, True, 3500)      # a drum of marble on stone
def cloud(t, db, d, hz=A2 / 2, bend=((0, 1), (.4, 1.08), (1, .9)), at="start"): say(t, db, hz, d, OHM, bend, 1.1, 3, 900, .35, at)
def spray(t0, t1, db, peak=.4): bed("rain", t0, t1, db, peak, .85, low=5000); bed("rain_drops", t0, t1, db - 4, peak, .8, low=4000)
@move("open", 1.3, tuple(16 + 14 * i / 6 for i in range(7)), "Marble columns topple in a row")
def archon_one_column_then_the_next():
    winds(0, 16, -6, .4); m.put(c("grind", .5, 1., .6, low=1300), 0, -5, .4); lyre(A3, (1, 1.5), 7, -9, 2.); ring("marble", 640, 12.5, 0, None, .8, True, 4500); m.put(c("grind", 2, .4, .5, low=1000), 14, -5, .4)      # quiet; the staff taps the first
    for i in range(7): t = 16 + 14 * i / 6; boom(t, -.5 + .75 * i, (104 - 7 * i, 44 - 2 * i), .5 + .06 * i, (("stones", 2, W(s=.2 * i, d=.9, r=.8 - .04 * i, low=3200)), ("brick", 2, W(r=.75 - .05 * i, low=2800)), ("thump_a", 1, W(r=.6 - .03 * i, low=1500))), .55); ring("marble", 420 - 32 * i, t, -1, None, .3, True, 3000)
    air(32, 2, 1100, 220, 22, .15, "gale", .4, 1.9); m.strike(c("collapse", 0, 1.6, .65, low=2200), 30, -1, .4); [drum_(35 + 3.4 * i, -4 - 1.5 * i, .7, 340 - 20 * i) for i in range(4)]; sand(31, 52, -9, .2); winds(36, 60, -8, .4)
@move("cave", 1.2, (18,), "Rain rises, then falls at once")
def archon_it_rains_upwards():
    m.put(c("cave_drop", 0, 1.2, .9, low=3500), 0, -5, .8); m.put(c("drop", r=.8, low=4000), 0, -5, .8); [m.put(c("drop", r=.7 + .09 * i, low=4000)[::-1], .2 + 1.4 * i, -5, .8) for i in range(11)]; bed("rain_drops", 0, 16, -6, .7, .7, low=3500); breath(4, 17.4, -2, 200, 1500, "stream", 2.)
    boom(18, 3, (70, 120), .8, (("splash_big", 3, W(d=1.5, r=.7, low=4200)), ("blop", 2, W(r=.4, low=1800))), .1); air(24, 2, 260, 1700, 22, .55, "geyser", .4, 1.8, .7, f3=2200); beat("geyser", 18, 40, -4, 9, .6, 2400, .5, .4, 15); grains("blop blop_b drop", 19, 40, 20, -6, (.45, .95), 1., .6, 2600, .45)      # upwards, faster and faster
    rumble(28, 46, -5, .8); cloud(37, -5, .7); boom(48, 1, (90, 36), .8, (("splash_big", 4, W(r=.55, low=4200)), ("splash", 1, W(r=.6, low=3500))), .3); spray(47, 66, -1, .15); grains("drop cave_drop", 54, 70, 8, -8, (.7, 1.2), .8, .8, 4000, .4)
@move("open", 1.1, (17, 19.5, 22, 24.5, 27), "Clay jars break, small storms jump out")
def archon_storm_kept_in_jars():
    [ring("kernel", 380 + 45 * (i * 2 % 5), .3 + 2.1 * i, -4, None, .4, False, 3000) for i in range(6)]; beat("nuts", 0, 13, -8, 11, .5, 2500, .7); winds(0, 16, -6, .7); m.put(c("maw", 0, .8, .8, low=900), 6, -8, .4)      # the lids tremble
    for i in range(5):
        t = 17 + 2.5 * i; air(t - 2, -3, 350, 900, 4, .6); boom(t, 1.5 + .7 * i, (100 - 5 * i, 44), .5, (("shatter", 2, W(r=.55 + .03 * i, low=3400)), ("brick", 2, W(r=.8, low=3000)), ("ice_break", 0, W(r=.6, low=3000))), .5)
        air(t + 1.6, 0, 300, 1300, 6, .3, "gale", .35); m.put(c("thunder_b", .1, .5, 1.1 - .06 * i, low=2600), t + 1, -5, .5); [m.put(c("shock_b", .1 * k, .08, .8, low=3500), t + 1 + .8 * k, -10, .4) for k in range(3)]
    beat("gale", 28, 44, -4, 3, .9, 1800, .2, .4, 6); grains("brick glass_b", 28, 38, 7, -8, (.8, 1.2), .7, .4, 3500, .3); air(43, -7, 1000, 300, 9, .4)
@move("open", 1.1, (7,), "Rainbow throws itself in an arch")
def archon_rainbow_out_of_turn():
    m.put(c("drop", r=.8, low=4000), 0, -5, .8); lyre(A3, (1, 1.5, 2), 0, -6, 1.2, 1.4); breath(0, 6.5, -1, 200, 1300, "stream", 1.6); boom(7, 2, (100, 40), .6, (("splash", 3, W(r=.6, low=3800)), ("wing_a", 2, W(r=.45, low=2200)), ("cloth", 1, W(r=.5, low=3000))), .15); air(12, 3, 300, 1700, 16, .4, "gale", .35, 1.8, f3=350)
    [(pluck(A3 * q, 8 + 1.25 * i, -4, 1.8, 1.005, 1.2, .8), m.put(tone("glass_b", A3 * 2 * q, d=.9, low=4500), 8.3 + 1.25 * i, -10, .8)) for i, q in enumerate((1, 1.125, 1.25, 1.5, 1.667, 2, 2.25))]; spray(8, 28, -5, .3); boom(20, -2, (84, 40), .6, (("splash", 2, W(r=.55, low=3000)),), .6); [pluck(A3 * q, 24 + 1.7 * i, -6 - .8 * i, 1.3, 1, 1.4, .9) for i, q in enumerate((2.25, 2, 1.667, 1.5, 1.25, 1.125, 1))]      # seven bands, rolled up again
@move("hall", 1.4, (15,), "Golden fleece unrolls")
def archon_wool_of_the_golden_ram():
    warm(A2, 0, 56, -6, (1, 1.5, 2, 2.5), .35, OOH, .8, 1500); bed("satin", 0, 14, -5, .8, .5, low=1700); [m.put(tone("glass_b", A3 * 2 * q, d=1., low=3500), .5 + 2 * i, -9, .8) for i, q in enumerate((1, 1.25, 1.5, 1.25, 1.667, 2))]; breath(4, 14.4, -2, 140, 700, "gale")
    boom(15, 3, (84, 36), .9, (("cloth", 4, W(r=.28, low=1900)), ("wing_a", 3, W(r=.3, low=1500)), ("satin", 1, W(d=.8, r=.4, low=1800))), .15); say(16, -2, A2 * .9, .9, ((0, 500, 1300, .8), (.5, 600, 1200, 1), (1, 380, 900, .3)), ((0, .95), (.3, 1.06), (1, .85)), .8, 2, 1600)      # the ram answers
    lyre(A3, (1, 1.25, 1.5, 2, 2.5), 17, -4, .7, 2.2); [cloth(27 + 7 * i, -3 - i, .32, 1500) for i in range(3)]; beat("satin", 46, 53, -2, 9, .55, 2300, .4); shimmer(A3 * 2, 50, 62, 9, -9, "light", .8, 0)
@move("open", 1.3, (22,), "Windmill turns the wrong way round")
def archon_a_windmill_no_hill():
    m.put(c("creak_a", 0, 1.8, .5, low=1900), 0, 0, .5); winds(0, 60, -4, .45, .8); [(air(5 + 5.6 * i, -3 + i, 250, 900, 6, .5, "satin", .3, 1.6, .5), m.put(c("creak_c", .3 * i, .4, .5, low=1600), 4 + 5.6 * i, -5, .4)) for i in range(3)]; breath(8, 21.4, 0, 1100, 160, "gale", 2.)      # it turns; the wind goes in
    for i in range(6): t = 22 + 3.7 * i + .15 * i * i; boom(t, 5 - 1.1 * i - (i > 0), (92, 40), .6, (("satin", 2, W(s=.2 * i, d=.6, r=.45, low=2200)), ("tree_hit", 2, W(d=.6, r=.6, low=2500)), ("cloth", 2, W(r=.35, low=2000))), .3 if i == 0 else .9); air(t + 1.6, -2 - .5 * i, 700, 250, 5, .4, "gale")
    [m.put(c("wicker", .5 * i, .8, .5, low=1700), 24 + 7 * i, -5, .4) for i in range(3)]; grains("stones leaves", 22, 40, 10, -8, (.7, 1.), 1., .3, 2500); m.put(c("creak_a", .4, 1.6, .42, low=1500), 46, -2, .5); m.strike(c("door_slam", r=.8, low=2200), 57, -3, .6)
@move("hall", 1.7, (16, 24, 32), "Great lyre strikes three chords")
def archon_the_lyre_plays_itself():
    pluck(A2 / 2, .2, -3, 2.4, 1., 1.2, .8);     say(0, -6, A2 / 2, 1., OOH, wet=.9, low=700); [wire(A2 / 2 * q, 2 * i, 17, -6, 1.01, .6, .7, 1300) for i, q in enumerate((1, 1.5, 2, 3))]; winds(0, 50, -8, .5); [pluck(A2 * q, 3 + 2.6 * i, -7, 1.6, 1., 1.4, .8) for i, q in enumerate((1, 1.5, 2, 2.667))]      # the wind strokes over the strings
    for i, (t, ch) in enumerate(((16, (1, 1.5, 2, 2.4, 3, 4)), (24, (.8, 1.2, 1.6, 2.4, 3.2, 4)), (32, (.667, 1.333, 2, 2.667, 3.333, 4)))): boom(t, 0 + i, (A2 / 2 * ch[0] * 1.7, A2 / 2 * ch[0]), 1., (("wing_a", 0, W(r=.35, low=1600)),), .3, thud=-4); [pluck(A2 * q, t + .12 * k, 4 + i - .7 * k, 2.6, 1.02, .95, .7, True) for k, q in enumerate(ch)]; air(t + 3, 0 + .7 * i, 250, 1000 + 200 * i, 12, .3, "gale", .4, 1.7); bowl(A2 * ch[1], t, -5, 2.4, .8)
    [pluck(A3 * 1.6667, 44 + 1.1 * i, -6 - .9 * i, 1.4, 1, 1.4, 1.) for i in range(7)]
@move("open", 2., (50, 68, 86), "The storm closes in and flies out")
def archon_eye_of_the_tempest():
    lyre(A2, (1, 1.5, 2, 3), 0, -3, 3., 3., False, 1.); [say(5 + 9 * i, -8 + i, A2 * (1, 1.2, .9, 1.35)[i], .9, OOH, ((0, .9), (.4, 1.1), (1, .85)), 1.1, 2, 900) for i in range(4)]; winds(0, 50, -3, .9, .7); rumble(10, 50, -4, .9, .6)      # four faces, a wall that grows
    beat("gale", 14, 50, -3, 1.2, .6, 1100, .9, .5, 2.4); [m.put(c("thunder_far", .6 * i, 1.5, .8, low=900), 18 + 9 * i, -5 + i, .8) for i in range(3)]; beat("satin", 24, 48, -7, 3, .4, 1500, .8); [m.put(tone("glass_b", A3 * 2 * q, d=1.6, low=3200), 38 + 2.6 * i, -9, 1.2) for i, q in enumerate((1, 1.5, 1.25, 2))]; breath(36, 49.2, 1, 160, 1000, "wind_howl", 2.2)      # the sunbeam in the still middle
    boom(50, 4, (74, 27), 1.4, (("thunder_a", 1, W(d=2., r=.6, low=2200)), ("wing_a", 2, W(r=.26, low=1400)), ("collapse", 0, W(d=1.4, r=.6, low=2000))), .1, wet=.45); air(57, 3, 180, 900, 22, .3, "gale", .4, 2., f3=250); boom(68, 5, (66, 24), 1.6, (("thunder_a", 2, W(d=2.2, r=.5, low=2400)), ("splash_big", 1, W(r=.45, low=2600)), ("stones", 2, W(d=1.6, r=.55, low=2600))), .2, wet=.45)
    beat("gale", 52, 86, 1, 2.6, .8, 1700, .5, .4, 4); spray(54, 86, -5, .5); [drum_(72 + 4 * i, -3, .5, 240 - 20 * i) for i in range(3)]; cloud(70, -2, 1.3, A2 / 2); breath(76, 85.4, 0, 200, 900, "gale")
    boom(86, 6, (70, 24), 1.8, (("thunder_a", 2, W(d=2.6, r=.55, low=2600)), ("wing_a", 3, W(r=.25, low=1500)), ("door", 0, W(d=1.4, r=.5, low=1800))), .12, wet=.5); air(95, 4, 1200, 180, 40, .15, "gale", .45, 2.); m.put(c("thunder_far", 0, 3, .8, low=1000), 90, -4, .9); lyre(A2, (2, 1.5, 1.25, 1), 104, -4, 3., 2.6, False, 1.2); winds(94, 134, -6, .3)
@move("open", 1.7, (30, 38, 46), "Serpent of storm cloud glides past")
def archon_serpent_made_of_weather():
    m.put(c("thunder_far", .6, 1.6, .8, low=900), 0, -3, .8);     cloud(0, -2, 1.5, A2 * .45); winds(0, 84, -4, .5, .65, 1000); rumble(4, 34, -3, .8, .6); [air(12 + 7 * i, -4, 160, 500, 8, .5, "gale", .5) for i in range(2)]; dragon(19, -6, ((0, 82), (.4, 140), (1, 98)), .9, 1.2, 900, .3); breath(20, 29.3, 1, 140, 800, "gale", 2.)      # it breathes, lifts its head
    for i, t in enumerate((30, 38, 46)): boom(t, 3 + i, (78 - 5 * i, 28), 1.1, (("thunder_a", 1, W(s=0, d=1.6, r=.6 - .04 * i, low=2000)), ("splash_big", 2, W(r=.5, low=3000)), ("wing_a", 2, W(r=.28, low=1400))), .2); air(t + 3, 3, 200, 1000 - 120 * i, 13, .35, "gale", .4, 2., f3=260); m.put(c("shock", .4 * i, .3, .7, low=3000), t + 2, -8, .5)
    spray(34, 78, -2, .35); cloud(50, -3, 1.4, A2 * .5, ((0, 1.1), (.4, 1.2), (1, .75))); m.put(c("thunder_far", 0, 3, .8, low=1000), 52, -3, .8); lyre(A2, (3, 2.4, 2, 1.5, 1.2, 1), 58, -7, 2.4, 2.2, False, 1.1); air(80, -5, 900, 250, 22, .35, "wind_howl", .5)
@move("open", 1.6, (34,), "Old north wind blows")
def archon_old_north_wind():
    [m.strike(c("ice_crack", .05, .4, .8 + .1 * i, low=3800), .5 + 2.6 * i, -6, .6) for i in range(5)]; winds(0, 30, -5, .4, .7, 900); cloud(8, -3, 1., A2 * .55); m.put(c("bison_b", 0, 1.2, .55, low=900), 13, -5, .7); breath(16, 33.2, 2, 160, 1400, "wind_howl", 1.8, 1.5)      # he draws in air, the cheeks swell
    boom(34, 5, (84, 30), 1.2, (("wing_a", 3, W(r=.3, low=1800)), ("thunder_b", 1, W(d=1.4, r=.55, low=2200)), ("door", 1, W(d=1., r=.55, low=2000))), .07); air(42, 5, 260, 1500, 30, .25, "gale", .35, 2., f3=500); bed("wind_howl", 34, 60, 1, .3, .9, low=2600); say(35, -3, A2 * .8, 1.2, OOH, ((0, 1.1), (1, .9)), .9, 2, 1200)
    grains("ice_crack nuts ice_rock", 36, 58, 34, -6, (.7, 1.3), .9, .3, 4200, .2); beat("rain", 36, 58, -6, 8, 1., 4500, .4); [say(65 + 3.2 * i, -4 - i, A2 * .7, .28, ((0, 500, 1000, .8), (1, 350, 800, .3)), ((0, 1.1), (1, .8)), .8, 2, 1100) for i in range(2)]; cloud(73, -5, .9, A2 * .6, ((0, 1), (.3, 1.2), (1, 1))); winds(56, 86, -8, .4)      # he coughs, looks pleased

# ---- Verdant Oracle: sap and leaves that grow, creaking young wood, drops, small birds, an owl, a calm warm choir; notes on G
G2, G3 = 98., 196.
def grow(t0, t1, db, n=6, r=.9): bed("foliage", t0, t1, db, .6, r, low=3800); [m.put(c(("creak_c", "creak_b", "wicker")[i % 3], .1 + .25 * (i % 4), .5, r + .25 + .05 * i, low=3200), t0 + (t1 - t0) * i / n, db - 1, .4) for i in range(n)]      # young wood stretches
def leaf(t, db, r=.6, wet=.35): m.strike(c("cloth", r=r, low=3200), t, db, wet); m.put(c("leaves", rng.random() * 2, .35, r + .3, low=4000), t, db - 4, wet)      # one big leaf slaps open
def sap(t, db, hz=G3 * 2, r=.5): m.put(c("blop", r=r, low=2200), t - .6, db, .6); m.put(tone("glass_b", hz, d=1.2, low=3200), t, db - 4, .9)
def bird(t, db, s=.12, d=.75, r=1.): m.put(c("vireo", s, d, r, low=7500), t, db, .7)
def heal_(t0, t1, db, notes=(1, 1.25, 1.5, 2, 2.25), peak=.3, vowel=AAH): warm(G3 / 2, t0, t1, db, notes, peak, vowel, .85, 1900)
@move("hall", 1.6, (20,), "Two great leaves unfold, sap drips")
def oracle_two_leaves_open():
    m.put(c("blop", r=1.1, low=3500), 0, -5, .6); m.strike(c("nuts", .3, .2, .9, low=4000), 2.5, -7, .5); heal_(0, 24, -8, (1, 1.5, 2), .9, OOH); grow(3, 19, -3, 7, .8); breath(8, 19.3, -5, 220, 900, "foliage")
    boom(20, 1, (104, 48), .6, (("cloth", 4, W(r=.35, low=2600)), ("wing_a", 2, W(r=.42, low=2200)), ("leaves", 0, W(d=.7, r=.7, low=3500))), .2, thud=-6); heal_(20, 58, 0, peak=.2); leaf(21.5, 0, .45)
    [sap(27 + 3.4 * i, -2 - .3 * i, G3 * 2 * q, .45 + .05 * (i % 3)) for i, q in enumerate((1, 1.5, 1.25, 2, 1.667, 1.25, 1.5))]; bird(31, -11, .1, .8, .9); [leaf(50 + 1.6 * i, -5, .5) for i in range(2)]; m.put(c("blop_b", r=.8, low=2500), 56, -7, .7)
@move("hall", 1.5, (22,), "Golden apples fall into every hand")
def oracle_an_apple_each():
    leaf(1.2, -2, .8);     bed("foliage", 0, 14, -3, .4, .8, low=3500); m.put(c("creak_c", 0, 1.6, .7, low=2400), .3, -4, .4); bird(3, -8, .1, .85); heal_(2, 24, -7, (1, 1.25, 1.5), .9, OOH); [m.put(tone("glass_b", G3 * 2 * q, d=1.1, low=4000), 9 + 2.2 * i, -8, .8) for i, q in enumerate((1.5, 1.25, 1.667, 1.875, 2))]; m.put(c("creak_b", 0, .8, .9, low=2600), 16, -5, .4); ring("kernel", 900, 19.6, -5, None, .4)      # blossom, fruit; the stem gives way
    boom(22, 3, (120, 60), .5, (("tree_hit", 0, W(d=.4, r=1., low=2600)), ("cloth", 2, W(r=.6, low=2600))), .2, thud=-3); lyre(G3, (1, 1.25, 1.5, 2, 2.5), 22, 0, .1, 2., True, .8); bowl(G3 * 2, 22, -2, 3., 1.); heal_(21, 52, -3, peak=.08)
    [m.strike(c("tree_hit", 0, .3, 1.1 + .1 * i, low=2800), 24 + 1.7 * i, -5 - i, .4) for i in range(3)]; m.put(c("creak_c", .4, .6, 1.1, low=3000), 38, -6, .4); m.strike(c("foliage", 1, .8, .9, low=4000), 40, -3, .4); bird(44, -10, 1., .7); leaf(50, -9, .8)
@move("open", 1.2, (20, 22, 24, 26, 28), "Winged seeds spin down and drill in")
def oracle_maple_keys():
    leaf(.4, -3, 1.);     bird(0, -5, .1, .5, 1.1); beat("satin", 0, 12, -6, 14, .9, 3500, .3, .4, 9); heal_(0, 48, -10, (1, 1.5), .5, OOH); beat("snipe", 6, 29, -3, 7, .5, 1500, .85, .4, 17); beat("wing_b", 10, 30, -4, 9, .8, 2200, .8, .3, 20)      # the wings spin to a soft drone
    for i in range(5): t = 20 + 2 * i; boom(t, .5 + .7 * i, (116 - 5 * i, 50), .42, (("arrow_wood", 3, W(r=.75, low=3000)), ("coal", 1, W(s=.3, d=.4, r=.9, low=2600)), ("creak_c", 0, W(s=.2 * i, d=.3, r=1.1, low=3000))), .5); air(t - .7, -4, 1400, 500, 4, .5, "satin")
    [(ring("kernel", 700 * q, 32 + 1.7 * i, -4, None, .5, False), m.put(tone("glass_b", G3 * 2 * q, d=.9, low=3800), 32.2 + 1.7 * i, -9, .8), leaf(32.6 + 1.7 * i, -7, .95)) for i, q in enumerate((1, 1.25, 1.125, 1.5, 1.667))]; bed("leaves", 40, 56, -7, .4, .9, low=3500)
@move("cave", 1.3, (18,), "Giant toadstools puff out spores")
def oracle_fairy_ring_after_rain():
    [m.put(c("drop", r=.7 + .07 * i, low=3500), .1 + 2 * i, -6, .9) for i in range(5)]; bed("mud", 0, 18, -4, .7, .8, low=1700); [m.put(c("blop_b", r=.4 + .06 * i, low=1700), 4 + 1.5 * i, -4 + .3 * i, .5) for i in range(9)]; [m.put(c("creak_b", .1 * i, .4, 1. - .1 * i, low=2200), 6 + 3 * i, -7, .4) for i in range(4)]      # nine lumps push up
    boom(18, 2, (88, 40), .7, (("fire_whoosh", 0, W(d=.4, r=.6, low=1500)), ("cloth", 3, W(d=.13, r=.3, low=1700)), ("blop", 2, W(d=.35, r=.32, low=1600)), ("steam", 1, W(d=.3, r=.6, low=2600))), .15, thud=-5)
    [(air(21 + 3 * i, -4 - .5 * i, 300, 900, 7, .3, "steam", .5, 1.8, .6), m.put(c("blop", r=.35 + .04 * i, low=1500), 20.5 + 3 * i, -6 - .4 * i, .6)) for i in range(5)]; heal_(18, 60, -5, (1, 1.2, 1.5, 1.8), .3, OOH); [chime(G3 * 4 * q, 26 + 3.6 * i, -11, d=1.4, low=4500) for i, q in enumerate((1, 1.2, .9, 1.5, 1.35, 1.8, 1.2))]; bed("mud", 48, 72, -4, .5, .6, low=1400); m.put(c("blop_b", r=.35, low=1300), 60, -5, .8)
@move("open", 1.1, (10, 15, 20), "Beanstalk leaps along the line")
def oracle_beanstalk_in_a_hurry():
    ring("kernel", 1150, .3, 0, None, .4); ring("kernel", 1220, 2.4, -2, None, .4); ring("kernel", 1050, 4, -4, None, .4); m.put(c("coal", .2, .6, 1.1, low=2600), 5, -5, .3); breath(3, 9.4, -3, 160, 900, "foliage")      # the bean jumps twice and digs in
    for i, t in enumerate((10, 15, 20)): boom(t, 1 + 1.1 * i, (100 - 6 * i, 42), .55, (("coal", 2, W(s=.2, d=.6, r=.7, low=2600)), ("creak_b", 2, W(d=.6, r=.8 - .06 * i, low=2600)), ("cloth", 2, W(r=.45, low=2800)), ("tree_hit", 0, W(d=.5, r=.7, low=2400))), .4); leaf(t + 1.8, -1, .5); leaf(t + 3.2, -2, .6)
    grow(9, 28, -2, 9, .9); [(ring("kernel", 800 + 90 * (i * 2 % 5), 21.5 + 1.8 * i, -3 - .4 * i, None, .5, False), m.put(c("blop", 0, .3, 1.2, low=3000), 21.5 + 1.8 * i, -6 - .4 * i, .5)) for i in range(6)]; bed("leaves", 33, 58, -1, .3, .8, low=3600); m.put(c("creak_a", .3, 1., .7, low=1900), 34, -6, .4)
@move("open", 1.2, (8,), "Oak leaf glides past like a boat")
def oracle_one_leaf_carries():
    bed("foliage", 0, 10, -1, .5, .8, low=3500); m.put(c("creak_c", 0, .5, .8, low=2400), 1, -6, .4); breath(0, 7.4, -2, 200, 900, "gale", 1.6); boom(8, 1, (100, 44), .6, (("cloth", 4, W(r=.4, low=2600)), ("wing_a", 2, W(r=.4, low=2000)), ("leaves", 1, W(d=.6, r=.8, low=3600))), .2, thud=-6)
    air(14, 3, 260, 1100, 20, .3, "gale", .35, 1.8, f3=420); beat("satin", 9, 32, -4, 1.7, .6, 2600, .3); bed("leaves", 10, 34, -5, .35, .9, low=4000); heal_(6, 36, -4, (1, 1.5, 1.667, 2.25), .3, OOH); [m.put(tone("glass_b", G3 * 2 * q, d=1.2, low=3600), 10 + 3.4 * i, -8, .9) for i, q in enumerate((1, 1.5, 1.25, 1.667, 1.125))]; bird(23, -9, .8, .9); leaf(34, -5, .45)
@move("hall", 1.5, (18,), "Willow pours down its curtains")
def oracle_under_the_willow():
    grow(0, 17, -1, 8, .65); m.put(c("creak_a", 0, 1.6, .6, low=1700), 1, -3, .5); m.put(c("coal", .2, .8, .6, low=1800), 0, -6, .3); heal_(2, 60, -5, (1, 1.5, 2, 2.5), .4, OOH); breath(6, 17.3, -3, 1400, 300, "foliage")
    boom(18, 1, (92, 42), .8, (("foliage", 3, W(d=1.2, r=.65, low=3400)), ("wing_a", 3, W(r=.35, low=1900)), ("creak_b", 0, W(r=.6, low=2000))), .2, thud=-4); air(24, 1, 1500, 350, 18, .2, "grass", .4, 2., .7)
    beat("grass", 20, 54, -2, .55, .7, 3000, .4); beat("foliage", 22, 52, -4, .8, .7, 3200, .4); [m.strike(c("foliage", .5 * i, .5, .9, low=3600), 28 + 7 * i, -2 - i, .4) for i in range(3)]; bird(33, -9, .1, .8, .9); bird(43, -11, 1., .7, .95); [sap(30 + 9 * i, -8, G3 * 2 * (1, 1.25, 1.5)[i]) for i in range(3)]; [leaf(53 + 1.7 * i, -6 - i, .7) for i in range(4)]
@move("hall", 2., (56,), "A garden blooms inside the winter")
def oracle_garden_without_winter():
    m.put(c("blop", r=.7, low=2200), 0, -4, .8); bowl(G3, 0, -5, 3., 1.); bed("gale", 0, 52, -5, .45, .8, low=1300); bed("wind_howl", 4, 50, -8, .5, .9, low=1500); [m.put(tone("glass_b", G3 * 2 * q, d=1.6, low=3500), 4 + 5.5 * i, -7, 1.) for i, q in enumerate((1, 1.5, 1.2, 1.8, 1.333, 2, 1.5))]; [m.strike(c("ice_crack", .05, .3, .9, low=3500), 12 + 7 * i, -10, .8) for i in range(4)]      # the wreath is drawn, it gets cold
    heal_(6, 58, -7, (1, 1.2, 1.5), .9, OOH); grow(30, 55, -2, 9, .8); breath(38, 55.2, -1, 220, 1100, "foliage", 2.); m.strike(c("hinge", 0, .7, .8, low=2200), 49, -7, .7)      # green runs outwards; a garden gate
    boom(56, 3, (82, 36), 1.3, (("wing_a", 2, W(r=.3, low=1600)), ("cloth", 3, W(r=.3, low=2000)), ("foliage", 2, W(d=1.4, r=.6, low=3400))), .15, wet=.5, thud=-4); lyre(G2, (1, 1.5, 2, 2.5, 3, 4), 56, 2, .3, 3., True, .9); bowl(G3, 56, 0, 4., 1.2); heal_(56, 112, 2, (1, 1.25, 1.5, 2, 2.5, 3), .14); heal_(76, 128, -1, (1, 1.333, 1.667, 2.25), .4, OOH)
    birdsong(60, 104, -7, .9, 6000); [bird(64 + 13 * i, -7, (.1, 1., .1)[i], .8, (.95, 1., .9)[i]) for i in range(3)]; bed("stream", 60, 106, -8, .4, .9, low=3000); [sap(66 + 6 * i, -6, G3 * 2 * q) for i, q in enumerate((1, 1.25, 1.5, 1.25, 2, 1.667))]; [leaf(103 + 2 * i, -6 - i, .6) for i in range(4)]; m.put(c("blop_b", r=.7, low=2000), 113, -5, .9)      # May inside; it folds back into the seed
@move("cave", 1.6, (44,), "Great flytrap claps shut and chews")
def oracle_something_hungry_grows_here():
    m.put(c("blop", r=.5, low=1700), 0, -3, .7); bowl(G2, 0, -6, 2.4, 1.);     m.put(c("mud", 0, 1.4, .7, low=1500), 0, -2, .4); warm(G2, 0, 42, -7, (1, 1.0667, 1.5), .8, OOH, .9, 1100); grow(4, 26, -3, 7, .5); [m.put(c("blop", r=.35 + .05 * i, low=1500), 6 + 4 * i, -5, .7) for i in range(5)]; [m.put(c("rope_slide", 0, .9, .5 + .06 * i, low=2000), 20 + 5 * i, -3, .4) for i in range(4)]; beat("foliage", 34, 41, -4, 16, .9, 3000, .7)      # sweet smell, vines, trembling leaves
    boom(44, 5, (76, 28), 1.1, (("cloth", 3, W(r=.24, low=1500)), ("barn_door", 2, W(r=.45, low=2000)), ("splash", 3, W(r=.4, low=2000)), ("blop_b", 1, W(r=.3, low=1300)), ("wicker", 0, W(d=.7, r=.6, low=2500))), .05); [m.strike(c("arrow_wood", 0, .3, .7 - .04 * i, low=2500), 45 + .8 * i, -5, .4) for i in range(5)]
    [(m.put(c("mud", .6 * i, .7, .5, low=1200), 50 + 4.6 * i, -1, .4), m.put(c("creak_b", .1, .5, .55 + .05 * i, low=1600), 51 + 4.6 * i, -3, .4)) for i in range(4)]; m.put(c("bison_a", .1, .9, .5, low=700), 67, -4, .6); m.strike(c("splash", r=.55, low=2600), 73, 1, .5); m.strike(c("cloth", r=.4, low=2000), 73, -1, .4); m.put(c("blop", r=.6, low=2000), 74, -3, .7); grow(76, 92, -8, 3, .8)
@move("hall", 1.8, (36,), "The great owl opens its eyes")
def oracle_the_owl_already_knows():
    grow(0, 12, -3, 5, .6); bed("grass", 0, 82, -11, .4, .7, low=1600); owl(8, -1, 262, 1.3); m.put(c("creak_a", 0, 1.4, .5, low=1500), 14, -5, .6); m.put(c("creak_a", .5, 1.7, .42, low=1500), 24, -4, .6); warm(G2, 10, 38, -9, (1, 1.5, 1.8), .95, OOH, .9, 900); breath(28, 35.4, -5, 400, 130, "wind")      # it turns its head left, then much too far right
    boom(36, 3, (72, 34), 1.4, (("wing_a", 2, W(r=.28, low=1300)), ("bell", -3, W(d=3., r=.75, low=1800))), .06, wet=.6, thud=-3); bowl(G3, 36, 2, 4., 1.1); m.strike(tone("bowl_high", G3 * 3, d=3., low=3200), 36, 0, 1.); warm(G2, 36, 76, 0, (1, 1.5, 2, 2.667, 3), .12, AAH, .9, 1700); [chime(G3 * 2 * q, 38 + 3.4 * i, -10, low=4000, d=1.6) for i, q in enumerate((2, 1.5, 1.333, 1, 1.5, .889))]
    air(60, -1, 90, 420, 20, .4, "gale", .5, 1.8, .6); m.strike(c("wing_a", r=.24, low=900), 59, -1, .6); owl(66, -4, 247, 1.6); bed("leaves", 72, 90, -10, .4, .8, low=3000)

# ---- Nightfall Huntress: bow wood and string, silver bells, bat wings, a big cat, a well crank, heavy cloth, quiet; notes on E
E2, E3 = 82.4, 164.8
def draw(t, db, d=.55, r=.8): m.put(c("creak_c", .1, d, r, low=2600), t, db, .25); m.put(c("rope_slide", .1, d, r * .7, low=1800), t, db - 6, .2)
def loose(t, db, hz=E3, r=.75): m.strike(c("bow_b", r=r, low=3600), t, db, .3); m.strike(c("bow_a", r=r, low=4000), t, db - 2, .3); pluck(hz, t, db - 3, .9, 1.25, 1.2, .4, True)
def fly(t, db, d=8, lo=350, hi=1500): air(t, db, hi, lo, d, .25, "gale", .35, 1.7)
def bells(t0, t1, n, db, dense=.7, hz=E3 * 12, wet=.8):
    """silver bells on wires, tuned to a few notes, soft"""
    for u in np.sort(rng.random(n)) ** (1 / dense): ring("silver", hz * rng.choice((1, 1.125, 1.2, 1.5, .75, .9)) * rng.uniform(.995, 1.005), t0 + (t1 - t0) * u, db - 5 * rng.random(), None, wet, False, 6000)
def night(t0, t1, db, peak=.4, r=.4, low=900): bed("satin", t0, t1, db, peak, r, low=low); bed("wind", t0, t1, db - 4, peak, .6, low=low * .7)      # heavy cloth
def drape(t, db, r=.26, low=1400): m.strike(c("cloth", r=r, low=low), t, db, .4); m.strike(c("wing_a", r=r * 1.1, low=low), t + .6, db - 2, .4)
def cat(t, db, r=.62, s=0, d=1.2, low=1600): m.put(c("tiger", s, d, r, low=low), t, db, .45)
def dusk(t0, t1, db, notes=(1, 1.5, 2.4), peak=.5): hum(E3, t0, t1, db, "bowl_sing", peak, notes, .7, 1500)
def splinters(t, n, db): m.strike(c("shatter", r=.9, low=4200), t, db, .45); grains("glass_b glass_a", t + .5, t + 6, n, db - 6, (.8, 1.2), .7, .5, 4500, .3)
@move("open", 1.2, (12, 14, 16, 18, 20), "Lanterns go out one after another")
def huntress_put_out_the_lanterns():
    draw(0, -1, .8, .75); [m.put(c("torch", .6 * i, .5, 1., low=2500), .5 + 2.6 * i, -8, .5) for i in range(4)]; dusk(0, 14, -8, (1, 1.5), .9); m.strike(c("hinge", 0, .3, .9, low=2500), 4, -10, .6); loose(10.6, -1); fly(13, -1, 12)
    for i in range(5): t = 12 + 2 * i; boom(t, .4 + .7 * i, (98 - 6 * i, 42), .45, (("shatter", 1, W(r=.8 - .05 * i, low=3400)), ("cloth", 4, W(r=.36 - .02 * i, low=1700)), ("torch", 0, W(s=.5 * i, d=.25, r=.6, low=1500))), .5)      # a small burst, then dark
    splinters(22.5, 8, -1); drape(23, 0); night(12, 44, -2, .3); [ring("bronze", E3 * 1.5 * q, 26 + 3 * i, -9, 1.4, .9, False, 2200) for i, q in enumerate((1, .9, .75))]; bed("grind", 34, 48, -10, .5, .5, low=1000)
@move("open", 1.1, tuple(14 + 1.6 * i for i in range(6)), "Great bats swarm out and bite")
def huntress_a_bat_for_every_hat():
    m.put(c("cloth", r=.6, low=2500), 0, -4, .4); night(0, 14, -5, .5); beat("flock", 4, 16, -4, 9, .7, 2600, .9, .3, 14); beat("snipe", 6, 16, -10, 11, 1.1, 2600, .9, .4); [whistle(3 + 3 * i, -14, ((0, 3100), (.5, 3600), (1, 2800)), .07, .9) for i in range(3)]; breath(6, 13.5, -4, 200, 1000, "satin")
    for i in range(6): t = 14 + 1.6 * i; boom(t, .4 + .6 * i, (112 - 6 * i, 50), .38, (("wing_a", 4, W(r=.62 - .03 * i, low=2600)), ("cloth", 2, W(r=.6, low=3000)), ("scissors", 0, W(d=.3, r=.55, low=2600))), .6); [m.strike(c("wing_a", 0, .35, .85, low=2400), t + .5 + .45 * k, -5, .3) for k in range(2)]
    beat("wing_b", 22, 40, -1, 10, .85, 2400, .3, .35, 6); beat("snipe", 24, 40, -11, 9, 1.2, 3000, .3, .6); [m.strike(c("wing_a", r=.55, low=1900), 26 + 3 * i, -3 - i, .4) for i in range(4)]; drape(41, -2, .4); dusk(12, 46, -9)
@move("open", 1.4, (16,), "Silver bells ring, the snare springs")
def huntress_snare_with_silver_bells():
    m.put(c("rope_slide", 0, .8, .9, low=2400), 0, -7, .3); ring("silver", E3 * 12, .4, -1, None, .9, False, 6000); [m.put(c(("creak_a", "creak_c", "creak_b", "wicker")[i], .1, .8, .6 + .05 * i, low=2000), 3 + 2.6 * i, -4, .4) for i in range(4)]; wire(E3, 4, 15.5, -9, .97, .8, .5, 2500); m.strike(c("leaves", .2, .3, .9, low=3500), 13.3, -5, .3)      # one foot moves
    boom(16, 5, (104, 40), .7, (("bow_b", 3, W(r=.45, low=2800)), ("splinter", 0, W(d=.5, r=.8, low=2800)), ("swing_a", 3, W(r=.6, low=3000)), ("tree_hit", 1, W(d=.6, r=.7, low=2600))), .1); [pluck(E3 * q, 16.3 + .4 * i, -2, 1.2, 1.3, 1.1, .5) for i, q in enumerate((1, 1.2, 1.5, 1.8))]; air(18, 1, 1500, 300, 10, .2)
    bells(16.2, 40, 38, -9, .5); m.strike(c("jingle", 0, 2.2, .8, low=6000), 16.4, -6, .7); [(air(24 + 7 * i, -4 - i, 300, 800, 7, .5), bells(23 + 7 * i, 27 + 7 * i, 6, -10 - i, 1.), m.put(c("creak_a", .4 * i, .7, .6, low=1800), 23 + 7 * i, -7, .4)) for i in range(4)]; dusk(16, 56, -9, (1, 1.2, 1.5), .2); bells(50, 64, 5, -9, 1.)
@move("open", 1.1, (7,), "Black panther bounds past")
def huntress_a_black_cat_crosses():
    cat(0, -2, .55, .2, .7, 1200); purr(0, 7, -3, 26); breath(0, 6.5, -3, 150, 700, "satin", 1.6)
    boom(7, 2, (98, 38), .7, (("tiger", 4, W(d=.9, r=.68, low=2200)), ("cloth", 3, W(r=.4, low=1800)), ("scissors", 1, W(d=.3, r=.7, low=3000))), .12); air(9, 1, 250, 1100, 9, .4, "satin")
    [(m.strike(c("thump_b", r=.75, low=1100), 12.6 + 5.2 * i, 0 - i, .3), m.strike(c("cloth", r=.45, low=1700), 12.6 + 5.2 * i, -1 - i, .3), air(15 + 5.2 * i, -2 - i, 250, 900, 7, .4, "satin"), [air(13.2 + 5.2 * i + .5 * k, -6, 2400, 1200, 2.5, .3, "gale") for k in range(3)]) for i in range(2)]; purr(22, 42, -1, 23); cat(27, -5, .5, .3, .9, 900); dusk(6, 36, -10, (1, 1.2, 1.5), .3)      # it stretches, yawns
@move("small", 1.3, (14,), "Branches weave a hunter's hide")
def huntress_hunters_blind():
    [m.strike(c("splinter", .2 * i, .25, .9 + .05 * i, low=2800), .4 + 1.7 * i, -4, .3) for i in range(7)]; bed("wicker", 0, 14, -1, .7, .8, low=2600); bed("leaves", 0, 14, -4, .6, .8, low=3200); [m.put(c("creak_c", .3 * i, .5, .8 - .08 * i, low=2200), 2 + 3.6 * i, -3, .3) for i in range(3)]
    boom(14, 2, (92, 40), .7, (("cloth", 3, W(r=.3, low=1700)), ("tree_hit", 2, W(d=.6, r=.65, low=2200)), ("foliage", 2, W(d=.8, r=.7, low=3000))), .2); drape(15, 0, .3); draw(20, -3, .6, .85); dusk(14, 54, -7, (1, 1.5, 2.4), .2); night(14, 52, -8)
    [(m.strike(c("arrow_wood", 0, .4, .8, low=2600), 26 + 6 * i, -3 - i, .4), m.strike(c("spring_b", 0, .4, .8, low=2000), 27 + 6 * i, -6 - i, .3), m.strike(c("leaves", .5 * i, .4, .9, low=3400), 26.5 + 6 * i, -4 - i, .3)) for i in range(3)]; ring("silver", E3 * 9, 30, -12, None, 1., False); bed("leaves", 46, 66, -3, .3, .8, low=3200)
@move("cave", 1.4, (22,), "Well crank squeals, the moon comes up")
def huntress_moon_in_the_well():
    m.put(c("hinge", .1, .9, .7, low=2600), 0, -2, .5); [(m.put(c("hinge", .2, .35, .75 + .06 * (i % 2), low=2300), 5 + 3.2 * i, -6, .5), m.strike(c("switch", 0, .25, .6, low=2500), 6.4 + 3.2 * i, -6, .5)) for i in range(5)]; [m.put(c("cave_drop", 0, 1.6, .9 + .1 * i, low=3500), 3 + 5 * i, -7, 1.) for i in range(3)]; rise_("bowl_sing", E2 * 1.5, E3 * 1.5, 6, 21.5, -5, (1, 1.5), 1800, .8); breath(10, 21.4, -1, 900, 140, "gale", 2.); night(8, 30, -4, .7)
    boom(22, 2, (84, 32), 1., (("cloth", 4, W(r=.25, low=1400)), ("thump_a", 1, W(r=.5, low=1000)), ("wing_a", 2, W(r=.3, low=1300))), .15, wet=.5); air(26, 1, 1000, 160, 14, .2, "satin", .5)
    dusk(22, 48, -3, (1, 1.5, 2, 3), .5); [ring("silver", E3 * 6 * q, 30 + 2.6 * i, -7, None, 1., False, 5000) for i, q in enumerate((1, 1.2, 1.5, 1.35))]; boom(44, -2, (110, 60), .5, (("splash", 1, W(r=.7, low=3500)), ("glass_a", 0, W(r=.6, low=3500))), .6); bells(44.5, 52, 8, -8); beat("ratchet", 48, 57, -3, 9, .7, 3000, .3, .5, 18); m.put(c("hinge", .2, .5, .9, low=2500), 49, -8, .5); m.put(c("cave_drop", 0, 1.8, .55, low=2200), 58, 0, 1.); m.put(c("blop", r=.5, low=1700), 58.4, -2, 1.)      # plop
@move("open", 1.4, (20, 30), "Twelve arrows leave at once")
def huntress_twelve_arrows_at_midnight():
    m.put(c("rope_slide", 0, .5, .9, low=2600), 0, -5, .3); [m.strike(c("arrow_wood", 0, .2, 1.2, low=3500), .6 + .7 * i, -8, .3) for i in range(5)]; draw(5, -3, .8, .65)
    for i in range(12): t = 4 + 14.6 * (i / 11) ** .7; ring("silver", E3 * 6 * (1, 1.2, 1.5)[i % 3], t, -8 + .3 * i, .8, .8, False, 5000); ring("clapper", 900, t, -7 + .3 * i, None, .4, False)      # each hour gets its gleam, quicker and quicker
    boom(20, 3, (96, 36), .8, (("bow_b", 4, W(r=.5, low=3000)), ("bow_a", 2, W(r=.6, low=3500)), ("cloth", 2, W(r=.35, low=1800))), .08); [pluck(E3 * q, 20 + .25 * i, 0, 1.2, 1.3, 1.1, .4, i == 0) for i, q in enumerate((1, 1.5, .75))]; [fly(21.5 + .8 * i, -1, 9, 300 + 60 * i, 1700 - 120 * i) for i in range(4)]
    [boom(26 + 1.333 * i, -4 + 1.4 * i, (90, 42), .4, (("thump_b", 0, W(r=.7, low=1200)), ("cloth", 1, W(r=.45, low=1800)), ("arrow_wood", 0, W(r=.7, low=2200))), .8) for i in range(4)]; m.strike(c("cloth", r=.28, low=1500), 30, 1, .5); m.strike(c("tree_hit", 0, .5, .7, low=2000), 30, 0, .5); ring("temple", E3, 31, -5, 3., 1., False, 1500); night(24, 54, -5, .3); dusk(20, 54, -8)
@move("open", 2., (62,), "The moon flies as an arrow")
def huntress_night_without_moon():
    ring("silver", E3 * 6, 0, -5, None, 1.2, False, 5000); [m.put(c("rope_slide", 0, .5, .6 + .05 * i, low=2000), 2 + 4.5 * i, -9, .6) for i in range(5)]; [ring("silver", E3 * 6 * q, 5 + 4.2 * i, -9, None, 1.2, False, 4500) for i, q in enumerate((1.2, .9, 1.5, 1.2, 1.35, 1, 1.8, 1.5))]; dusk(0, 60, -5, (.5, 1, 1.2, 1.5, 2.4), .85); bed("wind", 0, 60, -9, .5, .6, low=700)      # gold stitches, the moon above
    draw(34, 0, .8, .5); draw(48, 0, .75, .6); m.put(c("creak_b", 0, 1., .45, low=1500), 42, -2, .5); [drape(40 + 6 * i, -2 + .5 * i, .24 - .02 * i, 1100) for i in range(3)]; night(28, 62, -3, .85, .35, 800); rise_("bowl_sing", E3, E3 * 3, 38, 60.5, -5, (1, 1.5), 2400, .7); breath(50, 61.2, -2, 900, 160, "satin", 2.)      # night comes down as cloth, the moon sits on the string
    boom(62, 6, (72, 25), 1.8, (("bow_b", 4, W(r=.36, low=2600)), ("cloth", 2, W(r=.22, low=1300)), ("thunder_a", 0, W(d=1.6, r=.5, low=1500)), ("tree_hit", 1, W(r=.5, low=2000))), .04, wet=.5); pluck(E2, 62, 1, 2.2, 1.4, 1., .5, True); air(67, 4, 1800, 200, 26, .2, "gale", .4, 1.9); m.strike(tone("bowl_high", E3 * 4, d=3.4, low=3500), 62, 0, 1.); [m.strike(c("wing_a", r=.4, low=1200), 65 + 2.6 * i, -4 + .3 * i, .6) for i in range(5)]
    boom(78, 1, (80, 32), 1.2, (("shatter", 1, W(r=.6, low=3000)), ("ice_break", 1, W(r=.5, low=2800)), ("stones", 0, W(d=1.2, r=.7, low=2600))), .3, wet=.8); bells(79, 94, 16, -7, .7, E3 * 9, 1.2); [drape(84 + 3.4 * i, 0 - i, .24, 1100) for i in range(4)]; m.strike(c("door_slam", r=.42, low=900), 97, 0, .9); dusk(84, 138, -4, (.5, 1, 1.5, 2.4), .3); ring("silver", E3 * 6, 106, -8, None, 1.4, False, 4500)      # shut like a book; up there it hangs again
@move("open", 1.6, (42,), "The night sky is hauled down")
def huntress_pull_down_the_sky():
    draw(0, -1, .5, .9); loose(5.5, 0); fly(8, -1, 10, 300, 1400); m.put(c("rope_slide", 0, 1.3, 1., low=2600), 6, -5, .3); ring("silver", E3 * 6, 14, -4, None, 1.2, False, 5000); m.strike(c("metal_b", 0, .5, .8, low=2800), 14, -5, .9); wire(E3 * .75, 14, 36, -8, .96, .8, .6, 1600)      # it catches, the rope goes tight
    [(m.put(c("rope_slide", 0, .9, .5, low=1700), 17 + 9 * i, -1, .3), m.put(c("creak_a", .4 * i, 1., .5, low=1600), 18 + 9 * i, -1 + i, .5), m.put(c("satin", .5, .6, .4, low=1500), 22 + 9 * i, -3 + i, .7)) for i in range(2)]; m.strike(c("cloth", r=.3, low=2400), 34, 0, .9); breath(31, 41.3, 0, 900, 130, "satin", 2.); night(28, 44, -2, .9, .35)      # heave, heave; it tears loose
    boom(42, 5, (68, 26), 1.5, (("cloth", 5, W(r=.2, low=1200)), ("wing_a", 3, W(r=.24, low=1100)), ("thump_a", 2, W(r=.42, low=900)), ("coal", 0, W(d=1., r=.5, low=1500))), .06, wet=.4); air(48, 3, 700, 160, 22, .2, "satin", .4, 2., .45); sand(43, 58, -8, .15); rumble(42, 58, -5, .2)
    [ring("silver", E3 * 6 * q, 52 + 2.6 * i, -8 - .6 * i, None, 1.1, False, 4500) for i, q in enumerate((1.8, 1.5, 1.35, 1.2, 1, .9, .75))]; [drape(54 + 6 * i, -4, .3, 1200) for i in range(3)]; air(77, 0, 250, 1000, 12, .7, "satin", .4, 1.7, .7); m.put(c("satin", 0, 1., .6, low=2000), 70, -3, .4); ring("silver", E3 * 9, 82, -5, None, 1.2, False, 5000); dusk(42, 90, -9)
@move("open", 1.6, (26, 46), "The crescent moon swings through")
def huntress_the_moon_swings_low():
    links(.6, 14, 10, -4, .75, -.2, 3600); m.put(c("chain_b", 0, 1.4, .5, low=2400), 6, -4, .5); [m.put(c("creak_a", .3 * i, .9, .42, low=1500), 10 + 6 * i, -4, .5) for i in range(2)]; dusk(0, 74, -7, (.5, 1, 1.5, 2.4), .5); breath(16, 25.4, -1, 140, 900, "gale", 2.); ring("bronze", E2 * 2, 1, -6, 2.5, 1., False, 1500)
    for i, t in enumerate((26, 46)): boom(t, 4 + 1.5 * i, (78 - 6 * i, 27), 1.1, (("swing_slow", 2, W(d=1.2, r=.55, low=2400)), ("sword_ring", 0, W(r=.42, low=2800)), ("cloth", 3, W(r=.26, low=1500)), ("wing_a", 2, W(r=.3, low=1500))), .08); air(t + 2, 4, 220, 1300, 20, .4, "gale", .4, 1.8, f3=260); ring("bronze", E3 * (1, .75)[i], t, 0, 2.6, .8, True, 2400); beat("satin", t, t + 12, -4, 4, .45, 1700, .3)
    m.put(c("creak_a", .8, 1., .36, low=1300), 37, -2, .6); links(36, 41, 3, -5, .5); ring("silver", E3 * 6, 38, -9, None, 1.2, False, 4500); links(58, 78, 13, -4, .6, .5, 3600); m.put(c("creak_c", 0, .8, .6, low=1900), 58, -5, .5)

# ---- Titan of Ash: deep stone steps, bronze knocks, sand and ash, chains, crumbling masonry, one huge low voice; notes on C
C2, C3 = 65.4, 130.8
def step(t, db, r=.42, wet=.35): m.strike(c("thump_a", r=r, low=1100), t, db, wet); m.strike(c("brick", r=r, low=1700), t, db - 3, wet); m.put(sub(.5, 82, 34), t, db - 4, .2)
def bronze(hz, t, db, wet=.6, low=2600, hit=False, d=None): ring("bronze", hz, t, db, d, wet, hit, low)
def rubble(t0, t1, n, db, r=(.45, .85), dense=.6): grains("stones brick thump_b ice_rock", t0, t1, n, db, r, dense, .3, 2600, .5)
def crack_(t, db, r=.55): m.strike(c("ice_crack", r=r, low=2800), t, db, .4); m.strike(c("splinter", 0, .3, r, low=2000), t, db - 3, .4); sand(t, t + 9, db - 7, .1)
def glow(t0, t1, db, notes=(1, 1.5, 2, 2.5), peak=.4): hum(C3, t0, t1, db, "bowl_low", peak, notes, .7, 1300)
def masonry(t0, t1, db, r=.6): bed("collapse", t0, t1, db, .25, r, low=2400); bed("stones", t0, t1, db - 2, .25, r + .05, low=2600)
@move("open", 1.3, (14,), "Colossal stone hand pushes")
def titan_the_hand_says_no():
    m.put(c("grind", .5, 1.4, .5, low=1200), 0, 0, .4); sand(0, 14, -7, .5); [crack_(2.5 + 2.8 * i, -6 + i, .7 - .07 * i) for i in range(4)]; glow(0, 16, -6, (1, 1.5, 2), .9); breath(6, 13.4, -4, 110, 500, "gale")
    boom(14, 5, (72, 26), 1.1, (("slide", 2, W(r=.5, low=1700)), ("collapse", 1, W(d=1., r=.6, low=1900)), ("brick", 3, W(r=.4, low=1900)), ("wing_a", 1, W(r=.26, low=1200))), .1); air(18, 2, 160, 700, 16, .25, "gale", .35, 1.9); bronze(C3, 14, -3, .7, 1500, True)
    sand(15, 50, -3, .2); m.strike(c("stones", 0, .8, .6, low=2200), 27, -2, .4); step(28, -4, .6); rubble(32, 48, 12, -5, dense=.8)
@move("open", 1.2, (20,), "Battering ram strikes, foe after foe")
def titan_ram_for_the_gate():
    [m.put(c("hinge", .1, .6, .55 + .05 * i, low=2000), 0 + 5 * i, -3, .4) for i in range(3)]; bed("grind", 0, 14, -3, .5, .55, low=1300); [step(1.5 + 4 * i, -5, .55) for i in range(3)]; links(7, 14, 5, -3, .5, 0, 2600); m.put(c("creak_a", .2, 1., .4, low=1500), 11, -1, .4); air(17.5, -2, 150, 500, 9, .7)      # wheels squeal, it is drawn back on its chains
    boom(20, 5, (84, 28), 1., (("tree_hit", 3, W(r=.45, low=2400)), ("gate", 2, W(d=1.2, r=.45, low=2200)), ("thump_a", 1, W(r=.45, low=1100))), .08); bronze(C3 * .75, 20, 2, .5, 2400, True); bed("grind", 20, 40, -2, .3, .7, low=1500)
    [(boom(26 + 5.5 * i, -1.5 - i, (88, 34), .6, (("tree_hit", 1, W(r=.55, low=2000)), ("thump_b", 1, W(r=.5, low=1200))), .6), bronze(C3 * (.8, .7)[i], 26 + 5.5 * i, -2 - i, .5, 2000, True)) for i in range(2)]; sand(20, 44, -5, .25)
    m.strike(c("tree_hit", 0, .6, .7, low=2200), 40, -3, .4); [ring("bamboo", 170, 41 + 1.4 * i * (1 - .06 * i), -7 - .4 * i, None, .4, False, 1800) for i in range(6)]; m.strike(c("collapse", .2, 1.6, .7, low=2300), 46, -1, .4); m.put(c("nuts", 1, 1.2, .5, low=1800), 49, -8, .4)
@move("open", 1.4, (20,), "Foot of the colossus steps down")
def titan_one_foot_of_the_colossus():
    m.strike(c("stones", 0, .6, .7, low=2200), .5, -4, .4);     rumble(0, 20, -2, .8, .5); breath(1, 19.2, 0, 420, 70, "gale", 2.); [m.put(c("grind", .5 + i, .45, .45, low=900), 7 + 3.6 * i, -5, .5) for i in range(3)]; bird(.3, -9, .1, .4, 1.); sand(6, 20, -9, .8)      # the bird on the ankle flies; it stops, moves its toes
    boom(20, 7, (56, 20), 1.7, (("thump_a", 4, W(r=.3, low=900)), ("door", 2, W(d=1.4, r=.42, low=1500)), ("collapse", 0, W(d=1.4, r=.5, low=1700)), ("brick", 2, W(r=.34, low=1500))), .05, wet=.4); air(26, 3, 140, 650, 24, .2, "gale", .4, 2.); sand(21, 48, -2, .2); rubble(22, 32, 10, -4)
    m.put(c("grind", 1, 1.8, .42, low=1100), 31, 0, .4); m.strike(c("wing_a", r=.24, low=900), 42, -2, .5); air(44, -2, 120, 500, 14, .4, "gale"); sand(42, 66, -7, .3)
@move("hall", 1.6, (20,), "Bronze hourglass turns, time drags")
def titan_hourglass_of_ash():
    sand(0, 22, -3, .5, 2000, 5500); bronze(C3 * 2, .5, -7, 1., 2200); m.put(c("creak_a", 0, 1.6, .36, low=1200), 6, -2, .6); m.put(c("hinge", .1, .9, .4, low=1300), 9, -3, .6); breath(9, 19.3, -5, 300, 90, "gale"); rise_("bowl_sing", C3 * 1.5, C3, 6, 19.4, -6, (1, 1.5), 1300, .8)
    boom(20, 3, (70, 28), 1.4, (("gate", 1, W(d=1.4, r=.4, low=1700)), ("thump_a", 1, W(r=.4, low=900)), ("bell", 0, W(d=3, r=.5, low=1500))), .08, wet=.6); bronze(C3, 20, 3, .8, 2000, True, 3.)
    sand(20, 60, 0, .15, 2200, 6000); glow(20, 60, -4, (1, 1.2, 1.8), .3); [bronze(C3 * 1.5, t, -5 - i, 1., 1800, False, 1.6) for i, t in enumerate((27, 35.5, 46))]; [m.strike(c("switch", 0, .3, .5 - .05 * i, low=2000), 27 + 9 * i, -8, .9) for i in range(3)]      # time gets slower and slower
    ring("kernel", 800, 59, -5, None, 1.2, False); m.put(c("creak_b", 0, .9, .4, low=1300), 60, -5, .5); m.strike(c("shatter", r=.5, low=2200), 65, -4, .6); sand(64, 84, -5, .2)
@move("open", 1.3, (16,), "Drawbridge is hauled up and slams")
def titan_drawbridge_up():
    bronze(C3 * .8, .4, 0, .5, 2200, True); step(.4, -4, .6); bronze(C3 * .8, 3.6, 0, .5, 2200, True); step(3.6, -4, .6); m.put(c("grind", .5, .9, .6, low=1300), 4, -5, .3); links(5, 15, 11, -1, .5, .15, 2800); [m.put(c("creak_a", .4 * i, .7, .42, low=1500), 6 + 3.4 * i, -3, .4) for i in range(3)]; beat("ratchet", 5, 15.3, -6, 8, .5, 2200, .7, .3, 13)
    boom(16, 5, (74, 27), 1.2, (("door_slam", 3, W(r=.45, low=1700)), ("barn_door", 2, W(r=.45, low=2000)), ("gate", 2, W(d=1.2, r=.5, low=2200)), ("tree_hit", 1, W(r=.5, low=1900))), .1); air(20, 1, 150, 600, 15, .2, "gale"); sand(17, 40, -5, .2); bronze(C3 * .5, 16, -1, .7, 1500, True)
    [m.strike(c("arrow_wood", 0, .4, .6, low=1900), 27 + 5 * i, -4 - i, .5) for i in range(3)]; glow(20, 50, -8); links(45, 53, 10, -2, .65, -.15, 3000); m.strike(c("collapse", 0, 1.2, .6, low=1800), 53, -3, .4); sand(50, 78, -5, .3)
@move("open", 1.3, (20,), "A statue falls its whole length")
def titan_a_statue_falls_over():
    crack_(.6, 0, .6); sand(1, 18, -6, .5); crack_(5, -4, .5); m.put(c("grind", .5, 2.2, .4, low=1000), 5, -1, .4); m.put(c("creak_a", .4, 1.2, .3, low=900), 8, -4, .5); breath(6, 19.2, 1, 90, 480, "gale", 2.3); rumble(4, 20, -4, .9, .5)      # it leans, slowly, then faster
    boom(20, 6, (62, 22), 1.5, (("collapse", 3, W(d=2., r=.5, low=2100)), ("brick", 3, W(r=.38, low=1700)), ("stones", 1, W(d=1.4, r=.5, low=2200)), ("thump_a", 2, W(r=.34, low=900))), .06, wet=.4); air(26, 2, 140, 600, 22, .2, "gale", .35, 2.); masonry(20, 42, -1)
    [step(26 + 3.4 * i * (1 - .03 * i), -2 - 1.2 * i, .55 + .04 * i) for i in range(5)]; sand(22, 62, -3, .2); m.strike(c("cloth", r=.7, low=2200), 46, -6, .3); m.strike(c("cloth", r=.75, low=2200), 48.4, -7, .3)      # the head rolls on; a shoulder is brushed off
@move("hall", 1.5, (19, 22, 25, 28), "Bronze masks sing one note each")
def titan_masks_of_the_old_theatre():
    ring("clapper", 600, .4, -2, None, .8, False, 2600); step(.5, -4, .5);     m.put(c("satin", 0, .8, .5, low=1800), 0, -5, .4); sand(0, 18, -5, .4); [(bronze(C3 * q, 3 + 3.2 * i, -6, .9, 1800, False, 1.6), m.put(c("grind", .5 * i, .45, .7, low=1500), 3 + 3.2 * i, -7, .5)) for i, q in enumerate((1.5, 1.2, 1, .75))]; breath(9, 18.4, -4, 120, 500, "gale")      # four masks rise
    for i, q in enumerate((1.5, 1.2, 1, .75)):
        t = 19 + 3 * i; boom(t, 2 + .7 * i, (92 - 7 * i, 36), .6, (("metal_b", 0, W(r=.42, low=2200)), ("gate", 0, W(d=.7, r=.6, low=1900))), .5); bronze(C3 * q, t, 3 + .5 * i, .6, 2600, True, 1.8); air(t - 1.4, -5, 500, 250, 4, .6)
        say(t + 1.6, -1, C3 * q, 1.25, (((0, 600, 1300, 1), (1, 520, 1100, .7)), ((0, 380, 900, .5), (1, 330, 800, .3)), ((0, 640, 1050, 1), (1, 600, 1000, .9)), ((0, 300, 650, .2), (1, 280, 600, .1)))[i], wet=1., n=2, low=1900)      # laughing, weeping, raging, asleep
    [(crack_(43 + 2 * i, -4 - i, .6), bronze(C3 * (1.5, 1.2, 1, .75)[i] * .94, 45 + 2 * i, -6 - i, .8, 1700, False, 1.)) for i in range(4)]; sand(42, 74, -6, .3)
@move("hall", 2., (56,), "City walls rise, their figures wake")
def titan_the_walls_remember():
    step(.5, 0, .4); bronze(C2, .5, -4, 1., 1200, False, 3.); [m.put(c("grind", .5 + .5 * i, .7, .55 + .04 * (i % 3), low=1500), 3 + 5 * i, -5, .5) for i in range(5)]; glow(0, 58, -6, (1, 1.5, 2, 2.25), .9); sand(4, 56, -4, .7); rumble(16, 56, -3, .85, .5)      # the plan of a city; the ash trickles upwards
    for i in range(4): t = 26 + 6 * i; m.strike(c("collapse", 0, 1.2, .5, low=1500)[::-1], t + 4, -3 + .5 * i, .4); step(t + 4, -3 + i, .42); m.put(c("grind", .6 * i, 1.1, .42, low=1100), t, -1, .4)
    old_oath(20, 60, -7, C2, .9); breath(45, 55.2, -1, 100, 500, "gale", 2.)
    boom(56, 5, (62, 22), 1.8, (("thump_a", 3, W(r=.32, low=900)), ("gate", 1, W(d=1.8, r=.4, low=1700)), ("slide", 2, W(r=.45, low=1700)), ("bell", 0, W(d=3.4, r=.5, low=1500))), .07, wet=.55); bronze(C3, 56, 1, .9, 2000, True, 3.4); warm(C2, 57, 100, 0, (1, 1.5, 2, 2.5, 3), .2, AAH, 1., 1500)
    [(bronze(C3 * (1.5, 1.6875, 2, 1.5, 2.25, 2, 1.6875, 2.5)[i], 63 + 3.4 * i, -3 - .3 * i, .8, 2600, False, 1.3), m.strike(c("thump_b", r=.6, low=1100), 63 + 3.4 * i, -4, .5), m.strike(c("metal_a", 0, .3, .5, low=2000), 63 + 3.4 * i, -8, .5)) for i in range(8)]; lyre(C3, (1, 1.5, 2, 2.5), 91, -4, .6, 3., False, 1.)      # shield after shield is lifted
    m.strike(c("howl", .9, .25, 1.5, low=1800), 96, -11, 1.1); sand(92, 150, -3, .3); warm(C2, 90, 146, -5, (1, 1.5, 2.25), .3, OOH, 1., 1100); rubble(98, 116, 6, -9)      # the old dog
@move("open", 1.7, (36, 41, 46, 51, 56), "Aqueduct collapses arch by arch")
def titan_the_aqueduct_comes_down():
    [(step(.6 + 3 * i, -4 + .6 * i, .5), m.put(c("grind", .4 * i, .7, .5, low=1300), .6 + 3 * i, -4, .4)) for i in range(6)]; bed("stream", 8, 34, -5, .5, .6, low=2000); glow(6, 34, -7, (1, 1.5, 2.25, 3), .7); bed("gale", 0, 36, -9, .5, .8, low=1200); crack_(27, 1, .5); crack_(30.5, 0, .42); m.put(c("creak_a", .4, 1., .28, low=800), 29, -3, .5); sand(27, 40, -5, .5)      # beautiful for one breath; then a crack runs up
    for i, t in enumerate((36, 41, 46, 51, 56)): boom(t, 2 + 1.1 * i, (76 - 4 * i, 28 - i), .9 + .1 * i, (("collapse", 2, W(s=.3 * i, d=1.2, r=.62 - .03 * i, low=2200)), ("brick", 2, W(r=.5 - .03 * i, low=1900)), ("stones", 1, W(s=.4 * i, d=1., r=.6, low=2400))), .35)
    bed("geyser", 40, 76, 0, .35, .45, low=1600); masonry(38, 72, -1, .55); sand(40, 96, -3, .4); rumble(36, 74, -2, .5, .5); m.put(c("grind", 2, .8, .4, low=900), 73, -4, .5); boom(78, 1, (74, 28), .9, (("collapse", 2, W(d=1.4, r=.6, low=1900)), ("brick", 1, W(r=.5, low=1700))), .5); rubble(80, 98, 8, -7)      # the last arch thinks, falls
WORD = ((0, 560, 900, 1), (.25, 520, 860, .9), (.55, 400, 720, .5), (1, 250, 600, .05))      # it starts wide open and closes to a hum
@move("cave", 2., (38,), "The buried head speaks one word")
def titan_the_buried_head_speaks():
    rumble(0, 34, -1, .5, .5); sand(0, 30, -2, .5); m.put(c("grind", .5, 2.4, .42, low=1100), 0, -2, .5); [step(3 + 5 * i, -5 + i, .4) for i in range(3)]; rubble(4, 20, 9, -7, dense=1.); [m.put(c("grind", 3, .6, .35, low=700), 17 + 3 * i, -4, .6) for i in range(2)]; glow(14, 38, -6, (1, 1.5), .9)      # it lifts itself out, opens its eyes
    say(20, -1, C2 * .8, .85, ((0, 300, 1100, .3), (1, 550, 1400, .8)), ((0, .9), (1, 1.1)), .9, 2, 1300, .8); breath(20, 37.2, 2, 700, 110, "gale", 1.7); sand(20, 37, -2, .9)      # breathes in
    say(38, 6, C2 * .84, 2.2, WORD, ((0, 1.04), (.3, 1), (1, .82)), .5, 2, 2200, .02, hit=True); say(38, 1, C2 * 1.68, 1.5, WORD, ((0, 1.04), (.3, 1), (1, .82)), .6, 3, 1900, .02, hit=True); boom(38, 3, (60, 24), .7, (("thump_a", 2, W(d=.3, r=.34, low=900)), ("thunder_a", -4, W(d=1.4, r=.45, low=1300))), .06, wet=.5, thud=None); bronze(C2, 38, -3, 1., 900, True, 3.)      # one word
    air(45, -3, 130, 620, 34, .2, "gale", .45, 2.); sand(39, 74, -6, .2); rubble(42, 60, 12, -6); m.put(c("grind", 1, 2.4, .4, low=1000), 66, -3, .5); step(70, -4, .42); sand(66, 110, -6, .4)

# ---- Celestial Lancer: glass chimes, a music box, a barrel organ, fireworks, carousel horses, rushing satin, a bright fanfare; notes on D
D4 = 293.7
def rush(t, db, d=12, hi=1700, r=.75, pk=.35): air(t, db, 320, hi, d, pk, "satin", .35, 1.8, r, f3=480); air(t, db - 3, 250, hi * .7, d, pk, "gale", .3, 1.6)
def glint(hz, qs, t, dt, db, low=5500, d=1.6): [chime(hz * q, t + dt * i, db - .3 * i, low=low, d=d) for i, q in enumerate(qs)]
def pop(t, db, r=1., duck=.2, extra=()): boom(t, db, (105 * r, 42 * r), .6, (("fire_hit", 1, W(d=.6, r=.75 * r, low=2600)), ("door", 0, W(d=.7, r=.8 * r, low=2600))) + tuple(extra), duck, wet=.5)
def crystal(t, db, r=.8, n=8): m.strike(c("shatter", r=r, low=4500), t, db, .45); grains("glass_b glass_a", t + .5, t + 8, n, db - 6, (.8, 1.4), .6, .6, 5000, .4)
TROT = (1, 1.25, 1.5, 1.6667, 1.5, 2, 1.875, 1.5)      # the fair's own little figure
@move("open", 1.3, (13,), "Lance of crystal shoots out and breaks")
def lancer_twelve_paces_of_crystal():
    chime(D4 * 3, .2, -4, d=1.4); glint(D4, (1, 1.25, 1.5, 2, 2.5, 3), 2, 1.7, -6); hum(D4, 0, 13, -5, "glass_rub", .95, (1, 1.5), .6, 3000); breath(3, 12.4, -3, 260, 1500, "satin", 1.8)
    boom(13, 2, (104, 40), .7, (("sword_draw", 0, W(d=.8, r=.8, low=4200)), ("swing_a", 3, W(r=.6, low=3000)), ("ice_break", 0, W(r=.7, low=3400))), .1); rush(15.5, 1, 11, 1900); [ring("chime", D4 * q, 13, 1 - i, 2., .7, True, 5000) for i, q in enumerate((1, 1.5, 2.5))]
    chime(D4 * 4, 23, -2, d=1.6); m.strike(c("ice_crack", r=.9, low=4200), 25.5, -4, .4); crystal(27, 0, .85, 14); glint(D4 * 2, (2, 1.667, 1.5, 1.25, 1), 28, 1.7, -7)
@move("open", 1.2, (8,), "Crystal swan skims past")
def lancer_swan_in_a_paper_crown():
    chime(D4 * 2, .2, -4, d=1.2); say(1, -3, D4 * 1.02, .22, ((0, 700, 1300, 1), (1, 600, 1100, .8)), ((0, .9), (.4, 1.1), (1, .95)), .7, 1, 2600); breath(0, 7.4, -2, 260, 1300, "satin", 1.6)      # one soft honk
    boom(8, 1, (104, 44), .6, (("wing_a", 4, W(r=.55, low=2800)), ("splash", 1, W(r=.7, low=3800)), ("swing_b", 1, W(r=.6, low=2800))), .15); rush(13, 2, 18, 1700); bed("stream", 8, 26, -4, .3, .9, low=3200); [m.strike(c("wing_a", r=.55 - .03 * i, low=2200), 14.5 + 5.5 * i, -1 - i, .4) for i in range(3)]
    glint(D4 * 2, (1, 1.5, 1.25, 2, 1.667, 2.5), 9, 2.1, -6); [m.put(c(("page_a", "page_b", "page_c")[i], 0, .4, 1., low=4500), 29.5 + 2.4 * i, -2 - i, .4) for i in range(3)]; chime(D4 * 3, 37, -7, d=1.4)      # folds up like paper
@move("open", 1.1, tuple(14 + 1.8 * i for i in range(6)), "Sugar stars are batted away")
def lancer_handful_of_sugar_stars():
    m.put(c("page_c", 0, .4, 1.1, low=5000), 0, -4, .3); [(ring("kernel", 900 + 170 * (i * 3 % 4), .6 + 1.3 * i, -4, None, .3, False), m.strike(c("nuts", .3 * i, .12, .9, low=4500), .6 + 1.3 * i, -8, .3)) for i in range(7)]; glint(D4 * 2, (1, 1.25, 1.5, 1.667, 2, 2.5), 7, 1., -8); rush(12.6, -4, 5, 1200)
    for i, q in enumerate((1, 1.25, 1.5, 1.667, 2, 2.5)): t = 14 + 1.8 * i; boom(t, .3 + .6 * i, (118, 54), .35, (("arrow_wood", 1, W(r=.9, low=3400)), ("swing_a", -1, W(d=.3, r=.9, low=3000))), .6, thud=None); ring("clapper", 520 * (1 + .06 * i), t, 2 + .4 * i, None, .4, True, 3500); comb(D4 * q, t, -1, hit=True)      # tok, tok
    [(m.strike(c("coal", .2, .3, 1.3, low=3800), 26 + 1.9 * i, -3 - .3 * i, .4), pop(26 + 1.9 * i, -5 - .3 * i, 1.2, .9), chime(D4 * 2 * q, 26 + 1.9 * i, -6, d=1.)) for i, q in enumerate((2, 1.667, 1.5, 1.25, 1.125, 1))]; sparkle(26, 44, 24, -9)
@move("hall", 1.7, (16,), "Music box opens and plays")
def lancer_the_music_box_opens():
    [(m.strike(c("ratchet", .05 + .1 * i, .1, .85, low=3800), .3 + 1.5 * i, -1, .3), m.strike(c("clock_box", .5 * i, .3, .9, low=3500), .3 + 1.5 * i, -5, .3)) for i in range(7)]; m.put(c("creak_b", 0, .7, 1.1, low=2600), 11, -5, .4); breath(9, 15.3, -6, 250, 1000, "satin")      # seven clicks
    boom(16, -1, (96, 46), .7, (("cloth", 2, W(r=.45, low=2400)), ("door_slam", -2, W(r=.9, low=1800))), .15, thud=-4); tune(comb, D4, (1, 1.5, 2, 2.5), (16, 16, 16.1, 16.2), 2, hit=True); warm(D4 / 2, 16, 56, -7, (1, 1.25, 1.5), .3, OOH, .8, 1700)
    ts = np.cumsum([19.5] + [2.1 + .16 * i for i in range(12)]); tune(comb, D4 * 2, (1.25, 1.5, 1.6667, 1.5, 1.125, 1.3333, 1.25, 1, 1.125, .8333, .9375, 1.25, 1), ts, -1, .15); tune(comb, D4, (1, 1.25, .8333, 1.25, .75, 1), ts[::2][:6], -4); bed("clock_box", 17, 56, -9, .3, .8, low=2600)      # slower, slower
    rush(27, -5, 14, 900); m.put(c("creak_b", .1, .6, 1., low=2200), 56, -7, .4); m.strike(c("door_slam", r=1.1, low=1500), 61, -4, .5)
@move("hall", 1.4, (18,), "Kaleidoscope clicks, glass tumbles")
def lancer_kaleidoscope():
    m.put(c("hinge", .1, .4, 1., low=3000), 0, -5, .4); hum(D4, 0, 20, -6, "glass_rub", .9, (1, 1.25), .6, 2600); grains("glass_b glass_a ice_crack", 2, 16, 16, -7, (.9, 1.5), 1.5, .5, 5000, .3); ring("bronze", D4, 6, -6, 1.6, .7, False, 2600); breath(8, 17.4, -4, 300, 1300, "satin")
    for i, t in enumerate((18, 30, 42)): (boom(t, 2, (98, 42), .7, (("switch", 3, W(r=.7, low=3400)), ("shatter", 1, W(r=.75, low=3800)), ("metal_b", 0, W(r=.6, low=2800))), .15) if i == 0 else m.strike(c("switch", r=.75, low=3400), t, 0, .5)); [ring("chime", D4 * q * (1, 1.125, .8889)[i], t + .1 * k, (0, -4, -5)[i] - .5 * k, 2., .8, i == 0, 5000) for k, q in enumerate((1, 1.25, 1.5, 1.875, 2.5))]; grains("glass_b glass_a", t + 1, t + 8, 9, -6 - i, (.9, 1.5), .7, .5, 5000, .3); beat("nuts", t + 1, t + 7, -9, 9, .8, 3500, .2)      # a new flower at every turn
    grains("glass_b glass_a brick ice_rock", 52, 60, 22, -3, (.9, 1.5), 1.3, .5, 4800, .25); m.strike(c("glass_a", r=.8, low=4000), 60.5, -3, .6)
@move("open", 1.5, (24,), "Heart firework bursts")
def lancer_firework_with_a_heart():
    m.strike(c("page_c", 0, .3, .8, low=4000), .4, -4, .3); m.put(c("match", 0, .5, 1., low=4500), 0, -4, .3); bed("fuse", 0, 8, -3, .5, .9, low=4500); m.strike(c("fire_whoosh", 0, .9, .9, low=3500), 6, 0, .4); whistle(6, -4, ((0, 620), (.3, 1050), (.5, 960), (.75, 1400), (1, 1500)), .62, 1.); bed("fuse", 6, 19, -5, .5, 1.1, low=4500); whistle(20, -7, ((0, 1500), (1, 760)), .18, 1.)      # it wobbles off, stops, thinks, dives
    pop(24, 5, .8, .05, (("thunder_b", 1, W(d=1.4, r=.8, low=3000)),)); [ring("chime", D4 * q, 24, -1 - .5 * i, 2.4, .9, True, 4800) for i, q in enumerate((1, 1.25, 1.5, 2))]; warm(D4 / 2, 24, 50, -5, (1, 1.25, 1.5, 2), .12, AAH, .9, 1900); sparkle(26, 52, 70, -3, 5000, .5, .8); pop(30, -3, 1.2, .8); m.put(c("fuse", .5, 3, .8, low=4200), 27, -5, .5)
    glint(D4 * 2, (2.5, 2, 1.667, 1.5, 1.25, 1), 30, 2.6, -8); m.strike(c("arrow_wood", 0, .4, 1., low=3000), 51, -4, .4); ring("bamboo", 480, 52.6, -6, None, .4, False)      # the stick comes down last
@move("hall", 1.5, (20,), "Fanfare, prize rosettes fly")
def lancer_first_prize_for_everyone():
    for q, t, d in ((1, 0, .13), (1, 2.4, .1), (1.25, 4, .16), (1.5, 7, .3), (1.3333, 11.6, .12), (1.6667, 13.6, .36)): brass(D4 * q, t, d, 0, .7); brass(D4 * q * .75, t, d, -5, .7, 3200)      # a short fanfare
    rush(16.5, -2, 8, 1300); boom(20, 2, (108, 54), .5, (("cloth", 3, W(r=.6, low=3000)), ("page_a", 0, W(d=.4, r=.8, low=3500))), .2, thud=-5); [brass(D4 * q, 20, .7, 0 - i, .8, hit=True) for i, q in enumerate((2, 1.5, 1.25, 1))]; [ring("chime", D4 * q * 2, 20, 0 - i, 2., .8, True, 5200) for i, q in enumerate((1, 1.5))]
    warm(D4 / 2, 20, 50, -6, (1, 1.25, 1.5, 2, 2.25), .15, AAH, .8, 1900); [(m.strike(c("cloth", r=.75, low=3200), 23 + 1.9 * i, -4 - .5 * i, .3), chime(D4 * 2 * q, 23.4 + 1.9 * i, -6 - .3 * i, d=1.2)) for i, q in enumerate((1.25, 1.5, 1.667, 2, 2.25))]; beat("satin", 28, 56, -7, 5, 1., 3500, .3)
@move("open", 2., (56, 64), "Comet charges down the lane")
def lancer_comet_charge():
    chime(D4 * 2, .2, -4, wet=1.2); [chime(D4 * q, 4 + 4.2 * i, -6, wet=1.2) for i, q in enumerate((1, 1.5, 1.25, 1.667, 2, 1.875, 2.5))]; warm(D4 / 4, 0, 58, -5, (1, 2, 3, 4, 5), .9, OOH, .9, 1700); [m.strike(c("cloth", r=.7, low=3000), 12 + 3.6 * i, -7 + .3 * i, .5) for i in range(8)]; beat("satin", 18, 56, -4, 4, .8, 2600, .95, .4, 12)      # crown of stars; pennants stream back
    [brass(D4 * q, t, d, -5, 1.) for q, t, d in ((1, 33, .14), (1.25, 35.6, .14), (1.5, 38, .4))]; rise_("glass_rub", D4 / 2, D4 * 2, 30, 55, -3, (1, 1.5), 3000, .6); bed("fire_bush", 28, 56, -5, .9, .8, low=2600); breath(40, 55.3, 1, 180, 1500, "gale", 2.)
    boom(56, 4, (88, 30), 1.1, (("fire_hit", 2, W(r=.55, low=2800)), ("thunder_b", 1, W(d=1.2, r=.75, low=3000)), ("swing_slow", 2, W(d=1., r=.7, low=2800))), .07); rush(59, 3, 10, 2000, .8, .4); beat("gallop", 56, 64, -6, 12, 1.2, 2000)
    boom(64, 6, (76, 26), 1.7, (("thunder_a", 2, W(d=2., r=.65, low=3000)), ("shatter", 1, W(r=.6, low=3800)), ("fire_hit", 2, W(r=.45, low=2400))), .25, wet=.5); [ring("chime", D4 * q, 64, 1 - .7 * i, 3., 1., True, 4800) for i, q in enumerate((1, 1.25, 1.5, 2, 3))]; [brass(D4 * q, 64, 1.1, -3 - i, 1., hit=True) for i, q in enumerate((2, 1.5, 1.25))]
    air(71, 3, 280, 1500, 34, .2, "satin", .45, 1.9, .7, f3=350); sparkle(66, 100, 70, -5, 5000, .6); warm(D4 / 2, 65, 116, -2, (1, 1.25, 1.5, 2, 2.5), .12, AAH, .9, 1900); glint(D4 * 2, (2.5, 2, 1.875, 1.5, 1.667, 1.25, 1), 72, 4., -6, d=2.); m.put(c("sword_slide", 0, .6, .7, low=3200), 88, -7, .7); [cloth(92 + 5 * i, -6 - i, .5, 2000) for i in range(3)]
@move("hall", 1.9, (44,), "Great chandelier falls and shatters")
def lancer_the_chandelier_comes_down():
    [(m.put(c("match", .05, .25, 1.2, low=3500), .1 + 3.2 * i, -7, .6), chime(D4 * 2 * q, .4 + 3.2 * i, -5, d=1.8)) for i, q in enumerate((1, 1.25, 1.5, 1.875, 2, 2.5))]; grains("glass_b glass_a", 6, 34, 26, -9, (1., 1.6), 1.2, .8, 5200, .35); [m.put(c("creak_a", .3 * i, .9, .55, low=1700), 14 + 7 * i, -5, .5) for i in range(3)]; warm(D4 / 4, 0, 36, -8, (1, 2, 3), .7, OOH, .9, 1100)      # light after light; it sways
    air(31, -1, 500, 1800, 6, .5); m.strike(c("sword_ring", 0, .8, .9, low=4500), 32, -3, .6); m.strike(c("bow_b", r=.6, low=3000), 34, 0, .5); pluck(D3, 34, -2, .9, 1.5); breath(34.5, 43.3, 2, 250, 1300, "gale", 2.2); beat("glass_a", 35, 43, -6, 7, 1.1, 4500, .9)      # the rope parts
    boom(44, 6, (74, 26), 1.6, (("shatter", 3, W(r=.6, low=4500)), ("gate", 2, W(d=1.4, r=.6, low=2600)), ("collapse", 1, W(d=1.4, r=.7, low=2400)), ("glass_a", 0, W(r=.6, low=3800))), .06, wet=.5); m.strike(c("shatter", r=.8, low=4500), 46.4, 1, .5); grains("glass_b glass_a shatter ice_break", 45, 60, 34, -3, (.7, 1.4), .6, .5, 4800, .4); [ring("chime", D4 * q, 44, -2 - i, 3., 1., True, 4500) for i, q in enumerate((1, 1.5, 2.5))]; air(50, 2, 250, 1200, 22, .2, "fire_bush", .4)
    glint(D4 * 2, (2, 1.5, 1.25, 1), 60, 3., -8); [ring("chime", D4 * 3.5, 70 + 1.25 * i * (1 - .035 * i), -8 - .3 * i, .5, .8, False, 5000) for i in range(9)]; ring("chime", D4 * 3, 83, -4, 1.4, 1., False, 5000)      # one drop rolls away, spins, falls over
@move("open", 1.9, (34, 49, 64), "Carousel horses gallop outwards")
def lancer_last_ride_of_the_carousel():
    organ(D4 * 1.06, 0, .22, -1); organ(D4 * 1.41, 4, .2, -2); m.strike(c("switch", r=.8, low=3000), 7, -5, .3); m.put(c("creak_b", 0, .7, .9, low=2200), 8, -7, .4)      # two wrong notes
    t = 9.; k = 0; mel = (1.5, 0, 1.25, 1.6667, 0, 1.5, 1.3333, 1.125, .9375, 1.25, 0, 1, 1.5, 1.6667, 1.875, 2.25, 0, 2, 1.6667, 1.5, 1.125, 1, 0, 0); bass = (1, 1.3333, .75, 1, 1.25, .6667, .75, 1)
    while t < 76:
        dt = np.interp(t, [9, 34, 64, 76], [2.05, 1.55, 1.55, 3.6]); q = mel[k % 24]; v = np.interp(t, [9, 30, 62, 76], [0, -1, -1, -5]); q and organ(D4 * q, t, dt * (1.7 if not mel[(k + 1) % 24] else .85) / 20, v, .5); b = bass[k // 3 % 8]; organ(D4 / 2 * b, t, dt * .7 / 20, v - 3, .4, 2200) if k % 3 == 0 else [organ(D4 * b * p, t, dt * .45 / 20, v - 8, .4, 2600) for p in (.75, 1.25)]; t += dt; k += 1
    glint(D4 * 2, (1, 1.25, 1.5, 2), 12, 3, -9); breath(24, 33.3, -4, 250, 1200, "satin")
    for i, t in enumerate((34, 49, 64)): boom(t, 3 + 1.2 * i, (92 - 6 * i, 34), .9, (("thump_a", 2, W(r=.55, low=1400)), ("tree_hit", 1, W(r=.6, low=2200)), ("cloth", 1, W(r=.4, low=2000))), .3); bed("gallop", t, t + 13, 1 - (i == 2) * 3, .25, 1.05, low=2600); rush(t + 4, 0, 13, 1500); ring("chime", D4 * (1, 1.25, 1.5)[i], t, 0, 2., .8, True, 4500); m.strike(c("jingle", 0, 1.2, .9, low=5000), t, -5, .5)
    [ring("chime", D4 * q, 77 + 1.9 * i, -5 - .7 * i, 1.4, .9, False, 4500) for i, q in enumerate((2, 1.875, 1.5, 1.25, 1.125, 1))]; [m.strike(c("switch", 0, .2, .9, low=3000), 77 + 1.9 * i, -9, .6) for i in range(6)]
