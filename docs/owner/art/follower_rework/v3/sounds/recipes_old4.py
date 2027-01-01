# The last 90 old attacks (new_effects_4.md: order, ticks and landings are read from its tables). Read by make_sounds_old4.py. All times in ticks; db is relative.
# Every follower keeps the family of the sounds it already has in recipes.py: rock and canyon / moon metal, lacquer, koto / wind, leaves, silk / embers, old wood, paper / porcelain, silver, a music box / night glass, bow, threads /
# locks, organ pipes, bells, porcelain / sunlit brass, wings, a warm choir / ice, howling wind, paws / swords, velvet, iron, a dark choir / silk, pearls, water, plucked strings.
# "16 to 26" is spread evenly over the things that land (four rabbits, six icicles, twelve facets). All little melodies are made up here.
exec(open(f"{HERE}/recipes_ur6.py").read().split("# ---- Dragonbane Templar")[0])      # the tools of the earlier group: beat, rise_, bowl, pluck, ring, whistle, wire, say, warm, sand, brass, organ, chime, comb, cloth, links ...
TABLE = re.findall(r"`(\w+)` \|.*?\| (\d+) / ([\d, to]+?) \|", open(HERE + "/../../new_effects_4.md").read()); TICKS = {a: int(b) for a, b, _ in TABLE}
BIG = ("event_horizon", "halo_convergence", "dawn_sunrise_reckoning", "winter_eternal_frost", "sovereign_throne_impact", "veil_full_moon_draw")
over = lambda a, b, n: tuple(a + (b - a) * i / (n - 1) for i in range(n))
def horn(hz, t0, t1, db, peak=.25, wet=.7, low=2600):
    """a great horn, made by calculation: a lip that speaks late and grows brighter the harder it is blown"""
    n = int((t1 - t0) / 20 * SR); s = np.arange(n) / SR; e = curve(n, (0, 0), (.03, .5), (peak, 1), (.7, .8), (1, 0)); f = hz * (1 - .05 * np.exp(-s * 14)) * (1 + .004 * np.sin(2 * np.pi * 4.6 * s) * np.minimum(1, s * 2)); ph = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * ph + .3 * k * k) * np.exp(-k / (1.6 + 5.5 * e)) for k in range(1, 22)) * e; x += lp(rng.standard_normal(n), 900) * .05 * e; m.put(ends(lp(x, low), .02, .08), t0, db, wet)
def heart(t, db, r=1.): m.put(sub(.4, 74 * r, 44 * r), t, db, .3); m.strike(c("thump_a", r=.6 * r, low=500), t, db - 3, .4); m.put(sub(.3, 64 * r, 42 * r), t + 3, db - 3, .3)      # one beat, two knocks
def click(t, db, r=1., wet=.5): m.strike(c("switch", 0, .25, 1.1 * r, low=4200), t, db, wet); ring("clapper", 1300 * r, t, db - 4, .2, wet, True, 4000)
def hits(names, t, db, r, dr=0., low=3000, wet=.4, d=.8): [m.strike(c(n, 0, d, r + dr * i, low=low), t, db - i, wet) for i, n in enumerate(names.split())]      # several things struck at once
def swirl(t0, t1, n, db, lo, hi, what="gale", d=6, bend=1., r=1., wet=.35): [air(t0 + (t1 - t0) * (i / max(1, n - 1)) ** bend, db, lo, hi * (1 + .12 * (i % 3)), d, .5, what, wet, 1.6, r) for i in range(n)]      # something that goes round, turn after turn

