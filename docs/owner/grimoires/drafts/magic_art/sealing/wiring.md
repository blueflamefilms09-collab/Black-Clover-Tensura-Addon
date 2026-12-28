# Sealing Magic: wiring

Class `SealingSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take: `SealingSpells.java`, `assets/anime_multiverse/paint_figures/sealing_*.txt` (5 figures), `tex/magic_kit_draft.png` (the 512 kit sheet the figures' UVs point into). Source of the figures: `models.py` (Blender).

- `rows.txt` replaces the old table of effects. The basic `seal` page has no row (approved look).
- `SealFlow.java` and `SealBoxes.java` in this folder are unchanged copies of the repo files. They are only here because the compiled classes on the draw.sh classpath are stale. **Do not take them.**
- The kit sheet is named `magic_kit_draft`, as other magics' sheets are. Give it its own name (or merge) before it overwrites another, and point `KIT` at its index.
- Uses from the repo, package-private: `SealFlow.ink` and `SealFlow.lock`, `SealBoxes.one` and `SealBoxes.trinity`, `TimeFlow.strip`, `FlowParts`, `FlowSolids`, `PaintFigure`.
- `trinity_seal` draws the approved boxes itself (through `SealBoxes.trinity`). `grand_seal` uses `SealBoxes.one`. `sealing_chains` and `seal_barrier` redraw the approved chain look here (same parts: 3D links, clear ball, padlocks), so `SealFlow.chains` / `SealBoxes.ward` are not called for them and stay as the old style.
- Colour: the sent colour picks gold or blue (`SealFlow.ink`). Forbidden Seal Art stays black and red.

## Needs code
- inverse_release: only the first 3 freed friends get `SEAL_ORBIT`, so only they get the opening lock; send one for each.
- seal_stamp: end the flying stamp when its bolt hits early (today it flies its full 24 ticks).
- seal_barrier / sealing_chains keep the approved chain look; `SEAL_CHAINS` of Briar Prison has its own page and is not touched.

## Sources
English wiki (Seal Magic / Trinity Seal Magic, repo copy), ja.wikipedia character list (Inverse Release), repo docs pages15 batch 8; the rest original mod spells.

## Not happy with
- A foe 8 blocks off straight ahead stands behind the caster, so single-target seals read small from there (seal, chains, trinity).
- seal_rune_lattice: from close by the side the lattice fills the view.
- The chain, needle and trinity casts from `+cast` stop at 9 blocks; they do not follow the target.
- Only seen in the offline film.

## Seen in server code, not changed
- `grandSeal` seals every foe from `around(p, pos, 6)` with no cap: one hurt, one effect and one VFX packet each (the packet budget is the only limit).
