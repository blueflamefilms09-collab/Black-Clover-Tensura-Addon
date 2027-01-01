# Turns the table below into summons.json and 2_ALL_SUMMONS.md. Run: python -I -X utf8 build_list.py
import json, pathlib
# id | name | type | rank | look | special (story) | awakened (story) | special in Minecraft | awakened in Minecraft | source
# Sources: W = Hell Mode wiki (our hell_mode_allen pack), A = the author's own web chapters, B = Japanese fan article (weaker), O = own design
T = """
denka|Denka|insect|H|grasshopper|Hop|Swarm|Jump Scout: leaps onto a foe and taunts it for 3 s|Swarm Jump: 5 copies for 10 s, all taunting|W
hopper|Hopper|insect|G|hopping insect (wiki) or bullfrog (fan article)|Provoke|none listed|Provoke: foes within 10 blocks attack it for 4 s|Loud Provoke: 20 blocks, 8 s|W,B
sucker|Sucker|insect|F|blood-sucking bug|Suction|none listed|Drain: 1x hit, heals itself for the damage|Blood Share: the drain also heals the player for half, 15 s|W
ageha|Ageha|insect|E|swallowtail butterfly, 1 m|Scale Powder (sleep)|Butterfly Dance (B)|Powder cloud 6 blocks: slowness III and blindness 4 s|Sleep: normal mobs cannot act for 8 s, bosses 1.5 s|W,B
spidey|Spidey|insect|D|large spider|Spider Silk|Iron Thread (B)|Web shot: roots one foe 3 s|Iron Thread: roots 5 foes 5 s, 0.5x damage each second|W,B
pion|Pion|insect|C|scorpion|Paralyze Needle|Vital Stab (B)|Sting: 1.5x hit, paralysis 2 s|Vital Stab: 6x hit; kills a non-boss under 20% HP|W,B
alipon|Alipon|insect|B|ant|Acid Attack|Oviposition|Acid: the target's armour -40% for 8 s|Lay Eggs: 4 half-strength young for 60 s|W
hatch|Hatch|insect|A|armoured queen hornet|Needle Work, Egg Laying|Queen's Throne|Needle: a stung normal mob fights for the player 60 s. Egg Laying: 6 half-size young|Throne: makes a second Hatch for 5 min; as King 1 new young every 10 s up to the swarm limit|W,A
mousey|Mousey|beast|H|mouse|Scurry|Proliferate|Speed II for 5 s, slips through 1-block gaps|Doubles into 2 for 30 s|W
moley|Moley|beast|G|mole|Dig|none listed|Digs the ore or soft block the player points at; respects claims and mobGriefing|Pit Trap: foes in 3 blocks are rooted 3 s (no blocks changed)|W
pochi|Pochi|beast|F|dog|Chomp|Loyal Dog|Chomp: 2x hit|Guard Dog: warns of hidden foes within 24 blocks, 60 s|W
tama|Tama|beast|E|sabre-toothed cat|Claw|Borrowed Cat|3 claw hits of 0.8x|Hides for 6 s; next hit is 4x|W,B
teddy|Teddy|beast|D|bear|Crush|none listed|Crush: 2.5x hit that ignores 30% armour|Bear Hug: holds one foe 3 s, 1x per second|W
bacon|Bacon|beast|C|boar|Charge|Headlong Rush (B)|12-block charge, 2x to all in the path, knocks back|3 charges in a row|W,B
cerorin|Cerorin|beast|B|three-headed hound|3 Bite Combo|9 Bite Combo|3 bites of 1x in 1 s|9 bites of 1.2x in 2 s on one target|W,B
hayate|Hayate|beast|A|giant wind wolf|Gale Attack, Ground Shrink|Instant Wolf Kill|Ground Shrink: 16-block dash to the target, then Gale: 2x to 5 foes in a line|Instant Kill: 10x hit; finishes a non-boss under 35% HP|W
luvanka|Luvanka|beast|S|giant holy beast king|Samidare Fist, Asura Thrust, Perfect Guard, Crust Tsunami, Beast Blood|Phantom Beast form (+30,000 to every stat)|Rapid fists 8x0.6; Thrust 4x; Guard blocks all damage 2 s; Crust wave 3x to 12 blocks|Phantom Beast 60 s: hit x1.6, HP x1.6, size x1.5|A
kokko|Kokko (hen)|bird|H|white hen, red comb|Morning Wake-up|Golden Egg|Wakes sleeping players and mobs within 64 blocks, clears slow effects|Golden Egg: the owner's team gets +10% HP and damage for 60 s|A
chappy|Chappy|bird|G|parrot|Voice Mimic|Warble|Plays a mob sound that pulls foes away from the player|Warble: 3 decoys|W
poppo|Poppo|bird|F|pigeon|Transmission|Messenger|Sends a chat line to one team-mate at any distance|Shows that team-mate the player's position and HP for 5 min|W
hawk|Hawk|bird|E|hawk|Hawk Eye|Farsight|Marks every foe within 48 blocks for 10 s (day)|96 blocks, also shows structures on the map, 30 s|W
horo|Horo|bird|D|owl|Night Vision|White Night|Night vision for the team, 5 min|Marks every foe within 96 blocks at night, 30 s|W
fran|Fran|bird|C|cassowary|Breakthrough|none listed|Rideable; sprint speed x2 for 10 s|Stampede: run through foes, 2x each|W
griff|Griff|bird|B|griffin|Flight|Sky Gallop (B)|Rideable flyer for 2 players|30 s flight at double speed; landing hits 3x in 5 blocks|W,B
tsubame|Tsubame|bird|A|swallow|Nest Building, Nesting|Homing|Place up to 10 nests; teleport the player to a nest, 20 s cooldown, 2 s cast, not in combat|Homing: teleports the whole team within 32 blocks; works in combat|W,A
quatro|Quatro|bird|S|plump four-eyed holy bird, rainbow feathers|Far Eye, Appraisal Eye, Tracking Eye, Floating Feathers, Chick form|Phoenix Feather|Appraisal shows a foe's HP, EP and skills; Tracking follows one foe for 10 min; Feathers: team flight and speed +20%, 60 s|Phoenix Feather: if the player would die, revive at 50% HP and lose every active summon; once per 20 min|A
kabuko|Kabuko|grass|H|turnip with arms and legs|Emergency Food|Nutrition Meal|Becomes food that fills the hunger bar|Grows a tree with 16 turnips|A
kinton|Kinton|grass|G|chestnut|Taste of Autumn|Seasonal Taste|Restores 5% magicule to the team|Restores 0.5% per second for 60 s|A
appo|Appo|grass|F|apple|Aroma|Herb|Magicule regen +50% for 60 s within 10 blocks|Magicule regen x2 for 3 min|W
mametaro|Mametaro|grass|E|edamame bean|Leaf of Life|Frond of Life|Heals one ally 15% of max HP|Heals the team within 24 blocks 25%|W
tater|Tater|grass|D|potato|Crop of Magic|Seed of Magic|Restores 10% magicule to one ally|Restores 20% to the team|W
mapo|Mapo|grass|C|eggplant|Garnish|Potherb|Clears one bad effect and blocks it for 30 s|Clears all bad effects from the team, immune 10 s|W
peachy|Peachy|grass|B|peach|Blessing of Earth|Blessing of Heaven|Heals the team 20% within 24 blocks|Fills magicule 50% for the team|W,B
solarin|Solarin|grass|A|broad bean|Silver Beans|Golden Beans|Plants a ward: normal hostile mobs cannot spawn or enter 24 blocks, 10 min|Gold ward: 40 blocks, also pushes elites out; bosses ignore it|W
pectan|Pectan|grass|S|huge red and white mushroom|Fungus Bed, Guard, Healing, Revival and Giant Mushroom|Invincible Mushroom, God Seed|Guard spores: team takes half damage 20 s. Healing spores 5% per s for 6 s. Revival: revive one ally, 5 min cooldown. Giant: one follower size x2, hit x1.5, 30 s|Invincible: player and followers take no damage for 5 s (story: Luck / 10,000 seconds)|A
marusu|Shell Stone|stone|H|small shell-shaped stone|Shape Memory (B)|Wall Merge (B)|Repairs itself once per fight|Merges into a 5x3 wall for 20 s, then removes itself|B
sando|Sand|stone|G|hand of sand, 20 cm|Grab|Drag Under|Roots one ground foe 2 s|Buries one non-boss for 10 s|A
neba|Neba|stone|F|sludge with hands and a face|Sticky|Mimic|Splits when hit and re-forms; 30% less damage|Copies the look and 50% of the stats of a mob the player has already killed, 60 s|A
wally|Wally|stone|E|living dirt wall|Harden|Explode|Takes half damage 6 s|Mine: arms itself, bursts 6x in 5 blocks; breaks no blocks|W,B
bron|Bron|stone|D|bronze statue|Defend|Protect|-40% damage taken, 8 s|Cannot drop below 1 HP for 15 s|W,B
steely|Steely|stone|C|empty plate armour|Substitute|Sacrifice|Takes 50% of one ally's damage, 10 s|Takes 50% of the whole team's damage, 20 s|W
mira|Mira|stone|B|living mirror stone|Reflect|Total Reflect|Sends back 50% of the next 5 hits|Sends back 100% for 6 s (players hit by it take at most 20% of their HP)|W,B
rocanel|Rocanel|stone|A|rock golem|Absorption, Back from the Dead|Convergent Bombardment|Soaks up magic hits into a store; 10% chance to reset its limit|Fires the whole store as a 24-block beam, at most 15x|W
onuba|Onuba|stone|S|black rock with blood veins|Rock Sword, Rock Armour, Mountain Wall, Blood Repair, Full Burst|Rock God's Armour and Sword|Becomes the player's weapon (+25% damage, +15% crit) or armour (-30% damage). Full Burst: 20-block dash|30 s both at once: +50% damage, +25% crit, -50% damage taken|A
amaebi|Amaebi|fish|H|krill|Multiply (B)|Bounty of the Sea (B)|Splits into 3|Heals the team 5% per second for 5 s|B
kanikama|Kanikama|fish|G|crab|Bubbles (B)|Crab Bomber (B)|Bubbles: team dodge +10%, 10 s|5 crabs that burst for 1.5x|B
kabayaki|Kabayaki|fish|F|catfish, 30 cm|Mud Swamp|Spring|Mud: foes in 8 blocks slowness II|Spring: water and fire resistance for the team, 2 min|A
shrimp_e|Fish of Rank E|fish|E|not found|not found|not found|Own idea: Ripple: next follower ability recharges 25% faster|Tide: all follower cooldowns -5 s|O
belly|Belly|fish|D|salmon|Splash|Disperse|Team dodge +10%, 30 s|Team dodge +20%, 60 s|W
finny|Finny|fish|C|shark|Shark Oil|Shark Skin|Crit chance +15%, 60 s|Melee attackers take 1x back, 30 s|W,B
genbu|Genbu|fish|B|giant sea turtle|Turtle Shield|Turtle Barrier|Team takes 20% less damage within 24 blocks|Dome 8 blocks wide that blocks projectiles for 10 s|W,B
tacos|Tacos|fish|A|octopus|Smoke Bomb, Octopus Laying|Camouflage|Ink cloud: foes miss 50% of hits, 8 s|Whole team unseen by mobs for 15 s or until they attack|W
macris|Macris|fish|S|white holy whale|Royal Guard, Shooting Star, Whiteout, Freeze Cannon, Flight|Royal Aura|Royal Guard: absorb shield 25% of HP for the team. Shooting Star: next ranged hit homes in. Whiteout: 16-block blizzard, foes -30% damage. Freeze Cannon: 5x cone, freezes 2 s|Royal Aura 60 s: team damage +30%, HP and magicule +10%, cooldowns -50%|A
obahiko|Obahiko|spirit|H|small ghost|Will-o'-Wisp (B)|Possess (B)|Flame 1x, gives light|Raises the last mob killed for 60 s, not bosses|B
deku_doll|Straw Doll|spirit|G|straw doll|Curse Ward (B)|Return Damage (B)|Takes the next bad effect instead of the player|Returns 100% of the next hit|B
jack|Jack|spirit|F|pumpkin lantern|Light (B)|Stew (B)|Lights 16 blocks and shows invisible foes|Stew: team regeneration II, 30 s|B
dogu|Dogu|spirit|E|clay figure, 30 cm|Psychic Force|Shape Memory|Holds one foe still 2 s|Comes back at full HP once|A
matsuhime|Matsuhime|spirit|D|Japanese doll|Thousand Needles|Grown Hair|20 needles of 0.2x, 24 blocks|Hair roots and hurts 8 foes, 0.5x per s for 6 s|A
maria|Maria|spirit|C|porcelain doll|Psychokinesis|Poltergeist (B)|Throws one foe, 2x, passes through walls|5 thrown blocks of 1x (looks only, nothing is taken)|W,B
ellie|Ellie|spirit|B|larger porcelain doll|Gravity|Black Hole|Gravity 5 blocks: 2x, grounds flyers 4 s|Black hole pulls 12 blocks for 4 s, 1x per s|W,B
okiyosan|Okiyosan|spirit|A|cursed doll in a kimono|5-Inch Nail, Ghost|Curse of the Dead|Nail: 3x at any range it can see, walls do not stop it|Pins every foe in 16 blocks 4 s (bosses 1 s)|W
gurahan|Gurahan|spirit|S|15 m burning skeleton swordsman, red cloak|Spirit Blade, Spirit Curse Flame, Magic Eater, Soul Saber, Warrior's Roar|Possession Fusion|Blade 2.5x; Flame burst 3x in 6 blocks; Magic Eater cancels one spell; Soul Saber ignores armour. Roar: the player gets +20% all stats while under 25% HP|Fusion 60 s: the follower merges into the player: +50% of its damage and HP, its blows get a second hit|A
dragon_h|Dragon of Rank H|dragon|H|not found|not found|not found|Own idea: Ember hatchling, 1x spark|Tiny Roar: foes hesitate 1 s|O
kanahebi|Kanahebi|dragon|G|lizard|Tail Decoy (B)|Regrow (B)|Drops a tail that foes attack 4 s|Heals itself to full|B
melon|Melon|dragon|F|chameleon|Long Tongue (B)|Party Camouflage (B)|Pulls one foe or item 10 blocks|Team invisible 10 s|B
upa|Upa|dragon|E|giant salamander|Poison Mist|Numbing Oil|Poison II in 5 blocks, 5 s|Touching it paralyses 2 s, for 10 s|B
uwabami|Uwabami|dragon|D|white snake, 5 m|Constrict|Swallow Whole|Holds one foe 3 s, 0.8x per s|Swallows a smaller non-boss: 1x per s for 8 s|A
kodon|Kodon|dragon|C|basilisk|Freezing Breath|Petrifying Breath|Cone 8 blocks, 2x, slowness III|Turns normal mobs to stone 6 s, bosses slowed|A
dradra|Dradra|dragon|B|red winged dragon|Spitting Fire|Fire of Rage|Cone 12 blocks, 2.5x, burns 6 s|5 s of fire, 1.5x per s, 16 blocks, no fire on blocks|W
orochi|Orochi|dragon|A|five-headed dragon, 100 m (King: 15 heads, 300 m)|Poison Fangs, Super Regeneration|Hellfire|Fangs 3x with poison III; heals 1% per second|5 beams of 4x|W,A
magra|Magra|dragon|S|100 m dragon god, green and cream, 3 horns|Rend, Flame Extreme Kill, Absolute Zero, Infinite Severance, Dragon Scales|Dragon King's Soul|Rend 3x; Fire breath 4x; Ice breath 3x, freezes 2 s; Severance ignores armour 5x; Scales: team takes 25% less, 10 s|Dragon King's Soul 60 s: all breaths at once, dragons x1.5|A
ring_d|Angel Ring|angel|D|ring worn by Merus|one stat each|-|Item for Merus: 1 stat +20% (regen, dodge, crit...), 2 rings at most|-|A
armor_c|Angel Armour|angel|C|hard-heaven armour, evil-breaking robe, wind vest|One Body / All-Knowing / Presence Sense|Absolute Defence / Gathered Wisdom / Sure-Hit Combo|Outfit for Merus or the player: +10% all stats|Armour: no damage 3 s. Robe: next 3 abilities free. Vest: 6 sure hits|A
weapon_b|Angel Weapons|angel|B|sword and shield, whip, staff, maracas|Magic Shield, Peerless Whip, Heaven's Heal, Samba|Sparkling Slash, Lightning Whip, Grace of Eden, Happy Carnival|Merus swaps between them: tank, crowd, healer, buffer|Slash 6x; Whip hits 8 foes; Grace: team cannot die 4 s; Carnival: magicule regen x5, 30 s|A,B
merus|Merus|angel|A|male angel with halo|Attribute Granting, Angel's Halo|Thunder of Judgement|Adds the element the foe is weak to. Halo: he uses card modes by himself when the player is busy|Judgement: 12x to every foe in 16 blocks, paralyses 2 s, uses all his magic|W,A
merus_s|Merus, First Angel|angel|S|six wings|Halo, Spirit-Mana Union, Plasma Ball, Song of Blessing|Judgement, Angel's Tears|Plasma 5x ball; Song: team regen 3% per s, 10 s; commands 2 squads at once|Angel's Tears: revives every fallen team-mate and follower, once per 20 min|A
gaisei|Heaven's Staff|angel|A*|giant golden monk staff ("-" type)|Heaven's Punishment, Staff Arts|All Creation|Weapon for the player: thrust 5x from above|All Creation: 20 s of every element at once|A
haori|Heaven God's Haori|god|B|robe|Repelling Barrier|Robe of Guard and Break|Pushes back foes and shots in 4 blocks|6 s: hits taken are halved, hits dealt +50%|A
hagun|Army-Breaking Armour|god|C|red cloth and iron|Endless Store|Endless Repair|Stores 20% of damage taken as bonus damage|Repairs all worn gear|A
rion|Rion|god|S|old god, long white beard, white robe|Grow and Shrink, Sworn Enemy, Infinite Heaven Thrust, Undying Gift, Merge|Rebirth, Cause and Effect; body parts sealed|Size 2 m to 10 m; Thrust 8x; Undying: one follower cannot die 10 s|Rebirth: all dead followers return. Cause and Effect: 10 s, every attacker takes its own damage. Seals: one power per sealed part, won by quests|A
"""
KEY="id name type rank look story_special story_awakened mc_special mc_awakened source".split()
HAVE=set("hayate cerorin rocanel mira hatch tsubame solarin genbu ellie okiyosan dradra merus".split())
BLESS={"insect":["armour","speed"],"beast":["health","attack"],"bird":["speed","magicule"],"grass":["magicule_regen","luck"],"stone":["health","armour"],"fish":["magicule","magicule_regen"],"spirit":["armour","magicule"],"dragon":["attack","speed"],"angel":["all"],"god":["all"]}
rows=[]
for line in T.strip().splitlines():
    p=line.split("|"); assert len(p)==len(KEY),line
    r=dict(zip(KEY,p)); r["model_in_mod"]=r["id"] in HAVE; r["blessing"]=BLESS[r["type"]]
    r["build_wave"]=1 if r["model_in_mod"] else 2 if r["rank"]=="S" else 3 if r["rank"] in "ABC" or r["rank"]=="A*" else 4
    rows.append(r)
