# Shadow Core, pop-up lines and floor report (what is left of the System)

**7.90.0 (owner: "remove the solo leveling aspect ... the point system, because no one uses it"):** the System's window, floor quests, stat points, stat screen, edit screen, their three keys, settings, data
files and commands are gone. Old saves load: the attachment `anime_multiverse:system_state` stays registered as plain data that nothing reads (`SystemAttachments`). Old settings drop out of the config files.

| Stays | Where |
|---|---|
| Pop-up lines in the dungeon (waves, locks, rifts, shadows; payload `anime_multiverse:system_toast`) | `SystemSync.toast`, `SystemNet.Toast`, client `SystemOverlay`, `OverlayLayout`; off: `toasts` in `labyrinth-mega-system-client.toml` |
| Floor report (card on arrival, its key, `/dungeon floor`) | `FloorInfo*`, client `FloorCard*`; `floorCard`, `floorCardSeconds`, `alpha` in the same file |
| Shadow Core and its shadows | `ShadowCoreItem`, `ShadowExtraction`, `ShadowMinions`; `[system]` in `labyrinth-mega-system-server.toml` (`enabled`, window, radius, number, strength, minutes) |

- A new Shadow Core came only from floor quests, so no new ones appear; cores players own still work, in cloaks too. `shadow_core_shard` still drops and does everything it did.
- Admin (permission 2): `/multiverse mega system floor [player]`, `core give [player]`, `minions clear [player]`.
- Self-tests: `system.extract`, `system.sync` (old points are kept and do nothing), `system.floor_info`. Pure tests: `SystemTextTest`, `OverlayLayoutTest`, `OverlayMathTest`, `MinionBookkeepingTest`.
- Worst case: a look for a fresh kill twice a second per dungeon player, a sweep of the shadows twice a second; one small packet per pop-up. Less than before (no window packet, no quest counting).
