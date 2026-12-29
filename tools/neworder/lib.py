from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageChops
from math import sin,cos,pi,tau,hypot
import random
G=(255,205,90);GD=(176,120,38);W=(255,250,230);N=(20,28,66);B=(120,190,255);V=(168,120,255);R=(235,70,70);GR=(110,220,130);K=(12,12,22)
RULES=[("body","Body"),("weapon","Weapon"),("giant","Giant"),("vacuum","Vacuum"),("bind","Bind"),("volley","Volley"),("catch","Catch"),("wall","Wall"),("rebel","Rebel"),
("hazard","Hazard"),("footing","Footing"),("slick","Slick"),("shove","Shove"),("heal_cut","Heal Cut"),("world","World of Order"),("gravity","Gravity"),("sanctuary","Sanctuary"),("refuse","Refuse")]
SMALL={"hazard","footing","slick","shove","heal_cut","sanctuary","refuse"}; THEMIS={"world","gravity","sanctuary","refuse"}
def mix(a,b,t): t=max(0,min(1,t)); return tuple(int(a[i]+(b[i]-a[i])*t) for i in range(3))
def add(base,glow,r=1.2):
    return ImageChops.add(ImageChops.add(base,glow),glow.filter(ImageFilter.GaussianBlur(r)))
def font(s,b=False): return ImageFont.truetype("C:/Windows/Fonts/"+("georgiab.ttf" if b else "georgia.ttf"),s)
def gif(frames,p,ms=80,colors=128):
    q=frames[0].quantize(colors) if 0 else None
    pal=Image.new("RGB",(frames[0].width,frames[0].height*4)); 
    for i in range(4): pal.paste(frames[i*len(frames)//4],(0,i*frames[0].height))
    pal=pal.quantize(colors,method=0); fr=[f.quantize(palette=pal,dither=0) for f in frames]
    fr[0].save(p,save_all=True,append_images=fr[1:],duration=ms,loop=0,optimize=False)
