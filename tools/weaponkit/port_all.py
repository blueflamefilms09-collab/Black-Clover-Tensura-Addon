"""Puts the big redesign (all_*.py: the 359 weapons, relics and hand items the owner said yes to) into the mod.
python -B port_all.py [--ids=a,b]      safe to run again: the old look is moved to classic_relic once and is the measure for the new one.
What it adds to the previews: floating pieces turn in the game (`orbit` groups), bows and crossbows get their draw states, whips keep their swing rig, the drill its turning head,
and the worn gauntlets and claw sit on the arm (HandWrap: mesh y = 0 is the cuff, x = z = 0 the middle of the arm)."""
import json, os, re, subprocess, sys
from multiprocessing import get_context
from all_run import *
from PIL import Image

MESH, SKIN = os.path.join(V.A, "weapon_meshes"), os.path.join(V.A, "textures/entity/weapon")
OLD_MESH, OLD_SKIN = (os.path.join(V.A.replace("src/main", "src/classic"), d, "classic_relic") for d in ("weapon_meshes", "textures/entity/weapon"))      # 7.54.0: the old looks are in the add-on Classic Looks
KEPT = ("waxing_moonblade", "waning_moonblade")                           # the Gacha lane's pair, approved by name, stays
STATES = ("_pull1", "_pull2", "_pull3", "_charged", "_spent")
#            recipe units -> sideways stretch, quarter turn (the back of the hand on +x), so that the cuff is as wide as the arm
WORN = {"vassal_claw": (1.0, False), "vassal_gauntlet": (.86, True), "black_sword_greed_gauntlets": (1.15, False), "black_sword_greed_gauntlets_left": (1.15, False)}
HOLD = {"vassal_book": (4, -24)}                                         # mesh units: held at the lower edge, clear of the body in both hands (tools/weapon_grip/hold_audit.py)
#            small blades: (blade width, thickness, length), or they are a line in the hand (weapon_sizes.json, WeaponSizesTest); the handle keeps its width
THIN = {"ackerman_twin_blades": (1.5, 3, 1), "brooch_pin": (1.6, 3, 1), "broodqueens_stinger": (1.8, 3, 1), "contingency_plan": (1.5, 3, 1), "dragon_force_twin_fangs": (1.3, 3, 1), "gate_scavengers_knife": (1.9, 3, 1),
        "genin_academy_kunai": (1.6, 3, .96), "primordial_hearth_blade": (1.4, 3, 1), "requiem_stand_arrow": (1.4, 2.6, 1), "the_stabshroom": (2.1, 3, 1), "thorn_princess_stiletto": (2.9, 3, 1), "vassal_projectile": (1.4, 3, 1)}
