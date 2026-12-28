"""Lucifero's armour as the series draws him (owner, 2026-12-28: "Start on Lucifero's armour while that builds"): pale skin with dark creases that burst from the chest, pointed shoulders and elbows, four ringed horns,
long white hair, black nails, a torn black waistcloth and four bat wings. In the mod since 7.88.0, with the wings (tools/armour/build_robes.py). `python3 -B tools/armour/older/lucifero.py <out.jpg> [picture of today's look]`"""
import tempfile
from kit import *
MATS = {"p": ramp("#dcd6d0", .55), "l": ramp("#ada29d", .5), "s": ramp("#857b7c", .6), "z": ramp("#2a252b", 1.1), "a": ramp("#17141b", 1.5), "c": ramp("#2c2735", 1.2), "m": ramp("#4a3f5e", .9), "o": ramp("#3a3340", 1), "w": ramp("#ebe8ec", .6), "v": ramp("#b9b4c2", .7), "x": ramp("#0b0a0e", 1)}


def horn(a, sign, parts):
    """Boxes that shrink towards the tip, a dark and a light ring in turn."""
    for i, (x, y, z, size, inf) in enumerate(parts):
        ring = "o" if i % 2 else "a"
        a.box("armorHead", [sign * x - size / 2, y, z - size / 2], [size] * 3, full(ring, size, size, size), inf, [0, 0, 0], [0, 32, 0], seed=3 + i)


def wing(a, sign, y, rows, turn, tilt):
    n = len(rows[0]); art = [r if sign > 0 else r[::-1] for r in rows]          # rows are drawn from the shoulder outwards
    plank(a, "armorBody", [.6 if sign > 0 else -.6 - n, y - len(rows), 3.1], art, (0, -sign * turn, sign * tilt), (sign * .6, y, 3.1), back=[r[::-1] for r in art], side="a", seed=7)


UPPER = ["......aa....", "..aaaaaaa...", ".aammammmaa.", "aammamammmaa", "aammammammma", "ammamammamma", "ammamammamma", "ammamammamma", ".mmamammamma", ".mma.mmamm.a", "..ma..mamm.a", "..m...ma.m.a", "...a...a.m.a", ".......a...a", "...........a"]
LOWER = ["aaaaa.....", "aammaaa...", ".ammammaa.", ".amammamaa", "..mammamma", "..m.mmamma", "..a..ma.ma", ".....a..ma", "........a."]


