"""Where the hand really is on every weapon of the mod: numbers only (render.py draws). Changes nothing; reads the shipped meshes and model jsons.

    python -B audit.py            -> ../audit.json (needs numpy; ~3 min)
    python -B audit.py --merge id ...    measure only these again and put them into ../audit.json

It mirrors what the GAME does with default settings, which is not always what tools/weapon_grip/hold_audit.py assumes:
  * the mesh drawn: weapon_meshes_vu, weapon_meshes/up, the thickened _sz copy, else weapon_meshes
  * the display block vanilla applies (a missing left entry = the mirrored right one) apart from the one WeaponGrip.displays() finds (by MESH id, missing = no transform)
  * the grip class WeaponClasses gives for the MESH id ("up/<id>" is in no table, so it is a keyword guess)
Frames: hand frame = tools/weapon_grip/hold_audit.py's (+x to the player's right, +y forward, +z up the arm); body frame = vanilla model pixels, feet at y 0, front -z, right arm at x +4..+8."""
import json, math, os, re, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.dirname(HERE)
ROOT = os.path.abspath(os.path.join(OUT, *[".."] * 6))
sys.dont_write_bytecode = True
for d in ("tools/weapon_grip", "tools/relics"): sys.path.insert(0, os.path.join(ROOT, d))
import hold_audit as ha, grip_lib as gl, grip_table as gt, weapon_orientation as wo   # noqa: E402

A = gl.ASSETS
ha.MAX_W, ha.MAX_H = 1.1, 1.0          # ShieldFrame since 4.71.0; tools/weapon_grip/hold_audit.py still has the old 1.3 x 1.2 box
UPG = {"staff_of_the_magi", "wizard_kings_vow", "wand_of_the_wisdom_king", "hammer_of_thunderbolts", "gungnir_the_unerring", "kusanagi_the_grass_cutter", "leviathans_crown_trident",
       "calamity_wave_aegis", "hellblaze_the_demon_sin", "minotaur_kings_labrys", "dragon_force_twin_fangs", "dawnpiercer_crossbow"}      # relics/upgrade/UpgradeItems.ALL: read under the item's own id
GODB = {f[:-5] for f in os.listdir(os.path.join(A, "visual_upgrade")) if f.endswith(".json") and '"item"' in open(os.path.join(A, "visual_upgrade", f)).read()}      # client/vupgrade/godb: read under "up/<id>"
KEYWORDS = [("greataxe", "greataxe"), ("great_axe", "greataxe"), ("handaxe", "handaxe"), ("hand_axe", "handaxe"), ("crescent", "crescent"), ("scythe", "scythe"), ("axe", "battleaxe"), ("greatsword", "greatsword"),
            ("katana", "katana"), ("dadao", "dadao"), ("sabre", "sabre"), ("saber", "sabre"), ("scimitar", "sabre"), ("rapier", "rapier"), ("longsword", "longsword"), ("gladius", "shortsword"), ("xiphos", "shortsword"),
            ("shortsword", "shortsword"), ("dagger", "dagger"), ("knife", "dagger"), ("dirk", "dagger"), ("stiletto", "dagger"), ("cleaver", "cleaver"), ("trident", "trident"), ("glaive", "glaive"), ("halberd", "glaive"),
            ("naginata", "glaive"), ("spear", "spear"), ("lance", "spear"), ("pike", "spear"), ("staff", "staff"), ("wand", "wand"), ("whip", "whip"), ("crossbow", "crossbow"), ("longbow", "bow"), ("shortbow", "bow"),
            ("bow", "crossbow"), ("greathammer", "greathammer"), ("great_hammer", "greathammer"), ("hammer", "hammer"), ("maul", "hammer"), ("mace", "mace"), ("club", "club"), ("shield", "shield"), ("sword", "longsword"),
            ("blade", "longsword")]          # WeaponClasses.KEYWORDS
