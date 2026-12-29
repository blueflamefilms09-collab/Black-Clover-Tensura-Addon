# The 60 old attacks of round 3 that get a sound of their own (order and ticks of new_effects_3.md): Heavenpiercer, Primordial Dragon, Last Bulwark. Read by make_sounds_old3.py. All times in ticks; db is relative.
# They belong to the sounds these three already have in recipes.py: Heavenpiercer = the drawn bow, high wind, held voices and glass on D, feathers; Primordial Dragon = the slowed roar, embers, the heart, a low bowl on D; Last Bulwark = grinding stone, gates, iron, voices on G and C.
# Where the table gives only a first and a last landing ("16 to 26"), the blows in between are spread evenly.
W = lambda **k: k
TICKS = dict(heavenpiercer_white_shaft=38, heavenpiercer_covey_of_quills=44, heavenpiercer_updraft_vault=36, heavenpiercer_pinion_screen=54, heavenpiercer_stooping_talon=50, heavenpiercer_moulting_gale=44, heavenpiercer_jesses_of_light=52, heavenpiercer_circling_hunt=50, heavenpiercer_pinned_shadow=58, heavenpiercer_preening_calm=62,
    heavenpiercer_highest_perch=90, heavenpiercer_plucked_note=46, heavenpiercer_two_headed_shot=46, heavenpiercer_ground_the_sky=60, heavenpiercer_red_banner=62, heavenpiercer_threaded_needle=48, heavenpiercer_hail_of_panes=70, heavenpiercer_hole_in_the_blue=74, heavenpiercer_mantling_wings=76, heavenpiercer_sun_in_the_claws=82, heavenpiercer_thousand_quill_dawn=72,
    primordial_hoard_cleave=42, primordial_wingclap=46, primordial_low_flight=36, primordial_shed_hide=56, primordial_tail_reaper=50, primordial_crossed_claws=40, primordial_coal_spit=46, primordial_jaw_snare=52, primordial_king_silencer=58, primordial_hoard_warmth=66,
    primordial_nest_of_dusk=90, primordial_moonfall_bite=58, primordial_shard_flock=50, primordial_tidal_grip=56, primordial_crescent_guard=54, primordial_pearl_fang=42, primordial_kindle_the_age=62, primordial_last_ember=74, primordial_true_shape=84, primordial_dead_crowns=76, primordial_age_coil=84,
    bulwark_gate_slam=40, bulwark_bannerfall=58, bulwark_sigil_wall=54, bulwark_rubble_quake=50, bulwark_bash=38, bulwark_bannerstorm=62, bulwark_siege_breaker=54, bulwark_rampart=62, bulwark_retaliation_pulse=50,
    bulwark_barricade_line=58, bulwark_guardians_vow=60, bulwark_shatter_ground=46, bulwark_siege_horn=52, bulwark_gate_sigil=72, bulwark_walls_challenge=74, bulwark_tide_pushback=76, bulwark_kneel_and_hold=76, bulwark_shadow_breaker=70)
BIG = ("heavenpiercer_hail_of_panes", "heavenpiercer_sun_in_the_claws", "heavenpiercer_highest_perch", "primordial_last_ember", "primordial_true_shape", "primordial_age_coil", "bulwark_walls_challenge", "bulwark_tide_pushback", "bulwark_shadow_breaker")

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
def pluck(hz, t, db, d=1., bend=1., soft=1.3, wet=.5, hit=False):
    """a taut string that is plucked, made by calculation; bend > 1: it starts sharp and falls to its note"""
    n = int(d * SR); s = np.arange(n) / SR; ph = 2 * np.pi * np.cumsum(hz * (1 + (bend - 1) * np.exp(-s * 9))) / SR; x = sum(np.sin(k * np.sqrt(1 + .0005 * k * k) * ph) * k ** -soft * np.sin(k * .7) * np.exp(-s * (2.5 + 1.1 * k) / d) for k in range(1, 18) if k * hz < 7500); m.put(ends(x, .002, .05), t, db, wet, hit=hit)
def horn(hz, t0, t1, db, peak=.25, wet=.7, low=2600):
    """a great war horn, made by calculation: a lip that speaks late and grows brighter the harder it is blown"""
    n = int((t1 - t0) / 20 * SR); u = np.linspace(0, 1, n); s = np.arange(n) / SR; e = curve(n, (0, 0), (.03, .5), (peak, 1), (.7, .8), (1, 0)); f = hz * (1 - .05 * np.exp(-s * 14)) * (1 + .004 * np.sin(2 * np.pi * 4.6 * s) * np.minimum(1, s * 2)); ph = 2 * np.pi * np.cumsum(f) / SR
    x = sum(np.sin(k * ph + .3 * k * k) * np.exp(-k / (1.6 + 5.5 * e)) for k in range(1, 22)) * e; x += lp(rng.standard_normal(n), 900) * .05 * e; m.put(ends(lp(x, low), .02, .08), t0, db, wet)

# ---- Heavenpiercer: the bow First Feather, eagles, the high wind, glass of the sky, brass bells and leather
D3, D4 = 146.8, 293.7
def eagle(t, db, r=1., d=.8, wet=.8):
    """the cry of an eagle, made by calculation: a thin call that leaps up and falls away, a little hoarse, kept soft"""
    n = int(d * SR); u = np.linspace(0, 1, n); s = np.arange(n) / SR; f = r * np.interp(u, [0, .08, .3, 1], [1150, 1900, 1780, 1080]) * (1 + .012 * np.sin(2 * np.pi * 27 * s)); ph = 2 * np.pi * np.cumsum(f) / SR; a = lp(rng.standard_normal(n), 60); a /= abs(a).max()
    m.put(ends(lp(sum(np.sin(k * ph) / k ** 1.7 for k in (1, 2, 3)) * (.75 + .5 * a), 4200), .02, .15) * curve(n, (0, 0), (.1, 1), (.4, .8), (1, 0)), t, db, wet)
def drawn(t0, t1, db=0, hz=D4): m.put(c("creak_c", 0, .6, .8), t0, db - 3, .2); m.put(c("creak_a", .1, .45, .8, low=4500), t0 + (t1 - t0) * .4, db - 6, .2); breath(t0, t1 - .6, db - 5, 200, 1900); hum(hz, t0, t1, db - 7, "glass_rub", .95, (1, 1.5), low=4500)
def loose(t, db, r=1., duck=.12, extra=()): boom(t, db, (140 * r, 44), .6, (("bow_b", 3, W(r=.75 * r)), ("bow_a", 2, W(r=.8 * r)), ("arrow_c", 0, W(r=.85 * r))) + tuple(extra), duck)
def quill(t, db, r=1., k=0, duck=1): m.put(c(("arrow_b", "arrow_c")[k % 2], r=.8 * r), t - 3.2, db - 7, .4); boom(t, db, (105 * r, 48), .4, ((("arrow_wood", "ice_rock")[k % 2], 2, W(r=.8 * r, low=5000)), ("thump_b", 0, W(r=.9, low=1200))), duck, thud=-5)
def plumes(t0, t1, n, db, r=(.8, 1.3)): grains("satin", t0, t1, n, db, r, .8, .5, 5000, .35)
def wing(t, db, r=.5, k=0): m.strike(c(("wing_a", "wing_a", "cloth")[k % 3], r=r, low=4000), t, db, .4); m.put(c("satin", .3 + .4 * (k % 4), .7, r + .2, low=4500), t - 1, db - 5, .4)
def bells(t, db, r=1.): m.strike(c("jingle", 0, .9, r, low=6000), t, db, .6)
def pane(t, db, r=.7, k=0, low=5500): m.strike(c(("shatter", "ice_break", "glass_a")[k % 3], r=r, low=low), t, db, .55)
@move("open", 1., (14,), "White arrow splits the air")
def heavenpiercer_white_shaft():
    drawn(0, 13.6, 1); m.strike(c("arrow_wood", r=1.1, low=4000), 1, -8); rise_("glass_rub", D4, D4 * 2, 5, 13.4, -8, (1, 1.5), 4500); m.put(c("satin", .3, .5, .9), 6, -9, .4)      # laid on, drawn, a slit of light opens
    loose(14, 3, .95, .06, (("sword_ring", -2, W(r=.8, low=5000)),)); air(17, 1, 1900, 380, 12, .2, "wind", .45, 1.5); air(19, -2, 900, 250, 14, .3, "grass", .3); hum(D4 * 2, 14, 32, -8, "glass_rub", .1, (1, 1.5), low=4000)
    m.strike(c("tree_hit", r=.85, low=3000), 21, -7, .5); bowl(D4, 15, -6, 2.4, .8, "bowl_high"); plumes(20, 36, 8, -10); shimmer(D4 * 2, 20, 38, 9, -13, "light", .8, 0); voices(12, 40, -10, .35)
@move("open", .9, (16, 19.33, 22.67, 26), "Quill birds burst from the string")
def heavenpiercer_covey_of_quills():
    [m.put(c("page_c", .1 * i, .3, 1.1 + .1 * i, low=5000), .3 + 1.5 * i, -7, .3) for i in range(4)]; drawn(0, 8.4, -2, D4 * 1.125)      # four birds are folded
    m.strike(c("bow_a", r=.9), 9, -1, .4); m.strike(c("bow_b", r=.95), 9, -1, .4); beat("wing_b", 8, 26, 0, 13, 1.5, 5000, .3, .3, 17); beat("flock", 9, 24, -4, 11, 1.2, 4500, .4, .4); [m.put(tone("glass_b", D4 * 2 * q, d=.6, low=6000), 10 + 1.2 * i, -11, .8) for i, q in enumerate((1, 1.25, 1.5, 2))]
    for i, t in enumerate((16, 19.33, 22.67, 26)): quill(t, 1 + .3 * i, 1.05 - .07 * i, i, .45); m.strike(c("cloth", r=1.1 - .08 * i), t + .2, -4, .4); m.put(tone("glass_b", D4 * 2 * (1.5, 1.25, 1.125, 1)[i], d=.9, low=5500), t + .3, -8, .8)
    plumes(20, 42, 12, -8); bed("grass", 26, 44, -11, .3, .9, low=3000); bowl(D4, 27, -10, 2)
@move("open", .9, (8,), "Gust throws the archer up")
def heavenpiercer_updraft_vault():
    breath(0, 7.6, 0, 180, 1500, "wind", 1.6); bed("leaves", 0, 9, -5, .7, 1.1, low=5000); m.put(c("satin", .2, .6, .7, low=4000), .5, -5, .3)
    boom(8, 3, (110, 38), .8, (("wing_a", 5, W(r=.48, low=4500)), ("cloth", 3, W(r=.5)), ("swing_b", 1, W(r=.6))), .15); air(11.5, 1, 300, 1700, 14, .35, "wind", .4, 1.7, f3=600)      # both pinions push off once
    wing(13.5, -5, .6, 0); beat("wind_howl", 9, 28, -7, 3, .9, 2200, .3, .4, 1.5); plumes(12, 28, 8, -9); hum(D4, 6, 30, -11, "glass_rub", .3, (1, 1.5), low=3500)
    m.strike(c("thump_a", r=.75, low=1500), 26, -5, .3); air(28, -4, 900, 250, 10, .25, "grass", .3); m.strike(c("leaves", .3, .8, .9, low=4500), 26.4, -8, .3)
@move("open", 1., (14,), "Feather palisade stands")
def heavenpiercer_pinion_screen():
    breath(0, 13.4, -6, 200, 1000); voices(0, 50, -9, .4)
    for i in range(9): t = .6 + 1.45 * i; air(t - .2, -8, 500, 1500, 3, .8); m.strike(c(("arrow_wood", "thump_b")[i % 2], r=.6 + .03 * i, low=3000), t, -6 + .35 * i, .35); m.put(c("satin", .25 * i, .4, .8 + .04 * i, low=5000), t, -7 + .2 * i, .4)      # nine shafts, one after another
    boom(14, 2, (92, 40), .7, (("arrow_wood", 3, W(r=.5, low=3500)), ("wing_a", 2, W(r=.6)), ("cloth", 2, W(r=.55))), .2); bowl(D3, 14.4, -5, 3); bed("satin", 15, 42, -7, .4, .6, low=3500)
    [m.strike(c(("thump_a", "wing_a", "cloth")[i], r=.7 + .06 * i, low=2500), 21 + 6 * i, -5 - i, .4) for i in range(3)]      # blows make them swing
    boom(43, -4, (110, 50), .5, (("wing_a", 3, W(r=.75)), ("satin", 1, W(s=.4, d=.8, r=.9))), .6, thud=-8); air(45, -4, 700, 1800, 9, .3); plumes(44, 56, 8, -10); shimmer(D4 * 2, 16, 50, 9, -14, "light", 1, 0)
