import sys
def edits(f,L):
    s=open(f).read()
    for a,b in L:
        assert s.count(a)==1,(s.count(a),a[:100]); s=s.replace(a,b)
    open(f,'w').write(s)