# ---- Stonehide: rock, earth, canyon wind; notes on A
A2, A3 = 110., 220.
def rock(t, db, r=.6, k=0, low=2800): m.strike(c(("brick", "tree_hit", "thump_a", "slide")[k % 4], r=r, low=low), t, db, .4)
def pebbles(t0, t1, n, db, dense=1.): [ring("marble", rng.uniform(420, 900), t0 + (t1 - t0) * u, db - 5 * rng.random(), None, .35, False, 3800) for u in np.sort(rng.random(n)) ** (1 / dense)]; grains("slide brick stones", t0, t1, n // 2, db - 1, (.8, 1.3), dense, .3, 3500, .2)
def earth(t0, t1, db, peak=.3, r=.7): bed("stones", t0, t1, db, peak, r, low=2600); bed("grind", t0, t1, db - 3, peak, r * .8, low=1400)
@move("cave", 1.2, (14,), "Buried fist of rock breaks up")
def club_quake():
    rock(.5, -6, .9); pebbles(0, 13, 18, -6, 1.6); air(6, -3, 160, 650, 12, .6); m.put(c("creak_a", .2, .8, .5, low=1600), 3, -8, .3); rumble(3, 15, -4, .95); breath(8, 13.4, -3, 500, 120)      # the club goes up, pebbles hop
    boom(14, 6, (80, 27), 1.2, (("tree_hit", 2, W(r=.5, low=2400)), ("stones", 3, W(d=1.4, r=.65, low=3000)), ("collapse", 0, W(d=1.2, r=.6, low=2400)), ("brick", 2, W(r=.5, low=2600))), .08)
    [(rock(16.5 + 1.7 * i, -1 + .3 * i, .62 - .05 * i, i), m.put(c("grind", .5 * i, .5, .6, low=1500), 16 + 1.7 * i, -4, .3)) for i in range(5)]; air(18, 1, 120, 520, 24, .3, "gale", .3, 1.9)      # five knuckles, one after another
    [rock(29 + 1.3 * i, -4 - .5 * i, .5 + .04 * i, i, 2000) for i in range(5)]; earth(16, 44, -3, .2); sand(20, 56, -8, .3)
@move("open", 1.2, (17,), "Boulder lands and splits in four")
def boulder_toss():
    m.strike(c("coal", .1, .7, .7, low=2300), .5, -1, .3); earth(0, 8, -3, .8, .55); m.put(c("rope_slide", 0, .8, .5, low=1800), 3, -4, .3); whistle(4.6, -15, ((0, 2100), (.5, 2600), (1, 2200)), .08, .5); m.strike(c("splinter", 0, .5, .6, low=2200), 7.4, -2, .3); m.put(c("bison_b", 0, .8, .7, low=1100), 7, -5, .4)      # roots tear; the mole
    air(10.4, -1, 130, 700, 6, .5, "gale"); beat("wind", 10, 16.6, -5, 5, .7, 900, .9)      # it turns in the air
    boom(17, 6, (76, 25), 1.2, (("thump_a", 2, W(r=.4, low=1000)), ("tree_hit", 2, W(r=.48, low=2200)), ("collapse", 0, W(d=1.2, r=.55, low=2200)), ("coal", 1, W(r=.55, low=2000))), .1); earth(17, 30, -3, .15)
    m.strike(c("ice_break", r=.4, low=2600), 24, 0, .4); m.strike(c("ice_crack", r=.5, low=3000), 24, -2, .4); [[rock(26 + .8 * k + (1.5 + .25 * k) * j * (1 + .06 * j), -4 - .9 * j - .4 * k, .62 + .07 * k, j + k, 2100) for j in range(5)] for k in range(4)]; bed("torch", 24, 46, -9, .2, .6, low=1500)      # four pieces roll apart, glowing
@move("open", 1.1, (8,), "Canyon wall ploughs ahead")
def shield_bash():
    boom(.8, -3, (86, 38), .5, (("gate", -4, W(d=.6, r=.6, low=2000)), ("brick", 0, W(r=.55, low=2200))), 1); m.put(c("bison_a", 0, .5, .75, low=1100), 1, -5, .3); earth(1, 8, -3, .9, .5); breath(2, 7.4, -3, 120, 600, "gale")
    boom(8, 5, (84, 29), .9, (("slide", 2, W(r=.5, low=2000)), ("tree_hit", 2, W(r=.52, low=2300)), ("coal", 2, W(r=.55, low=2200)), ("thump_b", 1, W(r=.5, low=1200))), .12); bed("grind", 8, 25, 1, .25, .6, low=1900); bed("coal", 8, 25, -1, .35, .6, low=2200); rumble(8, 26, -2, .3)
    [rock(11 + 2.7 * i, -4 - .3 * i, .7 + .03 * i, i, 2000) for i in range(5)]; m.put(c("foliage", .2, .7, .8, low=3000), 14, -8, .4); m.strike(c("collapse", 0, 1.6, .7, low=2500), 25, -1, .4); pebbles(27, 42, 12, -8, .7); sand(26, 50, -9, .2)
MAW = ((0, 380, 800, .4), (.15, 640, 1000, 1), (.6, 560, 920, .9), (1, 300, 700, .1))
@move("cave", 1.3, (15,), "Canyon arch roars with him")
def stonewall_bellow():
    m.strike(c("ice_crack", r=.5, low=2400), .5, -5, .5); breath(0, 14.2, 0, 750, 130, "gale", 1.5); m.put(c("maw", 0, .9, .7, low=700), 2, -5, .4); [m.strike(c("ice_crack", r=.6 - .05 * i, low=2200), 3 + 3 * i, -7 + i, .4) for i in range(4)]; m.put(c("grind", .5, 1., .45, low=1000), 5, -4, .4)      # a deep breath, the arch rises
    say(15, 5, A2 * .62, 1.7, MAW, ((0, .92), (.15, 1.06), (1, .78)), .7, 3, 2000, .08, hit=True); boom(15, 4, (76, 28), 1.1, (("tiger", 3, W(r=.42, low=1700)), ("bison_b", 1, W(r=.55, low=1300)), ("thunder_a", 0, W(d=1.4, r=.5, low=1500))), .08, wet=.5)
    [air(18 + 4.5 * i, 3 - 1.4 * i, 130, 760 - 110 * i, 11, .35, "gale", .5, 1.8 - .2 * i, .8) for i in range(3)]; pebbles(17, 34, 20, -7, .8); rumble(15, 36, -3, .15)      # three shells of dust, stones dance in them
    [rock(35 + 1.9 * i, -5 + .3 * i, .8 - .04 * i, i % 2, 2200) for i in range(6)]; m.put(c("grind", 2, .9, .7, low=1500), 36, -9, .4)      # plates close over his arms

# ---- Moonblade: moon metal, soft thick light, lacquer, a koto; notes on F sharp
F3S, F4S = 185., 370.
def moon(q, t, db, d=2.6, wet=.8): bowl(F4S * q, t, db, d, wet, "bowl_high", 3800)
def koto(qs, t, dt, db, hz=F4S, d=1.3, fall=.4, wet=.6): [pluck(hz * q, t + dt * i, db - fall * i, d, 1.012, 1.05, wet) for i, q in enumerate(qs)]
def milk(t0, t1, db, notes=(1, 1.5), peak=.6): hum(F3S, t0, t1, db, "glass_rub", peak, notes, .6, 2400); warm(F3S / 2, t0, t1, db - 2, (1, 1.5, 2), peak, OOH, .8, 1200)
def blade(t, db, r=.8, duck=.15, extra=(), f=(104, 40)): boom(t, db, f, .7, (("sword_draw", 1, W(s=.15, d=.9, r=r, low=5000)), ("swing_a", 3, W(r=.62 * r, low=3000)), ("sword_ring", -1, W(r=.8 * r, low=4200))) + tuple(extra), duck, wet=.4)
@move("hall", 1.1, (12,), "Violet crescent glides out")
def crescent_rend():
    m.strike(c("arrow_wood", 0, .2, 1.1, low=3000), .4, -6, .4); x = c("sword_draw", 0, 1.1, .7, low=4200); m.put(x * curve(len(x), (0, .3), (1, 1)), 0, -4, .5); bed("satin", 0, 12, -6, .8, .6, low=2200); rise_("glass_rub", F3S, F3S * 1.5, 1, 11.6, -8, (1, 1.2), 2600); breath(4, 11.4, -4, 180, 900, "satin")      # the light comes along like a cloth
    blade(12, 4, .62, .1, (("cloth", 0, W(r=.35, low=1800)),), (92, 34)); moon(1, 12, -2, 3.); moon(1.2, 12.3, -5, 3.)
    air(20, 2, 850, 170, 22, .2, "gale", .4, 1.8); wire(F3S, 12, 34, -7, 1.03, .1, .7, 1800); bed("stream", 13, 34, -9, .3, .5, low=1200); beat("satin", 13, 34, -7, 2, .45, 1500, .3)      # the keel, the furrow
    koto((1.8, 1.5, 1.2, 1), 27, 2.1, -9, F4S, 1.4); m.strike(c("arrow_wood", 0, .2, .9, low=2600), 38, -8, .5)
@move("open", 1.2, (14,), "Golden rice field is mown")
def waxing_flourish():
    m.strike(c("splash_s", 0, .8, .8, low=3000), .5, -3, .5); m.put(c("sword_slide", 0, .8, .6, low=3200), 0, -7, .4); [m.put(c("drop", r=.8 + .1 * i, low=3500), 4.5 + 1.5 * i, -6 - i, .7) for i in range(4)]; milk(0, 16, -7, (1, 1.25, 1.5), .9); breath(6, 13.4, -4, 200, 1100, "grass")
    blade(14, 2, .72, .15, (("leaves", 2, W(d=.7, r=.7, low=3600)), ("cloth", 1, W(r=.5, low=2600)))); air(18, 1, 1300, 350, 16, .2, "grass", .4, 2.); bed("grass", 13, 32, -1, .3, .9, low=3800); bed("leaves", 15, 27, -5, .3, 1., low=3500)      # ears bend and are cut
    [m.strike(c("leaves", .4 * i, .3, .9 + .05 * i, low=3500), 17 + 1.6 * i, -4 - i, .3) for i in range(4)]; warm(F3S, 15, 48, -3, (1, 1.25, 1.5, 2), .3, AAH, .8, 1800); koto((1, 1.25, 1.5, 1.875, 1.6667, 2, 2.5), 21, 2.3, -5, F4S, 1.4, .2)      # its light flows back
@move("hall", 1.1, over(16, 26, 4), "Moon rabbits swing their mallets")
def waning_flurry():
    m.strike(c("page_a", 0, .6, 1., low=4200), .5, -3, .4); m.put(c("page_c", 0, .6, 1.2, low=4200), 3, -7, .5); hits("sword_clash metal_b", 6, -6, .6, 0., 3200, .5); milk(0, 14, -9); [m.put(c("sword_slide", .02, .3, .95 + .08 * i, low=4500), 8.5 + 1.3 * i, -6, .4) for i in range(4)]
    for i, t in enumerate(over(16, 26, 4)):
        q = (1, 1.2, 1.5, 1.8)[i]; [ring("bamboo", 300 * q + 60 * k, t - 2.6 + .9 * k, -7, None, .4, False, 2600) for k in range(2)]; air(t - 1.6, -5, 300, 900, 4, .5, "satin")      # two bounds
        boom(t, 1.5 + .9 * i, (112 - 6 * i, 48), .45, (("arrow_wood", 3, W(r=.62, low=3200)), ("tree_hit", 0, W(d=.4, r=.8, low=2400)), ("shatter", -3, W(r=.75, low=3800))), .5); ring("clapper", 420 * q ** .5, t, 1, None, .5, True, 3000); moon(q, t, -5, 1.4)
    grains("glass_b shatter", 26.5, 38, 10, -9, (.7, 1.1), .7, .5, 4200, .3); koto((1.5, 1.2, 1), 32, 2.4, -8)
@move("hall", 1.4, (20,), "Full moon climbs over the stand")
def full_moon_reverie():
    m.strike(tone("bowl_high", F4S * 2, d=3., low=4500), .4, -1, .9); m.strike(c("sword_ring", r=.9, low=4500), .4, -5, .6); [m.strike(c("tree_hit", 0, .3, .9 - .1 * i, low=2000), 5 + 2.2 * i, -7, .4) for i in range(2)]; [ring("marble", 330 * 1.09 ** i, 10 + 1.1 * i, -7, None, .5, False, 1800) for i in range(6)]      # the table, six dumplings
    m.put(c("grass", .5, .9, 1., low=3500), 14, -9, .4); rise_("bowl_sing", F3S * .75, F3S, 4, 19.6, -5, (1, 1.5), 1800, .7); breath(9, 19.4, -5, 130, 600, "satin")
    boom(20, 2, (76, 37), 1.3, (("gong", 1, W(d=3., r=.75, low=2200)), ("wing_a", 1, W(r=.32, low=1500))), .15, thud=-6, wet=.6); moon(1, 20, 0, 4.); moon(1.5, 20.2, -4, 3.5); warm(F3S, 20, 62, -1, (1, 1.25, 1.5, 2), .25, AAH, .9, 1700)
    koto((1, 1.5, 1.6667, 1.25, 2, 1.6667, 1.5, 1.125, 1), 25, 3.3, -4, F4S, 1.8, .2); shimmer(F4S * 2, 26, 58, 7, -14, "light", .9, 0)

# ---- Gale Lancer: wide green wind, leaves, silk, a spear that sings; notes on A
def gust(t, db, d=14, lo=280, hi=1300, pk=.3, wet=.35): air(t, db, lo, hi, d, pk, "gale", wet, 1.8, f3=lo * 1.3); air(t, db - 5, lo * 1.4, hi * 1.3, d, pk, "wind_howl", wet, 1.3)
def swallow(t, db, hz=2500.): [whistle(t + .8 * i, db - i % 2, ((0, hz * (1 + .1 * (i % 3))), (.5, hz * 1.3), (1, hz * .95)), .05, .7) for i in range(4)]
@move("open", 1.1, (10,), "Wind swallow skims the ground")
def gust_thrust():
    m.strike(c("cloth", r=.7, low=2800), .4, -4, .4); breath(0, 9.4, 0, 1500, 260, "gale", 1.6); bed("grass", 0, 10, -5, .8, .9, low=3500); m.put(c("sword_slide", 0, .7, .6, low=3000), 1, -8, .4); hum(A3, 0, 10, -10, "glass_rub", .95, (1, 1.5), .5, 2600)      # grass and scarf are sucked to the tip
    boom(10, 4, (106, 40), .7, (("swing_a", 3, W(r=.55, low=2800)), ("wing_a", 3, W(r=.6, low=2500)), ("sword_ring", -2, W(r=.75, low=3800))), .1); gust(13, 4, 20, 260, 1500, .2); beat("satin", 10, 28, -3, 13, .8, 3000, .3, .3, 9); swallow(11.6, -11)
    bed("leaves", 11, 29, -3, .3, .9, low=3400); bed("grass", 11, 30, -4, .3, .8, low=3000); air(28, -3, 380, 1900, 12, .55, "wind", .5, 1.4, f3=2400); swallow(27, -13, 2900); lyre(A3, (1, 1.5, 2, 2.25), 24, -9, 1.6, 1.4, False, .9)
@move("open", 1.1, over(16, 26, 4), "Sapling flings leaf blades")
def leaf_blade_rain():
    ring("bamboo", 240, .5, 0, None, .5, True, 2600); m.strike(c("thump_b", r=.8, low=1200), .5, -4, .3); [m.put(c(("creak_c", "creak_b", "creak_c")[i], .3 * i, .6, 1. - .14 * i, low=2600), 1.5 + 2.6 * i, -3, .4) for i in range(3)]; bed("foliage", 0, 11, -4, .6, .9, low=3500)      # it stands up, bends like a bow
    m.strike(c("bow_b", r=.6, low=3000), 11, -1, .3); air(12, 0, 350, 1600, 6, .35, "satin"); beat("satin", 11.5, 27, -5, 11, .8, 3000, .6)
    for i, t in enumerate(over(16, 26, 4)): air(t - 1.4, -3, 1700, 700, 4, .7, "gale"); boom(t, 1.5 + .8 * i, (110 - 5 * i, 46), .45, (("arrow_wood", 3, W(r=.68 - .03 * i, low=3200)), ("cloth", 2, W(r=.55, low=2800)), ("swing_b", 0, W(r=.7, low=2800))), .5); beat("grass", t + .5, t + 5, -6, 17, 1.1, 3500, .1); pluck(A3 * (1, 1.2, 1.5, 1.8)[i], t, -5, 1., 1.1, 1.3, .5)      # stuck and trembling
    [(m.strike(c("cloth", r=.9, low=3500), 32 + 1.8 * i, -5 - i, .4), air(33.5 + 1.8 * i, -4 - i, 400, 1300, 6, .3, "gale")) for i in range(4)]
@move("open", 1.2, (16,), "Leaning whirlwind flings all outward")
def cyclone_ring():
    m.strike(c("swing_slow", 0, .8, .8, low=2600), 2, -4, .3); m.put(c("cloth", r=.6, low=2500), 0, -5, .4); swirl(2, 15, 8, -3, 260, 950, "wind", 5, .7); breath(5, 15.4, -1, 150, 900, "gale")      # the spear turns, faster and faster
    boom(16, 4, (88, 33), 1., (("wing_a", 4, W(r=.35, low=1800)), ("swing_b", 2, W(r=.5, low=2400)), ("foliage", 0, W(d=.8, r=.7, low=3000))), .1); beat("gale", 16, 42, 1, 2.2, .85, 1900, .2, .35, 3.6); beat("wind_howl", 16, 42, -4, 1.7, 1., 2200, .4, .4, 3)
    m.strike(c("barn_door", 0, .7, .75, low=2400), 21, -4, .4); m.strike(c("metal_b", 0, .5, .8, low=2600), 24.5, -7, .5); m.strike(c("cloth", r=.9, low=3000), 27, -7, .4); m.strike(c("barn_door", 0, .5, .9, low=2200), 30, -6, .4); m.strike(c("iron_bar", 0, .5, .8, low=2500), 32, -8, .5)      # gate, bucket, hat fly round
    gust(36, 2, 18, 220, 1400, .25); [m.strike(c(("tree_hit", "metal_a", "leaves")[i], 0, .5, .8, low=2200), 42 + 2.2 * i, -7 - i, .5) for i in range(3)]
@move("open", 1.3, (16,), "Silk carp fill with the tailwind")
def winds_blessing():
    whistle(0, -5, ((0, 1150), (.2, 1500), (.55, 1480), (.75, 2050), (1, 1750)), .5, 1.); m.put(c("creak_a", .1, .9, .6, low=1800), 7, -5, .4); m.put(c("rope_slide", 0, .7, .7, low=2400), 9, -6, .3); breath(4, 15.4, -2, 180, 1000, "gale")      # a long whistle, the mast goes up
    boom(16, 1, (96, 42), .7, (("cloth", 4, W(r=.38, low=2600)), ("wing_a", 3, W(r=.45, low=2200)), ("satin", 1, W(d=.6, r=.6, low=2600))), .2, thud=-6); cloth(18.2, 0, .45); cloth(20.2, -1, .52); lyre(A3, (1, 1.5, 2, 2.5), 16, -1, .5, 2., False, .8)
    beat("satin", 17, 56, -2, 1.5, .6, 2300, .3); beat("wind", 17, 54, -4, .8, .9, 1500, .3); warm(A2, 16, 58, -6, (2, 2.5, 3), .3, OOH, .8, 1700); swirl(24, 48, 5, -6, 500, 1500, "gale", 7)      # they swim; a curl round every ankle
    [pluck(A3 * q, 24 + 3.4 * i, -5, 1.6, 1., 1.3, .8) for i, q in enumerate((2, 2.25, 3, 2.5, 2.25, 1.6667, 2))]

# ---- Cinder Sage: coals, sparks, soft ash, old wood and paper, a hearth; notes on A minor
def coals(t0, t1, db, peak=.3): bed("crackle", t0, t1, db, peak, .85, low=3800); bed("torch", t0, t1, db - 5, peak, .6, low=1500)
def puff(t, db, r=.9, low=2600): m.strike(c("fire_hit", 0, .6, r, low=low), t, db, .4)
def bellows(t, db, d=7, wet=.4): air(t, db, 180, 900, d, .5, "torch", wet, 1.8, .8); m.put(c("creak_a", .4, .3, .7, low=1700), t - d * .4, db - 6, .3); m.put(c("wicker", .5, .4, .7, low=1800), t - d * .3, db - 7, .3)
@move("small", 1.1, (12,), "Glowing coal flies as a fire arrow")
def ember_bolt():
    m.strike(c("scissors", 0, .4, .8, low=3500), .5, -4, .4); m.strike(c("coal", .3, .4, .9, low=2600), 2.5, -5, .3); m.strike(c("metal_a", 0, .3, .9, low=3000), 4, -10, .4); air(7.5, -2, 220, 1200, 6, .6, "wind", .3); bed("torch", 5, 12.5, -5, .9, 1., low=2600); coals(0, 12, -8, .8); hum(A2, 3, 12, -8, "bowl_low", .95, (1, 1.2), .5, 1500)      # tongs; he blows on it once
    boom(12, 4, (100, 38), .7, (("fire_hit", 4, W(r=.75, low=3000)), ("fire_whoosh", 2, W(r=.7, low=2800)), ("arrow_wood", 0, W(r=.6, low=2400))), .12); air(17, 2, 1300, 320, 16, .2, "fire_bush", .4, 1.9, .8); bed("fire_bush", 12, 28, -3, .2, .8, low=2600)
    [puff(17 + 2.6 * i, -4 - .9 * i, .95 + .05 * (i % 2), 2200) for i in range(7)]; [m.put(tone("glass_b", A3 * 2 * q, d=.8, low=3000), 17.3 + 2.6 * i, -12 - .4 * i, .8) for i, q in enumerate((1.8, 1.5, 1.2, 1.35, 1.2, .9, 1))]; coals(14, 44, -7, .2)      # small footmarks go out one by one
@move("cave", 1.2, (20,), "Smithy grate pours out sparks")
def falling_sparks():
    m.strike(c("hinge", .05, .6, .7, low=2400), .5, -3, .5); links(1, 9, 6, -4, .6, 0, 3000); m.put(c("creak_a", .2, 1., .5, low=1600), 5, -5, .4); coals(0, 20, -6, .8); m.strike(c("arrow_wood", 0, .3, .8, low=2600), 12, -2, .4); ring("bamboo", 210, 12, -3, None, .4); m.put(c("hinge", .1, .8, .5, low=1900), 13.4, -2, .5); breath(14, 19.4, -4, 900, 250, "torch")      # it swings in; he raps; it tips
    boom(20, 3, (92, 36), .8, (("coal", 4, W(r=.6, low=2800)), ("fire_hit", 3, W(r=.6, low=2600)), ("stones", 1, W(d=.8, r=.8, low=3000))), .15); bed("coal", 20, 36, 0, .2, .75, low=2900); sand(20, 38, -5, .2, 1200, 4200); sparkle(20, 42, 60, -8, 4600, .4, .7); bed("fire_bush", 19, 44, -4, .2, .8, low=2600)
    [ring("marble", rng.uniform(350, 700), 24 + 1.6 * i * (1 + .03 * i), -6 - .5 * i, None, .4, False, 2800) for i in range(9)]; [m.put(c("hinge", .1, .5, .62 - .04 * i, low=1900), 34 + 6 * i, -5 - 2 * i, .5) for i in range(3)]; coals(30, 60, -7, .2)
@move("cave", 1.3, (18,), "Slow wall of ash climbs")
def ash_storm():
    ring("marble", 260, .4, -1, None, .6, True, 2000); m.put(c("grind", .3, .6, .6, low=1300), 0, -6, .4); sand(1, 18, -2, .5, 1100, 3800); breath(5, 17.4, -1, 110, 620, "gale", 1.7); rumble(6, 20, -6, .9)      # the urn is turned over
    boom(18, 3, (72, 30), 1.2, (("wing_a", 3, W(r=.28, low=1300)), ("cloth", 3, W(r=.25, low=1500)), ("fire_whoosh", 1, W(r=.45, low=1600))), .12, wet=.5); beat("gale", 18, 50, 1, .9, .6, 1100, .25, .4, .6); sand(18, 60, -5, .3, 1000, 4200)
    [say(23 + 10 * i, -2 - i, A2 * (1.2, .9)[i], 1.1, OOH, ((0, 1.05), (.3, 1.1), (1, .8)), 1.1, 2, 1100) for i in range(2)]; coals(20, 48, -8, .4); hum(A2, 14, 56, -7, "bowl_low", .4, (1, 1.2, 1.8), .7, 1200)      # two sad old faces turn past
    air(47, -4, 420, 140, 20, .2, "gale", .5, 1.7); sand(46, 80, -6, .3, 1300, 3800)
@move("small", 1.3, (20,), "Bellows wake the campfires")
def rekindle():
    m.strike(c("cloth", r=.45, low=2200), .5, -3, .4); m.put(c("wicker", .3, .7, .6, low=1900), .5, -4, .3); m.put(c("creak_b", 0, .6, .7, low=1800), 3, -6, .3); [bellows(6.5 + 6 * i, -2 + 1.3 * i) for i in range(2)]; [coals(5 + 6 * i, 13 + 6 * i, -8 + 2 * i, .4) for i in range(2)]; warm(A2, 4, 22, -9, (1, 1.5, 2), .9, OOH, .8, 1300); breath(14.5, 19.4, -3, 160, 800, "torch")      # three squeezes, the embers take heart
    boom(20, 2, (84, 38), .9, (("fire_whoosh", 3, W(r=.6, low=2400)), ("fire_hit", 2, W(r=.55, low=2200)), ("cloth", 0, W(r=.4, low=1800))), .2, thud=-5); bed("fire_bush", 19, 54, -3, .2, .8, low=2800); coals(20, 62, -3, .3); [m.strike(c("tree_hit", 0, .3, .9 + .1 * i, low=2000), 22.5 + 1.5 * i, -6, .3) for i in range(3)]
    warm(A2, 20, 60, -2, (1, 1.5, 2, 2.5, 3), .25, AAH, .8, 1700); notes_("bowl_low", A3, (1, 1.25, 1.5, 1.25, 1.6667, 1.5), 24, 3.4, -5, .2, 1.8, 2800); bed("boil", 30, 58, -8, .7, .9, low=2200); x = c("kettle", 1., 1., .62, low=2300); m.put(x * curve(len(x), (0, 0), (.7, 1), (1, 0)), 40, -11, .5); bed("steam", 42, 60, -9, .4, .8, low=2800)      # the kettle sings

# ---- Aurora Maid: porcelain, silver, linen, a music box, soft tall light; notes on G
G3, G4 = 196., 392.
def china(t, db, q=1., d=.7, wet=.6): m.put(tone("glass_a", G4 * 2 * q, d=d, low=5000, a=.003), t, db, wet); ring("marble", 900 * q ** .5, t, db - 5, None, .4, False, 4200)      # a cup is set down
def aurora(t0, t1, db, notes=(1, 1.25, 1.5), peak=.5): choir(t0, t1, db, 1.79 / 2, peak, low=2600, notes=notes); hum(G4, t0, t1, db - 5, "glass_rub", peak, (1, 1.5), .6, 3000); beat("satin", t0, t1, db - 7, .7, .6, 1800, peak)
def box(qs, t, dt, db, fall=.3): [comb(G4 * 2 * q, t + dt * i, db - fall * i, d=1.8) for i, q in enumerate(qs) if q]
def pour(t0, t1, db, r=1., low=3200): bed("stream", t0, t1, db, .3, r, low=low); grains("drop blop", t0, t1, int((t1 - t0) * .8), db - 5, (.9, 1.5), 1., .6, 3500, .3)
@move("hall", 1.4, (22,), "Silver dome lifts, draught pours")
def silver_tray_draught():
    ring("silver", G4 * 3, .4, -3, None, .8, False, 5500); m.strike(c("metal_a", 0, .5, .8, low=3800), .4, -7, .5); beat("nuts", 0, 9, -9, 7, .8, 3500, .5, .4, 12); air(11, -3, 600, 170, 12, .7, "satin"); hits("gong", 13.5, -4, .9, 0, 2200, .7, 1.8); breath(12, 21.4, -4, 180, 1000, "stream")      # the tray spins; the dome comes down
    boom(22, 4, (88, 42), .9, (("splash_s", 3, W(r=.6, low=3200)), ("cloth", 2, W(r=.4, low=2000))), .2, thud=-7, wet=.6); [ring("silver", G4 * 2 * q, 22 + .15 * i, 1 - i, None, .8, True, 4500) for i, q in enumerate((1, 1.25, 1.5))]; aurora(16, 62, -5, (1, 1.25, 1.5, 2), .25); pour(23, 46, -2, .8)
    [m.put(c("splash_s", .02, .6, .9 + .07 * i, low=3200), 30 + 4 * i, -6 - i, .6) for i in range(3)]; box((1, 1.25, 1.5, 2, 1.6667, 1.5, 1.25, 1.5), 26, 3.3, -6); ring("silver", G4 * 3, 58, -9, None, .9, False, 5000)
@move("hall", 1.3, (16,), "Medicine bottle pops, light drops")
def healing_draught():
    [china(.4 + 2.2 * i, -4 + .5 * i, .75 - .1 * i, .5) for i in range(3)]; m.put(c("splash_s", 0, .4, 1.1, low=2600), 2, -9, .4); m.put(c("creak_b", .1, .25, 1.4, low=3000), 6, -7, .3); m.put(c("blop", r=1.1, low=3200), 8.4, 1, .5); ring("kernel", 640, 8.6, 0, None, .5); [m.put(c("blop_b", r=.6 + .12 * i, low=2200), 10 + 1.4 * i, -5, .7) for i in range(3)]; rise_("glass_rub", G4, G4 * 1.5, 9, 15.6, -9, (1, 1.25), 3000)      # cork; three drops roll out
    boom(16, 0, (110, 52), .6, (("blop", 3, W(r=.45, low=2200)), ("glass_a", 1, W(r=.7, low=4200)), ("splash_s", 2, W(d=.6, r=.7, low=3400))), .2, thud=-7, wet=.6); [(m.put(c("blop", r=.6 + .08 * i, low=2600), 19 + 3 * i, -2 - i, .7), chime(G4 * (1.25, 1.5)[i], 19 + 3 * i, -4 - i)) for i in range(2)]; chime(G4, 16, -1)
    aurora(14, 46, -4, (1, 1.25, 1.5), .2); box((1.5, 2, 1.875, 1.5, 1.25, 1), 24, 2.3, -7); m.put(c("blop_b", r=.9, low=2400), 40, -3, .6); ring("kernel", 520, 40.4, -4, None, .5)      # plop
@move("vault", 1.2, (15,), "Lighthouse lantern flares")
def lantern_flash():
    m.strike(c("hinge", 0, .3, 1., low=3000), .4, -6, .4); beat("ratchet", 1, 8, -4, 6, .8, 3600, .5, .4, 9); [m.strike(c("metal_a", 0, .2, .8 + .06 * i, low=3500), 7 + .8 * i, -9, .4) for i in range(5)]; hum(G3, 0, 14.4, -7, "bowl_sing", .75, (1, 1.5), .5, 2000); breath(7, 14.2, -6, 200, 1500, "torch"); click(12, -8, .7)      # the key, the shutters; it blinks dark
    boom(15, 4, (96, 36), 1., (("fire_whoosh", 3, W(r=.6, low=3000)), ("door", 0, W(d=.8, r=.75, low=2200)), ("gate", -3, W(d=.8, r=.7, low=2600))), .06); [m.strike(tone("bowl_high", G4 * q, d=2.4, low=4000), 15 + .1 * i, 1 - i, .8) for i, q in enumerate((1, 1.5))]; aurora(15, 48, -1, (1, 1.25, 1.5, 2), .12)
    [air(20 + 6 * i, 0 - 1.5 * i, 260, 1300, 9, .5, "satin", .5, 1.7, .8) for i in range(4)]; m.put(c("grind", .5, 1.8, .9, low=1500), 18, -11, .4); [m.strike(c("metal_a", 0, .2, .75, low=3000), 40 + 1.4 * i, -8 - i, .5) for i in range(4)]      # the beams turn
@move("hall", 1.4, (18,), "Teapot walks round and pours")
def cleansing_tea():
    m.strike(c("cloth", r=.6, low=3000), .5, 0, .4); m.put(c("satin", .2, .7, .8, low=3000), 0, -5, .4); [china(5 + 1.7 * i, -5 + .4 * i, (1, .8, 1.2, .9, 1.1, 1.25)[i]) for i in range(6)]; aurora(4, 20, -8, (1, 1.5), .9); breath(9, 17.4, -9, 250, 1100, "steam")      # a cloth lies down, the service sits down on it
    boom(18, 0, (98, 46), .6, (("glass_a", 3, W(r=.6, low=4000)), ("cloth", 2, W(r=.45, low=2200)), ("tree_hit", -2, W(d=.4, r=.9, low=1800))), .2, thud=-6, wet=.5); [chime(G4 * q, 18 + .2 * i, 0 - i) for i, q in enumerate((1, 1.25, 1.5))]; [ring("kernel", 560 + 90 * (i % 2), 21 + 1.1 * i, -4 - .1 * i, None, .4, False, 3000) for i in range(14)]      # it trots on little feet
    [(pour(24 + 9 * i, 31 + 9 * i, -3, .95 + .05 * i), china(32 + 9 * i, -5, (1, 1.2, .9)[i])) for i in range(3)]; bed("steam", 22, 64, -8, .5, .6, low=2200); aurora(18, 64, -4, (1, 1.25, 1.5, 1.875), .5); box((1.5, 1.25, 1, 1.25, 1.6667, 1.5, 0, 2, 1.875, 1.5, 1.25, 1), 22, 3.1, -5, .1)

# ---- Void Fletcher: a deep liquid night, small stars, bow wood, threads; notes on D, dark
D2, D3, D4 = 73.4, 146.8, 293.7
def star(q, t, db, d=1.6): m.put(tone("bowl_high", D4 * q, d=d, low=4200), t, db, .8); m.put(tone("glass_b", D4 * 2 * q, d=.8, low=5000), t, db - 5, .8)
def night(t0, t1, db, peak=.5, notes=(1, 1.2, 1.5)): hum(D3, t0, t1, db, "bowl_sing", peak, notes, .6, 1700); bed("deep", t0, t1, db - 3, peak, .6, low=700); say(t0, db - 5, D2, (t1 - t0) / 20, OOH, wet=.9, n=2, low=700, peak=peak)
def drawn(t0, t1, db, r=.75): m.put(c("creak_c", .1, .7, r, low=2400), t0, db, .3); m.put(c("rope_slide", 0, .9, r * .6, low=1700), t0 + 1, db - 5, .3); breath(t0, t1, db - 5, 110, 800); hum(D3, t0, t1, db - 6, "bowl_low", .95, (1, 1.2), .5, 1500)
def shot(t, db, r=.65, duck=.15, extra=()): boom(t, db, (116 * r ** .3, 38), .7, (("bow_b", 4, W(r=r, low=3400)), ("bow_a", 2, W(r=r, low=3800)), ("ice_rock", -2, W(r=.6, low=3000))) + tuple(extra), duck); pluck(D3, t, db - 5, 1., 1.3, 1.2, .4, True)
@move("vault", 1.2, (14,), "Black obelisk arrow drags the night")
def dark_star_arrow():
    m.put(c("cave_drop", 0, 1., .4, low=1800), 0, -3, .8); m.put(c("splash", .02, .8, .4, low=1400), .5, -5, .5); night(0, 14, -5, .9); m.put(c("ice_lake", .4, .8, .5, low=2400), 3, -4, .5); m.put(c("grind", .5, .6, .5, low=1200), 4, -5, .4); drawn(7, 13.4, -2, .6)      # the arm goes into the dark, pulls something heavy out
    shot(14, 5, .45, .1, (("ice_break", 1, W(r=.42, low=2400)), ("tree_hit", 1, W(r=.45, low=1700)))); air(20, 3, 620, 95, 26, .2, "gale", .45, 1.9, .7); bed("grind", 14, 32, -6, .3, .4, low=900); [m.put(tone("glass_b", D4 * 2 * q, d=.45, low=4200)[::-1], 17 + 2.4 * i, -8, .8) for i, q in enumerate((3, 2.4, 2, 1.6, 1.0667))]      # it flies heavily; stars in its way go out
    m.put(c("splash_big", 0, 1.6, .4, low=1300), 27, -3, .6); m.put(c("maw", 0, 1., .5, low=600), 29, -5, .6); night(14, 46, -6, .4, (1, 1.0667, 1.5)); m.put(c("blop", r=.35, low=1200), 39, -5, .8)
@move("hall", 1.1, (9,), "Star arrow bursts into a flower")
def star_shot():
    star(2, .3, -3); star(3, 2.4, -7); rise_("glass_rub", D4, D4 * 2, 1, 8.6, -6, (1, 1.5), 3200); m.put(c("creak_c", .1, .4, 1., low=2800), 1.5, -6, .3); breath(1, 8.4, -6, 300, 1600)      # one star pulls itself long
    shot(9, 2, .85, .12, (("arrow_c", 1, W(r=.8, low=4200)),)); air(12, 0, 2000, 500, 13, .2, "gale", .5, 1.6); shimmer(D4 * 2, 10, 22, 12, -9, "minor", .8, 0); star(1.5, 9, -4)
    m.strike(c("ice_break", r=.7, low=3600), 21, -3, .6); m.strike(c("shatter", r=.7, low=3600), 21, -4, .7); [chime(D4 * q, 21 + .5 * i, -4 - i, d=1.8) for i, q in enumerate((1, 1.5, 1.8, 2.4, 3))]; night(14, 36, -10)
@move("vault", 1.2, over(16, 24, 3), "Hare, fish and fox run on one thread")
def triple_constellation():
    [star((1, 1.2, 1.5)[i], .3 + 2 * i, -4) for i in range(3)]; drawn(3.5, 9.4, -3, .85); wire(D3, 4, 32, -11, .98, .7, .6, 2200); m.strike(c("bow_b", r=.7, low=3200), 9.6, -1, .3); pluck(D3, 9.6, -3, 1., 1.25, 1.2, .4)
    for i, t in enumerate(over(16, 24, 3)): [ring("bamboo", (330, 0, 240)[i] + 20 * k, t - 3.4 + .8 * k, -8, None, .4, False, 2400) if i != 1 else m.put(c("blop_b", r=.8 + .1 * k, low=2600), t - 3.4 + .8 * k, -7, .6) for k in range(3)]; boom(t, 2 + 1.1 * i, (108 - 8 * i, 42), .5, (("arrow_wood", 2, W(r=.6, low=3000)), ("ice_break", 1, W(r=.62 - .04 * i, low=3200)), ("splash" if i == 1 else "cloth", 1, W(r=.6, low=2800))), .45); star((1, 1.2, 1.5)[i], t, -4)
    rise_("glass_rub", D4, D4 * 1.5, 26, 34, -7, (1, 1.2), 2800); m.put(c("rope_slide", 0, .6, .7, low=2400), 28, -5, .4); [pluck(D3 * q, 34 + .3 * i, -2 - i, 1.8, 1.1, 1.1, .7) for i, q in enumerate((1, 1.2, 1.5, 2))]; night(16, 50, -8)      # the thread is drawn tight
@move("vault", 1.3, (19,), "Void spider lets down its web")
def void_net():
    m.strike(c("bow_b", r=.8, low=3200), .5, -1, .3); beat("ratchet", 0, 7, -6, 9, 1., 3600, .4, .3, 16); air(4, -4, 400, 1500, 8, .4); m.strike(c("shatter", r=.7, low=3400), 8, -5, .8); wire(D3 * 1.5, 7, 19, -8, 1.3, .3, .7, 2400); [ring("kernel", 420 + 50 * (i * 3 % 5), 9.5 + 1. * i, -6 + .3 * i, None, .6, False, 2800) for i in range(8)]; night(4, 20, -6, .9); breath(10, 18.4, -4, 700, 130, "satin")      # the spool bursts; eight legs feel their way down
    boom(19, 3, (82, 32), 1.1, (("satin", 2, W(d=.6, r=.4, low=1500)), ("cloth", 4, W(r=.28, low=1600)), ("ice_rock", 0, W(r=.45, low=2400))), .1, wet=.5); [pluck(D3 * q, 19.2 + .5 * i, -3 - .5 * i, 1.4, 1.2, 1.1, .6) for i, q in enumerate((1, 1.0667, 1.5, 1.6, 2))]
    [m.put(c("rope_slide", 0, .8, .4 + .04 * i, low=1500), 24 + 6 * i, -5, .5) for i in range(3)]; [star((3, 2.4, 2, 1.6)[i], 25 + 4 * i, -11) for i in range(4)]; night(19, 58, -5, .3, (1, 1.0667, 1.5)); [ring("kernel", 560 - 20 * i, 45 + .9 * i, -8 - .3 * i, None, .7, False, 2600) for i in range(8)]; m.put(c("satin", .3, .8, .5, low=1600), 41, -5, .5)      # folds it and climbs
@move("vault", 1.2, (18,), "Violet bottle breaks, nothing pours out")
def singularity_arrow():
    m.strike(c("glass_a", r=.8, low=4200), .4, -4, .6); drawn(1, 7.4, -3, .8); m.strike(c("bow_b", r=.75, low=3300), 8, 0, .3); air(12, -3, 1400, 450, 10, .2); m.strike(c("glass_a", 0, .5, .7, low=3600), 8.4, -9, .5); night(6, 19, -8, .9)
    boom(18, 3, (54, 96), .9, (("shatter", 3, W(r=.65, low=3600)), ("ice_break", 0, W(r=.55, low=3000)), ("cloth", 1, W(r=.35, low=1600))), .1); breath(18, 44, 1, 900, 105, "gale", .9, 1.7); beat("deep", 18, 45, 0, 1.6, .9, 900, .7, .4, 5); beat("wind_howl", 19, 45, -5, 2, .7, 1300, .8, .4, 6)      # a whirlpool that pours backwards
    grains("leaves brick stones", 22, 42, 12, -7, (.8, 1.3), 1.4, .4, 2600, .3); [m.put(c("ice_rock", r=.7, low=2400)[::-1], 27 + 6 * i, -6, .5) for i in range(3)]; night(18, 46, -4, .8, (1, 1.0667, 1.5)); click(45.5, 0, 1.); chime(D4 * 3, 45.5, -6, d=.9); beat("nuts", 47, 56, -9, 6, .6, 2600, .3, .4, 3)      # the stopper; the bottle rolls
@move("vault", 1.7, (36,), "Giant eye of night blinks once")
def event_horizon():
    star(1, .3, -2, 3.); [star(q, 3 + 3 * i, -7 + .2 * i, 2.) for i, q in enumerate((1.5, 1.2, 1.8, 2, 1.0667, 2.4))]; m.put(c("creak_c", 0, 1.2, .5, low=1700), 4, -7, .6); wire(D2 * 2, 1, 22, -10, 1., .5, .8, 1500); night(0, 36, -3, .9, (1, 1.0667, 1.5)); bed("satin", 13, 24, -2, .5, .35, low=1000); m.put(c("creak_a", .2, 1.4, .3, low=900), 14, -4, .6)      # the sigil; heavy lids open
    breath(16, 35.2, 2, 1100, 80, "gale", 1.9, 1.7); [m.strike(c("stones", .5 * i, .7, .6, low=1900), 21 + 4 * i, -5 + i, .4) for i in range(3)]; rumble(14, 36, -2, .95, .6); [m.put(tone("glass_b", D4 * 2 * q, d=.6, low=3600)[::-1], 22 + 2.6 * i, -9 + .5 * i, .9) for i, q in enumerate((3, 2.4, 2, 1.6, 1.2))]      # everything runs to the pupil
    boom(36, 7, (54, 20), 2., (("thunder_a", 1, W(d=2., r=.45, low=1500)), ("ice_break", 2, W(r=.35, low=2200)), ("collapse", 1, W(d=1.6, r=.45, low=1700)), ("cloth", 3, W(r=.2, low=1200))), .04, wet=.55); say(36, 1, D2, 1.8, OHM, ((0, 1), (1, .7)), .8, 3, 900, .05, hit=True); air(42, 3, 140, 600, 26, .2, "gale", .5, 2.)
    night(38, 100, -3, .3, (1, 1.0667, 1.5, 2)); rumble(37, 66, -3, .2, .5); m.strike(c("cloth", r=.22, low=1100), 60, -1, .7); [(m.put(c("rope_slide", 0, .3, .8, low=2200), 65 + 3.2 * i, -6 - .3 * i, .6), ring("silver", D4 * (3, 2.4, 2, 1.8, 1.6, 1.2, 1)[i], 66 + 3.2 * i, -8 - .5 * i, None, .9, False, 4000)) for i in range(7)]      # the seam sews itself up
@move("vault", 1.6, (34,), "Dragonfish arrow swallows a star")
def star_eater_arrow():
    m.put(c("creak_a", 0, 1.6, .42, low=1500), 0, 0, .4); [m.put(c("creak_c", .3 * i, .8, .5, low=1800), 6 + 6 * i, -3, .4) for i in range(3)]; m.put(c("rope_slide", 0, 1.2, .35, low=1400), 3, -3, .4); night(0, 33, -5, .9); hum(D4, 4, 27, -8, "glass_rub", .8, (1, 1.5, 2), .6, 2600); [star((2, 2.4, 3)[i], 8 + 5 * i, -9) for i in range(3)]; rise_("bowl_sing", D2, D3, 4, 27, -7, (1, 1.5), 1300)      # a long heavy draw, the little sun hums as bait
    m.strike(c("bow_b", r=.4, low=2600), 27.4, 0, .4); pluck(D2, 27.4, -2, 1.4, 1.4, 1., .5); m.put(c("maw", 0, .6, .6, low=900), 28, -2, .5); [ring("clapper", 380 - 40 * i, 30.4 + .5 * i, -1, None, .6, False, 2400) for i in range(3)]; m.put(c("shatter", r=.6, low=3000), 30.6, -4, .6); breath(29, 33.4, -2, 130, 900, "fire_bush")      # the jaw snaps
    boom(34, 7, (66, 23), 1.7, (("thunder_a", 2, W(d=1.8, r=.55, low=2000)), ("tiger", 2, W(r=.36, low=1500)), ("fire_hit", 2, W(r=.42, low=2000)), ("ice_break", 1, W(r=.4, low=2400))), .05); air(41, 4, 900, 110, 26, .2, "gale", .45, 2., .8); bed("fire_bush", 34, 58, -1, .3, .5, low=1700); beat("deep", 34, 58, -2, 5, .9, 900, .4)      # the black lance with a burning belly
    boom(58, 1, (84, 34), 1.1, (("fire_hit", 2, W(r=.55, low=2400)), ("shatter", 2, W(r=.55, low=3000)), ("ice_break", 1, W(r=.5, low=2600))), .3, wet=.8); [star(q, 60 + 3.2 * i, -6 - .6 * i, 2.) for i, q in enumerate((3, 2.4, 2, 1.8, 1.5, 1.2, 1))]; night(56, 106, -6, .2)

# ---- War-Doll Seraph: locks, springs, organ pipes, bells, porcelain, one blue core; notes on D, light
def porcelain(t, db, r=.7, wet=.45): m.strike(c("shatter", 0, .4, r, low=3400), t, db - 3, wet); m.strike(c("glass_a", 0, .7, r * .8, low=3400), t, db, wet)
def bell_(q, t, db, d=2.6, wet=.8, hit=False): ring("temple", D4 * q, t, db, d, wet, hit, 3400, .8)
def pray(t0, t1, db, notes=(1, 1.5, 2, 2.5), peak=.4): warm(D3, t0, t1, db, notes, peak, AAH, .9, 1800)
@move("hall", 1.1, (13,), "Halo blades shear like scissors")
def halo_blade_orbit():
    click(.4, 0, .8); m.strike(c("gate", 0, .4, .9, low=2600), .4, -8, .4); [(click(2 + 1. * i, -5 + .3 * i, .8 + .05 * i, .4), m.put(c("sword_slide", .02, .2, 1. + .04 * i, low=4000), 2.2 + 1. * i, -9, .4)) for i in range(8)]; hum(D4, 0, 13, -9, "bowl_sing", .9, (1, 1.5), .5, 2400); breath(5, 12.4, -4, 220, 1300)      # eight segments unlock and fold out
    boom(13, 4, (100, 38), .8, (("sword_clash", 2, W(r=.55, low=2600)), ("scissors", 1, W(r=.5, low=2500)), ("swing_a", 3, W(r=.55, low=2800))), .12); bell_(1, 13, -4); swirl(15, 27, 8, -1, 350, 1500, "satin", 3.4, 1.2, .8); swirl(15.8, 27, 6, -5, 250, 900, "gale", 3.6)
    [(click(28 + 1.8 * i, -4 - .3 * i, 1. - .04 * i, .4), m.put(tone("glass_b", D4 * 2 * (2.5, 2.25, 2, 1.875, 1.5, 1.25, 1.125, 1)[i], d=.8, low=4200), 28 + 1.8 * i, -9, .8)) for i in range(8)]      # each clicks back into its place
@move("vault", 1.2, (14,), "Organ pipes sound behind the glaive")
def glaive_sweep():
    click(.4, -2, .7); beat("ratchet", 0, 9, -5, 7, .7, 3200, .6, .3, 11); [m.put(c("sword_slide", 0, .5, .6 + .09 * i, low=3800), 1.5 + 1.8 * i, -5, .4) for i in range(5)]; breath(5, 13.4, -3, 160, 1000); bed("steam", 6, 14, -10, .8, .7, low=2200)      # five blades slide out, the wind chest fills
    boom(14, 6, (90, 33), .9, (("swing_slow", 2, W(d=.8, r=.6, low=2400)), ("sword_ring", 0, W(r=.55, low=3200)), ("gate", 0, W(d=.8, r=.6, low=2400))), .1); air(17, 2, 900, 220, 16, .25, "gale", .4, 1.9)
    [organ(D3 * q, 14.6 + 1.5 * i, .75 - .02 * i, -7 + .8 * (3 - abs(3 - i)), .8, 3200) for i, q in enumerate((1, 1.25, 1.5, 2, 2.5, 3, 4))]; [organ(D3 * q, 26, .8, -8 - k, .9, 2600) for k, q in enumerate((1, 1.5, 2, 2.5))]; [m.put(c("sword_slide", 0, .35, .9 - .06 * i, low=3500), 36 + 1.2 * i, -7, .4) for i in range(4)]; click(41.5, -3, .8)
@move("hall", 1.2, over(16, 26, 4), "Prayer rings clap shut")
def halo_ring_throw():
    [(ring("silver", D4 * q, .4 + 1.6 * i, -3, None, .7, False, 4500), m.strike(c("metal_a", 0, .4, .7, low=3000), .4 + 1.6 * i, -9, .4)) for i, q in enumerate((2, 2.5, 3, 4))]; beat("nuts", 6, 16, -7, 8, .7, 3000, .7, .4, 13); swirl(9, 23, 4, -3, 400, 1500, "wind", 6)
    for i, t in enumerate(over(16, 26, 4)): boom(t, 2 + .8 * i, (98 - 5 * i, 40), .5, (("gate", 2, W(d=.6, r=.75 - .04 * i, low=2800)), ("metal_b", 1, W(r=.6, low=3000)), ("door_slam", 0, W(d=.6, r=.8, low=2200))), .45); bell_((2, 1.6667, 1.5, 1.25)[i], t, -4, 1.2); m.strike(c("ratchet", .05, .3, .9, low=3400), t + 1.4, -6, .3)      # each lock turns its own key
    m.put(c("grind", .5, .9, .6, low=1300), 28, -7, .4); pray(14, 44, -9); [(click(38 + 1.3 * i, -4 - .5 * i, 1.1), ring("silver", D4 * (4, 3, 2.5, 2)[i], 38.3 + 1.3 * i, -6, None, .8, False, 4500)) for i in range(4)]; air(44, -6, 400, 1400, 10, .5)
@move("vault", 1.5, (20,), "Morning falls through a ruined window")
def cathedral_light():
    m.strike(c("stones", .2, .5, .8, low=2400), .5, -4, .6); sand(0, 18, -5, .5); [m.put(c("grind", .6 * i, .8, .5 + .05 * i, low=1300), 2 + 5 * i, -3, .5) for i in range(3)]; [m.strike(c("brick", r=.6 - .05 * i, low=2000), 5 + 5 * i, -5 + i, .5) for i in range(3)]; pray(2, 20, -9, (1, 1.5), .95); breath(10, 19.4, -4, 200, 1000)      # pillars and arch stand up
    boom(20, 7, (76, 34), 1.2, (("gong", -3, W(d=2.4, r=.8, low=2000)), ("gate", 1, W(d=.8, r=.5, low=2200)), ("fire_whoosh", 0, W(d=.8, r=.6, low=2400)), ("thump_a", 3, W(r=.5, low=1000))), .12, thud=-4, wet=.6); [organ(D3 * q, 20 + .3 * k, 1.6, -9 - k, 1., 2600) for k, q in enumerate((1, 1.5, 2, 2.5, 3))]; pray(19, 60, -10, (1, 1.25, 1.5, 2, 2.5), .05)
    [bell_(q, 24 + 4 * i, -10, 2.2) for i, q in enumerate((2, 1.5, 1.6667, 1.25, 1.125))]; shimmer(D4 * 2, 21, 46, 9, -12, "light", .8, 0); m.strike(c("brick", r=.55, low=2000), 47, -2, .7); [m.strike(c("brick", r=.8 + .1 * i, low=2200), 49 + 1.6 * i, -7 - i, .7) for i in range(2)]; sand(47, 70, -8, .2)      # one more stone falls
@move("open", 1.2, (18,), "Six steel wings open at one blow")
def six_wing_tempest():
    m.strike(c("wing_a", r=.55, low=2200), .5, -3, .4); [(m.put(c("wing_a", r=.7 - .03 * i, low=2400), .5 + 1.5 * i, -5, .4), click(2 + 1.7 * i, -5, .9 + .04 * i, .4)) for i in range(6)]; beat("ratchet", 9, 16.5, -7, 10, .8, 3200, .8, .3, 15); breath(6, 17.4, 0, 1000, 160, "gale", 1.8)      # folded like hands, locked along the edges
    boom(18, 5, (78, 28), 1.2, (("wing_a", 5, W(r=.3, low=1700)), ("door", 1, W(d=1.2, r=.55, low=2200)), ("gate", 1, W(d=1., r=.55, low=2400)), ("sword_clash", 0, W(r=.5, low=2800))), .08); air(23, 4, 220, 1300, 22, .25, "gale", .4, 2., f3=300)
    [(air(21 + 2.2 * i, -2 - .4 * i, 1700, 600, 5, .4, "satin"), m.put(c("sword_slide", .02, .35, .9 + .05 * (i % 3), low=4200), 20.5 + 2.2 * i, -7 - .3 * i, .5)) for i in range(7)]; beat("flock", 20, 42, -5, 7, .7, 2400, .2); [bell_(q, 30 + 3.5 * i, -9, 1.6) for i, q in enumerate((2, 1.5, 1.25))]; [m.strike(c("wing_a", r=.45, low=1700), 42 + 3 * i, -4 - 2 * i, .4) for i in range(3)]
@move("vault", 1.8, (36,), "Every halo blade meets in one bell")
def halo_convergence():
    click(.4, -4, 1.); [(ring("clapper", 1200 + 80 * (i * 3 % 7), 1.6 + 1.2 * i, -9, None, .6, False, 3800), i % 3 == 0 and organ(D3 * (2, 2.5, 3, 4)[i // 3], 1.6 + 1.2 * i, .35, -9, .9, 3000)) for i in range(12)]; m.put(c("sword_slide", 0, 1.2, .4, low=2600), 3, -7, .6); hum(D3, 2, 33, -5, "bowl_sing", .85, (1, 1.5, 2), .6, 2200); pray(8, 33, -8, (1, 1.5, 2), .9)      # an exact drawing
    [(links(15 + 2.2 * i, 16.8 + 2.2 * i, 2, -5, .7, 0, 2800), m.put(c("sword_draw", .1, .5, .7 + .04 * i, low=3600), 15.5 + 2.2 * i, -8, .5)) for i in range(7)]; m.duck(33.4, .3, 1); m.put(tone("glass_b", D4 * 4, d=1.2, low=4200), 32, -9, 1.); back("cymbal_rev", 35.4, -10, r=1.3)      # blade after blade on gold chains; stillness
    boom(36, 6, (74, 25), 1.8, (("bell", 3, W(d=3., r=D4 / pitch("bell"), low=3000)), ("sword_clash", 2, W(r=.45, low=2800)), ("gate", 1, W(d=1.4, r=.45, low=2200)), ("thunder_a", 0, W(d=1.6, r=.55, low=1700))), .05, wet=.55); [bell_(q, 36, 2 - k, 3.6, .9, True) for k, q in enumerate((1, .5, 1.5))]
    air(44, 4, 170, 1100, 34, .2, "gale", .5, 2., f3=240); swirl(40, 58, 7, -2, 400, 1500, "satin", 5); [m.put(c("sword_slide", .02, .4, .8 + .04 * i, low=3600), 40 + 2.6 * i, -8 - .3 * i, .6) for i in range(7)]; pray(38, 100, -1, (1, 1.25, 1.5, 2, 3), .2); [organ(D3 * q, 48 + .3 * k, 1.8, -7 - k, 1., 2400) for k, q in enumerate((1, 1.5, 2.25, 3))]; [bell_(q, 62 + 5 * i, -7 - i, 2.4) for i, q in enumerate((2, 1.875, 1.5, 1.25, 1))]
@move("vault", 1.6, (30,), "Crystal heart beats for all")
def resurrection_core():
    click(.4, -2, .7); [(click(1.8 + 1.5 * i, -6, .8 + .05 * i, .4), m.put(c("metal_a", 0, .25, .8 + .05 * i, low=3000), 2 + 1.5 * i, -10, .4)) for i in range(5)]; hum(D3, 2, 30, -7, "bowl_sing", .9, (1, 1.5), .6, 1800); [(heart(9 + 7 * i, -3 + 1.5 * i), chime(D4 * (1.5, 1.25, 1)[i], 9 + 7 * i, -8)) for i in range(3)]; breath(22, 29.4, -3, 160, 1000, "stream")      # plate by plate; the heart beats alone
    boom(30, 6, (72, 32), 1.3, (("splash_big", 1, W(d=1.2, r=.5, low=2000)), ("wing_a", 1, W(r=.32, low=1500)), ("thump_a", 3, W(r=.45, low=900))), .1, wet=.55); heart(30, 2, .95); [bell_(q, 30 + .1 * k, -1 - k, 3.4) for k, q in enumerate((1, 1.25, 1.5))]; pray(30, 88, -4, (1, 1.25, 1.5, 2, 2.5), .2)
    [heart(37.5 + 7 * i, -3 - i) for i in range(5)]; bed("stream", 31, 70, -7, .3, .7, low=2000); [m.put(tone("glass_b", D4 * 2 * q, d=1.3, low=3800), 33 + 3.5 * i, -11, .9) for i, q in enumerate((1, 1.25, 1.5, 2, 1.875, 1.5, 1.6667, 2, 2.5))]      # glass tubes light up
    [porcelain(70 + 1.7 * i, -11 + .3 * i, .8 - .05 * i) for i in range(5)]; click(82, 0, .7); m.strike(c("gate", 0, .5, .8, low=2000), 82, -5, .6)

# ---- Dawnbreaker: sunlit brass, feathers, warm voices, knightly things; notes on C
C2, C3, C4 = 65.4, 130.8, 261.6
def sun(q, t, db, d=2.8, wet=.8): bowl(C4 * 2 * q, t, db, d, wet, "bowl_high", 3800)
def faith(t0, t1, db, notes=(1, 1.25, 1.5, 2), peak=.35, vowel=AAH): warm(C3, t0, t1, db, notes, peak, vowel, .85, 1900)
def shine(t0, t1, db, peak=.3): bed("torch", t0, t1, db, peak, .8, low=2400); hum(C3, t0, t1, db - 3, "bowl_sing", peak, (1, 1.5, 2), .6, 2200)
def fanfare(qs, ts, d, db, hz=C4): [brass(hz * q, t, d, db, .6, 3400) for q, t in zip(qs, ts)]
def cock(t, db, wet=.8):
    """the crow of a gilded cock: three short calls of a small brass throat and a long falling one"""
    for a, d, f0, f1, f2 in ((0, .13, 480, 640, 600), (3.2, .11, 560, 700, 640), (5.8, .16, 640, 880, 800), (9.4, .62, 760, 940, 520)):
        n = int(d * SR); f = curve(n, (0, f0), (.25, f1), (1, f2)); ph = 2 * np.pi * np.cumsum(f * (1 + .012 * wander(n, 40))) / SR; x = sum(np.sin(h * ph) * h ** -.6 * np.exp(-.5 * ((h * f - 1500) / 800) ** 2) + .4 * np.sin(h * ph) * (h == 1) for h in range(1, 7)); m.put(ends(lp(x, 3400), .015, .05) * curve(n, (0, .3), (.3, 1), (.7, .8), (1, 0)), t + a, db, wet)
def hooves(t0, t1, n, db, r=.85, fall=0.): [m.strike(c("thump_a" if (3 * i + j) % 2 else "thump_b", r=r + .08 * j, low=1600), t0 + (t1 - t0) * (i + (0, .28, .52)[j]) / n, db - 1.2 * j - fall * i, .3) for i in range(n) for j in range(3)]      # a gallop
@move("open", 1.2, (13,), "Sail of sunlight cuts the night")
def dawn_daybreak_cleave():
    m.put(c("sword_slide", 0, 1., .5, low=2800), 0, -3, .4); bed("grass", 0, 12, -7, .6, .8, low=3000); shine(0, 13, -7, .95); m.put(c("satin", .2, .8, .5, low=1600), 6, -6, .4); breath(4, 12.4, -2, 160, 1200, "torch"); rise_("bowl_sing", C3, C3 * 1.5, 2, 12.4, -8, (1, 1.5), 2200)
    boom(13, 5, (92, 34), .9, (("sword_ring", 1, W(r=.6, low=3600)), ("swing_a", 3, W(r=.5, low=2600)), ("cloth", 3, W(r=.35, low=2000)), ("fire_whoosh", 1, W(r=.6, low=2600))), .1); sun(1, 13, -1); sun(1.5, 13.2, -4)
    air(20, 3, 240, 1500, 20, .3, "gale", .4, 1.9, f3=300); beat("satin", 14, 34, -4, 2.4, .5, 1900, .3); bed("fire_bush", 13, 32, -6, .3, .7, low=2200); faith(13, 44, -5, (1, 1.25, 1.5), .25); [(cloth(21 + 4 * i, -4 - i, .3, 1300), air(22 + 4 * i, -6 - i, 300, 110, 7, .3, "satin")) for i in range(3)]      # night peels off on both sides
@move("open", 1.1, (8,), "Golden lion rams through")
def dawn_wingbeat_charge():
    m.strike(c("wing_a", r=.5, low=2000), .5, -2, .4); m.put(c("satin", .3, .5, .8, low=2600), 0, -5, .4); shine(0, 8, -6, .95); breath(0, 7.4, -2, 200, 1100); hits("metal_a metal_b", 4, -9, .7, 0, 3000)
    boom(8, 4, (90, 32), .9, (("wing_a", 4, W(r=.38, low=2000)), ("gate", 1, W(d=.9, r=.6, low=2600)), ("tiger", 3, W(d=1.3, r=.52, low=2000))), .1); brass(C3, 8, .7, -2, .6, 1800, True); brass(C3 * 1.5, 8.2, .6, -5, .6, 2000)
    gust(14, 3, 18, 260, 1500, .3); hooves(10, 24, 4, -4, .8, .8); [air(15 + 3.4 * i, -5, 1300, 420, 7, .3, "fire_bush") for i in range(3)]; faith(8, 32, -6, (1, 1.5, 2), .25); [sun((1.5, 1.25, 1)[i], 22 + 3 * i, -9 - i, 1.8) for i in range(3)]; m.strike(c("wing_a", r=.55, low=2000), 27, -4, .4)
@move("open", 1.2, over(16, 24, 3), "Jousting lances ride in")
def dawn_sunlance_volley():
    [(m.strike(c("ratchet", .05, .25, .8, low=3200), .6 + 3.4 * i, -5, .4), ring("bronze", C4 * (1, 1.25, 1.5)[i], 1.4 + 3.4 * i, -4, 1.4, .7, False, 2600), m.put(c("sword_slide", 0, .4, .7 + .08 * i, low=3400), 2 + 3.4 * i, -7, .4)) for i in range(3)]; shine(0, 24, -9, .6)      # the halo turns three notches
    hooves(9, 24.4, 6, -5, .9)
    for i, t in enumerate(over(16, 24, 3)): air(t - 1.4, -2, 300, 1200, 6, .7, "gale"); boom(t, 2.5 + 1.2 * i, (98 - 6 * i, 38), .6, (("splinter", 2, W(s=.2 * i, d=.6, r=.75, low=3200)), ("shatter", 1, W(r=.6, low=3400)), ("tree_hit", 1, W(d=.5, r=.65, low=2400))), .4); sun((1, 1.25, 1.5)[i], t, -4, 2.)
    grains("splinter glass_b shatter", 25, 38, 12, -8, (.7, 1.1), .7, .5, 3800, .3); faith(16, 48, -7, (1, 1.25, 1.5), .5); beat("satin", 25, 36, -8, 6, .7, 2400, .2)
@move("open", 1.3, (19,), "Sun column stamps down")
def dawn_radiant_smite():
    m.strike(c("sword_draw", .1, .6, .7, low=3600), .5, -5, .5); bed("wind", 0, 14, -6, .6, .7, low=1200); shine(2, 19, -7, .95); sun(1.5, 5, -6, 3.); m.put(c("grind", .5, 1.1, .5, low=1200), 6, -7, .5); breath(8, 18.4, 0, 1200, 180, "gale", 1.8)      # a cloud gets a lining and opens
    boom(19, 6, (70, 25), 1.3, (("slide", 2, W(r=.45, low=1800)), ("tree_hit", 2, W(r=.45, low=2000)), ("gate", 0, W(d=1.2, r=.5, low=2200)), ("fire_hit", 2, W(r=.5, low=2300))), .08); ring("bronze", C3, 19, 0, 2.6, .6, True, 2200); sun(1, 19.1, 0, 3.4)
    air(23, 2, 280, 1700, 16, .3, "fire_bush", .4, 2., .8, f3=420); [ring("bronze", C4 * q, 21 + 1.3 * i, -6 - .3 * i, 1.2, .7, False, 3000) for i, q in enumerate((1, 1.25, 1.5, 1.875, 2))]; faith(19, 48, -4, (1, 1.25, 1.5, 2), .15); sand(27, 60, -4, .3); [m.strike(c("stones", .3 * i, .4, .8, low=2300), 33 + 4 * i, -7 - i, .4) for i in range(3)]      # petals of a crown; it sinks to dust
@move("vault", 1.2, (14,), "Halo snaps open, the sun flares")
def dawn_solar_flare():
    [m.strike(c("sword_slide", 0, .25, .9 - .05 * i, low=3400), .5 + .7 * i, -6, .4) for i in range(5)]; m.strike(c("gate", 0, .5, .7, low=2000), 5, -4, .5); hum(C2 * 2, 4, 14, -8, "bowl_low", .7, (1, 1.0667), .7, 900); bed("wind", 0, 13.6, -10, .3, .5, low=600); breath(9, 13.4, -7, 140, 700, "torch")      # it folds shut: a dark disc, silence
    boom(14, 5, (84, 30), 1.1, (("fire_hit", 3, W(r=.5, low=2400)), ("fire_whoosh", 3, W(r=.55, low=2600)), ("sword_draw", 0, W(d=.8, r=.65, low=3400)), ("wing_a", 2, W(r=.35, low=1700))), .06); sun(1, 14, 1, 3.4); sun(1.25, 14.1, -2, 3.); sun(1.5, 14.2, -3, 3.)
    [air(16.5 + 1.6 * i, 1 - .8 * i, 260, 1500 - 90 * i, 9, .35, "fire_bush", .4, 1.9, .75, f3=200) for i in range(8)]; faith(14, 46, -3, (1, 1.25, 1.5, 2, 2.5), .12); [cloth(29 + 1.5 * i, -7 - i, .4, 1700) for i in range(4)]
@move("open", 1.4, (20,), "Golden cock crows, banner unrolls")
def dawn_rally_of_dawn():
    m.strike(c("sword_clash", r=.7, low=3400), .5, -2, .4); m.strike(c("coal", .1, .4, .7, low=2200), .5, -4, .3); beat("wing_b", 1, 9, -4, 5, 1., 2600, .5); shine(0, 20, -9, .9); cock(4, -1); m.put(c("creak_a", .2, .7, .7, low=1800), 11, -8, .4); breath(12, 19.4, -4, 180, 1000)
    boom(20, 4, (92, 38), .8, (("cloth", 4, W(r=.36, low=2400)), ("wing_a", 3, W(r=.4, low=2000)), ("satin", 1, W(d=.7, r=.55, low=2400))), .15, thud=-5); [brass(C4 * q, 20, 1., -3 - k, .6, 3000, k == 0) for k, q in enumerate((1, 1.25, 1.5))]; faith(20, 66, -3, (1, 1.25, 1.5, 2), .2)
    fanfare((1, 1.25, 1.5, 1.25, 1.5, 1.6667, 2), (32, 35, 38, 41, 42.5, 44, 47), .3, -7); brass(C4 * 2, 47, .9, -7, .8, 3000); brass(C4 * 1.25, 47, .9, -9, .8, 2600); beat("satin", 22, 62, -3, 1.6, .5, 2000, .3); [cloth(27 + 7 * i, -4 - i, .45, 2200) for i in range(4)]
@move("hall", 1.3, (17,), "Golden scales tip, gavel falls")
def dawn_lightbringers_verdict():
    links(.5, 5, 5, -5, .8, 0, 3400); [ring("silver", C4 * (2, 2.25)[i % 2], 4 + 2 * i, -5 + .3 * i, .9, .7, False, 4200) for i in range(5)]; [m.put(c("hinge", .1, .3, .9 + .1 * (i % 2), low=2400), 4 + 3 * i, -9, .4) for i in range(3)]; shine(0, 17, -9, .9); air(15.4, -2, 160, 700, 9, .8, "gale"); hits("metal_a", 13.4, -5, .6, 0, 3000)      # the pans rock, the sun side falls
    boom(17, 5, (86, 31), 1., (("door_slam", 3, W(r=.6, low=2400)), ("tree_hit", 3, W(d=.7, r=.6, low=2600)), ("thump_b", 2, W(r=.55, low=1200))), .06, wet=.55); ring("clapper", 260, 17, 4, None, .8, True, 2200); ring("bronze", C3, 17, -1, 2.4, .7, True, 2000)
    sun(1, 18, -3, 3.4); shine(17, 48, -5, .2); bed("fire_bush", 18, 44, -7, .3, .8, low=2400); faith(18, 48, -6, (1, 1.5, 2), .3); [ring("silver", C4 * q, 26 + 3.4 * i, -8 - i, 1.4, .8, False, 4200) for i, q in enumerate((2, 1.875, 1.5, 1.25))]
@move("open", 1.3, (22,), "Morning star crashes to earth")
def dawn_morning_star_dive():
    m.strike(c("wing_a", r=.45, low=1900), 2, 0, .4); m.put(c("satin", 0, .4, .9, low=2600), 0, -4, .4); air(5, 0, 260, 1700, 10, .35, "gale", .4, 1.7, f3=2200); m.strike(c("wing_a", r=.6, low=2000), 5.5, -4, .5); sun(3, 9, -7, 2.4); hum(C4, 6, 21, -9, "glass_rub", .9, (1, 1.5), .7, 2600)      # up; a point in the sky
    links(10, 20, 7, -7, .7, -.1, 2800); breath(10, 21.3, 2, 1500, 150, "fire_bush", 2., 1.8)
    boom(22, 7, (66, 23), 1.5, (("tree_hit", 2, W(r=.42, low=1900)), ("gate", 1, W(d=1.4, r=.42, low=2000)), ("collapse", 1, W(d=1.4, r=.55, low=2100)), ("fire_hit", 2, W(r=.45, low=2200))), .06); ring("bronze", C3 * .75, 22, 0, 2.4, .6, True, 1900); air(27, 3, 180, 900, 20, .25, "gale", .4, 2.)
    grains("stones brick thump_b", 25, 40, 14, -4, (.5, .85), .7, .3, 2400, .5); rumble(22, 40, -3, .15); wire(C3, 23, 46, -8, 1.02, .05, .7, 1600); faith(23, 54, -6, (1, 1.25, 1.5), .3); sand(28, 60, -8, .3)
@move("vault", 1.7, (34,), "Twelve golden knights charge out")
def dawn_sunrise_reckoning():
    m.strike(c("sword_ring", r=.6, low=3200), .4, -3, .8); [m.put(c("sword_slide", 0, .4, .7 + .06 * i, low=3400), 1.5 + 2.2 * i, -7, .5) for i in range(5)]; shine(0, 33, -6, .8); bed("grind", 10, 27, 0, .5, .5, low=1300); rumble(10, 30, -3, .7, .6); [ring("bronze", C3 * q, 12 + 4 * i, -4, 2.6, .8, False, 1900) for i, q in enumerate((1, 1.25, 1.5, 2))]; faith(8, 33, -7, (1, 1.5), .75, OOH)      # sigil; the rim of the disc rises
    m.strike(c("gate", 0, .7, .5, low=1700), 27, -2, .6); m.duck(31.5, .45, 1); breath(28.5, 33.3, -4, 110, 700, "torch")      # it stops, blue shadow
    boom(34, 7, (66, 24), 1.8, (("gong", 1, W(d=3., r=.65, low=1900)), ("thunder_a", 1, W(d=1.8, r=.55, low=2000)), ("fire_hit", 3, W(r=.45, low=2300)), ("gate", 1, W(d=1.4, r=.45, low=2200))), .05, wet=.5); air(42, 4, 200, 1300, 32, .22, "gale", .45, 2., f3=260); [brass(C3 * q, 34, 1.6, -2 - k, .7, 2200) for k, q in enumerate((1, 1.5, 2, 2.5))]
    hooves(37, 66, 11, -1, .8, .35); [m.strike(c("sword_clash", r=.6 + .05 * i, low=3000), 40 + 3.3 * i, -7 - .4 * i, .6) for i in range(6)]; faith(34, 92, -2, (1, 1.25, 1.5, 2, 3), .15); [horn(C3 * q, a, b, -7, .3, .9, 1800) for q, a, b in ((1, 46, 56), (1.5, 52, 72))]; [sun(q, 70 + 4.5 * i, -8, 3.) for i, q in enumerate((1.5, 1.25, 1.125, 1))]; sand(70, 110, -10, .3)
@move("vault", 1.7, (28,), "Sun horses let down the crown")
def dawn_solar_crown():
    m.strike(c("wing_a", r=.4, low=1500), .5, -5, .5); rumble(0, 28, -5, .6, 1.1); hooves(1, 26, 9, -3, 1.); bed("grind", 0, 26, -8, .6, .9, low=1500); [m.strike(c("jingle", .1 * i, .5, .8, low=4200), 3 + 4.4 * i, -10, .6) for i in range(6)]; say(9, -4, C4 * 1.6, .55, ((0, 600, 1500, .9), (.5, 700, 1700, 1), (1, 450, 1200, .4)), ((0, 1), (.2, 1.25), (1, .7)), 1., 1, 2600, .2, spread=.02); shine(0, 28, -8, .9); air(14, -1, 260, 1000, 20, .5, "gale", .4)      # the chariot goes round in the sky; a neigh
    links(20, 27, 6, -6, .9, 0, 3000); breath(20, 27.4, -4, 160, 1000, "torch")
    boom(28, 4, (74, 33), 1.4, (("gong", 1, W(d=3., r=.85, low=2200)), ("fire_whoosh", 1, W(r=.5, low=2200)), ("sword_ring", -1, W(r=.5, low=3000))), .1, thud=-3, wet=.6); [brass(C4 * q, 28, 1.5, -2 - k, .7, 3000, k == 0) for k, q in enumerate((1, 1.25, 1.5, .5))]; faith(28, 88, 0, (1, 1.25, 1.5, 2, 2.5), .18); [sun(q, 28.1 + .1 * i, -2 - i, 4.) for i, q in enumerate((1, 1.5))]
    [ring("silver", C4 * q, 38 + 2.6 * i, -7, 1.6, .9, False, 4200) for i, q in enumerate((2, 2.5, 3, 2.25, 2.5, 3.75, 3))]; fanfare((1.5, 1.25, 1.5, 2), (46, 49, 51, 54), .32, -8); [brass(C4 * q, 57, 1.4, -8 - k, .9, 2600) for k, q in enumerate((2, 1.5, 1.25))]; beat("torch", 30, 80, -6, .7, .7, 2000, .3)      # it turns above; everyone gets a small one

# ---- Winterfang: thick ice, snow, howling wind, paws, bone and wood; notes on F minor
F2, F3, F4 = 87.3, 174.6, 349.2
def ice(t, db, r=.6, k=0, low=3400): m.strike(c(("ice_break", "ice_rock", "ice_crack", "shatter")[k % 4], r=r, low=low), t, db, .45)
def cold(t0, t1, db, peak=.5, notes=(1, 1.2, 1.5)): bed("wind_howl", t0, t1, db, peak, .9, low=1700); hum(F3, t0, t1, db - 5, "glass_rub", peak, notes, .7, 2200)
def creep(t0, t1, n, db): grains("ice_lake ice_crack", t0, t1, n, db, (.7, 1.2), 1.3, .5, 4000, .25)      # frost that creeps
def snow(t0, t1, db, peak=.4, r=.6): bed("coal", t0, t1, db, peak, r, low=1500); bed("satin", t0, t1, db - 3, peak, .4, low=1300); bed("leaves", t0, t1, db - 6, peak, .5, low=1800)
def paw(t, db, r=.9): m.strike(c("thump_b", r=r, low=1100), t, db, .3); m.strike(c("coal", .2, .15, .9, low=1800), t, db - 5, .3)
def snarl(t, db, r=.6, s=.1, d=1., low=1900): m.put(c("tiger", s, d, r, low=low), t, db, .45)
def howl_(t, db, r=1., s=.2, d=2.4, low=3200, wet=.8): m.put(ends(lp(rate(src("howl")[int(s * SR):int((s + d) * SR)], r), low), .1, .7), t, db, wet)
@move("open", 1.1, (12,), "Crossed ice tusks crack")
def winter_fang_rend():
    m.strike(c("sword_clash", r=.75, low=3600), .5, -4, .5); creep(0, 11, 9, -4); cold(0, 12, -6, .9); breath(3, 11.4, -3, 160, 1100, "wind_howl"); m.put(c("sword_slide", 0, .4, .9, low=3800), 5, -8, .4); snarl(5, -7, .55, .1, .6, 1200)
    boom(12, 4, (94, 35), .8, (("swing_a", 3, W(r=.6, low=3000)), ("sword_draw", 0, W(s=.15, d=.7, r=.75, low=4000)), ("ice_break", 3, W(r=.55, low=3200))), .1); m.strike(c("swing_b", r=.7, low=2800), 13.6, 0, .4); m.put(c("ice_lake", 1., .7, .55, low=2600), 14.5, -3, .5)      # they press together
    ice(18.5, 2, .5); ice(18.5, 1, .55, 3); m.strike(c("tree_hit", 0, .5, .7, low=2000), 18.5, -2, .3); air(20, 0, 1500, 400, 12, .2, "wind_howl"); [ice(20.5 + 1.4 * i, -4 - .7 * i, .75 + .06 * i, i, 3600) for i in range(7)]; ring("bronze", F3 * 1.5, 24, -9, 1., .5, False, 2400); cold(14, 40, -8, .3)
@move("open", 1.3, (16,), "Howl lets the snow slope go")
def winter_howl_of_the_white():
    m.strike(c("cloth", r=.4, low=1500), .4, -5, .4); breath(0, 8, -2, 900, 180, "wind", 1.5); cold(0, 48, -6, .4); howl_(3.6, 1, 1.15, .3, 2.6); [m.strike(c("creak_b", r=.6, low=1500), 7 + 4 * i, -8, .5) for i in range(2)]; m.strike(c("thump_a", r=.4, low=600), 11.5, 0, .5); rumble(10, 34, -1, .5, .6)      # she howls; the slope lets go
    boom(16, 5, (68, 26), 1.3, (("wing_a", 3, W(r=.25, low=1200)), ("collapse", 1, W(d=1.4, r=.5, low=1500)), ("cloth", 3, W(r=.24, low=1300))), .12); snow(15, 42, 3, .3, .5); beat("gale", 16, 42, 0, 1.6, .55, 1000, .35); air(24, 2, 140, 620, 26, .4, "gale", .4, 1.9)
    m.strike(c("tree_hit", r=.6, low=1800), 27, -3, .4); m.strike(c("splinter", 0, .5, .7, low=2200), 27, -5, .4); [m.strike(c("wing_a", r=.26 + .02 * i, low=1000), 21 + 4 * i, -2 - i, .4) for i in range(5)]; snow(40, 60, -8, .2, .7)
@move("open", 1.1, (8,), "Ice slide races and breaks")
def winter_glacier_fang_slash():
    paw(.5, -3); paw(1.6, -4); creep(0, 7, 6, -3); breath(0, 7.4, -2, 220, 1400, "wind_howl"); m.put(c("sword_slide", 0, .4, .8, low=3600), 3, -6, .4)
    boom(8, 4, (96, 36), .7, (("swing_a", 3, W(r=.6, low=3000)), ("ice_break", 2, W(r=.6, low=3300)), ("sword_draw", 0, W(s=.15, d=.7, r=.7, low=3800))), .12); air(14, 3, 420, 1700, 18, .35, "wind_howl", .35, 1.7, f3=500); bed("ice_lake", 8, 24, -2, .35, .8, low=3400); bed("rain", 8, 23, -7, .3, 1., low=3800); m.put(c("sword_slide", 0, 1.2, .55, low=3200), 9, -3, .5)      # the edge cuts a spray of shavings
    [boom(21 + 3.2 * i, -1 - 1.4 * i, (92 + 6 * i, 42), .5, (("ice_break", 2, W(r=.48 + .06 * i, low=2900)), ("shatter", 0, W(r=.6 + .06 * i, low=3300)), ("brick", 0, W(r=.6, low=2000))), .8) for i in range(4)]; cold(8, 38, -8, .3)
@move("open", 1.2, over(16, 28, 6), "Six icicles break off the eaves")
def winter_frost_barrage():
    m.strike(c("cloth", r=.7, low=2600), .4, -3, .4); beat("satin", 0, 6, -4, 9, .8, 2600, .4); creep(3, 14, 12, -3); [m.put(tone("glass_b", F4 * 2 * q, d=.9, low=4000), 4 + 1.7 * i, -9, .8) for i, q in enumerate((1, 1.2, 1.5, 1.8, 1.35, 2))]; m.strike(c("wing_a", r=.3, low=1100), 9, -5, .4); cold(0, 48, -9, .4)      # frost freezes in the air, a snowy roof edge forms
    for i, t in enumerate(over(16, 28, 6)): m.strike(c("ice_crack", 0, .2, .8 + .06 * i, low=3800), t - 1.5, -6, .4); boom(t, .8 + .7 * i, (112 - 6 * i, 46), .42, (("ice_rock", 3, W(r=.75 - .05 * i, low=3500)), (("ice_break", "shatter")[i % 2], 1, W(r=.7 - .02 * i, low=3500)), ("arrow_wood", 1, W(r=.7, low=2600))), .55); m.put(tone("glass_a", F4 * 2 * (1, 1.2, 1.5, .9, 1.35, 1.8)[i], d=.7, low=4000), t, -8, .7)
    grains("ice_lake ice_rock glass_b", 29, 44, 14, -6, (.7, 1.1), .7, .5, 3800, .3); m.strike(c("cloth", r=.3, low=1300), 38, -4, .4)
@move("open", 1.4, (20,), "Winter spirit blows the ring white")
def winter_blizzard_circle():
    ring("silver", F4 * 3, .4, 0, None, .9, False, 5000); ring("silver", F4 * 3, 4, -3, None, .9, False, 5000); cold(0, 62, -4, .5); chime(F4 * 2, 8, -9, d=1.4); snow(6, 20, -5, .8, .5); say(9, -4, F2 * .9, 1.2, OHM, ((0, .9), (.4, 1.05), (1, .85)), .9, 3, 800); breath(12, 19.4, -1, 700, 140, "gale")      # a bell, one flake; the old one bends over and breathes in
    boom(20, 4, (76, 29), 1.1, (("wing_a", 4, W(r=.28, low=1500)), ("cloth", 2, W(r=.28, low=1500)), ("ice_break", 0, W(r=.45, low=2400))), .1, wet=.45); say(20.5, 0, F2 * 1.5, 1.6, OOH, ((0, 1.05), (.3, 1.1), (1, .85)), .8, 3, 1500); beat("wind_howl", 20, 50, 2, 1.4, .95, 2300, .3, .4, 2.2); beat("gale", 20, 50, 1, 1.1, .8, 1500, .3); bed("rain", 20, 50, -8, .4, .7, low=3000)
    grains("ice_crack nuts", 23, 46, 20, -8, (.7, 1.2), 1., .3, 3800, .18); say(52, -5, F2 * .85, .7, OHM, wet=1., n=2, low=700); snow(53, 74, -3, .2, .5); m.strike(c("cloth", r=.24, low=1000), 55, -2, .5)      # it nods and falls into a drift
@move("open", 1.1, (13, 17, 21), "Three snow leopards spring")
def winter_pounce_rend():
    paw(.5, -5, .8); bed("wind", 0, 11, -8, .5, .7, low=900); purr(0, 10, -5, 25); [m.strike(c("cloth", r=.8, low=2200), 4 + 2.6 * i, -10, .3) for i in range(3)]; breath(7, 12.4, -5, 160, 900, "satin")      # only the tail tip moves
    for i, t in enumerate((13, 17, 21)): air(t - 1, -3, 300, 1200, 4, .7, "satin"); boom(t, 2 + 1.3 * i, (102 - 6 * i, 38), .6, (("tiger", 2, W(s=.1 * i, d=.6, r=.8 - .07 * i, low=2300)), ("ice_break", 2, W(r=.62 - .04 * i, low=3300)), ("swing_b", 2, W(r=.65, low=2800))), .4); [m.strike(c("sword_slide", .02, .16, 1. + .08 * k, low=4000), t + .5 + .4 * k, -6, .4) for k in range(3)]      # each leaves three claw cuts
    ice(27, -1, .55); ice(27.3, -3, .65, 3); [ice(29 + 1.8 * i, -6 - i, .8, i) for i in range(4)]; paw(31, -4, .8); snarl(32, -7, .45, .3, .7, 1100); cold(13, 44, -9, .4)
@move("cave", 1.3, (17,), "Frozen waterfall closes round")
def winter_ice_prison():
    ice(.5, -4, .8, 2); [m.put(c("ice_lake", .6 * i, .8, .7 + .1 * i, low=3200), 1 + 3.4 * i, -3, .7) for i in range(4)]; [m.put(tone("glass_a", F4 * q, d=1.2, low=3200), 2 + 3 * i, -8, 1.) for i, q in enumerate((2, 1.8, 1.5, 1.2))]; cold(0, 17, -7, .9); breath(6, 16.4, -2, 160, 1200, "stream")      # clear ice sings
    boom(17, 5, (84, 30), 1.1, (("ice_break", 3, W(r=.42, low=2700)), ("splash_big", 1, W(d=.9, r=.55, low=2600)), ("tree_hit", 1, W(r=.55, low=2000))), .1); [(ice(18.6 + 1.5 * i, -2 - .3 * i, .5 + .06 * i, i, 3000), m.put(tone("glass_b", F4 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i], d=1.2, low=3600), 18.6 + 1.5 * i, -8, .9)) for i in range(6)]; cold(17, 50, -6, .3)      # column over column, like organ pipes
    [m.strike(c("tree_hit", 0, .2, 1.3, low=2600), 39 + 1.8 * i, -5, .5) for i in range(2)]; m.put(c("ice_lake", 2., .6, .9, low=3400), 43, -3, .6); [boom(47 + 3 * i, -1 - 1.5 * i, (88, 38), .6, (("ice_break", 2, W(r=.45 + .05 * i, low=2700)), ("brick", 1, W(r=.55, low=1900)), ("shatter", 0, W(r=.55, low=3000))), .7) for i in range(3)]      # she knocks; three big pieces
@move("open", 1.4, (18,), "Elk sled races round the pack")
def winter_pack_call():
    whistle(0, -4, ((0, 700), (.15, 1050), (.5, 1040), (.7, 1400), (1, 1250)), .55, 1.2); whistle(0, -14, ((0, 1404), (.15, 2106), (.5, 2086), (.7, 2806), (1, 2506)), .55, 1.2); howl_(6, -9, 1.3, .3, 1.6, 2600, 1.4); cold(0, 58, -9, .4); hooves(9, 18, 3, -7, .8); breath(9, 17.4, -4, 200, 1000, "gale")      # a bone whistle, answered from far
    boom(18, 3, (92, 36), .8, (("cloth", 3, W(r=.32, low=1700)), ("tree_hit", 1, W(d=.5, r=.7, low=2000)), ("jingle", 0, W(d=1., r=.8, low=4200)), ("wing_a", 2, W(r=.38, low=1700))), .2); hooves(19, 47, 10, -1, .8, .25); snow(18, 48, -2, .35, .8); m.put(c("creak_a", .2, 1., .8, low=1900), 24, -8, .4); m.put(c("wicker", .5, 1.2, .8, low=2000), 33, -8, .4)
    [ring("silver", F4 * 3 * (1, 1.125, 1.2)[i % 3], 18 + 1.4 * i, -9 + 2 * np.sin(i / 3), None, .6, False, 4800) for i in range(21)]; [pluck(F3 * q, 24 + 3.4 * i, -6, 1.2, 1., 1.2, .6) for i, q in enumerate((1.5, 1.8, 2, 2.4, 2, 1.8, 2.7))]; air(44, -4, 900, 250, 16, .3, "gale")
@move("vault", 1.7, (34,), "Giant snow crystal, all stands white")
def winter_eternal_frost():
    chime(F4 * 2, .3, -3); [(creep(1 + 4 * i, 4 + 4 * i, 5, -5), chime(F4 * q, 3 + 4 * i, -8 + .3 * i)) for i, q in enumerate((1, 1.2, 1.5, 1.8, 2))]; cold(0, 34, -6, .8); warm(F2, 6, 34, -6, (1, 1.5, 1.8), .85, OOH, .9, 1000); [m.put(c("ice_lake", .5 * i, 1., .5, low=2200), 14 + 5 * i, -2, .6) for i in range(3)]; rise_("glass_rub", F3, F4, 16, 32.4, -5, (1, 1.2, 1.5), 2800, .7); m.duck(31.6, .35, 1); breath(26, 33.4, -4, 1200, 200, "wind_howl")      # frost flowers; six arms grow; time stands still
    boom(34, 6, (70, 25), 1.8, (("ice_break", 4, W(r=.36, low=2400)), ("thunder_a", 0, W(d=1.6, r=.5, low=1600)), ("bell", 0, W(d=2.6, r=F3 * 1.5 / pitch("bell"), low=2000)), ("shatter", 2, W(r=.45, low=2800))), .05, wet=.55); [chime(F4 * q, 34 + .12 * i, 0 - i, d=2.6, hit=True) for i, q in enumerate((1, 1.2, 1.5, 2))]; air(44, 4, 1300, 170, 38, .2, "wind_howl", .5, 2., 1.2); bed("gale", 35, 74, -2, .2, .6, low=1000)
    grains("ice_crack ice_rock glass_b", 37, 64, 34, -7, (.7, 1.2), .8, .5, 3800, .22); cold(36, 104, -6, .25); warm(F2, 36, 88, -5, (1, 1.5, 1.8, 2.4), .3, OOH, 1., 1100)
    boom(76, 1, (62, 24), 1.6, (("ice_break", 2, W(r=.35, low=2000)), ("shatter", 1, W(r=.5, low=2600))), .5, wet=.8); ring("temple", F2, 76, 1, 3.4, .9, True, 1200); [ice(78 + 1.8 * i, -6 - i, .6 + .06 * i, i, 3200) for i in range(6)]      # it breaks with one deep tone
@move("open", 1.6, (32,), "Glacier front breaks across the field")
def winter_winters_judgement():
    hits("sword_clash ice_rock thump_a", .5, 0, .6, 0, 2800); [m.put(c("ice_lake", .7 * i, 1., .45, low=2000), 2 + 6 * i, -2 + i, .5) for i in range(4)]; rumble(2, 34, 0, .85, .5); bed("grind", 8, 32, 0, .8, .42, low=1100); [ice(6 + 6 * i, -4 + i, .5 - .03 * i, i, 2400) for i in range(4)]; cold(0, 32, -8, .7); breath(20, 31.3, 0, 120, 700, "gale", 2.)      # both daggers in the ground; it groans below
    boom(32, 7, (60, 22), 1.8, (("ice_break", 4, W(r=.33, low=2200)), ("collapse", 2, W(d=2., r=.48, low=1900)), ("tree_hit", 2, W(r=.4, low=1700)), ("thunder_a", 1, W(d=1.8, r=.5, low=1600))), .05); bed("grind", 32, 66, 1, .3, .45, low=1300); bed("collapse", 32, 64, -1, .3, .5, low=1500); air(40, 3, 150, 750, 28, .3, "gale", .4, 2.)
    [boom(40 + 7 * i, 2.5 - 1.1 * i, (76 - 3 * i, 28), .9, (("ice_break", 3, W(r=.42 - .02 * i, low=2500)), ("shatter", 1, W(r=.5, low=2700)), ("splash_big", -2, W(r=.4, d=1.2, low=1500)), ("stones", 0, W(s=.4 * i, d=.9, r=.55, low=2000))), .6) for i in range(4)]; m.put(c("creak_a", .1, 1.6, .33, low=1100), 48, -4, .6)      # slabs calve left and right; the old longboat groans
    m.put(c("ice_lake", 1.5, 1.6, .35, low=1300), 66, 0, .8); say(67, -5, F2 * .7, 1., OHM, wet=1., n=2, low=600); m.strike(c("collapse", 0, 2., .6, low=1900), 76, 0, .4); snow(76, 108, -4, .2, .7); chime(F4 * 1.5, 84, -10)

# ---- Crimson Sovereign: swords, velvet, iron and gold, slow heavy ruby, a dark choir; notes on G minor
G2 = 98.; COURT = (1, 1.2, 1.5, 2)
def court(t0, t1, db, notes=COURT, peak=.5): warm(G2, t0, t1, db, notes, peak, OOH, .9, 1200); hum(G2, t0, t1, db - 4, "bowl_sing", peak, (1, 1.5), .6, 1300)
def velvet(t, db, r=.3, low=1500): m.strike(c("cloth", r=r, low=low), t, db, .4); m.strike(c("wing_a", r=r, low=low), t + .4, db - 3, .4)
def ruby(t0, t1, db, peak=.3): bed("mud", t0, t1, db, peak, .45, low=1100); bed("stream", t0, t1, db - 4, peak, .4, low=1200)      # thick and slow, like molten glass
def steel(t, db, r=.6, k=0, low=3600): m.strike(c(("sword_ring", "sword_clash", "sword_draw", "metal_b")[k % 4], 0, .9, r, low=low), t, db, .45)
def pane(t, db, r=.55, low=3200): m.strike(c("shatter", r=r, low=low), t, db, .5); m.strike(c("glass_a", r=r * .8, low=low), t, db - 3, .5); m.strike(c("ice_break", r=r * .8, low=low * .8), t, db - 1, .4)
def slash(t, db, r=.75, duck=.3, f=(100, 38), extra=()): boom(t, db, f, .6, (("sword_draw", 1, W(s=.15, d=.7, r=r, low=4400)), ("swing_a", 3, W(r=.65 * r, low=2800)), ("sword_ring", 0, W(r=.8 * r, low=3600))) + tuple(extra), duck)
def tomtom(t, db, hz=62., wet=.55): ring("taiko", hz, t, db, 1.6, wet, True, 1100); m.strike(c("thump_a", r=.55, low=700), t, db - 2, .4)
def royal(qs, t, dt, db, d=1.6): [ring("bronze", 4 * G2 * q, t + dt * i, db - .3 * i, d, .8, False, 3000) for i, q in enumerate(qs)]
@move("hall", 1.2, (10, 13, 17), "Three cuts write the royal mark")
def sovereign_crimson_edge():
    m.strike(c("cloth", r=.5, low=2200), .5, -4, .4); m.put(c("sword_slide", 0, .8, .55, low=3000), .5, -3, .4); court(0, 11, -8, peak=.9); breath(3, 9.4, -4, 180, 1000, "satin")
    [(slash(t, 2 + 1.2 * i, .78 - .06 * i, .35, (104 - 7 * i, 38)), m.put(tone("glass_a", G2 * 4 * (1, 1.2, 1.5)[i], d=1.4, low=3200), t, -6, .8)) for i, t in enumerate((10, 13, 17))]; ruby(10, 30, -7)      # each leaves a band of ruby glass
    m.strike(c("ice_crack", r=.6, low=3000), 25, -2, .5); pane(27, 1, .55); [pane(28.6 + 1.5 * i, -5 - i, .62 + .06 * i) for i in range(4)]; m.put(c("ice_lake", 2, 1., .45, low=1800), 28, -5, .5); court(17, 42, -8, peak=.3)      # it cracks and slides apart
@move("hall", 1.2, over(16, 26, 4), "Four crown daggers dart off")
def sovereign_blade_crown():
    ring("bronze", G2 * 6, .4, -2, 1.6, .6, False, 3400); [m.strike(c("metal_a", 0, .3, .8 + .07 * (i % 3), low=3200), 3 + 1.1 * i, -5, .4) for i in range(6)]; beat("nuts", 2, 10, -6, 6, .7, 3000); [m.put(c("sword_slide", .02, .3, .8 + .07 * i, low=3800), 9.5 + 1.2 * i, -6, .4) for i in range(4)]; court(0, 16, -10, peak=.9)      # shaken like a dice cup
    for i, t in enumerate(over(16, 26, 4)): air(t - 1.4, -3, 500, 1500, 4, .6, "satin"); boom(t, 1.8 + .9 * i, (106 - 6 * i, 42), .5, (("arrow_wood", 3, W(r=.62, low=3000)), ("sword_clash", 1, W(r=.75 - .05 * i, low=3400)), ("tree_hit", 0, W(d=.4, r=.75, low=2200))), .45); ring("bronze", G2 * 4 * (1, 1.2, 1.5, 1.8)[i], t, -4, 1.2, .6, True, 3200)
    royal((2, 1.5, 1.2, 1), 30, 2.2, -8); court(20, 46, -8, peak=.3); m.strike(c("cloth", r=.6, low=2200), 40, -8, .4)
@move("hall", 1.3, (16,), "Lion seal stamps the decree")
def sovereign_bloody_decree():
    m.strike(c("metal_a", 0, .4, .7, low=2800), .4, -6, .4); m.put(c("pages", 0, 1.2, .7, low=3200), 0, -1, .4); m.put(c("page_b", r=.6, low=3000), 3, -4, .4); [m.put(c("page_c", .1, .22, 1.3 + .1 * (i % 2), low=4000), 6 + 1.3 * i, -9, .3) for i in range(6)]; m.put(c("mud", 0, .7, .7, low=1500), 10, -5, .4); court(0, 16, -8, (1, 1.5), .9); air(14.5, -3, 170, 650, 8, .8)      # the scroll unrolls, the pen scratches, hot wax drips
    boom(16, 5, (80, 30), 1., (("door_slam", 3, W(r=.5, low=1700)), ("thump_a", 3, W(r=.5, low=1000)), ("blop", 2, W(r=.35, low=1300)), ("gate", 0, W(d=.8, r=.55, low=2000))), .08, wet=.5); ring("temple", G2 * 2, 16, 0, 3., .8, True, 1800); m.put(c("mud", 1, .8, .5, low=1100), 17, -4, .4)
    court(16, 54, -4, (1, 1.2, 1.5, 2, 2.4), .3); royal((1, 1.5, 1.2), 25, 3.4, -9, 2.); m.put(c("pages", 1, 1.3, .8, low=3000)[::-1], 40, -5, .4); m.strike(c("arrow_wood", 0, .3, .8, low=2400), 50, -5, .4)
@move("hall", 1.1, (8,), "Red carpet rolls over them")
def sovereign_sanguine_stride():
    m.strike(c("thump_b", r=.8, low=1300), .5, -4, .4); velvet(1, -3, .4); ruby(0, 8, -5, .8); breath(1, 7.4, -4, 170, 800, "satin")
    boom(8, 4, (88, 34), .8, (("cloth", 4, W(r=.27, low=1600)), ("wing_a", 3, W(r=.32, low=1500)), ("thump_a", 2, W(r=.55, low=1100))), .15); beat("satin", 8, 24, 0, 6.5, .45, 1500, .3, .35, 4); rumble(8, 24, -3, .3, .9); [m.strike(c("thump_b", r=.6 + .03 * i, low=1000), 11 + 2.8 * i, -3 - i, .3) for i in range(4)]      # it rolls like a wheel
    [(m.strike(c("metal_a", 0, .25, .75 + .05 * i, low=2800), 10 + 2 * i, -7, .5), m.put(c("fire_hit", 0, .4, 1.1 + .05 * i, low=2600), 10.3 + 2 * i, -7, .4)) for i in range(6)]; court(6, 34, -7, peak=.35); air(26, -1, 300, 1100, 8, .6, "satin"); velvet(29, -3, .42, 1800)      # candelabra shoot up; the carpet is pulled away
@move("vault", 1.2, over(14, 24, 6), "Blade stair climbs and strikes")
def sovereign_sword_stair():
    [m.strike(c("thump_a", r=.5, low=900), .5 + 4 * i, -2 + i, .6) for i in range(3)]; m.put(c("grind", .3, 1.2, .55, low=1400), 1, -3, .4); court(0, 14, -8, peak=.9); m.put(c("sword_slide", 0, .7, .5, low=2800), 9, -5, .4); rumble(2, 24, -4, .8)
    for i, t in enumerate(over(14, 24, 6)): boom(t, (.4 + .5 * i) if i < 5 else 5, (96 - 4 * i, 36), .5 + .1 * (i > 4), (("gate", 1, W(d=.7, r=.55 + .05 * i, low=2600)), ("sword_ring", 1, W(r=.5 + .06 * i, low=3200)), ("brick", 2, W(r=.55, low=2000))), .5 if i < 5 else .15); ring("bronze", G2 * 2 * (1, 1.125, 1.2, 1.5, 1.8, 2)[i], t, -3, 1.5, .7, True, 2600)
    m.put(c("grind", 1.5, .7, .6, low=1500), 26, -5, .4); m.strike(c("stones", .3, 1., .65, low=2200), 25.5, -3, .4); [m.strike(c("sword_slide", 0, .3, 1. - .06 * i, low=3400), 35 + 1.2 * i, -5 - .4 * i, .4) for i in range(6)]; steel(43, -4, .6, 1); court(24, 50, -7, peak=.3)      # folds like a fan
@move("open", 1.3, (20,), "Red sky is cut and falls")
def sovereign_crimson_sky_cleave():
    velvet(1, 0, .4); air(3, -2, 250, 1100, 9, .4, "satin"); [velvet(6 + 1.5 * i, -4, .34) for i in range(2)]; court(4, 20, -4, (1, 1.2, 1.5, 2, 2.4), .9); rise_("glass_rub", G2 * 2, G2 * 3, 6, 18.4, -7, (1, 1.2), 2200); m.put(c("sword_draw", .1, .8, .6, low=3200), 11, -7, .5); breath(12, 19.3, -3, 150, 900, "gale")      # the cape opens, the sky turns ruby
    slash(20, 5, .55, .08, (76, 27), (("shatter", 3, W(r=.45, low=2600)), ("ice_break", 2, W(r=.42, low=2500)), ("thunder_a", 0, W(d=1.4, r=.55, low=1700)))); air(24, 2, 1300, 250, 14, .2, "gale", .4, 1.9)
    [(pane(25.5 + 2 * i, 0 - .7 * i, .46 + .04 * i, 2800), m.strike(c("thump_a", r=.5, low=900), 25.5 + 2 * i, -3 - i, .4)) for i in range(5)]; m.strike(c("thump_b", r=.6, low=1200), 38, -1, .4); steel(38.4, -7, .6, 1); court(20, 52, -6, peak=.3); grains("shatter glass_b", 34, 46, 9, -10, (.6, .9), .7, .5, 3000, .3)      # he lands kneeling
@move("vault", 1.3, (22,), "Armoury tips out of the sky")
def sovereign_throne_rift():
    [(m.put(c("rope_slide", 0, .2, .9 + .05 * i, low=2600), .3 + 1.7 * i, -4, .4), m.strike(c("cloth", r=.9 - .05 * i, low=2400), .6 + 1.7 * i, -5 + .4 * i, .4)) for i in range(7)]; velvet(12.5, -1, .3); court(0, 22, -7, peak=.9); bed("torch", 8, 22, -9, .7, .7, low=1600); m.put(c("creak_a", .2, 1.2, .4, low=1500), 13, -3, .5); links(15, 21, 5, -5, .6, 0, 2600)      # stitch by stitch; the racks tip
    boom(22, 6, (74, 27), 1.2, (("gate", 3, W(d=1.4, r=.48, low=2500)), ("iron_bar", 2, W(r=.5, low=2800)), ("tree_hit", 2, W(r=.5, low=2000)), ("sword_clash", 1, W(r=.5, low=3000))), .1)
    [(steel(25 + 2.4 * i, -1 - .8 * i, (.42, .7, .55, .8)[i], (1, 0, 3, 2)[i], 3000), m.strike(c(("iron_bar", "gate", "chain_c", "metal_b")[i], 0, .8, (.7, .8, .6, .5)[i], low=2600), 25.2 + 2.4 * i, -1 - .8 * i, .4), m.strike(c("brick", r=.6, low=2000), 25 + 2.4 * i, -2 - i, .3)) for i in range(4)]; court(22, 58, -7, peak=.3); m.put(c("sword_ring", .1, 1.2, .5, low=2200), 36, -8, .6); [m.put(c("rope_slide", 0, .25, .8, low=2300), 45 + 1.8 * i, -6 - i, .4) for i in range(4)]; velvet(53, -5, .35)      # mace, scythe, morning star; the seam is drawn shut
@move("vault", 1.4, (22,), "Black headsman strikes once")
def sovereign_execution_verdict():
    tomtom(.5, 0, 58); tomtom(8, 1, 55); m.strike(c("barn_door", 0, .9, .5, low=1700), 4, -4, .4); m.put(c("creak_a", .2, 1., .38, low=1300), 9, -3, .5); court(0, 22, -8, (1, 1.0667, 1.5), .85); m.put(c("sword_slide", 0, 1., .42, low=2400), 12, -4, .5); links(11, 14, 2, -8, .6); m.duck(19, .5, 1); air(20.8, -1, 160, 700, 6, .85, "gale")      # a dull drum, twice; the axe goes up; one breath
    boom(22, 7, (68, 24), 1.4, (("tree_hit", 3, W(r=.45, low=2100)), ("door", 1, W(d=1., r=.5, low=1700)), ("sword_ring", 2, W(r=.42, low=2800)), ("arrow_wood", 1, W(r=.45, low=2200))), .05, wet=.5); ring("temple", G2, 22, 0, 3.6, .9, True, 1300); air(25, 1, 1100, 170, 16, .2, "gale", .45)
    court(23, 56, -4, (1, 1.2, 1.5, 1.8), .25); m.put(c("creak_a", 1., 1., .35, low=1100), 31, -7, .5); tomtom(35, -5, 52); velvet(42, -3, .28, 1200); velvet(45, -5, .34, 1400)      # he folds into his hood
@move("vault", 1.4, (18,), "Masked dancers turn in red mist")
def sovereign_veil_of_crimson_mist():
    ring("silver", G2 * 16, .4, -5, .8, .6, False, 4500); m.put(c("glass_a", .1, .5, .9, low=3400), 1, -7, .5); m.put(c("steam", 0, .6, 1.1, low=3400), 4, -3, .4); bed("steam", 6, 58, -3, .35, .42, low=1500); breath(6, 17.4, -4, 130, 600, "steam")      # one spray from a golden flask
    boom(18, 2, (74, 33), 1.1, (("wing_a", 4, W(r=.27, low=1300)), ("cloth", 3, W(r=.26, low=1400))), .15, thud=-6, wet=.6); court(14, 62, -1, (1, 1.2, 1.5, 2), .3); beat("satin", 18, 58, -5, 1.1, .5, 1700, .3)
    for i in range(6): t = 21 + 5.4 * i; pluck(G2 * (2, 1.8, 1.6, 1.5, 2, 1)[i], t, -4, 1.4, 1.01, 1.1, .7); [pluck(G2 * 4 * q, t + 1.8 * (k + 1), -8, 1., 1., 1.3, .8) for k, q in enumerate(((1.2, 1.5), (1.125, 1.5), (1.2, 1.6), (1.125, 1.8), (1.2, 1.5), (1, 1.2))[i])]; m.strike(c("satin", .3 * i, .3, .8, low=2000), t, -9, .5)      # a slow turning dance
    royal((2, 1.8, 1.5), 48, 3, -11, 2.)
@move("vault", 1.3, (18,), "Tithe chest opens, goblet fills")
def sovereign_blood_tithe():
    m.strike(c("switch", 0, .4, .6, low=2600), .5, -2, .4); m.put(c("hinge", .1, .8, .6, low=2000), 2, -3, .4); m.strike(c("barn_door", 0, .9, .6, low=2000), 5.5, 0, .4); links(6, 9, 3, -5, .6, 0, 2600); [m.strike(c("metal_a", 0, .3, .8 + .06 * i, low=3000), 9 + 1.4 * i, -8, .5) for i in range(5)]; court(0, 18, -8, peak=.9); ruby(4, 20, -4, .8); breath(8, 17.4, -3, 140, 650, "stream")      # the chest jumps open
    boom(18, 4, (76, 29), 1.1, (("splash_big", 4, W(r=.42, d=1.4, low=1800)), ("gate", 0, W(d=.9, r=.5, low=1900)), ("blop", 2, W(r=.3, low=1100))), .12, wet=.45); ruby(18, 46, 1, .3); [ring("bronze", G2 * 4 * 1.06 ** (2 * i), 20 + 2.4 * i, -5, 1.4, .6, False, 2600) for i in range(6)]      # the goblet fills: its note climbs
    court(18, 56, -3, COURT + (2.4,), .35); bed("stream", 34, 56, -4, .4, .8, low=2600); [m.put(tone("glass_b", G2 * 8 * q, d=1.2, low=3400), 36 + 3 * i, -9, .8) for i, q in enumerate((1, 1.2, 1.5, 1.8, 2))]
@move("hall", 1.2, over(12, 22, 12), "Twelve facets cut into a ruby")
def sovereign_thousand_cut():
    m.put(c("sword_slide", 0, .55, .7, low=3200), 0, -3, .4); click(6.6, 2, .8); hum(G2 * 2, 5, 13, -13, "bowl_low", .6, (1, 1.2), .7, 900); breath(8, 11.4, -9, 200, 900, "satin")      # back into the sheath; click; nothing
    for i, t in enumerate(over(12, 22, 12)): e = i in (0, 11); m.duck(t, .5 if not e else .15, 1); boom(t, 4 if i == 11 else -1 + .15 * i, (112 - 4 * i, 44), .3 if not e else .6, (("sword_draw", 2, W(s=.15, d=.3, r=.95 - .025 * i, low=4300)), ("ice_rock", 1, W(d=.25, r=.8 - .02 * i, low=3400))), 1, thud=-3); m.put(tone("glass_a", G2 * 8 * (1, 1.2, 1.5, 1.8)[i % 4], d=.3, low=3800), t, -9, .7)
    chime(G2 * 8, 26, -4, d=1.6); hum(G2 * 4, 23, 33, -10, "glass_rub", .8, (1, 1.5), .7, 2600); pane(32, 2, .55, 3400); m.strike(c("shatter", r=.75, low=3600), 32.2, 0, .5); grains("shatter glass_b", 33, 45, 14, -8, (.6, 1.), .6, .5, 3600, .3); court(22, 46, -9)      # the perfect stone stands, and bursts
@move("open", 1.4, (18,), "Crimson banner falls, war drums beat")
def sovereign_blood_banner():
    m.strike(c("gate", 0, .4, .8, low=2000), .5, -2, .4); m.strike(c("thump_b", r=.7, low=1200), .5, -1, .4); [horn(G2 * q, 3 + 3.4 * i, 11 + 3.4 * i, -7 + i, .3, 1.1, 1500) for i, q in enumerate((1, 1.2, 1.5))]; m.put(c("creak_a", .1, 1., .5, low=1600), 8, -6, .4); m.put(c("rope_slide", 0, .6, .8, low=2200), 14, -5, .3)      # three far horns
    boom(18, 5, (84, 31), 1., (("cloth", 5, W(r=.28, low=1900)), ("wing_a", 4, W(r=.32, low=1700)), ("satin", 1, W(d=.7, r=.45, low=1800))), .1); court(18, 66, -5, COURT + (2.4,), .25); beat("satin", 20, 62, -5, 1.2, .5, 1700, .3)
    for i in range(6): t = 25 + 6.2 * i; tomtom(t, -2 - .4 * i, 84); tomtom(t + 1.7, -4 - .4 * i, 98); m.strike(c("arrow_wood", 0, .2, .7, low=2600), t, -6 - .4 * i, .5)      # the double beat
    [horn(G2 * q, a, b, -6, .25, .8, 2000) for q, a, b in ((1.5, 32, 39), (1.8, 38, 45), (2, 44, 58))]
@move("open", 1.3, (20,), "Red moon is halved and ploughs on")
def sovereign_red_moon_slash():
    steel(.4, -4, .6, 0, 3200); m.put(c("sword_slide", 0, .7, .5, low=2600), .3, -6, .5); rise_("bowl_sing", G2, G2 * 1.5, 1, 19, -4, (1, 1.2, 2), 1600, .7); m.strike(c("gong", 0, 2., .6, low=1500), 7, -6, .7); m.put(c("grind", .3, 1.4, .4, low=900), 7, -4, .5); court(2, 20, -6, peak=.9); breath(12, 19.3, -3, 160, 800, "gale")      # the moon slides out of the steel, grows
    slash(20, 6, .52, .07, (70, 25), (("tree_hit", 2, W(r=.42, low=1900)), ("ice_break", 2, W(r=.4, low=2400)), ("thunder_a", 0, W(d=1.4, r=.5, low=1500)))); air(27, 4, 950, 130, 26, .2, "gale", .4, 1.9); bed("grind", 20, 42, 0, .3, .55, low=1500); bed("stones", 21, 42, -3, .35, .6, low=2000); wire(G2, 21, 48, -6, 1.04, .05, .7, 1500)
    m.strike(c("gong", 0, 2.4, .5, low=1200), 34, -5, .8); court(20, 58, -6, peak=.3); rise_("bowl_sing", G2 * 1.2, G2 * .8, 36, 56, -10, (1, 1.5), 1100, .8)      # the rear half sinks
@move("vault", 1.4, (18,), "Black gauntlet presses the air down")
def sovereign_subjugation_order():
    ring("silver", G2 * 8, .4, -6, .8, .9, False, 3400); hum(G2, 0, 18, -9, "bowl_low", .5, (1, 1.0667), .8, 900); links(4, 9, 4, -7, .5, 0, 2200); [m.strike(c("metal_a", 0, .3, .5 + .04 * i, low=2200), 6 + 1.6 * i, -6, .5) for i in range(5)]; m.put(c("grind", .4, .9, .35, low=700), 8, -4, .5); breath(8, 17.4, -2, 500, 80, "gale", 1.8)      # silence; steel fingers turn
    boom(18, 5, (62, 25), 1.6, (("thump_a", 3, W(r=.34, low=800)), ("gate", 2, W(d=1.4, r=.38, low=1500)), ("wing_a", 3, W(r=.22, low=900))), .08, wet=.6); say(18, 2, G2 * .75, 1.7, OHM, ((0, 1.05), (.2, 1), (1, .85)), .8, 3, 1300, .06, hit=True)      # a single word
    rumble(18, 50, -1, .25, .5); rise_("bowl_sing", G2 * 1.5, G2 * .75, 18, 44, -5, (1, 1.5), 1100, .7); bed("grass", 19, 38, -5, .2, .6, low=1800); court(18, 58, -5, (.75, 1, 1.0667, 1.5), .3); m.put(c("creak_a", .4, 1.2, .3, low=800), 26, -5, .5); m.strike(c("gate", 0, .8, .4, low=1300), 46, -3, .5); ring("bronze", G2 * 2, 46, -6, 2., .8, False, 1600)      # the signet leaves its mark
@move("open", 1.7, (32,), "Crown of blades spins and mows")
def sovereign_crown_storm():
    ring("bronze", G2 * 4, .4, 0, 2.6, .8, False, 2600); [(m.put(c("sword_slide", 0, .4, .6 + .04 * i, low=3200), 4 + 1.7 * i, -4, .4), ring("bronze", G2 * 4 * (1, 1.2, 1.5)[i % 3], 4.3 + 1.7 * i, -9, 1., .6, False, 2800)) for i in range(9)]; court(0, 32, -6, peak=.9); m.put(c("creak_a", 0, 1.6, .4, low=1300), 12, -5, .4); swirl(14, 30, 9, -1, 170, 700, "gale", 7, .7); bed("grind", 14, 32, -4, .9, .8, low=1400); breath(20, 31.3, -1, 130, 800, "gale")      # three rows of blades unfold; a heavy carousel
    boom(32, 6, (70, 25), 1.6, (("sword_clash", 3, W(r=.45, low=2700)), ("swing_slow", 3, W(d=1., r=.5, low=2000)), ("gate", 1, W(d=1.4, r=.45, low=2100)), ("thunder_a", 0, W(d=1.4, r=.55, low=1700))), .06)
    [(air(34 + 3 * i, 2 - .5 * i, 200, 1000 - 40 * i, 6, .5, "gale", .35, 1.8), m.put(c("sword_draw", .15, .4, .8 - .02 * i, low=3600), 33.4 + 3 * i, -4 - .4 * i, .5), i % 2 == 0 and steel(34 + 3 * i, -5 - .4 * i, .6 + .04 * i, i // 2, 3000)) for i in range(9)]; court(32, 90, -5, peak=.2); beat("wind_howl", 32, 62, -3, 3, .7, 1400, .2, .4, 1.6)      # it mows
    [m.strike(c("sword_slide", 0, .3, .9 - .04 * i, low=3200), 64 + 1.6 * i, -7 - .3 * i, .5) for i in range(6)]; ring("bronze", G2 * 4, 78, -3, 2.2, .8, False, 2600); m.strike(c("metal_a", 0, .4, .7, low=2600), 80.5, -7, .5)      # sits down on his head, a little crooked
@move("vault", 1.8, (30,), "Throne of swords rises, he sits")
def sovereign_blade_throne():
    m.put(c("mud", 0, .9, .5, low=1300), 0, -3, .5); m.strike(c("thump_a", r=.4, low=700), .5, -2, .6); [m.put(c("sword_slide", 0, .7, .45 + .03 * i, low=2600), 2 + 3 * i, -6, .6) for i in range(4)]; court(0, 30, -5, (1, 1.2, 1.5, 1.8), .9); ruby(0, 28, -5, .5); bed("grind", 10, 30, 0, .7, .45, low=1200); rumble(8, 30, -3, .85, .5); [steel(13 + 2 * i, -7 + .6 * i, .5 + .03 * (i % 3), i, 2800) for i in range(8)]; m.duck(28.4, .6, 1)      # ruby ink; dozens of swords climb
    boom(30, 7, (64, 24), 1.7, (("gate", 3, W(d=1.8, r=.4, low=1800)), ("thump_a", 3, W(r=.36, low=900)), ("door", 1, W(d=1.4, r=.45, low=1600)), ("sword_ring", 1, W(r=.38, low=2400))), .06, wet=.55); ring("temple", G2, 30, 1, 4., .9, True, 1300); warm(G2, 29, 94, -5, (1, 1.2, 1.5, 2, 2.4), .05, AAH, 1., 1500)
    velvet(38, -2, .3, 1300); steel(43, -4, .5, 0, 2800); royal((1, 1.2, 1.5, 1.8, 1.5), 48, 4.5, -7, 2.4); ruby(34, 78, -2, .4); [(m.put(c("ice_crack", r=.45, low=1900), 50 + 4 * i, -5 - .4 * i, .5), m.strike(c("sword_slide", 0, .25, .7 + .05 * i, low=3000), 51 + 4 * i, -8 - .4 * i, .5)) for i in range(6)]      # he sits, lays the sword down; veins and thorns run out
    heart(56, -4, .9); heart(68, -5, .9); heart(80, -7, .9)
@move("cave", 1.8, (34,), "Stone king falls from the clouds")
def sovereign_throne_impact():
    m.put(c("thunder_far", .4, 1.8, .7, low=900), 0, -1, .7); m.strike(c("thump_a", r=.35, low=600), .5, -2, .7); court(0, 33, -7, (1, 1.0667, 1.5), .9); rise_("bowl_sing", G2 * 2, G2 * .7, 4, 33, -4, (1, 1.2), 1300, .8); breath(8, 33.3, 3, 900, 90, "gale", 2.3, 1.8); rumble(14, 34, -1, .95, .5); m.put(c("grind", 1, 1.4, .35, low=700), 16, -4, .6)      # a shadow with a crown grows
    boom(34, 8, (52, 18), 2.1, (("collapse", 3, W(d=2.4, r=.42, low=1800)), ("tree_hit", 2, W(r=.33, low=1500)), ("door", 1, W(d=1.6, r=.4, low=1400)), ("thunder_a", 2, W(d=2.4, r=.45, low=1500))), .04, wet=.45); air(41, 4, 130, 700, 30, .2, "gale", .4, 2.); [boom(39 + 2.6 * i, 1 - .9 * i, (74, 30), .6, (("brick", 2, W(r=.4 + .03 * i, low=1700)), ("stones", 1, W(s=.4 * i, d=.8, r=.5, low=1900))), .8) for i in range(4)]
    court(36, 88, -5, (1, 1.2, 1.5, 2), .3); say(56, -1, G2 * .5, 1., OHM, ((0, .95), (.3, 1.05), (1, .9)), .9, 3, 900); steel(56, -8, .4, 0, 2000)      # he opens his eyes for one moment
    m.strike(c("ice_crack", r=.4, low=2200), 69, 0, .6); m.put(c("creak_a", .4, 1., .28, low=800), 70, -4, .5); m.strike(c("collapse", 0, 2.2, .55, low=1900), 75, 1, .4); sand(74, 112, -5, .2)      # cracks from the crown down
@move("vault", 1.7, (30,), "Royal guard stamps and shouts")
def sovereign_last_command():
    m.strike(c("tree_hit", 0, .5, 1., low=2600), 1, 1, .5); m.strike(c("splinter", 0, .4, .8, low=2600), 1, -1, .5); court(0, 30, -7, peak=.8); [(velvet(6 + 1.5 * i, -5 + .3 * i, .36, 1500), m.strike(c("chain_a", 0, .3, .55, low=2400), 6.5 + 1.5 * i, -8, .5)) for i in range(5)]; [m.put(c("sword_draw", .1, .5, .7 + .03 * i, low=3200), 15 + 1.1 * i, -8, .6) for i in range(5)]; [m.strike(c("gate", 0, .3, .8, low=1800), 21.5 + .5 * i, -8 + i, .5) for i in range(3)]; breath(22, 29.3, -4, 130, 700, "gale")      # the staff breaks; ten guards stand up and draw
    boom(30, 6, (66, 25), 1.5, (("thump_a", 4, W(r=.42, low=1000)), ("gate", 2, W(d=1.2, r=.5, low=2000)), ("tiger", 2, W(r=.38, low=1500)), ("sword_clash", 0, W(r=.5, low=2600))), .06, wet=.55); [say(30.2, 3 - k, G2 * q, 1.1, ((0, 560, 950, 1), (.4, 620, 1050, 1), (1, 420, 800, .4)), ((0, .95), (.1, 1.03), (1, .9)), .9, 6, 2200, .05, hit=True, spread=.02) for k, q in enumerate((1, 1.5))]; air(36, 3, 150, 850, 26, .25, "gale", .45, 2.)      # one stamp, one shout
    rumble(30, 60, -3, .2, .5); court(32, 90, -4, COURT + (2.4,), .25); m.strike(c("thump_b", r=.6, low=1100), 56, -3, .6); links(56, 60, 4, -7, .55, 0, 2300); [velvet(68 + 2.4 * i, -2 - i, .3, 1300) for i in range(5)]      # they kneel, and only cloaks fall

# ---- Veil-Dancer Empress: silk, pearls, still water, lacquer, plucked strings, a paper-thin choir; notes on B minor
B2, B3, B4 = 123.5, 246.9, 493.9
def silk(t, db, r=.7, s=.3, d=.8, low=2600, wet=.45): m.put(c("satin", s, d, r, low=low), t, db, wet)
def pearl(q, t, db, d=1.2, wet=.8): m.put(tone("glass_b", B4 * 2 * q, d=d, low=4200), t, db, wet); ring("marble", 700 * q ** .4, t, db - 4, None, .5, False, 3600)
def lake(q, t, db, d=2.8, wet=.9): bowl(B4 * q, t, db, d, wet, "bowl_high", 3600)
def zither(qs, t, dt, db, d=1.5, fall=.3, hz=B3, wet=.7): [pluck(hz * q, t + dt * i, db - fall * i, d, 1.015, 1.1, wet) for i, q in enumerate(qs)]
def palace(t0, t1, db, notes=(1, 1.2, 1.5, 2), peak=.4): warm(B2, t0, t1, db, notes, peak, OOH, .9, 1500); hum(B3, t0, t1, db - 5, "glass_rub", peak, (1, 1.5), .7, 2200)
def strung(t0, t1, db): m.put(c("creak_b", 0, .7, .9, low=2400), t0, db - 2, .25); silk(t0, db - 3, .8, .2, .6); breath(t0, t1, db - 5, 220, 1200, "satin"); hum(B3, t0, t1, db - 6, "bowl_sing", .95, (1, 1.2), .5, 2200)
def twang(t, db, r=.8, duck=.15, extra=()): boom(t, db, (112, 46), .5, (("bow_b", 3, W(r=r, low=3400)), ("bow_a", 1, W(r=r, low=3800)), ("cloth", 1, W(r=.7, low=2600))) + tuple(extra), duck, thud=-6); pluck(B3, t, db - 4, 1., 1.25, 1.2, .5, True)
def fold(t, db, r=.4, low=2000): m.strike(c("cloth", r=r, low=low), t, db, .4); silk(t + .3, db - 5, r + .3, .4, .5, low)
@move("hall", 1.2, over(14, 20, 5), "Peony bud opens into five arrows")
def veil_petal_shot():
    strung(0, 9.4, 0); m.put(c("foliage", .3, .4, 1., low=3000), .3, -6, .4); m.strike(c("bow_b", r=.85, low=3300), 9.6, 0, .3); pluck(B3, 9.6, -3, 1., 1.25, 1.2, .5); fold(10.4, -1, .55, 2600); zither((1, 1.2, 1.5, 1.8, 2), 10.5, .4, -8, 1., .2, B4)      # it opens like the ribs of an umbrella
    for i, t in enumerate(over(14, 20, 5)): boom(t, 1 + .8 * i, (112 - 6 * i, 46), .4, (("arrow_wood", 2, W(r=.75 - .04 * i, low=3200)), ("cloth", 3, W(r=.6 - .04 * i, low=2600)), ("swing_b", 0, W(d=.3, r=.8, low=2800))), .5); pearl((1, 1.2, 1.5, 1.2, 1.8)[i], t, -9, .8)
    [fold(23 + 1.6 * i, -4 - .6 * i, .5 + .04 * i, 2200) for i in range(5)]; palace(14, 42, -7, peak=.3); zither((1.5, 1.2, 1), 31, 2.4, -9)
@move("hall", 1.3, (14,), "Pearl mirror swings up")
def veil_pearl_mirror():
    air(1.6, -4, 500, 1500, 5, .4, "wind", .4); silk(2.4, -4, 1., .3, .4); m.strike(c("cloth", r=.9, low=2600), .4, -5, .4); hum(B4, 2, 14, -8, "glass_rub", .9, (1, 1.5), .7, 2800); [pearl((1, 1.2, 1.5, 1.8, 2, 2.4)[i], 5 + 1.3 * i, -8) for i in range(6)]; m.put(c("hinge", .1, .5, .9, low=2200), 9, -8, .4); breath(6, 13.4, -4, 200, 900, "satin")      # she breathes on the air and wipes it
    boom(14, 3, (90, 40), .9, (("gate", -1, W(d=.7, r=.8, low=2200)), ("glass_a", 3, W(r=.5, low=3000)), ("wing_a", 3, W(r=.4, low=1900))), .15, thud=-3, wet=.5); lake(1, 14, 0, 3.4); lake(1.5, 14.2, -4)
    [(air(19 + 5 * i, -2 - i, 900, 300, 7, .3, "satin"), m.strike(c("thump_b", r=.75, low=1200), 19 + 5 * i, -4 - i, .5), m.put(tone("glass_a", B4 * (1.2, .9)[i], d=.8, low=2800)[::-1], 15.5 + 5 * i, -8, .9)) for i in range(2)]; palace(14, 52, -6, peak=.3); m.put(c("hinge", .1, .7, .7, low=2000), 40, -6, .5); ring("clapper", 520, 46, -3, None, .8, False, 2400); zither((1, 1.5, 1.2, .9), 46, 1.9, -8)      # black lacquer on its back
@move("hall", 1.4, (18,), "Five palace roses open")
def veil_rosebloom_heal():
    ring("silver", B4 * 4, .4, -7, None, .6, False, 4500); bed("stream", 0, 9, -5, .4, 1.1, low=3400); [m.put(c("drop", r=.8 + .07 * i, low=3600), 1 + 1.1 * i, -7, .6) for i in range(5)]; [m.put(c(("creak_c", "creak_b")[i % 2], .2 * i, .4, 1.1 + .05 * i, low=2600), 6 + 2 * i, -7, .4) for i in range(5)]; bed("foliage", 5, 18, -5, .7, .9, low=3200); palace(4, 18, -8, (1, 1.25, 1.5), .95)      # the can tips, the bush grows
    boom(18, 1, (92, 44), .8, (("cloth", 4, W(r=.42, low=2200)), ("wing_a", 2, W(r=.45, low=1800))), .2, thud=-7, wet=.6); lake(1.25, 18, -2, 3.); [(fold(18 + 3.2 * i, -3 - .4 * i, .55 + .03 * i, 2400), lake((1.25, 1.5, 1.875, 1.6667, 2.5)[i], 18.5 + 3.2 * i, -6, 2.2)) for i in range(1, 5)]
    warm(B2, 18, 58, -2, (1, 1.25, 1.5, 2, 2.5), .3, AAH, .9, 1700); zither((1, 1.25, 1.5, 1.6667, 2, 1.875, 1.5, 1.25), 24, 3.2, -6); [fold(50 + 1.2 * i, -9, .6, 1800) for i in range(3)]
@move("vault", 1.3, over(22, 34, 4), "Woven arrows fall from the loom")
def veil_light_woven_volley():
    strung(0, 4, -1); m.strike(c("bow_b", r=.85, low=3300), 4.4, 1, .4); air(7, -2, 500, 1700, 8, .4); wire(B3, 5, 21, -11, .98, .5, .7, 2400)
    [(m.strike(c("tree_hit", 0, .3, 1., low=2200), 10 + 3.4 * i, -3 + i, .5), m.put(c("rope_slide", 0, .35, 1.1, low=2800), 11 + 3.4 * i, -5, .4), m.strike(c("arrow_wood", 0, .2, .9, low=2600), 12.4 + 3.4 * i, -6, .5), pluck(B3 * (1, 1.2, 1.5)[i], 10 + 3.4 * i, -6, 1.2, 1., 1.2, .7)) for i in range(3)]; palace(4, 24, -8, peak=.9)      # the loom beats three times, the shuttle runs
    for i, t in enumerate(over(22, 34, 4)): [m.put(c(("arrow_b", "arrow_c")[k % 2], r=.8 + .06 * k, low=3400), t - 2.4 + .6 * k, -9, .5) for k in range(3)]; boom(t, 1.5 + 1. * i, (108 - 7 * i, 42), .5, (("arrow_wood", 3, W(r=.7 - .04 * i, low=3000)), ("cloth", 2, W(r=.5, low=2400)), ("tree_hit", 0, W(d=.4, r=.75, low=2200))), .4); [m.strike(c("arrow_wood", 0, .25, .85 + .06 * k, low=3000), t + .7 + .5 * k, -7, .5) for k in range(3)]; lake((1, 1.2, 1.5, 1.8)[i], t, -5, 2.)
    palace(30, 58, -7, peak=.3); [fold(42 + 3 * i, -7 - i, .5, 2000) for i in range(3)]; zither((2, 1.8, 1.5, 1.2, 1), 40, 2.6, -9)
@move("open", 1.2, (15,), "Thorned rose canes lace shut")
def veil_rose_thorn_snare():
    strung(0, 6.4, 0); m.put(c("drop", r=1., low=3600), 1.5, -8, .7); twang(7, -4, .85, .5); air(10, -3, 1500, 500, 8, .3); [m.put(c("creak_c", .25 * i, .4, .8 + .05 * i, low=2400), 10 + 1.6 * i, -6, .4) for i in range(3)]
    boom(15, 4, (94, 36), .8, (("coal", 2, W(s=.2, d=.7, r=.7, low=2300)), ("tree_hit", 2, W(d=.6, r=.65, low=2200)), ("arrow_wood", 2, W(r=.6, low=2600)), ("wicker", 0, W(d=.7, r=.7, low=2400))), .12); [(m.put(c(("creak_b", "wicker", "creak_a")[i % 3], .2 * i, .6, .75 - .04 * i, low=2100), 17 + 2.3 * i, -1 - .4 * i, .4), m.strike(c("rope_slide", 0, .3, .7, low=2200), 17.6 + 2.3 * i, -5, .3), m.strike(c("scissors", 0, .2, .8, low=3000), 18.4 + 2.3 * i, -9, .4)) for i in range(5)]      # laced up like a corset
    fold(31, 0, .38, 1900); fold(32.4, -3, .45, 1900); lake(1, 31, -3, 3.); lake(1.2, 31.3, -6); palace(16, 50, -7, (1, 1.2, 1.5), .5); [m.strike(c("splinter", .3 * i, .25, .9 + .06 * i, low=2600), 42 + 1.8 * i, -4 - i, .4) for i in range(5)]      # one dark rose; the canes fall to pieces
@move("hall", 1.2, (8, 13, 18), "Belled silver sleeves whirl")
def veil_silver_veil_dance():
    fold(.5, -2, .5, 2400); silk(1, -3, .7, .3, .6); [ring("silver", B4 * 4 * (1, 1.2)[i % 2], 1.6 + 1.1 * i, -10, None, .7, False, 5000) for i in range(4)]; breath(2, 7.4, -4, 260, 1200, "satin")      # a deep bow
    for i, t in enumerate((8, 13, 18)): boom(t, 2 + 1.1 * i, (104 - 7 * i, 42), .6, (("cloth", 3, W(r=.5 - .05 * i, low=2600)), ("swing_a", 3, W(r=.7 - .05 * i, low=3000)), ("sword_draw", -1, W(s=.15, d=.5, r=.9, low=4200)), ("wing_a", 1, W(r=.5, low=2000))), .35); air(t + 2, 0, 400, 1600, 7, .4, "satin", .4, 1.6, .8); [ring("silver", B4 * 4 * q, t + .3 + .45 * k, -8 - .5 * k, None, .7, False, 5000) for k, q in enumerate((1, 1.2, 1.5, 1.2))]; zither((1, 1.2, 1.5), t + (0, .2, .4)[i], 1.1, -5, 1.2, .5, B3 * (1, 1.2, 1.5)[i])
    [fold(24 + 3 * i, -3 - i, .4 - .02 * i, 1800) for i in range(4)]; palace(8, 42, -7, peak=.35); lake(1, 30, -8, 2.4)
@move("vault", 1.2, (12,), "Moonlight needle goes clean through")
def veil_moonbeam_arrow():
    ring("marble", 620, .4, -2, None, .6, False, 3000); m.put(c("drop", r=.8, low=3400), .4, -5, .8); lake(1, 1, -5, 3.); rise_("glass_rub", B3, B4, 1, 11.6, -6, (1, 1.5), 3000); bed("stream", 1, 9, -9, .5, .7, low=1800); strung(3, 11.4, -3)      # drawn out of the cup like honey
    twang(12, 4, .75, .1, (("sword_ring", 1, W(r=.8, low=3800)), ("arrow_c", 2, W(r=.7, low=3600)))); air(15, 2, 2000, 380, 17, .18, "gale", .5, 1.5); lake(2, 12.2, -2, 3.); lake(3, 12.4, -7, 2.4); [m.strike(c("arrow_wood", 0, .3, 1. - .08 * i, low=2800), 14.5 + 1.8 * i, -5 - i, .6) for i in range(3)]
    hum(B4, 12, 40, -9, "glass_rub", .15, (1, 1.2, 1.5), .9, 2600); palace(13, 40, -9, peak=.3); beat("satin", 20, 36, -10, 15, 1.2, 3400, .4, .6, 10); zither((3, 2.4, 2, 1.8, 1.5), 20, 2.4, -9, 1.3)      # small moths flutter up
@move("vault", 1.3, over(18, 32, 6), "Oyster in the sky drops pearls")
def veil_pearl_rain():
    grains("nuts", 0, 4, 6, -6, (1., 1.3), 1., .5, 4000, .12); [pearl((1, 1.2, 1.5, 1.8, 2)[i], .4 + 1. * i, -7, .7) for i in range(5)]; air(5, -4, 350, 1300, 8, .5, "satin"); m.put(c("hinge", .1, .8, .45, low=1500), 8, -3, .6); m.strike(c("splash_s", 0, .8, .7, low=2400), 9, -5, .7); bed("deep", 6, 34, -7, .5, .8, low=900); palace(4, 34, -8, peak=.6)      # the string flies up, a shell opens
    for i, t in enumerate(over(18, 32, 6)): q = (1, 1.2, 1.5, 1.35, 1.8, 2)[i]; ring("marble", 480, t - 2.2, -7, None, .7, False, 2400); boom(t, .8 + .8 * i, (112 - 6 * i, 46), .45, (("brick", 1, W(d=.4, r=.9 - .04 * i, low=2600)), ("glass_a", 3, W(r=.62 - .02 * i, low=3400)), ("arrow_wood", 1, W(r=.8, low=2800))), .5); pearl(q, t, -2); pearl(q * 1.5, t + 1., -8, .8)      # each bounces once
    ring("clapper", 300, 41, 2, None, .8, True, 2000); m.strike(c("barn_door", 0, .5, .8, low=1800), 41, -2, .6); m.put(c("blop", r=.5, low=1700), 42, -6, .8); zither((2, 1.5, 1.2), 43, 2, -9)      # clack
@move("vault", 1.6, (20,), "Palace turns up out of a still lake")
def veil_mirror_lake():
    m.put(c("cave_drop", 0, 1.8, .7, low=3000), 0, 0, 1.); lake(1, .4, -3, 4., 1.); [lake((1.2, 1.5)[i], 6 + 5 * i, -8, 3., 1.) for i in range(2)]; bed("stream", 2, 74, -7, .4, .45, low=1100); palace(2, 20, -7, (1, 1.5), .95); breath(9, 19.4, -5, 160, 700, "stream")      # one toe, one slow ring
    boom(20, 2, (72, 34), 1.3, (("splash_big", 3, W(d=1.6, r=.5, low=2200)), ("wing_a", 2, W(r=.32, low=1400)), ("blop", 1, W(r=.32, low=1300))), .15, thud=-4, wet=.6); lake(1, 20, 0, 4.4, 1.); lake(1.5, 20.4, -4, 4., 1.); [m.put(c("drop", r=.7 + .06 * (i * 3 % 5), low=3200), 24 + 1.5 * i, -7 - .3 * i, 1.) for i in range(10)]      # the pavilion turns up, dripping
    palace(20, 74, -3, (1, 1.2, 1.5, 2, 2.4), .35); zither((1, 1.5, 1.8, 2, 1.8, 1.5, 1.2, 1.35, 1), 28, 4.2, -5, 2., .1); [m.put(c("splash_s", .02, .7, .6 + .05 * i, low=1900), 40 + 9 * i, -8, .7) for i in range(3)]; m.strike(c("wing_a", r=.4, low=1500), 54, -6, .7)      # a black swan boat glides past
@move("hall", 1.3, (16,), "Silk lampion ties its bow")
def veil_veil_cage():
    beat("ratchet", 0, 5, -6, 8, 1.1, 3400, .4); m.put(c("rope_slide", 0, .8, 1., low=2800), 0, -4, .4); m.strike(c("chain_a", 0, .4, .9, low=3000), 6, -5, .5); ring("silver", B4 * 3, 6, -5, None, .8, False, 4600); [silk(7 + 2 * i, -3 + .5 * i, .8 - .06 * i, .3 * i, .7) for i in range(4)]; palace(2, 16, -9, peak=.95); breath(8, 15.4, -4, 900, 220, "satin")      # a tailor's measure; four ribbons drop
    boom(16, 4, (96, 38), .8, (("cloth", 4, W(r=.4, low=2300)), ("rope_slide", 2, W(d=.4, r=.7, low=2400)), ("wing_a", 3, W(r=.42, low=2000)), ("bow_b", 0, W(r=.6, low=2400))), .12); fold(18.4, 0, .5); m.put(c("rope_slide", 0, .4, .9, low=2600), 20, -3, .4); lake(1, 16, -4)      # tied to a bow
    [m.put(c("creak_b", .1 * i, .7, .8 - .05 * i, low=1900), 25 + 7 * i, -5, .5) for i in range(3)]; palace(16, 52, -6, (1, 1.2, 1.5), .4); beat("satin", 20, 46, -9, .9, .6, 1800, .4); zither((1, 1.2, 1.5, 1.8, 1.5), 24, 4, -8, 1.8); silk(47, -2, .9, .2, .8); fold(50, -3, .42, 1900)      # the bow is pulled
@move("vault", 1.4, (20, 32, 44), "Plum blossoms sail down in three waves")
def veil_rain_of_blossoms():
    m.strike(c("gong", 0, 3.2, .8, low=2400), .6, 0, .7); m.put(c("creak_a", .1, 1.4, .6, low=1800), 6, -4, .5); bed("foliage", 8, 20, -5, .7, .8, low=2800); m.put(c("creak_b", 0, .7, .7, low=2000), 14, -5, .4); palace(2, 30, -8, peak=.7); breath(12, 19.4, -5, 1000, 260, "satin")      # the gong; a crooked bough; it is shaken
    for i, t in enumerate((20, 32, 44)):
        beat("satin", t - 5, t + 6, -4, 10 - i, .8, 2600, .5, .4, 6); boom(t, 2 + 1.3 * i, (98 - 7 * i, 38), .7, (("cloth", 4, W(r=.42 - .04 * i, low=2300)), ("foliage", 1, W(s=.6 * i, d=.6, r=.8, low=3200)), ("wing_a", 3, W(r=.42 - .04 * i, low=1900)), ("sword_draw", -2, W(s=.15, d=.5, r=.8, low=3800))), .25)
        [m.strike(c("scissors", 0, .2, .7 + .04 * (k % 3), low=3000), t + 1 + .9 * k, -8 - .4 * k, .5) for k in range(5)]; lake((1, 1.2, 1.5)[i], t, -4, 2.6); zither(((1, 1.2, 1.5, 1.8), (1.2, 1.5, 1.8, 2), (2, 1.8, 1.5, 1.2))[i], t + 2, 1.9, -7, 1.4)
    palace(30, 62, -6, (1, 1.2, 1.5, 2), .5); air(56, -1, 350, 1200, 14, .4, "gale", .4)      # one gust blows the cover off
@move("hall", 1.3, over(14, 34, 5), "Wooden dancer pirouettes from foe to foe")
def veil_dancing_arrow():
    silk(.2, -3, 1., .3, .5); m.strike(c("cloth", r=.8, low=2600), 1.4, -4, .4); ring("silver", B4 * 4, 2, -6, None, .7, False, 5000); m.put(c("drop", 0, .2, 1.5, low=3400), 4, -9, .4); strung(4, 9.4, -4); m.strike(c("bow_b", r=.95, low=3400), 9.7, -1, .3); pluck(B3, 9.7, -4, .9, 1.25, 1.2, .5)
    for i, t in enumerate(over(14, 34, 5)):
        beat("satin", t - 4, t - .2, -5, 9, .9, 2800, .6, .4, 14); boom(t, 1.6 + .6 * i, (112 - 5 * i, 48), .4, (("arrow_wood", 3, W(r=.85 - .04 * i, low=3200)), ("cloth", 1, W(r=.7, low=2600))), .35, thud=-4); ring("bamboo", 380 - 20 * i, t, 1, None, .5, True, 3000); [ring("bamboo", 460 + 60 * k, t + 1. + .7 * k, -7, None, .5, False, 3000) for k in range(2)]      # sting, quick bow
        ring("silver", B4 * 4 * (1, 1.2, 1.5, 1.2, 1)[i], t + .3, -7, None, .7, False, 5000); [pluck(B3 * q, t + 1.6 * k, -5, 1.1, 1.01, 1.15, .6) for k, q in enumerate(((1, 1.5, 1.8), (1.2, 1.8, 2), (1.5, 2, 2.4), (1.2, 1.8, 1.5), (1, 1.5, 2))[i])]
    zither((1.8, 1.5, 1.2, 1), 40, 1.8, -7); [ring("bamboo", 300 - 20 * i, 50 + 1. * i, -5 - 2 * i, None, .5, False, 2400) for i in range(3)]; palace(12, 54, -11, peak=.5)      # a deep curtsy; it falls over
@move("open", 1.2, (15,), "Silver veils storm through the curtain")
def veil_silver_gale():
    beat("chain_b", .2, 6, -5, 10, 1.1, 3600, .4, .4, 15); silk(0, 0, .7, .1, 1.1); m.put(c("satin", .8, 1., .8, low=2800), 4, -3, .4); breath(5, 14.4, -1, 1100, 220, "gale", 1.7); palace(0, 15, -9, peak=.95)      # rings rush along the rail
    boom(15, 4, (86, 33), 1., (("wing_a", 4, W(r=.34, low=1900)), ("cloth", 4, W(r=.36, low=2200)), ("door", -2, W(d=.8, r=.7, low=1700))), .1); air(21, 4, 300, 1400, 24, .3, "gale", .35, 1.9, f3=420); beat("satin", 15, 38, 0, 5, .6, 2600, .3, .35, 3.4)
    [fold(18 + 2.6 * i, 0 - .5 * i, .5 + .05 * (i % 3), 2700) for i in range(6)]; bed("wind_howl", 15, 36, -7, .3, 1., low=2000); [lake((1.5, 1.2, 1)[i], 20 + 4 * i, -9, 2.) for i in range(3)]; beat("chain_b", 37, 43, -7, 13, 1., 3200, .5, .4, 8); silk(37, -3, .7, .1, .9); m.strike(c("cloth", r=.5, low=2000), 43, -4, .4)      # the curtain runs shut
@move("hall", 1.4, (18,), "Painted ladies step out and run")
def veil_crown_mirage():
    [ring("silver", B4 * (4, 4.8, 6)[i], .4 + 1.6 * i, -5, None, .8, False, 5200) for i in range(3)]; [(m.strike(c("tree_hit", 0, .4, .8 + .06 * i, low=2000), 6 + 2.6 * i, -2, .4), m.put(c("hinge", .1, .3, .9 + .05 * i, low=2300), 5 + 2.6 * i, -8, .4), ring("clapper", 460 + 50 * i, 6 + 2.6 * i, -4, None, .6, False, 2400)) for i in range(3)]; palace(3, 18, -8, peak=.95); breath(11, 17.4, -5, 250, 1100, "satin")      # three lacquer panels unfold
    boom(18, 2, (98, 42), .7, (("cloth", 4, W(r=.45, low=2400)), ("wing_a", 3, W(r=.45, low=2100)), ("glass_a", 0, W(r=.6, low=2800))), .2, thud=-6); [lake(q, 18 + .2 * i, -2 - i, 3.) for i, q in enumerate((1, 1.2, 1.5))]
    [m.strike(c("cloth", r=1. + .06 * (i % 3), low=2400), 20 + 1.5 * i, -7 - .1 * i, .4) for i in range(16)]; [air(24 + 7 * i, -3, 380, 1300, 9, .5, "satin", .4) for i in range(3)]; [zither(ch, 21 + 7 * i, .9, -5, 1.2, .3) for i, ch in enumerate(((1, 1.5, 1.8, 2, 2.4), (1.2, 1.8, 2, 2.4, 3), (1.5, 2, 2.4, 3, 2)))]; palace(18, 56, -5, (1, 1.2, 1.5, 2), .4); [(fold(46 + 2 * i, -6, .6, 2000), ring("clapper", 420 - 30 * i, 52 + 1.3 * i, -4, None, .6, False, 2200)) for i in range(3)]      # quick feet round the group, and back into the picture
@move("vault", 1.8, (36,), "The moon itself is drawn and loosed")
def veil_full_moon_draw():
    lake(1, .4, -1, 4., 1.); [zither((q,), 2 + 3 * i, 1, -6, 2.) for i, q in enumerate((1, 1.2, 1.5, 1.8))]; rise_("bowl_sing", B2, B3, 6, 34, -4, (1, 1.5, 2), 1900, .7); palace(0, 35, -6, (1, 1.2, 1.5, 2), .9); m.strike(c("gong", 0, 3., .6, low=1500), 13, -7, .8)      # moon, hare, bow, bough; the moon comes up
    m.put(c("creak_b", 0, 1., .5, low=1600), 19, -1, .4); m.put(c("creak_c", .2, 1.3, .45, low=1600), 25, 0, .4); m.put(c("rope_slide", 0, 1.2, .5, low=1700), 21, -3, .3); hum(B4, 18, 35, -7, "glass_rub", .95, (1, 1.5), .7, 2800); breath(22, 35.2, -1, 170, 1100, "satin", 2.)      # it bends in like a skin
    boom(36, 7, (68, 24), 1.8, (("bow_b", 4, W(r=.35, low=2400)), ("gong", 0, W(d=2.6, r=.7, low=1700)), ("wing_a", 3, W(r=.26, low=1400)), ("thunder_a", 0, W(d=1.6, r=.5, low=1500))), .04, wet=.5); pluck(B2, 36, 1, 2.2, 1.35, 1., .6, True); lake(1, 36, 1, 4.6, 1.); lake(1.5, 36.2, -2, 4., 1.); lake(2, 36.4, -4, 4., 1.)
    air(43, 4, 1600, 170, 34, .18, "gale", .5, 1.9); beat("satin", 37, 62, -2, 3, .5, 1900, .2); bed("stream", 38, 66, -7, .3, .6, low=1500); palace(36, 90, -2, (1, 1.2, 1.5, 2, 3), .2); zither((3, 2.4, 2, 1.8, 1.5, 1.2, 1), 58, 3.6, -7, 2.2, .3); m.put(tone("bowl_high", B4 * 3, d=2.4, low=3600), 84, -10, 1.2)      # the sky stays empty; then a thin new moon
@move("open", 1.6, (30,), "Rose peacock strikes its great wheel")
def veil_petal_storm():
    m.put(c("sword_slide", 0, .35, 1., low=3600), 0, -5, .5); ring("silver", B4 * 4, .5, -4, None, .8, False, 5000); silk(2, -3, .6, .2, 1.); palace(2, 30, -6, peak=.9); beat("satin", 8, 20, -3, 9, .7, 2600, .6, .4, 15); beat("flock", 10, 21, -6, 8, .8, 2400, .7); say(12, -7, B4 * .9, .7, ((0, 600, 1300, .8), (.4, 700, 1500, 1), (1, 450, 1100, .4)), ((0, .9), (.3, 1.2), (1, .85)), 1.2, 1, 2400)      # the hairpin; the wheel opens with a rustle; a far cry
    beat("foliage", 20, 27, -3, 18, 1., 3200, .6); beat("nuts", 20, 27, -9, 16, 1., 3200, .6); breath(21, 29.3, 0, 1100, 160, "gale", 1.8)      # it shakes it
    boom(30, 6, (72, 26), 1.6, (("wing_a", 5, W(r=.24, low=1500)), ("cloth", 4, W(r=.24, low=1700)), ("foliage", 1, W(d=1., r=.6, low=2800)), ("thunder_a", -1, W(d=1.4, r=.55, low=1600))), .06); air(39, 5, 200, 1300, 36, .25, "gale", .4, 2., f3=260); beat("satin", 30, 62, 1, 7, .5, 2100, .2, .35, 3); bed("leaves", 30, 60, -3, .25, .6, low=2500)
    [fold(34 + 3.4 * i, 0 - .7 * i, .34 + .03 * (i % 3), 1900) for i in range(7)]; lake(1, 30, -2, 4.); [lake((1.5, 1.2, 1.8, 1.5, 1)[i], 42 + 6 * i, -8, 2.8) for i in range(5)]; palace(30, 88, -5, (1, 1.2, 1.5, 2), .25); fold(68, -2, .3, 1500); silk(70, -5, .5, .4, 1.2, 1900); zither((2, 1.8, 1.5, 1.2, 1), 68, 2.6, -8, 1.8)      # the bird bows and is gone
@move("vault", 1.7, (30,), "Moon hands sew the wounds shut")
def veil_moonlit_mending():
    click(.4, -5, 1.3); [comb(B4 * 2 * q, 1.4 + 1.5 * i, -7, d=1.6) for i, q in enumerate((1, 1.2, 1.5, 1.8, 2))]; m.put(c("hinge", .05, .3, 1.2, low=3000), 1, -10, .4); palace(2, 30, -6, (1, 1.5, 2), .95); links(8, 16, 5, -10, .9, 0, 3000); lake(1.5, 10, -7, 3.6); breath(18, 29.4, -5, 180, 900, "satin")      # a small sewing box; a moon hung like a lamp
    boom(30, 3, (78, 36), 1.2, (("wing_a", 3, W(r=.3, low=1500)), ("cloth", 3, W(r=.32, low=1700)), ("gong", -2, W(d=2.6, r=.9, low=1900))), .12, thud=-6, wet=.6); [lake(q, 30 + .2 * i, 0 - i, 4.4, 1.) for i, q in enumerate((1, 1.25, 1.5))]; warm(B2, 30, 92, -2, (1, 1.25, 1.5, 2, 2.5), .3, AAH, .95, 1700)
    for i in range(6): t = 36 + 5.6 * i; ring("silver", B4 * 4 * (1, 1.25, 1.5, 1.25, 1.6667, 2)[i], t, -6, None, .8, False, 5000); m.put(c("rope_slide", 0, .45, 1.1, low=2800), t + .6, -6, .5); silk(t + 1.6, -9, .9, .2 * i, .4); pluck(B3 * (1, 1.25, 1.5, 1.25, 1.6667, 2)[i], t, -5, 1.8, 1.01, 1.15, .7); pluck(B3 * (1.5, 1.6667, 2, 1.875, 2, 2.5)[i], t + 2.8, -7, 1.5, 1.01, 1.2, .8)      # in and out, big even stitches
    m.strike(c("scissors", 0, .3, 1., low=3400), 71, -4, .6); [chime(B4 * q, 75 + 3 * i, -7) for i, q in enumerate((2, 1.5, 2.5))]      # bitten off; a moon button each
@move("vault", 1.7, (28,), "Sleeping empress opens her eyes")
def veil_empress_stun():
    pearl(1, .4, -1, 1.5, 1.2); hum(B4, 1, 14, -9, "glass_rub", .5, (1,), .9, 2400); pearl(1.2, 12, 2, 1.6, 1.2); m.put(c("cave_drop", 0, 1.6, .6, low=2600), 12, -2, 1.1); rise_("bowl_sing", B3, B2, 12, 27, -6, (1, 1.2), 1300, .8); palace(8, 28, -6, (.5, 1, 1.0667, 1.5), .9); bed("grind", 14, 26, -7, .6, .5, low=1000); silk(20, -2, .45, .3, 1.2, 1700); breath(18, 27.4, -4, 900, 140, "satin")      # one pearl falls slowly; colour goes; she lifts her veil
    boom(28, 5, (66, 27), 1.7, (("gong", 2, W(d=3.2, r=.55, low=1600)), ("ice_break", 2, W(r=.42, low=2500)), ("glass_a", 3, W(r=.4, low=2500)), ("wing_a", 2, W(r=.24, low=1100))), .05, wet=.6); [lake(q, 28 + .15 * i, 1 - 1.5 * i, 4.6, 1.) for i, q in enumerate((1, 1.0667, 1.5))]; say(28.5, -2, B2 * .75, 1.8, OOH, ((0, 1), (1, .9)), 1., 3, 1000, .15)
    grains("ice_crack glass_b", 29, 40, 16, -7, (.8, 1.2), .7, .7, 3400, .2); warm(B2, 32, 86, -5, (.75, 1, 1.0667, 1.5), .3, OOH, 1., 1300); zither((1, 1.0667, 1.5, 1.6, 1.0667, 1), 40, 4.6, -9, 2.2); fold(68, -2, .32, 1500); silk(69, -5, .5, .2, 1., 1800); [pane(72 + 1.6 * i, -4 - .8 * i, .7 + .05 * i) for i in range(5)]      # the veil falls, the shells crack
assert all(abs(MOVES[a][3][0] - float(re.split(r"\D+", l)[0])) < .01 and abs(MOVES[a][3][-1] - float(re.split(r"\D+", l)[-1])) < .01 for a, _, l in TABLE if a in MOVES)      # every landing is the table's