@move("open", 1., (20,), "Great talon stoops and grips")
def heavenpiercer_stooping_talon():
    eagle(1, -5, .8, 1.); m.strike(c("thunder_far", 0, 1.8, .9, low=1200), 2, -9, .5); bed("wind_howl", 0, 20, -7, .8, .8, low=2000); [m.put(c("creak_a", .4 * i, .5, .5, low=2500), 8 + 2.4 * i, -6, .4) for i in range(3)]; air(18.8, 1, 260, 2100, 13, .9, "wind", .35)
    boom(20, 5, (82, 28), 1.2, (("tree_hit", 3, W(r=.6, low=3500)), ("brick", 2, W(r=.55)), ("wing_a", 1, W(r=.45, low=3000)), ("stones", -2, W(d=1.4, r=.75))), .1)
    for i in range(4): m.put(c("slide", 0, .8, .62 + .07 * i, low=3000), 22.5 + 1.2 * i, -3 - .7 * i, .3); m.strike(c("sword_slide", 0, .4, .55 + .05 * i, low=3500), 22.7 + 1.2 * i, -8, .4)      # four claws, four furrows
    m.strike(c("creak_b", r=.45, low=2000), 29, -4, .4); m.strike(c("thump_a", r=.6, low=1500), 31, -4, .3); rumble(20, 40, -5, .2); grains("stones brick coal", 28, 46, 9, -9, (.6, .9), .7, low=3000); eagle(37, -13, .7, 1.1, 1.2)
@move("open", 1., (14,), "Wind eagle shrieks, feathers cut")
def heavenpiercer_moulting_gale():
    breath(0, 13.4, 0, 120, 1300, "wind", 1.9); bed("wind_howl", 0, 14, -7, .8, .8, low=1800); m.strike(c("wing_a", r=.42, low=2500), 3, -5, .4); beat("satin", 2, 14, -7, 6, 1., 5000, .8, .4, 12)
    boom(14, 2, (98, 40), .8, (("swing_b", 3, W(r=.5)), ("wing_a", 3, W(r=.55)), ("cloth", 1, W(r=.7))), .12); eagle(14.4, 0, .85, 1.2, .8); eagle(14.8, -5, 1.28, 1., 1.)
    air(18, 3, 1500, 260, 20, .18, "wind", .35, 1.9); [m.put(c(("arrow_b", "swing_a", "arrow_c")[i % 3], r=.85 + .05 * (i * 3 % 5), low=5500), 15.6 + 1.5 * i, -4 - .5 * i, .4) for i in range(10)]
    bed("grass", 16, 42, -7, .3, .8, low=3000); plumes(20, 42, 14, -7); hum(D4, 14, 38, -12, "glass_rub", .3, (1, 1.2), low=3000); air(32, -6, 500, 160, 16, .3)
@move("hall", 1., (16,), "Leather straps wind and buckle")
def heavenpiercer_jesses_of_light():
    m.put(c("creak_c", 0, .7, .65, low=3000), 0, -3, .3); m.put(c("wicker", .5, .8, .7, low=2500), 1, -5, .3); bells(1.5, -9, .9); bells(5, -10, 1.); m.strike(c("cloth", r=.6), 5.4, -4, .4)      # the gauntlet closes its fingers
    air(9.5, -3, 400, 2000, 8, .6); air(11.6, -4, 500, 2300, 8, .6); beat("rope_slide", 6, 16, -4, 7, .9, 3500, .8, .3, 14); breath(5, 15.5, -7, 250, 1500)
    boom(16, 2, (112, 44), .6, (("bow_a", 3, W(r=.6)), ("cloth", 3, W(r=.75)), ("rope_slide", 0, W(r=.8, d=.6, low=3500))), .15); bells(16.2, -4, .8)
    m.strike(c("cloth", r=.9), 18.4, -4, .4); m.strike(c("metal_b", 0, .5, .8, low=5000), 20.4, -3, .5); m.strike(c("ratchet", .05, .3, 1., low=5000), 20.8, -6, .4); bowl(D4, 20.6, -8, 2, .8, "bowl_high")      # once round, buckled
    m.put(c("creak_a", .3, 1.2, .6, low=2500), 23, -4, .3); m.put(c("rope_slide", 0, 1.2, .55, low=2500), 24, -3, .3); m.put(c("slide", 0, 1.1, .6, low=2500), 26, -5, .3); air(34, -4, 250, 900, 14, .7); [bells(25 + 4 * i, -9 - i, .85 + .06 * i) for i in range(5)]; m.strike(c("thump_b", r=.7, low=1500), 38, -5, .3); voices(16, 50, -12, .4)
@move("open", 1., (18,), "Hunting falcons race round")
def heavenpiercer_circling_hunt():
    [m.strike(c("cloth", r=.9 + .1 * i), .6 + 1.4 * i, -6, .4) for i in range(3)]; [bells(1 + 1.4 * i, -10, 1. + .1 * i) for i in range(3)]; [eagle(3 + 2.2 * i, -10 + i, 1.25 + .15 * i, .5) for i in range(3)]
    beat("wing_b", 1, 17, -4, 6, 1.3, 5000, .8, .3, 13); beat("wind", 2, 18, -3, 1.6, 1.1, 2600, .9, .3, 4.5); breath(4, 17.4, -6, 250, 1700)
    boom(18, 2, (112, 42), .7, (("swing_b", 4, W(r=.65)), ("sword_slide", 1, W(r=.8, d=.6, low=5000)), ("wing_a", 2, W(r=.75))), .15)
    for i, t in enumerate((20.4, 23, 25.8)): air(t, -1 - i, 2000, 500, 6, .4, "wind", .4, 1.4); m.strike(c(("swing_a", "swing_b")[i % 2], r=.8 + .1 * i), t, -3 - i, .4); m.strike(c("satin", .5 * i, .5, 1.1, low=5500), t, -7, .4)      # three curved cuts
    beat("wing_b", 24, 46, -8, 11, 1.4, 4500, .2, .5, 7); [eagle(30 + 4 * i, -13 - i, 1.3 + .1 * i, .6, 1.3) for i in range(2)]; shimmer(D4 * 2, 22, 46, 9, -13, "light", .8, 0); hum(D4, 16, 44, -11, "bowl_sing", .3, (1, 1.5), low=2500)
@move("cave", 1., (18,), "Iron arrows nail the shadows")
def heavenpiercer_pinned_shadow():
    voices(0, 52, -6, .4, D3 / 2, 1100, (1, 1.2, 2)); breath(0, 17.4, -5, 700, 110, "wind_howl", 1.3); hum(D3, 0, 18, -7, "bowl_low", .9, (1, 1.2)); m.put(c("satin", .2, 1.2, .4, low=2000), 1, -5, .5); drawn(3, 13, -6, D3 * 1.2); m.strike(c("bow_b", r=.7), 13, -5, .4)
    [air(16.6 + .5 * i, -5, 1900, 400, 5, .85) for i in range(3)]
    boom(18, 3, (92, 34), .8, (("iron_bar", 3, W(r=.6, low=3800)), ("tree_hit", 2, W(r=.75, low=3000)), ("arrow_wood", 1, W(r=.55))), .15)
    for i in range(6): t = 20 + 1.7 * i; m.strike(c(("arrow_wood", "metal_b", "thump_b")[i % 3], 0, .6, .62 + .05 * (i * 2 % 5), low=3500), t, -2 - .7 * i, .4); m.put(c("arrow_c", r=.7), t - 2.4, -9, .3)      # hand, hand, foot, foot
    [m.put(c("creak_a", .4 * i, .8, .42 + .04 * i, low=1800), 32 + 5 * i, -5 - i, .5) for i in range(4)]; bed("satin", 28, 54, -10, .4, .4, low=1800); bowl(D3, 18.4, -7, 3.2); bowl(D3 * 1.2, 32, -11, 3)
@move("hall", 1.3, (20,), "White eagle spreads its down")
def heavenpiercer_preening_calm():
    voices(0, 60, -3, .42, D3, 2600, (1, 1.25, 1.5, 2)); wing(3, -6, .42); wing(7.5, -8, .45, 1); breath(6, 19, -9, 150, 700, fall=5); hum(D4, 0, 56, -9, "glass_rub", .45, (1, 1.5), low=3500); [m.put(c("satin", .4 * i, .5, .9, low=4500), 11 + 2.2 * i, -9, .5) for i in range(3)]
    boom(20, 0, (82, 46), .9, (("wing_a", 2, W(r=.4, low=2800)), ("cloth", 2, W(r=.42, low=2500)), ("bowl_low", 1, W(r=.9, d=4)), ("bowl_high", -1, W(r=.6, d=3, low=4500))), .35, thud=-8, wet=.55)      # the wing is laid over them
    notes_("bowl_high", D4, (1, 1.25, 1.5, 1.875, 2, 2.5), 25, 4.2, -7, .5, 2.4); notes_("glass_b", D4 * 2, (1.5, 1.25, 2, 1.5, 1), 27, 4.4, -10, .4, 1.1); plumes(22, 58, 16, -10, (.7, 1.1)); m.put(c("satin", 1.2, .9, .6, low=3000), 36, -9, .5)
@move("open", 1.4, (28,), "Peak rises above the clouds")
def heavenpiercer_highest_perch():
    stone(.8, -8, .5, 0)      # the first rock stirs
    rumble(0, 32, -1, .8, .55); bed("grind", 0, 27, -3, .75, .5, low=1800); breath(0, 27, -2, 130, 1300, "wind", 1.8); voices(2, 86, -5, .42, D3, 2200, (1, 1.5, 2, 2.25)); eagle(2, -11, .75, 1.1, 1.3)
    [m.strike(c(("ice_break", "brick", "ice_rock", "tree_hit")[i % 4], r=.5 + .04 * i, low=2800), 3 + 3.4 * i, -7 + .7 * i, .45) for i in range(7)]      # tooth after tooth of rock
    boom(28, 5, (72, 26), 1.7, (("thunder_a", 1, W(d=2.4, r=.65, low=2800)), ("brick", 2, W(r=.45)), ("ice_break", 1, W(r=.5)), ("wing_a", 0, W(r=.36, low=2000))), .1, wet=.5)
    [m.put(c("wicker", .8 * i, .9, .6, low=2500), 34 + 3 * i, -7, .4) for i in range(2)]; pane(39, -8, .6, 2); bowl(D4, 39, -5, 3.5, .8, "bowl_high")      # the nest, the sun shell
    bed("wind", 28, 90, 1, .3, .8, low=1800); [air(t, -2 - i, 220, 1000, 20, .5, "wind_howl", .5) for i, t in enumerate((42, 56, 70))]; eagle(48, -10, .8, 1.3, 1.4); eagle(66, -13, .7, 1.3, 1.6); shimmer(D4 * 2, 40, 84, 12, -13, "light", .9, 0)
@move("hall", 1.3, (16,), "Bow string sings")
def heavenpiercer_plucked_note():
    m.put(c("creak_c", 0, .9, .55, low=3000), 0, -3, .3); m.put(c("creak_a", .1, .9, .5, low=2500), 6, -4, .3); hum(D3, 0, 15.4, -7, "bowl_sing", .95, (1, 1.5), low=2200); breath(3, 15, -6, 180, 900); [pluck(D4 * q, 1.5 + 3 * i, -13, .5) for i, q in enumerate((1, 1.125, 1.25))]
    boom(16, 1, (100, 60), .8, (("bow_a", 1, W(r=.45)), ("gong", -4, W(r=.8, d=2., low=2500))), .08, thud=-4, wet=.5); pluck(D3 / 2, 16, 5, 2.6, 1.06, .9, .6, True); pluck(D3, 16, 2, 2.2, 1.05, 1., .6, True); pluck(D3 * 1.5, 16.1, -1, 2., 1.04, 1.1, .6, True)
    air(19, 0, 900, 180, 16, .2, "wind", .4, 1.8); beat("bowl_sing", 17, 50, -2, 7, D3 / 219, 2200, .15, .6, 2.5)      # the string swings, slower and slower
    [bowl(D3 * q, 19 + 4.5 * i, -4 - 1.6 * i, 3, .8) for i, q in enumerate((1, 1.5, 2, 3))]; [air(23 + 5 * i, -5 - 2 * i, 600, 200, 9, .3, "grass", .4) for i in range(3)]; voices(18, 52, -10, .3)
@move("open", 1., (16, 20), "Two eagle heads spit arrows")
def heavenpiercer_two_headed_shot():
    drawn(0, 15.4, -2); [m.put(c("satin", .5 * i, .7, .75 + .15 * i, low=4500), 1 + 2 * i, -4, .4) for i in range(2)]; eagle(4, -5, .85, .7); eagle(8.4, -5, 1.1, .7); [m.strike(c("creak_b", 0, .5, .8 + .15 * i, low=3500), 11 + 1.6 * i, -6, .3) for i in range(2)]      # both heads wake
    loose(16, 1.5, .9, .15); eagle(16.4, -6, .9, .5); loose(20, 2, 1.08, .35, (("arrow_wood", 0, W(r=.7)),)); eagle(20.4, -7, 1.15, .5)
    air(18, -3, 700, 2100, 6, .5); air(22.4, -2, 900, 2400, 8, .4); [m.strike(c("ice_rock", r=.65 + .1 * i, low=4500), 24 + 3 * i, -5, .45) for i in range(2)]; [bowl(D4 * q, 17 + 4 * i, -7, 2.2, .8, "bowl_high") for i, q in enumerate((1, 1.25))]
    beat("satin", 28, 42, -7, 9, .9, 4500, .3, .4, 5); plumes(26, 44, 8, -10); shimmer(D4 * 2, 24, 44, 7, -14, "light", .8, 0)
