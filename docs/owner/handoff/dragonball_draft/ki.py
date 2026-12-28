"""Ki effects: what the mod draws today and the new 3D draft, on the same stage. python ki.py sheet|movie|count [ids]"""
import sys, os, ctypes, math
ctypes.windll.kernel32.SetPriorityClass(ctypes.c_void_p(-1), 0x4000)
import stage as T, fast; from stage import *
from PIL import ImageDraw, ImageFont
_r = P.run_java; P.run_java = lambda sc, c, o: _r({**sc, "budget": 24000}, c, o)
K = lambda s, p, d, at=(0, 0, 0), to=None, c=0xFF5EC8FF, st=0: dict(layer="KiSolidLayer" if s.startswith("KI3") else "KiLayer", shape=s, power=p, dur=d, at=at, color=c, start=st, **({"to": to} if to else {}))
GOLD, BLUE, CYAN, SILVER, RED, ROSE = 0xFFFFC81E, 0xFF5EC8FF, 0xFF30D8FF, 0xFFE4ECFF, 0xFFFF3A28, 0xFFFF4A5A
LINE = ((-6.2, 2.9, 6.6), (.6, 1.1, 0)); SELF = ((2.4, 1.9, 4.4), (0, 1.25, 0)); LONG = ((-8.6, 3.6, 8.2), (.6, 1.5, 0)); BIG = ((7.5, 3.0, 11), (0, 4.2, 0))
h = (-4.4, 1.25, 0); f = (4.6, 1.1, 0); rep = lambda s, p, d, n, step, **k: [K(s, p, d, st=i * step, **k) for i in range(n)]
SP = {
 "aura_gold": ("Super Saiyan aura", SELF, [(0, 0, 1)], [], [K("KI3_AURA", 1, 60, c=GOLD)], 60, 30),
 "aura_ss2": ("Super Saiyan 2 aura", SELF, [(0, 0, 1)], [], [K("KI3_AURA", 2, 60, c=GOLD)], 60, 30),
 "aura_blue": ("Super Saiyan Blue aura", SELF, [(0, 0, 1)], [], [K("KI3_AURA", 1, 60, c=CYAN)], 60, 30),
 "aura_ui": ("Ultra Instinct aura", SELF, [(0, 0, 1)], [], [K("KI3_AURA", 3, 60, c=SILVER)], 60, 30),
 "kame": ("Kamehameha", LINE, [(-5, 0, 1), (4.6, 0, 0)], [K("KI_CHARGE", .7, 14, h), K("KI_CHARGE", 1, 14, h, st=12), K("KI_BEAM", .8, 30, h, f, st=26)], [K("KI3_CHARGE", 1, 27, h), K("KI3_BEAM", .62, 40, h, f, st=26)], 66, 40),
 "kaikame": ("Kaio-ken Kamehameha", LINE, [(-5, 0, 1), (4.6, 0, 0)], [K("KI_BEAM", 1, 30, h, f, c=RED)], [K("KI3_BEAM", 10.75, 40, h, f)], 40, 14),
 "spirit": ("Spirit Bomb", BIG, [(0, 0, 1)], rep("KI_SPHERE", 3, 24, 4, 20, at=(0, 6.6, 0), to=(0, 6.6, 0)), [K("KI3_SPHERE", 3, 84, (0, 6.6, 0), (0, 6.6, 0))], 84, 70),
 "dragon": ("Dragon Fist", LONG, [(-5, 0, 1), (3, 0, 0)], [K("KI_DRAGON", 1, 30, h, (3, 1.1, 0), c=GOLD)], [K("KI3_DRAGON", 1.6, 44, h, (3, 1.1, 0), c=GOLD)], 44, 24),
 "dragon_near": ("Dragon Fist, near", ((-1.5, 2.6, 5.2), (1.6, 1.7, 0)), [(-5, 0, 1), (3, 0, 0)], [], [K("KI3_DRAGON", 1.6, 44, h, (3, 1.1, 0), c=GOLD)], 44, 18),
 "disc": ("Destructo Disc", ((-5.5, 5.2, 6.0), (-.4, 1.4, 0)), [(-5, 0, 1), (4.6, 0, 0)], [K("KI_BLAST", 1, 30, (-5, 2.2, 0), f, c=GOLD)], [K("KI3_DISC", 1, 34, (-5, 2.2, 0), f, c=GOLD)], 34, 14),
 "shock": ("Landing blast", ((6, 3.8, 8), (0, .8, 0)), [(0, 0, 1)], [K("KI_SHOCKWAVE", 5, 20, c=GOLD)], [K("KI3_SHOCK", 5, 30, c=GOLD)], 30, 7),
}
def who(img, zb, x, z, me, cam, eye):
    O, B, S, H = (226, 104, 28), (38, 62, 150), (232, 176, 132), (24, 22, 28)
    if not me: T.person(img, zb, x, z, (120, 50, 50), cam, eye); return
    b = lambda lo, hi, c: box(img, zb, (lo[0] + x, lo[1], lo[2] + z), (hi[0] + x, hi[1], hi[2] + z), c, cam, eye)
    for s in (-1, 1): a, c = sorted((s * .01, s * .24)); b((a, .2, -.12), (c, .72, .12), O); b((a, 0, -.13), (c, .22, .13), B); a, c = sorted((s * .25, s * .47)); b((a, 1.18, -.12), (c, 1.42, .12), B); b((a, .84, -.12), (c, 1.18, .12), S); b((a, .72, -.13), (c, .88, .13), B)
    b((-.24, .80, -.12), (.24, 1.42, .12), O); b((-.25, .72, -.13), (.25, .82, .13), B); b((-.23, 1.42, -.23), (.23, 1.88, .23), S); b((-.26, 1.72, -.26), (.26, 1.98, .26), H)
    for i, (px, py, pz) in enumerate(((-.42, 1.86, 0), (.3, 1.9, .1), (-.18, 2.06, .05), (.12, 2.12, -.08), (-.32, 2.0, -.15), (.34, 1.74, -.2))): b((px - .1, py - .08, pz - .1), (px + .12, py + .14, pz + .1), H)
