"""The worn forms and weapons of the wind spirit, modelled in Blender (bpy, through tools/blender/bl_lib.py): lofted and cut plates with small chamfers, one flat pixel island for each face, light baked by Cycles,
coloured pixel by pixel in small ramps. Units: 1/16 block; front +z, up +y, the left side of the wearer is +x. Weapons: grip at the origin, along +z.
python -B forge.py <out>   writes <model>.txt, the sheet and wind_forms.blend"""
import sys, math, numpy as np
sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import bl_lib as bl, spell_lib as sl
import bpy, bmesh
from bl_lib import loft, plate, obj
from mathutils import Vector as V, Euler
from spell_lib import model, bone, box, B
OUT, K, SIZE = sys.argv[1], 2, 1024
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
sl.R.update({k: ramp(c) for k, c in {
    'leaf': '0A2A18 1A5228 3A8A36 74C048 B4E674', 'black': '08070C 121018 1E1B26 2C2836 3E394A', 'coat': '14131C 201E2C 2E2B3E 403C54 565070', 'skn': '8E5E42 B98260 DBA57E F0C4A0 FBDcc0', 'soil': '2A190E 442A18 63401F 855A2E A87A44', 'turf': '1C3E12 2F611C 49862A 6CAE3E 96D25A',
    # Zephyr: deep leaf plates, pale edges
    'zdeep': '04160E 0B2C1B 154A28 24703A 3F9A46 78C65A', 'zmid': '0E3A1E 1E6430 389240 66BC4C A2DE6E D6F6A0', 'zpale': '1F4A24 4A8038 86B850 BFE27C E8FBB4 FFFFE6', 'zink': '020A08 06180F 0C281A 164028 24603A',
    # Boreas: teal steel in the shadow, white only on the rims
    'bdeep': '050F16 0C2731 194653 28687A 3F8E9A 74B8BA', 'bsteel': '0C1218 1A2731 2E424E 496270 6F8A95 A4BCC0', 'brim': '223C46 456A74 7FA2A6 BAD6D4 F4FFFC', 'bink': '02070B 061118 0B1C26 122C38 1D4250', 'fur': '34484F 5E777C 90A8AA C2D4D2 ECF6F2',
    # Euros, our own look: the autumn storm out of the east. Bronze and rust, straw on the edges, moss black under it
    'ebron': '0D0903 261A08 47310F 70501C 9C7734 CBA864', 'erust': '1E0903 471906 7A300C B25218 DE8430 FFC27A', 'estraw': '4A3812 86692A BE9F4C E6D088 FFF6CE FFFFEE', 'ecop': '3E1C06 7A3E10 AE6820 D69444 F0C67C FFEBBE', 'emoss': '040804 0B150B 162816 263E22 3C5A32 5E8048',
    # Notos, our own look: the thunderhead of late summer. Plum grey, ivory rims, jade where the wind shows through
    # Yuno's things made of white wind: the hawk, the bow, the ark, the swords
    'wwhite': '4C6456 7F9A88 B2C8B4 DCEAD6 F6FFF0 FFFFFF', 'wdark': '06120C 10241B 1E3C2E 35594A 5C8370 93B8A0', 'wleaf': '123F22 256A34 45984A 78C462 B8EC8C E8FFC4',
    'fsteel': '12161A 252C33 414B54 616D78 87939D ABB7C0', 'fedge': '2E3740 46515B 616D78 7E8B96 9FACB5 CDD8DF', 'fwrap': '120C08 241911 3B2A1C 594230 7A5D45 A08268', 'firon': '0A0C0F 171B20 2A3037 434C55 646F79 939EA7',
    'nplum': '08060B 15111A 282131 42384E 645872 978BA6', 'nivor': '3C3528 6E644C A2956F D2C69C F2EACA FFFDEE', 'njade': '03201B 083F36 126A5C 2A9A86 66D0B4 C8F6DE', 'nink': '030306 0A0810 14111B 211C2B 332C40'}.items()})
MAT = {'fsteel': ('fsteel', 'fedge', 'blade'), 'fwrap': ('fwrap', 'firon', 'bands'), 'firon': ('firon', 'fsteel', 'plain'), 'fflat': ('firon', 'firon', 'flat'), 'wrain': ('wdark', 'wwhite', 'blade'), 'wwhite': ('wwhite', 'wleaf', 'plate'), 'wedge': ('wwhite', 'wwhite', 'plain'), 'wdark': ('wdark', 'wleaf', 'plate'), 'wleaf': ('wleaf', 'wwhite', 'plate'), 'wdeck': ('wdark', 'wdark', 'bands'), 'wblade': ('wwhite', 'wwhite', 'blade'), 'wgem': ('wleaf', 'wleaf', 'gem'), 'wfull': ('wdark', 'wdark', 'flat'),
       'ebron': ('ebron', 'ecop', 'plate'), 'erust': ('erust', 'ecop', 'plate'), 'estraw': ('estraw', 'erust', 'plain'), 'eink': ('emoss', 'ebron', 'bands'), 'etoe': ('ebron', 'erust', 'plate'), 'ecloth': ('erust', 'ecop', 'cloth'), 'emoss': ('emoss', 'erust', 'plate'), 'egem': ('estraw', 'estraw', 'gem'), 'eblade': ('ebron', 'ecop', 'blade'),
       'nplum': ('nplum', 'nivor', 'plate'), 'ndark': ('nplum', 'njade', 'plate'), 'nivor': ('nivor', 'nplum', 'plain'), 'njade': ('njade', 'nivor', 'plate'), 'nink': ('nink', 'nplum', 'bands'), 'ntoe': ('nplum', 'nplum', 'plate'), 'ncloth': ('nink', 'njade', 'cloth'), 'ngem': ('njade', 'njade', 'gem'),
       'zdeep': ('zdeep', 'zpale', 'plate'), 'zmid': ('zmid', 'zpale', 'plate'), 'zpale': ('zpale', 'zmid', 'plain'), 'zink': ('zink', 'zmid', 'bands'), 'zcloth': ('zdeep', 'zmid', 'cloth'), 'btoe': ('bdeep', 'bsteel', 'plate'), 'ztoe': ('zdeep', 'zmid', 'plate'), 'zfull': ('zdeep', 'zdeep', 'flat'), 'zblade': ('zmid', 'zpale', 'blade'), 'zwrap': ('zink', 'zdeep', 'bands'), 'zgem': ('zpale', 'zpale', 'gem'),
       'bdeep': ('bdeep', 'brim', 'plate'), 'bsteel': ('bsteel', 'bdeep', 'plate'), 'brim': ('brim', 'bsteel', 'plain'), 'bink': ('bink', 'bsteel', 'bands'), 'bcloth': ('bink', 'bdeep', 'cloth'), 'fur': ('fur', 'fur', 'fur'), 'bblade': ('bsteel', 'brim', 'blade'), 'bgem': ('brim', 'brim', 'gem'), 'bwrap': ('bink', 'bsteel', 'bands')}
P = []                   # polygons: model, joint, points, material, up
bl.reset()
def put(j, ob, mat, ref=None, up=(0, 1, 0)):
    """takes a Blender object into the kit: its faces, which way they look, and which of their edges are sharp"""
    bm = bmesh.new(); bm.from_mesh(ob.data); bm.faces.ensure_lookup_table()
    if ref is not None:
        for f in bm.faces:
            f.normal_update()
            if f.normal.dot(f.calc_center_median() - V(ref)) < 0: f.normal_flip()
    bm.normal_update(); n0 = len(P)
    for f in bm.faces:
        if f.calc_area() < .05: continue
        kinds = []
        for l in f.loops:
            o = [g for g in l.edge.link_faces if g is not f]
            if not o: kinds.append(1); continue
            q = f.normal.angle(o[0].normal, 0); d = (o[0].calc_center_median() - f.calc_center_median()).dot(f.normal); kinds.append(0 if q < math.radians(24) else 1 if d < 0 else -1)
        P.append(dict(model=sl.MODEL, bone=j, p=[v.co.copy() for v in f.verts], n=f.normal.copy(), mat=mat(f.calc_center_median()) if callable(mat) else mat, edge=kinds, up=V(up), id=1000 + len(P)))
    bm.free(); return ob
def body(sides):
    r = _body(sides)         # the elbow of a wing sits where its cop is
    for s, a, b in r[-1]: B[b] = (*B[b][:3], V((s * 10.5, 26, -4.2)))
    return r
def tw(ob, rot=(0, 0, 0), at=(0, 0, 0)): bl.move(ob, loc=tuple(-c for c in at)); return bl.move(ob, loc=at, rot=rot)
def both(f):
    for s in (1, -1): f(s)

# ---------------------------------------------------------------- shapes
def octo(y, w, d, c=.8, x=0, z=0): return [V((x + a, y, z + b)) for a, b in ((w - c, d), (w, d - c), (w, c - d), (w - c, -d), (c - w, -d), (-w, c - d), (-w, d - c), (c - w, d))]
def shell(j, rings, mat, caps=(False, False), ref=None): return put(j, loft('shell', rings, None, caps), mat, ref)
def lame(j, s, prof, d, mat, cz=0, core=(5.9, 19), ends=True):
    """one plate of a shoulder: a bent strip over the arm, chamfered to the front and the back"""
    c = V((s * core[0], core[1], cz)); rows = []
    for z, k in ((-d, .82), (.9 - d, 1), (d - .9, 1), (d, .82)): rows.append([V((s * (core[0] + (x - core[0]) * k), core[1] + (y - core[1]) * k, cz + z)) for x, y in prof])
    put(j, loft('lame', rows, None, (False, False), closed=False), mat, c)
    for e in (0, -1) if ends else (): put(j, obj('end', rows[e] + [V((s * core[0], min(p[1] for p in prof) + .3, rows[e][0].z))], [tuple(range(len(prof) + 1))], None), mat, c)
def cut(j, out, t, mat, rot=(0, 0, 0), at=(0, 0, 0), up=(0, 1, 0), back=False, only=None):
    """a flat plate cut to an outline [(x, y)], t thick, its front rim chamfered"""
    n = len(out); cx, cy = sum(p[0] for p in out) / n, sum(p[1] for p in out) / n; inn = []
    for k in range(n):         # the front face drawn in by a third of a pixel along both of its edges
        a, b, c = (V((*out[(k + i) % n], 0)) for i in (-1, 0, 1)); u, w = (b - a).normalized(), (c - b).normalized(); area = sum(out[i][0] * out[(i + 1) % n][1] - out[(i + 1) % n][0] * out[i][1] for i in range(n)); g = 1 if area > 0 else -1
        m = V((-u.y - w.y, u.x + w.x, 0)) * g; m = m / max(.6, m.length_squared / 2) * .5; inn.append((b.x + m.x * .9, b.y + m.y * .9))
    ob = loft('cut', [[V((x, y, -t / 2)) for x, y in out], [V((x, y, t / 2)) for x, y in inn]], None, (back, True)); only and ob.data.transform(only); bl.move(ob, loc=at, rot=rot); return put(j, ob, mat, up=up)

