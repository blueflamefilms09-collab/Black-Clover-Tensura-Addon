"""The Staff of the Magi's 16x16 inventory icon, after the remade winged staff. Run from the repo root."""
from PIL import Image

D, G, L, GOLD, DARK = "6A2E14", "B8622C", "E09448", "FFD76A", "33140A"
P = {}
for x in range(1, 9): P[x, 15 - x] = G; P[x + 1, 15 - x] = D                                       # the slim shaft
for p, c in (((8, 6), L), ((9, 6), G), ((9, 5), D), ((10, 6), L), ((10, 5), G), ((8, 7), D), ((9, 7), L)): P[p] = c      # the rope twist
for p in ((11, 3), (12, 2), (12, 3), (12, 4), (13, 2), (13, 3), (10, 4), (11, 4), (10, 5), (11, 5)): P[p] = G                 # the round knob and its neck
P[13, 2] = P[12, 2] = P[13, 1] = P[14, 1] = P[14, 2] = L; P[11, 3] = P[11, 4] = P[12, 4] = GOLD                                        # light on top, its gold V underneath
wing = {(10, 3): L, (9, 3): L, (8, 2): L, (7, 2): L, (6, 1): L, (6, 0): L, (9, 4): G, (8, 3): G, (7, 3): D}
for (x, y), c in wing.items(): P[x, y] = c; P[15 - y, 15 - x] = c                                  # thin wings, tips curling up, mirrored about the shaft
im = Image.new("RGBA", (16, 16))
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
for x in range(16):
    for y in range(16):
        if (x, y) not in P and any((x + a, y + b) in P for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))): im.putpixel((x, y), rgb(DARK))
for p, c in P.items(): im.putpixel(p, rgb(c))
for p in ((3, 2), (13, 12)): im.putpixel(p, rgb(GOLD))                                                  # two of its gold lights
im.save("src/main/resources/assets/anime_multiverse/textures/item/staff_of_the_magi.png")
