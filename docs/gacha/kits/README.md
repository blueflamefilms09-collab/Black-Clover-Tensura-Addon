# Follower kits (lane KIT-B): shared conventions

Lane KIT-B designs 8 Gacha followers: `dawnbreaker`, `ember_archmage`, `winterfang` (UR) and `hollow_star`, `last_bulwark`, `crimson_sovereign`, `veil_empress`, `fenrir` (SUR).
Sources: `docs/gacha/follower_skills_spec.md` (decision tables), `docs/owner/art/npc_designs/<id>/design.md`, `docs/owner/card_prompts.md`, `docs/research/irons/spells.md`.
Status: DESIGN ONLY. Nothing here is built or seen in a game. Wiki research was not needed (all eight are original characters, no canon to look up).

## Counts (spec decision table)
| Rank | Extras | Uniques | Ultimates | Unique rule |
| --- | --- | --- | --- | --- |
| UR | 3 | 1 | 1 | unique = 8 passives (Adept's 5 +3) and 7 actives (6 +1), one of them the "domain" |
| SUR | 4 | 2 | 2 | unique I = same shape as a UR unique (8 passives, 7 actives, one domain); unique II = 5 passives + 5 actives; each ultimate gets an AWAKENED form at trust level 6 (Sworn) |

Every extra is ONE active (some carry one tiny rider passive). Every unique has ONE toggle for all its passives (the player's copy keeps the single Tensura check-mark toggle; the follower holds them AUTO-ON).

## Notation used in the kit tables
* **Archetype** = one of the shared code shapes (Iron's three templates + three helpers). Same code, different numbers / names / VFX per character:
  `BOLT` projectile (homing / pierce flags) · `ZONE` ground area with pulses · `BEAM` ray / cone / line, hit once or per pulse · `DASH` caster move along a clamped ray · `WARD` shield / absorb / reflect · `BUFF` self or ally effect · `CALL` capped summon / orbiters · `NOVA` instant ring · `CHAN` charged or channelled cast (`LONG` / `CONTINUOUS` of Iron's CastType).
* **MP** magicule cost. Extras 40-120, unique actives 60-260, domain 400, ultimate 800-1200 (awakened +25%). The follower pays from its own pool; a player copy pays from the player's magicules.
* **CD** cooldown in seconds. **Rng** range in blocks. **x** damage factor = multiple of the skill's base power (`SkillMath` rank multiplier already applied: UR x1.5, SUR x2.0 on top of the table number; the table numbers are the pre-rank factors).
* **Tick budget:** every pulse is >= 10 ticks apart; every zone hits at most 8 targets per pulse; every beam / projectile fan at most 12 hits per cast.
* **Base** column on passives = the base-Tensura skill it is modelled on (name only; exact ids are confirmed against the Tensura jar at wiring time, study copy stays in the scratchpad, nothing copied). A passive with `new` has no base skill and is small custom code.

## Fight casting (how the follower uses its own skills; one rule set for all eight)
1. Needs trust level >= 3 (Friend) to use extras in fights, >= 4 for unique actives, >= 5 for ultimates; below that the follower only attacks (spec table).
2. One cast at most every 40 ticks per follower, every cast goes through the same budget check as a player cast. A follower never casts while its owner is further than 24 blocks away or in another dimension.
3. Pick order each decision (every 10 ticks, only when a target exists): (a) panic: below 35% HP -> WARD / heal / escape; (b) boss or 3+ foes within 10 blocks -> domain or ultimate (cooldown + trust gated); (c) foe in range of a damage active -> best off-cooldown by range fit; (d) otherwise attack. Each kit lists its own priority line.
4. Passives are applied once when the follower spawns / the card loads and removed on despawn; they are the same effect handlers as the player's toggle, keyed by entity UUID. Analyze / Mob-Info lists them under the follower's skill list.
5. Cost per follower per tick: one cached target check every 10 ticks + at most one cast every 40 ticks. Worst case with 50 followers online: 5 decisions per tick on average, 1.25 casts per tick, each cast capped by its own row.

## Trust gifts (spec "Trust" table: levels are 0-5, Close = 3, Bonded = 4, Sworn = 5)
UR: L3 extra #1 · L4 unique + extra #2 · L5 ultimate + extra #3.
SUR: L3 extra #1 · L4 unique I + extra #2 · L5 unique II + ultimate I + ultimate II + extras #3 and #4.
**DECISION for the owner (G-1):** the spec only says "one extra at Close, unique at Bonded, ultimate at Sworn"; giving the rest of the extras and the second ultimate at Sworn is my reading of "per rank". If the owner wants the second ultimate to stay the follower's own, drop it from the L5 row. Gifts are copies, once per follower per player (existing `FollowerTrustRules`).

## Admin ids (rule 21)
All skills are registered in the skill registry, so `/skilltest` covers them with no extra code; id prefix per character (`dawn_`, `ember_`, `winter_`, `hollow_`, `bulwark_`, `sovereign_`, `veil_`, `gleipnir_`), prefixes are checked for collisions against `NUSkills` before wiring (step 2).

## Shared VFX vocabulary (all drawn with our own pixel textures through the `Fx` facade and existing stock shapes, recoloured per character; no vanilla `ParticleTypes`)
From Iron's research (`spells.md` section 3): flat ground ring (eased growth, alpha fade, cap 30 live), swirl (orbiting charge-up), trace (stretched streak), spark (tinted, drag 0.985), ribbon / crossed-quad beam with scrolling UV, caster layer (glowing shell, eyes, wings / halo), camera shake on heavy moves. **Souls / Elden-Ring grade** means: every big move has (1) a readable wind-up silhouette (0.4-1.2 s telegraph ring on the ground), (2) one hero shape (the character's motif: sun disc, phoenix, wolf maw, black hole, gate sigil, sword stair, petal swirl, chain), (3) a hard impact frame (ring + shake + sound), (4) a lingering aftermath (embers, frost, stars) that fades in 1-3 s. Budgets: <= 180 particles per cast, <= 24 quads per live effect, effects of players further than 48 blocks skipped, one packet per cast within 64 blocks.
Per character: the palette (hex), the hero shape and the sound mood are in each kit doc. Stock shapes used are listed in the handoff (`docs/owner/handoff/kit-b.md`).

## Icons
Offline only, through `.claude/skills/skill-icon`, one PNG per skill at `textures/skill/<id>.png` (passives inside a unique share the unique's icon plus a small badge; only toggled-unique, extras, actives-on-the-wheel and ultimates get a distinct icon). Each kit doc lists a one-line brief per icon (focal shape + palette). Contact sheet: `docs/owner/handoff/kit-b_icons.png`.

## Per-kit document layout
1 Identity · 2 Gifts and loved items · 3 Fight priority · 4 Skills (extras, unique(s), ultimate(s)) · 5 VFX identity · 6 Icon brief · 7 Worst-case cost and admin ids.
