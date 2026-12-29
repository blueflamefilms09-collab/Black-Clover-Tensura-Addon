# The 60 old attacks of round 2 that get a sound of their own (order and ticks of new_effects_2.md): Hollow Star, World-Tree Guardian, Eclipse Queen. Read by make_sounds_old2.py. All times in ticks; db is relative.
# They belong to the sounds these three already have in recipes.py: Hollow Star = a low bowl on A, struck stars (STAR), cracking crust, deep drawn breath; World-Tree = creaks slowed down, foliage, the held voices on A, sap like glass; Eclipse Queen = a dark chord on E, bowls for moons, sliding gold, black fire.
# Where the table gives only a first and a last landing ("22 to 46"), the blows in between are spread evenly.
W = lambda **k: k
TICKS = dict(hollow_dead_star_bolt=38, hollow_constellation_snare=56, hollow_void_step=32, hollow_black_hole=64, hollow_meteor_swarm=66, hollow_singularity_lance=42, hollow_star_tether=46, hollow_eclipse=74, hollow_nova_collapse=56,
    hollow_starfall_beam=58, hollow_rift_gate=60, hollow_lens_ring=54, hollow_gravity_mine=62, hollow_constellation_seal=58, hollow_sun_nova=76, hollow_dark_corona=80, hollow_galactic_mending=72, hollow_crack_of_stars=64,
    wtree_elderroot_fist=40, wtree_rootbound_hold=58, wtree_moss_mantle=54, wtree_saplings_gift=58, wtree_year_ring_wall=66, wtree_river_cleave=48, wtree_skipping_slice=42, wtree_felling_blow=58, wtree_root_drag=56, wtree_canopy_rest=66,
    wtree_grove_without_axes=90, wtree_antler_charge=38, wtree_falling_bough=46, wtree_thornwood_volley=48, wtree_shoulder_falls=66, wtree_grudge_seed=58, wtree_taproot_eruption=78, wtree_crownfall=84, wtree_flood_of_ages=78, wtree_first_rain=84, wtree_ring_of_winter=84,
    totality_falling_phase=48, totality_shadow_dial=62, totality_sliver_shield=50, totality_between_two_lights=36, totality_corona_lash=42, totality_black_noon=56, totality_shard_rosary=50, totality_tide_tug=56, totality_bracelet_of_dusk=60, totality_sunspot_bloom=54,
    totality_noon_without_sun=90, totality_halfway_mirror=54, totality_moonrise_steps=58, totality_pale_tide_mending=66, totality_gilded_orrery=62, totality_the_moon_comes_down=74, totality_crownlight_sentence=76, totality_coronal_throne=84, totality_diamond_ring=70, totality_day_given_back=78, totality_two_skies_collide=84)
BIG = ("hollow_sun_nova", "hollow_crack_of_stars", "wtree_grove_without_axes", "wtree_crownfall", "wtree_flood_of_ages", "totality_the_moon_comes_down", "totality_noon_without_sun", "totality_two_skies_collide")

def beat(what, t0, t1, db, hz, r=1., low=None, peak=.4, wet=.4, hz2=None, s=0):
    """a steady recording that flutters or whirls; hz = beats a second, hz2 = at the end"""
    x = loop(what, (t1 - t0) / 20, r, s); x = lp(x, low) if low else x; n = len(x); f = np.linspace(hz, hz2 or hz, n); m.put(x * (.12 + .88 * np.abs(np.sin(np.pi * np.cumsum(f) / SR)) ** 3) * curve(n, (0, 0), (peak, 1), (1, 0)), t0, db, wet)
def rise_(what, hz0, hz1, t0, t1, db, notes=(1,), low=2600, wet=.3):
    """a held tone that is wound up (or down) from hz0 to hz1 and stops there"""
    x = src(what); n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n)
    for k, q in enumerate(notes): y = np.interp((np.cumsum(hz0 * (hz1 / hz0) ** (u ** 1.4)) * q / pitch(what)) % (len(x) - 9000) + 4000, np.arange(len(x)), x); m.put(ends(lp(y, low) * (.1 + .9 * u ** 1.5), .05, .03), t0, db - 2 * k, wet)
def bowl(hz, t, db, d=2.4, wet=.7, what="bowl_low", low=3500): m.put(tone(what, hz, d=d, low=low), t, db, wet)
def voices(t0, t1, db, peak=.5, hz=110., low=2000, notes=(1, 1.5, 2)): choir(t0, t1, db, hz / 219, peak, low=low, notes=notes)
def moan(t, db, f0, f1, d=1., wet=.4): m.put(sub(d, f0, f1), t, db, wet)                       # the pull of something heavy: a low tone that bends
def notes_(what, hz, qs, t, dt, db, fall=.4, d=1.4, low=5000, wet=.8): [m.put(tone(what, hz * q, d=d, low=low, a=.01), t + dt * i, db - fall * i, wet) for i, q in enumerate(qs)]

# ---- Hollow Star: dead stars, silver, the pull of the dark
A = 110.
def star(t, hz, db, d=1.6): m.put(tone("bowl_high", hz, d=d, low=5000), t, db, .8); m.put(tone("glass_b", hz * 2, d=.9, low=6000), t, db - 5, .8)
def crust(t, db, r=.7, k=0, low=4500): m.strike(c(("ice_break", "ice_rock", "brick", "shatter")[k % 4], r=r, low=low), t, db, .45)
def void(t0, t1, db, peak=.6): hum(A, t0, t1, db, "bowl_sing", peak, (1, 1.5), low=1800); voices(t0, t1, db - 2, peak, A, 1300, (1, 1.2))
def silver(t, db, r=.7, k=0, low=4500): m.strike(c(("sword_ring", "metal_b", "sword_clash", "metal_a")[k % 4], 0, .9, r, low=low), t, db, .5)
@move("vault", 1., (14,), "Dead star strikes")
def hollow_dead_star_bolt():
    void(0, 30, -7, .45); m.put(c("ice_lake", .2, 1.2, .5, low=2500), 0, -4, .4); moan(1, -5, 44, 70, .7); bed("grind", 1, 13, -5, .7, .55, low=1500); [crust(t, -9 + i, .55 + .08 * i, i) for i, t in enumerate((3, 6, 8.4))]
    air(12.4, -1, 140, 900, 9, .8); star(5, 220, -9)
    boom(14, 3, (96, 32), 1., (("ice_break", 3, W(r=.55)), ("ice_rock", 2, W(r=.5)), ("shatter", -3, W(r=.6, low=4500))), .15)
    [crust(16 + 1.5 * i, -4 - 1.1 * i, .75 + .07 * i, i + 1) for i in range(5)]; boom(20, -5, (104, 40), .6, (("ice_rock", 1, W(r=.65)),), 1); rise_("bowl_high", 440, 165, 17, 33, -10, (1,), 2600, .8); m.put(c("torch", .4, .6, .7, low=1500), 27, -10, .7)      # the second foe; the last light goes out
@move("vault", 1.1, (18,), "Star nails bite, chains pull tight")
def hollow_constellation_snare():
    void(0, 52, -8, .4)
    for i in range(7): t = 2 + 2 * i; air(t - .6, -9, 1400, 500, 3.5, .7); silver(t, -7 + .3 * i, .55 + .05 * (i * 3 % 5), i % 2); m.strike(c("thump_b", r=.75, low=1500), t, -9 + .3 * i, .3); star(t + .3, 220 * (1, 1.2, 1.5, 1.8, 2, 2.4, 3)[i], -11 + .3 * i)      # seven nails, no two at the same height of tone
    boom(18, 2, (98, 40), .7, (("chain_a", 3, W(r=.75, low=5000)), ("sword_ring", 0, W(r=.6, low=4500)), ("bow_a", 1, W(r=.55))), .2)
    for i in range(6): m.put(c("bow_a", r=.8 + .08 * i, low=4500), 19.4 + 1.3 * i, -6 - .5 * i, .6); m.put(tone("glass_b", 440 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i], d=1.1, low=5500), 19.6 + 1.3 * i, -9 - .3 * i, .9)      # line after line of the star map
    m.put(c("chain_b", 0, 1.4, .7, low=4000), 28, -7, .4); rise_("glass_rub", 220, 330, 22, 38, -10, (1, 1.5), 2600); m.put(c("creak_a", .2, .8, .5, low=1800), 34, -10, .5); shimmer(440, 34, 54, 9, -13, "minor", .9, 0)
@move("vault", .9, (8,), "Rift opens and slams shut")
def hollow_void_step():
    m.put(c("satin", .1, .6, .55, low=4000), 0, -2, .4); m.put(c("rope_slide", 0, .5, .7, low=3500), .3, -4, .4); breath(0, 7.4, -3, 900, 130, "wind_howl"); hum(A, 0, 26, -8, "bowl_sing", .3, (1, 1.5), low=1500)
    boom(8, 2, (120, 36), .7, (("cloth", 3, W(r=.5)), ("wing_a", 2, W(r=.55, low=3500)), ("ice_rock", -1, W(r=.6))), .12); star(8.4, 330, -8)
    air(12, -4, 1200, 180, 9, .25); back("swing_slow", 16.4, -6, r=1.3); m.strike(c("door_slam", 0, .8, .55, low=1600), 16.6, -4, .5); m.strike(c("cloth", r=.6), 16.6, -4, .4)      # the second seam shuts behind her
    [m.put(c("satin", .3 + .5 * i, .4, .6 + .06 * i, low=3500), 18 + 2.6 * i, -8 - 1.5 * i, .5) for i in range(4)]; notes_("glass_b", 440, (1.5, 1.2, 1), 20, 2.6, -12)
@move("cave", 1.3, (20,), "Black hole swallows the ground")
def hollow_black_hole():
    star(0, 330, -9); void(0, 60, -5, .7); breath(0, 19, -4, 1300, 90, "wind", 1.6); rumble(4, 62, -3, .7, .55); rise_("bowl_sing", 220, 55, 2, 19.4, -6, (1, 1.5), 1600)
    boom(20, 5, (74, 24), 1.8, (("thunder_a", 0, W(d=2, r=.5, low=1800)), ("gong", -2, W(r=.45, d=2.2, low=1300)), ("ice_break", -1, W(r=.42, low=3000))), .08, wet=.5)
    beat("wind_howl", 21, 57, -1, 1.1, .6, 1800, .8, .5, 4.4); grains("stones brick coal slide", 24, 54, 16, -8, (.45, .75), 1.5, low=2200, swell=4)      # stones circle faster and faster
    [m.put(rate(c("stones", .5 * i, .6, .8, low=2500), 1)[::-1], 30 + 7 * i, -7, .5) for i in range(3)]; breath(40, 55, -4, 120, 1200, "wind", 2.6)
    m.strike(c("blop", 0, .7, .35, low=1200), 56, -2, .7); m.put(sub(.6, 90, 28), 56, -4, .4); star(58, 110, -8, 2.)      # and it swallows itself
    shimmer(440, 2, 18, 9, -10, "dark", 1.4, 4); [crust(26 + 4 * i, -7 + .5 * i, .7 + .05 * i, i) for i in range(7)]      # stone cracks as it is stretched
@move("cave", 1.1, tuple(range(22, 47, 3)), "Dead worlds fall")
def hollow_meteor_swarm():
    void(0, 62, -8, .5); breath(0, 21, -7, 500, 90, power=1.3); [star(4.8 * i, 220 * (1, 1.2, 1.5, 1.8)[i], -10) for i in range(4)]
    for i, t in enumerate(range(22, 47, 3)):      # nine worlds: ringed, cratered, half broken, frozen, hollow ...; no fire, only weight
        big = (1, .4, .7, .2, .9, .3, .6, .1, .8)[i]; what = (("sword_ring", "thump_a", "brick", "ice_break", "bell", "tree_hit", "ice_rock", "thump_b", "collapse")[i], 0, W(d=.8, r=.62 - .14 * big, low=3000))
        air(t - .6, -8 + big, 700, 160, 4, .85, "wind_howl"); boom(t, -2 + 3 * big, (92 - 20 * big, 30), .45 + .4 * big, (what, ("ice_rock", -1, W(r=.7 - .2 * big, low=3500)), ("stones", -5, W(s=.35 * i, d=.6, r=.7, low=2500))), .4)
    bed("deep", 46, 66, -7, .3, .8, low=900); grains("stones coal slide", 48, 64, 8, -13, (.5, .8), .7, low=1800, wet=.7); bowl(110, 47, -8, 3.)      # dust, weightless
