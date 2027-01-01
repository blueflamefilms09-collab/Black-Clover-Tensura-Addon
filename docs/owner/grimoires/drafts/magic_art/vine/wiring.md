# Vine Magic drawings

Class: VineSpells.java (15 pages). Rows: rows.txt. Preview: sheet.jpg (film tool only, not seen in the game).

## Figures and pictures used
- Blender (models.py, run by build.sh): vine_dart 107 faces, vine_hook 97, vine_serpent 207 (jaw joint), vine_bloom 372 (six petal joints), vine_bud 46.
  The .txt files go to assets/anime_multiverse/paint_figures/.
- tex/magic_kit_draft.png: the atlas of those figures plus swatches in the bottom 64 rows (vine bark, two leaves, petal, moss, soil, thorn wood, white).
  It has to ship as this magic's kit picture (the class uses MagicMesh.NAMES.length - 1).
- The vines, leaves, flowers, moss and clods are built in Java on those swatches (not Blender or Blockbench models).
- Shared textures: SOFT, STREAK, SPARK.

## Cost (worst case per drawing, client only; no server change)
Cast 1162 faces, zone 1958 (overgrowth), burst 942. Hit drawing per foe on Vine Whip 565 (at most 8 foes). No extra packets: the rows add no effects.

## The small cast circle
Every cast also sends the zone shape at the caster's feet (castCircle, and the 14 tick armour shimmer). On pages whose zone shape is the real spell
(attribute_field, attribute_domain, strangling_bloom, lash_barrage, vine_whirl) the class draws a small ring of shoots for it instead
(told apart by 22 ticks or less, and under 1.79 wide except on the whirl). On the other pages rows.txt hides it.

## Needs code
- Vine Serpent, Thicket Wall and Lash Barrage: the props (variants 0, 2, 1) keep their old models; only the birth and the barrage round the caster are new.
- The end burst a vine prop sends when it expires (VineProps end) is sent outside the cast, so it keeps the old look.
- Strangling Bloom stays where the target stood; it does not follow a target that is moved.
- Thorn Mantle: the drawing lasts 200 ticks by time and does not end early if the effect is stripped.
- Thrashing Vines is drawn as a cast from the eye along the look, so it tilts with the pitch; a level ground version needs the shape sent flat.

## Sources
- Black Clover fandom (English), "Vine Magic", read through a web search summary (the page itself answered HTTP 402): makes and controls vines, drains mana;
  one canon spell, Bind Vine (a buried trap that springs up, entangles and drains). No .github/wiki copy; Japanese search found nothing.
- All 15 pages here are the mod's own spells: drawn from the server code and docs/magic/pages15_batch7.md, docs/attributes/vine_rebuild.md.

## Not happy with
- From straight behind, the hits (dart, whip catch, sapping) sit partly behind the caster and read smaller than from the side.
- Thicket from the side reads as a dense heap of upright strands; the arches are hard to pick out.
- Vine Swing cast: little is left near the caster after the reel starts (only falling leaves).
- Lash Barrage and Vine Whirl put large leaves and vines close to a third person camera behind the caster.
- The thrown pod and the bloom-cast tendril are small at long range.
- Vine Serpent's birth head may overlap the old prop model for a moment.
