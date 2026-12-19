"""Silver Tongue / Mephisto / Client Under Contract skill icons (32 x 32 pixel art, silver and steel), animated strips of 12 frames.
python tools/pact/gen_deal_icons.py   -> textures/skill/<id>.png, textures/skill/extra/<id>_anim.png (+ .mcmeta kept), old files saved under textures/skill/classic/pact_old/"""
import math, os, shutil
from PIL import Image
R = "src/main/resources/assets/anime_multiverse/textures/skill/"
STEEL = [(18, 22, 30), (46, 54, 68), (84, 96, 114), (128, 142, 160), (176, 188, 204), (222, 230, 240), (255, 255, 255)]
IRON = [(10, 8, 12), (28, 20, 28), (52, 36, 46), (86, 58, 70), (128, 88, 100), (176, 128, 132), (240, 200, 200)]
RED = [(60, 4, 12), (130, 8, 24), (200, 24, 40), (250, 90, 90), (255, 200, 190)]

def shade(ramp, t):  # t 0..1 -> colour
    i = max(0, min(len(ramp) - 1, int(round(t * (len(ramp) - 1)))))
    return ramp[i]

def frame_base(im, ramp, rim, bg):
    px = im.load()
    for y in range(32):
        for x in range(32):
            # rounded square frame with cut corners
            if (x in (0, 31) and y in (0, 1, 30, 31)) or (y in (0, 31) and x in (0, 1, 30, 31)): continue
            edge = min(x, y, 31 - x, 31 - y)
            if edge == 0: px[x, y] = rim[0] + (255,)
            elif edge == 1: px[x, y] = rim[1] + (255,)
            elif edge == 2: px[x, y] = rim[2] + (255,)
            else:
                g = 0.15 + 0.35 * (1 - y / 31.0)
                px[x, y] = shade(bg, g) + (255,)

def medallion(im, ramp, cx, cy, r, glint):
    px = im.load()
    lx, ly = -0.55, -0.7
    for y in range(32):
        for x in range(32):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            d = math.hypot(dx, dy)
            if d > r: continue
            nz = math.sqrt(max(0.0, 1 - (d / r) ** 2))
            light = (dx / r * lx + dy / r * ly) * -1 * 0.5 + nz * 0.55 + 0.1
            if d > r - 1.2: light = 0.12 + 0.5 * max(0, -(dx * lx + dy * ly) / (r * 0.9))   # a bright rim on the lit side
            px[x, y] = shade(ramp, 0.08 + 0.5 * max(0.0, min(1.0, light))) + (255,)
    # inner engraved ring
    for a in range(0, 360, 6):
        x = int(cx + (r - 3.2) * math.cos(math.radians(a))); y = int(cy + (r - 3.2) * math.sin(math.radians(a)))
        if 0 <= x < 32 and 0 <= y < 32: px[x, y] = ramp[1] + (255,)

def line(px, x0, y0, x1, y1, c):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        x = round(x0 + (x1 - x0) * i / n); y = round(y0 + (y1 - y0) * i / n)
        if 0 <= x < 32 and 0 <= y < 32: px[x, y] = c + (255,)

def scales(im, ramp, gem):
    px = im.load(); fg, hi, ol = ramp[5], ramp[6], ramp[0]
    def put(x, y, c):
        if 0 <= x < 32 and 0 <= y < 32: px[x, y] = c + (255,)
    def thick(x0, y0, x1, y1):                               # an outlined bright stroke
        n = max(abs(x1 - x0), abs(y1 - y0), 1)
        pts = [(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)) for i in range(n + 1)]
        for x, y in pts:
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1): put(x + dx, y + dy, ol)
        for x, y in pts: put(x, y, fg)
    thick(16, 9, 16, 24)                                       # post
    thick(9, 12, 23, 12)                                       # beam
    thick(12, 25, 20, 25)                                      # foot
    for sx in (9, 23):                                         # chains and pans
        thick(sx, 12, sx - 3, 17); thick(sx, 12, sx + 3, 17)
        for i in range(-4, 5):
            y = 18 + (1 if abs(i) > 2 else 0) + (1 if abs(i) > 3 else 0)
            put(sx + i, y - 1, ol); put(sx + i, y, fg); put(sx + i, y + 1, ol)
    put(16, 8, hi); put(15, 9, hi); put(17, 9, hi)
    for dx, dy, k in ((0, 0, 2), (-1, 0, 3), (0, -1, 3), (0, 1, 1), (1, 0, 1)): put(16 + dx, 11 + dy, gem[k])   # the gem on the post

