"""5.86.0: finds items that are registered (have an item model) but are named in no recipe, loot table, advancement, tag or Java code beyond the one place that registers them. A CANDIDATE list, not a verdict:
an id built in code ("ring_" + name) or given by an item tag shows up as unused here. Writes docs/unused_items_audit.md. Run: python3 -B tools/audit_items.py"""
import collections
import os
import re

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
MODELS = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/models/item")
ids = sorted({f[:-5].replace("_icon", "") for f in os.listdir(MODELS) if f.endswith(".json") and "/" not in f})
tok = collections.Counter()
for base in ("src/main/java", "src/main/resources/data"):
    for root, _, fs in os.walk(os.path.join(ROOT, base)):
        for f in fs:
            if f.endswith((".java", ".json", ".mcfunction")):
                for w in re.findall(r"[a-z][a-z0-9_]+", open(os.path.join(root, f), encoding="utf-8", errors="ignore").read()):
                    tok[w] += 1
unused = [i for i in ids if tok[i] == 0]
one = [i for i in ids if tok[i] == 1]
out = ["# Items with no use found (candidates, 5.86.0)\n", "Scanned %d item models. **%d** are named nowhere in the Java code or data (not registered under that exact text, so they are built dynamically, or are leftovers); **%d** are named exactly once (usually only the line that registers them: nothing crafts, drops or uses them).\n" % (len(ids), len(unused), len(one)),
       "A name built in code (a prefix plus a word) shows up here although it works, so check each before removing. Nothing was removed (CLAUDE.md rule 2).\n", "\n## Named nowhere (%d)\n" % len(unused)] + ["- " + i for i in unused] + ["\n## Named once (%d)\n" % len(one)] + ["- " + i for i in one]
open(os.path.join(ROOT, "docs", "unused_items_audit.md"), "w").write("\n".join(out) + "\n")
print(len(ids), len(unused), len(one))
