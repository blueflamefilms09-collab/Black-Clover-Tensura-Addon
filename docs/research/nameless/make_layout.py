"""Writes dungeon_layout.json and dungeon_layout.png, and checks that rooms fit, touch and connect. Run: python make_layout.py"""
import json, math
from PIL import Image, ImageDraw
STD = {"stairs_in": (-32,-32,-20,-20), "gallery": (-20,-32,20,-22), "side_vault": (20,-32,32,-16), "maze": (-32,-20,-18,10), "store": (-32,10,-18,32),
       "monster_hall": (-18,-22,12,-10), "back_passage": (-18,-10,-10,32), "boss_room": (-10,-10,20,20), "treasury": (-10,20,20,32),
       "exit_corridor": (20,-16,32,20), "stairs_out": (20,20,32,32)}
SD = [("stairs_in","gallery"),("gallery","side_vault"),("gallery","monster_hall"),("stairs_in","maze"),("maze","store"),("maze","back_passage"),("store","back_passage"),
      ("back_passage","monster_hall"),("monster_hall","boss_room"),("boss_room","treasury"),("boss_room","exit_corridor"),("exit_corridor","stairs_out")]
F9 = {"stairs_in": (-32,-32,-20,-20), "camp": (-20,-32,32,-20), "west_gallery": (-32,-20,-20,32), "end_passage": (-20,20,20,32), "boss_room": (-20,-20,32,20), "stairs_out": (20,20,32,32)}
D9 = [("stairs_in","camp"),("stairs_in","west_gallery"),("west_gallery","end_passage"),("camp","boss_room"),("boss_room","stairs_out")]
F10 = {"stairs_in": (20,20,32,32), "trap_corridor": (20,32,32,44), "hall": (-26,-26,26,26), "furnace": (-50,-10,-26,10), "memory_cell": (26,-6,40,6)}
D10 = [("stairs_in","trap_corridor"),("hall","furnace"),("hall","memory_cell")]
TELEPORT = ("trap_corridor","hall")
VAR = [lambda x,z:(x,z), lambda x,z:(-x,-z), lambda x,z:(z,x), lambda x,z:(-z,-x)]
BOSS = ["Magic-circle monster room","Ogre Zombie","Deadtiger Skeleton","Dragonoid Zombie Saber","Naga Skeleton","Orthros Zombie","Chimera Skeleton","Elder Zombie Greater Spearer","Legendary Skeleton","THE LICH (Nameless)"]
THEME = ["blue_ashlar"]*3+["blue_ashlar_gold"]*3+["rooted_chains"]*2+["grudge_cavern","circuit_hall"]
def turn(r,f):
    a=f(r[0],r[1]); b=f(r[2],r[3]); return [min(a[0],b[0]),min(a[1],b[1]),max(a[0],b[0]),max(a[1],b[1])]
def radius(y): return 60+(y-44)*(100-60)/(198-44)                     # the island tapers downward
def door(a,b):                                                          # centre of the shared wall, at least 4 long
    for i,j in ((0,1),(1,0)):
        lo,hi=max(a[j],b[j]),min(a[j+2],b[j+2])
        if hi-lo>=4 and (a[i]==b[i+2] or a[i+2]==b[i]):
            w=a[i] if a[i]==b[i+2] else a[i+2]; m=(lo+hi)//2
            return [w,m] if i==0 else [m,w]
