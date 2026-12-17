# Lane MIREN: changelog text for main (branch `claude/lane-miren`, built on `claude/lane-summoner`)

Owner order: "Make her function like she's supposed to." Source: `docs/owner/summoner_pack/4_CUSTOM_PASSIVES_AND_NPCS.md`, section "NPC: Miren, the Cardless". Preview: `docs/owner/miren_preview.png` (the pack's own tool rendering the pack model; NOT a screenshot from the game). Nothing here has been seen in a running game; CI compiles and runs the smoke test only.

## NEW
- **Entity `anime_multiverse:miren`** (`skill/summon/MirenEntity`, `MirenEntities`, client `MirenRenderer`): the pack's person model `summon_miren_new` (already in the mod: geo, texture, glow mask, clips idle/walk/attack/ability). Never saved; a wanderer leaves after 10 minutes.
- **Fight AI (server)**: she paints cards in the air and fights with them. Moves (`skill/rules/MirenRules`, pure): Needle (line), Fan (three lines, catches a roll), Dash (steps beside you), Guard (card shield), Spread (ring, breaks a shield), Muster (a card turns into one of her creatures). Fairness limits of `npc_skin_guide/03_COMBAT_AI.md`: decision every 5 ticks, tell of at least 8 ticks (a pink card frame is drawn stroke by stroke), no turning in the last 4 ticks, rest of at least 12, cooldowns, she learns whether you block. She only hurts the challenger and the challenger's own followers, one card never takes more than 40 % of a health bar, she cannot be killed (at 1 health she yields).
- **Her creatures** are real `SummonBeast`s with the pack's rank numbers (H 40 .. S 900 health, x command), outside every player's card cap. They are foes to the challenger's followers through the existing "a mob that targets you" rule.
- **Trial 1** (Summoner without the Ultimate): five Rank C creatures (only mapo and finny are Rank C cards with a creature; the other three are Hayate, Hatch, Rocanel at Rank C strength). You may have at most 5 followers (start refused above 5; newest extras are sent home every second). Reward: free choice of one Rank B card (clickable chat list of the 12 Rank B cards, `miren pick <card>`, added to the grimoire book).
- **Trial 2** (Summoner at 50 % mastery or more, or the Ultimate): five Generals (Rank A x2). Reward: passive 10 (Chain of Command) opens early (`SummonerPassives` reads the flag).
- **Trial 3** (mastered): her book is back, nine types (Insect, Beast, Bird, Grass, Stone, Fish, Spirit, Dragon, Angel) at Rank A, four on the field at once. Reward: the Blank Card recipe is put in your recipe book and two Blank Cards.
- **Afterwards**: one card duel a day (real calendar day UTC; three cards each; win = 2 marks) and a shop of six card skins (gilt, ink, rose, frost, ember, jade) paid in marks (trials give 3/5/8, duels 2). A worn skin tints every creature you call from then on (`SummonBeast` got one synced int, the renderer a tint).
- **Appearing**: she walks up to a Summoner by herself (25 % once every 5 minutes, overworld, 14 blocks away, never when one is within 64 blocks), or an admin spawns her.
- **Settings (SERVER)**: `summonerMiren` (false = she is gone, nothing of hers runs), `summonerMirenWander` (false = admin spawn only).
- **Admin (rule 23)**: `/multiverse miren spawn | skip <1-3> [player] | reset duel|trials|skins|all | marks <n> | end | win | status`. Players use the chat buttons (`trial <n>`, `duel`, `pick`, `skins`, `buy`, `wear`), each re-checks that she is near and every rule.
- **Advancements (rule 24)**, tab Unlimited Gacha / followers (no new tab), hung under the last leaf so the tab stays at 32 rows: Miren, the Cardless; Five Against Five; The Generals Bow; The Book Returns; One Hand a Day; Dressed in Ink (`tools/quests/spec_adv.py`, events `miren.meet`, `miren.trial <n>`, `miren.duel`, `miren.skin`).
- **Tests**: `MirenRulesTest` (7 tests: gates, rosters are real cards, numbers, fairness, choosing, duel day, skins, Rank B list) and self-test `summoner.miren` (entity registered and made, assets, rosters, fairness, advancements, skin sync; covered by the `summoner` prefix already in SMOKE_EXPECT).

REPLACED: nothing. KEPT: everything (SummonBeast only got an added synced field and a 40-tick check; `SummonerPassives`, `Summons.track`, `SkillEvents` got one line each).

## COST (worst case, rule 11)
- No players with the book: nothing. Wander check: one entity query per Summoner per 5 minutes. A fight: one Miren, at most 5 of her creatures, one decision per 5 ticks, a card = at most 4 hits and a few Fx sprays through the perf budgets (about 6 sprays while painting), one followers check per second. A fight ends after 15 minutes at the latest, on logout, death, distance 48 or dimension change; creatures are discarded with her or when she no longer fights (checked every 2 s by the creature itself).

## CAVEATS / DECISIONS FOR THE OWNER
- Not seen in a game. Compile is CI only. The animation clips and the painted card frame were never viewed.
- **Trial 2 gate**: the pack says "at 50 % of the Ultimate" but passive 10 already opens at Ultimate 40 %, so the reward would be empty. I made the gate "50 % mastery of your form, or the Ultimate" so the reward means something. Chain of Command's effect needs a King, which only the Ultimate can make: for a Unique it opens but does nothing yet. Say if you meant something else.
- **Blank Card recipe**: the old crafting recipe (4 magic stones) was already open to everyone and rule 2 forbids removing it, so Miren's reward only puts it in the recipe book and gives two cards; it is not locked behind her. A lock needs a crafting-result hook (not reliable for shift-click): your call.
- Rank C: only two Rank C cards have a creature; the rest use Rank C numbers on other species.
- Her damage is plain indirect magic with the caps above, not `BalanceLaw` (she is no player skill); the numbers (9 / 15 base per needle in trials 2 / 3, health 400 / 900 / 2200) are my choice, easy to change in `MirenRules`.
- Skins are paid in marks, not gold (no shared money API for this). Followers called before buying keep their old look.
- The model is the pack's script-made model (rule 14/15 fallback: not made in Blender or Blockbench).
- The pre-existing `AdvancementLayoutTest` failure for `tab/skills_3` (38 rows) was already red on this branch before my change (party skills): not touched.
