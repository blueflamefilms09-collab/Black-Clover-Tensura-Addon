# Build prompt: the Djinn rework (make it simple, clear and as good as the newest work)

You are building in the repo `blueflamefilms09-collab/black-clover-tensura-addon`, a NeoForge 1.21.1 addon for Tensura Reincarnated
(package `com.newuniverse.nusmp`, mod "Multiverse of Anime"). Read `CLAUDE.md` first (28 owner rules), then
`docs/owner/handoff/LANE_RULES.md`. Talk to the owner in short, simple English. Line numbers below are from commit `81191a739`
(mod 7.43.5); the source wins over this file.

Word list: "Jin" = Djinn. "Magoi" = the Magi word for mana. In this mod Magoi **is** Tensura magicules.

## 1. What the owner asked for (their words, lightly cleaned)

"Fixing, upgrading the designs and the quality of the weapons and the armor, the Djinn and its dialogue, and the functionality, so it is
simpler and easier for people, and it actually explains how things function in the mod. The idea that it uses Magoi is an extra mechanic
that doesn't fully function, since Tensura has its own mana system. Integrate it. If something could be built off an existing system in
base Tensura, build it that way. If TR Nightmares has a similar ability or system, look at how they make it, then recreate it, but better
and different, in my own mod."

## 2. Hard limits

- **Never remove Djinn content** (rule 17). Propose it in `docs/owner/todo_and_removals.md`, ask, wait for yes. That file's "Removed /
  being reworked" list has no Djinn entry today; remind the owner of the list when you start (rule 17).
- Do not touch the Time Magic VFX (rule 3).
- Jar size: **482.7 MB** at v7.43.5, hard cap **500 MB**. Budget for this whole rework: **+5 MB net at most**, **1 MB per group**.
  New art replaces or reuses. The owner said no to shrinking weapon textures, effects or sounds; do not plan it.
- Keep each Djinn's recognisable weapon and armour shape. In 5.25.0 new weapon designs were made; in 5.28.2 the owner had them removed:
  "keep the originals, only upgrade the style, and make them different per Djinn" (5.30.0). Upgrade, do not redesign.
- Show previews and get a yes before any new look goes into the mod.
- No paid tools, no uploads. Third-party mods and reference art are study-only and never committed.
- Before you start, tell the owner in plain words what you will build and what you will not (rule 12).

## 3. How it works today

Code: `src/main/java/com/newuniverse/nusmp/relics/djinn/` (56 files; `weapon/`, `dark/`), client in `client/relics/djinn/` (`gui/`,
`tiny/`). Skill `ws_djinn` in `skill/WeaponSkill.java` + `skill/rules/WeaponSkillRules.java`. Docs: `docs/djinn_*.md`, `docs/tiny_djinn.md`.
36 Djinns, each with a light and dark weapon, a seal, an armour mesh set (`assets/anime_multiverse/djinn/<id>`, `d_<id>`), busts and a
tiny figure.