def limb(j, x, y0, y1, w0, w1, mat, rim, z=0, d=None, flare=.5):
    """a tube of plate round an arm or a leg with a raised rim at the top"""
    d0, d1 = (d or (w0, w1)); shell(j, [octo(y0, w0, d0, x=x, z=z), octo(y1, w1, d1, x=x, z=z)], mat); shell(j, [octo(y1 - .3, w1 + flare, d1 + flare, x=x, z=z), octo(y1 + 1.2, w1 + flare * .4, d1 + flare * .4, x=x, z=z)], rim)
def knuckles(j, s, mat, rim):
    shell(j, [octo(11.7, 2.2, 2.3, .5, s * 6), octo(14.4, 2.5, 2.55, .5, s * 6)], mat, (True, False)); cut(j, [(-1.9, 0), (1.9, 0), (1.5, 2.7), (-1.5, 2.7)], .9, rim, rot=(0, s * 90, 0), at=(s * 8.6, 11.7, 0))
def boot(j, s, mat, toe, rim):
    x = s * 2; shell(j, [octo(0, 2.45, 2.6, .5, x, .2), octo(2.6, 2.4, 2.5, .5, x, .2)], mat); r = [[V((x + a, y, z)) for a, y in ((-1.9, 0), (1.9, 0), (1.9, h * .7), (1.2, h), (-1.2, h), (-1.9, h * .7))] for z, h in ((2.4, 3), (4.6, 1.9), (5.6, .8))]; put(j, loft('toe', r, None, (False, True)), toe)
def knee(j, s, y, z, mat, w=2.2, h=3.4): cut(j, [(-w * .5, -h * .5), (w * .5, -h * .5), (w, h * .1), (w * .55, h * .5), (0, h * .72), (-w * .55, h * .5), (-w, h * .1)], 1.3, mat, at=(s * 2, y, z))
def tasset(j, s, x, y, z, w, h, mat, rot, n=5): cut(j, [(-w * .42, 0), (w * .42, 0), (w * .5, -h * .62), (w * .16, -h), (-w * .5, -h * .7)][::-1] if s > 0 else [(w * .42, 0), (-w * .42, 0), (-w * .5, -h * .62), (-w * .16, -h), (w * .5, -h * .7)][::-1], .9, mat, rot=rot, at=(x, y, z))
def pleats(j, xs, y1, y0, z1, z0, mat, spread=1.0, torn=None, deep=.8):
    """a cape: one sheet in folds, its lower end cut in points"""
    top, low = [], []
    for k, x in enumerate(xs):
        q = deep if k % 2 else 0; top.append(V((x, y1, z1 - q))); low.append(V((x * spread, y0 - (torn[k % len(torn)] if torn else 0), z0 - q * 1.5)))
    a = loft('cape', [top, low], None, (False, False), closed=False); put(j, a, mat, (sum(xs) / len(xs), (y0 + y1) / 2, 60)); return low
def tuft(j, x, y, z, w, h, d, rot):
    o = [(-w / 2, 0), (w / 2, 0), (w * .42, h * .7), (w * .05, h), (-w * .45, h * .75)]; v = [V((x + a, y + b, z + d / 2)) for a, b in o] + [V((x + a * .9, y + b * .92, z - d / 2)) for a, b in o]; put(j, tw(obj('tuft', v, [(0, 1, 2, 3, 4), (1, 6, 7, 2), (2, 7, 8, 3), (3, 8, 9, 4), (4, 9, 5, 0)], None), rot, (x, y, z)), 'fur')
def wingarm(s, root, tip, mat, rim, big):
    """the armoured part of a wing: upper arm, a cop on the joint, a short fore arm that ends in a spur"""
    a, b, c = V((s * 2.6, 21, -3)), V((s * 10.5, 26, -4.2)), V((s * 18.5, 26.6, -4.6))
    def seg(j, p, q, w0, w1, m):
        d = (q - p).normalized(); u = V((0, 0, 1)); n = d.cross(u); r = [[o + n * (e * w) + u * (g * w * .75) for e, g in ((1, .45), (.5, 1), (-.6, 1), (-1, .4), (-1, -.5), (.6, -1), (1, -.5))] for o, w in ((p, w0), (q, w1))]; put(j, loft('arm', r, None, (False, True)), m, tuple((p + q) / 2))
    seg(root, a, b, 1.9 * big, 1.5 * big, mat); seg(tip, b, c, 1.55 * big, .8 * big, mat); seg(tip, c, c + (c - b) * .34, .7 * big, .08, rim)
    cut(tip, [(-2.2, -1.6), (.4, -2.3), (2.4, -.3), (1.2, 2.2), (-1.4, 2.4)] if s > 0 else [(2.2, -1.6), (-.4, -2.3), (-2.4, -.3), (-1.2, 2.2), (1.4, 2.4)], 3.4 * big, rim if big > 1 else mat, at=tuple(b))

# ---------------------------------------------------------------- the joints, and the plain Minecraft player who wears it in the film
exec('def _body(wings)' + open(__file__.replace('forge.py', 'models.py')).read().split('def body(wings)')[1].split('# ---- the man himself')[0])
SKIN = '/home/user/Black-Clover-Tensura-Addon/tools/render_preview/assets/textures/preview/skin_steve.png'
def player(o, sheet):
    """the player's six parts with the 64x64 skin as it is; three copies of it on the sheet, lit from above like in the game"""
    from PIL import Image; skin = np.array(Image.open(SKIN).convert('RGBA')); ids = [i for i, b in enumerate(B) if b[0] == 'wind_man']; assert skin.shape[:2] == (64, 64)
    for k, l in enumerate((1, .82, .64)): sheet[332:396, 256 + 64 * k:320 + 64 * k, :3] = skin[..., :3] * l; sheet[332:396, 256 + 64 * k:320 + 64 * k, 3] = 250
    for i in ids: _, n, p, at = B[i]; o.write('b %s %d %.3f %.3f %.3f\n' % (n, -1 if p < 0 else ids.index(p), *at))
    for joint, x, y, w, h, d, u, v in (('chest', 0, 12, 8, 12, 4, 16, 16), ('head', 0, 24, 8, 8, 8, 0, 0), ('armR', -6, 12, 4, 12, 4, 40, 16), ('armL', 6, 12, 4, 12, 4, 32, 48), ('legR', -2, 0, 4, 12, 4, 0, 16), ('legL', 2, 0, 4, 12, 4, 16, 48)):
        j = next(k for k, i in enumerate(ids) if B[i][1] == joint); X, Z = w / 2 - .02, d / 2 - .02; a, b, c, e = x - X, x + X, y + .02, y + h - .02
        for (s, t, fw, fh, k), p in (((d, d, w, h, 1), ((a, c, Z), (b, c, Z), (b, e, Z), (a, e, Z))), ((2 * d + w, d, w, h, 1), ((b, c, -Z), (a, c, -Z), (a, e, -Z), (b, e, -Z))), ((0, d, d, h, 2), ((a, c, -Z), (a, c, Z), (a, e, Z), (a, e, -Z))), ((d + w, d, d, h, 2), ((b, c, Z), (b, c, -Z), (b, e, -Z), (b, e, Z))), ((d, 0, w, d, 0), ((a, e, Z), (b, e, Z), (b, e, -Z), (a, e, -Z))), ((d + w, 0, w, d, 2), ((a, c, -Z), (b, c, -Z), (b, c, Z), (a, c, Z)))):
            q = [(u + s + g, v + t + f) for g, f in ((.03, fh - .03), (fw - .03, fh - .03), (fw - .03, .03), (.03, .03))]; o.write('q %d ' % j + ' '.join('%.3f %.3f %.3f %.5f %.5f' % (*c3, (256 + 64 * k + g) / SIZE, (332 + f) / SIZE) for c3, (g, f) in zip(p, q)) + '\n')
model('wind_man'); _body(())

