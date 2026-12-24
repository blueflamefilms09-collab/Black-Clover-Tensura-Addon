"""Checks every follower icon against the skill list in the mod, then draws gallery_1..5 (.gif moving, .png still).
Run: python make_gallery.py. Reads only the icon folders, the mod's kit rows and the mod's present icons."""
import os, sys, re, glob, json; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "_kit"))
from icon_kit import *
JAVA = os.path.join(REPO, "src/main/java/com/newuniverse/nusmp")
PAGES = (("stonehide", "moonblade", "tidecaller", "cinder_sage"), ("gale_lancer", "aurora_maid", "void_fletcher", "war_doll"), ("clockwork", "dawnbreaker", "ember_archmage"),
         ("winterfang", "hollow_star", "last_bulwark"), ("crimson_sovereign", "veil_empress", "fenrir"))
# the still picture of each moving icon, counted from 0 (the makers' NOTES.md where they name one; 6 otherwise)
STILL = dict(aurora_hospitality=4, sovereign_throne_of_swords=5, sovereign_crimson_blood_oath=9, sovereign_final_decree=8, zephyr_lance=5, hollow_cosmos=5, hollow_sovereign_of_stars=7,
             hollow_collapse_of_the_hollow_sun=2, hollow_the_cracked_galaxy=5, canyon_heart=7, tidecallers_dominion=7, seraphic_arsenal=7, seraph_protocol=9, winter_pack_alpha=7,
             kindled_wisdom=10, clocktower_sovereign=8, dawn_dawnlight_judgement=8, ember_phoenix_covenant=10, ember_rise_of_the_great_phoenix=10, gleipnir_chain_breakers_rage=8, gleipnir_gleipnir_breaks=10,
             gleipnir_wolf_of_final_winter=10, phase_dancer=4, veil_ten_thousand_petal_arrows=4)
TINT = {"Ultimate": GOLD, "Unique": (150, 210, 255)}
# the Adept is hand-written in the mod (not in the kit rows): Extra, Extra, Unique
ADEPT = [("wave_lash", "Wave Lash", "Extra"), ("pearl_ward", "Pearl Ward", "Extra"), ("tidecallers_dominion", "Tidecaller's Dominion", "Unique")]


def skills():
    """card -> [(id, name, kind)]: every skill row, plus every wheel move that has its own icon in the mod."""
    out = {"tidecaller": ADEPT}
    for f in glob.glob(os.path.join(JAVA, "skill/kit/KitRows*.java")):
        for part in re.split(r"(?=static Kit \w+\()", open(f, encoding="utf-8").read())[1:]:
            card = re.search(r'\bkit\("(\w+)"', part)[1]; rows = []
            for word, sid, name in re.findall(r'\b(extra|unique|ultimate|a)\("(\w+)",\s*"([^"]*)"', part):
                if word != "a": rows.append((sid, name, word.capitalize()))
                elif os.path.exists(os.path.join(MOD_ICONS, sid + ".png")) and sid not in [r[0] for r in rows]: rows.append((sid, name, "Wheel move"))
            out[card] = rows
    return out


def names():
    t = open(os.path.join(JAVA, "gacha/GachaCards.java"), encoding="utf-8").read()
    return {c: (n, r) for c, n, r in re.findall(r'new Card\("(\w+)", "([^"]*)", GachaRules\.Rarity\.(\w+)', t)}


