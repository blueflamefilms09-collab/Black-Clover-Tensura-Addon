"""Which shape every spell without a picture of its own gets: spell_names.txt (MAGIC page Name, as the self-test visual.spell_pages logs them) -> textures/grimoire_pages/pages.txt.
By the words of its name (THING, then HOW it is laid out), by hand (HAND) where the words are not enough; two spells of a book never share a picture. Print them all: assign.py show"""
import re,os,sys
D=os.path.dirname(os.path.abspath(__file__)); OUT='src/main/resources/assets/anime_multiverse/textures/grimoire_pages/pages.txt'
# magic: what grows from its shapes, the grain in them, the shapes for a spell whose name says no more than the magic's
STUFF={k:v.split() for k,v in (l.split(None,1) for l in '''AIR curl waves gusts feather tornado
ANTI_MAGIC blot cracks sword cross demon
ASH grit marble smoke cloud soldiers
BARRIER shard hex dome shield wall
BEAST fur fur lion paw wolf
BLACK_OIL drip marble swamp drop splash
BLOOD drip veins drop heart splash
BODY ray lines fist arm knight
BONE chip cracks bone skull ribs
BRIAR thorn veins thorns rose roots
BRONZE glint scales shield golem bell
BUBBLE bubble swirl bubbles dome ball
BUTOH drop waves dancer mask fan
CHAIN link links chain lock hook
CHERRY_BLOSSOM petal dots flower tree petals
COMPASS spike rings compass needle world
COPPER bolt lines bolt coin shield
COPY echo net mirror twin mask
CORUNDUM shard facets gem crystal shards
COTTON puff swirl cotton sheep cloud
CREATION glint facets hands gem golem
CRYSTAL shard facets crystal gem prism
CURSE eye cracks demon seal skull
CURSE_WARDING rune weave ward cross seal
DARK puff swirl moon singularity cloak
DEMON_BEAST thorn fur demon wolf snake
DEMON_FIRE flame cracks demon blaze skull
DEMON_ICE frost cracks snowflake crystal skull
DEMON_LIGHT ray lines sun eye beam
DEMON_WATER drip waves wave jelly drop
DICE glint dots dice cards coin
DREAM puff stars pillow moon cloud
EARTH chip cracks boulder mountain golem
EXPLOSION flame cracks burst bomb eruption
EYE eye rings eye eyeball eyes
EYEBALL eye veins eyeball eye eyes
FLAME flame waves blaze lion sun
FOOD drop dots food pot blade
FUNGUS puff dots mushroom spores roots
GAME glint bricks pawn dice cards
GEL drip dots swamp drop jelly
GLASS shard facets shards mirror gem
GRAVITY ray rings press singularity ball
HAIR fur fur hair needle threads
ICE frost facets snowflake crystal shards
ICE_WEDGE shard lines nail spikes snowflake
ILLUSION curl swirl mask eye mirror
IRON chip net hammer sword wall
KEY link lines key lock gate
KOTODAMA note waves mouth ripple book
LEGION spike bricks pawn knight soldiers
LIGHT ray stars sun beam star
LIGHTNING bolt net bolt storm drum
MAGMA drip cracks eruption swamp boulder
MEMORY puff rings book lamp eye
MERCURY drop marble drop blade wave
MINERAL shard marble gem crystal boulder
MIRROR glint facets mirror gem shards
MIST puff marble fog cloud smoke
MODIFICATION stitch net needle palm vial
MUCUS drip dots swamp drop jelly
MUD drip marble swamp boulder golem
NAIL spike lines nail hammer needle
PAINTING blot swirl brush vial mask
PERMEATION echo rings ghost ripple portal
PLANT leaf veins flower seed leaf
POISON puff scales skull vial snake
POISON_PLANT thorn dots flower vial vines
RECOMBINATION stitch bricks tower bull gate
RED_OCHRE blot marble palm brush mountain
REINFORCEMENT ray hex fist arm knight
ROCK chip cracks boulder mountain golem
SAND grit waves hourglass tornado mountain
SANDSTONE grit bricks tower boulder pillar
SCALE scale scales scales snake dragon
SEALING rune net seal chain lock
SHADOW curl marble twin cloak moon
SHAKUDO glint swirl coin shield bell
SKIN fur veins skin arm cloak
SLASH ray lines claw scythe sword
SMOKE puff swirl smoke snake cloud
SNOW frost dots snowflake cloud mountain
SONG note waves note bell drum
SOUL curl swirl ghost lamp heart
SOUL_CORPSE stitch cracks puppet skull bone
SOUND echo rings ripple drum bell
SPATIAL rune stars portal gate singularity
SPIKE spike lines spikes nail lance
STAR glint stars star stars meteor
STEEL glint lines sword lance shield
STONE chip cracks pillar boulder golem
STORM bolt waves storm tornado gusts
SWITCHING glint net swap dice twin
SWORD glint lines sword blade slash
THREAD stitch weave threads needle puppet
TIME petal rings hourglass compass moon
TONGUE drop dots mouth whip drop
TRANSMUTATION rune hex vial swap pot
TREE leaf wood tree pine leaf
VINE thorn veins vines whip leaf
VORTEX curl swirl vortex tornado wave
WATER drop waves drop wave splash
WIND feather waves tornado gusts feather
WING feather scales wings feather eagle
WORLD_TREE root wood tree seed roots'''.splitlines())}
FIX={'petals':'flower*fall','prism':'gem*rays','slash':'claw','blaze':'FLAME/exploding_fireball','lion':'FLAME/leo_rugiens','petal':'flower'}
# the thing a name speaks of; the last word before an 'of' counts most, words below the line only if there is no other. OWN = the magic's own shapes
THING=[(re.compile(r'\b(?:'+a+')',re.I),b.split()) for a,b in (l.split('=') for l in r'''spirit dive=mage*winged mage*swirl
spirit burst=sprite*swirl burst
strong arm|gauntlet|brachium=arm paw
hand|palm|grasp|touch|scrape=palm grasp hands
fist|punch|knuckle|gloves|shoulder=fist punch
claw|talon|rake=claw paw
fang|bite|maw|devour|munch|swallow|glutton|gourmet=fangs mouth
tongue|lick|saliva|spit=mouth drop
roar|howl|shout|shriek=wolf ripple
porcupine|urchin|bristl=burst*orbit spikes*ring
badger|dachs=boar claw
wolf|canis|hellhound|cerberus|pack hunt=wolf
bear\b=bear
lion=bear paw
tiger|cheetah|panther=tiger
cat\b|felis|feline=cat
bull\b|rhino|horned=bull boar
equus|steed|horse|stampede|chariot|cavalry|ride\b=horse
sheep|lamb|wool=sheep
eagle|hawk|gallus|thunderbird|heron=eagle hawk
snake|serpent|viper|hydra|basilisk|lindworm=snake dragon
lizard|salamander|toad|coelacanth=dragon fish
dragon=dragon snake
shark=shark
fish=fish
spider|arachne=web
scorpio|sting=needle beetle
butterfly=butterfly
sphinx|beast|menagerie|chimera|animal=lion bear wolf
doll|puppet|marionette|effigy=puppet
golem|sentinel|statue|talos|colossus|titan|giant|construct|guardian=golem knight
knight|paladin|cavalier|soldier|army|legion|brigade|garrison|host|march|muster=soldiers knight
clone|double|doppel|decoy|twin|copy|copies|mimic|imitat|copycat|afterimage|reproduction=twin mirror
skull|death|dead|corpse|necro|grave|coffin|tomb|burial|funeral|cremat=skull bone grasp
ribs?\b|bone|skelet=bone ribs
spirit|sprite|fairy=sprite ghost
soul|ghost|wisp|phantom|revenant=ghost lamp
demon|devil|hell|fiend|evil god|underworld=demon
angel|archangel=wings
queen|empress|monarch|king|sovereign|princess|throne|regal|crown=crown
rook|castle|fortress|chateau|citadel|tower|bastion|kingdom|church|cathedral=tower
pawn|chess|bishop|gambit|board|table=pawn
dice|die\b|roll\b|reroll|craps|pip|gambl=dice
card\b|cards|shuffle|jackpot|initiative=cards
loot|coin|gilded|inlay=coin gem
eye|gaze|glance|sight|iris|vigil|watchful|optic|vision|scan|scope|stare|detect|reveal|read|probe=eye eyes eyeball
mask|visage|camouflage|regalia=mask
dance|dancer|butoh=dancer fan
heart|life|pact=heart
heal|mend|cure|antidote|antivenom|salve|draught|refresh|restor|regrowth|cleanse|purif|recover|graft|rebirth|bless=heal cross vial
potion|vial|venom|poison|toxic|acid|alchem|mutagen|medicine=vial skull
feast|meal|banquet|pie\b|cook|platter|stomach|snack|candy|kiln|fork=food pot
carving|knife|scalpel=blade
curse candle|candle|lamp|torch=lamp
hammer|anvil|mace|gavel|stamp|stomp=hammer
axe|cleav=axe
scythe|reap|harvest=scythe
trident|hasta=trident
spear=spear
lance|driver|epee|spire=lance
needle|dart|splinter=needle
nail|wedge|pinning|spike|impal=nail spikes
arrow|kunai=arrow
bow\b=bow
cannon|magnum|mortar|chimney|rocket=cannon
sniper=bullet
bomb|mine|detonat=bomb
katana|cut\b|cutter|slicer|edge|sever|ripper|rend=blade claw
sword|laevateinn|blades?\b|arsenal|armory|armoury|mistilteinn=sword blade
crescent|slash|cross|razor=claw scythe
shield|aegis|scutum|bulwark|bastion|barricade|rampart|deflect|parry|reject|plating=shield
armou?r|mail|plate|mantle|form\b|body|coat|carapace|conversion|frame|reinforc=knight
robe|cloak|dress|garb|shroud|cape|veil|curtain|blanket|screen=cloak
skin|hide|leather|peel=skin
hair|mane|strand=hair
crust|partition=wall
gate|door|crevice|entrance=gate
key|unlock|pick=key
lock|latch=lock
prison|cage|dungeon|cell\b|restrict=cage prison
chain|shackle|fetter|bind|bondage|restrain|rope|anchor=chain
cocoon|swathe|wrap=cocoon
trap|snare|pitfall=trap
web|net\b=web
whip|lash|flagell|tail\b=whip
hook|grapple|reach|snatch=hook
seal|sigil|rune|array|formation|baptism|rite|pact=seal
ward|barrier|protect|shelter=ward shield
hex\b|jinx|curse|cursed|malevolent=demon seal
portal|warp|rift|swap|switch|exchange|convert|revers|inver=portal swap
dimension|void|abyss|singularity|black hole|collapse=singularity
gravity|weight|pressure|crush|heavy|pull=press
book|archive|grimoire|word|recall|memory|recollect=book
hourglass|chrono|time|moment|second\b|instant|clock|future|hour=hourglass
compass|heading|north|bearing|atlas|meridian=compass
magnet|lodestone=compass bolt
drum|bass|metronome|rhythm=drum
bell|gong=bell
song|hymn|lullaby|aria|concerto|requiem|choir|staccato|glissando|crescendo|harmony|chorus|finale|forte|tuning=note
echo|sound|sonic|reson|shock|pulse|speaker|wave\b.*sound|scream=ripple
paint|brush|pigment|ink|colou?r|illustrat|canvas|gloss|palette=brush
mirror|reflect|glass|pane|lens=mirror
prism|gem|ruby|sapphire|corundum|diamond|refract=gem
crystal|geode|quartz|salt=crystal
shard|shatter|shrapnel|break|fracture|fragment=shards
rainbow|dream|sleep|slumber|drowsy|pillow|nightmare=pillow moon
moon|night|midnight|lunar|eclipse=moon
sun|dawn|dusk|radian|brillian=sun
star\b|star |starfall|stellar|supernova|conjunction=star
constell|cosmos=stars
meteor|comet|asteroid=meteor
world|planet|earth\b|realm=world
thunder|lightning|volt|spark|static|conduct|galvan|raijin=bolt storm
cloud=cloud
hail|snow|blizzard|frost|zero|winter=snowflake
typhoon|hurricane|squall=storm tornado
ice|glacier|icicle=crystal snowflake
fog|vapor|steam=fog cloud
smoke|fume|ash\b|dust|miasma|soot=smoke
cyclone|twister|whirl|tornado|spiral|updraft=tornado vortex
vortex|maelstrom|helix|eddy|swirl|centrifuge=vortex
wind|breeze|gust|breath|air=gusts
bubble|foam|soap=bubbles
geyser|splash|spout|spray|jets=splash
flood|tidal|deluge|sea\b|ocean|undertow|riptide|ebb=wave splash
water|dew|drip=drop
mud|mire|tar|oil|bog|quagmire|swamp|pit|pool|sticky|slime|gel\b|flow\b=swamp
flame|fire|burn|scorch|inferno|ember|cinder|ignit|heat|blaz=FLAME/exploding_fireball
lava|magma|volcan|eruption|erupt=eruption
boulder|rock|stone|pebble|gravel|clod=boulder ball
mountain|cliff|peak|avalanche|rockslide|dune=mountain
quake|slab=quake
pillar|monolith|column|totem|shaft=pillar
sakura|blossom|flower|bloom|petal|wisteria|sunflower|foxglove=flower
rose\b|roses|rouge=rose
thorn|briar|thicket=thorns
vine|ivy|tendril|creep=vines
root|mycelium=roots
seed|sprout|sapling|bud=seed
leaf|foliage|canopy=leaf
tree|yggdrasil|grove|forest|branch|timber|bark|heartwood=tree
mushroom|puffball|deathcap=mushroom
spore|pollen=spores
thread|weave|loom|stitch|silk|string|tripwire=threads
feather|wing|wingbeat|glide|flight|skyward|soar=wings feather
--=
bullet|buckshot|shot|ball|toss|sphere|orb\b=ball*shot
step|dash|leap|slide|skate|stride|travel|walk|run\b|jump|speed|rush|boots|flight|slip=boot runner
kick|heel=boot
charge|pounce|assault|ambush|lunge|hunt=runner
jab|blow|smash|weighted=punch fist
strike|thrust=fist
rain|shower|downpour=OWN*fall rain
light|ray|beam|flash|flare|shine|glint=beam sun
field|domain|zone|garden|circle|meadow|thicket|bloom=OWN*field
bolt=bolt
burst|explo|blast|boom|pop\b=burst
ground|crater|slam=quake
wave|surge|tide=wave splash
mist|haze=fog
storm|tempest|gale=OWN*swirl storm tornado
manifestation=OWN*giant
guard=shield
wall=wall
'''.strip().splitlines())]
HOW=[(re.compile(r'\b(?:'+a+')',re.I),b) for a,b in (l.split('=') for l in r'''rain|shower|downpour|storm|fall\b|drop|descent=fall
barrage|volley|salvo|flurry|swarm|spray|multiple|thousand|hundred|needles|bullets|darts|shards|spears=volley
ring|orbit|circle|array=ring
field|garden|forest|zone|ground|grove|domain|march|grave=field
giant|colossal|titan|great|grand|large|mega|huge|ultra|colossus|towering=giant
dual|double|twin|pair|two=pair
cross=crossed
slash|cut|cleave|rend|sever=slash
king|queen|crown|sovereign|lord|throne|master=crowned
dome|shelter|cocoon|bubble|shell=dome
bind|chain|shackle|restrain|prison|bound=bound
whirl|spiral|cyclone|spin|swirl|vortex|twister=swirl
burn|flame|fire|blaz|ignit|hell=ablaze
flight|wing|sky|soar|heaven=winged
shot|throw|toss|hurl|rocket|rush|charge|meteor=shot
light|radian|holy|flash|dawn|flare|divine|glow=rays
hold|gift|touch|heal|mend=held
seal|ward|sigil|mark=framed
world|star|planet|sphere=orbit
'''.strip().splitlines())]
SPARE=['','*rays','*framed','*low','*swirl','*orbit','*shot','*giant','*pair','*field','*held','*dome','*ablaze','*winged','*bound','*volley','*crowned','*ring','*slash','*crossed','*fall']
EVERY=dict(l.split() for l in '''devil_union demon*crowned
summon_grimoire book*rays
store_weapon sword*dome
draw_weapon sword*held
mana_strike fist*ablaze
mana_zone ripple
signature_spell brush*framed
born_spell_2 swap
born_spell_3 seed*rays
zone_omni_volley arrow*ring
zone_pressure_space press
true_magic_rune_array seal
spirit_call sprite*held
spirit_combat mage*swirl
spirit_ability_1 sprite
spirit_ability_2 sprite*rays
spirit_ability_3 sprite*orbit
spirit_ability_4 sprite*crowned
mana_method_fire FLAME/exploding_fireball*framed
mana_method_water drop*framed
mana_method_wind gusts*framed
mana_method_earth boulder*framed
mana_method_true star*framed
mana_method_air_step feather*framed
mana_method_dash runner*framed
mana_method_body knight*framed
mana_method_brush brush
mana_method_state compass*framed'''.splitlines())
HAND={}
if os.path.exists(D+'/by_hand.txt'):
    for l in open(D+'/by_hand.txt',encoding='utf8'):
        if l.strip() and l[0]!='#': m,s,n=l.rstrip('\n').split(' ',2); HAND[m,n]=s                        # n: the name, what follows its last colon, or @page
