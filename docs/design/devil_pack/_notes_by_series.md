# Notes by series (balance rows, conflicts, research gaps, decisions)



---

<!-- black_clover_a -->

# Notes - Black Clover, part A

## Balance table
| Devil | Rank | Strongest art | Damage scale | Weakness |
|---|---|---|---|---|
| Lucifero | supreme | King of Devils' Descent | extreme | Anti-Magic ignores his gravity (canon); slow wind-ups on gesture and slam |
| Beelzebub | supreme | Dominion of the Lowest Floor | extreme | Equal spatial magic clashes and cancels it; melee and beams get past Returning Gate |
| Astaroth | supreme | The Vanished Hour | extreme | Anti-Magic cannot be foreseen or frozen (canon); low raw damage outside the ultimate |
| Megicula | supreme | Malevolent Femcantation | extreme | Anti-curse / cleanse; killing the holder lifts every curse (canon); Exploding Life needs a mark |
| Lucifugus | high | Fall of House Faust | extreme | Bright light zones shorten its teleport; ranged foes outside 6 blocks avoid most of its kit |
| Adramelech | high | Hoarder's Daybreak | extreme | Little burst outside Lance and ultimate; Dark Magic swallows its light |
| Baal | high | Atmospheric Execution | extreme | Low damage per cut; breaking line of sight stops most arts |
| Belphegor | high | Abyss Spear / Fourth-Floor Abyss | high / extreme | Slow kit; fire evaporates its zones; mostly control, low burst |
| Asmodeus | high | Fools' Crusade | extreme | Water melts its clay; summons can be ignored to rush the holder |
| Lilith | high | Feathered Glacier | extreme | Demon Fire and fire resistance halve her freezes; bosses immune to freeze |
| Nahamah | high | Hell's Left Hand | extreme | Water and Demon Ice; Fire Body does not stop magic |

Capacity (house values kept): any Supreme (7) blocks a second High or Supreme (cap 10). Two Highs = 10, which allows **Lilith + Nahamah together**; flagged below.

## Conflict list
- **Time stop / hard freeze**: Astaroth's Devil's Stasis and The Vanished Hour, Lilith's Feathered Glacier and Impact Frost Spike, Belphegor's Drowning Sphere. All bounded (max 3s, bosses immune or reduced), but they stack: rule needed, e.g. a 4s "recently frozen" immunity tag shared by every freeze/stasis art in the pack.
- **Mind control**: Lucifero's Devil's Dominion (4 mobs) and Megicula's Unbound Slave (1 mob). Players and bosses immune. Both should respect one shared "controlled" tag so a mob cannot be seized twice.
- **Silence**: Lilith's Frozen Shadow stops casting 2s. If other series add silences, share one diminishing-returns rule.
- **Gravity slam vs. other area slows**: Lucifero's Presence of the Demon King vs. Baal's Vacuum Pocket vs. Belphegor's Sloth Tide: all area slows. Shapes differ (crush + projectile delete / air loss + fire out / wading field) but cap stacking slowness at IV.
- **Projectile reflection/eating**: Beelzebub's Returning Gate, Spatial Mana Domination, Lucifero's Tearing Warp, Lucifugus's Light Eater, Baal's Air Blockade, Belphegor's Still Surface. Rule: a projectile can be captured/redirected only once.
- **Spell undo/dispel**: Astaroth's Undo, Megicula's Decaying World, Nahamah's Shadowburn, Lucifero's Tearing Warp. Ultimates should be immune to all of them.
- **Paired elements**: Lilith/Nahamah arts mirror each other on purpose (shard vs bullet barrage, wave vs wave, blizzard vs twister, ice body vs ember walk, freeze-spell vs burn-buff). Each counters the other's zones on contact.
- **Gravity overlap with BC canon Lucius**: Lucius gains Gravity Magic after absorbing Lucifero. Not relevant unless the mod adds Lucius.
- **Existing mod magics**: Gravity, Spatial, Time, Curse-Warding, Demon Fire, Demon Ice already exist as grimoire magics. Each theme line here says how the devil version differs; the programmer should keep art ids distinct (all ids above are unique to this pack).

## Fusion (needs owner decision)
Canon: Lilith and Nahamah fuse (after Nahamah is cut in half) into one half-ice/half-fire devil far stronger than both, covering the castle in burning ice and firing a freezing sun. Proposal, NOT CANON as a mechanic: if one player holds both contracts, unlock a 10th art "Burning Ice Sun" (ultimate-tier, shared cooldown with both ultimates, 300s). Owner decides if this exists.

## Cannot research (or only partly)
- **Astaroth**: wiki has only name, rank, Time Magic and contracts (Lucius, Julius). No appearance. Look is NOT CANON, design guess; arts lean on Time Magic spells used by Lucius/Julius.
- **Baal, Belphegor, Asmodeus**: wiki gives only level, attribute and Paladin host. No appearance, no own spells. Looks are NOT CANON; most arts are NOT CANON design guesses (marked per art). Canon anchors: Damnatio's instant air slashes (Baal), Acier's water falcon (Belphegor), March of Holy Fools (Asmodeus).
- **Lucifugus, Adramelech**: appearance canon; few spells. Lucifugus arts partly from Paladin Morgen's dark spells; Adramelech's Light spells are NOT CANON.
- Japanese wiki not needed; all pages fetched from the English wiki.

## Needs the owner's decision
1. **Astaroth and Megicula share one ruler seat.** Megicula took Astaroth's place. Decide whether both are contractable, or only one (e.g. Megicula, the canon holder of the seat now). The mod enum already has both.
2. Lilith + Nahamah together (10 points) and whether the fusion art exists.
3. Baal, Belphegor, Asmodeus are not in the mod's Devil enum yet; add them or drop them.
4. Adramelech, Lucifugus: also not in the enum yet.
5. Whether purified-Paladin versions should be separate entries (canon: Lucius purifies Beelzebub, Baal, Belphegor, Asmodeus, Lucifugus). Here they are one entry each, raw devil.
6. Lucifugus's buff depends on light level at the cast point; confirm a single light read per cast is fine.

