# Sealing Magic: wiring

Class `SealingSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take: `SealingSpells.java`, `assets/anime_multiverse/paint_figures/sealing_*.txt` (5 figures), `tex/magic_kit_draft.png` (the 512 kit sheet the figures' UVs point into). Source of the figures: `models.py` (Blender).

- `SealFlow.java` and `SealBoxes.java` in this folder are unchanged copies of the repo files. They are only here because the compiled classes on the draw.sh classpath are stale. **Do not take them.**
- The kit sheet is named `magic_kit_draft`, as other magics' sheets are. Give it its own name (or merge) before it overwrites another, and point `KIT` at its index.
- Uses from the repo, package-private: `SealFlow.ink` and `SealFlow.lock`, `SealBoxes.one` and `SealBoxes.trinity`, `TimeFlow.strip`, `FlowParts`, `FlowSolids`, `PaintFigure`.
- `trinity_seal` draws the approved boxes itself (through `SealBoxes.trinity`). `grand_seal` uses `SealBoxes.one`. `sealing_chains` and `seal_barrier` redraw the approved chain look here (same parts: 3D links, clear ball, padlocks), so `SealFlow.chains` / `SealBoxes.ward` are not called for them and stay as the old style.
- Colour: the sent colour picks gold or blue (`SealFlow.ink`). Forbidden Seal Art stays black and red.

## What the server must add for every row
- A per-spell tag (`VfxSpawn.look` / `SpellLooks.tag`). The nine page-15 seals share `SEALING_FX1/2/3`, `seal` / `grand_seal` share shapes, and `SEAL_CHAINS` is also sent by Briar Prison (green) and others. The drawing must be picked by tag, never by shape alone.
- A client setting that keeps the old look (old drawings stay available). With the new drawing on, the old layers must skip tagged effects.
- Magic circles (`castCircle`, the sealing sigil, `grimImpact`) are left as they are.

## Frames the drawing expects
- cast: drawn from `from` along `to`, len = distance, ground about 1.5 blocks below `from`.
- zone: origin on the **ground** (the server's `to` for target-bound seals), r = the sent power unless noted.
- burst: origin is the middle of a body, ground one block lower; p as sent.
- zone for spells 1 to 4 plays faster when the sent ticks are shorter than the binding needs (seal 34, grand 24, chains 34, trinity 40), so a boss (20 ticks) sees all of it. `trinity` damage lands at tick 24 and the drawing hits at 24 when ticks = 40.

| id | effects the server sends today (shape, from -> to, ticks, power, colour, delay) | takes its place | hide | server must also send | source |
|---|---|---|---|---|---|
| seal | `SEAL_ORBIT` following the caster, feet+1.35, 18, 0.8, orbit colour; `SEAL_ORB` target middle -> feet, 100 (boss 20), max(0.8, height/1.8), seal colour | zone (for SEAL_ORB, origin = `to`) | SEAL_ORB (SEAL_ORBIT on the caster may stay) | tag; `sendFollowing` the target would keep it on a walking foe | original (mod spell). This replaces the ring-orb look with two clapping seals and the locked grimoire |
| grand_seal | `SEAL_ORBIT` on the caster, 18, 1.0; per foe in 6 blocks `SEAL_BOX` middle -> feet, 80 (boss 20), max(0.8, h/1.8) | cast (for SEAL_ORBIT), zone (per foe, for SEAL_BOX) | SEAL_ORBIT, SEAL_BOX | cast: caster eye -> eye+look, 18 ticks (only the origin and ground are used; it spreads to 6) | original (mod spell); box = the approved look |
| sealing_chains | `SEAL_CHAINS` target middle -> feet, controlTicks(70), max(0.8, h/1.8) | cast, zone (origin = `to`) | SEAL_CHAINS for this tag only | cast: eye -> target middle, 10 ticks | original (mod spell); approved chain look |
| trinity_seal | `SEAL_STAR` target middle -> feet, 40, max(1, h/1.6); damage and mana drain at tick 24 | cast, zone (origin = `to`) | SEAL_STAR | cast: eye -> target middle, 10 ticks | English wiki, Seal Magic / Trinity Seal Magic (repo copy `.github/wiki/seal_magic.txt`); approved boxes |
| seal_barrier | `SEAL_WARD` following the caster, feet+1, 160, 2.4, seal colour; shots discarded within 5 blocks | zone (origin = the caster's feet, r = 2.4) | SEAL_WARD | tag only | original (mod spell); approved ball-and-chain ward, plus the fence at r = 4.7 |
| inverse_release | friends in 8 blocks cleansed; first 3 get `SEAL_ORBIT` feet -> feet+1, 26, 1.0; `SEAL_BRANCH` eye -> c+1, 20, 1.4; `SEAL_BASIC` c -> c+1, 30, 1.6 | zone on the caster (r = 8), burst per freed friend (origin = `to`) | SEAL_BRANCH, SEAL_BASIC, SEAL_ORBIT | zone: caster feet, 30 ticks, power 8, following; bursts for every freed friend (today only 3 get one) | ja.wikipedia, Black Clover character list (Secre, 封緘魔法 逆解: opens what is sealed); no look described |
| seal_stamp | bolt: `SEALING_FX1` eye -> eye+dir*~38, 24, 0.9; `SEALING_FX3` burst at -> at, 20, max(0.6, 1.5/3) | cast, burst | both | burst origin = hit point (p about 0.6). The server should end the cast effect when the bolt hits early | original (pages15_batch8) |
| sealing_needles | volley of 4: `SEALING_FX1` eye -> target, 14, 0.6 each; hit `impact` 0.35 | cast (each), burst (at each hit) | SEALING_FX1 | burst: at the body hit, 14 ticks, 0.8 (today only the generic impact) | original |
| seal_ward_mark | `SEALING_FX2` feet+0.05 -> feet+1.2, 40, 1.2 | zone (origin = feet) | SEALING_FX2 | tag; `sendFollowing` the caster | original |
| seal_rune_lattice | cone: `SEALING_FX2` eye -> eye+look*6, 14, 1.5 | cast | SEALING_FX2 | ticks 22 reads better than 14 | original |
| seal_gate_closing | line: `SEALING_FX1` eye -> eye+dir*14, 18, 1.2 | cast | SEALING_FX1 | ticks 28 reads better than 18 | wiki intro "Sealing Magic opens and closes objects" (name is the mod's) |
| protective_seal | caster: `SEALING_FX2` 50 ticks, power 3.2; each ally: `SEALING_FX2` feet+0.05 -> +1.2, 30, 0.8 (max 6) | zone (each, origin = feet, r = power; r > 1.5 adds the wide ring) | SEALING_FX2 | tag; better following | original |
| seal_sigil_burst | nova at aim: `SEALING_FX3` c -> c+1, 24, r/3 = 1.5 | zone at `from` | SEALING_FX3 | zone r = 4.5 (power*3) | original |
| seal_sigil_field | field at aim: `MAGIC_CIRCLE` at c; 8 pulses of `SEALING_FX2` at -> at+1, 16, 5/3 | zone, one for the whole field | the per-pulse SEALING_FX2 | one zone at the aim point, 80 ticks, power 5 | original |
| seal_pillars | 6 x `SEALING_FX2` at p_k = a+(b-a)*k/6 (feet), p -> p+1.4, ticks 16+2k, 0.8, all at once | zone at `from` (no server change: the rise delay is read from the ticks, 0 to 9), or cast a -> b once | SEALING_FX2 | nothing for the zone way. For the cast way (zigzag row and ground rails): one effect eye -> a+dir*12, 28 ticks | original |
| forbidden_seal_art | `SEALING_FX2` at+0.05 -> at+1, 80, 2.4; per foe `SEAL_BOX` 60 ticks; `SEALING_FX3` at -> at+1, 30, 1.6 | zone at the main target's feet | SEALING_FX2, SEALING_FX3 (SEAL_BOX on the foes may stay) | zone: feet of the main target, 80 ticks, power 5 | ja search summaries via `docs/magic/pages15_batch8.md` (Secre's forbidden art, no spell name) |

`ultimate_sealing`, `spirit_channeling`, `spirit_dive` are not drawn here (other systems).

## Cost (faces per drawing, from the last draw.sh run)
seal 1063; grand cast 1426, grand zone 1162 per foe; chains cast 1268, zone 2141; trinity 441 / 941; barrier 2186; release 1234 + 366 per friend; stamp 344 / 767; needles 330 / 483 per needle; ward mark 812; lattice 486; gate 1457; protective 1119 + 987 per ally; sigil burst 435; sigil field 1728; pillars cast 1030, zone 188 each; forbidden 2231. With the old `SEAL_BOX` left on forbidden's foes, those come on top.
No new entities, no per-tick server work. Extra packets asked for: at most 1 cast per single-target spell, 4 bursts per needle volley.
Grand Seal has no target cap on the server, so 1162 faces repeat per foe. Cap the packets (for example the nearest 8) before turning this on.

## Seen in server code, not changed
- `grandSeal` seals every foe from `around(p, pos, 6)` with no limit: one hurt, one effect and one VFX packet each.
- `inverseRelease` frees up to 8 friends but only the first 3 get an effect.
- `SEAL_CHAINS` is also sent by Briar Prison (in green), so replacing the shape's drawing would change that spell too.

## Not seen
Only the draw.sh film (fixed cameras, a dummy, no bloom or in-game light). Not seen in a running client: first person, moving targets, night, multiplayer. The side column of `seal_rune_lattice` has its camera inside the net (the cone is as wide as the camera distance), so it shows the net huge; the three views from behind are the true picture.
