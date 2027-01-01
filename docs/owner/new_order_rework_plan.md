# New Order rework: what the owner asked (2026-12-24) and what is still open

Status: **plan only, nothing built.** Source: owner's play test of 7.22.0 (the orb effect looks great; the rules seemed to do nothing).

## Found
- A rule only starts after the skill key is **held for 1 second**. A tap only changes the shape (Body, Hazard, World). Nothing told the owner this. After a rule starts, nothing says what it gave.
- Weapon is a second hit after your own hit (not a spawned weapon); Giant mirrors your swing after a 1 s warning (not a standing giant); both only show when used.

## Asked
1. Explain "hold for one second to set a rule" **in the skill text and the mode text** (small, safe change).
2. Domes and targeted rules should work like the anime: you **name the thing** (air, a place, a creature, a weapon) and players should be able to **mix and match** instead of a fixed set; the player customises how a rule works (example: Weapon = hold the weapon you want to name).
3. **At most two players** in the world can have the skill.
4. Body buffs toggleable after mastery and in Themis (earlier message).
5. Show what a rule gave when it starts (actionbar line; Rule Wheel shows each effect).

## Open questions (owner)
- Two holders: is it two in the whole world (like the one Shinso sword), counted by the server, with the third drop or purchase refused? What happens to a third who would learn it: refuse, or take it from the weakest?
- "Mix and match": which parts should the player choose? My suggestion: **what is named** (self / the thing you touch / an area), **what the rule does** (pick from the existing 14 plus 4 Themis effects), and **the shape of the area** (dome, wall, patch). Please confirm or give an example in the anime's terms.
- Strength of the always-on Body buffs (my suggestion: about half of the sealed ones).
- The first step I will take when you say yes: items 1 and 5 (text and feedback), then 4, then 3, then 2 (the big one, needs a mock-up of the naming screen first).

## More requests (owner, 2026-12-24, second message)
6. **Weapon rule:** the floating swords on the side look great, but they should be able to be made smaller; fine-tune: when used they make floating swords that do not last. Wanted: **spectral 3D copies of the weapon you hold**, floating around you for **about one minute**, **auto-attacking anything near you** (today the second hit only happens when you hit something yourself).
7. **Dropping a rule:** when a third rule is tried ("Two rules already stand"), **a prompt pops up on screen asking which rule to drop** (click one), instead of making the player go back to the skill and drop one by hand. Today the way to drop is: sneak and press the skill key on that rule's mode, or right-click the rule on the Rule Wheel (`;`).

