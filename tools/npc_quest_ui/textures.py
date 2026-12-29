"""Paints the contract window's pictures: textures/gui/npc_quest/{board,seal,seal_locked}.png. python3 -B tools/npc_quest_ui/textures.py"""
import io, os, subprocess, tempfile
from PIL import Image
R = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = R + "/src/main/resources/assets/anime_multiverse/textures/gui/npc_quest/"
BOARD = """<svg xmlns="http://www.w3.org/2000/svg" width="640" height="440" viewBox="0 0 640 440">
<defs><radialGradient id="p" cx="50%" cy="45%" r="70%"><stop offset="0" stop-color="#f0dcb0"/><stop offset=".7" stop-color="#dcbf87"/><stop offset="1" stop-color="#a97f49"/></radialGradient>
<radialGradient id="g" cx="35%" cy="30%" r="70%"><stop offset="0" stop-color="#ffe9a6"/><stop offset=".6" stop-color="#b98524"/><stop offset="1" stop-color="#573a0c"/></radialGradient></defs>
<rect width="640" height="440" rx="8" fill="#120b07"/><rect x="4" y="4" width="632" height="432" rx="6" fill="#7b5630"/><rect x="10" y="10" width="620" height="420" fill="#3b2616"/>
<g stroke="#2a1a0f" stroke-width="3">""" + "".join(f'<path d="M{x} 10V430"/>' for x in range(90, 640, 90)) + """</g>
<path d="M22 24L50 20L130 24L250 19L390 25L520 20L618 23L614 120L619 230L613 330L618 418L520 421L370 416L240 421L100 415L22 420L27 320L21 220L26 120Z" fill="url(#p)"/>
<g fill="url(#g)"><circle cx="22" cy="22" r="10"/><circle cx="618" cy="22" r="10"/></g></svg>"""
def seal(a, b, c, crack):
    leaves = "".join(f'<path transform="rotate({d})" d="M0 0C-14 -8 -12 -22 -5 -21C-2 -21 0 -18 0 -16C0 -18 2 -21 5 -21C12 -22 14 -8 0 0"/>' for d in (0, 90, 180, 270))
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="96" height="96" viewBox="-50 -50 100 100"><path d="M0 -46C14 -49 20 -38 31 -34C45 -29 40 -14 46 -2C50 12 38 18 34 31C28 44 14 38 1 45C-13 49 -19 38 -31 34C-45 28 -39 14 -46 1C-49 -13 -38 -19 -34 -31C-28 -44 -13 -39 0 -46Z" fill="{a}"/><circle r="31" fill="{b}"/><circle r="31" fill="none" stroke="{c}" stroke-width="3"/><g fill="none" stroke="{c}" stroke-width="3.5">{leaves}</g>{'<path d="M-6 -47L4 -20L-7 -4L8 14L-2 47" fill="none" stroke="#1c1612" stroke-width="4"/>' if crack else ''}</svg>"""
with tempfile.TemporaryDirectory() as d:
    jobs = [("board", BOARD, 640, 440), ("seal", seal("#a3160f", "#c22a1c", "#6d0b07", False), 96, 96), ("seal_locked", seal("#6f655a", "#857a6d", "#4b433a", True), 96, 96)]
    js = "const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const p=await b.newPage();"
    for n, s, w, h in jobs:
        open(f"{d}/{n}.html", "w").write("<body style='margin:0'>" + s)
        js += f"await p.setViewportSize({{width:{w},height:{h}}});await p.goto('file://{d}/{n}.html');await p.screenshot({{path:'{d}/{n}.png',omitBackground:true}});"
    open(d + "/r.js", "w").write(js + "await b.close()})()")
    subprocess.run(["node", d + "/r.js"], check=True)
    os.makedirs(OUT, exist_ok=True)
    for n, *_ in jobs:
        Image.open(f"{d}/{n}.png").convert("RGBA").save(OUT + n + ".png", optimize=True)
        print(n, os.path.getsize(OUT + n + ".png") // 1024, "KB")
