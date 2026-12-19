# Sanctuary sections (6.30.0, phase 1)

Owner: "sections for each anime ... go to the witch's forest to locate the portal." Built in the Sanctuary dimension (the hub's open land).

NEW: `multiverse/sections/` (`SectionRules` pure, `SectionService`, `SectionSelfTests` key `section.layout`, `SectionRulesTest`), wiki chapter 46.
- Witches' Woods (0,-420, r56): dark-oak forest, moss, hidden root-ringed pit; sneak on it -> Witches' Forest realm (realm EP gate applies).
- Seabed Shore (0,420, r56): lake, sea-lantern floor door; opens on a full-moon night (Overworld clock; creative bypass), else the currents push you out.
KEPT: Linked Worlds, both realm dimensions, Gate Sigils, tears (unchanged).
NOT YET: Black Clover towns/NPCs, the other franchise sections (one per release), custom biomes, Linked Worlds merged into the hub, Anti-Magic pass, data-driven JSON list.
COST: one job at a time, <= 1800 blocks and 4 ms a tick while a section is being built (once per section, only when a player is in the Sanctuary within 48 blocks); then a few distance checks per Sanctuary player every 10 ticks; no packets except a 2-particle hint per second within 10 blocks of a door. Unloaded chunks pause the build; nothing is force-loaded. State: one buried crying-obsidian marker per section (no new save data).
CAVEATS: compiled only in CI, never seen in a game; the ground follows the land so a section can look uneven on hills.

## 6.31.0, phase 2: Clover Town
NEW: `clover_town` section at (420, 0), radius 72: flat pad, plaza with fountain, two crossing streets and a ring road, ~30 houses (oak / stone brick / white terracotta), the Black Bulls' crooked cobblestone hideout (lot -2,-3) and the Knights' deepslate hall (lot 2,-3). `TownLayout` (pure, TownLayoutTest), `TownBuilder`, `TownFolk`.
PEOPLE: the first 8 EXISTING Black Clover NPCs of the roster stand on 8 street posts (a second instance next to their Hub promenade post; they carry their own mark `nusmp_town_folk`, so the Hub pass never touches them; one each, counted every 5 s, only with a player within 64 blocks and only on loaded ground). NO new named NPC was made, so rule 18's preview does not apply; a new unique Clover NPC (shopkeeper, guard) needs a Blockbench preview first.
COST: the build is the same bounded job (one section at a time, <= 1800 blocks and 4 ms a tick, about 150k blocks in all, a few seconds of ticks); the folk pass is one box scan every 5 s while a player is near, at most 8 entities.
CAVEATS: not seen in a game; the town is flattened to the height of its middle, so a steep site leaves rock standing above the pad (cleared to 12 blocks) or a shallow fill (4 blocks) below; houses are empty boxes (no interiors, no loot); the other Black Clover places (Hage, kingdom capitals) are not built yet.

## 6.32.0, phase 3: Hage Village
NEW: `hage_village` section at (-420, 0), radius 48 (owner wrote "Hajj"; read as Hage, Asta's home village): well with water, two dirt paths, the little stone church with a bell tower and a bell, six cottages, four wheat plots with a water row. `HageLayout` (pure, HageLayoutTest), `HageBuilder` (cottages reuse TownBuilder's house).
PEOPLE: none. Hage's own people (Sister Lily, Father Orsi, the orphans, Asta's family) are not in the mod, so each would be a NEW named NPC and needs a Blockbench preview before it is wired (rule 18). Ask for it and a preview comes first.
COST: same bounded build job (about 7k columns, a few thousand blocks a tick at most); no new per-tick work, no packets.
CAVEATS: not seen in a game; flattened to the middle's height; interiors empty; wheat is full-grown-free (age 0) until it grows.
