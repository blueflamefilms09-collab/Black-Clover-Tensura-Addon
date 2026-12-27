"""The one picture all Djinn magic is drawn with (white shapes, tinted in game): python3 -B tools/relics/djinn_magic_atlas.py
Cells of 1024 x 1024: the mod's own drawn circles (seal_star, seal_rings) on top, four billows of cloud, a tongue of fire, a crescent of wind, two of spray, two strokes, a plain white square."""
import os
import numpy as np
from PIL import Image

T = os.path.join(os.path.dirname(__file__), "../../src/main/resources/assets/anime_multiverse/textures/")
rng = np.random.default_rng(72)


def noise(n, cells, octaves=4):
    out, amp = np.zeros((n, n)), 1.0
    for o in range(octaves):
        g = Image.fromarray(rng.random((cells + 1, cells + 1)).astype("f4"), "F").resize((n, n), Image.BICUBIC)
        out += np.asarray(g) * amp
        cells, amp = cells * 2, amp * 0.5
    return (out - out.min()) / (out.max() - out.min())


def billow(n, cells, edge, puffy):
    """Smoke: round lobes of noise, lit from above by comparing how thick it is a little higher up."""
    y, x = np.mgrid[0:n, 0:n] / n * 2 - 1
    f = 1 - np.abs(noise(n, cells, 5) * 2 - 1) ** puffy                         # folds turned inside out: cauliflower, not fog
    g = noise(n, 3, 3)
    d = np.hypot(x + 0.18 * (g - 0.5), y + 0.18 * (noise(n, 3, 3) - 0.5))
    thick = np.clip(1.02 - d * 1.22, 0, 1) * 1.5 + 0.75 * (f - 0.62)
    a = np.clip((thick - 0.12) / edge, 0, 1) * np.clip((0.96 - np.hypot(x, y)) * 8, 0, 1)
    up = lambda k: np.roll(thick, k, 0) * 0.8 + np.roll(np.roll(thick, k, 0), k // 2, 1) * 0.2
    lit = 0.62 + 0.55 * (thick - up(n // 40)) * 4 + 0.30 * (thick - up(n // 9)) - 0.20 * y
    return np.dstack([80 + 175 * np.clip(lit, 0, 1), 255 * a ** 1.2])


def stroke(w, h, lines, wide):
    """Brush strokes of wind: many thin ones that swell and die along it."""
    y, x = np.mgrid[0:h, 0:w] / np.array([h, w])[:, None, None]
    a = np.zeros((h, w))
    for i in range(lines):
        c, s, e = 0.12 + 0.76 * (i + 0.5) / lines, 0.35 * rng.random(), 1 - 0.35 * rng.random()
        t = np.clip((x - s) / (e - s), 0, 1)
        k = np.sin(np.pi * t) ** 0.8 * (0.55 + 0.45 * rng.random())
        a = np.maximum(a, k * np.exp(-((y - c - 0.03 * np.sin(6.283 * (x + rng.random()))) / (wide * (0.4 + k))) ** 2))
    return np.dstack([np.full((h, w), 255.0), 255 * a])


def slash(n):
    """A crescent, sharp on its outer edge (up), torn thin towards the inside."""
    y, x = np.mgrid[0:n, 0:n] / n * 2 - 1
    r, inner = np.hypot(x, y - 0.35), np.hypot(x, y - 0.95) / 1.12
    a = np.clip((1.02 - r) / 0.02, 0, 1) * np.clip((inner - 0.98) / 0.30, 0, 1) * np.clip((0.97 - np.abs(x)) * 8, 0, 1) * (y < 0.6)
    a = a * (0.8 + 0.2 * np.sin(r * 46 + 3 * x + 2 * noise(n, 4))) + 0.9 * np.clip(1 - np.abs(r - 0.985) / 0.03, 0, 1) * np.clip((inner - 0.98) / 0.06, 0, 1) * (y < 0.6)
    return np.dstack([np.full((n, n), 255.0), 255 * np.clip(a, 0, 1)])


def flame(n, tips=((0.0, 0.96, 0.34), (-0.42, 0.62, 0.2), (0.44, 0.7, 0.2), (0.16, 0.5, 0.3))):
    """A tongue of fire, its foot at the bottom: a few licks that lean and run out thin."""
    y, x = np.mgrid[0:n, 0:n] / n
    x, h, a = x * 2 - 1, 1 - y, np.zeros((n, n))
    bend = 0.22 * (noise(n, 3, 3) - 0.5) * h * 2
    for dx, tall, w in tips:
        q = np.clip(h / tall, 0, 1)
        mid = dx * q ** 0.8 + 0.09 * np.sin(q * 5 + dx * 9) * q + bend
        a = np.maximum(a, np.clip((w * (1 - q) ** 0.75 * (0.55 + 1.1 * q ** 0.5) - np.abs(x - mid)) / 0.09, 0, 1) * (h < tall))
    a *= np.clip(h * 7, 0, 1) * (0.7 + 0.3 * noise(n, 5, 3))
    return np.dstack([190 + 65 * noise(n, 4, 3), 255 * a])


def spray(n):
    """Foam and spray: white, thin at its edge, drops thrown off it."""
    y, x = np.mgrid[0:n, 0:n] / n * 2 - 1
    r = np.hypot(x, y)
    a = np.clip((0.72 - r) * 1.7, 0, 1) * np.clip(noise(n, 7, 3) * 2.2 - 0.45, 0, 1)
    for _ in range(46):
        t, q, s = rng.random() * 6.283, 0.35 + 0.55 * rng.random(), 0.012 + 0.035 * rng.random()
        a = np.maximum(a, np.clip((s - np.hypot(x - np.cos(t) * q, y - np.sin(t) * q)) / 0.02 + 0.5, 0, 1) * (r < 0.95))
    return np.dstack([225 + 30 * noise(n, 5, 2), 255 * a])


def main():
    out = np.zeros((1024, 1024, 2))
    out[..., 0] = 255
    for i, name in enumerate(("seal_star", "seal_rings")):
        im = Image.open(T + "particle/" + name + ".png").convert("RGBA").getchannel("A").resize((512, 512), Image.LANCZOS)
        out[0:512, i * 512:i * 512 + 512, 1] = np.asarray(im)
    for i in range(4):
        out[512:768, i * 256:i * 256 + 256] = billow(256, 4 + i % 2, 0.55, 1.4)
    out[768:1024, 256:512] = slash(256)
    out[768:1024, 0:256] = flame(256)
    out[896:1024, 640:768] = spray(128)
    out[896:1024, 768:896] = spray(128)
    out[768:832, 512:1024] = stroke(512, 64, 6, 0.055)
    y = (np.arange(64) + 0.5) / 32 - 1
    out[832:896, 512:1024, 1] = (255 * np.exp(-(y / 0.34) ** 2) * np.clip((1 - np.abs(y)) * 6, 0, 1))[:, None]
    out[896:1024, 512:640, 1] = 255
    for x0, y0, w, h in ((0, 512, 1024, 256), (0, 768, 512, 256), (640, 896, 256, 128)):              # nothing may touch the edge of its cell
        out[y0, x0:x0 + w, 1] = out[y0 + h - 1, x0:x0 + w, 1] = 0
    p = T + "entity/djinn/"
    os.makedirs(p, exist_ok=True)
    Image.fromarray(np.clip(out, 0, 255).astype("u1"), "LA").save(p + "magic.png", optimize=True)
    print(os.path.getsize(p + "magic.png"))


main()
