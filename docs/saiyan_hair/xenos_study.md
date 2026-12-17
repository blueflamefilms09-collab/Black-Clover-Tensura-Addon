# Study note: how the Tensura: Xenos addon builds hair (method only)

Source: the CurseForge file of "Tensura: Xenos" (the page itself is behind Cloudflare, so the file was fetched through the public file API and the forgecdn edge URL). Licence: **All Rights Reserved**. Taken: the method below. **Not taken: any model, texture, number, name or line of code.**

What the addon does (as read from its model classes and textures):
* The hair is a scalp piece plus strands grouped by region (front, sides, back, top).
* Each strand is a short chain of 3 to 5 cubes, each smaller than the one before it (tapered), nested so a joint turns every cube after it.
* The joints bend along an arc, so a long strand curls instead of standing as one box; each joint can sway on its own.
* One small, flat-shaded texture, tinted by the race colour.

What this mod did with it (5.9.0): its own layout formulas for seven Saiyan shapes (`saiyan/StrandHair`), its own painter (`client/aura/StrandHairModel`), its own neutral skin (`tools/gen_saiyan_strand_hair.py`), sway and growth from the existing `SaiyanHair` rules.

Not fetched / not done: the addon's Great Ape / moon parts (the owner decided no ape forms), its tail (the existing monkey tail stays).
