"""Before / after picture of a monster group: python3 -B tools/dungeon_monsters/before_after.py <out.jpg> [2]"""
import os, sys, tempfile
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from group1 import ALL, ROOT, geo_quads, draw
import group2
A = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse")
SET = (("goblin", "torch_raid_goblin", 30, "Goblin Raider", "runs in, hacks, keeps its shield up"), ("skeleton", "tomb_wight_sentry", 40, "Grave Guard", "holds the line for the ones behind it"), ("slime", "dewdrop_slimeling", 34, "Swallower Slime", "its last victims still float inside"),
       ("wolf", "blood_moon_werewolf_huntsman", 38, "Bonemask Wolf", "circles, then the pack charges at once"), ("bandit", "tarnished_brigand_lieutenant", 40, "Stair Cutpurse", "goes around you, two knives"), ("knight", "hollow_knight_of_the_ashen_gate", 48, "Hollow Knight", "leads the squad, blocks for it"))
if sys.argv[2:] == ["2"]:
    ALL = group2.ALL
    SET = (("orc", "orc_whelp_slasher", 60, "Tusk Orc", "swings its great axe wide, hard to stop"), ("lizard", "dripstone_skink_skulker", 49, "Marsh Lizardman", "stabs past its shell shield, then backs off"), ("deadknight", "tomb_wight_sentry", 56, "Dead Knight", "a soul burns in its open chest"),
           ("cultist", "candle_acolyte", 52, "Candle Cultist", "stays behind the others and casts"), ("golem", "pebble_sentry", 66, "Vault Golem", "slow wall of stone, guards the crystal"), ("bat", "pit_bat_swarmlord", 84, "Lantern Bat", "drops from above, bites, flies off"))
SIDE = {"orc": -9, "golem": -3, "bat": 9}  # shifts the picture so weapon and wings stay in it
F = lambda s: ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", s)
W, H, B = 800, 640, 300; sheet = Image.new("RGB", (W * 3, H * 2), (30, 32, 38)); d = ImageDraw.Draw(sheet)
for i, (n, old, h, name, line) in enumerate(SET):
    x, y = i % 3 * W, i // 3 * H; g = "%s/geo/entity/foundry_%s.geo.json" % (A, old); q = geo_quads(g, Image.open("%s/textures/entity/foundry_%s.png" % (A, old)))
    top = max(p[0][1] for p in q); sheet.paste(draw(q, -32, 10, 350 / (top * 1.1), size=(top * 1.1 * (B - 10) / 350, top * 1.1), center=(0, top / 2, 0), bg=(44, 46, 54)), (x + 5, y + 120))
    m = ALL[n](); t = os.path.join(tempfile.mkdtemp(), n); m.save(t); sheet.paste(draw(geo_quads(t + ".geo.json", m.img), -32, 10, 520 / h, size=(h * (W - B - 10) / 520, h), center=(SIDE.get(n, 0), h / 2 - 2, 0), bg=(66, 71, 84)), (x + B + 5, y + 5))
    d.text((x + 12, y + 90), "TODAY", (170, 175, 185), F(20)); d.text((x + B + 14, y + 10), "NEW", (255, 210, 90), F(22)); d.text((x + 12, y + 540), name, (255, 255, 255), F(34)); d.text((x + 12, y + 588), line, (190, 195, 205), F(22))
sheet.save(sys.argv[1], quality=90)
