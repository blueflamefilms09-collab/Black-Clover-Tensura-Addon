# Lane SUMMONER: changelog text for main (branch `claude/lane-summoner`)

Source of truth for the numbers: `docs/owner/summoner_pack/` (the owner's other session). Nothing here has been seen in a running game; CI compiles and runs the smoke test only.

## Step 2a: power connected to the followers (6.76.0 text for main)

NEW
- `skill/SummonerPower.java`: the one place where the pack's power meets a creature. A follower made while `summonerRealFighters` is on gets its card rank (from file 2), the owner's tier, fight mastery and class written into its own data, and its health from the owner's EP (attribute capped at 1024, the rest is damage reduction up to 80 %). Its blow = `SummonerPowerRules.rawHit` -> `BalanceLaw.damage` (God class for the Ultimate) -> swarm share -> never below the old hit -> for a player target the whole army takes at most 40 % of max health a second and `BalanceLaw.cap` runs last. Damage source: follower direct, owner the cause (kills and drops count for the owner).
- `skill/rules/SummonerFightRules.java` (pure) + `SummonerFightRulesTest`: card rank per creature, rank limit by tier and mastery (Growth lifts all to S), swarm share, 40 % player budget, health plan. The swarm table is bounded (512 targets).
- Settings (SERVER config, group `summoner`): `summonerRealFighters` (true), `summonerArmyPower` (1.0, 0 to 5), `summonerCardBlessings` (true, used in a later step), `summonerMaxActive` (16, 1 to 64). `summonerGodClass` already existed (6.75.0).
- Casts' creatures (Hatch for Insect, Genbu for Fish, Ellie for Spirit, Dradra for Dragon, Merus for the Angel, Tsubame and Solarin for the Bird and Grass pulses) are now fighting followers for 45 s (60 s mastered Unique, 90 s Ultimate) instead of 3 to 4 second shows. One per owner, a new cast replaces the old, they take no card slot.
- `SummonBeast.isAlliedTo`: a follower is on the side of its owner, the owner's other followers and the owner's allies.
- Admin: `/multiverse summoner guest <species>` and `/multiverse summoner power` (permission 2). Self-test `summoner.power` (covered by the `summoner` prefix already in SMOKE_EXPECT).

REPLACED
- `Summons.perform` (the harmless show) when `summonerRealFighters` is on. Old behaviour: set it to false.

KEPT
- Every id, the performer code path, the old plain hit for followers made before the setting was on, the card cap (`maxSummons`), `NUSkill.restamp` (mastery kept, checked: `UltimateClassSelfTests` already proves an old mastered skill stays mastered).

COST (worst case)
- Per hit: one BalanceLaw call, one map lookup, one hurt. No scan, no packet of its own. Per owner at most `summonerMaxActive` (16) followers plus 1 guest; swarm table 512 entries; steer is still once a second per owner.

CAVEATS
- Not seen in a game. Moves from file 2 (specials and awakened) are the next push (2b); God steps, Spirit Power and God arts 2c; card blessings 2d. Until then `summonerCardBlessings` does nothing.
- `BalanceLaw.damage` still adds its small spell sliver per hit for raws up to 20 (at most 2 % of max health, none against bosses). With 16 followers on a small mob that adds up; it is bounded by the 40 % player budget and the 6-attacker swarm share.

## Step 2a-2: the owner's newer pack (God grade on par with Azathoth), adopted
- Replaced `skill/rules/SummonerPowerRules.java` with the owner's new one: `rawHit(tier, ...)` (Ultimate x1.25 = 251 at 10 M EP), `swarmShare(tier, n)` (followers 7 and up: 35 % Unique, 12 % Ultimate), `pierce` 20/40/60/80/100 %, `verdictHealth` (0, 0, 25, 50, 100 %). The Unique's numbers are exactly the same as before. The test got the new calls plus a God-grade test. `SummonerFightRules.Swarm.share` and `SummonerPower.hitValue` pass the tier.
- Pack folder `docs/owner/summoner_pack/` now holds the new zip on top of the old (old files kept; the new file 10 is `10_SKILLS_IN_THE_SHOP.md`, the old `10_APPRAISAL_CEREMONY.md` stays). Not yet used: pierce, Divine Verdict, Spirit Power (step 2c).
