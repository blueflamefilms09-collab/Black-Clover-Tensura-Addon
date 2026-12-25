# Heavenpiercer (SUR archer): skill plan, proposal

Same shape as the other SUR kits (`skill/kit/KitRowsSur.java`): 4 Extra, 2 Unique, 2 Ultimate. **Nothing here is in the mod, and there are no damage, cost or cooldown numbers: the owner decides those.** Capitals are the `KitSpec` shape names. Theme: feathers, eagles, white arrows and a sky that breaks. No stars falling, no black holes, no light sword: those belong to other followers.
Only **Breach of Heaven** has a finished effect. Every other effect line is an idea.

## Extra skills (one attack each)

| Skill | Id | Shape | What it does | Its own 3D effect |
|---|---|---|---|---|
| White Shaft | `heavenpiercer_white_shaft` | LINE | One arrow of white light goes straight through every foe in a thin line. | A long four-sided shaft of white light sheds thick gold collars, one every two blocks, that open and break. |
| Covey of Quills | `heavenpiercer_covey_of_quills` | VOLLEY | Five feather arrows leave together and each looks for a foe. | Five thick gold quills fan out, roll about their own shaft and stick in the target, then crumble from the vane inwards. |
| Updraft Vault | `heavenpiercer_updraft_vault` | DASH | They leap backwards on a gust and land ready to shoot. | Two folded wings of solid feathers snap open at the heels and push a ring of blocky dust away. |
| Pinion Screen | `heavenpiercer_pinion_screen` | GUARD | Two great wings close in front of them and take the next blows. | Two rows of overlapping feather plates shut like a gate; each blow knocks one plate out. |

## Unique skill 1: Lord of the High Air (`heavenpiercer_high_air`)

The eagle's side: sight, wind and wings. One toggle wakes eight passives; seven attacks wait on the wheel.

| Passive | Id | Kind | What it does |
|---|---|---|---|
| Eagle's Notice | `heavenpiercer_eagles_notice` | AURA_GLOW | Foes nearby are outlined, also behind walls. |
| Thermal Rider | `heavenpiercer_thermal_rider` | FEATHER | Warm air carries them: they fall slowly. |
| Tailwind Stride | `heavenpiercer_tailwind_stride` | SWIFTNESS | The wind runs with them: Speed. |
| Unhurried Hand | `heavenpiercer_unhurried_hand` | QUICKHANDS | Their hands never shake: Haste. |
| Roost Leap | `heavenpiercer_roost_leap` | LEAPING | They jump as if to a high nest: Jump Boost. |
| Noon Eyes | `heavenpiercer_noon_eyes` | NIGHT_SIGHT | To them every night is noon: night vision. |
| Gilt Down | `heavenpiercer_gilt_down` | PLATING | The feather mantle softens blows: Damage Resistance. |
| Pressing Sky | `heavenpiercer_pressing_sky` | AURA_SLOW | The air grows heavy round them: foes close by are slowed. |

| Attack | Id | Shape | What it does | Its own 3D effect |
|---|---|---|---|---|
| Stooping Talon | `heavenpiercer_stooping_talon` | BURST | A great talon of light grabs the spot they aim at. | Four curved, three-part claws come down round the spot, close, and leave four thick grooves of light. |
| Moulting Gale | `heavenpiercer_moulting_gale` | CONE | A gust full of sharp feathers cuts everyone in front. | Three stepped sheets of wind, bent like shovels, carry spinning feather blades at different speeds. |
| Jesses of Light | `heavenpiercer_jesses_of_light` | PULL | Leather and light bind one foe and draw it to them. | Two flat braided straps wind round the foe, a gold ring locks, and the straps shorten link by link. |
| Circling Hunt | `heavenpiercer_circling_hunt` | NOVA | Eagles of light race once round them and strike everyone close. | Three small folded eagles with solid wings circle at three heights and leave a stepped, breaking trail. |
| Pinned Shadow | `heavenpiercer_pinned_shadow` | CONTROL | Arrows nail the shadows of foes in a circle to the ground, so they cannot walk away. | Dark slabs stretch out from the foes' feet, thick gold nails drop through them and light runs along the edges. |
| Preening Calm | `heavenpiercer_preening_calm` | HEAL | A quiet breath heals them and their allies nearby. | Soft down in small stepped tufts sinks into each ally; a gold quill draws one slow circle on the ground. |
| Domain: The Highest Perch | `heavenpiercer_highest_perch` | CONTROL | A domain: the field becomes a peak above the clouds where foes move slowly and arrows find them again and again. | Broken gold pillars and blocky cloud steps rise in a ring, one giant feather turns overhead as a clock hand. |

## Unique skill 2: The Unbroken String (`heavenpiercer_unbroken_string`)

The bow's side: one bow, one string, no second try. One toggle wakes five passives; five attacks wait on the wheel.