@move("open", 1.2, (30,), "Sky tears, daylight falls")
def heavenpiercer_ground_the_sky():
    drawn(0, 5.6, -1, D4); m.strike(c("bow_b", r=.8), 6, 0, .4); m.strike(c("bow_a", r=.85), 6, 0, .4); m.put(c("arrow_b", r=.7), 6.4, -2, .5); air(9.5, -3, 700, 2600, 9, .4, "wind", .6)      # straight up and gone
    m.strike(tone("glass_b", D4 * 4, d=1.2, low=5500), 14, -9, 1.); voices(12, 56, -4, .55, D3, 2600, (1, 1.5, 2, 2.5)); [m.put(c("creak_a", .6 * i, .8, .38, low=1800), 14 + 4 * i, -5 + i, .5) for i in range(3)]; bed("ice_lake", 14, 29, -5, .8, .5, low=2800); rumble(12, 31, -5, .85, .6); breath(16, 29.4, -3, 1600, 200, "wind", 2.2)
    boom(30, 4, (84, 30), 1.3, (("cloth", 3, W(r=.38, low=3500)), ("shatter", 0, W(r=.55, low=5000)), ("thunder_a", 1, W(d=2, r=.85, low=3500)), ("bowl_high", -1, W(r=.5, d=3, low=4500))), .08, wet=.5)
    hum(D4, 30, 58, -4, "glass_rub", .1, (1, 1.5, 2), low=3500); bed("wind", 30, 56, -6, .2, 1., low=2500); [m.put(tone("glass_a", D4 * 2 * q, d=1.2, low=5500), 34 + 2.6 * i, -7 - .5 * i, .9) for i, q in enumerate((2, 1.5, 1.25, 1.875, 1, 1.5, 1.25))]
@move("open", 1.2, (18,), "Red banner unrolls with a crack")
def heavenpiercer_red_banner():
    air(4, -4, 300, 900, 8, .6); m.put(c("creak_c", 0, .7, .7, low=3000), 2, -6, .3); m.strike(c("tree_hit", r=.8, low=2800), 9, -1, .4); m.strike(c("thump_a", r=.65, low=1500), 9, -1, .3); m.put(c("satin", 0, 1., .6, low=3500), 11, -5, .3); breath(8, 17.4, -6, 200, 1000)      # the lance is planted
    boom(18, 2, (100, 42), .7, (("cloth", 5, W(r=.5)), ("bow_a", 1, W(r=.7)), ("wing_a", 3, W(r=.6, low=4500))), .15); m.strike(c("cloth", r=.75), 20.2, -2, .4); m.strike(c("cloth", r=.65), 22.8, -4, .4)
    horn(D3, 19, 46, -5, .3, .8); horn(D3 * 1.5, 22, 48, -8, .3, .8); voices(18, 60, -6, .4, D3, 2400, (1, 1.25, 1.5, 2)); beat("satin", 20, 60, -7, 2.2, .7, 3500, .3, .4, 1.4); eagle(26, -12, .85, .9, 1.2)
    [(m.put(c("cloth", r=1.1 + .06 * i), 30 + 3 * i, -8, .4), m.put(tone("bowl_high", D4 * (1, 1.25, 1.5, 2)[i], d=2, low=4500), 30.3 + 3 * i, -7, .8)) for i in range(4)]      # ribbons round the arms
@move("open", 1., (18, 22), "Needle threads the first wound")
def heavenpiercer_threaded_needle():
    drawn(0, 9.4, -3); drawn(6, 17.4, 0, D4 * 1.5); rise_("glass_rub", D4, D4 * 3, 9, 17.4, -9, (1,), 5000)
    loose(18, 1, 1.05, .12); m.put(tone("glass_b", D4 * 2, d=1.4, low=6000), 18.3, -5, .8); m.put(c("cloth", r=.7), 19, -7, .4)      # the ring of torn air stays
    boom(22, 3, (120, 40), .7, (("sword_ring", 3, W(r=1., low=6000)), ("bow_a", 2, W(r=.9)), ("arrow_c", 2, W(r=.7))), .25); m.put(tone("glass_a", D4 * 3, d=1.4, low=6000), 22.2, -5, .9); air(24, -1, 2300, 500, 9, .25, "wind", .4, 1.2)
    for i in range(7): t = 25 + 1.35 * i; m.strike(c("arrow_wood", 0, .3, 1.1 + .05 * i, low=4500), t, -6 - .4 * i, .35); pluck(D4 * (1, 1.125, 1.25, 1.5, 1.875, 2, 2.5)[i], t, -7 - .3 * i, .7)      # stitch by stitch
    m.put(c("rope_slide", 0, .8, 1.1, low=4500), 34, -6, .3); pluck(D3, 37, -2, 1.4, .85, 1.1); shimmer(D4 * 2, 32, 48, 6, -14, "light", .8, 0)
@move("vault", 1.3, tuple(range(30, 49, 3)), "Window of heaven comes down")
def heavenpiercer_hail_of_panes():
    [m.put(tone("glass_rub", D4 * q, s=.6, d=1., a=.08, low=4500), .2 + 2.4 * i, -7 + .3 * i, .8) for i, q in enumerate((1, 1.25, 1.5, 2))]; voices(0, 68, -5, .4, D3, 2400, (1, 1.2, 1.5, 2)); hum(D3, 0, 30, -8, "bowl_sing", .8, (1, 1.5), low=2000)      # the sigil
    [m.put(c("ice_lake", .6 * i, .7, .75, low=4000), 12 + 3 * i, -5 + .6 * i, .5) for i in range(5)]; m.strike(c("ice_break", r=.6), 14, -5, .5); m.strike(c("shatter", r=.6, low=4500), 24, -4, .5); breath(15, 29, -4, 1500, 300, "wind", 2.)
    for i, t in enumerate(range(30, 49, 3)): big = (1, .3, .7, .2, .8, .4, .9)[i]; air(t - .8, -6 + big, 1700, 450, 4.5, .85); boom(t, -1 + 2.5 * big, (104 - 20 * big, 36), .5 + .4 * big, (("shatter", 2, W(r=.95 - .3 * big, low=6000)), ("ice_break", 1, W(r=.85 - .3 * big)), ("tree_hit", -2, W(r=.9 - .2 * big, low=2500))), .4); m.put(tone("glass_a", D4 * SCALE["minor"][i % 5] * 2, d=1.3, low=5500), t + .4, -8, .9)
    grains("shatter glass_a glass_b", 40, 68, 16, -10, (.8, 1.3), .7, low=5500, wet=.7); notes_("bowl_high", D4, (2, 1.5, 1.2, 1), 52, 4, -8, .5, 2.4)
@move("cave", 1.3, (28,), "Hole in the sky drags foes up")
def heavenpiercer_hole_in_the_blue():
    m.put(tone("glass_b", D4 * 4, d=1.4, low=5000), .3, -8, 1.); voices(0, 70, -5, .6, D3 / 2, 1600, (1, 1.5, 2, 2.4)); hum(D3, 0, 27, -8, "bowl_sing", .8, (1, 1.5), low=2000); [m.put(c("cloth", r=.5 - .05 * i, low=3000), 8 + 5 * i, -4 + i, .5) for i in range(4)]; breath(5, 27.4, -1, 130, 1300, "wind_howl", 2.); rumble(4, 34, -5, .8, .6)
    boom(28, 4, (72, 30), 1.4, (("cloth", 4, W(r=.33, low=3000)), ("thunder_a", 1, W(d=2.2, r=.6, low=2500)), ("wing_a", 2, W(r=.35, low=2500))), .1, wet=.5)
    bed("wind", 28, 64, 1, .7, 1., low=2600); beat("wind_howl", 28, 64, -2, 1.3, .9, 2400, .8, .5, 4.5); grains("stones leaves grass brick", 30, 60, 18, -8, (.8, 1.3), 1.2, low=4000, swell=3); rise_("bowl_sing", D3, D3 * 3, 30, 64.6, -7, (1, 1.5), 2600, .5)      # sucked up, higher and higher
    boom(65, -1.5, (110, 32), .6, (("door_slam", 2, W(r=.6, d=.9, low=2500)), ("cloth", 2, W(r=.55)), ("blop", 0, W(r=.45, low=1500))), .1); m.put(tone("glass_b", D4 * 4, d=1.6, low=5000), 68, -10, 1.2); air(68, -8, 500, 150, 12, .25)
@move("hall", 1.3, (18,), "Giant wings mantle over them")
def heavenpiercer_mantling_wings():
    voices(0, 74, -4, .4, D3, 2400, (1, 1.25, 1.5, 2)); m.put(c("creak_a", 0, 1.2, .4, low=1800), 0, -5, .4); m.put(c("creak_b", 0, 1., .4, low=2000), 6, -5, .4); wing(5, -5, .36); [m.put(c("satin", .4 * i, 1., .45 + .05 * i, low=3500), 3 + 3 * i, -3, .4) for i in range(4)]; breath(4, 17.4, -3, 120, 800); eagle(2, -11, .7, 1.1, 1.2)
    boom(18, 4, (78, 32), 1.2, (("wing_a", 5, W(r=.34, low=3200)), ("cloth", 4, W(r=.36, low=3000)), ("tree_hit", 0, W(r=.6, low=2200)), ("bowl_low", -1, W(r=.7, d=3.5))), .15, wet=.45)
    hum(D4, 18, 62, -7, "glass_rub", .3, (1, 1.25, 1.5), low=3200); bed("satin", 20, 58, -9, .4, .5, low=2500); [m.strike(c("wing_a", r=.5, low=1800), 28 + 8 * i, -9, .5) for i in range(3)]; notes_("bowl_high", D4, (1, 1.25, 1.5, 2), 24, 7, -8, .4, 2.6)      # quiet and warm under the feathers
    breath(48, 57.4, -6, 150, 900); boom(58, 0, (92, 36), .8, (("wing_a", 4, W(r=.45, low=4000)), ("swing_b", 2, W(r=.5))), .35); air(61, -1, 1100, 220, 14, .22, "wind", .4, 1.8); plumes(60, 78, 9, -10)
@move("open", 1.3, (34,), "Eagle drops the sun")
def heavenpiercer_sun_in_the_claws():
    hum(D4, 0, 33, -7, "glass_rub", .8, (1, 1.25, 1.5), low=4000); eagle(2, -4, .75, 1.2, 1.1); [wing(5 + 6 * i, -5 + .8 * i, .42 + .03 * i, i % 2) for i in range(4)]; bed("fire_bush", 0, 33, -5, .85, .9, low=3500); voices(4, 78, -5, .45, D3, 2400, (1, 1.25, 1.5, 2)); eagle(22, -5, .85, .8)
    m.strike(c("creak_b", r=.6, low=2500), 25, -6, .3); breath(20, 33.4, 0, 1700, 160, "torch", 2.); rise_("bowl_sing", D4 * 1.5, D3, 25, 33.4, -5, (1, 1.5), 2400)      # let go, it falls
    boom(34, 6, (70, 25), 1.8, (("fire_hit", 4, W(r=.5, low=4500)), ("fire_whoosh", 3, W(r=.55)), ("thunder_a", 1, W(d=2.4, r=.7, low=3500)), ("tree_hit", 1, W(r=.5, low=2500))), .05, wet=.4)
    air(39, 3, 1100, 160, 26, .2, "torch", .35, 1.9); bed("fire_bush", 34, 80, 0, .2, .7); bed("torch", 35, 62, -3, .2, .6, low=3000); rumble(34, 60, -4, .2); grains("fire_hit crackle", 40, 74, 14, -10, (.7, 1.1), .8, low=5000); bowl(D3, 35, -5, 4); eagle(56, -13, .75, 1.2, 1.5)
@move("open", 1.2, (26,), "Dawn eagle beats burning quills")
def heavenpiercer_thousand_quill_dawn():
    m.put(c("satin", .1, .6, .7, low=4000), 0, -6, .4)
    voices(0, 66, -4, .4, D3, 2500, (1, 1.25, 1.5, 1.875)); hum(D4, 0, 25, -6, "glass_rub", .9, (1, 1.25), low=4000); bed("fire_bush", 2, 25, -6, .9, .9, low=4000); [m.put(c("satin", .4 * i, 1., .5 + .04 * i, low=3500), 3 + 4 * i, -4, .4) for i in range(4)]; eagle(5, -5, .8, 1.); m.put(c("creak_a", .2, 1.2, .42, low=2000), 13, -4, .4); breath(10, 25.3, 0, 150, 1100, "wind", 2.2)      # the wings go far back
    boom(26, 5, (84, 28), 1.3, (("wing_a", 5, W(r=.36, low=4000)), ("fire_whoosh", 3, W(r=.6)), ("cloth", 3, W(r=.4)), ("fire_hit", 1, W(r=.65))), .07); eagle(27, -6, .85, 1.1)
    air(31, 2, 1800, 240, 24, .22, "torch", .35, 1.8); [m.put(c(("arrow_b", "arrow_c", "swing_a")[i % 3], r=.7 + .05 * (i * 3 % 7), low=5500), 28 + 1.1 * i, -5 - .3 * i, .4) for i in range(14)]; [m.strike(c("arrow_wood", r=.7 + .04 * i, low=4000), 33 + 1.7 * i, -7 - .4 * i, .4) for i in range(8)]
    bed("fire_bush", 28, 70, -3, .3, .8); beat("fire_bush", 28, 56, -4, 3, 1., 4500, .3, .3, 1.5); plumes(40, 68, 10, -10); bowl(D4, 30, -8, 3, .8, "bowl_high")

