"""
Headless VFX preview for the anime_multiverse VFX layers.

Compiles the REAL layer classes (src/main/java/.../vfx/client/layer/*) together with the real VfxPose / VfxAnim / VfxBloom /
VfxTextures / VfxShape and lightly patched copies of VfxVertexBuffer / VfxBlend (GL calls stripped, a drain() added) against
small Minecraft stubs (stubs/) and JOML, runs each scene's frames through Preview.java, and rasterises the emitted quads with the
real textures: perspective-correct UVs, vertex colours, ALPHA / WATER / NEGATIVE / ADD blending in the same order as the game.

    python tools/vfx_preview/preview.py                 # every scene in scenes.json
    python tools/vfx_preview/preview.py fire_lion water_dragon

Needs: JDK 21 (javac/java), Python 3 with numpy + Pillow. Downloads JOML 1.10.5 from Maven Central once (tools/vfx_preview/lib).
Output: build/vfx_preview/<scene>.png (frames side by side) and a vertex-budget report.
Not a Minecraft renderer: no world, lighting or depth against blocks; it shows shape, colour, motion and budget.
"""
import json
import math
import os
import re
import shutil
import subprocess
import sys
import urllib.request

import numpy as np
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
SRC = os.path.join(ROOT, "src", "main", "java")
VFX = os.path.join(SRC, "com", "newuniverse", "nusmp", "vfx")
TEXTURES = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
BUILD = os.environ.get("VFX_PREVIEW_BUILD") or os.path.join(ROOT, "build", "vfx_preview")      # 0.53: parallel authors each set their own folder
JOML = os.path.join(HERE, "lib", "joml-1.10.5.jar")
JOML_URL = "https://repo.maven.apache.org/maven2/org/joml/joml/1.10.5/joml-1.10.5.jar"

W, H, FOV = 480, 360, 70.0
# the portal classes that need no GL / world types (the game-side PortalClient, PortalGl ... are left out)
PORTAL_PREVIEW_FILES = {"PortalSettings.java", "PortalMath.java", "PortalSpec.java", "PortalPass.java", "PortalSink.java", "PortalFrame.java",
                        "PortalMesh.java", "PortalComposer.java", "PortalBufferSink.java"}


# ------------------------------------------------------------------------------------------------ build
def patched_vertex_buffer(src):
    src = re.sub(r"import com\.mojang[^\n]*\n|import net\.minecraft\.client[^\n]*\n", "", src)
    a = src.index("    // ------------------------------------------------------------------ flush")
    b = src.index("    // ------------------------------------------------------------------ color helpers")
    drain = '''    // preview: hand the collected quads out instead of drawing them (the batches are the ones of the 1.99 buffer: one per texture and blend, kept in the order of their first quad)
    public List<Object[]> drain() {
        List<Object[]> out = new ArrayList<>();
        for (Batch bt : order) {                                           // 1.99.0 buffer: the batches of the frame in the order of their first quad
            for (int i = 0; i + 24 <= bt.size; i += 24) {
                out.add(new Object[]{bt.texture.getPath(), bt.blend.name(), bt.blend.order, Arrays.copyOfRange(bt.data, i, i + 24)});
            }
            bt.size = 0;
            bt.listed = false;
        }
        order.clear();
        lastTex = null;
        lastBlend = null;
        lastBatch = null;
        return out;
    }

'''
    src = src[:a] + drain + src[b:]
    # 1.43.0: a scene may ask for a bigger budget than the shared 400 (the 3D portal's top tier is drawn by its own GL path in the game)
    return src.replace("Math.min(limit, MAX_VERTICES_PER_ACTIVATION)", "limit")


def patched_blend(src):
    src = re.sub(r"import com\.mojang[^\n]*\n", "", src)
    a = src.index("    public void apply() {")
    b = src.index("\n    }\n", a) + len("\n    }\n")
    return src[:a] + src[b:]


