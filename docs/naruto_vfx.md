# Naruto VFX (6.4.0): Chidori, Kamui space ripple, Shadow Clone smoke

`NarutoLayer` (shapes `NARUTO_CHIDORI`, `NARUTO_RIPPLE`, `NARUTO_CLONE`, appended after `KI_TRAIL`), built from the Ki textures (no new texture). Previews (python rasteriser over the real layer, not game screenshots): `docs/previews/naruto/`. Cost: Chidori about 40 quads (hand) or 62 (thrust), Ripple about 56, Clone about 9; looks only; `saiyan.classicVfx` draws nothing. The Time Magic VFX is untouched.
Nothing sends these shapes yet: the Chidori, Shadow Clone and Kamui-entry hookups come with the skills, after the owner's critique of these looks.

## 6.5.0 hooked up (docs for the skills)
Sharingan modes 5-7 (`Chidori`, `Shadow Clone`, `Genjutsu`), Mangekyo modes 9-11, Kamui modes 18-20 (all via `skill/NarutoArts`). Passives while the eyes are open: Dynamic Vision (clears Blindness, Darkness, Nausea) and, from 2 tomoe, Chakra Sight (outlines up to 16 hostile mobs within 12 blocks for 2 s, once a second). The Kamui vortex and the way out now play the space ripple.
Chidori: lunge up to 10 blocks at the first creature in sight, 36 raw through the balance law, 20 s rest, about 2 % of magicules. Shadow Clone: up to 2 clones of you for 30 s (a Real Double with the "(Shadow Clone)" name tail: not mirrored, no glass, no rays, 1 health so one hit pops it into smoke), 10 % of magicules each, 15 s rest. Genjutsu: Blindness, Slowness III, Nausea on one foe within 24 blocks (eyes open), 25 s rest.
Cost: one ray per cast, one 48-block box query per clone cast, one 12-block box query a second while the eyes are open. Not seen in a game. Not built: Copy, Tsukuyomi, Sasuke kit.
