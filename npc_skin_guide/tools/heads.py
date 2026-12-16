"""Face + hair templates. The SHAPES are fixed (that is what keeps every NPC in the Hinata/Shizu/Folgen/Asta/Noelle/Charlotte style); only colours change.
Letters: h hair, s skin, k/g headband, v ribbon (a letter the skin has no material for falls back to hair). Row = right 8 | front 8 | left 8 | back 8.
hinata, shizu, folgen are NEW drawings in the manner of those NPCs, not copies of Tensura's textures."""
H = "hhhhhhhh"; E = "........"; R = lambda *a: "|".join(a)
HEADS = {
 "asta": dict(seed=(4, 9, 2, 6), base=[R(H, H, H, H), R(H, H, H, H), R(*["kkkkkkkk"] * 4), R("hhhhhhhs", "ssssssss", "shhhhhhh", H), R("hhhhhsss", "ssssssss", "ssshhhhh", H), R("hhhhssss", "ssssssss", "sssshhhh", H), R("hhssssss", "ssssssss", "sssssshh", "hhhhhhhh"), R("ssssssss", "ssssssss", "ssssssss", "sshhhhss")],
  over=[R(H, H, H, H), "hhhhhhhh|hhh.hhhh|hhhhhhhh|hhhhhhhh", R(*["kkkkkkkk"] * 4), "hhhhhh..|........|..hhhhhh|hhhhhhhh", "hhh.h...|........|...h.hhh|hhhhhhhh", "hh......|........|......hh|hh.hh.hh", "........|........|........|h..hh..h", R(E, E, E, E)],
  top=[H] * 8, extra=[(3, 2, "g", 3), (4, 2, "g", 2)], extra_over=[(3, 2, "g", 3), (4, 2, "g", 2)]),
 "noelle": dict(seed=(3, 11, 5, 8), base=[R(H, H, H, H), R(H, H, H, H), R(H, "hhhshhsh", H, H), R("hhhhhhhs", "hssssssh", "shhhhhhh", H), R("hhhhhsss", "hssssssh", "ssshhhhh", H), R("hhhhhsss", "hssssssh", "ssshhhhh", H), R("hhhhhhss", "ssssssss", "sshhhhhh", H), R("hhhhhhss", "ssssssss", "sshhhhhh", H)],
  over=["hhhhhhhh|.hhhhhh.|hhhhhhhh|hhhhhhhh", "hhvvhhhh|hhhhhhhh|hhhhvvhh|hhhhhhhh", "hhvvhhhh|hhhh.hh.|hhhhvvhh|hhhhhhhh", "h.hh.hhh|h.hh..hh|hhh.hh.h|hh.hh.hh", "..hh...h|h..h...h|h...hh..|h..hh..h", ".......h|h......h|h.......|........", ".......h|h......h|h.......|........", "........|.......h|h.......|........"],
  top=[H] * 7 + [".hhhhhh."], blush=True),
 "charlotte": dict(seed=(7, 13, 4, 9), base=[R(H, H, H, H), R(H, H, H, H), R(H, "hhhhhshh", H, H), R(H, "hhsssssh", H, H), R("hhhhhhss", "hssssssh", "sshhhhhh", H), R("hhhhhsss", "hssssssh", "ssshhhhh", H), R("hhhhhhss", "hssssssh", "sshhhhhh", H), R("hhhhhhss", "ssssssss", "sshhhhhh", H)],
  over=["hhhhhhhh|.hhhhhh.|hhhhhhhh|hhhhhhhh", R(H, H, H, H), "hhhhhhhh|hhhhh.hh|hhhhhhhh|hhhhhhhh", "hhh.hhhh|hhhh...h|hhhh.hhh|hhhhhhhh", "hh.h...h|hh.....h|h...h.hh|hhhhhhhh", "h......h|h......h|h......h|hvvvvvvh", ".......h|h......h|h.......|.hhhhhh.", "........|h......h|........|..hhhh.."], top=[H] * 7 + [".hhhhhh."]),
 "hinata": dict(seed=(5, 21, 7, 3), base=[R(H, H, H, H), R(H, H, H, H), R(H, "hhshhshh", H, H), R(H, "hssssssh", H, H), R("hhhhhhhs", "hssssssh", "shhhhhhh", H), R("hhhhhhss", "hssssssh", "sshhhhhh", H), R("hhhhhhss", "ssssssss", "sshhhhhh", H), R("hhhhhsss", "ssssssss", "ssshhhhh", H)],
  over=["hh.hhhhh|.hhhhhh.|hhhhh.hh|hhhhhhhh", "hhhhh.hh|hhhh.hhh|hh.hhhhh|hh.hhhhh", "h.hhhhhh|.hh.hh.h|hhhhhh.h|hhhhh.hh", "hhh.hh.h|h..h...h|h.hh.hhh|h.hh.hhh", "h.hh..hh|h...h..h|hh..hh.h|hh.hh.hh", ".h.h...h|h......h|h...h.h.|hhh.hhh.", "...h...h|........|h...h...|.h.hh.h.", R(E, E, E, E)], top=["hh.hhhhh", H, "hhhhh.hh", H, H, H, "h.hhhhhh", ".hhhhhh."]),
 "shizu": dict(seed=(8, 17, 6, 2), base=[R(H, H, H, H), R(H, H, H, H), R(H, "hhhhhhhh", H, H), R(H, "hshhhhsh", H, H), R(H, "hssssssh", H, H), R("hhhhhhhs", "hssssssh", "shhhhhhh", H), R("hhhhhhhs", "hssssssh", "shhhhhhh", H), R("hhhhhhhs", "hssssssh", "shhhhhhh", H)],
  over=["hhhhhhhh|.hhhhhh.|hhhhhhhh|hhhhhhhh", "hhh.hhhh|hhhhhhhh|hhhh.hhh|hhhhhhhh", "hhhhhhhh|h.hh.hhh|hhhhhhhh|hh.hhhhh", "h.hhh.hh|h.h.h..h|hh.hhh.h|hhhhh.hh", "hhhh..hh|h......h|hh..hhhh|hhhhhhhh", "hh.h..hh|h......h|hh..h.hh|h.hhhh.h", "hh.h...h|h......h|h...h.hh|hhhhhhhh", "h..h...h|h......h|h...h..h|hh.hh.hh"], top=[H] * 7 + [".hhhhhh."], blush=True),
 "folgen": dict(seed=(6, 15, 9, 4), base=[R(H, H, H, H), R(H, "hhhhhhhh", H, H), R(H, "hssssssh", H, H), R("hhhhhhhs", "hssssssh", "shhhhhhh", H), R("hhhhhsss", "ssssssss", "ssshhhhh", H), R("hhhhhsss", "ssssssss", "ssshhhhh", H), R("hhhssshs", "ssssssss", "shssshhh", H), R("ssssssss", "ssssssss", "ssssssss", "ssssssss")],
  over=["hhhhhhhh|h.hhh.hh|hhhhhhhh|hhhhhhhh", "hhh.hhhh|hhh.hhh.|hhhh.hhh|hh.hhh.h", "h.hhh.hh|hh...h.h|hh.hhh.h|hhh.hhhh", "hh.h...h|h......h|h...h.hh|h.hh.hh.", "h......h|........|h......h|..h..h..", R(E, E, E, E), R(E, E, E, E), R(E, E, E, E)], top=["hhh.hhhh", H, "h.hhhhhh", H, "hhhhhh.h", H, H, "h.hhh.hh"]),
}

