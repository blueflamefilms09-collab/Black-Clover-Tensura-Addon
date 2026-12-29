"""MOCK-UP (not an in-game screenshot): every Saiyan form's 6.43.0 wedge hair from the front, side and back, drawn from StrandHair.cubes with the tint of SaiyanHair's table.
Usage: python tools/saiyan_strand/sheet_spikes.py cubes.json out.png   (cubes.json from DumpSpikes.java)"""
import json, math, os, re, sys
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from preview import render

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
src = open(os.path.join(ROOT, "src/main/java/com/newuniverse/nusmp/saiyan/SaiyanHair.java")).read()
FORMS = [(m[0], m[1], int(m[2], 16)) for m in re.findall(r'TABLE\.add\(h\("(\w+)",\s*"(\w+)",\s*0x([0-9A-Fa-f]{6})', src)]
FORMS.insert(0, ("base", "base", 0x1A1418))

def main(cubes, out):
    data = json.load(open(cubes))
    cell = 230
    cols, rows = 6, (len(FORMS) + 1) // 2
    sheet = Image.new("RGB", (cell * cols, cell * rows), (20, 22, 30))
    for n, (fid, shape, tint) in enumerate(FORMS):
        r, c0 = n // 2, (n % 2) * 3
        col = ((tint >> 16) & 255, (tint >> 8) & 255, tint & 255)
        if sum(col) < 150: col = (58, 52, 60)                       # near-black stays readable on the dark sheet
        sc = 5.6 if shape != "ss3" else 3.9
        for j, (yaw, name) in enumerate([(0, "front"), (90, "side"), (180, "back")]):
            sheet.paste(render(data[shape], col, math.radians(yaw), math.radians(8), cell, sc, f"{fid} ({shape}) {name}"), ((c0 + j) * cell, r * cell))
    sheet.save(out)

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
