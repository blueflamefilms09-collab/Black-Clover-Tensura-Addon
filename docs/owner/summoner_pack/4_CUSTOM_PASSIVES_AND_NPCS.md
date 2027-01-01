# New passives and new followers

Everything here is **my own design** for this mod, on top of what Allen has in the story. "x" means times the follower's normal hit (file 3).

## Passives for the player

Passives 1 to 5 belong to the Unique, 6 to 14 to Summoner of Beginnings. Each gets an on/off switch on the Power page of the grimoire (file 8).

| # | Passive | Opens at | Effect |
|---|---|---|---|
| 1 | **Open Book** | start | Each card held gives its blessing (file 3) |
| 2 | **Quiet Hands** | Unique 10 % | Followers pick up items and experience within 8 blocks and bring them to you |
| 3 | **Spare Page** | Unique 25 % | A fallen follower's card is not lost: it comes back after 30 s |
| 4 | **Many Eyes** | Unique 40 % | Foes that a follower sees are outlined for you, up to 48 blocks |
| 5 | **Shared Burden** | Unique 70 % | 25 % of the damage you take goes to your Stone followers instead |
| 6 | **Marching Order** | Ultimate 0 % | For each different type in the field: +4 % damage for all, up to +40 % with 10 types. Mixed armies win |
| 7 | **Type Harmony** | Ultimate 10 % | Two types that make a third (Stone + Spirit = Dragon) and stand within 10 blocks open a joint attack, 8x, every 20 s |
| 8 | **Veteran Cards** | Ultimate 20 % | A card gains 1 star for each 100 kills, up to 5. Each star: +5 % and a small visible mark |
| 9 | **Last Word** | Ultimate 30 % | A follower that falls uses its special one last time |
| 10 | **Chain of Command** | Ultimate 40 % | If a King falls, one of its Generals becomes King for 60 s |
| 11 | **Echo of the Master** | Ultimate 50 % | After you use any other skill, the nearest 3 followers repeat it as a small hit (1.5x) in the same element. This ties the army to **all** your other skills |
| 12 | **Borrowed Wings** | Ultimate 60 % | With a Bird or Dragon in the field you can fly. Landing is always safe |
| 13 | **Unbroken Line** | Ultimate 80 % | While at least 8 followers live, you cannot be pushed, frozen or put to sleep |
| 14 | **First Summoner** | mastered | Once per fight, under 30 % health, every card in the book gives its blessing twice for 10 s |

Synergy limits: Echo only answers one skill per second and never another echo. Blessings, Marching Order and stars add together, they do not multiply.

## New followers

Those marked **ready** have a finished model in `creature_designer/ready_models/`.

| Follower | Rank, type | Look | Blessing | Special | Awakened |
|---|---|---|---|---|---|
| **Kiriha, the Loom Empress** (ready) | S Insect | white and violet moth, floating lights | +20 armour over the top value | Silk Field: 8 blocks, foes 60 % slower, allies 20 % faster | Loom of Fate: ties up to 6 foes together for 8 s. They share 50 % of all damage |
| **Cinderjaw** (ready) | A Dragon | black salamander with an anvil on its back | fire immunity | Forge Breath: cone, 3x, melts 30 % armour for 8 s | White Heat: repairs your gear by 20 % and adds fire to all weapons of the team for 60 s |
| **Tidebell** (ready) | A Fish | glowing jellyfish bell | +10 % healing received | Low Toll: heals 8 % to all allies within 12 blocks | High Toll: removes all bad effects, 5 s of protection |
| **Rook and Pawns** (ready: Rook) | A Stone | white castle golem, 8 small pawns | +10 % knockback resistance | Castling: swaps places with you, at once | Promotion: each pawn that lands a kill becomes a knight for 30 s |
| **Twinfang** (ready) | A Beast | black and white wolf with two heads | +10 % attack speed | Two Bites: 2 x 2.5x on two foes | Split: becomes two wolves for 45 s, each at 80 % |
| **Veyra, the Hollow Archer** | A Spirit | faceless archer in a grey cloak | +15 % range of arrows and bolts | Long Shot: 4x at 40 blocks, through walls of followers | Rain of Names: one arrow for each foe you marked |
| **Folio, the Librarian** | B Spirit | small girl with a floating book | +5 % mastery gain | Sorts your cards, fills empty slots by itself | Reprint: brings back the last 5 fallen followers |
| **Nettle, the Quartermaster** | B Grass | plump hedgehog with a backpack | +9 storage slots | Feeds you from storage when you are hungry | Field Kitchen: team buff for 5 min |
| **Astrel, the Star Between** (ready) | secret, S Dragon | dark blue dragon with golden stars | +10 % to all blessings | Star Fall: 6 stars, 2x each, area | Open Sky: 20 s in which all waiting times of your **other** skills run twice as fast |

**All of these are ready now**, also Veyra, Folio, Nettle and the rival Miren. New and ready too: Solenne, Ashkar, Skarn, Vaelith, Zephyrine and Gildmantle, see the end of `2_ALL_SUMMONS.md`.

## The Blank Card: your multiverse idea

A blank card catches the **echo** of something you have beaten, from any world or anime in the mod.

- Drops from bosses only (25 %), or is made from 4 crystals of high quality.
- Use it within 60 s after the boss falls. The card then holds a shadow of that boss: its look, two of its moves, Rank A numbers.
- 1 echo in the field at a time, 3 saved in the book. It lasts 90 s, then waits 10 min.
- Never a player, never another player's creature. A list in the settings says which bosses are allowed.
- The echo drops nothing and gives no boss rewards.

This is the one thing no other summoner skill has, and it grows with every arc you add.

## Astrel: how to find her

1. Own one card of each of the 10 types at Rank A.
2. Catch 5 different echoes from 5 different worlds.
3. Sleep under the open sky. She asks one question: "Whom do you fight for?" The answer only changes her colour.

## NPC: Miren, the Cardless

A rival summoner. She lost her book and fights with cards she paints in the air. Her model is ready. For fighting see `03_COMBAT_AI.md` in `npc_skin_guide`.

- **Trial 1**, before the Ultimate: beat her 5 Rank C creatures with at most 5 of your own. Reward: free choice of one Rank B card.
- **Trial 2**, at 50 % of the Ultimate: she uses Generals. Reward: passive 10 opens early.
- **Trial 3**, mastered: she has her book back and all nine types. Reward: the recipe for the Blank Card.
- Later she sells card skins and gives one card duel a day.