# ---- Primordial Dragon: the slowed roar, leather wings, embers and the heart, worn gold, moonstone
def roar(t, db, r=.45, d=1.7, low=2600, wet=.5, s=.05): x = c("tiger", s, d, r, low=low, a=.03); m.put(x * curve(len(x), (0, .3), (.2, 1), (.7, .7), (1, 0)), t, db, wet)
def heart(t, db): m.put(sub(.4, 62, 40), t, db, .15); m.put(sub(.3, 54, 38), t + 1.9, db - 3, .15)
def coin(t, db, r=1., k=0): m.strike(c(("metal_a", "jingle", "metal_b")[k % 3], 0, .5, r, low=6000), t, db, .5); m.put(tone("glass_b", 1175 * r, d=.4, low=6000), t, db - 6, .6)
def coins(t0, t1, n, db, dense=1., swell=0.): grains("metal_a metal_b jingle nuts chain_c", t0, t1, n, db, (.9, 1.5), dense, .5, 6000, .28, swell)
def leather(t, db, r=.4): m.strike(c("wing_a", r=r, low=3000), t, db, .4); m.strike(c("cloth", r=r + .05, low=2500), t, db - 2, .4)
def ember(t0, t1, db, peak=.4, r=.8): bed("fire_bush", t0, t1, db, peak, r); grains("crackle", t0, t1, max(3, int((t1 - t0) / 4)), db - 5, (.7, 1.1), 1, low=4500)
def bone(t, db, r=.7, k=0): m.strike(c(("tree_hit", "arrow_wood", "thump_b", "creak_b")[k % 4], 0, .9, r, low=3000), t, db, .45)
def moonstone(t, db, r=.6, k=0): m.strike(c(("ice_rock", "brick", "ice_break")[k % 3], r=r, low=4000), t, db, .5); m.put(tone("bowl_high", D4 * (1, 1.2, 1.5)[k % 3], d=1.6, low=4000), t, db - 6, .8)
def old(t0, t1, db, peak=.6): hum(73.4, t0, t1, db, "bowl_low", peak, (1, 1.5)); voices(t0, t1, db - 2, peak, 73.4, 1100, (1, 1.2, 2))
@move("cave", 1., (14,), "Wave of gold breaks")
def primordial_hoard_cleave():
    m.put(c("sword_draw", 0, 1.2, .6, low=5000), 0, -5, .3); m.put(c("slide", 0, 1.1, .55, low=2200), 1, -3, .3); rumble(0, 16, -4, .8, .7); coins(1, 13, 14, -9, 1.7, 7); breath(3, 13.4, -4, 150, 1100); roar(1, -11, .4, 1.2, 1200)      # the blade drags the hoard up
    boom(14, 3, (92, 36), .9, (("swing_b", 3, W(r=.5)), ("chain_a", 3, W(r=.7, low=5500)), ("splash_big", -2, W(r=.7, d=1.2, low=3000)), ("sword_ring", 0, W(r=.6, low=4500))), .12)
    air(17.5, -1, 1300, 280, 12, .25); [coin(15.5 + 1.1 * i, -3 - .6 * i, .7 + .08 * (i * 3 % 7), i) for i in range(12)]; coins(17, 38, 24, -7, .7); m.strike(c("gong", 0, 1.4, 1.1, low=4000), 22, -9, .6)      # goblets, a crown
    bed("nuts", 24, 46, -9, .3, .9, low=5000); ember(16, 40, -12); bowl(D3, 15, -8, 2.6)
@move("open", 1., (14,), "Dragon wings clap")
def primordial_wingclap():
    m.put(c("creak_a", 0, 1., .4, low=1800), 0, -3, .4); [m.put(c("satin", .5 * i, .8, .4, low=2200), .5 + 3 * i, -3, .4) for i in range(2)]; leather(5, -3, .36); roar(2, -9, .42, 1.3, 1300); breath(3, 13.4, 0, 110, 800, "wind", 2.)
    boom(14, 6, (84, 26), 1.2, (("wing_a", 5, W(r=.42, low=4000)), ("door", 2, W(r=.7, low=3000)), ("thunder_b", 1, W(d=.9, r=.85, low=4000)), ("cloth", 4, W(r=.4))), .06)
    air(18, 3, 1200, 150, 20, .18, "wind", .35, 1.9); air(20, -3, 800, 200, 16, .25, "torch"); leather(24, -6, .45); ember(16, 44, -8, .25); rumble(14, 32, -5, .15); grains("satin cloth", 24, 40, 6, -12, (.4, .6), .8, low=2500); old(12, 46, -10, .3)
@move("open", .9, (8,), "Ember dragon skims the ground")
def primordial_low_flight():
    roar(0, -4, .55, 1.2, 2200); breath(0, 7.5, -1, 130, 1300, "torch", 1.5); leather(3.5, -3, .5)
    boom(8, 3, (100, 34), .8, (("fire_whoosh", 4, W(r=.6)), ("wing_a", 3, W(r=.5, low=3500)), ("fire_hit", 1, W(r=.75))), .15); air(12, 2, 350, 1700, 15, .4, "torch", .35, 1.7); air(12.4, 0, 250, 1100, 14, .4)
    leather(14.5, -4, .55); leather(20.5, -6, .5); bed("grass", 9, 22, -7, .4, 1.2, low=3500); [m.put(c("fire_whoosh", .1, .6, 1. + .05 * i, low=4000), 12 + 2 * i, -7 - .4 * i, .3) for i in range(6)]; ember(10, 38, -3, .4, .85); roar(19, -11, .4, 1.2, 1400, .9)
@move("cave", 1., (14,), "Old dragon hide splits")
def primordial_shed_hide():
    old(0, 52, -8, .4); bed("pages", 0, 13, -3, .8, .5, low=3000); bed("leaves", 0, 13, -6, .7, .6, low=3500); [m.put(c("wicker", .7 * i, .7, .5 + .05 * i, low=2200), 1 + 3.2 * i, -5, .4) for i in range(4)]; breath(2, 13.4, -8, 120, 500)      # dry skin stands up, hollow
    boom(14, 2, (80, 38), .9, (("cloth", 4, W(r=.4, low=3000)), ("door", -1, W(r=.55, d=1., low=1800)), ("page_a", 2, W(r=.45, low=3500)), ("bowl_low", -3, W(r=.6, d=3))), .2, wet=.5)
    bed("wind", 16, 40, -11, .5, .5, low=900); [m.strike(c("thump_a", r=.65, low=1300), 21 + 6 * i, -6 - i, .6) for i in range(2)]; bed("pages", 18, 38, -10, .5, .5, low=2200); heart(27, -7)
    m.put(c("splinter", 0, 1.4, .8, low=4000), 33, -4, .4); boom(40, -3, (96, 42), .6, (("splinter", 3, W(r=.8, d=1., low=4500)), ("page_b", 2, W(r=.55)), ("wing_a", 1, W(r=.6))), .4, thud=-7); [m.put(c(("page_a", "page_c", "page_b")[i % 3], r=.65 + .06 * i, low=4500), 42 + 1.8 * i, -6 - .7 * i, .4) for i in range(7)]; air(43, -5, 900, 250, 14, .25)
@move("cave", 1., (20,), "Bone-bladed tail hammers down")
def primordial_tail_reaper():
    [bone(1 + 1.7 * i, -9 + .5 * i, .55 + .03 * i, i) for i in range(9)]; bed("grind", 0, 17, -5, .7, .45, low=1400); m.put(c("chain_b", 0, 1.6, .5, low=2500), 1, -7, .3); roar(4, -7, .4, 1.5, 1400); air(18.8, 1, 130, 900, 12, .9, "wind", .35, 1.7)      # segment by segment it bends over
    boom(20, 6, (76, 25), 1.4, (("tree_hit", 3, W(r=.5, low=3000)), ("brick", 3, W(r=.45)), ("sword_ring", 0, W(r=.42, low=3500)), ("collapse", 0, W(d=1.4, r=.8, low=3000))), .08)
    [m.strike(c(("brick", "ice_break", "thump_a", "stones")[i % 4], 0, .9, .5 + .05 * i, low=3000), 23 + 2 * i, -2 - 1.2 * i, .4) for i in range(6)]; rumble(20, 42, -3, .2, .7); grains("stones brick coal", 28, 48, 10, -9, (.6, .9), .7, low=3000); m.put(c("slide", 0, 1.2, .5, low=1800), 34, -7, .4); ember(22, 48, -13); bowl(73.4, 21, -8, 3)
@move("cave", .9, (14,), "Two claws rake molten cuts")
def primordial_crossed_claws():
    roar(0, -3, .5, 1.4, 2200); leather(3, -7, .5); [bone(4 + 1.2 * i, -8, .9 + .08 * i, 3) for i in range(4)]; breath(3, 13.4, -4, 200, 1300, "torch"); air(12.6, -2, 300, 1600, 8, .85)
    boom(14, 2, (106, 38), .8, (("sword_slide", 2, W(r=.6, d=.7, low=4500)), ("swing_b", 3, W(r=.6)), ("fire_hit", 2, W(r=.8)), ("brick", 0, W(r=.65))), .15)
    for i in range(7): m.strike(c(("swing_a", "sword_slide")[i % 2], 0, .4, .62 + .07 * (i * 2 % 5), low=4500), 15.1 + .75 * i, -3 - .5 * i, .35)      # eight claws, eight cuts
    air(19, -1, 1500, 250, 12, .2, "torch"); m.put(c("steam", .2, 1.4, .55, low=2500), 21, -8, .4); [m.put(c("blop", 0, .4, .55 + .07 * i, low=1800), 23 + 2.7 * i, -7 - .6 * i, .4) for i in range(5)]; ember(16, 42, -4, .3); roar(22, -12, .42, 1.1, 1300, .8)
@move("cave", .9, (16, 21, 26), "Dragon jaw coughs burning coal")
def primordial_coal_spit():
    bone(.8, -5, .5, 3); m.put(c("creak_a", .3, .8, .5, low=2200), 1, -5, .3); bed("stove", 0, 16, -4, .6, .7, low=2200); m.put(c("coal", 0, 1., .7, low=3000), 4, -5, .3); breath(2, 8, -6, 120, 700, "torch")
    for i, t in enumerate((9, 14, 19)): roar(t - .4, -4, .72 + .07 * i, .45, 2000, .4, .1); m.strike(c("fire_whoosh", .05, .8, .8 + .06 * i, low=3500), t, -4, .3); m.strike(c("thump_b", r=.7, low=1200), t, -5, .3); beat("torch", t, t + 7, -6, 9, .55, 1800, .6, .3)      # a cough, a lump rolls away
    for i, t in enumerate((16, 21, 26)): boom(t, 1 + .6 * i, (100 - 6 * i, 36), .7, (("fire_hit", 3, W(r=.8 - .07 * i)), ("coal", 1, W(r=.65, d=.8, low=3500)), ("brick", 1, W(r=.7 - .05 * i, low=3500))), .35)
    ember(17, 46, -4, .4, .8); grains("coal stones", 27, 44, 8, -10, (.6, .9), .7, low=2800); m.put(c("steam", .4, 1.2, .5, low=1800), 32, -11, .4)
@move("cave", 1., (18,), "Dragon jaws snap shut")
def primordial_jaw_snare():
    old(0, 48, -9, .5); [m.strike(c("ratchet", .06 * i, .16, .7, low=3500), 1 + 2.2 * i, -7 + .3 * i, .4) for i in range(6)]; m.put(c("hinge", 0, 1.1, .5, low=2000), 2, -7, .4); m.put(c("creak_a", .2, 1.1, .4, low=1800), 6, -4, .4); breath(4, 17.4, -6, 140, 900); hum(D3, 2, 18, -9, "glass_rub", .9, (1, 1.5), low=2500)      # it opens and is set
    boom(18, 4, (102, 34), .8, (("gate", 1, W(r=.8, d=1., low=3500)), ("tree_hit", 3, W(r=.85, low=3500)), ("iron_bar", 1, W(r=.7, low=3500)), ("bow_a", 0, W(r=.5))), .08); [bone(18.9 + .7 * i, -5 - i, 1.1 - .1 * i, 1) for i in range(4)]
    m.put(c("slide", 0, 1.2, .5, low=2200), 23, -2, .3); m.put(c("chain_b", 0, 1.6, .6, low=3000), 23, -6, .3); roar(23, -6, .45, 1.4, 1600); [m.strike(c("stones", .4 * i, .5, .8, low=3000), 25 + 2.4 * i, -8, .3) for i in range(5)]
    boom(39, -2, (90, 40), .5, (("tree_hit", 2, W(r=.7, low=2500)), ("creak_b", 1, W(r=.6, low=2500))), .4); m.strike(c("creak_b", r=.5, low=2200), 43, -6, .4); bowl(D3, 19, -8, 2.6)      # it chews once
