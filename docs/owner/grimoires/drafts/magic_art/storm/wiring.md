Storm Magic, 17 pages (StormSpells.java, rows.txt). ultimate_storm left to the ultimate system.

Figures: storm_hail (hailstone; hailstone_volley), storm_clod (torn earth and stone; storm_maelstrom). Own Blender models (models.py), baked into tex/magic_kit_draft.png.

Needs code
- storm_lance, thunder_sphere: Tensura projectiles send no shape, so the drawing is an added cast of fixed length (36 / 28 blocks) with its burst at the end. It does not stop at the creature or wall actually hit. Fix: send one shape at the impact point.
- hailstone_volley: the server draws 20 blocks, the hitbox can fly about 54.
- static_snap, hailstone_volley: the drawn flight is not cut short when the hitbox hits sooner.

Sources
- No "Storm Magic" page or user found for Black Clover (English and Japanese search). In the mod it is a Fairy Tail style magic (docs/magic/storm_staff.md) and these pages are marked original (docs/magic/pages15_batch1.md).
- Fairy Tail Wiki "Cyclone" (search summary).
- Kaiser Granvorka, Vortex Magic, Area Helix: blackclover.fandom.com and black-clover-mobile-wiki-database.fandom.com Kaiser_Granvorka, and Japanese search results (search summaries only).
- Not fetched: blackclover.fandom.com/wiki/Vortex_Magic (HTTP 402). The canon look was not seen.

Not happy with
- Hits seen from behind at 10 blocks and more are still modest (storm_lance most; static_snap and hailstone_volley were enlarged).
- hailstone_volley: the server sends five casts (one per stone); the preview shows one.
- A fast shot straight ahead is mostly hidden by the caster's body from behind; what shows is what is thrown out to the sides.
- tempest_barrage from behind: the wheel of cloud sits at the top edge of the view; the bolt was filmed level, not straight down.
- squall_step cloud banks and gust_jab from behind read more simply than from the side.
- Not seen in the game: first person, motion, several casters at once.
