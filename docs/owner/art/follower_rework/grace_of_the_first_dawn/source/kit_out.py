"""Shared by the weapon-maker builds of the follower rework (PREVIEW): finds the Relics chat's weapon maker (tools/weaponkit), and writes its weapon as the mod's mesh text + skin + glow + an openable .blend.
WEAPONKIT = folder of the weapon maker (default <repo>/tools/weaponkit, where that chat ships it)."""
import math, os, sys, types
import bpy, numpy as np
from PIL import Image
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.realpath(__file__)); up = HERE
while not os.path.isdir(os.path.join(up, "npc_skin_guide")): up = os.path.dirname(up)
sys.path[:0] = [os.environ.get("WEAPONKIT", os.path.join(up, "tools", "weaponkit")), os.path.join(up, "docs/owner/art/follower_rework/weapons/katanas/tools")]
sys.modules.setdefault("audit", types.ModuleType("audit"))                  # only that chat's own sheets need it
from arms import *                                                          # noqa: F401,F403
from kit import Weapon, glow_of, mix, rgb, sprite                           # noqa: F401

_alloc = Weapon.alloc
def _once(self, a, g=None):
    """a picture that is already on the sheet is used again"""
    k = (a.shape, a.tobytes(), None if g is None else g.tobytes()); seen = self.__dict__.setdefault("seen", {})
    if k not in seen: seen[k] = _alloc(self, a, g)
    return seen[k]
Weapon.alloc = _once

def save(w, idn, out, grip_y, pulse="FFFFFF 0.12 0.45 1.0", place="0.50000 0.50000 0.000 0.008750 0.000", most=1500):
    """w.q: (part, layer, strip, points, uv); the quads drawn inside `turning` become orbit groups 3, 4, ... and light themselves (the game adds the glow picture to them)"""
    os.makedirs(out, exist_ok=True); w.glow[w.glow[..., 3] == 0] = 0; rows, orbit, spins = [], [], w.__dict__.get("spins", [])
    for k, (a, b, at, axis, speed) in enumerate(spins): orbit.append("orbit %d %.3f %.3f %.3f %.3f %.3f %.3f %.3f 0.000 1" % (3 + k, *at, *axis, speed))
    for i, (part, layer, _, p, uv) in enumerate(w.q):
        s = next((k for k, v in enumerate(spins) if v[0] <= i < v[1]), None)
        if s is not None:
            if layer == 2 and part not in ("halo", "soft"): continue
            layer = 3 + s
        n = np.cross(p[1] - p[0], p[2] - p[0]) + np.cross(p[2] - p[0], p[3] - p[0]); L = np.linalg.norm(n)
        if L > 1e-6: rows.append((layer, part, p, uv, n / L))
    rows.sort(key=lambda r: r[0] == 2)                                      # what is solid first
    rows.sort(key=lambda r: {0: 0, 2: 1}.get(r[0], r[0]))
    for nm, arr in (("", w.skin), ("_glow", w.glow)): Image.fromarray(np.clip(arr, 0, 255).round().astype(np.uint8), "RGBA").save(f"{out}/{idn}{nm}.png", optimize=True)
    L = [f"# PREVIEW, not in the mod: the weapon maker (tools/weaponkit) in Blender's Python module {bpy.app.version_string}; {len(rows)} quads", "place " + place, f"gripxyz 0 {grip_y} 0", "orient manual", "glow " + pulse, *orbit]
    L += [f"q {l} " + " ".join("%.3f %.3f %.3f %.3f %.3f" % (*v, u[0] / 2, u[1] / 2) for v, u in zip(p, uv)) + " %.4f %.4f %.4f" % tuple(n) for l, _, p, uv, n in rows]
    open(f"{out}/{idn}.txt", "w", newline="\n").write("\n".join(L) + "\n")
    bpy.ops.wm.read_factory_settings(use_empty=True); mats = {}
    for nm in ("", "_glow"):
        m = mats[nm] = bpy.data.materials.new("skin" + nm); m.use_nodes = True; t = m.node_tree.nodes.new("ShaderNodeTexImage"); t.image = bpy.data.images.load(f"{out}/{idn}{nm}.png"); t.image.pack(); t.interpolation = "Closest"
        b = m.node_tree.nodes["Principled BSDF"]; m.node_tree.links.new(t.outputs[0], b.inputs["Emission Color" if nm else "Base Color"]); m.node_tree.links.new(t.outputs[1], b.inputs["Alpha"]); b.inputs["Emission Strength"].default_value = 1. if nm else 0.
    parts = {}
    for l, part, p, uv, n in rows: parts.setdefault((l, part), []).append((p, uv))
    S = w.skin.shape[0]
    for (l, part), F in parts.items():
        me = bpy.data.meshes.new(f"{part}_{l}"); me.from_pydata([tuple(v) for p, _ in F for v in p], [], [tuple(range(4 * i, 4 * i + 4)) for i in range(len(F))]); lay = me.uv_layers.new(name="uv")
        for i, u in enumerate(u for _, uv in F for u in uv): lay.data[i].uv = (u[0] / S, 1 - u[1] / S)
        o = bpy.data.objects.new(f"{part}_{l}", me); me.materials.append(mats["_glow" if l == 2 else ""]); bpy.context.collection.objects.link(o)
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(os.path.realpath(out), idn + ".blend"), compress=True)
    ys = [v[1] for l, _, p, _, _ in rows if l < 3 for v in p]; print("sheet rows", int(w.y + w.row), idn, len(rows), "quads", {l: sum(r[0] == l for r in rows) for l in sorted({r[0] for r in rows})}, "y", round(min(ys), 1), round(max(ys), 1), "grip share", round((grip_y - min(ys)) / (max(ys) - min(ys)), 4)); c = {}; [c.__setitem__(r[1], c.get(r[1], 0) + 1) for r in rows]; print(c); assert len(rows) <= most, len(rows)

def soft(w, x, y, size, f, z=0., n=32, part="soft", both=True):
    """a sheet of light: f(dx, dy) in -1..1 gives (colour, alpha)"""
    g = np.zeros((n, n, 4))
    for j in range(n):
        for i in range(n): c, a = f((i + .5) / n * 2 - 1, 1 - (j + .5) / n * 2); g[j, i] = [*rgb(c), max(0, min(255, a))]
    at = w.alloc(np.zeros((n, n, 4)), g)
    for s in (1, -1) if both else (1,): w.quad(part, [np.array((x + size * i, y + size * j, z * s)) for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, n, n), (0, 0, s), 2)