def build(layers):
    if not os.path.isfile(JOML):
        os.makedirs(os.path.dirname(JOML), exist_ok=True)
        print("downloading JOML ...")
        urllib.request.urlretrieve(JOML_URL, JOML)
    gen = os.path.join(BUILD, "src")
    shutil.rmtree(gen, ignore_errors=True)
    shutil.copytree(os.path.join(HERE, "stubs"), gen)
    pkg = os.path.join(gen, "com", "newuniverse", "nusmp", "vfx")
    os.makedirs(os.path.join(pkg, "client", "layer"), exist_ok=True)
    shutil.copy(os.path.join(VFX, "VfxShape.java"), pkg)
    shutil.copy(os.path.join(VFX, "FlatProps.java"), pkg)                  # the pure switch of the flat object cut-outs (the vertex buffer asks it)
    shutil.copy(os.path.join(VFX, "EarthFxStyle.java"), pkg)               # 1.93.0: the pure palette table of the earth-family layer (colour -> magic identity)
    shutil.copy(os.path.join(VFX, "SolidSpells.java"), pkg); shutil.copy(os.path.join(VFX, "MixParts.java"), pkg); shutil.copy(os.path.join(VFX, "MixSpells.java"), pkg)               # the solid 3D spells: their own lengths and what they were before
    shutil.copy(os.path.join(VFX, "WindMc.java"), pkg)                     # Wind pixel look: the pure rules (style switch, caps, stepped timing, tint choice) the vertex buffer and WindMcLayer read
    if any(l.split(".")[-1] == "WindMcLayer" for l in layers):             # WindMcLayer hands V1 back to the two layers that drew the shapes before it
        layers = list(layers) + ["WindMagicLayer", "WindSpellLayer"]
    for name in ("WaterBc.java", "WaterBcMeshes.java", "WaterBcMeshBuffer.java", "WaterBcToon.java", "WaterBcScene.java"):      # the water hybrid's pure half (rules, meshes, toon shading, scene) and the per-frame plan: Preview.java names them for every scene, so they are always compiled
        shutil.copy(os.path.join(VFX, name), pkg)
    shutil.copy(os.path.join(VFX, "client", "WaterBcFrame.java"), os.path.join(pkg, "client"))
    if not any(l.split(".")[-1] == "WaterBcLayer" for l in layers):        # WaterBcFrame names WaterBcLayer, so the layer (and the two it hands V1 back to) is always compiled
        layers = list(layers) + ["WaterBcLayer"]
    layers = list(layers) + [x for x in ("WaterFxLayer", "WaterMagicLayer") if x not in layers]
    shutil.copy(os.path.join(VFX, "KiBlastMath.java"), pkg)                # 5.12.0: the pure numbers of the redone Ki Blast / Barrage / Flight Trail (KiBlastFx reads them)
    shutil.copy(os.path.join(VFX, "RobloxMath.java"), pkg)                 # the Roblox-style toolkit (docs/vfx_roblox_pass.md): the pure maths + switch, the primitives and the ten effects the old layers hand over to
    for name in ("RobloxStyle.java", "RobloxFx.java"):
        shutil.copy(os.path.join(VFX, "client", name), os.path.join(pkg, "client"))
    shutil.copy(os.path.join(VFX, "LayeredFamilies.java"), pkg)             # 5.18.0: the pure shape -> element family rules the overlay reads
    shutil.copy(os.path.join(VFX, "client", "LayeredOverlay.java"), os.path.join(pkg, "client"))
    shutil.copy(os.path.join(VFX, "HeroSolid.java"), pkg)                  # SolidParts.aim reads the pure hero-projectile maths (a pre-existing gap: the preview failed to compile without it)
    shutil.copy(os.path.join(VFX, "StarV2.java"), pkg)                     # Star V2: the pure rules (style switch, caps, reduced flashes, textures) StarMagicLayer reads
    shutil.copy(os.path.join(VFX, "FireV2.java"), pkg)                     # Fire V2: the pure rules (style switch, caps, flip-book, reduced flashes, tint choice) FireV2Layer reads
    if any(l.split(".")[-1] == "FireV2Layer" for l in layers):             # FireV2Layer hands V1 back to the three layers that drew the shapes before it
        layers = list(layers) + ["FireSpellLayer", "FlameFxLayer", "FlameMagicLayer"]
    if any(l.split(".")[-1] == "SkillAnime2Layer" for l in layers) and "SkillAnimeLayer" not in layers:      # wave 4 draws with the wave 3 kit (SkillAnimeLayer's statics); every SkillAnime* helper travels with it
        layers = list(layers) + ["SkillAnimeLayer"]
    storm_pkg = os.path.join(gen, "com", "newuniverse", "nusmp", "fairytail", "storm")           # Storm Magic: the pure maths the server and the layer share (StormMath, StormComp)
    os.makedirs(storm_pkg, exist_ok=True)
    for name in ("StormMath.java", "StormComp.java"):
        shutil.copy(os.path.join(SRC, "com", "newuniverse", "nusmp", "fairytail", "storm", name), storm_pkg)
    for name in ("AbstractVfxLayer", "VfxAnim", "VfxPose", "VfxBloom", "VfxTextures", "SolidParts", "SolidModels") + (("VfxPart",) if any(l.split(".")[-1] == "ElementShapesLayer" for l in layers) else ()):      # 3.6.0: ElementShapesLayer (the lightning strike) draws a rune band with VfxPart
        shutil.copy(os.path.join(VFX, "client", name + ".java"), os.path.join(pkg, "client"))
    with open(os.path.join(VFX, "client", "VfxVertexBuffer.java"), encoding="utf-8") as f:
        vb = patched_vertex_buffer(f.read())
    with open(os.path.join(pkg, "client", "VfxVertexBuffer.java"), "w", encoding="utf-8") as f:
        f.write(vb)
    with open(os.path.join(VFX, "client", "VfxBlend.java"), encoding="utf-8") as f:
        bl = patched_blend(f.read())
    with open(os.path.join(pkg, "client", "VfxBlend.java"), "w", encoding="utf-8") as f:
        f.write(bl)
    for layer in sorted(set(layers) | {"ElementFx"} | ({"TreeFx"} if {"TreeLayer", "VineLayer", "PlantLayer", "PoisonPlantLayer", "MudLayer", "MucusLayer"} & set(layers) else set()) | ({"ArcaneSpellLayer", "ArcaneSpellSealFx"} if {"ArcaneSpellLayer2", "DreamPaintLayer", "MirrorLayer", "PaintStudioLayer", "SlashCompassMercuryLayer", "LightTreeLayer", "DiceLayer", "KotodamaLayer", "DemonSlayerLayer"} & set(layers) else set())
                        | ({"DreamPaintLayer"} if {"PaintStudioLayer", "LightTreeLayer", "DiceLayer", "SlashCompassMercuryLayer", "KotodamaLayer", "DemonSlayerLayer"} & set(layers) else set())):     # shared helpers used by the element layers
        shutil.copy(os.path.join(VFX, "client", "layer", layer.split(".")[-1] + ".java"), os.path.join(pkg, "client", "layer"))
    # 0.53: an attribute's helper classes (<Name>*.java next to <Name>Layer.java) travel with its layer
    layer_dir = os.path.join(VFX, "client", "layer")
    for layer in layers:
        stem = layer.split(".")[-1]
        stem = stem[:-5] if stem.endswith("Layer") else stem
        for fn in os.listdir(layer_dir):
            if fn.startswith(stem) and fn.endswith(".java"):
                shutil.copy(os.path.join(layer_dir, fn), os.path.join(pkg, "client", "layer"))
    if any(l.split(".")[-1] == "TrialLayer" for l in layers):                  # 3.21.0: the Israfil 3D models (IsrafilModels / IsrafilMeshDraw) live next to TrialLayer under another stem
        for fn in os.listdir(layer_dir):
            if fn.startswith("Israfil") and fn.endswith(".java"):
                shutil.copy(os.path.join(layer_dir, fn), os.path.join(pkg, "client", "layer"))
    for layer in layers:                                                       # 1.35.0: the Devil / Stone / Tide / Order boss layers share BossFx (a helper, not a layer)
        if layer.split(".")[-1] in ("DevilBossLayer", "StoneBossLayer", "TideBossLayer", "OrderBossLayer"):
            shutil.copy(os.path.join(layer_dir, "BossFx.java"), os.path.join(pkg, "client", "layer"))
    for layer in layers:                                                       # 1.35.0: the Zogratis layers share ZogratisFx (a helper, not a layer)
        if layer.split(".")[-1].startswith("Zogratis") or layer.split(".")[-1] in ("LuciusCoreGemLayer", "CorpseLayer"):      # 1.42.0: the chest gem layer uses the same helper
            shutil.copy(os.path.join(layer_dir, "ZogratisFx.java"), os.path.join(pkg, "client", "layer"))
    for layer in layers:                                                       # 4.102.0: MagoiLayer draws with the boss helpers (BossFx3 / DarkMagicFx) and the Ki textures (KiLayer / KiVfx)
        if layer.split(".")[-1] in ("MagoiLayer", "NarutoLayer"):
            for fn in ("BossFx3.java", "DarkMagicFx.java", "KiLayer.java", "KiVfx.java", "KiBlastFx.java"):
                shutil.copy(os.path.join(layer_dir, fn), os.path.join(pkg, "client", "layer"))
    portal_src = os.path.join(VFX, "client", "portal")                       # 1.43.0: the 3D portal (pure classes + the buffer sink + its layer helper)
    portal_dst = os.path.join(pkg, "client", "portal")
    os.makedirs(portal_dst, exist_ok=True)
    for fn in os.listdir(portal_src):
        if fn.endswith(".java") and fn in PORTAL_PREVIEW_FILES:
            shutil.copy(os.path.join(portal_src, fn), portal_dst)
    shutil.copy(os.path.join(layer_dir, "SpatialPortalLayer.java"), os.path.join(pkg, "client", "layer"))
    if any(l.split(".")[-1] == "RuneWritingLayer" for l in layers):           # the Mana Method rune: the pure classes (and the plane maths) the layer reads
        mm_src = os.path.join(SRC, "com", "newuniverse", "nusmp", "mana", "method")
        mm_dst = os.path.join(gen, "com", "newuniverse", "nusmp", "mana", "method")
        os.makedirs(mm_dst, exist_ok=True)
        for name in ("RuneElement", "RuneMods", "RuneSpec", "RuneRules", "RuneAlphabet", "RuneGlyphLayout", "RuneGeneratorUtil", "RuneCharge", "RuneHoldView", "LightningCharge", "RuneCost"):      # 3.6.0: RuneGlyphLayout reads LightningCharge (the arcs by ring), which reads RuneCost
            shutil.copy(os.path.join(mm_src, name + ".java"), mm_dst)
        perf_dst = os.path.join(gen, "com", "newuniverse", "nusmp", "perf")
        os.makedirs(perf_dst, exist_ok=True)
        shutil.copy(os.path.join(SRC, "com", "newuniverse", "nusmp", "perf", "PerfMath.java"), perf_dst)
    if any(l.split(".")[-1] == "SolomonLayer" for l in layers):               # Solomon: the pure rules of the 72 Pillars (when and where each pillar lands) the layer reads
        sk_dst = os.path.join(gen, "com", "newuniverse", "nusmp", "entity", "veldanava", "skills")
        os.makedirs(sk_dst, exist_ok=True)
        for name in ("SolomonRules.java", "JudgmentRules.java", "IsrafilRules.java", "JibrilRules.java", "HerculesRules.java"):      # JudgmentRules lists every Veldanava spec
            shutil.copy(os.path.join(SRC, "com", "newuniverse", "nusmp", "entity", "veldanava", "skills", name), sk_dst)
    if any(l.split(".")[-1] == "SinWeaponLayer" for l in layers):             # Berserk of Gluttony weapons: the pure rules and the power encoding the layer reads (no game type in either)
        sw_dst = os.path.join(gen, "com", "newuniverse", "nusmp", "sinweapons")
        os.makedirs(sw_dst, exist_ok=True)
        for name in ("SinRules.java", "SinVfx.java"):
            shutil.copy(os.path.join(SRC, "com", "newuniverse", "nusmp", "sinweapons", name), sw_dst)
    if any(l.split(".")[-1] == "LordLayer" for l in layers):                  # the Lords of the Mortal Sins: the pure rules and the power encoding the layer reads (no game type in either)
        lo_dst = os.path.join(gen, "com", "newuniverse", "nusmp", "lords")
        os.makedirs(lo_dst, exist_ok=True)
        for name in ("LordRules.java", "LordVfxCodes.java"):
            shutil.copy(os.path.join(SRC, "com", "newuniverse", "nusmp", "lords", name), lo_dst)
    if any(l.split(".")[-1] == "BlackThunderLayer" for l in layers):          # Black Thunder draws its solid blocks with New Order's mesh
        shutil.copy(os.path.join(VFX, "client", "OrderMesh.java"), os.path.join(pkg, "client"))
    shutil.copy(os.path.join(HERE, "Preview.java"), gen)
    classes = os.path.join(BUILD, "classes")
    shutil.rmtree(classes, ignore_errors=True)
    files = [os.path.join(dp, fn) for dp, _, fns in os.walk(gen) for fn in fns if fn.endswith(".java")]
    subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "-cp", JOML, "-d", classes] + files, check=True)
    return classes


