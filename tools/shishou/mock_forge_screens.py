#!/usr/bin/env python3
"""Mock-ups of the System screens on the Forge GUI art (what the owner sees before the screens are wired). Uses the same slot coordinates as client/shishou/system/ForgePanels (768 x 512 panel space). Run after build_forge_panels.py."""
from PIL import Image, ImageDraw, ImageFont
R = "src/main/resources/assets/anime_multiverse/textures/gui/system/"
F = ImageFont.load_default(size=17)
FS = ImageFont.load_default(size=13)
GOLD = (239, 229, 137); CYAN = (120, 220, 245); WHITE = (235, 245, 255); GREY = (150, 170, 200)

def base(name):
    bg = Image.new("RGBA", (768, 512), (20, 24, 40, 255))
    bg.alpha_composite(Image.open(R + "panel/" + name + ".png"))
    return bg, ImageDraw.Draw(bg)

def title(d, t): d.text((385, 56), t, font=F, fill=GOLD, anchor="mm")

def status():
    im, d = base("status"); title(d, "THE SYSTEM LADY")
    ang = Image.open(R + "angel.png").convert("RGBA").resize((150, 188)); im.alpha_composite(ang, (97, 150))
    d.text((172, 380), "Rank 12", font=F, fill=WHITE, anchor="mm")
    rows = [("Evolution points", "40"), ("Magic stone value", "8000 / 8800"), ("Mana", "3000 / 5000"), ("Durability", "2500 / 2800"), ("Potential Release", "ready"), ("Shinso mastery", "100 %")]
    for (k, v), y in zip(rows, [112, 165, 217, 268, 320, 370]):
        d.text((358, y + 21), k, font=F, fill=WHITE, anchor="lm"); d.text((700, y + 21), v, font=F, fill=CYAN, anchor="rm")
    fill = Image.open(R + "hud/bar_fill.png").convert("RGBA"); w = int(612 * 0.62)
    im.alpha_composite(fill.resize((w, 30)).crop((0, 0, w, 30)), (84, 435))
    d.text((390, 449), "Authority 62000 / 100000", font=F, fill=(40, 40, 60), anchor="mm")
    return im

def skills():
    im, d = base("skills"); title(d, "SKILLS")
    names = [("Form Trans.", 5, 1), ("Parallel Thought", 5, 1), ("Heavensight", 6, 1), ("Doppelganger", 18, 0), ("Doppel. SP", 10, 0), ("Inferno Burst", 8, 1), ("Skill Taker SP", 10, 0), ("Space-Time", 12, 0), ("Finishing Flash", 8, 0), ("High-Speed", 4, 0)]
    for i, (n, c, own) in enumerate(names):
        x = 77 + (i % 9) * 69.6; y = 125 + (i // 9) * 70
        if own: d.rounded_rectangle((x + 3, y + 3, x + 57, y + 57), 8, fill=(20, 90, 110, 170))
        d.text((x + 30, y + 22), n.split()[0][:9], font=FS, fill=WHITE, anchor="mm"); d.text((x + 30, y + 42), "owned" if own else f"{c} pts", font=FS, fill=CYAN if own else GOLD, anchor="mm")
    d.text((385, 470), "Parallel Thought: a second line of thought. Casts and the sword run side by side.", font=FS, fill=GREY, anchor="mm")
    return im

def evolution():
    im, d = base("evolution"); title(d, "EVOLUTION  -  40 points")
    pos = [(382.5, 383.6), (169, 246.7), (383.2, 247), (596.4, 246.6), (116.5, 149.5), (215.2, 149.5), (337.5, 149.6), (429.4, 149.5), (551.7, 149.2), (649.8, 149.6)]      # fitted centres
    names = ["Parallel", "Hi-Speed", "Space-Time", "Doppel.", "Form", "Heaven", "Flash", "Inferno", "Doppel SP", "Taker SP"]
    cost = [5, 4, 12, 18, 5, 6, 8, 8, 10, 10]; own = {0, 1, 4, 5, 7}
    for (x, y), n, c, i in zip(pos, names, cost, range(10)):
        r = 58 if i == 0 else 32
        if i in own: d.ellipse((x - r + 4, y - r + 4, x + r - 4, y + r - 4), fill=(20, 110, 130, 200))
        d.text((x, y - 6), n, font=FS, fill=WHITE, anchor="mm"); d.text((x, y + 11), "owned" if i in own else f"{c}", font=FS, fill=CYAN if i in own else GOLD, anchor="mm")
    return im

def casts():
    im, d = base("orders"); title(d, "CASTS")
    rows = [("Inferno Burst", "8,000"), ("Convergence", "10,000"), ("Dimension Jump", "5,000"), ("Dimension Sword", "6,000"), ("Core Pierce", "25,000"), ("Guardian Armour", "20,000"), ("Quick Zone", "15,000")]
    for (k, v), y in zip(rows, [103, 148, 194, 240, 286, 332, 378]):
        d.text((130, y + 19), k, font=F, fill=WHITE, anchor="lm"); d.text((590, y + 19), v + " Authority", font=FS, fill=GOLD, anchor="rm")
    return im

if __name__ == "__main__":
    sheet = Image.new("RGB", (1536, 1024), (10, 10, 20))
    for i, f in enumerate((status, skills, evolution, casts)):
        sheet.paste(f().convert("RGB"), ((i % 2) * 768, (i // 2) * 512))
    sheet.save("docs/previews/system/forge_mockup.png"); print("ok")
