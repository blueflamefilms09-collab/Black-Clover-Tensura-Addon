# One For All: research and design pack

For the Claude chat that builds **Multiverse of Anime** (NeoForge 1.21.1, Tensura addon). Made 2026-12-23 to 2026-12-24.
This is a **plan with pictures**. There is no mod code in it, and the repo was not changed.

One skill that grows into full endgame Deku: raw power (Smash, Full Cowl) plus six quirks that open one after the other, then an evolved form with Top Gear, Overdrive and Deku Overlay.

## Read in this order
1. `design/SPEC.md`: the full design. Section 0 is what the owner chose.
2. `pictures/approved/`: how it must look. Every moving picture is a `.webp` (open it in a browser). `stills/` has 9 frames of each as one `.jpg`, if you cannot play them.
3. `design/BALANCE.md`: numbers, and what each part costs the server, with a lighter version.
4. `design/INTERACTIONS.csv`: how it meets other powers.
5. `design/QUESTIONS.md`: what is open, with a recommendation.
6. `design/LORE_FIXES.md`: corrections for `DEKU_LORE.md`.
7. `design/EVIDENCE.csv`, `research_notes.md`: facts with source, sure or guess.

`tools/` has the scripts that drew everything (Python with Pillow, Blender 5). The pictures of the story are in the second zip, `One_For_All_refs_study_only.zip`: to look at only, **never** in the repo or the mod.

## What the owner chose
- Unique skill that evolves into a God-class Ultimate, named **One For All: Plus Ultra**.
- Order: Blackwhip 10%, Float 25%, Danger Sense 40%, Smokescreen 55%, Fa Jin 70%, Gearshift 90%.
- One holder at a time, a server setting for everyone.
- Recoil hurts but never kills.
- The strength curve stays: about 1.2x, 2x, then 2.8x evolved.
- Until the Deku boss is built: a Strand of Hair, 1% from any boss, only while nobody holds the skill.
- Passing on from 100% mastery. You keep Last Embers: strength only, from 75% down to nothing.
- Every skill has actives, true passives and toggle passives (SPEC 4b) and its own advancements (SPEC 13).

## What the owner said no to: do not bring it back
- Hands on a lever or going up and down in front of the body. It looked wrong. Applies to every pose and icon.
- A drawn face for Danger Sense: it must be a real Minecraft player head.
- A Smash that looks like sound waves: it must look like something shatters.
- Fa Jin with strange leg movements: only a clear crouch, up and down, again and again.
- Gearshift as only one attack: it changes speed, the uppercut is its ultimate.
- Overdrive as only one combo.
- Nothing flat on the ground, no magic circles, no runes.

## Which picture shows what
| Picture | Shows |
|---|---|
| `icons/*_strip.png` | the final icons: 32 x 32, 16 frames under each other. Live states for Fa Jin, Gearshift and Last Embers |
| 1, 2, 3 | the icons enlarged, as they were shown. If one differs from `icons/`, the strip is right |
| 4 smash, blackwhip, float; 6; 7 | the basic moves, the other Smash moves, the uses of Blackwhip |
| 5 | Danger Sense |
| 8 | Last Embers |
| 9 gearshift | **Transmission**, the ultimate of Gearshift |
| 9 overdrive | the **Quintuple** combo |
| 9 smokescreen | Smokescreen |
| 10 (three) | the skill screen, the evolved screen, the small display |
| 11 gearshift_uses | normal Gearshift: yourself, a foe, arrows, a friend |
| 11 overdrive_combos | Flurry, Reel In, Pinball, Feint |
| 11 fa_jin, 11 deku_overlay | the final look of both |

SPEC.md names some pictures with `.gif`. In this zip they are `.webp`. After the owner's yes to the screen, one line on it was changed: Overdrive is "Sneak + hold", because plain hold already slows a foe.

## Checked
- The frames of every moving picture were looked at, not each single one.
- Damage in BALANCE.md was worked out by script from the formulas.
- Facts marked "sure" were read on the page or watched in the clip that is named.
- The mod files marked "read" in INTERACTIONS.csv, on `claude/lane-mha`.

## Not checked
- **Nothing was run in Minecraft.** No damage, speed, server load or key was tried in the game.
- The server cost is planned, not measured.
- No sounds were made. No picture exists for the combos Sky Break and Cold Smoke, for Jet Flight, Hidden Strike and Slowed Smoke as own scenes.
- One story detail (the Feint and Reel In chain, chapter 369) comes from a search summary only.
- The knees in the Fa Jin crouch need two-piece legs that the normal player model does not have.
