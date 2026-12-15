# Follower skills: the owner's rules (recorded 6.13.0) and the Wavecaller Adept's design

## The rule (owner)
Every gacha character (single S up to triple S) comes with its OWN custom skills, made for that character, with custom icons and names. Count by rank:

| Rank | Extra skills | Unique skill | Ultimate skill |
|---|---|---|---|
| SR (single S) | 1 | 1 | none |
| SSR (double S) | 2 | 1 | none |
| SSSR (triple S) | 2 | 1 | 1 |
| UR / SUR (above triple S, owner has not said yet) | 2 | 1 | 1 (assumed, to confirm) |

The skills are meant to be strong (the characters are S rank and up).

**Unique skill shape (owner):** it has MANY passives and MANY actives. All the passives sit behind ONE toggle, the Tensura toggle (the check-mark style used by the Veldanava skills): switching the unique on switches all its passives on, switching it off switches them all off. The skill list is NOT a mode list for passives. The actives are the usable moves (a good number of them) and must look excellent.

**Quality bar (owner):** magic, skills and spells at least as good as Iron's Spells 'n Spellbooks, if not better. Every skill needs its own icon (`textures/skill/<id>.png`) and effects (VFX) made for the character, with the perf budgets (CLAUDE.md rules 9 and 11).

## What is done and what is not (honest status)
* Done: armour, staff and book construction research of Iron's Spells (`docs/research/irons/breakdown.md`); the Wavecaller Adept's 3D look; her staff.
* NOT done: the research of how Iron's Spells makes its spell effects (particles, shaders, cast animations, projectiles, area spells). Only its models and textures were studied. That research comes first, before any skill effect is built.
* NOT done: any custom follower skill. Phase 1 followers (6.11.0 to 6.13.0) have stats, orders and a simple ranged hit only.

## Build order proposed
1. Research pass on Iron's Spells spell effects (what a cast looks like, how long, how many particles, which shapes), written to `docs/research/irons/spells.md`.
2. The skill-set data model: each card lists its extra skill ids, unique id and ultimate id; the player gets them as real mod skills when the follower joins or when the card is owned (to decide), with the toggle passives as one `canBeToggled` unique.
3. The Wavecaller Adept's set (below), with icons and VFX, then SSR and SSSR characters one by one.

## The Wavecaller Adept (SR): proposed set, for the owner to approve or change
Theme: tide, waves, pearl and coral, a priest of the sea. Single S: 1 extra + 1 unique.

**Extra skill: Pearl Ward (active, with a small passive)**: calls a ring of orbiting tide pearls that absorb a fixed amount of damage and burst into a wave that pushes enemies back. Icon: a pearl with a blue ring.

**Unique skill: Tidecaller's Dominion** (one toggle for all passives)
Passives (all behind the one toggle, always working while it is on):
1. Tidal Blood: regenerates a little health and magicule, more while standing in water or rain.
2. Sea's Embrace: water breathing and a faster swim; drowning damage ignored.
3. Undertow Aura: enemies within a few blocks are slowed slightly (cheap, checked every 10 ticks, nearby only).
4. Coral Skin: a small flat damage reduction against physical hits.
5. Wave Reading: sees mobs through walls within a short range as a faint blue outline (client only, nearby only).

Actives (usable moves, each with its own VFX and cooldown):
1. Wave Lash: a curving wave cuts forward and knocks enemies up.
2. Tidal Barrier: a dome of water, blocks projectiles, heals allies inside a little.
3. Riptide Dash: a fast dash that carries enemies along and splashes.
4. Maelstrom: a whirlpool pulls enemies in and damages them over a few seconds.
5. Tsunami Call: a huge wall of water rolls across the ground (the strongest move, long cooldown).
6. Pearl Salvo: a volley of pearls that home onto targets (uses the Pearl Ward pearls).

Bounded cost per cast: capped entities (no per-tick spawns), nearby-player particle packets only, one active at a time per player, all state keyed by player UUID, cleaned on logout, death and dimension change.

## Owner answers (latest) - these replace the open questions

