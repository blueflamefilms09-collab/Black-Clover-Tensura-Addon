"""Packs the pictures of grimoire_pages tighter without changing a dot (27 % smaller, about 5 minutes for all): python pack.py [FILE...]   needs: pip install zopfli"""
import sys,glob,zopfli.png as z
from multiprocessing import Pool
def pack(p):
    a=open(p,'rb').read(); b=z.optimize(a,num_iterations=5,filter_strategies='0')
    if len(b)<len(a): open(p,'wb').write(b)
    return len(a),min(len(a),len(b))
if __name__=='__main__':
    F=sys.argv[1:] or [f for f in glob.glob('src/main/resources/assets/anime_multiverse/textures/grimoire_pages/*/*.png')]           # not letters.png: it has to stay grey
    with Pool(4) as q: r=q.map(pack,F,4)
    print(len(F),'files',sum(a for a,_ in r),'->',sum(b for _,b in r))