def quadsof(cls, id, new, ages):
    _, (eye, look), *_ = SP[id]; per = [quads(cls, c, eye, look, ages) for c in SP[id][4 if new else 3]]; return [[q for p in per for q in p[i]] for i in range(len(ages))]
def drawn(id, allq):
    eye, look = SP[id][1]; e = np.array(eye, float); cam = cam_of(e, look); img, zb = world(e, cam); [who(img, zb, x, z, me, cam, e) for x, z, me in SP[id][2]]; out = []
    for k in range(0, len(allq), 24): out += [Image.fromarray(a) for a in fast.frames([(img, zb, cam)], [(0, q) for q in allq[k:k + 24]])]
    return out
def size(w, h): T.OW, T.OH, T.W, T.H = w, h, w * 2, h * 2
F = lambda s: ImageFont.truetype("C:/Windows/Fonts/segoeuib.ttf", s)
if __name__ == "__main__":
    mode, ids = sys.argv[1], sys.argv[2:] or list(SP); os.makedirs("out/mv", exist_ok=True); cls = classes(["KiLayer", "KiSolidLayer"])
    for id in ids:
        name, _, _, _, _, D, best = SP[id]
        if mode == "count": c = list(map(len, quadsof(cls, id, 1, range(0, D, 2)))); print(id, max(c), "OVER" if max(c) >= 1200 else "", flush=True)
        if mode == "sheet":
            size(800, 450); A = [best // 2, best, min(D - 4, best + (D - best) // 2)]; o, n = drawn(id, quadsof(cls, id, 0, A)), drawn(id, quadsof(cls, id, 1, A)); im = Image.new("RGB", (3 * 804, 2 * 454 + 40), (12, 14, 30))
            for i in range(3): im.paste(o[i], (i * 804, 40)); im.paste(n[i], (i * 804, 494))
            ImageDraw.Draw(im).text((10, 3), name + "   top: in the mod today   bottom: new 3D draft", (255, 255, 255), F(26)); im.save("out/%s.png" % id)
        if mode == "movie":
            size(800, 450); A = list(range(D)); o, n = drawn(id, quadsof(cls, id, 0, A)), drawn(id, quadsof(cls, id, 1, A)); d = "out/mv/" + id; os.makedirs(d, exist_ok=True)
            for a in A: im = Image.new("RGB", (1604, 490), (12, 14, 30)); im.paste(o[a], (0, 40)); im.paste(n[a], (804, 40)); t = ImageDraw.Draw(im); t.text((10, 3), name + ": in the mod today", (255, 255, 255), F(24)); t.text((814, 3), "New 3D draft", (120, 230, 255), F(24)); im.save(d + "/%03d.jpg" % a, quality=95)
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-framerate", "20", "-i", d + "/%03d.jpg", "-c:v", "libx264", "-crf", "18", "-pix_fmt", "yuv420p", "out/%s.mp4" % id], check=True)
        print(id, "done", flush=True)
