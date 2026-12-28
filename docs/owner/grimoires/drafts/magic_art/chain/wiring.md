# Chain Magic wiring
Class `ChainSpells` (needs `entry("chain", ChainSpells::new)` in MagicArts.ALL and `@ chain book_chain` plus rows.txt in spell_arts.txt). Sheet of sizes: chain.sheet.

## Figures and pictures
- Figures modelled in Blender (models.py, build.sh), in assets/anime_multiverse/paint_figures/: chain_spear, chain_arrow, chain_kunai, chain_viper (jaw joint), chain_sting, chain_ball, chain_grapple, chain_hook, chain_fist.
- Their colour sheet is tex/magic_kit_draft.png (uses the top 94 rows). If other folders ship their own kit sheet, the sheets have to be merged or renamed.
- Everything else is FlowSolids chain links and the MagicMesh pictures. No Blockbench models.

## Cost (worst case, per drawing)
Largest: kunai_chains cast 2215 faces (drawn once per volley, `!`), aegis 2115, cage 2043, formation 1974. Repeated parts stay under 1200 (viper cast 425, kunai hit 785, reckoning cast 515 / hit 960). No new entities or packets; no allocations while drawing.

## Needs code
- kunai_chains: the drawing is one fan of five on the first bolt's line. With no target that first line is the edge of the fan (server could send the middle direction first); with several targets the others get hits but no chain of their own (server could send an index).
- chain_armament: the chained fists hang beside the body; to sit on the arms they must follow the player's body yaw and arm pose.
- iron_chain_formation: zone stands where the target stood at cast; if it is moved, the coil should follow the entity.
- chain_hook_throw: the trail packet is always 38 blocks although the bolt stops at its first hit (send the trail length on impact, or shorten). The same holds for chain_strike's chain when the bolt meets a wall.
- chain_whip: no per-target effect is sent, so dragged foes get no chain on them.

## Sources
- Repo copy of the English wiki: .github/wiki/chain_magic.txt, spell_magic_binding_iron_chain_formation.txt; docs/owner/grimoires/CHAIN_STUDY.md (wiki pages Chain_Magic, Magic_Binding_Iron_Chain_Formation, Dance_of_the_Pitless_Viper, Scorpio_Chain, Heavy_Chain).
- scorpio_chain, pitless_viper, heavy_chain, iron_chain_formation follow those pages. The other eleven are drawn from the mod's description and code (original designs).
- Two web searches (Revchi Salik, Zarick) added no spell mechanics. Japanese pages were not read.

## Not happy with
- Casts are small in the later frames from straight behind (the chain runs away along the view): worst for scorpio, heavy (after the ball lands), grapple.
- Links now turn about bright steel, black iron and rust, and the figures carry rust patches (models.py).
- kunai_chains cast reads as a knot of heavy links from behind; the blades show well only from the side.
- chain_reckoning covers 12 blocks with 15 chains, so it looks sparse for the daily spell.
- chain_aegis and chain_whirl chains pass close under the third person camera.
- Nothing was seen in the real client: motion, sway, first person and the real placement by FlowDraw (frontburst included) are unchecked.
