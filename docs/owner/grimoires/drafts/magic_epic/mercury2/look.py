import sys; from PIL import Image
# look.py out page:cols... : chosen ticks (row "own eyes" and row "behind"/"front") of n_<page>.png beside the old ones
out=sys.argv[1]; R=[]
for a in sys.argv[2:]:
    p,c=a.split(':'); c=[int(k) for k in c.split(',')]
    for d in (('../hq_mercury/','') if '-o' in out else ('',)):
        i=Image.open(d+'n_%s.png'%p).convert('RGB'); w=480; h=270; 
        for r in range(3): R.append([i.crop((w*k,h*r,w*k+w,h*r+h)) for k in c])
S=Image.new('RGB',(480*max(map(len,R)),270*len(R)))
for y,r in enumerate(R):
    for x,i in enumerate(r): S.paste(i,(480*x,270*y))
S.save(out)