@move("vault", 1., (16,), "Lenses line up, a thin ray pierces")
def hollow_singularity_lance():
    for i, t in enumerate((1, 5, 9)): m.put(c("sword_slide", .1, .5, .8 + .12 * i, low=5000), t - .8, -6, .4); silver(t + 1.2, -5, .7 + .15 * i, 1); m.put(tone("glass_a", 220 * (1, 1.5, 2)[i] * 2, d=1.2, low=5000), t + 1.4, -7, .8)      # three rings, smaller and higher
    hum(A * 2, 0, 16, -8, "glass_rub", .9, (1, 1.5), low=2600); rise_("bowl_sing", 110, 660, 7, 15.4, -6, (1, 1.5), 3000)
    boom(16, 3, (130, 40), .7, (("sword_ring", 2, W(r=.8, low=5000)), ("arrow_c", 1, W(r=.6)), ("thunder_b", -2, W(d=.7, r=1.1, low=4000))), .08)
    hum(660, 16, 31, -5, "glass_rub", .1, (1, 1.5), low=3000); hum(A, 16, 34, -2, "bowl_sing", .12, (1, 1.5, 2), low=2000); bed("mains", 16, 30, -7, .15, .6, low=1200); air(20, -4, 1700, 300, 12, .2)
    m.strike(c("ice_rock", r=.5, low=3000), 21, -4, .5); bed("fire_bush", 22, 40, -11, .3, .5, low=1500); star(31, 330, -10)
@move("open", 1., (16,), "Silver anchor bites and hauls back")
def hollow_star_tether():
    m.put(c("chain_b", 0, .9, 1., low=5000), 0, -3, .3); air(7, -3, 300, 1300, 12, .6); beat("jingle", 3, 15, -8, 9, .55, 3500, .7, .4, 13); star(1, 330, -10)
    boom(16, 3, (108, 38), .7, (("iron_bar", 3, W(r=.6, low=4000)), ("chain_a", 2, W(r=.7, low=4500)), ("sword_ring", -2, W(r=.55, low=4000))), .15)
    for i in range(6): m.strike(c("chain_c", .1 * i, .3, .7 + .06 * i, low=4500), 18 + 1.1 * i, -5 + .3 * i, .4)      # taut link by link
    m.strike(c("bow_a", r=.4, low=3000), 25, -3, .5); m.put(c("chain_b", .2, 1.6, .8, low=4000), 25.5, -3, .3); rise_("bowl_sing", 110, 220, 24, 37, -7, (1, 1.5), 2200); air(33, -4, 250, 1000, 13, .7); m.put(c("slide", 0, 1., .6, low=2200), 27, -7, .3)
    m.strike(c("thump_b", r=.7, low=1500), 38, -5, .4); star(39, 220, -9)
@move("cave", 1.3, (24,), "Dead planet slides over the sky")
def hollow_eclipse():
    star(0, 220, -9, 2.); crust(.2, -10, .5, 1, 2500); bed("grind", 0, 34, -5, .7, .38, low=900); rumble(0, 60, -8, .4, .5); void(0, 72, -11, .35); breath(0, 23, -6, 1000, 110, "wind", 1.2); rise_("bowl_low", 220, 82.4, 2, 23.4, -7, (1, 1.2), 1500)
    boom(24, 7, (62, 26), 2., (("gong", 1, W(r=.42, d=2.2, low=1200)), ("door", 1, W(r=.5, low=1800)), ("ice_break", 0, W(r=.42, low=2500)), ("wing_a", 0, W(r=.36, low=1800))), .2, wet=.6)
    bed("wind_howl", 24, 60, -9, .3, .55, low=1000); [star(31 + 4.4 * i, 330 * (1, 1.5, 1.2, 2, 1.8, 1.5)[i], -10 - .3 * i, 2.) for i in range(6)]      # stars show in the shadow
    crust(44, -10, .4, 1, 1800); bed("grind", 50, 74, -8, .4, .4, low=1000); air(62, -8, 160, 700, 20, .6, wet=.5); hum(220, 58, 80, -11, "glass_rub", .5, (1, 1.5), low=2400)
    shimmer(660, 28, 66, 12, -11, "minor", .9, 0); [m.put(c("glass_rub", .4, 1.4, .6 + .1 * i, a=.2, low=3500), 6 + 6 * i, -10, .9) for i in range(3)]
@move("vault", 1.1, (26,), "Star folds to a point and bursts")
def hollow_nova_collapse():
    star(.3, 220, -5, 2.2); bed("torch", 0, 24, -7, .3, .8, low=3000); hum(A * 2, 0, 24, -7, "glass_rub", .4, (1, 1.2, 1.5), low=2600); air(6, -5, 700, 200, 11, .4)
    [crust(10 + 2.1 * i, -9 + .7 * i, .5 + .06 * i, i, 3500) for i in range(7)]; breath(8, 24.4, -1, 150, 2000, "wind", 2.4); rise_("bowl_sing", 110, 440, 10, 24.4, -6, (1, 1.5)); back("cymbal_rev", 24.6, -9, r=.8, low=5000)      # the shells are sucked in; then nothing
    boom(26, 5, (88, 26), 1.5, (("ice_break", 2, W(r=.45)), ("thunder_a", 1, W(d=1.8, r=.75, low=4000)), ("shatter", -2, W(r=.5, low=4500)), ("fire_whoosh", 0, W(r=.5, low=3500))), .04, wet=.45)
    air(31, 0, 1100, 130, 22, .2, "wind", .4, 1.8); [crust(29 + 1.8 * i, -4 - 1.1 * i, .5 + .05 * i, i) for i in range(7)]; voices(26, 60, -8, .25, A, 1500, (1, 1.2, 1.5)); shimmer(440, 34, 54, 8, -14, "minor", .8, 0)
@move("vault", 1.1, (18, 24, 30), "Star columns crash down")
def hollow_starfall_beam():
    void(0, 56, -8, .5); [m.put(c("hinge", .1, .6, .55 + .08 * i, low=2200), 1 + 5 * i, -8, .5) for i in range(3)]; breath(4, 17.4, -5, 180, 1400)
    for i, t in enumerate((18, 24, 30)):
        silver(t - 5, -8, .55 + .1 * i, 0); star(t - 4.4, 220 * (1, 1.2, 1.5)[i], -7); air(t - .8, -3, 2000, 400, 5, .85)
        boom(t, 1.5 + .7 * i, (100 - 9 * i, 32), 1., (("ice_break", 1, W(r=.7 - .07 * i)), ("tree_hit", 1, W(r=.7 - .06 * i, low=2500)), ("bowl_high", -3, W(r=.33 - .02 * i, d=2.5, low=4000))), .25); hum(A * (1, 1.2, 1.5)[i], t, t + 12, -4, "bowl_sing", .12, (1, 2), low=2200)
        [crust(t + 1.6 + 1.2 * j, -8 - j, .8 + .1 * j, j + i) for j in range(2)]
    voices(18, 58, -9, .4, A, 1800); shimmer(440, 36, 56, 10, -12, "minor", .8, 0); bed("fire_bush", 34, 54, -12, .3, .5, low=1500)
@move("vault", 1.1, (16,), "Two star gates open")
def hollow_rift_gate():
    bed("grind", 0, 14, -3, .7, .55, low=1800); rumble(0, 18, -6, .7); [m.strike(c(("thump_a", "brick", "ice_rock")[i % 3], r=.55, low=2000), 2 + 3 * i, -7 + .5 * i, .4) for i in range(4)]; breath(4, 15.4, -7, 120, 700)
    boom(16, 2, (78, 36), 1.1, (("gate", 0, W(r=.5, d=1.6, low=2500)), ("wing_a", 1, W(r=.45, low=2500)), ("bowl_high", -3, W(r=.33, d=3.5, low=4000))), .25, wet=.5); m.strike(c("door", r=.6, d=1., low=2000), 19, -5, .5)      # one beside her, one ahead
    voices(14, 60, -6, .4, A, 2200); [star(22 + 1.5 * i, 220 * SCALE["open"][i % 5] * (1 if i < 5 else 2), -8 - .25 * i, 1.3) for i in range(9)]      # the road, step by step
    [air(t, -4 - i, 400, 1700, 8, .55, wet=.5) for i, t in enumerate((28, 36, 44))]; hum(A, 16, 58, -8, "bowl_sing", .4, (1, 1.5, 2.25), low=2000); m.strike(c("door_slam", 0, .8, .45, low=1200), 55, -10, .6)
@move("hall", 1.1, (14,), "Lenses tilt and push the light out")
def hollow_lens_ring():
    for i in range(6): t = 1 + 1.7 * i; m.put(c("hinge", .1 * i, .3, .85 + .05 * i, low=2800), t - .6, -11, .4); silver(t + .5, -9 + .3 * i, .65 + .04 * i, 1); m.put(tone("glass_rub", 330 * (1, 1.2, 1.5, 1.8, 2, 2.4)[i], s=.8, d=.8, a=.05, low=4000), t, -8, .8)      # six arms
    breath(6, 13.4, -6, 200, 1200); boom(14, 2, (94, 42), .8, (("glass_a", 0, W(r=.35, low=4000)), ("swing_b", 3, W(r=.5)), ("metal_b", 0, W(r=.5, low=3500)), ("bowl_high", 0, W(r=.44, d=3, low=4500))), .2, wet=.5)
    air(18, 1, 1500, 220, 15, .22, "wind", .45, 1.8); beat("glass_rub", 15, 48, -4, 1.4, .45, 2600, .3, .7, .8); hum(A, 14, 50, -7, "bowl_sing", .3, (1, 1.5, 2), low=1800); voices(14, 52, -10, .4, 165, 2200)
    [m.put(tone("glass_b", 660 * q, d=1.3, low=5000), 24 + 4 * i, -11 - .4 * i, .9) for i, q in enumerate((1.5, 1.2, 1, 1.8, 1.5))]; [silver(47 + 1.6 * i, -11 - i, .6, 1, 3000) for i in range(3)]
@move("cave", 1.1, (30,), "Gravity mine ticks and bursts")
def hollow_gravity_mine():
    air(1.5, -6, 700, 250, 4, .7); m.strike(c("iron_bar", 0, .7, .5, low=2500), 3, -2, .4); m.strike(c("thump_a", r=.55, low=1500), 3, -2); bed("coal", 4, 12, -9, .4, .5, low=1200); void(3, 30, -8, .9); bed("grind", 4, 28, -10, .7, .4, low=900)
    grains("stones coal", 8, 28, 10, -11, (.7, 1.), 1.4, .3, 2800, .25, 4)      # pebbles creep to it
    for i, t in enumerate((14, 19.5, 24)): m.strike(c("switch", 0, .3, .8 + .1 * i, low=3500), t, -3 + i, .5); m.put(tone("bowl_high", 330 * (1, 1.2, 1.5)[i], d=.9, low=4000), t, -5 + i, .7); m.put(sub(.4, 40, 58), t + .4, -6 + i, .2)      # three ticks
    breath(22, 28.6, -3, 700, 100, "wind", 2.); boom(30, 5, (112, 28), 1.4, (("tree_hit", 2, W(r=.55, low=3000)), ("collapse", 0, W(s=0, d=1.2, r=.75, low=3000)), ("iron_bar", -1, W(r=.4, low=2500)), ("stones", 0, W(d=1.4, r=.75))), .06)
    [m.strike(c(("brick", "thump_b", "stones")[i % 3], 0, .6, .6 + .05 * i, low=2500), 36 + 2.2 * i, -4 - i, .4) for i in range(6)]; air(34, -4, 700, 140, 16, .2); bowl(110, 32, -7, 3); grains("coal stones", 46, 60, 6, -13, (.6, .9), .8, low=2000)
