# Half-Cold Half-Hot and Phosphor: design pack

For the Claude chat that builds the mod **Multiverse of Anime** (NeoForge 1.21.1, addon for Tensura Reincarnated).
Made 2026-12-24. This is a **design**: no mod code is inside, and nothing in the repo was changed.

## What it is

One skill that makes a player into endgame Shoto Todoroki. Right side ice, left side fire. Unique skill `half_cold_half_hot`, evolving into the Ultimate `phosphor` (Lord class). The heart of it is **body heat**: too much of one side slows and hurts you and shows on your arm, the other side heals it, and staying near the middle rewards you.

## Read in this order

1. `design/SPEC.md`: how everything works (controls, heat, passives, 13 abilities, screen, server cost, admin, advancements)
2. `design/BALANCE.md`: all numbers. The owner said yes to **start** with them; they change after testing
3. `design/QUESTIONS.md`: what the owner decided. **All questions are answered, nothing is open**
4. `design/INTERACTIONS.csv`: how it meets other powers
5. `design/SHOTO_LORE.md` and `design/EVIDENCE.csv`: the story facts with links
6. `pictures/approved/`: how it should look

## Pictures the owner said yes to

| File | Shows |
|---|---|
| `1_icons.gif`, `3_icons_fire_both.gif`, `4_icons_passives.gif` | all 24 icons |
| `icons/*_strip.png` | the icons ready for the game: 32 x 512, 16 frames, 90 ms each |
| `2_body_damage.gif` | frostbite and burns on the player |
| `5_*.gif` | ice moves |
| `6_*.gif` | fire moves |
| `7_*.gif` | moves with both sides, and Phosphor |
| `8_split_screen.gif`, `8_split_phosphor.gif`, `8_hud.gif` | the skill's screen and the small heat bar |

The 3D pictures show shape, colour and movement. In the game the ice uses Minecraft's own ice textures.
**About the screen:** the owner said yes to this calmer version for now and may restyle it later. Keep its look apart from its logic.

## The owner's rules for this skill

- Actives, true passives **and** toggle passives (normal toggle button), and its own advancements.
- **No new keybind.** The skill's first ability opens its screen, like the Shinso System. The screen shows what you have, what is locked and what it needs, and turns toggle passives on and off.
- **Stealing is off for now**, as a server setting that can be turned on later.
- **No new blocks.** Only Minecraft's own ice blocks, textures, particles and freezing (SPEC 6b).
- Real ice blocks only for Ice Path and Ice Wall. They melt and everything comes back exactly as it was.
- A superhero power, not magic: no magic circles, no runes. Nothing flat on the ground, nothing hiding the player.
- Light heat penalty that never kills. Everyone can have the skill.
- Endeavor's and Dabi's own moves are kept for their own skills, except **Hell Spider**, which stays here because Shoto uses it too.

## What I chose myself (say no if it is wrong)

- The name of the Ultimate, the heat zones, the Rebound bonus, all passives, when each move opens, and all numbers.
- Two arm looks are the owner's wish, not story: black frostbitten fingers and a burnt-crisp hand.
- Frost sits on the right in Phosphor. The wiki writes left; right fits the ice side.

## What was checked

- 72 story facts were found again on the wiki pages by a script; 5 rows are marked as guesses (`design/EVIDENCE.csv`).
- Every icon really moves (measured), and sample frames of every picture were looked at by eye.
- The drawing scripts for the icons, the body and the screen were run again from this zip.

## What was NOT checked

- **Nothing was tested in the game.** No code exists yet.
- Balance, damage and server cost are worked out on paper, not measured.
- Sounds and exact move times: not found, marked as guesses.
- The Japanese wiki and the databooks were not opened.
- Rows marked GUESS in `INTERACTIONS.csv` need a look at the mod's code: Shishou copying, claim mods, Last Embers.

## Tools (Python 3 with Pillow and numpy; Windows fonts; Blender 5.2 for the 3D)

Run them inside `tools/`:

- `python icons.py out check.png`, also `icons_b.py`, `icons_c.py`, `body_damage.py`
- `python split_screen.py <minecraft 1.21.1 client jar> out [folder with 48 rendered frames]`: reads the letters from your own Minecraft; no game file is in this zip
- `blender -b --factory-startup -P fx3d.py -- phosphor frames 48`, then `python fx_gif.py frames out 7 phosphor`. Render one move at a time, or the PC can run out of memory

## Reference pictures

37 study pictures are in a second zip, `Half_Cold_Half_Hot_refs_study_only.zip` (59 MB). Their source links are in `refs_study_only/SOURCES.csv`. **Study only: never put them in the repo or the mod.**
