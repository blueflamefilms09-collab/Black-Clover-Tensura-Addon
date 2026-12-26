"""Icons redrawn to match the followers' finished looks (Stonehide, Last Bulwark, Veil Empress, Moonblade). It runs each card's make_icons.py with the headgear and eyes changed and saves here;
the approved icons are not touched. usage: python3 redraw.py"""
import importlib.util, os, sys; sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ICONS = os.path.dirname(HERE); sys.path.insert(0, os.path.join(ICONS, "_kit"))
import icon_kit as kit
from PIL import Image, ImageDraw


def load(card, swaps):                                    # the card's own script with exact text swaps; a swap that no longer fits stops the run
    path = os.path.join(ICONS, card, "make_icons.py"); s = open(path).read()
    for a, b in swaps: assert a in s, (card, a); s = s.replace(a, b)
    m = importlib.util.module_from_spec(importlib.util.spec_from_loader(card, None)); m.__file__ = path; sys.path.insert(0, os.path.dirname(path)); exec(compile(s, path, "exec"), m.__dict__); return m


# Stonehide: dark brown hair, red headband, black patch over his right eye, green eye, no scar
STONE = [('hair=(104, 62, 40)', 'hair=(84, 48, 36)'), ('eye=(176, 78, 12)', 'eye=(44, 132, 62)'), ('"x": (140, 50, 40)', '"x": (140, 50, 40), "N": (178, 58, 46), "n": (116, 24, 26), "q": (20, 16, 20)'),
         ('"HHDHHDHHDHD"]', '"NNNNNNNNNnn"]'),
         ('["HbbbbSbbbbD", "HSSWBSSWBxD", "kkkkSSSSxsD"', '["HqqqqSbbbbD", "qqqqqSSWBsD", "kqqkSSSSSsD"'), ('["HbbbSSSbbbD", "HSSWBSSWBxD", "kkkkSSSSxsD"', '["HqqqqSSbbbD", "qqqqqSSWBsD", "kqqkSSSSSsD"'),
         ('"HHHDHHDHHHHD", "HDSDSSSSDSDD", "HbbbbSSbbbbD", "HSWBSSSSBWsD", "HSWBSSSSBWsD"]', '"NNNNNNNNNNNn", "nnnnnnnnnnnn", "HqqqqSSbbbbD", "qqqqqSSSBWsD", "HqqqqSSSBWsD"]')]
# Last Bulwark: red plume, gold brow band with the cyan stone in the middle
BULWARK = [('px(lay, [".lTt.", "llTTt", ".lTt."], X + 4, Y - 1, {"l": lit(GOLD, .6), "T": GOLD, "t": dim(GOLD, .35)})',
            'px(lay, [".RRRr.", "RRRRRr", "rRRRr."], X + 3, Y - 2, {"R": CRIM, "r": DEEP}); px(lay, ["llTTCCTTtt"], X + 1, Y + 4, {"l": lit(GOLD, .6), "T": GOLD, "t": dim(GOLD, .35), "C": CYAN}, False)'),
           ('px(lay, [".C", "CC", "C."], X + 7, Y + 2, {"C": CYAN}, False); ', '')]
# Veil Empress: tall gold crown with the pink stone
VEIL = [('CROWN = ["l..l..l", "V.lWV.v", "VVVRVvv"]', 'CROWN = ["..o.o..", "o.G.G.g", "GoGrGgg"]'), ('"G": GOLD, "g": dim(GOLD, .3)}', '"G": GOLD, "g": dim(GOLD, .3), "o": lit(GOLD, .55)}'),
        ('cr = ["l..l..l", "VVVRVvv"]', 'cr = ["o..o..o", "GGGRGgg"]'), ('{**C, "R": (222, 28, 84)', '{**C, "l": lit(GOLD, .6), "V": GOLD, "v": dim(GOLD, .35), "W": lit(GOLD, .75), "R": (222, 28, 84)')]
MOON = [("(112, 60, 226)", "(58, 128, 214)")]                    # Moonblade: blue eyes
REDRAW = [("stonehide", STONE, ["monolith_stance", "canyon_heart"]), ("last_bulwark", BULWARK, ["bulwark_gate_slam", "bulwark_bannerfall", "bulwark_rubble_quake", "bulwark_sigil_wall"]),
          ("veil_empress", VEIL, ["veil_empress_of_petals", "veil_mirror_lake_court", "veil_moonlit_empress", "veil_veil_step"]), ("moonblade", MOON, ["eclipse_step", "phase_dancer"])]
if __name__ == "__main__":
    out = []
    for card, swaps, ids in REDRAW:
        m = load(card, swaps)
        for sid, name, kind, line, fn in m.ICONS:
            if sid not in ids: continue
            fr = kit.save(os.path.join(HERE, card), sid, kind, fn); old = Image.open(os.path.join(ICONS, card, sid + ".png")).convert("RGB"); out.append((name, [old.crop((0, 32 * i, 32, 32 * i + 32)) for i in range(old.height // 32)], fr))
    def page(f):
        s = Image.new("RGB", (4 * 420 + 12, 3 * 262 + 34), (20, 22, 32)); d = ImageDraw.Draw(s); d.text((14, 8), "Left: the icon you saw.   Right: redrawn to match the finished look.", font=kit.font(17), fill=kit.GOLD)
        for i, (name, a, b) in enumerate(out):
            x, y = 12 + i % 4 * 420, 36 + i // 4 * 262; d.text((x, y), name, font=kit.font(16), fill=(255, 255, 255))
            for k, q in enumerate((a, b)): s.paste(q[f % len(q)].resize((192, 192), 0), (x + k * 200, y + 24))
        return s
    pages = [page(f) for f in range(16)]; pages[7].save(os.path.join(HERE, "redraw.png"), optimize=True); pages[0].save(os.path.join(HERE, "redraw.gif"), save_all=True, append_images=pages[1:], duration=150, loop=0)