1. **Ownership and trust.** A skill belongs to the follower first. The player gets a copy only through the follower's trust level. At full trust the follower gifts a copy of its unique skill, one of its extra skills, or its ultimate (per rank). The trust level system itself is still to be designed with the owner (levels, how trust grows, what each level unlocks).
2. **Ranks above SSS exist** (UR, SUR ...). Each rank up is stronger: more passives, more actives, higher scaling, and at the top more than one ultimate-class effect.
3. **Passives reuse good Tensura skills.** The unique's passives are built from existing base-Tensura skills (intrinsic / extra / common / resistance / unique / ultimate), all switched on together by the one toggle. For the Wavecaller Adept the base-Tensura ids found in the jar: `self_regeneration` / `ultraspeed_regeneration` / `infinite_regeneration` (regeneration), `water_breathing`, `hydraulic_propulsion` (water propulsion), `water_current_control`, `water_attack_resistance` / `water_attack_nullification`, `water_manipulation`, `water_domination`, `water_blade`, `water_cutter`, `water_jail`. Slow aura, coral skin and wave sight are new passives modelled on existing Tensura passives (aura / armour / sight skills), not new systems.
4. **Dependencies.** Only base Tensura Reincarnated is a dependency. TRNightmares (Modrinth `trnightmares`, 1.19.2 Forge only, requires Tensura + ManasCore) may be read and its code adapted, never depended on. Its 1.19.2 code cannot be copied one to one into 1.21.1; it is design reference.
5. **Research before building.** Iron's Spells spell effects (designs, particles, shaders, cast animations, projectiles, area spells) must be researched into `docs/research/irons/spells.md` before any skill is made. Done so far: armour / staff / book only.
6. **Characters keep improving:** armour (current), the weapon (staff head to read clearly as a trident, better detail), the NPC body slightly.
7. **Each character gets its own signature boss bar and its own boss mechanics (D&D style)**, not the generic mod bars. Needs a design per character.

## Still open
* Trust level design (number of levels, how it is earned, decay or not).
* UR / SUR exact skill counts.
* Adept's set revised after the research: the plan is passives = toggled Tensura skills above plus Tidal Blood / Coral Skin / Wave Sight, actives kept (Wave Lash, Tidal Barrier, Riptide Dash, Maelstrom, Tsunami Call, Pearl Salvo).

## Decisions made by Claude (owner said "you pick") - change any of these

**Trust (reuses the mod's existing companion rapport system, `companion/CompanionRules`: rapport 0..99 with tiers stranger / acquaintance (3) / friend (10) / close (25), earned by gifts, one loved gift counts 5 up to 2 a day, a daily high five, hated gifts -1).** For followers it grows to 6 levels on the same 0..99 number:
| Level | Rapport | Unlocks |
| --- | --- | --- |
| 1 Stranger | 0 | follower fights for you only while summoned |
| 2 Acquaintance | 3 | follows, basic dialogue |
| 3 Friend | 10 | uses its extras in fights, opens its pouch |
| 4 Close | 25 | gifts you a copy of ONE extra skill |
| 5 Bonded | 60 | gifts you a copy of its UNIQUE skill (and a second extra for SSR and above) |
| 6 Sworn | 99 | gifts its ULTIMATE (SSS and above); shared boss-bar buff |
* Earned by: loved gifts (daily cap), daily high five, fighting beside you (small, capped per day), finishing its personal task. 
* Can drop: hated gift -1, hitting it -10 (floored at the level you reached, never below level 2 once Bonded), abandoning it without a word does NOT decay trust. No passive decay, so a long break never punishes a player.
* Gifts are copies: the follower keeps its skill; each gift is given once per follower per player, decided and saved on the server, keyed by player UUID.

**UR and SUR followers** (above SSS, each rank stronger):
| Rank | Extras | Unique | Ultimate | Extra rule |
| --- | --- | --- | --- | --- |
| SR | 1 | 1 | 0 | |
| SSR | 2 | 1 | 0 | |
| SSSR | 2 | 1 | 1 | |
| UR | 3 | 1 | 1 | unique gets +3 passives and +1 active; one signature "domain" active |
| SUR | 4 | 2 | 2 | second unique, ultimate gains an awakened form at trust 6 |
Every rank up also raises scaling (damage, radius, duration) by the rank multiplier in `SkillMath`.

**TRNightmares:** the Modrinth file (1.4.2.5) is 1.19.2 Forge, already downloaded and readable for study. A CurseForge download is only worth it if CurseForge has a NEWER or 1.20+/NeoForge build; if you find one, send it, otherwise nothing more is needed.

## Status (6.15.0): the Wavecaller Adept's set is built
Built and in the jar: `wave_lash` (6.14.0), `pearl_ward` (Extra), `tidecallers_dominion` (Unique: one toggle for five passives, six actives on the wheel). Not built: trust gifting, per-character boss bar and boss mechanics, the follower using the skills in fights, sounds and cast animations, the other 29 followers. Nothing seen in a game yet.
