# Scale Magic wiring

Table of effects: rows.txt. Class: ScaleSpells (15 pages; ultimate_scale is drawn by the ultimate system, not here).
Theme: the courtroom (golden balances, court weights, gavel, bench, columns, law seals), after ScaleFlow's gold.

## Pictures used
- Paint figures (models.py, built in Blender by build.sh): scale_gavel, scale_block, scale_weight, scale_column, scale_bench, scale_wyrmhead, scale_seg, scale_wing, scale_kite.
  Copy assets/anime_multiverse/paint_figures/* and merge the kit sheet tex/magic_kit_draft.png as for the other magics.
- Kit textures only otherwise (MOON, SOFT, STREAK, RIBBON, CHAIN, SPARK). No own painted picture.

## Notes for the rows
- attribute_guard and scale_mail are worn: they use the burst part (middle of the body, ground one block lower). scale_mail runs 400 ticks, the length of the buff (the server sends 40; a mighty caster's buff is up to 600).
- scale_shield sends nothing but castCircle: +front, drawn 1.9 blocks ahead, y 0 = the caster's feet.
- scale_serpent: front, stands on the point the server sends (2 blocks ahead), its head looks where the caster looks.
- MAGIC_CIRCLE=hide on attribute_field and scale_reef hides the quiet circle under the field.

## Needs code
- castCircle of every Scale page sends SCALE_FX1 worn at eye height: the cast rows must skip the worn one (followEntity set), or a second attack drawing appears at each cast (also on field, domain, guard, reef ... pages).
- Scale Serpent: the living wyrm is still the old geo model scale_serpent (prop SCALE_1); repaint it gold or give it scale_wyrmhead and scale_seg.
- Scale Shield: the hovering shield is still the old geo model scale_shield (prop SCALE_2); give it scale_kite.
- Serpent bites and shield blocks send SCALE_FX3 from the props, not from the page: they keep the old impact unless mapped (scale_volley's stamp would serve).
- scale_mail / attribute_guard: stop the drawing early if the buff is removed (death, milk); it runs on its timer only.

## Server code faults seen
- bug (server or text): attribute_domain is described as a burst round you, but ElementBook.nova is called with atAim=true (WikiBooks), so it lands at the crosshair up to 24 blocks away.
- bug (server): scale_volley's trail is sent 16 blocks long while the bolts fly 22 (the drawing flies the real 22).
- bug (text): scale_tide's description says it heals a sixth; the code heals 0.15.

## Sources
- blackclover.fandom.com/wiki/Damnatio_Kira (page blocked with HTTP 402, search summaries only: Scale Magic makes balance scales; Scale Regulate levels magic power; Scale Dominate interferes with spells)
- epicdope.com magic ranking (search summary: a balance with weights standing for user and target)
- ScaleFlow.java (approved look), docs/magic/pages15_batch8.md (scale_dart to scale_reef are original)
- The other ten pages are the mod's own: drawn from description and code. Japanese wiki search gave nothing on the spells.

## Not happy with
- attribute_bolt: from straight behind, the gavel itself is hidden by the caster in mid-flight; the knock arcs carry it.
- scale_dart cast: the far weight is small from the caster's eye; the balance, rules and measure frames carry it.
- scale_shield: the drawing and the old shield prop stand in the same place for two seconds.
- scale_tide: the balance overhead is very large in a camera close behind.
- Damage of line and nova pages is instant; the weights of scale_dragon_tail reach the end at tick 11, the slams of domain and cyclone at ticks 4 to 7.
- Nothing seen in the game; first person was reasoned, not filmed; movement judged from five stills per drawing.
