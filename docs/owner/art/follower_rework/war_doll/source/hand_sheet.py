"""The hold, close: the navy wrap lies in the fist, the blade points forward as the item display turns every weapon today.   python3 -B hand_sheet.py ../renders/hand_closeup.png"""
import os, sys
sys.dont_write_bytecode = True; from doll import p, H
f = p.Follower(os.path.join(H, "look_after.json")); tiles = []
for label, yaw, pitch, mid in (("right side", 90, 5, (-.4, .9, .35)), ("front", 5, 12, (-.45, .9, .2)), ("from inside", -70, 15, (-.4, .9, .35))): v = p.View(480, 440, yaw, pitch, 1.3, mid); f.draw(v); tiles.append((label, v.image()))
p.sheet(tiles, 3, "Seraph Wing Halberd in her hand", "Hold taken from the item's display values; the game's first person was not checked.").save(sys.argv[1])
