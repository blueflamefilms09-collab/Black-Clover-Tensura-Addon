import sys, math, random, os
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))+'/../soulforge_ui'); sys.dont_write_bytecode=True
import numpy as np, kit
from kit import *
from PIL import Image, ImageDraw, ImageFont
DY=13; HX=X.copy(); HY=Y.copy(); Y=Y-DY; kit.Y=Y; FX=240-np.abs(HX-240)                       # folded: every shape is drawn once and stands on both sides
def bez(p,n=22):
    out=[]
    for i in range(n+1):
        t=i/n; q=[np.array(a,float) for a in p]
        while len(q)>1: q=[a*(1-t)+b*t for a,b in zip(q,q[1:])]
        out.append(tuple(q[0]))
    return out
def limb(p,w0,w1,n=22,mid=None):                          # a tapering stroke: distance to its skin, and how far along it is
    q=bez(p,n); d=np.full(FX.shape,99,np.float32); u=np.zeros(FX.shape,np.float32)
    for i,(a,b) in enumerate(zip(q,q[1:])):
        ex,ey=b[0]-a[0],b[1]-a[1]; t=np.clip(((FX-a[0])*ex+(Y-a[1])*ey)/(ex*ex+ey*ey+1e-6),0,1); s=(i+t)/n
        w=w0+(w1-w0)*s if mid is None else np.interp(s,[0,.5,1],[w0,mid,w1]); e=np.hypot(FX-a[0]-ex*t,Y-a[1]-ey*t)-w; m=e<d; d=np.where(m,e,d); u=np.where(m,s,u)
    return d.astype(np.float32),u.astype(np.float32)
SCALE,HORN,FACE=(.15,.18,.30),(.62,.44,.18),(.22,.26,.42)
ARM=[(214,112),(196,64),(164,40),(112,24)]; F1=[(112,24),(58,26),(4,46)]
class Sky(Forge):
    def __init__(s):
        z=np.zeros((PH,PW),np.float32); s.h=z.copy(); s.alb=np.ones((PH,PW,3),np.float32)*np.array((.02,.024,.05)); s.spec=z.copy(); s.halo=z.copy(); s.core=z.copy(); s.cover=z.copy(); s.dents=noise(5,5,2.4)*.5+noise(6,1.1)*.15
W0=(112,24); TIPS=[(4,46),(3,128),(22,212),(84,250),(168,236)]
def edge():
    p=bez(ARM,16)+bez(F1,12)[1:]
    for a,b in zip(TIPS,TIPS[1:]):
        m=((a[0]+b[0])/2,(a[1]+b[1])/2); c=(m[0]+(W0[0]-m[0])*.17,m[1]+(W0[1]-m[1])*.17); p+=bez([a,c,b],10)[1:]
    return p+[(188,200),(206,160)]
