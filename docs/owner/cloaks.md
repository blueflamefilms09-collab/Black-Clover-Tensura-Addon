# The players' own cloaks (7.87.0)

Owner, 2026-12-28: "there also could be a way for players to make their own custom cloaks", "Build the Cloak Table", "those cores can be used in the crafting process, or specific items from base Tensura, to give them passive effects", three at most.

- **Cloak Table** (string, wool, planks): shape, pattern, collar, clasp, four colours, an 8 x 8 badge drawn by hand or one of eight, and three pockets for cores.
- **Price:** 8 wool, 4 string, one dye for each different colour. Changing a cloak you hold: 4 string and only the dyes and cores that are new; cores taken out come back.
- **Wearing:** its own place in Curios (without Curios the chest place), over any armour; also on armour stands. Sneak + right-click: hood up or down.
- **Cores:** up to three, each effect once. The effects are the set bonuses of the class armours at a part of their strength, so all caps of those hold. They add up with a worn armour set.

| Core or part | What the cloak does | Share of a full set |
|---|---|---|
| Spirit Core: Fire | 7% more fire damage, 35% less from burning | 35 % |
| Spirit Core: Water | 10.5% more from every healing, 8.8% less damage from the undead | 35 % |
| Spirit Core: Wind | 5.2% faster, and you see in the dark | 35 % |
| Spirit Core: Earth | 2.1 more armour, 10.5% less knockback | 35 % |
| Spirit Core: Light | Take 5.2% less damage, get 0.3% of your health back every 3 seconds | 35 % |
| Spirit Core: Dark | 10.5% more damage from behind | 35 % |
| Devil Core: Liebe | 10% less damage from magic | 50 % |
| Devil Core: Zagred | 10% stronger magic | 50 % |
| Devil Core: Megicula | Whoever you hit does 5% less damage for 2 seconds | 50 % |
| Devil Core: Lucifero | 3 more armour, 15% less knockback | 50 % |
| Devil Core: Beelzebub | Jump 20% stronger, 6% chance to dodge a hit | 50 % |
| Devil Core: Astaroth | 10% faster attacks | 50 % |
| Devil Core: Lilith | 10% less damage from whoever stands in front of you | 50 % |
| Devil Core: Nahamah | 10% more fire damage, 50% less from burning | 50 % |
| Devil Core: Walgner | Up to 20% more damage the lower your health is | 50 % |
| Aegis Core | Take 7.5% less damage, get 0.5% of your health back every 3 seconds | 50 % |
| Striker Core | Every third blow in a row does 25% more | 50 % |
| Magicule Wellspring Core | Get 0.5% of your magicule back every second | 50 % |
| Aura Wellspring Core | Critical hits do 12.5% more | 50 % |
| Ki Wellspring Core | Bare hands: 3 more damage, then 15% on top | 50 % |
| Nihility Wellspring Core | Each kill gives back 7.5% of your health and 2.5% of your magicule | 50 % |
| Ascendant Core | 10% more XP from kills | 50 % |
| Shadow Core | 7% of the damage you take goes back, and the attacker is weakened for 1.4 seconds | 35 % |
| Golem Core | 4% less damage from whoever stands in front of you | 20 % |
| Slime Core | On grass, moss, podzol or leaves: get 0.6% of your health back every 3 seconds | 20 % |
| Gel Core | 5% more arrow damage, 12% less fall damage | 20 % |
| Wraith Essence | 4% more magic damage at night | 20 % |
| Daemon Core (Tensura) | Whoever you hit does 5% less damage for 2 seconds | 50 % |
| Daemon Essence (Tensura) | 7% of the damage you take goes back, and the attacker is weakened for 1.4 seconds | 35 % |
| Charybdis Scale (Tensura) | Take 5.2% less damage, get 0.3% of your health back every 3 seconds | 35 % |
| Unicorn Horn (Tensura) | 10.5% more from every healing, 8.8% less damage from the undead | 35 % |
| Blade Tiger Tail (Tensura) | 7% faster attacks | 35 % |
| Beast Horn (Tensura) | Bare hands: 1.2 more damage, then 6% on top | 20 % |
| Armorsaurus Scale (Tensura) | 1.2 more armour, 6% less knockback | 20 % |
| Knight Spider Carapace (Tensura) | 7% less damage from whoever stands in front of you | 35 % |
| Spider Fang (Tensura) | Whoever hits you is poisoned for 1.1 seconds | 35 % |
| Centipede Stinger (Tensura) | 4% more lightning damage | 20 % |
| Serpent Scale (Tensura) | Jump 8% stronger, 2.4% chance to dodge a hit | 20 % |
| Sissie Tooth (Tensura) | Critical hits do 5% more | 20 % |
| Giant Bat Wing (Tensura) | 8.8% chance of one more of each plain drop, mobs notice you sneaking from 17.5% closer | 35 % |
| Low Quality Magic Crystal (Tensura) | Get 0.1% of your magicule back every second | 8 % |
| Medium Quality Magic Crystal (Tensura) | Get 0.2% of your magicule back every second | 16 % |
| High Quality Magic Crystal (Tensura) | Get 0.3% of your magicule back every second | 26 % |
| Mana Core, Standard, E to SS | Get 0.1 to 0.5 % of your magicule back every second | 8 to 50 % |
| Mana Core, Beast, E to SS | Up to 3.2 to 20 % more damage the lower your health is | 8 to 50 % |
| Mana Core, Ancient, E to SS | Skills cost 0.8 to 5 % less magicule | 8 to 50 % |

**Settings.** Server `cloak-server.toml`: `enabled`, `wool`, `string`, `maxCores` (0 to 3), `corePercent` (0 to 300). Client `flatprops-client.toml`: `robes.ownCloaks` (off = you do not see them).
**Admins.** `/multiverse cloak <players> [1-6] [cores]`, `/multiverse menu cloak_table`. Self-tests `cloak.cores`, `cloak.sew`.
**Cost, worst case.** Drawing: 12 boxes (72 faces) and one 128 x 64 picture a wearer, up to 64 blocks; the 64 designs seen last are kept (2 MB). Server: one look at the worn cloak a second per player. Network: one packet per sewing, at most four a second a player; the design travels with the item (about 20 to 130 bytes).
**Made by script** (`tools/armour/older/cloak.py`, `cloak_export.py`, `tools/cloak_ui/`), not in Blender or Blockbench: neither runs in the cloud session.
