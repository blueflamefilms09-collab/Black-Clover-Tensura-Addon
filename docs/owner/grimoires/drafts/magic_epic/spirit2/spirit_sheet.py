"""Builds tex/magic_kit_draft.png out of forge.py's sheet: every wind form in its own greens and as light instead of painted plate; the owner's items spirit_of_zephyr / _boreas / _euros brought over as they are (body + glow);
the crowns and the cross from lights.py. python spirit_sheet.py"""
import re, numpy as np
from PIL import Image
RES = '/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/'; FIG = 'assets/anime_multiverse/paint_figures/'; S = 1024
sheet = np.array(Image.open('out/magic_kit_draft.png').convert('RGBA')); src = sheet.astype(float)
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
#            shadow           body            light           rim
GREENS = {'wind_zephyr_armour': '3E9E48 63C463 8DE583 B8F9A2 E6FFCE FFFFF0', 'wind_saint_armour': '4CAE52 74D26E A0EE90 C8FFB2 EFFFD8 FFFFF4',
          'wind_boreas_armour': '1E7A3E 58AE58 9CD672 CDEE92 EEFFBE FFFFE8', 'wind_euros_armour': '3C8A2A 62B238 8CD252 B8EC80 E4FDBC FFFFEC', 'wind_longbow': '3C8A2A 62B238 8CD252 B8EC80 E4FDBC FFFFEC',
          'wind_notos_armour': '1B8A6C 36AE88 62CEA6 9CEBC8 D4FFE8 F8FFFA', 'wind_bulwark': '1B8A6C 36AE88 62CEA6 9CEBC8 D4FFE8 F8FFFA'}
def rows(name, folder='out/'): return [l.split() for l in open(folder + name + '.txt')]
def light(mask, pal):
    r = ramp(pal); l = src[..., :3] @ (.3, .55, .15) / 255; v = l[mask]; lo, hi = np.percentile(v, 4), np.percentile(v, 96); k = np.clip((l - lo) / (hi - lo), 0, 1)
    soft = sum(np.roll(np.roll(k, a, 0), b, 1) for a in (-1, 0, 1) for b in (-1, 0, 1)) / 9; k = np.where(k > .82, k, .35 * k + .65 * soft); k = (.16 + .84 * k) * (len(r) - 1); i = np.minimum(k.astype(int), len(r) - 2); f = (k - i)[..., None]
    sheet[..., :3][mask] = (r[i] * (1 - f) + r[i + 1] * f)[mask]
for name, pal in GREENS.items():
    mask = np.zeros((S, S), bool); q = [r for r in rows(name) if r[0] == 'q']
    for r in q:
        a = np.array(r[2:], float).reshape(4, 5)[:, 3:] * S; x0, y0 = np.floor(a.min(0)).astype(int); x1, y1 = np.ceil(a.max(0)).astype(int); mask[y0:y1, x0:x1] = True
    light(mask, pal)
    head = {'wind_zephyr_armour': 2, 'wind_boreas_armour': 2}.get(name)        # their crowns are the thin bars of the pictures now
    open(FIG + name + '.txt', 'w').writelines(' '.join(r) + '\n' for r in rows(name) if not (r[0] == 'q' and int(r[1]) == head))
mask = np.zeros((S, S), bool); mask[398:512, 256:384] = sheet[398:512, 256:384, 3] > 0; light(mask, '3C8A2A 62B238 8CD252 B8EC80 E4FDBC FFFFEC')      # the feathers of Euros' falcon
def item(name, x0, y0, bows=False):
    P = RES + 'textures/entity/weapon/' + name; body = np.array(Image.open(P + '.png').convert('RGBA')).astype(float); glow = np.array(Image.open(P + '_glow.png').convert('RGBA')).astype(float)
    body[..., :3] = np.clip(body[..., :3] + glow[..., :3] * glow[..., 3:] / 255 * .38, 0, 255); dark = (body[..., :3].max(-1, keepdims=True) < 110); body[..., :3] = np.where(dark, body[..., :3], body[..., :3] * .62 + np.array([222, 255, 196]) * .38); body[..., 3] = np.where(body[..., 3] > 100, 250, body[..., 3]); sheet[y0:y0 + 256, x0:x0 + 256] = body.astype(np.uint8)
    L = [l.split() for l in open(RES + 'weapon_meshes/' + name + '.txt')]; grip = next(np.array(l[1:4], float) for l in L if l[0] == 'gripxyz'); orb = {int(l[1]): np.array(l[2:5], float) for l in L if l[0] == 'orbit'}
    back = {k: np.array(v) for k, v in orb.items()}; out = []; ring = sorted(orb); pts = []
    place = next(l for l in L if l[0] == 'place')
    for l in L:
        if l[0] != 'q' or l[1] == '2': continue
        v = np.array(l[2:], float); p, n = v[:20].reshape(4, 5), v[20:23]; c = p[:, :3] - grip; pts.append(c); 
        if bows and np.ptp(c[:, 1]) > 55: continue                                 # the string: it is drawn in the code, it moves
        c = np.stack([-c[:, 2], c[:, 1], c[:, 0]], 1) if bows else np.stack([c[:, 0], -c[:, 2], c[:, 1]], 1); n = np.array([-n[2], n[1], n[0]]) if bows else np.array([n[0], -n[2], n[1]]); up = c[:, 1].mean()
        if np.dot(np.cross(c[1] - c[0], c[2] - c[0]) + np.cross(c[2] - c[0], c[3] - c[0]), n) < 0: p, c = p[::-1], c[::-1]
        out.append('q %d ' % ((1 if up > 12 else 2 if up < -12 else 0) if bows else ring.index(int(l[1])) + 1 if int(l[1]) in ring else 0) + ' '.join('%.3f %.3f %.3f %.5f %.5f' % (*a, (x0 + 2 * b[3]) / S, (y0 + 2 * b[4]) / S) for a, b in zip(c, p)))
    bones = ['b item -1 0 0 0'] + ['b ring%d 0 %.3f %.3f %.3f' % (k, *(lambda o: (o[0], -o[2], o[1]))(orb[r] - grip)) for k, r in enumerate(ring)]
    if bows: bones = ['b item -1 0 0 0', 'b up 0 0 12 4', 'b down 0 0 -12 4']
    open(FIG + name.replace('spirit_of', 'spirit_item') + '.txt', 'w').write('\n'.join(bones + out) + '\n'); a = np.concatenate(pts); print(name, len(out), 'faces', place, a.min(0).round(1), a.max(0).round(1), {k: tuple(v) for k, v in orb.items()})
item('spirit_of_zephyr', 0, 512); item('spirit_of_boreas', 256, 512); item('spirit_of_euros', 0, 768, True)
im = np.array(Image.open('lights/lights_sheet.png').convert('RGBA')); h, w = im.shape[:2]; sheet[840:840 + h, 640:640 + w] = im; print('lights', w, h)
for n in ('spirit_crown_half', 'spirit_crown_ring', 'spirit_cross'):
    o = []
    for r in rows(n, 'lights/'):
        if r[0] == 'q':
            for k in range(4): r[2 + k * 5 + 3] = '%.5f' % ((float(r[2 + k * 5 + 3]) * w + 640) / S); r[2 + k * 5 + 4] = '%.5f' % ((float(r[2 + k * 5 + 4]) * h + 840) / S)
        o.append(' '.join(r))
    open(FIG + n + '.txt', 'w').write('\n'.join(o) + '\n')
Image.fromarray(sheet).save('tex/magic_kit_draft.png')
