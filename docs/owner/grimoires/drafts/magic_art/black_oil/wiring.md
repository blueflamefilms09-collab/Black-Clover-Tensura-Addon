# Black Oil (BlackOilSpells)

rows.txt is the table. 15 pages drawn; ultimate_blackoil is not (another system).

## Figures and pictures
black_oil_ fist, hand, candle, arm, block, stone, skull, bone, heart, mana, heat (models.py, Blender): assets/.../paint_figures/black_oil_*.txt, all painted on tex/magic_kit_draft.png (merge into the shared kit). Effects use MagicMesh pictures only.

## Needs code
- oil_soaked_arms: the buff lasts 600 ticks, the effect sent 30: worn oily arms (and drips on hits) for the whole buff.
- oil_soaked_arms: the arms follow the caster but not the body's turn.
- curse_filled_nails: the 100 tick curse has no effect on the target (wisps that follow it; the reading icons following it).
- oil_strike / spray / slick: an oil sheen on soaked entities (today nothing shows who Ignite Oil will set off).
- ultimate_blackoil, spirit pages: not touched.

## Sources
.github/wiki/black_oil_magic.txt; English fandom "Nathan Agrippa", "Curse Candle Ritual Disk", "Curse-Filled Nails" (search summaries only, pages answered 402). oil_spray, tar_chains, oil_geyser are original (docs/magic/pages15_batch2.md); the rest drawn from the mod's description and code.

## Not happy with
- From behind, flat pools (sticky tar, oil slide) read small and the hits sit partly behind the caster.
- Big pools show their rings of colour as fairly smooth bands; the sea is wide and calm more than violent.
- Ignite fire still shows some round lumps close up.
- The nails cast is small from behind (5 block reach).
