# Shadow Magic wiring (ShadowSpells, art name `shadow`, book `book_shadow`)

## To add

1. `ShadowSpells.java` -> `src/main/java/com/newuniverse/nusmp/vfx/client/flow/`
2. `assets/anime_multiverse/paint_figures/shadow_*.txt` (9 files)
3. `tex/magic_kit_draft.png`: the own solid sheet of these figures (278 of 512 rows used). `ShadowSpells.KIT` points at `magic_kit_draft`; if another magic ships a sheet of that name, rename one of them.
4. `MagicArts.ALL`: `Map.entry("shadow", ShadowSpells::new)`
5. `models.py` (the Blender source of the figures; keep with the other tool scripts). Its output is in `out/`.

## spell_arts.txt

```
@ shadow book_shadow
shadow_step SHADOW_POOL=zone*1.6
shadow_bind SHADOW_POOL=zone
shadow_realm SHADOW_POOL=zone
heavens_shadow_second_sight SHADOW_POOL=zone*3:60
unite_canis SHADOW_UNITE=front:600
unite_gallus SHADOW_UNITE=front:600
unite_canis_felis SHADOW_UNITE=front:600
unite_canis_equus SHADOW_UNITE=front:300
shadow_travel SHADOW_POOL=front
unite_gallus_call SHADOW_UNITE=burst*2 SHADOW_POOL=zone*1.6
dark_hunting_ground SHADOW_POOL=zone DARKFX_ZONE=hide SHADOW_UNITE=hide
atonement_monument SHADOW_POOL=zone:80 DARKFX_BURST=burst*0.4 SHADOW_UNITE=hide
grasping_hands SHADOW_POOL=zone
doppelganger SHADOW_POOL=cast:24
shadow_eruption SHADOW_POOL=zone:36
shadow_double MIRROR_PANE=front:40
endless_night DARKFX_ZONE=zone
shadow_prison SHADOW_POOL=zone:100
walpurgis_night SHADOW_UNITE=hide +zone*8:100
```

## Per spell

The `MAGIC_CIRCLE` of the cast (and the second one a field sends) is left as it is. r = radius times the grimoire size. "pos" = the caster's feet.

| id | sent today (shape, from -> to, ticks, power, colour, delay) | takes its place / hidden | more the server would need | source |
|---|---|---|---|---|
| shadow_step | SHADOW_POOL pos -> pos+1, 30, 1.4; SHADOW_POOL dest -> dest+1, 30, 1.4 | both: zone "arms rise, curl over, drag down" | nothing | blackclover.fandom "Dark Garden Invitation" (search text); ja: 暗い園の誘い |
| shadow_bind | SHADOW_POOL aim -> aim+1, 70, 3.5*size | zone: little shadow Nachts run in and pile on | nothing | blackclover.fandom "Kids' Playground" (search text) |
| shadow_realm | SHADOW_POOL pos -> pos+1, 100, 5*size | zone: living floor, ragged crest, eyes | nothing | original (mod spell) |
| heavens_shadow_second_sight | SHADOW_POOL pos -> pos+1, 30, 2 | zone at *3, 60 ticks: great eye and eyes on stalks | nothing | ja: 天影千里眼 (comic-rashinban summary) |
| unite_canis | SHADOW_UNITE worn, pos -> pos+1, 600, size | front: Gimodelo mask rears up (0-46), then two hounds circle | nothing | blackclover.fandom "Gimodelo" / Union (search text) |
| unite_gallus | SHADOW_UNITE worn, 600, size | front: Walgner mask, wings on his back, falling feathers | **client: body-yaw turn (below)** | blackclover.fandom "Walgner" (search text) |
| unite_canis_felis | SHADOW_UNITE worn, 600, 1.3*size | front: dog and cat masks, one hound, a cat tail | **client: body-yaw turn** (the tail) | "Plumede" (search text); the pairing is the mod's |
| unite_canis_equus | SHADOW_UNITE worn (empower), 300, 1 | front: dog and horse masks, two shields, hoof marks | **client: body-yaw turn** (the shields) | "Slotos" shields (search text); the pairing is the mod's |
| shadow_travel | SHADOW_POOL pos -> pos+1, 30, 1.4; same at dest | both front: a shadow doorway stands up and falls | nothing | ja: 影の回廊 |
| unite_gallus_call, 1st call | SHADOW_UNITE worn, pos -> pos+1.4, 24, 1.6; SHADOW_POOL on each foe, stun ticks (min 10), 0.7 | burst*2 (reach 8): the rooster crows, jagged rings; zone*1.6: rooster foot grips each foe | nothing | "Walgner" rooster call (search text) |
| unite_gallus_call, 2nd call | SHADOW_POOL on the target, root ticks, 1.1 | zone*1.6: the same foot, larger | nothing | same |
| dark_hunting_ground | SHADOW_POOL pos -> pos+0.2, 120, 8*size; DARKFX_ZONE 120, 0.8r; SHADOW_UNITE pos+1 -> pos+3, 40, 1.6 (not worn) | zone: wall of shadow, pack, eyes; the other two hidden | nothing | ja: 暗獄の狩り場 |
| atonement_monument | SHADOW_POOL on up to 4 foes, 60, 1.1; DARKFX_BURST pos -> pos+1, 30, 6*size; SHADOW_UNITE pos+1 -> pos+3, 50, 1.8 | zone 80 (as long as the hold): two tombs meet round the foe; burst*0.4: shadows race out, grave stones; UNITE hidden | nothing | ja: 贖罪の碑; blackclover.fandom "Monument of Atonement" (search text) |
| grasping_hands | SHADOW_POOL at target, pos -> pos+1, control ticks (up to 60), ~1.5 | zone: two great hands close on him | nothing | original |
| doppelganger | SHADOW_POOL oldpos+1 -> dest+1, 12, 1 | cast, 24 ticks: a streak, two shadow Nachts cut from both sides | nothing | original |
| shadow_eruption | SHADOW_POOL pos -> pos+1, 24, 4.5*size | zone 36: a forest of hands bursts up | nothing | original |
| shadow_double | MIRROR_PANE pos+1 -> pos+look+1, 30, 1 | front 40: a second Nacht walks off and melts | a real decoy entity, if it should fool players | original |
| endless_night | MAGIC_CIRCLE 100; DARKFX_ZONE aim -> aim+1, 100, 6 | zone: a lid of night with stars over a black floor | nothing | original |
| shadow_prison | SHADOW_POOL aim -> aim+1, 24, 5 | zone 100 (as long as the slow): square bars, bands, stakes | nothing | original |
| walpurgis_night | MAGIC_CIRCLE 100; SHADOW_UNITE at pos every 10 ticks, 16 ticks, 8/3 | the repeats hidden; one following zone, radius 8, 100 ticks: four devils, the ground beats | nothing | original (mod spell) |

