"""Before above, after below, same scale and camera.   python3 -B look_sheet.py ../renders/look_before_after.png"""
import os, sys
sys.dont_write_bytecode = True; from doll import p, H
tiles = []; rot = p.sr.rot      # the mod's loader (GachaBodyParts.build) turns cubes the other way round x and z than Bedrock files and this tool: TODAY is drawn as the loader does it
for n, what in (("look_before", "TODAY"), ("look_after", "PROPOSAL")):
    p.sr.rot = (lambda r: rot((-r[0], r[1], -r[2]))) if what == "TODAY" else rot
    f = p.Follower(os.path.join(H, n + ".json"))
    for label, yaw, pitch, mid in (("front", 0, 5, (0, 1.42, 0)), ("three-quarter", -35, 12, (0, 1.42, .2)), ("right side", 90, 5, (0, 1.42, .3)), ("back", 180, 8, (0, 1.42, 0))):
        v = p.View(480, 500, yaw, pitch, 3.35, mid); f.draw(v); tiles.append((f"{what}, {label}", v.image()))
p.sheet(tiles, 4, "War-Doll Seraph, before and after", f"Proposal: {f.cubes} cubes on the skin, halberd {f.weapon_quads} quads. Today she holds a vanilla diamond sword (not drawn).").save(sys.argv[1])