# drawn as a flat 16 x 16 sprite in the hand: id -> how many display blocks are applied (a builtin/entity item without a mesh draws its icon model inside its own display block: two)
FLAT = {"magic_tool_bow": 1, "djinn_weapon_belial_scythe_dark": 2}
UNUSED = {"devil_contract_book", "elsdocia_legacy"}          # mesh files no item uses (no Java id, no name)
HANDHELD = [((0, -90, 55), (0, 4, .5), .85), ((0, 90, -55), (0, 4, .5), .85), ((0, -90, 25), (1.13, 3.2, 1.13), .68), ((0, 90, -25), (1.13, 3.2, 1.13), .68)]         # minecraft:item/handheld
CLS = json.load(open(os.path.join(A, "weapon_classes.json")))
TABLE, GOLD, _ = gt.build()
BOWT = {}
for m in re.finditer(r'Map\.entry\("(\w+)", Tier\.(\w+)\)', open(os.path.join(ROOT, "src/main/java/com/newuniverse/nusmp/visual/sizes/BowSize.java")).read()): BOWT[m[1]] = {"HERO": 1.5, "FORM": 1.4, "RELIC": 1.35}[m[2]]
HANDLE = re.compile(r"grip|handle|hilt|ito$|tsuka|haft|shaft|pole|riser|stock|hand_bind|snath|menuki|^wrap|leather")
NOTHANDLE = re.compile(r"arrow|cap|guard|head|gem|gilt|star|blade")
BLADE = re.compile(r"blade|tip|edge|fuller|point|head|crescent|prong|spike|glass$|habaki")
SINGLE = {"katana", "sabre", "dadao", "cleaver", "handaxe", "battleaxe", "greataxe", "crescent", "scythe"}


def game_class(mesh_id):
    base = gl.STATE_SUFFIX.sub("", mesh_id)
    for t in (CLS["weapons"], TABLE["classOf"]):
        for i in (mesh_id, base):
            if i in t: return t[i], True
    return next((c for k, c in KEYWORDS if k in mesh_id), "item"), False


def load(path):
    """place, directive, gripxyz, body quads (static group), all quads incl. void/glow, parts [(name, y0, y1, x0, x1, z0, z1)] of the body."""
    r = dict(place=None, grip=None, xyz=None, manual=False); body, allq, parts, by_line, g = [], [], [], {}, "-"
    for n, line in enumerate(open(path, encoding="utf-8"), 1):
        v = line.split()
        if not v: continue
        if v[0] == "#" and len(v) == 5 and v[1] == "part": parts.append((v[2], int(v[3]), int(v[4])))
        elif v[0] == "place": r["place"] = [float(t) for t in v[1:6]]
        elif v[0] == "grip": r["grip"] = float(v[1])
        elif v[0] == "gripxyz": r["xyz"] = tuple(float(t) for t in v[1:4])
        elif v[0] == "orient" and v[1] == "manual": r["manual"] = True
        elif v[0] == "g": g = v[1] if len(v) > 1 else "-"
        elif v[0] in ("q", "qn") and int(v[1]) <= 2:
            st = 5 if v[0] == "q" else 8
            q = [[float(t) for t in v[2 + k * st:5 + k * st]] for k in range(4)]
            by_line[n] = (int(v[1]), q); allq.append(q)
            if v[1] == "0" and g == "-": body.append(q)
    if not body: body = allq
    r["body"], r["all"] = np.array(body), np.array(allq)
    r["parts"], r["raw_parts"], r["by_line"] = [], parts, by_line
    return r


def part_boxes(r):
    """The `# part` comment says first quad and count; the number is a line number or a quad index depending on the generator: use whichever fits."""
    keys = sorted(r["by_line"]); out = []
    if not r["raw_parts"] or not keys: return out
    as_line = all(a in r["by_line"] for _, a, _ in r["raw_parts"])
    for name, a, c in r["raw_parts"]:
        k0 = keys.index(a) if as_line else a
        qs = [r["by_line"][k] for k in keys[k0:k0 + c]]
        p = np.array([q for ly, q in qs if ly == 0]).reshape(-1, 3)
        if len(p): out.append((name, *(float(t) for t in (p[:, 1].min(), p[:, 1].max(), p[:, 0].min(), p[:, 0].max(), p[:, 2].min(), p[:, 2].max()))))
    return out


def section(body, y):
    """x and z extents of the cut at height y."""
    a, b = body, np.roll(body, -1, 1)
    d = b[..., 1] - a[..., 1]; hit = (a[..., 1] - y) * (b[..., 1] - y) <= 0
    hit &= np.abs(d) > 1e-9
    if not hit.any(): return None
    t = ((y - a[..., 1]) / np.where(np.abs(d) < 1e-9, 1, d))[..., None]; p = (a + (b - a) * t)[hit]
    return p[:, 0].min(), p[:, 0].max(), p[:, 2].min(), p[:, 2].max(), p


def jsn(i):
    p = os.path.join(A, "models/item", i + ".json")
    return json.load(open(p, encoding="utf-8")) if os.path.exists(p) else None


SHIELDS = set(re.findall(r'"(\w+)"', re.search(r"IDS = List\.of\((.*?)\);", open(os.path.join(ROOT, "src/main/java/com/newuniverse/nusmp/visual/shields/ShieldSet.java"), encoding="utf-8").read(), re.S)[1]))


