import re,json,os,sys,shutil,glob
sys.path.insert(0,'/tmp/claude-0/s/477939591718/scratchpad/sssr6'); from design import K
from PIL import Image
R='/home/user/Black-Clover-Tensura-Addon/'; J=R+'src/main/java/com/newuniverse/nusmp/'; W='/tmp/claude-0/s/477939591718/scratchpad/sssr6/'
slug=lambda n:re.sub(r'[^a-z0-9]+','_',n.lower().replace("'",'')).strip('_'); q=lambda s:json.dumps(s,ensure_ascii=False)
used=set(open(W+'../names_used.txt').read().split('\n')); names=[]; ids=[]
def nid(k,n): i=k['key']+'_'+slug(n); assert len(i)<=41 and n not in used,(i,n); names.append(n); ids.append(i); return i
def act(k,m,ex=False):
    i=k['key']+'_'+slug(m[0]); 
    if not ex: nid(k,m[0])
    return f'a({q(i)}, {q(m[0])}, {q(m[5])}, {m[1]}, {m[2]}, {m[3]})\n                                {m[4]}'
def pas(k,p,ex=False):
    i=k['key']+'_'+slug(p[0])
    if not ex: nid(k,p[0])
    return f'p({q(i)}, {q(p[0])}, {q(p[4])}, {p[1]}, {p[2]}, {p[3]})'
join=lambda l:', '.join(l[:-1])+' and '+l[-1]; NUM={2:'two',3:'Three',5:'five',6:'Six'}
low=lambda s:s.split(': ')[-1].rstrip('.').lower() if ': ' in s else s.rstrip('.').lower()
j='''package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.List;

import static com.newuniverse.nusmp.skill.kit.KitCatalog.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Arch.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.Eff.*;
import static com.newuniverse.nusmp.skill.kit.KitSpec.PKind.*;

/**
 * The six newer SSSR kits, 2 extras (passives only, the owner's wish: attacks belong to Uniques and Ultimates) + 1 unique + 1 ultimate each, with the big moves and ranges the owner approved (docs/owner/art/follower_rework/numbers_25.md). Original characters; every attack has a main shape no
 * other follower has (docs/owner/art/follower_rework/kits_sssr6.md).
 */
final class KitRowsSssr2 {
    private KitRowsSssr2() {}
'''
md='''# The six SSSR kits: what every attack looks like

Numbers: `numbers_25.md` (approved ranges). Code: `skill/kit/KitRowsSssr2.java`. Each attack has ONE main shape and no other follower has it. Ticks = length / the moment (or moments) it lands. "Opening" = how it starts; only the biggest move of each follower (bold) opens with a drawn sigil. The three moves of the Ultimate are the largest.
'''
E=[];MA=[]
for k in K:
    k['m']=[k['e1']]+k['m']; e1=nid(k,k['p1'][0]); p2=nid(k,k['p2'][0]); u=nid(k,k['u'][0])
    up=[pas(k,p) for p in k['up']]; um=[act(k,m) for m in k['m']]; ul=nid(k,k['ul'][0]); lp=[pas(k,p) for p in k['ulp']]; lm=[act(k,m) for m in k['um']]
    pn=lambda l:join([f"{p[0]} ({low(p[4])})" for p in l]); an=lambda l:join([m[0] for m in l]); sep=',\n                        '
    j+=f'''
    /** {k['name']} ({k['who']}). */
    static Kit {k['fn']}() {{
        Row first = extra({q(e1)}, {q(k['p1'][0])}, {q(k['p1'][5])},
                {pas(k,k['p1'],True)});
        Row second = extra({q(p2)}, {q(k['p2'][0])}, {q(k['p2'][5])},
                {pas(k,k['p2'],True)});
        Row unique = unique({q(u)}, {q(k['u'][0])},
                {q(k['u'][1]+' One toggle wakes five passives together: '+pn(k['up'])+'. ')}
                        + {q('Seven actives wait on the wheel: '+an(k['m'])+'.')},
                List.of({sep.join(up)}),
                List.of({sep.join(um)}));
        Row ultimate = ultimate({q(ul)}, {q(k['ul'][0])},
                {q(k['ul'][1]+' One toggle wakes two passives: '+pn(k['ulp'])+'. Three actives wait on the wheel: '+an(k['um'])+'.')},
                List.of({sep.join(lp)}),
                List.of({sep.join(lm)}));
        return kit({q(k['card'])}, Rank.SSSR, {k['rgb']}, {q(k['weapon'])}, {q(k['element'])}, List.of(first, second, unique, ultimate),
                {', '.join(q(x) for x in k['loved'].split())});
    }}
'''
    md+=f"\n## {k['name']} (key `{k['key']}`, {k['who']})\nLook: {k['look']}\n\n| Attack | Id | Skill | Ticks | The effect |\n|---|---|---|---|---|\n"
    for m,s in [(m,'Unique') for m in k['m']]+[(m,'Ultimate') for m in k['um']]:
        i=k['key']+'_'+slug(m[0]); big=m is k['um'][0]; md+=f"| {'**' if big else ''}{m[0]}{'**' if big else ''} ({m[1].lower()}) | `{i}` | {s} | {m[6]} / {m[7]} | {m[8]} |\n"
        a=m[1]; rng=re.search(r'reach\((\d+)',m[4]); fl='SHARE' if a=='VOLLEY' else 'DASH' if a=='DASH' else 'NEAR' if a=='HEAL' or i in('vestal_sky_lanterns','juggernaut_seven_black_pillars') else 'FOLLOW' if a=='GUARD' else '0'
        spot=a in('BURST','PULL') or a=='CONTROL' and int(rng[1])>0
        E.append(f'    "{i}": ("{k["card"]}/effects/{slug(m[0])}.py", {"8, 99" if spot else "0, 0"}, {fl}),')
        if a=='VOLLEY': MA.append((i,'FOES'))
        elif fl=='NEAR': MA.append((i,'ALLIES'))
    md+=f"\nPassive Extras: {k['p1'][0]} ({low(k['p1'][4])}) and {k['p2'][0]} ({low(k['p2'][4])}). Unique: {k['u'][0]}. Ultimate: {k['ul'][0]}.\n"
