"""Bakes the mod's own models (read only) to plain lists of quads for the film: python geo.py. One line = u v x y z of four corners, in blocks, player at 0,0,0 looking along +x, right = +z."""
import json, math, numpy as np
R = '/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/'
def rot(r):                                                         # model space: right-handed, x to the player's right, front -z
    a, b, c = (math.radians(v) for v in (-r[0], -r[1], r[2])); X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); Y = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]]); Z = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]]); return Z @ Y @ X
def flip(p): return np.array([-p[0], p[1], p[2]], float)
def bake(name, out, clip=None, sec=0, scale=1):
    g = json.load(open(R + f'geo/entity/{name}.geo.json'))['minecraft:geometry'][0]; w, h = g['description']['texture_width'], g['description']['texture_height']; bones = {b['name']: b for b in g['bones']}
    an = json.load(open(R + f'animations/entity/{name}.animation.json'))['animations'][clip]['bones'] if clip else {}
    def anim(n):
        k = an.get(n, {}).get('rotation')
        if not k: return [0, 0, 0]
        if isinstance(k, list): return k
        t = sorted((float(a), v if isinstance(v, list) else v.get('post', v.get('pre'))) for a, v in k.items()); return [float(np.interp(sec, [a for a, _ in t], [v[i] for _, v in t])) for i in range(3)]
    def up(b, p):
        while b:
            r = np.add(b.get('rotation', [0, 0, 0]), anim(b['name']));
            if any(r): c = flip(b['pivot']); p = rot(r) @ (p - c) + c
            b = bones.get(b.get('parent'))
        return p
    lines = []
    for b in g['bones']:
        for q in b.get('cubes', []):
            o, s = np.array(q['origin'], float), np.array(q['size'], float); i = q.get('inflate', 0); x0, x1 = -(o[0] + s[0]) - i, -o[0] + i; y0, y1, z0, z1 = o[1] - i, o[1] + s[1] + i, o[2] - i, o[2] + s[2] + i
            F = {'north': ((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)), 'south': ((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)), 'east': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)), 'west': ((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)), 'up': ((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)), 'down': ((x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0))}
            uv = q['uv']
            if isinstance(uv, list): W, H, D = s; u, v = uv; uv = {'up': dict(uv=[u + D, v], uv_size=[W, D]), 'down': dict(uv=[u + D + W, v], uv_size=[W, D]), 'west': dict(uv=[u + D + W, v + D], uv_size=[D, H]), 'east': dict(uv=[u, v + D], uv_size=[D, H]), 'north': dict(uv=[u + D, v + D], uv_size=[W, H]), 'south': dict(uv=[u + D + W + D, v + D], uv_size=[W, H])}
            for f, c in F.items():
                if f not in uv: continue
                (u, v), (a, e) = uv[f]['uv'], uv[f]['uv_size']; T = ((u, v), (u + a, v), (u + a, v + e), (u, v + e)); row = []
                for p, (tu, tv) in zip(c, T):
                    p = np.array(p, float)
                    if q.get('rotation'): k = flip(q['pivot']); p = rot(q['rotation']) @ (p - k) + k
                    p = up(b, p) / 16 * scale; row += [tu / w, tv / h, -p[2], p[1], p[0]]
                lines.append(' '.join(f'{x:.4f}' for x in row))
    open(f'geo/{out}.txt', 'w').write('\n'.join(lines)); print(out, len(lines))
bake('firecast_dragon', 'dragon0', 'breathe', 0, .5); bake('firecast_dragon', 'dragon1', 'breathe', 1.0, .5)
for n in 'chest skirt pauldron_r pauldron_l vambrace_r vambrace_l gauntlet_r gauntlet_l greave_r greave_l helm wing_r wing_l tail'.split(): bake('flame_arm_' + n, 'flame_arm_' + n)
for n in 'pauldron_l arm_l claws_l chest flames_l flames_r mane cape'.split(): bake('spiritdive_arm_fire_' + n, 'spiritdive_arm_fire_' + n)

for k in range(8): bake('flame_phoenix', f'phoenix{k}', 'fly', .9 * k / 8, 1.65)
