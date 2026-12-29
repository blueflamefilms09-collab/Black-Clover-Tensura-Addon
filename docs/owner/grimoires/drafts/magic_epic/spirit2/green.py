import glob,numpy as np
from PIL import Image
o=[]
for p in glob.glob('[0-9]*/*.jpg'):
    try: a=np.asarray(Image.open(p).convert('RGB').resize((96,54))).astype(int)
    except Exception: continue
    r,g,b=a[...,0],a[...,1],a[...,2]; k=((g>200)&(g>r+25)&(g>b+45)).mean(); 
    if k>.02:o.append((k,p))
o.sort(reverse=True); print(len(o)); print(' '.join('%s:%.2f'%(p,k) for k,p in o[:90]))
open('/tmp/claude-0/s/965077976365/scratchpad/magic/work/hq_spirit/green.txt','w').write('\n'.join(p for k,p in sorted(o,key=lambda x:x[1])[:]))
