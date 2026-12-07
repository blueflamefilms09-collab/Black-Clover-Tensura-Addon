import sys,os
R='/home/user/Black-Clover-Tensura-Addon/tools/relics'
sys.path.insert(0,R)
os.environ["DJINN_WEAPON_DETAIL"]="0"
import gen_djinn_unique as gdu
ORIG=gdu.build_mesh
import djinn36_build as B, gen_djinn_art as ga, djinn36_roster as RO
NEW=gdu.build_mesh
from PIL import Image, ImageDraw
import djinn_weapon_style as WS
if os.environ.get('STY')=='1':
    WS.ON=True; WS.install()
djs={d["id"]:d for d in ga.roster()}
for n in RO.NAMES: djs[n.lower()]=RO.djinn_dict(n)
out=sys.argv[1]; os.makedirs(out,exist_ok=True)
ids=sys.argv[2:] or list(djs)
for i in ids:
    dj=djs[i]
    gdu.build_mesh=NEW if i.upper() in RO.NAMES else ORIG
    wsc=gdu.weapon_scene(dj,"u")
    p=gdu.render(wsc,dj,f"{out}/{i}.png",["profile"],(220,440),1024)
print(len(ids))