floors=[]; blocks=0
for n in range(1,11):
    rooms,doors=(STD,SD) if n<9 else (F9,D9) if n==9 else (F10,D10)
    f=VAR[(n-1)%4] if n<9 else VAR[0]
    y=184-12*(n-1) if n<10 else 52; h=9 if n<9 else 10 if n==9 else 26
    assert y+h+3<198,(n,"pokes out of the island")
    R={k:turn(v,f) for k,v in rooms.items()}
    D=[{"from":a,"to":b,"at":door(R[a],R[b])} for a,b in doors]
    assert all(d["at"] for d in D),(n,D)
    ks=list(R)
    for i,a in enumerate(ks):
        for b in ks[i+1:]:
            A,B=R[a],R[b]; over=min(A[2],B[2])>max(A[0],B[0]) and min(A[3],B[3])>max(A[1],B[1])
            if over and n==10 and "hall" in (a,b):                      # the hall is round: the corner of the other room must lie outside the circle
                O=B if a=="hall" else A; assert min(math.hypot(x,z) for x in (O[0],O[2]) for z in (O[1],O[3]))>26; over=False
            assert not over,(n,a,b)
    for r in R.values():
        if n<10 or r!=R["hall"]: assert max(math.hypot(x,z) for x in (r[0],r[2]) for z in (r[1],r[3]))+4<radius(y),(n,r)
    adj={k:set() for k in R}
    for a,b in doors+([TELEPORT] if n==10 else []): adj[a].add(b); adj[b].add(a)
    seen,todo=set(),["stairs_in"]
    while todo:
        k=todo.pop()
        if k not in seen: seen.add(k); todo+=adj[k]
    assert seen==set(R),(n,set(R)-seen)
    if floors and n<10: assert floors[-1]["rooms"]["stairs_out"]==R["stairs_in"],n
    if n==10: assert floors[-1]["rooms"]["stairs_out"]==R["stairs_in"]
    for k,r in R.items():
        w,d=r[2]-r[0],r[3]-r[1]
        blocks+=int(2*math.pi*26**2+2*math.pi*26*h) if k=="hall" else 2*w*d+2*(w+d)*h
    floors.append({"floor":n,"floor_y":y,"inner_height":h,"theme":THEME[n-1],"boss":BOSS[n-1],"rooms":R,"doors":D})
floors[9]["teleport"]={"from":TELEPORT[0],"to":TELEPORT[1]}; floors[9]["hall_is_round_radius"]=26
shell=int(sum(2*math.pi*radius(y)*3 for y in range(44,199))+math.pi*100**2*3+math.pi*60**2*3)
json.dump({"units":"blocks; rooms are [x0,z0,x1,z1] around the island axis; walls are shared","island":{"top_y":198,"bottom_y":44,"top_radius":100,"bottom_radius":60,"shell":3},
 "estimated_blocks":{"rooms":blocks,"island_shell":shell},"floors":floors},open("dungeon_layout.json","w"),indent=1)
print("OK rooms",sum(len(f["rooms"]) for f in floors),"room blocks",blocks,"shell",shell)
C={"stairs_in":"#7fb2ff","stairs_out":"#7fb2ff","boss_room":"#c05adf","hall":"#c05adf","treasury":"#e6c15a","side_vault":"#e6c15a","monster_hall":"#d98080","furnace":"#ff6a4a","memory_cell":"#9ad0e0","trap_corridor":"#ff9c9c"}
S=3; W,H=360,330; im=Image.new("RGB",(W*5,H*2+40),"#15131c"); d=ImageDraw.Draw(im)
d.text((12,10),"Floating island dungeon: 10 floors, one square = floor plan from above. Purple = boss, gold = loot, red = monsters or trap, blue = stairs, white dot = door",fill="white")
for i,f in enumerate(floors):
    ox,oy=i%5*W+W//2,40+i//5*H+H//2+14
    d.text((i%5*W+10,40+i//5*H+4),f"Floor {f['floor']}  y={f['floor_y']}  {f['boss']}",fill="#e8d9ff")
    for k,r in sorted(f["rooms"].items(),key=lambda t:t[0]!="hall"):
        b=[ox+r[0]*S,oy+r[1]*S,ox+r[2]*S,oy+r[3]*S]
        (d.ellipse if k=="hall" else d.rectangle)(b,fill=C.get(k,"#5b5a86"),outline="#0a0910",width=2)
    for k,r in f["rooms"].items(): d.text((ox+(r[0]+r[2])/2*S,oy+(r[1]+r[3])/2*S),k.replace("_","\n"),fill="#101018",anchor="mm",align="center",font_size=9)
    for q in f["doors"]: x,z=q["at"]; d.ellipse([ox+x*S-4,oy+z*S-4,ox+x*S+4,oy+z*S+4],fill="white",outline="black")
im.save("dungeon_layout.png")
