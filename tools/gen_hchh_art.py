"""Half-Cold Half-Hot art: an 8-frame pixel fire flipbook (a billow that breaks up into dark smoke) and the ice casing skin. Run from the repo root."""
import math, random
from PIL import Image

OUT = 'src/main/resources/assets/anime_multiverse/textures/particle/'
S = 32

def hsh(x, y, s):
    return random.Random(x * 73856093 ^ y * 19349663 ^ s * 83492791).random()

def noise(x, y, s):
    xi, yi = math.floor(x), math.floor(y)
    fx, fy = x - xi, y - yi
    fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
    a = hsh(xi, yi, s) * (1 - fx) + hsh(xi + 1, yi, s) * fx
    b = hsh(xi, yi + 1, s) * (1 - fx) + hsh(xi + 1, yi + 1, s) * fx
    return a * (1 - fy) + b * fy

def fbm(x, y, s):
    return noise(x, y, s) * .55 + noise(x * 2.1, y * 2.1, s + 1) * .3 + noise(x * 4.3, y * 4.3, s + 2) * .15

RAMP = [(.10, (214, 76, 14)), (.22, (246, 116, 18)), (.36, (255, 160, 30)), (.50, (255, 200, 58)), (.66, (255, 232, 118)), (.82, (255, 252, 224))]

def ramp(v):
    c = RAMP[0][1]
    for at, col in RAMP:
        if v >= at:
            c = col
    return c

fire = Image.new('RGBA', (S * 8, S))
for f in range(8):
    age = f / 7
    for x in range(S):
        for y in range(S):
            u, v = (x + .5) / S * 2 - 1, (y + .5) / S * 2 - 1
            # the noise climbs with age and warps the edge, so tongues lick upward
            wu = u + (fbm(u * 2.2 + 3, v * 2.2 + age * 2.6, 5) - .5) * .75
            wv = v + (fbm(u * 2.2, v * 2.2 + age * 2.6 + 9, 6) - .5) * .75
            r = math.hypot(wu, wv * (.82 if wv < 0 else 1.15))
            body = 1 - r / .92
            turb = fbm(u * 3.4, v * 3.4 + age * 3.4, 11)
            heat = body * 1.15 + (turb - .5) * 1.1 - age * .42
            if body <= 0 or heat < .06 or (age > .5 and turb < (age - .5) * .95):
                continue
            if heat < .11:
                fire.putpixel((f * S + x, y), (150, 92, 68, int(120 * (1 - age * .5))))
            else:
                fire.putpixel((f * S + x, y), ramp(heat) + (255 if heat > .22 else 225,))
fire.save(OUT + 'hchh_fire.png')

ice = Image.new('RGBA', (S, S))
random.seed(5)
for x in range(S):
    for y in range(S):
        edge = min(x, y, S - 1 - x, S - 1 - y)
        n = fbm(x / 6, y / 6, 21)
        if edge < 1 or (edge < 4 and noise(x / 3, y / 3, 33) > .68):   # patches of frost at the edges
            c = (236, 250, 255, 235) if n > .45 else (188, 230, 255, 220)
        elif n > .62:
            c = (170, 222, 255, 175)
        else:
            c = (110, 184, 244, 105 + int(n * 60))
        ice.putpixel((x, y), c)
for _ in range(5):                                               # white cracks
    x, y = random.randrange(5, 27), random.randrange(4, 20)
    for i in range(random.randrange(5, 11)):
        if 0 <= x < S and 0 <= y < S:
            ice.putpixel((x, y), (240, 252, 255, 225))
        x += random.choice((0, 1))
        y += 1
ice.save(OUT + 'hchh_ice_case.png')

# self-check: the young frame is solid and hot, the old one is broken up
def solid(f):
    return sum(1 for x in range(S) for y in range(S) if fire.getpixel((f * S + x, y))[3])
assert solid(0) > 300 and solid(7) < solid(0) * .7, (solid(0), solid(7))
