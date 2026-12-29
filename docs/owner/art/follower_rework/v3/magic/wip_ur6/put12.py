import json,os,re,shutil,glob
from PIL import Image
W='/tmp/claude-0/s/477939591718/scratchpad/ur6/'; B='src/main/java/com/newuniverse/nusmp/'; R='src/main/resources/'; A=R+'assets/anime_multiverse/'; D='docs/owner/art/follower_rework/'
CK=dict(dragonbane_templar='templar',tempest_archon='archon',verdant_oracle='oracle',nightfall_huntress='huntress',titan_of_ash='titan',celestial_lancer='lancer'); C=list(CK)
rd=lambda p:open(p,encoding='utf8').read()
def wr(p,s): os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w',encoding='utf8').write(s)
def sub(p,a,b,n=1):
    s=rd(p); assert s.count(a)==n,(p,a[:60],s.count(a)); wr(p,s.replace(a,b))
F=B+'vfx/client/follower/'
for x in('MagicMesh','magic/MagicMoves'): shutil.copy(W+'base/follower/'+x+'.java',F+x+'.java')
T=[]
for c in CK.values():
    for f in [f for f in glob.glob(W+c+f'/follower/magic/{c.title()}*.java')]: shutil.copy(f,F+'magic/')
    for k in('kit','sign'): Image.open(W+c+f'/paint/magic_{k}_{c}.png').save(A+f'textures/particle/magic_{k}_{c}.png',optimize=True)
    t={k:v for k,v in json.load(open(W+c+'/times.json')).items() if k.startswith(c+'_')}; assert len(t)==10
    for m,v in t.items(): shutil.copy(W+f'{c}/fx/{m}.fx.gz',A+'follower_fx/'); T.append(f"{m}:{v['len']}")
L=[' '.join(T[i:i+6]) for i in range(0,60,6)]
sub(B+'skill/kit/FollowerFx.java','artificer_big_tongs:50";','artificer_big_tongs:50 "\n'+'\n'.join('            + "'+l+(' "' if n<9 else '";') for n,l in enumerate(L)))
sub(B+'skill/kit/KitCatalog.java','KitRowsSssr2.starforgeArtificer());','KitRowsSssr2.starforgeArtificer(),\n            '+', '.join(f'KitRowsUr2.{k}()' for k in 'dragonbaneTemplar tempestArchon verdantOracle nightfallHuntress titanOfAsh celestialLancer'.split())+');')
E=B+'skill/kit/FollowerElement.java'
sub(E,'Map.entry("starforge_artificer", FIRE));','Map.entry("starforge_artificer", FIRE),\n            Map.entry("dragonbane_templar", FIRE), Map.entry("tempest_archon", WIND), Map.entry("verdant_oracle", EARTH), Map.entry("nightfall_huntress", DARKNESS), Map.entry("titan_of_ash", EARTH), Map.entry("celestial_lancer", LIGHT));')
sub(E,'Map.entry("artificer_pocket_observatory", LIGHT));','Map.entry("artificer_pocket_observatory", LIGHT),\n            Map.entry("templar_trap_for_something_bigger", MAGIC), Map.entry("templar_along_the_backbone", EARTH), Map.entry("templar_every_scale_they_ever_took", MAGIC),\n            Map.entry("archon_one_column_then_the_next", EARTH), Map.entry("archon_it_rains_upwards", WATER), Map.entry("archon_storm_kept_in_jars", LIGHTNING), Map.entry("archon_old_north_wind", ICE),\n            Map.entry("oracle_the_owl_already_knows", LIGHT), Map.entry("huntress_moon_in_the_well", LIGHT), Map.entry("huntress_the_moon_swings_low", LIGHT), Map.entry("lancer_the_chandelier_comes_down", FIRE));')
for f in glob.glob(D+'v3/sounds/ogg_ur6/*.ogg'): shutil.copy(f,A+'sounds/follower/')
def app(p,add):
    s=rd(p); d=json.loads(s); assert not set(add)&set(d),set(add)&set(d); s=s.rstrip(); assert s.endswith('}')
    s=s[:-1].rstrip()+',\n'+',\n'.join('  '+json.dumps(k,ensure_ascii=False)+': '+json.dumps(v,ensure_ascii=False) for k,v in add.items())+'\n}\n'; json.loads(s); wr(p,s)
app(A+'sounds.json',json.load(open(D+'v3/sounds/sounds_fragment_ur6.json')))
moving=[];still=[]
for c in C:
    for f in sorted(glob.glob(D+f'icons/{c}/*.png')):
        n=os.path.basename(f)[:-4]
        if not n.startswith(CK[c]+'_'): continue
        im=Image.open(f).convert('RGBA'); out=A+'textures/skill/'
        if im.height==32: still.append(n); shutil.copy(f,out+n+'.png'); continue
        assert im.size==(32,512); moving.append(n); im.crop((0,192,32,224)).save(out+n+'.png',optimize=True); shutil.copy(f,out+f'anim/{n}_anim.png'); shutil.copy(f+'.mcmeta',out+f'anim/{n}_anim.png.mcmeta')
