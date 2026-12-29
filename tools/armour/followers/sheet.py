import sys; from wear import *; from make_player import player; from PIL import ImageDraw; from multiprocessing import Pool
ids=sorted(os.path.basename(f)[:-4] for f in glob.glob(T+'*.png') if not f.endswith('_look.png'))
def one(id):
    L,sk,ps=follower(id); W,H=250,330; o=Image.new('RGB',(W*3,H+18),(20,20,26)); me=skin_quads(player()); a=me+[q for _,q in armour(id)]; k=7.4
    full=skin_quads(sk,L['slim'])+[p['q'] for p in ps]
    for i,(q,y) in enumerate(((full,30),(a,30),(a,205))): o.paste(draw(q,y,8,k,(W/k,H/k),(0,19.5,0)),(i*W,18))
    ImageDraw.Draw(o).text((4,4),id.replace('_',' ').upper()+'    follower | ARMOUR on a plain player | back',fill=(240,220,150)); return o
if __name__=='__main__':
    want=sys.argv[2:] or ids
    with Pool(4) as p: r=p.map(one,want,1)
    w,h=r[0].size; n=int(sys.argv[1])
    for s in range(0,len(r),n):
        c=r[s:s+n]; im=Image.new('RGB',(w*3,h*(-(-len(c)//3))))
        for i,x in enumerate(c): im.paste(x,(i%3*w,i//3*h))
        im.save(f'{D}/set_{s//n}.png')
