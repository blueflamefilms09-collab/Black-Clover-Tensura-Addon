# Light and Moonlight Magic (class LightSpells). The table of effects is rows.txt.

Files: `LightSpells.java`, `assets/anime_multiverse/paint_figures/light_{sword,arrow,imperial,step,monarch}.txt` (from `models.py`), `tex/magic_kit_draft.png`.
Not drawn: photon_lance, radiant_flare, radiant_ward, dawn_beam, protecting_light, karna_moon_trap, ultimate_light.

## Needs code
- Hide the server props (LIGHT_JA: sword, cross, column, heal orb, whip, beam, arrow, lamp orb, monarch, gloria); they still show under the new drawings.
- divine_punishment: move the zone with the marked foe until tick 14.
- arrows_of_judgment: the drawing places 20 arrows; the server drops 12 to 20 (pass n or fix it at 20).
- karna_gibbous_ray: end the cast where the bolt really hits.
- heaven_splitting_flash, avior_lamp, karna_crescent_cut, karna_lunatic_crisis: the row's cast has a fixed length and the aim of tick 0; send the server's own end point instead.
- Damage comes before the drawing hits (karna_crescent_cut 5 t, quintet_sword_of_judgment 7 t): delay it.

## Sources
Black Clover wiki search summaries (Lamp of Avior, Bright Judgment Whip, Arrows of Judgment, Crescent Cut, Imperial Swords), `.github/wiki/spell_elemental_quintet.txt`,
`docs/magic/pages15_batch5.md`, the repo's spell descriptions; the rest is our own drawing.

## Not happy with
- Light Speed: the last figure stands where the caster arrives, so in first person he is inside it for a few ticks.
- From straight behind, the hits of judgment and the monarch's blow are hidden by the caster.
