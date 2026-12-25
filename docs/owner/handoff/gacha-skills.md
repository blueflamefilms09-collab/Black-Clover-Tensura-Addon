# Gacha follower skills chat (branch claude/lane-gacha-skills)

## Fix: followers on Peaceful
NEW: nothing. REPLACED: nothing. KEPT: everything.
FIXED: `GachaFollowerEntity` now stays on Peaceful (`shouldDespawnInPeaceful` = false, like the mod's other summons).
COST: none. ADMIN: nothing new.
NOT DONE / CAVEATS: not seen in a game; the old empty test-cast log is not proven to have been caused by this.

## In progress (preview only, not in the mod)
New looks and 3D ability effects for the 16 kit followers: `docs/owner/art/follower_rework/`. Nothing is wired until the owner approves each look.

## Moonblades remade (owner: "Moonblades approved", gold spikes included)
NEW: client option `models.classicFollowerWeapons` (nusmp-heroweapon-client.toml, default off) draws the old look; test `ClassicFollowerWeaponsTest`.
REPLACED: meshes and skins of `waxing_moonblade` and `waning_moonblade` (same ids, stats, engravings, hand placement, Better Combat files).
KEPT: the old meshes and skins in `weapon_meshes/classic_follower/` and `textures/entity/weapon/classic_follower/`; the inventory icons are unchanged.
COST: at most 854 quads per sword with glow (before: 1196), no particles, no packets, no server work. Jar about +0.3 MB before packing.
ADMIN: nothing new; `/give @s anime_multiverse:waxing_moonblade`.
MADE WITH: Blender 5.3.1 driven by a script (`docs/owner/art/follower_rework/weapons/moonblades_v2/moonblades.py`), not modelled by hand.
CAVEATS: seen only in offline renders, not in a game or in first person.
Changelog line for the release: "The Waxing and Waning Moonblades have new models: matching crescent hilts, true curved blades and a softer glow. `models.classicFollowerWeapons` brings the old look back."
