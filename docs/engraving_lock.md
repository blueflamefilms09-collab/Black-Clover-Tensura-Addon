# Engraving lock (4.33.0)

Owner request: the engravings on the mod's weapons must not be removable, and they must stay on the weapon they were put on.

## What it does
A stack of one of this mod's items that has been engraved (marker `NUEngraved` from `WeaponEngravings`, or `NUFranchise` from `FranchiseEngravings`) is **locked**:

| Way to lose or move an engraving | Result |
|---|---|
| Grindstone, engraved weapon in either slot | no output (nothing is stripped) |
| Anvil, engraved weapon in the right slot (its enchantments would be merged onto another item or a book) | no output |
| Anything else that strips enchantments (another mod, a command) | the once-a-second pass restores every table engraving of that weapon |

Restoring only raises a missing or lowered engraving to the level of the weapon's own table; it never lowers or removes anything, so the Relic Forge's extra engravings and higher levels are not touched.

## Settings
Server config `engravingLock` (default `true`). `false` gives the old behaviour exactly.

## NEW / REPLACED / KEPT
- NEW: `item/EngravingLock`, `item/EngravingLockSelfTests` (self-test key `engraving.lock`), the setting, `EngravingLockSourceScanTest`.
- CHANGED (appended behaviour only): `WeaponEngravings.engrave` and `FranchiseEngravings.engrave` no longer stop at the marker when the lock is on; they run their table again and report whether they put something back.
- REPLACED: nothing. KEPT: every table, every marker, the once-only first engraving.

## Worst-case cost (rule 11)
No new tick handler, entity, packet or state. The anvil and grindstone events fire only while a player has that screen open and read two stacks' custom data. The restore pass reuses the existing once-a-second inventory pass: per engraved weapon at most its table (about 1 to 5 enchantment lookups); a player inventory is at most 41 stacks.

## Not checked
Nothing was tried at a real anvil or grindstone. Items engraved by other classes (`RelicEngravings`, `DjinnWeaponEngrave`, `ArmorEngravings`) are locked against the anvil and grindstone (they share the `NUEngraved` marker) but do not get the restore pass. Repairing an engraved item at a grindstone is also blocked (the grindstone cannot tell repair from stripping).

# Engravings stay on their item (7.67.0)

Owner request: far too easy to put the mod's engravings on anything with Tensura's skills; they should be passives of their item, and only a few may be moved.

Why it was easy: Tensura's Researcher and Godly Craftsman learn every engraving of an item for good and put it on anything; the synthesis menu copied ours too.

- An engraving of this mod works only on the items it belongs to (`WeaponEngravings`, `FranchiseEngravings`). `item/EngravingHome` decides.
- Researcher / Godly Craftsman menu: a bound engraving has a highest level of 0, so it cannot be chosen, also when it was learned earlier (`ResearcherEngravingMixin`).
- Synthesis: it does not go over to the result; separation: it is not offered (`SynthesisEngravingMixin`). Relic Forge: a book with one is refused.
- Any other way (another add-on, `/enchant`): it comes off within a second in a player's inventory, with a line on screen. Not for players in creative, and not on weapons that were engraved at the Relic Forge before.
- May be moved (tag `anime_multiverse:movable_engraving`, a datapack can change it): Automail Plating, Spirit Tortoise Ward, Delver's Resolve, Hunter's Whistle, Cook's Harvest.
- Tensura's own engravings are not touched, also not those on this mod's weapons.
- Server config `engravingsStayOnTheirItem` (default `true`); `false` = the old behaviour. An engraving that already came off does not come back by itself.
- Self-test `engraving.home`. Cost: one component read per inventory slot per second (41 per player), a few map lookups per engraving; no packets except the line on screen.
- Limit: an item put into a Curios slot within a second of an odd `/enchant` keeps the engraving until it is back in the inventory.