### Plan for these (needs owner yes; numbers are proposals)
- Weapon: up to 3 spectral copies (server cap, setting), each a real 3D model of the held item orbiting you, lasting 60 s, striking a foe within 4 blocks at most once a second each; damage through `BalanceLaw` (owner to approve the numbers; proposal: each copy hits for 25 % of the held weapon's damage). Cost bounded: at most 3 entities-as-visuals per player (client-drawn, not real entities), one scan of foes every 10 ticks per owner, only while the rule stands. A client setting scales the size of the swords (0.3 to 1.5).
- Drop prompt: a small screen with the two standing rules as buttons (click = drop it and set the new one); one packet each way, validated on the server.

## More requests (owner, 2026-12-24, third message)
8. **Giant** lasts **until the player drops it** (no timer). Its attacks get fine-tuned: **different attacks**, and it **combines with other rules** as in the anime (example: a rule that makes a laser tangible so it can be held and used as a weapon). The Giant can **grab lasers or abilities and use them or send them back to the sender**.
9. **Voice chat compatibility** (Simple Voice Chat is the only one known): when it is installed, a **server config or game rule** lets a player **speak a rule aloud** to set it, like the anime.

### What the repo already has for item 9
Simple Voice Chat API is already a compile-only dependency, and the Dragon Ball wishes already listen through it: `dragonballs/voice/` (`DbVoice`, `DbVoicePlugin`, `SpeechEngine`, `VoiceGate`), recognising words with an **offline Vosk model** on the server (no cloud, nothing leaves the server), with caps (`voice.maxListeners`), nothing running when voice is off or the mod is absent. The plan reuses that: a New Order grammar (rule names and "give it the name"), the same gate and caps, per-player UUID state, a server setting `neworder.voice` (default false) plus a game rule. Players who talk must be told the server listens to the microphone (a one-time notice, as the Dragon Ball wish does). Worst case: the same as Dragon Ball: at most `voice.maxListeners` players are listened to at once.
### Open questions
- Giant grabbing and sending back: is this the existing **Catch** rule's idea applied to beams and spells as well as arrows, with the Giant doing the catching? (my reading: yes, Giant gets its own catch)
- Which rules should combine, and how (rule "Weapon" + a laser = a held laser blade)? Please give 2 or 3 examples from the anime; I will not invent the combination rules.

## Feedback on the Rule Wheel and Vacuum (owner, 2026-12-24, fourth message)
Loved the wheel. Asked:
10. **Rule Wheel:** the rule icons should **circle around the centerpiece**; the **pillars should be 3D**; the icons the owner called perfect stay as they are: **Footing, Slick, Shove, Heal Cut, World of Order, Sanctuary, Refuse, Body, Weapon**. The others (Vacuum, Bind, Hazard, Giant, Volley, Wall, Catch, Rebel, Gravity) get a fine-tuning pass (rule 26: show a preview first).
11. **Vacuum:** everyone inside the orb **except the owner** gets a suffocation-style effect (proposal: Wither or Nausea plus Poison, as server settings), and Vacuum gets **variants**, e.g. **Vacuum of healing magic** that absorbs the healing around in the dome. The orb **grows with mastery**, and with Themis it is **very large**.
### Proposals (owner to approve; these change balance)
- Vacuum base: Nausea (always) + Wither I while inside; Poison is left out because it can be removed by milk-like cures and Wither already does the job. The owner is not hit (they are already excluded from the damage of the base rule; the old text said "it hurts you too": changed to "never the owner" as asked).
- Radius: 4 blocks at 0 % mastery, +4 at 100 %; Themis ×2.5, capped by `worldRadius`-style server setting. Cost bounded by the existing per-tick caps (`maxFields`, one scan every 10 ticks).
- Variant "Healing": while inside the dome all healing received by anyone except the owner is cancelled and 50 % of it goes to the owner (proposal; owner to confirm absorb vs only cancel).

## New Order screen and combinations (owner, 2026-12-24, fifth message)
12. The **variants / mix-and-match idea applies to EVERY rule**, not only Vacuum.
13. New Order gets its **own hero-style menu** (like the Shinso system screens), themed **stars and stripes / the American flag**, showing **all the combinations** a player can make. Rule 26 applies: **mock-up first**, unique design, built from the existing UI kit.
14. Every combination a player can make must be **high quality** (looks and function).
15. **Bind** (and anything that looks like it) needs a looks pass: the owner is sending a **screenshot**; waiting for it.
### How to keep 14 honest
"Every combination" is only finite if the combinations are written down. Proposal: one table (rule x variant x shape), a fixed list of allowed combinations (target: at most about 60), each with a looks check and a self-test line, shown on the new screen. Anything not in the table is not allowed, so nothing untested can be made.

## Bind screenshot (owner, 2026-12-24)
Screenshot: Training Dummy, line "From now on: you shall not move.", the seal bar at the lower left shows **Body** and **Bind 6 s**. So **the rule DID set** (the holding works; Body and Bind were standing). The look of Bind: a flat gold ring lying on the ground round the target's feet with thin posts and four gold balls, and a gold halo above the head.
Owner: "anything that looks like this needs fine tuning".
Reading and proposal (needs owner yes, preview first, rule 26): the flat ring on the ground reads as a painted disc (the owner's look rules say nothing painted on the ground). Replace with **3D written chains/bands wrapping the body** at three heights (ankles, waist, neck) that tighten and glow while the target is held, small gold links, the halo kept smaller; no flat disc. The same pass applies to any rule whose look is a flat ring on the ground (check Hazard, Slick, Footing, Vacuum, Gravity and others) so they stand up in 3D.

## Built in 7.24.0 (first slice)
The chains of Bind, four airs for Vacuum, longer times, the wet Slick, the glass World of Order, runes that stay on the body, walking on air and flight, Heal Cut as an open wound, Rebel as a passive, the drop question, the info card, chat lines, the Giant's fist as your own blow.

## Still wanted, not built (owner, 2026-12-24, later messages)
16. **Names:** some orders fail when you do not know the target's current name (the Tensura name too); the holder cannot see Tensura names in chat or above heads; an option asks a player for their name and gives the current one.
17. **Body:** a ladder up to All Might strength with mastery; body rules as switches after the evolution; higher nullifications; two complete forms, **Full Hero** and **Full Villain**.
18. **Giant:** a true see-through copy of the player (own skin, armor, weapon, visible effects), different attacks, catches beams and gives them back.
19. **Weapon:** spectral 3D copies that fight on their own for about a minute, can be made smaller.
20. **A third, God-grade stage** after Themis: the owner remembers three stages, the design only had two. Needs a name, its rules and what it takes to reach it.
21. Shapes for every other rule, the wheel pass (icons circling, 3D pillars), the stars-and-stripes menu with every combination (mock-up first), rules spoken through voice chat, at most two holders on a server.

## My Hero Academia skills for later
**Remind the owner of this list once all current Ultimate skills are fine-tuned and fixed (owner asked for this).**
- **One For All** (Unique, one part per quirk, opened by mastery): full endgame Deku with Gear Shift / Top Gear, Danger Sense, Black Whip, Smoke Screen, Float, Fa Jin.
- Half-Cold Half-Hot, Overhaul, Decay, Erasure.
