# Relics Redesigns and Upgrades: start here

For the new chat **"Relics Redesigns and Upgrades"** (the owner asked for it on 2026-12-24). Written by the Gacha Follower Skills chat.

## What the owner said
- "Unless I specifically say to remove something, don't do it just automatically."
- The katanas: "all of them besides the Shinso one are facing the wrong way. So you do need to fix those. Those are going to technically be all reworked."
- The bow "itself needs to be fixed placement wise" (said "void bow", in answer to the Veilbow pictures).
- Weapons: not too eccentric, not too heavy. Same hand placement as the original, in the hand and not floating in front of it, unless it is meant to float. Blades face the right way, are shaped right, and the hilt matches the side the blade faces.
- Relics: probably rebuild many or merge them, because some are irrelevant or were only filler from the beginning. This is a plan, NOT a yes to remove or merge anything: list them and ask first (rule 17).
- Staffs: runes that fit the element; the glowing orb is only a quality reference; every staff unique, never repetitive.
- Fewer particles because of lag, not none. The remade katanas KEEP their floating sparks.
- All previews first, then the owner's yes, then the mod.

## Wrong ways found, and what I recommend
1. **20 of 22 katanas curve toward their sharp edge**, like a sickle (pictures 01, 02). A real katana has the edge on the outside of the curve. Recommended: bend the blade the other way and keep the edge facing forward (mesh -x). Do not mirror the whole sword: that would turn the edge toward the holder.
   List: demon_slasher, miasma_infused (Yami's), bloodbound, hakurou_school_practice, selection_hopefuls_bokken, katana_of_carnage, katana_of_the_crimson_shogun, shadowsteel, corpse_eater, ilmare_gin, dragon_tooth_blade_red, wavebreaker, kusanagi, void_origin, hellblaze, legendary_sword wind_king, and the vassal_katana forms white_tiger, soul_eater, siderite, sakura_stone.
2. **The mistake is written down as a rule**, so it would come back: `client/relics/item/WeaponOrientation.java` and `tools/relics/weapon_orientation.py` say a katana's tip bends toward its edge. Change `katana` from `curve_edge` to `curve_spine`, plus the comment and `docs/weapon_scale_orientation.md`. Fix that together with the meshes.
3. **The Shinso one: ask the owner which they mean before touching either.** `vassal_katana` has the right curve, but measured its edge faces the holder. `shishou_form_katana` curves the right way. The owner says the Shinso one is right, so leave both alone until they say otherwise.
4. **The Veilbow is held backwards** (picture 05): the string is on the enemy's side when raised, and the palm sits between grip and string because the mesh has no grip point. The new model already turns it round and has a grip point. Worked out from the files, not seen in a game.
5. **All other weapons:** a check of how every weapon sits in the hand is running. The report will be at `docs/owner/art/follower_rework/weapons/hold_audit/REPORT.md` on `claude/lane-gacha-skills`.

## New looks made so far (offline renders, nothing is in the mod)
| Picture | What | Owner |
|---|---|---|
| 03, 04 | White Tiger, Siderite, Void Origin katanas | wants the sparks kept; White Tiger: "Keep the new look" |
| 05 | Veilbow | placement must be fixed; no word on the look yet |
| 06 | Brokenbond | not shown yet |
| 07 | Wavecaller Staff | "Beautiful. Genuinely beautiful." Hand placement goes back to the original's |
| 08 | Moonblades (draft) | likes them; hilt side being fixed |
| 09 | Emberwake Staff (draft) | likes the blazing orb; runes and a small Minecraft fire being added |

**White Tiger: decided.** The owner was asked whether the tiger head, claws and tail should come back and said "Keep the new look".
**Still to check with the owner:** Siderite's new look leaves out the floating rocks and loose cord, and Void Origin's leaves out the white pommel. The owner was told, but only answered for White Tiger.

Models, textures, build scripts, sizes and port steps: `docs/owner/art/follower_rework/weapons/katanas/DESIGN.md` and `.../veilbow_brokenbond/DESIGN.md`. All of the owner's weapon notes: `.../weapons/OWNER_NOTES.md`.

## Who does what
- **New relics chat:** all katanas, the Veilbow's placement in the mod, the relic list (keep / rebuild / merge ideas), relic redesigns, fixes from the hand check.
- **Gacha Follower Skills chat:** follower looks, effects, icons and follower weapons (Moonblades, Emberwake, Wavecaller, Rimefang, Aegis, Brokenbond and the Veilbow's look). It will not start on relics.

## Suggested first step
Render every relic on sheets as it is now, sorted by keep / rebuild / could be merged / looks like filler with a one-line reason, and let the owner choose. Start from `relics/RelicCatalog.java`, `docs/relics_of_many_worlds*.md` and `docs/relic_tiers_and_scaling.md`.