@move("vault", 1.2, (24,), "Star crane strikes its wings down")
def hollow_constellation_seal():
    [star(1.5 * i, 220 * (1.5, 1, 1.2, 2, 1.8, 2.4, 3, 2.25)[i], -8 + .2 * i, 1.4) for i in range(8)]; void(0, 24, -7, .8)
    for i, t in enumerate((7, 13)): m.strike(c("wing_a", r=.5 - .04 * i, low=3500), t, -3 + i, .5); m.put(c("glass_rub", .5, .8, .6, low=3000), t - 1, -8, .7); air(t + 1, -6, 180, 700, 9, .5)      # glass wings beat twice
    choir(8, 23, -7, 2.01, .7, low=3500); m.put(c("satin", .3, .8, .5, low=3500), 17, -5, .5); air(22.8, 0, 400, 1900, 8, .88)
    boom(24, 4, (94, 32), 1.2, (("wing_a", 4, W(r=.42, low=3500)), ("shatter", 0, W(r=.55, low=4500)), ("glass_a", 0, W(r=.4, low=4500)), ("bowl_high", 0, W(r=.33, d=3.5, low=4500))), .1, wet=.5)
    [air(27.5 + 3.6 * i, -1 - 3 * i, 1500, 250, 12, .25, wet=.5) for i in range(2)]; [m.put(c("satin", .4 * i, .5, .6, low=4000), 28 + 2.4 * i, -8 - i, .6) for i in range(4)]; voices(24, 60, -7, .3, A, 2200); shimmer(660, 28, 54, 16, -11, "minor", .8, 0)
@move("cave", 1.5, (30,), "Black sun breaks, dark fire rolls")
def hollow_sun_nova():
    [m.put(c("sword_slide", .02, .3, .6 + .04 * i, low=4500), .3 + 1.5 * i, -9, .7) for i in range(5)]; star(.3, 165, -7, 2.); hum(73.4, 0, 72, -9, "bowl_low", .38, (1, 1.0667, 1.5), low=1200); voices(0, 30, -5, .9, 73.4, 1200, (1, 1.5, 2)); bed("stove", 4, 28, -5, .8, .5, low=1200)
    for i in range(8): crust(8 + 2.35 * i, -8 + .6 * i, .65 - .03 * i, i, 3500); m.strike(c("thump_b", r=.6, low=1000), 8 + 2.35 * i, -9 + .6 * i, .3)      # eight plates crack off
    breath(12, 28.4, 0, 1200, 90, "wind", 2.2); rise_("bowl_sing", 147, 73.4, 14, 28.4, -5, (1, 1.5), 1500); back("cymbal_rev", 28.4, -10, r=.6, low=3500)
    boom(30, 7, (70, 22), 2.2, (("thunder_a", 2, W(d=1.8, r=.7, low=3000)), ("fire_whoosh", 1, W(r=.55, low=3000)), ("gong", 0, W(r=.42, d=2.2, low=1300)), ("ice_break", 3, W(r=.42, low=3500))), .04, wet=.5)
    air(31.6, -7, 800, 100, 32, .08, "torch", .45, 2.); bed("fire_bush", 30, 72, -9, .18, .5, low=2600); [air(t, -9 - 2 * i, 500, 160, 10, .4, "torch", .5) for i, t in enumerate((42, 50, 58))]; voices(32, 80, -10, .3, 73.4, 1500, (1, 1.5, 2.4)); [star(48 + 6 * i, 294 * (1.5, 1.2, 1)[i], -12, 2) for i in range(3)]
    shimmer(588, 3, 27, 10, -11, "dark", 1.4, 4); grains("ice_crack shatter crackle", 32, 60, 12, -10, (.6, .9), .7, .6, 3500)
@move("cave", 1.4, (26,), "Crown of black flames rises")
def hollow_dark_corona():
    star(0, 294, -7, 2.); silver(0, -10, .5, 2, 3000); rumble(0, 78, -4, .35, .5); hum(73.4, 0, 78, -5, "bowl_low", .4, (1, 1.0667, 1.5), low=1200); breath(4, 25, -4, 90, 600, "fire_bush", 1.8)
    for i in range(12): t = 3 + 1.75 * i; m.strike(c(("sword_draw", "iron_bar", "gate")[i % 3], 0, .6, .42 + .015 * i, low=2600), t, -7 + .3 * i, .5); i % 2 or m.strike(c("slide", 0, .5, .7, low=2000), t, -8, .3)      # twelve prongs of burnt silver
    boom(26, 5, (74, 26), 1.6, (("fire_whoosh", 4, W(r=.45, low=3000)), ("fire_hit", 2, W(r=.5, low=3500)), ("gate", 0, W(r=.42, d=2, low=2200)), ("tiger", -5, W(r=.4, low=1000))), .1, wet=.45)
    bed("fire_bush", 26, 74, 0, .2, .48, low=2600); beat("torch", 27, 72, -3, 1.1, .5, 2000, .3, .5, .8); [air(t, -5, 140, 700, 14, .6, "torch", .5) for t in (36, 47, 58)]      # it licks upward
    voices(26, 78, -6, .4, 73.4, 1300, (1, 1.2, 1.5)); grains("leaves coal crackle", 34, 70, 14, -13, (.5, .8), .9, .6, 2600); star(66, 147, -11, 2.4)
@move("vault", 1.5, (24,), "Mended bowl pours out starlight")
def hollow_galactic_mending():
    bowl(110, .2, -3, 3.2); bowl(220, 5, -6, 3); bowl(330, 10, -7, 3); hum(A * 2, 2, 70, -6, "bowl_sing", .4, (1, 1.5, 2), low=2600); voices(0, 72, -5, .4, 165, 2600, (1, 1.333, 2)); beat("glass_rub", 4, 40, -9, .8, .5, 2600, .6, .8, 1.6)
    m.put(c("creak_b", 0, .7, .4, low=1500), 17, -10, .5); breath(10, 23.4, -9, 250, 1200)
    boom(24, 1, (82, 46), 1., (("bowl_low", 0, W(r=1.42, d=4, low=3500)), ("bowl_high", 1, W(r=.327, d=4, low=4500)), ("drop", 1, W(r=.42))), .35, thud=-9, wet=.65)
    bed("rain", 25, 56, -12, .3, .6, high=900, low=4000); [m.put(tone("glass_b", 440 * SCALE["open"][::-1][i % 5] * (2 if i % 3 == 0 else 1), d=1.4, low=5500, a=.015), 26 + 2.1 * i, -7 - .25 * i, .9) for i in range(13)]      # slow threads
    [m.put(tone("bowl_high", 440 * q, d=2.2, low=4500), 36 + 6 * i, -8 - .6 * i, .8) for i, q in enumerate((1.5, 1.25, 2, 1.5))]; [m.put(c("sword_ring", 0, .6, 1.2 + .1 * i, low=5000, a=.02), 38 + 6 * i, -15, .9) for i in range(4)]      # gold seams close
@move("cave", 1.4, (22,), "Ground splits, stars shine out")
def hollow_crack_of_stars():
    star(0, 330, -8, 2); crust(.6, -9, .7, 1); rumble(0, 60, -1, .35, .6); [crust(2 + 2.6 * i, -8 + 1 * i, .6 - .03 * i, i, 3000) for i in range(7)]; bed("grind", 3, 21, -4, .9, .45, low=1500); breath(8, 21.4, -4, 90, 700); m.put(c("creak_a", 0, 1.2, .3, low=1200), 8, -7, .5)
    boom(22, 6, (78, 24), 1.8, (("thunder_b", 1, W(d=2, r=.6, low=3500)), ("collapse", 1, W(s=0, d=2, r=.6, low=2800)), ("ice_break", 2, W(r=.42)), ("brick", 1, W(r=.45))), .08, wet=.45)
    [m.strike(c(("ice_break", "brick", "tree_hit")[i % 3], 0, .8, .55 + .03 * i, low=3000), 24 + 1.5 * i, -2 - .8 * i, .4) for i in range(6)]      # the lane opens away from her
    voices(24, 58, -1, .3, A * 2, 3000, (1, 1.25, 1.5, 2)); bed("stream", 24, 54, -7, .3, .5, low=2500); beat("glass_rub", 24, 52, -8, 2.2, .6, 3000, .3, .7); shimmer(440, 26, 50, 18, -9, "light", .9, 0)
    [m.strike(c(("thump_a", "door", "thump_b")[i % 3], 0, .8, .52, low=1500), 48 + 2.4 * i, -4 - .6 * i, .5) for i in range(6)]      # slab after slab falls shut

# ---- World-Tree Guardian: bark, slow creaks, leaves, clear water, the voices of the wood
def wood(t, db, r=.55, k=0, d=.9, low=3200, wet=.4): m.put(c(("creak_a", "creak_c", "creak_b")[k % 3], (.1, .25, 0)[k % 3], d, r, low=low), t, db, wet)
def root(t, db, r=.6, k=0): m.strike(c(("slide", "brick", "splinter", "coal")[k % 4], 0, .7, r, low=2600), t, db, .35); m.strike(c("thump_b", r=r, low=1200), t, db - 1, .3)
def leaf(t, db, r=.85, k=0, d=.9): m.put(c("foliage", .2 + .7 * (k % 4), d, r, low=6500), t - 1.5, db, .45)
def grove(t0, t1, db, peak=.5): voices(t0, t1, db, peak, A, 2200); hum(A, t0, t1, db - 3, "bowl_low", peak, (1, 1.5), low=1600)
def sap(t, db, qs=(1, 1.25, 1.5, 2), dt=1.6, hz=440., what="glass_b"): notes_(what, hz, qs, t, dt, db, .4, 1.4, 5000, .85)
@move("open", .9, (14,), "Root fist punches")
def wtree_elderroot_fist():
    rumble(0, 14, -3, .7); [root(.8 + 2 * i, -5 + .4 * i, .55 + .05 * i, i) for i in range(4)]; wood(2, -2, .5, 0, 1.); wood(6, -2, .42, 1, .8); m.put(c("rope_slide", 0, .7, .5, low=2000), 7, -7, .3)      # it twists together, then draws back
    air(12.8, 0, 160, 900, 7, .85); boom(14, 4, (98, 30), 1., (("tree_hit", 3, W(r=.6, low=3500)), ("arrow_wood", 1, W(r=.5)), ("splinter", 1, W(r=.7, d=1., low=4000)), ("thump_a", 2, W(r=.5))), .12)
    grains("splinter stones arrow_wood", 16, 28, 10, -7, (.6, 1.), .7, low=3500); [root(18 + 2.4 * i, -8 - i, .65, i + 1) for i in range(4)]; wood(25, -8, .45, 2, .9); leaf(30, -11)
@move("hall", 1., (16,), "Roots weave a cage")
def wtree_rootbound_hold():
    rumble(0, 18, -4, .7); [root(1 + 1.8 * i, -7 + .4 * i, .55 + .04 * (i % 4), i) for i in range(7)]; [wood(1.5 + 3 * i, -5 + .5 * i, .5 + .06 * i, i, .8) for i in range(4)]; bed("wicker", 3, 16, -6, .8, .6, low=2500)
    boom(16, 3, (88, 36), .9, (("tree_hit", 1, W(r=.7, low=2800)), ("barn_door", 1, W(r=.55, d=1., low=2600)), ("arrow_wood", 1, W(r=.45))), .2)
    for i, t in enumerate((25, 34)): m.put(c("rope_slide", .1, .8, .45, low=1800), t - 2, -4, .4); wood(t - 2, -2 - i, .4 - .03 * i, i, .9, 2400); m.strike(c("arrow_wood", r=.42, low=2200), t + 2, -3 - i, .4)      # tighter, twice
    bed("wicker", 20, 46, -9, .4, .5, low=2000); grove(18, 58, -10, .5); [leaf(44 + 3 * i, -9 - i, 1.1, i, .5) for i in range(3)]; sap(44, -12, (1, 1.5, 1.25))
@move("open", 1., (14,), "Mantle of moss shakes")
def wtree_moss_mantle():
    bed("leaves", 0, 13, -4, .7, .5, low=2200); bed("grass", 0, 14, -5, .7, .8, low=3000); [m.strike(c("blop", 0, .4, 1. + .15 * i, low=2500), 2 + 2 * i, -10, .5) for i in range(5)]; wood(3, -7, .5, 1); [m.strike(c("arrow_wood", r=.55, low=2000), t, -5, .4) for t in (6, 9)]; breath(6, 13, -9, 130, 500)      # mushrooms pop, the bark plates sit
    boom(14, 1, (88, 42), .8, (("wing_a", 3, W(r=.5, low=2800)), ("cloth", 2, W(r=.42, low=2500)), ("foliage", 2, W(s=1.7, d=.8, r=.7)), ("tree_hit", -3, W(r=.7, low=1800))), .25)
    [m.strike(c("cloth", r=.5 + .06 * i, low=2500), 16.4 + 1.7 * i, -4 - 1.5 * i, .4) for i in range(3)]; air(19, -4, 900, 250, 12, .25, "grass"); grains("drop rain_drops", 17, 32, 9, -10, (.7, 1.2), .7, .6, 4000, .3); bed("grass", 16, 48, -10, .3, .7, low=2500); grove(12, 54, -8, .4); sap(26, -12, (1.5, 1.25, 1), 4)
