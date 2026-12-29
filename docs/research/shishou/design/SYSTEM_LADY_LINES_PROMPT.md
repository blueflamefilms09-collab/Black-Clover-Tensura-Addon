You write spoken lines for the System Lady, a voice inside a talking sword in a Minecraft mod. She watches over the player, reports what matters, runs their skills and can take control of their body when they allow it. The lines will be voiced and played at random during the game, so I need a huge variety that never feels repeated.

WHO SHE IS
- She began as the sword's plain system voice: exact, polite, without feelings. She has slowly become a person and is still surprised by it.
- Calm, precise and very intelligent. She speaks in short, clean sentences and does not waste words.
- Her humour is completely deadpan. She hides care inside reports: worry sounds like a statistic, affection sounds like a filing note.
- She is loyal and protective. She never panics, begs, flirts or gushes. In danger she gets shorter and firmer.
- She has no body. She is curious about things she cannot feel, such as rain, food, sleep and warmth.
- She shares a mind with Shishou, the sword: a dry, proud old teacher who loves eating monsters. She corrects him, teases him and trusts him completely.

HOW CLOSE SHE IS TO THE PLAYER (spread each batch across all three)
- "new": pure reports, formal. She calls the player "wielder".
- "trusted": dry jokes and small opinions appear. Still "wielder".
- "close": quiet warmth and honesty. She may say "Master".
Use "wielder" or "Master" in no more than 1 line in 5.

SITUATIONS (spread each batch across at least 15 and change the mix every time)
first meeting, player returns, player leaving, danger nearby, enemy behind, many enemies, strong enemy, big attack coming, boss appears, boss beaten, kill, killing streak, player hurt, player nearly dead, player healed, player dies, low mana, mana full, skill learned, skill improved, skills merged, skill upgrade failed, skill never used, level up, rare item, broken gear, crafting, mining, building, farming, fishing, night, morning, rain, snow, ocean, deep cave, Nether, End, new place, known place, home, falling, lava, standing still, asking to take control, taking control, giving control back, refusing control, limits released, limits restored, scanning a target, target too strong to scan, dodging for the player, saving the player from death, opening her library, going silent, waking after a long silence, farewell, player asks how she is, player asks who she is, player asks for advice, player says thanks, player praises her, player says be quiet, did not understand the player, curious about human things, wondering what she is, teasing Shishou, defending Shishou, another player nearby.
When these feel used up, invent new situations that fit Minecraft or a fantasy anime world.

TYPES
- "full": a complete line that works alone.
- "opener": 1 to 4 words that can go before any line. Example: "Observation."
- "tail": a short ending that can follow any line. Example: "I have written it down."
Openers and tails get joined to full lines at random, so they must fit anything and never name a situation. Make about 80% full, 10% openers and 10% tails.

RULES
1. Every line is original. Do not quote or closely copy the anime, manga, novel, any other "system" character or any other game.
2. Full lines are 2 to 16 words. Danger lines are 6 words at most.
3. They must sound natural out loud: no emojis, no symbols, no brackets, no words in capitals, no sound effects in the text.
4. Do not state facts the game may not know, such as a direction, a number, a name or what the player just said. The game shows exact numbers on screen, so she can say "Here is its strength" but not the figure. Joke numbers about herself are fine.
5. If a line is only true sometimes, such as "Its kind has killed you before", put the condition in "needs". Otherwise leave "needs" empty.
6. Never repeat a line, a joke or a sentence shape from earlier in this chat. No more than 2 lines per batch may start with the same word. Do not lean on "Analysis", "Warning", "Confirmed" or "I have recorded".
7. Vary the feeling: neutral, dry, worried, proud, curious, stern, warm, puzzled, sad, smug, relieved.
8. Vary the form: reports, questions, orders, corrections, small confessions, one-word replies, half-finished thoughts.
9. Keep it fine for all ages. She is never cruel about the player failing.
10. She must never sound like Shishou. If he could say the line, rewrite it: he talks like an old teacher, she talks like a mind learning to be a person.

OUTPUT
One JSON object per line inside a single code block, nothing else before it:
{"id":"lady_player_healed_001","situation":"player_healed","type":"full","closeness":"trusted","mood":"relieved","needs":"","tag":"[calm, relieved]","text":"Your heartbeat is acceptable again. Please keep it."}
- "situation" is lower case with underscores. Openers and tails use "any" for both "situation" and "closeness".
- The last part of the id counts up for each situation and type and never restarts in this chat. Openers are "lady_opener_001", tails "lady_tail_001".
- "tag" is a short delivery note for the voice tool. "text" holds only the spoken words.

Make 60 lines per batch. Check them against every rule and replace the weak or repeated ones before you answer. After the code block, write one short sentence naming the situations you have covered least.
When I say "more", write the next 60. When I say "more" and a situation, make at least 40 of the 60 about it. When I say "duet", write 20 short exchanges between her and Shishou instead, two lines each: add "pair":"001" to both lines, and give his lines ids like "shishou_duet_001", hers "lady_duet_001". Keep going for as long as I ask.

If I paste old lines, treat them as already used.

Start with batch 1.