| Passive | Id | Kind | What it does |
|---|---|---|---|
| Full Draw | `heavenpiercer_full_draw` | MIGHT | Every pull is a whole pull: Strength. |
| Cracked Heart | `heavenpiercer_cracked_heart` | RESISTANCE | The gold crack in their chest takes the pain: Resistance. |
| Mended Gold | `heavenpiercer_mended_gold` | REGENERATE | The crack closes itself again: Regeneration. |
| Sun-Warmed Leather | `heavenpiercer_sunwarmed_leather` | FIREPROOF | Straps and bracers know the sun: no harm from fire. |
| Archer's Pressure | `heavenpiercer_archers_pressure` | AURA_WEAK | Who feels aimed at loses heart: foes close by grow weak. |

| Attack | Id | Shape | What it does | Its own 3D effect |
|---|---|---|---|---|
| Plucked Note | `heavenpiercer_plucked_note` | NOVA | They pluck the empty string and the sound throws foes back. | The string becomes a thick bow-shaped wave, three square rings of different height run out and shatter in turn. |
| Two-Headed Shot | `heavenpiercer_two_headed_shot` | VOLLEY | Both eagle heads of the bow shoot at once, at two foes. | Two gold eagle heads grow from the bow, open their beaks and spit a twisted double bolt. |
| Ground the Sky | `heavenpiercer_ground_the_sky` | BURST | An arrow shot upwards brings a piece of the sky down on the spot. | A thick slab of blue sky with a bright edge tips over, falls flat and breaks into big square tiles. |
| Red Banner | `heavenpiercer_red_banner` | BUFF | A red and white banner makes them and their allies fast and strong. | A gold arrow stands in the ground; two folded cloth panels unroll from it and wave in steps. |
| Threaded Needle | `heavenpiercer_threaded_needle` | LINE | A second arrow flies through the wound of the first. | A short hook of light goes out, a thread is drawn tight behind it, then a needle runs down the thread and splits it. |

## Ultimate skill 1: Heaven's Open Wound (`heavenpiercer_breach`)

They drew once and heaven broke. One toggle wakes two passives; three attacks wait on the wheel.

| Passive or attack | Id | Kind or shape | What it does | Its own 3D effect |
|---|---|---|---|---|
| Light Through the Crack | `heavenpiercer_light_through_the_crack` | REGENERATE | Light runs from the crack in their chest: strong Regeneration. | passive |
| Glare of the Wound | `heavenpiercer_glare_of_the_wound` | AURA_BLIND | Foes who come too close are blinded. | passive |
| **Breach of Heaven (their signature)** | `heavenpiercer_breach_of_heaven` | LINE | The arrow becomes an eagle of light and breaks through everything in a long lane. | **Done:** `fx_breach_of_heaven.png`, `.gif`. Two thick, jagged panes of night sky close across the lane, the eagle pierces both, strikes at the end of the lane, and a tall star of light opens there; the eagle rises over it whole, then opens into one wreath of feathers. |
| Hail of Panes | `heavenpiercer_hail_of_panes` | BURST | The broken sky rains down over a wide place. | A cracked round ceiling appears high up and drops its thick shards one after another; each stands in the ground for a moment. |
| Hole in the Blue | `heavenpiercer_hole_in_the_blue` | PULL | The hole they shot drags foes to it and lifts them. | A jagged gold-edged hole with steps of paler and paler blue behind it; loose tiles of ground tumble up into it. |

## Ultimate skill 2: The Eagle That Carried the Sun (`heavenpiercer_sun_eagle`)

The old eagle of their bow wakes and fights beside them. One toggle wakes two passives; three attacks wait on the wheel.

| Passive or attack | Id | Kind or shape | What it does | Its own 3D effect |
|---|---|---|---|---|
| Brood Warmth | `heavenpiercer_brood_warmth` | AURA_ALLY_REGEN | Allies near them slowly heal, as under a wing. | passive |
| Scorching Plumage | `heavenpiercer_scorching_plumage` | AURA_BURN | Foes close to them catch fire. | passive |
| Mantling Wings | `heavenpiercer_mantling_wings` | GUARD | Giant wings bend over them and their allies and hold off harm. | Two huge wings of three feather rows rise from the ground and close into a tent; feathers glow where they are struck. |
| Sun in the Claws | `heavenpiercer_sun_in_the_claws` | NOVA | The eagle drops the sun it carries at their feet. | Two claws hold a many-sided sun with turning plates; it falls, sinks in halfway and bursts plate by plate. |
| Thousand Quill Dawn | `heavenpiercer_thousand_quill_dawn` | CONE | One wingbeat sends a wall of burning quills over all in front. | One wing sweeps from right to left; rows of thick quills leave it one after another in a rising step pattern. |

## Admin testing
If this kit is approved, `/skilltest` covers all of it through the skill registry, like the other kits.
