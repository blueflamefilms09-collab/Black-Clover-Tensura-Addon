import gzip,struct,io
class R:
    def __init__(s,b): s.b,s.i=b,0
    def __call__(s,f): v=struct.unpack_from('>'+f,s.b,s.i); s.i+=struct.calcsize('>'+f); return v if len(v)>1 else v[0]
    def raw(s,n): v=s.b[s.i:s.i+n]; s.i+=n; return v
def fx(path):
    """header of a .fx.gz: dict with raw pieces; 'tail' = all tracks untouched"""
    r=R(gzip.open(path).read()); d={}; assert r('b')==1; d['ticks']=r('H'); d['target'],d['rigid']=r('ff'); d['flags']=r('b'); n=r('b'); d['places']=r.raw(n*8); n=r('b'); N=(d['ticks']+1)
    d['limb']={}; 
    for _ in range(n): i=r('b'); d['limb'][i]=list(r(f'{N*3}h'))
    d['lift']=list(r(f'{N}h')) if r('b') else []
    d['away']=[]
    for _ in range(r('b')): k=r('b'); d['away'].append((r.raw(k).decode(),*r('hh')))
    d['turns']={}
    if d['flags']&16:
        for _ in range(r('b')): k=r('b'); nm=r.raw(k).decode(); d['turns'][nm]=list(r(f'{N*3}h'))
    d['tail']=r.b[r.i:]; d['tracks']=struct.unpack('>H',d['tail'][:2])[0]; return d
def save(d,path):
    o=io.BytesIO(); W=lambda f,*v:o.write(struct.pack('>'+f,*v)); fl=d['flags']|16 if d['turns'] else d['flags']&~16
    W('bHffbb',1,d['ticks'],d['target'],d['rigid'],fl,len(d['places'])//8); o.write(d['places']); W('b',len(d['limb']))
    for i,v in d['limb'].items(): W('b',i); W(f'{len(v)}h',*v)
    W('b',int(bool(d['lift']))); d['lift'] and W(f"{len(d['lift'])}h",*d['lift']); W('b',len(d['away']))
    for a in d['away']: W('b',len(a[0])); o.write(a[0].encode()); W('hh',*a[1:])
    if d['turns']:
        W('b',len(d['turns']))
        for k,v in d['turns'].items(): W('b',len(k)); o.write(k.encode()); W(f'{len(v)}h',*v)
    o.write(d['tail']); open(path,'wb').write(gzip.compress(o.getvalue(),9,mtime=0))
