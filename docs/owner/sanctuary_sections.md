# Sanctuary sections (6.30.0, phase 1)

Owner: "sections for each anime ... go to the witch's forest to locate the portal." Built in the Sanctuary dimension (the hub's open land).

NEW: `multiverse/sections/` (`SectionRules` pure, `SectionService`, `SectionSelfTests` key `section.layout`, `SectionRulesTest`), wiki chapter 46.
- Witches' Woods (0,-420, r56): dark-oak forest, moss, hidden root-ringed pit; sneak on it -> Witches' Forest realm (realm EP gate applies).
- Seabed Shore (0,420, r56): lake, sea-lantern floor door; opens on a full-moon night (Overworld clock; creative bypass), else the currents push you out.
KEPT: Linked Worlds, both realm dimensions, Gate Sigils, tears (unchanged).
NOT YET: Black Clover towns/NPCs, the other franchise sections (one per release), custom biomes, Linked Worlds merged into the hub, Anti-Magic pass, data-driven JSON list.
COST: one job at a time, <= 1800 blocks and 4 ms a tick while a section is being built (once per section, only when a player is in the Sanctuary within 48 blocks); then a few distance checks per Sanctuary player every 10 ticks; no packets except a 2-particle hint per second within 10 blocks of a door. Unloaded chunks pause the build; nothing is force-loaded. State: one buried crying-obsidian marker per section (no new save data).
CAVEATS: compiled only in CI, never seen in a game; the ground follows the land so a section can look uneven on hills.
