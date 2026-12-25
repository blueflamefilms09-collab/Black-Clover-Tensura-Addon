"""Writes the 5.11.0 Saiyan aura shell: assets/anime_multiverse/textures/particle/saiyan_aura_shell.png (96 x 1536, 8 frames of 96 x 192, stacked, frame 0 on top).
Each frame is a tall flame silhouette (the wrap-around aura of the anime): a bright rim, a faint inside, jagged tongues on top whose positions and heights move from frame to frame
(frame 7 flows back into frame 0), and a few sparks. Black under alpha 0, warm white colour: the renderer tints it with the form's glow colour (additive). Our own generator, nothing taken from another mod.
Run: python tools/gen_saiyan_aura_shell.py [--preview out.png]"""
import math, random, sys
from pathlib import Path
from PIL import Image

FW, FH, FRAMES = 96, 192, 8
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/anime_multiverse/textures/particle/saiyan_aura_shell.png"
TONGUES = [(-0.55, 0.50, 0.24), (-0.28, 0.80, 0.20), (0.0, 1.00, 0.22), (0.27, 0.86, 0.20), (0.55, 0.52, 0.24)]   # centre, height share, half width

def smooth(a, b, x):
    t = max(0.0, min(1.0, (x - a) / (b - a)))
    return t * t * (3 - 2 * t)

def top(u, ph):
    """Height (0..1 of the frame) of the flame's upper edge at sideways position u in -1..1."""
    base = 0.70 * max(0.0, 1.0 - abs(u) ** 1.7) ** 0.75
    s = 0.0
    for k, (c, h, w) in enumerate(TONGUES):
        cc = c + 0.05 * math.sin(ph * (1 + k % 2) + k * 1.3)
        hh = h * (0.78 + 0.22 * math.sin(ph * (1 + (k + 1) % 2) + k * 2.1))
        d = abs(u - cc) / w
        if d < 1.0:
            s = max(s, hh * (1.0 - d) ** 1.35)
    return min(0.97, base + 0.27 * s * max(0.0, 1.0 - abs(u) ** 2.0) ** 0.5 + 0.02)

def half_width(v):
    return 0.94 * (max(0.0, 1.0 - ((v - 0.28) / 0.78) ** 2.0)) ** 0.6 if v > 0.0 else 0.0

def frame(fi, rnd):
    ph = fi * 2 * math.pi / FRAMES
    im = Image.new("RGBA", (FW, FH), (0, 0, 0, 0))
    px = im.load()
    for y in range(FH):
        v = 1.0 - (y + 0.5) / FH
        for x in range(FW):
            u = ((x + 0.5) / FW) * 2 - 1
            m = min(top(u, ph) - v, half_width(v) - abs(u))                  # > 0 inside; the distance to the nearest edge
            if m <= -0.012:
                continue
            edge = smooth(-0.012, 0.014, m)
            rim = math.exp(-max(m, 0.0) * 15.0)
            flow = 0.05 * math.sin(v * 26 - ph) * math.sin(u * 7 + 1.0) + 0.03 * math.sin(v * 43 + ph * 2)
            a = (0.17 + 0.07 * math.sin(v * 9 - ph) + flow + 0.78 * rim) * edge
            a *= smooth(0.0, 0.07, v)                                        # fades into the ground
            a = max(0.0, min(1.0, a))
            px[x, y] = (int(255 * a), int(244 * a), int(205 * a), int(255 * a))
    for _ in range(9):                                                      # sparks round the flame
        sx, sy = rnd.randrange(4, FW - 4), rnd.randrange(8, int(FH * 0.8))
        if px[sx, sy][3] == 0:
            b = rnd.uniform(0.55, 1.0)
            px[sx, sy] = (int(255 * b), int(240 * b), int(190 * b), int(255 * b))
    return im

def main():
    rnd = random.Random(5110)
    sheet = Image.new("RGBA", (FW, FH * FRAMES), (0, 0, 0, 0))
    for i in range(FRAMES):
        sheet.paste(frame(i, rnd), (0, i * FH))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(OUT)
    print("wrote", OUT, sheet.size)
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        prev = Image.new("RGB", (FW * FRAMES, FH * 2), (18, 20, 30))
        tints = [(255, 208, 32), (64, 176, 255)]
        for r, tint in enumerate(tints):
            for i in range(FRAMES):
                f = sheet.crop((0, i * FH, FW, (i + 1) * FH))
                for y in range(FH):
                    for x in range(FW):
                        p = f.getpixel((x, y))
                        if p[3]:
                            a = p[3] / 255
                            cur = prev.getpixel((i * FW + x, r * FH + y))
                            prev.putpixel((i * FW + x, r * FH + y), tuple(min(255, int(c + t * a)) for c, t in zip(cur, tint)))
        prev.save(out)

if __name__ == "__main__":
    main()
