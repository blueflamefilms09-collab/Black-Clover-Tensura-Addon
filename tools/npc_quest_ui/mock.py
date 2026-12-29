"""Picture of the NPC quest window (shift + right-click an NPC), before it is built. python3 -B tools/npc_quest_ui/mock.py -> docs/previews/npc_quest/first_draft.png (kept as jpg)"""
import base64, io, os, subprocess, sys, tempfile
R = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..")); G = R + "/npc_skin_guide"; sys.path.insert(0, G + "/tools")
import skin_render as sr
from PIL import Image
T = R + "/src/main/resources/assets/anime_multiverse/textures/"
uri = lambda b, m="image/png": "data:%s;base64,%s" % (m, base64.b64encode(b).decode())
file = lambda p, m="image/png": uri(open(p, "rb").read(), m)
def bust(skin, geo=None, tex=None):
    q = sr.skin_quads(Image.open(skin).convert("RGBA"))
    if geo: q += sr.geo_quads(geo, Image.open(tex).convert("RGBA"))
    im = sr.draw(q, yaw=24, pitch=6, scale=20, size=(17, 19), center=(0, 24, 0), bg=(0, 0, 0, 0) if False else (38, 30, 44))
    b = io.BytesIO(); im.convert("RGB").save(b, "PNG"); return uri(b.getvalue())
E = G + "/examples/"
icon = lambda n: file(T + "item/" + n + ".png")
def row(ok, ic, name, note):
    return f'<div class="row {"ok" if ok else "no"}"><i class="mark">{"&#10003;" if ok else "&#10007;"}</i><img src="{ic}"><div><b>{name}</b><span>{note}</span></div></div>'