assert len(set(names))==len(names) and len(E)==60
open(J+'skill/kit/KitRowsSssr2.java','w').write(j+'}\n'); open(R+'docs/owner/art/follower_rework/kits_sssr6.md','w').write(md)
p=R+'tools/followers/bake_fx.py'; s=open(p).read()
if 'harpooner_fathomtooth' not in s:
    a='    "runebound_unwritten_page": ("runebound_scholar/effects/unwritten_page.py", 8, 99, 0),\n'; assert s.count(a)==1; s=s.replace(a,a+'\n'.join(E)+'\n')
    a='"runebound_in_brackets": "FOES",\n'; assert s.count(a)==1; s=s.replace(a,a+'    '+' '.join(f'"{i}": "{v}",' for i,v in MA)+'\n'); open(p,'w').write(s)
# workspaces (this round: a fresh copy of the game's classes, what the first try made is kept)
F=J+'vfx/client/follower/'; b=W+'base/'
if not os.path.exists(b):
    shutil.copytree(F[:-1],b+'follower'); os.makedirs(b+'paint'); T=R+'src/main/resources/assets/anime_multiverse/textures/particle/'
    shutil.copytree(W+'old_try/base/follower/flow_shared',b+'follower/flow_shared')
    q1=b+'follower/MagicMesh.java'; s=open(q1).read(); i=s.index('NAMES ='); old=re.findall(r'"([a-z_]+)"',s[i:s.index('};',i)]); assert len(old)==119,len(old)
    for f in set(old)|{x[:-4] for x in os.listdir(W+'../old3/base/paint')}:
        if os.path.exists(T+f+'.png'): shutil.copy(T+f+'.png',b+'paint/')
    c=[];n=[];t=119
    for k in K: U=k['key'].upper(); c+=[f'KIT_{U} = {t}',f'SIGN_{U} = {t+1}']; n+=[f'"magic_kit_{k["key"]}"',f'"magic_sign_{k["key"]}"']; t+=2
    a='    public static final String[] NAMES ='; assert s.count(a)==1; s=s.replace(a,'    /** The six newer SSSR followers: solid sheet, then the light drawing of their one sigil. */\n    public static final int '+', '.join(c)+';\n'+a)
    a='"magic_sign_bulwarkb"};'; assert s.count(a)==1; s=s.replace(a,a[:-2]+',\n        '+', '.join(n)+'};'); open(q1,'w').write(s)
    q1=b+'follower/magic/MagicMoves.java'; s=open(q1).read(); C=[k['key'].title() for k in K]
    a='BulwarkBMoves.MOVES)'; assert s.count(a)==1; s=s.replace(a,'BulwarkBMoves.MOVES,\n            '+', '.join(x+'Moves.MOVES' for x in C)+')')
    a='BulwarkBMoves.draw(move, m, t);'; assert s.count(a)==1; s=s.replace(a,'BulwarkBMoves.draw(move, m, t)\n                    || '+' || '.join(x+'Moves.draw(move, m, t)' for x in C)+';'); open(q1,'w').write(s)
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