@move("cave", 1.2, (18,), "Ancient dragon roars down kings")
def primordial_king_silencer():
    rumble(0, 20, -3, .85, .6); breath(1, 17, 1, 80, 800, "wind", 2.); [bone(1 + 3 * i, -8, .5, 3 - i % 2) for i in range(4)]; x = c("tiger", 0, 1.6, .36, low=800); m.put(x * curve(len(x), (0, 0), (.8, 1), (1, .2)), 1, -5, .3); old(0, 54, -8, .4)
    boom(18, 4, (84, 27), 1.6, (("tiger", 5, W(r=.5, low=3500)), ("thunder_a", 1, W(d=2, r=.6, low=2500)), ("wing_a", 0, W(r=.4, low=2000))), .05, wet=.5); roar(18.4, 3, .38, 1.7, 2600, .6, .02); roar(19, -1, .62, 1.6, 3200, .7)
    x = loop("wind_howl", 1.5, .6); u = np.linspace(0, 1, len(x)); m.put(lp(x, 1600) * (.4 + .6 * np.sin(2 * np.pi * 9 * u * 1.5) ** 2) * curve(len(x), (0, 0), (.1, 1), (1, 0)), 18, 0, .5); air(22, 0, 900, 130, 26, .2, "wind", .4, 1.9)      # the air shakes in shells
    [(coin(36 + 3.4 * i, -5 - i, .6 + .08 * i, i), m.put(c("nuts", 1.1 * i, .9, .75 + .05 * i, low=4500), 36.6 + 3.4 * i, -9, .5)) for i in range(4)]; bed("grass", 20, 44, -8, .2, .8, low=2500)      # small crowns fall and roll
@move("vault", 1.3, (20,), "Little dragon sleeps on warm gold")
def primordial_hoard_warmth():
    coins(0, 16, 10, -11, .8); voices(0, 64, -4, .42, D3, 2200, (1, 1.25, 1.5, 2)); bed("fire_bush", 2, 64, -7, .4, .8, low=3000); breath(6, 19, -8, 120, 500, fall=4); hum(D3, 0, 60, -8, "bowl_low", .4, (1, 1.5)); heart(4, -10); heart(12, -9)
    boom(20, 0, (78, 44), .9, (("fire_whoosh", 2, W(r=.5, low=2800)), ("chain_a", 0, W(r=.8, low=4500)), ("bowl_low", 1, W(r=.9, d=4)), ("bowl_high", -1, W(r=.6, d=3, low=4500))), .35, thud=-8, wet=.55)
    [roar(26 + 12 * i, -13, .75, .9, 900, .7) for i in range(3)]; [air(28 + 12 * i, -7, 180, 700, 12, .5, "torch", .4) for i in range(3)]      # it breathes in its sleep
    [(coin(25 + 5 * i, -9 - .4 * i, .8 + .05 * i, 1), m.put(tone("bowl_high", D4 * (1, 1.25, 1.5, 2, 1.5, 1)[i], d=2.4, low=4500), 25.2 + 5 * i, -7 - .4 * i, .8)) for i in range(6)]; grains("crackle", 22, 60, 8, -13, (.8, 1.1), 1, low=4000)
@move("cave", 1.4, (28,), "Dragon ribs close into a dark hall")
def primordial_nest_of_dusk():
    old(0, 88, -4, .45); rumble(0, 34, -2, .8, .55); bed("grind", 0, 27, -3, .8, .4, low=1300); [bone(2 + 2.1 * i, -6 + .4 * i, .42 + .025 * i, i) for i in range(12)]; [m.put(c("creak_a", .5 * i, .9, .36, low=1600), 5 + 5 * i, -5, .5) for i in range(4)]; breath(10, 27.4, -3, 700, 90, "wind_howl", 2.)      # twelve ribs
    boom(28, 5, (70, 25), 1.8, (("tree_hit", 3, W(r=.42, low=2600)), ("door", 2, W(r=.42, low=1800)), ("fire_whoosh", 0, W(r=.42, low=2500)), ("gong", 0, W(r=.42, d=2.2, low=1200))), .1, wet=.55); roar(30, -4, .34, 1.7, 1300, .8)
    [heart(38 + 9 * i, -1 - .7 * i) for i in range(6)]; ember(30, 88, -4, .4, .6); bed("wind_howl", 32, 86, -9, .4, .5, low=900); [m.strike(c("fire_whoosh", .1, .9, .55, low=2200), 38.4 + 9 * i, -6 - .5 * i, .4) for i in range(5)]; [m.strike(c("ice_break", r=.45, low=2200), 44 + 14 * i, -8, .5) for i in range(3)]      # the heart of embers
@move("vault", 1.2, (26,), "Bitten piece of the moon falls")
def primordial_moonfall_bite():
    hum(D4, 0, 26, -7, "bowl_sing", .6, (1, 1.2), low=2200); voices(0, 54, -8, .5, D3, 1500, (1, 1.2, 1.5)); bone(3, -3, .55, 0); roar(1, -8, .4, 1., 1300); m.strike(c("ice_break", r=.42, low=3000), 7, -2, .5); m.strike(c("brick", r=.45, low=2500), 7.2, -3, .5); [moonstone(9 + 1.8 * i, -9, .7 + .06 * i, i) for i in range(3)]; bed("grind", 7, 18, -6, .4, .45, low=1500)      # bitten off
    beat("wind", 11, 26, 0, 2., .8, 1500, .95, .3, 5); breath(10, 25.4, 0, 900, 120, "wind_howl", 2.)
    boom(26, 6, (74, 25), 1.5, (("ice_break", 3, W(r=.42)), ("brick", 2, W(r=.42)), ("thunder_a", 1, W(d=2, r=.62, low=2800)), ("bowl_high", -2, W(r=.4, d=3, low=3500))), .06, wet=.45)
    [moonstone(29 + 2.1 * i, -2 - 1.1 * i, .5 + .05 * i, i) for i in range(7)]; rumble(26, 46, -4, .2, .6); shimmer(D4 * 2, 32, 58, 12, -11, "minor", .8, 0); air(33, -3, 700, 180, 18, .2); bed("rain_drops", 34, 58, -14, .3, 1.2, low=5000)      # silver dust
@move("vault", 1., (16, 20, 24, 28), "Moon shards flock and dive")
def primordial_shard_flock():
    voices(0, 44, -9, .4, D3, 1700, (1, 1.2, 1.5)); hum(D4, 0, 16, -9, "bowl_sing", .8, (1, 1.2), low=2400); [m.strike(c(("ice_crack", "ice_rock")[i % 2], 0, .5, .8 + .08 * i, low=4500), .6 + 1.3 * i, -5, .45) for i in range(4)]
    beat("flock", 4, 26, -2, 9, .85, 3800, .4, .4, 13); beat("stones", 5, 22, -9, 12, 1.2, 4500, .5, .4); air(8, -4, 400, 1300, 10, .6); [m.put(tone("glass_a", D4 * 2 * q, d=.8, low=5000), 6 + 1.5 * i, -10, .8) for i, q in enumerate((1, 1.2, 1.5, 1.8))]
    for i, t in enumerate((16, 20, 24, 28)): air(t - .6, -4, 2000, 500, 4.5, .85); boom(t, 1 + .4 * i, (108 - 6 * i, 40), .55, (("ice_rock", 3, W(r=.75 - .05 * i)), ("shatter", 0, W(r=.8 - .05 * i, low=5000)), ("arrow_wood", 0, W(r=.7))), .4); m.put(tone("bowl_high", D4 * (1.8, 1.5, 1.2, 1)[i], d=1.6, low=4500), t + .3, -6, .8)
    grains("shatter ice_rock glass_b", 29, 46, 9, -11, (.8, 1.2), .7, low=5000, wet=.6); shimmer(D4 * 2, 30, 50, 7, -13, "minor", .8, 0)
@move("cave", 1.2, (20,), "Moon tide closes its hand")
def primordial_tidal_grip():
    bed("stream", 0, 20, -2, .85, .6, low=3000); breath(0, 19.4, -2, 90, 700, "deep", 1.8); breath(4, 19.4, -4, 150, 900, "wind"); [m.strike(c("splash_s", 0, 1., .6 + .05 * i, low=3000), 3 + 4 * i, -5, .4) for i in range(4)]; hum(D3, 0, 52, -7, "bowl_sing", .4, (1, 1.2, 1.5), low=1800); bowl(D4, 4, -7, 3, .8, "bowl_high")      # the flood runs together
    boom(20, 4, (76, 30), 1.2, (("splash_big", 5, W(r=.55, d=2, low=4000)), ("wing_a", 1, W(r=.4, low=2000)), ("blop", 2, W(r=.4, low=1800)), ("thump_a", 2, W(r=.5))), .15)
    beat("stream", 21, 40, -3, 2., .5, 2200, .4, .4, 4.); m.put(c("slide", 0, 1.2, .45, low=1500), 23, -6, .4); [m.put(c("bubbles", .8 * i, .8, .6, low=2200), 24 + 4 * i, -8, .4) for i in range(4)]; m.put(sub(1.2, 48, 66), 24, -5, .3)
    m.strike(c("splash_big", 0, 2., .7, low=3500), 41, -1, .4); bed("rain_drops", 42, 60, -8, .2, .8, low=3500); [m.strike(c("splash_s", 0, .8, .8 + .08 * i, low=3500), 44 + 3 * i, -8 - i, .5) for i in range(4)]; shimmer(D4, 26, 54, 7, -13, "minor", 1, 0)
@move("vault", 1., (12,), "Moon crescents circle")
def primordial_crescent_guard():
    [moonstone(.6 + 2.8 * i, -6, .5 + .06 * i, i) for i in range(3)]; [m.put(c("sword_slide", .1, .7, .5 + .08 * i, low=3500), 1 + 2.8 * i, -6, .4) for i in range(3)]; breath(2, 11.4, -4, 150, 900)
    boom(12, 2, (90, 40), .8, (("sword_ring", 2, W(r=.42, low=4000)), ("ice_rock", 2, W(r=.55)), ("swing_b", 3, W(r=.45)), ("bowl_high", 0, W(r=.5, d=3, low=4000))), .2, wet=.45)
    [(air(16 + 3.7 * i, -1 - .2 * i, 250 + 90 * (i % 3), 900 + 200 * (i % 3), 6, .5, "wind", .35), m.put(tone("bowl_high", D3 * (1, 1.2, 1.5)[i % 3] * 2, d=1.2, low=3000, a=.05), 15.6 + 3.7 * i, -9, .7)) for i in range(7)]      # heavy turns, three heights
    [(m.strike(c("sword_clash", r=.6 + .08 * i, low=4500), 22 + 8 * i, -4, .4), grains("fuse", 22 + 8 * i, 25 + 8 * i, 3, -9, (.9, 1.2), .7, low=5500, d=.2)) for i in range(2)]; hum(D3, 12, 48, -9, "bowl_sing", .4, (1, 1.2), low=1800)
    boom(42, -2, (98, 40), .7, (("swing_b", 3, W(r=.45)), ("sword_ring", 0, W(r=.5, low=4000))), .4, thud=-6); air(45, -2, 1200, 250, 12, .25)
@move("vault", 1., (14,), "Pearl fang shoots out")
def primordial_pearl_fang():
    m.put(c("sword_draw", 0, 1.4, .7, low=5000), 0, -4, .4); roar(1, -7, .48, 1.1, 1600); rise_("bowl_sing", D3, D4 * 1.5, 3, 13.4, -6, (1, 1.5), 3000); [m.put(c("creak_b", 0, .5, .5 + .1 * i, low=2500), 5 + 2.4 * i, -6 + i, .4) for i in range(3)]; breath(3, 13.4, -4, 180, 1300)
    boom(14, 3, (116, 36), .8, (("sword_ring", 2, W(r=.6, low=5000)), ("tree_hit", 2, W(r=.8, low=3500)), ("arrow_c", 2, W(r=.5)), ("ice_rock", 1, W(r=.7))), .08); air(17.5, 1, 1900, 280, 13, .2, "wind", .4)
    hum(D4 * 1.5, 14, 32, -6, "glass_rub", .15, (1, 1.25), low=3500); notes_("bowl_high", D4, (2, 1.5, 1.25, 1), 16, 2, -6, .5, 2.); [m.strike(c(("ice_crack", "ice_break")[i % 2], 0, .6, .8 - .04 * i, low=4000), 25 + 1.7 * i, -4 - .5 * i, .45) for i in range(6)]      # it cracks from the tip
    grains("stones ice_rock shatter", 28, 44, 10, -9, (.8, 1.2), .8, low=4500); shimmer(D4 * 2, 20, 42, 7, -13, "light", .8, 0)
