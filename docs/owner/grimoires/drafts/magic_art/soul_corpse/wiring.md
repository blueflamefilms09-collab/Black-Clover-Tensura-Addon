# Soul Corpse Magic: wiring

Class `SoulCorpseSpells` (art name `soul_corpse`, book `book_soul_corpse`). 21 pages drawn; `ultimate_soulcorpse` left to the ultimate system.

## To plug in

1. `SoulCorpseSpells.java` -> `vfx/client/flow/` (uses `SoulCorpseFlow` for `attribute_bolt` and `attribute_field`).
2. `MagicArts.ALL`: `Map.entry("soul_corpse", SoulCorpseSpells::new)`.
3. `assets/anime_multiverse/paint_figures/soul_corpse_*.txt` (11 files) -> same folder of the repo; `tex/magic_kit_draft.png` is the kit sheet they are painted on
   (install it the way the other magics' sheets are installed). Sources: `models.py` (tools/blender/spell_lib, run in Blender's `bpy` 5.3).
4. Add to `spell_arts.txt`:

```
@ soul_corpse book_soul_corpse
attribute_bolt SOUL_CORPSE_FX1=hide +cast@28:24
attribute_cut SOUL_CORPSE_FX1=cast
attribute_field SOUL_CORPSE_FX2=zone SOUL_CORPSE_FX1=hide
attribute_domain SOUL_CORPSE_FX3=zone! SOUL_CORPSE_FX1=hide
attribute_guard SOUL_CORPSE_FX2=zone SOUL_CORPSE_FX1=hide
corpse_reanimate SOUL_CORPSE_FX1=burst:24 CORPSE_RAISE=zone
corpse_marionette SOUL_CORPSE_FX3=zone! SOUL_CORPSE_FX1=hide
corpse_swap SOUL_CORPSE_FX3=zone*1.4! SOUL_CORPSE_FX1=hide
corpse_legion SOUL_CORPSE_FX2=zone SOUL_CORPSE_FX3=hide SOUL_CORPSE_FX1=hide
corpse_jimmy CORPSE_RAISE=zone
corpse_david CORPSE_RAISE=zone
corpse_alfredo CORPSE_RAISE=zone
corpse_carl CORPSE_RAISE=zone
corpse_michael_caesal CORPSE_RAISE=zone
true_soul_corpse CORPSE_PACT=zone SOUL_CORPSE_FX1=hide
grasping_dead SOUL_CORPSE_FX3=zone*1.2!
corpse_bone_rattle SOUL_CORPSE_FX1=cast*1.7
corpse_puppet_strings SOUL_CORPSE_FX1=cast
corpse_death_rattle SOUL_CORPSE_FX3=zone*1.2! SOUL_CORPSE_FX1=hide
corpse_revenant_rush SOUL_CORPSE_FX1=cast
soul_abductor SOUL_CORPSE_FX2=zone*3 SOUL_CORPSE_FX1=hide
```

Note on `SOUL_CORPSE_FX1`: it is both the caster's cast circle (follows him, 12 ticks, ends at his eye) and the beam of the line and volley pages.
Where `FX1=cast`, the drawing shows nothing when the length is under 3 blocks, so the circle disappears and only the beam is drawn.
`corpse_reanimate` draws that circle as `burst` (the grave lantern); its origin is at the caster's feet, and the code takes it as such
(the film sheet therefore shows that one row a block too high).

## Per spell

Colour sent everywhere: 0xFF6C7899 (CORPSE_RAISE and CORPSE_PACT the same). "circle N" = `castCircle(N)`: FX1 following the caster -> eye, 12 ticks, power 0.6*N, delay 0.

