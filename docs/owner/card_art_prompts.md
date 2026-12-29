# Card art prompts: the creatures that still have no model (for ChatGPT / an image model)

Why: the grimoire has 48 cards whose creature has no model in the mod yet. The pack's `creature_designer.py` builds a blocky model from a design; to build the missing ones later I need a clear picture of each monster. Give ChatGPT (or any image model) the **master prompt** once, then one **creature line** at a time, and send the pictures back (a folder named `card_art/<id>.png`). Keep the file names exactly as the ids below.

## Master prompt (paste first)
> You are drawing creature designs for a Minecraft-style anime card game (the cards are summoned by a book). Make each creature as a **turnaround sheet on one plain flat light-grey background**: the same creature seen from the **front, the side (facing right) and the back**, in one row, same scale, nothing else in the picture. Style: **chunky, low-detail "blocky pixel-art" cartoon**, bold dark outline, 4 to 6 flat colours with one light and one dark shade each, readable at 64 pixels, no gradients, no text, no frame, no shadow on the ground. The creature must be **simple enough to build out of 10 to 40 boxes**: big head, short limbs, clear silhouette, one signature feature (a horn, a glow, a big tail, a crest) that makes it recognisable. Keep it **cute-to-cool, never realistic and never gory**. Size reads by rank: Rank H/G = tiny, F/E = small, D/C = medium, B/A = large, S = huge and ornate. Add small glowing parts (eyes, runes, gems) in one bright colour and say what colour you used under the picture. After each picture write one line: "Colours: ..., glow: ...".

## Creature lines (one per message after the master prompt)
Use: `Draw: <Name>, a Rank <R> <type> creature: <look>.`

| id | Draw this |
|---|---|
| `denka` | Draw: Denka, a Rank H insect creature: grasshopper. |
| `hopper` | Draw: Hopper, a Rank G insect creature: hopping insect (wiki) or bullfrog (fan article). |
| `sucker` | Draw: Sucker, a Rank F insect creature: blood-sucking bug. |
| `pion` | Draw: Pion, a Rank C insect creature: scorpion. |
| `mousey` | Draw: Mousey, a Rank H beast creature: mouse. |
| `moley` | Draw: Moley, a Rank G beast creature: mole. |
| `pochi` | Draw: Pochi, a Rank F beast creature: dog. |
| `tama` | Draw: Tama, a Rank E beast creature: sabre-toothed cat. |
| `teddy` | Draw: Teddy, a Rank D beast creature: bear. |
| `bacon` | Draw: Bacon, a Rank C beast creature: boar. |
| `kokko` | Draw: Kokko (hen), a Rank H bird creature: white hen, red comb. |
| `chappy` | Draw: Chappy, a Rank G bird creature: parrot. |
| `poppo` | Draw: Poppo, a Rank F bird creature: pigeon. |
| `horo` | Draw: Horo, a Rank D bird creature: owl. |
| `fran` | Draw: Fran, a Rank C bird creature: cassowary. |
| `kinton` | Draw: Kinton, a Rank G grass creature: chestnut. |
| `appo` | Draw: Appo, a Rank F grass creature: apple. |
| `mametaro` | Draw: Mametaro, a Rank E grass creature: edamame bean. |
| `tater` | Draw: Tater, a Rank D grass creature: potato. |
| `peachy` | Draw: Peachy, a Rank B grass creature: peach. |
| `marusu` | Draw: Marusu, a Rank H stone creature: (no look in the pack: describe it from its name and type). |
| `sando` | Draw: Sando, a Rank G stone creature: (no look in the pack: describe it from its name and type). |
| `neba` | Draw: Neba, a Rank F stone creature: sludge with hands and a face. |
| `wally` | Draw: Wally, a Rank E stone creature: living dirt wall. |
| `bron` | Draw: Bron, a Rank D stone creature: bronze statue. |
| `steely` | Draw: Steely, a Rank C stone creature: empty plate armour. |
| `amaebi` | Draw: Amaebi, a Rank H fish creature: krill. |
| `kanikama` | Draw: Kanikama, a Rank G fish creature: crab. |
| `kabayaki` | Draw: Kabayaki, a Rank F fish creature: catfish, 30 cm. |
| `shrimp_e` | Draw: Shrimp E, a Rank E fish creature: (no look in the pack: describe it from its name and type). |
| `belly` | Draw: Belly, a Rank D fish creature: salmon. |
| `obahiko` | Draw: Obahiko, a Rank H spirit creature: small ghost. |
| `deku_doll` | Draw: Deku Doll, a Rank G spirit creature: (no look in the pack: describe it from its name and type). |
| `jack` | Draw: Jack, a Rank F spirit creature: pumpkin lantern. |
| `dogu` | Draw: Dogu, a Rank E spirit creature: clay figure, 30 cm. |
| `matsuhime` | Draw: Matsuhime, a Rank D spirit creature: Japanese doll. |
| `maria` | Draw: Maria, a Rank C spirit creature: porcelain doll. |
| `dragon_h` | Draw: Dragon of Rank H, a Rank H dragon creature: not found. |
| `kanahebi` | Draw: Kanahebi, a Rank G dragon creature: lizard. |
| `melon` | Draw: Melon, a Rank F dragon creature: chameleon. |
| `upa` | Draw: Upa, a Rank E dragon creature: giant salamander. |
| `kodon` | Draw: Kodon, a Rank C dragon creature: basilisk. |
| `ring_d` | Draw: Ring D, a Rank D angel creature: (no look in the pack: describe it from its name and type). |
| `armor_c` | Draw: Armor C, a Rank C angel creature: (no look in the pack: describe it from its name and type). |
| `weapon_b` | Draw: Weapon B, a Rank B angel creature: (no look in the pack: describe it from its name and type). |
| `gaisei` | Draw: Gaisei, a Rank A angel creature: (no look in the pack: describe it from its name and type). |
| `haori` | Draw: Haori, a Rank B god creature: (no look in the pack: describe it from its name and type). |
| `hagun` | Draw: Hagun, a Rank C god creature: (no look in the pack: describe it from its name and type). |

## Notes for later
- Types: insect, beast, bird, grass, stone, fish, spirit, dragon, angel, god. A type's creatures should share a colour family so the grimoire pages read well.
- Anything marked "(no look in the pack...)" has no description in the owner's pack: the model should invent one from the name and say what it chose.
- When the pictures come back: put them in `docs/owner/card_art/` (not in the jar), and the next session builds each model with the creature designer, keeping the current look rules (glow mask, 4 animation clips).
- Reminder kept for the owner: **the creatures still have no sounds of their own**. Ask whether to add them.
