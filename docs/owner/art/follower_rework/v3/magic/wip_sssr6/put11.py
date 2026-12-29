import json,os,re,shutil,glob
from PIL import Image
W='/tmp/claude-0/s/477939591718/scratchpad/sssr6/'; B='src/main/java/com/newuniverse/nusmp/'; R='src/main/resources/'; A=R+'assets/anime_multiverse/'; D='docs/owner/art/follower_rework/'
CK=dict(abyss_harpooner='harpooner',stormcaller_regent='stormcaller',phoenix_vestal='vestal',obsidian_juggernaut='juggernaut',shadow_ronin='ronin',starforge_artificer='artificer'); C=list(CK)
rd=lambda p:open(p,encoding='utf8').read()
def wr(p,s): os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w',encoding='utf8').write(s)
def sub(p,a,b,n=1):
    s=rd(p); assert s.count(a)==n,(p,a[:60],s.count(a)); wr(p,s.replace(a,b))
F=B+'vfx/client/follower/'
for x in('MagicMesh','magic/MagicMoves'): shutil.copy(W+'base/follower/'+x+'.java',F+x+'.java')
sub(F+'MagicMesh.java','public final byte[] tex = new byte[MAX_QUADS];','public final short[] tex = new short[MAX_QUADS];'); sub(F+'MagicMesh.java','tex[count] = (byte) t;','tex[count] = (short) t;')
T=[]
for c in CK.values():
    for q in('Moves','Models'): shutil.copy(W+c+f'/follower/magic/{c.title()}{q}.java',F+'magic/')
    for k in('kit','sign'): Image.open(W+c+f'/paint/magic_{k}_{c}.png').save(A+f'textures/particle/magic_{k}_{c}.png',optimize=True)
    t={k:v for k,v in json.load(open(W+c+'/times.json')).items() if k.startswith(c+'_')}; assert len(t)==10
    for m,v in t.items(): shutil.copy(W+f'{c}/fx/{m}.fx.gz',A+'follower_fx/'); T.append(f"{m}:{v['len']}")
L=[' '.join(T[i:i+6]) for i in range(0,60,6)]
sub(B+'skill/kit/FollowerFx.java','bulwark_shadow_breaker:70";','bulwark_shadow_breaker:70 "\n'+'\n'.join('            + "'+l+(' "' if n<9 else '";') for n,l in enumerate(L)))
for q in('FrostweaverModels2','FrostweaverMoves','GraniteModels2','GraniteMoves'): shutil.copy(W+f'ssrfix/follower/magic/{q}.java',F+'magic/')
for k in('frostweaver','granite'): Image.open(W+f'ssrfix/paint/magic_kit_{k}.png').save(A+f'textures/particle/magic_kit_{k}.png',optimize=True)
sub(B+'skill/kit/KitCatalog.java','KitRowsSsr2.runebound());','KitRowsSsr2.runebound(),\n            '+', '.join(f'KitRowsSssr2.{k}()' for k in 'abyssHarpooner stormcallerRegent phoenixVestal obsidianJuggernaut shadowRonin starforgeArtificer'.split())+');')
E=B+'skill/kit/FollowerElement.java'
sub(E,'Map.entry("runebound_scholar", MAGIC));','Map.entry("runebound_scholar", MAGIC),\n            Map.entry("abyss_harpooner", WATER), Map.entry("stormcaller_regent", LIGHTNING), Map.entry("phoenix_vestal", FIRE), Map.entry("obsidian_juggernaut", FIRE), Map.entry("shadow_ronin", DARKNESS), Map.entry("starforge_artificer", FIRE));')
sub(E,'Map.entry("ironvine_wreath_of_blades", MAGIC));','Map.entry("ironvine_wreath_of_blades", MAGIC),\n            Map.entry("stormcaller_the_weathercock_turns", WIND), Map.entry("juggernaut_seven_black_pillars", EARTH), Map.entry("artificer_the_bull_steps_down", SPACE), Map.entry("artificer_pour_the_night", SPACE), Map.entry("artificer_pocket_observatory", LIGHT));')
# sounds
for f in glob.glob(D+'v3/sounds/ogg_sssr6/*.ogg'): shutil.copy(f,A+'sounds/follower/')
def app(p,add):
    s=rd(p); d=json.loads(s); assert not set(add)&set(d),set(add)&set(d); s=s.rstrip(); assert s.endswith('}')
    s=s[:-1].rstrip()+',\n'+',\n'.join('  '+json.dumps(k,ensure_ascii=False)+': '+json.dumps(v,ensure_ascii=False) for k,v in add.items())+'\n}\n'; json.loads(s); wr(p,s)
app(A+'sounds.json',json.load(open(D+'v3/sounds/sounds_fragment_sssr6.json')))
sub(B+'gacha/FollowerSounds.java','"bow_raven_loose");','"bow_raven_loose", "harpoon_draw", "harpoon_loose");')
sub(B+'gacha/GachaFollowerEntity.java','case "ravenshot" -> "bow_raven"; default','case "ravenshot" -> "bow_raven"; case "abyss_harpooner" -> "harpoon"; default')
# icons
moving=[];still=[]
for c in C:
    for f in sorted(glob.glob(D+f'icons/{c}/*.png')):
        n=os.path.basename(f)[:-4]
        if not n.startswith(CK[c]+'_'): continue
        im=Image.open(f).convert('RGBA'); out=A+'textures/skill/'
        if im.height==32: still.append(n); shutil.copy(f,out+n+'.png'); continue
        assert im.size==(32,512); moving.append(n); im.crop((0,192,32,224)).save(out+n+'.png',optimize=True); shutil.copy(f,out+f'anim/{n}_anim.png'); shutil.copy(f+'.mcmeta',out+f'anim/{n}_anim.png.mcmeta')