def is_shield(mesh_id):
    """ShieldSet.isShieldMesh, read from the Java list (hold_audit.shield_mesh misses the four newest shields)."""
    return re.sub(r"(_curse|_lod|_orbit)+$", "", mesh_id.split("__")[0]) in SHIELDS


def item_json(mesh_id):
    """The json of the ITEM the mesh belongs to (what vanilla applies)."""
    for c in ha.model_ids(mesh_id, True) + ["legendary_bow"] * mesh_id.startswith("legendary_bow_curse"):
        j = jsn(c)
        if j is not None: return c, j
    return mesh_id, {}


def vanilla_display(j):
    d = [gl.read_display(j, k) for k in ha.KEYS]; blk = j.get("display") or {}
    for right, left in ((0, 1), (2, 3)):
        if ha.KEYS[left] not in blk: d[left] = d[right]         # ItemTransforms.Deserializer: no left entry = the right one, mirrored
    return d


def game_display(mesh_id, holdfit):
    for c in (ha.model_ids(mesh_id, True) if holdfit else [mesh_id, gl.STATE_SUFFIX.sub("", mesh_id)]):
        j = jsn(c)
        if j is not None: return [gl.read_display(j, k) for k in ha.KEYS]
    return [((0, 0, 0), (0, 0, 0), 1.0)] * 4


def rx(d): c, s = math.cos(math.radians(d)), math.sin(math.radians(d)); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


B = np.array([[1, 0, 0], [0, 0, 1], [0, -1, 0]], float)          # hand frame -> model pixels axes (item x: right, item y: forward = -z, item z: up the arm)


def to_body(q, left, arm=18.0):
    """Hand frame (blocks) -> the standing player in model pixels, the arm raised `arm` degrees (18 = vanilla's pose for a held item)."""
    return ((q @ B.T) * 16 + [-1.0 if left else 1.0, -10, -2]) @ rx(arm).T + [-5.0 if left else 5.0, 22, 0]


BOXES = dict(torso=((-4, 4), (12, 24), (-2, 2)), legs=((-4, 4), (0, 12), (-2, 2)), head=((-4, 4), (24, 32), (-4, 4)))


def inside(p):
    out = {}
    for n, b in BOXES.items():
        d = np.min([np.minimum(p[:, i] - b[i][0], b[i][1] - p[:, i]) for i in range(3)], 0)
        out[n] = float(max(0, d.max()))
    return out


ORDER = ((3, 0, 1, 2), (4, 5, 6, 7), (0, 4, 7, 3), (1, 2, 6, 5), (3, 7, 6, 2), (0, 1, 5, 4))


def json_quads(i):
    """The boxes of a block-style model json, turned into the unit cube: [(name, 6 x 4 x 3)]."""
    out = []
    for e in jsn(i)["elements"]:
        a, b = np.array(e["from"]) / 16, np.array(e["to"]) / 16; r = e.get("rotation")
        c = np.array([[x, y, z] for z in (a[2], b[2]) for x, y in ((a[0], a[1]), (b[0], a[1]), (b[0], b[1]), (a[0], b[1]))])
        if r:
            assert r["axis"] == "z"; o = np.array(r["origin"]) / 16; t = math.radians(r["angle"]); R = np.array([[math.cos(t), -math.sin(t), 0], [math.sin(t), math.cos(t), 0], [0, 0, 1]]); c = (c - o) @ R.T + o
        out.append((e.get("name", "-"), c[np.array(ORDER)]))
    return out


def audit_json(i):
    """Vanilla draws it: no grip shift, the display block alone decides."""
    parts = json_quads(i); d = vanilla_display(jsn(i)); r = dict(id=i, kind="json", item=i); r["class"] = "staff"
    q = np.concatenate([p for _, p in parts]); grip = np.concatenate([p for n, p in parts if "grip" in n]).reshape(-1, 3)
    up = np.array([math.sqrt(.5), math.sqrt(.5), 0]); al = lambda p: p @ up; lo, hi = al(q.reshape(-1, 3)).min(), al(q.reshape(-1, 3)).max(); s = d[0][2]
    r["length"] = round(float(hi - lo) * s, 2); r["range"] = [CLS["classes"]["staff"][k] for k in ("min", "max")]; g0, g1 = al(grip).min(), al(grip).max(); r["handle"] = [round(float((t - lo) / (hi - lo)), 3) for t in (g0, g1)]
    for c, n in enumerate(ha.CTX[:2]):
        h = np.array(gl.hand_point(*d[c], left=c == 1)); t = float(al(h)); axis = np.array([.5, .5, .5]) + up * (t - al(np.array([.5, .5, .5])))
        sm = ha.surface(q, 1.0); p = ha.to_hand(d[c], c == 1, sm)
        r[n] = dict(at=round((t - lo) / (hi - lo), 3), along_off=round(float(t - g1 if t > g1 else t - g0 if t < g0 else 0) * s, 3), side_off=round(float(max(0, np.linalg.norm(h - axis) - .069)) * s, 3), gap=round(float(np.linalg.norm(p, axis=1).min()), 3), **{a: round(b, 1) for a, b in inside(to_body(p, c == 1)).items()}, arm=round(ha.arm_reach(p, c == 1), 2))
    return r


