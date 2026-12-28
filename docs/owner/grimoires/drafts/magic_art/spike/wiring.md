# Spike Magic: wiring

`SpikeSpells.java` (art name e.g. `spike`, book = the Spike book). 15 pages: attribute_bolt, attribute_cut, attribute_field, attribute_domain, attribute_guard,
spike_eruption, spike_wall, spike_urchin, spike_armor, spike_impaling_field, spike_jab, spike_vault, spike_lance, spike_snare, spike_garden. ultimate_spike is left to the other system.
The client class shares its simple name with `book.SpikeSpells` (other package).

Figures and pictures: none. Every spike is faceted procedural geometry (the approved SpikeFlow look), so no Blender or Blockbench model was made.

## needs code
- ElementBook.castCircle for Spike is itself a SPIKE_FX1 (following, 22 t, sent inside the page's cast): filter it before rows.txt is applied, or it is drawn as the page's cast art (and uses up `!`).
- Prop sends (pillar strike and end, urchin burst: SpikeProps / ShakudoPropKit, sent from the entity tick) carry no page tag. The prop must keep `SpellArts.now()` at spawn and tick inside `SpellArts.during`; until then the pillar pop and the urchin burst drawings are not seen.
- The snare drawing stays where it was sent; it does not follow a held foe that is moved.
- The urchin drawing flies straight; the prop homes. Better: the drawing follows the prop, or the prop's model alone is used after the first ticks.

## sources
All spells are original to the mod: page descriptions, server code, SpikeFlow.java, docs/attributes/spike_rebuild.md, docs/magic/pages15_batch8.md. No Black Clover wiki page for Spike Magic was found (English and Japanese web search; none in .github/wiki).

## not happy with
- From behind, spike_snare, spike_garden and attribute_field are small at 8 to 10 blocks; they match the radius the server hurts.
- The eruption line is straight ahead, so from behind the pillars overlap each other; the V of side spikes is what shows.
- spike_vault puts a lot of earth and steel right under the caster for a third-person camera.
- Seen only in the preview tool, not in the game: first-person view, slopes, motion, sound.