LIKE = {"spirit_of_boreas": ("magic_emperors_black_halberd", 1.07)}         # a new kind of weapon: placed and held like that one, this many times as long
FP = {"junglethorn_whip": (66.04, 29.71, 22.82), "vassal_whip": (148.55, 117.39, 65.65), "viper_whip": (54.21, 31.3, 26.86), "anheteps_sunscourge": (95.02, 74.82, 41.36), "brokenbond": (193.36, 156.54, 110.7), "starlight_whip": (113.73, 94.16, 58.67), "vassal_chain": (65.18, 95.54, 47.22), "white_whip_of_welting": (50.51, 32.34, 16.63), "spirit_of_boreas": (0, 82.453, -40), "aurliels_seraph_halberd": (49.14, 123.66, 24.29), "dead_blade": (34.53, 97.15, 22.75), "dragoons_halberd": (44.97, 123.4, 23.46), "overprotective_halberd": (53.11, 120.23, 24.25), "phoenix_flame": (43.96, 117.76, 24.1), "ravens_wing": (65.68, 141.34, 28.95), "seraph_wing_halberd": (27.05, 21.6, 12.64), "silver_wind_mountain_glaive": (65.85, 175.06, 28.49), "sun_gift": (45.29, 128.6, 22.57), "leviathans_crown_trident": (52, 129.75, 25.71), "otherworld_trident": (15.82, -14.38, 7.91), "efreetis_kusarigama": (25.38, 91.42, 5.04), "nekrathuls_pact_scythe": (33.44, 147.86, 38.78), "the_last_horseman": (26.49, 126.17, 79.33), "vassal_scythe": (19.65, 156.33, 63.79), "stick_of_youth": (30.93, 51.38, 8.95), "bone_lance": (50.91, 119.94, 24.19), "deepwatch_harpoon": (51.32, 127.12, 25.38), "direwolf_fang_spear": (46.87, 97.18, 19.49), "elders_spear": (103.13, 141.41, 51.26), "gae_bolg_heartseeker": (57.49, 148.07, 28.18), "gungnir_the_unerring": (53.27, 141.18, 26.2), "legendary_spear": (68.86, 189.28, 34.86), "lizardman_scouts_spear": (39.85, 97.26, 19.55), "rift_breaker": (53.52, 115.36, 24.42), "valkarins_stormlance": (67.8, 137.37, 28.2), "zephyrs_sigh": (26.79, 19.54, 13.34),
      "willbreaker": (51.18, 27.21, -17.06), "aurora_tonic_tray": (-3.3, -2.59, -4.86), "axel_frontier_club": (0, 18.87, -10.64), "club_of_rot": (5.12, -7.74, -7.87), "demon_shovel": (22.56, 42.45, 0), "lightworkers_scepter": (16.38, 47.01, -24.57), "rems_morning_star": (-19.78, -1.1, 11.81),
      "buster_sword": (-.003, 22, -32),
      "doom_hammer": (17.06, -39.59, -17.06), "familia_smiths_mace": (0.0, 20.8, -9.89), "mjolnir": (19.52, 15.39, 0.0), "sage_forge_hammer": (39.72, 32.84, -39.72), "starsplitter_hammer": (108.76, 99.03, 0.0), "the_legacy": (56.22, 33.35, -28.13), "the_librarians_maul": (52.11, 39.08, -8.69), "time_hammer": (61.33, 16.64, -14.94), "vanguard_hammer": (24.2, 27.02, -14.61), "vassal_hammer": (37.24, 36.78, -27.93)}                              # held here in your own view, so the whole weapon head is on the screen
FP.update({"hedge_wizards_oak_staff": (15.67, 43.58, -15.67), "wisp_staff": (0.07, 63.3, -53.98), "cantors_cinderstaff": (7.23, 6.83, 0), "emberwake_staff": (-6.97, 57.32, -59.03), "dark_master_staff": (0.43, 53.26, -47.17), "staff_of_the_apprentice": (0.15, 57.32, -20.9), "staff_of_the_magi": (0.01, 48.36, -59.88), "paradox": (0.08, 41.76, -29.73), "black_sword_greed_staff": (0, 77.3, -64.22), "catstaff": (-0.84, 55.72, -35.98), "nameless_sceptre": (38.12, 153.91, -38.12), "stormcaller_staff": (0, 43.43, -75.45)})                              # the staffs: the whole head is on the screen (first_person_fit.py; a scale under the json's goes in the json)
RIG = {"vassal_chain": ("chain", 55, (0, 55)), "vassal_whip": ("lash", 59, None), "starlight_whip": ("lash", 61, None), "anheteps_sunscourge": ("lash", 70, None)}      # where each lash starts, poles4 units
from swords_ref import R as REF                                          # remade after the anime
from clover import R as CLOVER                                           # the Black Clover weapons after the anime (owner's yes, 2026-12-26)
from maces import R as MACES, LORE                                       # the ten hammers and maces, at their lore sizes (owner's yes, 2026-12-27)
import maces2, poles2, poles3, poles4, shields                                                        # 169 to 174 and 176 ; twelve spears (poles2). Owner's yes, 2026-12-28
LORE = {**LORE, **maces2.LORE, **poles2.LORE, **poles3.LORE, **poles4.LORE, **shields.LORE}; RS.update(REF); RS.update(CLOVER); RS.update(MACES); RS.update(maces2.R); RS.update(poles2.R); RS.update(poles3.R); RS.update(poles4.R); RS.update(shields.R)      # poles3: halberds, glaives, tridents, scythes (owner's yes, 2026-12-28)
HANG = {"rems_morning_star", "efreetis_kusarigama"}                                              # the chain hangs by gravity (client/motion/HangMath.java)
import bows                                                            # twelve bows with a shape each (owner's yes, 2026-12-28)
RS.update(bows.R)
import staffs                                                          # thirteen staffs, Aladdin's among them (owner's yes, 2026-12-28)
RS.update(staffs.R)
RS.pop("valkyrie_drill_lance", None)                                     # keeps its original look: the owner's word
#            made in Blender (tools/blender/relic_redo.py) or repaired (clover_fix.py) and put in by port_blender.py
BLENDER = {"vassal_book", "vassal_fan", "vassal_gauntlet", "viola_of_moonlit_spirits", "wisp_lantern", "written_consent", "zogratis_hourglass", "elsdocia", "elsdocia_legacy"}
for _i in BLENDER: RS.pop(_i, None)
kit_root = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); SPECS = os.path.join(kit_root, "tools/weaponmotion/motion_specs.json")


