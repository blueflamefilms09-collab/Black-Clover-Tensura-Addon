# Krena (クレナ): sword saint who becomes a dragon rider

## Sheet (canon)
| Field | What the sources say | Source |
|---|---|---|
| Talent / class | Sword Saint (剣聖) → Sword King (剣王, ch. 4) → Sword Emperor (剣帝, by end of ch. 8) → in ch. 9 a new line: Dragon Soldier ★ → Dragon Knight ★★ → Dragon General ★★★ → Dragon King ★★★★ → **Dragon-Rider Emperor (竜騎帝) ★★★★★** | [P9][P10][S9][MAL] |
| Skills (end ch. 8) | True Slash (真斬撃), True Phoenix Break (真鳳凰破), True Swift-Heal Sword (真快癒剣), True Overlord Sword (真覇王剣), Limit Break (限界突破), Super Charge (limited) (超突撃（限）), Sword Art 6 | [S9] |
| Extra skill | Limit Break | [PACK]; it is in her skill list [S9], the book does not mark it "extra" |
| Divine | Blessing of the Mediator God (調停神); got a god technique (神技) in ch. 9, name not given; no divine weapon | [S9][P9][P10] |
| Gear | Orichalcum great sword, adamantite armour, holy orb (halves cooldowns, attack skills +20 %) | [S9] |
| Role | Shock-troop captain of Allen's army; trains in the Sword God's realm in ch. 10 | [P9][P10] |
| Story shows | Charges in first, cuts big foes in one blow, later fights from a dragon's back | [P9] + [GUESS] wording |

## Mod now
`limit_break` (shown "Blade Frenzy"), `sword_saint` ("Heaven-Cleaver"), `heavenly_rider_emperor` ("Skyfall Dragon Emperor", KING). 3 / 5 / 6 moves, all generic shapes.

## Kit plan
Weapon: her great sword gets a 3D model (rule 7) and Better Combat file (two-handed heavy). Engravings (rule 6): `severance`, `barrier_piercing` [GUESS fit].

### Extra: Limit Break (4 moves)
| Move | Does | Look | Raw / cd |
|---|---|---|---|
| Limit Break | +25 % damage and speed 10 s, then 5 s weakness | red cracks of light on the body, heartbeat sound | x1.25, cd 60 (kept) |
| Slash | one wide cut in front | thin white arc | 10, cd 4 (old move) |
| Riposte | 1.5 s parry; a hit taken is returned x2 | blade flash, metal ring | x2, cd 12 (kept) |
| Wind Step | short dash through a foe | wind streak behind her | 8, cd 6 (kept) |

### Unique: Sword Saint (6 moves, unlock by mastery)
| Move | Canon name it stands for | Does | Look | Raw / cd |
|---|---|---|---|---|
| True Slash | 真斬撃 | heavy cut, cleaves 3 blocks wide | white-gold arc that stays 0.5 s | 14, cd 3 (kept) |
| Flying Sword | [PACK] | slash wave flies 24 blocks | crescent of light | 12, cd 6 (kept) |
| Phoenix Break | 真鳳凰破 | dive with a fire trail, sets ablaze | fire bird shape over the dive | 20, cd 12 (kept) |
| Healing Sword | 真快癒剣 | hits heal her 10 % of damage dealt | green sparks on the blade | 8, cd 8 (kept) |
| Overlord Sword (25 %) | 真覇王剣 | charge 1 s, one huge downward cut, breaks shields | tall golden blade shadow | 24 **(proposal)**, cd 18 |
| Guard Break (75 %) | [GUESS] | breaks blocking and Tensura barriers | shattering glass | 14, cd 10 (kept) |
Passives: Keen Edge, Fleet-Footed, Phoenix Blood (kept values).

### Ultimate: Heavenly Rider Emperor (8 moves, KING)
| Move | Does | Look | Raw / cd |
|---|---|---|---|
| Limit Break | no weakness after | as above, gold not red | x1.25, cd 40 (kept) |
| Dragon Aura | +40 % all for 20 s | dragon-scale outline around her | x1.4, cd 60 (kept) |
| **Mount Dragon** | rides the Summoner's Dragon follower if one is near and its owner agrees; else calls her own wyvern mount for 60 s | dragon lands with a dust ring | cd 90 **(proposal)** |
| Super Charge | 20-block charge (mounted: 30 blocks) | spear of wind in front | 35, cd 16 (kept) |
| Rider Dive | only mounted: dive from the air | falling star of dragon fire | 45 [PACK], cd 20 |
| Dimension Cut | ignores 50 % armour | black line in the air that snaps shut | 28, cd 14 (kept) |
| Karma Flight | the more damage taken in 10 s, the harder (up to x2.5) | red after-images | 25, cd 20 (kept) |
| Wyrm Call | dragon breath on a spot 30 blocks away, lifts foes | fire cone from above | 30, cd 30 (kept) |
Passives: the 3 above + Dragon Heart (+20 % max health, kept).

## Costs, mastery, perf
- Costs **(proposal)**: Extra moves 2 % magicules (floor 50), Unique 4 % (floor 200), Ultimate 6 % (floor 1,000), via `BalanceLaw.cost`.
- Mastery: Overlord Sword at 25 %, Guard Break at 75 % (Unique); Rider Dive needs Mount Dragon.
- Worst case: 1 mount entity per player (own wyvern despawns after 60 s or on logout), server cap 16 mounts; 1 slash wave entity alive at a time; 16 foes per hit.
- Tie-in: riding the Summoner's dragon uses his follower; nothing new is spawned.

## Not sure / to check
- The Unique / Ultimate names (Sword Saint, Heavenly Rider Emperor) come from [PACK]; canon's last talent in the settings book is Dragon-Rider Emperor.
- Her ch. 9 god technique has no name in the source; not used.
- The own wyvern mount is my idea [GUESS]; a person-shaped NPC is not needed, but the wyvern needs a model preview.
