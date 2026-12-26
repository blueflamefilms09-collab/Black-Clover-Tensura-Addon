# Bakes the look of the Gacha menu (kit.py) into game textures: textures/gui/gacha/menu/{atlas,gate_unique,gate_ultimate,sky_*}.png and GachaMenuAtlas.java, the table of where each picture lies. python3 bake.py
import os; os.environ["Z"]="4"
import kit
from kit import *
OUT=T+"gui/gacha/menu/"; os.makedirs(OUT,exist_ok=True)
kit.cloudmap_=kit.cloudmap
# ---- boxes without the grain: the game stretches their middles and adds the sparkles itself, moving
def flatbox(w,h,th,kind,hot=False):
    keep=kit.cloudmap; kit.cloudmap=lambda W_,H_,seed,cells=(4,9,19):np.full((H_,W_),.47); st=np.random.RandomState
    class Q:
        def __init__(s,*a): pass
        def rand(s,*a): return np.zeros(a)
    np.random.RandomState=Q
    try: return kit.box.__wrapped__(w,h,th,kind,hot)
    finally: kit.cloudmap=keep; np.random.RandomState=st
white=lambda im: Image.merge("RGBA",[Image.new("L",im.size,255)]*3+[im.convert("L")])      # a light: white, its strength in the alpha
P={}                                                                                      # name -> picture
for th in ("unique","ultimate"):
    s="_U" if th=="unique" else "_X"; P["PANEL"+s]=flatbox(64,64,th,"panel"); P["SLOT"+s]=flatbox(23,23,th,"slot"); P["SLOT_HOT"+s]=flatbox(23,23,th,"slot",True)
    for h in (15,20,29,44): P[f"PLAQUE{h}{s}"]=flatbox(h*3,h,th,"plaque"); P[f"PLAQUE{h}_HOT{s}"]=flatbox(h*3,h,th,"plaque",True)
W1=(255,255,255); P["GLOW_CARD"]=white(glowbox(40,40,0,W1,8,.9)); P["GLOW_PLAQUE"]=white(glowbox(60,20,9.4,W1,7,.8)); P["ORB"]=white(orb(16,W1,2.2)); P["ORB_HARD"]=white(orb(16,W1,1.2)); P["SPARK"]=white(spark(16,W1)); P["WHITE"]=Image.new("RGBA",(16,16),(255,)*4)
for r in ("R","SR","SSR","SSSR","UR","SUR","EX"): P["GEM_"+r]=gem(r,24)
P["GEM_OFF"]=gem("SR",24,False)
for r,s in (("SR","_U"),("EX","_X")): P["CORNER"+s]=corner(r,58)
def barpic(w,h,part):
    d,x,y=shape(w,h,h*.45,.6); r=aa(np.abs(d+.25)-.32)
    if part=="back": v=ramp([(4,5,20),(16,18,44)],np.clip(y/h,0,1)); a=aa(d-.1)
    elif part=="fill": v=np.clip(1.2-np.abs(y/h-.32)*1.25,0,1)[...,None]*np.array([255.]*3); a=aa(d-.1)
    else: v=np.ones(d.shape+(3,))*np.array([226,172,84]); a=r
    return Image.fromarray(np.dstack([v.clip(0,255),a*255]).astype(np.uint8),"RGBA")
for h in (4,9,11):
    for p in ("back","fill","rim"): P[f"BAR{h}_{p.upper()}"]=barpic(h*4,h,p)
sys_path=__import__("sys").path; from film import starart
P["STAR_ON"]=starart(4,True); P["STAR_OFF"]=starart(4,False)
def icon(draw,lvl):         # lvl 2 on, 1 quiet, 0 off (crossed out)
    n,k=48,4; o=Image.new("RGBA",(n*k,n*k)); d=ImageDraw.Draw(o); draw(d,(255,226,140,255) if lvl==2 else (206,180,120,255) if lvl==1 else (128,134,176,255),lvl,k)
    if lvl==0: d.line((8*k,8*k,41*k,42*k),fill=(20,14,40,255),width=30); d.line((8*k,8*k,41*k,42*k),fill=(255,110,96,255),width=14)
    return o.resize((n,n),Image.LANCZOS)