def move(i):
    """The look the game showed until now goes to classic_relic (only once; the up / vu upgrade files stay where they are)."""
    for n in [i] + [i + s for s in STATES]:
        src, sz, dst = os.path.join(MESH, n + ".txt"), os.path.join(V.A, "weapon_meshes_sz", n + ".txt"), os.path.join(OLD_MESH, n + ".txt")
        if not os.path.exists(src) or os.path.exists(dst): continue
        os.replace(sz if os.path.exists(sz) else src, dst)
    for s in [t + g for t in STATES for g in ("", "_glow")]:               # a draw state's own old skin would be drawn on the new mesh
        a, b = os.path.join(SKIN, i + s + ".png"), os.path.join(OLD_SKIN, i + s + ".png")
        if os.path.exists(a) and not os.path.exists(b): os.replace(a, b)
    for s in ("", "_glow") + ("_prism_glow",) * (i == "shishou"):
        a, b = os.path.join(SKIN, i + s + ".png"), os.path.join(OLD_SKIN, i + s + ".png")
        if not os.path.exists(b):
            if os.path.exists(a): os.replace(a, b)
            else: Image.new("RGBA", (16, 16)).save(b)                     # it had no glow: a blank one, so the new glow is never drawn on the old mesh


def recipe(i):
    held = []; real = Weapon.grip
    Weapon.grip = lambda self, y0, y1, *a: (held.append((y0, y1)), real(self, y0, y1, *a))[1]
    try: w, L = RS[i]()[:2]
    finally: Weapon.grip = real
    return w, L, held


def groups(w, i):
    """(first, last, point, axis, speed) of the pieces that turn. Sparks circle a straight weapon; on bows, shields, whips and curved blades they stay where they are (they would sweep through the hand)."""
    k = classes[i]
    if i in RIG or i in HANG: return []
    out = [(a, b, at, (0, 0, 1) if k == "shield" else axis, sp) for a, b, at, axis, sp in getattr(w, "spins", [])]
    if k in ("bow", "crossbow"): out = [(a, b, at, (1, 0, 0) if k == "bow" else axis, sp * .5) for a, b, at, axis, sp in out]
    m = [n for n, q in enumerate(w.q) if q[0] == "motes"]
    if m and k not in ("bow", "crossbow", "shield"):
        x = np.array([np.mean([v[0] for v in w.q[n][3]]) for n in m]); c = 0.0 if abs(np.median(x)) < 8 else float(np.median(x))
        if np.abs(x - c).max() < 34 and abs(c) < 16: out.append((m, None, (c, 0, 0), (0, 1, 0), 1.4))
    return out


