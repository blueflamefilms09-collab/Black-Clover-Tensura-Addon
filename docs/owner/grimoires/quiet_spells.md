# Spells that do nothing or almost nothing today

Only a list. Nothing was changed; every suggestion waits for your yes.

How it was made: all 1,801 spell texts and the code behind them were searched for spells that neither hurt, hold, heal nor summon. "Wait" is the real time until the spell can be used again on the normal server setting (60%), before gear shortens it. The game itself was not run for this list.

**Short answer:** only one page does nothing at all in a fight, and that is on purpose. But a promise in 4 pages cannot come true, one effect used by many spells ("Magic Jamming") does not work against grimoires, and about 60 pages are the same few small things in different colours.

## A. Does not do what it says (a fix, not a matter of taste)
| Page | What it says | What happens | Suggestion |
|---|---|---|---|
| `book_sealing.seal_ward_mark` | Breaks a seal on you at once | A sealed grimoire cannot cast anything, so also not this page. The shield part works | **Counter spell:** the mark is set before, waits 60 s, and eats the next seal |
| `book_sealing.inverse_release` | Frees you and allies from a sealed grimoire | Works for allies, never for yourself | Let this one page be cast while sealed |
| `book_key.unlock` | The same | The same | The same |
| `book_modification.modification_regeneration` | Undoes a broken seal on you | Never possible while sealed. The healing works | Done: the promise is out of the text |
| Every spell with **Magic Jamming** (for example `book_sealing.sealing_needles`, `book_slash.adaptive_edge`, `book_butoh.butoh_crescendo`) | Stops the target's magic | It only stops Tensura's own spells that need a chant. It does **not** stop a grimoire. Damage and slowness in these spells do work | Decide what it should do to a grimoire: see question 1 |
| `book_dice.lucky_seven` | Speed and luck | The luck only changes loot, not your dice | **Effect:** the next dice roll counts at least 7 |

## B. Looks only
| Page | What it does | Suggestion |
|---|---|---|
| `book_legion.legion_chessboard` | Shows or hides the chessboard behind your grimoire. Free, no wait | Leave it, but move it out of the spell slots into the menu |

## C. Small boosts that are on nearly all the time: better as **passives**
They last longer than, or almost as long as, their wait. The player only presses a button again and again.
| Page | What it does | Lasts / wait | Suggestion |
|---|---|---|---|
| `book_dark.gloom_cloak` | Speed II, slightly harder melee hits | 10 s / 3 s | Passive in the dark |
| `book_shadow.umbral_shroud` | Invisible, Speed I | 8 s / 3 s | **Not** a passive: you can stay invisible for ever. Give it a 20 s wait and end it when you attack |
| `book_eye.keen_sight` | Night vision, Speed I, +3 melee | 30 s / 5 s | Passive |
| `book_compass.true_heading` | Speed I, small melee bonus | 10 s / 8 s | Passive |
| `book_gravity.featherfall` | No fall damage, higher jump | 10 s / 8 s | Passive |
| `book_stone.stone_skin` | Resistance I | 10 s / 9 s | Passive |
| `book_nail.nail_hardening` | Harder melee hits | 12 s / 9 s | Passive |
| `book_time.acceleration` | Speed I, Haste I | 12 s / 8 s | Passive |
| `book_modification.modification_adrenal_edit` | Speed II, Strength I | 6 s / 6 s | Passive, weaker |
| `book_eyeball.sight_share` | Night vision 60 s, Speed I, foes glow 10 s | 60 s / 5 s | Passive for you; as a spell only the part for allies |
| `book_iron.iron_fist` | +4 melee, Resistance I | 20 s / 5 s | Passive |
| `book_cherry_blossom.blossom_blessing` | +4 melee, Speed I, slow healing | 20 s / 5 s | Passive |

If they become passives, they should be a little weaker than the spell is now, and one grimoire should have at most two of them.

## D. Weak one-off spells: need an **effect**
| Page | What it does today | Suggestion |
|---|---|---|
| `book_time.borrowed_second` | Heals a little, Speed I for 3 s | Gives back the wait of your last spell |
| `book_beast.hawk_eye` | 4 foes glow for 8 s | You also hit marked foes 10% harder |
| `book_fire.smoulder_veil` | Fire resistance; attackers are hurt for 2 (the text says a burn) | Set attackers on fire, as the text says |
| `book_switching.aggro_switch` | Turns creatures against each other; nothing against players or bosses | Against a player: you swap the harmful effects you both have |
| `book_illusion.decoy`, `book_copy.reflection_double`, `book_shadow.shadow_double`, `book_mist.mist_doubles`, `book_sand.sand_mirage`, `book_mineral.talos_doll`, `book_crystal.refraction_veil` | All seven are the same spell: creatures lose you and you are invisible for 3 s. **No double stands there**, only a short flash, although the names and texts promise one | Leave a real double standing for 3 s; whoever hits it gets the magic's own effect (sand blinds, mist slows, mirror throws the hit back) |
| `book_dream.sleepwalker`, `book_smoke.smoke_double`, `book_permeation.vanish_from_sight` | The same with Speed II, for 4 to 7 s | Fine as escapes; Smoke Double needs a double too |

