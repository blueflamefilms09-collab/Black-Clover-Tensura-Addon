# Butoh Magic: wiring (nothing here is done; no damage, timing or text was changed)

Class `HqButoh.java` (19 pages). Figures: butoh_dancer, hand, sword, foot, metronome, pillar, gate, god (Blender, `models.py`).

| page | rows.txt | what the server could do better |
| --- | --- | --- |
| butoh_strike | BUTOH_FX1=cast MAGIC_CIRCLE_EXPLOSION=burst | - |
| butoh_flowing_blade | BUTOH_FX1=cast:24! | - |
| butoh_rhythm_wave | BUTOH_FX3=zone*5 | - |
| butoh_sea_god_slash | BUTOH_FX1=cast:22! BUTOH_FX3=burst | - |
| butoh_ebb_step | BUTOH_FX1=cast:18 BUTOH_FX3=front:26 | - |
| butoh_trance_dance | BUTOH_FX2=zone | - |
| butoh_tidal_veil | BUTOH_FX2=zone | - |
| butoh_undertow | BUTOH_FX2=zone BUTOH_FX3=zone*1.6 | - |
| butoh_metronome_field | BUTOH_FX2=zone BUTOH_FX3=hide | - |
| butoh_sea_god_descent | BUTOH_FX2=zone BUTOH_FX3=zone*2:44! | centre the zones on the marked spot |
| butoh_seabed_hymn | BUTOH_FX2=front:80 BUTOH_FX3=hide | - |
| butoh_dance | +zone*2.5:40 | send the dodge burst at the caster when a blow misses |
| butoh_dash_deflect | BUTOH_AFTERIMAGE=hide BUTOH_FX1=cast:16 BUTOH_FX3=burst | - |
| butoh_hand_sway | BUTOH_FX1=cast:20 | - |
| butoh_heel_stamp | BUTOH_FX3=front*3 | - |
| butoh_mirror_step | BUTOH_FX1=cast:20 | send len as the distance to the foe (drawn up to 12) |
| butoh_serpent_arm | BUTOH_FX1=cast:22 | - |
| butoh_echo_step | BUTOH_AFTERIMAGE=zone*2 BUTOH_DANCE_RIPPLE=hide | - |
| butoh_crescendo | BUTOH_FX2=hide MAGIC_CIRCLE=hide +zone*5:80 | - |

No page is left out. Burst scales were taken out of rows.txt: the bursts are sized in the class.

## Cost at most
1955 faces for one drawing (limit 2300); nothing is allocated per frame; no entities or packets added.

## Needs code
- butoh_dance: ButohDance sends BUTOH_DANCE_RIPPLE each step and BUTOH_AFTERIMAGE on a dodge; map them to butoh_dance zone (ripple) and burst (dodge).
- butoh_dash_deflect: the parry BUTOH_FX3 comes from the projectile hit event, outside the cast; it has to carry this page's id to be drawn as the parry.
- butoh_trance_dance: the buff lasts 600 ticks, the effect sent lasts 200; send 600 (or resend) if the dancers should stay.
- butoh_crescendo: the MAGIC_CIRCLE stays where cast while the field follows the caster; rows.txt hides it and draws the field with the extra zone, which follows.

## Sources
- .github/wiki/butoh_magic.txt, .github/wiki/spell_sea_god_slash.txt (copies of English wiki pages; Sea God's Descent is only named).
- Search summaries of the Kiato pages (anibase.net, dotgg.gg): sword dance, two treasure swords, trance.
- Not fetched: blackclover.fandom.com/wiki/Butoh_Magic (HTTP 402).
- All other spells: the mod's own page text and code; the looks are our own.

## Not happy with
- butoh_mirror_step: from straight behind the dancer is small against the mirror.
- butoh_echo_step: the ink figure reads dark and small from 10 blocks.
- butoh_sea_god_descent: in first person the god is very large at the landing when the zone is near the caster.
- Area pages seen from the caster's own eye show only the low near arcs.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run.
