# One For All: research notes (steps 1 to 3)

Date 2026-12-23. Design, pictures and zip NOT started: waiting for the owner's 4 answers.
Wiki = myheroacademia.fandom.com (English). Pages saved as wikitext in the session scratchpad; the ones used are listed per fact.
c = manga chapter, e = anime episode. "GUESS" = not in a source.

## Where the files are
- `CLAUDE.md`, `docs/deku_luffy/DEKU_LORE.md`, `DEKU_LUFFY_MASTER.md`: on `origin/claude/new-session-hn036o` (code at 2040f6e9b).
- `docs/new_order.md`, `docs/owner/mha/START_HERE.md`, `docs/owner/mha/quality/*.png` (5 pictures): NOT on that branch. Found on `origin/claude/lane-mha` (1d3841762). `docs/new_order.md` is also on `claude/new-order`.
- `docs/owner/new_order_rework_plan.md` line 75 lists One For All too.

## What the mod already has (rule 5)
- No One For All, Full Cowl, Blackwhip, Gearshift, Fa Jin or Delaware code (searched `src/main/java` on lane-mha).
- Tensura already has a skill `tensura:danger_sense` (used by relics, Djinn, meals, Dragon Balls). Name clash: call ours "Danger Sense (One For All)" or lend Tensura's skill while the part is on.
- `book/SmokeBook.java` has a "Smoke Screen" spell (5 s blind/slow zone). Ours must look and work differently (purple, bigger, hangs with Low Gear) or reuse its rules.
- New Order's Footing already gives air steps and flight; Float must feel different (hover + fast flight, not steps).
- No Deku boss built.

## Facts found (fills gaps in DEKU_LORE.md)
| Fact | Source |
|---|---|
| Databook, Ultra Archive: Power 1 (E), Speed 1 (E), Technique 4 (B), Intelligence 4 (B), Cooperativeness 5 (A) | Izuku page, `{{CharacterStats}}` expanded |
| Databook, Ultra Analysis: Power 5 (A+), Speed 5 (A), Technique 5 (A), Wits 5 (A), Presence 1 (E) | same |
| All Might for scale: all S, Ultra Analysis S+ power/speed, Charisma S+ | All Might page, same template |
| Each past holder's vestige glows in its own colour: Yoichi white, Kudo blue, Bruce red, Hikage green, Daigoro orange, En purple, Nana pink | holder pages, Appearance |
| Gearshift: anime blue aura on the target, blue eyes on living targets; 5 minutes, then little oxygen; each use after the 5 min doubles the blowback, near paralysis | Gearshift page (c368, c377, c404, e151, e154, e162) |
| Gears: Low (一速), Second (二速), Third (三速), Top (四速); Overdrive is written 五速 ("fifth gear"), full name "Gearshift: Overdrive" | Transmission, Overdrive pages |
| Low Gear also slows Deku's own moves, froze Tomura, slowed Smokescreen (anime: smoke turns blue) | Transmission c369, c412; Smokescreen c412 e164 |
| Smoke from the mouth as a breath | Smokescreen c414 e165 |
| Fa Jin: red glow while charging; can spend part of the charge; boosts Float flight and direction | Fa Jin page c313, c349, movie 4 |
| Blackchain also tore the ground up to stop Decay; a web of chains from the back (with Gearshift) | Blackchain c411, c414 |
| Deku Overlay: first only the right arm (whole-hand Delaware), then the whole body | Deku Overlay c412, c413 |
| Full Cowl: red vein lines, green bio-electric glow on body and eyes; Final War look takes the 100% spiked hair and "energy tears" round the eyes | Full Cowl page |
| Blackwhip early limit: only ~1 second, under 5% power, calm mind | Blackwhip c241, c257 |
| Danger Sense: no alarm without malice (Toga); angry crowds overload it; fast bullets still land; can be baited | Danger Sense page |
| Embers: same strength at first, fading with each use; Bruce felt embers too | One For All page c430, Volume 7 data |
| New Order + OFA: AFO said New Order and Deku together would surely beat Tomura even at 100%; Star's will left a "mental scar" in Tomura that the vestiges used to push the quirks in | Star and Stripe page c328-329, c413 |
| Transfer order: Gearshift first (with its recoil), then only En/Smokescreen broke through, then the rest; Float last by Nana | Gearshift c414, Smokescreen c415, Float c417 |
| Awakening order (canon): Blackwhip c210, Float c283, Danger Sense c286 (named c295), Smokescreen c307, Fa Jin c313, Gearshift c368 | quirk pages, debut lines |

## Fixes for DEKU_LORE.md (to go into LORE_FIXES.md)
- Hikage: hair is beige, not white; two crack scars from the left forehead to the chin, not "left eye to lip"; barefoot.
- Bruce: bandana is dark burgundy, not black; shoulder "exhaust pipe-like" devices (3 each side).
- Kudo: green combat jacket, red eyes, forked scar from the left forehead to under both eyes.
- En: reddish-brown jacket with a high collar, beige studded boots, taped forearms.
- Section 4 transfer order is right; add the source (c414-c417).
- Databook: add both stat sets (above); remove "do not guess them".
- Add the vestige colour per holder (good for icons and the screen).
- Master doc unlock order (Blackwhip, Float, Smokescreen, Danger Sense...) swaps Danger Sense and Smokescreen against canon.