def ranged(w, i, state):
    """Moves the limbs and the string of a finished bow or crossbow into a draw state; returns the quads to write."""
    p = {"": 0.0, "_pull1": .4, "_pull2": .72, "_pull3": 1.0, "_charged": 1.0, "_spent": 0.0}[state]; bow_ = classes[i] == "bow"
    if i in ("bolt_thrower", "crossbow_of_swift_death") and state == "": p = 1.0    # these two load themselves: the plain mesh is the loaded one
    bolt = p == 1.0 and state in ("", "_charged"); out = []
    ends = np.array([v for q in w.q if q[0] == "string" for v in q[3]])
    if bow_:
        lo, hi = ends[:, 1].min(), ends[:, 1].max(); T, Y = (lo + hi) / 2, (hi - lo) / 2; D = .3 * Y * 1.9
        for part, layer, strip, P, uv in w.q:
            if part == "arrow" and p == 0: continue
            P = [np.array(v, float) for v in P]
            for v in P:
                t = min(1.2, abs(v[1] - T) / Y); b = 9 * p * t * t
                if part == "arrow": v[0] += D * (1 - p)
                elif part.startswith("string"): v[0] -= b + D * p * max(0, 1 - t)
                else: v[0] -= b
            out.append((part, layer, strip, P, uv))
        return out
    X = np.abs(ends[:, 0]).max(); tip = ends[np.abs(ends[:, 0]).argmax(), 1]; nock = ends[:, 1].min() if ends[:, 1].min() < tip - 3 else ends[:, 1].max()
    for part, layer, strip, P, uv in w.q:
        if part.startswith("bolt") and not bolt: continue
        P = [np.array(v, float) for v in P]
        for v in P:
            u = min(1.0, abs(v[0]) / X)
            if part.startswith("string"): v[1] += (1 - p) * (7 + (tip - nock) * (1 - u))
            elif v[1] > tip - 14: v[1] += 7 * (1 - p) * u * u
        out.append((part, layer, strip, P, uv))
    return out


def arrow(w):
    """The nocked arrow, along +x, drawn only in the pull states. At full draw its nock is on the drawn string."""
    s, g = getattr(w, "arrow", ("E8FBFF", "9FE8FF")); e = np.array([v for q in w.q if q[0] == "string" for v in q[3]])
    lo, hi = e[:, 1].min(), e[:, 1].max(); T, Y = (lo + hi) / 2, (hi - lo) / 2; x = np.median(e[np.abs(e[:, 1] - T) < Y * .3][:, 0]) - .3 * Y * 1.9
    a = len(w.q); c = lambda p, k, col, kind, **n: curve(w, p, k, col, kind, part="arrow", z=5.5, **n); L = .3 * Y * 1.9 + 34
    c([(x, T), (x + L, T)], .9, "8A6A42", "even", th=1, seg=4); c([(x + L - 2, T), (x + L + 12, T)], 3.4, s, "horn", glow=g, th=2, seg=4)
    for u in (1, -1): c([(x + 3, T + u * .6), (x + 15, T + u * 3.4)], 2.4, s, "petal", glow=g, th=.7, seg=3)
    w.q[a:] = [("arrow", *q[1:]) for q in w.q[a:]]


