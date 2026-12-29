# Character contracts (7.91.0)

Shift + right-click a story character with a contract: a window shows the needs (met or missing), the goal, the reward and a seal. Table: `npcquest/NpcContracts.java` (36 rows, one per character).
Rules and state: `npcquest/NpcContractService.java`. Window: `client/npcquest/NpcContractScreen.java`; its art: `python3 -B tools/npc_quest_ui/textures.py` (drawn by script).

- The server decides everything. A goal counts from the moment of accepting; a delivery is taken at the hand-in. One contract per character per player, once. State is kept on death.
- Needs: grimoire leaves, a learned magic, an item in the inventory, or a Unique / Ultimate skill.
- Off: game rule `animeMultiverseNpcQuests false`. Admin: `/multiverse npcquest status | open | complete | reset <character>`. Self test: `npcquest.flow`.
- After editing the table: `python3 -B tools/quests/contracts.py`, merge `tools/lang/npc_contracts.json`, `python3 -B tools/quests/gen_quests.py`.

Worst-case cost: nothing ticks. One small packet (at most about 1.5 KB) per open or press, to that player only; presses are limited to one per 5 ticks. No entities, no particles.
