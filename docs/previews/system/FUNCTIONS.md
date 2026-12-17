# Shinso System and The System Lady: what each thing does (branch claude/lane-system)

## Shinso System (Unique, icon: blue crest)
Modes on the wheel, in order:
1. **System**: opens the System screen (7 tabs: Status, Skills, Evolve, Consol., Library, Log, Stats). +0.1 % mastery per press.
2. **Potential Release**: 30 s Strength III, Resistance II, Speed II; costs 40 % sword mana and 300 durability, 20 min rest. NOW needs the Shinso System FULLY MASTERED. The first mastered release plays the evolution scene and gives The System Lady.
3. **Shishou's nine modes** (Telekinesis, Sensory, Defence, Offence, Storage, Magic, Counsel, Akashic, Borrowed): unchanged.
4. **NEW node casts** (last on the wheel): Inferno Burst, Convergence, Dimension Jump, Dimension Sword, Core Pierce, Guardian Armour. Each needs its node bought in the System, is locked until Potential Release is running (or you are the Lady), costs Authority and has a rest.

How you earn mastery (percent of the skill's max): rank-up +4 %, meal up to +1 %, press +0.1 %, kill +0.05 %, boss +0.4 %.

## The System Lady (Ultimate, GOD class, icon: the Lady scene)
Modes: System, Potential Release, Authority Transfer (30 s, once a day: she hits up to 12 foes within 16 blocks every second, pulls you out once under 10 % health), Consolidation (scrap nodes for points), then the same 6 casts.

## The casts (Authority cost / rest / effect)
| Cast | Needs node | Authority | Rest | Effect |
|---|---|---|---|---|
| Inferno Burst | Inferno Burst | 8,000 | 10 s | flame burst radius 9 around you, up to 16 targets, raw 24 |
| Convergence | Complex Doppelganger SP | 10,000 | 12 s | five copies hit the creature you look at (32 blocks): one big hit, radius 5, up to 16 targets |
| Dimension Jump | Space-Time Magic | 5,000 | 5 s | jump up to 32 blocks to where you look |
| Dimension Sword | Space-Time Magic | 6,000 | 6 s | cut in a 24-block line, up to 12 targets, raw 40 |
| Core Pierce | Heavensight | 25,000 | 60 s | by target EP vs yours: under 60 % erased, 60-80 % lose 40 % health, 80-100 % 15 %, 100-140 % 5 %, above 140 % fails; bosses lose at most 10 %, players at most 40 % |
| Guardian Armour | Form Transformation | 20,000 | 120 s | 60 s Resistance III and Absorption V |
| Quick Zone | Space-Time Magic | 15,000 | 45 s | everything hostile within 12 blocks (up to 24) is slowed, weakened and mining-slowed for 8 s |
| Finishing Flash | Finishing Flash | 8,000 | 15 s | one straight cut 32 blocks long, up to 12 targets, raw 60 |
Players never take more than 40 % of their health from one cast. Not enough Authority or a locked cast shows a grey line, nothing is spent.

## Authority
0 to 100,000 white-gold bar (Status page). +100 per second (none while released), +2,000 per kill, +20,000 per boss, +500 to 5,000 per meal. Locked at 0 until 10,000.

## System screen
Boot-up on first open of a session (click or key skips), hover pop-out tabs and cards, wheel scrolls Log and Stats and flips tabs over the tab row, the Lady's comment box (server picks), 40-line log, Stats page (Tensura race, EP, magicule, aura, spiritual, health, armour, attack, mastery, Minecraft stats). Client switches: visual.systemBoot / systemTilt / systemPopOut.

## Admin (permission 2)
`/multiverse shishou system status | stage <0-4> | points <n> | authority <n> | mastery <0-100> | node grant|revoke <id> | timers`, plus `/skilltest` for grant, mastery and cooldowns. Quick test: `/skilltest grant` Shinso System, `system mastery 100`, `system node grant inferno_burst`, `system authority 100000`, `system stage 2`, then use the wheel.

## Not built yet
Authority cost for Potential Release itself, Skill Taker SP cast, Slow Shield, Quick Zone, Finishing Flash, passives P2-P10, Orders/Record screens, HUD bar, silence stages, speech AI. In-game screenshots of the screen come from the CI client run (docs/previews/ingame).

## Added later
- Authority costs: as the System Lady, Potential Release costs 20,000 Authority and Authority Transfer 10,000 (nothing is spent when refused). High-Speed Thought shortens every cast rest by a quarter; Parallel Thought makes Shinso mastery grow 50 % faster.
- Sword item: sneak + right click picks the next open mode, right click uses it. Sword modes (except Telekinesis) are opened with points; Magic, Akashic and Borrowed also sit on the skill wheel.
