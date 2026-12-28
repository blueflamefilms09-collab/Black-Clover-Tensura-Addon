# Steel Magic: wiring
Class SteelSpells (art name `steel`, book `book_steel`), 19 of 20 pages. Left: ultimate_steel (drawn by another system).
`python3 -I tools/magic_art/take.py <repo> <this folder> steel=book_steel` puts it in (class, figures, picture, MagicArts.ALL, the rows below).

## Rows (also in rows.txt)
```
@ steel book_steel
steel_shot STEEL_FX1=cast
returning_lance STEEL_FX1=cast
obsidian_shot +cast@28:24
steel_spikes STEEL_FX1=cast
iron_maiden STEEL_FX3=front
klaus_piercing_lance STEEL_FX1=cast WEAPON_CONSTRUCTS=hide MAGIC_CIRCLE_EXPLOSION=burst
klaus_castle_wall STEEL_FX2=zone
klaus_spiral_lance STEEL_FX1=cast WEAPON_CONSTRUCTS=hide WIND_GALE=hide EARTH_SPIKES=burst MAGIC_CIRCLE_EXPLOSION=hide
klaus_thunder_arrow STEEL_FX1=cast LIGHTNING_SPEAR=hide FX_LIGHTNING_ARC=hide LIGHTNINGFX_BURST=burst*1.6
steel_needle STEEL_FX1=cast
steel_strike STEEL_FX1=cast
lance_vault STEEL_FX2=front +cast@8:16
steel_chariot STEEL_FX1=cast
steel_coffin STEEL_FX3=front
restraining_steel STEEL_FX2=zone
steel_plating STEEL_FX2=hide +zone:60
lance_downpour STEEL_FX2=zone
steel_blade_storm STEEL_FX1=cast
thousand_lances STEEL_FX1=cast
```
rows.txt was checked with test/RowsCheck.java (the checks of MagicArtsTest): 19 rows, every asked part draws, the most is 1998 faces.

## What each row replaces (what the server sends today; ticks, power as sent)
| page | sends today | drawn as | hidden | source |
|---|---|---|---|---|
| steel_shot | 3x THREAD_LINE (STEEL_FX1) eye -> 24, 8 t, 0.6; impact MAGIC_CIRCLE_EXPLOSION .3 (kept) | cast | - | SteelBook |
| returning_lance | STEEL_FX1 eye -> 16, 10 t, 1.4; then end -> caster eye, 10 t | cast (both) | - | SteelBook |
| obsidian_shot | Tensura projectile (speed 1.8) and castCircle only | +cast 24 t | - | SteelBook / TensuraShots |
| steel_spikes | STEEL_FX1 feet -> 12, 18 t, 1.2 | cast (ground at the origin) | - | SteelBook |
| iron_maiden | STEEL_FX3 at the target's feet, control ticks <= 60, 1 | front | - | SteelBook (original) |
| klaus_piercing_lance | WEAPON_CONSTRUCTS 12 t; STEEL_FX1 -> 29, 12 t, 1.5; MAGIC_CIRCLE_EXPLOSION at the end, .8 | cast, burst | WEAPON_CONSTRUCTS | wiki (Steel Magic) |
| klaus_castle_wall | STEEL_FX2 at the caster, 140 t, r 4.5 | zone | - | wiki: Steel Castle's Armored Wall |
| klaus_spiral_lance | WEAPON_CONSTRUCTS; STEEL_FX1 -> 22, 14 t, 2; WIND_GALE; end EARTH_SPIKES 20 t 1.2 and MAGIC_CIRCLE_EXPLOSION | cast, burst | WEAPON_CONSTRUCTS, WIND_GALE, MAGIC_CIRCLE_EXPLOSION | wiki (Steel Magic) |
| klaus_thunder_arrow | LIGHTNING_SPEAR; STEEL_FX1 -> 40, 14 t, 1.2; FX_LIGHTNING_ARC and LIGHTNINGFX_BURST at the end, 20 t | cast, burst | LIGHTNING_SPEAR, FX_LIGHTNING_ARC | wiki (compound spell Divine Thunder Arrow) |
| steel_needle | STEEL_FX1 eye -> 16, 18 t, 1.2 | cast | - | original (name from a game guide) |
| steel_strike | STEEL_FX1 eye -> 3.5, 14 t, .875 | cast | - | original (name from a game guide) |
| lance_vault | 16 t after the cast: STEEL_FX2 at the landing, 40 t, r 4.2; MAGIC_CIRCLE_EXPLOSION (kept) | front, +cast 16 t for the take-off | - | original |
| steel_chariot | STEEL_FX1 feet+1 -> destination+1, 12 t, 1 | cast | - | original |
| steel_coffin | STEEL_FX3 at the target's feet, <= 60 t | front | - | original |
| restraining_steel | STEEL_FX2 at the aim, 60 t, r 4 (and the quiet MAGIC_CIRCLE, kept: the cast circle is the same shape) | zone | - | original |
| steel_plating | STEEL_FX2 where the caster stood, 60 t | +zone 60 t that follows the caster | STEEL_FX2 | original |
| lance_downpour | STEEL_FX2 at the aim, 60 t, r 5 (quiet MAGIC_CIRCLE kept) | zone | - | original |
| steel_blade_storm | STEEL_FX1 eye -> 9, 14 t, 2.25 | cast | - | original |
| thousand_lances | 5x STEEL_FX1 eye -> target or 20 ahead, 14 t, .6; hits MAGIC_CIRCLE_EXPLOSION (kept) | cast | - | original |

## Figures and pictures
Blender, through spell_lib (models.py, "forge" steel paint of its own): steel_lance, piercer, returner, drill, gear, ball, barrel, wall, gate, tower, fist, chariot, lid, shell, fang, bar, plate, arrow, bow, dart, pin.
One sheet, tex/magic_kit_draft.png. No own picture. Nothing made in Blockbench.

## Needs code (nothing is required for the rows to work)
- iron_maiden / steel_coffin: power is always 1; send the target's width as power so a big foe fits inside.
- klaus_castle_wall: the shot-swallowing follows the caster every 5 t, the wall stays where it was cast.
- returning_lance: the way home is not marked, so the drawing stops 4.6 blocks short of the far end both ways (never enters the caster's eyes).
- obsidian_shot: the added cast flies its full 28 blocks to the first wall; it does not stop on a creature the ball hits.
- thousand_lances: with no target all five casts have the same length, so their lances start in the same places.

## Sources
English wiki pages blocked (HTTP 402/403); only search summaries were readable: blackclover.fandom.com/wiki/Steel_Magic, /wiki/Steel_Castle%27s_Armored_Wall, /wiki/Compound_Magic,
anibase.net/en/character/lN3nD/Klaus-Lunettes, deltiasgaming.com/how-powerful-is-klaus-in-black-clover. A Japanese search gave nothing on the spells. Exact canon looks were not seen.

## Not happy with
- Straight shots (shot, needle, thunder arrow after it leaves) are small or hidden from right behind once far away: only flashes, rings and trails tell them.
- steel_strike: the fist reads as a blocky machine arm more than a hand. obsidian_shot from behind reads as a block of iron.
- steel_spikes: flat shading, the plainest of the set. lance_downpour's sky wheels read as dark discs.
- steel_coffin is hidden behind a caster who stands in line with the target.
- Not seen in a game: first person, motion, the pitch of casts when looking up or down, several players.