@move("vault", 1.3, (20,), "First flame is kindled")
def primordial_kindle_the_age():
    m.put(c("grind", 0, 1.4, .5, low=1800), 0, -4, .4); [bone(1.4 + 2.4 * i, -5, .5 + .05 * i, i % 2) for i in range(3)]; m.strike(c("brick", r=.5, low=2200), 9, -3, .4); [m.strike(c("match", .95, .3, .8, low=4000), 12 + 2.6 * i, -7, .4) for i in range(2)]; breath(8, 19.4, -6, 120, 700, "torch"); old(0, 60, -8, .5); heart(4, -8); heart(13, -6)
    boom(20, 1, (80, 38), 1.1, (("fire_whoosh", 5, W(r=.5, low=3500)), ("fire_hit", 1, W(r=.6, low=3500)), ("bowl_low", 0, W(r=.68, d=4))), .2, thud=-5, wet=.5)
    bed("fire_bush", 20, 64, -3, .3, .7); bed("torch", 21, 60, -8, .3, .6, low=2200); voices(20, 66, -4, .4, D3, 2200, (1, 1.25, 1.5, 2))
    for i in range(4): t = 28 + 5 * i; m.put(c("fire_whoosh", .1, .8, .85 + .07 * i, low=4000), t - 2, -5, .4); m.strike(c("match", .95, .5, .9 + .05 * i, low=4500), t, -7, .4); bowl(D4 * (1, 1.25, 1.5, 2)[i], t, -7, 2.4, .8, "bowl_high")      # brand after brand is handed on
@move("cave", 1.3, (30,), "Last ember bursts")
def primordial_last_ember():
    bed("fire_bush", 0, 18, -3, .15, .9); breath(0, 16, -3, 1200, 100, "torch", 1.2); [m.strike(c(("brick", "ice_rock", "coal")[i % 3], 0, .8, .5 + .04 * i, low=2500), 2 + 1.9 * i, -5 + .3 * i, .4) for i in range(9)]; bed("grind", 2, 21, -6, .7, .4, low=1300); hum(73.4, 4, 29, -9, "bowl_low", .9, (1, 1.0667))
    [heart(t, g) for t, g in ((8, -7), (14, -5), (19.5, -3), (24.6, -2))]; m.put(tone("glass_rub", D4, s=.5, d=1., a=.3, low=2000), 21, -13, .8)      # a last red point, almost silence
    boom(30, 8, (68, 23), 2., (("fire_hit", 4, W(r=.45, low=4500)), ("thunder_a", 2, W(d=3, r=.62, low=3200)), ("ice_break", 3, W(r=.45)), ("fire_whoosh", 3, W(r=.45))), .04, wet=.4); roar(32, -2, .36, 1.7, 2000, .6)
    air(37, 4, 1000, 130, 32, .2, "torch", .35, 2.); bed("fire_bush", 30, 78, 1, .2, .6); rumble(30, 66, -1, .2, .6); beat("torch", 33, 70, -3, 2.2, .5, 2500, .3, .3, 1.2); grains("brick stones coal fire_hit", 33, 66, 18, -8, (.5, .9), .7, low=3000); [m.put(c("fire_whoosh", 0, 1.3, .5 + .04 * i, low=2800), 38 + 6 * i, -5 - i, .3) for i in range(4)]
@move("vault", 1.4, (26,), "Old dragon stands up again")
def primordial_true_shape():
    [bowl(D3 * q, .2 + 2.6 * i, -6, 2.6) for i, q in enumerate((1, 1.2, 1.5, 2))]; [m.put(c("fuse", .5 * i, .7, .8, low=4500), .5 + 2.6 * i, -10, .5) for i in range(4)]; old(0, 82, -3, .4); rumble(4, 30, -3, .85, .55); [heart(5 + 5.5 * i, -5 + i) for i in range(4)]; breath(6, 25.4, 0, 80, 900, "wind", 2.); m.put(c("creak_a", 0, 1.6, .34, low=1500), 10, -3, .5); leather(18, -3, .34)      # sigil, then it rises
    boom(26, 5, (72, 25), 1.8, (("wing_a", 5, W(r=.32, low=3000)), ("fire_whoosh", 3, W(r=.45)), ("thunder_a", 1, W(d=2.4, r=.55, low=2600)), ("gong", 0, W(r=.45, d=2.2, low=1500))), .08, wet=.5); roar(28, 2, .36, 1.7, 2800, .7); roar(29, -2, .52, 1.6, 3000, .8)
    voices(26, 86, -3, .4, D3, 2200, (1, 1.2, 1.5, 2)); ember(28, 84, -5, .4, .65); m.put(c("creak_a", .8, 1.4, .36, low=1500), 48, -7, .5); breath(50, 63, -3, 900, 130, "torch", 1.8)      # bows its head and flows in
    m.strike(c("fire_whoosh", r=.5, low=3000), 64, -1, .5); m.put(sub(1., 72, 34), 64, -2, .3); [heart(66 + 5.5 * i, -4 - i) for i in range(3)]; [bowl(D4 * q, 65 + 3 * i, -8, 2.6, .8, "bowl_high") for i, q in enumerate((1, 1.5, 2))]
@move("vault", 1.2, tuple(round(28 + 20 / 9 * i, 2) for i in range(10)), "Dead kings' crowns rain")
def primordial_dead_crowns():
    m.put(tone("glass_rub", D3 * 2, s=.6, d=1.2, low=3000), 0, -7, .8); m.strike(c("iron_bar", 0, .8, .5, low=2500), .5, -8, .6)      # one far crown is struck
    [bowl(D3 * q, .2 + 3 * i, -6, 3, .8, "bell" if i == 0 else "bowl_low", 2200) for i, q in enumerate((1, 1.2, 1.5))]; voices(0, 74, -4, .45, D3 / 2, 1600, (1, 1.2, 2, 3)); breath(8, 27.4, -3, 900, 150, "wind_howl", 2.); rumble(6, 30, -6, .8, .6); [m.put(c("fire_whoosh", 0, 1., .6, low=2200), 11 + 5 * i, -8, .5) for i in range(3)]      # ghost flames
    for i in range(10):
        t = round(28 + 20 / 9 * i, 2); big = (1, .3, .7, .2, .85, .4, .75, .1, .6, .95)[i]; what = ("iron_bar", "sword_ring", "gong", "tree_hit", "bell")[i % 5]      # iron, thorn, jewelled, bone, wreath
        boom(t, -1 + 2.4 * big, (108 - 24 * big, 38), .35 + .35 * big, ((what, 3, W(d=1.4, r=.85 - .25 * big, low=4500)), (("brick", "thump_a")[i % 2], 1, W(r=.75 - .2 * big, low=3000))), .45)
    [(m.put(c("nuts", .7 * i, 1.4, .6 + .06 * i, low=4000), 44 + 4.5 * i, -4 - i, .5), m.strike(c(("metal_b", "gate")[i % 2], 0, .8, .6 + .05 * i, low=3500), 51 + 4.4 * i, -6 - i, .5)) for i in range(5)]; [m.put(c("torch", .4 * i, .5, .7, low=1800), 54 + 4 * i, -9 - i, .6) for i in range(4)]; bowl(D3, 50, -6, 4, .8)      # they roll, tip over, the flames go out
@move("cave", 1.3, (28,), "Giant tail coils and crushes")
def primordial_age_coil():
    old(0, 80, -5, .5); rumble(0, 74, -2, .4, .55); m.strike(c("collapse", 0, 1.6, .6, low=2500), 3, -3, .4); m.strike(c("brick", r=.45, low=2200), 3.4, -2, .4); bed("grind", 3, 27, -2, .7, .42, low=1500); [bone(5 + 1.7 * i, -7 + .3 * i, .42 + .02 * i, i) for i in range(13)]; [m.strike(c("metal_b", 0, .5, .5 + .04 * i, low=2800), 8 + 4.5 * i, -9, .4) for i in range(4)]; beat("wind", 6, 27, -3, 1., .6, 900, .9, .3, 2.2)      # out of the ground, once and a half round
    boom(28, 5, (72, 25), 1.5, (("tree_hit", 3, W(r=.42, low=2600)), ("creak_b", 3, W(r=.36, low=2200)), ("thump_a", 3, W(r=.42)), ("collapse", 0, W(d=1.6, r=.6, low=2500))), .1); roar(29, -3, .36, 1.6, 1700, .6)
    for i, t in enumerate((38, 47)): m.put(c("creak_a", .7 * i, 1., .34 + .03 * i, low=1700), t - 5, -2, .4); m.put(c("rope_slide", 0, 1., .4, low=1500), t - 5, -4, .3); boom(t, .5 - 1.5 * i, (76, 28), 1., (("thump_a", 3, W(r=.45)), ("tree_hit", 2, W(r=.48, low=2400)), ("splinter", 0, W(d=1., r=.6, low=2600))), .3)      # three heaves in all
    bed("grind", 56, 82, -4, .4, .4, low=1300); grains("stones brick coal", 50, 80, 14, -8, (.5, .8), .8, low=2500); m.put(c("collapse", 1.5, 2.2, .7, low=2000), 60, -6, .4); bowl(73.4, 30, -7, 4)

# ---- Last Bulwark: grinding stone, gates, iron, chains, heavy cloth, voices on G and C
G2, C3 = 98., 130.8
def stone(t, db, r=.6, k=0): m.strike(c(("brick", "thump_a", "tree_hit", "thump_b")[k % 4], r=r, low=3200), t, db, .4)
def iron(t, db, r=.7, k=0, low=4000): m.strike(c(("gate", "iron_bar", "metal_b", "sword_clash")[k % 4], 0, .9, r, low=low), t, db, .45)
def latch(t, db, r=.8): m.strike(c("ratchet", .05, .25, r, low=4000), t - .8, db - 5, .4); m.strike(c("metal_b", 0, .5, r - .2, low=4000), t, db, .4)
def sigil(t, db, hz=C3 * 2, d=2.4): m.put(tone("bowl_high", hz, d=d, low=4000), t, db, .8); m.put(tone("bowl_low", hz / 2, d=d), t, db - 3, .7)
def flag(t, db, r=.6): m.strike(c("cloth", r=r, low=4500), t, db, .4); m.strike(c("wing_a", r=r + .15, low=3500), t, db - 5, .3)
def wall(t0, t1, db, peak=.5, notes=(1, 1.5, 2)): voices(t0, t1, db, peak, G2, 1700, notes)
def scree(t0, t1, n, db): grains("stones brick slide coal", t0, t1, n, db, (.6, 1.), .7, low=3500)
@move("small", .9, (12,), "Castle gate is thrown shut")
def bulwark_gate_slam():
    m.put(c("hinge", 0, 1.1, .5, low=2500), 0, -2, .4); m.put(c("barn_door", 0, .9, .7, low=2500), 1, -4, .3); m.put(c("creak_a", 0, .8, .5, low=2200), 2, -4, .4); iron(1, -8, 1., 2); breath(2, 11.4, -2, 140, 900)
    boom(12, 6, (88, 30), 1.1, (("door", 4, W(r=.65, low=4000)), ("gate", 3, W(r=.6, d=1.6, low=4000)), ("tree_hit", 3, W(r=.65, low=3000)), ("door_slam", 2, W(r=.6))), .06)
    air(15, 0, 1100, 220, 11, .2); m.strike(c("metal_b", 0, .6, .6, low=3500), 14.4, -3, .4); m.strike(c("metal_a", 0, .5, .55, low=3500), 15.8, -6, .4); [latch(20 + 4 * i, -1 - i, .7 + .08 * i) for i in range(3)]; stone(24.3, -6, .6, 1)      # knockers, then the bolts
    scree(18, 38, 8, -9); wall(10, 42, -11, .3); bed("wind", 14, 36, -13, .2, .7, low=900)
@move("open", 1.2, (16,), "War standard drives into stone")
def bulwark_bannerfall():
    breath(0, 15.4, -1, 1100, 180, "wind", 1.9); beat("satin", 0, 16, -4, 7, .7, 3500, .9, .3, 12); wall(0, 56, -6, .4); iron(1, -9, .9, 2); rise_("bowl_sing", C3 * 2, G2, 3, 15.4, -9, (1, 1.5), 1800)
    boom(16, 4, (90, 32), 1., (("iron_bar", 3, W(r=.55, low=4000)), ("brick", 3, W(r=.55)), ("tree_hit", 2, W(r=.7, low=3000)), ("sword_ring", -2, W(r=.45, low=3500))), .1)
    flag(21, 1, .42); flag(23.6, -3, .5); flag(27, -5, .55); beat("satin", 20, 56, -7, 1.7, .55, 2800, .3, .4, 1.1); scree(18, 30, 5, -9); horn(G2, 22, 50, -7, .3, .8, 1800)
    [(iron(30 + 4 * i, -7, .85 + .05 * i, 2), sigil(30.2 + 4 * i, -6 - .3 * i, C3 * 2 * (1, 1.25, 1.5, 2)[i])) for i in range(4)]      # iron light on every shoulder
