"""weapon.png: the sword alone from three sides, large, plus the hilt close up. Offline render. python3 -B sheet.py"""
import json, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
f = object.__new__(P.Follower); f.parts, f.cubes, f.pose, f.scale = [], 0, {}, 1; N = os.path.join(HERE, "dragonbane_templar_sword"); im = lambda e: P.Image.open(N + e + ".png").convert("RGBA")
turn = P.V([[0, 0, 1], [0, 1, 0], [-1, 0, 0]])                                                    # flat to the camera at yaw 0
f.mesh(N + ".txt", im(""), im("_glow"), 2.6, 0, lambda p: p, "body"); tiles = []
def shot(l, yaw, across, c, w=390, h=1180): v = P.View(w, h, yaw, 0, across, c); f.draw(v); return l, v.image()
a = [shot("flat side", 0, .92, (0, 1.3, 0)), shot("three-quarter", 40, .92, (0, 1.3, 0)), shot("edge on", 90, .92, (0, 1.3, 0)), shot("guard, eye and grip", 25, 1.0, (0, .62, 0), 780, 1180)]
W = sum(t[1].width for t in a); o = P.Image.new("RGB", (W, 1180 + 66), (18, 20, 28)); d = P.ImageDraw.Draw(o); x = 0
for l, i in a: o.paste(i, (x, 34)); d.text((x + 10, 42), l, (255, 255, 255), P.font(15)); x += i.width
d.text((12, 8), "Wyrmspine, greatsword of the Dragonbane Templar", (255, 205, 90), P.font(18)); d.text((12, 1180 + 41), f"OFFLINE RENDER, not a picture from the game.  {f.weapon_quads} quads (limit 1500), modelled in Blender (Python module).", (190, 196, 214), P.font(14)); o.save(os.path.join(HERE, "..", "weapon.png"))
