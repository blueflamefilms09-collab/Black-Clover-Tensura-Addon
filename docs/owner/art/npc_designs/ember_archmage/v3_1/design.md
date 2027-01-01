# Archmage of Embers v3.1 - v3 plus the owner's new NPC rules (proposal, NOT wired)

Keeps everything in `../v3/design.md` (Cinder Regalia armour, real-fire sprites, idle/combat/card stances, Emberwake staff + particles; v2, v3 and the original are all kept). Script: `tools/blockbench/gacha_new/ember_archmage_v31.py` (outputs `ember_v31_*`). Previews here: `bare_*` / `armour_*` x card/idle/combat.

## Rules from docs/owner/art_style_notes.md and how they are applied
- **No fingers**: hands are plain player-model hands; there are no finger cubes anywhere.
- **Hair attached to the head, not the armour, correctly layered**: a hair cap sits on the head; the back hair is three hanging segments (`hair_seg1..3`, each its own bone) placed OUTSIDE the cape/collar (z > 4.6) so it never clips or shows through armour, with or without armour. Cheap physics when implemented: each segment sways about its top pivot with small sine offsets driven by the NPC's movement (segment 1 about 3 deg, 2 about 5, 3 about 8), a few bone rotations per NPC per frame, no allocation, skipped beyond 24 blocks.
- **Aura attached to the armour**: the circlet flames, the card-pose palm flames and the bracer flames exist ONLY with armour on and disappear when it is off. Without armour there is no aura; only the combat-stance spell fireball is shown (a cast effect, not an aura). The orb flame belongs to the staff item.
- **Underclothes, never inappropriate**: she is a woman, so armour off = cream t-shirt with a small flame print (short sleeves) + crimson leggings, bare feet. Never shirtless. (The v2/v3 bandeau and loin cloth variants are replaced in v3.1.)
- **Idle + combat stance**: kept (card, idle, combat) for both states.
- **Armour swap/enchant**: the armour layer is separate from the body (undersuit + plates + cape + circlet), so it can be swapped; enchant data lives in the NPC data when wired (not part of this art step).
- Male six-pack rule does not apply to her (kept for the male NPCs).

## Cost, scores, limits
- Under 1 MB if approved (sheets are tens of KB). Not seen in a game; `.bbmodel` script-written (rule-15 fallback) and rendered in real web Blockbench.
- Self-score: bare/underclothes 6.5/10 (reads as a normal human now), armour 6.5/10, fire 6.5/10. Hair segments are flat slabs (no flowing strands), tee print is 3x4 pixels.
