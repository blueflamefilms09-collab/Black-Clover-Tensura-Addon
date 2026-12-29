"""python3 -B render.py [gif] -> ../fx_path_of_totality.png, ../fx_path_of_totality.gif, and the quad check from 24 sides at half ticks (limit 300)"""
import math, os, sys
sys.dont_write_bytecode = True; D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "..", "_tool")); import preview as p
E = os.path.join(D, "path_of_totality.py"); S = os.path.join(D, "..", "source", "after.json"); e = p.load(E)
peak = max((p.build(e, t / 2, p.V(e.CENTER) + 14 * p.unit((math.sin(a), h, math.cos(a)))).count(), t / 2) for t in range(2 * e.DURATION + 1) for h in (.05, .4, 1) for a in [k * math.tau / 8 for k in range(8)]); print("peak quads, tick:", peak); assert peak[0] <= 300
if "gif" not in sys.argv: p.effect(E, S).save(os.path.join(D, "..", "fx_path_of_totality.png")); sys.exit()
f = p.Follower(S); F = []
for t in range(0, e.DURATION + 1, 2): v = p.View(560, 440, e.YAW, 12, e.SIZE, e.CENTER, p.DUSK); f.draw(v, e.pose(t)); p.build(e, t, v.eye).draw(v); im = v.image(); p.ImageDraw.Draw(im).text((8, 420), "OFFLINE RENDER, not a picture from the game", (200, 205, 220), p.font(12)); F.append(im)
pal = F[21].quantize(255); F = [i.quantize(palette=pal, dither=0) for i in F]; F[0].save(os.path.join(D, "..", "fx_path_of_totality.gif"), save_all=True, append_images=F[1:], duration=[100] * (len(F) - 1) + [600], loop=0)
