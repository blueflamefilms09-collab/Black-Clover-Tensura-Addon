"""The effect sheets, drawn with the shared tool; one camera per moment where an effect names VIEWS. Checks the quads of every tick from 16 sides. Run: python3 -B render_effects.py [name ...]"""
import inspect, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
STEP = int(os.environ.get('STEP', 1))                         # STEP=4: a rough count while designing
exec(inspect.getsource(P.View).replace('s / 60', 's / 300'), P.__dict__)      # only the picture: less haze, the big effects are seen from far
LIMIT = {"cinder_ward": 160, "caldera_throne": 300, "great_phoenix_dive": 300}; ALL = list(LIMIT); f = P.Follower(os.path.join(HERE, "after.json"))
for name in sys.argv[1:] or ALL:
    e = P.load(os.path.join(HERE, "..", "effects", name + ".py")); far = e.SIZE * 1.2; peak = max((P.build(e, t, P.V(e.CENTER) + far * P.unit((math.sin(a * .3927), .35, math.cos(a * .3927)))).count(), t) for t in range(0, e.DURATION + 1, STEP) for a in range(0, 16, STEP)); assert peak[0] <= LIMIT[name], (name, peak); tiles = []
    for scene, S in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t in e.MOMENTS: yaw, pitch, size, c = getattr(e, "VIEWS", {}).get(t, (e.YAW, 13, e.SIZE, e.CENTER)); v = P.View(620, 480, yaw, pitch, size, c, S); f.draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {scene}", v.image()))
    P.sheet(tiles, 3, e.__doc__, f"Peak {peak[0]} quads at tick {peak[1]} (budget {LIMIT[name]}).").save(os.path.join(HERE, "..", f"effect_{name}.png")); print(name, peak)
