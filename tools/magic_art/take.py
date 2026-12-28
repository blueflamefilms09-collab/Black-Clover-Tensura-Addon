"""Puts a finished drawing folder of the kit into the mod: python3 -I take.py <repo> <work folder> <art name>=<book> ...
Class -> vfx/client/flow, figures, pictures (magic_kit_draft -> magic_kit_<art>), MagicMesh.NAMES, MagicArts.ALL and the rows of rows.txt in spell_arts.txt. Again on the same folder = refreshed."""
import re, shutil, sys
from pathlib import Path
repo, work = Path(sys.argv[1]), Path(sys.argv[2]); art, book = sys.argv[3].split("=")
java = repo / "src/main/java/com/newuniverse/nusmp/vfx/client"; res = repo / "src/main/resources/assets/anime_multiverse"
src = next(p for p in work.glob("*Spells.java") if "extends MagicArt" in p.read_text()); cls = src.stem
dest = java / "flow" / src.name
if dest.exists() and "extends MagicArt" not in dest.read_text(): sys.exit(f"{src.name} is already another class of the mod")
code, pics = src.read_text(), []
for kind, back in (("kit", 1), ("own", 2)):
    if not (work / f"tex/magic_{kind}_draft.png").exists(): continue
    name = f"magic_{kind}_{art}"
    code, n = re.subn(rf"(?:MagicMesh\.)?NAMES\.length - {back}\b", f'picture("{name}")', code)
    if not n: print(f"note: {cls} does not use its {kind} picture, left out"); continue
    shutil.copyfile(work / f"tex/magic_{kind}_draft.png", res / f"textures/particle/{name}.png"); pics.append(name)
if "NAMES.length" in code: sys.exit(f"{cls}: a picture without a file")
dest.write_text(code)
for f in work.glob("assets/anime_multiverse/paint_figures/*.txt"): shutil.copyfile(f, res / "paint_figures" / f.name)
mesh = java / "follower/MagicMesh.java"; s = mesh.read_text()
for name in pics:
    if f'"{name}"' in s: continue
    a = s.index("String[] NAMES"); e = s.index("};", a); s = s[:e] + f', "{name}"' + s[e:]
mesh.write_text(s)
arts = java / "flow/MagicArts.java"; s = arts.read_text(); entry = f'Map.entry("{art}", {cls}::new)'
if entry not in s:
    a = s.index("Map.ofEntries(") + len("Map.ofEntries("); e = s.index(");", a); old = s[a:e].strip()
    s = s[:a] + (old + "," if old else "") + "\n        " + entry + s[e:]
arts.write_text(s)
rows = work / "rows.txt"
if rows.exists():
    table = res / "spell_arts.txt"; s = re.sub(rf"(?ms)^@ {re.escape(art)} .*?(?=^@ |\Z)", "", table.read_text()).rstrip("\n")
    table.write_text(s + f"\n@ {art} {book}\n" + rows.read_text().strip() + "\n")
print(cls, art, pics, "rows" if rows.exists() else "NO ROWS YET")
