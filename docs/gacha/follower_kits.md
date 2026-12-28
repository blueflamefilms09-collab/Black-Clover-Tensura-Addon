# Follower kits (lane KIT-A): every Gacha follower holds its OWN skills

Owner rule (docs/gacha/follower_skills_spec.md): SR = 1 extra + 1 unique; SSR = 2 extras + 1 unique; SSSR = 2 extras + 1 unique + 1 ultimate. Unique / Ultimate = ONE Tensura toggle for all its passives + a mode wheel of actives. Extras = one active or one passive. The Wavecaller Adept ("tidecaller") keeps its hand-written set.

## How it is built (data-driven, no new engine code per character)
- `skill/kit/KitSpec` (pure): `Kit` (card, rank, colour, weapon, element, rows, loved items), `Row` (id, name, text, kind, passives, actives), `Passive`, `Active`, enums `Arch` (11 move shapes), `Eff`, `PKind`.
- `skill/kit/KitCatalog` (pure): the list of kits (`KitRowsSr`, later `KitRowsSsr`, `KitRowsSssr`), lookups, gifts, loved items.
- `skill/kit/KitRules` (pure): numbers (cost, cooldown, range, damage, drain), caps, the follower's choice of move (`pick`), gifts, and `problems(kit)` which every unit test and the CI self-test run.
- `skill/KitUniqueSkill` (Unique and Ultimate) and `skill/KitExtraSkill` (Extra): thin classes reading one row. `KitPlay` = what the player's copy does (kill switch, cooldown, price through Tensura, drain). `KitEngine` = the one place a move or passive is carried out, for the player AND the follower. `KitRegistry` registers every row; ONE appended line in `NUSkills` (`FOLLOWER_KITS`).
- `gacha/KitFollower`: the follower side (below). Three small hooks in `GachaFollowerEntity` (learn at setup, one passive pass a second, `tryKit` next to the Adept's `tryCast`) and two in `FollowerTrustRules` (gifts and loved items come from the catalog).
- Text via `SkillText` (lang keys with the row's English text as fallback); mode names via `SkillMsg.mode`.

## Functions like a Tensura skill, for an NPC
- The follower really holds its kit as ManasCore skills (`SkillAPI.getSkillsFrom(follower).learnSkill`, the same path Tensura and this mod use for mobs, see `boss/BossSkills`), so Tensura's Analyze / Mob Info read them.
- Its passives are auto-toggled ON (`instance.setToggled(true)`); the player's copy keeps the single toggle. The follower applies the passives itself once a second (`KitEngine.passives`), so nothing depends on ManasCore ticking a mob.
- In a fight it picks an active by the moment (`KitRules.pick`: heal or ward a hurt owner, sweep a pack, close a gap, volley at range, strike by default) and casts it with its own hit damage, no magicule price, each move x1.5 slower, one cast per 40 ticks. Behind `followerCasting` AND `kitEnabled`.
- Archetype code is shared; names, effects, passives, move sets and numbers differ per character (a unit test fails if two characters share a move's exact numbers).

## Server, config, admin
- Server decides everything. Per-player state is the skill instance (UUID by the game); no statics hold players. Nothing is spawned or stored: effects are plain status effects that expire alone, so nothing to clean on logout, death or dimension change.
- Config (SERVER, `wavelash` section of the existing spec): `kitEnabled` (kill switch), `kitCostScale`, `kitDamageScale`, `kitDrain`, `kitBaseDamage`.
- Admin (rule 21): every row is a registered skill, so `/skilltest` and `animeMultiverseAdminSkillTest` cover them with no extra code; self-test `skill.kit` (in the smoke list) checks registration, classes, toggles and wheels.

## Worst-case cost (rule 11)
- Per cast: at most 8 damage calls, 5 effect packets (Volley 4), 4 allies, no entity spawned. Player: one cast at a time per player (cooldowns). Follower: one cast per 40 ticks, one entity query within 24 blocks.
- Per passive set: ONE pass a second per toggled-on player or follower, one entity query only when the row has an aura, at most 8 foes touched.
- Network: one `VfxSpawn` packet per cast (budgeted, nearby players only). Client draw: stock VFX shapes only, no new client code.

## Honest limits
- Not seen in a game; Minecraft code compiles only in CI. VFX are stock `Vfx` shapes recoloured to the card, to be replaced by a proper effect pass later (list: `docs/owner/handoff/kit-a.md`).
- Tensura's own skill ticking for mobs was not read (no jar in this session): the follower applies its passives itself. Whether Analyze lists a toggled mob skill as "active" is unverified.

## The eight kits (names, effects, numbers differ per character; sources: the card art, docs/owner/art/npc_designs/<id>/design.md, docs/owner/card_prompts.md; the characters are original, so no wiki entry exists: rule 10 had nothing to look up and nothing failed to fetch)
| Card (rank) | Extras | Unique (passives / actives) | Ultimate | Theme |
|---|---|---|---|---|
| Stonehide Brute (SR) | Monolith Stance (ward) | Canyon Heart (5 / 6) | none | stone, the wall: shield, club, quakes, avalanche |
| Moonblade Dancer (SR) | Eclipse Step (dash) | Phase Dancer (5 / 6) | none | moon phases, the Waning and Waxing Moonblades, petals |
| Cinder Sage (SSR) | Smoulder Ward (ward), Hearth Keeper (ally regen aura) | Kindled Wisdom (5 / 6) | none | fire and ash, ember staff, burning pages, last library |
| Gale Lancer (SSR) | Gust Thrust (line), Featherfall Coat (slow fall) | Zephyr Lance (5 / 6) | none | wind spear, leaf blades, cyclone, tempest |
| Aurora Maid (SSR) | Silver Tray Draught (big heal), Lantern's Glow (glow aura) | Aurora Hospitality (5 / 6) | none | healing light, ribbons, aurora curtain, tea |
| Void Fletcher (SSSR) | Dark Star Arrow (line), Far-Seeing Eye (glow aura) | Starlit Quiver (5 / 6) | Eternal Constellation (2 / 3) | void and stars, bow, singularity, meteors |
| War-Doll Seraph (SSSR) | Halo Blade Orbit (nova), Wing Lattice (slow fall) | Seraphic Arsenal (5 / 6) | Seraph Protocol (2 / 3) | porcelain, halo blades, glaive, six wings |
| Clockwork Golem (SSSR) | Clockface Bulwark (ward), Scalding Steam (burn aura) | Gearwork Fortress (5 / 6) | Clocktower Sovereign (2 / 3) | brass, steam, pistons, the great bell |

Gifts (trust): first extra at Close (25), unique and second extra at Bonded (60), ultimate at Sworn (99). Loved items per card are in the catalog (`loved`); `FollowerTrustRules.loved` reads them. Damage scales with rank: SR x1.0, SSR x1.5, SSSR x2.2, an Ultimate a further x1.35.

The SUR kits are in `kits/`; the five newer ones (World-Tree Guardian, Eclipse Queen, Heavenpiercer, Primordial Dragon, Grace of the First Dawn) in `kits/sur_new.md`.

The six newer SR kits (Hearthguard Squire, Thornbow Scout, Dusk Acolyte, Ironvine Duelist, Sparkwright Apprentice, Mistwalker Ranger) are in `kits/sr_new.md`.

The seven newer SSR kits (Emberwing Knight, Frostweaver, Sunpetal Cleric, Ravenshot, Granite Warden, Tempest Dancer, Runebound Scholar) are in `kits/ssr_new.md`.
