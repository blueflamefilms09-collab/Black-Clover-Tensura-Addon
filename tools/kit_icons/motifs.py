"""Motifs of the follower-kit icons: one entry per skill id, drawn from its character's card (docs/owner/art/npc_designs/<id>/design.md).
pal = (main, second, accent/glow, dark background). A motif is a list of primitives in 32 px coordinates; the last item of each primitive is the palette index (or an RGB tuple)."""

ICONS = {}


def icon(iid, kind, pal, motif):
    ICONS[iid] = {"kind": kind, "pal": pal, "motif": motif}


# ---------------------------------------------------------------- Stonehide Brute (rust, tan stone, orange runes)
STONE = (0xB89A74, 0x7C6650, 0xFF8A2A, 0x2A1C14)

icon("monolith_stance", "extra", STONE, [
    ("poly", [(9, 6), (23, 6), (25, 11), (24, 25), (16, 28), (8, 25), (7, 11)], 0),      # the carved slab
    ("poly", [(11, 9), (21, 9), (22, 12), (21, 23), (16, 25), (11, 23), (10, 12)], 1),   # inner chiselled panel
    ("rect", 15, 11, 17, 21, 2),                                                          # glowing rune bar
    ("rect", 12, 15, 20, 17, 2),                                                          # rune cross
    ("rect", 6, 27, 26, 29, 1),                                                           # planted ground
])

icon("canyon_heart", "unique", STONE, [
    ("poly", [(16, 27), (6, 15), (6, 10), (10, 6), (14, 7), (16, 10), (18, 7), (22, 6), (26, 10), (26, 15)], 0),   # a heart of rock
    ("poly", [(16, 24), (9, 14), (9, 11), (11, 9), (14, 10), (16, 13), (18, 10), (21, 9), (23, 11), (23, 14)], 1),
    ("poly", [(15, 10), (17, 10), (18, 14), (16, 22), (14, 14)], 2),                      # glowing crack
    ("circle", 16, 16, 2.2, 2),                                                           # ember core
])
