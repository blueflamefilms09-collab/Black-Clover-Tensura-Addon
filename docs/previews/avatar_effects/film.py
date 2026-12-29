"""Films of the avatar skill's effects (previews). python3 -B film.py <scene|all> <out dir> [t=10,20,30 for a sheet of stills] [size=960x540]
AVATAR_TMP = a scratch folder. First: film.py setup <out dir>. Uses the follower film tool (tools/followers/film) and the game's own MagicMesh; needs java, ffmpeg, PIL, numpy."""
import json, os, subprocess, sys
import numpy as np
from PIL import Image
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(HERE + "/../../.."); FX = os.environ.get("FX", ROOT); TMP = os.environ["AVATAR_TMP"]; sys.path.insert(0, ROOT + "/npc_skin_guide/tools"); import skin_render as sr
STYLES = HERE + "/../avatar_looks/styles/"; LIMBS = list(sr.PARTS)
BODIES = {"you": ("hair2_parted_skin", "hair2_parted"), **{n: ("class_" + n, "class_" + n + "_parts") for n in ("samurai", "paladin", "sorcerer", "druid", "ninja", "mage", "sunvow", "ranger")}}
TICKS = {"create": 112, "possess": 92, "project": 84, "swap": 92, "legion": 112, "converge": 124, "god": 170}
def bodies(out):
    os.makedirs(out, exist_ok=True)
    for n, (skin, parts) in BODIES.items():
        img = Image.open(f"{STYLES}{skin}.png").convert("RGBA"); img.save(f"{out}/{n}_0.png"); q = [(i // 12, 0, f) for i, f in enumerate(sr.skin_quads(img))]; geo = f"{STYLES}{parts}.geo.json"; pic = Image.open(f"{STYLES}{parts}.png").convert("RGBA"); pic.save(f"{out}/{n}_1.png"); names = [b["name"] for b in json.load(open(geo))["minecraft:geometry"][0]["bones"]]
        for b in names: limb = next((i for i, l in enumerate(LIMBS) if l in b), 0); q += [(limb, 1, f) for f in sr.geo_quads(geo, pic, [x for x in names if x != b])]
        L = []
        for limb, t, (p, U, V, N, tex, (u, v, w, h)) in q:
            P = np.stack([p, p + U, p + U + V, p + V]) * (np.array((1, 1, -1)) / 16); T = np.array([(u, v), (u + w, v), (u + w, v + h), (u, v + h)]) / (tex.shape[1], tex.shape[0]); L.append(" ".join(f"{x:.5g}" for x in [limb, t, *np.concatenate([P, T], 1).ravel(), N[0], N[1], -N[2]]))
        open(f"{out}/{n}.body", "w").write("\n".join(L))
def classes():
    out = TMP + "/classes"; J = FX + "/src/main/java/com/newuniverse/nusmp/vfx/client/follower"
    subprocess.run(["javac", "-proc:none", "-nowarn", "-d", out, FX + "/tools/followers/film/Film.java", FX + "/tools/followers/film/BlockTree.java", *[os.path.join(d, f) for d, _, fs in os.walk(J) for f in fs], *[HERE + "/" + f for f in ("AvatarFilm.java", "AvatarMagic.java", "AvatarScenes.java")]], check=True); return out
def film(scene, out, t=None, size="960x540"):
    w, h = map(int, size.split("x")); raw = f"{TMP}/{scene}.rgb"
    def run(a, b, s):
        r = subprocess.run(["java", "-Djava.awt.headless=true", "-Dpaint=" + FX + "/src/main/resources/assets/anime_multiverse/textures/particle", "-cp", TMP + "/classes", "AvatarFilm", scene, raw, str(w), str(h), str(a), str(b), str(s), TMP + "/bodies", TMP + "/tex"], capture_output=True, text=True)
        if r.returncode: sys.exit(r.stderr[-2500:])
        return r.stdout.strip()
    if t:
        ims = []
        for x in t.split(","): say = run(x, x, 1); ims.append(Image.frombytes("RGB", (w, h), open(raw, "rb").read()))
        o = Image.new("RGB", (w * 3, h * -(-len(ims) // 3))); [o.paste(m, (i % 3 * w, i // 3 * h)) for i, m in enumerate(ims)]; o.save(f"{out}/{scene}.png"); print(say)
    else: print(run(0, TICKS[scene], .5)); subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{w}x{h}", "-r", "40", "-i", raw, "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "18", "-movflags", "+faststart", f"{out}/{scene}.mp4"], check=True)
    os.remove(raw)
if __name__ == "__main__":
    k = dict(a.split("=", 1) for a in sys.argv[3:]); os.makedirs(sys.argv[2], exist_ok=True)
    if sys.argv[1] == "setup": bodies(TMP + "/bodies"); subprocess.run([sys.executable, "-B", HERE + "/paint.py", TMP + "/tex"], check=True); classes()
    else: film(sys.argv[1], sys.argv[2], **k)
