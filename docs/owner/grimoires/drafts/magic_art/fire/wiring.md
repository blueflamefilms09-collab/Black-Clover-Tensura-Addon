# Fire Magic drawings (class FireSpells). The table of effects is rows.txt.

Files: `FireSpells.java`, `assets/anime_multiverse/paint_figures/fire_*.txt` (7 figures, from `models.py`), `tex/magic_kit_draft.png`. No own picture.
Not drawn: flame_armour, spirit_channeling, spirit_dive, ultimate_*.

## Needs code
- exploding_fireball: the burst (22 ticks, power 1) on the Tensura fire ball's impact; the entity keeps its own look until hidden.
- sol_linea: the burst (16 ticks, power 0.45) on each pierced target; the Tensura fire lance keeps its own look until hidden.
- leo_rugiens, crimson_lion_king: hide the render of the FlameProps lion (the drawing has its own lion).
- phoenix_flare: hide the render of the FlameProps phoenix.
- leo_parma: the paw stands where the foe was; it does not follow him (he is slowed to a crawl).

## Sources
Black Clover wiki (Magna Swing page, mirror); TV Tropes (Mereoleona); repo docs/magic/basic_grimoires.md, character_spells.md, character_spells_gold.md.
No wiki page found for Calderos and Crimson Lion King (own design).

## Not happy with
- From straight behind, the lion of Leo Rugiens and Spiral Flame's drill are mostly hidden by the caster once they are far.
