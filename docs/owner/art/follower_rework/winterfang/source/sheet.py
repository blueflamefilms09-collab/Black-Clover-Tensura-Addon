"""The shared tool (../../_tool/preview.py) with what this follower needs on top: close-ups, a swing test, an effect file's at(t) (the follower moves), FOES (grey stand-in figures at (x, z), so a hit has something to hit).
  sheet.py look a.json out.png | effect e.py out.png a.json | close a.json out.png | swing a.json out.png | shapes out.png a.json b.json | pair top.png bottom.png out.png"""
import math, os, sys
sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_tool"))
import numpy as np, preview as P

GLOW = .3                                                      # the shared tool adds a weapon's glow layer at full strength, which drowns the blade; one lower strength for every sheet here, before and after alike
HAND = (0, -.075, .105)                                        # from the tool's hand to the place where the game hangs a held item: 10/16 below the shoulder joint and 2/16 forward
HOLD = {"arm_r": (126, 9), "arm_l": (117, 9)}                  # the big fangs (rimefang): the grip through the middle of each fist; the blade's angle from straight up along the arm, and how far its point goes outward. The left one is the right one mirrored
def fist(hand):
    a, o = map(math.radians, HOLD[hand]); tip, edge = P.V(0, math.cos(a), math.sin(a)), P.V(0, -math.sin(a), math.cos(a)); M = np.stack([-edge, tip, np.cross(-edge, tip)], 1); c, s = math.cos(o), math.sin(o)
    M = np.array([[c, 0, -s], [0, 1, 0], [s, 0, c]]) @ M; return lambda p: (p @ M.T + (-6 / 16, 13.4 / 16, 0)) * ((1, 1, 1) if hand == "arm_r" else (-1, 1, 1))
mesh = P.Follower.mesh; P.Follower.mesh = lambda self, path, tex, glow, length, grip, place, hand: mesh(self, path, tex, glow, length, grip, fist(hand) if path.endswith("rimefang.txt") else lambda p: place(p) + HAND, hand)
def follower(spec):
    f = P.Follower(spec); f.parts = [(n, p, u, np.concatenate([t[..., :3], t[..., 3:] * GLOW], -1) if m == "add" else t, m) for n, p, u, t, m in f.parts]; return f
NOTE = f"Dagger glow drawn at {GLOW:.0%}, so that the blade can be read."

def close(spec):
    f = follower(spec); tiles = []
    for label, yaw, pitch, c, size in (("face", 0, 3, (0, 1.7, 0), 1.15), ("face, three-quarter", 40, 8, (0, 1.68, 0), 1.3), ("right shoulder", 62, 8, (-.3, 1.3, 0), 1.3), ("right fist on the wrapped grip", 80, 18, (-.42, .84, .42), .75), ("from his left", -50, 10, (0, 1.2, 0), 2.1), ("mane and tail", 150, 14, (0, 1.05, -.4), 2.3), ("ears and mane from behind", 180, 20, (0, 1.7, 0), 1.5), ("left fist on the wrapped grip", -80, 18, (.42, .84, .32), .75)):
        v = P.View(390, 460, yaw, pitch, size, c); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 4, f.name + ": close", NOTE)
def look(spec):                                                # P.look, but one fixed scale, so before and after can be compared
    f = follower(spec); tiles = []
    for label, yaw, pitch in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)): v = P.View(390, 520, yaw, pitch, 2.5, (0, 1.12, -.14)); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 4, f.name, f"{f.cubes} cubes on top of the skin, weapon {f.weapon_quads} quads each. {NOTE}")
def silhouette(specs):
    tiles = []
    for s in specs:
        real = P.Follower.mesh; P.Follower.mesh = lambda *q: None; f = P.Follower(s); P.Follower.mesh = real
        for label, yaw in (("front", 0), ("three-quarter", 35), ("back", 180)): v = P.View(300, 400, yaw, 5, 2.35, (0, 1.12, -.12)); v.rgb[:] = 225.; f.draw(v); v.rgb[np.isfinite(v.z)] = 12.; tiles.append((f.name.split(": ")[-1] + ", " + label, v.image()))
    return P.sheet(tiles, 6, "Black shapes, same scale and pose: Winterfang and Fenrir, both proposals", "Weapons are left out, so only the bodies are compared.")