assert (len(moving),len(still))==(72,12),(len(moving),len(still),still)
p=A+'skill_icons_followers.json'; raw=rd(p); d=json.loads(raw); d['styled']+=still+moving; d['animated']+=moving; wr(p,json.dumps(d,indent=1,ensure_ascii=False)+('\n' if raw.endswith('\n') else ''))
# texts
src=rd(B+'skill/kit/KitRowsSssr2.java'); lang={}; adv={}
for m in re.finditer(r'(?:extra|unique|ultimate)\("([a-z_]+)", "([^"]+)",\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+)',src):
    lang[f'anime_multiverse.skill.{m[1]}']=m[2]; lang[f'anime_multiverse.skill.{m[1]}.description']=''.join(json.loads(x) for x in re.findall(r'"(?:[^"\\]|\\.)*"',m[3]))
    lang['gamerule.animeMultiverseUse'+''.join(w.title() for w in m[1].split('_'))]='Skill: '+m[2]
assert len(lang)==72,len(lang)
N=dict(re.findall(r'\("([a-z_]+)", "([^"]+)", "\\"',rd('tools/quests/spec_adv.py')))
G=dict(abyss_harpooner='Took this off something down there. It will not want it back.',stormcaller_regent='A little thunder, on loan. Do not drop it indoors.',phoenix_vestal='Cup your hands. It is only hot if you are afraid of it.',obsidian_juggernaut='Hold out your hand. No, the other way. It is still glowing.',shadow_ronin='I owe no lord. This I give because I wish to.',starforge_artificer='Fresh off the anvil! Mind the star, it is still settling.')
for c in C:
    n='the '+N[c]; adv[f'advancement.anime_multiverse.followers.gift_{c}.title']=N[c]+"'s Gift"; adv[f'advancement.anime_multiverse.followers.gift_{c}.desc']=f'"{G[c]}" - {n}. Be given a skill by {n}.'
    q=R+'data/anime_multiverse/advancement/followers/'; wr(q+f'gift_{c}.json',rd(q+'gift_eclipse_queen.json').replace('eclipse_queen',c)); sub(q+f'armour_{c}.json',f'"parent": "anime_multiverse:followers/{c}"',f'"parent": "anime_multiverse:followers/gift_{c}"')
app('tools/quests/lang/qst.lang.json',adv); app(A+'lang/en_us.json',{**adv,**lang,**json.load(open(D+'v3/sounds/lang_fragment_sssr6.json'))})
last='    "runebound_scholar": "\\"I have copied it out for you. Please, no fingerprints.\\"",\n'
sub('tools/quests/spec_adv.py',last,last+''.join(f'    "{c}": {json.dumps(chr(34)+G[c]+chr(34))},\n' for c in C))
sub(R+'data/anime_multiverse/skill_shop/rules.json','"runebound_"\n','"runebound_",\n'+',\n'.join(f'  "{x}_"' for x in CK.values())+'\n')
# tests
t='src/test/java/com/newuniverse/nusmp/'
sub(t+'vfx/client/follower/FollowerFxTest.java','assertEquals(326, table.size());','assertEquals(386, table.size());')
sub(t+'vfx/client/follower/FollowerFxTest.java','"Sr2", "Ssr2"))','"Sr2", "Ssr2", "Sssr2"))')
i=t+'skill/icons/FollowerIconsTest.java'
sub(i,'assertEquals(255, idx','assertEquals(339, idx'); sub(i,'assertEquals(170, move','assertEquals(242, move'); sub(i,'fandance|runebound)_','fandance|runebound|'+'|'.join(CK.values())+')_')
U=re.findall(r'(?:unique|ultimate)\("([a-z_]+)"',src); assert len(U)==12
sub(i,'assertEquals(99, n)','assertEquals(159, n)'); sub(i,'"runebound_book_that_reads_back")','"runebound_book_that_reads_back",\n                '+', '.join(f'"{u}"' for u in U)+')')
sub(i,'The 99 icons','The 159 icons'); sub(i,'the seven newer SSR ones.','the seven newer SSR ones, 10 each of the six newer SSSR ones (Unique and Ultimate).')
sub(t+'skill/kit/FollowerSoundsTest.java','10_000_000','11_500_000')
sub(t+'skill/kit/FollowerElementTest.java','ofMove("fandance_borrowed_fan"));\n','ofMove("fandance_borrowed_fan"));\n        assertEquals(FollowerElement.WATER, FollowerElement.ofMove("harpooner_krakens_anchor"));\n        assertEquals(FollowerElement.SPACE, FollowerElement.ofMove("artificer_pour_the_night"));\n')
sub(B+'client/skillicons/SkillIconSwap.java','add 255 lookups a second and 170 moving icons (71 skills, 99 attacks)','add 339 lookups a second and 242 moving icons (83 skills, 159 attacks)')
sub(B+'client/debug/LookShot.java','Set.of("hollow_star")','Set.of('+', '.join(f'"{c}"' for c in C)+')')
print('done',still)
