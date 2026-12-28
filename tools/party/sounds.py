"""The cast sounds of Allen's friends:  python3 -B tools/party/sounds.py [hero_move ...]   (numpy and ffmpeg with libvorbis; no network)
Our own mixes, made with the followers' sound tools (docs/owner/art/follower_rework/v3/sounds/make_sounds.py) from the CC0 recordings in its src/ (sources: LICENCES.md there) plus calculated layers.
Writes assets/.../sounds/party/<hero_move>.ogg, adds party.<hero_move> to sounds.json, the subtitles to tools/lang/party_sounds.json, and prints a loudness / peak / click report. All times are ticks of the move."""
import json, os, re, subprocess, sys, zlib
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
FOLLOW = ROOT + "/docs/owner/art/follower_rework/v3/sounds/make_sounds.py"
_head = open(FOLLOW).read().split("MOVES = {}")[0]
_me, __file__ = __file__, FOLLOW
exec(compile(_head, FOLLOW, "exec"))                         # decode, filters, Mix, room, master and the building blocks
__file__ = _me; W = lambda **k: k
OUT = ROOT + "/src/main/resources/assets/anime_multiverse/sounds/party"

MOVES = {}                                                   # hero_move: (subtitle, room, tail s, the moments that must be heard on the tick, recipe)
def mv(name, text, fn, marks=(), where="open", tail=.6): MOVES[name] = (text, where, tail, marks, fn)
def jit(a, b): return a + (b - a) * rng.random()

# ---------------------------------------------------------------- the elements: a charge, a flight and a blow each
def fire_charge(t0, t1, db=-8): breath(t0, t1, db, 150, 1100, "torch"); grains("crackle fire_bush", t0, t1, 7, db - 4, (.8, 1.3), 1.6)
def fire_blow(t, db=0, big=1.): boom(t, db, (95 / big, 36), .5 + .4 * big, (("fire_hit", 1, W(r=jit(.72, .92))), ("fire_whoosh", -3, W(r=.85))), .25 if big > 1 else 1); bed("crackle", t, t + 16 * big, db - 9, .15, .9)
def ice_charge(t0, t1, db=-10): shimmer(880, t0, t1, 8, db, "light", 1.8); air(t1 - 1, db, 600, 2600, t1 - t0, .8, r=1.3)
def ice_blow(t, db=0, big=1.): boom(t, db - 2, (120 / big, 50), .4 * big, (("ice_break", 1, W(r=jit(.85, 1.1))), ("shatter", -5, W(r=jit(.8, 1.1))), ("ice_crack", -4)), .35); grains("glass_a glass_b ice_crack", t + 1, t + 12, 12, db - 13, (1.2, 2.), .7)
def volt_charge(t0, t1, db=-10): bed("buzz", t0, t1, db, .9, 1.3, high=300); grains("arc shock_b", t0, t1, 7, db - 2, (.9, 1.5), 1.5, d=.15)
def volt_blow(t, db=0, big=1.): boom(t, db, (110 / big, 34), .7 * big, (("thunder_a", 2, W(r=jit(.95, 1.2))), ("shock", -2), ("arc", -4, W(r=.8))), .15); grains("arc shock_b", t + 1, t + 10, 6, db - 10, (.8, 1.4), .6, d=.12)
def holy_charge(t0, t1, db=-10, hz=523.): choir(t0, t1 + 6, db, hz / 262, .7, notes=(1, 1.5)); shimmer(hz * 1.5, t0, t1, 6, db - 4)
def holy_blow(t, db=0, big=1., hz=523.): boom(t, db - 5, (80 / big, 45), .6 * big, (("bowl_high", 1, W(r=hz / 640, low=7000)), ("bell", -12, W(d=1.4, r=hz / 520, low=5000))), 1, .5, thud=None); shimmer(hz * 2, t, t + 16 * big, int(10 * big), db - 12, "light", .8, 0)
def wind_charge(t0, t1, db=-8): breath(t0, t1, db, 200, 1500, "wind", 1.6)
def wind_blow(t, db=0, big=1.): air(t, db + 1, 300, 3200 / big, 8 * big, .4, r=jit(.9, 1.3)); air(t + 2, db - 5, 500, 1500, 12 * big, .3, "wind_howl"); boom(t, db - 7, (110, 55), .3, (("cloth", 0, W(r=1.2)),), 1, thud=None)
def water_charge(t0, t1, db=-10): bed("stream", t0, t1 + 4, db, .8, .8); grains("bubbles splash_s", t0, t1, 6, db - 3, (.8, 1.3), 1.4, d=.25)
def water_blow(t, db=0, big=1.): boom(t, db - 2, (90 / big, 40), .5 * big, (("splash_big", 2, W(r=jit(.85, 1.) / big ** .3)), ("splash", -2)), 1, .4); grains("rain_drops splash_s", t + 2, t + 14 * big, 10, db - 14, (.9, 1.5), .7, d=.2)
def earth_charge(t0, t1, db=-8): rumble(t0, t1 + 3, db, .85, .9); grains("stones brick", t0, t1, 6, db - 5, (.8, 1.2), 1.3)
def earth_blow(t, db=0, big=1.): boom(t, db + 1, (80 / big, 30), .7 * big, (("stones", -1, W(d=1.4, r=jit(.8, 1.) / big ** .3)), ("brick", -3, W(r=.7)), ("thump_a", 0, W(r=.6))), .2); grains("brick stones", t + 2, t + 14 * big, 8, db - 12, (.8, 1.4), .6, d=.3)
def dark_charge(t0, t1, db=-8): back("gong", t1, db - 2, low=1600, r=.8, d=(t1 - t0) / 20 + .4); hum(73, t0, t1 + 4, db - 2, "deep", .85, (1, 1.06)); breath(t0, t1, db - 4, 90, 600, "wind_howl")
def dark_blow(t, db=0, big=1.): boom(t, db, (70 / big, 24), .9 * big, (("gong", -6, W(r=.55, d=1.8, low=2200)), ("thump_b", 0, W(r=.5)), ("swing_slow", -3, W(r=.6))), .15, .45)
def acid_charge(t0, t1, db=-10): bed("boil", t0, t1 + 3, db, .85, .9); grains("bubbles blop blop_b", t0, t1, 7, db - 2, (.7, 1.3), 1.3, d=.2)
def acid_blow(t, db=0, big=1.): boom(t, db - 3, (100 / big, 45), .4, (("splash", 0, W(r=.7)), ("blop_b", 0, W(r=.6))), 1); bed("steam", t, t + 18 * big, db - 9, .1, .9, high=900); grains("blop bubbles", t + 1, t + 16, 9, db - 10, (.7, 1.4), .7, d=.2)
def arcane_charge(t0, t1, db=-10): hum(196, t0, t1 + 4, db, "glass_rub", .85, (1, 1.5)); breath(t0, t1, db - 2, 200, 1400); shimmer(587, t0, t1, 6, db - 4, "minor", 1.6)
def arcane_blow(t, db=0, big=1.): boom(t, db - 1, (100 / big, 38), .5 * big, (("bowl_low", -3, W(r=1.3, d=1.2)), ("shatter", -8, W(r=.7, low=5000))), .3); shimmer(740, t, t + 10, 7, db - 13, "minor", .6, 0)
def star_charge(t0, t1, db=-10): shimmer(1175, t0, t1, 10, db, "light", 1.4, what="glass_b mbox_g"); air(t1 - 1, db - 2, 900, 3500, t1 - t0, .8)
def star_blow(t, db=0, big=1.): boom(t, db - 3, (100 / big, 42), .5 * big, (("bowl_high", -2, W(r=1.2)), ("glass_a", -2, W(r=.8)), ("fire_hit", -8, W(r=1.3))), 1); shimmer(1319, t, t + 14, 14, db - 11, "light", .7, 0, "glass_b mbox_g")