# ------------------------------------------------------------------------------------------------ raster
_tex_cache = {}


def texture(path):
    if path not in _tex_cache:
        full = os.path.join(TEXTURES, path)
        _tex_cache[path] = np.asarray(Image.open(full).convert("RGBA"), dtype=np.float32) / 255.0
    return _tex_cache[path]


def basis(cam, target):
    f = np.array(target, float) - np.array(cam, float)
    f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0])
    r /= np.linalg.norm(r)
    u = np.cross(r, f)
    return f, r, u


def background(scene, cam, target):
    f, r, u = basis(cam, target)
    k = (H / 2) / math.tan(math.radians(FOV / 2))
    top, bottom = np.array(scene.get("sky", [0.30, 0.34, 0.42])), np.array(scene.get("horizon", [0.62, 0.62, 0.60]))
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    dirs = (f[None, None, :] * k + r[None, None, :] * (xx[..., None] - W / 2) - u[None, None, :] * (yy[..., None] - H / 2))
    dirs /= np.linalg.norm(dirs, axis=2, keepdims=True)
    t = np.clip(dirs[..., 1] * 1.5 + 0.5, 0, 1)[..., None]
    img = bottom * (1 - t) + top * t
    gy = scene.get("ground", 0.0) - cam[1]
    hit = dirs[..., 1] < -1e-3
    dist = np.where(hit, gy / np.where(hit, dirs[..., 1], -1), 0)
    gx, gz = cam[0] + dirs[..., 0] * dist, cam[2] + dirs[..., 2] * dist
    checker = ((np.floor(gx) + np.floor(gz)) % 2 == 0).astype(np.float32)
    ground = np.array(scene.get("floor", [0.36, 0.33, 0.28]))
    gcol = ground[None, None, :] * (0.85 + 0.15 * checker[..., None])
    fog = np.clip(dist / 60.0, 0, 1)[..., None]
    gcol = gcol * (1 - fog) + bottom * fog
    img = np.where(hit[..., None], gcol, img)
    return img.astype(np.float32)


