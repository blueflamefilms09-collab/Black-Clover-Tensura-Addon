"""table.py Class.java NAME tag rowsfile : writes the numbers of tips.sh into the array `NAME = {/*tag*/...}`"""
import re,sys
f,tag,rows=sys.argv[1:]; R=[l.split()[1:] for l in open(rows)]; s=open(f).read(); body=", ".join(re.sub(r'^(-?)0\.(\d)',r'\1.\2',f"{float(x):.2f}").replace('.00','0') if 0 else f"{float(x):.2f}f" for r in R for x in r)
n=re.sub(r'\{/\*'+tag+r'\*/[^}]*\}','{/*'+tag+'*/ '+body+'}',s); assert n!=s or body in s,tag; open(f,'w').write(n)
