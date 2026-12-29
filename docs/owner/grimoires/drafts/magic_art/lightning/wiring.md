# Lightning: wiring (the rows are in rows.txt)

Class `LightningSpells`. Figures: `lightning_{god,bird,lance,drum,man}.txt` in assets/anime_multiverse/paint_figures, picture `tex/magic_kit_draft.png` (rebuilt by `models.py`, Blender).

## Needs code
- thunder_lance: do not spawn the LightningProps.lance entity model while the page draws its own lance (it doubles).
- thunderbird_cavalry: do not spawn the LightningProps.bird entity; the CAST effect ends at 14 blocks in 10 ticks while the bolt flies 39 in 26 (send start + dir*39, 26 ticks).
- pulsaranta: CAST duration = flight time (len/1.3) would match the homing bolt better.

## Pages without a drawing
thunder_boots, thunder_gods_gloves (worn gear), thunder_fiend, black_lightning_battle_fiend (armour look exists), ultimate_lightning (other system).

## Sources
rising_salim, thunderclap_crumbling_orb, keraunos, apocalypra_astrauza: Black Clover wiki (English). thunder_arrow: name from docs/magic/pages15_batch1.md. The rest original.

## Not happy with
- Bursts seen from straight behind at 8 blocks are still partly covered by the caster.
- static_aegis, volt_step unchanged; volt_step from behind reads only as two slanted strokes.
- Noticed: `LightningBook.chain` (static, line 53) is not referenced; the page uses `LightningArts::chain`.
