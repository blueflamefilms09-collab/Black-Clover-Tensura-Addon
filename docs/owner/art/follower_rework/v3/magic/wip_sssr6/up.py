import re,os,shutil,glob
S='/tmp/claude-0/s/477939591718/scratchpad/'; W=S+'sssr6/'; R='/home/user/Black-Clover-Tensura-Addon/'
s=open(W+'design_before.py').read()
def sub(a,b):
    global s; assert s.count(a)==1,(a,s.count(a)); s=s.replace(a,b)
sub("Water = `FlowWet` in deep green with foam;","Water = its own drawing: heavy dark green ribbons and sheets with a bright edge and foam;")
sub("lightning = `LightningFlow`: thin","lightning of its own: thin")
sub("Fire = the Todoroki fire (`m.billow`) in gold, slower and softer than the Emberwing\\'s;","Fire = its own temple fire: tall soft tongues of gold and vermilion that lean and fold like silk, slow and quiet, made of ribbons with a dark red edge;")
sub("Lava = the Todoroki fire and `FlowWet` in lava colours with a dark crust that breaks;","Lava = its own drawing: thick slow bands, bright in the middle, with a dark crust that breaks and floats;")
sub("Shadow = flowing ink (`BlackOilFlow`, `DarkFlow`), not smoke balls.","Shadow = its own flowing ink: broad wet strokes that run out dry at the end, not smoke balls.")
N=dict(harpooner=('Eyes for the Dark Water','NIGHT_SIGHT',0,0,'Nobody lights a lamp down there: night vision.','They stopped waiting for daylight at the first hundred fathoms: while this is on, the dark has nothing to hide.'),
 stormcaller=('The Wind Holds the Hem','FEATHER',0,0,'They come down when it suits them: Slow Falling.','A ruler does not fall. A ruler descends: while this is on, the wind sets them down softly.'),
 vestal=('Quick Little Wings','SWIFTNESS',0,0,'The bird is always one roof ahead: Speed.','It is hard to be late with a phoenix pulling at the sleeve: while this is on their steps are light and quick.'),
 juggernaut=('Kiln Haze','AURA_WEAK',0,5,'The air shakes with heat: foes within five blocks are weakened.','Stand close and your arms go heavy, then your thoughts: while this is on, the heat wears down everyone near them.'),
 ronin=('Roof to Roof','LEAPING',1,0,'Tiles, moonlight, no sound: Jump Boost II.','The gate was locked, the wall was not: while this is on they jump like someone who owes rent.'),
 artificer=('Burned Once Already','FIREPROOF',0,0,'Fire had its turn: Fire Resistance.','They know what hot feels like and were not impressed: while this is on, fire leaves them alone.'))
for k,v in N.items():
    i=s.index(f"kit(key='{k}'"); j=s.index(' e1=(',i); s=s[:j]+f' p1={v!r},\n'+s[j:]
open(W+'design.py','w').write(s)
g=open(W+'gen_before.py').read()
def gs(a,b,n=1):
    global g; assert g.count(a)==n,(a,g.count(a)); g=g.replace(a,b)
