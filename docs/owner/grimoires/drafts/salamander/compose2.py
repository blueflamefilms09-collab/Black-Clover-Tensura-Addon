"""lays the finished pictures out: SHEET_BIG, SHEET_SMALL, SHEET_SIZE_MOODS_LOD"""
from PIL import Image,ImageDraw,ImageFont
import os; O=os.path.dirname(os.path.abspath(__file__)); F=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s); BG=(17,19,27); FG=(240,226,206)
I=lambda n:Image.open(f'{O}/shots/{n}.png').convert('RGB')
def form(n,title,out,note):
    W=Image.new('RGB',(40+460*5+20,60+2*500+10),BG); d=ImageDraw.Draw(W); d.text((20,12),title,fill=FG,font=F(26))
    for r in(0,1):
        y=60+r*500; d.text((20,y+4),('BEFORE (in the mod now)','AFTER (draft)')[r],fill=((190,150,140),(255,176,80))[r],font=F(20))
        for c,(a,l) in enumerate(((0,'front'),(90,'side'),(180,'back'),(38,'three quarter'))): W.paste(I(f's2_{n}_{r}_{a}'),(20+c*460,y+32)); d.text((30+c*460,y+466),l,fill=(150,152,165),font=F(15))
        W.paste(I(f's2_veld_{(38,0)[1-r]}'),(40+4*460,y+32)); d.text((50+4*460,y+466),'the standard: Veldanava, same light',fill=(150,180,235),font=F(15))
    d.text((620,18),note,fill=(170,172,185),font=F(15)); W.save(f'{O}/{out}',quality=93); print(f'{O}/{out}',W.size)
if __name__=='__main__':
    form('dragon','SALAMANDER, BIG FORM (2nd draft)','SHEET_BIG_2.jpg','faces near / middle / far:  before 618 / 314 / 91   after 877 / 376 / 118   (fire model 17 -> 125)'); form('salamander','SALAMANDER, SMALL FORM (2nd draft)','SHEET_SMALL_2.jpg','faces near / middle / far:  before 486 / 278 / 98   after 630 / 299 / 94   (fire model 13 -> 68)')
    W=Image.new('RGB',(40+460*4,60+460),BG); d=ImageDraw.Draw(W); d.text((20,14),'IN DAYLIGHT, plain game-like colours: the fire stays deep orange with a yellow-white heart',fill=FG,font=F(22))
    for i,(n,a) in enumerate((('dragon',38),('dragon',150),('salamander',38),('salamander',150))): W.paste(I(f's2_day_{n}_{a}'),(20+460*i,50))
    W.save(O+'/SHEET_DAYLIGHT_2.jpg',quality=93)