@move("vault", 1.1, (20,), "Sapling blossoms")
def wtree_saplings_gift():
    m.strike(c("coal", 0, .5, .8, low=2500), .6, -6); [wood(1.5 + 4 * i, -7 + i, .95 - .15 * i, i, .6) for i in range(4)]; [leaf(6 + 4 * i, -8 + i, 1.2 - .1 * i, i, .6) for i in range(4)]; grove(0, 56, -5, .45); breath(6, 19.4, -9, 250, 1000); [m.put(tone("bowl_high", A * 2 * q, d=1.8, low=4500), 4 + 5 * i, -8, .8) for i, q in enumerate((1, 1.25, 1.5))]      # three stages, each a tone up
    boom(20, 1, (84, 46), .9, (("foliage", 3, W(s=1.5, d=1.1, r=.85)), ("bowl_high", 1, W(r=.437, d=3, low=4500)), ("bowl_low", -2, W(r=1.42, d=3)), ("wing_a", 0, W(r=.7, low=3000))), .35, thud=-8, wet=.55)
    [(m.strike(c("arrow_wood", 0, .3, .8 + .06 * i, low=2200), t, -8, .5), m.put(tone("bowl_high", 440 * (1, 1.25, 1.5, 2)[i], d=1.8, low=4500), t + .3, -5 - .5 * i, .9), m.put(c("blop", 0, .4, .8, low=2500), t + 2, -11, .7)) for i, t in enumerate((26, 30, 34, 38))]      # apples drop and open
    bed("foliage", 22, 52, -12, .4, .8, low=4000); shimmer(880, 28, 52, 10, -14, "light", .8, 0)
@move("hall", 1.1, (18,), "Year rings turn and lock")
def wtree_year_ring_wall():
    [(m.strike(c("tree_hit", r=.6 + .04 * i, low=2200), t, -3 + .5 * i, .4), root(t + .4, -8, .6, i)) for i, t in enumerate((1.6, 5.4, 9))]; bed("grind", 1, 17, -8, .7, .7, low=1800); bed("barn_door", 6, 17.4, -5, .8, .5, low=2000)
    [m.strike(c("ratchet", .08 * i, .12, .6 + .03 * i, low=2600), 9.6 + .95 * i, -7 + .4 * i, .4) for i in range(8)]; hum(A, 0, 62, -7, "bowl_low", .35, (1, 1.5, 2), low=1800)
    boom(18, 4, (86, 34), 1., (("barn_door", 2, W(r=.5, d=1., low=3000)), ("tree_hit", 2, W(r=.5, low=3000)), ("arrow_wood", 2, W(r=.42)), ("bell", -6, W(d=2.5, r=.38, low=1800))), .12)
    air(21, -3, 700, 160, 11, .2); [(m.strike(c("arrow_wood", r=.5 + .06 * (i % 2), low=2500), t, -3 - 1.1 * i, .4), wood(t - 1.5, -8 - i, .45, i, .5)) for i, t in enumerate((28, 36, 44))]; grove(18, 64, -7, .35); notes_("bowl_high", 220, (1, 1.25, 1.5, 2), 22, 4, -10)
@move("open", 1., (16,), "River blade cuts the line")
def wtree_river_cleave():
    bed("stream", 0, 16, 0, .85, .9, low=5000); m.strike(c("tree_hit", r=.8, low=1800), 1, -7); wood(2, -9, .6, 1, .6); breath(4, 15.4, -5, 200, 1300, "stream"); [m.put(c("blop", 0, .5, .7 + .1 * i, low=2800), 3 + 3 * i, -8, .5) for i in range(4)]; hum(A * 2, 0, 40, -10, "bowl_sing", .4, (1, 1.5), low=2400)
    boom(16, 2, (100, 38), .8, (("splash_big", 4, W(r=.75, d=1.8, low=5000)), ("sword_slide", 0, W(r=.6, d=.7, low=4500)), ("swing_b", 2, W(r=.55))), .15); air(19.5, 2, 1700, 350, 13, .25, "stream", .35, 1.8)
    m.strike(c("splash", r=.8, low=4500), 22, -3, .4); [m.strike(c("splash_s", 0, .6, 1.2 + .15 * i, low=4500), 24.5 + 3 * i, -7, .5) for i in range(2)]; bed("stream", 18, 46, -3, .2, .8, low=4000); grains("stones", 26, 40, 6, -11, (.9, 1.3), .8, low=3000, d=.2); bed("grass", 28, 48, -11, .5, .9, low=3000); sap(28, -12, (2, 1.5, 1.25, 1), 2.6)
@move("open", .8, (14, 18, 22, 26), "Wood slices skip and cut")
def wtree_skipping_slice():
    wood(0, -5, .9, 2, .6); [m.strike(c("arrow_wood", 0, .3, .8 + .06 * i, low=3500), 1.4 + 1.6 * i, -5, .3) for i in range(4)]; beat("swing_slow", 4, 26, -3, 7, 1.1, 3500, .6, .3, 10); hum(A * 2, 0, 34, -11, "bowl_sing", .4, (1, 1.5), low=2000)
    [(m.put(tone("bowl_high", 440 * (1, 1.25, 1.5, 2)[i], d=1.1, low=4500), 7 + 1.6 * i, -8, .8), m.strike(c("drop", r=.5 + .05 * i, low=3000), 7 + 1.6 * i, -7, .5)) for i in range(4)]      # each skip a ring
    for i, t in enumerate((14, 18, 22, 26)): air(t - .5, -5, 500, 1700, 3.5, .8); boom(t, .8 - .4 * i, (118 - 3 * i, 52), .4, (("arrow_wood", 3, W(r=.75 + .06 * i)), ("splinter", 1, W(s=.3 * i, d=.45, r=1.05, low=4500)), ("swing_a", -1, W(r=.9))), .3, thud=-4); i < 3 and m.put(tone("bowl_high", 550 * (1, 1.2, 1.36)[i], d=.8, low=4500), t + 1.8, -10, .8)
    grains("arrow_wood splinter", 29, 38, 5, -11, (.8, 1.2), .8, low=3500, d=.25); leaf(33, -11)
@move("open", 1.1, (24,), "Old trunk is felled")
def wtree_felling_blow():
    m.strike(c("tree_hit", r=.75, low=2500), 1, -5); [m.strike(c("arrow_wood", r=.6 + .05 * i, low=3000), 3.4 + 2.3 * i, -4, .4) for i in range(2)]; wood(5, -4, .42, 0, 1.); wood(10, -2, .36, 1, 1.); wood(16, 0, .5, 0, .7, 3500); m.put(c("splinter", 0, 1., .7, low=3500), 15, -4, .4)      # notch, the slow tipping
    breath(12, 23.4, -2, 140, 900, "wind", 2.4); leaf(20, -4, .9, 1); air(22.8, -1, 200, 900, 8, .88, "foliage")
    boom(24, 6, (76, 26), 1.5, (("tree_hit", 4, W(r=.5, low=3200)), ("collapse", 0, W(s=0, d=1.6, r=.8, low=3500)), ("thump_a", 3, W(r=.45)), ("splinter", 1, W(r=.7, low=3500))), .08)
    m.strike(c("thump_b", r=.55, low=1500), 29, -3, .4); rumble(24, 40, -4, .2); [leaf(30 + 4 * i, -4 - 1.5 * i, .85 + .05 * i, i, .9) for i in range(5)]; grains("splinter arrow_wood stones", 28, 44, 9, -9, (.6, 1.), .7, low=3000); grove(26, 58, -10, .4)
@move("cave", 1., (18,), "Roots crawl and drag")
def wtree_root_drag():
    bed("grind", 0, 17, -4, .7, .6, low=1500); bed("wicker", 0, 18, -4, .7, .5, low=2000); [root(1 + 2.1 * i, -7 + .5 * i, .6, i) for i in range(7)]; m.put(c("rope_slide", 0, 1.2, .45, low=1800), 5, -4, .3); rumble(0, 48, -5, .5)
    boom(18, 3, (94, 34), .9, (("tree_hit", 1, W(r=.65, low=2800)), ("bow_a", 2, W(r=.4)), ("rope_slide", 0, W(r=.6, d=.8, low=2500)), ("splinter", 1, W(r=.75, d=.8, low=3500))), .15)
    [(m.put(c("slide", .1, .9, .45 + .03 * i, low=1800), t, -1 - .4 * i, .3), wood(t - .5, -3 - .5 * i, .4 + .03 * i, i, .7), grains("stones coal", t, t + 4, 2, -8, (.6, .9), low=2200)) for i, t in enumerate((21, 26.5, 32))]      # three heaves, furrows
    m.strike(c("tree_hit", r=.7, low=1800), 40, -5, .4); grove(18, 56, -11, .5); grains("coal stones", 42, 54, 5, -12, (.6, .9), .8, low=2000)
@move("vault", 1.2, (18,), "Roof of leaves opens")
def wtree_canopy_rest():
    wood(0, -5, .42, 0, 1.); wood(7, -5, .5, 1, .8); [leaf(4 + 3.4 * i, -7 + i, .8 + .05 * i, i) for i in range(4)]; grove(0, 66, -3, .4); breath(4, 17.4, -8, 160, 700, "foliage")
    boom(18, 1, (78, 42), 1.1, (("foliage", 4, W(s=1.5, d=1.6, r=.7)), ("wing_a", 1, W(r=.45, low=2500)), ("bowl_low", -2, W(r=.71, d=4)), ("bowl_high", -3, W(r=.327, d=4, low=4000))), .35, thud=-6, wet=.5)
    beat("foliage", 20, 60, -6, .7, .75, 4500, .4, .5); [m.put(c("wicker", .6 * i, .8, .8, low=2400), 27 + 11 * i, -10, .5) for i in range(3)]      # the swing seat
    [m.put(rate(c("hinge", .3, .25, 1.6, low=5000), 1.6 + .2 * (i % 2)), t, -17, .9) for i, t in enumerate((31, 32.4, 45))]; sap(26, -9, (1, 1.25, 1.5, 2, 1.5, 1.25), 5, 440, "bowl_high"); shimmer(880, 26, 60, 9, -14, "light", .9, 0)
@move("cave", 1.4, (28,), "Old growth closes round")
def wtree_grove_without_axes():
    m.strike(c("arrow_wood", r=.6, low=2500), .2, -8, .5); rumble(0, 34, -2, .7, .6); grove(0, 90, -7, .4)
    for i in range(7): t = 2 + 3.4 * i; root(t, -5 + .4 * i, .5 + .02 * (i % 3), i); wood(t + .5, -4 + .4 * i, (.34, .5, .4, .62, .36, .46, .3)[i], i, .9, 2800); leaf(t + 2.6, -7 + .4 * i, .7 + .05 * (i * 2 % 5), i)      # seven old trees, each with its own voice
    breath(12, 27, -4, 120, 600, "foliage", 2.); boom(28, 7, (68, 25), 1.9, (("tree_hit", 3, W(r=.42, low=2500)), ("door", 1, W(r=.42, low=1800)), ("foliage", 3, W(s=1.4, d=1.6, r=.6)), ("gong", -5, W(r=.53, d=2.2, low=1400))), .12, wet=.5)
    bed("grass", 30, 84, -13, .4, .6, low=2000); [(m.strike(c("iron_bar", 0, .5, .45 + .04 * i, low=1800), t, -11 - i, .7), m.put(c("coal", 0, .7, .5, low=1800), t + .8, -11 - i, .6)) for i, t in enumerate((38, 46, 53))]      # the axes rust away
    [wood(t, -12 - i, .3 + .04 * i, i, .9, 1800, .6) for i, t in enumerate((41, 56, 70))]; beat("foliage", 36, 84, -14, .45, .6, 3500, .4, .6); bed("wind_howl", 32, 82, -14, .5, .5, low=800); sap(50, -13, (1.5, 1.25, 1, .75), 7, 440, "bowl_high")
    [leaf(36 + 9 * i, -8 - .6 * i, .8, i, 1.2) for i in range(5)]
