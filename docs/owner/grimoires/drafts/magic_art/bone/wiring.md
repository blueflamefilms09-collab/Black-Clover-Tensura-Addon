# Bone Magic drawings (art "bone", book book_bone)

Install: BoneSpells.java, rows.txt, assets/anime_multiverse/paint_figures/bone_*.txt, tex/magic_kit_draft.png (from models.py, Blender).

Figures (Blender, baked): bone_spike, bone_point, bone_seg, bone_long, bone_fork, bone_rib, bone_vert, bone_skull, bone_sword, bone_drill. No own painted picture.

The server's own props (FANG, BULLET, DAINSLEIF, SLASH) keep drawing beside these; demon_sword_dainsleif draws only the cuts, the sword is the prop.
The preview sheet does not show those props.

## Needs code
- bone_spear: the drawn bullets fly on to 28 blocks or a wall even when the server's bullet stops on a creature (needs the real flight to carry the drawing).
- bone_spear: always 5 bullets drawn; the server fires 3 to 5.
- ossuary with magic.lightBoneJa off (old line attack): the radial fangs are drawn, not a line. Needs a row per mode.
- rib_cage: the cage stays at the spot where the foe was caught (he is slowed, not frozen); a follow on the target would fix it.
- bone_wall: drawn smooth at the caster's exact yaw; the blocks are grid aligned, so on a diagonal they can differ by up to about a block.
- bone_cage, bone_sprout, hit riders (lift, knock, slow): nothing drawn on the affected creature itself.

## Sources
- English wiki (Black Clover fandom) pages, read as search extracts (page fetch blocked, HTTP 402): Bone Magic, Eternal Fangs, Bone Bullets, Demon Sword Dainsleif, Spatial Rupture.
- Repo: docs/magic/light_bone_ja.md, docs/magic/pages15_batch5.md (the other spells are the mod's own, not from the wiki).

## Not happy with
- Casts straight ahead: from behind the far end is hidden along the look line; the start crown, the spurs and the hits carry them (bone_spear has almost gone by two thirds of its time).
- ossuary: the three waves look much alike; the bones toward the camera still fill the lower corners.
- bone_extension from behind reads as one bristling burst; its length shows only from the side.
- bone_cage and bone_forest use chunky large bones up close; bone_thicket reads weaker than the rest from behind.
- demon_sword_dainsleif and spatial_rupture are thin violet lines from behind (not changed).
