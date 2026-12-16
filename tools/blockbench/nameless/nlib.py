"""Small shared library for the Nameless (Lich) model: bone tree, cube list, texture atlas packer, .bbmodel writer.
Rule 15 fallback: the .bbmodel is written by a script (Blockbench cannot be driven by hand in this session); every render is made
by opening that file in the real web Blockbench (tools/blockbench/nameless/shot.js). Units: 1 unit = 1/16 block, y up, front = -z."""
import base64, io, json, os, sys, uuid, zlib
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_characters import paint_cube, element, hsh, tone, mixc          # reused: box-UV painter + element writer


class Model:
    def __init__(self, name, size=256):
        self.name, self.size = name, size
        self.bones = {}        # name -> dict(parent, pivot, rot)
        self.parts = []
        self.bone('root', None, (0, 0, 0))

    def bone(self, name, parent, pivot, rot=(0, 0, 0)):
        self.bones[name] = dict(parent=parent, pivot=tuple(pivot), rot=tuple(rot)); return name

    def cube(self, name, bone, f, t, color, pat=None, rot=None, org=None, trim=None, hang=0, inf=0, lod='all', glow=None):
        """lod: 'all' = near and far model, 'near' = only the near model, 'far' = only the far copy.  glow: colour or fn for the glow skin."""
        assert bone in self.bones, bone
        f, t = tuple(f), tuple(t)
        assert all(t[i] > f[i] for i in range(3)), name
        self.parts.append(dict(name=name, bone=bone, f=f, t=t, rot=rot, org=org, color=color, pat=pat, trim=trim, hang=hang, inf=inf, lod=lod, glow=glow))

    def mirror(self, name, bone_l, bone_r, f, t, color, pat=None, rot=None, org=None, **kw):
        """f/t given for the +x side (character's left). Makes name_l there and name_r mirrored on -x (character's right = -x like the player model)."""
        self.cube(name + '_l', bone_l, f, t, color, pat, rot, org, **kw)
        self.cube(name + '_r', bone_r, (-t[0], f[1], f[2]), (-f[0], t[1], t[2]), color, pat,
                  None if rot is None else (rot[0], -rot[1], -rot[2]), None if org is None else (-org[0], org[1], org[2]), **kw)

    def select(self, lod):
        return [p for p in self.parts if p['lod'] in ('all', lod)]

    def layout(self, parts):
        x = y = row = 0; spots = []
        for p in parts:
            w, h, d = (max(1, int(round(p['t'][i] - p['f'][i]))) for i in (0, 1, 2))
            sw, sh = 2 * (w + d), d + h
            if x + sw > self.size: x, y, row = 0, y + row, 0
            assert y + sh <= self.size, 'atlas full at ' + p['name']
            spots.append((x, y, w, h, d)); x += sw; row = max(row, sh)
        return spots

    def paint(self, parts, spots, glow=False):
        im = Image.new('RGBA', (self.size, self.size), (0, 0, 0, 0))
        for p, (x, y, w, h, d) in zip(parts, spots):
            seed = zlib.crc32(p['name'].encode()) % 97
            if not glow:
                paint_cube(im, x, y, w, h, d, p['color'], p['pat'], p['trim'], p['hang'], seed)
            elif p['glow'] is not None:
                paint_glow(im, x, y, w, h, d, p['glow'])
        return im

    def bbmodel(self, lod='near', tex_im=None, name=None, pose=None, extra=None):
        """extra: list of (name, from, to, rgb) plain reference cubes (own tiny texture area) appended at root"""
        parts = self.select(lod); spots = self.layout(parts)
        im = tex_im if tex_im is not None else self.paint(parts, spots)
        els = []
        for p, (x, y, w, h, d) in zip(parts, spots):
            els.append(element(p['name'], p['f'], p['t'], (x, y), p['inf'], p['rot'], p['org']))
        groups = {n: dict(name=n, origin=list(b['pivot']), rotation=list((pose or {}).get(n, b['rot'])), color=0, uuid=str(uuid.uuid4()), export=True, isOpen=True, visibility=True, children=[])
                  for n, b in self.bones.items()}
        used = {p['bone'] for p in parts}
        for p, e in zip(parts, els): groups[p['bone']]['children'].append(e['uuid'])
        def keep(n): return n in used or any(keep(c) for c, b in self.bones.items() if b['parent'] == n)
        for n, b in self.bones.items():
            if b['parent'] and keep(n): groups[b['parent']]['children'].append(groups[n])
        if extra:                                      # reference figure: painted into a free strip at the bottom of the atlas
            ex = self.size - 40; xx = 0
            for n, f, t, rgb in extra:
                w, h, d = (max(1, int(round(t[i] - f[i]))) for i in (0, 1, 2))
                if xx + 2 * (w + d) > self.size: break
                paint_cube(im, xx, ex, w, h, d, rgb); e = element(n, f, t, (xx, ex)); els.append(e); groups['root']['children'].append(e['uuid']); xx += 2 * (w + d)
        buf = io.BytesIO(); im.save(buf, 'PNG'); S = self.size
        m = {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name or self.name, 'resolution': {'width': S, 'height': S},
             'elements': els, 'outliner': [groups['root']],
             'textures': [{'path': '', 'name': (name or self.name) + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True,
                           'internal': True, 'saved': False, 'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}
        return m, im


def paint_glow(im, u, v, w, h, d, g):
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for f, (x0, y0, fw, fh) in faces.items():
        for j in range(fh):
            for i in range(fw):
                c = g(f, i, j, fw, fh) if callable(g) else g
                if c: im.putpixel((x0 + i, y0 + j), tuple(c[:3]) + (255,))


def quad_count(parts):
    """upper bound: 6 faces per cube"""
    return 6 * len(parts)
