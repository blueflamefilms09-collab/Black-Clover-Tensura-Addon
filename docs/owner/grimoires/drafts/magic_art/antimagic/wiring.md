# Anti-Magic wiring (class AntiMagicSpells, sheet antimagic.sheet)

**Hook it up with data.** `VfxSpawn` already tags a page's sends from `spell_arts.txt`, so add `"antimagic" -> new AntiMagicSpells()` to `MagicArts.ALL` and append:

```
@ antimagic book_anti_magic
demon_slayer_slash ANTI_MAGIC_SLASH=cast
black_divider ANTI_MAGIC_SLASH=cast
black_meteorite ANTI_MAGIC_SLASH=cast
black_hurricane ANTI_MAGIC_SLASH=hide
bull_thrust ANTI_MAGIC_SLASH=cast
infinite_slash ANTI_MAGIC_SLASH=cast
infinite_slash_equinox ANTI_MAGIC_SLASH=cast
dispelling_thrust ANTI_MAGIC_SLASH=cast
black_sweep ANTI_MAGIC_SLASH=cast
black_guard ANTI_MAGIC_SLASH=cast
causality_break ANTI_MAGIC_SLASH=cast
black_slash_barrage ANTI_MAGIC_SLASH=cast MAGIC_CIRCLE_EXPLOSION=burst
dweller_flight ANTI_MAGIC_SLASH=cast
magic_negating_barrier NIHILITY_ZONE=zone*2.94
```

**Assets.** Copy `assets/anime_multiverse/paint_figures/antimagic_*.txt` (made by `models.py`). The two textures are in draft slots: give `tex/magic_own_draft.png`
(made by `paint_own.py`) and `tex/magic_kit_draft.png` real names, append both to `MagicMesh.NAMES`, and point `RAG` and `KIT` in the class at them
(today `NAMES.length - 2` and `- 1`).

Every send is colour 0xFF2A0A30, no delay. `MAGIC_CIRCLE` (following the caster, p+1, 24 t) stays as it is. No damage or timing changes.

| id | sent today (shape, from -> to, ticks, power) | my part takes; hide | server must send additionally | source |
|---|---|---|---|---|
| demon_slayer_slash (Black Slash) | ANTI_MAGIC_SLASH eye -> eye+19.2, 12, 1.3 (bolt cuts and hits); no circle | cast | nothing | Black Clover (Asta attack round-ups, see below) |
| black_divider | circle 1; ANTI_MAGIC_SLASH eye -> eye+9, 18, 2.4; reach 9, hit at once | cast | nothing | Black Clover |
| black_meteorite | ANTI_MAGIC_SLASH from+1 -> dest+1, 16, 1.8 (teleport at cast, hit r 3.5) | cast | nothing | Black Clover |
| black_hurricane | circle 1; zone 40 t every 5 t; each pulse ANTI_MAGIC_SLASH p+1 -> p+1+(cos,0,sin), 10, 1.5 (8 sends) | zone = one new send; hide the 8 pulse sends | one FOLLOWING send at cast, p -> p+1, 40 t, power 4, with an explicit seed `SpellLooks.tag(COUNT + SpellArts.now(), ZONE + EXTRA, random)` | Black Clover |
| black_form (Black Asta) | SPIRIT_AURA, ANTI_MAGIC_SLASH | not drawn: worn form, the Demon Mode armour is its model; no row, keeps its look | nothing | - |
| bull_thrust | ANTI_MAGIC_SLASH from+1 -> dest+1, 14, 1.4 (teleport up to 14) | cast | nothing | Black Clover: Bull Thrust |
| infinite_slash | circle 1.2; ANTI_MAGIC_SLASH eye -> eye+24, 20, 1.6 (width 1.6) | cast | nothing | Black Clover: Demon-Slasher |
| infinite_slash_equinox | circle 1.2; ANTI_MAGIC_SLASH eye -> eye+48, 20, 2.5 (width 2.5) | cast | nothing | Black Clover: Demon-Slasher |
| dispelling_thrust | circle .6; ANTI_MAGIC_SLASH eye -> eye+3.5*size, 14, r/4 | cast | nothing | original (pages15 batch 5) |
| black_sweep | circle .6; ANTI_MAGIC_SLASH eye -> eye+5*size, 14, r/4 | cast | nothing | original (pages15 batch 5) |
| black_guard | circle .8; ANTI_MAGIC_SLASH eye -> eye+2, 16, 1.2 (cuts projectiles 4.5) | cast | nothing | original (pages15 batch 5) |
| causality_break | circle .9; ANTI_MAGIC_SLASH eye -> eye+6, 16, 1.4 | cast | nothing | pages15 batch 5 notes (Demon-Destroyer) |
| black_slash_barrage | circle .9; 5 x ANTI_MAGIC_SLASH eye -> eye+20 (or the homing target), 14, .6; on bolt end MAGIC_CIRCLE_EXPLOSION at -> at+1, 20, .35 | cast = each slash; burst = each impact | nothing | original (pages15 batch 5) |
| dweller_flight | circle .6; ANTI_MAGIC_SLASH from+1 -> dest+1, 12, 1.0 (teleport up to 12) | cast | nothing | pages15 batch 5 notes (Demon-Dweller) |
| magic_negating_barrier | circle 1; zone 80 t (projectiles r 5); NIHILITY_ZONE p -> p+1, 80, 1.7 | zone (*2.94 = radius 5) | optional: make that send following, the sweep follows him | pages15 batch 5 notes (Demon-Destroyer) |

**Not drawn:** black_form (above), spirit_channeling, spirit_dive, ultimate_* (other systems).

**Cost (faces per drawing, film tool):** 142 to 1032; volley parts 198 cast and 142 burst, times 5. Packets: one new small one (hurricane, per cast).

**Teleport pages** (meteorite, bull, flight): the server moves the caster to `to` at once, so the flight part of the drawing is for onlookers; the arrival is built to leave his sight free.

**Sources.** Public round-ups found by search: sportskeeda (Asta's attacks ranked; chapter 316 Demon-Slasher), cbr (Demon-Destroyer), comicbook (Bull Thrust). The English
and Japanese wiki technique pages could not be fetched, so the looks of the canon pages rest on these and on general knowledge of the anime.
