"""Writes into RoninMoves.java where the sword is, for the moments in which the effect draws it (a look can take a piece away only once in a move): every pose file may say SWORD = (from, to) and HILT = (from, to), one row a tick.
  tables.py <RoninMoves.java>"""
import importlib, os, re, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); D = os.path.join(HERE, "../effects"); sys.path.insert(0, D); import kr
out = []
for f in sorted(os.listdir(D)):
    if not f.endswith(".py") or f == "kr.py": continue
    e = importlib.import_module(f[:-3])
    for what, fn in (("SWORD", kr.grip), ("HILT", kr.sheath)):
        if hasattr(e, what):
            a, b = getattr(e, what); rows = [v for t in range(a, b + 1) for v in fn(e.state(t))]; txt = ", ".join(re.sub(r"^(-?)0\.", r"\1.", f"{v:.2f}") + "f" for v in rows); lines = [txt[i:i + 6000] for i in range(0, len(txt), 6000)]
            out.append(f"    private static final float[] {f[:-3].upper()}_{what} = {{{''.join(lines)}}};")
s = open(sys.argv[1], encoding="utf8").read(); a, b = "    // <tables>: kit/tables.py writes these\n", "    // </tables>\n"; i, j = s.index(a) + len(a), s.index(b); open(sys.argv[1], "w", encoding="utf8").write(s[:i] + "\n".join(out) + "\n" + s[j:])
