"""Joins the every-tick pictures of the Djinn scene (commit token [shot-djinn-film]) into one film per Djinn, its name on top, and deletes the pictures.
python3 tools/ci/djinn_film.py <picture folder> <output folder>      needs ffmpeg and pillow"""
import glob, os, re, subprocess, sys
from PIL import Image, ImageDraw, ImageFont

NAMES = {'baal': 'BAAL - Lightning', 'vinea': 'VINEA - Water', 'amon': 'AMON - Flame', 'focalor': 'FOCALOR - Wind', 'zagan': 'ZAGAN - Life', 'zepar': 'ZEPAR - Sound'}
VIEW = {'front': 'from the front', 'back': 'from behind', 'own': 'through your own eyes'}
STEP = {'1': '1. Little summon', '2': '2. Weapon and half equip', '3': '3. Full equip', '4': '4. Grand magic', '5': 'Armour off', 'fly': 'Flying'}
BAR = 60


def main(src, out):
    font = lambda n: ImageFont.truetype('DejaVuSans-Bold.ttf', n)
    big, small = font(30), font(20)
    shots = {}
    for p in glob.glob(src + '/system_djinn_*.png'):
        m = re.search(r'djinn_(act|fly)_([a-z_]+)_(front|back|own)_(?:([1-5])_)?(\d+)\.png$', p)
        if m:
            kind, who, view, step, n = m.groups()
            shots.setdefault(who, []).append((kind == 'fly', list(VIEW).index(view), step or 'fly', int(n), p))
    os.makedirs(out, exist_ok=True)
    for who, all_ in shots.items():
        all_.sort()
        w, h = Image.open(all_[0][4]).size
        enc = subprocess.Popen(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{w}x{h + BAR}', '-r', '20', '-i', '-',
                                '-c:v', 'libx264', '-crf', '25', '-preset', 'slow', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', f'{out}/film_{who}.mp4'], stdin=subprocess.PIPE)
        for _, view, step, _, p in all_:
            im = Image.new('RGB', (w, h + BAR), (16, 18, 24))
            im.paste(Image.open(p).convert('RGB').resize((w, h)), (0, BAR))
            d = ImageDraw.Draw(im)
            d.text((16, 12), NAMES.get(who, who.upper()), font=big, fill='white')
            t = STEP[step] + ', ' + list(VIEW.values())[view]
            d.text((w - 16 - d.textlength(t, font=small), 19), t, font=small, fill=(255, 220, 120))
            enc.stdin.write(im.tobytes())
        enc.stdin.close()
        if enc.wait():
            raise SystemExit('ffmpeg failed for ' + who)
        for s in all_:
            os.remove(s[4])
        print('film', who, len(all_), 'frames')


if __name__ == '__main__':
    main(*sys.argv[1:])
