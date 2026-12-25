# Shinso speech AI: the System Lady and Shishou talk to you

Design only, 2026-12-16. No audio has been made and nothing is coded. Lines: `shinso_lines.json` (made by `make_lines.py`).
Covers **both** voices of the Shinso System: the System Lady and Shishou (the owner supplies the voices).

## 1. What it does

She notices what happens to you, decides whether it is worth saying, builds a sentence and says it aloud with text. You can answer or ask. She remembers things about you. Shishou sometimes answers her.

Shishou already has 41 recorded lines in 18 groups [mod]. Those stay. This adds a brain, mixing, memory and conversation on top.

## 2. Mixing: phrases, not single words

You asked for words mixed at random. Cut-up **single words** sound like an old train announcement, because each word carries the wrong tone. So we mix **whole phrases** at natural pauses:

> [opener] + **core** + [tail]
> "Observation." + **"Night has fallen."** + "I will keep watch."

| Speaker | Recorded clips | Different sentences |
|---|---|---|
| System Lady | 155 | 3,161 |
| Shishou (added) | 42 | 290 |

- **Tone must match.** Each core is urgent, calm, warm, dry or plain; only openers and tails of that tone may join. She never says something cosy while you are dying.
- **Fixed lines stay whole:** takeover, farewell, death and answers are never decorated.
- **Opener 40%, tail 35%, both 10%, core alone 15%.** In danger: core alone 70%, so warnings stay short.
- **No repeats:** the last 12 cores, 4 openers and 4 tails per player are barred.
- Names and numbers are **shown in the text, not spoken**: "Analysis complete." + text "Ifrit, 48,000 EP".

Samples the current bank really produced: "You are bleeding more than I allow. Do not be brave." / "I have stopped counting. That is a lie. I have written it down." / "Your mana is nearly gone. I will keep watch."

## 3. The brain

**Event → score → choose → build → speak.** Every step is on the server.

1. **Events** come from hooks the game already fires (hurt, kill, skill learned, dimension change, login). Slow facts (night, rain, idle, low durability) are checked once per 100 ticks per player. No world scans.
2. **Score** = urgency (0-100) + newness (0-30) + memory bonus (0-20) - times said lately x 15.
3. **Speak if** the score beats the bar: 20 normally, 60 in combat, 90 in quiet mode.
4. One sentence at a time. Urgent ones replace waiting calm ones; nothing cuts off a sentence that has started. A line older than 3 s is dropped.

| Event | Group | Urgency |
|---|---|---|
| Big attack charging | `danger_charge` | 95 |
| Enemy behind, within 8 blocks | `danger_behind` | 90 |
| Health under a third | `health_low` | 90 |
| 5 or more hostiles near | `danger_many` | 80 |
| Enemy EP above twice yours | `danger_strong` | 75 |
| Mana under 15% | `mana_low` | 55 |
| Boss killed | `kill_boss` | 70 |
| Skill learned | `skill_new` | 60 |
| New biome or structure type | `place_new` | 35 |
| Kill, loot, eat, weather, home | same names | 20-30 |
| Standing still 60 s | `idle` | 22 |

**Chattiness setting** (per player): Quiet, Normal, Talkative. Shortest time between non-urgent sentences: 90 s, 45 s, 20 s.

## 4. Mood and bond

- **Mood** (calm, worried, pleased, teasing) follows the last few minutes and shifts which tone wins a tie. It fades back to calm in 5 minutes.
- **Bond** 0-100 grows slowly: +1 for a boss beaten together, +1 per played day, +1 the first time you talk to her each day. It never drops.
  - 0-30: reports only. 30-70: dry humour opens. 70+: warm lines and "Master".
- Bond only changes how she speaks, **never power**.

## 5. Memory

Saved per player, at most 64 small facts: what killed you and how often, biggest foe beaten, places named home, last login day, skills unused for 10 play hours.

She may only say a memory line when the fact is **true**. "Its kind has killed you before" needs that record. The text adds the detail. You can wipe it: `/multiverse system forget`.

## 6. Talking to her

**Talk wheel** (press while looking at nothing, or from her menu): How are you? / Who are you? / My status / What is that? / What should I do? / Thank you / Be quiet / Talk to me more.

**Typing:** start a chat line with "System," or "Shishou,". The line is caught on the server, not shown to others, and matched to about 12 topics by keywords. No match gives "I did not understand. Try other words."

**Advice is worked out, not random:**

| Situation | Says |
|---|---|
| Health under 50% | `advice_heal` |
| Enemy EP over twice yours | `advice_leave` |
| Melee enemy, and you have a ready ranged skill | `advice_range` |
| Otherwise | `advice_win` |

**The two together:** after 1 in 6 non-urgent lines of hers, if Shishou is in your hand, he answers from a `reply_lady_` group. One reply only, so they never loop.

## 7. Playing it

- New packet `SpeakThought`: up to 3 clip ids + the text. The client checks each id against the catalogue, then plays the clips **in a row**, starting the next when the last ends (80-160 ms gap). Clip lengths go in the catalogue at convert time.
- Keep the mod's `VoiceLimiter` rules [mod]. Its 4-tick gap would block a 3-clip sentence, so a sentence must count as **one** entry.
- **All clips need the same loudness and trimmed ends**, or joins are audible. The mod's converter already does mono 32 kHz, silence trim and about -16 LUFS [mod].
- Text always shows, in the HUD notice box (`ui/hud_sheet.png`). Others within 16 blocks hear her only if you turn that on.
- Missing clip: show the text, stay silent.

**Config:** server `speech.enabled`, `speech.allowTyping`, `speech.maxPerMinute` (12). Client `speech.volume`, `speech.chattiness`, `speech.textOnly`.

## 8. Voices and more lines

**Owner's decision, 2026-12-16:** they use **their own voices**. The three test voices (Clarice, Sydney, Beatrice) were rejected. Do not generate or pick voices; ask the owner for the recordings.

For unlimited new lines, use `SWORD_LINES_PROMPT.md` (Shishou) and `SYSTEM_LADY_LINES_PROMPT.md` (her) in separate Claude chats. For her, `closeness` new / trusted / close means bond 0-30 / 30-70 / 70+, `needs` is a condition the game must check first, and `pair` joins a two-line exchange. The output has the same parts as this design: `opener`, `full` (the core) and `tail`. Map each `situation` to an event in section 3, and check for duplicates before adding lines to `shinso_lines.json`.

### Live AI instead?
A chatbot that invents new sentences and voices them live is possible, but: it needs a paid key, which must **never** be inside the jar; every sentence costs money; it adds a delay of seconds; and it sends what players type to outside companies. So it is **not in this design**. If you want it later, make it a server option that is off by default, uses the server owner's own key, and asks each player first.

## 9. Build order

1. `ThoughtBuilder` (pure: pick, tone match, no repeats) with tests, reading `shinso_lines.json`
2. Text only, in game: events, score, chattiness. Play with it until the timing feels right
3. Add the owner's voice recordings
4. `SpeakThought` and clip chaining
5. Talk wheel, then typing, memory, and the two-voice replies

**Must pass:** every id in the JSON has a clip and text; no sentence mixes tones; 10,000 random sentences without a barred repeat; memory lines only with a true fact; two players never hear each other's lines by default.