@move("small", 1., (12,), "Iron panels lock, sigils light")
def bulwark_sigil_wall():
    bed("grind", 0, 12, -3, .7, .6, low=2200); rumble(0, 14, -5, .7); [(m.put(c("sword_slide", .1, .5, .45 + .04 * i, low=3000), .4 + 1.7 * i, -6, .4), iron(1.4 + 1.7 * i, -6 + .5 * i, .6 + .05 * i, i)) for i in range(6)]
    boom(12, 3, (92, 36), .8, (("gate", 4, W(r=.65, low=4000)), ("iron_bar", 2, W(r=.5, low=3500)), ("door", 1, W(r=.7, d=1., low=2500))), .15); [latch(15 + 1.5 * i, -4 - .3 * i, .75 + .06 * i) for i in range(3)]
    [sigil(20 + 2.6 * i, -5, C3 * 2 * (1, 1.125, 1.25, 1.5, 1.875, 2)[i]) for i in range(6)]; wall(16, 54, -5, .5); hum(C3, 18, 52, -9, "bowl_sing", .5, (1, 1.5), low=2000)      # one after another
    [m.strike(c("gate", 0, .8, .8, low=2500), 30 + 7 * i, -8, .5) for i in range(2)]; boom(44, -4, (90, 40), .6, (("gate", 1, W(r=.55, d=1.2, low=2500)), ("grind", -2, W(d=.8, r=.6, low=1800))), .5, thud=-5)
@move("cave", 1., (16,), "Stomp throws the paving up")
def bulwark_rubble_quake():
    iron(1, -6, .7, 0); m.put(c("creak_a", 0, .6, .6, low=2200), 2, -7, .3); air(9, -4, 160, 600, 13, .6); breath(4, 15.4, -2, 110, 600, "wind", 2.); rumble(4, 34, -3, .5, .7); wall(0, 46, -10, .4)
    boom(16, 6, (74, 25), 1.4, (("tree_hit", 3, W(r=.5, low=3000)), ("brick", 3, W(r=.45)), ("ice_break", 1, W(r=.5, low=3500)), ("thump_a", 2, W(r=.45))), .07)
    [stone(18.4 + 1. * i, -5 - .4 * i, .75 + .05 * i, i) for i in range(5)]; air(22, -5, 300, 900, 8, .4); sigil(23, -8, C3 * 2)      # they hang for a moment
    [stone(28 + 1.3 * i, -1 - .7 * i, .5 + .05 * (i * 3 % 5), i) for i in range(9)]; [m.strike(c("stones", .3 * i, .8, .75, low=3500), 28.5 + 2.6 * i, -4 - i, .4) for i in range(4)]; scree(36, 50, 8, -10); hum(G2, 17, 44, -9, "bowl_low", .3, (1, 1.5))
@move("open", .9, (8,), "Battering ram thunders on")
def bulwark_bash():
    m.put(c("grind", 0, .7, .8, low=2500), 0, -2, .3); iron(1, -4, .7, 0); stone(2.6, -4, .7, 0); breath(0, 7.4, -2, 150, 900); m.put(c("creak_b", 0, .6, .6, low=2500), 3, -5, .3)
    boom(8, 4, (92, 32), .9, (("door", 3, W(r=.75, low=3500)), ("iron_bar", 2, W(r=.55, low=3500)), ("tree_hit", 2, W(r=.65, low=3000))), .12)
    bed("gallop", 8, 26, 1, .3, .7, low=1800); bed("grind", 8, 27, -2, .4, .75, low=2200); rumble(7, 30, 0, .4, .9); [stone(10.6 + 2.5 * i, -4 - .3 * i, .65 + .04 * (i % 3), i) for i in range(6)]; air(13, -2, 250, 1000, 14, .5); grains("leaves coal grass", 10, 26, 8, -7, (.8, 1.1), 1, low=3500)      # rollers, sod
    boom(27, -2, (86, 36), .7, (("tree_hit", 2, W(r=.6, low=2800)), ("gate", 1, W(r=.7, d=1.2, low=3000))), .4); scree(28, 40, 7, -9)
@move("open", 1.1, (20,), "Banners whip up a storm")
def bulwark_bannerstorm():
    rumble(0, 22, -6, .7); [(m.strike(c("brick", r=.7 + .04 * i, low=2800), .8 + 2.2 * i, -6 + .3 * i, .4), flag(1.6 + 2.2 * i, -5 + .3 * i, .55 + .04 * i)) for i in range(7)]; beat("wind", 2, 20, -1, 1.5, .9, 2000, .95, .35, 4.5); breath(3, 19.4, -4, 140, 1100)      # seven burst out of the ground
    boom(20, 3, (96, 36), .9, (("wing_a", 4, W(r=.5, low=3500)), ("cloth", 4, W(r=.45)), ("swing_b", 3, W(r=.5)), ("iron_bar", 0, W(r=.6, low=3000))), .12)
    beat("wind", 20, 44, -6, 4.2, .9, 2200, .25, .35, 2.2); [flag(22.4 + 2. * i, 0 - .4 * i, .5 + .05 * (i * 3 % 4)) for i in range(9)]; bed("wind_howl", 20, 46, -7, .3, .7, low=1600); horn(G2, 22, 44, -9, .4, .9, 1600)
    [(m.strike(c("arrow_wood", r=.5 + .03 * i, low=2800), 44 + 1.3 * i, -4 - .3 * i, .4), m.strike(c("thump_b", r=.7, low=1500), 44 + 1.3 * i, -5 - .3 * i, .3)) for i in range(7)]; wall(20, 64, -8, .5); beat("satin", 50, 66, -10, 1.6, .6, 2800, .3, .4)
@move("cave", 1., (22,), "Giant maul smashes a crater")
def bulwark_siege_breaker():
    m.put(c("clock_wind", 0, 1., .6, low=2500), 0, -4, .3); [m.strike(c("ratchet", .06 * i, .2, .65, low=3000), 1 + 1.9 * i, -5, .4) for i in range(5)]; m.put(c("creak_a", 0, 1.4, .4, low=1800), 3, -3, .4); m.put(c("rope_slide", 0, .8, .6, low=2200), 8, -5, .3); m.strike(c("barn_door", 0, .8, .6, low=2200), 13, -2, .4); iron(13.4, -5, .7, 1)      # wound, let go
    air(20.8, 3, 110, 800, 12, .9, "wind", .35, 1.8); breath(8, 21.4, -4, 90, 500, "wind_howl")
    boom(22, 7, (70, 23), 1.6, (("tree_hit", 4, W(r=.42, low=2800)), ("brick", 3, W(r=.42)), ("collapse", 1, W(d=1.8, r=.75, low=3000)), ("iron_bar", 0, W(r=.42, low=2800))), .06)
    [stone(25 + 1.8 * i, -2 - .9 * i, .48 + .04 * i, i) for i in range(7)]; rumble(22, 46, -3, .15, .6); bed("stones", 28, 50, -5, .3, .6, low=2500); m.put(c("creak_a", 1., 1., .45, low=1700), 38, -8, .4); wall(20, 54, -10, .3); scree(38, 54, 6, -10)
@move("vault", 1.2, (18,), "Iron plates climb to a dome")
def bulwark_rampart():
    bed("grind", 0, 17, -5, .7, .6, low=1800); [iron(.8 + 1.4 * i, -8 + .45 * i, .55 + .035 * i, i % 3, 3500) for i in range(12)]; rise_("bowl_sing", G2, C3 * 2, 1, 17.4, -8, (1, 1.5), 2000); wall(0, 60, -5, .45, (1, 1.33, 2))      # plate over plate
    boom(18, 3, (80, 32), 1.2, (("gate", 3, W(r=.45, d=2, low=2800)), ("gong", 0, W(r=.55, d=2, low=2000)), ("door", 2, W(r=.55, low=2200)), ("iron_bar", 0, W(r=.45, low=3000))), .15, wet=.6)
    latch(22, -4, .7); [sigil(26 + 4.5 * i, -6 - .3 * i, C3 * 2 * (1, 1.25, 1.5, 2)[i], 2.8) for i in range(4)]; bed("fire_bush", 22, 50, -13, .4, .6, low=1500); hum(C3, 20, 54, -8, "bowl_sing", .4, (1, 1.25, 1.5), low=1900); [m.strike(c("gate", 0, 1., .7, low=1500), 31 + 9 * i, -9, .8) for i in range(2)]      # lantern light, muffled blows
    [m.put(c("sword_slide", .1, .5, .5 - .02 * i, low=2500), 50 + 1.5 * i, -8, .4) for i in range(6)]; bed("grind", 49, 64, -8, .4, .6, low=1600)
@move("vault", 1., (18,), "Every blow is thrown back")
def bulwark_retaliation_pulse():
    for i in range(9): t = .5 + 1.5 * i; m.strike(c(("sword_clash", "arrow_wood", "metal_b", "sword_ring")[i % 4], 0, .4, .75 + .06 * (i * 3 % 5), low=4500), t, -8 + .4 * i, .5); m.put(c(("sword_clash", "metal_b")[i % 2], 0, .5, .7, rev=True, low=3500), t + .8, -10 + .4 * i, .5)      # the blows he took, caught in the air
    wall(0, 46, -8, .4); hum(C3 * 2, 0, 17.4, -7, "glass_rub", .95, (1, 1.5), low=3000); m.put(c("sword_slide", .1, 1., .6, low=3500), 13, -5, .4); breath(6, 17.4, -4, 180, 1200)      # they turn round
    boom(18, 4, (98, 34), .9, (("sword_ring", 3, W(r=.6, low=5000)), ("swing_b", 4, W(r=.55)), ("gate", 1, W(r=.7, d=1.2, low=3500)), ("sword_clash", 1, W(r=.55, low=4500))), .07); air(22, 1, 1500, 250, 15, .2, "wind", .4, 1.8)
    [m.put(c(("arrow_b", "arrow_c", "swing_a", "swing_b")[i % 4], r=.75 + .05 * (i % 5), low=5000), 19 + 1. * i, -5 - .4 * i, .4) for i in range(9)]; [m.strike(c(("arrow_wood", "sword_clash", "iron_bar")[i % 3], 0, .6, .75, low=4000), 24 + 2.1 * i, -5 - .7 * i, .5) for i in range(7)]; notes_("bowl_high", C3 * 2, (2, 1.5, 1), 30, 5, -9, .5, 2.2)
@move("cave", 1., (16,), "Spiked pillars rise, chains pull tight")
def bulwark_barricade_line():
    stone(.6, -7, .6, 1)
    rumble(0, 18, -3, .8); bed("grind", 0, 15, -3, .8, .6, low=2000); breath(3, 15.4, -7, 120, 600); m.put(c("chain_b", 0, 1.2, .7, low=3500), 3, -8, .4)
    boom(16, 4, (86, 32), .9, (("brick", 3, W(r=.5)), ("tree_hit", 3, W(r=.6, low=3000)), ("iron_bar", 1, W(r=.6, low=3500))), .12)
    for i in range(5): t = 18.2 + 1.9 * i; stone(t, -1 - .5 * i, .55 + .04 * i, i % 3); iron(t + .3, -7 - .3 * i, .7 + .05 * i, 1); sigil(t + .6, -9 + .2 * i, C3 * 2 * (1, 1.125, 1.25, 1.5, 2)[i], 1.8)      # left to right
    m.put(c("chain_b", 0, 1.4, .6, low=3500), 27, -3, .4); boom(33, -1.5, (96, 44), .5, (("chain_a", 4, W(r=.65, low=4500)), ("bow_a", 1, W(r=.45, low=3000)), ("gate", 0, W(r=.8, d=.9, low=3000))), .35, thud=-6)
    [m.strike(c("chain_c", .3 * i, .5, .65, low=3500), 38 + 5 * i, -8 - i, .5) for i in range(4)]; wall(14, 58, -8, .4); scree(36, 54, 6, -11)
@move("hall", 1.3, (20,), "Stone knight keeps his vow")
def bulwark_guardians_vow():
    m.put(c("grind", 0, 1.2, .5, low=1800), 0, -5, .4); bed("grind", 2, 14, -6, .5, .5, low=1700); stone(.8, -8, .5, 1); stone(4, -5, .5, 0); iron(8, -7, .55, 0, 2800); stone(11, -5, .5, 1); m.strike(c("sword_ring", r=.45, low=3000), 12, -8, .6); voices(0, 58, -3, .45, C3, 2300, (1, 1.25, 1.5, 2)); hum(C3, 0, 56, -8, "bowl_sing", .45, (1, 1.5), low=2000); breath(10, 19.2, -10, 150, 600, fall=4)      # he kneels
    boom(20, 5, (80, 44), .9, (("thump_a", 4, W(r=.5, low=1500)), ("door", 1, W(r=.5, low=1800)), ("bell", 0, W(r=.8, d=4, low=2800)), ("bowl_low", -1, W(r=.8, d=4)), ("cloth", 0, W(r=.5, low=2500))), .35, thud=-6, wet=.6)
    notes_("bowl_high", C3 * 2, (1, 1.25, 1.5, 1.875, 2), 25, 4.6, -6, .4, 2.6); [m.put(c("ice_lake", .7 * i, .5, .8, rev=True, low=3500), 26 + 5 * i, -11, .6) for i in range(4)]; [m.put(tone("glass_rub", C3 * 4 * q, s=.6, d=1.2, a=.2, low=3500), 28 + 6 * i, -10, .9) for i, q in enumerate((1, 1.25, 1.5))]      # cracks close
    heart(30, -10); heart(38, -10); heart(46, -11)
