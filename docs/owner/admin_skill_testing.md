# Admin skill testing (6.28.0, standing owner rule)

Every skill, past, present and future, can be tested and bug-reproduced by operators. Nothing per skill is needed: the tools read the skill registry.

- `/skilltest list [filter]`, `grant <player> <id>`, `grant_all <player> [filter]` (cap 300), `revoke`, `cooldowns <player>`, `refill <player>`, `mastery <player> <id> <n|max>`, `check <player> <id>` (permission 2, server side).
- Game rule `nusmpAdminSkillTest` (default false): operators get cooldowns cleared and magicule refilled once a second.
- Self-test `skill.admin`: every registered skill of the mod can be looked up by its typed id and makes a default instance.
- Rule for new work: a new skill needs no admin code; only keep it registered in `NUSkills` (or the registry) and the self-test proves it is testable.
- Cost: one command per use; the rule is one pass over an operator's skills (<= 400) per second per operator.

## Follower kit skills (lane KIT-A, docs/gacha/follower_kits.md)
Registered like any skill, so `/skilltest` and `nusmpAdminSkillTest` cover them with no code. Ids (Extra / Unique / Ultimate), grant with `/skilltest grant <player> <id>` or `/tensura edit <player> ability grant anime_multiverse:<id>`:
- Stonehide Brute: `monolith_stance`, `canyon_heart`
- Moonblade Dancer: `eclipse_step`, `phase_dancer`
- Cinder Sage: `smoulder_ward`, `hearth_keeper` (passive), `kindled_wisdom`
- Gale Lancer: `gust_thrust`, `featherfall_coat` (passive), `zephyr_lance`
- Aurora Maid: `silver_tray_draught`, `lanterns_glow` (passive), `aurora_hospitality`
- Void Fletcher: `dark_star_arrow`, `far_seeing_eye` (passive), `starlit_quiver`, `eternal_constellation` (ultimate)
- War-Doll Seraph: `halo_blade_orbit`, `wing_lattice` (passive), `seraphic_arsenal`, `seraph_protocol` (ultimate)
- Clockwork Golem: `clockface_bulwark`, `scalding_steam` (passive), `gearwork_fortress`, `clocktower_sovereign` (ultimate)
Server kill switch `kitEnabled`; scales `kitCostScale`, `kitDamageScale`, `kitDrain`, `kitBaseDamage`. Self-test `skill.kit` (registration, classes, toggles, wheels, gift ids). Follower side: a summoned follower learns its kit and toggles the passives on at once; `/skilltest check <player> <id>` reads the player's copy only.
