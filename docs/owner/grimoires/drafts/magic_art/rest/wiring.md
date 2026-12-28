# WindLightSpells wiring

Class `WindLightSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Rows: `rows.txt` (book_wind), `rows_light.txt` (book_light).
Assets: `assets/anime_multiverse/paint_figures/rest_*.txt` and `tex/magic_kit_draft.png` (built by `models.py`; merge with the other books' models).

## Needs code (the rows work without it)
* radiant_ward: the ward lasts 120 ticks and follows the player on the server; send it with sendFollowing (the row already stretches it to 120, it stands where cast).
* photon_lance: end the trail when the bolt hits; today the needle flies on to 38 blocks.
* protecting_light: send one burst on each blessed ally (the row shows it on the caster only).
* karna_moon_trap: cancel the armed picture when the trap springs.
* Optional damage delays to meet the drawing: mountain_retreat 6 ticks, needle 5, dawn_beam 4.

## Pages of these books without a drawing here
book_light: storm_of_light_imperial_swords, quintet_sword_of_judgment, karna_gibbous_ray and the pages outside this list (LightBook's own). book_wind: the other pages are drawn by `WindSpells`.

## Sources
en wiki: Fanzell Kruger, Killing Kakara Blade, Thief's Wind Cloud (ch.10, ep.12), Wind Magic list (needle: name only), Moonlight Magic list (name only); en wiki ch.210 via search summary for Protecting Light. Designed looks: gust_lane, cutting_breeze, wind_veil, photon_lance, radiant pages, dawn_beam, needle, moon trap.

## Not happy with
* karna_moon_trap armed, seen straight from behind at range, is mostly hidden behind the caster.
* thiefs_wind_cloud and piercing_tornado_needle get small from behind once far.
