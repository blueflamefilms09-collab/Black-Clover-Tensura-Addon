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
