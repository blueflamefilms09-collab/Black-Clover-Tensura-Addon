"""Turns the rendered frames into labelled GIFs. usage: python fx_gif.py <frames dir> <out dir> <file number> <name,name>"""
import sys, json, glob, os
from kit import Image, ImageDraw, ImageFilter, ImageChops, font
def bloom(a):       # hot colours spill a soft light over what is next to them
    r, g, b = a.split(); hot = ImageChops.multiply(ImageChops.multiply(r.point(lambda v: 255 if v > 225 else 0), g.point(lambda v: 255 if 60 < v else 0)), b.point(lambda v: 255 if v < 150 else 0)); m = Image.composite(a, Image.new("RGB", a.size), hot)
    for rad, k in ((5, .40), (18, .42)): a = ImageChops.add(a, m.filter(ImageFilter.GaussianBlur(rad)).point(lambda v: int(v * k)))
    return a
HOT = {"flame_stream", "flame_jet", "jet_kindling", "warmth", "hell_spider", "heatwave", "phosphor", "pale_blade", "aegir"}
T = dict(heatwave=("Flashfreeze Heatwave", "Cold hand and hot hand meet. The air bursts: ice first, then fire, then steam."), phosphor=("Phosphor", "Two heartbeats, then the X lights up. Fire and ice skills hurt you far less."),
    pale_blade=("Coldflame's Pale Blade", "Ice and fire join into one long blade. One swing hits everyone in front."), aegir=("Great Glacial Aegir", "Dash and punch. A dome of cold fire puts out flames and freezes foes, then bursts."),
    flame_stream=("Flame Stream", "Tap: a stream of fire. Hold: a wide wave that throws every foe in front of you."), flame_jet=("Flame Jet", "Dash on flame jets, launch over walls, then glide down."),
    jet_kindling=("Jet Kindling", "The left fist heats up to white. One punch, one huge burst of fire."), warmth=("Warmth", "Warm waves thaw frozen friends and melt ice. It hurts nobody."), hell_spider=("Hell Spider", "Five white-hot threads from your fingers cut through walls."),
    ice_path=("Ice Path", "Real ice grows ahead of you. You slide fast and it can climb over foes."), ice_wall=("Ice Wall", "A wall 5 wide and 3 high. It stops arrows. Strong hits break single blocks."),
    frost_grip=("Frost Grip", "Tap: the feet freeze. Hold: the whole foe freezes, then the ice shatters."), heaven=("Heaven-Piercing Ice Wall", "One stamp and a giant glacier tears out of the ground. Foes are caught inside."))
COL = {"YOU": (90, 240, 150), "FOE": (255, 110, 100), "BURNING": (255, 170, 80), "WHITE-HOT": (255, 240, 190), "FREE": (90, 240, 150), "PHOSPHOR": (255, 255, 235), "FIRE SKILLS -60%": (255, 170, 80)}
def gif(fr, path, ms):
    pal = Image.new("RGB", (fr[0].width, fr[0].height * 6)); [pal.paste(fr[i * len(fr) // 6], (0, i * fr[0].height)) for i in range(6)]; pal = pal.quantize(255, method=1); q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=ms, loop=0)
SRC, OUT, NO = sys.argv[1:4]; os.makedirs(OUT, exist_ok=True)
for n in sys.argv[4].split(","):
    lab = json.load(open(f"{SRC}/{n}/lab.json")); fs = []
    for p in sorted(glob.glob(f"{SRC}/{n}/*.png")):
        s = Image.new("RGB", (640, 462), (16, 19, 34)); a = Image.open(p).convert("RGB"); s.paste(bloom(a) if n in HOT else a, (0, 0)); d = ImageDraw.Draw(s)
        for tx, x, y in lab[str(int(os.path.basename(p)[:-4]))]:
            if not -.02 < x < 1.02: continue
            w = d.textlength(tx, font=font(12)) / 2 + 6; X, Y = max(w, min(640 - w, x * 640)), max(12, (1 - y) * 400); d.rectangle((X - w, Y - 9, X + w, Y + 9), fill=(14, 16, 28)); d.text((X, Y), tx, font=font(12), fill=COL.get(tx, (150, 220, 255)), anchor="mm")
        d.text((16, 420), T[n][0], font=font(19), fill=(255, 255, 255), anchor="lm"); d.text((16, 445), T[n][1], font=font(12), fill=(170, 182, 214), anchor="lm"); fs.append(s)
    assert len(fs) == 48, n; gif(fs, f"{OUT}/{NO}_{n}.gif", 70); print(n, os.path.getsize(f"{OUT}/{NO}_{n}.gif") // 1024, "KB")
