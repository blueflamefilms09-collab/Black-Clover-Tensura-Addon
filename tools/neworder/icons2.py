from icons import draw,bg,frame,F
from lib import *
import json,sys,os
OUT=sys.argv[1]; os.makedirs(OUT+"/icons",exist_ok=True); V=json.load(open("vox.json"))
def ic(n,f):
    if n not in("body","vacuum","volley"): return draw(n,f)
    im=bg("g",f); dy=round(sin(tau*f/F)); P=[p for p in V[n]]
    if n=="vacuum":
        s=Image.new("RGBA",(32,32)); [s.putpixel((x,y),(r,g,b,255)) for x,y,r,g,b in P]; s=s.resize((128,128),0).rotate(-120*f/F,Image.BICUBIC).resize((32,32),Image.LANCZOS); im.paste(s,(0,0),s)
    else:
        for x,y,r,g,b in P:
            if 3<x+2<30 and 3<y+dy+2<30: im.putpixel((x+1,y+dy+1),mix((r,g,b),K,.75))       # dark side, so the shape has depth
        for x,y,r,g,b in P:
            if 3<=x<=28 and 3<=y+dy<=28: im.putpixel((x,y+dy),mix((r,g,b),W,.6) if (x+y-f*4)%64<3 else (r,g,b))
    frame(im,"g",f); return im
N=[("new_order","New Order"),("themis","Themis")]+RULES; fr=[]
for f in range(F):
    s=Image.new("RGB",(5*200+20,4*190+20),(14,17,34)); d=ImageDraw.Draw(s)
    for i,(n,t) in enumerate(N): x,y=46+i%5*200,14+i//5*190; s.paste(ic(n,f).resize((128,128),0),(x,y)); d.text((x+64,y+146),t,font=font(20,True),fill=W,anchor="mm")
    fr.append(s)
gif(fr,OUT+"/1_icons.gif",90,250); fr[2].save("../b3/ic.png")
for n,_ in N: gif([ic(n,f).resize((128,128),0) for f in range(F)],f"{OUT}/icons/{n}.gif",90,120)