EL = {k: (globals()[k + "_charge"], globals()[k + "_blow"]) for k in "fire ice volt holy wind water earth dark acid arcane star".split()}

# ---------------------------------------------------------------- the shapes of a move
def proj(el, hit, big=1., rel=2, fly="wind"):
    """thrown: a short gather, the release, the flight, the blow"""
    def f():
        ch, bl = EL[el]; ch(0, max(rel + 1, 4), -14); air(rel + 1, -7, 500, 2400, 8, .25, fly); air((rel + hit) / 2 + 1, -8 + 2 * (big - 1), 250, 1700 / big, max(8, hit - rel), .7, fly, r=1 / big ** .4); bl(hit, 0, big)
    return f
def blast(el, hit, big=1., tail=None):
    """charged, then it breaks out"""
    def f():
        ch, bl = EL[el]; ch(0, hit - .5, -8); bl(hit, .5 * (big - 1), big)
        if tail: tail()
    return f
def bloom(el, at=4, big=1., ticks=40, extra=None):
    """an aura or a field: it swells, opens softly and stays while the move lasts"""
    def f():
        ch, bl = EL[el]; ch(0, at, -10); bl(at, -5, big); ch(at + 2, max(at + 8, ticks - 8), -17)
        if extra: extra()
    return f
def heal(hz, ticks, at=4, lift=(1, 1.25, 1.5, 2), big=False):
    """mending: soft rising bowls and glass over a held hum, no blow"""
    def f():
        breath(0, at + 2, -14, 300, 1400); hum(hz / 2, 0, ticks - 4, -11, "glass_rub", .4, (1, 1.25, 1.5) if big else (1, 1.5))
        for i, q in enumerate(lift): m.put(tone("bowl_sing" if i % 2 == 0 else "glass_b", hz * q, a=.03, low=6000), at + i * 3, -6 - i, .7)
        shimmer(hz * 2, at, ticks - 6, 14 if big else 8, -14, "light", 1.)
    return f
def swing(t, db=0, heavy=False, pitch=1.):
    """one cut: the air before it, the blade, the ring of the steel"""
    air(t - .5, db - 4, 300 if heavy else 600, 1400 if heavy else 3600, 6 if heavy else 4, .7, r=(.7 if heavy else 1.2) * pitch); m.strike(c("swing_b" if heavy else "swing_a", r=(.75 if heavy else 1.15) * pitch), t, db - 1); m.strike(c("sword_ring", r=(.6 if heavy else 1.) * pitch * jit(.93, 1.07), d=1.), t + .3, db - 9, .45)
def cuts(times, heavy=False, el=None, end=None, big=1., pitch=1.):
    def f():
        for i, t in enumerate(times): swing(t, -1.5 + i * .4, heavy, pitch * (1 + .07 * i))
        if el: EL[el][1](end if end is not None else times[-1] + 1, -3, big)
    return f
def arrow(t, db=0, heavy=1.):
    m.put(c("creak_b", r=1.6 / heavy), t - 2, db - 10); m.strike(c("bow_b" if heavy > 1.2 else "bow_a", r=1.1 / heavy), t, db); m.put(c("arrow_b", r=1.2 / heavy), t + .5, db - 6, .3)
def shots(times, hit, el=None, heavy=1., big=1.):
    def f():
        for i, t in enumerate(times): arrow(t, -i * .5, heavy); m.strike(c("arrow_wood", r=jit(.8, 1.2) / heavy), hit + i * 1.6, -4)
        if el: EL[el][1](hit, -1, big)
    return f
def dash(el, at, big=1.):
    def f(): air(at * .55, 0, 250, 2800, at + 4, .55); m.put(c("cloth", r=1.3), 0, -10); EL[el][1](at, -7, big)
    return f
def steps(f0, *fs):
    def f():
        for g in (f0, *fs): g()
    return f
def roar(t, db=0, r=1.): m.put(c("tiger", r=.85 * r), t, db, .45); m.put(c("howl", r=.55 * r, low=1400), t + 1, db - 7, .4); rumble(t, t + 14, db - 8, .3)
def clank(t, db=0, r=1.): m.strike(c("gate", r=r, low=6000), t, db); m.strike(c("metal_a", r=r * .8), t + .4, db - 4)
def steam(t0, t1, db=-10): bed("steam", t0, t1, db, .2, .9, high=600)
def paper(times, db=-6):
    for t in times: m.strike(c(("page_a", "page_b", "page_c")[int(rng.integers(3))], r=jit(.9, 1.3)), t, db + jit(-2, 1), .35)
def voice(notes, hz, t0, step, db=-4, ticks=40, warm=1.):
    """a song of our own: sung-like tones made of a rubbed glass and a bowl, each note sliding in, over a held chord"""
    for i, q in enumerate(notes):
        t = t0 + i * step
        x = pad("glass_rub", (step * 1.7) / 20, hz * q / pitch("glass_rub")); u = np.linspace(0, 1, len(x)); m.put(x * np.interp(u, [0, .18, .7, 1], [0, 1, .75, 0]), t, db, .6)
        m.put(tone("bowl_sing", hz * q, a=.06, d=step / 20 + .5, low=4500), t, db - 7, .6)
    hum(hz / 2, t0, ticks - 2, db - 9 - 2 * (1 - warm), "hum", .5, (1, 1.5), low=1800)

