"""lays the finished pictures out: SHEET_BIG, SHEET_SMALL, SHEET_SIZE_MOODS_LOD"""
from PIL import Image,ImageDraw,ImageFont
import os; O=os.path.dirname(os.path.abspath(__file__)); F=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s); BG=(17,19,27); FG=(240,226,206)
I=lambda n:Image.open(f'{O}/shots/{n}.png').convert('RGB')
def form(n,title,out,note):
    W=Image.new('RGB',(40+460*5+20,60+2*500+10),BG); d=ImageDraw.Draw(W); d.text((20,12),title,fill=FG,font=F(26))
    for r in(0,1):
        y=60+r*500; d.text((20,y+4),('BEFORE (in the mod now)','AFTER (draft)')[r],fill=((190,150,140),(255,176,80))[r],font=F(20))
        for c,(a,l) in enumerate(((0,'front'),(90,'side'),(180,'back'),(38,'three quarter'))): W.paste(I(f's_{n}_{r}_{a}'),(20+c*460,y+32)); d.text((30+c*460,y+466),l,fill=(150,152,165),font=F(15))
        W.paste(I(f's_veld_{(38,0)[1-r]}'),(40+4*460,y+32)); d.text((50+4*460,y+466),'the standard: Veldanava, same light',fill=(150,180,235),font=F(15))
    d.text((620,18),note,fill=(170,172,185),font=F(15)); W.save(f'{O}/{out}',quality=93); print(f'{O}/{out}',W.size)
if __name__=='__main__':
    form('dragon','SALAMANDER, BIG FORM','SHEET_BIG.jpg','faces near / middle / far:  before 618 / 314 / 91   after 837 / 378 / 118   (light model 17 -> 141)'); form('salamander','SALAMANDER, SMALL FORM','SHEET_SMALL.jpg','faces near / middle / far:  before 486 / 278 / 98   after 623 / 300 / 94   (light model 13 -> 68)')
    if os.path.exists(O+'/shots/5.ok'):
        W=Image.new('RGB',(2020,50+700+50+660+50+500),BG); d=ImageDraw.Draw(W); y=0; d.text((20,12),'SIZE IN THE GAME: big form behind its bearer, small form on the shoulder (perch)',fill=FG,font=F(22)); W.paste(I('z_0'),(20,50)); W.paste(I('z_1'),(960,50))
        W.paste(I('s_salamander_1_38').crop((40,60,460,430)).resize((560,493)),(1440,150)); y=760; d.text((20,y+6),'MOODS: calm, alert, angry, sleepy, smug, roaring (face plates, 2 faces each)',fill=FG,font=F(22))
        for r,n in enumerate(('dragon','salamander')):
            for i in range(6): W.paste(I(f'm_{n}_{i}'),(20+i*332,y+42+r*332))
        y=1480; d.text((20,y+4),'LEVELS OF DETAIL: near, middle, far',fill=FG,font=F(22))
        for r,n in enumerate(('dragon','salamander')):
            for i,l in enumerate(('','_lod1','_lod2')): W.paste(I(f'l_{n}{l}').resize((330,330)),(20+(r*3+i)*332,y+40))
        W=W.crop((0,0,2020,1480+385)); W.save(O+'/SHEET_SIZE_MOODS_LOD.jpg',quality=93); print(W.size)
