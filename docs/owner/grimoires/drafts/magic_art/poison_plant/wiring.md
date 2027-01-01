# Poison Plant Magic drawings

Class `PoisonPlantSpells` (15 pages; `ultimate_poisonplant` is drawn elsewhere). Rows: `rows.txt`.

## Figures and pictures
- `models.py` (Blender) builds `poison_plant_thorn, spine, dart, bell, berry, foxglove, spire, hemlock, umbel, bush, nettleleaf, pitcher, jaw, bud, pod, seed, hood, castor, aloe, frond` into `assets/anime_multiverse/paint_figures/`.
- The paint sheet is `tex/magic_kit_draft.png` (105 of 512 rows used). No own glow picture. `build.sh` rebuilds both.
- `zone` draws nothing under a small radius on attribute_field, attribute_domain, antivenom_graft and pitcher_swallow, and `cast` under 2.5 blocks on foxglove_seize: that drops the little cast circle which shares POISON_PLANT_FX2.

## Needs code
- castCircle should use its own shape (or go untagged): it shares POISON_PLANT_FX2 with the zone pages and with foxglove_seize's line.
- The armour shimmer sent after each cast (FX2, power .4) is not tagged, so the old look still flashes; same for the maw prop's own snap effect.
- thorn_volley: one drawing carries all five thorns to the first bolt's end; with several targets each bolt needs its own flight drawing.
- attribute_bolt pierces with no hit effect on the foes it passes; send FX3 at each struck body.
- pitcher_swallow and foxglove_seize are drawn where the foe was at the cast; a foe that is not rooted there would need `sendFollowing`.
- foxglove_seize: send the hold at the foe (from = foe) with its own shape, not a line from the caster's eye.

## Sources
- English wiki, Poison Plant Magic (search summary only, the page itself answered 402): makes and moves poisonous plants; vines that skewer and tunnel through the ground (attribute_cut); plants that release a cloud of poison gas (attribute_field); no named spells. Japanese search added nothing.
- All other spells: the mod's code and `docs/magic/pages15_batch7.md` (marked original), `docs/attributes/poison_plant_rebuild.md`.

## Not happy with
- From straight behind, hits and far zones are small on screen and the body hides their middle.
- attribute_guard: the castor leaves read as a leafy collar more than as seven-fingered castor leaves.
- antivenom_graft: the aloe is a busy clump once the bands wind round it.
- venom_pod_burst: the split thorn apple is blocky and noisy; the flying pod is small from behind.
- attribute_domain: the roots read as flat stripes on the ground from the caster.
- Nothing seen in a game: motion, first person, the bloom and maw props standing inside the drawings, and fading are untested.