# ================================================================ Cecile: the great mage
mv("cecile_meteor", "Meteor falls", steps(lambda: (fire_charge(0, 6), air(12, -6, 1600, 250, 13, .85, r=.7)), lambda: fire_blow(13, 0, 1.3)), (13,), "open", .9)
mv("cecile_great_meteor", "Great meteor falls", steps(lambda: (dark_charge(0, 8, -12), fire_charge(0, 9), air(16, -3, 1800, 160, 18, .9, r=.55), rumble(4, 17, -6, .9)), lambda: (fire_blow(17, 2, 2.), earth_blow(17.5, -4, 1.6))), (17,), "cave", 1.3)
mv("cecile_twin_meteor", "Twin meteors fall", steps(lambda: (fire_charge(0, 6), air(12, -6, 1600, 250, 13, .85, r=.75), air(15, -8, 1900, 300, 13, .85, r=.85)), lambda: (fire_blow(13, -1, 1.2), fire_blow(17, 0, 1.3))), (13, 17), "open", .9)
mv("cecile_fire", "Fire bolt", proj("fire", 10, 1.1, 2, "torch"), (10,))
mv("cecile_ice", "Ice spikes rise", steps(lambda: (ice_charge(0, 6), grains("ice_crack", 3, 10, 8, -8, (.7, 1.1), 1.8, d=.3)), lambda: ice_blow(10, 0, 1.2)), (10,))
mv("cecile_lightning", "Lightning strikes", steps(lambda: (volt_charge(0, 2, -12), m.strike(c("shock", r=1.1), 2, -3)), lambda: volt_blow(7, 0, 1.2)), (7,), "open", .9)
mv("cecile_light", "Light beam", steps(lambda: (holy_charge(0, 3, -10, 659), air(8, -5, 1200, 2400, 9, .3, r=1.4), hum(988, 3, 13, -6, "glass_rub", .3, (1, 1.5))), lambda: holy_blow(6, 0, 1., 659)), (6,), "hall")
mv("cecile_wind", "Wind blade", steps(proj("wind", 11, 1.1), lambda: swing(2.5, -6, False, 1.2)), (11,))
mv("cecile_star_spark", "Star spark", steps(lambda: (star_charge(0, 11),), lambda: star_blow(12, 0, 1.)), (12,), "hall")
mv("cecile_star_veil", "Star veil", bloom("star", 6, 1., 40), (), "hall", .8)
mv("cecile_mana_ring", "Mana ring", steps(bloom("arcane", 7, 1., 48), lambda: (shimmer(880, 12, 40, 8, -14), hum(147, 4, 44, -10, "bowl_low", .5, (1, 1.5)))), (), "hall", .8)
mv("cecile_store", "Magic gathers", steps(lambda: (arcane_charge(0, 35, -7), grains("arc shock_b", 10, 35, 9, -14, (1.2, 1.8), 1.8, d=.12)), lambda: arcane_blow(36, 0, 1.2)), (36,), "hall", .8)
mv("cecile_mind", "Mind sharpens", steps(lambda: (hum(330, 0, 32, -8, "glass_rub", .5, (1, 1.335)), breath(0, 6, -14, 400, 2000)), lambda: shimmer(988, 4, 28, 10, -11, "minor", .9)), (), "vault", .8)
mv("cecile_abyss", "Abyss opens", steps(lambda: (dark_charge(0, 30), bed("wind_howl", 4, 33, -8, .9, .6, low=1500)), lambda: dark_blow(32, 1, 1.5)), (32,), "cave", 1.2)
mv("cecile_chain", "Chains bind", steps(lambda: (dark_charge(0, 4, -12), [m.strike(c(n, r=jit(.8, 1.2)), 2 + i * 1.3, -6) for i, n in enumerate(("chain_a", "chain_b", "chain_c", "chain_a", "chain_b"))]), lambda: (dark_blow(9, -3), m.strike(c("chain_c", r=.7), 9.3, -2))), (9,), "vault")

# ================================================================ Dogora: the axe
mv("dogora_might", "Might surges", steps(lambda: (roar(2, -8, .8),), bloom("earth", 4, 1., 30)), (), "open")
mv("dogora_heavy_blow", "Heavy axe falls", steps(cuts((5,), True), lambda: earth_blow(8, 0, 1.2)), (8,))
mv("dogora_ground_cleave", "Ground splits", steps(cuts((4,), True), lambda: (earth_charge(3, 9, -9), grains("stones brick", 4, 11, 9, -8, (.8, 1.2)), earth_blow(10, 0, 1.3))), (10,))
mv("dogora_war_roar", "War cry", steps(lambda: (roar(1, 0, .9), air(8, -8, 200, 900, 14, .3)), lambda: boom(3, -6, (70, 35), .8, (), 1)), (), "cave", .9)
mv("dogora_blast_break", "Blast break", blast("fire", 3, 1.5, lambda: earth_blow(3.4, -5, 1.2)), (3,), "open", .9)
mv("dogora_slaughter", "Slaughter strikes", cuts((3, 6, 9), True, "earth", 10, 1.), (10,))
mv("dogora_peerless_slash", "Peerless slash", steps(cuts((3, 8), False, "arcane", 8.5, 1., .85), lambda: air(8, -5, 500, 3000, 9, .5)), (8,))
mv("dogora_peerless_fire", "Peerless fire slash", steps(cuts((3, 8), False, "fire", 8.5, 1., .8), lambda: fire_charge(0, 6, -12)), (8,))
mv("dogora_fighting_spirit", "Fighting spirit burns", steps(bloom("fire", 5, 1., 44), lambda: (roar(3, -10, .7), [m.put(sub(.5, 70, 46), t, -9, .1) for t in (12, 19, 26, 33)])), (), "open")
mv("dogora_shield_bash", "Shield bash", steps(lambda: air(4, -6, 250, 1200, 7, .7), lambda: (boom(5, 0, (100, 45), .4, (("metal_b", 0, W(r=.7)), ("sword_clash", -4, W(r=.6))), 1),)), (5,))
mv("dogora_exploding_flame", "Exploding flame", steps(lambda: (fire_charge(0, 7.5, -5), m.put(c("fuse", r=1.2), 0, -9)), lambda: (fire_blow(8, 2, 1.8), earth_blow(8.4, -5, 1.3))), (8,), "cave", 1.1)
mv("dogora_formation_breaker", "Formation breaks", steps(lambda: (air(9, -2, 200, 1600, 14, .7, r=.8), grains("gallop", 0, 14, 4, -8, (.8, 1.), d=.5)), lambda: (earth_blow(10, -1, 1.3), swing(4, -2, True))), (10,))
mv("dogora_asura_double_hit", "Twin strikes", steps(cuts((6,), True), lambda: (swing(12, 1, True, .9), earth_blow(14, 0, 1.3))), (14,))
mv("dogora_molten_hide", "Molten hide", steps(bloom("fire", 5, 1., 44), lambda: (bed("grind", 2, 30, -13, .4, .6, low=1800), clank(5, -9, .6))), (), "cave")
mv("dogora_kagutsuchi", "Kagutsuchi descends", steps(lambda: (choir(0, 26, -9, .66, .8, low=1500), fire_charge(2, 30, -6)), bloom("fire", 8, 1.4, 40), lambda: fire_blow(31, 0, 1.6)), (31,), "vault", 1.2)
mv("dogora_dual_axes", "Twin axes spin", steps(cuts((4, 9, 14, 19, 24), True, None), lambda: bed("swing_slow", 2, 27, -12, .5, 1.1)), (), "open")

