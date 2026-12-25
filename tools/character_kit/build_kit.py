"""Packs the character kit: the guide, the scripts, every ready character and the sources they come from, in the folders the scripts expect.
  python3 build_kit.py OUT [sheets_folder]   writes OUT_part1.zip (works alone) and OUT_part2.zip (the big characters' sources), each under 30 MB;      about a minute. What the scripts read is taken from a real run, so nothing is missing."""
import os, re, runpy, shutil, sys, tempfile, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", "..")); out = os.path.abspath(sys.argv[1]); sheets = sys.argv[2] if len(sys.argv) > 2 else None
sys.dont_write_bytecode = True; read = set()
sys.addaudithook(lambda e, a: read.add(os.path.realpath(a[0])) if e == "open" and isinstance(a[0], str) and a[0].startswith(ROOT) else None)
tmp = tempfile.mkdtemp(); sys.argv = ["make_character.py", "--all", "--out", os.path.join(tmp, "characters_3d")]; sys.path.insert(0, HERE); runpy.run_path(os.path.join(HERE, "make_character.py"), run_name="__main__")
F = "docs/owner/art/follower_rework"; source = lambda p: re.sub(r"__pycache__/([^/.]+)\.[^/]*$", r"\1.py", p)      # a cached module: its script
files = {os.path.relpath(p, ROOT) for p in map(source, read) if os.path.isfile(p)}
SKIP = re.compile(r"(^|/)(fx_|effects?/|first_try|previous_round|shipped|before|render_effects|staff_snapshot|alternative_|__pycache__|refs/)|_before|hinata_layers|tensura_npcs|saiyan|\.gif$|^tools/character_kit/(GUIDE|build_kit)")
def tree(folder, keep=r"."):
    for d, _, fs in os.walk(os.path.join(ROOT, folder)):
        for f in fs:
            p = os.path.relpath(os.path.join(d, f), ROOT)
            if re.search(keep, p) and not SKIP.search(p): files.add(p)
for p in ("npc_skin_guide/tools", "npc_skin_guide/examples", "npc_skin_guide/templates", "npc_skin_guide/images", "docs/previews/avatar_looks", "tools/npc_skin_kit", "docs/owner/summoner_pack/creature_designer/designs/miren.json"): tree(p) if os.path.isdir(os.path.join(ROOT, p)) else files.add(p)
import bake_looks                                                             # the scripts and pictures of the sixteen big ones (their looks, not their abilities)
for c in bake_looks.L: tree(f"{F}/{c}", r"(DESIGN\.md|look[^/]*\.(png|py)|build_[^/]*\.py|make_[^/]*\.py|/model/[^/]*|\.geo\.json|swing|after\.png|motion\.(png|py)|moving_groups\.json)$")
files |= {"npc_skin_guide/01_SKINS.md", "npc_skin_guide/02_ARMOUR.md", "docs/owner/miren_preview.png", "docs/heroweapon/blender_pipeline.md", "tools/blender/bl_lib.py", "tools/blender/gacha_weapons_export.py",
          *(f"docs/owner/summoner_pack/creature_designer/{f}" for f in ("creature_designer.py", "skin_render.py", "CREATURE_GUIDE.md", "requirements.txt"))}
A = "src/main/resources/assets/anime_multiverse"; files |= {f"{A}/animations/entity/summon_miren_new.animation.json", *(os.path.join("tools/blender", f) for f in os.listdir(os.path.join(ROOT, "tools/blender")) if re.match(r"gacha_.*_(prop|staff_v4)\.py$", f))}
files = {f for f in files if not re.search(r"(^|/)(fx_|__pycache__)|^tools/character_kit/(GUIDE|build_kit)", f)}
std = open(os.path.join(ROOT, F, "STANDARD.md"), encoding="utf8").read(); parts = re.split(r"(?m)^(?=## )", std); keep = "".join(p for p in parts[1:] if re.match(r"## [24]\.", p)); assert keep.count("\n## ") == 1
with zipfile.ZipFile(out + "_part1.zip", "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z, zipfile.ZipFile(out + "_part2.zip", "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z2:
    top = "character_kit/"; z.write(os.path.join(HERE, "GUIDE.md"), top + "00_START_HERE.md"); z.writestr(top + "docs/LOOK_CHECKLIST.md", "# How the good looks are built, and the checklist for a new one\n\n" + keep)
    for f in sorted(files - {f"{F}/STANDARD.md"}): (z2 if f.startswith(F) else z).write(os.path.join(ROOT, f), top + f)
    for d, _, fs in os.walk(os.path.join(tmp, "characters_3d")):
        for f in fs: p = os.path.join(d, f); z.write(p, top + os.path.relpath(p, tmp))
    for f in sorted(os.listdir(sheets)) if sheets else (): z.write(os.path.join(sheets, f), top + "pictures/" + f)
shutil.rmtree(tmp)
for p in ("_part1.zip", "_part2.zip"): size = os.path.getsize(out + p); print(p, size // 1000, "kB"); assert size < 29_000_000, "too big for a chat"
