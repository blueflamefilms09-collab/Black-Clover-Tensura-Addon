"""Spirit of Boreas as the anime's halberd: python -B boreas_sheet.py <model dir> <picture>     the bow of now / front / angled / in the hand (posed like the mod's black halberd)"""
from clover_sheet import *
i, B = "spirit_of_boreas", "magic_emperors_black_halberd"; all_run.RS[i] = boreas; k = os.path.join(out, i); m, _ = all_run.build(i, out); print(sum(l[:1] == "q" for l in open(k + ".txt")), "quads")
now = os.path.join(V.A, "weapon_meshes", i + ".txt"), os.path.join(V.A, "textures/entity/weapon", i); b = V.load(os.path.join(V.A, "weapon_meshes", B + ".txt")); m2 = dict(m, place=b["place"])
C = [("NOW: a bow", turned(V.load(now[0]), now[1], 380, 1000, 0)), ("NEW: halberd", turned(m, k, 520, 1000, 0)), ("", turned(m, k, 420, 1000, 50))] + [(n, CP.hand(m2, k, B, 760, 1000, yaw=y, dist=5.6, target=(0, .95, -.5), bg=(.36, .39, .46), bright=1)) for n, y in (("in the hand", 150), ("", 265))]
im = Image.new("RGB", (sum(c.width + 10 for _, c in C), 1000)); x = 0
for n, c in C: im.paste(c, (x, 0)); ImageDraw.Draw(im).text((x + 14, 12), n, font=F(34), fill=(255, 214, 110)); x += c.width + 10
im.save(sys.argv[2], quality=90)
