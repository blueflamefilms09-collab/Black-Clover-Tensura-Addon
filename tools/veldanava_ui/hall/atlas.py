"""Packs the finished hall for the game. atlas.py <folder with hall.png, front.png, parts.png, wing_bake.png, parts.bin>: writes textures/gui/veldanava_menu/, veldanava_menu/parts.bin and client/nameless/hall/HallAtlas.java"""
import os, sys, shutil, numpy as np
from PIL import Image, ImageDraw, ImageFont
S=sys.argv[1]; HERE=os.path.dirname(os.path.abspath(__file__)); ROOT=HERE+'/../../../src/main/'; A=ROOT+'resources/assets/anime_multiverse/'; OUT=A+'textures/gui/veldanava_menu/'; os.makedirs(OUT,exist_ok=True); os.makedirs(A+'veldanava_menu',exist_ok=True)
def save(im,n,blur=True):
    im.save(OUT+n+'.png',optimize=True); print(n,im.size,im.mode,os.path.getsize(OUT+n+'.png')//1024,'KB')
    if blur: open(OUT+n+'.png.mcmeta','w').write('{\n  "texture": {\n    "blur": true\n  }\n}\n')
save(Image.open(S+'/hall.png').convert('RGB'),'hall'); save(Image.open(S+'/front.png'),'front'); save(Image.open(S+'/wing_bake.png').convert('RGB'),'wing',False); save(Image.open(S+'/parts.png').convert('RGB'),'parts',False); shutil.copy(S+'/parts.bin',A+'veldanava_menu/parts.bin')
y,x=np.mgrid[0:128,0:128]; r=np.hypot(x-63.5,y-63.5)/64; u,v=abs(x-63.5)/64,abs(y-63.5)/64; L=Image.new('L',(264,128)); G=lambda a:Image.fromarray((np.clip(a,0,1)*255).round().astype('uint8'))
L.paste(G(np.clip(1-r,0,1)**2.2),(0,0)); L.paste(G(np.clip(1-(u**.5+v**.5),0,1)**.8+np.clip(1-r*2.2,0,1)**2),(128,0)); L.paste(255,(256,0,264,8)); save(Image.merge('LA',(L,L)),'light')
CLEAR={'2':('.###.','#...#','....#','...##','.##..','##...','#####'),'5':('#####','#....','####.','....#','....#','#...#','.###.')}
def clear(m,rows):                       # the font's own 2 and 5 read as an S on screen: another shape in the same space
    x0,y0,x1,y1=m.getbbox(); w,h=x1-x0,y1-y0; b=Image.new('L',(5,7)); b.putdata([255*(k=='#') for r in rows for k in r])
    m.paste(b.resize((5*7*w,5*7*h),0).resize((w,h),Image.BOX),(x0,y0))
CH=[chr(i) for i in range(33,127)]; W=1024; F=[]; GL=[]
for z in(24,36,48):                      # whole multiples of the letters' own pixels, so they stay square
    f=ImageFont.truetype(HERE+'/../fonts/PixelifySans-Medium.ttf',z); p=z//12; g=p*2; rows=[]
    for c in CH:
        a0,b0,a1,b1=f.getbbox(c,anchor='ls'); w,h=a1-a0+2*g,b1-b0+2*g; m=Image.new('L',(w,h)); ImageDraw.Draw(m).text((g-a0,g-b0),c,font=f,fill=255,anchor='ls'); clear(m,CLEAR[c]) if c in CLEAR else None; e=Image.new('L',(w,h)); a=np.array(m); q=np.zeros_like(a)
        for dx,dy in((-1,0),(1,0),(0,-1),(0,1),(1,1)): q=np.maximum(q,np.roll(a,(dy*p,dx*p),(0,1)))
        F+=[(z,c,0,m),(z,c,1,Image.fromarray(q))]; rows.append((c,w,h,a0-g,b0-g,f.getlength(c)))
    GL.append((z,-f.getbbox('H',anchor='ls')[1],f.getlength(' '),rows))
pos={}; X=Y=sh=0
for z,c,k,m in sorted(F,key=lambda q:-q[3].height):
    if X+m.width+2>W: X=0; Y+=sh+2; sh=0
    pos[(z,c,k)]=(X,Y); X+=m.width+2; sh=max(sh,m.height)
T=Image.new('L',(W,Y+sh)); [T.paste(m,pos[(z,c,k)]) for z,c,k,m in F]; save(Image.merge('LA',(T,T)),'letters')
arr=lambda v:'{'+', '.join(str(round(q)) for q in v)+'}'
J=['package com.newuniverse.nusmp.client.nameless.hall;','','/** Made by tools/veldanava_ui/hall/atlas.py, do not edit: the pictures in textures/gui/veldanava_menu/ and the letters (see client.ui.art.ArtInk.Letters). No game class. */','final class HallAtlas {','    private HallAtlas() {}','',f'    static final int LW = {W}, LH = {T.height};','    static final int[] SIZE = '+arr([g[0] for g in GL])+', CAP = '+arr([g[1] for g in GL])+', SPACE = '+arr([g[2]*64 for g in GL])+';']
for i,(z,_,_,rows) in enumerate(GL): J.append(f'    private static int[] font{i}() {{ return new int[]'+arr([n for c,w,h,l,t,adv in rows for n in(*pos[(z,c,0)],*pos[(z,c,1)],w,h,l,t,adv*64)])+'; }')
J+=['    static final int[][] FONT = {'+', '.join(f'font{i}()' for i in range(len(GL)))+'};','}']; open(ROOT+'java/com/newuniverse/nusmp/client/nameless/hall/HallAtlas.java','w').write('\n'.join(J)+'\n')