def check(all_skills):
    """Moving exactly when Unique or Ultimate; nothing missing, nothing extra; the sheets show the files as they are now."""
    bad, frames = [], {}
    for card, rows in all_skills.items():
        d = os.path.join(HERE, card); ids = {r[0] for r in rows}; sheet_im = Image.open(os.path.join(d, "sheet.png")).convert("RGB")
        real = {sheet_im.crop((946, y, 978, y + 32)).tobytes() for y in range(86, sheet_im.height - 32, 150)}
        for extra in {os.path.basename(p)[:-4] for p in glob.glob(d + "/*.png")} - ids - {"sheet"}: bad.append(f"{card}: {extra} is no skill of this follower")
        for sid, name, kind in rows:
            p = os.path.join(d, sid + ".png")
            if not os.path.exists(p): bad.append(f"{card}: {sid} missing"); continue
            im = Image.open(p).convert("RGB"); fr = [im.crop((0, y, 32, y + 32)) for y in range(0, im.height, 32)]; frames[sid] = fr; move = kind in MOVING
            if im.size != ((32, 512) if move else (32, 32)): bad.append(f"{sid}: {kind} but {im.size}")
            if move and len({x.tobytes() for x in fr}) < 8: bad.append(f"{sid}: fewer than 8 different frames")
            for ext in (".png.mcmeta", ".gif"):
                if os.path.exists(os.path.join(d, sid + ext)) != move: bad.append(f"{sid}: {kind}, wrong {ext}")
            if move and json.load(open(p + ".mcmeta")) != {"animation": {"frametime": 3}}: bad.append(f"{sid}: mcmeta")
            if not real & {x.tobytes() for x in fr}: bad.append(f"{sid}: not on {card}/sheet.png as it is now")
            old = os.path.join(MOD_ICONS, sid + ".png")
            if not os.path.exists(old): bad.append(f"{sid}: no icon in the mod to compare with")
            elif first(old).convert("RGB").tobytes() in {x.tobytes() for x in fr}: bad.append(f"{sid}: same as the old icon")
    return bad, frames


COLS, TW, TH, HEAD, TOP = 4, 270, 226, 42, 62


def page(cards, n, f, sk, nm, frames):
    rows = [-(-len(sk[c]) // COLS) for c in cards]; im = Image.new("RGB", (COLS * TW + 16, TOP + sum(HEAD + r * TH for r in rows) + 8), (20, 22, 32)); d = ImageDraw.Draw(im)
    d.text((16, 10), f"Follower skill icons, {n} of {len(PAGES)}", font=font(20), fill=GOLD); d.text((16, 38), "Big: new. Small: in the mod now, and the new one at real size. Preview only, scripted pixel art.", font=font(12, False), fill=(170, 176, 198)); y = TOP
    for c, r in zip(cards, rows):
        d.text((16, y + 9), nm[c][0], font=font(20), fill=W); d.text((26 + d.textlength(nm[c][0], font=font(20)), y + 15), nm[c][1], font=font(14), fill=GOLD); y += HEAD
        for i, (sid, name, kind) in enumerate(sk[c]):
            x, ty = 8 + i % COLS * TW, y + i // COLS * TH; d.rectangle((x + 2, ty, x + TW - 4, ty + TH - 6), fill=(30, 33, 48)); fr = frames[sid]; now = fr[f] if f is not None and len(fr) > 1 else fr[STILL.get(sid, 6) if len(fr) > 1 else 0]
            im.paste(now.resize((160, 160), 0), (x + 10, ty + 8)); tx = x + 182
            d.text((tx, ty + 8), "NOW", font=font(11), fill=(150, 156, 180)); im.paste(first(os.path.join(MOD_ICONS, sid + ".png")).convert("RGB").resize((64, 64), 0), (tx, ty + 24))
            d.text((tx, ty + 102), "REAL SIZE", font=font(11), fill=(150, 156, 180)); im.paste(now, (tx, ty + 118))
            s = 15
            while d.textlength(name, font=font(s)) > TW - 24: s -= 1
            d.text((x + 10, ty + 174), name, font=font(s), fill=W); d.text((x + 10, ty + 197), kind + (", moves" if len(fr) > 1 else ", still"), font=font(12), fill=TINT.get(kind, (190, 194, 206)))
        y += r * TH
    return im


if __name__ == "__main__":
    sk, nm = skills(), names(); assert sorted(sum(PAGES, ())) == sorted(sk), "a follower with skills is on no page"
    bad, frames = check(sk); print("\n".join(bad) or "all checks passed"); kinds = [r[2] for v in sk.values() for r in v]
    print(len(sk), "followers,", len(kinds), "icons:", {k: kinds.count(k) for k in dict.fromkeys(kinds)}, "| moving:", sum(len(v) > 1 for v in frames.values())); print("cards with no kit skills:", len(set(nm) - set(sk)))
    if bad: sys.exit(1)
    for n, cards in enumerate(PAGES, 1):
        out = os.path.join(HERE, f"gallery_{n}"); page(cards, n, None, sk, nm, frames).save(out + ".png", optimize=True); gif([page(cards, n, f, sk, nm, frames) for f in range(F)], out + ".gif"); mb = os.path.getsize(out + ".gif") / 1e6; print(out + ".gif", f"{mb:.2f} MB"); assert mb < 8
