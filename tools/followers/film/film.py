"""A moving clip (or stills) of a follower's move, drawn by the game's own Java classes. Needs a JDK, numpy, pillow, ffmpeg.
  python3 -B tools/followers/film/film.py <move> <out.mp4|out.png> [key=value ...]
keys: solids=<file.fx.gz|-> (default: the mod's own)  card=  yaw= pitch= across= c=x,y,z  orbit=  from= to=  size=960x540  dummies=x,z;x,z  slow=1 (2 = half speed)  tree=on|- (a tree of blocks as the server grows it; on by itself for the two World-Tree moves)  foe=8 (one foe that far off instead of the usual marks)  t=10,30,45 (moments of a .png sheet)"""
import hashlib, os, subprocess, sys, tempfile
import numpy as np
from PIL import Image
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.environ.get("FILM_ROOT") or os.path.abspath(os.path.join(HERE, "../../..")); sys.path.insert(0, ROOT + "/npc_skin_guide/tools"); import skin_render as sr
ASSETS = ROOT + "/src/main/resources/assets/anime_multiverse/"; J = os.environ.get("FILM_SRC") or ROOT + "/src/main/java/com/newuniverse/nusmp/vfx/client/follower"; LOOKS = os.environ.get("FILM_LOOKS", ASSETS).rstrip("/") + "/"   # another assets folder with follower_look/ and textures/entity/gacha/look/ (a look that is not in the mod yet)
SCENES = {   # move: card, yaw, pitch, across, centre, ticks, dummies
    "totality_path_of_totality": ("eclipse_queen", -62, 9, 19.5, "0,3.4,5.4", 68, "-0.36,11.5"),
    "primordial_first_fire_breath": ("primordial_dragon", -52, 9, 15, "0,2.6,4.6", 66, "-1.2,8;1.2,9.5;0,11"),
    "heavenpiercer_breach_of_heaven": ("heavenpiercer", -52, 9, 16, "0,2.8,5", 60, "0,11"),
    "wtree_the_tree_still_stands": ("world_tree_guardian", -28, 8, 21, "0,6.4,-1.6", 80, "3,2;-3,2.5"),
    "wtree_the_tree_goes_home": ("world_tree_guardian", -28, 8, 21, "0,6.4,-1.6", 40, "3,2;-3,2.5"),
    "firstdawn_lotus_of_first_light": ("grace_of_the_first_dawn", -28, 14, 13, "0,2.2,0", 80, "3,2;-3,2.5"),
}
def classes():
    src = [HERE + "/Film.java", HERE + "/BlockTree.java"] + [os.path.join(d, f) for d, _, fs in os.walk(J) for f in fs]; h = hashlib.md5(b"".join(open(f, "rb").read() for f in sorted(src))).hexdigest(); out = os.path.join(tempfile.gettempdir(), "film_" + h)
    if not os.path.exists(out + "/Film.class"): subprocess.run(["javac", "-proc:none", "-nowarn", "-sourcepath", ROOT + "/src/main/java", "-d", out, *src], check=True)
    return out
def skin(card, slim):
    out = tempfile.mktemp(".skin"); names = ["arm_r", "arm_l", "leg_r", "leg_l", "head", "body"]; L = []
    for i, (p, U, Wd, _, tex, (u, v, w, h)) in enumerate(sr.skin_quads(Image.open(f"{LOOKS}textures/entity/gacha/look/{card}.png").convert("RGBA"), slim)):
        P = np.stack([p, p + U, p + U + Wd, p + Wd]) * (np.array((1, 1, -1)) / 16); T = np.array([(u, v), (u + w, v), (u + w, v + h), (u, v + h)]) / (tex.shape[1], tex.shape[0]); L.append(" ".join(map(str, [names.index(list(sr.PARTS)[i // 12]), *np.concatenate([P, T], 1).ravel()])))
    open(out, "w").write("\n".join(L)); return out
def film(move, out, **k):
    card, yaw, pitch, across, c, ticks, dum = SCENES.get(move, (k.get("card"), -40, 10, 12, "0,2,2", 60, "")); g = lambda n, d: str(k.get(n, d)); card = g("card", card); cl = classes(); w, h = map(int, g("size", "960x540").split("x")); png = out.endswith(".png")
    slim = subprocess.run(["java", "-Dlooks=" + LOOKS, "-cp", cl, HERE + "/Slim.java", card], capture_output=True, text=True, cwd=ROOT).stdout.strip() == "true"
    sk = skin(card, slim); raw = tempfile.mktemp(".rgb"); step = .5 / float(g("slow", 1)); imgs = []
    def run(a, b, s):
        r = subprocess.run(["java", "-Djava.awt.headless=true", "-Dwalk=" + g("walk", 0), *(["-Dmotion=" + g("motion", "")] if g("motion", "") else []), "-Dskin=" + sk, *(["-Dfoe=" + g("foe", "")] if g("foe", "") else []), *(["-Dtree=" + HERE + "/blocks/"] if g("tree", "on" if move.startswith("wtree_the_tree") else "-") != "-" else []), "-Dlooks=" + LOOKS, "-Dpaint=" + os.environ.get("FILM_PAINT", ASSETS + "textures/particle").rstrip("/") + "/", "-cp", cl, "Film", card, g("solids", "-" if move.endswith("goes_home") else ASSETS + f"follower_fx/{move}.fx.gz"), move, raw, str(w), str(h), g("yaw", yaw), g("pitch", pitch), g("across", across), *g("c", c).split(","), g("orbit", 0 if png else 24), str(a), str(b), str(s), g("dummies", dum)], capture_output=True, text=True, cwd=ROOT)
        if r.returncode: sys.exit(r.stderr[-3000:])
        return r.stdout.strip()
    if png:
        for t in g("t", "10,30,40,45,52,60").split(","): say = run(t, t, 1); print(t, say); imgs.append(Image.frombytes("RGB", (w, h), open(raw, "rb").read()))
        n = int(g("cols", 3)); o = Image.new("RGB", (w * min(n, len(imgs)), h * -(-len(imgs) // n))); [o.paste(m, (i % n * w, i // n * h)) for i, m in enumerate(imgs)]; o.save(out)
    else:
        print(run(g("from", 0), g("to", ticks), step)); subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{w}x{h}", "-r", "40", "-i", raw, "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "17", "-movflags", "+faststart", out], check=True)
    os.remove(raw); os.remove(sk)
if __name__ == "__main__": film(sys.argv[1], os.path.abspath(sys.argv[2]), **dict(a.split("=", 1) for a in sys.argv[3:]))