# ================================================================ Krena: the sword saint
mv("krena_limit", "Limit breaks", steps(lambda: (holy_charge(0, 4, -12, 392), m.strike(c("sword_draw"), 2, -4)), bloom("fire", 5, 1., 30)), (), "open")
mv("krena_limit_gold", "Golden limit breaks", steps(lambda: (m.strike(c("sword_draw", r=.85), 2, -4), holy_blow(5, -2, 1.2, 587)), bloom("holy", 5, 1., 30)), (), "hall")
mv("krena_slash", "Sword cuts", cuts((3,), False, None), (3,))
mv("krena_riposte", "Riposte stance", steps(lambda: (m.strike(c("sword_slide"), 2, -3), hum(523, 4, 26, -9, "glass_rub", .3, (1, 1.5))), lambda: m.strike(c("sword_clash", r=1.1), 6, -5)), (), "hall")
mv("krena_wind_step", "Wind step", dash("wind", 7), (7,))
mv("krena_true_slash", "True slash", steps(cuts((3,), False, None, pitch=.85), lambda: (air(5, -4, 800, 4200, 6, .4), m.strike(c("sword_ring", r=1.4, d=1.2), 4, -5, .6))), (3,), "hall")
mv("krena_flying_sword", "Flying sword", steps(lambda: (swing(2, -3), air(7, -4, 600, 2600, 12, .7, r=1.2), hum(740, 2, 13, -10, "glass_rub", .7)), lambda: (m.strike(c("sword_clash", r=.9), 11, 0), holy_blow(11.2, -5, 1., 740))), (11,))
mv("krena_phoenix_break", "Phoenix flies", steps(lambda: (fire_charge(0, 3, -10), air(8, -2, 300, 2200, 15, .6, "torch"), m.put(c("crow", r=.6, low=5000), 2, -11, .5), m.put(c("wing_a", r=.7), 3, -6)), lambda: fire_blow(11, 0, 1.3)), (11,), "open", .9)
mv("krena_healing_sword", "Sword of mending", steps(lambda: m.strike(c("sword_draw", r=1.1), 2, -8), heal(523, 26)), (), "hall", .8)
mv("krena_overlord_sword", "Overlord sword falls", steps(lambda: (holy_charge(0, 7, -9, 330), m.strike(c("sword_draw", r=.6), 2, -5), swing(8, 0, True, .7)), lambda: (holy_blow(9, 0, 1.6, 392), earth_blow(9.4, -4, 1.3))), (9,), "vault", 1.1)
mv("krena_guard_break", "Guard shatters", steps(lambda: swing(3, -3, True), lambda: (ice_blow(5, -2), m.strike(c("sword_clash", r=.6), 5.2, 0))), (5,))
mv("krena_dragon_aura", "Dragon aura", steps(lambda: (roar(3, -5, .55), dark_charge(0, 5, -14)), bloom("fire", 6, 1.2, 44)), (), "cave", .9)
mv("krena_mount_dragon", "Dragon takes wing", steps(lambda: (roar(1, -3, .65), [m.put(c("wing_b", s, .5, .55), t, -3, .4) for t, s in ((4, .1), (10, .9), (16, 1.7))], wind_charge(2, 14, -9))), (), "open", .9)
mv("krena_super_charge", "Super charge", steps(dash("fire", 9, 1.2), lambda: (volt_charge(0, 8, -12), swing(8, -2, False))), (9,))
mv("krena_rider_dive", "Rider dives", steps(lambda: (roar(1, -8, .65), air(9, -1, 2400, 200, 11, .9, r=.7)), lambda: (earth_blow(10, 1, 1.7), fire_blow(10.3, -3, 1.4))), (10,), "cave", 1.2)
mv("krena_dimension_cut", "Space is cut", steps(lambda: (m.strike(c("sword_draw", r=.7), 1, -6), back("cymbal_rev", 6, -6), swing(6, 0, False, .7)), lambda: (volt_blow(8, -6), dark_blow(8.2, -2, 1.1), ice_blow(12, -7))), (8,), "vault", 1.)
mv("krena_karma_flight", "Karma flies", steps(lambda: (holy_charge(0, 8, -12, 440), air(9, -3, 300, 2400, 17, .5), [swing(t, -5) for t in (4, 7)]), lambda: holy_blow(9, -1, 1.2, 440)), (9,), "hall", .9)
mv("krena_wyrm_call", "Wyrm answers", steps(lambda: (roar(7, 0, .5), dark_charge(0, 6, -10), earth_charge(3, 14, -6)), lambda: (fire_blow(9, -2, 1.5), roar(20, -5, .65))), (9,), "cave", 1.3)

# ================================================================ Keel: the saint
mv("keel_tear", "A tear falls", steps(lambda: (m.put(tone("glass_b", 1175, a=.02), 2, -8, .8), back("bowl_high", 9, -10, r=1.2, d=.6)), lambda: (holy_blow(10, -1, 1., 587), m.strike(c("splash_s", r=1.4), 10.2, -5))), (10,), "vault", .9)
mv("keel_dawn_touch", "Dawn's touch", heal(587, 26, 3), (), "hall", .8)
mv("keel_purify", "Purification", steps(heal(659, 24, 3, (1, 1.5, 2)), lambda: (air(10, -9, 500, 3000, 14, .5), breath(0, 6, -10, 500, 2400))), (), "hall", .7)
mv("keel_drops", "Holy drops fall", steps(lambda: [m.put(tone("glass_b", 784 * q, a=.012), 2 + i * 2.4, -7, .8) for i, q in enumerate((2, 1.875, 1.5, 1.25, 1))], lambda: (holy_blow(14, 0, 1.3, 523), choir(14, 44, -8, 2., .3, notes=(1, 1.25, 1.5)))), (14,), "vault", 1.)
mv("keel_heal", "Healing light", steps(heal(440, 26, 4, (1, 1.2, 1.5, 2)), lambda: grains("leaves grass", 2, 20, 6, -15, (.9, 1.2), d=.4)), (), "small", .7)
mv("keel_sanctuary", "Sanctuary rises", steps(lambda: (holy_charge(0, 7, -10, 392), choir(2, 48, -8, 1.5, .25, notes=(1, 1.5, 2))), lambda: (holy_blow(8, -3, 1.4, 392), m.strike(c("bowl_low", r=1.2), 8.2, -3))), (8,), "vault", 1.)
mv("keel_radiant_smite", "Radiant smite", steps(lambda: (holy_charge(0, 5, -9, 659), air(6, -4, 3000, 400, 6, .9)), lambda: (holy_blow(6, 2, 1.5, 523), volt_blow(6.3, -6)), lambda: [holy_blow(7 + i, -9, .8, 659 + 80 * i) for i in (0, 2, 4)]), (6,), "vault", 1.)
mv("keel_blessing", "A blessing spreads", steps(heal(392, 44, 4, (1, 1.25, 1.5, 2), True), lambda: (holy_blow(6, -6, 1.4, 523), grains("leaves satin", 6, 36, 10, -15, (1., 1.4), d=.3))), (), "hall", 1.)
mv("keel_cleanse", "Cleansing wave", steps(lambda: (holy_charge(0, 3, -12, 784), air(7, -5, 400, 2600, 14, .35), water_charge(0, 6, -16)), lambda: holy_blow(4, -3, 1.3, 784)), (4,), "hall", .8)
mv("keel_holy_wall", "Holy wall stands", steps(lambda: [m.strike(tone("bowl_high", 440 * q, d=1.2), 1 + i * 1.1, -7, .6) for i, q in enumerate((1, 1.125, 1.25, 1.5, 1.875, 2))], lambda: (holy_blow(8, -2, 1.3, 440), m.strike(c("thump_a", r=.6, low=900), 8.2, -2), choir(8, 48, -10, 1.68, .3))), (8,), "vault", .9)
mv("keel_undead_break", "The undead break", steps(lambda: (holy_charge(0, 3, -10, 523), m.put(c("bell", d=1.6, r=.7, low=5000), 1, -6, .6)), lambda: (holy_blow(4, 1, 1.6, 440), shimmer(880, 4, 18, 12, -10, what="glass_a shatter"))), (4,), "vault", 1.1)
mv("keel_herb_garden", "Herb garden grows", steps(heal(330, 48, 6, (1, 1.25, 1.5, 1.875), True), lambda: (grains("leaves grass foliage", 2, 40, 18, -9, (.8, 1.3), .9, d=.4), grains("creak_b wicker", 3, 22, 6, -12, (1.1, 1.6), d=.4), bed("stream", 4, 46, -20, .5, 1.))), (), "open", .9)
mv("keel_cure_all", "Cure for all", steps(heal(523, 36, 5, (1, 1.25, 1.5, 2, 2.5), True), lambda: (holy_blow(7, -5, 1.5, 523), bed("rain_drops", 6, 34, -13, .35, 1.3, high=800))), (), "vault", 1.)
mv("keel_last_prayer", "The last prayer", steps(lambda: (choir(0, 48, -3, 1., .55, notes=(1, 1.5, 2, 2.5)), m.put(c("bell", d=3., r=.55, low=4500), 1, -6, .7), breath(0, 10, -8, 150, 2000)), lambda: (holy_blow(12, 0, 1.8, 330), shimmer(660, 12, 44, 22, -11, "light", .8))), (12,), "vault", 1.4)
mv("keel_prayer_light", "Prayer of light", steps(lambda: holy_charge(0, 3, -10, 880), lambda: holy_blow(3, -2, 1.1, 880)), (3,), "hall", .8)
mv("keel_holy_prayer", "Holy prayer", steps(lambda: (choir(0, 44, -6, 1.5, .6, notes=(1, 1.25, 1.5)), [m.put(tone("bowl_sing", 392 * q, a=.05, low=6000), 3 + i * 6, -7, .7) for i, q in enumerate((1, 1.125, 1.25, 1.5, 2))])), (), "vault", 1.)

