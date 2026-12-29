# House rules for every writer of the Devil Pack (read with _SPEC.md)

## Where things go
- Per devil, in `D:/-Black Clover Tensura Addon/claude-knowledge/devil_pack/`: `magic_<id>.json` and `looks_<id>.md`.
- Per series, in `devil_pack/_parts/`: `<series>_index.json` (array of index entries, the spec's shape), `<series>_prompts.md` (the image_prompts section for your devils), `<series>_merge.md` (merge lines for your High/Supreme devils), `<series>_notes.md` (balance-table rows as a markdown table, conflict notes, cannot-research list, needs-owner-decision list, and a source line per devil). The lead merges the parts into the final files.

## Research
- Fetch wikis with the MediaWiki API, never by scraping HTML, and never spoof a browser to get past 402/403:
  `python -I C:/Users/Marcu/AppData/Local/Temp/claude/97bcab1ece288419/1c6dd29e-0026-4904-b8d5-cb564ef64612/scratchpad/wk/fetchw.py <api_url> <outdir> "Page_Title" "Page_Title2" ...`
  Search titles with `<api_url>?action=query&list=search&srsearch=...&format=json` via curl.
- API urls: blackclover.fandom.com, chainsaw-man.fandom.com, kuroshitsuji.fandom.com, aonoexorcist.fandom.com, tensura.fandom.com, dororo.fandom.com, berserk.fandom.com, fairytail.fandom.com (all `https://<host>/api.php`). Japanese fallback: ja.wikipedia.org/w/api.php or the ja fandom.
- Put raw wikitext in your own scratch folder under `.../scratchpad/wk/devils/<series>/`, not in devil_pack.
- Summarise in your own words. No quotes over 15 words. "canon_source" is "english wiki", "japanese wiki" or "memory"; anything not on the wiki is marked "NOT CANON, design guess".

## Ids and ranks
- `id` is lowercase snake_case and unique across the WHOLE pack. Clashes: Black Clover Astaroth = `astaroth`; Blue Exorcist Astaroth = `astaroth_be`; Blue Exorcist Lucifer = `lucifer_be`. Prefix nothing else.
- `magic_id` = `<theme>_<id>` (e.g. `gravity_lucifero`), unique.
- Rank: **supreme** = rules a whole world/hell layer or is a top-tier being in its series (BC underworld rulers, Tensura Primordials, God Hand, Satan-tier); **high** = named top-tier devil below that; **mid** = strong named devil; **low** = minor devil. Capacity points: low 1, mid 2, high 5, supreme 7 (do not change; argue in notes if you disagree).
- Art counts: low 3, mid 4, high 6 + ultimate, supreme 8 + ultimate.
- `world` values: black_clover, chainsaw_man, black_butler, blue_exorcist, tensura, dororo, berserk, fairy_tail.

## Art rules (from the spec, restated)
- Bounded: max_targets <= 8, summons <= 6, a cooldown on everything, no per-tick world scans, no block destruction except a named ultimate and then cosmetic/restored, NO hunger effects. One-line `worst_case_cost`.
- Build only from: melee cones, projectiles, beams, auras, dashes, summons, status effects, zones, shields, teleports.
- Time-stop / mind control / instant-kill style canon powers: make them bounded (short, capped, boss-immune or reduced vs bosses) and flag them in your notes' conflict list.
- Status effects use vanilla names (slowness, weakness, wither, blindness, levitation, glowing, mining fatigue, poison, darkness, nausea, resistance, strength, speed, regeneration, absorption, fire). Never hunger.

## Shared visual style (so all devils match)
- Image prompts, painted: start with `painted concept art, dark fantasy anime style, dramatic rim lighting, plain dark background,` then the subject.
- Pixel prompts: start with `pixel art, 32x32 grid, crisp 1px outline, 3-colour palette plus black, no anti-aliasing, transparent background,` then the subject.
- Grimoire cover prompts: `front view, flat, centred, book cover only, transparent background feel`.
- Darkened grimoire family look (keep for all, vary per devil): blackened leather or the devil's material, cracks that glow in the devil's accent colour, the five-leaf clover drawn in the devil's style (Supreme: the Black Magic version, a five-leaf of pure black with the accent glowing only on the edges), the devil's sigil as the central emblem, page edges tinted primary colour.
- Colours as #RRGGBB.
- No real people; canon characters only described by their own looks.

## Voice
- Merge lines: dark, in character, <= 140 characters each.
- Write plainly; no filler.
