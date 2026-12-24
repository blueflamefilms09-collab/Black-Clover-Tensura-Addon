"""BEFORE (the file the game draws today) and AFTER (../models): front, edge-on, close-ups, in the hand of a player figure (dark and daylight), the hand on the grip, and next to the Genesis Demon-Slayer -> ../renders. Offline, not the game."""
import os, sys
import numpy as np
import audit as A                       # this folder's (it puts the katana folder on the path and teaches the viewer the void layer)
import view as V

IDS = ("severing_greatsword", "thundercleave", "demon_destroyer_sword")
R, SKIN = os.path.join(A.OUT, "renders"), os.path.join(V.ROOT, "npc_skin_guide/examples/asta.png")


NOTE = "OFFLINE RENDER, not in-game"
GEN = "demon_slayer_sword"


def stamp(im, text):
    """The label bar, with the not-in-game note on the picture itself."""
    return V.label(im, text, NOTE)


def pair(i):
    n = os.path.join(A.OUT, "models", i); f, sk = A.files(i)
    return (A.load(f), sk, "BEFORE (in the mod today)"), (A.load(n + ".txt"), n, "AFTER (preview)")


def hand(m, skin, i, w, h, yaw, arm=38, bg=V.DARK, fov=30, dist=6.4, bright=.85):
    tg = np.array((.15, 1.15, -1.0) if 40 < abs(yaw) < 130 else (.2, 1.2, -.35)); y, p = np.radians(yaw), np.radians(6)
    s = V.Scene(w, h, tg + dist * np.array([np.sin(y) * np.cos(p), np.sin(p), -np.cos(y) * np.cos(p)]), tg, fov, bg)
    f = V.figure(s, SKIN, arm=arm, bright=bright); V.put(s, m, skin, V.in_hand(m, A.disp(i), f), bright=bright)
    return s.image()


def grip_close(m, skin, i, w, h, yaw, bg=V.BG):
    """The hand on the grip: the camera looks at the mesh's grip point."""
    s = V.Scene(8, 8, (0, 1, -3), (0, 1, 0)); X = V.in_hand(m, A.disp(i), V.figure(s, SKIN, arm=38)); tg = X(np.array([V.grip_of(m)]), False)[0]
    y, p = np.radians(yaw), np.radians(10)
    s = V.Scene(w, h, tg + 2.2 * np.array([np.sin(y) * np.cos(p), np.sin(p), -np.cos(y) * np.cos(p)]), tg, 32, bg); V.figure(s, SKIN, arm=38); V.put(s, m, skin, X)
    return s.image()


def quarter(m, skin, i, w, h, y, span, bg=V.DARK, bright=1.0):
    """A three-quarter close-up round height y (share of the length)."""
    ly, P, _, _ = m["quads"]; b = P[ly == 0].reshape(-1, 3); y0, y1 = b[:, 1].min(), b[:, 1].max(); k = m["place"][3] * A.scale(i); c = np.array([0, y0 + y * (y1 - y0), 0])
    a = np.radians(28); T = np.array([[np.cos(a), np.sin(a), 0], [-np.sin(a), np.cos(a), 0], [0, 0, 1]])
    s = V.Scene(w, h, (1.6, .5, 2.4), (0, 0, 0), 2 * np.degrees(np.arctan(span / 2 / 2.93)), bg)
    V.put(s, m, skin, lambda p, d: p @ T.T if d else ((p - c) * k) @ T.T, bright=bright)
    return s.image()


def sheet(i):
    b, a = pair(i); W = 1240; rows = []; sc = A.scale(i)
    for m, sk, t in (b, a): rows.append([stamp(A.side(m, sk, sc, W, 390, 3.55), "%s  %s: front, daylight" % (t, i))])
    for m, sk, t in (b, a): rows.append([stamp(A.side(m, sk, sc, W, 150, 3.4, edge_on=True, bg=V.DARK), t + ": seen on the edge, dark")])
    for m, sk, t in (b, a): rows.append([stamp(quarter(m, sk, i, 411, 340, f, sp), t + ": " + n) for f, sp, n in ((.13, .85, "hilt"), (.33, .85, "guard"), (.80, 1.0, "blade"))])
    for m, sk, t in (b, a): rows.append([stamp(hand(m, sk, i, 411, 380, y), t + ": " + n) for y, n in ((-28, "front"), (80, "side"), (152, "back"))])
    for m, sk, t in (b, a): rows.append([stamp(hand(m, sk, i, 411, 380, y, bg=V.BG, bright=1.0), t + ": daylight, " + n) for y, n in ((-28, "front"), (80, "side"), (152, "back"))])
    rows.append([stamp(grip_close(m, sk, i, 308, 300, y), t.split()[0] + ": hand on the grip, " + n) for m, sk, t in (b, a) for y, n in ((95, "side"), (-28, "front"))])
    V.grid(rows).save(os.path.join(R, i + "_before_after.png"), optimize=True)


if __name__ == "__main__":
    for i in sys.argv[1:] or IDS: sheet(i)
    f, sk = A.files(GEN); g = A.load(f); rows = []                              # the bar, all at one scale
    for bg in (V.BG, V.DARK):
        for i, m, k, t in [(GEN, g, sk, "THE BAR: Genesis Demon-Slayer (in the mod today; its moving light is not drawn here)")] + [(i, *pair(i)[1][:2], "AFTER (preview) " + i) for i in IDS]:
            rows.append([stamp(A.side(m, k, A.scale(i), 860, 330, 3.4, bg=bg), t), stamp(hand(m, k, i, 380, 330, 80, bg=bg), "in hand, same scale")])
    V.grid([[V.grid(rows[:4]), V.grid(rows[4:])]]).save(os.path.join(R, "next_to_genesis.png"), optimize=True)
    rows = []
    for i in IDS:
        for m, sk, t in pair(i): rows.append([stamp(A.side(m, sk, A.scale(i), 860, 260, 3.55, bg=V.DARK), t + "  " + i), stamp(hand(m, sk, i, 260, 260, -28), "in hand"), stamp(hand(m, sk, i, 260, 260, 80, bg=V.BG, bright=1.0), "in hand, daylight")])
    V.grid(rows).save(os.path.join(R, "overview.png"), optimize=True)