def paint_head(skin, style, iris_dark, iris_light, lash, shadow="#b1afc4"):
    """Clears the head of `skin` (a skin_kit.Skin with materials h and s) and paints one template on it."""
    t = HEADS[style]; a, b, c, d = t["seed"]; fb = lambda rows: ["".join(m if m in ".|" or m in skin.mats else "h" for m in r) for r in rows]
    skin.img.paste((0, 0, 0, 0), (0, 0, 64, 16)); soft = "h"
    skin.strip("head", fb(t["base"]), hair=soft, seed=a); skin.cap("head", "top", [H] * 8, seed=c); skin.cap("head", "bottom", ["ssssssss"] * 8)
    skin.strip("head", fb(t["over"]), over=True, hair=soft, seed=b, lift=1); skin.cap("head", "top", t["top"], over=True, seed=d, lift=0); skin.eyes(iris_dark, iris_light, lash, shadow=shadow)
    for x, y, m, l in t.get("extra", []):
        if m in skin.mats: skin.px("head", "front", x, y, (m, l))
    for x, y, m, l in t.get("extra_over", []):
        if m in skin.mats: skin.px("head", "front", x, y, (m, l), over=True)
    if t.get("blush"):
        r, g, bl = skin.mats["s"][2]; col = "#%02x%02x%02x" % (min(255, r + 6), int(g * .87), int(bl * .9)); skin.px("head", "front", 1, 6, col); skin.px("head", "front", 6, 6, col)
