import re,json,os,sys,shutil
W='/tmp/claude-0/s/477939591718/scratchpad/ur6/'; sys.path.insert(0,W); from design import K
R='/home/user/Black-Clover-Tensura-Addon/'; J=R+'src/main/java/com/newuniverse/nusmp/'; A=R+'docs/owner/art/follower_rework/'
slug=lambda n:re.sub(r'[^a-z0-9]+','_',n.lower().replace("'",'')).strip('_'); q=lambda s:json.dumps(s,ensure_ascii=False)
used=set(open(W+'names_used.txt').read().split('\n')); names=[]; ids=[]
def nid(k,n): i=k['key']+'_'+slug(n); assert len(i)<=41 and n not in used,(i,n); names.append(n); ids.append(i); return i
def act(k,m): return f'a({q(nid(k,m[0]))}, {q(m[0])}, {q(m[5])}, {m[1]}, {m[2]}, {m[3]})\n                                {m[4]}'
def pas(k,p,ex=False):
    i=k['key']+'_'+slug(p[0])
    if not ex: nid(k,p[0])
    return f'p({q(i)}, {q(p[0])}, {q(p[4])}, {p[1]}, {p[2]}, {p[3]})'
join=lambda l:', '.join(l[:-1])+' and '+l[-1]
low=lambda s:s.split(': ')[-1].rstrip('.').lower() if ': ' in s else s.rstrip('.').lower()
j=open(J+'skill/kit/KitRowsSssr2.java').read(); j=j[:j.index('/**')]+'''/**
 * The six newer UR kits, 3 extras (passives only, the owner's wish: attacks belong to Uniques and Ultimates) + 1 unique + 1 ultimate each, with the big moves and ranges the owner approved
 * (docs/owner/art/follower_rework/numbers_25.md). Original characters; every attack has a main shape no other follower has (docs/owner/art/follower_rework/kits_ur6.md).
 */
final class KitRowsUr2 {
    private KitRowsUr2() {}
'''
md='''# The six UR kits: what every attack looks like

Numbers: `numbers_25.md` (approved ranges). Code: `skill/kit/KitRowsUr2.java`. Each attack has ONE main shape and no other follower has it. Ticks = length / the moment (or moments) it lands. "Opening" = how it starts; only the biggest move of each follower (bold) opens with a drawn sigil. The three moves of the Ultimate are the largest.
'''
E=[];MA=[]
for k in K:
    ps=[k['p1'],k['p2'],k['p3']]; mv=[k['e1']]+k['m']; pi=[nid(k,p[0]) for p in ps]; u=nid(k,k['u'][0])
    up=[pas(k,p) for p in k['up']]; um=[act(k,m) for m in mv]; ul=nid(k,k['ul'][0]); lp=[pas(k,p) for p in k['ulp']]; lm=[act(k,m) for m in k['um']]
    pn=lambda l:join([f"{p[0]} ({low(p[4])})" for p in l]); an=lambda l:join([m[0] for m in l]); sep=',\n                        '
    j+=f"\n    /** {k['name']} ({k['who']}). */\n    static Kit {k['fn']}() {{\n"
    for v,i,p in zip(('first','second','third'),pi,ps): j+=f"        Row {v} = extra({q(i)}, {q(p[0])}, {q(p[5])},\n                {pas(k,p,True)});\n"
    j+=f'''        Row unique = unique({q(u)}, {q(k['u'][0])},
                {q(k['u'][1]+' One toggle wakes six passives together: '+pn(k['up'])+'. ')}
                        + {q('Seven actives wait on the wheel: '+an(mv)+'.')},
                List.of({sep.join(up)}),
                List.of({sep.join(um)}));
        Row ultimate = ultimate({q(ul)}, {q(k['ul'][0])},
                {q(k['ul'][1]+' One toggle wakes two passives: '+pn(k['ulp'])+'. Three actives wait on the wheel: '+an(k['um'])+'.')},
                List.of({sep.join(lp)}),
                List.of({sep.join(lm)}));
        return kit({q(k['card'])}, Rank.UR, {k['rgb']}, {q(k['weapon'])}, {q(k['element'])}, List.of(first, second, third, unique, ultimate),
                {', '.join(q(x) for x in k['loved'].split())});
    }}
'''
    md+=f"\n## {k['name']} (key `{k['key']}`, card `{k['card']}`, {k['who']})\nWeapon: {k['weapon']}. Element: {k['element']}.\nLook: {k['look']}\n\n| Attack | Id | Skill | Ticks | The effect |\n|---|---|---|---|---|\n"
    for m,s in [(m,'Unique') for m in mv]+[(m,'Ultimate') for m in k['um']]:
        i=k['key']+'_'+slug(m[0]); b='**' if m is k['um'][0] else ''; md+=f"| {b}{m[0]}{b} ({m[1].lower()}) | `{i}` | {s} | {m[6]} / {m[7]} | {m[8]} |\n"
        a=m[1]; rng=int(re.search(r'reach\((\d+)',m[4])[1]); fl='SHARE' if a=='VOLLEY' else 'DASH' if a=='DASH' else 'NEAR' if a in('HEAL','BUFF') else 'FOLLOW' if a=='GUARD' else '0'
        E.append(f'    "{i}": ("{k["card"]}/effects/{slug(m[0])}.py", {"8, 99" if a in("BURST","PULL") or a=="CONTROL" and rng>0 else "0, 0"}, {fl}),')
        if a=='VOLLEY': MA.append((i,'FOES'))
        elif fl=='NEAR': MA.append((i,'ALLIES'))
    md+=f"\nPassive Extras: {join([p[0]+' ('+low(p[4])+')' for p in ps])}. Unique: {k['u'][0]}. Ultimate: {k['ul'][0]}.\n"
