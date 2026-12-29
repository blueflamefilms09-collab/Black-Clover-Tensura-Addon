# Mineral Magic wiring

Class HqMineral (the earlier draft's drawings, reworked). Rows in rows.txt. Picture: tex/magic_kit_draft.png: the earlier figure paint and tiles
pulled from six rainbow colours into one family (blue-teal crystal on dull ore), as the research card asks. Figures (paint_figures, built earlier with Blender): talos, titan, fist, blade, three knives, geode.

The book sends EARTHFAM_BURST both for the stones at the caster's feet and for blows and growths: burst() tells them apart by strength.
New this round: ultimate_mineral (veins over the field 0..170, eruption at 170, one 8-tick darkening); the titan suit, the fist and the geode keep the caster's own view clearer.
Not looked at again: the source list and the older notes below.

## Needs code
- The lance prop's own hit bursts and the spire/garden prop's break bursts are sent from prop ticks: they keep the old look.
- The spire pulse is a `+zone` of 300 ticks: it goes on if the spire is broken early, and stops early if the spire lives longer. Better: tag the prop's pulse.
- Recasting while old spires stand: their removal burst falls inside the cast, so a birth drawing shows once at the old spot.
- Titan and Nemean armour follow the caster but keep the yaw of the cast; a follow-body-yaw option would turn them with him.
- Thrown drawings fly to the end of their range: a hit nearer than that does not cut them short (the hit burst still plays at the right place).
- Talos Doll: in grass or snow the burst anchor lifts one block, so the doll would float.
- Mars's character flourish (CRYSTAL_FX1, EARTHFAM_BURST) is sent after the cast and keeps its old look on top.

## Sources
Repo: docs/magic/character_spells_rest.md, docs/magic/character_spells/mars.json, docs/magic/pages15_batch4.md, lang page texts, server code. No wiki copy in .github/wiki.
Online (search summaries only; fandom answered 402 and anibase 403, so no page was read in full): Black Clover Fandom (Mars, Mineral Magic, Nemean Armor, Laevateinn),
anibase.net Mars, TV Tropes Diamond Kingdom, ja.namu.wiki, renote.jp, netabare-comic.com, battle-one.com, manga-tantei.com.
The colours of his minerals are not described in any of them: the palette is my own.

## Not happy with
- Ore Shard Shot and Geode Burst shrink fast seen from straight behind after about 8 ticks.
- Attribute Cut and Mineral Assault run straight away from the caster, so from behind the near pieces cover the far ones.
- Laevateinn's swing crosses the first-person view for a couple of ticks.
- Attribute Domain's short crystal armour is not drawn (only the resonance and rings).
- The geode covers the middle of the caster's view for its first ticks. Movement and feel cannot be judged from stills.
