"""Her beside Miren and the finished followers, same scale: as they look and as black shapes. Reads the other folders, changes nothing. Run: python3 -B compare.py"""
from posed import *
from PIL import Image
A = P.ASSETS; W = os.path.join(HERE, "..", ".."); tiles, shapes = [], []
m = P.Follower(os.path.join(HERE, "after.json")); m.parts = []; g = lambda s: os.path.join(A, *s.split("/"))
for n, q in m.geo(g("geo/entity/summon_miren_new.geo.json"), Image.open(g("textures/entity/summon_miren_new.png")).convert("RGBA"), None): m.add(n, *q)
m.pose = {}; who = [("Miren", m), ("Ember Archmage", Posed())] + [(n, P.Follower(os.path.join(W, *p.split("/")))) for n, p in (("Crimson Sovereign", "crimson_sovereign/source/after.json"), ("Cinder Sage", "cinder_sage/source/after.json"), ("Hollow Star", "hollow_star/source/after.json"), ("Moonblade", "moonblade/after.json"))]
for name, f in who:
    v = P.View(380, 470, -30, 8, 3.3, (.05, 1.45, 0)); f.draw(v); tiles.append((name, v.image()))
    v = P.View(380, 470, 0, 4, 3.3, (0, 1.45, 0)); f.draw(v); a = np.isfinite(v.z); v.rgb = np.where(a[..., None], 14., 168.) * np.ones(3); shapes.append((name + ", front, shape only", v.image()))
P.sheet(tiles + shapes, len(who), "Side by side at one scale: is her outline her own?", "The other looks are proposals of other jobs, as they were when this was drawn; Miren is the mod's own model.").save(os.path.join(HERE, "..", "look_compare.png"))
