# Dark Magic, the other pages: wiring

## How to switch it on (no new packets, no page code)
1. Copy `DarkTwoSpells.java` to `src/main/java/com/newuniverse/nusmp/vfx/client/flow/`.
2. Copy the five `assets/anime_multiverse/paint_figures/dark2_*.txt` (Blender, `models.py`) into the mod's resources. Their texture is `tex/magic_kit_draft.png`: ship it as `textures/particle/magic_kit_dark2.png`, APPEND `"magic_kit_dark2"` to `MagicMesh.NAMES`, and set `DarkTwoSpells.KIT` to that index (the draft says `NAMES.length - 1`, right only in the preview).
3. `MagicArts.ALL`: add `Map.entry("dark2", new DarkTwoSpells())`. It is a second drawing set for the same book, next to `"dark"`.
4. Append to `assets/anime_multiverse/spell_arts.txt`:

```
@ dark2 book_dark
shadow_embrace DARKFX_ZONE=zone
dark_cloaked_afterimage DARK_IAI=cast
umbral_lance DARK_THRUST=cast DARKFX_BURST=burst
gloom_cloak DARKFX_CAST=burst
void_snare DARK_BLACK_HOLE=cast
dark_cloaked_crossing_slash DARK_SLASH_WILD=cast
midnight_wave DARK_SLASH_AVIDYA=cast
devouring_shade DARK_BLACK_HOLE=cast
crescent_barrage DARK_SLASH_BLADE=cast! MAGIC_CIRCLE_EXPLOSION=hide
abyssal_pit DARKFX_ZONE=zone
eclipse_fall DARK_BLACK_MOON=zone*3
```
`MAGIC_CIRCLE` (castCircle) is left as it is.

## Per spell
| id | server sends today (shape, from->to, ticks, power, colour, delay) | drawing | server would need | source |
|---|---|---|---|---|
| shadow_embrace | DARKFX_ZONE follows caster at feet, 80, 7 x size, book colour, at once; drain/slow every 10, damage every 20 | zone: void pool, seven great arms rising from the rim and clenching every 20 ticks | nothing | mod's own page (docs/magic/basic_grimoires.md) |
| dark_cloaked_afterimage | DARK_IAI from+1 -> dest+1, 12, 1, at once (teleport + damage) | cast: three blocky swordsman afterimages along the cut, razor line, cross cut at the end | nothing | original (docs/magic/pages15_batch5.md) |
| umbral_lance | DARK_THRUST eye -> eye+38.4, 24, 0.9 x size; bolt 1.6/tick; on hit DARKFX_BURST at the bolt, 20, 0.6 x size | cast: barbed lance with four splinters and a torn wake; burst: lance planted through the target, shadow thorns and slowing coils | the trail is sent at full length, so the drawn lance flies on past an early hit: send it as long as the flight, or stop it on impact | original (batch5) |
| gloom_cloak | DARKFX_CAST follows caster (from = feet, to = +1), 200, 1, at once | burst (worn): ragged cloak, high collar, streaks round the shins | nothing | original (batch5) |
| void_snare | DARK_BLACK_HOLE eye -> target centre, control ticks (60 or less), 1; slow + small hit at once | cast: corded bead, two barbed hoops, small black hole strung to four hooked stakes | follow the target if it is moved while held (it cannot walk: slow 10) | original (batch5) |
| dark_cloaked_crossing_slash | DARK_SLASH_WILD eye -> eye+5 x size, 14, 1.25; damage at once | cast: four crossed razor cuts over the cone, then one great X | nothing | original (batch5) |
| midnight_wave | DARK_SLASH_AVIDYA eye -> eye+14, 18, 1.2; damage + knockback at once | cast: breaking wave of night with a lit curl, claw foam and stars | nothing; it is drawn along the look line, so it tilts when the caster looks up or down (a flat from->to would keep it on the ground) | original (batch5) |
| devouring_shade | DARK_BLACK_HOLE eye -> eye+6, 14, 1.5; strip + leech at once | cast: shadow runs out, rears as a horned maw facing the caster, swallows magic, bites, sends it back | nothing; same tilt remark as midnight_wave | original (batch5) |
| crescent_barrage | 5 x DARK_SLASH_BLADE eye -> homed target (or a fan point), 14, 0.6, same tick; bolts 1.8/tick | cast (each send): five spinning sickles fanning out and closing on the mark, standing in it, long cuts | with one target the five sends are identical and lie on each other (looks as one, costs five): nothing: the row `cast!` draws one | original (batch5) |
| abyssal_pit | DARKFX_ZONE at aim, +1, 80, 5 (sent once) + quarter-colour magic circle; slow every 10 | zone: the ground opens into a block shaft, rubble and tongues pulled down | nothing | original (batch5) |
| eclipse_fall | DARK_BLACK_MOON at aim, +1, 24, 2 (= r/3); damage + darkness at once | zone (x3 = radius 6): cube moon with corona falls (5 ticks), dome, black disc with fire rim, blocks thrown | damage lands 5 ticks before the moon does: delay the hit 5 ticks if wanted (a damage-timing change, not done) | original (batch5) |

## Cost
Looks only, no packets added. Faces per drawing (preview): 412 to 1,027; crescent_barrage 820, sent five times by the server, one drawn (row `cast!`). No allocation while drawing.

## Second pass
Made bigger / readable from behind: umbral_lance (great four-bladed head, flies high), void_snare, midnight_wave (taller, wider, water walls along the lane), crescent_barrage. Rows are in `rows.txt` (11); crescent_barrage has `!` because the drawing already shows all five sickles.
Not happy with: the lance and the wave are small from behind once far (30+ blocks and 14 blocks); seen only in the film tool (no game, movement or first person).