def note(d,c,l,k):
    if l==1: d.ellipse((14*k,29*k,27*k,40*k),fill=c); d.rectangle((24*k,8*k,27*k,35*k),fill=c); d.polygon([(27*k,8*k),(37*k,16*k),(35*k,24*k),(27*k,17*k)],fill=c); return
    d.ellipse((8*k,31*k,20*k,41*k),fill=c); d.ellipse((28*k,27*k,40*k,37*k),fill=c); d.rectangle((17*k,10*k,20*k,36*k),fill=c); d.rectangle((37*k,6*k,40*k,32*k),fill=c); d.polygon([(17*k,10*k),(40*k,6*k),(40*k,13*k),(17*k,17*k)],fill=c)
def horn(d,c,l,k):
    d.polygon([(6*k,18*k),(14*k,18*k),(25*k,8*k),(25*k,40*k),(14*k,30*k),(6*k,30*k)],fill=c); [d.arc((x*k,y*k,z*k,w*k),-48,48,fill=c,width=3*k) for x,y,z,w in ((14,14,34,34),(12,6,42,42))[:max(1,l)]]
for l in (0,1,2): P[f"NOTE_{l}"]=icon(note,l); P[f"HORN_{l}"]=icon(horn,l)
y,x=np.mgrid[0:256,0:64]; r=(y+.5)/256; q=np.abs(x-31.5)/32; P["RAY"]=white(Image.fromarray((np.clip(1.05-r,0,1)*np.clip(1-(q/(r*.85+.02))**2,0,1)*255).astype(np.uint8)))      # one beam: the point at the top, wide and gone at the bottom
P["LINE"]=white(Image.fromarray((np.clip(1.6-np.abs(np.mgrid[0:16,0:16][0]-7.5)/4.2,0,1)*255).astype(np.uint8)))
# ---- letters: a plain white shape (the game colours it from top to bottom) and a dark soft edge drawn under the whole line first
CH="".join(chr(c) for c in range(33,127)); FONTS=[(14,CH),(22,CH),(34,CH),(56,CH),(130,"ENRSUX")]; GL=[]
for s,chars in FONTS:
    f=ImageFont.truetype(HERE+"/fonts/Cinzel.ttf",s); f.set_variation_by_axes([800]); st=max(1,round(s*.075)); g=round(s*.09*2.5)+st+1; cap=f.getbbox("H"); base=f.getbbox("H",anchor="ls"); rows=[]
    for c in chars:
        x0,y0,x1,y1=f.getbbox(c,anchor="ls",stroke_width=st); w,h=x1-x0+2*g,y1-y0+2*g; m=Image.new("L",(w,h),0); ImageDraw.Draw(m).text((g-x0,g-y0),c,font=f,fill=255,anchor="ls"); o=Image.new("L",(w,h),0); ImageDraw.Draw(o).text((g-x0,g-y0),c,font=f,fill=255,stroke_width=st,anchor="ls")
        sh=o.filter(ImageFilter.GaussianBlur(s*.09)); e=ImageChops.lighter(sh.point(lambda v:int(v*.9)),o.point(lambda v:int(v*.82))); k=(s,c); P[k+(0,)]=Image.merge("RGBA",[Image.new("L",m.size,255)]*3+[m]); P[k+(1,)]=Image.merge("RGBA",[Image.new("L",m.size,255)]*3+[e]); rows.append((c,w,h,x0-g,y0-g,f.getlength(c)))
    GL.append((s,-base[1],f.getlength(" "),rows))
# ---- shelves, tallest first
AW,AH=2048,2304; pos={}; x=y=sh=0; pad=2
for n,im in sorted(P.items(),key=lambda q:-q[1].height):
    if x+im.width+pad>AW: x=0; y+=sh+pad; sh=0
    pos[n]=(x,y,im.width,im.height); x+=im.width+pad; sh=max(sh,im.height)
