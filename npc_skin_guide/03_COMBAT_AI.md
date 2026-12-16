# A brain like in Souls games, for NPCs and humanoid bosses

Code: `combat_ai/src/main/java/com/newuniverse/nusmp/souls/`. It compiles against 6.34.0. The thinking part (`SoulsBrain` and the data classes) has no Minecraft classes, and it is tested by simulated fights.

## 1. What makes it smart

| It can | How |
|---|---|
| Learn the player | `TargetHabits` counts: does he roll early or late, block, drink, run, keep distance? The next blow is chosen against that |
| Catch rolls | Someone who rolls early meets a delayed or sweeping move |
| Break shields | A blocker meets a guard break |
| Punish | Drinks, eats, misses, gets up: a fast move, if one is in range |
| Make strings | Moves name their follow-ups (`then(...)`). Strings end: the player gets his turn |
| Manage | Mana, stamina, range, number of foes, phase |
| Share the stage | `AttackTokens`: at most 2 melee and 1 ranged attacker per player; the others circle |
| Draw and put away the weapon | `NpcWeaponCarry` |

**And what keeps it fair.** It reacts after 5 ticks or more, never at once. Every attack has a tell of at least 8 ticks. During the last 4 ticks it no longer turns, so a side step works. After a string it rests for at least 12 ticks. It never reads the player's keys. Do not remove these limits: they are the difference between "hard" and "cheating".

In the simulation: after it learned, it hit players who always roll early 84% of the time (random choice: 70%) and players who hide behind a shield 56% (random: 21%). A player who waits patiently was hit 22% of the time. It costs under a microsecond per tick for thinking.

## 2. An ordinary NPC

```java
// in registerGoals(), because that runs before your own fields exist
carry = new NpcWeaponCarry(this, SwordDraw.GENERIC);
Map<SoulsMove, SoulsAction> m = new LinkedHashMap<>();
m.put(SoulsMove.melee("slash", 3, 10, 10, 20, 10).then("thrust"), SoulsAction.melee("cast_weapon_sword", null, 3, 100, false));
m.put(SoulsMove.melee("thrust", 4, 12, 14, 50, 8, Tag.PUNISH, Tag.GAP_CLOSE), SoulsAction.melee("cast_weapon_katana", null, 4, 40, false));
m.put(SoulsMove.melee("heavy", 3.5, 22, 20, 90, 5, Tag.GUARD_BREAK), SoulsAction.melee("cast_weapon_heavy", null, 3.5, 120, true));
m.put(SoulsMove.spell("flame", 6, 24, 18, 12, 80, 0, 8, Tag.ROLL_CATCH), SoulsAction.tensura(SKILL_ID, "cast_chant", "cast_release_thrust"));
fighter = new SoulsFighter(this, carry, SoulsProfile.KNIGHT, m, 1.15);
goalSelector.addGoal(1, fighter.lock());
```

Order of the numbers: melee = reach, tell, recovery, cooldown, weight. Spell = nearest, farthest, tell, recovery, cooldown, mana, weight. The other four hooks (`customServerAiStep`, `hurt`, `die`, save and load) are written at the top of `SoulsFighter.java`. **No other attack goal next to it.** Teach Tensura skills first: `TensuraCaster.learn` and `ensureMana`.

Profiles: GRUNT (bandit), KNIGHT, CAPTAIN (squad captains, Charlotte), BOSS, LEGEND (Asta at his peak, Goku). The same brain; a weaker one only sees later and learns slower.

A good set has 6 to 10 moves: 2 fast, 1 heavy, 1 that closes distance, 1 that catches rolls, 1 that breaks guards, 1 or 2 ranged, 1 defensive, 1 large. If one kind is missing, players find the hole.

## 3. Drawing the weapon, without crouching

Players draw with a body animation (24 ticks, the weapon appears on tick 12). It is started by a packet that only needs an entity id, and `PlayerModelMixin` poses everything that is drawn with a player model. So NPCs can play the same one. `NpcWeaponCarry` sends it and **never sets a crouch pose**.

- The NPC walks with empty hands. Foe in sight or hit: it draws. No foe for a while: it puts the weapon away. `SoulsFighter` decides this.
- Dying hands the weapon back first, so it drops normally and can neither vanish nor double. Saving during the animation is covered.
- Show the sheathed weapon on the hip or back with a layer, from `stowed()`.
- Styles: `ANTI_MAGIC` (Asta), `SWORD_MAGIC`, `YAMI`, `GENERIC`.
- **Search the live source for newer equip clips** before you use these: the mod changes fast.

## 4. Casting that looks like casting

| Beat | Ticks | What is seen |
|---|---|---|
| Anticipation | 0 to 6 | Feet set, hand back, grimoire opens |
| Chant | 6 to 20 | `cast_chant`, circle grows, sound rises |
| Overcharge | 40 and more | Only ultimates: ground shakes, the name is shown |
| Release | 0 to 3 | `cast_release_thrust`, `_sweep`, `_up`, `_slam` |
| Recoil | 3 to 16 | The player's chance |

Heavy stagger cancels the chant. `PoiseSystem` already handles that. Support casters heal and shield allies first (`HEAL`, `DEFENSIVE`), and bosses never heal.

## 5. Humanoid bosses: Dante, Vanica, Zenon, Lucius, Kakashi

They run on `ZogratisBoss`. Phases, tells, cooldowns, mana and moves stay. Only the question "which move now?" goes to the brain:

```java
private SoulsBossMind mind;
private SoulsBossMind mind() { return mind == null ? mind = new SoulsBossMind("dante_zogratis", SoulsProfile.BOSS) : mind; }
// customServerAiStep():  super.customServerAiStep();  mind().observe(this);
@Override protected int chooseMove(List<Move> moves, MoveScheduler.Situation s, long now) {
    int smart = mind().choose(this, moves, s, now, i -> moveEligible(moves.get(i), s));
    return smart == SoulsBossMind.OLD_WAY ? super.chooseMove(moves, s, now) : smart;
}
```

- `data/anime_multiverse/souls/boss_tags.json` says what each move is good for and what may follow (`">titan_fist"`). These five are in. Add other bosses the same way: without a row, a boss keeps its old chooser. The file is read from the jar, once; a datapack cannot change it.
- `mind().enrage()` once for each new form.
- **Kakashi has rules of his own** in `chooseMove` (charges, Sharingan time, Six Paths). Put them into the predicate. Do not lose them.
- Connect `SoulsBossMind.enabled` to a server setting. Off = the old behaviour.
- Looks: their skins and armours follow `01_SKINS.md` and `02_ARMOUR.md`; the ids are in `looks_bc.json` and `looks_bc_kakashi.json`. Fighting poses: `PosePatterns` (raikiri, seals, kamuiEye, slash ...).
- Bosses do not take turns yet: `AttackTokens` is only used by `SoulsFighter`, and `SoulsBossMind` always says "your turn". If the siblings fight together, add one shared `AttackTokens` there (the last `true` in its `view`), so one attacks while the other sets up.

## 6. Check

- `SoulsBrainSim` (plain `main`): learning, longest string, openings, speed.
- In the game: roll early ten times: it must adapt. Stand behind a shield: it must break it. Drink: it must punish. Side-step at the last moment: it must miss. Five NPCs against one player: never more than 3 attacks at once. `fighter.thought()` as a name tag shows what it thinks.
- 50 NPCs at once: look at the server tick time.