def names():
    for l in open(D+'/spell_names.txt',encoding='utf8'):
        m,p,n=l.rstrip('\n').split(' ',2); yield m,p,n
def fix(s): a,*w=s.split('*'); a=FIX.get(a,a); return a if '*' in a else a+('*'+w[-1] if w and w[-1] else '')
def assign():
    res={}; used={}
    todo=[x for x in names() if x[1] not in EVERY]; full={}
    for m,p,n in todo:
        for k in (n,n.split(': ')[-1],'@'+p): full.setdefault((m,k),(m,p))
    hand={full[k]:v for k,v in HAND.items()}
    for m,p,n in todo:
        if (m,p) in hand: res[m,p]=fix(hand[m,p]); used.setdefault(m,set(EVERY.values())).add(res[m,p])
    for m,p,n in todo:
        if (m,p) in res: continue
        u=used.setdefault(m,set(EVERY.values())); u|=set(EVERY.values()); own=STUFF[m][2:]; word=m.lower().replace('_',' ')
        t=re.sub(r"^(Ultimate )?[\w' -]+?: (?=.)",'',n) if not re.match('Demon-D|Calidus|Heavy',n) else n
        bare=t.lower().replace(word,' ').replace(word.split()[-1],' ') if len(own) else t
        head=re.split(r' of | from ',bare)[0]; low=False; hit=[]
        for k,(r,bs) in enumerate(THING):
            low|=bs==[]
            if bs: hit+=[(low,x.start()>=len(head),-x.start(),k) for x in r.finditer(bare)]
        bases=list(dict.fromkeys(b.replace('OWN',o) for *_,k in sorted(hit) for b in THING[k][1] for o in (own if 'OWN' in b else [''])))
        first=bases[:1] or own[:1]; bases=bases[:4]+own
        ways=['*'+w for r,w in HOW if r.search(t)]
        c=[fix(b+w) for b in first for w in ways[:1] if '*' not in b or '-' not in b]+[fix(b) for b in bases[:3]]+[fix(b+w) for b in bases for w in ways]+[fix(b+w) for w in SPARE for b in bases]
        s=next(x for x in c if x not in u); res[m,p]=s; u.add(s)
    return res
def ordered(): r=assign(); return [(m,p,n,r[m,p]) for m,p,n in names() if (m,p) in r]
if __name__=='__main__':
    L=ordered()
    if sys.argv[1:]==['show']:
        last=''
        for m,p,n,s in L: print(('\n'+m+': ' if m!=last else '')+f"{re.sub(r'^[A-Z][a-zA-Z ]+: ','',n)}={s}",end='; '); last=m
        print('\n',len(L),'spells',len({s for *_,s in L}|set(EVERY.values())),'pictures',file=sys.stderr)
    else:
        with open(OUT,'w') as f:
            f.write('# made by tools/grimoire_revamp/spell_pages/assign.py: what each magic is made of (= MAGIC growth grain), the pages every book has (*), then every spell and the name of its shape in sign/\n')
            for m in sorted(STUFF): f.write(f'= {m} {STUFF[m][0]} {STUFF[m][1]}\n')
            z=lambda s:s.replace('*','-').replace('/','_').lower()
            for p,s in EVERY.items(): f.write(f'* {p} {z(s)}\n')
            for m,p,n,s in L: f.write(f'{m} {p} {z(s)}\n')