| id | server sends today | what replaces what | server would have to send in addition | source |
|---|---|---|---|---|
| attribute_bolt | circle 1; prop SOUL_CORPSE_1 (nail) 1.9/tick, 22 ticks; on hit FX3 at->at+1, 20 ticks, 0.6 | extra `cast` eye->aim (28): nail, threads, two crosses. Circle hidden. The hit effect stays | nothing; optionally do not render the nail prop (two nails show now, slightly out of step: prop 1.9/tick, drawing about 2.3/tick) | mod's own (approved SoulCorpseFlow) |
| attribute_cut | circle 0.8; FX1 eye-0.2->end (14), 16 ticks, 1.4 | FX1 = `cast`: four puppet crosses with string curtains, yanked back | nothing | mod's own |
| attribute_field | circle 1; FX2 aim->+1, 120 ticks, r 5; five prop hands | FX2 = `zone` (approved Grave Field). Circle hidden. Props stay | nothing | mod's own (approved) |
| attribute_domain | circle 1.2; FX3 feet->+1, 28 ticks, r/3*1.3 = 3.47 | FX3 = `zone`: four tomb gates, rings of graves, souls, out to 8. Circle hidden | nothing | mod's own |
| attribute_guard | circle 1; FX2 feet->+1, 24 ticks, 1.6 | FX2 = `zone`: rib cage and four coffin lids. Circle hidden | nothing (a worn shell for the 9 s of the buff would be a separate worn form) | mod's own |
| corpse_reanimate | circle 0.8; CORPSE_RAISE body->+2, 34 ticks, 0.8..2.2 per body | circle = `burst` (grave lantern over the caster, 24 ticks); CORPSE_RAISE = `zone` (headstone, two dead fists, soul diving in) | nothing | en-wiki Soul Corpse Magic (search summary); design own |
| corpse_marionette | circle 1.2; FX3 caster feet->+1, 20 ticks, 0.8 | FX3 = `zone`: the great cross hauls strings out of an open grave, round the caster | better: send FX3 at the puppet's spot (2 blocks from the caster) | mod's own |
| corpse_swap | circle 1; FX3 OLD spot->+1, 20 ticks, 0.9; decoy prop (end: FX3 0.6) | FX3 = `zone`: coffin claps shut, two chasing arrows | a `cast` old body -> new body (20 ticks) would also show the pale after-images (already drawn in `cast`) | mod's own |
| corpse_legion | circle 1.5; FX3 feet, 36 ticks, 1.6; FX2 feet, 60 ticks, r 8; prop hands | FX2 = `zone`: four coffins stand and open, eight dead arms. FX3 and circle hidden. Props stay | nothing | mod's own |
| corpse_jimmy | circle 1; CORPSE_RAISE at the body, 40 ticks, about 1.2 | `zone`: No. 4, loose bandages, gold spiral eyes, five cursed bullets | the entity's later bullets are WIKI_MAGIC_CAST (not page tagged): unchanged | en-wiki No.4 - Jimmy (search summary); spiral eyes from the mod's description |
| corpse_david | circle 1.4; CORPSE_RAISE 40 ticks, about 3 | `zone`: No. 3, two muddy-water tentacles, mud slam | his ground slam (every 8 s) has no page tag: unchanged | en-wiki No.3 - David (search summary) |
| corpse_alfredo | circle 1; CORPSE_RAISE 40 ticks, about 2 | `zone`: No. 2, four stone pylons with chains, blue fire, lightning | nothing | en-wiki No.2 - Alfred (search summary, lightning); chains and blue aura from the mod |
| corpse_carl | circle 1; CORPSE_RAISE 40 ticks, about 1.2 | `zone`: No. 1, eight barrier diamonds and the eye of his ornaments | nothing | en-wiki No.1 - Carl (search summary: barrier magic, diamond ornaments) |
| corpse_michael_caesal | circle 1.4; CORPSE_RAISE 40 ticks, about 1.2 | `zone`: No. 0, two coffins crash into one, wind cyclone and stone spikes | nothing | en-wiki No.0 - Michael Caesal (search summary: wind and spike magic of two captains) |
| true_soul_corpse | circle 1.2; CORPSE_PACT follow, 100 ticks, 1.6; CORPSE_RAISE per re-raised pet; flash on pay-out (untagged) | CORPSE_PACT = `zone`: contract seal, six candles, the pledged soul chained to three skulls. Circle hidden; pets keep the old rise | nothing | mod's own pact (Rades' magic) |
| grasping_dead | circle 1; FX3 aim->+1, 24 ticks, r/3 = 1.17 | FX3 = `zone`: eleven dead arms punch up and clutch | nothing | original (pages15_batch3) |
| corpse_bone_rattle | circle 0.9; three FX1 eye->eye+d*20, 14 ticks, 0.6; FX3 0.35 per hit | each FX1 = `cast`: a whirling thigh bone with knuckle bones, so the three fly in the server's fan | nothing; the drawing does not stop at a hit (the old trail did not either) | original |
| corpse_puppet_strings | circle 0.8; FX1 eye->end (12), 18 ticks, 1.2 | FX1 = `cast`: two dead hands lash six hooked strings and reel in | nothing | original |
| corpse_death_rattle | circle 1; FX3 feet->+1, 24 ticks, r/3 = 1.67 | FX3 = `zone`: eight screaming skulls, rings of sound. Circle hidden | nothing | original |
| corpse_revenant_rush | circle 0.6; FX1 old+1->new+1 (8), 12 ticks, 1.0 | FX1 = `cast`: the wrapped revenant tears down the path, claw marks | nothing | original |
| soul_abductor | circle 0.9; FX2 feet->+1, 30 ticks, r/3 = 3 | FX2 = `zone` x3: the open grimoire calls six souls home from 9 blocks. Circle hidden | to dive into the real allies: one effect per healed player | en-wiki Soul Abductor (search summary) |

The wiki pages could not be fetched directly (HTTP 402); the facts above come from search-result summaries. The Japanese wiki gave only names.

## Cost

Looks only; no new packets except the one `+cast` of `attribute_bolt`. Faces per drawing: legion 2151 (cooldown 90 s), domain 1687, david 1654, grasp 1582,
field 1541, michael 1434, pact 1298, the rest under 1200; bone rattle 283 x 3, reanimation raise 398 per body (server caps the bodies).
