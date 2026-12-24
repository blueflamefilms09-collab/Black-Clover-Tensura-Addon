"""Offline pictures of the rune option beside the approved staff, through the approved staff's own renderer (../wavecaller_staff/render_staff.py).
Run after add_runes.py:  python -B render.py [compare] [hand] [gif]     NOT the game."""
import math, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
APPROVED = os.path.abspath(os.path.join(HERE, "..", "wavecaller_staff"))
sys.path.insert(0, APPROVED)
import render_staff as S  # noqa: E402


def use(folder):
    S.HERE = folder
    S.TEX.update(skin=os.path.join(folder, "staff_skin.png"), glow=os.path.join(folder, "staff_skin_glow.png"))


def alone(folder, yaw, size=(300, 900), cy=1.24, o=2.75, pitch=0, t=6.0):
    use(folder); a, p = math.radians(yaw), math.radians(pitch)
    return S.shot(S.upright(1, t), (6 * math.sin(a) * math.cos(p), cy + 6 * math.sin(p), 6 * math.cos(a) * math.cos(p)), (0, cy, 0), size, ortho=o)


def figure(yaw, target=(0, 1.25, 0), o=2.9, size=(470, 700)):
    use(HERE); a = math.radians(yaw)
    q = S.held(1, S.TODAY["thirdperson_righthand"], {"right_arm": (-18, 0, 3), "left_arm": (0, 0, -3)}, 6)
    return S.shot(q, (target[0] + 6 * math.sin(a), target[1] + .6, target[2] - 6 * math.cos(a)), target, size, ortho=o)


def save_gif(fr):
    """One palette for all frames and no dithering keeps the file under 4 MB."""
    pal = S.Image.new("RGB", (fr[0].width * 4, fr[0].height))
    for i in range(4): pal.paste(fr[i * len(fr) // 4], (i * fr[0].width, 0))
    pal = pal.quantize(256, S.Image.Quantize.MAXCOVERAGE)
    fr = [f.quantize(palette=pal, dither=S.Image.Dither.NONE) for f in fr]
    fr[0].save(os.path.join(HERE, "moving.gif"), save_all=True, append_images=fr[1:], duration=150, loop=0, optimize=True)


want = sys.argv[1:] or ["compare", "hand", "gif"]
if "compare" in want:
    head = dict(size=(560, 900), cy=1.78, o=1.55, pitch=10)
    tiles = [(who + " " + view, alone(f, y, **k)) for view, y, k in (("front", 0, {}), ("3/4", 38, {"pitch": 12}), ("head", 25, head)) for who, f in (("APPROVED", APPROVED), ("RUNES", HERE))]
    S.HERE = HERE; S.sheet("compare", tiles, "Same staff, same scale, same moment. The only change: nine water runes climbing the pole.")
if "hand" in want:
    q = [("front", figure(0)), ("3/4", figure(40)), ("side", figure(90, (0, 1.25, -.5), size=(700, 700))), ("hand and pole, side close-up", figure(90, (0, .98, -.3), 1.6, (900, 700)))]
    S.sheet("in_hand", q, "The rune option in the Adept's right hand, today's hold (the original item's own display values).")
if "gif" in want:
    fr = [alone(HERE, 28, (300, 800), 1.24, 2.62, 8, t * 3).convert("RGB") for t in range(60)]      # 180 ticks: one full turn of the runes, two of the current
    save_gif(fr)
