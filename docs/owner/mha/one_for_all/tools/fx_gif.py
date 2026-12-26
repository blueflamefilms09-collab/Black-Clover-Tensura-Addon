"""Turns the rendered frames into a labelled GIF. usage: python fx_gif.py <frames dir> <out dir> <file prefix number>"""
import sys, json, glob
from PIL import Image, ImageDraw, ImageFilter, ImageChops
sys.dont_write_bytecode = True
from icons import font
def gif(fr, path, ms, calm=False):
    if calm:                                   # the whole picture changes colour here, so every frame brings its own palette; soft start and end hide the jump of the loop
        n = len(fr); fr = [Image.blend(Image.new("RGB", x.size, (16, 19, 34)), x, min(1, (i + 1) / 4, (n - i) / 4)) for i, x in enumerate(fr)]; q = [x.quantize(255, method=0, kmeans=2, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=ms, loop=0); return
    # max coverage keeps the small bright colours (pink, yellow, teal) that a normal palette drops
    pal = Image.new("RGB", (fr[0].width, fr[0].height * 6)); [pal.paste(fr[i * len(fr) // 6], (0, i * fr[0].height)) for i in range(6)]; pal = pal.quantize(255, method=0, kmeans=3) if calm else pal.quantize(255, method=1); q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=ms, loop=0)
SRC, OUT, NO = sys.argv[1], sys.argv[2], sys.argv[3]
T = dict(smash=("Smash", "A punch with an air blast. The foe flies back and the wall shatters."), blackwhip=("Blackwhip", "Three whips grab a foe, wrap round it and pull it to you."), float=("Float", "Hang in the air, out of reach. Then dash down and kick."),
    danger_sense=("Danger Sense", "A foe sneaks up behind you. The bolt warns you and you dodge by yourself."), smokescreen=("Smokescreen", "A wall of smoke rolls over the foes. They swing at nothing, you strike from inside."), fa_jin=("Fa Jin", "Crouch up and down, again and again. Then the same legs let it all go."),
    gearshift=("Transmission: the ultimate of Gearshift", "One uppercut that stays in the foe while you shift up. The sound comes late."), overdrive=("Overdrive (evolved)", "Smash the foe up, overtake it in the air, drive it down with five more."), deku_overlay=("Deku Overlay (evolved)", "Too hurt to move? The whips burst out of your back and throw you at the foes."))
COL = {**{"GEAR: " + g: (120, 200, 255) for g in ("LOW", "MID", "HIGH", "TOP")}, "SPEED: ZERO": (120, 200, 255), "NEARLY STOPPED": (120, 200, 255), "YOU GO SLOW": (120, 200, 255), "TOO EARLY": (255, 150, 130), "ALL AT ONCE": (255, 225, 140), "DEKU OVERLAY": (90, 240, 200), "BOOM! THE SOUND COMES LATE": (255, 225, 140), "FASTER THAN IT FLIES": (110, 190, 255), "SMASH": (255, 225, 140), "CANNOT SEE YOU": (205, 160, 255), "CANNOT MOVE": (255, 110, 100), "THE WHIPS MOVE YOU": (90, 240, 200), **{"GEAR: " + g: (110, 190, 255) for g in ("LOW", "MID", "HIGH", "TOP")}, "ALMOST DOWN": (255, 110, 100), "STILL STANDING": (90, 240, 150), "FRIEND": (120, 200, 255), "YOU": (90, 240, 150), "FOE": (255, 110, 100)}
GRID = dict(gearshift_uses=("Gearshift: change the speed of anything", [("gs_self", "Yourself", "sharp turns, no sliding"), ("gs_foe", "A foe", "it nearly stops, you walk round it"), ("gs_arrow", "Arrows", "stop them, then send them back"), ("gs_friend", "A friend", "lend them your gear")]),
    overdrive_combos=("Overdrive: mix your own combos", [("od_flurry", "Flurry", "every punch fills Fa Jin again"), ("od_reel", "Reel In", "whip the foe into your fist"), ("od_pinball", "Pinball", "one hit for each foe"), ("od_feint", "Feint", "go slow, let it miss, hit back")]),
    smash_moves=("Smash: more ways to hit", [("smash_kick", "Kick", "hits a wide half circle"), ("smash_upper", "Uppercut", "throws the foe up high"), ("smash_headbutt", "Headbutt", "makes the foe dizzy"), ("smash_axe", "Axe kick", "from the air, hits all round")]),
    blackwhip_uses=("Blackwhip: more ways to use it", [("bw_swing", "Swing", "hook on, swing, let go"), ("bw_body", "Whole body", "whips from your back catch many foes"), ("bw_brace", "Hold together", "badly hurt? the whips keep you standing"), ("bw_friend", "Save a friend", "catch them and set them down")]))
NIGHT = ("gearshift_uses", "overdrive_combos", "gearshift", "overdrive", "deku_overlay", "fa_jin", "smokescreen")
def bloom(a):                                  # soft light round everything that glows (only the bright, coloured parts pass)
    r, g, b = a.split(); hi = ImageChops.lighter(ImageChops.lighter(r, g), b); m = hi.point(lambda v: max(0, min(255, (v - 170) * 4))); l = Image.composite(a, Image.new("RGB", a.size), m); f = 1 - .93 * min(1, sum(i * c for i, c in enumerate(m.histogram())) / (255 * a.width * a.height) / .3)   # a world that is all one bright colour must keep that colour
    for rad, k in ((3, .25), (12, .45)): a = ImageChops.add(a, l.filter(ImageFilter.GaussianBlur(rad)).point(lambda v: int(v * k * f)))
    return a
def pills(d, L, w, h, ox=0, oy=0, fs=12):
    for tx, x, y in L:
        X, Y = ox + max(26, min(w - 26, x * w)), oy + max(12, (1 - y) * h); k = d.textlength(tx, font=font(fs)) / 2 + 6; d.rectangle((X - k, Y - 9, X + k, Y + 9), fill=(14, 16, 28)); d.text((X, Y), tx, font=font(fs), fill=COL.get(tx, (255, 170, 120) if "%" in tx else (205, 160, 255)), anchor="mm")
for n in [g for g in sys.argv[4].split(",") if g in GRID]:      # several moves side by side
    ti, cells = GRID[n]; labs = [json.load(open(f"{SRC}/{c[0]}/lab.json")) for c in cells]; fs = []
    for k in sorted(int(a) for a in labs[0]):
        s = Image.new("RGB", (1000, 40 + 2 * 356), (16, 19, 34)); d = ImageDraw.Draw(s); d.text((16, 21), ti, font=font(17), fill=(255, 255, 255), anchor="lm")
        for i, (c, a, b) in enumerate(cells): x, y = i % 2 * 502, 40 + i // 2 * 356; s.paste(Image.open(f"{SRC}/{c}/{k:03d}.png").convert("RGB").resize((498, 311)), (x, y)); pills(d, labs[i][str(k)], 498, 311, x, y, 11); d.text((x + 12, y + 332), a, font=font(15), fill=(255, 255, 255), anchor="lm"); d.text((x + 24 + d.textlength(a, font=font(15)), y + 333), b, font=font(12), fill=(170, 182, 214), anchor="lm")
        fs.append(s)
    gif(fs, f"{OUT}/{NO}_{n}.gif", 60 if n in NIGHT else 70, n in NIGHT)
for n in [g for g in sys.argv[4].split(",") if g not in GRID]:
    lab = json.load(open(f"{SRC}/{n}/lab.json")); fs = []
    for p in sorted(glob.glob(f"{SRC}/{n}/*.png")):
        a = Image.open(p).convert("RGB"); a = bloom(a) if n in NIGHT and n != "smokescreen" else a; s = Image.new("RGB", (640, 462), (16, 19, 34)); s.paste(a, (0, 0)); d = ImageDraw.Draw(s)
        for tx, x, y in lab[str(int(p.replace("\\", "/").split("/")[-1][:-4]))]:
            X, Y = max(26, min(614, x * 640)), max(12, (1 - y) * 400); w = d.textlength(tx, font=font(12)) / 2 + 6; d.rectangle((X - w, Y - 9, X + w, Y + 9), fill=(14, 16, 28)); d.text((X, Y), tx, font=font(12), fill=COL.get(tx, (255, 170, 120) if "%" in tx else (205, 160, 255)), anchor="mm")
        d.text((16, 420), T[n][0], font=font(19), fill=(255, 255, 255), anchor="lm"); d.text((16, 445), T[n][1], font=font(12), fill=(170, 182, 214), anchor="lm"); fs.append(s)
    gif(fs, f"{OUT}/{NO}_{n}.gif", 60 if n in NIGHT else 70, n in NIGHT)