# ================================================================ Sophie: the spirits
mv("sophie_spirit_burst", "Spirits burst", steps(lambda: (arcane_charge(0, 5, -12), shimmer(1175, 0, 6, 6, -10)), lambda: (wind_blow(7, 0, 1.2), star_blow(7.2, -4))), (7,), "hall", .8)
mv("sophie_wisp", "Wisps circle", steps(lambda: [m.put(tone("glass_b", 988 * q, a=.05, low=7000), 2 + i * 4.5, -8, .8) for i, q in enumerate((1, 1.5, 1.25, 1.875, 1.5))], lambda: (breath(0, 10, -13, 400, 1800), grains("wing_b", 3, 20, 4, -16, (1.5, 2.), d=.3))), (), "hall", .7)
mv("sophie_gale_lift", "Gale lifts", steps(lambda: (wind_charge(0, 4, -8), air(10, 1, 200, 2600, 18, .5), air(12, -5, 300, 1200, 15, .4, "wind_howl")), lambda: grains("leaves", 3, 18, 8, -11, (1., 1.4), d=.3)), (), "open", .7)
mv("sophie_flame_spirit", "Flame spirit", steps(lambda: (m.put(c("howl", r=1.6, high=600), 0, -13, .6), fire_charge(0, 3, -9)), lambda: (fire_blow(4, 0, 1.4), air(10, -6, 300, 1500, 12, .3, "torch"))), (4,), "open", .8)
mv("sophie_tide_spirit", "Tide spirit", steps(lambda: (water_charge(0, 8, -8), m.put(tone("glass_rub", 440, a=.1, d=1.), 2, -10, .8)), lambda: (water_blow(8, -2, 1.3), water_blow(16, -6, 1.1))), (8,), "cave", .9)
mv("sophie_wind_spirit", "Wind spirit", steps(lambda: (wind_charge(0, 4, -10), bed("wind", 3, 36, -6, .3, 1.2), bed("wind_howl", 6, 34, -13, .5, 1.)), lambda: wind_blow(5, -3, 1.3)), (), "open", .8)
mv("sophie_earth_spirit", "Earth spirit", steps(lambda: (earth_charge(0, 8, -6), bed("grind", 8, 40, -13, .4, .8, low=1600)), lambda: earth_blow(8, -3, 1.2), lambda: [m.strike(c("brick", r=jit(.6, .9)), t, -10) for t in (16, 23, 30, 37)]), (8,), "cave", .8)
mv("sophie_four_spirits", "Four spirits", steps(lambda: (star_charge(0, 8, -12),), lambda: (fire_blow(9, -4, 1.2), water_blow(11, -5, 1.1), wind_blow(13, -4, 1.2), earth_blow(15, -4, 1.2))), (9,), "hall", 1.)
mv("sophie_blessing", "Spirit blessing", steps(heal(440, 48, 5, (1, 1.25, 1.5, 2), True), lambda: (grains("wing_b leaves", 5, 36, 10, -16, (1.3, 1.8), d=.3), wind_blow(6, -10, 1.3))), (), "hall", 1.)
mv("sophie_spring_of_life", "Spring of life", steps(lambda: (water_charge(0, 8, -9), water_blow(8, -5, 1.1), bed("stream", 8, 46, -7, .2, 1.1), bed("splash_s", 8, 40, -16, .3, 1.)), heal(494, 48, 10, (1, 1.5, 2))), (), "cave", .9)
mv("sophie_prayer_dance", "Prayer dance", steps(lambda: voice((1, 1.25, 1.5, 1.25, 1.875, 1.5), 440, 2, 6.5, -7, 48), lambda: [m.strike(c("jingle", d=.5, r=jit(.9, 1.2)), t, -11, .5) for t in (2, 9, 15, 22, 28, 35, 41)]), (), "hall", 1.)