def swing(spec):
    f = follower(spec); tiles = []
    for name, k in (("right arm and left leg 45 forward", 1), ("the other way", -1)):
        for yaw in (30, 90, 150):
            v = P.View(390, 460, yaw, 10, 2.9, (0, 1.05, 0)); f.draw(v, {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}); tiles.append((name, v.image()))
    return P.sheet(tiles, 3, "Clipping test at 45 degree swings", "Walking pose of the game's player model, far end of the swing.")
def foe(v, x, z):
    for (cx, cy, cz), h, c in (((0, 1.65, 0), (.25, .25, .25), 104), ((0, 1.12, 0), (.25, .37, .13), 84), ((-.36, 1.12, 0), (.11, .37, .12), 72), ((.36, 1.12, 0), (.11, .37, .12), 72), ((-.13, .37, 0), (.11, .37, .12), 64), ((.13, .37, 0), (.11, .37, .12), 64)):
        for i in range(3):
            for s in (1, -1):
                n = np.eye(3)[i] * s; a, b = np.eye(3)[(i + 1) % 3] * h[(i + 1) % 3], np.eye(3)[(i + 2) % 3] * h[(i + 2) % 3]; m = np.array((cx + x, cy, cz + z)) + n * h[i]; q = np.array([m - a - b, m + a - b, m + a + b, m - a + b])
                v.quad(q, None, None, (.55 + .45 * max(0, n @ P.SUN)) * v.light, colors=np.tile(np.array((c * .95, c, c * 1.1, 255.)), (4, 1)))
def peak(e): return max((P.build(e, t, 15 * P.unit((math.sin(a), h, math.cos(a)))).count(), t) for t in range(e.DURATION + 1) for a in [math.tau * k / 6 for k in range(6)] for h in (.12, .7))
def effect(path, spec):                                        # P.effect with the follower's own movement, foes, an optional view from above, and the peak of 12 sides (the number in DESIGN.md)
    e, f, tiles = P.load(path), follower(spec), []; top, near = getattr(e, "ABOVE", None), getattr(e, "CLOSE", None); q, when = peak(e); assert q <= 300, "over the signature budget"
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t, pitch in [(t, 12) for t in e.MOMENTS] + ([(top, 62)] if top else []) + ([(near[0], 9)] if near else []):
            c = getattr(e, "CENTER", (0, 1.4, 0)); v = P.View(520, 440, getattr(e, "YAW", -30), pitch, getattr(e, "SIZE", 5) * (.8 if pitch > 12 else 1) if pitch != 9 else 7.6, (0, .5, e.L + .4) if pitch > 12 else c if pitch != 9 else near[1], scene); o = np.array(e.at(t) if hasattr(e, "at") else (0, 0, 0), float)
            for p in getattr(e, "FOES", ()): foe(v, *p)
            eye = v.eye; v.eye = eye - o; f.draw(v, e.pose(t)); v.eye = eye; P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {'from above, ' if pitch > 12 else 'one wolf close, ' if pitch == 9 else ''}{name}", v.image()))
    return P.sheet(tiles, len(tiles) // 2, e.__doc__.strip().split("\n")[0], f"Peak {q} quads at tick {when}, counted from 12 sides on every tick; budget 300, wall {P.MAX_QUADS}. Grey figures are stand-in foes.")

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "effect": im = effect(a[1], a[3]); out = a[2]
    elif a[0] == "pair": x, y = P.Image.open(a[1]), P.Image.open(a[2]); im = P.Image.new("RGB", (max(x.width, y.width), x.height + y.height)); im.paste(x, (0, 0)); im.paste(y, (0, x.height)); out = a[3]
    elif a[0] == "shapes": im = silhouette(a[2:]); out = a[1]
    else: im = {"look": look, "close": close, "swing": swing}[a[0]](a[1]); out = a[2]
    im.save(out); print("wrote", out)
