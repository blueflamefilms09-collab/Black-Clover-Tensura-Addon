# Curse Magic drawings (CurseSpells, book_curse)

## Files
- `CurseSpells.java` (19 pages; `ultimate_curse` is left to the other system), `curse.sheet`, `rows.txt`.
- Figures (Blender, `models.py`, all on `tex/magic_kit_draft.png`): curse_badger, curse_lizard, curse_doll, curse_house, curse_bull, curse_hand, curse_heart, curse_cat, curse_effigy, curse_pin,
  curse_needle, curse_imp, curse_mask, curse_die, curse_meat, curse_fly, curse_skull (`assets/anime_multiverse/paint_figures/`).
- Own picture: `tex/magic_own_draft.png`, four signs painted by `mark.py` (the hex mark, a script ring, a cursed eye, a whispering mouth).

## Needs code
- aufwachen_dachs: the badger runs to where its prey stood at the cast; it does not turn with a prey that moves.
- sekke_poison_lizard: one lizard that follows its target needs a followed effect; it is drawn from the short stretches the server sends.
- withering_hex, sekke_poison_lizard, ash_absorbing_formation, curse_workers_neighbor, effigy_curse: threads, dolls and bites stay where they were sent and do not follow a moving target.
- ultra_giant_bull: the bull runs straight along the caster's look from the cast; it does not climb a block or stop at a wall as the server's bull does.
- curse_epidemic: the spread at a death is sent outside the cast and keeps the old look; the field is drawn at most 14 blocks (the art size limit), the curse reaches 16.

## Sources
- `.github/wiki/curse_magic.txt`, `spell_aufwachen_dachs.txt`, `spell_sekke_poison_lizard.txt`, `spell_ash_absorbing_formation.txt`, `spell_ultra_giant_bull.txt`.
- Joyful Destructive Ash, Curse-Worker's Neighbor, Dwelling of the Poison Cloud: English wiki search summaries (the fandom page itself could not be fetched); the Japanese search found nothing more.
- hex_needle, wasting_touch, jinx, plague_wind, effigy_curse, hex_swarm, rotting_ground, curse_strike, withering_hex, hex_aegis, cursed_step, curse_epidemic: the mod's own, drawn from the code
  (`docs/magic/pages15_batch5.md` for the appended seven).

## Not happy with / not seen
- Nothing was seen in the game, and no first-person view was rendered.
- From straight behind, the body hides part of: the crawling lizard, the needle (its thread and side stitches show), a badger once it is near its prey, a single hex imp.
- The bull (rebuilt as a bull: hump, lowered head, sweeping horns) runs 20 blocks ahead; from behind the caster mostly its rump, roof and cannons show, the head only from the side or front.
