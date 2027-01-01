# Prompt: Epic Fight compatibility for the Tensura mods (copy everything below the line into the other Claude)

---

I want you to make **Epic Fight compatibility** for the Tensura mods I play with. Minecraft **1.21.1, NeoForge**. It should be a **data pack** first. You have access to my computer, so work from the real jars in my mods folder and never guess an item or mob id.

## The mods

| Mod | Mod id | Last version someone checked |
|---|---|---|
| Tensura: Reincarnated (the base mod) | `tensura` | 2.0.1.x |
| Multiverse of Anime (**my own mod**) | `anime_multiverse` | 7.40.0 |
| Tensura No Index | `tensuranoindex` | 1.3.7 |
| TR Nightmares | `trnightmare` | 1.0.6.5 |
| Tensura Mysticism | `mysticism` | 2.2.1 |

Read the ids and versions again from `META-INF/neoforge.mods.toml` in my jars, because mine may be newer. If you find other Tensura add-ons in the folder, list them and ask me before you add them. Do the mods in this order: base Tensura, my mod, No Index, Nightmares, Mysticism.

## Before you build

1. Find my mods folder. Tell me if Epic Fight is in it and which version. If it is missing, ask me before you download anything.
2. Count what there is: for each mod, how many weapons and how many mobs.
3. Tell me in plain words what the pack will cover and what it can't cover. Then ask me your questions, all at once. Wait for my OK before you write the full pack.

## What is known about Epic Fight (read from the 21.18.0 jar for 1.21.1 and from its docs)

Check these against the Epic Fight jar I have. If the jar and this text disagree, the jar is right.

- Docs: https://epicfight-docs.readthedocs.io/Guides/Weapons/page1/ (weapons) and https://epicfight-docs.readthedocs.io/Guides/Entities/page1/ (mobs). They can be older than the mod.
- `pack.mcmeta` uses `pack_format` 48.
- **Weapons:** `data/<modid>/capabilities/weapons/<item>.json`. **Armour:** `data/<modid>/capabilities/armors/<item>.json`. If an item id has a slash, it becomes a folder.
- A weapon file looks like this:
  ```json
  { "type": "epicfight:tachi", "attributes": { "common": { "impact": 1.2, "armor_negation": 0.0, "max_strikes": 1 } } }
  ```
  Instead of `common` you can use `one_hand` and `two_hand`. Other values: `damage_bonus`, `speed_bonus`. There is also an optional `collider` for the size of the hit area.
- Types the docs list: `axe, fist, hoe, pickaxe, shovel, sword, spear, greatsword, uchigatana, tachi, longsword, dagger, bow, crossbow, trident, shield`.
- **Own weapon types:** `data/<namespace>/capabilities/weapons/types/<name>.json` (style, combos, innate skills, sounds, hit area).
- **Name matching:** the jar has `data/epicfight/capabilities/weapons/item_keyword/*.json` with regexes, for example `.*_axe` and `.*_dagger`. So some weapons may already get a type from their name. Look at what already matches, right or wrong, before you write files by hand.
- The weapon loader also knows `variations` with a condition, so one item can have a different type per state. Look up the exact format in the jar. I need it for weapons that change form.
- **Mobs:** `data/<modid>/epicfight_mobpatch/<entity>.json`. Three ways: `{"preset": "minecraft:zombie"}`, `{"disabled": true}`, or a full file (model, armature, renderer, `isHumanoid`, faction, attributes, living motions, stun animations, combat behaviour). The docs warn that a preset only works well when the mob's class really extends that vanilla class.

## Weapons: the rules

- Every sword, katana, spear, scythe, axe, hammer, dagger, staff, bow, shield and gauntlet of these five mods gets a type that fits **how it looks and what it is in its story**. Not everything is a sword.
- **My own mod already has a sorted list.** Inside my jar, `data/anime_multiverse/weapon_attributes/` holds about 340 Better Combat files, one per weapon, and the `parent` says what it is. Start from this table, then correct single weapons by hand:

  | Better Combat parent | Epic Fight type |
  |---|---|
  | sword, cutlass | sword |
  | rapier | sword (or an own rapier type) |
  | katana | uchigatana or tachi, by length |
  | claymore | greatsword |
  | dagger | dagger |
  | twin_blade | dagger or sword, one in each hand |
  | spear, glaive | spear |
  | trident | trident if it is thrown, else spear |
  | scythe | own scythe type, or spear for now |
  | axe | axe |
  | double_axe, heavy_axe, hammer | greatsword, or an own heavy type |
  | mace | axe or sword, by weight |
  | claw, fist | fist |
  | staff, wand | own staff type that never blocks right-click casting |
  | bow_two_handed_light | bow |

  Files with a different parent, or none: look at them one by one.
- Look at the other mods' jars for Better Combat files as well, and use them the same way.
- **Balance:** start from the numbers Epic Fight gives its own iron, diamond and netherite weapons. A stronger weapon gets a little more impact. No large damage bonuses. Show me a table of the numbers before you finish.

## Mobs: the rules

- Look at every mob's class and model first and sort them into three lists:
  1. **Works by data pack:** the class extends a vanilla mob that Epic Fight already knows.
  2. **Better left alone:** GeckoLib or other custom models. Epic Fight can replace the model of a mob it patches, so a wrong patch makes a boss look like a plain zombie or breaks its attacks. Leave these as they are, or use `disabled` if Epic Fight touches them by itself.
  3. **Needs code:** say what it would take, but don't build it.
- **In my own mod, most characters, followers and bosses are player-shaped but use their own renderer.** Don't put a humanoid patch on them. My approved looks have to stay exactly as they are.
- Bosses with their own attack patterns keep them.

## What a data pack can't fix (test it and report it)

- Tensura skills, magic and casting while Epic Fight's battle mode is on: do right-click and key skills still fire?
- My grimoires: the book at the hip, the open floating book, and casting with it.
- Weapons that change form, and weapons with their own right-click skill.
- Race looks, wings, avatar bodies and armour: does Epic Fight's player model hide or bend them?
- **Better Combat and Epic Fight together:** both want to control the swing. Check if they can run at the same time or if one has to be removed. In my mod Better Combat is optional.

Give me a list of what breaks. For each point say if a setting fixes it or if it needs a small companion mod. **Don't start a companion mod without my yes.**

## How to build it

- Write a small script that reads the item ids from the jars and makes the JSON files from one table (`weapon id, type, impact, armor negation, max strikes, note`). When a mod updates, I run it again and it tells me which weapons are new or gone.
- Make **one zip per mod**, so I can leave out a mod I don't have. If you can show that one combined pack loads with no errors when a mod is missing, offer me that too.
- Only write our own JSON. Don't copy models, textures, sounds or code from any of these mods into the pack, and don't change their jars.
- Don't upload or publish anything.

## Testing

1. Check every file by script: valid JSON, the item or mob exists in the jar, the type exists.
2. **Make a new test world. Don't use my real worlds or change my mod pack without asking.** Load the pack, run `/reload`, and read `latest.log` for Epic Fight errors such as `No item named`, `No Entity named` or `Can't read item capability`. Fix all of them.
3. Try at least one weapon of every type from every mod: hold it, do the full combo, dash attack, guard, and use its skill.
4. If you can't run the game, say so clearly, and give me a short list of things to try myself.

## What I want at the end

- The zip files and where to put them.
- The weapon table: mod, weapon, type, numbers.
- The three mob lists.
- What works, what doesn't, and what you didn't test. Don't say something works if you only checked the file.
- What a companion mod would add, and how big a job it would be.

Start with base Tensura only and show it to me. When I like it, go on with my mod and then the others.
