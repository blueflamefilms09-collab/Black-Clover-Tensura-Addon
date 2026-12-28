# Demon Fire Magic (DemonFireSpells)

rows.txt holds the effect mapping. Sheet: demon_fire.sheet. All 15 pages of the list are drawn (ultimate_demonfire left out).

## Figures and pictures
- Blender figures (models.py, spell_lib): demon_fire_imp, _skull, _hand, _soul, _gate, _brand (paint_figures + tex/magic_kit_draft.png, rows from KIT).
- Shared pictures: LICK, FLAME, RIBBON, MOON, SPARK, SOFT, CRACK, GALAXY, SIGIL_ECLIPSE, SIGIL_VOID.

## Needs code
- Every demon burn sends DEMON_FIRE_FX3 (power .35) once a second from a later task; it must not replay a page's hit (soul_scorch, ignition_blast, demon_fire_apocalypse, soul_brand show a small flicker below a power limit; black_flame_bullets would replay the jaws: draw nothing below .38 or give the pulse its own shape).
- inferno_gate needs `front` and cinder_rebirth `frontburst` (turned to the caster's look).
- Following zones (flame_body, black_flame_veil) do not turn with the caster.
- demon_fire_strike pierces: targets passed through get no hit effect.
- hellfire_wave: server hits 16 blocks (4 x 4), its description says 12.

## Sources
- .github/wiki/demon_fire_magic.txt (English wiki copy; description only, no spell pages).
- Web search summaries of blackclover.fandom.com (pages not fetched): Nahamah burns anything, turns the body to fire; flame bullets, wings and arm of fire.
- docs/design/devil_pack/magic_nahamah.json; docs/magic/pages15_batch1.md (cinder_lash, soul_brand, inferno_gate are the mod's own).
- The other spells: the mod's descriptions and code. Japanese pages not searched.

## Not happy with
- From 10+ blocks behind, hellfire_wave, the hits of soul_scorch and black_flame_bullets, and flame_step's footprints read small (their real size).
- The violet rim is bright by day; the family reads more purple than black from far.
- cinder_lash is the plainest shape; its spade tip is hard to see from behind.
- Big flat horns (pillar, wave) still look smoother than the Minecraft figures.
