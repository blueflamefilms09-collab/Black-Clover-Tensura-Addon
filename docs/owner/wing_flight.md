# Armour with wings flies (7.90.0)

Owner: "for the armors that have wings, the player should get Tensura flight, like the racial flight, but not as fast or OP as actual races with flight. Unless you upgrade it."

Chest pieces with wings on the back (item tag `anime_multiverse:winged_armour`): Lucifero's chestplate, Emberwing Winged Plate, First Dawn Winged Robe, Primordial Dragon Scales. The other sets have capes, rays or wings
on the helmet only. Jump twice to fly, as with any creative-style flight.

| Level | Speed (creative flight = 100 %) | In the air | Next level, at an anvil |
|---|---|---|---|
| 0 | 40 % | 10 s | 8 Phantom Membranes, 5 levels |
| 1 | 56 % | 20 s | 8 Breeze Rods, 10 levels |
| 2 | 72 % | 40 s | 1 Elytra, 20 levels |
| 3 | 90 % | no limit | top |

- On the ground the wings rest four times as fast as they tire. Wings that give way rest completely before they lift again; until then their wearer takes no fall damage.
- Any other flight (a flying race, Saiyan, Djinn, relic, creative) goes first and keeps its own speed. The Mega-Dungeon and the fight with Lucius still forbid flying.
- Settings: `anime_multiverse/wing-flight-server.toml` (`enabled`, `speedScale`). Admin: `/multiverse wings status | level <0-3> | rest`. Advancements: "Borrowed Wings", "Older Than the Sky".
- Worst case: four looks a second per player at one armour slot; a packet only when flight or speed changes; no entities, nothing drawn.
- Code: `wings/WingRules` (pure, `WingRulesTest`), `wings/WingFlight`, self-test `wings.flight`. The level is the data component `anime_multiverse:wing_level`.
