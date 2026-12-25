"""One clip per follower for the owner: the 7 moving attack icons big, and at the size of an ability key. python3 make_clips.py"""
import os, sys
sys.dont_write_bytecode = True
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, "..", "_kit"))
import icon_kit as k
from PIL import Image, ImageDraw
SETS = {"dawnbreaker": ("Dawnbreaker", "dawn_", ["sunlance_volley", "radiant_smite", "solar_flare", "rally_of_dawn", "lightbringers_verdict", "morning_star_dive", "eternal_daybreak"]),
        "ember_archmage": ("Archmage of Embers", "ember_", ["pyre_lance", "meteor_rain", "phoenix_dive", "flame_wall", "phoenix_tears", "inferno_chain", "caldera_throne"]),
        "winterfang": ("Winterfang", "winter_", ["glacier_fang_slash", "frost_barrage", "blizzard_circle", "pounce_rend", "ice_prison", "pack_call", "white_hunt"])}
for card, (name, pre, ids) in SETS.items():
    strips = [Image.open(os.path.join(H, card, pre + i + ".png")).convert("RGB") for i in ids]; out = []
    for f in range(16):
        s = Image.new("RGB", (4 * 236 + 12, 2 * 262 + 146), (20, 22, 30)); d = ImageDraw.Draw(s); d.text((14, 8), name + ": the 7 attacks, moving", font=k.font(24), fill=k.GOLD)
        for n, (i, im) in enumerate(zip(ids, strips)):
            c = im.crop((0, 32 * f, 32, 32 * f + 32)); x, y = 14 + n % 4 * 236, 48 + n // 4 * 262
            s.paste(c.resize((224, 224), 0), (x, y)); d.text((x + 2, y + 228), i.replace("_", " ").title().replace("ringers", "ringer's").replace(" Of ", " of "), font=k.font(17), fill=(230, 230, 240))
            s.paste(c.resize((64, 64), 0), (300 + n * 80, 582))
        d.text((14, 600), "At key size:", font=k.font(20), fill=(230, 230, 240)); out.append(s)
    pal = Image.new("RGB", (out[0].width, out[0].height * 4)); [pal.paste(out[q * 4 + 2], (0, q * out[0].height)) for q in range(4)]; pal = pal.quantize(255)
    q = [o.quantize(palette=pal, dither=0) for o in out]; q[0].save(os.path.join(H, card + ".gif"), save_all=True, append_images=q[1:], duration=150, loop=0); out[7].save(os.path.join(H, card + ".png"))
