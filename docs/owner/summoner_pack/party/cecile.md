# Cecile Granvell (セシル＝グランヴェル): the main spellcaster

## Sheet (canon)
| Field | What the sources say | Source |
|---|---|---|
| Talent / class | Great Mage (大魔導士, ch. 4) → Magic King (魔導王, ch. 5) → **Magic Emperor (魔導帝)** (ch. 10) | [P9][P10] |
| Skills (end ch. 8) | Magic King 6, Fire 6, Ice 6 (the same page also says Wind 6: the page disagrees with itself), Lightning 6, Light 6, **Abyss (深淵) 2**, Unarmed Combat 4 | [S9] |
| Extra skill | **Small Meteor (小隕石)**, strong; ch. 10 calls it "Petit Meteor" and says it never goes out of use | [P9][P10] |
| Divine | no blessing; god technique "the Mage's God Technique" from the Trial Gate in ch. 9; no divine weapon | [P9][P10] |
| Gear | white staff (+10 % magic), underworld robe (−20 % damage), holy orb (cast time and cooldown halved) | [S9] |
| Role | main caster, the party's straight man, Allen's childhood mistress (he was her servant) | [P9] + lore file |

## Mod now
`small_meteor` ("Falling Star"), `great_mage` ("Archmage of the Four Rings"), `magic_emperor` ("Astral Sovereign", LORD). 3 / 5 / 6 moves.

## Kit plan
Weapon: staff (3D model, no melee, no Better Combat). Engravings: `magic_interference` [GUESS fit].

### Extra: Small Meteor (4)
| Move | Does | Look | Raw / cd |
|---|---|---|---|
| Small Meteor | falls where she looks (30 blocks), 5-block blast | red rock with a fire tail, crater scorch decal | 24, cd 60 (kept) |
| Fire Bolt | | small fire ball | 8, cd 3 (old) |
| Star Spark | | blue spark | 8, cd 3 (kept) |
| Star Veil | 3 s speed | stars around her | cd 20 (kept) |

### Unique: Great Mage (7) – element wheel
Scroll wheel changes the element of **Bolt**; each element has its own look.
| Move | Does | Look | Raw / cd |
|---|---|---|---|
| Small Meteor | | | 24, cd 60 |
| Bolt: Fire | sets ablaze 5 s | orange | 10, cd 2 (kept) |
| Bolt: Ice | slows | pale blue shards | 10, cd 2 (kept) |
| Bolt: Lightning | jumps to 3 foes | yellow chain | 10, cd 2 (kept) |
| Bolt: Light | x2 on undead | white beam | 10, cd 2 (kept) |
| Bolt: Wind (25 %) | knocks back | green swirl | 10 **(proposal)**, cd 2 |
| Mana Ring (75 %) | 8 s shield 20 | rune circle | cd 20 (kept) |

### Ultimate: Magic Emperor (8, LORD)
| Move | Does | Look | Raw / cd |
|---|---|---|---|
| Store Magic | stand still up to 10 s: next spell up to x3 | rings stack around her, one per 3 s | x3, cd 25 (kept) |
| Sharpened Mind | +30 % for 20 s | violet eye glow | x1.3, cd 40 (kept) |
| Abyss (深淵) | dark hole pulls foes in, 4 hits | black disc with purple rim | 4 x4, cd 25 (kept) |
| Great Meteor | 3 s ground warning, then 7-block blast | huge meteor, shadow grows on ground | 60, cd 60 (kept) |
| Twin Meteor | two Small Meteors at once | | 24 x2 **(proposal)**, cd 45 |
| Element Bolts | wheel of all 5 bolts | | 10, cd 2 |
| Mana Ring | shield 30 | | cd 15 (kept) |
| Arcane Chain | jumps 3 | | 10, cd 4 (kept) |
Passives: Spell Power, Star Sight, Feather Fall, Arcane Ward (kept).

## Costs, mastery, perf
- Costs **(proposal)**: bolts 1 % (floor 30); meteors 8 % (floor 500).
- Worst case: 2 meteor entities alive per player, server cap 32; 1 Abyss field 4 s.
- Tie-in: with a Summoner's Spirit follower in 10 blocks, bolts can fire from it [GUESS].

## Not sure
- The "Mage's God Technique" is not described; not used.
- Wind vs Ice: the source disagrees; the plan has both.
