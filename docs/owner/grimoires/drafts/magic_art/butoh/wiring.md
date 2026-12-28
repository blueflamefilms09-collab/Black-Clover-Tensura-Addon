# ButohSpells: wiring notes

Effects per page: rows.txt. Class: ButohSpells.java. ultimate_butoh is not drawn (other system).

## Figures and pictures
Blender models (models.py, spell_lib): butoh_dancer, butoh_hand, butoh_sword, butoh_foot, butoh_metronome, butoh_pillar,
butoh_gate, butoh_god. Files: assets/anime_multiverse/paint_figures/butoh_*.txt. Picture: tex/magic_kit_draft.png.

## Needs code
- butoh_dance: ButohDance sends BUTOH_DANCE_RIPPLE each step and BUTOH_AFTERIMAGE on a dodge; map them to butoh_dance zone (ripple) and burst (dodge).
- butoh_dash_deflect: the parry BUTOH_FX3 comes from the projectile hit event, outside the cast; it has to carry this page's id to be drawn as the parry.
- butoh_trance_dance: the buff lasts 600 ticks, the effect sent lasts 200; send 600 (or resend) if the dancers should stay.
- butoh_crescendo: the MAGIC_CIRCLE stays where cast while the field follows the caster; rows.txt hides it and draws the field with the extra zone, which follows.

## Sources
- .github/wiki/butoh_magic.txt, .github/wiki/spell_sea_god_slash.txt (copies of English wiki pages; Sea God's Descent is only named).
- Search summaries of the Kiato pages (anibase.net, dotgg.gg): sword dance, two treasure swords, trance.
- Not fetched: blackclover.fandom.com/wiki/Butoh_Magic (HTTP 402).
- All other spells: the mod's own page text and code; the looks are our own.

## Not happy with
- butoh_strike, butoh_sea_god_slash: from behind, the far end of the flight is small (26 blocks); the hit drawing carries it.
- butoh_echo_step and the dodge after-image (burst of butoh_dance) are small from 8 to 10 blocks; echo_step is also dark there. butoh_ebb_step's after-image is bigger now but still modest at that range.
- butoh_mirror_step is still small straight behind the caster; its arched glass reads best from the side.
- butoh_undertow: the whirlpool is still low seen from 10 blocks behind, even with the crest round its rim.
- butoh_sea_god_descent: the second side picture shows only the ring (the god has risen out of view).
- Seen only in the preview harness, not in a game.