def flat_quads(i):
    """The opaque pixels of the sprite as boxes one pixel deep in the unit cube, and their colours."""
    from PIL import Image
    a = np.array(Image.open(os.path.join(A, "textures/item", i + ".png")).convert("RGBA")); n = a.shape[1]; q, col = [], []
    for y, x in zip(*np.nonzero(a[:n, :, 3] > 20)):
        lo, hi = (x / n, 1 - (y + 1) / n, 7.5 / 16), ((x + 1) / n, 1 - y / n, 8.5 / 16)
        c = np.array([[X, Y, z] for z in (lo[2], hi[2]) for X, Y in ((lo[0], lo[1]), (hi[0], lo[1]), (hi[0], hi[1]), (lo[0], hi[1]))]); q.append(c[np.array(ORDER)]); col.append(a[y, x] / 255.)
    return np.concatenate(q), np.repeat(np.array(col), 6, 0)


def flat_hand(i, c, p):
    d = vanilla_display(jsn(i))[c]; s = p.shape; p = p.reshape(-1, 3)
    if FLAT[i] == 2: p = ha.to_hand(HANDHELD[c], c in (1, 3), p) + .5
    return ha.to_hand(d, c in (1, 3), p).reshape(s)


def audit_flat(i):
    q, _ = flat_quads(i); r = dict(id=i, kind="flat", item=i); r["class"] = game_class(i)[0]
    for c, n in enumerate(ha.CTX):
        p = ha.surface(flat_hand(i, c, q), 1.0)
        if c < 2:
            r["length"] = round(float(max(np.linalg.norm(p - x, axis=1).max() for x in p[::max(1, len(p) // 60)])), 2)
            r[n] = dict(gap=round(float(np.linalg.norm(p, axis=1).min()), 3), **{a: round(b, 1) for a, b in inside(to_body(p, c == 1)).items()})
        else:
            cam = p + [-gl.HAND_FP[0] if c == 3 else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]]; cov, cross = coverage(cam); r[n] = dict(cover=round(cov, 3), crosshair=cross)
    r["range"] = [(CLS["classes"].get(r["class"]) or {}).get(k) for k in ("min", "max")]
    return r


def files():
    """[(mesh id as the game knows it, item-like id, path, kind)] for everything a default client draws."""
    out = []; W = os.path.join(A, "weapon_meshes"); V = os.path.join(A, "weapon_meshes_vu")
    ids = {f[:-4] for d in (W, V) for f in os.listdir(d) if f.endswith(".txt") and not f[:-4].endswith(("_lod", "_orbit"))} - UNUSED
    for i in sorted(ids):
        base = gl.STATE_SUFFIX.sub("", i)
        def first(*rel): return next((p for p in (os.path.join(A, r, i + ".txt") for r in rel) if os.path.exists(p)), None)
        if os.path.exists(os.path.join(V, i + ".txt")): out.append((i, i, first("weapon_meshes_vu_sz", "weapon_meshes_vu"), "vu"))
        elif i in GODB: out.append(("up/" + i, i, first("weapon_meshes_sz/up", "weapon_meshes/up"), "godb"))
        elif base in UPG and first("weapon_meshes/up"):
            p = first("weapon_meshes_sz/up", "weapon_meshes/up")
            out.append((i, i, os.path.join(W, "up/hellblaze_the_demon_sin__katana.txt") if i == "hellblaze_the_demon_sin" else p, "up"))
        else: out.append((i, i, first("weapon_meshes_sz", "weapon_meshes"), "base"))
    return out


def grip_for(gid, i, kind, m, cls, body):
    tab = {} if kind == "godb" else TABLE["fractions"]           # "up/<id>" is not a key of weapon_grips.json either
    base = gl.STATE_SUFFIX.sub("", i)
    row = CLS["classes"].get(cls) or CLS["classes"]["item"]
    if kind == "vu": ex, dr = TABLE["points"].get(i) or TABLE["points"].get(base), None
    else: ex, dr = m["xyz"], m["grip"]
    return gl.grip_point([tuple(p) for p in body], cls, row["grip"], override=tab.get(i, tab.get(base)), directive=dr, explicit=ex)


WRAP = dict(vassal_gauntlet=(((1, 0, 0), (0, 0, 1), (0, -1, 0)), (.0115, .0115, .0115), 2), vassal_claw=(((0, 0, -1), (1, 0, 0), (0, -1, 0)), (.0085, .0085, .0115), 3),
            black_sword_greed_gauntlets=(((0, 0, 1), (-1, 0, 0), (0, -1, 0)), (.0145,) * 3, 0), black_sword_greed_gauntlets_left=(((0, 0, -1), (1, 0, 0), (0, -1, 0)), (.0145,) * 3, 0))


def wrap_key(i): return i if i in WRAP else i.split("__")[0]


def to_glove(i, p, left):
    """HandWrap's matrices (JOML lists them by column, so the rows here are the transposed table)."""
    R, s, mouth = WRAP[wrap_key(i)]; q = (p * s) @ np.array(R, float).T
    if left and wrap_key(i).startswith("vassal"): q = q * [-1, -1, 1]
    return q + [0, -2 / 16, (10 - mouth) / 16]


def coverage(cam):
    """Share of a 16:9 screen the weapon's samples hit, and whether the crosshair is covered."""
    z = -cam[:, 2]; ok = z > 0.05; t = math.tan(math.radians(35)); x, y = cam[ok, 0] / z[ok] / t / (16 / 9), cam[ok, 1] / z[ok] / t
    g = np.zeros((36, 64), bool); k = (np.abs(x) < 1) & (np.abs(y) < 1)
    g[((1 - y[k]) * 18).astype(int).clip(0, 35), ((x[k] + 1) * 32).astype(int).clip(0, 63)] = True
    return float(g.mean()), bool(((np.abs(x) < .03) & (np.abs(y) < .05)).any())


def audit(gid, i, path, kind):
    m = load(path); r = dict(id=i, kind=kind); body = m["body"]; pl = m["place"]
    cls, listed = game_class(gid); true_cls = game_class(i)[0]; r["class"] = true_cls
    if cls != true_cls: r["game_class"] = cls
    r["item"], j = item_json(i); disp = vanilla_display(j)
    fit = kind == "base" and ha.applies(i); assumed = game_display(gid, fit)
    # what the loader does to the mesh (WeaponNormaliser); a shield, a worn or a manual mesh is left alone
    shield = is_shield(i); worn = i.split("__")[0] in ha.WORN or i in ("black_sword_greed_gauntlets", "black_sword_greed_gauntlets_left")
    k = pl[3]; pts = body.reshape(-1, 3); y0, y1 = pts[:, 1].min(), pts[:, 1].max(); L = y1 - y0; s3 = disp[0][2]
    r["length"] = round(L * k * s3, 2);     r["wide"] = round(float(pts[:, 0].max() - pts[:, 0].min()) * k * s3, 2); r["deep"] = round(float(pts[:, 2].max() - pts[:, 2].min()) * k * s3, 2)
    if kind == "vu":                                             # the Demon-Slayer's blade is in moving groups: measure the whole body layer
        ys = [float(v) for t in open(path) for w in [t.split()] if w[:2] in (["q", "0"], ["qn", "0"]) for v in w[3::5 if w[0] == "q" else 8]]; r["length"] = round((max(ys) - min(ys)) * k * s3, 2)
    row = CLS["classes"].get(true_cls) or {}; r["range"] = [row.get("min"), row.get("max")]; bk = 1.0
    if kind == "base" and gl.STATE_SUFFIX.sub("", i) in BOWT or i in BOWT and kind == "base":
        rest = gl.STATE_SUFFIX.sub("", i) if i not in BOWT else i
        q = load(os.path.join(A, "weapon_meshes", rest + ".txt")); a = q["all"].reshape(-1, 3)
        bk = min(2.5, max(1, BOWT[rest] / (float(a[:, 1].max() - a[:, 1].min()) * q["place"][3] * .9)))
        r["bow_factor"] = round(bk, 2); r["length"] = round(r["length"] * bk, 2); r["wide"] = round(r["wide"] * bk, 2)
    if shield or worn:
        r["frame"] = "shield" if shield else "worn"
        if shield:
            a = m["all"].reshape(-1, 3); box = tuple(float(t) for c in range(3) for t in (a[:, c].min(), a[:, c].max())); gap = [0, 0, 0 if i == "shishou_shield" else .14]      # ShieldFrame.ARM_GAP
            f = list(ha.shield_fit(box)); f3 = list(ha.shield_fit(box, True))
            for g in (f, f3): g[3] += gap[2]
            sm = ha.surface(m["all"], f[0]) * f[0] + np.array(f[1:])
            r["fit"], r["fit_fp"] = ([round(float(t), 6) for t in g] for g in (f, f3)); r["length"], r["wide"], r["deep"] = [round(float(np.ptp(sm[:, c])) * s3, 2) for c in (1, 0, 2)]
            for c, n in ((0, "tp_right"), (1, "tp_left")):
                q = ha.to_hand(disp[c], c == 1, sm); van = ha.to_hand(disp[c], c == 1, ha.vanilla_shield_points())
                r[n] = dict(gap=round(float(np.linalg.norm(q, axis=1).min()), 3), vanilla_gap=round(float(np.linalg.norm(van, axis=1).min()), 3), **{a: round(b, 1) for a, b in inside(to_body(q, c == 1)).items()})
            s1 = ha.surface(m["all"], f3[0]) * f3[0] + np.array(f3[1:])
            up_ = jsn(r["item"] + "_blocking") or j; raised = vanilla_display(up_)
            for c, n in ((2, "fp_right"), (3, "fp_left")):          # share of the screen: as shipped, with vanilla's own -10 px push (lowered), and raised
                eye = [-gl.HAND_FP[0] if c == 3 else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]]; (ro, tr, sc) = disp[c]
                r[n] = {k_: round(coverage(ha.to_hand(d_, c == 3, s1) + eye)[0], 3) for k_, d_ in (("cover", disp[c]), ("cover_z_minus_10", (ro, (tr[0], tr[1], -10), sc)), ("cover_raised", raised[c]))}
            # a small shield stays under the screen even with that push: the lowest height (right hand y, left hand y - 2 as shipped) that shows 5 % in both hands, and what the raised pose shows lifted by the same amount
            def cov(c, d_, y, z=None): return coverage(ha.to_hand((d_[0], (d_[1][0], y, d_[1][2] if z is None else z), d_[2]), c == 3, s1) + [-gl.HAND_FP[0] if c == 3 else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]])
            up_px = next(k_ for k_ in range(20) if all(cov(c, disp[c], disp[c][1][1] + k_, -10)[0] >= .05 for c in (2, 3)))
            r["own"] = dict(up=up_px, y=[disp[2][1][1] + up_px, disp[3][1][1] + up_px], cover=[round(cov(c, disp[c], disp[c][1][1] + up_px, -10)[0], 3) for c in (2, 3)], raised=[round(cov(c, raised[c], raised[c][1][1] + up_px)[0], 3) for c in (2, 3)], crosshair=[cov(c, raised[c], raised[c][1][1] + up_px)[1] for c in (2, 3)])
        else:
            for n in ("tp_right", "tp_left"):                    # HandWrap: the glove round the arm (2 px in front of the arm's axis is the hand origin)
                q = to_glove(i, ha.surface(body, WRAP[wrap_key(i)][1][0]), n == "tp_left"); near = q[(q[:, 2] > 0) & (q[:, 2] < .25)]
                r[n] = dict(gap=round(float(np.linalg.norm(q, axis=1).min()), 3), off_axis=[round(float((near[:, k].min() + near[:, k].max()) / 2 + (.125 if k == 1 else 0)), 3) for k in (0, 1)] if len(near) else None, past_fist=round(float(-q[:, 2].min()), 2))
        return r
    # orientation: the loader's own detector
    raw = [(0, [tuple(p) for p in q], None) for q in body]; me = wo.measure(raw, k)
    if kind != "vu" and not m["manual"]:
        fl = [f for f in wo.detect(me, cls, pl[2], m["grip"]) if f in wo.ACTIONABLE]
        if fl: r["loader_turns"] = fl
    r["imbalance"] = round(me.imbalance, 3); r["widest_at"] = round(me.widest_at, 2)
    gx, gy, gz, frac, src = grip_for(gid, i, kind, m, cls, pts); r["grip"] = [round(frac, 3), src]
    # the handle of the mesh itself, independent of the finder: its named parts, else the thin stretch under the guard
    boxes = part_boxes(m); hs = [b for b in boxes if HANDLE.search(b[0]) and not NOTHANDLE.search(b[0])]
    core = [b for b in hs if re.search("grip|handle|ito$|hand_bind|riser|stock|^wrap", b[0])] or hs
    hr = (min(b[1] for b in core), max(b[2] for b in core)) if core else gl.handle_range([tuple(p) for p in pts]) if true_cls in gl.HANDLE_MODE else None
    r["handle"] = [round((t - y0) / L, 3) for t in hr] if hr else None; r["handle_from"] = "parts" if core else "profile" if hr else None
    r["part_names"] = sorted({b[0] for b in boxes})[:40]
    # sharp side of a one-edged blade: the thin side of the cut, 45 to 85 percent up
    sh, bow = [], []
    for f in np.linspace(.4, .97, 24):
        s = section(body, y0 + f * L)
        if s is None: continue
        w = s[1] - s[0]; bow.append((y0 + f * L, (s[0] + s[1]) / 2))
        if .45 < f < .85 and w > 1e-6: sh.append((np.average(s[4][:, 0], weights=np.abs(s[4][:, 2] - (s[2] + s[3]) / 2) + 1e-6) - (s[0] + s[1]) / 2) / w)
    if sh: r["thick_side"] = round(float(np.mean(sh)), 3)        # + = the thick back is on mesh +x (right), - = the back is forward
    if len(bow) > 4:
        b = np.array(bow); line = b[0, 1] + (b[:, 0] - b[0, 0]) * (b[-1, 1] - b[0, 1]) / (b[-1, 0] - b[0, 0]); o = b[:, 1] - line
        r["bow_pct"] = round(float(-o[np.abs(o).argmax()] / (b[-1, 0] - b[0, 0]) * 100), 2)      # + = mesh -x (forward) is the outside of the curve
    if true_cls == "bow":
        st = [b for b in boxes if re.search("string", b[0])]; ri = [b for b in boxes if re.search("riser|grip", b[0])]
        a_ = pts[np.abs(pts[:, 1] - (y0 + y1) / 2) < .06 * L]; tip = pts[(pts[:, 1] > y0 + .94 * L) | (pts[:, 1] < y0 + .06 * L)]
        r["string_x"] = round(float((np.mean([(b[3] + b[4]) / 2 for b in st]) if st else tip[:, 0].mean()) - (np.mean([(b[3] + b[4]) / 2 for b in ri]) if ri else a_[:, 0].min())) * k, 3)
    g_cube = ha.to_cube(pl, np.array([[gx, gy, gz]]))[0]; sm = ha.surface(body, k); cube = ha.to_cube(pl, sm); ang = math.radians(pl[2]); box = gl.body_box([tuple(p) for p in pts])
    up, fw = np.array([math.cos(ang), math.sin(ang), 0]), -np.array([math.sin(ang), -math.cos(ang), 0])       # mesh +y and mesh -x in the unit cube
    for c, n in enumerate(ha.CTX):
        left, fp = c in (1, 3), c > 1; da, dv = assumed[c], disp[c]
        tgt = np.array(gl.fp_target(da, left) if fp else gl.hand_point(*da, left=left)); shift = tgt - g_cube
        if fp: shift = shift * gl.fp_share(pl, box, tuple(shift), da, left)
        cc = cube + shift
        if fit and not fp:
            ex = ha.hold_extra(ha.to_hand(da, left, cc), da, left, tuple(up)); shift = shift + ex; cc = cc + ex
        land = g_cube + shift; kk = bk
        if fp:
            ap = L * k * dv[2]; kk = max(.4, 1.725 / ap) if ap > 1.725 else 1.0
            if bk > 1: kk *= min(bk, max(1, 1.2 / (L * k * .68)))
        piv = land if fp else tgt; cc = piv + kk * (cc - piv); q = ha.to_hand(dv, left, cc); R, t, s = ha.entry(dv, left); o = r[n] = dict(put=[round(float(x), 5) for x in (*shift, *piv, kk)])
        o["tip"] = [round(float(x), 2) for x in R @ up]; o["edge"] = [round(float(x), 2) for x in R @ fw]
        if fp:
            cam = q + np.array([-gl.HAND_FP[0] if left else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]])
            g = ha.to_hand(dv, left, land[None])[0] + [-gl.HAND_FP[0] if left else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]]
            hilt = ha.to_hand(((0, 90, -25) if left else (0, -90, 25), (1.13, 3.2, 1.13), .68), left, np.array([[.25, .25, .5]]))[0] + [-gl.HAND_FP[0] if left else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]]
            T = math.tan(math.radians(35)); o["grip_off_hilt"] = round(float(np.linalg.norm(g - hilt)), 3)
            o["grip_ndc"] = [round(float(g[0] / -g[2] / T / 1.778), 2), round(float(g[1] / -g[2] / T), 2)] if g[2] < -.05 else None
            o["near"] = round(float(-cam[:, 2].max()), 2); v = cam[-cam[:, 2] > .05]; o["low"] = round(float((v[:, 1] / -v[:, 2] / T).min()), 2)
            cov, cross = coverage(cam); o["cover"] = round(cov, 3); o["crosshair"] = cross; o["length"] = round(L * k * dv[2] * kk, 2)
            continue
        # which mesh point is in the fist: hand origin -> cube -> mesh
        h = np.array(gl.hand_point(*dv, left=left)); h = piv + (h - piv) / kk - shift; d = h - [pl[0], pl[1], .5]
        hx, hy, hz = -(d @ fw) / k, (d @ up) / k + pl[4], d[2] / k; o["at"] = round((hy - y0) / L, 3)
        if true_cls in ("bow", "crossbow"): o["hx"], o["unit"] = round(float(hx), 3), k * s * kk          # riser_off() below
        o["gap"] = round(float(np.linalg.norm(q, axis=1).min()), 3)
        cut = section(body, min(max(hy, y0 + 1e-3 * L), y1 - 1e-3 * L)); kb = k * s * kk
        if cut: o["thick"] = [round((cut[1] - cut[0]) * kb, 2), round((cut[3] - cut[2]) * kb, 2)]; o["side_off"] = round(float(np.hypot(max(cut[0] - hx, hx - cut[1], 0), max(cut[2] - hz, hz - cut[3], 0)) * kb), 3)
        if hr: o["along_off"] = round(float((hy - hr[1] if hy > hr[1] else hy - hr[0] if hy < hr[0] else 0) * kb), 3)      # + = past the handle toward the blade, - = below it
        o["grip_miss"] = round(float(np.linalg.norm(ha.to_hand(dv, left, land[None])[0] if kk == 1 else ha.to_hand(dv, left, (piv + kk * (land - piv))[None])[0])), 3)
        o["on"] = [b[0] for b in boxes if b[1] - .005 * L <= hy <= b[2] + .005 * L][:8]
        if not re.search(r"_pull[123]$", i):
            p = to_body(q, left); o.update({a: round(b, 1) for a, b in inside(p).items()}); o["arm"] = round(ha.arm_reach(q, left), 2); o["ground"] = round(float(p[:, 1].min()), 1)
    return r


