# Devil Pack: design files for the Devil Contract system

The answer to `_SPEC.md` (the owner's brief). It covers 65 devils from 9 series groups: Black Clover, Chainsaw Man, Black Butler, Blue Exorcist, Tensura, Dororo, Berserk and Fairy Tail. The order is Black Clover first, then the others by rank.

| File | What it is |
|---|---|
| `devils_index.json` | One entry per devil: rank, points, magic and wiki source |
| `magic_<id>.json` (65) | Each devil's contract magic: theme, colours, the buff to the holder's own magic, its arts and its ultimate |
| `looks_<id>.md` (65) | The darkened grimoire, devil form, a VFX brief per art, and icon briefs |
| `image_prompts.md` | Ready-to-paste prompts for every devil: cover, emblem, VFX sheets, full body |
| `rules_and_budget.md` | Capacity, **pack-wide rules** (control immunity, time stop, instant kills, summons and more), balance table, conflicts, research gaps, **owner decisions** |
| `merge_lines.md` | Offer, result and tooltip lines for every High and Supreme devil |
| `_notes_by_series.md` | Each writer's full notes and the source line for every devil |
| `_HOUSE_RULES.md`, `_SPEC.md` | The rules every file was written to |

Checked by script:
- Ids and magic ids are unique, and no art id is shared between devils.
- Points match the rank, and art counts match too (Low 3, Mid 4, High 6, Supreme 8, with an ultimate for High and Supreme).
- Every art has a cooldown and hits at most 8 targets.
- No art uses hunger.
- Merge lines are at most 140 characters.

Sources: English fandom wikis through the MediaWiki API (fetched 2026-12-11), summarised in our own words. Guesses are marked "NOT CANON, design guess".
