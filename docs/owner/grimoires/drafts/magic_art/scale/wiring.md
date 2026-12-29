# Scale Magic drawings, wiring

Class: `HqScale.java` (package vfx.client.flow, all 16 pages of book_scale, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier `ScaleSpells.java` hand-over.

Figures and picture: `models.py` (Blender). The gavel, block, weight, column, wyrm, wing and kite are the earlier ones;
new are the balance (scale_post, scale_beam, scale_pan) and the colour swatches in the bottom rows of `tex/magic_kit_draft.png`.

Needs code (nothing done, looks only):
- Every cast sends SCALE_FX1 worn at eye height (the cast circle): a tiny balance in the hand on cast pages.
- Scale Serpent and Scale Shield: the props keep their old geo models, and SCALE_FX3 from their bites and blocks the old look.
- Scale Mail and Scale Guard do not end early if the buff is removed.
- Server faults noted earlier and still true: Scale Domain is a nova at the crosshair (up to 24 blocks) though described as
  round the caster; the volley's trail is sent 16 blocks while bolts fly 22; Rebalance says a sixth, the code heals 0.15.

Sources: fandom Damnatio Kira page (not fetchable; search summaries), epicdope magic ranking summary, the mod's ScaleFlow.
Canon: balance scales that level magic (Scale Regulate, Scale Dominate). The other pages are the mod's own. Japanese search: nothing.

Not happy with: the pans read thin from 12 blocks; Weight Volley's hits are small at range; Weightless Step shows only the
wing tips in first person. Stills only: movement, sound, feel and multiplayer were not checked.
