# Armours like the followers and the avatar creator (owner, 2026-12-28)
Owner, in short: make real armour versions that are exactly the same as the outfits on the Gacha followers and in the avatar creator, give them buffs and full-set bonuses, and upgrade all current armours to that quality or better.

| Part | Already there | Missing |
|---|---|---|
| Avatar creator, 30 outfits | none. The 18 class armours (`classarmour`, with set bonuses) were made as designs of their own, they are not the outfits; they stay | nothing, built in 7.80.0. Drawn: `docs/previews/armour/outfits_1..3.jpg`, made by `tools/armour/outfit_armour.py` from the outfits' own files |
| Gacha followers, 46 with their own look | 7 wearable sets, **no set bonus** (`gachaarmour`); compare them with the followers' newer looks | 39 sets, and a set bonus for all 46 |
| Older armours, about 19 sets | Magic Knight robes and squad cloaks, Lucifero, Trophy Plate, Drakescale, Shadowsteel, Saiyan, Boss Core sets | A 3D look at the creator's quality, before and after shown first (rule 19), old look behind a setting; which have a bonus already has to be listed |

How: the worn model comes from the follower's or outfit's own model file, so it is the same, not a copy by eye. One bonus system (the one the class armours use: small at 2 pieces, full at 4). Groups of 6, pictures and bonus numbers first, the owner's yes, then the mod. Also open: how players get each set.

