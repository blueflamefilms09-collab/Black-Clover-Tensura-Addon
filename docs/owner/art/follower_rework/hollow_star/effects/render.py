"""One sheet per effect -> ../fx_<name>.png. python3 -B render.py [name ...]. The shared tool as it is, with one change in memory: its ground haze is thinner,
because these areas are 24 blocks wide and the camera stands far away (at the tool's own setting the ground is gone in haze)."""
import os, sys, types
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, D); F = os.path.abspath(os.path.join(D, "..", "..", "_tool", "preview.py"))
src = open(F, encoding="utf8").read(); assert src.count("s / 60") == 1
P = types.ModuleType("preview"); P.__file__ = F; exec(compile(src.replace("s / 60", "s / 260"), F, "exec"), P.__dict__)
for n in sys.argv[1:] or ("orbit_ring_ward", "hollow_firmament", "hollow_sun_pull", "galaxy_rain"): P.effect(os.path.join(D, n + ".py"), os.path.join(D, "..", "source", "after.json")).save(os.path.join(D, "..", f"fx_{n}.png")); print("wrote", n, flush=True)
