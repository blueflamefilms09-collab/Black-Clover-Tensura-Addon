"""python3 show.py <folder> <Title> [out]: one labelled picture sheet for the owner: every drawn part, from behind the caster (left) and from the side (right)."""
import sys,glob
from PIL import Image,ImageDraw,ImageFont
M='/tmp/claude-0/s/965077976365/scratchpad/magic/'
d,title=sys.argv[1:3]
f=lambda n:ImageFont.truetype('/usr/share/fonts/truetype/crosextra/Carlito-Bold.ttf',n)
names={}
for l in glob.glob(M+'l_*.txt'):
    for x in open(l):
        w=[s.strip() for s in x.lstrip('- ').split('|')]
        if len(w)>2: names.setdefault(w[0],w[1])
rows=[l.split() for l in open(glob.glob(M+f'work/{d}/*.sheet')[0]) if l.strip() and l[0]!='#']
im=Image.open(M+f'work/{d}/sheet.jpg'); h=225
assert im.height==h*len(rows),(im.height,len(rows))
part={'cast':'flying out','zone':'on the ground / around','burst':'where it hits'}
C,L=800,40; n=(len(rows)+1)//2
out=Image.new('RGB',(C*2+30,90+n*(h+L+10)),(20,22,30)); g=ImageDraw.Draw(out)
g.text((14,14),f'{title}  -  first drafts (left: from behind the caster, right: from the side)',font=f(38),fill=(255,226,150))
for i,r in enumerate(rows):
    x,y=10+(i//n)*(C+10),80+(i%n)*(h+L+10)
    n0=names.get(r[0],r[0]); n0=n0 if n0!=r[0] else r[0].replace('_',' ').title(); q=30
    while g.textlength(n0,font=f(q))>C-230: q-=1
    g.text((x+4,y+3),n0,font=f(q),fill='white')
    g.text((x+C-6,y+9),part[r[1]],font=f(22),fill=(160,170,190),anchor='ra')
    p=im.crop((0,i*h,2000,i*h+h)); w=im.width//5
    b=p.crop((w,18,2*w,h)); s=p.crop((3*w,18,4*w,h))
    out.paste(b.resize((397,h)),(x,y+L)); out.paste(s.resize((397,h)),(x+403,y+L))
out.save(M+f'show/{d}.jpg',quality=88); print(d,out.size)