def lucifero(wings=True):
    a = Armour(MATS)
    front = ["pppllppp", "plpllplp", "pplsslpp", "llszzsll", "llszzsll", "pplsslpp", "plpllplp", "pppllppp", "pppppppp", "lpplpplp", "szpsppzs", "zzzzzzzz"]; back = ["pppllppp", "lppllppl", "plpllplp", "ppplllpp", "pppllppp", "lppllppl", "plpllplp", "pppllppp", "pppllppp", "lpplpplp", "zspszpsz", "zzzzzzzz"]
    side = ["pppp"] * 3 + ["pppl", "ppll", "pppl", "pppp", "pppp", "pppp", "lppl", "zspz", "zzzz"]
    body(a, *[f"{r}|{f}|{r[::-1]}|{b}" for r, f, b in zip(side, front, back)], inf=.32, top=["pppppppp"] * 4)
    limb(a, "armorRightArm", *["pppp|pppp|pppp|pppp", "pppp|lppp|pppp|pppl", "plpp|lppp|pppp|pppl", "plpp|pppp|pppp|pppp", "llpp|pppp|pppl|lppl", "slpp|lppp|ppls|slls", "zslp|slpp|plsz|zssz", "slpp|lppp|ppls|slls", "llpp|pppp|pppl|lppl", "pppp|pppp|pppp|pppp", "pplp|plpl|plpp|plpp", "zpzp|zpzz|pzpz|zpzz"], inf=.32, top=["pppp"] * 4, bottom=["zzzz"] * 4)
    a.box("armorRightArm", [-8, 24, -1.5], [3, 1, 3], full("p", 3, 1, 3), .25, mirror=True, seed=2); a.box("armorRightArm", [-8.2, 25, -1], [2, 1, 2], full("l", 2, 1, 2), .15, mirror=True, seed=2); a.box("armorRightArm", [-8.3, 26, -.5], [1, 2, 1], full("s", 1, 2, 1, **{f: ["z", "s"] for f in FACES}), .1, mirror=True, seed=2)
    a.box("armorRightArm", [-7, 17, 2.1], [2, 1, 1], full("s", 2, 1, 1), .1, mirror=True, seed=2); a.box("armorRightArm", [-6.6, 17.2, 3], [1, 1, 1], "z", 0, mirror=True, seed=2)
    leg(a, "aaaa|aaaa|aaaa|aaaa", "aaca|aaca|acaa|aaca", "aaaa|aaaa|aaaa|aaaa", "zpzp|pzpz|zpzp|zpzp", "zpsp|pzps|spzp|spzp", "spsp|pspl|splp|spsp", "lpsp|pspl|lplp|splp", "lppp|pspp|lppp|lplp", "pppp|plpp|pppp|pplp", "pppp|pppp|pppp|pppp", "pplp|plpl|plpp|pppp", "ppzp|zpzp|pzpp|pppp", inf=.24)
    # the torn cloth hangs from the legs, so it walks along
    plank(a, "armorRightLeg", [-4.6, 3.2, -3], ["aaaaa", "aaaca", "acaaa", "acaaa", "aaaca", "aa.ca", "a..aa", "a..a.", "...a."], (4, 0, 0), (-2, 12.2, -2.4), mirror=True); plank(a, "armorRightLeg", [-4.6, 1.6, 2.2], ["aaaaa", "acaaa", "acaaa", "aaaca", "aaaca", "aaaaa", "ac.aa", "a..ca", "a..a.", ".  a.".replace(" ", "."), "...a."], (-4, 0, 0), (-2, 12.2, 2.4), back=["aaaaa", "aaaca", "aaaca", "acaaa", "acaaa", "aaaaa", "aa.ca", "ac..a", ".a..a", ".a...", ".a..."], mirror=True)
    flank(a, "armorRightLeg", [-5.2, 2.6, -2.5], ["aaaaa", "acaaa", "aaaca", "aaaca", "acaaa", "acaaa", "aa.ca", "a..aa", "a...a", "....a"], (0, 0, -4), (-4.6, 12.2, 0))
    hair = ["wwwwwwww", "wwvwwwvw", "wvwwwvww", "wvwwwv..", "wwvww...", "wwvww...", "vwwv....", "wwvw...."]          # back to front on the wearer's right side
    a.box("armorHead", [-4, 24, -4], [8, 8, 8], {"front": ["wwvwwvww", "wwv..vww", "ww....ww", "v......v"] + ["........"] * 4, "back": ["wwvwwvww", "wvwwwwvw"] * 4, "right": hair, "left": [r[::-1] for r in hair], "top": ["wwvwwvww", "wvwwwwvw"] * 4}, .82, seed=6)
    plank(a, "armorHead", [-4.5, 14.5, 4.4], ["wwvwwwvww", "wvwwwwwvw", "wvwwvwwvw", "wwvwvwvww", "wwvwwwvww", "wvwwvwwww", "wvwwvwwvw", ".wvwvwwv.", ".wv.wwvw.", ".v..wv.w.", "....w..w."], (3, 0, 0), (0, 25.5, 4.4), back=["wwvwwwvww", "wvwwwwwvw", "wvwwvwwvw", "wwvwvwvww", "wwvwwwvww", "wwwwvwwvw", "wvwwvwwvw", ".vwwvwvw.", ".wvww.vw.", ".w.vw..v.", ".w..w...."])
    for sign in (1, -1):
        horn(a, sign, [(4, 30, -1.8, 2, .3), (5, 31.8, -2.1, 2, .2), (5.8, 33.6, -2.3, 2, .05), (6.1, 35.3, -2.3, 2, -.15), (5.9, 36.9, -2.1, 2, -.38), (5.4, 38.4, -1.8, 1, -.05), (4.8, 39.3, -1.5, 1, -.25)])
        horn(a, sign, [(3.6, 30.6, 2, 2, .2), (4.3, 32.2, 2.9, 2, .1), (4.7, 33.8, 3.8, 2, -.1), (4.6, 35.2, 4.6, 2, -.3), (4.2, 36.6, 5.2, 1, 0), (3.7, 37.5, 5.5, 1, -.2)])
        a.box("armorHead", [sign * 5.0 - .5, 27.2, -1.2], [1, 2, 2], full("p", 1, 2, 2, right=["pp", "pp"], left=["pp", "pp"]), 0, seed=2); a.box("armorHead", [sign * 5.5 - .5, 28.4, .4], [1, 1, 2], full("p", 1, 1, 2), -.12, seed=2)          # the pointed ear
        if wings: wing(a, sign, 27, UPPER, 26, 6); wing(a, sign, 15.5, LOWER, 34, -6)
    return a


if __name__ == "__main__":
    from skin_render import draw, geo_quads, skin_quads
    from make_player import player
    from PIL import Image, ImageDraw
    W, H = 300, 470; now = Image.open(sys.argv[2]).convert("RGB") if len(sys.argv) > 2 else None; skin, tmp = skin_quads(player()), tempfile.mkdtemp(); out = Image.new("RGB", (5 * W, H + 20), (18, 18, 24)); d = ImageDraw.Draw(out)
    if now: now.thumbnail((W, H)); out.paste(now, (0, 20))
    views = [(1, 28, "NEW, WITH HIS WINGS FOLDED"), (1, 205, "FROM BEHIND"), (0, 0, "WITHOUT WINGS"), (0, 90, "FROM THE SIDE")]; d.text((6, 5), "NOW", fill=(240, 220, 150))
    for i, (w, yaw, title) in enumerate(views):
        a = lucifero(bool(w)); a.save(os.path.join(tmp, str(i))); out.paste(draw(skin + geo_quads(os.path.join(tmp, f"{i}.geo.json"), a.img), yaw, 10, 10, (W / 10, H / 10), (0, 20, 0)), ((i + 1) * W, 20)); d.text(((i + 1) * W + 6, 5), title, fill=(240, 220, 150))
    out.save(sys.argv[1], quality=92)
