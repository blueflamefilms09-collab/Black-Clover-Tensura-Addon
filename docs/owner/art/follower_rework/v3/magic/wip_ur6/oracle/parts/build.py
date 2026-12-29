# joins head.java + every part*.java, fills in the sap cell
import sys,glob
D='/home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/verdant_oracle/kit'; sys.path.insert(0,D); sys.dont_write_bytecode=True
from paint_kit import AT
S='/tmp/claude-0/s/477939591718/scratchpad/ur6/oracle'
x,y,w,h=AT['sap']; s=open(S+'/work/head.java').read()
for k,v in (('SAPX0',(x+1)/256),('SAPX1',(x+w-1)/256),('SAPY0',(y+1)/256),('SAPY1',(y+h-1)/256)): s=s.replace('@%s@'%k,'%.5f'%v)
have=''
x2,y2,w2,h2=AT['petal']; P2=(('PETALX0',(x2+1)/256),('PETALX1',(x2+w2-1)/256),('PETALY0',(y2+1)/256),('PETALY1',(y2+h2-1)/256))
for f in sorted(glob.glob(S+'/work/part*.java')): have+=open(f).read()+'\n'
for k,v in P2: have=have.replace('@%s@'%k,'%.5f'%v)
import re
def cell_(k):
    X,Y,W,H=AT[k[1].lower()]; return '%.5f'%((X+1 if k[3]=='0' else X+W-1) if k[2]=='X' else (Y+1 if k[3]=='0' else Y+H-1),) if 0 else '%.5f'%(((X+1 if k[3]=='0' else X+W-1) if k[2]=='X' else (Y+1 if k[3]=='0' else Y+H-1))/256)
have=re.sub(r'@([A-Z]+)([XY])([01])@',cell_,have)
for n in 'garden hungry owl twoLeaves apples mapleKeys fairyRing beanstalk oneLeaf willow'.split():
    if ' '+n+'(MagicMesh m, float t)' not in have: have+='    private static void %s(MagicMesh m, float t) {}\n'%n
if len(sys.argv)>1:  # zoo
    s=s.replace('        switch (move) {','        if (move.equals("oracle_zoo")) { zoo(m, t); return true; }\n        switch (move) {',1)
    import re
    L=[]
    for f in ('OracleModels','OracleModels2'):
        L+=[f+'.'+n for n in re.findall(r'Props.Model (\w+) =',open(S+'/follower/magic/'+f+'.java').read())]
    print({i:n for i,n in enumerate(L)})
    have+='    private static final Props.Model[] ZOO = {'+', '.join(L)+'};\n    private static void zoo(MagicMesh m, float t) { int i = Math.round(t); if (i >= ZOO.length) return; Props.Model d = ZOO[i]; float hi = 0, lo = 0, wd = 0; for (int k = 0; k < d.faces * 12; k += 3) { hi = Math.max(hi, d.at[k + 1]); lo = Math.min(lo, d.at[k + 1]); wd = Math.max(wd, Math.max(Math.abs(d.at[k]), Math.abs(d.at[k + 2]))); } if (d == OracleModels2.HEDGE || d == OracleModels2.WINTERHEDGE) wd = 4; float s = 3 / Math.max(hi - lo, wd * 1.6f); put(m, d, at(A, 0, -lo * s, 3 + (d == OracleModels2.HEDGE ? -8 * s : d == OracleModels2.WINTERHEDGE ? -12 * s : 0), 0, 0, 0, s)); }\n'
open(S+'/follower/magic/OracleMoves.java','w').write(s+have+'}\n')