@move("open", .9, (8,), "Stag of living wood charges")
def wtree_antler_charge():
    wood(0, -2, .7, 0, .5, 3500); root(1, -4, .7, 1); m.put(c("tiger", .1, .5, .6, low=1300), 1, -5, .5); m.put(c("gallop", .1, .4, .9, low=2000), 1.5, 0, .3); air(6.8, 0, 200, 1200, 8, .8); leaf(5, -5, 1.1, 1, .5)
    boom(8, 3, (100, 34), .9, (("tree_hit", 3, W(r=.65, low=3500)), ("arrow_wood", 2, W(r=.5)), ("splinter", 1, W(r=.8, d=.9, low=4000)), ("foliage", 0, W(s=1.6, d=.6, r=.9))), .15)
    m.put(c("gallop", .2, 1.5, .8, low=1800) * np.linspace(1, .3, len(c("gallop", .2, 1.5, .8))), 10, 0, .35); [root(11 + 4 * i, -4 - 1.5 * i, .75, i + 1) for i in range(3)]; air(14, -3, 1100, 250, 14, .25, "foliage"); [m.strike(c("blop", 0, .4, .7, low=1800), 14 + 4 * i, -10 - i, .5) for i in range(4)]      # moss in the hoof prints
    grove(8, 38, -10, .35); leaf(30, -10); wood(27, -11, .5, 1)
@move("open", 1., (18,), "Heavy bough breaks and falls")
def wtree_falling_bough():
    bed("foliage", 0, 9, -8, .6, .7, low=4000); wood(.5, -3, .5, 0, .8); m.strike(c("tree_fall", .55, .8, .9, low=4500), 6, 0, .5); m.strike(c("splinter", 0, .6, .8, low=4500), 6.2, -1, .4)      # the crack above
    air(11, -5, 250, 700, 5, .5); air(16.8, 0, 300, 1100, 9, .85, "foliage"); air(17, -3, 900, 250, 8, .85); boom(18, 5, (90, 29), 1.2, (("tree_hit", 4, W(r=.55, low=3500)), ("splinter", 2, W(r=.75, d=1.4, low=4000)), ("thump_a", 2, W(r=.5)), ("foliage", 1, W(s=1.5, d=.9, r=.8))), .1)
    m.strike(c("tree_hit", r=.8, low=2500), 24, -4, .4); m.strike(c("arrow_wood", r=.6), 27, -6, .4); [leaf(24 + 3.6 * i, -5 - 1.3 * i, .95, i, .8) for i in range(5)]; grains("splinter arrow_wood", 21, 34, 9, -9, (.7, 1.1), .7, low=3500); [m.put(rate(c("satin", .3 + .6 * i, .3, low=4000), 1.3), 30 + 2 * i, -13, .6) for i in range(3)]
@move("open", .8, (16, 20, 24, 28), "Thorns shoot out")
def wtree_thornwood_volley():
    for i in range(4): t = .6 + 2.7 * i; wood(t, -4, .8 + .1 * i, i, .4, 3500); m.put(c("sword_draw", .1, .35, .55 + .05 * i, low=2600), t + .8, -7, .3); m.strike(c("arrow_wood", 0, .3, .6, low=2000), t + 2, -8, .3)      # four slits, four thorns
    m.put(c("creak_c", .1, .7, .85, low=3500), 11.5, -6, .3); breath(8, 15.4, -9, 250, 1200)
    for i, t in enumerate((16, 20, 24, 28)): m.put(c("bow_b", 0, .3, .75 + .05 * i, low=4500), t - 2.3, -5, .3); m.put(c("arrow_b", r=.75 + .05 * i), t - 1.4, -4, .3); boom(t, 1.2 - .3 * i, (116 - 5 * i, 46), .45, (("arrow_wood", 4, W(r=.65 + .05 * i)), ("splinter", 0, W(s=.25 * i, d=.4, r=.9, low=4000)), ("thump_b", -1, W(r=.75, low=2000))), .25); wood(t + 1.6, -10, .95 + .06 * i, i + 1, .35, 3500)      # out of every hit a twig
    grains("creak_b leaves arrow_wood", 31, 44, 7, -11, (.9, 1.3), .8, low=3500, d=.25); hum(A, 0, 44, -11, "bowl_low", .5, (1, 1.2), low=1400)
@move("vault", 1.2, (20,), "Waterfalls swell and wash the wounds")
def wtree_shoulder_falls():
    bed("grind", 0, 9, -9, .4, .6, low=1500); m.strike(c("thump_a", r=.6, low=1500), 2, -7); bed("stream", 0, 64, -2, .35, .8, low=4500); breath(4, 19, -5, 220, 1400, "stream", 2.); grove(0, 66, -5, .45); [m.put(tone("cave_drop", 880 * q, d=.8), 4 + 4 * i, -9, .9) for i, q in enumerate((1, 1.25, 1.5))]
    boom(20, 1, (78, 42), 1., (("splash_big", 3, W(r=.62, d=2, low=4000)), ("bowl_low", -2, W(r=1.42, d=3.5)), ("splash", 0, W(r=.6, low=3500))), .3, thud=-7, wet=.5)
    bed("splash_big", 22, 40, -8, .3, .5, low=2500); [m.strike(c("splash_s", 0, .8, .8 + .07 * i, low=3500), 25 + 3.4 * i, -6 - .6 * i, .5) for i in range(4)]      # step by step down the rock
    [m.put(rate(c("blop_b", 0, .7, low=3000), .7 + .08 * i), 38 + 3 * i, -9 - .4 * i, .7) for i in range(4)]; sap(30, -7, (1, 1.25, 1.5, 2, 2.5, 2), 4, 440, "bowl_high"); shimmer(880, 34, 60, 9, -14, "light", .8, 0)
@move("cave", 1.1, (22,), "Angry seed bursts open")
def wtree_grudge_seed():
    air(1.2, -6, 500, 200, 3, .7); m.strike(c("tree_hit", 0, .8, .9, low=2200), 2.6, -2, .4); [m.strike(c("coal", 0, .4, .7 + .06 * i, low=2200), 5 + 2 * i, -7, .3) for i in range(3)]      # it digs itself in
    growl_ = c("tiger", .1, 1., .38, low=900, a=.05); m.put(growl_ * curve(len(growl_), (0, 0), (.5, 1), (1, 0)), 7, -4, .5); [m.strike(lp(c("thump_b", r=.55), 600), t, -5 + i, .3) for i, t in enumerate((11, 14.5, 17.3, 19.5))]; m.put(c("creak_a", .1, .7, .4, low=2000), 14, -4, .4); hum(A, 2, 54, -7, "bowl_low", .4, (1, 1.0667), low=1100)      # it swells
    boom(22, 3, (92, 34), .9, (("splinter", 3, W(r=.6, d=1., low=3500)), ("tree_hit", 1, W(r=.7, low=2800)), ("blop", 1, W(r=.42, low=1800)), ("ice_crack", 0, W(r=.5, low=3000))), .12)
    [(wood(24 + 2.6 * i, -6 - .5 * i, .7 + .08 * (i % 3), i, .6), m.put(c("leaves", .4 * i, .5, .7, low=3000), 24.6 + 2.6 * i, -7 - .5 * i, .4)) for i in range(6)]; bed("wicker", 24, 46, -8, .5, .6, low=2200); air(42, -8, 200, 500, 20, .4, "steam"); voices(24, 58, -9, .5, 103.8, 1100, (1, 1.0667, 1.5)); [m.put(c("blop_b", 0, .5, .5, low=1200), 38 + 5 * i, -12, .7) for i in range(3)]
@move("cave", 1.3, (28,), "Taproot drives up from below")
def wtree_taproot_eruption():
    bowl(110, .2, -5, 3); [m.put(c("slide", 0, .5, .6 + .05 * i, low=2200), .6 + 2 * i, -9, .4) for i in range(5)]; rumble(2, 34, 0, .8, .6); bed("grind", 6, 28, -2, .9, .45, low=1500); beat("grind", 10, 28, -4, 2, .6, 1800, .9, .3, 6); [root(12 + 2.6 * i, -7 + .9 * i, .6 - .02 * i, i) for i in range(6)]; wood(14, -3, .32, 0, 1., 1800); breath(12, 27, -4, 80, 500)      # the drill comes nearer
    boom(28, 6, (72, 23), 1.9, (("tree_hit", 4, W(r=.42, low=2800)), ("collapse", 2, W(s=0, d=2.2, r=.65, low=3000)), ("splinter", 2, W(r=.55, low=3500)), ("thump_a", 2, W(r=.42)), ("stones", 0, W(d=2, r=.65))), .08)
    [(m.strike(c("tree_hit", r=.62 + .05 * (i * 2 % 5), low=2600), 31 + 2 * i, -1 - .8 * i, .4), root(31.4 + 2 * i, -5 - .8 * i, .6, i)) for i in range(6)]      # six more
    [m.strike(c(("brick", "thump_b", "stones")[i % 3], 0, .7, .55, low=2000), 45 + 2.4 * i, -5 - i, .4) for i in range(5)]; grove(28, 78, -8, .5); bed("grind", 58, 78, -8, .4, .42, low=1200); [wood(56 + 7 * i, -8 - i, .34, i, .9, 1800) for i in range(3)]
@move("open", 1.5, (34,), "A whole tree comes down")
def wtree_crownfall():
    bowl(110, .2, -5, 3); rumble(0, 34, -4, .5); [root(1.5 + 2.4 * i, -7, .55, i) for i in range(4)]; wood(3, -6, .34, 1, .9, 2000); bed("foliage", 4, 34, -8, .8, .6, low=3500); wood(11, -3, .3, 0, 1.1, 2200); wood(18, -1, .42, 0, .8, 3000)
    m.strike(c("splinter", 0, 1., .55, low=3500), 22, -1, .5); m.strike(c("tree_fall", .5, 1.2, .7, low=3500), 22.4, -1, .5); breath(20, 33.2, 0, 130, 1100, "foliage", 2.6, 1.8); breath(21, 33.2, -3, 90, 600, "wind", 2.4)      # it breaks at the foot, and falls
    boom(34, 7, (64, 22), 2.2, (("tree_hit", 4, W(r=.4, low=2600)), ("collapse", 3, W(s=0, d=3.2, r=.6, low=3000)), ("thump_a", 3, W(r=.4)), ("foliage", 2, W(s=1.3, d=2, r=.6))), .06, wet=.45)
    m.strike(c("collapse", 1.5, 2., .7, low=2500), 40, -3, .4); m.strike(c("thump_b", r=.45, low=1000), 42, -3, .4); rumble(34, 60, -3, .2, .5); [leaf(40 + 5 * i, -3 - 1.2 * i, .75 + .04 * i, i, 1.2) for i in range(7)]; grains("splinter arrow_wood stones", 38, 62, 13, -9, (.55, .9), .7, low=2800); grove(40, 90, -7, .5); sap(60, -12, (1.5, 1.25, 1, .75), 5, 440, "bowl_high")
@move("open", 1.3, (26,), "Flood of ages breaks out")
def wtree_flood_of_ages():
    bowl(110, .2, -5, 3); wood(2, -4, .35, 0, .9, 2200); [m.strike(c("tree_hit", r=.6, low=1500), 6 + 5 * i, -6 + i, .4) for i in range(4)]; bed("stream", 0, 28, -3, .9, .55, low=3000); rumble(4, 60, -1, .5, .6); breath(6, 25.2, 0, 90, 900, "stream", 2.2); m.put(c("splinter", 0, .8, .6, low=2800), 20, -5, .4)      # the wood holds, and gives
    boom(26, 6, (72, 24), 2., (("splash_big", 5, W(r=.5, d=3, low=4000)), ("collapse", 0, W(s=0, d=2, r=.6, low=2200)), ("tree_hit", 1, W(r=.45, low=2200)), ("splash", 2, W(r=.45, low=3500))), .1, wet=.4)
    bed("splash_big", 26, 58, 0, .25, .45, low=2800); bed("stream", 26, 76, 0, .2, .6, low=3500); air(34, 0, 1200, 160, 30, .2, "stream", .35, 2.); beat("boil", 28, 60, -6, 1.6, .5, 1800, .3, .3)
    for i, (t, n, r) in enumerate(((33, "barn_door", .5), (38, "brick", .42), (43, "tree_hit", .7), (48, "slide", .5))): m.strike(c(n, 0, 1., r, low=2400), t, -2 - i, .4); m.strike(c("splash", r=.65 + .06 * i, low=3500), t + 1.2, -4 - i, .4)      # longboat, idol, trunk, column
    [m.put(c("blop", 0, .7, .5 + .06 * i, low=1800), 60 + 4 * i, -8 - i, .6) for i in range(4)]; grove(40, 82, -10, .5); bed("grass", 58, 80, -11, .5, .8, low=2800)