## Client change wanted for the unions

A `+` or `front` effect keeps the facing of the cast. The wings (Gallus), tail (Felis) and shields (Equus) should turn with the wearer. In `FlowDraw.trio`, next to the `GODS_GAME` line, for an art zone of the pages `unite_gallus`, `unite_canis_felis`, `unite_canis_equus` that follows a living entity, use
`turn = -body yaw (radians) - PI/2` (from `VfxInstance.followYaw(ctx)`) in place of the yaw in the seed. +x of the drawing is "forward". Without it they keep looking the way he looked when he united.

## Sheet notes

- `unite_gallus_call burst`: in the game this burst's middle is 2 blocks over the feet (worn +1, on ground +1); the film puts it 1 over the ground, so its floor, pool and rings are under the grass in the picture. Checked with a copy of the film that lifts it by 2.
- `UniteAbilities.tick` (the Canis pack spikes) sends outside a cast, so those small pools keep their old look.
- The canon unions `unite_equus`, `unite_felis` are not mapped: they already have worn models (`DevilOverlay`).

## Cost

Client only; no new packets except one per Walpurgis cast (the `+zone`), which hides 10. Faces per drawing 363 to 2292 (cap 2300); the ones sent several at once are under 1300 (step 1185, travel 533, call mark 363, monument foe 953, hands 851).

## Added: shadow_needles, shadow_slip, umbral_shroud, veil_of_night

No new model or texture (MAN figure and the class's own flat shapes). Rows (also in `rows.txt`):

```
shadow_needles THREAD_LINE=cast MAGIC_CIRCLE_EXPLOSION=burst*3
shadow_slip SHADOW_UNITE=cast:24
umbral_shroud SHADOW_UNITE=front:34
veil_of_night DARKFX_BURST=cast:26
```

Needs code: nothing required. Wanted: (1) veil_of_night is drawn 7 blocks long (the cone at grimoire size 1); the drawing follows the sent end point. (2) umbral_shroud keeps the facing of the cast (same body-yaw note as the unions).
Sources: all four original (`docs/magic/pages15_batch5.md`).
Not happy with: the needles that have landed far out are still partly hidden behind the caster from straight behind (they sit on the look line); doppelganger and shadow_bind stay small from the cast spot because their figures are person-sized at 8 to 10 blocks; seen only in the film tool (no game, no movement, no first person).

Later fixes (second pass): needles arc high with a wider great needle and four orbiting splinters and a ring at the start; slip has bigger fins, petals, splash and six standing needles at the arrival; Walgner's call is now one great orange rooster foot that stamps down with red claws; grasping hands and the doppelganger cut are larger. `rows.txt` holds all 23 pages of the class (rows.sh: 0 bad).