def card(face, name, role, title, quote, rows, reward, ready, foot):
    return f'''<div class="board"><div class="pin l"></div><div class="pin r"></div><div class="paper"><div class="left"><div class="frame"><img src="{face}"></div><div class="ribbon">{name}</div><div class="role">{role}</div>
<div class="rw"><h3>Reward</h3>{"".join(f'<div><img src="{i}"><span>{t}</span></div>' for i, t in reward)}</div></div>
<div class="right"><h1>{title}</h1><p class="q">{quote}</p><div class="rule"><i></i></div><h3>You need</h3>{"".join(rows)}<div class="foot {"good" if ready else "bad"}">{foot}</div></div>
<div class="seal {"" if ready else "off"}"><svg viewBox="-50 -50 100 100"><path d="M0 -46C14 -49 20 -38 31 -34C45 -29 40 -14 46 -2C50 12 38 18 34 31C28 44 14 38 1 45C-13 49 -19 38 -31 34C-45 28 -39 14 -46 1C-49 -13 -38 -19 -34 -31C-28 -44 -13 -39 0 -46Z" fill="var(--s1)"/><circle r="31" fill="var(--s2)"/><circle r="31" fill="none" stroke="var(--s3)" stroke-width="2.5"/>
<g fill="none" stroke="var(--s3)" stroke-width="3">{"".join(f'<path transform="rotate({a})" d="M0 0C-14 -8 -12 -22 -5 -21C-2 -21 0 -18 0 -16C0 -18 2 -21 5 -21C12 -22 14 -8 0 0"/>' for a in (0, 90, 180, 270))}</g>{"" if ready else '<path d="M-6 -47L4 -20L-7 -4L8 14L-2 47" fill="none" stroke="#1c1612" stroke-width="4"/>'}</svg><b>{"Accept" if ready else "Locked"}</b></div><div class="x">Later</div></div></div>'''
asta = bust(E + "asta.png", E + "pmx_asta_spikes.geo.json", E + "pmx_asta_spikes.png"); noelle = bust(E + "noelle.png", E + "pmx_noelle_tails.geo.json", E + "pmx_noelle_tails.png")
find = lambda *k: next(icon(f[:-4]) for w in k for f in sorted(os.listdir(T + "item")) if w in f and f.endswith(".png") and Image.open(T + "item/" + f).size[0] == Image.open(T + "item/" + f).size[1])
fonts = "".join(f'@font-face{{font-family:{n};src:url({file(R + p, "font/ttf")})}}' for n, p in (("Met", "/tools/soulforge_ui/fonts/Metamorphous-Regular.ttf"), ("Pix", "/tools/veldanava_ui/fonts/PixelifySans-Medium.ttf")))
html = f'''<style>{fonts}*{{box-sizing:border-box;margin:0}}body{{width:1720px;height:760px;background:radial-gradient(circle at 50% 40%,#39424a,#12161b);display:flex;gap:44px;justify-content:center;align-items:center;font:19px Pix;color:#3a2716}}img{{image-rendering:pixelated}}
.board{{position:relative;width:800px;height:610px;padding:26px;border-radius:6px;background:repeating-linear-gradient(90deg,#3b2616 0 128px,#2a1a0f 128px 132px),#3b2616;background-blend-mode:normal;box-shadow:0 0 0 4px #120b07,0 0 0 9px #7b5630,0 0 0 13px #120b07,0 24px 60px #000}}
.paper{{position:relative;width:100%;height:100%;display:flex;gap:24px;padding:26px 28px;background:radial-gradient(circle at 50% 45%,#f0dcb0,#dcbf87 70%,#a97f49);clip-path:polygon(0 1%,4% 0,18% 1%,40% 0,61% 1.2%,83% 0,100% 1%,99.2% 22%,100% 47%,99% 71%,100% 99%,80% 100%,58% 98.8%,37% 100%,14% 99%,0 100%,.8% 74%,0 50%,1% 24%)}}
.pin{{position:absolute;top:12px;width:26px;height:26px;border-radius:50%;background:radial-gradient(circle at 35% 30%,#ffe9a6,#b98524 60%,#573a0c);z-index:2;box-shadow:0 4px 6px #0009}}.pin.l{{left:14px}}.pin.r{{right:14px}}
.left{{width:210px;text-align:center}}.frame{{height:222px;padding:9px;background:linear-gradient(135deg,#e6c169,#8a5f1d 45%,#d8ab4c);box-shadow:inset 0 0 0 3px #5d3e10,0 5px 10px #0006}}.frame img{{width:100%;height:100%;object-fit:cover;box-shadow:inset 0 0 0 3px #000}}
.ribbon{{margin:-14px -14px 0;position:relative;padding:7px 0;background:linear-gradient(#273b2f,#15231b);color:#f3dc9a;font:22px Met;clip-path:polygon(0 0,100% 0,94% 50%,100% 100%,0 100%,6% 50%)}}.role{{margin-top:7px;color:#76552f}}
h3{{font:17px Met;color:#8c2f1f;letter-spacing:1px;margin-bottom:6px}}.rw{{margin-top:16px;text-align:left;border-top:2px dashed #a47c47;padding-top:10px}}.rw div{{display:flex;align-items:center;gap:10px;height:38px}}.rw img{{width:32px;height:32px;object-fit:contain}}
.right{{flex:1}}h1{{font:31px Met;color:#2a1a0e}}.q{{margin-top:8px;line-height:1.3;color:#5c4022}}.rule{{height:2px;background:#a47c47;margin:15px 0 12px;position:relative}}.rule i{{position:absolute;left:50%;top:-5px;width:12px;height:12px;background:#8c2f1f;transform:rotate(45deg)}}
.row{{display:flex;align-items:center;gap:12px;height:56px;margin-bottom:7px;padding:0 12px;background:#fff3d255;border-left:5px solid}}.row img{{width:38px;height:38px;object-fit:contain}}.row b{{display:block;font-weight:400;font-size:20px;color:#2a1a0e}}.row span{{font-size:16px}}.mark{{font:normal 24px DejaVu Sans;width:22px}}
.ok{{border-color:#3f7a3a}}.ok .mark,.ok span{{color:#33682f}}.no{{border-color:#a5301e;background:#a5301e1c}}.no .mark,.no span{{color:#a5301e}}
.foot{{margin-top:12px;width:300px;line-height:1.25;font-size:18px}}.bad{{color:#a5301e}}.good{{color:#33682f}}
.seal{{position:absolute;right:26px;bottom:14px;width:124px;text-align:center;--s1:#a3160f;--s2:#c22a1c;--s3:#6d0b07;color:#8c1a10;filter:drop-shadow(0 5px 5px #0007) drop-shadow(0 0 12px #ff7a3a88)}}.seal svg{{width:98px;display:block;margin:auto}}.seal b{{font:20px Met}}.seal.off{{--s1:#6f655a;--s2:#857a6d;--s3:#4b433a;color:#5c5145;filter:drop-shadow(0 4px 4px #0006)}}
.x{{position:absolute;right:168px;bottom:24px;padding:7px 18px;border:2px solid #8a6535;color:#5c4022;background:#fff3d266}}</style>
{card(noelle, "Noelle", "Black Bulls", "The Sea Temple's Trial", '"It is not that I need your help. I am only letting you come along."', [
    row(True, find("grimoire_icon", "grimoire"), "A grimoire", "You carry yours"),
    row(False, find("water"), "Water Magic", "You have not learned this magic"),
    row(False, find("tide_gate_sigil"), "Tide Gate Sigil", "Not in your inventory")], [(find("magic_stone"), "16 Magic Stones"), (find("valkyrie"), "Sea Dragon page")], False, "You can not start this yet. Two things are missing.")}
{card(asta, "Asta", "Black Bulls", "Never Give Up", '"No magic? So what! Pick up a sword and come with me, and we will not lose!"', [
    row(True, find("grimoire_icon", "grimoire"), "Five-leaf grimoire", "You carry yours"),
    row(True, find("demon_slayer", "demonslayer"), "Demon-Slayer Sword", "In your inventory"),
    row(True, find("anti_magic", "devil_horn"), "Unique Skill: Anti-Magic", "You have this skill")], [(find("magic_stone"), "32 Magic Stones"), (find("devil_horn"), "Devil Horn")], True, "You have everything. Press the seal to take the quest.")}'''
with tempfile.TemporaryDirectory() as d:
    open(d + "/m.html", "w").write(html)
    open(d + "/r.js", "w").write("const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const p=await b.newPage({viewport:{width:1720,height:760},deviceScaleFactor:2});await p.goto('file://%s/m.html');await p.waitForTimeout(300);await p.screenshot({path:process.argv[2]});await b.close()})()" % d)
    subprocess.run(["node", d + "/r.js", R + "/docs/previews/npc_quest/first_draft.png"], check=True)