## Not found yet
- Exact anime timings and sounds per quirk (seconds, sound effects): wiki does not give them. Would need watching the episodes: GUESS until then.
- Portraits of Bruce, En and All Might (no page image). Japanese wiki not needed so far.
- Final databook ("Ultra Archive" vs later books): only the two sets above came through.

## Pictures
`refs_study_only/` next to this file: 49 files, 74 MB, list with source pages in `SOURCES.csv`. Study only, never in the repo or the mod.

## Owner's answers (2026-12-24, "Yes, all four")
1. Unique, evolves into a God-class Ultimate; an evolved hit is never weaker (take the larger of both laws).
2. Canon order: Blackwhip 10%, Float 25%, Danger Sense 40%, Smokescreen 55%, Fa Jin 70%, Gearshift 90%. Top Gear, Overdrive and Deku Overlay only after evolving.
3. One holder at a time, server setting to allow everyone.
4. Recoil hurts but is fair: over the safe % costs health and slows for a few seconds, never kills. Gearshift: a time window, then a stun that doubles if reused too soon.
Rule 22: owner said "Keep Opus" (2026-12-24).

## Video study, 2026-12-24 (owner asked: "actually watch some videos on it")
Watched frame by frame; times are in the clip. Paraphrased, no frames kept in the pack.
| Move | How it really works | Clip and time |
|---|---|---|
| Gearshift, idea | He changes the speed of a thing he touches (himself, a foe, smoke, a friend). Ignores inertia. A blue glow lies on whatever is shifted | wiki Gearshift; Otaku no Kukan clip R1U-ecSAqoQ 0:54-1:02 (explained in the show: first small things like a bullet, now cell by cell) |
| Transmission | ONE uppercut that stays pressed into the foe's belly. Between hits the world stands still. With the fist still there he shifts: second gear = whole picture orange, third = green, top = purple, the foe folds more each time. Then the foe shoots up, white air rings stacked over the spot. The sound comes later. Wiki words it as several punches, each shifting one gear up: the clip shows them on one spot | Crunchyroll MBMXDvcmhws 0:12-0:36, "sound's coming later" 0:37 |
| Overdrive | Fa Jin loads one arm (pink-red, white at the fist) and Gearshift loads the body (blue). A thick straight blue beam trails the fist. The world turns blue, the hit turns it magenta, white root-like lightning and dark rubble | Crunchyroll VXScmLyECUM 0:00-0:24 |
| Detroit Smash: Quintuple | He overtakes the foe in the air and drives it DOWN with five smashes; blue rings of light, a ring of broken rock at the ground | R1U-ecSAqoQ 0:46-1:11 |
| Fa Jin | Energy comes from repeated movement (he bobs in a crouch). Knees, shins and boots glow red-white, thin red loops flick off the legs with each bob. It leaves from the part that stored it. Can be spent in pieces, runs out if kept too long | Crunchyroll Dubs mweFlafFdlI 0:39-0:42, 0:56-1:03; LunchTime Crew uKmo3ZBG3T0 1:01-5:18 (fan video, not official) |
| Smokescreen | One soft, dense violet mass, lighter on top; people inside are only dark shapes; his eyes glow green; smoke drags behind moving bodies. Too much of it blinds him too | Ani Season aKNupTlmzd8 0:08-1:04 |
| Deku Overlay | First limp, stripes creep over the skin, then whips burst out of the back and lift him. He FLIES at the foe, body flat, one clawed hand out, hung in a net of cracked black branches with teal edges. No walking on whip legs (our first picture was wrong) | Crunchyroll 2asrQt6Gnc0 0:00-0:39; Netflix kjOGT0cdn9c 0:14-0:56 |

## Gearshift, Overdrive, Fa Jin: second look, 2026-12-24 (owner: "look up how it actually functions")
The wiki and Sportskeeda refused automatic reading; these are the pages that could be read, plus the clips already saved in refs_study_only.
| What | Found | Where |
|---|---|---|
| Gearshift | Changes the speed of anything he touches, himself too; inertia does not count | https://beebom.com/my-hero-academia-all-quirks-within-one-for-all/amp/ |
| Second holder | could only shift small things; shot bullets with it, "gears" changed at will | https://comicbook.com/anime/news/my-hero-academia-ofa-second-user-quirk-gearshift-name-powers-explained/ ; clip gearshift_02_kudo.gif (blue bullet) |
| Five-minute limit, then no oxygen | same pages, and https://comicbook.com/anime/news/my-hero-academia-deku-gearshift-quirk-power-side-effects | |
| Overdrive | Gearshift + Fa Jin, 120%; the repeated punches charge Fa Jin again, used to attack or to dodge | comicbook page of the second holder |
| Feint, Reel In | He slowed himself, felt the attack with Danger Sense, pulled the foe with Blackwhip, then a Detroit Smash with both | search summary only (chapter 369); the page itself could not be read: LIKELY, not checked |
| Fa Jin pose | Fast squatting, energy in the legs; open to attack while he does it | beebom page; clip fajin_01.gif: feet flat, knees wide, one hand down, body low, loops of red light off the knees |
Lending a gear to a friend and catching arrows are OURS (they follow from "anything he touches").
