# Dark Magic wiring

## How to switch it on (no new packets, no page code)
1. Copy `DarkSpells.java` to `src/main/java/com/newuniverse/nusmp/vfx/client/flow/`.
2. Copy `assets/anime_multiverse/paint_figures/dark_katana.txt` and `dark_sheath.txt` (Blender, `models.py`) into the mod's resources. Their texture is `tex/magic_kit_draft.png`: ship it as `textures/particle/magic_kit_dark.png`, APPEND `"magic_kit_dark"` to `MagicMesh.NAMES`, and set `DarkSpells.KIT` to that index. (The draft says `NAMES.length - 1`, which is only right for the preview: in the game it would read another magic's sheet. If other magics' drafts are merged, give each its own sheet or repack them into one and re-bake the UVs.)
3. `MagicArts.ALL`: add `Map.entry("dark", new DarkSpells())`.
4. Append to `assets/anime_multiverse/spell_arts.txt` (the rows below; `HIDE` hides a second effect of the same spell):

```
@ dark book_dark
avidya_slash DARKFX_CAST=cast
black_hole DARKFX_ZONE=zone
dimension_slash DARKFX_CAST=cast DARKFX_BURST=burst
death_thrust DARKFX_CAST=cast DARKFX_BURST=burst
black_blade DARKFX_BURST=burst
avidya_wild_slash DARKFX_CAST=cast
black_moon DARKFX_ZONE=zone
iai_slash DARKFX_CAST=cast DARKFX_BURST=burst
dimension_slash_equinox DARKFX_CAST=cast DARKFX_BURST=burst
dark_cloak DARKFX_BURST=burst
black_hole_collapse DARKFX_ZONE=zone DARKFX_BURST=burst
black_star DARK_BLACK_HOLE=zone*7.5 DARKFX_BURST=burst
deep_black_blade DARK_SLASH_BLADE=cast DARK_SLASH_AVIDYA=hide
black_crescent_moon DARK_SLASH_AVIDYA=cast DARK_SLASH_DIMENSION=hide DARK_BLACK_MOON=burst
black_cocoon DARKFX_ZONE=zone
dusk DARKFX_BURST=burst
avidya_blunt_strike DARK_SLASH_AVIDYA=cast
black_blade_shadow_strike DARK_SLASH_BLADE=cast
```
`MAGIC_CIRCLE` (castCircle) is left as it is.

## Per spell
| id | server sends today (shape, from->to, ticks, power, delay) | drawing / old effects to hide | server would need | source |
|---|---|---|---|---|
| avidya_slash | DARKFX_CAST eye->eye+16.8, 14, 0.9; prop crescent (speed 1.2, life 14) | cast replaces DARKFX_CAST | hide the prop crescent while flowing | BC wiki: Dark Magic (search summary) |
| black_hole | DARKFX_ZONE aim(12), 60, 5; prop hole at +1 (1.5) | zone replaces it | hide the prop hole (would sit inside the new sphere) | BC wiki: Dark Magic |
| dimension_slash | DARKFX_CAST eye->eye+18, 20, 1.5; DARKFX_BURST end, 24, 1.2; prop crescent (2.2) | cast + burst | hide the prop crescent | BC wiki: Dark Cloaked Dimension Slash |
| death_thrust | DARKFX_CAST eye->eye+8 (14 under moon), 20, 0.9 (1.4); DARKFX_BURST end, 24, 0.72 (1.12) | cast + burst | nothing | comicbook.com article on the Death Thrust; search summaries |
| black_blade | DARKFX_BURST p+1, 22, 0.7; prop blade 600 ticks | burst; keep the prop (shows the buff) | nothing | BC wiki: Dark Cloaked Black Blade |
| avidya_wild_slash | 6x DARKFX_CAST eye->+14.4, 12, 0.72, every 3 ticks; 6 prop crescents | cast (each send) | hide the prop crescents | BC wiki: Dark Magic |
| black_moon | DARKFX_ZONE follows p, 200, 9; prop moon at +7.5 (2.6) | zone | hide the prop moon (two moons otherwise) | BC wiki: Dark Magic (ch. 245) |
| iai_slash | DARKFX_CAST from+1->dest+1, 14, 1.3; DARKFX_BURST dest+1, 22, 0.8 | cast + burst | nothing | BC wiki: Dark Magic |
| dimension_slash_equinox | DARKFX_CAST eye->+48, 20, 2.4; DARKFX_BURST end, 24, 1.92; 3 prop crescents -6/0/+6 deg | cast (draws the three) + burst | hide the 3 prop crescents | BC wiki: Dimension Slash (ch. 211), Japanese search summaries |
| dark_cloak | DARKFX_BURST p+1, 22, 0.9 | burst | a following send if the flames should stay on a moving caster | original |
| black_hole_collapse | DARKFX_ZONE aim(16), 76, 8*size; prop hole (2.8); DARKFX_BURST c+1, 30, 2.0 at tick 72 | zone + burst | hide the prop hole | original |
| black_star | DARK_BLACK_HOLE c->c+1, 24, 0.6*size; DARKFX_BURST c->c+1, 20, 0.8*size | zone (the row's *7.5 sends the true 4.5*size pull radius) + burst | nothing | BC wiki: Ichika Yami (ch. 343) |
| deep_black_blade | DARK_SLASH_BLADE eye-0.4->eye+5, 40, 1.2; DARK_SLASH_AVIDYA eye->+4, 16, 0.8 | cast; hide the second | nothing | mod's reading (name only) |
| black_crescent_moon | DARK_SLASH_AVIDYA eye->+22, 20, 3; DARK_SLASH_DIMENSION eye->+22, 20, 2.2; DARK_BLACK_MOON end, 30, 2.4 | cast + burst; hide DIMENSION | nothing | mod's reading (no wiki page found) |
| black_cocoon | DARKFX_ZONE at p (not following), 60, 1.4; MAGIC_CIRCLE | zone | send it following, or the egg stays behind when the caster walks | name on the BC wiki, no description; look is original |
| dusk | DARKFX_BURST p->p+1, 30, 2.0 | burst | nothing | name on the BC wiki, no description; look is original |
| avidya_blunt_strike | DARK_SLASH_AVIDYA eye->+3.5, 14, 0.875 (cone) | cast | nothing | repo docs/magic/pages15_batch5.md (mod's reading) |
| black_blade_shadow_strike | DARK_SLASH_BLADE from+1->dest+1, 12, 1 (damage at once) | cast | nothing | repo docs/magic/pages15_batch5.md (mod's reading) |

Old layers that stop drawing for tagged effects (nothing to do, `FlowDraw.redrawn`): DarkFxLayer/DarkFlow, DarkMagicLayer, DarkSlashLayer.
With `visual.flowingMagic` off every old look is back.

## Second pass
Made bigger / readable from behind: black_hole, dimension_slash (cast and hit), death_thrust (cast and hit), iai_slash cast, black_star (both), dimension_slash_equinox cast (jagged horizon instead of a smooth lens), deep_black_blade, avidya_blunt_strike (slanted swing). Rows are in `rows.txt` (18, rows.sh 0 bad).
Not happy with: far hits (14+ blocks) stay small from behind because of distance; seen only in the film tool (no game, movement or first person).