## Source lines
- Lucifero: english wiki (Lucifero, Gravity Magic, Presence of the Demon King, Heavy Infighting, Evil God's Pressure Craft, Gravity Singularity).
- Beelzebub: english wiki (Beelzebub, Spatial Magic, Spatial Mana Domination, Spatial Rupture, Demon Sword Dainsleif, Lily Aquaria).
- Astaroth: english wiki (Astaroth, Time Magic, Chrono Stasis, Chrono Stasis Grigora, Chrono Anastasis, Lucius Zogratis); look NOT CANON.
- Megicula: english wiki (Megicula, Curse-Warding Magic, Decaying World, Unbound Slave, Exploding Life, Malevolent Femcantation).
- Lucifugus: english wiki (Lucifugus, Morgen Faust, Dark Magic).
- Adramelech: english wiki (Adramelech, Yami Sukehiro, Light Magic).
- Baal: english wiki (Baal, Damnatio Kira, Air Magic); look and most arts NOT CANON.
- Belphegor: english wiki (Belphegor, Acier Silva, Water Magic); look and most arts NOT CANON.
- Asmodeus: english wiki (Asmodeus, Moris Libardirt, Earth Magic, March of Holy Fools); look and most arts NOT CANON.
- Lilith: english wiki (Lilith, Demon Ice Magic, Nahamah).
- Nahamah: english wiki (Nahamah, Demon Fire Magic, Lilith).


---

<!-- black_clover_b -->

# Black Clover part B — notes

## Balance table

| Devil | Rank | Points | Strongest art | Damage scale | One-line weakness |
|---|---|---|---|---|---|
| Liebe | low | 1 | Brotherhood Spark | high | 5-minute cooldown and a 10 s slowness/weakness backlash after the 30 s form. |
| Zagred | mid | 2 | Word: Fall | high | Every art has a visible glyph wind-up; the slab gives a 1 s shadow warning. |
| Gimodelo | mid | 2 | Hound Jaws | high | Clones die in one hit; jaws reach only 6 blocks. |
| Slotos | mid | 2 | Stampede Kick | high | Pure defence otherwise; straight-line dash is easy to sidestep. |
| Plumede | mid | 2 | Dark Prison Hunting Ground | mid | Almost no damage of its own; long cooldowns on the zone and corridor. |
| Walgner | mid | 2 | Dawn Crow | low | Control only; Shadow Drag needs a fresh Crow, Seal also locks the holder. |

## Conflict list
- **Liebe vs the grimoire Anti-Magic:** the mod already has Anti-Magic as a grimoire magic. The contract version is deliberately different: it pierces defences (own-magic buff = 20% penetration), its swords strip one shield or buff per hit, and Edge of Hatred interrupts casts. Rule needed: if a holder has both grimoire Anti-Magic and Liebe, Edge of Hatred and the grimoire coat do not stack (stronger applies), and Grudge Swords' strip counts as Anti-Magic for every "counter: Anti-Magic" line in the pack.
- **Liebe's Brotherhood Spark vs other transform/Unite arts** (e.g. any other "Unite" in part A): only one devil transform active at a time.
- **Stuns/roots:** Zagred Word: Bind (2.5 s root), Walgner Dawn Crow (1.5 s freeze), Gimodelo Hound Jaws (1.5 s), Gravestone Seal (5 s mutual lock). Needs a pack-wide rule: diminishing returns or a shared 15 s "recently controlled" immunity, and all are reduced or nullified vs bosses (already written in each art).
- **Gravestone Seal** is a mutual lock with invulnerability; flagged like a time-stop style art. Bosses immune.
- **Word: Return** reflects one magic projectile; clashes with other reflect arts (e.g. Astaroth/time or spatial redirects from part A). Rule: a reflected projectile cannot be reflected again.
- **Shadow teleports:** Gimodelo Shadow Romp, Slotos Shadow Ferry, Plumede Shadow Corridor, Walgner Shadow Drag are all shadow-pool teleports. They differ in use (self short hop / carry allies / long two-point gate / drag enemies) and must not be combined into a chain: suggest a shared 3 s "shadow travel" lockout between them.
- **Nacht's four devils and the capacity cap:** Gimodelo, Slotos, Plumede and Walgner are a canon set (Nacht holds all four), but 4 Mid = 8 points and the proposal caps Mid at 3. A player can never rebuild Nacht. Probably fine for balance; the owner may want a small set bonus at 2 and 3 of them (Unite Mode combos like Canis x Equus are canon).
- **Shadow vs light counters:** Gimodelo and Plumede note light magic cancelling shadow effects; this is a house idea, NOT CANON. The owner should decide whether light magics get that interaction pack-wide.
- **Dark Prison Hunting Ground** is canon Nacht Shadow Magic used while in Felis mode, not strictly Plumede's own power; Gravestone Seal is canon from Walgner plus Plumede together. Both assigned to one devil each for the pack.

## Cannot research
- None of the six; all have English wiki pages. The four masked devils' pages are short: their characteristic (Pack, Toughness, Agility, Crow) is canon; Hunting Howl (Gimodelo) is fully NOT CANON, design guess. Nacht's per-mode spell lists were not fetched in full (Unite Mode subpages); arts are built from the devil pages, Nacht Faust, Dark Prison Hunting Ground and Monument of Atonement.

## Needs the owner's decision
1. **Liebe's rank (exception or not).** By canon he is lowest-ranking, so he is placed at low (1 point, 3 arts). Argument for an exception: rank in canon is a birth caste, not power; Liebe's Anti-Magic is the strongest anti-devil tool in the story and a 1-point slot that strips shields and interrupts casts is very efficient. Argument against: the mod already gives Anti-Magic as a grimoire magic, so the contract need not be big; keeping him low makes him a cheap "anti-devil" pick, which fits his story (bottom of the heap, still kills kings). Recommendation: keep low, keep the arts as written (they are bounded and modest), but if playtests show every build taking him, raise him to mid (2 points) without adding arts. He should not be allowed to merge either way.
2. **Zagred's rank.** Canon high-ranking, set to mid by the house rule (canon high -> mid). He is the only canon-high devil in this part and was the antagonist of a whole arc. If the owner wants him mergeable, raise him to High and add 2 arts plus an ultimate (candidates from canon: underworld beast summon, dismantling trident, magic-eating flood). Contingency merge lines are in black_clover_b_merge.md.
3. **Set bonus for Nacht's four devils** (see conflict list).
4. **Pack-wide crowd-control immunity rule** (see conflict list).

## Devils added beyond the given list
- None. The wiki's Devil gallery template and the Highest-ranking and Mid-ranking devil categories list exactly 17 named devils: the 11 in part A plus the 6 here. Paladins (e.g. Yami, Morgen as host of Lucifugus) carry unnamed incarnated devils or devils already in part A, so there is no other named devil to add.

## Sources
- Liebe: english wiki (blackclover.fandom.com, Liebe; Devil for the lowest-rank note)
- Zagred: english wiki (Zagred)
- Gimodelo: english wiki (Gimodelo; Nacht Faust)
- Slotos: english wiki (Slotos; Nacht Faust)
- Plumede: english wiki (Plumede; Nacht Faust; Dark Prison Hunting Ground)
- Walgner: english wiki (Walgner; Nacht Faust; Monument of Atonement)


---

<!-- chainsaw_man -->

# Chainsaw Man - notes

## Extras added (6, beyond the required Fox, Curse, Future, Ghost)
- **control_devil** (Makima): one of the Four Horsemen and the main villain of Part 1; the most iconic devil in the series.
- **chainsaw_devil** (Pochita): the title devil; any Chainsaw Man pack without him feels empty.
- **darkness_devil**: the only Primal Fear shown fighting in Part 1; a showpiece Supreme.
- **gun_devil**: the driving threat of Part 1 and the reason the Public Safety hunters exist.
- **angel_devil**: popular main-cast devil with a unique lifespan-weapon mechanic.
- **bomb_devil**: Reze's devil, the star of the Reze movie arc; gives the series an explosive High.
- Not added (owner may want later): War Devil (Yoru), Famine Devil (Fami), Death Devil (Four Horsemen, all supreme); Nayuta (Control reborn); Blood Devil (Power); Falling, Hell, Eternity, Katana, Shark, Typhoon devils.

## Rank reasoning
- Supreme: Control (Four Horsemen), Darkness (Primal Fear), Chainsaw (wiki ranks him just under those two groups, but he fought the Horsemen, Makima calls herself his inferior, and his erasure power is unique in the series).
- High: Gun (world-scale when whole, but every contractable part is a fragment; its 20% lost to Makima), Bomb (weapon devil; its hybrid fought Chainsaw Man evenly).
- Mid: Fox, Curse, Future, Ghost (as the brief asked; canon backs this: strong contract devils lent to normal hunters), Angel (second-strongest in his squad, but his biggest weapons were only made by Makima through him).

## Balance table
| Devil | Rank | Strongest art | Damage scale | Weakness |
|---|---|---|---|---|
| control_devil | supreme | Conquest (ult) | extreme | Bosses and higher max health resist control; caster is rooted during Conquest. |
| darkness_devil | supreme | Door in the Sky (ult) | extreme | Light: fire and light magic cut damage and end its regeneration. |
| chainsaw_devil | supreme | Devour (ult) | extreme | Must close to melee range; mostly single-target. |
| gun_devil | high | November 18th (ult) | extreme | Full cover blocks everything; caster is rooted while firing; high health costs. |
| bomb_devil | high | Carpet of Fuses (ult) | extreme | Water or rain: Bomb form and most arts fail. |
| angel_devil | mid | Usage: Ten Years | high | Needs stored Years; armour denies them. |
| fox_devil | mid | Kon! | high | Fast targets (Speed) take half damage; telegraphed smoke. |
| curse_devil | mid | Curse: Crucifixion | high | Needs 3 nail hits in 10 s first; costs the user health. |
| future_devil | mid | Foreseen Counter | mid | Barrages and area attacks; very low damage overall. |
| ghost_devil | mid | Take More of Me | high | Full-health (fearless) targets are ignored; big health cost. |

Capacity: keep the proposal. Too-strong combos to watch:
- control_devil + chainsaw_devil cannot both fit (7 + 7 > 10), good.
- gun_devil + bomb_devil (5 + 5 = 10): two High ultimates and lots of burst; acceptable but strongest High pair in this series.
- Any Supreme + future_devil + ghost_devil (7 + 2 + 2 = 11) does not fit; Supreme + one Mid (9) does. Darkness + Future (auto-dodge plus Unseen Step) is the slipperiest combo.
- curse_devil + ghost_devil: Ghost Hand pulls and holds, making the 3-stab setup easy; fine at Mid cost.

## Conflict list
- **Cheat-death x2:** control_devil Prime Minister's Pact and chainsaw_devil Heart Restart are both once-per-300 s death saves. Rule needed: only one death-save may trigger per 300 s per player, from any source (also check other series).
- **Mind control:** control_devil Dominate / Kneel / Conquest are bounded (non-boss, lower max health only, 10 s, max 1 controlled; players only flinch). Flag for the global mind-control rule.
- **Instant kill:** darkness_devil Door in the Sky kills non-boss mobs with 20 max health or less; players capped at 60%, bosses 25%. curse_devil Crucifixion is a capped execute. chainsaw_devil Devour removes summons outright. Flag all three.
- **Magic seal:** chainsaw_devil Devour seals devil-contract magic for 8 s; clashes with Anti-Magic style silences from Black Clover (Liebe). Rule needed on stacking silences.
- **Auto-target:** gun_devil Roll Call and November 18th pick targets automatically (LOS only, capped 8); check against any other homing arts.
- **Foresight / auto-dodge:** future_devil The Future Rules auto-dodges 2 hits; check against any time-read arts in other series (e.g. a Time Magic devil).
- **Shared canon move:** Makima used Angel's Usage weapons and the Future Devil through chains. I kept those arts on angel_devil and future_devil only, so control_devil does not copy them.
- **Light/darkness pair:** darkness_devil is weakened by light and fire; if another series has a light devil, they become hard counters on purpose.
- **Explosions:** bomb_devil and gun_devil arts use explosion visuals only; the programmer must not call the vanilla explosion with block damage.

## Cannot research
- **Bomb Devil itself:** the wiki page redirects to Reze (its hybrid). All Bomb arts are based on Reze's hybrid powers; the full devil form is NOT CANON, design guess.
- **Control Devil:** the wiki page is a disambiguation; researched through Makima. Nayuta (current incarnation) was not fetched.
- Fox Devil's contract price is not stated on the wiki; the 1-health fee on Kon! is NOT CANON, design guess.
- All other devils fetched fine from the English wiki.

## Needs the owner's decision
- Control Devil as Makima (Part 1) or Nayuta (Part 2)? I used Makima's powers and looks.
- Gun Devil at High (my call) or Supreme (if you treat it as the whole devil)?
- Chainsaw Devil at Supreme: the wiki ranks him below Primals and Horsemen; I put him Supreme because of canon feats. Downgrade to High if you want only Primals and Horsemen at Supreme.
- Bomb Devil at High (my call); the devil itself is never shown, only its hybrid.
- Add the other Four Horsemen (War, Famine, Death) as Supreme in a later pass?
- PvP control: Dominate on players is only a 1 s flinch. Keep that, or allow real control of players?

## Sources
- control_devil: English wiki, page "Makima" (Control Devil page is a disambiguation).
- darkness_devil: English wiki, "Darkness Devil".
- chainsaw_devil: English wiki, "Chainsaw Devil" (redirects to "Pochita").
- gun_devil: English wiki, "Gun Devil".
- bomb_devil: English wiki, "Bomb Devil" (redirects to "Reze").
- angel_devil: English wiki, "Angel Devil".
- fox_devil: English wiki, "Fox Devil".
- curse_devil: English wiki, "Curse Devil".
- future_devil: English wiki, "Future Devil".
- ghost_devil: English wiki, "Ghost Devil".


---

<!-- black_butler -->

# Black Butler - notes

## Balance table

| Devil | Rank | Points | Strongest art | Damage scale | One-line weakness |
|---|---|---|---|---|---|
| Sebastian Michaelis | high | 5 | True Form (ultimate) | extreme | No real defence outside the 4s feather veil and the ultimate; Anti-Magic dispels his self-buffs. |
| Claude Faustus | mid | 2 | Steel-Cutting Thread / Golden Cutlery | mid | Fire burns threads and webs; low damage unless a target is tethered first. |

## Roster choice
- **Sebastian:** required; ranked **high**, not supreme. Black Butler has no demon hierarchy or ruler in canon (the wiki says demons act on their own, no supreme power shown), and Grim Reapers' Death Scythes can kill him. He is the strongest demon in his series, which fits "named top-tier devil below that".
- **Claude Faustus: added (mid).** He is the only other demon the wiki describes in detail, matched Sebastian in duels, and gives the series a cheap slot with a different fighting style (control by threads vs Sebastian's speed). Kept at mid because he is anime-only (season 2, not in Toboso's manga) and so the series does not get two near-identical high butler kits. Owner may raise him (contingency merge lines exist).
- **Hannah Annafellows: not added.** Her demon side is real (anime-only demon maid who ruled the demon triplets and carried the demon sword Laevateinn inside her body), but her fights are few and her signature is the sword itself, which fits better as an item or as a Sebastian/Claude art than as a whole devil. Suggest, if wanted: a Low "Hannah" with 3 arts (Laevateinn draw, wish granting buff, triplet summon x3). The demon triplets (Timber, Thompson, Canterbury) are minor and skipped.

## Conflict list
- **Silver Service vs Golden Cutlery:** both thrown-knife projectiles. Shapes differ (6-knife fan vs 4-knife homing line) and Golden Cutlery is a tether follow-up. Cosmetic clash when they meet is a flavour idea only; no rule needed unless both are on one player (impossible only if the owner forbids two devils of one series; otherwise allow).
- **A Twist of the Finger:** a single-target disable (weakness II + mining fatigue + slowness 4s). Needs the pack-wide "recently controlled" immunity rule other parts proposed. Bosses take half duration.
- **True Form:** darkness 10s in a 10-block sphere; darkness-type zones exist in other parts (e.g. Chainsaw Man Darkness Devil). Rule: two darkness zones do not stack.
- **Yes, My Lord:** "next art has no cooldown penalty if it hits" is a soft cooldown reset; owner may want to cap it to arts of this devil only (recommended).
- **Ring of the Stolen Soul:** absorption stacking with other shield arts; suggest the house rule that absorption from different arts does not stack above IV.

## Cannot research
- None. Both have English wiki pages. Not fetched: the Laevateinn page (title not found with that spelling; it is listed as "Lævateinn"). Claude's webs are NOT CANON as a move (design guess from the spider form).

## Needs the owner's decision
1. Sebastian high vs supreme (recommend high, reasons above).
2. Claude mid vs high (recommend mid).
3. Whether to add Hannah as a Low devil.
4. Whether anime-only material (Claude, Hannah) is allowed in the pack at all.

## Sources
- sebastian: kuroshitsuji english wiki, pages "Sebastian Michaelis", "Demon".
- claude_faustus: kuroshitsuji english wiki, pages "Claude Faustus", "Demon".
- (Hannah, considered): kuroshitsuji english wiki, "Hannah Annafellows".


---

<!-- blue_exorcist -->

# Blue Exorcist - notes

## Why each devil is in
- Required by the brief: Iblis, Egyn, Amaimon, Astaroth (`astaroth_be`), Lucifer (`lucifer_be`).
- Added: Mephisto Pheles / Samael (`mephisto`), Azazel, Beelzebub (`beelzebub_be`): the other three of the Eight Kings (Baal), so the full set of eight is present.
- Added: Satan: the god of Gehenna and the source of the Blue Flames, the series' signature power; the Kings make little sense as a set without their father.
- Not added: kin (Behemoth, Asmodeus, Amon, etc.) and the Sol "Emperors" (Shemihaza, Armumahel); kin are not needed per the brief. Rin Okumura (half-demon) also left out because he is a hero, not a contract devil.

## Ranks
- Satan supreme (god of Gehenna).
- Lucifer supreme: strongest King, called the second most powerful demon after Satan; his spell would wipe life from the planet.
- Mephisto/Samael supreme: second-strongest King, stops time and links spaces, and is the one who held Lucifer back. If the owner wants only one supreme King, drop Mephisto to high first (his kit is utility, not raw damage).
- Azazel, Iblis, Egyn, Astaroth, Amaimon, Beelzebub high.
- Capacity: keeping the proposal. Note: Satan + Lucifer + Mephisto are 21 points, far over 10, so at most one Blue Exorcist supreme per player. A supreme (7) cannot sit beside a high (5); supreme + 1 Mid + 1 Low (10) is the most it allows. Two highs (10) is the other full build.

## Balance table
| Devil | Rank | Strongest art | Damage scale | Weakness |
|---|---|---|---|---|
| satan | supreme | Gehenna Gate | extreme | Gate has a hittable heart; water puts out his burns. |
| lucifer_be | supreme | Let There Be Light | extreme | 3s rooted charge can be interrupted; Borrowed Vessel withers the holder. |
| mephisto | supreme | Verweile Doch | low (control) | Little raw damage; Anti-Magic and bosses resist his control. |
| azazel | high | Manifestation of the King of Spirits | extreme | Slow, defensive kit; Crystal Vigil roots the holder. |
| iblis | high | Serpent Queen of Fire | extreme | Water and ice deal double in her form; slow visible arcs. |
| egyn | high | Sea God's Tide | extreme | Low damage outside the ult; lightning breaks her barrier. |
| astaroth_be | high | Pestilence King | extreme | Holy/exorcism arts end his form (fatal verse); fire burns his kin. |
| amaimon | high | Colossus of the King of Earth | extreme | Short range; airborne targets dodge quakes. |
| beelzebub_be | high | Hive Sovereign | extreme | Fire and wind scatter swarms; mostly design guesses. |

## Conflict list
- Time stop: Mephisto's Verweile Doch vs Black Clover Astaroth's Time Magic. Rule: freeze capped at 4s, 8 targets, bosses only slowed, 60s per-target immunity shared across ALL time-stop arts in the pack.
- Mind control: Amaimon's Chuchi Hypnosis switches mob aggro only; never players or bosses. Flag for the shared mind-control rule.
- Cheat death: Astaroth's New Vessel is a once-per-5-min death save. If another devil gets a similar art, only one death save may be armed at a time.
- Fire vs fire: Satan (clean selective blue flame, single target and utility) and Iblis (heavy area magma, summons) are both fire; kept apart by shape. Also check against Black Clover fire devils and the player Fire grimoire so "selective burn" (allies not hurt) stays Satan's alone.
- Light: Lucifer vs any Black Clover Light Magic grimoire: named "Light of Gehenna Magic" to avoid a name clash; his beam and Phantasma blink must not outshine a player Light grimoire's speed niche.
- Spatial: Mephisto's Baumkuchen Door and Eins Zwei Drei teleports overlap Black Clover Beelzebub's Spatial magic. Rule: Mephisto's doors are ally-only and short-lived; keep BC Beelzebub as the main spatial devil.
- Two Beelzebubs: Black Clover `beelzebub` and Blue Exorcist `beelzebub_be` are different magics (spatial vs insect). UI must show the series name.
- Two Astaroths: `astaroth` (time) vs `astaroth_be` (rot); same naming rule.
- Summons: Satan's gate (6), Iblis's Muspell ring (6), Beelzebub's hive (6) each hit the 6-summon cap alone; holders should not stack two at once (shared per-player summon cap of 6).
- Lucifer's Let There Be Light and Satan's Gehenna Gate are the pack's biggest area ults; both are block-safe and boss-reduced.

## Cannot research / thin canon
- All nine pages fetched from the English wiki.
- Beelzebub: wiki shows no powers beyond "control over demons"; all arts except the staff and Chuchi basis are NOT CANON, design guess.
- Azazel: almost no combat shown; Spirit Sever is NOT CANON, the rest built from his kin and crystallisation.
- Egyn's Reapers and Sea Gods have no detail on the wiki; their shapes are design guesses.
- No "Eight Kings" or "Baal" page exists; ranking taken from the Demon page and each King's page. Egyn is listed as both fifth and sixth strongest on her page.
- Japanese fallback not needed.

## Needs the owner's decision
- Mephisto supreme or high (see Ranks).
- Should Satan be contractable at all, or a boss/endgame-only devil?
- Lucifer's Borrowed Vessel puts wither on the holder by choice: fine under the "no hunger" rule, but confirm self-harm arts are allowed.
- Shared time-stop immunity and shared summon cap need a pack-wide rule.

## Sources
- satan: english wiki (Satan, Blue Flames pages)
- lucifer_be: english wiki (Lucifer)
- mephisto: english wiki (Mephisto Pheles; Samael redirects there)
- azazel: english wiki (Azazel, Demon)
- iblis: english wiki (Iblis)
- egyn: english wiki (Egyn)
- astaroth_be: english wiki (Astaroth)
- amaimon: english wiki (Amaimon)
- beelzebub_be: english wiki (Beelzebub, Demon)


---

<!-- tensura -->

# Tensura part — notes

Ids: Noir = `diablo`, Blanc = `testarossa`, Jaune = `carrera`, Violet = `ultima`, Rouge = `guy_crimson`, Vert = `misery`, Bleu = `rain` (each uses the name the Primordial took; the colour name is in the index `name`). The wiki confirms Vert took the name Misery and Bleu took the name Rain, both given by Guy.

## Balance table

| Devil | Rank | Points | Strongest art | Damage scale | One-line weakness |
|---|---|---|---|---|---|
| Diablo | supreme | 7 | End of World (ult) / Multi-Stage Disintegration | extreme | Big hits are telegraphed (1.5s rings, 2s ult cast); Anti-Magic wipes his marks and dome. |
| Testarossa | supreme | 7 | Nihilistic End (ult) / White Flare | extreme | Low burst outside White Flare; relies on slows and debuffs, weak to fire/heat and cleanses. |
| Carrera | supreme | 7 | Abyss Annihilation (ult) / Eraser Round | extreme | Bullets are single-target and blocked by shields/cover; nuke fuses give 2s to run. |
| Ultima | supreme | 7 | Limit End (ult) / Nihilistic Banish | extreme | Needs Rot stacks first; milk/cleanse resets her; short melee range. |
| Guy Crimson | supreme | 7 | Abyss Throne (ult) / Napalm Burst | extreme | Long cooldowns on control (Time Stop 60s, Isolated Battlefield 90s); bosses ignore Time Stop. |
| Misery | supreme | 7 | Emerald Cathedral (ult) / Pressing Wall | high | Lowest damage of the seven; a support/control pick, beaten by Anti-Magic breaking her barriers. |
| Rain | supreme | 7 | Masterpiece: Blue Requiem (ult) / Ink Lance | high | Summons die fast to area damage; Full Effort leaves her weakened; Mist Swap needs a live double. |

Capacity: all seven are Supreme (7 of 10 points), so a player can hold only one Primordial, plus at most 1 Mid + 1 Low or 3 Low. I keep the proposal. Two Primordials together (14) is correctly impossible. Watch: a Primordial + Liebe-style anti-magic low devil is cheap and strong.

Risky combos (within capacity): Guy (Time Stop, damage queued) + any low burst devil = free 1.5s combo; Ultima Rot + any multi-hit low devil stacks Rot to 5 fast; Diablo Temptation Mark echoes + fast multi-hit arts from other devils (echo is capped at 3 hits, keep it that way).

Own-magic buffs (all different on purpose): Diablo cooldown -20%, Testarossa status duration +30%, Carrera area radius +25%, Ultima damage-over-time +35%, Guy spell power +30%, Misery max mana +30%, Rain mana cost -25%.

## Conflict list
- **Guy's Time Stop** vs Black Clover Astaroth (time magic) and any other time-stop: bounded (1.5s, 4 non-boss targets, damage queued). Needs a pack rule: time-stop arts don't chain on the same target (shared 10s immunity) and a time-magic holder cancels it.
- **Guy's Isolated Battlefield** is a no-exit arena: bosses break it in 3 hits, Anti-Magic ends it. Clash with teleport arts (Diablo Reality Exchange, Misery Spatial Motion, Rain Mist Swap, shadow teleports in Black Clover part B): rule needed, suggest teleports cannot cross the dome wall.
- **Shared canon arts across Primordials:** all seven have Dimension Fault, Spacetime/Spatial Motion, Daemon Summoning, Death Streak and Nuclear magic in canon. I gave Dimension Fault only to Diablo, Spatial Motion only to Misery, Nuclear Flame only to Carrera, Nuclear Cannon only to Ultima, and Death Streak to nobody.
- **Cocytus:** canon for both Ultima and Rain; used only by Rain (Cocytus Canvas).
- **Summons:** Diablo Birthday (3), Misery Apostles' Call (3), Rain Mist Double (2) + Living Painting (2) + ult doubles (replace existing; total capped at 6). Rain's doubles copy the holder's basic attack: check it does not copy contract arts.
- **Control and roots:** Misery Barrier Cage (3s, 1s on bosses), Guy Time Stop, Testarossa Magic Canceler (2s spell silence). Needs the pack-wide "recently controlled" immunity rule proposed by other parts. Magic Canceler needs a silence mechanic the mod may not have (owner decision).
- **Reflects:** Rain Mirror Barrier reflects projectiles; Ultima Crazed Vendetta reflects 25% damage; Misery Emerald Cathedral reflects pane hits. Rule: reflected projectiles cannot be reflected again; reflected damage cannot trigger another reflect.
- **Anti-heal:** Guy's Curse Scars (block regeneration) and Testarossa's Nihilistic End (no regen 5s) beat Misery's Sanctuary Regeneration and Testarossa's own Life Domination. Intended counterplay, but the owner should decide if anti-heal beats Tensura Reincarnated's own regeneration skills (Infinite Regeneration etc.).
- **Swap/teleport enemies:** Diablo Reality Exchange moves an enemy; bosses immune.
- **Fire vs frost:** Testarossa's Freezing White Flame puts fire out; Carrera/Guy set fire. They cancel each other on a target; fine, but say so in tooltips.

## Overlap with Tensura Reincarnated (owner should check in-game)
From `tensura-2.0.1.3-ids.md` I found these related base-mod entries; check each against the contract arts:
- **Diablo:** `tensura:seeker` (unique), `tensura:charm`, `tensura:mental_crush`, entity `tensura:.disintegration` / effect `.disintegrating`, `tensura:anti_magic_area`, `tensura:summon_daemon`, `tensura:teleport`, `tensura:demon_lord_haki`. I did not find a Tempter/Temptation id in 2.0.1.3; check newer versions. My design has no charm/mind control, no anti-magic area, and Disintegration is a telegraphed piercing line.
- **Testarossa:** entity `tensura:.death_blessing` (Death Streak / Death Blessing), `tensura:lust` (life drain). My design has no Death Streak and no draining; check that White Flare's soul flavour and Nihilistic End feel apart from Death Blessing.
- **Carrera:** `tensura:oppressor`, `tensura:gravity_domination`, `tensura:gravity_manipulation`, entities `.gravity_field` / `.gravity_sphere`, `tensura:burden`. My design has no gravity at all; Abyss Annihilation only pushes out. Check whether TR has a Gravity Collapse spell or Nuclear magic in a later version.
- **Ultima:** `tensura:poison`, `tensura:poisonous_breath`, entities `.poison_ball` / `.poison_cutter`, effect `.fatal_poison`, `tensura:merciless`. My design uses its own Rot counter and vanilla wither, never TR poison. Check that TR's Poison Nullification should or should not block Rot (suggest: it should not; Rot is a curse).
- **Guy:** `tensura:pride` (ability copy), `tensura:demon_lord_haki`, `tensura:ranged_barrier`. My design has no copying and no fear aura.
- **Misery:** `tensura:barrier`, `tensura:magic_barrier`, `tensura:reinforced_barrier`, `tensura:multilayer_barrier`, `tensura:ranged_barrier`, `tensura:spatial_motion`. My barriers move, trap or collapse instead of coating; Spatial Motion overlaps by name with the TR skill, so rename to "Verdant Step" if the owner wants no name clash.
- **Rain:** `tensura:hypnos`, `tensura:sleep_mist`, `tensura:sloth`, `tensura:icicle_lance`, `tensura:icicle_rain`, `tensura:icicle_spear`, `tensura:magic_barrier`. My design has no sleep and no icicle spells; check Ink Lance does not feel like TR Icicle Lance in play.
- **All:** TR's daemon races (`lesser/greater/arch daemon`, `daemon lord`, `devil lord`) and possibly Primordial NPCs. If TR spawns or lets players become these characters, decide whether contracting with "Diablo" is blocked for a player who is themselves a daemon, or whether TR's NPC versions should offer the contract.

## Cannot research
- None. All seven have English wiki pages (Vert is the page "Misery", Bleu is "Rain") and ability subpages.
- Thin canon: Misery's ability page lists only barrier magic, Spatial Motion and borrowed Sanctuary Regeneration. Pressing Wall, Barrier Cage, Maid Service, Apostles' Call (as a summon) and Emerald Cathedral are NOT CANON, design guess. Her greatsword is from a mobile game and marked non-canon on the wiki.
- Rain: Mist, paintings, Cocytus, Icicle Lance, Magic Barrier, Mirage are on the wiki; the reflect on Mirror Barrier and the Blue Requiem ult are NOT CANON, design guess.
- Ultima: Crazed Vendetta Expiation's effect is NOT CANON (name only); the needle shape of Cursed Needles is a guess.
- Guy: Spiritual Dive's effect and the Abyss Throne combination are design guesses built on canon names.
- All seven: horns, wing shapes (except Ultima's twelve wings and Diablo's wings existing) and body marks are NOT CANON, design guess; canon says they keep them hidden.

## Needs the owner's decision
1. **Ids.** I used the taken names (`diablo`, `testarossa`, `carrera`, `ultima`, `guy_crimson`, `misery`, `rain`). If the owner prefers colour names (`noir`, `blanc`, ...), rename ids and magic_ids together.
2. **One Primordial per player.** Capacity already forces this. Optional lore rule: Guy refuses contracts if the player holds any other Primordial's merged grimoire history.
3. **Silence mechanic** for Testarossa's Magic Canceler (2s no casting): add one, or change it to only stripping buffs.
4. **Rot and Curse Scar counters** are new per-target counters (Ultima, Guy). Confirm the mod can keep a small per-entity counter; otherwise map Rot to wither amplifier levels.
5. **Time Stop** for Guy: keep (bounded) or swap for a non-time art to avoid the time-magic rule.
6. **Diablo's Despair Time payout** needs a damage tally per target; if too fiddly, change it to a flat damage burst at the end.
7. **Rank argument:** none. All seven are top-tier beings ruling the Daemon Realm's colours; Supreme fits. If the owner wants spread, Misery and Rain (EP 2.5M-, maids) are the only candidates for High, but canon still calls them Primordials, so I recommend Supreme for all.
8. **TR overlap** list above: owner to check in-game, especially Death Blessing vs White Flare/Nihilistic End and Pride vs Guy.

## Sources
- Diablo: english wiki (tensura.fandom.com: Diablo, Diablo/Abilities & gear, Temptation World, Despair Time, Disintegration)
- Testarossa: english wiki (Testarossa, Testarossa/Abilities & gear, Freezing White Flame, White Flare, Nihilistic End, Death Streak)
- Carrera: english wiki (Carrera, Carrera/Abilities & gear, Gravity Collapse, Abyss Annihilation, Nuclear Flame, Golden Gun)
- Ultima: english wiki (Ultima, Ultima/Abilities & gear, Bloody Bite, Limit End, Nihilistic Banish)
- Guy Crimson: english wiki (Guy Crimson, Guy Crimson/Abilities & gear, Calamity Claw, Catastrophia Eclipse, Napalm Burst, Isolated Battlefield)
- Misery (Vert): english wiki (Misery, Misery/Abilities & gear, Verte / Apostles of Vert)
- Rain (Bleu): english wiki (Rain, Rain/Abilities & gear, Mist, Mirage, Hypnos, Icicle Lance)
- Base-mod overlap: local file `D:/-Black Clover Tensura Addon/tensura-2.0.1.3-ids.md`


---

<!-- dororo -->

# Dororo - notes

## Balance table

| Devil | Rank | Points | Strongest art | Damage scale | One-line weakness |
|---|---|---|---|---|---|
| Hall of Hell | supreme | 7 | Open the Hall of Hell (ultimate) | extreme | Every art has a 0.2s statue-crack tell; most are ground zones that flight or dashes escape. Fire counters 3 of 8 arts. |

## One contract or several demons: decision
Modelled as **one contract, "Hall of Hell", supreme**, with each art borrowed from one named demon (Deiki, Bandai, Maimai-onba, Arijigoku, Kyubi, Hakumenfudo, Nue, Asura).
- In canon the pact is one deal: Daigo bargained once with the twelve (48 in the 1960s versions) and the hall is the seat of that deal. The wiki says it works only while the statues stand.
- Separately, the demons are not top-tier: a single swordsman kills each one in an episode. As individual devils they would be low or mid (Deiki, Bandai, Arijigoku low; Kyubi, Maimai-onba, Hakumenfudo mid; Nue and Asura high at most), giving 8-12 thin devils with very similar "yokai monster" kits.
- Collectively the pact bought a whole province's prosperity for 16 years, which is the "rules a domain" bar for supreme.
- Fallback if the owner prefers individuals: keep `hall_of_hell` as is and add `asura` (high) and `nue` (mid) as separate entries reusing these art ideas.

## Conflict list
- **Arijigoku's Antlion Pit** (pull zone) and **Void's Vortex of Souls** / **Slan's Sea of the Goddess** (pull zones): same mechanic. Different shapes (funnel with final snap vs slow spiral hold vs tide pulses). Rule: one pull effect at a time on a target; the newest replaces the older.
- **Maimai-onba's Brood** (6 moths) + Ultimate statues: statues are display models, not summons, so the cap of 6 summons holds.
- **Asura's Six Arms** counter-hits: reflect-style; add to the pack rule "a reflected or countered hit cannot be countered again".
- **Open the Hall** weakness II on all enemies: strong in PvP; bosses get only the first weakness.
- **Kyubi's Foxfire** vs Blue Exorcist blue flames (Satan/Rin kin, if present): both are blue fire. Shapes differ (small homing fox spirits); flag for the art lead.

## Cannot research
- Not fetched: "Hall of Hell", "Jigokudō", "Demons" titles do not exist; the page is "Hall Of Hell". Got it via search.
- Thin pages: Kyubi, Hakumenfudo, Arijigoku, Deiki have only a few lines each. Their arts follow their form (fox flame, statue sword, antlion pit, mud) and are partly NOT CANON, design guess as moves.
- The 1969/2019 lists differ (48 vs 12 demons). The pack follows the 2019 anime's twelve.

## Needs the owner's decision
1. One supreme contract (recommended) or individual demons (see fallback).
2. Whether the pact should have a flavour drawback (canon: the pact takes parts of a body). Not added as a mechanic because hunger/body-loss style penalties are banned or griefing; could be a cosmetic X scar on the player skin.

## Sources
- hall_of_hell: dororo english wiki, pages "Hall Of Hell", "48 Demons", "Kagemitsu Daigo", "Asura", "Nue", "Kyubi", "Bandai", "Hakumenfudo", "Deiki", "Maimai-onba", "Arijigoku".


---

<!-- berserk -->

# Berserk - notes

## Balance table

| Devil | Rank | Points | Strongest art | Damage scale | One-line weakness |
|---|---|---|---|---|---|
| Void | supreme | 7 | The Interstice (ultimate) | extreme | Defensive kit; Space Crease has a 0.5s tell and portals miss wide area damage. |
| Slan | supreme | 7 | Sea of the Goddess (ultimate) | extreme | Wants to be hit; control and kiting starve Delight in Pain; water counters her fire. |
| Ubik | supreme | 7 | The Fortune Teller's Tent (ultimate) | high | Lowest damage of the five; decoys pop to any area attack. |
| Conrad | supreme | 7 | The Rising Altar (ultimate) | extreme | Slow damage over time; undead and poison-immune foes shrug off half the kit. |
| Femto | supreme | 7 | Hawk of Darkness (ultimate) / Crushing Point | extreme | Untouchable is physical-only; magic damage and Anti-Magic hit him; force arts have visible ripples. |

## Rank argument
All five are kept at **supreme** (God Hand are named in the house rules as supreme). Argument for lowering two: **Ubik** and **Conrad** have no fighting feats in canon; their power is causality, talk and slow plague. If the owner wants a cheaper Berserk option, make Ubik and Conrad **high** (5 points, 6 arts + ultimate): drop Ubik's Half-Truth and Glimpse of Causality, and Conrad's Silent Watch and Blight Field. Void, Slan and Femto should stay supreme. Since capacity 10 allows only one supreme at a time, five supremes from one series do not stack anyway.

## Sacrifice / Behelit theme
Kept to flavour only: merge lines and canon_basis notes. No art takes HP, items, XP or anything from the holder or other players, and no art involves allies being offered. "Brand of Sacrifice" is a hunter's mark on an enemy. "Eclipse" appears only as a client-side sky tint in Femto's ultimate; it does not change time of day or blocks.

## Conflict list
- **Femto's Crushing Point vs Lucifero (Gravity Magic):** both gravity. Femto's is a single small 2.5-block point with a ripple tell, plus knockback repulsion; Lucifero should own wide gravity fields. VFX rule: Femto's force is invisible except rim lines and dust.
- **Void's Linked Portals vs Femto's Grasp of Space vs Beelzebub (Spatial) and any reflect arts (Zagred Word: Return):** reflect/redirect. Rule from part B applies: a reflected projectile cannot be reflected again. Linked Portals redirects up to 3, Grasp of Space only 1.
- **Void Folded Distance / Step Through the Interstice / Ubik Half-Truth / Conrad Body of Rats:** teleports. Suggest a shared 3s "travel" lockout between teleports from any devil.
- **Pull zones:** Void Vortex of Souls, Slan Sea of the Goddess, Slan Rapture Lure, Arijigoku (Dororo). One pull at a time; newest wins.
- **Silence:** Ubik Silver Tongue blocks art casting 2s (players). Flag as a mind-control style power: short, max 3, bosses immune.
- **Freeze/stand-still:** Ubik Memory Vision (2s), Slan Binding Embrace (2s root), Conrad Hand of the Mound (2s). Add to the pack's "recently controlled" immunity rule.
- **Intangibility:** Femto Untouchable (2.5s physical immunity). Flag with other invulnerability arts; no stacking with other immunities.
- **Darkness zones:** Femto Hawk of Darkness (sky only, no darkness effect) and Ubik's Tent (darkness effect). Do not stack with Sebastian's True Form or other darkness zones.
- **Fire:** Slan's flame vs every other fire devil; hers is rose-orange, slow orbs and ground tides.

## Cannot research
- None missing. All five pages fetched. Appearance text on the wiki is thin (infobox only for Void, Slan, Conrad); extra looks (Void's stitched eyes, Slan's wings, Conrad's jaw, Femto's beaked helm) are from memory and marked in the looks files.
- Femto has no own page; used the "Griffith" page's Femto sections.
- Moves marked NOT CANON, design guess: Space Crease, Feather Storm, Falcon's Dive, Half-Truth, Binding Embrace, Blight Field.

## Needs the owner's decision
1. Ubik and Conrad supreme or high (see above).
2. Whether Berserk content fits the mod's age rating; the files are written non-graphic, but the source is a mature series.
3. Whether the Behelit should exist as a flavour item that starts a God Hand contract (suggest: yes, as the contract item, with no sacrifice).

## Sources
- void: berserk english wiki, "Void", "God Hand", "Eclipse", "Beherit".
- slan: berserk english wiki, "Slan", "God Hand".
- ubik: berserk english wiki, "Ubik", "God Hand".
- conrad: berserk english wiki, "Conrad", "God Hand".
- femto: berserk english wiki, "Griffith" (Femto sections), "God Hand", "Eclipse".


---

<!-- fairy_tail -->

# Fairy Tail: notes

## Balance table

| Devil | Rank | Strongest art | Damage | Weakness |
|---|---|---|---|---|
| Mard Geer Tartaros | supreme | Memento Mori | extreme | Devil Slayer magic is immune to Memento Mori and halves Dea Yggdrasil; fire breaks his vines. |
| E.N.D. (Etherious Natsu Dragneel) | supreme | Demon King's Inferno | extreme | Water and rain halve his fire; Devil Slayer magic cuts Etherious Form short. |
| Kyôka | high | Enhancement Torrent | high | Fragile while Per-Second Enhance is still building; Anti-Magic wipes her stacks. |
| Seilah | high | Demonic Eye Unleashed | extreme | Bosses and demon Take Over users ignore Macro; she must pay a weakness crash after Self-Macro. |
| Silver Fullbuster | high | Eternal Frost Seal | high | Fire thaws his freezes early; his Devil Slayer bonus is wasted on non-demons. |
| Tempester | high | Magical Barrier Particles | high | Wind and water users break his storms; his ultimate costs a quarter of his health. |
| Jackal | high | Final Detonation | extreme | Hitting him clears his mines and breaks Capture Bomb; fire-resistant targets shrug off much of it. |
| Franmalth | high | Amaterasu Formula 28 | extreme | Strong-willed targets resist his drain; his copies are weaker (70%) and cannot copy ultimates. |
| Torafuzar | high | Sea of Darkness | high | Weak once out of his water; flyers and long-range casters stay out of the dome. |
| Keyes | high | Judgment of Malefic Star | extreme | Kill the holder and every summon falls; wind scatters his dust. |
| Ezel | high | Tenga Goken: Five Swords | extreme | Beams pass his Mikazuki; wind users can hold him at range. |
| Lamy | low | Slip Guard | low | Melee and beams ignore her slipping. |
| Deliora | mid | Disaster Strike | high | Ice stops it cold; slow and easy to see coming. |
| Lullaby | mid | Lullaby | high | Any hit stops the song; fire burns its wood. |

## Conflicts and bounded powers

- `mard_geer`: memento_mori is an instant-erase power: bounded to non-boss mobs with <=100 max health; players and bosses take capped damage only (50%/20%); 300s cooldown; Devil Slayer holders immune.
- `mard_geer`: absorption_mard overlaps franmalth's absorb/copy: Mard Geer's version only converts to healing, never stores or copies.
- `end`: time_unbound directly counters time-stop arts from other devils (e.g. Black Clover Astaroth's time magic): rule needed that time-stop treats a holder with time_unbound as immune for its 6s.
- `end`: book_of_end_seal is an auto-trigger survival effect: 180s internal cooldown, never stacks with other cheat-death effects.
- `end`: Framing: the contract is with 'the Demon of Zeref'; the devil is canonly Natsu, a protagonist. Owner may prefer the name 'E.N.D.' only.
- `kyoka`: sensory_deprivation is a hard disable (blind+dark+slow+nausea): 3s cap, 1s vs bosses, 40s cooldown.
- `kyoka`: Canon paper-doll death from over-enhancement is NOT used (instant-kill); owner may want it as a visual only.
- `seilah`: macro_order is mind control: ally conversion only for non-boss mobs with <=60 max health, 8s; players only get a 1.5s forced stand-still; never take control of a player's inputs or inventory.
- `seilah`: macro_suspend levitation overlaps gravity devils (Black Clover Lucifero): keep hers short (2s) and small (4 targets).
- `silver`: Silver is canonly a human, not an Etherious; he is in the pack because he held a Nine Demon Gates seat. Owner may cut or keep.
- `silver`: devil_slayer_edge makes him a hard counter to every devil-contract holder; a pack-wide rule is needed (e.g. bonus 40% max, no stacking with other slayer effects). Also protects against Memento Mori in canon: should Silver holders be immune? Owner decision.
- `silver`: Freeze arts overlap other ice users; keep his freezes short (2.5s, 3s ultimate, bosses 1s).
- `tempester`: magical_barrier_particles drains mana and overlaps Keyes' First Seal: Tempester's is one self-detonation cloud; Keyes' are steerable currents. Canon mass death NOT used; poison cannot kill.
- `tempester`: downpour weakens fire arts (E.N.D., Jackal): needs a pack rule that rain zones halve fire damage.
- `jackal`: bomb_conversion and landmine_curse place persistent marks/mines: hard caps 8 marks and 3 mines, 30s life, no block damage.
- `jackal`: Explosions are all entity damage only; never use vanilla explosion block damage.
- `franmalth`: revolution copies other devils' arts: only non-ultimate magic projectiles, 70% damage, 1 stored charge, copied status effects keep their caps.
- `franmalth`: Canon soul theft from people is NOT used: drain is temporary health/mana only.
- `franmalth`: connection overlaps life-drain arts elsewhere; keep his single-target and 3s.
- `torafuzar`: tenchi_kaimei and sea_of_darkness must never place water blocks; visual zone only. Canon 5-minute drowning death NOT used.
- `torafuzar`: Smothering fire overlaps Tempester's Downpour: same rule (fire arts at 50% inside).
- `keyes`: necromancer_revive is control over the dead: non-boss mobs only, 1 at a time, 20s, never players.
- `keyes`: Summon cap 6 shared between City of Death and Revive.
- `keyes`: First Seal mana drain overlaps Tempester's ultimate; Keyes' version is small and steerable.
- `ezel`: mikazuki deletes enemy projectiles: cap 8 crescents, cannot delete beams or ultimates.
- `lullaby`: lullaby_song is an instant-death power: kills only non-boss mobs with <=20 max health after a full 3s uninterrupted channel; players capped at 30% max health; 120s cooldown.

## NOT CANON, design guesses

- `mard_geer`: etherious_form_mard and curse_shockwave are canon abilities without official spell names; names are NOT CANON, design guess.
- `end`: curse_flame_fist, black_flame_breath, hatred_aura and demon_king_inferno are design arts built on the canon fact that Curse Power darkens and strengthens his fire; names NOT CANON, design guess.
- `kyoka`: enhancement_torrent name NOT CANON, design guess; based on her canon wide-range Curse spread in Etherious Form.
- `seilah`: macro_order and macro_suspend are design splits of the single canon Macro Curse; names NOT CANON, design guess.
- `silver`: absolute_zero_sweep, devil_slayer_edge, eat_ice, frost_step and eternal_frost_seal are named from canon abilities without spell names; names NOT CANON, design guess.
- `jackal`: final_detonation name NOT CANON, design guess.
- `franmalth`: soul_capture and revolution are a design split of his canon absorb-and-use ability.
- `torafuzar`: shark_rush, abyss_lungs and sea_of_darkness names NOT CANON, design guess.
- `keyes`: grave_grasp, particle_wave and necromancer_revive are named from canon abilities; names NOT CANON, design guess.
- `keyes`: judgment_of_malefic_star appears only in the official member guide, never shown in the story.
- `ezel`: tentacle_sweep and the Dôjigiri finisher are NOT CANON, design guess (Dôjigiri is his title and a real sword name).
- `lamy`: slick_floor NOT CANON, design guess.
- `deliora`: destroyer_stomp, spiked_hide and rampage NOT CANON, design guess (canon only shows the beam and its rampage).
- `lullaby`: dirge_note, root_grasp and three_eyed_gaze NOT CANON, design guess.

## Extras added (beyond Tartaros)

- `deliora` (mid): Added: Zeref's best-known demon outside Tartaros and the origin of Gray and Silver's story.
- `lullaby` (mid): Added: Zeref's first demon shown in the story and the classic 'instant death by song' curse.
- Not added: Face is a weapon, not a demon; other Books of Zeref creations are minor or barely shown. Lamy is included as the only notable minor Tartaros Etherious.

## Cannot research

- None. Every devil was fetched from the English Fairy Tail wiki (fairytail.fandom.com API). E.N.D. redirects to Natsu Dragneel's page.

## Needs the owner's decision

- Rank check: the brief puts all Nine Demon Gates at high (5 points). Canon-wise Lamy (low) and Deliora/Lullaby (mid) are right; Franmalth and Keyes are arguably mid-strength fighters. Kept high per the brief.
- Silver is human (a revived corpse), not an Etherious: keep as a devil, or move to a non-devil system?
- E.N.D. is the protagonist Natsu: name the contract 'E.N.D., the Demon of Zeref' only, without Natsu's name in-game?
- Pack rule for Devil Slayer: Silver's devil_slayer_edge and canon Memento Mori immunity. Should a Silver contract grant Memento Mori immunity?
- Pack rule for rain/water zones halving fire (Tempester Downpour, Torafuzar Tenchi Kaimei vs E.N.D./Jackal).
- Pack rule for time-stop vs E.N.D.'s time_unbound.
- Combos too strong: Mard Geer (7) + Keyes or Seilah would add summons/control to Memento Mori; capacity 10 already blocks two supremes and supreme+high. Seilah + Keyes (10) stacks two ally-making arts: consider a shared 'ally conversion' cap of 1.

## Sources

- `mard_geer`: english wiki (Mard Geer Tartaros, Memento Mori, Curse, Etherious)
- `end`: english wiki (Natsu Dragneel, redirected from E.N.D.; Curse; Etherious)
- `kyoka`: english wiki (Kyôka)
- `seilah`: english wiki (Seilah, Macro)
- `silver`: english wiki (Silver Fullbuster)
- `tempester`: english wiki (Tempester)
- `jackal`: english wiki (Jackal)
- `franmalth`: english wiki (Franmalth)
- `torafuzar`: english wiki (Torafuzar)
- `keyes`: english wiki (Keyes)
- `ezel`: english wiki (Ezel)
- `lamy`: english wiki (Lamy)
- `deliora`: english wiki (Deliora)
- `lullaby`: english wiki (Lullaby)
