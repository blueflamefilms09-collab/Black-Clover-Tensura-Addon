# Lane KIT-A handoff (branch claude/lane-kit-a)

Job: every Gacha follower comes with its OWN skills (data-driven kit framework, then 8 characters, gifts, icons, wiki, admin ids). Design: docs/gacha/follower_kits.md.

## Milestone 1: framework (this commit)
NEW: `skill/kit/{KitSpec,KitRules,KitCatalog,KitRowsSr}` (pure), `skill/{KitEngine,KitPlay,KitUniqueSkill,KitExtraSkill,KitRegistry,KitSelfTests}`, `gacha/KitFollower`, config keys `kitEnabled/kitCostScale/kitDamageScale/kitDrain/kitBaseDamage`, self-test `skill.kit` (smoke list), tests `KitCatalogTest`, icon painter `tools/kit_icons/` (forge.py + motifs.py), docs. First real row: Stonehide Brute (extra Monolith Stance, unique Canyon Heart: 5 passives, 6 actives).
REPLACED: nothing. KEPT: the Adept's hand-written set and casting untouched; every existing skill id and order (one line appended to NUSkills).
SHARED FILES TOUCHED (appended / small hooks): NUSkills (+1 line), NUSMP (+1 register line), NUConfig (+5 keys), GachaFollowerEntity (learn, passive pass, tryKit, castCd size), FollowerTrustRules (gifts and loved from the catalog), smoke.yml (+skill.kit), SkillIconsV3Test (kit icons are outside the repaint manifest), FollowerTrustRulesTest (the "no skills" card is now fenrir, since Stonehide has skills).
COST: see docs/gacha/follower_kits.md (per cast: <= 8 damage calls, 5 packets, no entities; passives: 1 pass a second).
TESTS: local JUnit (97 pass: Kit, trust, Perf/Fx/ServerSafety/ConfigFileNames/BroadCatch scans, icon tests); the Minecraft code compiles only in CI.
CAVEATS: not seen in a game; stock VFX; Tensura mob skill ticking not verified (follower applies passives itself).

## Stock VFX per cast (for the later AAA VFX pass)
All kit casts use stock `VfxShape`s recoloured to the card; the list per move is the `shape(...)` of each row in `KitRows*` (Stonehide: EARTH_RISE, EARTH_CLAWS, STONE_SPIKES, FX_SPIRIT_NOVA, EARTH_FISSURE, EARTH_RAMPAGE).
