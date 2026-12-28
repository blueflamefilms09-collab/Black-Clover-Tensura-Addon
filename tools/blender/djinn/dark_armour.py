"""The Dark Djinns' armour: python -B dark_armour.py <out> [id ...]
The same models and the same layout of the skin as the light sets (assets djinn/b_<id>), recoloured like the dark weapons (dark_weapons.dark): black plates with a gold rim one pixel wide, deep cloth, the Djinn's own glow.
Writes <id>_b_dark_armor.png and <id>_b_dark_armor_glow.png. Run it again after a light skin changes."""
import glob, os, sys, tempfile
from PIL import Image
from dark_weapons import A, ROSTER, dark

if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for i in sys.argv[2:] or sorted(ROSTER):
        with tempfile.NamedTemporaryFile("w", suffix=".txt") as mesh:              # every piece shares the one skin
            for f in sorted(glob.glob(os.path.join(A, "djinn", "b_" + i, "*.txt"))): mesh.write(open(f).read() + "\n")
            mesh.flush(); tx = os.path.join(A, "textures", "entity", "djinn", i + "_b_armor")
            body, glow = dark(i, Image.open(tx + ".png").convert("RGBA"), Image.open(tx + "_glow.png"), mesh.name, armour=True)
        body.save(os.path.join(out, i + "_b_dark_armor.png"), optimize=True); glow.save(os.path.join(out, i + "_b_dark_armor_glow.png"), optimize=True)
