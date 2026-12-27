"""before / new sheets of the Black Clover weapons: python -B clover_sheet.py <model dir> <picture prefix>   (run clover_fix.py into the model dir first)"""
from clover import *
import all_run, compare as CP, json
from multiprocessing import get_context
from PIL import Image, ImageDraw, ImageFont
out=sys.argv[1]; all_run.RS.update(R); all_run.RS['black_sword_greed']=SWORDS['black_sword_greed']; lang=json.load(open(os.path.join(V.A,"lang/en_us.json"))); F=lambda n: ImageFont.load_default(n)
ids="demon_destroyer_sword licht_destroyer_sword demon_dweller_sword licht_dweller_sword elsdocia elsdocia_legacy spirit_of_zephyr spirit_of_boreas magnas_soul_bat crimson_lions_flame_lance magic_emperors_black_halberd silver_eagles_galewing_bow wizard_kings_vow apprentices_training_sword black_sword_greed".split()
W_,H_=290,680; cw=W_*3+410+50
def cell(i):
    k=os.path.join(out,i)
    if 'elsdocia' in i: m=V.load(k+'.txt')
    else: m,_=all_run.build(i,out)
    now=os.path.join(V.A,"weapon_meshes",i+".txt"),os.path.join(V.A,"textures/entity/weapon",i)
    im=Image.new("RGB",(cw,H_+64),(16,18,26)); d=ImageDraw.Draw(im)
    for c,a in enumerate([turned(V.load(now[0]),now[1],W_,H_,0)]+[turned(m,k,W_,H_,q) for q in (0,50)]+[CP.hand(m,k,i,410,H_,yaw=150,dist=3.6,target=(.45,.9,-.6),bg=(.36,.39,.46),bright=1)]): im.paste(a,(c*W_+(20 if c else 0),0))
    d.text((10,H_+8),lang.get("item.anime_multiverse."+i,"Elsdocia, classic look"),font=F(36),fill="white"); d.text((8,8),"BEFORE",font=F(26),fill=(255,214,110)); d.text((W_+28,8),"NEW",font=F(26),fill=(255,214,110)); return im
if __name__=="__main__":
    with get_context("fork").Pool(4) as p: C=p.map(cell,ids,1)
    for n,a in enumerate((C[:8],C[8:])):
        im=Image.new("RGB",(cw*2,((len(a)+1)//2)*(H_+64)),(16,18,26)); [im.paste(c,(k%2*cw,k//2*(H_+64))) for k,c in enumerate(a)]; im.save(sys.argv[2]+f"_{n+1}.jpg",quality=88)
