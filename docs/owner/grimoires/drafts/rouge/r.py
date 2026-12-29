import sys,json,os; sys.dont_write_bytecode=True; O=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,O+'/../salamander'); import q
from q import grid,A
q.O=O
def run(J,n):
    import subprocess; p=f'{O}/shots/{n}.json'; json.dump(J,open(p,'w')); subprocess.run([O+'/../salamander/py.sh',O+'/../salamander/shot.py',p])
def cat(clip=None,t=0,turn=0,k=1/2.6,at=(0,0,0),lod='',**kw): return dict(dict(geo=f'{O}/out/rouge{lod}.geo.json',tex=f'{O}/out/rouge{lod}.png',glow=f'{O}/out/rouge{lod}_glow.png',gs=.8,anim=f'{O}/out/rouge.animation.json',clip=clip,t=t,turn=turn,scale=k,at=list(at)),**kw)
def old(turn=0,k=1/2.6*2.3,at=(0,0,0)): return dict(geo=O+'/shots/old.geo.json',tex=O+'/shots/old.png',turn=turn,scale=k,at=list(at))
def girl(turn=0,k=1/2.6,at=(0,0,0),clip='sit',t=0): g=A+'%s/entity/arc_rouge'; return dict(geo=g%'geo'+'.geo.json',tex=g%'textures'+'.png',glow=g%'textures'+'_glow.png',gs=.5,anim=g%'animations'+'.animation.json',clip=clip,t=t,turn=turn,scale=k,at=list(at))
CAM=[[0,-22,7.5],[0,0,4.4],50]
