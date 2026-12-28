# Size audit (release 6.16.1: jar 488 MB; cap 400 MB, rule 16)
Raw resources 1252 MB. Compressed estimate: textures ~350 MB (15,238 PNG, 120 files over 0.5 MB = 102 MB; entity/weapon 131 MB raw, djinn 48, weapon_vu 30, boss_mesh 19), weapon_meshes ~53 MB (text meshes), sounds ~27 MB, djinn data ~12 MB, animations ~9 MB, geo ~6 MB. Exact duplicates: only 2.3 MB.
Lossless steps (no content or quality change), in order: 1) PNG recompression with oxipng (sample: ~10% of PNG size; Time Magic textures skipped, rule 3); 2) quantise and binary-pack weapon_meshes text; 3) re-encode ogg at the same quality with a better encoder. Lossy steps and removals need the owner's yes (see todo_and_removals.md).

## 7.67.0: the oldest icons, book covers, devil bodies and first voice takes to the add-on
About 8.2 MB out of the main jar (2 MB `skill_old`, 1.3 MB `skill/classic`, 0.9 MB Mind Web classic, 0.6 MB old covers, 1.5 MB devil bodies, 1.8 MB first voice takes). The merges of this release add 23.6 MB and take away 23.5 MB.
Next lossless step when it is needed: the 29 upgraded looks that nothing draws any more (see `todo_and_removals.md`, "Moved out of the main jar").

## 7.66.0: 451.9 MB (over the 450 MB mark)
- Grew by 17.4 MB from 7.65.0: skins of the 36 Djinn weapons and the ten hammers (13.7 MB of files), four Blender Djinn armours (about 7 MB with their meshes), old avatar icons (0.9 MB).
- Done: the 342 new pictures recompressed with oxipng (level 6, same options as `tools/png_recompress.py`, pixels compared): 1.8 MB. The other 295 MB of pictures would give about 0.7 % more (sampled), so they were left alone.
- Next, waits for the owner's yes: the old looks still in the main jar go to the Classic Looks add-on.
