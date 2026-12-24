"""The shared preview tool plus one thing it lacks: a shield is strapped in FRONT of the fist, so its mesh is moved SHIFT blocks along its own face.   Same arguments as _tool/preview.py."""
import os, runpy, sys
sys.dont_write_bytecode = True
TOOL = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_tool"); sys.path.insert(0, TOOL)
import preview as P
SHIFT = .30; _mesh = P.Follower.mesh
def mesh(self, path, tex, glow, length, grip, place, hand): _mesh(self, path, tex, glow, length, grip, (lambda q: place(q + (0, 0, SHIFT))) if "bulwark" in path else place, hand)
P.Follower.mesh = mesh
if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "look": V = P.View; P.View = lambda w, h, yaw, pitch, across, c, *r: V(w, h, yaw, pitch, across * float(os.environ.get("ZOOM", 1.12)), c, *r)     # the tool frames the T-pose, not the arm with the shield
    im = P.look(a[1]) if a[0] == "look" else P.effect(a[1], a[3]); im.save(a[2]); print("wrote", a[2], im.size)