SLOTS=[(131,74),(131,127),(131,180),(82,58),(82,111),(82,164),(37,124),(33,72),(38,174)]
PLACES=[(x if i%2==0 else 480-x,y) for j,(x,y) in enumerate(SLOTS) for i in (0,1)][:13]
def scene():
    s=Sky(); kit.X=FX
    wing=poly(edge()); s.wing=np.clip(.5-wing/1.2,0,1)
    fold=np.zeros_like(FX)
    kit.X=FX
    # membrane: soft hollows between the fingers
    fing=[]
    for tip,bend in zip(TIPS,[(58,26),(44,58),(56,128),(92,150),(150,140)]): fing.append(limb([W0,bend,tip],3.0,.6))
    near=np.minimum.reduce([f[0] for f in fing]); a=s.wing; s.h=s.h*(1-a)+a*(1.5+2.2*np.exp(-np.maximum(near,0)/9)); s.alb=s.alb*(1-a[...,None])+a[...,None]*np.array((.045,.055,.13)); s.spec=np.maximum(s.spec,a*.25)
    s.vein=np.exp(-np.maximum(near,0)/7)*a; s.edge=np.exp(-(np.abs(wing)/1.1)**2)
    def scaled(d,u,L,base,top,mat,ring=0,bev=3,w=None):          # a limb with plates along it
        s.put(d,base,bev,top,mat,1.0,.5)
        if ring: k=(u*L/ring+(np.clip(d,-9,0)/bev*.55))%1; m=np.clip(.5-d*Z,0,1); s.h+=m*(k*1.5-.7); s.alb*=(1-.45*m*(k>.90))[...,None]
    # the neck and the chest behind everything
    neck=poly([(222,62),(214,92),(196,104),(190,128),(200,158),(216,184),(232,214),(240,240),(240,60)]); s.put(neck,3,7,6,SCALE,.9,.8)
    row=((Y+np.abs(((FX/9)%1)-.5)*9)/7)%1; m=np.clip(.5-neck*Z,0,1); s.h+=m*(row*1.7-.8); s.alb*=(1-.5*m*(row>.88))[...,None]
    for f,L in zip(fing,(110,120,205,240,235)): scaled(f[0],f[1],L,6,2.2,SCALE,9,2)
    for tip in TIPS: s.put(limb([tip,(tip[0]-(W0[0]-tip[0])*.02,tip[1]+3),(tip[0]-(W0[0]-tip[0])*.05,tip[1]+7)],1.5,.2,6)[0],8,1,1.4,HORN,1.2,.1)
    d,u=limb(ARM,9,3.6,24); scaled(d,u,130,8,4.5,SCALE,5,5)
    s.put(limb([W0,(106,12),(96,6)],3.0,.2,10)[0],10,1.6,2.4,HORN,1.3,.1); s.put(disc(*W0,5),10,3.5,3,SCALE,1,.3)
    # the head, seen from the front
    for p,w in (([(228,40),(208,34),(196,18),(200,3)],4.6),([(224,50),(204,50),(190,42),(184,30)],3.2),([(222,60),(208,64),(198,62),(190,56)],2.4)):
        d,u=limb(p,w,.25,26); s.put(d,12,w*.8,w*.9,HORN,1.3,.15); k=(u*46/3.2)%1; m=np.clip(.5-d*Z,0,1)*(1-u); s.h+=m*(k*.9-.4); s.alb*=(1-.35*m*(k>.85))[...,None]
    s.put(poly([(240,28),(230,31),(223,42),(221,54),(226,64),(231,74),(233,88),(236,94),(240,95)]),13,6,6,SCALE,1,.6)
    s.put(poly([(240,34),(234,38),(232,52),(233,70),(236,86),(240,88)]),17,3.5,3.5,FACE,1,.4)
    s.put(poly([(240,26),(236,32),(237,44),(240,50)]),20,2,2.5,HORN,1.3,.15)
    s.put(limb([(237,49),(230,46),(221,40)],2.6,.8,12)[0],19,1.8,2.6,FACE,1,.3)
    eye=poly([(235,55),(230,51.5),(224.5,50),(227,54),(231,56.6)]); s.put(eye,15,1.5,-1.5,(.02,.02,.04),.2,.1); s.eye=np.clip(.5-(eye+.5)*Z*.6,0,1); s.eyeglow=np.exp(-np.maximum(eye,0)/3.4)
    s.put(poly([(236.5,82),(234.6,79),(235.6,84)]),17,1,-2,(.02,.02,.04),.2,.1)
    s.put(limb([(233,88),(231,80),(227,70)],.5,.35,8)[0],15,.5,-1.2,(.03,.03,.06),.2,.1)
    for y,x in ((68,224),(76,228),(83,231)): s.put(limb([(x+3,y-3),(x-1,y+1),(x-4,y+5)],1.7,.2,8)[0],15,1,1.6,HORN,1.2,.1)
    # the claws that hold the star
    for i,a in enumerate((222,196,170,144,118)):
        r0,r1=36,27; A=math.radians(a); B=math.radians(a-16); p=[(240+math.cos(A)*r0*1.12,130+math.sin(A)*r0*1.12),(240+math.cos(A)*r0,130+math.sin(A)*r0),(240+math.cos(B)*(r1+7),130+math.sin(B)*(r1+7)),(240+math.cos(B)*r1,130+math.sin(B)*r1)]
        d,u=limb(p,3.4,.3,16); s.put(d,16,2.2,3,HORN,1.3,.15)
    kit.X=HX; s.put(disc(240,130,27),6,4,-3,HOLLOW,.2,.1); r=np.abs(disc(240,130,26.5)); s.ring=np.exp(-(r/1.0)**2)
    for x,y in PLACES:
        kit.X=HX; s.put(disc(x,y,15.5),7,2,2,(.30,.36,.56),1.1,.2); s.put(disc(x,y,13.2),8,2,-3,(.012,.014,.035),.2,.1)
    kit.X=HX; return s
F=lambda n,z:ImageFont.truetype(os.path.dirname(os.path.abspath(__file__))+'/fonts/'+n,int(z*Z))
TITLE,TEXT='CinzelDecorative-Bold.ttf','Marcellus-Regular.ttf'