## The 30 outfit armours (owner: "Build both", built in 7.80.0)
- Made by `tools/armour/build_outfits.py` from the outfits' own files (a script, not Blender or Blockbench): model, sheet, 4 icons, 4 recipes, advancement, texts. Change the table there and run it again. Items are `outfit_<name>` with `_hood`, nothing, `_leggings`, `_boots`.
- Rules in `classarmour/ClassArmourRules`, effects in `ClassArmourBonus`. Self-test `classarmour.outfits`, pictures with `[clientshot] [shot-avatars]`.
- Cost: work only when someone hits, is hit, kills or casts; nothing per tick, no packets, no entities. One small record per fighter, gone with the fighter. Worn models are the size of the class armours'.
- Experience (Noble) counts for kills only, so bottles and tanks cannot be used to multiply it.
- Where an outfit bares skin the armour has a hole, so the player's own skin or shirt shows there. Capes and floating pieces keep still in this version; on the avatar they sway and turn.
- 12 outfits have no headgear (the six basic ones and the six sorcerer types): their helmet needs a small piece of its own (a band in the set's colours).
- Colours: the outfit's own; a player's chosen cloth colours come later if wanted.
- Bonuses, proposal (small part with 2 pieces, all with 4). The 18 classes get what their class armour gives today. New:

| Set | All four pieces |
|---|---|
| Kimono | the first hit after 5 s without fighting does 40 % more |
| Knight | 20 % less damage from the front |
| Noble coat | 20 % more XP |
| Mage robe | skills cost 10 % less magicule |
| Rogue | critical hits do 25 % more |
| Fighter | every third hit in a row does 50 % more |
| Rune sorcerer | 20 % less magic damage taken |
| Swarm sorcerer | who hits you is poisoned for 3 s |
| Ember sorcerer | 20 % more fire damage, you do not burn |
| Storm sorcerer | 20 % more lightning damage |
| Star sorcerer | 20 % more magic damage at night |
| Hex sorcerer | who you hit does 10 % less damage for 4 s |

## The 46 follower armours (owner: "Do both", 2026-12-28; built for 7.82.0)
- Pictures: `docs/previews/armour/followers_sr|ssr|sssr|ur|sur.jpg` (the follower, the armour on a plain player, its back). Drawn by `tools/armour/followers/final.py` from the followers' own files, not from the game. Hair, beards, eyes, ears, bare skin and hand weapons stay off; capes, wings, crowns, floating pieces stay on. Five are whole-head helmets (Fenrir, Winterfang, Primordial Dragon, Clockwork Golem, Obsidian Juggernaut); eleven followers without headgear get a thin circlet (`picks.py`).
- In the game (test scene `[shot-followerarmour]`, 2026-12-28): `docs/previews/ingame/follower_armours.jpg`, all 46 front and back. Weak spot: the wolves' tails read as a stack of plates, on the followers too.
- In the game: the same drawing code and files the followers use, one slot at a time, so the capes and wings move. It shares the followers' limits for how many are drawn whole.
- The 7 sets that exist keep their items, recipes and boss drops and get the new look; the old look stays behind a setting.
- How to earn a set: the follower gives it, piece by piece, with trust: boots at Acquaintance (3), leggings at Friend (10), helmet at Close (25), chest piece at Bonded (60). Each piece once per player.
- Bonuses: the kinds and numbers the class armours use, small with 2 pieces, full with 4. UR and SUR have two.
- Protection (helmet to boots, toughness): SR and SSR as the class armours (cloth 2 6 5 2, middle 2 7 5 3, plate 3 8 6 3; 1, plate 2); SSSR and UR cloth 3 7 5 2 (2), SSSR middle 3 7 6 3 (2), SSSR plate 3 8 6 3 (2.5), UR middle 3 8 6 3 (2.5), UR plate 3 8 7 3 (3); SUR 3 7 6 3 (2.5), 3 8 6 3 (3), 4 8 7 3 (3.5, as the Bastion Plate). The seven older sets keep their numbers.
- Files: `gachaarmour/FollowerArmourRules` (table), `client/gacha/FollowerArmourModel`, `vfx/client/follower/FollowerWornData`; `tools/armour/followers/bake.py` writes `follower_worn/<card>.worn.gz`, the cloth pictures, icons, models, tags, texts and advancements. **Run it again after a follower's look is baked again** (`FollowerArmourTest` says so).
- The followers themselves are untouched: those without a set of their own keep the vanilla armour of their rank.
- Cost: no packets, no ticks of its own (the bonuses are looked up as before). Drawing: at most two draw calls more a piece; a wearer counts as one follower for the shared limits of 8 whole and 16 simpler a frame, beyond 48 blocks the largest faces only. Whole: at most 1,010 of the look's faces and 70 of cloth. 376 KB of files.
- Admins: `/classarmour give <player> <set|all|followers>`, `/gacha trust <player> <card> <0-99>`. Setting `followers.newArmour` (client).

| Rank | Set of | All four pieces |
|---|---|---|
| SR | Hearthguard Squire | 20 % less damage from the front |
| SR | Thornbow Scout | 25 % more arrow damage, 60 % less fall damage |
| SR | Dusk Acolyte | 30 % more healing, 25 % less damage from undead |
| SR | Ironvine Duelist | who hits you is poisoned for 3 s |
| SR | Sparkwright Apprentice | 25 % faster digging, gear mends itself |
| SR | Mistwalker Ranger | 15 % faster, sees in the dark |
| SR | Moonblade Dancer | 20 % faster attacks |
| SR | Stonehide Brute | 6 more armour, 30 % less knockback |
| SSR | Aurora Maid | a song: Speed and Strength for the team within 8 blocks |
| SSR | Cinder Sage | 1 % magicule back a second |
| SSR | Gale Lancer | 40 % higher jumps, 12 % chance to dodge |
| SSR | Emberwing Knight | 20 % more fire damage, no burning |
| SSR | Frostweaver | 20 % less magic damage taken |
| SSR | Sunpetal Cleric | 30 % more healing, 25 % less damage from undead |
| SSR | Ravenshot | critical hits do 25 % more |
| SSR | Granite Warden | 6 more armour, 30 % less knockback |
| SSR | Tempest Dancer | every third hit in a row does 50 % more |
| SSR | Runebound Scholar | skills cost 10 % less magicule |
| SSSR | Void Fletcher | 25 % more arrow damage, 60 % less fall damage |
| SSSR | War-Doll Seraph | 15 % less damage taken, 1 % health back every 3 s |
| SSSR | Clockwork Golem | 25 % faster digging, gear mends itself |
| SSSR | Abyss Harpooner | 25 % chance of one more plain drop, quieter sneaking |
| SSSR | Stormcaller Regent | 20 % more lightning damage |
| SSSR | Phoenix Vestal | 20 % more fire damage, no burning |
| SSSR | Obsidian Juggernaut | 20 % of the damage goes back, attacker weakened 4 s |
| SSSR | Shadow Ronin | first hit after 5 quiet seconds does 40 % more |
| SSSR | Starforge Artificer | 20 % more XP from kills |
| UR | Dawnbreaker Knight | 15 % less damage taken, 1 % health back every 3 s; 20 % less damage from the front |
| UR | Archmage of Embers | 20 % more fire damage, no burning; 20 % stronger magic |
| UR | Winterfang | 15 % faster, sees in the dark; who you hit does 10 % less damage for 4 s |
| UR | Dragonbane Templar | 6 more armour, 30 % less knockback; 20 % less magic damage taken |
| UR | Tempest Archon | 20 % more lightning damage; 1 % magicule back a second |
| UR | Verdant Oracle | 3 % health back every 3 s on grass, moss, leaves; 30 % more healing, 25 % less damage from undead |
| UR | Nightfall Huntress | 30 % more damage from behind; 25 % more arrow damage, 60 % less fall damage |
| UR | Titan of Ash | 6 more armour, 30 % less knockback; up to 40 % more damage at low health |
| UR | Celestial Lancer | every third hit in a row does 50 % more; 40 % higher jumps, 12 % chance to dodge |
| SUR | Crimson Sovereign | 20 % faster attacks; a kill gives back 15 % health, 5 % magicule |
| SUR | Eclipse Queen | 20 % more magic damage at night; who you hit does 10 % less damage for 4 s |
| SUR | Fenrir | up to 40 % more damage at low health; critical hits do 25 % more |
| SUR | Grace of the First Dawn | 30 % more healing, 25 % less damage from undead; 15 % less damage taken, 1 % health back every 3 s |
| SUR | Heavenpiercer | 25 % more arrow damage, 60 % less fall damage; first hit after 5 quiet seconds does 40 % more |
| SUR | Sovereign of Hollow Stars | 20 % more magic damage at night; 1 % magicule back a second |
| SUR | The Last Bulwark | 20 % less damage from the front; 6 more armour, 30 % less knockback |
| SUR | Primordial Dragon | 20 % stronger magic; 20 % less magic damage taken |
| SUR | Veil-Dancer Empress | 40 % higher jumps, 12 % chance to dodge; 30 % more damage from behind |
| SUR | World-Tree Guardian | 3 % health back every 3 s on grass, moss, leaves; 6 more armour, 30 % less knockback |

## Part 3: the Black Clover robes (owner, 2026-12-28)

**Built in 7.86.0.** Seventeen sets: the nine squads and eight people (Asta, Noelle, Vangeance, Nozel, Fuegoleon, Charlotte, Jack, Julius). Each has a recipe, icons, engravings, +15 % for its element (x1.5 with the full set) and one passive (table in the 7.86.0 changelog).
Setting `robes.squadLook` (client, `flatprops-client.toml`) off = the five older robes look as before. Admin: `/classarmour give <player> <robe|robes>`. Self-test `classarmour.robes`.
Cost: at most 45 boxes a wearer, no packet, nothing per tick beyond the set bonuses that were there. Armour stands show the 3D armour up to 32 blocks away (the same models as on a player, low detail beyond 12 blocks).

The first drawings (`docs/previews/armour/older_1.jpg`) were **rejected**: they had horns, wings and other headgear the robes in the series do not have. The owner's rules now:
- The robes look like the real ones: no horns on the hoods or anything like it. One for every squad, maybe also the ones the main characters wear, and maybe a way for players to make their own cloak.
- Only the Black Clover armours are redrawn. The other older armours keep their looks; check that they fit on players and armour stands and that nothing is oddly big.

Pictures, waiting for a yes: `docs/previews/armour/robes_squads.jpg` (nine squads), `docs/previews/armour/robes_heroes.jpg` (eight characters). Made by script with the skin kit (`tools/armour/older/robes.py`), not in Blender or Blockbench.

| Robe | What the wiki says (read through search results, the pages refuse automated visits) |
|---|---|
| [Black Bull](https://blackclover.fandom.com/wiki/Black_Bull) | black, gold trim, hood, gold button on the right, badge on the left |
| [Golden Dawn](https://blackclover.fandom.com/wiki/Klaus_Lunettes) | gold with a woven pattern, blue fur on the hood, blue cords to a gold button ([Vangeance](https://blackclover.fandom.com/wiki/William_Vangeance): red cords) |
| [Silver Eagle](https://blackclover.fandom.com/wiki/Silver_Eagle) | silver, white fur collar, feather hem; [Nozel](https://blackclover.fandom.com/wiki/Nozel_Silva): short fur mantle with long panels |
| [Crimson Lion](https://blackclover.fandom.com/wiki/Crimson_Lion) | red, split front, shoulder slits, scarf, badge on the back; [Fuegoleon](https://blackclover.fandom.com/wiki/Fuegoleon_Vermillion): gold work, ropes with purple stones |
| [Blue Rose](https://blackclover.fandom.com/wiki/Blue_Rose) | blue, hood, split front, gold rose button, badge on the back; [Charlotte](https://blackclover.fandom.com/wiki/Charlotte_Roselei): a darker fur collar, a larger rose pin |
| [Green Mantis](https://blackclover.fandom.com/wiki/Green_Mantis) | plain fern green, hood, badge on the left; [Jack](https://blackclover.fandom.com/wiki/Jack_the_Ripper): held by a chain, leather strands |
| [Coral Peacock](https://blackclover.fandom.com/wiki/Coral_Peacock) | pink, white fur hood, scalloped hem, black diamonds in front, three black eyespots behind |
| [Purple Orca](https://blackclover.fandom.com/wiki/Purple_Orca) | purple, two pointed ends, yellow lining, silver diamond brooch, badge on the left |
| [Aqua Deer](https://blackclover.fandom.com/wiki/Aqua_Deer) | aqua fur, rounded collar, diamond pendant, badge on the left |
| [Asta](https://blackclover.fandom.com/wiki/Asta), [Noelle](https://blackclover.fandom.com/wiki/Noelle_Silva), [Julius](https://blackclover.fandom.com/wiki/Julius_Novachrono) | over the left shoulder on a red cord; a turquoise cord; long red robe with white fur, necklace and medals |

Our own: the plain clothes under the robes and how the badges are simplified. No picture of a squad robe was at hand (the owner's Spade pack shows only Dante, Zenon and Vanica).
Silver Eagle, Crimson Lion and Aqua Deer have no hood, so their head piece would draw nothing.

### The other six (owner: "Start on the other Black Clover armours", 2026-12-28; built in 7.88.0, owner: "Do both")

Before and after: `docs/previews/armour/kingdoms.jpg`. Made by script (`tools/armour/older/kingdoms.py`), not in Blender or Blockbench. Put into the mod by `tools/armour/build_robes.py`; icons of before in `docs/owner/art/robe_icons_v1`; new recipes, one advancement (`squads/robe_kingdoms`). Cost: at most about 45 boxes a whole set, no packet, no tick work.

| Armour | Drawn from |
|---|---|
| Spade War Coat | the owner's reference pictures of Dante and Zenon: navy fur coat, white fur mantle with the spade behind ([Zenon](https://blackclover.fandom.com/wiki/Zenon_Zogratis)), brown jacket, two belts, Dante's crown |
| Diamond Mage Coat | the owner's pictures of the Shining Generals: long black fur coat with gems at the edges, white suit, knee plates, stud belt; headband with diamonds after [Ragus](https://blackclover.fandom.com/wiki/Ragus); blue gems and black arms after [Mars](https://blackclover.fandom.com/wiki/Mars) |
| Heart Kingdom Uniform | [Potrof](https://blackclover.fandom.com/wiki/Potrof): dark green shirt and trousers, light green tunic, brown belt and wristbands with hearts, necklace, black fur collar, wide green hat. The boots are our own |
| Devil-bound Coat | [Nacht](https://blackclover.fandom.com/wiki/Nacht_Faust): dark jacket, high collar, four blue belts, greyish hooded cloak. No horns (he only has them while he uses a devil's power) |
| Magic Knight Robe, Junior and Senior | OUR OWN: in the series the ranks have no robe, everybody wears the squad's ([Magic Knights](https://blackclover.fandom.com/wiki/Magic_Knights)). The common cut of the squad robes in the colours these two had, a four-leaf clover, one star or three |

Wiki texts read through search results. Lucifero: see below. Seen while drawing: the boot cuffs of Julius' robe (7.86.0) show a little through the sides of the robe; to fix with these.

## Part 4: cloaks players make themselves (owner, 2026-12-28; PICTURES ONLY, not built before the owner's yes)
Pictures: `docs/previews/cloaks/screen_1.jpg`, `screen_2.jpg` (the screen), `samples.jpg` (six designs). Made by `tools/cloak_ui/screen.py` and `tools/armour/older/cloak.py`.
- **The block:** a Cloak Table. Pick a cut (6), a pattern (4), a collar (5), a clasp (5), four colours out of the 16 dyes, and draw a badge of 8 x 8 stitches (or start from one of 8). Pay wool, string and dye.
- **How it is kept:** the design is a few small numbers on the item (four choices, four colours, a 64-bit badge), so nothing is uploaded and it looks the same for every player, on stands and on mobs. The server checks every number and takes the cost.
- **Still the owner's to decide:** what a cloak gives. Proposal: looks only, worn over the chest armour you have, so nobody has to give up a set bonus.
- **Cost to run:** no ticks; one small packet a cloak sewn; at most 70 boxes a wearer; each design's picture is made once and the 64 used last are kept.

### Lucifero (owner: "Start on Lucifero's armour while that builds", 2026-12-28; built in 7.88.0, owner: "Build with wings")

Before and after: `docs/previews/armour/lucifero.jpg`. Made by script (`tools/armour/older/lucifero.py`), not in Blender or Blockbench. Cost: about 65 boxes a whole set, no packet, no tick work.

- Drawn from the owner's own reference picture of him (manga) and the English wiki's text (read through search): pale skin with dark creases that burst from the chest, pointed shoulders and elbows, four ringed horns, long white hair, pointed ears, black nails, a torn black waistcloth, four bat wings.
- Helmet: horns, hair, ears (the face stays free). Chest: skin, spikes, wings. Leggings: the torn cloth. Boots: feet with black nails.
- Left out: the third eye and the thicker horns, which he only has in his stronger form.
- The wings are folded; the version without them is still in the script. In the game: `docs/previews/ingame/kingdoms_armour.jpg`. Seen there: while walking, the arm that swings back passes through a wing for a moment.
- What players saw before was not the painted purple suit but a made-up outfit of the worn-model library; the library leaves this set alone now.
