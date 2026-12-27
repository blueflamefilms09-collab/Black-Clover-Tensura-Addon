#!/bin/bash
# shot.sh spell out.jpg "t t t" [cols] [eye] [at]
F=/tmp/claude-0/s/965077976365/scratchpad/flow; cd $F; mkdir -p cls; E=${5:-6.6,4.6,11}; A=${6:-0,3,0}; o=(); rm -f out/$1_*.rgb
for t in $3; do java -Dpaint=tex/ $JX -cp cls FlowFilm $1 out/$1_$t.rgb 800 450 $E $A 0.468 $t $t 1 "0.7,0.5;-1.6,-1.2" > out/$1_$t.log 2>&1 & while [ $(jobs -r | wc -l) -ge 4 ]; do sleep .1; done; done; wait
../bv/bin/python - $1 $2 ${4:-3} $3 <<'P'
import sys; from PIL import Image,ImageDraw; s,o,c=sys.argv[1:4]; c=int(c); T=sys.argv[4:]; n=len(T); m=Image.new('RGB',(800*min(c,n),450*-(-n//c))); d=ImageDraw.Draw(m); M=0
for i,t in enumerate(T):
    try: m.paste(Image.frombytes('RGB',(800,450),open(f'out/{s}_{t}.rgb','rb').read()),(i%c*800,i//c*450))
    except Exception: print(open(f'out/{s}_{t}.log').read()[:900]); break
    l=open(f'out/{s}_{t}.log').read().split()[-1]; d.text((i%c*800+8,i//c*450+6),f't{t}  {l}',fill=(255,255,255))
m.save(o,quality=88)
P
