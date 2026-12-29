from q import *
from PIL import Image
S_=1.0
def dummy():
    """a bearer of the right size, no real skin: only to show how big things are"""
    cols=dict(skin=(226,176,140),hair=(178,70,30),coat=(38,36,62),cape=(120,24,22),leg=(206,196,180),boot=(52,34,28)); im=Image.new('RGBA',(64,64)); uv={}
    for i,(n,c) in enumerate(cols.items()):
        for x in range(8):
            for y in range(8): d=((x*7+y*5)%3-1)*4; im.putpixel((i*8+x,y),tuple(max(0,min(255,v+d)) for v in c)+(255,))
        uv[n]=[i*8,0]
    im.save(O+'/shots/dummy.png'); q=lambda m,o,s:dict(origin=o,size=s,uv={f:dict(uv=uv[m],uv_size=[8,8]) for f in('north','south','east','west','up','down')})
    c=[q('skin',[-4,24,-4],[8,8,8]),q('hair',[-4.5,28,-3.6],[9,4.6,8.4]),q('hair',[-4.5,23,1],[9,6,3.6]),q('coat',[-4,12,-2],[8,12,4]),q('coat',[-8,12,-2],[4,12,4]),q('coat',[4,12,-2],[4,12,4]),q('leg',[-4,3,-2],[4,9,4]),q('leg',[0,3,-2],[4,9,4]),q('boot',[-4,0,-2.3],[4,3,4.4]),q('boot',[0,0,-2.3],[4,3,4.4]),q('cape',[-7,3,2.2],[14,21,1])]
    json.dump({'minecraft:geometry':[{'description':{'texture_width':64,'texture_height':64},'bones':[dict(name='b',pivot=[0,0,0],cubes=c)]}]},open(O+'/shots/dummy.json','w')); return dict(geo=O+'/shots/dummy.json',tex=O+'/shots/dummy.png',scale=.9375/16,at=[0,0,0])
def jobs(what):
    J=[]
    if what=='size':
        def turned(ms,a):
            import math
            c,s=math.cos(math.radians(a)),math.sin(math.radians(a)); return [dict(m,at=[c*m['at'][0]-s*m['at'][1],s*m['at'][0]+c*m['at'][1],m['at'][2]],turn=a) for m in ms]
        P=dummy(); d=model('dragon',0,'idle',.6,k=1/32,at=[0,1.8,1.5]); s=model('salamander',0,'perch',.6,k=1/114,at=[-.4,.04,1.46])
        J=[dict(out=f'{O}/shots/z_0.png',size=[920,700],samples=12,cam=[[0,-19,3.6],[0,0,3.7],46],models=turned([P,d],24)),dict(out=f'{O}/shots/z_1.png',size=[460,700],samples=12,cam=[[0,-4.2,2.1],[-.08,0,1.55],78],models=turned([P,s],38),lights=[['AREA',[-2,-4,4],[1,.9,.8],60,2,[0,0,1.4]]])]
    if what=='mood':
        for n,k,z,la,le in(('dragon',1/11,-2.6,8.8,52),('salamander',1/3.3,.6,6.6,42)):
            for i,f in enumerate((None,'alert','angry','sleepy','smug','roaring')): J.append(dict(out=f'{O}/shots/m_{n}_{i}.png',size=[330,330],samples=8,cam=[[0,-21,la+.8],[0 if n=='dragon' else 0,0,la],le],models=[model(n,30,'breathe' if f=='roaring' else 'idle',1.1 if f=='roaring' and n=='dragon' else .95 if f=='roaring' else .6,k=k,at=[-3.0 if n=='dragon' else -2.6,0,z],face=f)]))
    if what=='lod':
        for n,k,z in(('dragon',1/24,3.6),('salamander',1/6,2.4)):
            for l in('','_lod1','_lod2'): J.append(dict(out=f'{O}/shots/l_{n}{l}.png',size=[460,460],samples=8,cam=[[0,-22,8.4],[0,0,6.4],44],models=[model(n,38,'idle',.6,k=k,at=[0,0,z],lod=l,fx=l!='_lod2')]))
    return J
if __name__=='__main__': J=jobs(sys.argv[1]); run(J,sys.argv[1]); grid([j['out'] for j in J if j['size']==J[0]['size']],6 if sys.argv[1]=='mood' else 3,f'{O}/shots/{sys.argv[1]}.png')
