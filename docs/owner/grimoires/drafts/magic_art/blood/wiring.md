# Blood Magic (BloodSpells, 17 pages)

## Figures and pictures
- Figures, built in Blender (models.py): blood_beast, blood_pup, blood_scythe, blood_hand, blood_cross, blood_spike.
- Picture: tex/magic_kit_draft.png (becomes magic_kit_blood). No own see-through picture.
- Everything else is mesh: painted liquid (dark body, bright rim), splashes, lashes, pools.
- Worst case: one drawing per effect, at most 2095 faces (herd zone); the parts sent several times at once stay under 1200.

## Needs code
- puppet_bloodflow: the hand and strings stand where the foe was when it was cast; to follow a walking foe the effect must be sent with sendFollowing on the target.
- thorn_sigil, crimson_rain: the quiet MAGIC_CIRCLE of the field stays under them (hiding that shape would also hide the chant circle).
- blood_bullet: the drawing flies to the far end of the sent line (32 blocks) even when the bolt hits earlier; ending it at the hit needs the hit effect to cancel the flight.
- red_beast and herd_of_red_beasts are character pages: check take.py adds their rows with the others.
- Not drawn: ultimate_blood (other system).

## Sources
- English Black Clover Fandom, through search summaries only (the pages answered HTTP 402 and could not be fetched): Red Beast, Herd of Red Beasts, Blood Magic category (Scaffold of Fresh Blood, Curse-Breaking Blood Cocoon, Puppet Bloodflow, Jets of Blood).
- Japanese search: nothing spell-specific found.
- Repo docs/magic/pages15_batch5.md: canon notes for jets_of_blood, scaffold_of_fresh_blood, curse_breaking_blood_cocoon, lifeblood_scythe.
- Mod's own pages (no canon): blood_bullet, crimson_rain, blood_pact, blood_whip, hemorrhage, blood_spikes, blood_surge, blood_frenzy, thorn_sigil, sanguine_eruption.

## Not happy with
- puppet_bloodflow from behind: the hand reads, but small at 9 blocks; seen from the side it is high above the frame.
- blood_surge: from straight behind it is a wall with a crest and five claws, the curl only shows from the side; close by from the side it is a lot of red.
- lifeblood_scythe: the upright swing is thin from the side; the low reaping arc carries that view.
- blood_bullet hit: smaller from straight behind at 10 blocks than from the side.
- blood_pact: the ring is as wide as the spell (5 blocks), so its lines still cross the lower corners from behind.
- Seen only in the film pictures, not in the game.
