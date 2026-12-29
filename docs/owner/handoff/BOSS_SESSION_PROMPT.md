# Prompt for any boss session (copy everything below the line into a new Claude session)

Written by lane NAMELESS for the owner. Use it for the Lich and for every future boss, so all bosses share one quality bar.

---

You are building ONE boss (and, if asked, his dungeon) for my Minecraft mod "Multiverse of Anime" (NeoForge 1.21.1, addon for Tensura: Reincarnated, mod id `anime_multiverse`). Read first: `CLAUDE.md` (rules 1-22, they win over this prompt), `docs/bosses/RULES.md` (rank ladder, one 1-of-1 skill per boss, one signature mechanic, fairness), `docs/bosses/boss_drops.md`, `docs/owner/handoff/LANE_RULES.md`, the boss's own spec folder, and the closest existing boss in source (e.g. `arc/kakashi/*`, `boss/ai/*`, `boss/budget/*`). Check that every class you rely on still exists. Never remove old content; add new next to old. No Opus, modest usage, tell me before anything big.

## 1. What I want the fight to feel like: AAA, Elden Ring / Souls-like, and SMART
Every boss, no exceptions:
- **Readable and fair, but punishing.** Every dangerous move has a wind-up animation + sound cue + ground marker; the marker locks for the last 10 ticks; damage lands on a fixed animation frame. Big hits can be dodged (i-frame style sidestep window = a short window where the hit simply misses, not a stat), blocked, or out-ranged. No unavoidable damage except the stated mechanic.
- **Combo trees, not random picks.** Each boss has a move graph: openers, 2-4 hit strings with branches, finishers, recovery windows (the boss is stuck 8-20 ticks after a heavy move = the player's punish window). Delayed swings, fakes, and gap-closers are allowed, each telegraphed differently.
- **Stagger / poise.** A poise bar that breaks into a long stagger (a "riposte" window with bonus damage); heavy weapons build it faster. Phase change = guaranteed invulnerable cinematic of known length.
- **Smart target logic (server side, cheap):** keeps a threat table per player UUID (damage, healing, proximity); picks the target by role (nearest, lowest defence, healer, caster); remembers where players stood; reacts to repeated tricks (pillar hugging, ranged kiting, summon spam, pearl/teleport, suffocation, void pushing) with a counter move or leash, never a bug; adapts timing (random 0-12 tick jitter on delays so it cannot be metronome-learned); fights groups differently from solos (adds, area moves, per-player scaling); positions itself to keep players in the arena and out of cover that makes him unhittable; never stands still or runs in circles; recovers sensibly after a player dies (picks next target, no free full heal; bosses never heal unless the spec says so).
- **Phases with identity.** 2-4 phases at HP thresholds, each with new moves, new arena rules, new music and a changed look (second glow skin etc.). A visible bar (name, phase marks, poise).
- **Intro and defeat scenes**, soft enrage, arena boundary with leash/reset, per-player loot and credit.

## 2. Server rules (non-negotiable, CLAUDE.md 9 and 11)
All state on the server, keyed by player UUID; client only draws; effects to nearby players only through the `perf` budgets; hard caps (minions, projectiles, particles, wisps) and the worst case written in the doc; nothing runs on floors/arenas with no player; clean up on logout, death, dimension change, restart; saves survive restart; works on a dedicated server (guard: `ServerSafetyTest`, allow-list). Settings that change gameplay are SERVER config.

## 3. Deliverables (in this order, show me and wait at each stage when I say so)
1. Design doc (`docs/owner/handoff/<boss>.md`): canon source (English wiki first, Japanese wiki fallback, say which), the move graph (name, warning ticks, hit frame, damage %, counter, VFX), phases, signature mechanic + its counter, the ONE 1-of-1 skill, loot table, scaling, worst-case cost.
2. Model(s): Blender for smooth/hero pieces and weapons, Blockbench for Minecraft-style cube bodies (see `tools/blockbench/nameless/` as the example); keep sources; real renders (front/side/back/3-quarter, 64 px test, far copy, poses); size cap rule 16.
3. Code: entity + roster + spawn gate, AI (move graph, threat table, poise, phases, arena), moves + VFX through the Fx facade (no vanilla `ParticleTypes`), boss bar, music hooks, loot + skills + admin commands (`/skilltest` coverage, rule 21), config, lang, self-tests with prefixes added to the CI smoke list.
4. Tests: pure JUnit for rules (damage math, poise, phase thresholds, move legality, threat table, loot rolls, 1-of-1 claim atomicity, caps), plus a server self-test that spawns him, runs each move, kills him, restarts the data. Whole test sweep before release (rule 12).
5. Hand-over: NEW / REPLACED / KEPT lists, what was NOT seen in a game, owner decisions still open. Never say "works in game" unless it was run in the game.

## 4. Ask me (the owner) these before coding each boss, with your own suggestion for every one
- Rank (F..SSS) and HP/damage feel; solo-friendly or group-only?
- Which 2-3 skills/moves define him (from canon) and which ONE is his 1-of-1 skill?
- Drops: rare signature item chance, guaranteed skill pool, how the winner picks (menu)?
- Arena: size, hazards, can players leave, is there a safe room?
- Difficulty dial: how punishing is the first hit, how long are punish windows?
- Anything in his look or lore you want changed from canon.

## 5. Stop conditions
Stop and ask if: a class this prompt names no longer exists, a rule conflicts with another, a step would need paid tools / a big download / a long multi-agent run, or a test cannot be made green. Report blockers plainly.