# ================================================================ Formar: the elf archer
mv("formar_piercing_light", "Piercing arrow of light", steps(shots((2,), 9), lambda: (hum(1047, 2, 12, -7, "glass_rub", .2), holy_blow(9, -3, 1., 784))), (2, 9), "open")
mv("formar_far_sight", "Far sight", steps(lambda: (m.put(tone("glass_b", 1319, a=.02), 3, -6, .8), hum(440, 0, 30, -11, "glass_rub", .3, (1, 1.5)), m.put(c("crow", r=1.5, high=900), 8, -14, .6)), lambda: shimmer(1319, 3, 24, 8, -13, "open", .7)), (), "vault", .9)
mv("formar_lightstep", "Light step", dash("star", 7), (7,))
mv("formar_fire_dragon_shot", "Fire dragon arrow", steps(shots((2,), 11, None, 1.4), lambda: (roar(2.5, -9, .7), air(7, -3, 300, 1800, 12, .7, "torch"), fire_blow(11, 1, 1.6))), (2, 11), "open", .9)
mv("formar_hard_shot", "Heavy arrow", steps(shots((3,), 9, None, 1.7), lambda: (earth_blow(9, -1, 1.2), m.strike(c("sword_clash", r=.55), 9.2, -6))), (3, 9))
mv("formar_falcon_mark", "Falcon marks prey", steps(lambda: (m.put(c("raven_a", r=1.35, high=500), 1, -4, .5), m.put(c("wing_a", r=1.3), 2, -9), shimmer(880, 4, 14, 5, -13, "minor")), lambda: (m.strike(tone("bowl_high", 880, d=1.), 9, -5), m.strike(c("switch", r=.8), 9.2, -6))), (9,), "hall", .8)
mv("formar_evasive_roll", "Evasive roll", steps(dash("wind", 8), lambda: (m.strike(c("thump_b", r=1.3, low=1200), 8, -9), grains("leaves cloth", 1, 10, 6, -10, (1., 1.4), d=.2))), (8,))
mv("formar_gale_barrage", "Gale barrage", steps(shots((2, 4, 6), 9, None, .85), lambda: (wind_blow(5, -7, 1.), wind_blow(10, -4, 1.))), (2, 9))
mv("formar_clear_mirror", "Clear mirror", steps(lambda: (ice_charge(0, 3, -12), [m.strike(tone("glass_b", 659 * q, d=1.), 1 + i * 1.2, -7, .7) for i, q in enumerate((1, 1.25, 1.5, 1.875, 2, 2.5))], hum(659, 6, 32, -10, "glass_rub", .25, (1, 1.5)))), (), "vault", 1.)
mv("formar_falling_star", "Falling star", steps(shots((2,), 11, None, 1.3), lambda: (star_charge(2, 6, -10), air(9, -2, 3400, 300, 9, .85), star_blow(11, 1, 1.8), earth_blow(11.3, -4, 1.3))), (2, 11), "open", 1.)
mv("formar_skyline", "Sky opens", steps(lambda: (choir(0, 40, -9, 2., .35, notes=(1, 1.5)), [m.put(c("wing_b", s, .5, .8), t, -6, .4) for t, s in ((3, .1), (11, .9))]), bloom("wind", 5, 1., 40)), (), "hall", .9)

# ================================================================ Merle: golems
mv("merle_golem_arm", "Golem arm punches", steps(lambda: (m.put(c("ratchet", .08, .3, .8), 0, -6), air(4, -6, 200, 1000, 6, .8), steam(0, 8, -12)), lambda: (earth_blow(5, -1, 1.1), clank(5.2, -4, .7)), lambda: m.put(c("ratchet", .08, .35, 1.2), 9, -8)), (5,), "cave", .6)
mv("merle_rock_shell", "Rock shell", steps(lambda: (earth_charge(0, 6, -8), [m.strike(c("brick", r=.7 + .05 * i), 1 + i, -6) for i in range(6)]), lambda: (earth_blow(7, -4, 1.1), clank(7.2, -9, .6), hum(147, 8, 44, -13, "bowl_low", .4))), (7,), "cave", .8)
mv("merle_rubble_throw", "Rubble flies", steps(lambda: (grains("stones brick", 0, 8, 9, -6, (.8, 1.3), .8), air(6, -5, 200, 1100, 10, .6)), lambda: (earth_blow(10, 0, 1.3), grains("stones", 11, 18, 4, -9, (.8, 1.1), d=.4))), (10,), "cave", .8)
mv("merle_rocket_arm", "Rocket arm", steps(lambda: (clank(1, -7), fire_charge(0, 2, -10), air(5, -1, 400, 2000, 10, .4, "torch", r=1.3), steam(1, 8, -12)), lambda: (fire_blow(9, 0, 1.3), clank(9.2, -5, .6))), (9,), "open", .8)
mv("merle_vibration_fist", "Vibration fist", steps(lambda: (air(3, -6, 1800, 200, 5, .9), bed("mains", 2, 14, -8, .3, .7)), lambda: (earth_blow(4, 1, 1.5), bed("buzz", 4, 16, -12, .1, .5, low=900))), (4,), "cave", .9)
mv("merle_shell_shield", "Shell shield", steps(lambda: (arcane_charge(0, 5, -13), [m.strike(c("metal_b", r=.8 + .06 * i), 1 + i * .9, -8) for i in range(6)]), lambda: (clank(7, 0, .6), arcane_blow(7.2, -5), bed("mains", 8, 44, -15, .3, 1.1))), (7,), "hall", .8)
mv("merle_repair_kit", "Repairs made", steps(lambda: (m.put(c("clock_wind", .5, 1., 1.3), 1, -8), m.put(c("ratchet", .08, .3, 1.3), 6, -8), [m.strike(c("driver", d=.3, r=jit(.9, 1.2)), t, -9) for t in (3, 11, 17)]), heal(659, 30, 8, (1, 1.5, 2))), (), "small", .6)
mv("merle_dungeon_master", "Workshop rises", steps(lambda: (earth_charge(0, 10, -6), bed("grind", 1, 16, -8, .6, .8), [clank(2 + i * 1.6, -9, .6 + .04 * i) for i in range(8)]), lambda: (earth_blow(14, -3, 1.3), m.strike(c("gong", r=.7, d=2.), 14.2, -6), bed("clock_box", 16, 42, -14, .3, .8))), (14,), "vault", 1.)
mv("merle_super_combine", "Golem combines", steps(lambda: [(air(1 + i * 1.5 + 2, -9, 300, 1800, 5, .8), clank(4 + i * 1.6, -4 + .5 * i, 1. - .08 * i)) for i in range(6)], lambda: (steam(12, 26, -9), earth_blow(14, 0, 1.4), arcane_blow(14.3, -5, 1.2), hum(110, 16, 44, -11, "bowl_low", .3, (1, 1.5)))), (14,), "vault", 1.)
mv("merle_eye_beams", "Eye beams", steps(lambda: (volt_charge(0, 4, -10), hum(880, 4, 19, -8, "buzz", .5, (1, 1.02)), bed("mains", 4, 19, -7, .3, 1.6, high=200)), lambda: (volt_blow(4, -6), fire_blow(9, -6), fire_blow(15, -6))), (4,), "open", .7)
mv("merle_rail_cannon", "Rail cannon fires", steps(lambda: (volt_charge(0, 6.5, -5), m.put(c("clock_wind", .5, .5, 1.8), 0, -10), back("cymbal_rev", 7, -9)), lambda: (volt_blow(7, 2, 1.6), fire_blow(7.3, -5, 1.2), clank(7.6, -7, .5))), (7,), "open", 1.1)