def port(i):
    old = V.load(mesh_of(LIKE.get(i, (i,))[0])[0]); cls = classes[i]; w, L, held = recipe(i); ly, P, _, _ = old["quads"]; ys = P[ly == 0][..., 1]; f = np.ptp(ys) / L
    if i in LORE: f = LORE[i] / old["place"][3] / V.gl.read_display(A.display(i), "thirdperson_righthand")[2] / L
    grip = np.array(V.grip_of(old, cls), float); px = (grip[1] - ys.min()) / np.ptp(ys) * L
    if held: px = min((min(max(px, a + (b - a) * .3), b - (b - a) * .3) for a, b in held), key=lambda v: abs(v - px))      # the hand stays on the new handle
    spun = {n for a, b, *_ in getattr(w, "spins", []) for n in range(a, b)}; solid = np.array([v[1] for n, q in enumerate(w.q) if q[1] == 0 and n not in spun for v in q[3]])
    px = min(max(px, solid.min() + 2), solid.max() - 2)                   # never beside the item (a floating core)
    if i == "devil_contract": px = 8                                      # held by its lower rod
    S = np.array((f, f, f)); turn = lambda v: v
    if i in WORN:
        k, q = WORN[i]; S = S * (k, 1, k); grip[[0, 2]] = 0; px = grip[1] / f
        if q: turn = lambda v: np.array((v[2], v[1], -v[0]))
    if i in THIN:
        k, z, y = THIN[i]; S = S * (y, y, y * z); top = max((b for a, b in held), default=px + 8); turn = lambda v, k=k: np.array((v[0] * (1 + (k - 1) * min(1, max(0, (v[1] - top) / 12))), v[1], v[2]))
    if i == "valkyrie_drill_lance": grip[[0, 2]] = 0                      # the drill turns about x = z = 0
    shift = np.array((grip[0], grip[1] - px * f, grip[2])); tr = lambda v: turn(np.asarray(v, float)) * S + shift
    if i not in WORN:                                                     # the middle stays where the old one had it (dropped items, frames); only the hand moves to the new handle
        new = np.array([tr(v) for n, q in enumerate(w.q) if q[1] == 0 and n not in spun for v in q[3]]); was = P[ly == 0].reshape(-1, 3)
        move_ = (was.min(0) + was.max(0) - new.min(0) - new.max(0)) / 2; move_ *= (cls == "handitem", 1, cls in ("handitem", "shield")); shift = shift + move_; grip = grip + move_
    if i in HOLD: grip = grip + (*HOLD[i], 0)                             # only the held point moves, the model stays
    if cls == "bow": arrow(w)
    spins = groups(w, i); layer_of, header = {}, []
    for n, (a, b, at, axis, sp) in enumerate(spins):
        header.append("orbit %d %.3f %.3f %.3f %g %g %g %g 0 1" % (3 + n, *tr(at), *axis, sp))
        ids = a if b is None else range(a, b); solid = {tuple(np.ravel(w.q[q][4])) for q in ids if w.q[q][1] == 0}
        for q in ids: layer_of[id(w.q[q])] = None if w.q[q][1] == 2 and tuple(np.ravel(w.q[q][4])) in solid else 3 + n      # the turning group draws its own glow
    base = [(q[0], layer_of.get(id(q), q[1]), *q[2:]) for q in w.q]; base = [q for q in base if q[1] is not None]
    if i == "valkyrie_drill_lance": base = [q for q in base if not q[0].startswith("drill")] + [q for q in base if q[0].startswith("drill")]
    if i in LIKE:                                                         # longer about its middle
        x, y, a, s, b = old["place"]; k = LIKE[i][1]; m = (px * f + shift[1] - b) * s * (k - 1); t = np.radians(a); old["place"] = (x - m * np.cos(t), y - m * np.sin(t), a, s * k, b)
    states = [""] + [s for s in STATES if os.path.exists(os.path.join(OLD_MESH, i + s + ".txt"))]; most = 0
    for st in states:
        w.q = base; qs = ranged(w, i, st) if cls in ("bow", "crossbow") else base
        out = ["# made by tools/weaponkit/port_all.py", "place %.5f %.5f %.3f %.6f %.3f" % tuple(old["place"]), "gripxyz %.3f %.3f %.3f" % tuple(grip), *(["fpgrip %g %g %g" % FP[i]] if i in FP else []), "orient manual",
               "glow FFFFFF " + ("0.20 0.75 1.0" if st == "_charged" else "0.12 0.45 1.0")] + header + ["part grip"] * (i == "valkyrie_drill_lance"); parts, drilled = [], False
        for n, (part, layer, _, p, uv) in enumerate(qs):
            if part.startswith("drill") and not drilled: out.append("part drill"); drilled = True
            v = [tr(x) for x in p]; k = np.cross(v[1] - v[0], v[2] - v[0]) + np.cross(v[2] - v[0], v[3] - v[0]); k /= max(np.linalg.norm(k), 1e-9)
            out.append(" ".join(["q", str(layer)] + ["%.3f %.3f %.3f %.3f %.3f" % (*x, u[0] / 2, u[1] / 2) for x, u in zip(v, uv)] + ["%.4f %.4f %.4f" % tuple(k)]))
            if parts and parts[-1][0] == part: parts[-1][2] += 1
            else: parts.append([part, n, 1])
        if i in HANG: out += maces2.hang_lines(w, tr, qs)
        if i in RIG or i in HANG: out += ["# part %s %d %d" % tuple(x) for x in parts]
        assert len(qs) <= 1500, (i, len(qs)); most = max(most, len(qs))
        open(os.path.join(MESH, i + st + ".txt"), "w").write("\n".join(out) + "\n")
    w.glow[w.glow[..., 3] == 0] = 0
    for s, arr in (("", w.skin), ("_glow", w.glow)): Image.fromarray(np.clip(arr, 0, 255).round().astype(np.uint8), "RGBA").save(os.path.join(SKIN, i + s + ".png"), optimize=True)
    if i == "shishou":                                                    # its rainbow glow (ExSingularityFx) is the glow skin without a colour of its own
        a = np.array(Image.open(os.path.join(SKIN, i + "_glow.png"))); a[..., :3] = np.where(a[..., 3:] > 0, a[..., :3].max(-1, keepdims=True), 0); Image.fromarray(a, "RGBA").save(os.path.join(SKIN, i + "_prism_glow.png"), optimize=True)
    rig = None
    if i in RIG:
        kind, y, at = RIG[i]; rig = dict(root_y=round(float(tr((0, y, 0))[1]), 2))
        if at: rig["anchor"] = [round(float(x), 2) for x in tr((*at, 0))]
    return i, most, len(states), len(header), rig


