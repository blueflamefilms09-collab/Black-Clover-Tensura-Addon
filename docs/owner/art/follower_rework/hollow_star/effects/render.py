"""One sheet per effect -> ../fx_<name>.png. python3 -B render.py [name ...]. The shared tool as it is, with one change in memory: its ground haze is thinner,
because these areas are 24 blocks wide and the camera stands far away (at the tool's own setting the ground is gone in haze)."""
import os, sys, types
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, D); F = os.path.abspath(os.path.join(D, "..", "..", "_tool", "preview.py"))
src = open(F, encoding="utf8").read(); assert src.count("s / 60") == 1
P = types.ModuleType("preview"); P.__file__ = F; exec(compile(src.replace("s / 60", "s / 260"), F, "exec"), P.__dict__)
def closer():
    """three effects seen from nearer to her, so her size against them can be judged."""
    f = P.Follower(os.path.join(D, "..", "source", "after.json")); tiles = []
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for n, t, yaw, pitch, across, at in (("hollow_firmament", 40, -30, 7, 16, (0, 3.6, 0)), ("hollow_sun_pull", 50, 160, 5, 14, (.5, 3.6, 5)), ("galaxy_rain", 46, 165, 3, 17, (1.0, 5.6, 5))):
            e = P.load(os.path.join(D, n + ".py")); v = P.View(520, 440, yaw, pitch, across, at, scene); f.draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); tiles.append((f"{n.replace('_', ' ')}, tick {t}, {name}", v.image()))
    P.sheet(tiles, 3, "Three of the effects from closer to her", "The Orbit Ring Ward has its own sheet at this distance.").save(os.path.join(D, "..", "fx_closer.png"))
for n in sys.argv[1:] or ("orbit_ring_ward", "hollow_firmament", "hollow_sun_pull", "galaxy_rain", "closer"):
    if n == "closer": closer()
    else: P.effect(os.path.join(D, n + ".py"), os.path.join(D, "..", "source", "after.json")).save(os.path.join(D, "..", f"fx_{n}.png"))
    print("wrote", n, flush=True)