@move("vault", 1.4, (24,), "First rain falls")
def wtree_first_rain():
    bowl(110, .2, -5, 3); bowl(165, 5, -7, 3); wood(1, -9, .55, 1, .8); bed("stream", 2, 23, -8, .8, 1.1, low=3500); [m.put(tone("cave_drop", 660 * q, d=.9), 4 + 3.4 * i, -8 + .3 * i, .9) for i, q in enumerate((1, 1.125, 1.25, 1.5, 1.667))]; voices(0, 84, -4, .5, 165, 2600, (1, 1.333, 2)); m.put(c("creak_c", .3, .6, .6, low=1800), 18, -10, .5)      # the leaf fills, higher and higher
    boom(24, 1, (80, 44), 1., (("splash", 2, W(r=.55, low=3500)), ("drop", 3, W(r=.38)), ("bowl_low", 0, W(r=1.42, d=4)), ("bowl_high", -1, W(r=.327, d=4, low=4500))), .35, thud=-8, wet=.6)
    bed("rain_drops", 25, 76, -6, .3, .7, low=3500); bed("rain", 26, 74, -12, .4, .7, low=3000); [(m.strike(c("drop", r=.42 + .05 * (i * 3 % 5), low=3500), 28 + 3.6 * i, -5 - .3 * i, .8), m.put(tone("bowl_high", 440 * (1, 1.5, 1.25, 2, 1.667, 1.5, 2.5, 2, 1.25, 1.5, 1)[i], d=1.8, low=4500), 28.4 + 3.6 * i, -8 - .2 * i, .9)) for i in range(11)]      # big slow drops
    [m.put(c("blop_b", 0, .4, 1. + .1 * i, low=3000), 36 + 7 * i, -12, .7) for i in range(5)]; [leaf(40 + 11 * i, -13, 1.1, i, .6) for i in range(3)]; hum(330, 52, 88, -10, "glass_rub", .5, (1, 1.25, 1.5), low=3000)      # the rainbow
@move("vault", 1.4, (26,), "Ring of the hardest winter rises")
def wtree_ring_of_winter():
    bowl(110, .2, -5, 3); bed("grind", 1, 26, -4, .8, .5, low=1500); wood(4, -4, .32, 0, 1., 2200); wood(14, -4, .38, 1, .9, 2200); rumble(0, 28, -5, .8); breath(4, 25, -2, 250, 1100, "wind_howl", 1.8); grains("ice_crack ice_rock", 8, 25, 9, -9, (.6, .9), 1.4, low=3500, swell=4)
    boom(26, 5, (76, 28), 1.6, (("ice_break", 4, W(r=.5)), ("tree_hit", 1, W(r=.5, low=2500)), ("ice_lake", 1, W(d=2, r=.55, low=4000)), ("bell", -6, W(r=.38, d=4, low=2000))), .12, wet=.5)
    bed("wind_howl", 26, 78, -3, .25, .8, low=2200); voices(26, 84, -8, .4, A, 1800, (1, 1.2, 1.5)); [(m.put(tone("glass_a", 660 * (1, 1.2, 1.5, 1.8, 1.5, 1.2, 1)[i], d=1.1, low=4500), 31 + 3.5 * i, -9 - .3 * i, .9), m.strike(c("ice_crack", 0, .4, .8 + .05 * i, low=3500), 30.6 + 3.5 * i, -7 - .4 * i, .6)) for i in range(7)]      # icicles grow inward
    [(m.strike(c("ice_lake", .8 * i, .8, .65, low=3000), 62 + 4 * i, -4 - i, .6)) for i in range(3)]; [m.put(tone("cave_drop", 880 * q, d=.8), 70 + 3.5 * i, -11, .9) for i, q in enumerate((1.5, 1.25, 1, 1.25))]; bed("stream", 68, 90, -13, .5, 1., low=3000)      # it cracks and thaws

# ---- Eclipse Queen: moons, old gold, black sun, the dark chord on E
E2 = 82.4; E4 = 329.6
def moon(t, hz, db, d=2.4, wet=.8): m.strike(tone("bowl_high", hz, d=d, low=4800), t, db, wet)
def gold(t, db, r=.6, k=0, low=4500): m.strike(c(("sword_ring", "iron_bar", "gate", "metal_b")[k % 4], 0, .9, r, low=low), t, db, .5)
def dusk(t0, t1, db, peak=.6): hum(E2, t0, t1, db, "bowl_low", peak, (1, 1.0667, 1.5), low=1500); voices(t0, t1, db - 1, peak, E2, 1500, (1, 1.5))
@move("vault", 1.1, (20,), "Crescent moon fills and drops")
def totality_falling_phase():
    dusk(0, 46, -8, .4); m.put(c("sword_slide", .1, 1., .45, low=4000), 0, -5, .6); [moon(1 + 4 * i, E4 * (1, 1.2, 1.5, 2)[i], -7 + .4 * i) for i in range(4)]; bed("grind", 2, 15, -9, .6, .45, low=1200)      # crescent, half, full: the shadow slides off
    air(18.8, 0, 1300, 220, 9, .85); boom(20, 4, (90, 30), 1.1, (("ice_break", 3, W(r=.5)), ("brick", 2, W(r=.5)), ("bowl_high", -1, W(r=.327, d=3, low=4500)), ("shatter", -2, W(r=.55, low=4500))), .12)
    [m.strike(c(("ice_rock", "brick", "ice_break")[i % 3], 0, .7, .6 + .05 * i, low=3500), 23 + 2 * i, -3 - i, .45) for i in range(6)]; bed("coal", 24, 40, -12, .3, .5, low=1500); moon(30, E4, -10); moon(35, E4 * .75, -11)