@move("cave", 1., (16,), "Crack runs, slabs flip up")
def bulwark_shatter_ground():
    iron(1, -6, .65, 0); air(8, -4, 150, 600, 12, .6); breath(3, 15.4, -3, 120, 700); rumble(6, 40, -3, .5, .8); m.put(c("sword_draw", 0, .9, .6, low=3500), 2, -9, .3)
    boom(16, 4, (88, 30), 1., (("tree_hit", 3, W(r=.6, low=3000)), ("ice_break", 3, W(r=.5, low=4000)), ("brick", 2, W(r=.55))), .1)
    m.put(c("ice_lake", .2, 1.6, .6, low=3000), 17, -2, .4); bed("grind", 16, 36, -2, .4, .75, low=2200)
    for i in range(8): t = 18.4 + 1.9 * i; stone(t, -1.5 - .7 * i, .5 + .035 * i, i); m.put(c("coal", .1, .5, .7, low=2800), t + .2, -8 - .5 * i, .3)      # like a row of drawbridges
    sigil(18, -7, G2 * 2); sigil(27, -9, G2 * 3); scree(32, 46, 9, -9); wall(14, 46, -11, .4)
@move("open", 1.3, (18,), "Siege horn blows")
def bulwark_siege_horn():
    m.put(c("creak_a", 0, .8, .5, low=2200), 0, -3, .3); stone(1.4, -6, .6, 1); iron(3, -8, .8, 2); breath(3, 17.2, 1, 120, 1300, "wind", 2.); hum(G2, 4, 17.6, -9, "bowl_low", .95, (1, 1.5))      # it fills
    boom(18, 5, (92, 40), 1., (("wing_a", 4, W(r=.45, low=2800)), ("door", 2, W(r=.55, low=2000)), ("swing_b", 2, W(r=.5))), .1, thud=0); horn(G2 / 1.3348, 18, 46, 2, .05, .6, 2800); horn(G2, 18, 45, -1, .06, .6, 2600); horn(G2 * 1.5, 19, 43, -5, .2, .8, 2400)
    beat("wind", 19, 46, -2, 2.6, .7, 1600, .2, .4, 1.6); air(23, 0, 900, 150, 20, .2, "wind", .4, 1.8); bed("rumble", 18, 44, -5, .2, .9, low=300); grains("stones coal grass", 22, 42, 7, -10, (.7, 1.), .8, low=3000); voices(38, 62, -13, .3, G2, 1400)
@move("vault", 1.4, (22,), "Portcullis drops, great seal shines")
def bulwark_gate_sigil():
    [sigil(.2 + 2.4 * i, -5, C3 * 2 * (1, 1.25, 1.5, 2)[i], 2.6) for i in range(4)]; wall(0, 72, -3, .45, (1, 1.33, 2, 2.67)); m.put(c("chain_b", 0, 1.8, .6, low=3500), 6, -4, .4); [m.strike(c("ratchet", .05, .2, .6, low=2800), 6 + 1.6 * i, -6, .4) for i in range(5)]; bed("grind", 4, 20, -5, .6, .45, low=1500); breath(12, 21.4, -4, 700, 130)
    m.put(c("chain_a", 0, .9, .8, low=4000), 17.5, -3, .3); air(20.8, -1, 900, 250, 7, .85)
    boom(22, 6, (74, 26), 1.6, (("gate", 4, W(r=.42, d=2.4, low=3500)), ("iron_bar", 3, W(r=.42, low=3500)), ("door", 3, W(r=.5, low=2500)), ("brick", 2, W(r=.45))), .07, wet=.5)
    m.strike(c("bell", d=5, r=.62, low=2500), 31, -1, .7); hum(C3, 30, 72, -4, "bowl_sing", .3, (1, 1.25, 1.5, 2), low=2200); choir(30, 76, -3, C3 * 2 / 219, .3, low=2600, notes=(1, 1.25, 1.5))      # the seal
    [(iron(38 + 4.5 * i, -8 - .3 * i, .8 + .05 * i, 2), sigil(38.2 + 4.5 * i, -7 - .3 * i, C3 * 2 * (1, 1.25, 1.5, 1.875, 2)[i])) for i in range(5)]; scree(25, 38, 5, -11)
@move("cave", 1.4, (24,), "Stone face roars")
def bulwark_walls_challenge():
    [sigil(.2 + 3 * i, -7, G2 * 2 * (1, 1.2, 1.5)[i]) for i in range(3)]; rumble(0, 26, -1, .8, .55); bed("grind", 0, 22, -2, .7, .42, low=1500); [stone(3 + 3 * i, -6 + .5 * i, .45 + .03 * i, i) for i in range(6)]; m.put(c("grind", 1., .6, .7, low=2200), 15, -3, .4); sigil(17, -4, C3 * 2.4, 2.); breath(12, 23.2, -1, 80, 600, "wind", 2.)      # the eyes open
    boom(24, 5, (76, 25), 1.8, (("tiger", 3, W(r=.42, low=2200)), ("door", 3, W(r=.4, low=1800)), ("thunder_a", 2, W(d=2.4, r=.55, low=2400)), ("grind", 2, W(d=1.4, r=.45, low=2000))), .05, wet=.55)
    horn(G2 / 2, 24, 56, 3, .15, .8, 1800); voices(24, 60, 1, .15, G2, 1500, (1, 1.0667, 1.5)); roar(25, 0, .34, 1.7, 2000, .8); m.put(c("tiger", .1, 1.6, .3, low=1500), 34, -4, .8)
    air(29, 0, 800, 120, 26, .2, "wind", .5, 1.9); bed("stones", 28, 60, -6, .3, .6, low=2500); [m.put(c("satin", .4 * i, .9, .4, low=1800), 40 + 5 * i, -8, .5) for i in range(4)]; scree(40, 70, 12, -9); sigil(48, -8, G2 * 2, 3.2); stone(66, -6, .45, 0)      # dust runs down it, the jaw shuts
@move("cave", 1.4, (26,), "Shadow tide is rolled back")
def bulwark_tide_pushback():
    m.put(c("blop", 0, .7, .45, low=1500), 0, -5, .5); iron(.8, -8, .55, 0, 2500)      # the shield is set
    bed("deep", 0, 26, 0, .8, .7, low=900); breath(0, 25, -1, 80, 500, "stream", 1.8); voices(0, 26, -4, .8, G2 / 2, 1000, (1, 1.0667, 1.2, 2)); breath(4, 25, -5, 100, 700, "wind_howl"); [m.put(c("satin", .4 * i, .7, .35, low=1500), 4 + 4 * i, -6, .5) for i in range(5)]; [m.strike(c("gate", .1 * i, .6, .5, low=1500), 7 + 5 * i, -9, .5) for i in range(4)]; rumble(0, 60, -3, .5, .5)      # hands and helmets in it
    sigil(20, -3, C3 * 2, 3); hum(C3 * 2, 18, 27, -8, "glass_rub", .9, (1, 1.5), low=3000)
    boom(26, 6, (78, 26), 1.5, (("splash_big", 4, W(r=.42, d=2.6, low=3000)), ("gate", 1, W(r=.5, d=2, low=2500)), ("door", 2, W(r=.45, low=2000)), ("bell", -1, W(r=.7, d=3, low=2500))), .08)      # it stops at the line of light
    breath(29, 55, 1, 130, 900, "stream", 1.5); bed("splash_big", 28, 56, -3, .7, .45, low=2200); beat("wind", 28, 56, -3, 1.2, .7, 1500, .8, .4, 2.6); choir(28, 74, -3, C3 / 219, .5, low=2300, notes=(1, 1.25, 1.5, 2)); [m.strike(c("splash_s", 0, 1.2, .5 + .03 * i, low=2500), 32 + 4.4 * i, -5 + .4 * i, .4) for i in range(5)]
    boom(56, 0, (74, 28), 1.4, (("splash_big", 5, W(r=.5, d=3, low=3500)), ("thunder_far", 0, W(d=2, r=.8, low=1800)), ("collapse", 0, W(d=2, r=.6, low=2200))), .3, wet=.7); bed("rain_drops", 60, 82, -9, .2, .6, low=2500); sigil(64, -8, C3 * 2, 3)
@move("cave", 1.3, (16,), "Bastion builds itself stone by stone")
def bulwark_kneel_and_hold():
    iron(.8, -3, .55, 0, 3000); stone(1.2, -3, .5, 1); [stone(3 + 2.1 * i / (1 + .05 * i), -5 + .4 * i, .7 - .03 * i, i) for i in range(7)]; bed("grind", 1, 15, -3, .8, .6, low=2200); rumble(0, 18, -4, .8); wall(0, 76, -5, .4); breath(5, 15.4, -5, 110, 600)
    boom(16, 5, (78, 28), 1.3, (("brick", 4, W(r=.45)), ("door", 3, W(r=.48, low=2500)), ("tree_hit", 2, W(r=.5, low=2600)), ("gate", 1, W(r=.5, d=2, low=2500))), .12)
    [stone(18.6 + 1.7 * i, -4 - .6 * i, .6 + .04 * i, i) for i in range(5)]; sigil(20, -5, C3 * 2, 3)      # the battlements
    for i, t in enumerate((33, 45, 57)): breath(t - 7, t - .4, -5 - i, 120, 600, "stream", 1.6); m.strike(c("splash_big", 0, 2.2, .42 + .03 * i, low=2400), t, 0 - 1.3 * i, .5); m.strike(c("thump_a", r=.45, low=1200), t, -1 - 1.3 * i, .4); m.put(c("wind_howl", 1. * i, 1.4, .5, a=.1, low=1100), t + 1, -8, .5)      # shadow breaks on it like the sea
    bed("deep", 24, 70, -5, .4, .7, low=900); hum(C3, 18, 72, -9, "bowl_sing", .4, (1, 1.5), low=1800); boom(68, -4, (90, 38), .7, (("wing_a", 2, W(r=.5, low=2800)), ("stones", 1, W(d=1.2, r=.7, low=3000))), .4, thud=-5); scree(68, 82, 6, -11)
@move("cave", 1.4, (28,), "Beacon tears the shadow")
def bulwark_shadow_breaker():
    m.put(c("blop", 0, .7, .4, low=1400), 0, -5, .5); stone(.7, -8, .5, 1)
    voices(0, 28, -5, .8, G2 / 2, 1000, (1, 1.0667, 1.2, 2)); bed("deep", 0, 27, -2, .7, .6, low=900); [m.put(c("satin", .5 * i, .9, .36, low=1500), 1 + 4 * i, -6, .5) for i in range(5)]; rumble(0, 28, -4, .7, .55); bed("grind", 3, 22, -3, .6, .5, low=1800); [stone(4 + 2.6 * i, -6 + .5 * i, .48 + .04 * i, i) for i in range(7)]; iron(22, -3, .7, 0); m.strike(c("match", .95, .6, .8, low=4000), 24.4, -4, .5)      # the tower, the basket, the spark
    breath(14, 27.4, -2, 130, 1000, "torch", 2.2); hum(C3 * 2, 18, 27.6, -8, "glass_rub", .95, (1, 1.5), low=3200)
    boom(28, 6, (78, 26), 1.6, (("fire_whoosh", 5, W(r=.5, low=4500)), ("cloth", 4, W(r=.38, low=3500)), ("thunder_a", 1, W(d=2.2, r=.75, low=3500)), ("bell", 0, W(r=.75, d=3.5, low=3000))), .05, wet=.5)
    choir(28, 74, 0, C3 / 219, .2, low=2600, notes=(1, 1.25, 1.5, 2, 2.5)); air(33, 2, 1500, 220, 20, .2, "wind", .4, 1.9); [m.strike(c("cloth", r=.42 + .06 * i, low=3500), 30.5 + 2.2 * i, -2 - .9 * i, .5) for i in range(8)]; [m.put(c("howl", .3 + i, 1.2, .5 + .08 * i, a=.1, low=1500), 32 + 6 * i, -10 - i, .9) for i in range(3)]      # rags of shadow fly off
    bed("fire_bush", 28, 72, -5, .3, .75, low=4000); sigil(36, -5, C3 * 2, 3); sigil(46, -7, C3 * 3, 3); sigil(56, -8, C3 * 4, 3); scree(40, 60, 5, -12)
