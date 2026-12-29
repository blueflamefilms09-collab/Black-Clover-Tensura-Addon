# Nameless (the Lich, "Reincarnated as a Sword" S2) - current look, score, redesign proposal (NOT wired)

## 1. Current look (`LichBossEntity` / `LichRenderer`, Linked Worlds)
Vanilla skeleton model (`HumanoidModel` / `ModelLayers.SKELETON`) scaled 1.5x, one 64x32 texture `dungeon_lich.png`: flat purple tunic with a gold stripe, grey bone head with a gold band, two violet eye pixels, bone feet. No extra layers, no weapon, no glow, no crown/robe volume.
Previews (`front.png`, `three.png`, `back.png`, `current_all.png`) are the real game layout + real texture rendered in web Blockbench (script `tools/blockbench/gacha_new/nameless_current.py`; game applies a 1.5x scale, the preview is unscaled).

## 2. Honest score vs the new NPC designs: 2 / 10
It is a recoloured skeleton: no silhouette, no robe, back is an empty purple rectangle, nothing says "Lich boss". The new NPC designs (winterfang, etc.) have 100+ cubes, signature poses, weapons and glow. Below standard -> redesign proposed.

## 3. Redesign proposal (previews in `redesign_proposal/`, 69 cubes, `tools/blockbench/gacha_new/nameless_redesign.py`, rule-15 fallback: script-written .bbmodel, rendered in real web Blockbench)
- Tall gaunt silhouette (~44 px with crown vs 32 now), tattered violet-black robe with gold hem bands and ragged hem, open front showing a ribcage and a glowing spine, gold sash with hanging tail.
- Open hood shell (back, cheeks, brow) so the bone face with violet eyes always reads; broken floating gold crown (ring + 6 spikes, violet gem).
- Spiked gold-rimmed pauldrons; long bone hands, left palm up holding a violet soul-flame; soul wisps floating around the hem.
- Signature pose: staff planted in the right hand, left hand raised, palm up with the soul-flame (the "Dungeon Master offering a deal" pose).
- **Weapon (to do in Blender, rule 14): "Hollow Sovereign's Sceptre"** - bone-and-black-iron staff, skull-crown head with four horns and a hovering violet gem. Engravings (rule 6): magic_interference, severance, barrier_piercing (see `item/WeaponEngravings.java` when wired). Abilities: 1) **Name Erased** - marks a target; their skill list is hidden and one random skill is sealed for 10 s. 2) **Dungeon Collapse** - ring of grasping bone hands rises in a radius and roots enemies. 3) **Soul Ledger** - drains a little HP from every marked enemy and heals the Lich.
- AAA VFX description (no code): Elden-Ring-grade - on cast the room desaturates, a slow violet shockwave ring crawls across the floor carrying drifting rune glyphs, bone hands erupt in staggered waves with dust and soul-motes pulled upward into the gem; the crown fragments rotate slowly and flare on each hit; heavy low-frequency audio swell, 3-frame hit-stop on Dungeon Collapse.
- Not in the proposal: animation, armour layer, boss AI changes, wiring. Final model would be a Blockbench entity (geo/animation), staff from Blender.
- Honest limits: cube hands/fingers are crude, robe hem is cubes, glow is bright pixels. Self-score of the proposal: 5 / 10 (clearly above current, not yet at the best NPC designs).