def riser_off(res):
    """How far the riser (the part of a bow a fist closes on) is from the hand, + = in front of the fist, away from the holder. The nearest-surface gap cannot tell: string, arrow and wings count there too.
    The riser is read from the resting bow (it does not move when the bow is drawn): the outermost lump of the cut at the hand's height on the side away from the string."""
    path = {f[1]: f[2] for f in files()}
    for i, r in res.items():
        rest = re.sub(r"_pull[123]$", "", i)
        if r.get("class") == "crossbow":                         # how far the hand slides along / across the stock against the unloaded crossbow
            rest = re.sub(r"_(pull[123]|charged|spent)$", "", i); a, b = r["tp_right"], res[rest]["tp_right"]; r["slide"] = [round((a["at"] - b["at"]) * r["length"], 3), round((a["hx"] - b["hx"]) * a["unit"], 3)]; continue
        if r.get("class") != "bow" or abs(res[rest]["string_x"]) < .03 or i in FLAT: continue
        body = load(path[rest])["body"]; y = body[..., 1]; x = []
        for f in (.46, .48, .5, .52, .54):
            s = section(body, y.min() + f * np.ptp(y))
            if s: x += list(s[4][:, 0])
        side = -1 if res[rest]["string_x"] > 0 else 1; x = np.sort(np.array(x) * side)[::-1]; w = x[0] - x[-1]; cut = np.nonzero(-np.diff(x) > .2 * w)[0]; lump = x[:cut[0] + 1] if len(cut) else x
        c = side * (lump[0] + lump[-1]) / 2; r["riser"] = [round(float(c), 1), round(float(lump[0] - lump[-1]), 1)]
        for n in ("tp_right", "tp_left"): r[n]["riser_off"] = round(float((c - r[n]["hx"]) * side * r[n]["unit"]), 3)


if __name__ == "__main__":
    merge = sys.argv[1:2] == ["--merge"]; only = set(sys.argv[1 + merge:]); res = {}
    for f in files():
        if only and f[1] not in only: continue
        try: res[f[1]] = audit(*f)
        except Exception as e: res[f[1]] = dict(id=f[1], error=repr(e)); print(f[1], repr(e), flush=True)
    if not only or "wavecaller_staff" in only: res["wavecaller_staff"] = audit_json("wavecaller_staff")
    for i in FLAT:
        if not only or i in only: res[i] = audit_flat(i)
    if merge: old = json.load(open(os.path.join(OUT, "audit.json"))); old.update(res); res = {k: v for k, v in old.items() if k not in UNUSED}; json.dump(res, open(os.path.join(OUT, "audit.json"), "w"), separators=(",", ":")); print(len(res), "models")
    elif not only: riser_off(res)
    if merge: pass
    elif only: print(json.dumps(res, indent=1))
    else: json.dump(res, open(os.path.join(OUT, "audit.json"), "w"), separators=(",", ":")); print(len(res), "meshes")