# ================================================================ Luke: curses
mv("luke_hunger_aura", "Hunger spreads", steps(lambda: (dark_charge(0, 6, -9), bed("wind_howl", 3, 34, -7, .5, .55, low=1600), [back("thump_b", t, -10, r=.6) for t in (13, 21, 29)]), lambda: dark_blow(6, -4, 1.1)), (), "cave", .9)
mv("luke_ravenous_bite", "Curse bites", steps(lambda: (roar(1, -8, 1.3), air(5, -7, 400, 1600, 6, .9)), lambda: (dark_blow(6, -1, .9), m.strike(c("scissors", r=.6), 6, -2), m.strike(c("splinter", r=.9, d=.5), 6.2, -5))), (6,))
mv("luke_fading_light", "Light fades", steps(lambda: (dark_charge(0, 5, -8), air(12, -7, 3000, 120, 22, .3)), lambda: (dark_blow(5, 0, 1.4), shimmer(440, 6, 22, 7, -15, "dark", .6))), (5,), "cave", 1.1)
mv("luke_acid_spit", "Acid spits", steps(lambda: (acid_charge(0, 3, -10), m.strike(c("blop", r=.6), 2, -2), air(7, -8, 300, 1400, 9, .7)), lambda: acid_blow(10, 0, 1.2)), (2, 10), "small", .7)
mv("luke_poison_cloud", "Poison cloud", steps(lambda: (acid_charge(0, 8, -9), acid_blow(6, -4, 1.4), bed("steam", 6, 38, -10, .3, .55, low=3000), bed("boil", 8, 36, -14, .5, .7))), (), "small", .7)
mv("luke_hex_mark", "Hex marks", steps(lambda: (paper((1, 3, 5), -3), air(6, -9, 500, 2000, 9, .7)), lambda: (dark_charge(4, 8.5, -12), dark_blow(9, -2), m.strike(tone("bowl_low", 196, d=1.6), 9.2, -5))), (9,), "vault", .9)
mv("luke_spirit_ward", "Spirit ward", steps(lambda: (paper((1, 2.5, 4, 5.5, 7, 8.5), -6), arcane_charge(0, 7, -14)), lambda: (m.strike(c("bell", d=2., r=.9), 9, -4, .5), dark_blow(9.2, -8), hum(220, 10, 44, -11, "bowl_sing", .3, (1, 1.5)))), (9,), "vault", .9)
mv("luke_yin_yang", "Yin and yang turn", steps(lambda: (dark_charge(0, 8, -8), holy_charge(0, 8, -10, 392), m.strike(c("gong", d=2.6, r=.75), 8, -1, .5)), lambda: (dark_blow(8.2, -3, 1.2), holy_blow(9, -5, 1.3, 392), bed("wind", 10, 44, -12, .4, .8))), (8,), "vault", 1.2)
mv("luke_spirit_wall", "Spirit wall", steps(lambda: (paper([1 + .7 * i for i in range(8)], -5), [m.strike(c("thump_b", r=.8 + .04 * i, low=900), 1.5 + .9 * i, -10) for i in range(6)]), lambda: (dark_blow(9, -4), m.strike(c("bell", d=1.8, r=.7), 9.2, -6), hum(165, 10, 44, -11, "bowl_low", .3))), (9,), "vault", .9)
mv("luke_swamp_wave", "Swamp wave", steps(lambda: (acid_charge(0, 4, -8), bed("splash_big", 2, 16, -10, .3, .6)), lambda: (water_blow(3, -3, 1.3), acid_blow(6.5, -4), water_blow(10, -5, 1.4))), (3,), "cave", .8)
mv("luke_killing_seal", "Killing seal", steps(lambda: (paper((1, 2.5, 4, 5.5), -4), dark_charge(0, 9.5, -6), back("cymbal_rev", 10, -10)), lambda: (dark_blow(10, 1, 1.5), m.strike(c("sword_clash", r=.45), 10.2, -5), swing(10.4, -4, True, .7))), (10,), "vault", 1.1)

# ================================================================ Rosalina: songs (our own melodies)
mv("rosalina_hush", "A hushing song", steps(lambda: voice((2, 1.5, 1.25, 1), 523, 0, 5.5, -5, 30), lambda: ice_blow(10, -9)), (), "vault", 1.)
mv("rosalina_lullaby", "Lullaby", lambda: voice((1.5, 1.25, 1, 1.25, 1.5, 1.125, 1), 392, 1, 6.4, -5, 48), (), "hall", 1.2)
mv("rosalina_tide_chant", "Tide chant", steps(lambda: voice((1, 1.2, 1.5, 1.2, 1.8), 330, 1, 6.2, -4, 36), lambda: (water_charge(2, 30, -13), water_blow(5, -9))), (), "cave", 1.)
mv("rosalina_aria_courage", "Aria of courage", steps(lambda: voice((1, 1.25, 1.5, 2, 1.875, 2), 440, 1, 6.2, -4, 44), lambda: [m.put(sub(.5, 75, 48), t, -10, .2) for t in (4, 16, 28)]), (), "hall", 1.1)
mv("rosalina_hymn_tides", "Hymn of the tides", steps(lambda: voice((1, 1.5, 1.25, 1.875, 1.5, 2, 1.5), 370, 2, 6.2, -5, 48), lambda: (bed("rain_drops", 4, 46, -15, .3, 1.1, high=900), water_blow(12, -11, 1.3))), (), "vault", 1.2)
mv("rosalina_marching_song", "Marching song", steps(lambda: voice((1, 1, 1.5, 1.335, 1.5, 2), 349, 0, 6, -5, 40), lambda: [(m.strike(c("thump_a", r=.9, low=1500), t, -2), m.strike(c("thump_b", r=1.2, low=2500), t + 3, -8)) for t in (1, 7, 13, 19, 25, 31)]), (), "open", .8)
mv("rosalina_dirge", "Dirge", steps(lambda: voice((1.2, 1.067, 1, .8), 294, 1, 8, -4, 36, .7), lambda: (m.put(c("bell", d=2.8, r=.5, low=2800), 1, -6, .7), m.put(c("bell", d=2., r=.5, low=2800), 18, -9, .7))), (), "vault", 1.3)
mv("rosalina_high_song", "The high song", steps(lambda: voice((1, 1.5, 2, 2.5, 3), 523, 0, 5.6, -5, 40), lambda: (shimmer(1047, 6, 30, 12, -12), breath(0, 8, -12, 400, 2600))), (), "hall", 1.1)
mv("rosalina_sky_dance", "Sky dance", steps(lambda: voice((1, 1.25, 1.875, 1.5, 2, 2.25), 415, 0, 5.8, -6, 40), lambda: (bed("wind", 2, 36, -12, .5, 1.3), [m.put(c("wing_b", s, .45, 1.1), t, -11, .4) for t, s in ((4, .1), (18, 1.6))])), (), "hall", 1.)
mv("rosalina_requiem", "Requiem", steps(lambda: (voice((1.5, 1.2, 1.125, 1), 330, 0, 8, -5, 36), choir(0, 36, -8, 1.26, .4, notes=(1, 1.2, 1.5))), lambda: [holy_blow(t, -6, 1.2, 330) for t in (3, 9, 15)]), (), "vault", 1.4)
mv("rosalina_siren_chorus", "Siren chorus", steps(lambda: (voice((1, 1.067, 1.5, 1.6, 2), 392, 0, 6, -5, 36), voice((1.5, 1.6, 2, 2.133, 3), 392, 2, 6, -11, 36)), lambda: (air(14, -9, 300, 2000, 22, .4), water_charge(2, 26, -15))), (), "cave", 1.3)