| Step (player's view) | What happens | State |
|---|---|---|
| Get a Seal | First kill of a boss per world, rift clear 6%, trade, admin, Dark Shard 15% from two bosses, 2% vault (`DjinnSources`) | Works. Nobody is told where to look |
| Get a vessel | A relic marked vessel, grade Legend or better, attuned (`VesselAccess.java:24`) | Confusing |
| Bind | Seal + vessel (right-click, J, `/djinn bind`, inventory). Needs a full magicule bar, 25% of current EP, 3 high quality magic crystals; fails 5-27.5% by mana stage (lose half the EP, 1 crystal, Weakness, 60 s wait) | Confusing. The Seal tooltip does not say it can fail |
| Learn the skill | `ws_djinn` appears only after a bond (`WeaponSkills.java:124`) | Before that, nobody is told anything |
| Lesser Summon | 3% to start, 0.3%/s, 20 s, 15 s rest. Tiny Djinn throws a bolt every 2 s | Works, feels weak |
| Half Equip | 5% to start, 0.6%/s, no time limit, gives the Djinn weapon (owner only), first weapon act | Works |
| Full Equip | 20%, 0.7%/s, needs trust 40 and 50% bar, 90 s max, armour, flight (jump twice), second act | Works |
| Extreme Magic | From Full only, 60%, trust 70, 3 s charge, 10 min cooldown | Works |
| Order | You cannot skip steps: Sealed to Half is refused (`DjinnPhaseRules`, `target > phase + 1`) | Confusing, the message does not teach it |
| End | K steps down, Shift+J dismisses. Empty bar: "The Djinn starves". Full Equip 90 s: lockout 1-5 min, trust -5 (timeout) or -8 (empty), backlash after 30 s | Confusing: from a full bar, Half ends by itself after about 2.5 min |
| Trust | Starts 20. +1 per 30 s in Half/Full; +2 for a Full Equip closed cleanly after 30 s. 20 to 40 is about 10 minutes of Half | Nobody is told. Progress under 30 s is lost on dismiss (`DjinnEngine.java:586`) |
| "Mastery" | Not a Djinn level. It is only a bonus to Tensura ability mastery gain: +0.2% per trust point (`DjinnBody`) | Confusing label on the panel |
| Assimilation (Maso) | Rises while equipped (owner 1-6%/s, household 25-30%/s), falls slowly; at 100 (household 50) Half/Full are refused | Nobody is told. `/djinn repair` exists because a player got stuck (6.29.2, cause read, not reproduced) |
| Draw Rukh (H) | Stand still, not equipped: +0.8% bar per second, up to 30 s | Extra rule on top of Tensura regen |
| Vessel on | +25% Tensura magicule regeneration | Works, nobody is told |
| Households | `/multiverse djinn share`, max 2 allies, Lesser and a 45 s Half, boons within 48 blocks | Command only, nobody is told |
| Weapons | `weapon/DjinnWeaponRules`: two acts per Djinn (right-click; sneak+right-click in Full), Tensura engravings already listed. Damage follows grade (`DamageScale.java:44-56`: 2,000 / 4,000 / 6,000 + up to 3,000 by rank) | Works |
| Dark Djinn | Stronger, costs more (`dark/`) | Check it is explained anywhere |
| One bond | Spirit, Devil or Djinn, unless the multi-bond relic | Works, tell the player why it was refused |

### Real problems to fix (check each before fixing)

1. `src/main/resources/assets/anime_multiverse/codex/wiki/05_djinn.json` says weapons hit 4,000-8,000. Since 5.54.0 `damage.djinnGradeScaling` (default on) uses grade + rank
   instead. It also claims "x25 and half damage": check that against the code. It explains no phase, key, price, trust or assimilation.
2. `tools/quests/spec_adv.py:299-300` and the quest text (`spec_q_journey.py`, `spec_q_bosses.py`) still say **twelve** seals; there are
   36. Keep the old advancement id and its criteria; add a new one for all 36 (and fix the text to say "the first twelve").
3. Binding can fail and eats half the EP, and nothing warns before.
4. Trust partial time is lost on every dismiss.
5. About 70 player messages are hard-coded `Component.literal` (commands, refusals, phase lines, Seal and vessel tooltips): not
   translatable, and often not helpful.
6. Only two Djinn advancements exist.
7. No admin command sets trust or assimilation, or clears the Lesser / Extreme cooldowns.

## 4. KEEP / REUSE / REWORK / FOLD INTO TENSURA

| Part | Verdict |
|---|---|
| 36 Djinns, enum order, names, ids, seals, vessels, households, dark forms, Belial canon | KEEP |
| Phases and their keys (J, K, H) | KEEP, but the skill wheel is the main way; keys are shortcuts |
| Weapons, engravings, Better Combat files, weapon acts | KEEP, upgrade the style (section 8) |
| Armour meshes, tiny Djinn, busts, themed HUD panel | KEEP, upgrade |
| `ws_djinn` wheel skill | REWORK: a real Tensura skill. Each mode shows its magicule cost the Tensura way (`getMagiculeCost` on the skill instance) and the normal "not enough magicules" message; a description that fits one screen |
| Trust | FOLD: present it as the Djinn skill's Tensura mastery ("Mastery: %s"). Keep the saved `trust` value and thresholds under it, so old players lose nothing. Owner: yes. |
| "+Mastery %" line on the panel | REWORK: remove the second meaning of "mastery" from the panel (keep the bonus itself) |
| Magoi | FOLD: the words shown to players become "magicules". Keep Magi flavour only inside Djinn speech |
| Costs as share of max magicules, Aura as backup | KEEP the numbers, show the real number |
| Draw Rukh | Propose to stop teaching it (Tensura already regenerates). Keep key, mode and id until the owner says yes to removing |
| Assimilation | REWORK the presentation: one clear bar with a warning at 50 and 80, and the Djinn says it. Consider applying it as a Tensura-style status effect |
| Backlash | KEEP (already vanilla / Tensura effects) |
| Affinity powers lent per phase (`DjinnSkills`) | KEEP (already Tensura skills); list them in the description |
| Household | REUSE Tensura's subordinate / naming style of screen for invite and accept; keep the commands |
| Bind fail chance | REWORK: a short trial instead (section 11) |

## 5. The simple loop (this exact story must be true in game)

"Find a Seal from a boss. Put it in your best relic: you pay magicules and crystals, and the Djinn joins you. Pick **Djinn Equip** on your
skill wheel: a small Djinn, then its weapon, then its full armour, then its great spell. Every step costs magicules; if you run out, it
goes home. Use it and it trusts you, and the next step opens."

How the mod teaches it (all text in lang keys, all admin-resettable):
- First-time hints, once per player per event: got a Seal, holding a vessel, bound, first of each phase, first refusal, first assimilation
  warning. One line each, say the key or menu to use.
- Seal tooltip: needs, price, fail chance for *this* player, next step.
- Skill description: the four steps with cost, need, limit. Short lines.
- A **Djinn menu** opened from the skill: portrait, voice line, the four steps with lock reason ("needs mastery 40, you have 26"), a
  household tab, "where do I find more". Its own art per rule 26 (metal-vessel / eight-point-star frame, the Djinn's colour); show a
  mock-up first.
- Wiki page rewritten (`05_djinn.json`, check `32_djinn_beast_power.json`).
- The Djinn itself says what it needs when it refuses.

## 6. Ideas from other mods (describe in our own words, copy nothing)

Base Tensura to build on: skill modes and skill menu, per-mode magicule/aura cost and the standard out-of-magicules message, skill mastery,
engravings, subordinate orders and naming screens, ability mastery gain / magic cost attributes, status effects.

TR Nightmares (All Rights Reserved; study only, never commit; public download shown in `.github/workflows/clientshot.yml`). How it builds
related things: its requip magic keeps named gear loadouts on the player, swaps them as modes, has an armoury screen and unlocks slots by
mastery; its ego system gives a skill a personality with event hooks (kill, damage, learning, sleep, death, weather), a talk cooldown, a
mute, growth stages, an evolution trial and a subtitle box with a portrait that the player can move.

Ours, different and better:
- One Djinn menu instead of many small screens.
- A queued speech box with our own Djinn bust, strict cooldown, off switch and position setting.
- Lines answer what the player is doing (why refused, near empty, boss fight, long time unused), not timers.
- Decided (section 11): replace the random bind failure with a short **trial of the king**, different per affinity, bounded (one
  arena-free objective, e.g. survive 60 s, one summoned foe, capped per server). Not a clone fight.

## 7. Dialogue

Canon source: English Magi wiki (magi.fandom.com, fetched through its API). Japanese fallback: **ja.wikipedia answered "too many
requests" and magi.fandom.com/ja has no API page, so nothing Japanese was fetched**. Speech style is mostly not documented; all lines are
**written by us**, never quoted from the manga or anime.

Canon basics to use: a Metal Vessel is a treasured object marked with an eight-point star; Djinn Equip is weapon (half) or full body;
Household Vessels come through the Djinn's familiars, and assimilation makes a member stronger but less human, for good; overusing Magoi
means exhaustion up to death; Extreme Magic starts with a chant; each dungeon holds one Djinn that picks its own trial (wiki pages: Metal
Vessel, Djinn Equip, Household Vessel, Magoi, Rukh, Extreme Magic, Dungeon).

Rules:
- Keys `anime_multiverse.djinn.line.<id>.<event>.<n>`; dark forms add `.dark`. Events: bound, summon, half, full, extreme, need_trust,
  need_magicules, low, assim_warn, timeout, dismiss, idle. 2 variants for the common ones.
- Flavour lines: at most one per 90 s per player, never in combat spam. Refusal and warning lines: at most one per 5 s per reason.
- Shown in the speech box (and action bar if off), only to the bearer; summon/attack also play for players nearby as today.
- 72 spoken clips already exist (`tools/audio/voice_lines.json`: "I am X, ... Speak your command, vessel." / "Feel the ... of X!").
  The subtitle for those events must match the clip. No new audio in this rework (size, no paid tools).
- Client setting to turn text off; server setting for the cooldown. No chat messages for flavour.
- Tone: a proud or odd spirit judging a king. Keep it clean.

Voices. "Wiki" = personality from the English wiki. "Ours" = our own character, say so in the doc you write.

| Djinn | Source | Voice |
|---|---|---|
| Baal | Wiki | Looks fierce, is soft-hearted and very proper |
| Amon | Wiki | Stern old sage, jealous, cries easily |
| Focalor | Wiki | Handsome flirt, breezy (keep it tame) |
| Zagan | Wiki | Dislikes humans, accepts you grudgingly |
| Zepar | Wiki | Boastful little imp; says a king must be lonely |
| Paimon | Wiki | Playful tease, fiercely loyal (keep it tame) |
| Agares | Wiki | Follows old rules but bends them; polite |
| Valefor | Wiki | Lazy, flashy, blunt but fair; hates violence |
| Belial | Wiki | Judges your illusions; turns away a fallen king |
| Vinea | Ours (wiki: no personality; sorrow chant) | Quiet, sad, gentle queen |
| Furfur | Ours (look from wiki) | Loud herald, speaks in echoes |
| Vassago | Ours | Slow deep voice, speaks of pressure and depth |
| Barbatos | Ours (title only) | Patient hunter, few words |
| Gusion | Ours | Calm seer, answers before you ask |
| Vepar | Ours | Wry wreck-queen, collects lost things |
| Shax | Ours | Whispers, hates noise |
| Dantalion | Ours | Lecturing scholar, changes mood by face |
| Glasya-Labolas | Ours (title only) | Grinning hound, keeps count |
| Crocell | Ours | Cool frost sage, precise |
| Alloces | Ours | Hot-blooded knight, keeps oaths |
| Marchosias | Ours | Honest hunter, hates waiting |
| Sitri | Ours | Warm, bright, encouraging |
| Bifron | Ours | Restless, quick, short sentences |
| Bael | Ours | Old king, speaks in decrees |
| Buer | Ours | Kind physician, nags about rest |
| Andrealphus | Ours | Vain star-peacock, loves an audience |
| Kimaris | Ours | Grim rider, dry humour |
| Amdusias | Ours | Conductor, talks in tempo |
| Decarabia | Ours | Cheerful deep-sea oddball |
| Seere | Ours | Eager fast prince, already gone |
| Andromalius | Ours | Nosy finder of secrets |
| Haagenti | Ours | Alchemist, weighs everything |
| Furcas | Ours | Old knight, war stories |
| Balam | Ours | Three heads that disagree |
| Camio | Ours | Riddling songbird |
| Murmur | Ours | Drum-beat speech, speaks of the dead softly |

Also not found as canon Djinns in the wiki list we fetched: Marchosias, Sitri, Bifron, Buer, Andrealphus, Kimaris, Amdusias, Decarabia,
Seere, Andromalius, Haagenti, Furcas, Balam, Camio, Murmur. Affinities that differ from the wiki (mod vs wiki, **the owner said yes to
matching the wiki, see section 11**): Agares Water/Strength, Vassago Water/Sound, Valefor Lightning/Water, Zepar Strength/Sound, Furfur Sound/Light, Vepar
Water/Lightning, Barbatos Life/Strength, Glasya-Labolas Strength/Lightning, Crocell Water/Light.

## 8. Looks: weapons, armour, figures, effects, icons, menus

Quality bar: the newest work in the mod. Weapons: the `weapon-look` skill (`.claude/skills/weapon-look`), `tools/weaponkit/`,
`docs/owner/handoff/relics.md` (at most 1500 quads, moving parts, temper line, glow, aura, a few sparks). People: Miren
(`docs/owner/handoff/miren.md`). Effects and small HUD: the Black Cat lane (`docs/owner/fran_race/LANE_NOTES.md`,
`docs/previews/ingame/blackcat_*`). Menus: the New Order menu "The Orders" (CHANGELOG 7.32.0).

Start with an audit: run `[clientshot]` on a few Djinns, put today's weapon, armour, tiny Djinn, seal icon, effects and HUD beside those
references, and list what each lacks. Expected gaps to check: weapons without moving parts or a readable temper line and aura; armour
less blocky/pixel than the newest outfits; a Lesser Summon that does little; one shared cast effect per affinity; flat seal icons; no menu.

Groups (preview each to the owner, wait for yes; light and dark together):
1. Baal, Amon, Vinea, Focalor, Zagan, Zepar
2. Furfur, Marchosias, Sitri, Bifron, Paimon, Vassago
3. Bael, Agares, Valefor, Barbatos, Gusion, Vepar
4. Shax, Buer, Andrealphus, Kimaris, Amdusias, Belial
5. Decarabia, Seere, Dantalion, Andromalius, Glasya-Labolas, Haagenti
6. Crocell, Furcas, Balam, Alloces, Camio, Murmur

Blockbench or Blender (rules 14, 15), Minecraft-blocky, pixel textures. Report which tool made each model. Upgrade in place in the
existing generators (`tools/relics/djinn_weapon_style.py`, `djinn36_*`, `djinn_unique_*`). Every weapon keeps its engravings (rule 6) and
its Better Combat file (rule 13; `tools/bettercombat/gen_attributes.py`, `WeaponAttributesTest`). Tests pin Djinn weapon skin sizes: keep
them or update on purpose.

## 8a. Djinn UI (owner addition)

Upgrade every Djinn screen: the HUD panel and the new menu (and any screen added later). Own hand-crafted design (rule 26), at least as good
as the New Order menus (`client/neworder/`: `OrderBookScreen`, `OrderWheelScreen`, `OrderCard`). **Show the owner a picture before building.**
Keep what is good in `client/relics/djinn/gui/` (the pure painter, palette, emblem and layout classes, its preview tool and tests; see
`docs/djinn_gui.md`); the classic bar stays as a setting.

## 8b. Evolved and Ultimate versions (owner addition)

Upgrades must cover evolved / Ultimate skill versions too. A search of the source found **no evolved or Ultimate version** of `ws_djinn` or
of another Djinn skill (`ws_djinn` is an Extra skill; Extreme Magic is its top mode, the dark forms are covered with the light ones).
Search again before slice 6; if one exists by then, upgrade it in the same slice. Adding a new Djinn Ultimate is not in scope: ask first.

## 9. Costs (today's numbers, % of max magicules)

| Step | To start | Per second | Needs in bar | Limit |
|---|---|---|---|---|
| Lesser | 3 | 0.3 | 10 | 20 s, 15 s rest |
| Half | 5 | 0.6 | 30 | none |
| Full | 20 | 0.7 | 50 | 90 s, then 1-5 min lockout |
| Extreme | 60 | - | 60 | 10 min cooldown |

Never drains below 2%. Strained drain x1.25, multi-bond x1.4. **Change no number without the owner's yes**; show the cost as a real
magicule number in the menu and skill. Note for the owner: a share of the bar never gets cheaper as the player grows.

## 10. Build order (small slices, each released and checked)

**Time:** the owner wants as much as possible done this weekend (a server reset with this update comes Monday or the week after). Each
slice below is released alone. Most visible first. While a preview waits for the owner's yes, work on slice 3, which needs none.

0. Tell the owner the plan. Audit screenshots (ClientShot has no Djinn scene yet: add `djinn` scenes).
1. HUD panel upgrade (section 8a, picture first).
2. Weapons and armour, group 1 (preview first).
3. Truth fixes: wiki, seal count, lang keys for all hard-coded Djinn text, tooltips, keep trust part-time, admin commands.
4. Djinn menu (mock-up first).
5. Speech box and dialogue (group 1 lines first, owner reads them, then the rest).
6. Tensura skill: modes with costs, mastery display, clear refusals, first-time hints, setting that restores the old presentation.
7. Looks, groups 2 to 6, one release per group.
8. The trials (section 11, answers 3 and 8). If the owner wants them before the server reset, move this up to directly after slice 3.
9. Household screen, advancements.

Each slice:
- Server decides everything; client only draws and asks (rule 9). New packets check sender and data.
- Setting that restores the old behaviour; pure tests plus self-tests; add self-test prefixes to the smoke list; append to shared files.
- Admin (rules 21, 23): under `/multiverse djinn`: `trust <player> <0-100>`, `assim <player> <n>`, `cooldowns clear <player>`,
  `say <player> <event>`, `hints reset <player>`; rules under the `nusmp` prefix in `NUGameRules`. `/skilltest` must cover the skill.
- Advancements (rule 24) in the Magi tab, titles as in-character lines: e.g. "Speak Your Command" (bind), "Wear the King's Metal" (first
  Half), "Be Clad In My Body" (first Full), "The Great Spell" (first Extreme), "A House Of One's Own" (first household member), "Every
  Voice Answers" (all 36 seals).
- Worst-case cost, to state in each change doc (rule 11): 0 new entities except the optional trial foe (max 1 per player, 5 per server);
  speech at most 1 small packet per player per 5 s; no new per-tick world scans; menu data sent only on open; per group, quads per Djinn
  not above today's budget tests (`DjinnDarkBudgetTest`) or 1500 for a weapon; effects through the `perf` budgets.
- Save compatibility: seal item ids, vessel components `djinn_bound` / `djinn_serial`, the `DjinnState` keys (djinn, serial, lentFrom,
  lentDjinn, phase, start, end, used, trust, assim, active, lock, lesserReady, extremeReady, strain*, wloan, fly, dark), the ledger,
  enum names and order (append only), advancement ids, weapon item ids. Test with a world saved on the old build if you can.
- Real client (rule 28): commit with `[clientshot] [shot-djinn...]`, look at every picture, report what is weak. Say what screenshots
  cannot show (movement, sound, feel, multiplayer).
- Release (rule 12): full test sweep, lang merge, version bump, changelog, `[smoke] [strict]`, watch CI, **read the smoke log** (a green
  step can still contain SMOKE FAIL lines). Report NEW / REPLACED / KEPT. Follow LANE_RULES on who bumps the version.

## 11. The owner's answers (2026-12-25; these win over anything above)

1. **Trust** is shown as the Djinn skill's Tensura mastery. Saved values are kept.
2. **Costs** stay a share of the magicule bar; show the real number.
3. **Binding:** the random failure goes. A short trial takes its place, with a clear text about what it asks.
4. **Draw Rukh** stays, but hints and guide no longer teach it.
5. **Old looks** are replaced in place; the old art is kept in `docs/owner/art/`, outside the jar.
6. **Baal and Bael** stay two Djinns.
7. **Elements: match the anime (final yes, 2026-12-25).** The nine that differ from the Magi wiki change to the wiki's element: Agares, Vassago,
   Valefor, Zepar, Furfur, Vepar, Barbatos, Glasya-Labolas, Crocell (pairs in section 7). Check each one against its wiki page again first; if the
   page is unclear, tell the owner instead of guessing. Do it together with that Djinn's look group, because its weapon, armour and effects are
   upgraded there anyway. Keep its name, id and recognisable shape; change colour, effects, weapon acts, lent powers, trait, Extreme Magic type,
   voice and texts together, so nothing half fits. A player who owns one keeps it, with the new powers.
8. **Trials to win a Djinn (new, the owner's wish):** players should be able to earn a Djinn by a trial they really have to do, as a sure way to get
   one, instead of only hoping for a Seal in the dungeon. Design it from the anime: each Djinn waits in its own dungeon, sets a trial that fits its
   character and picks its king. Propose to the owner first, with a picture: how a player finds a trial, which trials exist (a few kinds with
   parts that vary per Djinn, not 36 separate dungeons), what happens on failure, one winner when a group enters, and only free Djinns offered,
   because each Djinn exists once per world. Winning the trial binds the Djinn at once: no second trial at binding. A Seal found elsewhere uses the
   short trial of answer 3. Whether Seals keep dropping as a rare extra is still open: ask.
   Bounded: a fixed number of trials at a time per server, cleaned up on logout, death and restart. Admin commands to start, win and reset one.

## 12. Not checked while writing this

Nothing was run or seen in a game. Japanese sources were not fetched. The weapon, armour and figure art was not looked at picture by
picture (the audit in slice 0 does that). Dark Djinn explanations in game were not checked.

## 13. New wishes from the owner, by voice, 2026-12-26 (they win over everything above)

1. **Every magical effect looks like big-game VFX** (a triple-A Souls-like, Skyrim, Baldur's Gate, D&D), stays light on normal PCs, and obeys the
   effect quality players can lower (`VfxQuality` LOW / MEDIUM / HIGH). This holds for the whole mod and goes into every new prompt.
2. **All Djinn animations match the new lightning.** Every one of the 36 gets that quality, not only Baal.
3. **All Djinn weapons are remade** to the same quality as the new armour and effects. Preview first, as always.
4. **Not every Djinn has wings.** They look repetitive when all have them. Some fly with their element: it pushes or carries them, and you can see it
   do so. Vinea swims through the air: fins on the feet, a swimming body, no wings. Pick a way to fly for each Djinn before its armour is made.
5. **Vinea's water arms.** The owner likes the tentacle look, also in front of the player's own view. They could guard the player and fight:
   a real whipping animation that smacks the foe. Damage, reach and cooldown are the owner's to choose; propose them, set none without a yes.
6. **An item that makes any item a Djinn vessel**, so a Djinn can be bound to it and used through it. It is extremely rare to find, or extremely hard to
   craft ("super hard"). It is another use of the **Soul Forge**. The Soul Forge is being redone in the main chat, so that rework must
   leave room for it: a recipe or slot that takes this item and one ordinary item and gives the item back as a vessel.
   Open: found, crafted or both; the recipe; whether it can fail. In the code the vessel check is `relics/djinn/VesselAccess.isVessel`.
7. **The Djinn panel** is small and stands right above the hotbar. The design itself stays.
8. **Custom sounds now**, not after the reworks: each Djinn sounds like its element (thunder like Thor or Shazam, water splashing round the player). Made in
   code, no ElevenLabs. No bubbles or bird clouds over a Djinn whose element is something else. Nothing may cause a big FPS drop or a lag spike.
9. **Every picture and video shown to the owner has the Djinn's name on top.**