assert len({r["id"] for r in rows})==len(rows) and HAVE<={r["id"] for r in rows}
here=pathlib.Path(__file__).parent
(here/"summons.json").write_text(json.dumps(rows,indent=1,ensure_ascii=False),encoding="utf8")
o=["# Every follower: what it does in the story and in the mod",f"\n{len(rows)} entries. The same list is in `data/summons.json`.\n",
"- **\"2x\"** means 2 times that follower's normal hit (see `3_POWER_NUMBERS.md`).","- **Special** = used by itself in fights. **Awakened** = big move, started by the player or by Merus.",
"- **Sources:** W = Hell Mode wiki, A = the author's own chapters, B = a Japanese fan article (weaker, also marked \"(B)\"), O = my own idea because I found nothing.",
"- **Wave** = build order: 1 already has a model in your mod, 2 = Rank S, 3 = Ranks A to C, 4 = small ones.",
"- The Minecraft columns are my translation of the story into game rules.\n"]
for t in "insect beast bird grass stone fish spirit dragon angel god".split():
    o.append(f"\n## {t.capitalize()}  (cards give: {', '.join(BLESS[t]).replace('_',' ')})\n\n| Rank | Name | Look | Story: special | Story: awakened | Mod: special | Mod: awakened | Wave | Source |\n|---|---|---|---|---|---|---|---|---|")
    o+=[f"| {r['rank']} | **{r['name']}** | {r['look']} | {r['story_special']} | {r['story_awakened']} | {r['mc_special']} | {r['mc_awakened']} | {r['build_wave']} | {r['source']} |" for r in rows if r["type"]==t]
o.append("\n**Insect S is still sealed** in the chapters I read (up to 913). That slot is free for your own creature, see `4_CUSTOM_PASSIVES_AND_NPCS.md`.\n")
(here.parent/"2_ALL_SUMMONS.md").write_text("\n".join(o),encoding="utf8"); print(len(rows))