def project(p, f, r, u):
    k = (H / 2) / math.tan(math.radians(FOV / 2))
    z = p @ f
    return W / 2 + (p @ r) / z * k, H / 2 - (p @ u) / z * k, z


def draw_figures(img, scene, cam, target):
    """Dark capsules standing in for players / mobs, to judge scale."""
    f, r, u = basis(cam, target)
    pil = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
    d = ImageDraw.Draw(pil)
    for x, y, z, h in scene.get("figures", []):
        foot = np.array([x, y, z]) - cam
        head = foot + [0, h, 0]
        fx, fy, fz = project(foot, f, r, u)
        hx, hy, hz = project(head, f, r, u)
        if fz < 0.1 or hz < 0.1:
            continue
        k = (H / 2) / math.tan(math.radians(FOV / 2))
        w = 0.6 / fz * k / 2
        d.rounded_rectangle([fx - w, hy, fx + w, fy], radius=w, fill=(40, 38, 46))
    return np.asarray(pil, dtype=np.float32) / 255.0


def raster(img, quads, cam, target):
    f, r, u = basis(cam, target)
    k = (H / 2) / math.tan(math.radians(FOV / 2))
    order = sorted(range(len(quads)), key=lambda i: quads[i]["o"])          # stable: insertion order within a blend
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    for qi in order:
        q = quads[qi]
        tex = texture(q["t"])
        th, tw = tex.shape[:2]
        v = np.array(q["v"], dtype=np.float64)
        pts = v[:, :3]
        uv = v[:, 3:5]
        col = np.array([[((c >> 16) & 255) / 255, ((c >> 8) & 255) / 255, (c & 255) / 255, ((c >> 24) & 255) / 255] for c in v[:, 5].astype(np.int64)])
        z = pts @ f
        if np.any(z < 0.05):
            continue
        sx = W / 2 + (pts @ r) / z * k
        sy = H / 2 - (pts @ u) / z * k
        for tri in ((0, 1, 2), (0, 2, 3)):
            x0, x1, x2 = sx[list(tri)]
            y0, y1, y2 = sy[list(tri)]
            minx, maxx = int(max(0, min(x0, x1, x2))), int(min(W - 1, max(x0, x1, x2))) + 1
            miny, maxy = int(max(0, min(y0, y1, y2))), int(min(H - 1, max(y0, y1, y2))) + 1
            if minx >= maxx or miny >= maxy:
                continue
            den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if abs(den) < 1e-9:
                continue
            X = xx[miny:maxy, minx:maxx] + 0.5
            Y = yy[miny:maxy, minx:maxx] + 0.5
            a = ((y1 - y2) * (X - x2) + (x2 - x1) * (Y - y2)) / den
            b = ((y2 - y0) * (X - x2) + (x0 - x2) * (Y - y2)) / den
            c = 1 - a - b
            m = (a >= -1e-4) & (b >= -1e-4) & (c >= -1e-4)
            if not m.any():
                continue
            iz = np.array([1 / z[i] for i in tri])
            w_ = a * iz[0] + b * iz[1] + c * iz[2]
            def interp(vals):
                return (a * vals[0] * iz[0] + b * vals[1] * iz[1] + c * vals[2] * iz[2]) / w_
            U = interp([uv[i, 0] for i in tri])
            V = interp([uv[i, 1] for i in tri])
            ui = (np.mod(U, 1.0) * tw).astype(int).clip(0, tw - 1)
            vi = (np.mod(V, 1.0) * th).astype(int).clip(0, th - 1)
            vc = np.stack([interp([col[i, ch] for i in tri]) for ch in range(4)], axis=-1)
            s = tex[vi, ui] * vc
            al = (s[..., 3] * m)[..., None]
            region = img[miny:maxy, minx:maxx]
            blend = q["b"]
            if blend in ("ALPHA", "WATER"):
                region[:] = region * (1 - al) + s[..., :3] * al
            elif blend == "NEGATIVE":
                src = s[..., :3] * m[..., None]
                region[:] = src * (1 - region) + region * (1 - src)
            else:
                region += s[..., :3] * al
    return img


