"""Prints where the fist and the blade are at every tick of a move, for the tables in IronvineMoves.java (hundredths; x, y, z of the fist, then the way the blade points). A turn on the spot ("spin") is left out: the Java adds it.
  python3 -B swords.py <IronvineMoves.java>     writes them between the marks in that file"""
import importlib, os, re, sys
sys.dont_write_bytecode = True; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from iron import limbs
rows = []
for name, last in (("riposte", 24), ("basket_guard", 20), ("garden_shears", 8), ("creeping_runner", 8), ("wreath_of_blades", 12), ("iron_bloom", 20)):
    keys = [(t, {k: v for k, v in p.items() if k != "spin"}) for t, p in importlib.import_module(name).KEYS]; out = []
    for t in range(last + 1): _, _, f, p = limbs(keys, t); out += [str(int(round(v * 100))) for v in (*f, *((p - f) / np.linalg.norm(p - f)))]
    rows.append(f"    private static final short[] IN_{name.split('_')[0].upper()} = {{{', '.join(out)}}};")
s = open(sys.argv[1], encoding="utf8").read(); a, b = "    // <swords.py>\n", "    // </swords.py>\n"
open(sys.argv[1], "w", encoding="utf8").write(s[:s.index(a) + len(a)] + "\n".join(rows) + "\n" + s[s.index(b):])