## E. Steps that only move you
All of these put you 7 to 12 blocks ahead and do nothing else. Moving is useful, so nothing has to go, but they feel the same in every book.
| Page | Blocks | Suggested extra that fits the magic |
|---|---|---|
| `book_ash.ash_step` | 8 | Leaves ash that blinds |
| `book_shadow.shadow_slip` | 8 | Untouchable while in the shadow (half a second) |
| `book_copy.echo_step` | 7 | The echo repeats your next spell, weaker |
| `book_spatial.rift_step` | 8 | Second press within 3 s takes you back |
| `book_game.warp_tile` | 8 | The tile stays; allies can use it too |
| `book_compass.bearing_step` | 8 | Always towards the marked foe, if there is one |
| `book_sand.dune_step` | 9 | Sand cloud behind you |
| `book_mercury.silver_skate` | 9 | Slippery silver track that slows |
| `book_rock.rockslide_skate` | 8 | Pushes small foes aside |
| `book_shakudo.patina_step` | 8 | Leaves a patch that weakens armour |
| `book_bubble.soap_slide` | 9 | Whoever steps on the soap slips |
| `book_painting.gloss_slide` | 10 | Allies on the track are faster |
| `book_creation.created_steed` | 12 | A real horse for 10 s |
| `book_thread.silk_swing` | 10 | Can pull you up to a ledge |
| `book_switching.blink_switch` | 7 | Swaps you with an arrow in the air |
| `book_scale.scale_slide` | 8 | Your next hit is heavier |
| `book_mist.mist_step` | 8 | Leaves mist |
| `book_anti_magic.dweller_flight` | 12 | Cuts spells on the way |
| `book_time.hourglass_step` | 7 | Leave it (Time Magic stays close to its original) |

`book_star.star_conjunction` steps to one of your stars and is fine. The jumps (`cotton_spring`, `blossom_spring`, `house_stair_leap`, `spike_vault`, `barrier_stairs`, `alchemic_rubber_spring`) are fine too: they reach places a step cannot.

## F. Should be a **counter spell**
A counter waits for a hit and answers it. Today these only give a small thorn (2 damage).
| Page | Today | Suggestion |
|---|---|---|
| `book_copy.returned_blow` | Attackers take 2 back, for 6 s | The next hit is copied and thrown back at half strength, once |
| `book_slash.edge_guard` | The same | The next melee hit is parried and answered with a cut, once |
| `book_mirror.silver_backing` | The same, plus Resistance I | The next spell is reflected, once |
| `book_creation.created_shield` | The same, always on (10 s / 3 s) | A shield that takes one whole hit, then breaks |
| `book_poison.miasma_mantle` | The same, plus Resistance I | Attackers are poisoned |

## G. Ten walls that are one wall
`created_wall` (Creation), `bone_wall` (Bone), `ash_barricade` (Ash), `living_root_wall` (World Tree), `wool_wall` (Cotton), `sand_wall` (Sand), `ochre_wall` (Red Ochre), `mud_wall_cliff` (Earth), `glass_wall` (Glass), `bronze_bulwark` (Bronze): each is 4 wide, 3 high, 8 seconds, only the block differs.
Suggestion: they stay and work as cover; each gets one small effect of its own when it falls (glass cuts, wool catches falls, sand blinds).

## H. Not broken, but the text says nothing
Done: every one of these has a real text now. 38 pages had the empty text "a page of ... Magic. Summon the grimoire, chant, and release." They all do something. They are in the Explosion, Magma, Mist, Star, Storm, Sand, Poison, Beast, Blood, Creation, Copy, Illusion and Dream books.

## Questions for you
1. Magic Jamming against a grimoire: should it (a) make every spell wait 1 second longer while it lasts, (b) shut the grimoire like a seal, or (c) stay as it is? Recommendation: (a). With (b) dozens of small spells would shut a player's magic.
2. Passives in C: yes, and at most two per grimoire?
3. Real doubles in D: yes? They cost one drawn figure each, no extra creature.
4. Start with A? Recommendation: yes, those are promises the text makes today.