@move("vault", 1.2, (20,), "Dial shadow stops at noon")
def totality_shadow_dial():
    gold(.6, -3, .42, 1, 3000); m.strike(c("gate", 0, 1., .5, low=2200), .8, -5, .5); m.put(c("sword_draw", 0, .9, .5, low=3500), 3, -6, .5); dusk(0, 58, -7, .4); beat("swing_slow", 4, 19.4, -3, 1.4, .7, 2000, .95, .4, 8)
    [(m.strike(c("switch", 0, .2, .8 + .03 * i, low=3000), 4 + 15 * (i / 11) ** .6, -9 + .5 * i, .5), i % 2 or m.put(tone("glass_a", E4 * 2 * SCALE["dark"][i // 2], d=.7, low=4500), 4 + 15 * (i / 11) ** .6, -11 + .4 * i, .8)) for i in range(11)]      # the hours, faster and faster
    boom(20, 4, (80, 30), 1.3, (("bell", 1, W(d=4, r=.564, low=3000)), ("gate", 1, W(r=.45, d=1.6, low=2500)), ("door", 0, W(r=.5, low=1800))), .08, wet=.5)
    [m.strike(c("thump_b", r=.5, low=900), 23 + 1.4 * i, -5 - i, .4) for i in range(4)]; m.strike(c("bell", 0, 3., .564, low=2000), 36, -8, .8); rise_("bowl_low", E2, E2 * .75, 30, 54, -10, (1, 1.5), 1100); m.put(c("creak_a", 0, 1., .35, low=1000), 42, -11, .5)
@move("vault", 1.2, (12,), "Golden sickle moon rings")
def totality_sliver_shield():
    m.put(c("sword_slide", 0, 1.1, .6, low=4500), 0, -2, .5); air(9, -3, 250, 1000, 13, .7); gold(3, -8, .7); moon(4, E4 * 1.5, -9); hum(E4 / 2, 0, 50, -6, "bowl_sing", .4, (1, 1.5, 2), low=2400)
    boom(12, 2, (90, 44), .8, (("gong", 3, W(d=2.2, r=.79, low=3000)), ("sword_ring", 0, W(r=.56, low=4000)), ("bowl_high", -1, W(r=.327, d=4, low=4500))), .25, thud=-5, wet=.55); air(16, -3, 1200, 220, 12, .2)
    voices(12, 50, -5, .4, E4 / 2, 2600, (1, 1.2, 1.5)); notes_("bowl_high", E4, (1, 1.2, 1.5, 2), 20, 3.4, -9, .3, 2.2); shimmer(E4 * 2, 24, 48, 8, -14, "minor", .8, 0)      # moonlight fills the missing part
@move("vault", .9, (8,), "Gate of day, gate of night")
def totality_between_two_lights():
    bed("torch", 0, 9, -3, .6, .9, low=4000); gold(1, -3, .75); hum(E4, 0, 10, -7, "bowl_sing", .6, (1, 1.25, 1.5), low=3500); m.strike(c("fire_whoosh", .1, .6, 1., low=4500), 3, -3, .4); air(7, -1, 300, 1700, 8, .8)
    boom(8, 2, (108, 40), .7, (("swing_b", 3, W(r=.6)), ("wing_a", 1, W(r=.6, low=3500)), ("sword_ring", -1, W(r=.75, low=4500)), ("fire_hit", -1, W(r=.8, d=.6))), .15)
    hum(E4 / 2, 9, 34, -6, "glass_rub", .3, (1, 1.2, 1.5), low=2600); air(13, -3, 1300, 220, 12, .25, "wind_howl", .5); moon(11, E4 * 1.5, -7); moon(14, E4 * 1.2, -8)      # it cools into night
    m.strike(c("gate", 0, 1., .6, low=3000), 18, -3, .5); m.strike(c("door_slam", 0, .8, .6, low=1800), 18, -4, .5); bowl(E2 * 2, 18.4, -8, 2.2); shimmer(E4 * 2, 20, 33, 6, -13, "minor", .8, 0)
@move("open", 1., (14,), "Loop of sun fire cracks")
def totality_corona_lash():
    [(gold(.8 + 1.2 * i, -7 + .3 * i, .9 + .05 * i, 3), m.put(c("sword_slide", .05, .25, .9, low=4500), .5 + 1.2 * i, -11, .4)) for i in range(5)]; bed("stove", 0, 13, -7, .8, .7, low=1500); breath(3, 12.4, -3, 200, 1300, "torch"); air(12, -1, 300, 1700, 9, .8, "torch"); air(12.6, -3, 400, 2000, 7, .85)      # blades open, the loop leaves the ground
    boom(14, 3, (116, 38), .8, (("bow_a", 3, W(r=.6)), ("fire_whoosh", 4, W(r=.75)), ("fire_hit", 2, W(r=.7)), ("thunder_b", -4, W(d=.6, r=1.2, low=4000))), .12)
    [m.strike(c("fire_whoosh", .05, .6, 1.1 - .06 * i, low=4000), 16.6 + 1.7 * i, -4 - 1.1 * i, .35) for i in range(5)]; bed("fire_bush", 15, 40, -4, .2, .8, low=4000); bed("steam", 26, 42, -13, .3, .6, low=2200); dusk(10, 42, -10, .4); grains("crackle", 26, 40, 6, -11, (.8, 1.2), .8, low=4000)
@move("cave", 1.3, (22,), "Sun goes black")
def totality_black_noon():
    gold(.5, -8, .5, 0, 3000); bed("fire_bush", 0, 20, -3, .5, .7, low=3000); hum(E4 / 2, 0, 20.6, -6, "bowl_sing", .4, (1, 1.25, 1.5), low=2400); rise_("bowl_sing", E4, E2, 6, 20.6, -5, (1, 1.5), 1800); breath(6, 20.6, -3, 1100, 90, "torch", 1.8); m.strike(c("thunder_far", 0, 1.4, .7, low=900), 4, -8, .5)      # the light sinks and sinks
    boom(22, 5, (66, 24), 2., (("gong", 1, W(r=.4, d=2.2, low=1200)), ("wing_a", 3, W(r=.36, low=2000)), ("door", 1, W(r=.4, low=1500)), ("fire_whoosh", 0, W(r=.4, low=2000))), .05, wet=.55)
    air(29, 0, 550, 90, 30, .22, "wind", .5, 2.); rumble(22, 46, -3, .2, .55); voices(22, 60, -4, .3, E2, 1200, (1, 1.0667, 1.5)); [m.strike(c("cloth", r=.42, low=1500), 31 + 2.6 * i, -5 - i, .6) for i in range(4)]; gold(44, -12, .4, 0, 2500)      # lids of shadow close
    [moon(3 + 4 * i, E4 * (2, 1.5, 1.2, 1)[i], -9) for i in range(4)]; shimmer(E4 * 2, 26, 50, 9, -11, "dark", .7, 0); m.put(c("sword_slide", .1, 1., .5, low=4000), 25, -7, .7)      # the thin gold edge
@move("vault", .9, (16, 20, 24, 28), "Rosary crystals fly and splinter")
def totality_shard_rosary():
    m.put(c("chain_a", 0, .8, 1.1, low=4500), 0, -8, .4); [(m.strike(c("glass_a", 0, .3, .7 + .04 * (i * 3 % 5), low=4500), .4 + 1.7 * i, -6, .6), m.put(tone("glass_b", E4 * SCALE["minor"][i % 7], d=.8, low=5000), .5 + 1.7 * i, -9, .8)) for i in range(8)]; dusk(0, 44, -9, .4); breath(6, 15.4, -9, 250, 1100)      # bead after bead
    for i, t in enumerate((16, 20, 24, 28)): air(t - 1, -4, 700, 2100, 4, .75); boom(t, .8 - .2 * i, (118 - 4 * i, 48), .45, (("shatter", 2, W(r=.72 + .06 * i, low=5000)), ("glass_a", 1, W(r=.5 + .05 * i, low=5000)), ("arrow_c", 0, W(r=.8)), ("sword_ring", -5, W(r=.9, d=.6, low=4500))), .25, thud=-3); m.put(tone("bowl_high", E4 * (1, 1.2, 1.5, 2)[i], d=1.4, low=4500), t + .3, -6, .8)
    grains("glass_b shatter", 30, 44, 8, -12, (.8, 1.2), .7, .7, 4500, .25); moon(34, E4 * .75, -9); m.put(c("chain_a", .3, .5, .9, low=3500), 40, -14, .5)
@move("cave", 1.1, (20,), "Ebb drags everything together")
def totality_tide_tug():
    dusk(0, 54, -6, .5); air(5, -3, 700, 200, 16, .45, "stream", .5, 1.8); moon(2, E4, -6); moon(9, E4 * 1.2, -7); bed("stream", 0, 20, -7, .5, .5, low=2200); breath(8, 19.2, -3, 900, 130, "stream", 1.8); m.strike(c("thump_b", r=.6, low=1000), 9, -7, .4)      # the sea goes out
    boom(20, 3, (78, 30), 1.2, (("splash_big", 3, W(r=.5, d=2.2, low=2800)), ("bowl_low", 0, W(r=.532, d=4)), ("wing_a", 0, W(r=.42, low=2000))), .2, wet=.5)
    [(m.put(rate(c("splash_big", .3, 1., .6, low=2600), 1)[::-1], t, -2 + .3 * i, .4, "end"), moan(t - 5, -9, 42, 62, .5)) for i, t in enumerate((28, 34, 39))]; grains("stones barn_door wicker", 23, 40, 7, -10, (.7, 1.), low=2500, d=.3)      # fold after fold runs inward
    m.strike(c("splash", r=.5, low=3000), 41, -2, .5); bed("stream", 38, 56, -6, .3, .6, low=2500); [m.put(c("blop", 0, .6, .55, low=1800), 45 + 4 * i, -10, .6) for i in range(2)]; moon(44, E4 * .75, -9)
@move("hall", 1.1, (16,), "Heavy gold snaps shut")
def totality_bracelet_of_dusk():
    gold(.6, -3, .45, 1, 3000); m.put(c("gate", .3, 1.4, .45, low=2000), 1, -6, .4); dusk(0, 58, -7, .4); m.put(c("hinge", 0, 1., .5, low=2000), 5, -3, .4); bed("grind", 3, 15, -9, .8, .6, low=1300); rise_("bowl_sing", E2, E4 / 2, 6, 15.3, -7, (1, 1.5), 2000)
    boom(16, 5, (92, 31), 1., (("gate", 3, W(r=.6, d=1.4, low=3500)), ("iron_bar", 2, W(r=.45, low=3000)), ("sword_ring", 0, W(r=.42, low=3500)), ("breaker", 0, W(r=.5, low=2500))), .1); bowl(E2 * 2, 16.5, -5, 3.4)
    m.strike(c("thump_a", r=.45, low=900), 24, -3, .4); rumble(20, 34, -7, .4)      # its weight
    [m.strike(c("ratchet", .1 * i, .12, .5, low=2200), 31 + 1.3 * i, -7, .5) for i in range(5)]; m.strike(c("breaker_b", 0, .6, .45, low=2200), 39, -3, .5); moon(40, E4 * 1.2, -9, 3.); moon(45, E4, -10, 3.)
@move("open", 1.1, (22,), "Black flower opens and spouts fire")
def totality_sunspot_bloom():
    m.strike(c("coal", 0, .5, .7, low=2500), .2, -8, .4); bed("stove", 0, 21, -4, .8, .55, low=1200); rumble(0, 22, -4, .8); dusk(0, 50, -8, .4); bed("coal", 0, 10, -8, .4, .45, low=1500)
    for i in range(6): t = 5 + 2.5 * i; m.put(c("satin", .3 * i, .5, .5 + .05 * i, low=3000), t - .8, -5 + .4 * i, .4); m.strike(c("fire_whoosh", .08, .5, .7 + .06 * i, low=3000), t, -7 + .5 * i, .35); m.put(tone("bowl_high", E4 / 2 * SCALE["minor"][i], d=1.6, low=3500), t, -9, .7)      # petal by petal
    breath(10, 20.8, -3, 120, 900, "torch", 2.2); boom(22, 5, (92, 27), 1.3, (("fire_hit", 3, W(r=.5, low=4000)), ("fire_whoosh", 4, W(r=.55, low=4000)), ("tree_hit", 0, W(r=.6, low=2200))), .1)
    air(27, 1, 400, 1700, 22, .35, "torch", .35, 1.8); bed("fire_bush", 22, 52, -1, .2, .7, low=4000); beat("torch", 24, 46, -5, 3, .7, 3000, .3, .3, 1.5); grains("crackle coal fire_hit", 34, 50, 9, -11, (.7, 1.1), .8, low=3500)
@move("cave", 1.5, (28,), "Noon turns to dusk")
def totality_noon_without_sun():
    hum(E4 / 2, 0, 30, -6, "bowl_sing", .3, (1, 1.25, 1.5), low=2600); dusk(8, 92, -3, .4); rumble(0, 34, -3, .6, .5)
    for i in range(12): t = 1.5 + 1.9 * i; m.strike(c(("thump_a", "door", "brick")[i % 3], 0, .8, .5 - .008 * i, low=1600), t, -6 + .25 * i, .5); i % 3 or gold(t + .4, -9, .5 + .02 * i, 0, 3500)      # twelve obelisks
    rise_("bowl_sing", E4, E2, 10, 27, -6, (1, 1.2), 1600); breath(10, 26.8, -2, 900, 90, "wind", 2.)
    boom(28, 6, (62, 22), 2.2, (("bell", -1, W(d=5, r=.42, low=1800)), ("gong", 2, W(r=.4, d=2.2, low=1300)), ("door", 2, W(r=.38, low=1500)), ("thunder_a", 0, W(d=2.5, r=.5, low=1500))), .1, wet=.55)
    [(air(t, -5 - i, 1400, 250, 9, .4, wet=.6), moon(t, E4 * (1, .9, .75, .6)[i], -8 - .5 * i, 3)) for i, t in enumerate((36, 43, 50, 57))]; bed("wind_howl", 30, 86, -8, .4, .5, low=900); bed("torch", 30, 70, -13, .3, .4, low=900); m.strike(c("bell", 0, 4., .42, low=1300), 64, -9, .9)      # slanted light, far bell
    shimmer(E4 * 2, 32, 74, 14, -10, "minor", .9, 0)
@move("vault", 1.2, (14,), "Half moon mirror flashes")
def totality_halfway_mirror():
    [m.strike(c("iron_bar", 0, .4, .8 + .06 * i, low=3000), 1 + 1.6 * i, -7, .4) for i in range(2)]; m.put(c("hinge", .1, .7, .7, low=2500), 3, -7, .4); m.put(c("glass_rub", .3, 1.2, .5, low=3000), 2, -4, .7); hum(E4, 0, 14, -8, "glass_rub", .9, (1, 1.5), low=3000); breath(5, 13.4, -7, 250, 1300)
    boom(14, 2, (96, 44), .7, (("glass_a", 2, W(r=.37, low=4500)), ("sword_ring", 1, W(r=.7, low=4500)), ("swing_b", 2, W(r=.6)), ("metal_b", -2, W(r=.55, low=4000))), .2, wet=.5); back("sword_ring", 19, -10, r=.9, low=4500)
    m.strike(tone("glass_a", E4 * 3, d=1.2, low=5500), 19.4, -6, .9); air(18.5, 0, 1800, 260, 14, .25, "wind", .45); [moon(24 + 4 * i, E4 * (2, 1.5, 1.2, 1)[i], -8 - .5 * i) for i in range(4)]      # it runs along the edge and comes back as an echo
    hum(E4 / 2, 14, 52, -8, "bowl_sing", .3, (1, 1.5, 2), low=2200); voices(14, 54, -9, .4, E4 / 2, 2200, (1, 1.2))
@move("vault", 1.1, (16,), "Moon stones rise under the feet")
def totality_moonrise_steps():
    dusk(0, 54, -8, .4); bed("grind", 0, 14, -9, .6, .7, low=1500); [(m.strike(c("ice_rock", r=.6 + .03 * i, low=2500), .4 + 4.8 * i, -7, .4), moon(.6 + 4.8 * i, E4 / 2 * (1, 1.2, 1.5)[i], -7)) for i in range(3)]; breath(4, 15.4, -7, 200, 1000)
    boom(16, 1, (88, 44), .8, (("ice_rock", 1, W(r=.5, low=3000)), ("bowl_high", 2, W(r=.327, d=3, low=4500)), ("wing_a", 0, W(r=.6, low=3000))), .3, thud=-4, wet=.55)
    for i in range(8): t = 20 + 3 * i; moon(t, E4 * (1, 1.2, 1.5, 1.8, 2, 2.4, 2, 3)[i], -5 - .4 * i, 1.8); m.strike(c("thump_b", 0, .5, .8 + .04 * i, low=1400), t, -8 - .4 * i, .4); air(t + 1, -9 - .3 * i, 400, 1200 + 80 * i, 5, .5, wet=.5)      # a staircase that climbs
    voices(16, 58, -7, .5, E4 / 2, 2400, (1, 1.2, 1.5)); shimmer(E4 * 2, 30, 54, 8, -14, "minor", .9, 0)
@move("vault", 1.3, (20,), "Pale tide rises")
def totality_pale_tide_mending():
    moon(.4, E4, -5, 3.); bed("stream", 0, 62, -5, .45, .6, low=2600); [m.put(tone("cave_drop", E4 * 2 * q, d=.9), 3 + 3.4 * i, -9 + .3 * i, .9) for i, q in enumerate((1, 1.2, 1.5, 1.8))]; voices(0, 66, -4, .45, E4 / 2, 2400, (1, 1.2, 1.5)); breath(6, 19, -7, 200, 800, "stream")
    boom(20, 0, (74, 42), 1.1, (("splash_big", 0, W(r=.5, d=2, low=2500)), ("bowl_low", 1, W(r=1.063, d=4)), ("bowl_high", 0, W(r=.327, d=4, low=4500)), ("blop", 1, W(r=.42))), .35, thud=-9, wet=.6)
    [air(t, -4 - i, 180, 800, 13, .5, "stream", .5, 1.7) for i, t in enumerate((28, 38, 48))]      # three quiet waves
    for i in range(6): t = 27 + 5 * i; m.put(rate(c("blop_b", 0, .8, low=2500), .5 + .05 * i), t, -8 - .4 * i, .8); m.put(tone("glass_rub", E4 * (1.5, 2, 1.8, 2.4, 2, 3)[i], s=.8, d=1.2, a=.15, low=4000), t, -10 - .3 * i, .9)      # jellyfish float up
@move("vault", 1.1, (20, 24.7, 29.3, 34), "Golden orrery slings its moons")
def totality_gilded_orrery():
    [gold(.6 + 1.7 * i, -7, .6 + .05 * i, 3) for i in range(5)]; m.put(c("hinge", 0, .6, .8, low=2800), 2, -11, .4); dusk(0, 58, -9, .5); beat("clock_wind", 2, 40, -4, 2.2, .8, 3500, .65, .4, 8); [m.strike(c("switch", 0, .15, 1.1, low=3500), 4 + 30 * (i / 20) ** .7, -12, .4) for i in range(20)]; rise_("bowl_sing", E2 * 2, E4, 4, 34, -8, (1, 1.5), 2400)      # it speeds up
    for i, t in enumerate((20, 24.7, 29.3, 34)):
        q = (1, 1.2, 1.5, 2)[i]; m.strike(c("ratchet", .1, .12, .9, low=3500), t - 3.6, -5, .4); air(t - 1.4, -3, 350, 1500, 5, .6); boom(t, 1 + .3 * i, (110 - 5 * i, 40), .6, (("ice_rock", 2, W(r=.75 - .06 * i)), ("bowl_high", 0, W(r=E4 * q / 1008, d=1.8, low=4800)), ("brick", 0, W(r=.7 - .05 * i, low=3000)), ("sword_ring", -4, W(r=.8, low=4000))), .25, thud=-3)
    bed("clock_wind", 38, 58, -9, .2, .55, low=2500); [m.strike(c("ratchet", .06 * i, .12, .7 - .03 * i, low=2500), 40 + 2 * i + .3 * i * i, -8 - i, .5) for i in range(5)]; moon(46, E4 * .75, -10, 3)
@move("cave", 1.5, (34,), "The moon comes down")
def totality_the_moon_comes_down():
    moon(.4, E4 * 2, -7, 2.); dusk(0, 74, -4, .45); [(m.strike(lp(c("thump_b", r=.6 - .02 * i), 600), t, -7 + 1.1 * i, .4), moon(t + .4, E4 * (2, 1.8, 1.5, 1.2, 1, .75)[i], -8 + .4 * i, 2.)) for i, t in enumerate((3, 8, 13, 18, 23, 27.6))]      # it grows with every heartbeat, each a tone deeper
    rumble(8, 34, 0, .95, .5); bed("grind", 12, 33, -5, .9, .35, low=900); breath(14, 32.8, 1, 900, 70, "wind", 2.2, 2.); breath(18, 32.8, -3, 500, 80, "wind_howl", 2.2)
    boom(34, 8, (58, 21), 2.4, (("collapse", 3, W(s=0, d=3, r=.55, low=2800)), ("thunder_a", 2, W(d=3, r=.5, low=2000)), ("brick", 2, W(r=.38)), ("ice_break", 1, W(r=.4)), ("gong", 0, W(r=.4, d=2.2, low=1200))), .05, wet=.5)
    rumble(34, 66, -1, .15, .5); [m.strike(c(("brick", "thump_a", "ice_rock", "stones")[i % 4], 0, .9, .45 + .03 * (i % 3), low=2200), 40 + 2.6 * i, -2 - i, .45) for i in range(7)]; air(44, -4, 500, 90, 30, .2, "wind", .5, 1.9); grains("stones coal", 50, 72, 9, -11, (.5, .8), .8, low=1800, wet=.6); moon(58, E4 / 2, -9, 3.4)
@move("vault", 1.4, (26,), "Rays of the crown pass sentence")
def totality_crownlight_sentence():
    [(m.put(c("sword_slide", .02, .3, .75 + .04 * i, low=5000), .3 + 1.5 * i, -9, .7), m.put(tone("glass_b", E4 * SCALE["dark"][i], d=1., low=5000), 1 + 1.5 * i, -10, .8)) for i in range(6)]; dusk(0, 74, -5, .4); choir(6, 26, -4, E4 / 219, .9, low=3000, notes=(1, 1.2, 1.5)); gold(11, -4, .42, 2, 2500); bowl(E2 * 2, 11, -5, 3); breath(12, 25, -4, 250, 1700, "wind", 2.2); m.strike(c("ice_crack", 0, .4, .6, low=3500), 21, -4, .5); air(24.6, -2, 2200, 500, 6, .88)
    boom(26, 6, (84, 27), 1.5, (("sword_ring", 2, W(r=.45, low=4000)), ("thunder_b", 1, W(d=1.8, r=.7, low=3500)), ("iron_bar", 1, W(r=.42, low=3000)), ("bell", -2, W(d=4, r=.564, low=2600))), .08, wet=.45)
    for i in range(7): t = 29.4 + 3.1 * i; air(t - .6, -8, 1900, 500, 3, .85); m.strike(c("sword_ring", 0, .9, .5 + .04 * (i * 3 % 7), low=4000), t, -3 - .6 * i, .5); m.strike(c("thump_a", r=.6, low=1800), t, -2 - .7 * i, .4); moon(t + .2, E4 * SCALE["dark"][i % 7], -9 - .4 * i, 1.8)      # ray after ray, a star round her
    bed("fire_bush", 28, 70, -11, .4, .6, low=2500); voices(28, 80, -7, .4, E2 * 2, 2000, (1, 1.2, 1.5))
@move("hall", 1.5, (22,), "Throne of burning light rises")
def totality_coronal_throne():
    [(m.strike(c(("thump_a", "door", "brick")[i % 3], 0, .8, .52, low=1800), 1.4 + 4 * i, -4 + .5 * i, .45), bed("grind", .6 + 4 * i, 5 + 4 * i, -7, .5, .5, low=1300)) for i in range(4)]; rumble(0, 24, -4, .7); gold(15, -4, .42, 2, 2600); x = c("tiger", .2, 1., .42, low=1100, a=.05); m.put(x * curve(len(x), (0, 0), (.5, 1), (1, 0)), 14, -4, .5); breath(8, 21, -3, 120, 900, "torch", 2.)      # step on step, then the lion arms
    boom(22, 5, (80, 27), 1.5, (("fire_whoosh", 4, W(r=.5, low=3500)), ("fire_hit", 2, W(r=.5, low=3500)), ("gong", 0, W(r=.594, d=2.2, low=2200)), ("gate", 0, W(r=.45, d=1.6, low=2500))), .1, wet=.45)
    air(28, 1, 1100, 150, 24, .22, "torch", .4, 1.9); bed("fire_bush", 22, 80, -2, .25, .6, low=3000); beat("torch", 24, 78, -5, .9, .55, 2200, .3, .4); hum(E4 / 2, 22, 84, -4, "bowl_sing", .3, (1, 1.25, 1.5, 2), low=2400); voices(22, 86, -5, .35, E2 * 2, 2400, (1, 1.5, 2))
    [m.put(c("satin", .3 + .8 * i, .9, .45, low=2500), 32 + 9 * i, -7 - i, .5) for i in range(3)]; notes_("bowl_high", E4, (1, 1.25, 1.5, 2), 34, 8, -9, .5, 2.6)      # fire curtains
    grains("crackle fuse", 24, 70, 14, -10, (.8, 1.2), .8, low=5000); shimmer(E4 * 2, 28, 66, 10, -12, "light", .8, 0)
@move("vault", 1.5, (30,), "A drop of light falls from the ring")
def totality_diamond_ring():
    beat("glass_rub", 0, 28, -3, .9, .5, 3000, .7, .8, 2.2); gold(.6, -6, .7); [m.put(c("sword_slide", .1, .6, .5 + .05 * i, low=4000), 5 + 6 * i, -9, .6) for i in range(3)]; dusk(0, 30, -6, .7); hum(E4 * 2, 12, 28.6, -6, "glass_rub", .95, (1, 1.5), low=4000); choir(10, 28.6, -5, E4 / 219, .95, low=3000, notes=(1, 1.5)); breath(14, 28.6, -4, 300, 2000, "wind", 2.6)
    m.put(tone("glass_a", E4 * 4, d=1., low=6000), 27.6, -5, .9)      # it lets go: a tiny sound, then the ray
    boom(30, 6, (96, 25), 1.7, (("glass_a", 3, W(r=.3, low=4000)), ("shatter", 1, W(r=.5, low=4500)), ("thunder_a", 1, W(d=2.4, r=.7, low=3500)), ("bowl_high", 2, W(r=.327, d=4.5, low=4800))), .06, wet=.55)
    hum(E4, 30, 54, -4, "bowl_sing", .1, (1, 1.5, 2), low=3200); air(36, -2, 1700, 200, 24, .2, "wind", .5, 1.8); shimmer(E4 * 2, 32, 62, 22, -9, "light", .7, -3); voices(32, 78, -7, .3, E4 / 2, 2400, (1, 1.5, 2)); [moon(42 + 6 * i, E4 * (2, 1.5, 1)[i], -9 - i, 3) for i in range(3)]
@move("vault", 1.5, (26,), "Daylight is given back")
def totality_day_given_back():
    dusk(0, 28, -4, .5); m.strike(c("breaker_b", 0, .6, .5, low=2000), 3, -5, .5); m.put(c("hinge", 0, 1.1, .42, low=1500), 5, -4, .5); m.put(c("barn_door", 0, 1.8, .5, low=2000), 8, -4, .5); bed("grind", 6, 25, -9, .7, .42, low=1100); breath(8, 25, -6, 150, 1100, "wind", 2.)
    boom(26, 2, (78, 40), 1.2, (("wing_a", 3, W(r=.42, low=3000)), ("bowl_low", 0, W(r=1.063, d=4.5)), ("bowl_high", 1, W(r=.327, d=4.5, low=4800)), ("door", -4, W(r=.5, low=1600))), .3, thud=-6, wet=.6)
    choir(25, 88, -1, E4 / 219, .3, low=3600, notes=(1, 1.26, 1.5)); voices(24, 84, -4, .35, E4 / 2, 2600, (1, 1.26, 1.5)); air(33, -5, 1300, 350, 22, .3, wet=.5)
    for i, t in enumerate((34, 41, 49)): beat("wing_b", t, t + 11, -7 - i, 5 + i, 1.2 + .1 * i, 4500, .3, .5, 7)      # three doves
    notes_("bowl_high", E4, (1, 1.26, 1.5, 2, 2.52, 2, 3), 32, 5, -7, .4, 2.4); shimmer(E4 * 2, 34, 74, 14, -13, "light", .9, 0)
@move("cave", 1.5, (34,), "Day and night slam together")
def totality_two_skies_collide():
    hum(E4 / 2, 0, 33, -5, "bowl_sing", .8, (1, 1.25, 1.5), low=2800); dusk(0, 84, -5, .4); [m.strike(c("door", 0, 1., .45 - .03 * i, low=1600), 1.6 + 5 * i, -5, .5) for i in range(2)]; [m.put(tone("glass_b", E4 * 2 * q, d=1., low=5000), 9 + 2.4 * i, -10, .9) for i, q in enumerate((1, 1.2, 1.5, 1.8))]; rumble(4, 40, -1, .75, .55)
    breath(12, 32.8, 0, 100, 1000, "wind", 2.2); breath(14, 32.8, -3, 900, 150, "wind_howl", 2.2); bed("grind", 14, 34, -4, .95, .45, low=1500); rise_("bowl_sing", E2, E4, 16, 32.8, -6, (1, 1.0667), 2200)      # one climbs, one sinks, until they meet
    boom(34, 8, (62, 21), 2.3, (("thunder_a", 3, W(d=3, r=.6, low=3000)), ("gate", 1, W(r=.38, d=2, low=2200)), ("ice_break", 2, W(r=.4)), ("gong", 1, W(r=.4, d=2.2, low=1400)), ("tree_hit", 2, W(r=.42, low=2000))), .04, wet=.5)
    bed("grind", 35, 60, 0, .2, .5, low=2200); beat("arc", 36, 58, -10, 7, .6, 3500, .3, .5, 4); grains("shatter metal_b fuse", 36, 58, 12, -10, (.7, 1.1), .8, low=4000, d=.3)      # the edges grind, sparks of dawn
    [m.strike(c(("ice_break", "shatter", "ice_break")[i], r=.45 + .06 * i, low=3500), 56 + 5 * i, -3 - i, .5) for i in range(3)]; choir(40, 92, -4, E4 / 438, .4, low=2600, notes=(1, 1.2, 1.5, 2)); [moon(64 + 5 * i, E4 * (1.5, 1.2, 1)[i], -9 - i, 3) for i in range(3)]
