"""python3 list.py <book ids>: every spell of these books: id, name, what it does, where its code is."""
import json,sys,re,glob
R='/home/user/Black-Clover-Tensura-Addon/'; L=json.load(open(R+'src/main/resources/assets/anime_multiverse/lang/en_us.json'))
src={f[len(R):]:open(f).read().split('\n') for f in glob.glob(R+'src/main/java/com/newuniverse/nusmp/book/**/*.java',recursive=True)}
for b in sys.argv[1:]:
    ks=[k for k in L if k.startswith(f'anime_multiverse.page.book_{b}.') and k.count('.')==3]; print(f'## book_{b}: {len(ks)} spells')
    for k in ks:
        i=k.split('.')[3]; at=[(f.split('/book/')[1],n+1,l.strip()) for f,s in src.items() for n,l in enumerate(s) if re.search(r'(starter|mid|zone|signature|ultimate|basic|page|passive)\w*\("'+i+'"',l)]
        nm=re.search(r'"'+i+r'",\s*"([^"]+)"',at[0][2])[1] if at and re.search(r'"'+i+r'",\s*"([^"]+)"',at[0][2]) else i
        print(f'- {i} | {nm} | {L[k]} | '+' ; '.join(f'{f}:{n}' for f,n,_ in at[:3]))
