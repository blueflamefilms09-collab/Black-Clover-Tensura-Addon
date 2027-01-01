# Right click and sneak + right click of the Black Clover weapons

Found by reading the code and the class files of Better Combat 2.4.0. Not seen in a game.

## What each weapon does

Times are the base recharge; the server's cooldown rule shortens them.

| Weapon | Right click | Sneak + right click | Better Combat: two-handed |
|---|---|---|---|
| Demon-Slayer (Asta) | Black Divider, 8 s | Black Meteorite, 120 s, needs 80% aura and a target | no |
| Demon-Dweller (Asta) | Black Slash, 6 s | Black Hurricane Cut, 40 s | no |
| Demon-Destroyer (Asta) | Causality Break, 15 s | Causality Collapse, 60 s | no |
| Demon-Slasher Katana (Asta) | Infinite Slash, 8 s | Black Dash, 30 s | no |
| Miasma-Infused Katana (Yami) | Dark Cloaked Dimension Slash, 10 s | Dark Cloaked Eclipse, 45 s | yes |
| Demon-Dweller / Demon-Destroyer (Licht) | Conquering Eon 12 s / Causality Break 12 s | Eon Burst 50 s / Light Verdict 50 s | no |
| Spell-Forged Rapier (Langris) | Spatial Edge, 6 s | Spatial Barrage, 35 s | no |
| Severing Greatsword | Sword Rain, 15 s | Severing Quake, 60 s | yes |
| Elsdocia | the chosen art | next art | yes |
| Rimeheart Runeblade | Glacial Matrix Burst, 10 s | Absolute Zero, 70 s | no |
| Last Word | its technique | Long Sentence, 50 s | no |
| Spirit of Zephyr, Spirit of Boreas, Magna's bat, Magic Tool sword and spear | nothing (no technique was ever built) | nothing | Boreas yes |
| Spirit of Euros, Magic Tool bow | draws like a bow | the same | - |

## What went wrong, and why

| Situation | Before | Cause |
|---|---|---|
| **Own grimoire in the off hand** | plain right click did **nothing** | since 4.89.4 a weapon hands its click to a "hold and use" item in the off hand. The grimoire is on that list, but a grimoire that already has its owner does nothing with a click. |
| **Sneak + right click while the first technique recharges** | **nothing**, no message | the first technique used the game's item cooldown. While that runs the game drops every click with that item before the weapon sees it, so the second technique was locked as well although it has its own recharge. |
| **Right click just after a swing, with Better Combat** | a tap was lost | Better Combat cancels the use key while a swing winds up and recharges. |
| **A second technique weapon in the off hand** | one click fired both | the player's game passed every click on to the off hand. |
| Two-handed weapon with Better Combat | the off hand reads as empty | Better Combat's own rule; the grimoire case did not happen there, which is why it looked random. |
| Ability slot | no conflict | the grimoire's spells use the ability key; they never touch the right click. |
| A sword bound to someone else | refused with a message | intended. |

## The fix (one place: `item/WeaponClicks`, for all magic weapons)

- The weapon gives its click away only to an off-hand item that does something with it.
- The first technique keeps the same recharge, but on its own clock. The item still shows the grey sweep; a click that comes too early says how many seconds are left. The second technique is free.
- One click is answered by one hand: always when sneaking, and with a technique weapon in each hand. A shield, food or torch in the off hand keeps its turn as before.
- With Better Combat a tap during a swing is offered again until the swing is over, for one second at most.
- Setting `weaponClicks.reliable` in `weapon-clicks-server.toml` (false = the old way). Admin: `/multiverse weaponclick check|reset <player>`. Self-test `weaponclick.rules`.
- Cost: nothing per tick on the server; one small packet per technique, as before.

## Open for the owner

Spirit of Zephyr, Spirit of Boreas and Magna's bat have no right-click technique at all. That is missing content, not a fault; nothing was added.

## Proposal: the missing techniques (nothing built, waits for the owner)

Damage is the number before the server's balance rule, like for every other technique here; it grows with the player. Recharges are base times.

**To compare with**

| Weapon | Its hit | Right click | Sneak + right click |
|---|---|---|---|
| Cyclone Rapier | 62.5 | Cyclone Thrust: 5-block dash, 8 damage, throws up, 8 s | Gale Lance: 10-block cone, pushes away, 40 s |
| Demon-Dweller (Licht) | 152.5 | Conquering Eon: 20-block cut, 12 (+3 per ally), 12 s | Eon Burst, 50 s |
| Permafrost Sabre | 69 | Whirlwind Frost: 5 blocks round, 8 and slowness, 9 s | Permafrost Sweep: 10-block line, 10 damage, 40 s |
| Thundercleave | 85 | Thunder Arc: 8-block half circle, 14, 13 s | Thunderstorm: three strikes of 11, 60 s |
| Severing Greatsword | 175 | Sword Rain: eight blades of 5, 15 s | Severing Quake: 8-block ring, 60 s |

**Proposed**

| Weapon | Its hit | Right click | Sneak + right click | Why |
|---|---|---|---|---|
| **Spirit of Zephyr** (sword) | 8 | **Gale Cut:** a flying cut of pressed wind, 16 blocks, 10 damage, sweeps projectiles out of its way, 7 s | **Zephyr Dash:** 8 blocks through everything on the way, 9 damage, then Speed II for 3 s, 30 s | In the story a sword of pressed wind, fast and light. A little under the Demon-Dweller, whose cut also strips magic |
| **Spirit of Boreas** (halberd) | 10 | **North Sweep:** half circle of 6 blocks, 12 damage, throws back, slowness for 2 s, 12 s | **Boreas Lance:** thrust 14 blocks ahead, 15 damage, pierces all, 45 s | Axe and spear in one: the axe on the click, the spear when sneaking. Slightly under Thundercleave, which hits harder |
| **Magna's bat** | 7 | **Fire Pitch:** one fireball, 24 blocks, 9 damage, burst of 2 blocks, 3 s of fire, 7 s | **Shotgun Pitch:** five small balls in a fan, 10 blocks, 4 damage each, at most three on one foe, 35 s | Magna throws fireballs like a baseball pitcher; vanishing, shotgun, timed and giant ball are named in our notes |

**Rules that would come with them:** the weapons belong to their owners in the story, so the techniques would work only with the fitting grimoire (Wind, Fire); without it the weapon stays a normal weapon. The names Gale Cut, Zephyr Dash, North Sweep, Boreas Lance and Fire Pitch are ours, not from the anime.

**To know before deciding**
- **Their plain hits are far behind:** 8, 10 and 7, while the weapons above follow the grade table (60 to 175). A technique alone does not make them equal. Whether they should get a grade (Yuno's two for example unique, the bat rare) is a second question; nothing was changed.
- Magna's bat already matters without a click: Magna's spells are cast through it. A free fireball beside them makes the bat stronger. The smaller version is only the Shotgun Pitch.
- Spirit of Zephyr and Boreas are items of the creative menu today. If Yuno's spirit forms put them into the hand later, the techniques go with them.
- The Magic Tool sword and spear also have no technique. Not part of this proposal.
- Cost if built: one cast per recharge; the Shotgun Pitch is the most, five short-lived bolts.

**Question for the owner:** all three as above, only some, or none? Should they need the fitting grimoire? And should the three get a grade?
