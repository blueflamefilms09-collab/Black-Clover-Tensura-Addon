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