def icon(kind, t):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    if kind == "mephisto":
        frame_base(im, IRON, ((176, 40, 56), (110, 20, 36), (60, 10, 20)), IRON)
        medallion(im, IRON, 16, 16.5, 11.5, t)
        scales(im, IRON, RED)
        px = im.load()
        for hx, hd in ((8, -1), (23, 1)):                           # two small horns on the rim
            line(px, hx, 6, hx + hd * 2, 3, RED[2]); px[hx + hd * 2, 3] = RED[3] + (255,)
    elif kind == "client":
        frame_base(im, STEEL, ((150, 164, 184), (90, 102, 120), (50, 58, 72)), [(14, 18, 26), (24, 30, 40), (36, 44, 56), (50, 60, 74), (64, 76, 92)])
        medallion(im, STEEL, 16, 16.5, 11.5, t)
        px = im.load()
        for y in range(10, 22):                                      # a sheet of paper with lines and a seal
            for x in range(11, 21): px[x, y] = (230, 236, 244, 255) if (x + y) % 9 else (204, 212, 224, 255)
        for y in (12, 14, 16): line(px, 12, y, 18, y, STEEL[2])
        px[18, 19] = RED[2] + (255,); px[19, 19] = RED[2] + (255,); px[18, 20] = RED[1] + (255,); px[19, 20] = RED[1] + (255,)
    else:
        frame_base(im, STEEL, ((150, 164, 184), (90, 102, 120), (50, 58, 72)), [(14, 18, 26), (24, 30, 40), (36, 44, 56), (50, 60, 74), (64, 76, 92)])
        medallion(im, STEEL, 16, 16.5, 11.5, t)
        scales(im, STEEL, RED)
    # a glint that travels over the metal: frame t of 12
    px = im.load(); gx = int(6 + 20 * t); gy = int(25 - 18 * t)
    for dx, dy, c in ((0, 0, STEEL[6]), (1, 0, STEEL[4]), (-1, 0, STEEL[4])):
        x, y = gx + dx, gy + dy
        if 0 <= x < 32 and 0 <= y < 32 and px[x, y][3] and math.hypot(x - 16, y - 16.5) < 11 and y not in range(9, 26) or px[x, y][3] and abs(x - 16) > 6 and math.hypot(x - 16, y - 16.5) < 11: px[x, y] = c + (255,)
    return im

def main():
    old = R + "classic/pact_old/"; os.makedirs(old, exist_ok=True)
    for n, k in (("silver_tongue", "unique"), ("mephisto", "mephisto"), ("client_under_contract", "client")):
        for src in (R + n + ".png", R + "extra/" + n + "_anim.png"):
            if os.path.exists(src) and not os.path.exists(old + os.path.basename(src)): shutil.copy(src, old + os.path.basename(src))
        icon(k, 0.35).save(R + n + ".png", optimize=True)
        if n != "client_under_contract":
            strip = Image.new("RGBA", (32, 32 * 12))
            for f in range(12): strip.paste(icon(k, f / 11.0), (0, 32 * f))
            strip.save(R + "extra/" + n + "_anim.png", optimize=True)
            strip.save(R + "anim/" + n + "_anim.png", optimize=True)
if __name__ == "__main__": main()