assert len(set(names))==len(names)==138 and len(E)==60
open(J+'skill/kit/KitRowsUr2.java','w').write(j+'}\n'); open(A+'kits_ur6.md','w').write(md)
p=R+'tools/followers/bake_fx.py'; s=open(p).read()
if 'templar_last_dragons_fall' not in s:
    a='    "artificer_pour_the_night": ("starforge_artificer/effects/pour_the_night.py", 8, 99, 0),\n'; assert s.count(a)==1; s=s.replace(a,a+'\n'.join(E)+'\n')
    a='"artificer_lucky_iron": "FOES",\n'; assert s.count(a)==1; s=s.replace(a,a+'    '+' '.join(f'"{i}": "{v}",' for i,v in MA)+'\n'); open(p,'w').write(s)
F=J+'vfx/client/follower/'; b=W+'base/'
if not os.path.exists(b):
    shutil.copytree(F[:-1],b+'follower'); os.makedirs(b+'paint'); T=R+'src/main/resources/assets/anime_multiverse/textures/particle/'
    for f in os.listdir(T):
        if f.startswith(('magic_','thunder_','glow_soft')) and f.endswith('.png'): shutil.copy(T+f,b+'paint/')
    q1=b+'follower/MagicMesh.java'; s=open(q1).read(); i=s.index('NAMES ='); old=re.findall(r'"([a-z0-9_]+)"',s[i:s.index('};',i)]); assert len(old)==131,len(old)
    for f in old: assert os.path.exists(T+f+'.png'),f; shutil.copy(T+f+'.png',b+'paint/')
    c=[];n=[];t=131
    for k in K: U=k['key'].upper(); c+=[f'KIT_{U} = {t}',f'SIGN_{U} = {t+1}']; n+=[f'"magic_kit_{k["key"]}"',f'"magic_sign_{k["key"]}"']; t+=2
    a='    public static final String[] NAMES ='; assert s.count(a)==1; s=s.replace(a,'    /** The six newer UR followers: solid sheet, then the light drawing of their one sigil. */\n    public static final int '+', '.join(c)+';\n'+a)
    a='"magic_sign_artificer"};'; assert s.count(a)==1; s=s.replace(a,a[:-2]+',\n        '+', '.join(n)+'};'); open(q1,'w').write(s)
    q1=b+'follower/magic/MagicMoves.java'; s=open(q1).read(); C=[k['key'].title() for k in K]
    a='ArtificerMoves.MOVES)'; assert s.count(a)==1; s=s.replace(a,'ArtificerMoves.MOVES,\n            '+', '.join(x+'Moves.MOVES' for x in C)+')')
    a='ArtificerMoves.draw(move, m, t);'; assert s.count(a)==1; s=s.replace(a,'ArtificerMoves.draw(move, m, t)\n                    || '+' || '.join(x+'Moves.draw(move, m, t)' for x in C)+';'); open(q1,'w').write(s)
    from PIL import Image
    for k in K:
        x=k['key']; X=x.title()
        open(b+f'follower/magic/{X}Moves.java','w').write(f'''package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** The ten attacks of the {k['name']} (docs/owner/art/follower_rework/kits_ur6.md). */
final class {X}Moves {{
    private {X}Moves() {{}}
    static final java.util.Set<String> MOVES = java.util.Set.of();
    static boolean draw(String move, MagicMesh m, float t) {{ return false; }}
}}
''')
        for z in('kit','sign'): Image.new('RGBA',(256,256)).save(b+f'paint/magic_{z}_{x}.png')
    for k in K:
        d=W+k['key']
        for z in('follower','paint'): shutil.copytree(b+z,d+'/'+z)
        os.makedirs(d+'/fx'); os.makedirs(d+'/clips')
        for z in('effects','kit'): os.makedirs(A+f'{k["card"]}/{z}',exist_ok=True)
json.dump({k['key']:[i for i in ids if i.startswith(k['key'])] for k in K},open(W+'ids.json','w'))
print(len(E),len(MA),len(j),len(md),len(old) if 'old' in dir() else '')