assert (len(moving),len(still))==(72,18),(len(moving),len(still),still)
p=A+'skill_icons_followers.json'; raw=rd(p); d=json.loads(raw); d['styled']+=still+moving; d['animated']+=moving; wr(p,json.dumps(d,indent=1,ensure_ascii=False)+('\n' if raw.endswith('\n') else ''))
src=rd(B+'skill/kit/KitRowsUr2.java'); lang={}; adv={}
for m in re.finditer(r'(?:extra|unique|ultimate)\("([a-z_]+)", "([^"]+)",\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+)',src):
    lang[f'anime_multiverse.skill.{m[1]}']=m[2]; lang[f'anime_multiverse.skill.{m[1]}.description']=''.join(json.loads(x) for x in re.findall(r'"(?:[^"\\]|\\.)*"',m[3]))
    lang['gamerule.animeMultiverseUse'+''.join(w.title() for w in m[1].split('_'))]='Skill: '+m[2]
assert len(lang)==90,len(lang)
N=dict(re.findall(r'\("([a-z_]+)", "([^"]+)", "\\"',rd('tools/quests/spec_adv.py')))
G=dict(dragonbane_templar='The order had many heirs once. Kneel. No, that is a joke. Take it.',tempest_archon='Open your window tonight. What blows in is yours.',verdant_oracle='I planted this the day before you asked.',nightfall_huntress='Take it, and do not light a lamp to look at it.',titan_of_ash='The city left this in my care. Now it is in yours.',celestial_lancer='First prize! You did not even have to throw a ring!')
for c in C:
    n='the '+N[c]; adv[f'advancement.anime_multiverse.followers.gift_{c}.title']=N[c]+"'s Gift"; adv[f'advancement.anime_multiverse.followers.gift_{c}.desc']=f'"{G[c]}" - {n}. Be given a skill by {n}.'
    q=R+'data/anime_multiverse/advancement/followers/'; wr(q+f'gift_{c}.json',rd(q+'gift_eclipse_queen.json').replace('eclipse_queen',c)); sub(q+f'armour_{c}.json',f'"parent": "anime_multiverse:followers/{c}"',f'"parent": "anime_multiverse:followers/gift_{c}"')
app('tools/quests/lang/qst.lang.json',adv); app(A+'lang/en_us.json',{**adv,**lang,**json.load(open(D+'v3/sounds/lang_fragment_ur6.json'))})
last='    "starforge_artificer": "\\"Fresh off the anvil! Mind the star, it is still settling.\\"",\n'
sub('tools/quests/spec_adv.py',last,last+''.join(f'    "{c}": {json.dumps(chr(34)+G[c]+chr(34))},\n' for c in C))
sub(R+'data/anime_multiverse/skill_shop/rules.json','"artificer_"\n','"artificer_",\n'+',\n'.join(f'  "{x}_"' for x in CK.values())+'\n')
t='src/test/java/com/newuniverse/nusmp/'
sub(t+'vfx/client/follower/FollowerFxTest.java','assertEquals(386, table.size());','assertEquals(446, table.size());')
sub(t+'vfx/client/follower/FollowerFxTest.java','"Ssr2", "Sssr2"))','"Ssr2", "Sssr2", "Ur2"))')
i=t+'skill/icons/FollowerIconsTest.java'
sub(i,'assertEquals(339, idx','assertEquals(429, idx'); sub(i,'assertEquals(242, move','assertEquals(314, move'); sub(i,'ronin|artificer)_','ronin|artificer|'+'|'.join(CK.values())+')_')
U=re.findall(r'(?:unique|ultimate)\("([a-z_]+)"',src); assert len(U)==12
s=rd(i); m=re.search(r'"artificer_i_forged_this_[a-z_]+"\)',s); assert m,'ult'
sub(i,'assertEquals(159, n)','assertEquals(219, n)'); sub(i,m[0],m[0][:-1]+',\n                '+', '.join(f'"{u}"' for u in U)+')')
sub(i,'The 159 icons','The 219 icons'); sub(i,'10 each of the six newer SSSR ones (Unique and Ultimate).','10 each of the six newer SSSR and the six newer UR ones (Unique and Ultimate).')
sub(t+'skill/kit/FollowerElementTest.java','ofMove("artificer_pour_the_night"));\n','ofMove("artificer_pour_the_night"));\n        assertEquals(FollowerElement.ICE, FollowerElement.ofMove("archon_old_north_wind"));\n        assertEquals(FollowerElement.EARTH, FollowerElement.ofMove("titan_the_buried_head_speaks"));\n')
sub(B+'client/skillicons/SkillIconSwap.java','add 339 lookups a second and 242 moving icons (83 skills, 159 attacks)','add 429 lookups a second and 314 moving icons (95 skills, 219 attacks)')
s=rd(B+'client/debug/LookShot.java'); m=re.search(r'ONLY = java\.util\.Set\.of\([^)]*\)',s); sub(B+'client/debug/LookShot.java',m[0],'ONLY = java.util.Set.of('+', '.join(f'"{c}"' for c in C)+', "shadow_ronin")')
print('done',still)