# ================================================================ Igunomas: spear and sea
mv("igunomas_fierce_slash", "Sea spear sweeps", steps(cuts((4,), True, None), lambda: (air(6, -6, 300, 1500, 9, .5), water_blow(6, -5))), (4,))
mv("igunomas_tide_step", "Tide step", dash("water", 7), (7,))
mv("igunomas_thrust", "Spear thrusts", steps(lambda: [(air(3 + i * 3, -7, 900, 3200, 4, .8, r=1.3), m.strike(c("sword_slide", r=1.3 + .08 * i, d=.4), 3 + i * 3, -5), m.strike(c("splash_s", r=1.2), 4 + i * 3, -5)) for i in range(3)]), (3, 9), "open")
mv("igunomas_whirlpool", "Whirlpool spins", steps(lambda: (water_charge(0, 6, -6), bed("stream", 3, 28, -3, .5, .7), air(10, -7, 200, 900, 13, .5), air(20, -8, 250, 1100, 13, .5)), lambda: water_blow(7, -5, 1.4)), (), "cave", .8)
mv("igunomas_water_dragon", "Water dragon", steps(lambda: (water_charge(0, 3, -8), roar(1.5, -11, .6), air(7, -3, 200, 1500, 13, .7), bed("stream", 1, 12, -6, .9, 1.4)), lambda: water_blow(11, 1, 1.7)), (11,), "cave", 1.)
mv("igunomas_riptide", "Riptide rushes", steps(dash("water", 7, 1.3), lambda: (bed("stream", 0, 14, -6, .5, 1.5), swing(7, -7))), (7,))
mv("igunomas_leg_sweep", "Sweeping leg", steps(lambda: (air(5, -4, 250, 1400, 9, .6, r=.8), m.strike(c("cloth", r=.8), 4, -6)), lambda: (water_blow(6, -6), m.strike(c("thump_a", r=1., low=1500), 6, -3))), (6,))

# ================================================================ Shia: beast fists
def punch(t, db=0, r=1.): m.strike(c("thump_b", r=r), t, db); m.strike(c("cloth", r=1.3 * r), t, db - 7)
def claws(t, db=0, r=1.):
    air(t, db - 3, 900, 4200, 4, .7, r=1.4 * r)
    for i in range(3): m.strike(c("scissors", r=(.75 + .08 * i) * r, d=.4), t + i * .35, db - 8 - i)
mv("shia_wind_claws", "Wind claws", steps(lambda: [claws(t, -1 + .2 * t / 3, 1 + .05 * t / 2) for t in (2, 4, 6, 8, 10)], lambda: air(8, -9, 300, 1600, 12, .5)), (2,))
mv("shia_panther", "Panther leaps", steps(dash("dark", 7), lambda: (roar(0, -9, 1.35), claws(9, -2))), (7,))
mv("shia_tiger", "Tiger strikes", steps(lambda: roar(0, -3, 1.), lambda: (claws(5, 0, .8), claws(7, -2, .9), punch(5.2, 0, .8), boom(5, -4, (90, 40), .5, (), 1))), (5,), "cave", .7)
mv("shia_bear", "Bear slams", steps(lambda: (roar(0, -5, .7), air(7, -5, 1600, 200, 7, .9)), lambda: (earth_blow(8, 1, 1.6), punch(8.2, 0, .5))), (8,), "cave", 1.)
mv("shia_wind_god", "Wind god rises", steps(lambda: (roar(3, -9, .9), wind_charge(0, 5, -8), bed("wind_howl", 4, 28, -6, .4, 1.), air(9, -5, 200, 2000, 14, .5)), lambda: (wind_blow(6, -1, 1.4), claws(12), claws(18))), (), "open", .9)
mv("shia_exploding_fists", "Exploding fists", lambda: [(punch(3 + i * 1.7, -2 + .5 * i, .9 + .06 * i), m.strike(c("fire_hit", d=.4, r=1.3 + .08 * i), 3.3 + i * 1.7, -6)) for i in range(6)], (3,))
mv("shia_beast_form", "Beast form awakens", steps(lambda: (roar(3, 1, .75), dark_charge(0, 4, -13)), lambda: (earth_blow(5, -4, 1.3), bed("fire_bush", 6, 42, -10, .3, 1.), [m.put(sub(.5, 70, 46), t, -8, .1) for t in (13, 21, 29, 37)], claws(14, -8), claws(26, -8))), (5,), "cave", 1.)

# ---------------------------------------------------------------- build, check, deliver
def table():
    t = open(ROOT + "/src/main/java/com/newuniverse/nusmp/skill/PartyFx.java").read(); t = t[t.index("TABLE ="):t.index("MOVES = new")]
    return {a: int(b) for a, b in re.findall(r"\b((?:cecile|dogora|krena|keel|sophie|formar|merle|luke|rosalina|igunomas|shia)_\w+):(\d+)", t)}
def build(name, ticks):
    global m, rng
    _, where, tail, marks, fn = MOVES[name]; rng = np.random.default_rng(zlib.crc32(name.encode())); m = Mix(ticks, where, tail); fn(); mix = m.out(); ceil = CEIL; path = f"{OUT}/{name}.ogg"
    for _ in range(4):                                       # Vorbis moves the peaks a little: measured on the finished file, pressed again when one is over
        x = master(mix, ceil); raw = (x * 32767 + np.random.default_rng(1).uniform(-.5, .5, len(x))).round().astype("<i2").tobytes()
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "s16le", "-ar", str(SR), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "3", path], input=raw, check=True); top = abs(decode(path)).max()
        if top <= 10 ** (-1.5 / 20): break
        ceil *= 10 ** (-1.6 / 20) / top
    y = decode(path); edge = 20 * np.log10(max(abs(y[:44]).max(), abs(y[-44:]).max()) + 1e-6)
    bad = [w for w, b in (("loudness", abs(lufs(y) - TARGET) > .9), ("peak", 20 * np.log10(abs(y).max()) > -1.45), ("click", edge > -36)) if b]
    return f"{name:28}{ticks / 20:5.2f}s {len(y) / SR:5.2f}s {lufs(y):6.1f} LUFS {os.path.getsize(path) / 1024:4.0f} KB" + ("   PROBLEM: " + ", ".join(bad) if bad else "")
if __name__ == "__main__":
    T = table(); assert set(T) == set(MOVES), set(T) ^ set(MOVES)
    os.makedirs(OUT, exist_ok=True); names = sys.argv[1:] or list(T)
    out = [build(n, T[n]) for n in names]; bad = [l for l in out if "PROBLEM" in l]
    print("\n".join(bad)); print(f"{len(out)} sounds, {len(bad)} with problems, {sum(os.path.getsize(f'{OUT}/{n}.ogg') for n in names) / 1e6:.1f} MB")
    if not sys.argv[1:]:
        p = ROOT + "/src/main/resources/assets/anime_multiverse/sounds.json"; s = open(p).read().rstrip(); have = json.loads(s)
        add = [f'  "party.{n}": ' + json.dumps({"subtitle": f"subtitles.anime_multiverse.party.{n}", "sounds": [{"name": f"anime_multiverse:party/{n}"}]}) for n in T if f"party.{n}" not in have]
        if add: s = s[:-1].rstrip() + ",\n" + ",\n".join(add) + "\n}\n"; json.loads(s); open(p, "w").write(s)
        json.dump({f"subtitles.anime_multiverse.party.{n}": MOVES[n][0] for n in T}, open(ROOT + "/tools/lang/party_sounds.json", "w"), indent=2)
