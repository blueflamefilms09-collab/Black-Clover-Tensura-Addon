"""The effect sheets, drawn with the shared tool; each moment has its own camera (VIEWS), plus one closer picture where CLOSE names it. Checks the quads of every tick from 16 sides. Run: python3 -B render_effects.py [name ...]"""
import inspect
from posed import *
STEP = int(os.environ.get('STEP', 1))                         # STEP=4: a rough count while designing
exec(inspect.getsource(P.View).replace('s / 60', 's / 300'), P.__dict__)      # only the picture: less haze, the big effects are seen from far
LIMIT = {"cinder_ward": 160, "caldera_throne": 300, "great_phoenix_dive": 300}; f = Posed()
for name in sys.argv[1:] or LIMIT:
    e = P.load(os.path.join(HERE, "..", "effects", name + ".py")); far = e.SIZE * 1.2; hide = getattr(e, "HIDE", lambda t: ()); tiles = []
    peak = max((P.build(e, t, P.V(e.CENTER) + far * P.unit((math.sin(a * .3927), .35, math.cos(a * .3927)))).count(), t) for t in range(0, e.DURATION + 1, STEP) for a in range(0, 16, STEP)); print(name, peak); assert peak[0] <= LIMIT[name] or STEP > 1
    for scene, S in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t, view, extra in [(t, e.VIEWS[t], "") for t in e.MOMENTS] + [(t, view, ", closer") for t, view in getattr(e, "CLOSE", {}).items()]:
            v = P.View(620, 480, *view, S); f.draw(v, e.pose(t), hide=hide(t)); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {scene}{extra}", v.image()))
    P.sheet(tiles, len(tiles) // 2, e.__doc__, f"Peak {peak[0]} quads at tick {peak[1]} (budget {LIMIT[name]}).").save(os.path.join(os.environ.get("OUT", os.path.join(HERE, "..")), f"effect_{name}.png"))