assert y+sh<=AH,(y+sh); atlas=Image.new("RGBA",(AW,AH))
for n,im in P.items(): atlas.paste(im,pos[n][:2])
def pre(im): a=np.asarray(im.convert("RGBA")).astype(float); a[...,:3]*=a[...,3:]/255; return Image.fromarray(a.round().astype(np.uint8),"RGBA")      # colour times alpha: glass and light go through one blend mode (GachaInk), and smooth scaling shows no dark rim
def save(im,n): im.save(OUT+n+".png",optimize=True); open(OUT+n+".png.mcmeta","w").write('{\n  "texture": {\n    "blur": true\n  }\n}\n'); print(n,im.size,os.path.getsize(OUT+n+".png")//1024,"KB")
save(pre(atlas),"atlas"); GATE={}
for th in ("unique","ultimate"):
    r="SR" if th=="unique" else "EX"; parts=dict(zip(("DISC","LEFT","RIGHT","STAR"),gate_parts(r,150))); o=Image.new("RGBA",(1024,1024)); gx=gy=gs=0
    for n in ("DISC","STAR","LEFT","RIGHT"):
        im=parts[n]; b=im.getchannel("A").point(lambda v:255 if v>2 else 0).getbbox(); c=im.crop(b)
        if gx+c.width>1024: gx=0; gy+=gs+2; gs=0
        assert gy+c.height<=1024 and GATE.get(n,(gx,gy,c.width,c.height))[:4]==(gx,gy,c.width,c.height),n
        o.paste(c,(gx,gy)); GATE[n]=(gx,gy,c.width,c.height,b[0]-300,b[1]-300); gx+=c.width+2; gs=max(gs,c.height)
    save(pre(o),"gate_"+th)
for n in ("unique","ultimate","night"): save(skybg(n,7 if n=="night" else 3).resize((512,288),Image.LANCZOS),"sky_"+n)
q=np.clip((cloudmap(512,128,5,(9,21,40))-.35)/.65,0,1)*np.clip(np.linspace(-.2,1.5,128),0,1)[:,None]; k=np.linspace(0,1,96)[None,:]; q[:,-96:]=q[:,-96:]*(1-k)+q[:,:1]*k; save(pre(Image.merge("RGBA",[Image.new("L",(512,128),255)]*3+[Image.fromarray((q*255).astype(np.uint8))])),"clouds")
J=["package com.newuniverse.nusmp.client.gacha.menu;","","/** Made by tools/gacha_ui/bake.py, do not edit: where each picture lies in textures/gui/gacha/menu/atlas.png (x, y, width, height; 4 pixels are one menu unit). No game class. */","final class GachaMenuAtlas {","    private GachaMenuAtlas() {}","",f"    static final int W = {AW}, H = {AH};"]
arr=lambda v:"{"+", ".join(str(int(q)) for q in v)+"}"
for n in sorted(k for k in P if isinstance(k,str)): J.append(f"    static final int[] {n} = {arr(pos[n])};")
J.append("    /** The gate's parts in gate_unique.png and gate_ultimate.png (1024 x 1024): x, y, width, height, then the offset of its corner from the gate's middle. */")
for n in GATE: J.append(f"    static final int[] GATE_{n} = {arr(GATE[n])};")
J.append("    /** Letters: per size the height of the capitals and the width of a space (in 1/64 pixel), the characters, and per character fill x, y, edge x, y, width, height, left, top (from the pen on the line), advance (1/64 pixel). */")
J.append("    static final int[] FONT_SIZE = "+arr([g[0] for g in GL])+", FONT_CAP = "+arr([g[1] for g in GL])+", FONT_SPACE = "+arr([round(g[2]*64) for g in GL])+";")
esc=lambda s:s.replace("\\","\\\\").replace('"','\\"')
J.append("    static final String[] FONT_CHARS = {"+", ".join('"'+esc("".join(r[0] for r in g[3]))+'"' for g in GL)+"};")
for i,(s,_,_,rows) in enumerate(GL):
    v=[]
    for c,w,h,l,t,adv in rows: a,b=pos[(s,c,0)],pos[(s,c,1)]; v+= [a[0],a[1],b[0],b[1],w,h,l,t,round(adv*64)]
    J.append(f"    private static int[] font{i}() {{ return new int[]{arr(v)}; }}")
J.append("    static final int[][] FONT = {"+", ".join(f"font{i}()" for i in range(len(GL)))+"};"); J.append("}")
open(HERE+"/../../src/main/java/com/newuniverse/nusmp/client/gacha/menu/GachaMenuAtlas.java","w").write("\n".join(J)+"\n")
