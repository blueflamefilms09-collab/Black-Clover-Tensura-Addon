# Fluffy wolf tails for Winterfang and Fenrir (Blender, not wired)

Files per character (`winterfang/`, `fenrir/`): `tail.png`, `tail_side.png`, `mock.png` (tail on a grey PLACEHOLDER body for scale only, not the real skin), `tail.glb`. Script: `tools/blender/gacha_wolf_tails.py <id>`. `overview.png` shows both on the placeholder.

- **Build:** Minecraft style: a chain of 11 overlapping faceted blobs along a curling arc (thick in the middle, tapering, pale tip) covered with small faceted fur puffs (5 to 7 per ring), flat shading, 16x16 nearest-neighbour pixel textures. First tries with pyramid tufts looked like a spiky urchin / ice shards, so the final uses soft puffs.
- **Colours:** Winterfang: snow white with pale-blue puffs and a white tip. Fenrir: silver-grey with slate-blue puffs and a pale tip.
- **Attach point:** the empty `tail_root`, the back of the body at about 10 px above the feet (0.62 block) and 2 px behind the torso. The glb has a gentle keyframed sway (about 9 degrees, 48-frame loop) on that root.
- **Replaces:** the stepped cube tails in the skin parts (`tools/npc_skin_kit/make_gacha_bases.py`, `body_parts.geo.json`), which stay for now (rule 2); when approved, drop the cube tail and attach this mesh as a rendered part on the body.
- **Cost:** about 60 to 90 low-poly objects each, roughly 150 KB per glb as exported; after baking to the mod's model format it should stay under 0.5 MB per tail. Render cost when implemented: one model per wolf NPC, sway as one bone rotation, far NPCs skipped.
- **Honest limits:** it is faceted fluff, not soft fur; the texture is pixel-noise fur; nothing was seen in a game; not shown on the real skin (the placeholder body is only for scale); the glb must be baked to the item/entity model format before use.
