# WindSpells wiring

Class `WindSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). The rows are in `rows.txt`.
Assets: `assets/anime_multiverse/paint_figures/wind_*.txt` and `tex/magic_kit_draft.png` (built by `models.py`; merge with the other books' models under the real kit sheet name).

## Needs code (all optional, the rows work without it)
* spirit_of_notos: the ward follows the caster on the server but its picture is sent once and stays; send it with sendFollowing.
* tornado_fang, sylphs_breath, spirits_hushed_dance, spirit_of_boreas, spirit_of_euros: damage is instant; delaying it 4 to 6 ticks would meet the drawing.
* wind_blades_shower: delay each volley's damage about 4 ticks (the swords land then).

## Pages of book_wind not drawn by this class
gust_lane, slicing_wind_emperor_gale, slicing_wind_emperor_mountain_retreat, slicing_wind_emperor_whirlwind, killing_kakara_blade, piercing_tornado_needle, cutting_breeze, thiefs_wind_cloud, wind_veil (the class `WindLightSpells` covers its own list).

## Sources
en wiki: Crescent Kamaitachi, Wind Magic (spell and spirit list), Yuno Grinberryall, Fanzell Kruger, Gale White Bow; Sportskeeda for the manga chapter 360 ward. Designed looks (name only known): liable_tempest, heavenly_wind_ark, spirit_of_euros, saint_spirit_of_zephyr.

## Not happy with
* Long casts (gale white bow arrow, wintry wind hit, tornado fang tip) are small at full range from behind; only what surrounds the caster is large.
* kamaitachi is a Tensura projectile on the server; the server projectile and the drawing fly together and may look doubled.
* wintry_wind draws all four swords at the first target only (rows show one of the four packets).
