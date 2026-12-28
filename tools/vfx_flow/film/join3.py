import subprocess,glob,sys; from PIL import Image,ImageDraw,ImageFont
B=glob.glob('/usr/share/fonts/**/DejaVuSans-Bold.ttf',recursive=True)[0]; f1,f2,f3=[ImageFont.truetype(B,n) for n in (46,26,22)]
T=[('stasis','Chrono Stasis','Time Magic',70,(5,30)),('clock','Chrono Anastasis','Time Magic',80,(12,22)),('rewind','Rewind','Time Magic',40,(4,20)),('accel','Time Acceleration A: round the body','Time Magic',40,(4,20)),('accelarm','Time Acceleration B: round the arms','Time Magic',40,(4,20)),('chains','Seal chains','Sealing Magic',80,(10,50)),('trinity','Trinity Seal','Sealing Magic',40,(14,28))]
S=dict(stroke_width=3,stroke_fill=(10,10,20))
def film(part,name):
    p=subprocess.Popen(f'ffmpeg -y -loglevel error -f rawvideo -pix_fmt rgb24 -s 1600x900 -r 20 -i - -c:v libx264 -preset fast -pix_fmt yuv420p -crf 19 -movflags +faststart {name}.mp4'.split(),stdin=subprocess.PIPE)
    sheet=Image.new('RGB',(3*1000,len(part)*620),(14,15,30)); sd=ImageDraw.Draw(sheet)
    for r,(k,n,m,D,(u,v)) in enumerate(part):
        w=open(f'film/{k}_w.rgb','rb')
        for i in range(D):
            c=Image.new('RGB',(1600,900),(14,15,30)); d=ImageDraw.Draw(c); a=Image.open(f'film/old_{k}/{i:03d}.png').convert('RGB'); b=Image.frombytes('RGB',(960,540),w.read(960*540*3)); c.paste(a.resize((794,447),1),(3,226)); c.paste(b.resize((794,447),1),(803,226))
            d.text((800,70),n,font=f1,fill=(255,236,190),anchor='mm'); d.text((800,125),m,font=f2,fill=(190,196,225),anchor='mm'); d.text((400,195),'IN THE GAME NOW',font=f2,fill=(200,200,210),anchor='mm'); d.text((1200,195),'NEW',font=f2,fill=(255,214,120),anchor='mm'); p.stdin.write(c.tobytes())
            if i==v: sheet.paste(a.resize((990,557),1),(5,5+r*620)); sd.text((20,570+r*620),n+': IN THE GAME NOW',font=f2,fill=(215,215,225)); sheet.paste(b.resize((990,557),1),(1005,5+r*620)); sd.text((1020,570+r*620),'NEW, same moment and camera',font=f2,fill=(255,214,120))
        i=0
        for h in (0,1):
            q=open(f'film/{k}_n{h}.rgb','rb')
            while len(z:=q.read(1600*900*3))==1600*900*3:
                c=Image.frombytes('RGB',(1600,900),z)
                if i==(v if k!='trinity' else v)*2: sheet.paste(c.resize((990,557),1),(2005,5+r*620)); sd.text((2020,570+r*620),'NEW, close up',font=f2,fill=(255,214,120))
                d=ImageDraw.Draw(c); d.text((30,24),n,font=f1,fill=(255,236,190),**S); d.text((32,84),m+'  (half speed)',font=f3,fill=(215,218,235),**S); p.stdin.write(c.tobytes()); i+=1
        print(k,i)
    p.stdin.close(); p.wait(); sheet.save(name+'.jpg',quality=92)
N={t[0]:t for t in T}; film([N[k] for k in ('clock','accel','accelarm')],'slice18_time') if sys.argv[1]=='t' else film([N[k] for k in ('chains','trinity')],'slice18_seal')
