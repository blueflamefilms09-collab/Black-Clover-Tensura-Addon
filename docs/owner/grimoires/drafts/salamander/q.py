"""q.py name  view...   quick looks: form:turn:pitchheight:clip:t[:look]"""
import json,sys,os,subprocess
A='/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/'; O=os.path.dirname(os.path.abspath(__file__)); 
def model(n,turn=0,clip='idle',t=0,new=True,k=None,at=None,lod='',face=None,fx=True):
    b=n.replace('_v',''); s=k or (1/16 if n=='dragon' else 1/4.2); z=at or ([0,0,3.4] if n=='dragon' else [0,0,2])
    if new: d=dict(geo=f'{O}/out/firecast_{n}{lod}.geo.json',tex=f'{O}/out/firecast_{n}{lod}.png',glow=f'{O}/out/firecast_{n}{lod}_glow.png',anim=f'{O}/out/firecast_{n}.animation.json'); f=f'{O}/out/firecast_{n}_fx'; fg,ft=f+'.geo.json',f+'.png'
    else: g=A+'%s/entity/firecast_'+n; d=dict(geo=g%'geo'+lod+'.geo.json',tex=g%'textures'+lod+'.png',anim=g%'animations'+'.animation.json'); fg,ft=g%'geo'+'_fx.geo.json',g%'textures'+'_fx.png'
    if not os.path.exists(d['anim']): d['anim']=A+f'animations/entity/firecast_{n}.animation.json'
    if fx: d.update(fx=fg,fxtex=ft,**(dict(add='flat') if new else {}))
    if face: d.update(face=f'{O}/out/firecast_{n}_fx_face_{face}.geo.json',facetex=f'{O}/out/firecast_{n}_fx_face_{face}.png')
    return dict(d,clip=clip,t=t,scale=s,at=z,turn=turn)
def run(jobs,name):
    p=f'{O}/shots/{name}.json'; json.dump(jobs,open(p,'w')); subprocess.run([O+'/py.sh',O+'/shot.py',p])
def grid(files,cols,out,labels=None,w=None):
    from PIL import Image,ImageDraw
    I=[Image.open(f).convert('RGB') for f in files]; a,b=I[0].size; W=Image.new('RGB',(a*cols,b*((len(I)+cols-1)//cols))); d=ImageDraw.Draw(W)
    for i,m in enumerate(I): W.paste(m,(i%cols*a,i//cols*b)); labels and d.text((i%cols*a+8,i//cols*b+6),labels[i],fill='white')
    W.save(out)
if __name__=='__main__':
    J=[];n=sys.argv[1]
    for i,v in enumerate(sys.argv[2:]):
        f=v.split(':'); o=f'{O}/shots/{n}_{i}.png'; cam=[[0,-22,float(f[2])],[0,0,7.2 if f[0]=='dragon' else 6.6],42]
        if len(f)>5: cam=eval(f[5])
        J.append(dict(out=o,size=[620,620],samples=10,cam=cam,models=[model(f[0],float(f[1]),f[3],float(f[4]))]))
    run(J,n); grid([j['out'] for j in J],min(3,len(J)),f'{O}/shots/{n}.png')