# ---------------------------------------------------------------- Zephyr: his left half is wind, light plates that lie close and sweep back
model('wind_zephyr_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1,))
def half(y, x0, w_, d, c=.9, z=0): return [V(q) for q in ((x0, y, z + d), (w_ - c, y, z + d), (w_, y, z + d - c), (w_, y, z + c - d), (w_ - c, y, z - d), (x0, y, z - d))]
shell(chest, [half(16.6, .2, 4.3, 2.5), half(19.6, -1.4, 4.8, 3.2), half(22.4, -2.4, 4.5, 2.9), half(24.1, -1.2, 3.6, 2.4)], 'zdeep', (False, True))      # breastplate, its inner edge runs slanting over the chest
shell(chest, [half(14.2, .5, 4.35, 2.45), half(16.8, .1, 4.5, 2.6)], 'zmid'); shell(chest, [half(12.6, .7, 4.4, 2.5), half(14.5, .4, 4.55, 2.65)], 'zdeep')
shell(chest, [octo(11.4, 4.45, 2.5, .6), octo(12.9, 4.5, 2.55, .6)], 'zink', (True, True)); cut(chest, [(0, -1.5), (1.5, 0), (0, 1.5), (-1.5, 0)], 1, 'zgem', at=(1.2, 12.2, 2.9))
cut(chest, [(-2.6, 2.2), (-1.2, 2.6), (2.4, -2.6), (1.0, -3)][::-1], .9, 'zpale', at=(-.9, 19.6, 3.3)); cut(chest, [(0, -1.3), (1.3, 0), (0, 1.9), (-1.3, 0)], 1.1, 'zgem', at=(1.6, 20.4, 3.5))
for k, (a, h) in enumerate(((20, 2.6), (62, 3.4), (104, 4.2), (148, 3.4))):      # collar: four leaves that overlap to the back
    r = math.radians(a); cut(chest, [(-2.1, 0), (2.1, 0), (2.3, h * .6), (.8, h), (-1.7, h * .7)], .7, 'zpale' if k % 2 else 'zmid', rot=(16, a, 0), at=(math.sin(r) * 4.4 + .3, 22.9, math.cos(r) * 3.3))
lame(al, 1, [(7.2, 18.8), (8.9, 18.2), (8.9, 15.8)], 2.7, 'zdeep', ends=False); lame(al, 1, [(5.4, 22.4), (8.2, 22), (9.5, 19.8), (9.4, 17.6)], 3.0, 'zmid', core=(5.9, 18.4)); lame(al, 1, [(3.3, 23.4), (5.4, 25.3), (8.4, 24.6), (10.2, 21.9), (10.2, 20.2)], 3.4, 'zdeep')
cut(al, [(-2.6, -.6), (1.6, -1.2), (3.4, .4), (9.2, 3.2), (3.0, 2.6), (-1.6, 1.8)], .9, 'zpale', rot=(0, 62, 8), at=(8.6, 23.6, -1.2)); cut(al, [(-2.2, -.6), (1.4, -1), (2.8, .3), (7.2, 1.8), (2.4, 2), (-1.4, 1.5)], .9, 'zmid', rot=(0, 66, -8), at=(9.7, 21, -1.2))
shell(al, [octo(16.3, 2.2, 2.2, .3, 6), octo(23, 2.2, 2.2, .3, 6)], 'zink'); limb(al, 6, 13.6, 16.7, 2.3, 2.6, 'zdeep', 'zpale'); knuckles(al, 1, 'zink', 'zmid'); cut(al, [(-1.8, -2.4), (1.4, -2.4), (2.2, .6), (4.6, 4.6), (.2, 3.2), (-2.2, 1.2)], .9, 'zpale', rot=(0, 78, 0), at=(8.8, 14.8, -.4))
tasset(hip, 1, 2.3, 12.2, 2.75, 3.8, 6.2, 'zdeep', (-7, 0, 3)); tasset(hip, 1, 4.6, 12.3, .1, 4.8, 7, 'zmid', (0, 90, 7)); tasset(hip, 1, 2.6, 12.2, -2.7, 4, 5.6, 'zdeep', (7, 180, 0))
limb(ll, 2, 2.4, 6.2, 2.3, 2.45, 'zdeep', 'zpale', d=(2.4, 2.5)); knee(ll, 1, 7.6, 2.6, 'zmid'); boot(ll, 1, 'zink', 'ztoe', 'zpale'); cut(ll, [(-1.4, -1.6), (1.2, -1.6), (2, .4), (5, 4), (0, 2.6), (-1.6, 1)], .8, 'zpale', rot=(0, 78, 0), at=(4.7, 4, -.3))
xs = [-2.6, -1.2, .2, 1.6, 3.0, 4.6]; low = pleats(cape, xs, 23, 13, -2.7, -3.3, 'zcloth', 1.12); pleats(hem, [p.x for p in low], 13, 5.5, -3.3, -3.9, 'zcloth', 1.15, (5, 2.2, 3.4, .4, 1.8, -1.2))
# half a crown: a band on the left temple, out of it three quills swept back like a wing, and one small horn at the brow
def band(h, a0, a1, n, y, r, hh, mat, dy=0):
    rows = [[V((math.sin(a) * q, y + dy * f + e, math.cos(a) * q)) for q, e in ((r, 0), (r + .4, hh * .5), (r, hh), (r - .7, hh))] for f, a in ((i / n, math.radians(a0 + (a1 - a0) * i / n)) for i in range(n + 1))]; put(h, loft('band', rows, None, (False, False), closed=False), mat, (0, y - .1, 0))
band(head, 2, 176, 6, 29.0, 5.9, 1.9, 'zpale', 2.0); cut(head, [(-1.0, -1.7), (.3, -2.3), (1.1, -.4), (.9, 2.2), (-.1, 4.6), (-1.0, 1.6)], 1.1, 'zpale', rot=(-6, 8, 0), at=(1.0, 30, 6.0))
for k, (a, l, lean, c) in enumerate(((44, 6.6, 30, 1.0), (78, 8.8, 38, 1.0), (112, 10.6, 44, 1.0), (146, 8.0, 52, 1.0))):
    t = math.radians(a); ob = cut(head, [(-1.5, -1.2), (1.5, -.6), (2.1, l * .34), (1.1, l * .74), (-.6, l), (-.9, l * .6), (-1.9, l * .28)], 1.0, 'zmid' if k % 2 else 'zdeep', back=True, only=Euler((0, t, 0)).to_matrix().to_4x4() @ Euler((math.radians(10), 0, math.radians(-lean))).to_matrix().to_4x4(), at=(math.sin(t) * 6.1, 30.4 + .5 * k, math.cos(t) * 6.1))
wingarm(1, w[0][1], w[0][2], 'zdeep', 'zpale', 1.0)

# ---------------------------------------------------------------- Boreas: the whole man, heavy teal steel, fur, a cape of night
model('wind_boreas_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1, -1))
shell(chest, [octo(16.4, 4.6, 2.8), octo(19.6, 5.3, 3.8, 1.1), octo(22.6, 4.9, 3.2, 1.1), octo(24, 3.8, 2.5)], 'bdeep', (False, True)); shell(chest, [octo(14.2, 4.5, 2.6), octo(16.8, 4.8, 2.95)], 'bsteel'); shell(chest, [octo(12.5, 4.6, 2.7), octo(14.6, 4.8, 2.9)], 'bdeep')
shell(chest, [octo(11.2, 4.75, 2.85, .6), octo(12.9, 4.8, 2.9, .6)], 'bink', (True, True)); cut(chest, [(-2.2, 1.2), (-1.3, -1.6), (0, -2.8), (1.3, -1.6), (2.2, 1.2), (0, 2)], 1.2, 'brim', at=(0, 12.2, 3.2))
cut(chest, [(-1.0, -3.6), (0, -4.8), (1.0, -3.6), (1.3, 1), (4.0, 3.2), (3.4, 4.4), (0, 2.6), (-3.4, 4.4), (-4.0, 3.2), (-1.3, 1)], 1, 'bsteel', at=(0, 19.2, 4.0)); cut(chest, [(0, -1.4), (1.1, 0), (0, 1.4), (-1.1, 0)], 1, 'bgem', at=(0, 20.3, 4.6))
for i in range(9):
    a = 20 + 40 * i; r = math.radians(a); tuft(chest, math.sin(r) * 4.9, 21.9 + .4 * (i % 2), math.cos(r) * 3.9, 4.2, 3.4 + .9 * (i * 5 % 3) + (1.0 if 100 < a < 260 else 0), 2.0, (14, a, (i * 37 % 16) - 8))
def side(s):
    a, l = (al, ll) if s > 0 else (ar, lr)
    lame(a, s, [(7.4, 18.4), (9.3, 17.8), (9.3, 15.2)], 3.0, 'bsteel', ends=False); lame(a, s, [(5.6, 22.4), (8.8, 22), (10.4, 19.4), (10.2, 17)], 3.5, 'bdeep', core=(5.9, 18), ends=False); lame(a, s, [(3.4, 24), (5.6, 26.2), (9.2, 25.4), (11.4, 22.4), (11.2, 20)], 4.1, 'bdeep')
    cut(a, [(-3.4, 0), (3.4, 0), (4, 1.6), (1.4, 2.2), (0, 5.4), (-1.4, 2.2), (-4, 1.6)], 1.2, 'brim', rot=(0, s * 90, 0), at=(s * 8.6, 24.8, 0))
    shell(a, [octo(16.5, 2.2, 2.2, .3, s * 6), octo(23.2, 2.2, 2.2, .3, s * 6)], 'bink')
    limb(a, s * 6, 13.6, 17, 2.7, 3.1, 'bdeep', 'fur'); knuckles(a, s, 'bink', 'bsteel'); cut(a, [(-1.9, -2.6), (1.9, -2.6), (2.4, .6), (0, 3.6), (-2.4, .6)], 1, 'bsteel', rot=(0, s * 90, 0), at=(s * 9.2, 15.4, 0))
    tasset(hip, s, s * 2.7, 12.2, 3.15, 4.4, 7.2, 'bdeep', (-8, 0, s * 3)); tasset(hip, s, s * 5.1, 12.4, .1, 5.6, 8, 'bsteel', (0, s * 90, s * 0)); tasset(hip, s, s * 5.6, 12.5, .1, 4.6, 4.4, 'bdeep', (0, s * 90, 0))
    cut(l, [(-2.35, 0), (2.35, 0), (2.35, 6.8), (-2.35, 6.8)], .8, 'bink', rot=(0, 180, 0), at=(s * 2, 5.6, -2.35)); cut(l, [(-2.2, 0), (2.2, 0), (2.2, 6.4), (-2.2, 6.4)], .7, 'bink', rot=(0, s * 90, 0), at=(s * 4.2, 6, 0))          # the trousers do not show from behind
    limb(l, s * 2, 2.4, 6.4, 2.5, 2.75, 'bdeep', 'fur', d=(2.6, 2.8), flare=.4); knee(l, s, 8.4, 2.7, 'bsteel', 2.3, 3.6); boot(l, s, 'bink', 'btoe', 'brim'); cut(l, [(-1.1, -2), (1.1, -2), (1.3, 1), (0, 2.4), (-1.3, 1)], .8, 'bsteel', at=(s * 2, 4.3, 3))
both(side)
xs = [-5.4, -3.6, -1.8, 0, 1.8, 3.6, 5.4]; low = pleats(cape, xs, 23.4, 13, -3.1, -4, 'bcloth', 1.25); low = pleats(hem, [p.x for p in low], 13, 3.6, -4, -5, 'bcloth', 1.2, (0, 1, 0, 1.6, 0, 1), 1.0)
for k in range(6): p = (low[k] + low[k + 1]) / 2; tuft(hem, p.x, p.y + 1.6, p.z + .2, 2.7, 2.8, 1.8, (180, 0, (k * 31 % 12) - 6))
# the whole crown: one closed ring that rises to peaks like a ridge of ice, highest over the brow and at the temples behind it
band(head, 0, 360, 8, 29, 6.0, 1.7, 'bsteel')
for i in range(8):
    a = 45 * i; r = math.radians(a); big = (7.4, 4.2, 6.2, 4.6, 8.0, 4.6, 6.2, 4.2)[i]; cut(head, [(-2.4, 0), (2.4, 0), (1.15, big * .5), (0, big), (-1.15, big * .5)], 1.0, 'bsteel' if i % 2 else 'bdeep', back=True, rot=(9, a, 0), at=(math.sin(r) * 6.0, 30.4, math.cos(r) * 6.0))
cut(head, [(0, -2.6), (1.5, -.4), (.8, 1.8), (-.8, 1.8), (-1.5, -.4)], 1.1, 'bgem', at=(0, 29.8, 6.7))
for q in w: wingarm(*q, 'bdeep', 'bsteel', 1.45); tuft(q[1], q[0] * 5.4, 23.2, -4, 4.4, 3.6, 4, (0, 0, q[0] * -30)); tuft(q[2], q[0] * 12.6, 26.6, -4.4, 3.6, 3, 3.4, (0, 0, q[0] * -8))

# ---------------------------------------------------------------- Zephyr's sword: long and clean, a dark fuller, a swept guard like two feathers
Z = (0, 0, 1); model('wind_sword_zephyr'); g = bone('sword', -1, 0, 0, 0)
def along(j, rows, mat, caps=(True, True)): return put(j, loft('along', [[V((x, y, z)) for x, y in sec] for z, sec in rows], None, caps), mat, up=Z)
def hexa(w_, t, f, x=0): return [(x + w_, 0), (x + f, t), (x - f, t), (x - w_, 0), (x - f, -t), (x + f, -t)]
def ei(r, sq=1): return [(r * math.cos(math.radians(30 + 60 * k)), r * sq * math.sin(math.radians(30 + 60 * k))) for k in range(6)]
along(g, [(-13, ei(1.05, .8)), (-5, ei(1.3, .8)), (2.6, ei(1.1, .8))], 'zwrap', (False, False)); along(g, [(-16.4, ei(.5)), (-15, ei(1.7)), (-13.4, ei(1.7)), (-12.6, ei(1.1))], 'zmid')
along(g, [(6.4, hexa(1.7, .95, .6)), (9.4, hexa(2.9, 1.0, .75)), (13, hexa(2.5, .95, .7)), (48, hexa(2.3, 1.0, .62)), (59, hexa(1.75, .8, .4)), (67, hexa(.08, .05, .02, .5))], lambda c: 'zfull' if abs(c.x) < .28 else 'zblade')
along(g, [(2, hexa(2.4, 1.7, 1.2)), (5, hexa(3.2, 2, 1.5)), (7.6, hexa(1.5, 1.4, .7))], 'zdeep'); 
for t in (1, -1): put(g, bl.move(loft('gem', [[V((0, -1.6, 0)), V((1.0, 0, 0)), V((0, 1.6, 0)), V((-1.0, 0, 0))], [V((0, -.8, .8)), V((.5, 0, .8)), V((0, .8, .8)), V((-.5, 0, .8))]], None, (False, True)), loc=(0, t * 1.7, 4.8), rot=(-90 * t, 0, 0)), 'zgem', up=Z)
def quill(s):
    o = [(1.6, 1.6), (6.2, .6), (11.6, 4.6), (14.4, 10.2), (10.4, 7.4), (9.4, 8.6), (6.2, 5.2), (2.2, 5.6)]; ob = plate('guard', [(s * x, z) for x, z in (o if s > 0 else o[::-1])], -.8, .8, None); bl.modifier(ob, 'BEVEL', width=.35, segments=1, limit_method='ANGLE', angle_limit=math.radians(80)); bl.move(ob, rot=(90, 0, 0)); 
    for v in ob.data.vertices: v.co.y *= -1; v.co.z = abs(v.co.z)
    put(g, bl.outward(ob), 'zpale', up=Z)
both(quill)

# ---------------------------------------------------------------- Boreas' halberd: one crescent, a spear point, a fang behind
model('wind_poleaxe'); g = bone('pole', -1, 0, 0, 0)
along(g, [(-25, ei(1.0)), (2, ei(1.15)), (24, ei(1.15))], 'bwrap', (False, False)); along(g, [(-31, ei(.1)), (-26.6, ei(1.5)), (-24, ei(1.2))], 'bsteel')
for z in (-6, 14): along(g, [(z, ei(1.5)), (z + .8, ei(1.8)), (z + 2.2, ei(1.8)), (z + 3, ei(1.5))], 'bsteel', (True, True))
along(g, [(19, hexa(2.2, 1.9, 1.2)), (22, hexa(2.8, 2.3, 1.6)), (33, hexa(2.6, 2.1, 1.5)), (37, hexa(1.6, 1.5, .9))], 'bdeep'); along(g, [(36.4, hexa(1.8, 1.3, .6)), (40.5, hexa(2.9, 1.2, .5)), (46, hexa(2.0, .95, .35)), (57, hexa(.08, .05, .02))], 'bblade')
rows = []            # the crescent: round a point behind the pole; thick at the back, ground thin at the edge; the lower horn is longer
for k in range(11):
    f = k / 10; a = math.radians(-78 + 154 * f); wide = math.sin(math.pi * (f * .94 + .03)) ** .8; r1 = 20.4 + 1.8 * (1 - f) * (abs(2 * f - 1) ** 2); r0 = r1 - .3 - 11.6 * wide; rm = r1 - .2 - 3.4 * wide; t = .3 + 1.3 * wide; c, q = math.cos(a), math.sin(a)
    rows.append([V((3.4 - r * c, y, 27.6 + r * q)) for r, y in ((r1, 0), (rm, t), (r0 + .5 * wide, t * .85), (r0, 0), (r0 + .5 * wide, -t * .85), (rm, -t))])
put(g, loft('moon', rows, None, (False, False)), lambda c: 'brim' if (c.x - 3.4) ** 2 + (c.z - 27.6) ** 2 > 300 else 'bblade', up=(-1, 0, 0))
for z, q in ((23.4, -1), (31.8, 1)): ob = bl.sweep('strut', [(1.0, 0, z), (-3, 0, z + q * .6), (-6.6, 0, z + q * 2.2)], [(1.3, 0), (.6, 1.1), (-.6, 1.1), (-1.3, 0), (-.6, -1.1), (.6, -1.1)], None, up=(0, 1, 0), caps=(False, False)); put(g, ob, 'bsteel', up=Z)
ob = bl.sweep('fang', [(1.6, 0, 27.6), (6.4, 0, 28.4), (10.4, 0, 26.8), (13.6, 0, 22.4)], [(1, 0), (.4, .7), (-.6, .7), (-1, 0), (-.6, -.7), (.4, -.7)], None, scale=[2.6, 2.1, 1.35, .08], up=(0, 1, 0), caps=(False, False)); put(g, ob, 'bblade', up=Z)
for k in range(5): a = 72 * k; put(g, bl.move(plate('tuft', [(-1.3, 0), (1.3, 0), (1.5, -3.4), (.3, -5.6 - k % 2), (-1.4, -4)], -.6, .6, None), loc=(1.7 * math.sin(math.radians(a)), 1.7 * math.cos(math.radians(a)), 19.6), rot=(90 - 0, 0, -a)), 'fur', up=Z)

# ---------------------------------------------------------------- Euros, the archer. OUR OWN DESIGN (the sources show only the bow): slim and swept back like a swallow; the bow arm heavy, the hand at the string free
model('wind_euros_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1, -1))
shell(chest, [octo(16.4, 4.35, 2.5), octo(19.4, 4.6, 3.1, 1.0), octo(22.6, 4.4, 2.8, 1.0), octo(24, 3.5, 2.3)], 'ebron', (False, True)); shell(chest, [octo(12.6, 4.35, 2.45), octo(16.8, 4.5, 2.6)], 'eink')
shell(chest, [octo(11.3, 4.55, 2.65, .6), octo(13, 4.6, 2.7, .6)], 'erust', (True, True)); cut(chest, [(0, -2.6), (1.5, -.4), (1.0, 1.6), (-1.0, 1.6), (-1.5, -.4)], 1.1, 'estraw', at=(0, 12.2, 3.0))
cut(chest, [(-4.4, 3.2), (-3.0, 4.0), (4.6, -3.0), (3.4, -4.0)][::-1], .9, 'erust', at=(0, 19.4, 3.4)); cut(chest, [(0, -1.5), (1.5, 0), (0, 1.5), (-1.5, 0)], 1.1, 'egem', at=(-2.4, 21.6, 3.8))
for k, a in enumerate((58, 100, 142, 218, 260, 302)): r = math.radians(a); cut(chest, [(-2.0, 0), (2.0, 0), (1.7, 2.2), (0, 4.4 + (1.2 if 90 < a < 270 else 0)), (-1.7, 2.2)], .7, 'erust' if k % 2 else 'ebron', rot=(20, a, 0), at=(math.sin(r) * 4.3, 22.8, math.cos(r) * 3.2))
# the bow arm: three plates and three long vanes that sweep back, a bracer to the elbow with a fin
lame(al, 1, [(7.0, 18.6), (8.8, 18), (8.8, 15.4)], 2.7, 'erust', ends=False); lame(al, 1, [(5.4, 22.3), (8.3, 22), (9.6, 19.6), (9.5, 17.4)], 3.0, 'ebron', core=(5.9, 18.4), ends=False); lame(al, 1, [(3.2, 23.6), (5.4, 25.4), (8.6, 24.6), (10.3, 21.8), (10.2, 20)], 3.5, 'ebron')
for k, (y, l, q) in enumerate(((24.6, 13, 6), (22.4, 10.5, -4), (20, 8, -14))): cut(al, [(-2.4, -.8), (1.4, -1.5), (l * .6, -.5), (l, 1.5), (l * .5, 1.5), (-1.4, 1.7)], .9, 'estraw' if k == 0 else 'erust', rot=(0, 72, q), at=(8.9 + .5 * k, y, -1.4))
shell(al, [octo(16, 2.2, 2.2, .3, 6), octo(23, 2.2, 2.2, .3, 6)], 'eink'); limb(al, 6, 13.2, 17.4, 2.45, 2.75, 'ebron', 'estraw'); knuckles(al, 1, 'eink', 'erust'); cut(al, [(-1.7, -3), (1.4, -3), (2, .4), (6.4, 4.8), (.4, 3.8), (-2, 1.4)], .9, 'estraw', rot=(0, 80, 0), at=(9.1, 15.2, -.4))
# the hand at the string: a small cap, a bare dark sleeve, a guard on the fingers
lame(ar, -1, [(4.0, 23.6), (5.6, 24.8), (8.0, 24), (8.9, 21.4), (8.8, 19.4)], 2.9, 'ebron'); shell(ar, [octo(13.2, 2.2, 2.2, .3, -6), octo(23, 2.2, 2.2, .3, -6)], 'eink'); shell(ar, [octo(15.6, 2.4, 2.4, .5, -6), octo(17, 2.4, 2.4, .5, -6)], 'estraw'); knuckles(ar, -1, 'emoss', 'erust')
def side(s):
    l = ll if s > 0 else lr
    tasset(hip, s, s * 2.4, 12.2, 2.8, 3.4, 8.4, 'ebron', (-6, 0, s * 3)); tasset(hip, s, s * 4.7, 12.4, .3, 4.4, 9.6, 'erust', (0, s * 90, s * 7)); tasset(hip, s, s * 5.0, 12.5, -.9, 3.6, 5.6, 'estraw', (0, s * 90, s * 4)); tasset(hip, s, s * 2.5, 12.2, -2.7, 4, 7.4, 'ebron', (6, 180, 0))
    shell(l, [octo(4.4, 2.2, 2.2, .3, s * 2), octo(11.6, 2.2, 2.2, .3, s * 2)], 'eink'); limb(l, s * 2, 2.4, 7.2, 2.35, 2.5, 'ebron', 'estraw', d=(2.45, 2.6), flare=.3); knee(l, s, 8.4, 2.5, 'erust', 1.9, 3.2); boot(l, s, 'eink', 'etoe', 'estraw'); cut(l, [(-1.3, -1.6), (1.1, -1.6), (1.8, .4), (5.4, 3.6), (0, 2.4), (-1.5, 1)], .8, 'erust', rot=(0, s * 90 - 12 * s, 0) if s > 0 else (0, 78, 0), at=(s * 4.8, 4.2, -.6))
both(side)
xs = [-4.6, -3.1, -1.6, 0, 1.6, 3.1, 4.6]; low = pleats(cape, xs, 23, 13, -2.7, -3.4, 'ecloth', 1.08); pleats(hem, [p.x for p in low], 13, 5, -3.4, -4.4, 'ecloth', 1.35, (4.2, 1.6, -1.6, -5.4, -1.6, 1.6, 4.2))          # the tail of a swallow
band(head, 34, 326, 8, 28.6, 5.8, 1.5, 'ebron'); cut(head, [(0, -3.4), (1.7, -.6), (3.6, 1.6), (1.4, 1.9), (0, 3.4), (-1.4, 1.9), (-3.6, 1.6), (-1.7, -.6)], 1.2, 'estraw', rot=(-8, 0, 0), at=(0, 30.2, 5.6))
for s in (1, -1):          # three quills at each temple, laid back flat like the feathers of an arrow
    for k, (y, l, q) in enumerate(((29.0, 9.5, 8), (30.6, 13, 20), (32.0, 10, 34))): cut(head, [(-2.4, -.9), (2, -1.3), (l * .6, -.9), (l, .9), (l * .45, 1.5), (-1.6, 1.2)][::1 if s > 0 else -1], .9, ('erust', 'estraw', 'ebron')[k], back=True, only=Euler((0, math.radians(90 - s * 14), 0)).to_matrix().to_4x4() @ Euler((0, 0, math.radians(q))).to_matrix().to_4x4(), at=(s * (5.5 - .4 * k), y, 1.2 - .5 * k))
for q in w: wingarm(*q, 'ebron', 'estraw', .95)

# his bow: a great recurve, each limb one long quill with vanes that stand off to the front; the limbs are joints of their own and bend
def rib(j, rows, mat, caps=(True, True)):
    """a strip along a line in the plane x = 0: rows of (y, z, half width in the plane, half thickness)"""
    sec = []
    for k, (y, z, a, t) in enumerate(rows):
        p, q = rows[max(0, k - 1)], rows[min(len(rows) - 1, k + 1)]; d = V((0, q[0] - p[0], q[1] - p[1])).normalized(); n = V((0, -d.z, d.y)); c = V((0, y, z)); sec.append([c + n * (a * e) + V((t * g, 0, 0)) for e, g in ((1, 0), (.45, 1), (-.45, 1), (-1, 0), (-.45, -1), (.45, -1))])
    put(j, loft('rib', sec, None, caps), mat, up=(0, 0, 1))
def fin(j, pts, t, mat, x=0):
    n = len(pts); cy, cz = sum(p[0] for p in pts) / n, sum(p[1] for p in pts) / n; o = [[V((x + g * t, cy + (y - cy) * k, cz + (z - cz) * k)) for y, z in pts] for g, k in ((-1, .8), (0, 1), (1, .8))]; put(j, loft('fin', o, None, (True, True)), mat, (x, cy, cz), up=(0, 0, 1))
model('wind_longbow'); grip = bone('grip', -1, 0, 0, 0); up_ = bone('upper', grip, 0, 5, .4); lo_ = bone('lower', grip, 0, -5, .4)
rib(grip, [(-5.6, .6, 1.5, 1.2), (-2.6, .2, 1.1, 1.1), (0, 0, 1.0, 1.05), (2.6, .2, 1.1, 1.1), (5.6, .6, 1.5, 1.2)], 'eink'); fin(grip, [(-4.6, 1.2), (-1.6, 1.1), (0, 2.0), (1.6, 1.1), (4.6, 1.2), (2.4, 3.6), (0, 5.6), (-2.4, 3.6)], .7, 'estraw')
for s, j in ((1, up_), (-1, lo_)):
    rib(j, [(s * 4.6, .5, 1.9, 1.35), (s * 9, 1.5, 2.1, 1.2), (s * 14, 1.2, 1.8, 1.0), (s * 19, -.8, 1.45, .85), (s * 23.6, -4.0, 1.1, .7), (s * 26.8, -5.2, .9, .6), (s * 29.6, -4.2, .7, .5), (s * 31.6, -1.6, .1, .1)], lambda c: 'ebron' if abs(c.y) < 12 else 'eblade')
    for k, (y, z, l, h) in enumerate(((7, 2.6, 9.5, 5.4), (12.5, 2.6, 9.5, 4.6), (18.4, .9, 8.4, 3.6))): fin(j, [(s * (y - 2), z - 1.0), (s * (y + 2.2), z - .8), (s * (y + l * .7), z + h * .45), (s * (y + l), z + h), (s * (y + l * .45), z + h * .8), (s * y, z + h * .45)], .45, ('erust', 'estraw', 'erust')[k], x=.0)
    fin(j, [(s * 24.4, -3.4), (s * 27.4, -4.4), (s * 30.4, -1.2), (s * 28, -1.0)], .8, 'estraw')

# ---------------------------------------------------------------- Notos, the bulwark. OUR OWN DESIGN (the sources show only a shield of wind): as broad as a gate, domed plates over each other, a fan of shields instead of wings
model('wind_notos_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1, -1))
shell(chest, [octo(15.4, 4.9, 3.2, 1.2), octo(18.6, 5.8, 4.6, 1.8), octo(22, 5.6, 4.1, 1.8), octo(24.4, 4.4, 3)], 'nplum', (False, True)); shell(chest, [octo(12.8, 4.9, 3.1, 1.1), octo(15.8, 5.2, 3.5, 1.2)], 'ndark'); shell(chest, [octo(10.8, 5.3, 3.5, 1.0), octo(13.2, 5.35, 3.55, 1.0)], 'nivor', (True, True))
def disc(j, r0, d, mat, at, n=8, rot=(0, 0, 0)): put(j, bl.move(loft('disc', [[V((r * math.cos(math.radians(22.5 + 360 * k / n)), r * math.sin(math.radians(22.5 + 360 * k / n)), z)) for k in range(n)] for r, z in ((r0, 0), (r0, d * .5), (r0 * .74, d))], None, (False, True)), loc=at, rot=rot), mat)
disc(chest, 3.0, 1.6, 'nivor', (0, 19.2, 4.4)); disc(chest, 1.9, 1.2, 'ngem', (0, 19.2, 5.5), 6); disc(chest, 1.9, 1.3, 'njade', (0, 12, 3.4), 6)
for k in range(6):          # the wall round the neck, as high as his chin
    a = 60 * k; r = math.radians(a); cut(chest, [(-2.9, 0), (2.9, 0), (2.6, 3.0 + (1.6 if 90 < a < 270 else 0)), (-2.6, 3.0 + (1.6 if 90 < a < 270 else 0))], 1, 'ndark' if k % 2 else 'nplum', rot=(-10, a, 0), at=(math.sin(r) * 5.0, 22.8, math.cos(r) * 4.3))
def side(s):
    a, l = (al, ll) if s > 0 else (ar, lr)
    lame(a, s, [(8.0, 17.6), (9.8, 16.8), (9.8, 14.2)], 3.2, 'ndark', ends=False); lame(a, s, [(7.0, 20.8), (10.0, 20.2), (11.6, 17.8), (11.2, 15.4)], 4.0, 'nplum', core=(5.9, 17.4), ends=False); lame(a, s, [(5.0, 23.6), (9.2, 23.6), (12.6, 21.0), (12.8, 18)], 4.7, 'ndark', core=(5.9, 18), ends=False); lame(a, s, [(2.8, 25.6), (6.2, 27.4), (10.4, 26.4), (13.2, 23.2), (13.2, 20.8)], 5.2, 'nplum', core=(5.9, 19.4))
    disc(a, 1.9, 1.5, 'ngem', (s * 11.6, 24.6, 0), 6, (0, s * 90, s * 42))
    shell(a, [octo(16, 2.2, 2.2, .3, s * 6), octo(24.2, 2.3, 2.3, .3, s * 6)], 'nink', (False, True)); limb(a, s * 6, 12.8, 17, 3.0, 3.3, 'nplum', 'nivor', flare=.4); knuckles(a, s, 'nink', 'ndark'); cut(a, [(-2.2, -2.2), (2.2, -2.2), (2.2, 1.4), (1.2, 2.4), (-1.2, 2.4), (-2.2, 1.4)], 1.1, 'njade', rot=(0, s * 90, 0), at=(s * 9.6, 15, 0))
    for x, z, turn, w_, h in ((2.8, 3.7, 0, 5.2, 8.6), (5.9, 2.2, 52, 4.6, 8.2), (6.4, -1.4, 100, 5.2, 8.6), (3.0, -3.9, 180, 5.6, 9.0)):          # the skirt: a wall of plates down to the shins
        o = [(-w_ * .44, 0), (-w_ * .5, -h), (w_ * .5, -h), (w_ * .44, 0)]; tilt = -9 if turn != 180 else -8; cut(hip, o, 1.1, 'nplum' if turn in (0, 100) else 'ndark', rot=(tilt, s * turn, 0), at=(s * x, 12.6, z))
    shell(l, [octo(4.4, 2.2, 2.2, .3, s * 2), octo(11, 2.2, 2.2, .3, s * 2)], 'nink'); limb(l, s * 2, 2.6, 6.4, 2.45, 2.6, 'nplum', 'nivor', d=(2.8, 2.9), flare=.3); boot(l, s, 'nink', 'ntoe', 'nivor')
    # a fan of shields: one plate on the upper arm of the wing, two on the fore arm
    j0, j1 = [(q[1], q[2]) for q in w if q[0] == s][0]
    def scute(j, x, y, z, turn, k, mat):
        o = [(-3.4 * k, 0), (-4.6 * k, 6 * k), (-3.6 * k, 12 * k), (0, 15.5 * k), (3.6 * k, 12 * k), (4.6 * k, 6 * k), (3.4 * k, 0)][::-1]; R_ = Euler((0, 0, math.radians(-s * turn))).to_matrix().to_4x4(); cut(j, o, 1.5, mat, back=True, only=R_, at=(x, y, z)); i = [(p * .52, q * .62 + 3.2 * k) for p, q in o]; put(j, bl.move(bl.move(obj('in', [V((p, q, .25)) for p, q in i], [tuple(range(len(i)))], None), rot=(0, 180, 0)), rot=(0, 0, -s * turn), loc=(x, y, z - .8)), 'njade' if mat == 'nplum' else 'nivor')
    scute(j0, s * 4.6, 21.0, -5.2, 22, 1.0, 'nplum'); scute(j1, s * 9.6, 21.6, -6.4, 58, 1.08, 'ndark'); scute(j1, s * 9.6, 19.0, -7.6, 96, 1.0, 'nplum')
both(side)
xs = [-5, -3, -1, 1, 3, 5]; low = pleats(cape, xs, 23.6, 13.4, -4.2, -4.6, 'ncloth', 1.1)
band(head, 0, 360, 8, 28.6, 6.0, 2.4, 'nplum')
for i in range(8):          # the crown of a tower
    a = 45 * i; r = math.radians(a); h = 3.6 if i % 2 == 0 else 2.2; cut(head, [(-1.7, 0), (1.7, 0), (1.9, h), (-1.9, h)], 1.3, 'nivor' if i % 2 == 0 else 'ndark', back=True, rot=(6, a, 0), at=(math.sin(r) * 5.9, 30.9, math.cos(r) * 5.9))
disc(head, 1.8, 1.3, 'ngem', (0, 30, 6.1))
for s in (1, -1): cut(head, [(-2.4, 0), (2.4, 0), (2.4, 4.6), (-1.6, 4.6)] if s > 0 else [(2.4, 0), (-2.4, 0), (-2.4, 4.6), (1.6, 4.6)][::1], 1, 'nplum', rot=(0, s * 90, 0), at=(s * 4.9, 24.4, .6))

# his shield: taller than half a man and wider than his shoulders; two folded wings of plates meet on a ridge, jade in the middle
model('wind_bulwark'); g = bone('shield', -1, 0, 0, 0)
half_ = [(0, 23), (5.6, 21.6), (11, 17), (13.4, 8), (13, -3), (10, -13), (5.2, -20), (0, -24.6)]; o = [(-x, y) for x, y in half_[1:-1][::-1]]; out = (half_ + o)[::-1]
def lay(k, z): return [V((x * k, y * k, z - abs(x * k) * .16)) for x, y in out]
put(g, loft('rim', [lay(.97, -1.4), lay(1.0, -.4), lay(1.0, 1.2), lay(.90, 1.6), lay(.86, .6)], None, (False, False)), 'nivor', (0, 0, -6)); put(g, loft('field', [lay(.88, .7), lay(.45, 2.0)], None, (False, True)), 'ndark', (0, 0, -30)); put(g, loft('back', [lay(.97, -1.2)[::-1], lay(.4, -.2)[::-1]], None, (False, True)), 'ndark', (0, 0, 30))
for y, w_, h in ((12, 11.4, 2.2), (-9, 10, 2.2)): cut(g, [(-w_, -h / 2), (w_, -h / 2), (w_, h / 2), (-w_, h / 2)], 1.6, 'nivor', rot=(0, 180, 0), at=(0, y, -2.0))          # the side he sees himself: beams, a spine, a jade plate behind the boss
cut(g, [(-1.5, -19), (1.5, -19), (1.7, 19), (-1.7, 19)], 1.4, 'nplum', rot=(0, 180, 0), at=(0, 0, -1.7)); cut(g, [(-3.6, 0), (0, -4.6), (3.6, 0), (0, 4.6)], 1.2, 'njade', rot=(0, 180, 0), at=(0, 1.5, -2.6))
for s in (1, -1):
    for k, (y, l, q) in enumerate(((14.6, 9.8, 58), (7.4, 12, 36), (-.6, 12, 16), (-8.4, 9.8, -4))):
        f_ = [(0, -2.7), (l * .55, -3.3), (l, -2.3), (l * .82, 2.9), (.2, 3.1)]; f_ = f_ if s > 0 else [(-x, y_) for x, y_ in f_][::-1]; cut(g, f_, 1.3, ('nplum', 'njade', 'nplum', 'njade', 'nplum')[k], rot=(0, s * 10, -s * (18 - k * 13)), at=(s * 1.0, y, 3.0 + .25 * k))
along(g, [(1.4, [(2.0, 19), (0, 21.5), (-2.0, 19), (-1.6, -16), (0, -21), (1.6, -16)]), (4.6, [(.7, 16), (0, 18), (-.7, 16), (-.5, -13), (0, -17), (.5, -13)])], 'nivor', (False, True)); disc(g, 4.6, 1.9, 'nivor', (0, 2.5, 3.6), 6); disc(g, 3.0, 1.6, 'ngem', (0, 2.5, 5.2), 6)
put(g, bl.sweep('strap', [(0, -5, -1.2), (0, -3, -3.4), (0, 3, -3.4), (0, 5, -1.2)], [(1, 0), (0, .8), (-1, 0), (0, -.8)], None, up=(1, 0, 0), caps=(False, False)), 'nink')

# ---------------------------------------------------------------- the white hawk: a body of pressed wind, its long feathers are drawn by the spell on the arms of the wings
def tube(j, rows, mat, caps=(True, True), sides=8):
    """a body along z: rows of (z, height of its middle, half width, half height)"""
    put(j, loft('tube', [[V((w_ * math.cos(math.radians(22.5 + 360 * k / sides)) * 1.05, y + h * math.sin(math.radians(22.5 + 360 * k / sides)) * 1.05, z)) for k in range(sides)] for z, y, w_, h in rows], None, caps), mat, (0, sum(q[1] for q in rows) / len(rows), sum(q[0] for q in rows) / len(rows)))
model('wind_hawk'); body_ = bone('body', -1, 0, 0, 0); hd = bone('head', body_, 0, 1.6, 9); wj = []
for s in (1, -1): a = bone('wing', body_, s * 3, 2, 5); wj.append((s, a, bone('tip', a, s * 17, 2, 8)))
tube(body_, [(-13, .6, 1.6, 1.1), (-7, 0, 3.4, 2.7), (0, -.4, 4.8, 4.0), (6, 0, 4.5, 3.9), (10.5, 1.2, 3.0, 3.0)], 'wwhite')
for z, w_, y in ((7.6, 4.0, -3.2), (2.6, 4.6, -4.1), (-2.6, 4.2, -3.7)): cut(body_, [(-w_, 0), (w_, 0), (w_ * .6, 3.4), (0, 6), (-w_ * .6, 3.4)], .8, 'wleaf' if z == 2.6 else 'wdark', rot=(98, 0, 180), at=(0, y, z), up=(0, 0, 1))          # breast feathers in three rows
for z, w_, y in ((7, 3.4, 3.9), (1, 3.8, 3.6), (-5, 3.0, 2.6)): cut(body_, [(-w_, 0), (-w_ * .6, 4), (0, 7.4), (w_ * .6, 4), (w_, 0)], .8, 'wdark' if z == 1 else 'wleaf', rot=(-84, 0, 0), at=(0, y, z), up=(0, 0, 1), back=True)
tube(hd, [(8.6, 1.8, 2.8, 2.7), (11.6, 2.6, 3.3, 3.0), (15.4, 2.8, 2.7, 2.5), (17, 2.6, 1.6, 1.7)], 'wwhite'); tube(hd, [(16.4, 2.9, 1.5, 1.4), (19.4, 2.5, 1.0, 1.2), (21.2, 1.0, .4, .8), (21.4, -.8, .05, .1)], 'wdark', sides=6)
for s in (1, -1):
    cut(hd, [(-3.4, -.6), (3.0, -.9), (4.2, .3), (1, 1.3), (-3.6, 1.0)][::s], .9, 'wdark', rot=(0, s * 78, 0), at=(s * 3.0, 4.2, 13.4)); cut(hd, [(-.9, -.6), (.9, -.6), (.9, .6), (-.9, .6)], .6, 'wgem', rot=(0, s * 76, 0), at=(s * 3.1, 2.9, 14.4))
    for k in range(2): cut(hd, [(-1.2, 0), (1.2, 0), (.9, 3.6), (0, 6.6 + 1.6 * k), (-.9, 3.6)], .8, 'wwhite' if k else 'wleaf', back=True, rot=(-70 + 14 * k, s * (10 + 8 * k), 0), at=(s * (.9 + 1.3 * k), 4.6 - .8 * k, 10.6), up=(0, 0, -1))
def pinion(s, a, b):
    def seg(j, rows, mat): put(j, loft('pin', [[V((s * x, 2 + t * h, z + e * w_)) for e, t in ((1, 0), (.4, 1), (-.7, .8), (-1, 0), (-.7, -.8), (.4, -1))] for x, z, w_, h in rows], None, (True, True)), mat, (s * rows[0][0] * .5 + s * rows[-1][0] * .5, 2, rows[0][1]))
    seg(a, [(2, 4.6, 3.6, 2.2), (9, 7.0, 3.2, 1.9), (17.4, 8.2, 2.4, 1.6)], 'wwhite'); seg(b, [(16.6, 8.2, 2.5, 1.6), (25, 6.6, 1.9, 1.2), (35, 2.2, .5, .4)], 'wwhite'); seg(b, [(15, 9.2, 1.2, 2.1), (18.6, 10.6, 1.9, 2.3), (20.6, 9.4, .8, 1.4)], 'wleaf')
for q in wj: pinion(*q)

# ---------------------------------------------------------------- his great white bow: it stands before him in the air, taller than he is
model('wind_white_bow'); grip = bone('grip', -1, 0, 0, 0); up_ = bone('upper', grip, 0, 5, .4); lo_ = bone('lower', grip, 0, -5, .4)
rib(grip, [(-6, .5, 1.6, 1.4), (-2, 0, 1.1, 1.1), (2, 0, 1.1, 1.1), (6, .5, 1.6, 1.4)], 'wdark'); fin(grip, [(-6, 1.4), (0, 2.2), (6, 1.4), (3.4, 4.2), (0, 7.6), (-3.4, 4.2)], .9, 'wedge')
for s, j in ((1, up_), (-1, lo_)):
    rib(j, [(s * 5, .5, 2.2, 1.5), (s * 11, .4, 2.6, 1.4), (s * 18, -1.8, 2.3, 1.2), (s * 24.6, -5.6, 1.7, 1.0), (s * 30, -10.4, 1.0, .7), (s * 33, -14.4, .1, .1)], 'wblade')
    for k, (y, z, l, h) in enumerate(((8, 2.4, 13, 4.2), (15, 1.4, 13, 2.6), (22, -1.6, 11.5, -.4))): fin(j, [(s * (y - 3), z - 1), (s * (y + 3), z - 1.6), (s * (y + l * .7), z + h * .2 - 1.4), (s * (y + l), z + h), (s * (y + l * .4), z + h * .75 + 1.6), (s * (y - 1), z + 2.6)], .5, 'wwhite' if k % 2 else 'wleaf')

# ---------------------------------------------------------------- one sword of the rain: small, few faces, there are many of them
model('wind_rain_sword'); g = bone('sword', -1, 0, 0, 0)
def dia(a, b): return [(a, 0), (0, b), (-a, 0), (0, -b)]
along(g, [(-11, dia(.1, .1)), (-9.6, dia(1.5, 1.3)), (-8.2, dia(.6, .6)), (1, dia(.75, .75))], 'wdark', (False, False)); along(g, [(1, dia(1.5, 1.0)), (4, dia(3.6, 1.2)), (10, dia(2.3, 1.0)), (28, dia(3.0, 1.0)), (40, dia(.1, .1))], 'wrain', (False, False)); cut(g, [(-9.0, -3.2), (-2.0, -1.6), (2.0, -1.6), (9.0, -3.2), (3.0, 1.6), (0, 3.4), (-3.0, 1.6)], 1.6, 'wwhite', rot=(90, 0, 0), at=(0, 0, 1.2), up=Z, back=True)

# ---------------------------------------------------------------- the ark: a clinker boat of white wind, a quill for a prow. Its deck lies at y 0; the wings that carry it are drawn by the spell
model('wind_ark'); g = bone('hull', -1, 0, 0, 0)
RIB = [(-37, 3.0, 2, 15), (-30, 8.4, -4.6, 8.4), (-16, 13.6, -7.6, 5), (2, 15.2, -8.4, 4.4), (18, 13.0, -7.8, 5.2), (30, 7.6, -5, 9), (38, 2.4, 1.6, 16)]
def strake(s, v0, v1, off, mat):
    rows = []
    for z, w_, lo, hi in RIB:
        def at(v): return V((s * (w_ * min(1, (v * 1.5) ** .6 if v > 0 else 0) + off), lo + (hi - lo) * v ** 1.25, z))
        a, b = at(v0), at(v1); rows.append([a + V((-s * .9, .0, 0)), a, b, b + V((-s * .9, 0, 0))])
    put(g, loft('strake', rows, None, (False, False), closed=False), mat, (0, 6, 0))
for s in (1, -1):
    strake(s, 0, .34, 0, 'wdark'); strake(s, .30, .68, .5, 'wwhite'); strake(s, .64, 1.0, 1.0, 'wleaf')
    put(g, loft('rail', [[V((s * (w_ + 1.6 + a), hi + b, z)) for a, b in ((-1.7, -.6), (.7, -.9), (1.0, .7), (-1.4, 1.0))] for z, w_, lo, hi in RIB], None, (True, True)), 'wedge', (0, 0, 0))
    for z, w_ in ((-22, 11.8), (-8, 14.6), (6, 14.6), (20, 12.2)): cut(g, [(-3, -3.4), (3, -3.4), (3.4, 1.8), (0, 4.2), (-3.4, 1.8)], 1.2, 'wedge', rot=(-8, s * 90, 0), at=(s * (w_ + 1.6), 2.2, z))          # shields along the rail
    for k, (z, y, l, q) in enumerate(((31, 9, 17, 38), (34, 13, 19, 52), (36.5, 17, 20, 66))): cut(g, [(-2.6, -1), (2, -1.6), (l * .6, -1), (l, 1.2), (l * .5, 2.0), (-1.8, 1.6)], 1.0, ('wleaf', 'wwhite', 'wedge')[k], back=True, only=Euler((0, math.radians(-90 + s * 16), 0)).to_matrix().to_4x4() @ Euler((0, 0, math.radians(q))).to_matrix().to_4x4(), at=(s * (3.4 - k), y, z))
    for k, (z, y, l, q) in enumerate(((-31, 9, 13, 150), (-35, 14, 14, 128))): cut(g, [(-2.6, -1), (2, -1.6), (l * .6, -1), (l, 1.2), (l * .5, 2.0), (-1.8, 1.6)][::-1], 1.0, ('wleaf', 'wwhite')[k], back=True, only=Euler((0, math.radians(-90 - s * 18), 0)).to_matrix().to_4x4() @ Euler((0, 0, math.radians(q))).to_matrix().to_4x4(), at=(s * (3.2 - k), y, z))
for k, x in enumerate((-10, -5, 0, 5, 10)):          # the deck, five planks that end where the hull narrows
    l0, l1 = (-20, 21) if abs(x) == 10 else (-28, 28) if x else (-33, 33); put(g, obj('plank', [V((x - 2.4, 0, l0)), V((x + 2.4, 0, l0)), V((x + 2.4, 0, l1)), V((x - 2.4, 0, l1))], [(0, 3, 2, 1)], None), 'wdeck' if k % 2 else 'wdark', (0, -99, 0), up=Z)
put(g, bl.sweep('prow', [(0, 1, 36), (0, 10, 42), (0, 20, 45), (0, 29, 43), (0, 34, 37)], [(1.2, 0), (0, 1.6), (-1.2, 0), (0, -1.6)], None, scale=[1.5, 1.5, 1.2, .9, .1], up=(1, 0, 0), caps=(False, False)), 'wedge'); put(g, bl.sweep('stern', [(0, 1, -35), (0, 10, -40), (0, 20, -41), (0, 27, -37)], [(1.2, 0), (0, 1.6), (-1.2, 0), (0, -1.6)], None, scale=[1.5, 1.4, 1.1, .1], up=(1, 0, 0), caps=(False, False)), 'wedge')
put(g, bl.sweep('keel', [(0, 1.6, -37), (0, -5.6, -30), (0, -9, -14), (0, -9.6, 2), (0, -9, 18), (0, -5.8, 30), (0, 1.4, 38)], [(1, 0), (0, 1.2), (-1, 0), (0, -1.2)], None, up=(1, 0, 0), caps=(False, False)), 'wleaf')

# ---------------------------------------------------------------- Saint Zephyr: worn over the armour of Zephyr, which stays as it is. OUR OWN DESIGN: the wind reaches over to his right side, a halo of quills opens behind the head
model('wind_saint_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1, -1))
for k, (a, l) in enumerate(((-128, 7), (-100, 10), (-72, 13), (-46, 11), (-22, 15), (2, 19), (26, 15), (50, 11), (76, 13), (104, 10), (132, 7))):
    R_ = Euler((0, 0, math.radians(-a))).to_matrix().to_4x4(); ob = cut(head, [(-1.0, 0), (1.0, 0), (1.9, l * .45), (.9, l * .8), (0, l), (-.9, l * .8), (-1.9, l * .45)], 1.0, 'zpale' if k % 2 else 'zmid', back=True, only=R_, at=(math.sin(math.radians(a)) * 9, 28 + math.cos(math.radians(a)) * 9, -6.4))
for k in range(9): a = math.radians(-112 + 28 * k); cut(head, [(-1.7, -.7), (1.7, -.7), (1.7, .7), (-1.7, .7)], 1.0, 'zink', back=True, only=Euler((0, 0, -a)).to_matrix().to_4x4(), at=(math.sin(a) * 8, 28 + math.cos(a) * 8, -6.4))
lame(ar, -1, [(5.4, 22.4), (8.0, 22), (9.3, 19.8), (9.2, 17.6)], 2.9, 'zmid', core=(5.9, 18.4), ends=False); lame(ar, -1, [(3.3, 23.4), (5.4, 25.3), (8.4, 24.6), (10.0, 21.9), (10.0, 20.2)], 3.3, 'zdeep'); cut(ar, [(-2.6, -.6), (1.6, -1.2), (3.4, .4), (9.2, 3.2), (3.0, 2.6), (-1.6, 1.8)], .9, 'zpale', back=True, rot=(0, 112, 8), at=(-8.6, 23.6, -1.2))
shell(ar, [octo(16.3, 2.2, 2.2, .3, -6), octo(23, 2.2, 2.2, .3, -6)], 'zink'); limb(ar, -6, 13.4, 16.7, 2.3, 2.6, 'zdeep', 'zpale'); knuckles(ar, -1, 'zink', 'zmid')
limb(lr, -2, 2.4, 6.2, 2.3, 2.45, 'zdeep', 'zpale', d=(2.4, 2.5)); knee(lr, -1, 7.6, 2.6, 'zmid'); boot(lr, -1, 'zink', 'ztoe', 'zpale'); tasset(hip, -1, -2.4, 12.2, 2.75, 3.8, 6.2, 'zdeep', (-7, 0, -3)); tasset(hip, -1, -4.6, 12.3, .1, 4.8, 7, 'zmid', (0, -90, -7))
wingarm(-1, w[1][1], w[1][2], 'zdeep', 'zpale', 1.0)

# ---------------------------------------------------------------- what the wind tears out of the ground, as it was
exec(open(__file__.replace('forge.py', 'models.py')).read().split("# ---- what the wind tears out of the ground\n")[1].split('import spell_lib')[0])
for f in sl.F: P.append(dict(model=f['model'], bone=f['bone'], p=f['p'], n=f['n'], mat=None, box=f, id=f['id']))

# ---------------------------------------------------------------- pixels
def flatten(q):
    n = q['n'].normalized(); u = q['up'] - n * q['up'].dot(n)
    if u.length < .25: u = V((0, 0, -1)); u = u - n * u.dot(n)
    if u.length < .25: u = V((0, 1, 0)) - n * n.y
    u.normalize(); r = u.cross(n); a = [(p.dot(r), p.dot(u)) for p in q['p']]; x0, y0 = min(p[0] for p in a), min(p[1] for p in a); w, h = max(p[0] for p in a) - x0, max(p[1] for p in a) - y0; q['size'] = (max(1, round(w * K)), max(1, round(h * K))); W, H = q['size']
    q['flat'] = [((p[0] - x0) / max(w, 1e-6) * W, H - (p[1] - y0) / max(h, 1e-6) * H) for p in a]
def colour(q, light):
    h, w = light.shape; g = sl.seed(q['id']); field, trim, style = MAT[q['mat']]; y, x = np.mgrid[0:h, 0:w] + .5; F, T = sl.R[field], sl.R[trim]; pts = q['flat']; n = len(pts); small = min(w, h)
    d = np.full((h, w), 99.); face = np.zeros((h, w)); kind = np.zeros((h, w), int)          # the nearest edge that counts, whether it looks up, whether it is a ridge
    cx, cy = sum(p[0] for p in pts) / n, sum(p[1] for p in pts) / n
    for k in range(n):
        if q['edge'][k] == 0: continue
        (ax, ay), (bx, by) = pts[k], pts[(k + 1) % n]; L = math.hypot(bx - ax, by - ay)
        if L < .5: continue
        t = np.clip(((x - ax) * (bx - ax) + (y - ay) * (by - ay)) / L ** 2, 0, 1); e = np.hypot(x - ax - t * (bx - ax), y - ay - t * (by - ay)); nx, ny = (by - ay) / L, (ax - bx) / L
        if (cx - ax) * nx + (cy - ay) * ny > 0: nx, ny = -nx, -ny
        new = e < d; d = np.where(new, e, d); face = np.where(new, -ny * .8 - nx * .3, face); kind = np.where(new, q['edge'][k], kind)
    ns = sl.noise(g, h, w, 5) - .5; gr = g.random((h, w)) - .5; v = .46 + ns * .22 + gr * .05 + .16 * (.5 - y / h); out = None; push = .85; rim = np.zeros((h, w), bool); tv = v
    if style in ('plate', 'plain'):
        ridge = kind == 1; rim = ridge & (d < 1.02) & (face > -.75 if small < 9 else True); tv = .56 + .42 * face + ns * .1
        if small <= 3: rim = np.full((h, w), max(q['edge']) > 0); tv = .46 + .40 * (q['n'].y * .6 + q['n'].x * .25 + .25) + ns * .1
        v = v - .26 * (ridge & ~rim & (d < 2.02) & (small >= 7)) - .26 * ((kind == -1) & (d < 1.2)) + .16 * (ridge & (d >= 2.02) & (d < 3.1) & (small >= 9) & (face > .2))
        if style == 'plate' and small >= 13: s = y - h * .56 - 2.2 * np.sin(x * 6.283 / max(w, 14) * 1.5 + q['id']); s2 = s - 3; core = d > 4; v = v - .24 * core * (np.abs(s) < .6) + .16 * core * (np.abs(s - 1) < .5) - .18 * core * (np.abs(s2) < .5) * (x > w * .35)          # a wind line cut into the plate
        if style == 'plain': v = v + .10
    elif style == 'blade':          # edge bright, then steel with long brushed lines, the middle dark
        v = .50 + (sl.grain(g, h, w, 26, 1.6) - .5) * .34 + gr * .04; rim = (kind == 1) & (d < 1.1); tv = .78 + .2 * face
        if small >= 4: v = v - .22 * ((kind == 1) & (d >= 1.1) & (d < 2))
    elif style == 'bands': v = .42 + .26 * (y % 4 < 1) + .08 * (y % 4 >= 1) * (y % 4 < 2) - .22 * (y % 4 >= 3) + gr * .08; rim = (kind == 1) & (d < 1) & (small > 5) & (h < 6)
    elif style == 'cloth': n_ = sl.grain(g, h, w, 24, 3); v = .44 + (n_ - .5) * .5 + .12 * (.5 - y / h); rim = (d < 1.4) & (kind == 1) & (y > h * .6); tv = .5 + ns * .3
    elif style == 'fur': n_ = sl.grain(g, h, w, 7, 1.5); v = .50 + (n_ - .5) * .75 + .22 * (.5 - y / h) - .2 * (d < .8) * (y > h * .7); push = 1.0
    elif style == 'gem': v = .62 + .3 * face * (d < 1.2) + .25 * ((x < w * .5) & (y < h * .5)) - .2 * (y > h * .7); push = .5
    pick = lambda R_, v_: R_[(np.clip(v_ + (light - .55) * push, 0, .999) * len(R_)).astype(int)]
    return np.clip(np.where(rim[..., None], pick(T, tv), pick(F, v)), 0, 255)
def split(q):
    """a polygon with many corners as quads and triangles"""
    n = len(q['p'])
    if n == 4: return [(0, 1, 2, 3)]
    if n == 3: return [(0, 1, 2, 2)]
    bm = bmesh.new(); vs = [bm.verts.new(p) for p in q['p']]; f = bm.faces.new(vs); bm.verts.index_update(); bmesh.ops.triangulate(bm, faces=[f]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=3.1, angle_shape_threshold=3.1); r = [tuple(v.index for v in g.verts) for g in bm.faces]; bm.free(); return [t + t[-1:] if len(t) == 3 else t for t in r]
FEATHER = (32, 176, 332)          # width, height, first row of the painted feathers: four of green wind, four of frosted wind
def quillpaint(k, cold, h=0, field='zdeep', tips='zmid', light='zpale', ink='zink'):
    """one feather of wind: brush hairs that run together at the root and fray apart at the tip, a dark rim, its trailing edge pale and torn"""
    w = FEATHER[0]; h = h or FEATHER[1]; g = np.random.default_rng(900 + k * 7 + cold); y, x = np.mgrid[0:h, 0:w] + .5; v = y / h; mid = w / 2 + 1.6 * np.sin(v * 3 + k); half = (w / 2 - (2.5 if cold else 4)) * (.40 + .60 * np.sin(np.pi * np.clip(.10 + .66 * v, 0, 1))) * (1 if cold else 1 - .32 * v ** 2); u = (x - mid) / half
    n = 6 if cold else 9; mask = np.zeros((h, w), bool); tone = np.zeros((h, w)); frost = np.zeros((h, w), bool)
    for i in range(n):
        c = -1 + (2 * i + 1) / n; a = abs(c + .15); end = (.93 - .20 * a if cold else .98 - .34 * a) + g.uniform(-.07, .03); fray = np.clip((v - (.70 if cold else .50)) / .4, 0, 1); drift = c * (1 + (.10 if cold else .75) * fray ** 1.5) + .05 * fray * np.sin(v * 17 + i * 2)
        wide = (1 / n) * (1.25 - (.55 if cold else .95) * fray) * np.clip((end - v) * (16 if cold else 7), 0, 1); on = np.abs(u - drift) < wide; mask |= on; hair = sl.grain(g, h, w, 34, 1.3); t = .50 + .24 * (i % 3 - 1) + (hair - .5) * .55 + .25 * np.clip(u, -1, 1) - .75 * np.clip(.26 - v, 0, 1) * 2 + (.20 if cold else .42) * v; tone = np.where(on, t, tone); frost |= on & (((v > end - .07 - .08 * g.random()) | (u > .76)) if cold else ((v > end - .26) & (hair > .30)))
    mask |= (np.abs(u) < .30) & (v < .7); pad = np.pad(mask, 1); near_ = pad[:-2, 1:-1] | pad[2:, 1:-1] | pad[1:-1, :-2] | pad[1:-1, 2:]; edge = near_ & ~mask; edge &= ~(np.cumsum(mask, 1) > 0) | ~(np.cumsum(mask[:, ::-1], 1)[:, ::-1] > 0) | (v < .5);      # ink only round the outside, clear air between the frayed hairs
    inner = mask & ~(pad[1:-1, 2:]); R0 = np.vstack([sl.R['bdeep'][1:], sl.R['brim'][2:4]]) if cold else np.vstack([sl.R[field][1:], sl.R[tips][4:6]])
    c = R0[(np.clip(tone, 0, .999) * len(R0)).astype(int)]; pale = sl.R['brim' if cold else light]; c = np.where((frost | (inner & (v > .25)))[..., None], pale[3 + np.kron(g.random((h // 8 + 1, w // 2 + 1)) > .5, np.ones((8, 2), int))[:h, :w]], c); quill = (np.abs(x - mid) < 1.1) & (v < .62) & mask; c = np.where(quill[..., None], pale[2], c); c = np.where(edge[..., None], sl.R['bink' if cold else ink][1], c)
    out = np.zeros((h, w, 4), np.uint8); out[..., :3] = np.clip(c, 0, 255); out[..., 3] = np.where(mask | edge, 250, 0); return out
def finish():
    for q in P:
        if q['mat'] is None: q['size'] = q['box']['size']; w, h = q['size']; q['flat'] = [(0, h), (w, h), (w, 0), (0, 0)]
        else: flatten(q)
    seen = {}          # the two new forms: what is the same on the left and on the right shares its pixels
    for q in P:
        if q['model'] not in ('wind_euros_armour', 'wind_notos_armour', 'wind_longbow', 'wind_bulwark', 'wind_hawk', 'wind_white_bow', 'wind_ark', 'wind_saint_armour'): continue
        q['at'] = [(round(abs(p[0]), 2), round(p[1], 2), round(p[2], 2)) for p in q['p']]; key = (q['model'], q['mat'], tuple(sorted(q['at']))); one = seen.setdefault(key, q)
        if one is not q and len(set(q['at'])) == len(q['at']): q['twin'] = one; q['size'] = one['size']; q['flat'] = [one['flat'][one['at'].index(a)] for a in q['at']]
    x = y = row = 0
    for q in sorted((q for q in P if 'twin' not in q), key=lambda q: (-q['size'][1], -q['size'][0])):
        w, h = q['size']
        if x + w > SIZE: x = 0; y += row; row = 0
        q['uv'] = (x, y); x += w; row = max(row, h)
    for q in P: q['uv'] = q['twin']['uv'] if 'twin' in q else q['uv']
    assert y + row <= FEATHER[2], y + row; print('sheet rows', y + row)
    for o in list(bpy.data.objects): bpy.data.objects.remove(o)
    order = list(dict.fromkeys(q['model'] for q in P)); vs, fs, uv = [], [], []
    for q in P:
        i = len(vs); (a, b), pts = q['uv'], q['flat']; off = V((order.index(q['model']) * 200, 0, 0)); vs += [V(p) + off for p in q['p']]; fs.append(tuple(range(i, i + len(q['p'])))); uv += [((a + u) / SIZE, 1 - (b + v) / SIZE) for u, v in pts]
    me = bpy.data.meshes.new('forms'); me.from_pydata(vs, [], fs); lay = me.uv_layers.new(name='uv')
    for i, u in enumerate(uv): lay.data[i].uv = u
    ob = bpy.data.objects.new('forms', me); sc = bpy.context.scene; sc.collection.objects.link(ob); im = bpy.data.images.new('light', SIZE, SIZE, float_buffer=True); im.colorspace_settings.name = 'Non-Color'
    mt = bpy.data.materials.new('m'); mt.use_nodes = True; nt = mt.node_tree; nt.nodes['Principled BSDF'].inputs['Base Color'].default_value = (.8, .8, .8, 1); nt.nodes['Principled BSDF'].inputs['Roughness'].default_value = 1; tn = nt.nodes.new('ShaderNodeTexImage'); tn.image = im; nt.nodes.active = tn; me.materials.append(mt)
    def sun(d, e, a): l = bpy.data.lights.new('s', 'SUN'); l.energy = e; l.angle = a; o = bpy.data.objects.new('s', l); o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = V(d).to_track_quat('-Z', 'Y'); sc.collection.objects.link(o)
    sun((-.45, -.95, -.75), 2.1, .5); sun((.8, -.2, .5), .5, .8); wd = bpy.data.worlds.new('w'); sc.world = wd; wd.use_nodes = True; bg = wd.node_tree.nodes['Background']; bg.inputs[0].default_value = (1, 1, 1, 1); bg.inputs[1].default_value = .62
    sc.cycles.samples = 24; sc.render.bake.margin = 2; bpy.context.view_layer.objects.active = ob; ob.select_set(True); bpy.ops.object.bake(type='COMBINED', pass_filter={'DIRECT', 'INDIRECT', 'DIFFUSE'})
    lit = np.array(im.pixels[:]).reshape(SIZE, SIZE, 4)[::-1, :, 0]; lit = np.clip(np.clip(lit, 0, 1.3) ** .75 * .80, .26, 1); sheet = np.zeros((SIZE, SIZE, 4), np.uint8); g = sl.seed('burn')
    for q in P:
        if 'twin' in q: continue
        (a, b), (w, h) = q['uv'], q['size']; l = lit[b:b + h, a:a + w]; sheet[b:b + h, a:a + w, :3] = sl.paint(q['box'], l) if q['mat'] is None else colour(q, l); sheet[b:b + h, a:a + w, 3] = np.kron(g.integers(236, 256, (h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    for k in range(8): sheet[FEATHER[2]:FEATHER[2] + FEATHER[1], k * 32:k * 32 + 32] = quillpaint(k, k > 3)
    for k in range(4): sheet[397:511, 256 + k * 32:288 + k * 32] = quillpaint(k + 4, False, 114, 'erust', 'ecop', 'ecop', 'emoss')          # rust brown ones for Euros
    for k in range(4): sheet[397:511, 384 + k * 32:416 + k * 32] = quillpaint(k + 4, False, 114, 'wdark', 'wwhite', 'wwhite', 'zink')          # white ones: hawk and ark
    with open(OUT + '/wind_man.txt', 'w') as o: player(o, sheet)
    exec(open(__file__.replace('forge.py', 'sylph.py')).read(), {'sheet': sheet, 'OUT': OUT, 'SIZE': SIZE})
    from PIL import Image; Image.fromarray(sheet).save(OUT + '/magic_kit_draft.png', optimize=True); count = {}
    for m in order:
        ids = [i for i, b in enumerate(B) if b[0] == m]
        with open(f'{OUT}/{m}.txt', 'w') as o:
            for i in ids: _, n, p, at = B[i]; o.write('b %s %d %.3f %.3f %.3f\n' % (n, -1 if p < 0 else ids.index(p), *at))
            for q in P:
                if q['model'] != m: continue
                (a, b), (w, h) = q['uv'], q['size']
                for t in split(q): count[m] = count.get(m, 0) + 1; o.write('q %d ' % ids.index(q['bone']) + ' '.join('%.3f %.3f %.3f %.5f %.5f' % (*q['p'][k], (a + min(max(q['flat'][k][0], .03), w - .03)) / SIZE, (b + min(max(q['flat'][k][1], .03), h - .03)) / SIZE) for k in t) + '\n')
    print(count, 'faces')
    for m in order: print(m, {n: sum(len(split(q)) for q in P if q['model'] == m and B[q['bone']][1] == n) for n in dict.fromkeys(B[q['bone']][1] for q in P if q['model'] == m)}); im.pack(); bpy.ops.wm.save_as_mainfile(filepath=OUT + '/../wind_forms.blend')
# ---------------------------------------------------------------- the teacher's sword: plain work, a broad straight blade that has been ground many times, iron bar, leather
model('wind_plain_sword'); g = bone('sword', -1, 0, 0, 0)
along(g, [(-12, ei(1.05, .8)), (-5, ei(1.35, .8)), (2.4, ei(1.15, .8))], 'fwrap', (False, False)); along(g, [(-14.6, ei(1.0)), (-13.8, ei(1.9)), (-12.2, ei(1.9)), (-11.6, ei(1.1))], 'firon')
along(g, [(4.4, hexa(3.0, 1.0, .9)), (12, hexa(2.8, 1.0, .85)), (34, hexa(2.6, .95, .8)), (44, hexa(2.3, .8, .6)), (52, hexa(.10, .06, .03, .7))], lambda c: 'fflat' if abs(c.x) < .30 else 'fsteel')
put(g, bl.box('bar', (13.0, 2.0, 2.2), (0, 0, 3.4)) if hasattr(bl, 'box') else loft('bar', [[V((x, -1.0, 2.2)), V((x, 1.0, 2.2)), V((x, 1.0, 4.4)), V((x, -1.0, 4.4))] for x in (-6.5, 6.5)], None, (True, True)), 'firon', up=Z)
for s in (1, -1): put(g, loft('knob', [[V((s * x, -h, 3.3 - h)), V((s * x, h, 3.3 - h)), V((s * x, h, 3.3 + h)), V((s * x, -h, 3.3 + h))][::s] for x, h in ((5.6, 1.5), (7.6, 1.5))], None, (True, True)), 'fsteel', up=Z)

finish()
