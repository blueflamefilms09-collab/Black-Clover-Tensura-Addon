# Ash Magic (AshSpells)

rows.txt holds the effect mapping. Sheet: ash.sheet. Every page of the list is drawn (19 pages; ultimate_ash left out).

## Figures and pictures
- Figures (own, models.py, spell_lib, custom ramps ash / soot / ember): ash_moth (101 faces), ash_guard (163), ash_mine (91).
- tex/magic_kit_draft.png is their sheet. No other pictures used.

## Needs code
- cursed_ash: the moth cage should follow the target (ASH_FX3 is sent at the spot, not on the entity).
- ash_absorbing_formation (curse page): the streams should follow caster and foe; today each pulse is a new line.
- revelation_of_the_cowardly: the trap spring sends the same ASH_FX3 as the cast, so it draws the eye and seals again; a second shape would let a spring look like a spring.
- ash_soldiers: the server's own ASH_1 props stand where the drawn soldiers rise; hide the props or the risen figures for that time.
- ash_snare_trap, counter_trap_magic, pitfall_trap, mine_trap: the armed drawing stays for its full time after it has sprung; it should be ended when the trap fires.
- ash_shroud: the shroud effect lasts 180 ticks but is sent for 26; the :180 row keeps it, but it should end early if the effect is removed.
- ash_sentinels: MAGIC_CIRCLE and the ASH_FX3 pulses are hidden; the added zone has to follow the caster for 105 ticks.

## Sources
- English wiki page "Ash Magic" (blackclover.fandom.com) could not be fetched (HTTP 402). Japanese search returned no usable spell list.
- Search summaries (sportskeeda, prydwen): Zora's Trap Magic with ash, rune traps, a counter trap that swallows and returns spells.
- Repo docs/attributes/ash_rebuild.md: Ash Absorbing Formation (cursed ash streams that drain mana), Magic Warding Ash (a tree of ash).
- Repo docs/magic/pages15_batch5.md: ash_lash, ash_step, smothering_ash, ash_barricade, cinder_rain, smoldering_ground, ash_sentinels, ash_storm are original; pitfall_trap and mine_trap follow the Japanese wiki summaries.

## Not happy with
- ash_lash from straight behind reads as a short jointed bar before the crack; it is clear only from the side.
- ash_barricade from its end is a plain grey post; the wall look is on its broad faces.
- ash_soldiers, ash_snare_trap, mine_trap armed, pitfall_trap armed are small at 10 blocks (they are floor traps or person-sized).
- ash_storm arms still read more as sweeping bands than as dust.
- cinder_rain and ash_bullets fly at the server's 1.8 blocks a tick, so the heads are seen only briefly from behind.
