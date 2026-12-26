"""Three idle phases from two sides and the phoenix at four points of its circle, from the moves in posed.idle(). Run: python3 -B motion.py"""
from posed import *
f = Posed(); tiles = []
def shot(label, yaw, pitch, across, c, moves): v = P.View(460, 460, yaw, pitch, across, c); f.draw(v, moves=moves); tiles.append((label, v.image()))
for t in (8, 28, 47):
    m = [q for q in idle(t) if q[0] != "fledgling"]; shot(f"idle, tick {t}, front (bird held at her left)", -25, 8, 3.2, (.2, 1.5, 0), m)
shot("tick 0: at her left", 20, 26, 3.4, (0, 1.4, 0), idle(0))
for t in (8, 28, 47): shot(f"idle, tick {t}, from behind", 160, 8, 3.2, (.15, 1.5, 0), [q for q in idle(t) if q[0] != "fledgling"])
for t, n in ((60, "tick 60: in front, above her eyes"), (120, "tick 120: at her right"), (180, "tick 180: behind her")): shot(n, 20, 26, 3.4, (0, 1.4, 0), idle(t))
tiles = tiles[:3] + tiles[4:7] + [tiles[3]] + tiles[7:]; h = Image = __import__("PIL.Image", fromlist=["Image"])
a, b = P.sheet(tiles[:6], 3, "Ember Archmage: idle motion in three phases, hair, crown, wings, train", "Moves computed by posed.idle(), not a clip from the game."), P.sheet(tiles[6:], 4, "The phoenix on its circle: 240 ticks for one round, nose forward", "It climbs 6 pixels where it passes in front of her.")
o = h.new("RGB", (max(a.width, b.width), a.height + b.height), (18, 20, 28)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(HERE, "..", "look_motion.png"))
