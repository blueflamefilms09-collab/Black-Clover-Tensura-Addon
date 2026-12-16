# Lane NAMELESS: Nameless, King of the Dead (the Lich) - handoff

Branch `claude/lane-nameless`. Scope now: spec stages 1 and 2 only (model). Not wired into the mod. Owner decisions: rank S, ONE ISLAND COPY PER GROUP,
players without Shishou can also break Untouchable (3 furnace cores / non-sword route), redesign approved (replacement of the Dungeon Master Lich
`LichBossEntity`: old class and ids stay registered, the new boss is added next to it, rules 2 and 5). Style: Minecraft-blocky, cube-built, pixel texture, high quality.

## Tools (rule 15, honest)
- Body, robe, crown, hair, chains, hands, sceptre: **Blockbench-format cubes written by script** (`tools/blockbench/nameless/`), rule-15 fallback (no human in the app). Every render is the real web Blockbench opening that file (`shot.js`, headless Chromium).
- **Blender is not installed in this session**, so nothing is Blender-made. The sceptre is cube-built too (stays Minecraft-looking).
- Facing: front = -z. Character right (`*_r`) = -x. Scale 1 unit = 1/16 block, 3.2 blocks incl. crown (51 units), hitbox 1.0 x 3.0, floats 0.3 above floor (renderer offset).

## Stage 1 (done): blockout, `docs/owner/art/nameless_current/stage1/`
Front / side / back / three-quarter renders next to a 1.875-block player reference, plus the black outline test. 71 cubes. Source: `tools/blockbench/nameless/stage1_blockout.py` -> `nameless_blockout.bbmodel`.
Bone tree + pivots (shared with stage 2; names = future animation names): root > body(0,17,0) > chest > head(0,32,0) > jaw, hair_l/r; chest > arm_l/r(+-9,28,0) > forearm_l/r(+-11,18,0); chest > chain, staff; body > robe_f/b/l/r. No leg bones (he floats).
Rest pose: arms splayed 14 deg, forearms forward 20 deg so the big hands read beside the robe.
Outline test: reads as spiked crown over a dark hood, wide ragged triangle robe, wide sleeves, staff. Weak points to fix in stage 2: hair bunches are only just visible, hands are partly hidden by the robe in the silhouette.
Merged design (spec + approved redesign): crowned skeleton in an open hood, ribcage and spine under a grey-olive robe with gold-brown trim, two cream hair bunches (spec), RED eyes (spec; the proposal had violet - owner can swap), crossed grey chains, blue-grey wrist spikes, violet soul-flame in the left hand and a violet gem on the sceptre (proposal).

## Study notes: Iron's Spells 'n Spellbooks Dead King (public sources, study only; nothing copied, no assets, no code)
Sources: minecraft-guides.com Dead King guide (fight), public GitHub 1.21 branch classes `DeadKingBoss/Model/Renderer` read as a study copy in the scratchpad only. English source, no wiki fallback needed.
**Structure.** Boss = spell-casting mob + GeckoLib model (`geo/dead_king.geo.json`), scale 1.3 in the renderer, emissive layer, own boss bar sprite and music handler, synched data: PHASE (int enum FirstPhase / Transitioning / FinalPhase), IS_OMINOUS. Server-side `BossEvent` bar shows progress per half (phase 1 bar = health above 50%, phase 2 bar = the second half, refills at the change). Goals are swapped wholesale at each phase (`setFirstPhaseGoals` / `setFinalPhaseGoals`); state saved in NBT; rejoins into final phase re-install the goals.
**Fight.** 500 hp, 15 armour. Damage taken falls with distance (full inside 8 blocks, down to 50% at 24+). Phase 1 ground: double swing (70%) and slam (long windup, wide, launch + shield disable), wither-skull volleys of 3 every 3-7 s, blood-step next to you every 5-9 s, summon dead (6 mobs every 20-30 s, once a bigger 10), spell mix (blood slash, fangs, poison arrow, blight, acid orb, siphon ray that heals), fang ward ring when crowded. At 50%: invulnerable ~7 s collapse animation (139 ticks), then an explosion hitting everything within 5 blocks, then he flies. Phase 2 air: bigger skull volleys, vex summons (4-6, through walls), blaze storm once, swoops to melee. "Ominous" variant: x2 hp, +armour, +20% damage, rifts spawning undead (cap 12 summons), root, marked summons that explode.
**Animation.** Two GeckoLib controllers: transition (`die`) and melee (`double_swing`, `slam`) with per-attack hit timestamps; extra procedural bone work in `setCustomAnimations` (jaw sine wobble, two hair bones swaying with different frequencies, torso lean bob in the air phase, legs hidden when flying). Textures swapped by phase (normal / enraged / resting corpse / ominous variants). Scale-by-group: extra hp per extra player (+40% and +10% squared).
**Ideas for Nameless (our own, not a clone):** three-phase enum + goal swap + the half-bar trick for the spec's phases 1-3 and the Last Grudge as a fourth short state; invulnerable collapse = our Untouchable break / berserk; procedural jaw + hair + chain sway in code on top of clip animations; second glow skin by phase (normal / berserk red chains); distance damage falloff is NOT adopted (spec has Untouchable instead); summons cap and per-player scaling already in the spec. Spell list stays the spec's 19 moves (Bone Fist, Chain Lash, Hell Blast, ...); the Iron's moves only inspire timing (long windup + locked marker for slams, volleys on random 3-7 s timers).

## Stage 2 (not started): finished model, textures, far copy, 6 poses, quad count, 64 px test. Waits for the owner's OK on stage 1.

## Owner rule (via main): no fingers on the hands unless the owner says otherwise. Hands stay as solid blocks (claws only if allowed later). Applies to stage 2.

## Stage 1 v2 (owner said v1 "ew", crown is good)
Rebuilt shapes, v1 kept (rule 2): `tools/blockbench/nameless/stage1_blockout_v2.py`, 242 cubes (<=1452 quads), renders in `docs/owner/art/nameless_current/stage1/v2/`.
Changes: real skull (angry brow, sockets with red eyes, cheek hollows, nose, teeth, jaw), ribcage with spine, deep peaked hood with gold-brown trim, crown kept and upgraded (10 spikes, forehead point, gem), cream hair bunches outside the hood, chain of small links crossing the chest, bone arms with big SOLID hands (no fingers), bell sleeves and robe as tapering shredded strips ending in points, heavy skull-and-horn sceptre on its own bone.
Known weak: back is a big dark hood slab, soul flame is a plain violet stick (stage 2 gives it a real flame shape), sceptre stands off to the side, texture is flat colour only (stage 2 paints it). Crown could also be redone in Blender if the owner wants (Blender is not installed here).
