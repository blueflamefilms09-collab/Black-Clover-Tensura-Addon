import gzip,struct,io,os,glob
R=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+'/src/main/resources/assets/anime_multiverse/'
class Rd:
    def __init__(s,b): s.b=b; s.i=0
    def u(s,f):
        n=struct.calcsize('>'+f); v=struct.unpack_from('>'+f,s.b,s.i); s.i+=n; return v if len(v)>1 else v[0]
def load(id):
    r=Rd(gzip.open(glob.glob(R+f'**/follower_look/{id}.look.gz',recursive=True)[0]).read()); ver=r.u('b'); L=dict(slim=r.u('?'),rest=r.u('18f'),swing=r.u('2f'),out=r.u('2f'))
    for _ in range(r.u('b')): r.u('i3f')
    G=[]
    for _ in range(r.u('b')):
        n=r.u('b'); g=dict(name=r.b[r.i:r.i+n].decode()); r.i+=n; g['limb'],g['parent'],g['hang'],g['held']=r.u('4b'); g['pivot']=r.u('3f'); g['sway']=r.u('3f'); r.u('2f?3f2f?3ff2b3ff'); G.append(g)
    Q=[]
    for _ in range(r.u('b')):
        add=r.u('b')==2; r.u('b'); c=r.u('H'); r.u('2H')
        for q in range(c):
            g=r.u('b'); br=r.u('?'); n=r.u('3b'); v=r.u('20f')
            if ver==2 and r.u('?'): r.u('12f')
            Q.append(dict(g=g,bright=br,add=add,n=[k/127 for k in n],v=[v[k:k+5] for k in range(0,20,5)]))
    assert r.i==len(r.b),(r.i,len(r.b)); L.update(groups=G,quads=Q); return L
if __name__=='__main__':
    from collections import Counter
    for f in sorted(glob.glob(R+'**/*.look.gz',recursive=True)):
        i=os.path.basename(f)[:-8]; l=load(i); c=Counter(q['g'] for q in l['quads'])
        print(i,'slim' if l['slim'] else '',len(l['quads']),' '.join(f"{g['name']}:{g['limb']}{'hmo'[0] if 0 else ['','M','O'][g['held']]}={c[k]}" for k,g in enumerate(l['groups'])))
