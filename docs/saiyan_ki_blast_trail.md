# Ki Blast, Rapid Barrage and the Flight Trail (5.12.0)

**New vs replacement (rule 5).** Ki Blast and Rapid Barrage are one effect (`KI_BLAST`, power 1 = one orb, 2 to 8 = a volley) that already existed: they are REPLACED by a new look, the old looks stay behind `saiyan.kiBlast2 = false`. The Flight Trail did not exist (only motes at the burst dash): it is NEW (`KI_TRAIL`).

## What you see
- **Ki Blast**: a flash and an opening ring at the hand; a pulsing white-hot orb in a saturated halo with a slow swirl and a star flare; a tapered streak behind it and three ghosts of the orb along the line; the pop is a star flash, a ring facing back along the shot, four sparks flung back off the surface and a dust puff.
- **Rapid Barrage**: the same orb smaller (0.75) and lighter, one every 1.2 ticks, each landing off the line a little with a flash and sparks; the last one lands with the ring.
- **Flight Trail**: while flying, a ribbon in the form's ki colour with a hot core, three speed lines and two glows behind the flyer, fading in 14 ticks; the burst dash is wider and adds a flash and a ring.

## Settings
- Client `anime_multiverse/saiyan-look-client.toml`: `saiyan.kiBlast2` (default true). false: the older Ki Blast look (Roblox-style toolkit or 3.x), no trail. `saiyan.classicVfx = true` still shows only the old particles.
- Server `flight.trail` in the Saiyan config (default true): false = no trail packets are sent.

## Cost (rule 11)
- Client: Ki Blast at most 35 quads (one orb) / 76 (eight orbs), engine cap 100; a trail piece 8 quads (burst 25), at most 5 live per flyer = 57; `ctx.seg` thins rings by distance and particle setting. No per-frame state, no cleanup needed.
- Server: at most 5 small packets/s per moving flyer, only to players within 96 blocks, through the per-tick effect budget (`maxEffectPacketsPerTick`); a hover (under 0.8 blocks per look) or a teleport (over 14) sends nothing; per player state = 3 doubles in the run record, reset when the flight ends.
- Pure numbers: `vfx/KiBlastMath`, pinned by `KiBlastMathTest`; self-test prefix `saiyan.kivfx`.

## Honest caveats
Not seen in a game (the session has none). No new textures: the existing `ki_*` textures are used, so nothing needed painting.

## Preview
`python tools/vfx_preview/preview.py ki_blast ki_blast_old ki_barrage ki_barrage_old ki_trail ki_trail_burst` (headless; `ki_*_old` draw the older look). Sheet: `docs/previews/ki_blast_trail_5_12_1.png`.
