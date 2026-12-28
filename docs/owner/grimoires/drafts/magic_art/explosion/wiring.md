# Explosion Magic: wiring

Files: ExplosionSpells.java, rows.txt, models.py (Blender), assets/anime_multiverse/paint_figures/explosion_*.txt (8), tex/magic_kit_draft.png (their colours; goes into the KIT slot).

## Figures (all baked in Blender)
bomb (cluster_bomb), keg (chain_detonation), charge (delayed_charge), shell (megaton_crater), drop (carpet_blast), canister (flash_bang), plate (blast_ward), clod (thrown ground, several hits).

## Needs code (rows.txt covers what it can)
- burst_shot, heat_sphere: the Tensura entities send no shape. The drawing is an extra cast of fixed timing: it stops at blocks but not at creatures, and the entity's own render stays. To do it properly: send a shape from the bolt with its hit.
- grand_explosion, cluster_bomb: the cast keeps flying to its full range when the bolt hits early; end the cast on hit.
- blast_ward: the melee backblast sends nothing, so it has no look.
- Noted, not checked in a game: FlowDraw seems to lift a worn art burst one extra block (head height).

## Sources
Wiki: no copy in .github/wiki; blackclover.fandom.com/wiki/Explosion_Magic not fetched (HTTP 402); a web search showed no Explosion Magic user or spell. The pages are the mod's own (docs/magic/basic_grimoires.md, docs/magic/pages15_batch1.md, "original"); looks follow their descriptions, the server code and ExplosionFlow.java.

## Not happy with
- burst_shot, heat_sphere, cluster_bomb casts shrink with distance when seen straight from behind; only their rings show past the body.
- Fireballs are facet balls up close (same lumps as the approved ExplosionFlow).
- powder_burst is the darkest and reads as black grit more than as blasts after the first half second; it is also the closest to the face budget (2248 of 2300).
- shockwave_ring from the caster is mostly the cracks and flying blocks once the air wall has passed.
- cluster_bomb hit is low and small; seen from straight behind at 9 blocks the caster's body hides much of it.
- Only seen in the offline film: no first person, motion or game check.
