import subprocess,glob; from PIL import Image,ImageDraw,ImageFont
B=glob.glob('/usr/share/fonts/**/DejaVuSans-Bold.ttf',recursive=True)[0]; f1,f2,f3=[ImageFont.truetype(B,n) for n in (46,26,22)]
T=[('starfall','Burning Starfall','Star + Flame'),('garden','Watching Garden','Briar + Eye'),('front','Heavy Front','Storm + Gravity')]
p=subprocess.Popen('ffmpeg -y -loglevel error -f rawvideo -pix_fmt rgb24 -s 1600x900 -r 40 -i - -c:v libx264 -preset fast -pix_fmt yuv420p -crf 18 -movflags +faststart three_spells.mp4'.split(),stdin=subprocess.PIPE)
S=dict(stroke_width=3,stroke_fill=(10,10,20)); sheet=Image.new('RGB',(3*1000,3*620),(14,15,30)); sd=ImageDraw.Draw(sheet)
for r,(k,n,m) in enumerate(T):
    old=sorted(glob.glob(f'film/old_{k}/*.png')); w=open(f'film/{k}_wide.rgb','rb'); e=Image.new('RGB',(794,447),(20,21,40)); hold=[]
    for i in range(117):
        c=Image.new('RGB',(1600,900),(14,15,30)); d=ImageDraw.Draw(c); a=Image.open(old[min(i,len(old)-1)]).convert('RGB').resize((794,447),1); b=Image.frombytes('RGB',(960,540),w.read(960*540*3)); c.paste(a,(3,226)); c.paste(b.resize((794,447),1),(803,226))
        d.text((800,70),n,font=f1,fill=(255,236,190),anchor='mm'); d.text((800,125),m,font=f2,fill=(190,196,225),anchor='mm'); d.text((400,195),'BEFORE',font=f2,fill=(200,200,210),anchor='mm'); d.text((1200,195),'NEW',font=f2,fill=(255,214,120),anchor='mm'); p.stdin.write(c.tobytes())
        if i==46: sheet.paste(a.resize((990,557),1),(5,5+r*620)); sd.text((20,570+r*620),n+' ('+m+'): BEFORE',font=f2,fill=(215,215,225))
    q=open(f'film/{k}_near.rgb','rb')
    for i in range(117):
        c=Image.frombytes('RGB',(1600,900),q.read(1600*900*3))
        if i in (40,72): x=0 if i==40 else 1; sheet.paste(c.resize((990,557),1),(1005+x*1000,5+r*620)); sd.text((1020+x*1000,570+r*620),'NEW, '+('charging up' if x==0 else 'the end hit'),font=f2,fill=(255,214,120))
        d=ImageDraw.Draw(c); d.text((30,24),n,font=f1,fill=(255,236,190),**S); d.text((32,84),m+'  (half speed)',font=f3,fill=(215,218,235),**S); z=c.tobytes(); p.stdin.write(z); p.stdin.write(z)
p.stdin.close(); p.wait(); sheet.save('three_spells.jpg',quality=92)