gs("e1=nid(k,k['e1'][0]); p2=","k['m']=[k['e1']]+k['m']; e1=nid(k,k['p1'][0]); p2=")
gs("extra({q(e1)}, {q(k['e1'][0])}, {q(k['e1t'])},\n                {act(k,k['e1'],True)});","extra({q(e1)}, {q(k['p1'][0])}, {q(k['p1'][5])},\n                {pas(k,k['p1'],True)});")
gs("'Six actives wait","'Seven actives wait")
gs("[(k['e1'],'Extra')]+[(m,'Unique')","[(m,'Unique')")
gs("Passive Extra: {k['p2'][0]} ({low(k['p2'][4])}).","Passive Extras: {k['p1'][0]} ({low(k['p1'][4])}) and {k['p2'][0]} ({low(k['p2'][4])}).")
gs("The six newer SSSR kits, 2 extras + 1 unique + 1 ultimate each,","The six newer SSSR kits, 2 extras (passives only, the owner's wish: attacks belong to Uniques and Ultimates) + 1 unique + 1 ultimate each,")
i=g.index("# workspaces"); g=g[:i]+'''# workspaces (this round: a fresh copy of the game's classes, what the first try made is kept)
F=J+'vfx/client/follower/'; b=W+'base/'
if not os.path.exists(b):
    shutil.copytree(F[:-1],b+'follower'); os.makedirs(b+'paint'); T=R+'src/main/resources/assets/anime_multiverse/textures/particle/'
    shutil.copytree(W+'old_try/base/follower/flow_shared',b+'follower/flow_shared')
    q1=b+'follower/MagicMesh.java'; s=open(q1).read(); i=s.index('NAMES ='); old=re.findall(r'"([a-z_]+)"',s[i:s.index('};',i)]); assert len(old)==119,len(old)
    for f in set(old)|{x[:-4] for x in os.listdir(W+'../old3/base/paint')}:
        if os.path.exists(T+f+'.png'): shutil.copy(T+f+'.png',b+'paint/')
    c=[];n=[];t=119
    for k in K: U=k['key'].upper(); c+=[f'KIT_{U} = {t}',f'SIGN_{U} = {t+1}']; n+=[f'"magic_kit_{k["key"]}"',f'"magic_sign_{k["key"]}"']; t+=2
    a='    public static final String[] NAMES ='; assert s.count(a)==1; s=s.replace(a,'    /** The six newer SSSR followers: solid sheet, then the light drawing of their one sigil. */\\n    public static final int '+', '.join(c)+';\\n'+a)
    a='"magic_sign_bulwarkb"};'; assert s.count(a)==1; s=s.replace(a,a[:-2]+',\\n        '+', '.join(n)+'};'); open(q1,'w').write(s)
    q1=b+'follower/magic/MagicMoves.java'; s=open(q1).read(); C=[k['key'].title() for k in K]
    a='BulwarkBMoves.MOVES)'; assert s.count(a)==1; s=s.replace(a,'BulwarkBMoves.MOVES,\\n            '+', '.join(x+'Moves.MOVES' for x in C)+')')
    a='BulwarkBMoves.draw(move, m, t);'; assert s.count(a)==1; s=s.replace(a,'BulwarkBMoves.draw(move, m, t)\\n                    || '+' || '.join(x+'Moves.draw(move, m, t)' for x in C)+';'); open(q1,'w').write(s)
    for k in K:
        x=k['key']; X=x.title(); shutil.copy(W+f'old_try/{x}/follower/magic/{X}Moves.java',b+'follower/magic/')
        for z in('kit','sign'): shutil.copy(W+f'old_try/{x}/paint/magic_{z}_{x}.png',b+'paint/')
    for k in K:
        d=W+k['key']; X=k['key'].title()
        for z in('follower','paint'): shutil.copytree(b+z,d+'/'+z)
        p=W+f'old_try/{k["key"]}/follower/magic/{X}Models.java'
        if os.path.exists(p): shutil.copy(p,d+'/follower/magic/')
        os.makedirs(d+'/fx'); os.makedirs(d+'/clips')
        for z in('effects','kit'): os.makedirs(R+f'docs/owner/art/follower_rework/{k["card"]}/{z}',exist_ok=True)
json.dump({k['key']:[i for i in ids if i.startswith(k['key'])] for k in K},open(W+'ids.json','w'))
print(len(E),len(MA),len(j),len(md))
'''
open(W+'gen.py','w').write(g)
if not os.path.exists(W+'old_try'):
    os.makedirs(W+'old_try'); [shutil.move(W+x,W+'old_try/') for x in 'base harpooner stormcaller vestal juggernaut ronin artificer'.split()]
