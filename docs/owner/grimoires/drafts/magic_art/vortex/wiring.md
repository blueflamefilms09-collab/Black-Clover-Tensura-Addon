# Vortex Magic wiring

Class `VortexSpells` (15 pages). Rows are in `rows.txt`. Skipped: `ultimate_vortex` (drawn by another system).

## Figures and pictures
- `vortex_debris` (models.py, made with Blender, 6 joints: grass, dirt, cobble, log, leaves, plank; `vortex_debris.txt` plus `tex/magic_kit_draft.png`, the last sheet of MagicMesh NAMES).
  Used by: whirlpool, great vortex, core, centrifuge, undertow, maelstrom ring, spiral gale. Everything else is nets and ribbons drawn in code.

- The kit sheet (tex/magic_kit_draft.png) now also holds the pixel foam at rows 64..127 (water_tiles.py, run by models.py); it must travel with the class.

## Needs code
- attribute_domain: hide the VORTEX_1 funnel prop's own model (the drawing replaces it). The drawing walks +0.3 blocks a tick like the prop, but cannot know a longer life from high EP (up to 240 ticks against 160), and passes through walls as the prop does.
- maelstrom_core: hide the VORTEX_1 core prop's own model; same 160 tick limit. The drawn heart sits at y 2.4 over the aimed ground spot, the pull centre about 1.7.
- maelstrom_core / attribute_domain: the prop's own VORTEX_FX3 sends (start, end) are hidden only if the row's `hide` also covers helper sends; if it does not, key them off at the prop.
- attribute_guard: VORTEX_FX3 hidden for the page also hides the small flash where the mantle sweeps a projectile (VortexBook.mantle). Keep that send visible if the hide is per shape rather than per cast.
- vortex_maelstrom_ring: the zone is drawn once for 80 ticks (first VORTEX_FX2 only); its pulse ring is timed every 10 ticks like the field.

## Sources
- Vortex Magic (users, whirlwinds): blackclover.fandom.com "Vortex Magic", read as search summaries only (page blocked, HTTP 402). The only canon spell found there, Area Helix, belongs to the Storm book, not this list.
- All 15 pages here are the mod's own names: drawn from the page code, `docs/attributes/vortex_rebuild.md` and `docs/magic/pages15_batch3.md`. No wiki page was found for them (Japanese search found nothing either).

## Not happy with
- Fast bolts (Vortex Shot, Eddy Bolt) read well at launch but are small from behind once 15+ blocks out.
- Hits from straight behind are partly hidden by the caster's own body in the preview; they read from any angle off the line.
- Whirlpool Snare from straight behind hides behind the caster for the same reason.
- Water bodies are still vertex colour; the pixel foam strips (crest/rim) carry the texture. Far off they read as speckle.
- Nothing seen in a game: movement, first person and several casts at once are untested.