if __name__ == "__main__":
    pick = [a[6:].split(",") for a in sys.argv if a.startswith("--ids=")]; ids = [i for i in (pick[0] if pick else sorted(RS)) if i not in KEPT]
    for i in ids:
        if i not in LIKE: move(i)
    with get_context("fork").Pool(os.cpu_count()) as pool: got = pool.map(port, ids, 2)
    print(len(got), "written, most quads", max(g[1] for g in got), "| with turning pieces", sum(g[3] > 0 for g in got), "| extra draw states", sum(g[2] - 1 for g in got))
    open(os.path.join(V.A, "remade_weapons.txt"), "w").write("# The items whose new look (tools/weaponkit/port_all.py) replaces every older one, the up / vu upgrades included, unless vassalForms.classicKatanas is on.\n" + "\n".join(sorted((set(RS) | BLENDER) - set(LIKE))) + "\n") if not pick else None
    rigs = {g[0]: g[4] for g in got if g[4]}
    if rigs:
        t = open(SPECS).read()
        for i, r in rigs.items():
            line = re.search(r'    "%s": (\{.*?\})(,?)\n' % i, t); s = json.loads(line[1]); s.update(r); s.pop("anchor", None) if "anchor" not in r else None
            if s["kind"] == "chain": s["chain_parts"] = ["chain"]
            t = t.replace(line[0], '    "%s": %s%s\n' % (i, json.dumps(s), line[2]))
        open(SPECS, "w").write(t); subprocess.run([sys.executable, "-B", os.path.join(kit_root, "tools/weaponmotion/build_swing.py"), "--only", ",".join(rigs)], check=True)