def run_java(scene, classes, out_json):
    args = ["java", "-cp", classes + os.pathsep + JOML, "Preview",
            "--layer", "com.newuniverse.nusmp.vfx.client.layer." + scene["layer"], "--shape", scene["shape"],
            "--from", ",".join(map(str, scene.get("from", [0, 0, 0]))), "--to", ",".join(map(str, scene.get("to", [0, 1, 0]))),
            "--power", str(scene.get("power", 1)), "--duration", str(scene.get("duration", 0)), "--color", scene.get("color", "0"),
            "--seed", str(scene.get("seed", 12345)), "--cam", ",".join(map(str, scene["cam"])),
            "--target", ",".join(map(str, scene["target"])), "--ages", ",".join(map(str, scene["ages"])),
            "--detail", str(scene.get("detail", 1)), "--out", out_json]
    if "budget" in scene:
        args += ["--budget", str(scene["budget"])]
    if scene.get("hold"):                                  # Mana Method hold: [min, max, releaseAge (-1 = still held), held]
        args += ["--hold", ",".join(map(str, scene["hold"]))]
    if scene.get("paint"):                                 # 3.6.0 painted rune (Brush / Body): [paintTicks, endAge, launchAge (-1 = none)]
        args += ["--paint", ",".join(map(str, scene["paint"]))]
    if scene.get("flat"):
        args += ["--flat", "1"]
    if scene.get("style"):
        args += ["--style", scene["style"]]
    if scene.get("water"):
        args += ["--water", scene["water"]]
    if scene.get("tier") is not None:
        args += ["--tier", str(scene["tier"])]
    if scene.get("follow"):
        args += ["--follow", "1"]
    if scene.get("fire_style"):
        args += ["--fire-style", scene["fire_style"]]
    if scene.get("star_style"):
        args += ["--star-style", scene["star_style"]]
    if scene.get("reduced"):
        args += ["--reduced", "1"]
    if scene.get("blast2") is not None:                    # 5.12.0: 1 (default) the redone Ki Blast / Trail, 0 = the older look (the before picture)
        args += ["--blast2", "1" if scene["blast2"] else "0"]
    if scene.get("roblox") is not None:                    # the Roblox-style toolkit: 1 (default) or 0 = the old effect (the before picture)
        args += ["--roblox", "1" if scene["roblox"] else "0"]
    subprocess.run(args, check=True)
    with open(out_json) as f:
        return json.load(f)


