#!/usr/bin/env python3
"""Mock-up of the Skills and Evolution pages on the empty Forge frame (same layout numbers as client/shishou/system/ForgeSystemScreen). Run from the repo root."""
from PIL import Image, ImageDraw, ImageFont
R = "src/main/resources/assets/anime_multiverse/textures/gui/system/panel/"
F = ImageFont.load_default(size=12); FS = ImageFont.load_default(size=11); FT = ImageFont.load_default(size=15)
GOLD = (239, 229, 137); CYAN = (120, 220, 245); WHITE = (235, 245, 255); GREY = (138, 160, 200); MINT = (168, 240, 208)

def base(t):
    bg = Image.new("RGBA", (768, 512), (20, 24, 40, 255)); bg.alpha_composite(Image.open(R + "frame.png"))
    d = ImageDraw.Draw(bg, "RGBA"); d.text((385, 56), t, font=FT, fill=GOLD, anchor="mm"); return bg, d

def skills():
    im, d = base("SKILLS")
    ns = [("Form Transformation", "姿態変換", 5, 1, ""), ("Parallel Thought", "並列思考", 5, 1, ""), ("Heavensight", "天眼", 6, 1, ""), ("Doppelganger Creation", "分身創造", 18, 0, "click to buy"),
          ("Complex Doppelganger SP", "複合分身", 10, 0, "needs Doppelganger Creation"), ("Inferno Burst", "獄炎爆発", 8, 1, ""), ("Skill Taker SP", "技能奪取", 10, 0, "not enough points"),
          ("Space-Time Magic", "時空魔法", 12, 0, "click to buy"), ("Finishing Flash", "終焉の閃光", 8, 0, "needs Heavensight"), ("High-Speed Thought", "高速思考", 4, 1, "")]
    for i, (n, jp, c, own, need) in enumerate(ns):
        col, row = i % 2, i // 2
        x, y = 72 + col * 322, 118 + row * 64
        fillc = (14, 74, 96, 230) if own else (26, 42, 96, 220) if need == "click to buy" else (12, 26, 72, 220)
        edge = (90, 206, 234, 255) if own else (239, 229, 137, 255) if need == "click to buy" else (58, 90, 154, 255)
        d.rectangle((x, y, x + 308, y + 56), fill=fillc, outline=edge); d.rectangle((x, y, x + 3, y + 56), fill=edge)
        d.text((x + 10, y + 6), n, font=F, fill=MINT if own else WHITE); d.text((x + 10, y + 21), jp, font=FS, fill=GREY)
        tag = "owned" if own else f"{c} pts"; d.text((x + 302, y + 6), tag, font=F, fill=CYAN if own else GOLD if need == "click to buy" else GREY, anchor="ra")
        if need: d.text((x + 10, y + 38), need, font=FS, fill=GOLD if need == "click to buy" else (111, 134, 174))
    d.rectangle((707, 118, 710, 430), fill=(30, 58, 122)); d.rectangle((707, 118, 710, 200), fill=GOLD)
    d.text((385, 452), "Click a skill to buy it. Casts are on the skill wheel and on the Casts tab. Scroll for more.", font=FS, fill=GREY, anchor="mm")
    return im

def evolution():
    im, d = base("EVOLUTION   40 points")
    EV = [(384, 392, 30), (176, 292, 24), (384, 292, 24), (592, 292, 24), (124, 195, 21), (228, 195, 21), (332, 195, 21), (436, 195, 21), (540, 195, 21), (644, 195, 21)]
    PAR = [-1, 0, 0, 0, 1, 1, 2, 2, 3, 3]
    names = ["Parallel Thought", "High-Speed Thought", "Space-Time Magic", "Doppelganger Creation (Max)", "Form Transformation", "Heavensight", "Finishing Flash", "Inferno Burst", "Complex Doppelganger SP", "Skill Taker SP"]
    cost = [5, 4, 12, 18, 5, 6, 8, 8, 10, 10]; own = {0, 1, 4, 5, 7}
    for i in range(1, 10):
        a, b = EV[i], EV[PAR[i]]; d.line((a[0], a[1], b[0], b[1]), fill=(120, 245, 255, 240) if i in own else (42, 140, 184, 170), width=2)
    for i, (x, y, r) in enumerate(EV):
        ring = (120, 245, 255) if i in own else (239, 229, 137) if i in (2, 6) else (184, 154, 74)
        d.ellipse((x - r - 2, y - r - 2, x + r + 2, y + r + 2), fill=ring); d.ellipse((x - r + 1, y - r + 1, x + r - 1, y + r - 1), fill=(14, 106, 130) if i in own else (10, 24, 64))
        if i in own: d.line((x - r // 2, y, x - r // 6, y + r // 3, x + r // 2, y - r // 3), fill=(239, 255, 255), width=2)
        else: d.text((x, y), str(cost[i]), font=F, fill=GOLD if i in (2, 6) else GREY, anchor="mm")
        words = names[i].split(); lines, cur = [], ""
        for w in words:
            if d.textlength((cur + " " + w).strip(), font=F) > 100 and cur: lines.append(cur); cur = w
            else: cur = (cur + " " + w).strip()
        lines.append(cur); ph = len(lines) * 13 + 4; pw = max(d.textlength(t, font=F) for t in lines)
        py = y - r - 5 - ph if i >= 4 else y + r + 6
        d.rectangle((x - pw / 2 - 3, py, x + pw / 2 + 3, py + ph), fill=(5, 12, 40, 225), outline=(90, 206, 234) if i in own else (74, 106, 170))
        for j, t in enumerate(lines): d.text((x, py + 3 + j * 13), t, font=F, fill=MINT if i in own else WHITE, anchor="ma")
    d.text((385, 460), "Click a ring to buy it with Evolution points. Gold ring: you can buy it now.", font=FS, fill=GREY, anchor="mm")
    return im

if __name__ == "__main__":
    s = Image.new("RGB", (1536, 512), (10, 10, 20)); s.paste(skills().convert("RGB"), (0, 0)); s.paste(evolution().convert("RGB"), (768, 0))
    s.save("docs/previews/system/frame_mockup.png"); print("ok")