def run_scene(name, scene, classes):
    out_json = os.path.join(BUILD, name + ".json")
    data = run_java(scene, classes, out_json)
    single = max(fr["vertices"] for fr in data["frames"])
    # Storm Magic: a scene may list "also": [{shape, from, to, power, duration, seed ...}], more shapes of the same layer drawn into the same frames (each has its own vertex budget)
    for k, extra in enumerate(scene.get("also", [])):
        sc = dict(scene)
        sc.update(extra)
        d2 = run_java(sc, classes, os.path.join(BUILD, "%s_also%d.json" % (name, k)))
        single = max(single, max(fr["vertices"] for fr in d2["frames"]))
        for fr, fr2 in zip(data["frames"], d2["frames"]):
            fr["quads"] = fr["quads"] + fr2["quads"]
            fr["vertices"] += fr2["vertices"]
    tiles = []
    for fr in data["frames"]:
        img = background(scene, scene["cam"], scene["target"])
        img = draw_figures(img, scene, scene["cam"], scene["target"])
        img = raster(img, fr["quads"], scene["cam"], scene["target"])
        tile = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
        ImageDraw.Draw(tile).text((6, 4), f"{name}  t={fr['age']:.0f}/{data['duration']}  {fr['vertices']} verts", fill=(255, 255, 255))
        tiles.append(tile)
    sheet = Image.new("RGB", (W * len(tiles), H))
    for i, t in enumerate(tiles):
        sheet.paste(t, (i * W, 0))
    path = os.path.join(BUILD, name + ".png")
    sheet.save(path)
    worst = single if scene.get("also") else max(fr["vertices"] for fr in data["frames"])
    budget = scene.get("budget", 400)
    print(f"{name:24s} max {worst:3d}/{budget} vertices -> {path}")
    return worst - (budget - 400)


def main():
    with open(os.path.join(HERE, "scenes.json")) as f:
        scenes = {k: v for k, v in json.load(f).items() if not k.startswith("_")}
    # 0.53: per-attribute scenes live one file each in scenes.d/ (so parallel authors never touch the same file)
    extra = os.path.join(HERE, "scenes.d")
    if os.path.isdir(extra):
        for name in sorted(os.listdir(extra)):
            if name.endswith(".json"):
                with open(os.path.join(extra, name)) as f:
                    scenes.update({k: v for k, v in json.load(f).items() if not k.startswith("_")})
    wanted = sys.argv[1:] or list(scenes)
    os.makedirs(BUILD, exist_ok=True)
    classes = build([scenes[n]["layer"] for n in wanted])
    over = [n for n in wanted if run_scene(n, scenes[n], classes) > 400]
    if over:
        print("OVER BUDGET:", over)
        sys.exit(1)


if __name__ == "__main__":
    main()
