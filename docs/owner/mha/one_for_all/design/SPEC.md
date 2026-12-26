# One For All: how it should work (2026-12-24)

A plan. Nothing is built. **Story** = has a source in research_notes.md. **Ours** = a game choice or guess. All numbers are proposals (see BALANCE.md).

## 0. What the owner chose
1. A Unique skill that evolves into a God-class Ultimate. An evolved hit is never weaker.
2. Quirks open in story order: Blackwhip 10, Float 25, Danger Sense 40, Smokescreen 55, Fa Jin 70, Gearshift 90 (% mastery). Top Gear, Overdrive and Deku Overlay only after evolving.
3. One holder at a time; a server setting allows everyone.
4. Recoil hurts but is fair: health and a short slow, never death.
5. The evolved skill is called **One For All: Plus Ultra**.
6. The strength curve of BALANCE.md stays: about 1.2x at the start, 2x at 100% mastery, 2.8x fully evolved. The single numbers of each part are still proposals.
7. Until the Deku boss exists: any boss drops the Strand of Hair at 1%, only while nobody holds the skill.
8. All pictures in `pictures/approved/`, the skill screen too.

## 1. The two skills
| | One For All (`one_for_all`) | One For All: Plus Ultra (`one_for_all_plus_ultra`) |
|---|---|---|
| Kind | Unique | Ultimate, God class |
| Safe power | 5% to 45% | 45% to 100% |
| Parts | Smash + 6 quirks | the same, stronger, + Top Gear, Overdrive, Deku Overlay |
| How | see section 9 | full mastery + 1,000,000 EP (the same gate as Themis) |

## 1b. One skill, not nine
In the skill list there is **one** entry: One For All (or its evolved form). (Last Embers, section 10, is a separate small skill that only former holders have.) The other icons are **not** skills. They are the parts inside it and show in two places only:
- on the skill's own screen, to see which quirks are open, closed or running;
- on the small display in play, only for the part you have chosen and the ones that are running.

**Live icons** (owner's idea, 2026-12-24): the icon itself shows the state.
| Part | What the icon shows |
|---|---|
| Gearshift | like the gear display in a car: LOW at the bottom, then MID, HIGH, TOP at the top, a spinning cog beside the lit one. No hands on a lever (owner, 2026-12-24: it looked wrong) |
| Fa Jin | the boot presses the spring down; 25%, 50%, 75%, 100%, and gold 200% when evolved |

The server says the gear or charge, the icon only shows it. One texture strip for each state (`tools/icons.py` makes them).

## 2. Keys
Each part is one mode of the skill, turned like other skills (as New Order does).

| Key | What it does |
|---|---|
| Toggle button | Full Cowl and the other ticked toggle passives on/off (section 4b) |
| Tap | the quick use of the chosen part |
| Hold | the strong use |
| Sneak + press | the second use, or stop it |
| **Power key** + scroll | set the percentage, 5 at a time. The key is new, so scrolling still changes the hotbar without it |
| **One For All key** | opens the screen |

Quirks that stay on (Float, Danger Sense, Fa Jin, Gearshift) keep working while you use another part. That is what makes combos possible.

## 3. The percentage
- You pick 5% to 100%. The **safe limit** grows with mastery:

| Mastery | 0 | 10 | 25 | 40 | 55 | 70 | 90 | evolved 0 | 25 | 50 | 75 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Safe % | 5 | 8 | 15 | 20 | 30 | 38 | 45 | 45 | 60 | 80 | 100 |

(Story: 5, 8, 20, 30, 45 and 100 are his real steps. The rest is ours.)
- **Full Cowl** gives melee, speed and jump by the power you run, and no fall damage from 20%. Full Cowl never uses more than your safe limit, so walking around never hurts.
- **Over the limit**: only a Smash can go over. It hits harder and then:
  - costs 0.2% of your max health for each point over (5% safe, 100% used = 19%);
  - gives **Sore Arm** for 3 to 6 s: 30% less melee, 20% slower, no Smash with the arms (kick and headbutt still work);
  - never takes you under 1 heart. With less than that, the Smash drops to your safe %.
- **Blackwhip brace** (from 40% mastery, on by itself): halves the health cost. (Story: he wrapped his arm.)

## 4. The parts

### Smash (from the start)
| Use | What it does |
|---|---|
| Tap | the next move of the **Smash chain** (below), each with an air blast 5 blocks long. Up to 6 foes |
| Hold 0.6 s | **Air Force**: 1 air bullet, 2 at 25%, 4 at 70% |
| Sneak + press | **Shoot Style** kick: spin round you, 3 blocks, up to 6 foes, no Sore Arm, 80% of the damage |
| Falling + tap | **Manchester**: axe kick down, 4 blocks round, up to 8 foes |

**Smash chain (owner's wish: not only a punch).** Every tap in a row uses the next move. After 6 s without a Smash it starts again at 1. All have the same damage, cost and rest, so the balance does not change; what they do to the foe is different.

| # | Move | What is special |
|---|---|---|
| 1 | **Punch** (Detroit) | throws the foe straight back, best near a wall |
| 2 | **Kick** | hits everyone in a wide half circle. Uses the leg: no Sore Arm |
| 3 | **Uppercut** | throws the foe 5 blocks up, so you can follow with Float |
| 4 | **Headbutt** | foe is dizzy for 1 s (bosses 0.3 s). Uses the head: works while you have a Sore Arm |

In the air it is always the **axe kick** (Manchester). Kick and headbutt over the safe power still cost the health; only the Sore Arm is skipped. Names in brackets are from the story, the rest is ours. A setting on the skill's screen lets you lock one favourite move.
- **Looks:** thin red lines run over the arm, the leg or the head that hits, green lightning jumps over the body, the fist flashes. The air blast is a set of solid blocky rings flying forward. From 100%: blue lightning and light streaming from the eyes.
- **Foe:** thrown back, blocky air shards, a short white flash.
- **Shatter (owner's wish):** a foe thrown into a wall takes a little extra damage and the wall bursts into chunks. The chunks are only an effect. Real blocks break only if the server setting is on (**off** by default), never in claimed land, never bosses' arenas, 12 blocks at most for each Smash, weak stone and softer. (Ours.)

### Blackwhip (10%)
| Use | What it does |
|---|---|
| Tap on a foe | catches it and pulls it to you |
| Tap on a block | grapple: pulls you there. Jump to let go and keep the speed |
| Hold on a block in the air | **Swing**: the whip stays hooked and you swing under it like on a rope. Let go to fly on; hook the next block to keep going. No fall damage while hooked |
| Tap on a friend | **Save**: catches them, also in a fall, and sets them down by you without damage. A friend can switch this off |
| Hold | whips strike the foes in front |
| Sneak + press | holds one foe still |

- **Start:** 1 whip, 12 blocks, swinging. **Mastered:** 3 whips, 24 blocks. **Evolved:** 6 whips, 32 blocks, picks up to 6 foes, lifts and drops them. (Players and bosses follow the caps below.)
- **From the whole body (owner's wish):** a whip never needs a free hand. It grows from the part that is nearest to the target: hands, shoulders, back, hips or feet. So it works while you punch, fly or carry something.
- **Hold Together (owner's wish, from 40% mastery):** under 30% health the whips wind round chest, arms and legs by themselves for 12 s: you take 20% less damage, nothing slows you, and a Sore Arm can hit again. It does **not** heal and does **not** stop a killing blow. Rests 90 s. Ends early if Anti-Magic cuts it. (That he braced his arm is story; the whole body is ours.)
- **Looks:** solid black ribs with a bright teal edge, grown from the arm or back, bending like rope. The foe has coils round the body.
- **Drawback (story: anger makes it wild):** under 30% health it hits 15% harder but holds half as long.
- Bosses are pulled 0 and held 1 s at most. Players are held 3 s at most, less each time (mod law).

### Float (25%)
| Use | What it does |
|---|---|
| Tap | hover on/off. Jump = up, sneak = down |
| Hold | dash through the air the way you look |

- **Start:** hover, slow, 20 s in the air. **Mastered:** real flight, no limit. **Evolved:** faster, and with Fa Jin a jet.
- **Different from New Order's Footing:** no steps. You hang still in the air and can fight there.
- **Looks:** boots tilt, small cubes of air fall from the soles, a soft pink glint (Nana's colour). No ring under you.

### Danger Sense (40%)
On with the toggle button. Sneak + press = this part alone on/off.
- Warns 0.5 s before a foe within 16 blocks strikes, and shows from which side.
- Dodges one hit by itself every 12 s (8 s mastered, 6 s evolved).
- **Beaten by:** 4 or more foes hitting inside 3 s: it overloads, is silent for 10 s and you are dizzy for 2 s. Hits from things that do not mean harm (traps, falling, lava) are not felt. (Story, both.)
- **Looks:** a yellow blocky bolt snaps beside the head. Red when it is a boss. On your screen a small bolt on the side the danger comes from.
- **Name:** Tensura already has a "Danger Sense". Ours shows as "Danger Sense (One For All)".

### Smokescreen (55%)
| Use | What it does |
|---|---|
| Tap | cloud, 6 blocks round, 8 s |
| Hold | **Full Blast**: 14 blocks, 12 s |
| Sneak + press | breathe a cone of smoke forward |

- Foes inside are blind to you: mobs lose you, players see 3 blocks and no name tags. You see foes as faint shapes; at the start you are half blind too. (Story.)
- **Beaten by:** rain halves the size; an explosion or a Smash blows it away; Vacuum clears it. (Rain and shockwave: story.)
- **Different from the Smoke Screen spell:** purple, much bigger, follows no aim point, can be hung in the air.
- **Looks (redone after the video study):** one soft, dense violet mass that rolls out along the ground, light on top, dark below, made of blocks whose edges fade. People inside are dark shapes, your eyes glow green. Moving bodies drag smoke with them. It never covers your own screen fully.

### Fa Jin (70%)
**Crouch up and down, again and again** (owner, 2026-12-24: "just be a crouching movement over and over"). Feet stay flat, the knees bend, the body pumps low and the weight goes from one leg to the other. Every full crouch (sneak on and off) stores 12.5%: 8 crouches = 100%, about 4 s if you are quick. It is stored in the legs and comes out of them: a kick, a jump or a dash; the Smash you do next uses it too. While you pump you can only walk slowly, and a hard hit takes 25% away (story: open to attack while charging). Only during Overdrive your punches fill it too. (Story: repeated movement stores energy, he does it in a squat.) **Evolved:** 8 crouches more and it jumps to **200%**. (The percentages are ours.)
| Use | What it does |
|---|---|
| Tap | spends 25%: a burst jump or dash |
| Hold | spends all: the next hit gets +19 / +38 / +56 / +75%. At 200%: **+150%**, then Sore Arm |

- The charge fades after 20 s without moving. 200% holds for 5 s, then falls back to 100%.
- **Looks:** the feet do not move. The boots glow red first, then shins, knees and thighs, white-hot at 100% (gold at 200%). Every crouch flicks thin red loops off the knees. The release is one straight red line and a burst, then the legs go dark.
- **For the builder:** the pose needs knees. The normal player model has none, so the pumping legs are drawn as two pieces each (thigh, shin) while the charge runs. The normal sneak pose is the light version.

### Gearshift (90%)
**It changes the speed of what you touch: yourself, a foe, a friend, a thing in the air.** It does not follow inertia: what is shifted starts, turns and stops at once. (Story.) It is a tool for the whole fight; the big hit, Transmission, is only its ultimate (owner, 2026-12-24).

| Use | What it does |
|---|---|
| Tap | your own gear up: LOW, MID, HIGH (evolved: TOP) |
| Sneak + tap | one gear down, then off |
| Hold on a foe | **Slow it**: it nearly stops (players 2 s, bosses 1 s at half speed) |
| Hold on a friend | **Lend a gear**: your gear for 6 s |
| Hold on things flying at you | **Catch**: arrows and other shots within 5 blocks, 8 at most, hang in the air for 2 s. Tap: they fly back at the gear you are in. Bosses' big attacks are only slowed |
| Shoot or throw while in a gear | the arrow, potion or pearl leaves at that gear's speed (story: the second holder shot his bullets this way) |
| Hold on nothing, in a fight | **Feint**: you yourself go slow for 0.6 s and hang there, in the air too, so the foe hits too early (story, one article: he slowed himself and used Danger Sense) |
| Hold on your own smoke | it hangs 3 times longer and slows foes (story) |
| Hold on a foe in reach, then the attack button while still holding | **Transmission**, the ultimate |
| Sneak + hold with Fa Jin at 100% | **Overdrive** (evolved) |

**One hold, several uses:** the server takes the first that fits: 1. shots flying at you, 2. the foe or friend you aim at, 3. your own smoke if you stand in it or aim at it, 4. Feint, only if a foe is within 16 blocks. If nothing fits, it does nothing, costs nothing and says why. (Ours.)

| Gear | You move | You hit | Shots fly | What it is good for |
|---|---|---|---|---|
| LOW | +20% | +10% faster | +25% | cheap, for travelling |
| MID | +45% | +20% faster | +60% | a normal fight |
| HIGH | +80% | +35% faster | +100% | chasing, dodging, hitting and leaving |
| TOP (evolved) | +120% | +50% faster | +150% | short bursts; your clock runs twice as fast |

- **No inertia, what the player feels:** you reach full speed at once, turn on the spot and stop dead without sliding, also on ice and in the air. Never through blocks. The server checks the way, step by step.
- **When to use what:** many archers: Catch. One strong foe: slow it, walk round it. A friend in trouble: lend a gear. A foe that waits for you: Feint. Running or chasing: your own gears.
- Every hit is seen first and heard a moment later. (Story.)
- **The clock:** 60 s of use (evolved 120 s; story: 5 minutes). Then **Recoil**: you cannot act for 4 s and breathe badly (no sprint) for 10 s. Shift down early and nothing happens. Using it again within 5 minutes doubles the next recoil: 4, 8, 16 s at most.
- **Transmission (the ultimate):** one uppercut that **stays pressed into the foe** while you shift up. Each gear lifts and folds the foe more, then the last one shoots it into the sky. The foe cannot move while your fist is on it (players 1 s at most, bosses half). Damage is one Smash with +50%, split over the gears. Rests 60 s and takes 15 s off the clock.
- **Looks:** whatever is shifted has a bright blue edge, so everyone sees what is slow or fast. On you also glowing hair tips and blue fire from the eyes; behind you a thin blue line with hard corners shows the way you went. During Transmission the world stands still and takes the colour of the gear: Mid orange, High green, Top purple. Then white air rings up to the sky, and the bang comes late. The colour is only on the screens of you and the foe, changes at most 3 times a second and can be turned off (flashing lights). No cog in the world, only on the icon. No hands-on-a-lever pose anywhere: owner's no.

### Overdrive (evolved)
Sneak + hold on Gearshift with Fa Jin at 100%: **120%** for 12 s. While it runs, the attack button **is** the Smash, so you need not change parts; Blackwhip, Float, Smokescreen and Gearshift keep their own keys. All gears up, no Sore Arm. Then the recoil comes at once. Rests 5 min.

**It is a loop, not one combo** (owner, 2026-12-24). Every hit puts 25% back into Fa Jin, every big move spends it. (Story, one article: the repeated punches recharge Fa Jin, and that goes into the next attack or dodge.) What you press decides the combo:

| Combo | Do this | You get | Spends |
|---|---|---|---|
| **Flurry** | Smash, Smash, Smash... | fast punches from both sides that hold the foe in place, 6 at most; each fills Fa Jin | nothing |
| **Quintuple** | Smash on a foe in the air | you overtake it and drive it down with 5 hits | 100% |
| **Reel In** | Blackwhip, then Smash | the whip tears the foe to you, right into the fist (story) | 50% |
| **Pinball** | Smash with 2 or more foes near | you bounce from foe to foe, 5 at most, one hit each | 25% a foe |
| **Feint** | Danger Sense warns, hold Gearshift | you slow yourself, the blow misses, you hit back with +30% (story) | 25% |
| **Sky Break** | Smash upward, Float, then fall + Smash | up after the foe, axe kick back to the ground | 50% |
| **Cold Smoke** | Smokescreen, then any of these | the smoke stands still, foes in it cannot see it coming | 50% |

- You can chain them as long as Fa Jin lasts, for example Reel In, Flurry, Quintuple. The same combo twice in a row does 30% less, so mixing is better than repeating. (Ours.)
- One combo shares **one** 40% cap against a player. All combos of one Overdrive together: 80% of a player's health at most. Names other than Quintuple are ours.
- **Looks:** one arm red to white (Fa Jin), the body blue (Gearshift), a thick straight blue beam behind the fist. The first Smash turns the world blue, then magenta, with white root-like lightning. After that only short flashes. Rock is only an effect (same rule as Shatter).

### Deku Overlay (evolved, 50%)
Starts by itself when recoil or a hold would stop you, or by hand with sneak + hold on Blackwhip.
- Blackwhip moves your body: 15 s during which nothing can hold you. The whips strike by themselves at up to 3 foes.
- Costs 1% health each second, never the last heart. Rests 3 min.
- **Looks (redone after the video study):** pale blue skin with black stripes that creep over the body, a pointed dark jaw mask, white eyes with a green ring, long claws, light green hair tips. The branches are thin, almost black, and stay behind the body so that you see the pose. Whips burst out of the back and lift you; you **fly** at the foe with the body flat and one claw out, hung in a net of cracked black branches with teal edges that hook onto the world around you. No walking on whip legs.

## 4b. Actives, true passives, toggle passives (owner's rule, 2026-12-24)
Every skill needs all three kinds. Nothing new is added here, this only says which part is which.

| Kind | Parts |
|---|---|
| **Actives** (you use them) | Smash chain, Air Force, Shoot Style, Manchester; Blackwhip pull, grapple, swing, save, hold; Float dash; Smokescreen; Fa Jin release; Gearshift; Overdrive; Deku Overlay by hand |
| **True passives** (always on while you own it) | from the start: cannot be stolen or copied, +2% damage for each past holder. 40%: Blackwhip brace, Hold Together. 70%: Fa Jin fills whenever you crouch up and down, no key needed. Evolved 50%: Deku Overlay starts by itself |
| **Toggle passives** (toggle button) | from the start: **Full Cowl**. 25%: **Float** hover. 40%: **Danger Sense** |

- **One toggle button:** a skill in this mod has one on/off. So the button is a master switch: it turns on every toggle passive you have ticked on the skill's screen, and turns them all off again (`VeldanavaSkillBase` in the mod works like this). Full Cowl and Danger Sense are ticked at first, Float is not, so the button never lifts you by surprise.
- Float (tap) and Danger Sense (sneak + press) can also be switched alone when they are the chosen part.

## 5. Combos
They happen by themselves when the parts are ready. The screen lists them and lights up the ones you can do.

| Combo | Do this | You get |
|---|---|---|
| **Faux 100 Percent** | Blackwhip grapple, then Smash with Fa Jin at 50% or more | a 24-block shot forward and a hit with 100% power, no recoil |
| **Blackchain** | Blackwhip hold with Fa Jin at 25% or more | whips turn into chains, hold 1 s longer (inside the caps), then throw |
| **Transmission** | Gearshift hold on a foe in reach + attack button | one uppercut that stays in the foe, a gear up at a time, the last shoots it into the sky |
| **Jet flight** | Float + Fa Jin tap in the air | 3 s of very fast flight for each 25% |
| **Slowed smoke** | Smokescreen with Gearshift on | the smoke turns blue, hangs 3 times longer, foes inside are 30% slower |
| **Hidden strike** | first hit out of your own smoke | +30%, and it cannot be dodged by a danger skill |
| **Overdrive** | Gearshift sneak + hold with Fa Jin at 100% | 120%, and its own seven combos (see Overdrive) |
| **Deku Overlay** | Blackwhip while stunned | keep fighting |

One move from several hits (Quintuple, Transmission) shares **one** 40% cap against a player, so a combo can never kill in one go.

## 6. Its own screen
Mock-up: `10_screen.gif`, `10_screen_evolved.gif`, `10_small_display.gif` (drawn by `tools/screen.py`, 424 x 240 game pixels, so it fits GUI scale 3 on a 1280 x 720 window). It is made like his costume: dark green cloth, a yellow scarf on top, a red belt with a buckle over the power bar. It is not a wheel.
- **The idea that is only its own:** the power runs through the holders into you. From every open holder a line of light runs to the part of your body it feeds. The chosen one is bright and in front, the others are quiet and behind you. Closed holders have no line, only a shadow.
- **Top:** the name, the kind (Unique Skill / God-class Ultimate), and the mastery bar with a mark in the holder's colour where each part opens.
- **Left:** the 7 parts as plates in their holder's colour, with the live icons. Closed ones say "Opens at 55%". Evolved: "+ Overlay" under Blackwhip and "+ Overdrive" under Gearshift.
- **Middle:** you. The game draws the real player with their own skin; the chosen part shows on the body (whips, glowing legs, blue edge, bolt, smoke, pink air).
- **Right:** keys, what it gives now, and in yellow what comes next. Under it the combos with the chosen part: "ready", or what is missing.
- **Under the plates:** the passives in two rows: always on, and toggle with a tick box.
- **Bottom:** the power bar in steps of 5. A white mark shows the safe limit. Over it the bar goes yellow to red and says "Over your limit: a Smash costs 8% of your health". The number is the true one, with Blackwhip brace already counted.
- **Bottom right:** **Pass On**, closed until 100% mastery. Pointing at it says what you lose and that both must say yes.
- **Small display in play:** the chosen part with its live icon, the power %, and then the 4 Fa Jin blocks or the gear and its clock. Nothing else. It must be movable with the mod's own screen for moving displays (`client/ui/move/GuiMoveScreen`).

Colours of the holders (story): Yoichi white, Gearshift blue, Fa Jin red, Danger Sense green, Blackwhip orange, Smokescreen purple, Float pink.

## 7. Messages
Every use says what it gave, for example "Fa Jin 75%: +56% on your next hit". Every refusal says why.

## 8. How it meets other powers (the full list is in INTERACTIONS.csv)
| Power | Result |
|---|---|
| **New Order, as a foe** | Bind holds you; Deku Overlay breaks out. "No Striking" counts for a Smash. Vacuum clears the smoke and shortens the Gearshift clock. Low Gear cannot slow a rule |
| **New Order, as a friend** | "Hero and Star" (ours, from the story: the villain feared the two together): within 16 blocks of each other, recoil is 25% smaller and seals rest 1 s less |
| **Anti-Magic** | cuts whips and smoke like magic, as it does other skill effects. The body's own strength (Full Cowl, Smash) stays: it is not magic |
| **Shinso sword** | works in the hand. A Smash is a fist, so it does not use the sword. Full Cowl speeds the sword up |
| **Tensura theft** | One For All cannot be taken (story). The try puts ONE quirk to sleep for 5 minutes instead (story: Danger Sense was stolen) |
| **Tensura copy skills** | refused; one holder |
| **Anti-Skill, Silence** | Anti-Skill stops all. Silence stops nothing here: no words are spoken |
| **Bosses** | holds 1 s at most, no pull, no throw, Low Gear at half |
| **Other players** | 40% cap for one move, holds 3 s at most. Friends are never hit |

## 9. Getting it
- **Now:** a **Strand of Hair**. Any boss drops it at 1%, only while nobody holds the skill. You eat it. (Story: he ate a hair.) The shop never sells it.
- **Later:** the Deku boss gives it for sure to the first who beats him.
- **Holder gone:** after 14 days without a login, the hair can drop again. The old holder keeps Last Embers. Setting: 0 = never.
- Everyone-mode: the hair drops for all.

## 10. Passing it on, and Last Embers
Owner's request (voice, 2026-12-24, relayed by the Half-Cold Half-Hot session). **Owner** = asked for, **ours** = filled in by me.

**Passing it on**
- **Owner:** at 100% mastery you get the choice to pass One For All to someone. Ours: the choice stays after you evolve, although evolving starts a new mastery count.
- **Owner:** you no longer have the skill afterwards. You get **Last Embers** instead.
- Ours: choose **Pass On** on the screen, hold the key on a friend, twice, to be sure. The friend must say yes, and sees what they get. At most one pass in 24 hours.
- Ours: the friend starts with the first skill at 0% mastery, also when you had the evolved one. **+2% damage for each past holder, 8 at most.**
- The server does it in one step: check both players, give the friend the skill, take yours, give the embers. If a part fails, nothing changes. Nobody may end up with two, or with none.

**Last Embers** (`last_embers`), a small skill of its own in the skill list
- **Owner:** starts at 75% of the power. Every use makes it weaker, until it does nothing and disappears.
- Ours: 75% of the **safe power you had** on the day you passed it on. Evolved and full: 100 becomes 75. Not evolved: 45 becomes 34.
- Ours: the fire starts at 100 and only goes down. Power now = start power x fire / 100. Smash takes 0.5, Air Force 0.5, Full Cowl 0.5 for each minute it is on. That is 200 Smashes, or 200 minutes of Full Cowl. It does **not** fade while you rest or are offline.
- At 0 the skill is removed, with a last message and an advancement. Nothing brings the fire back.
- **Owner (2026-12-24): just the strength, no quirks.** Ours: no mastery, no evolving, no going over the limit, cannot be passed on, stolen or copied. It does not count as holding One For All. If you ever get One For All again, the embers end.

| Kind | Last Embers has |
|---|---|
| Actives | Smash (the same chain), Air Force |
| True passive | **Old Teacher** (ours): the one you passed it to learns 10% faster within 16 blocks of you |
| Toggle passive | Full Cowl, at the power that is left |

- **Looks:** the glowing lines are orange like coals instead of red, with small sparks drifting up. The lower the fire, the fewer lines. Live icon: a flame on glowing coal that shrinks at 75, 50, 25 and 10% (`tools/icons.py`). The number is the share of your OLD power that is left.
- (Story: the embers begin at the same strength and fade with each use. 75% is the owner's number.)

## 11. Changed from the older design
| Older | Now | Why |
|---|---|---|
| God class from the start | Unique, then God | your answer |
| Smokescreen before Danger Sense | story order | your answer |
| Fa Jin x2.5 | +75% at 100%; +150% (that is x2.5) only at 200%, evolved, with Sore Arm after | x2.5 on every hit is too much |
| Overdrive 60 s, stun 20 s | 12 s, stun 4 / 8 / 16 s | 20 s of doing nothing is no fun |
| +10% for each holder | +2%, 8 at most | no endless growth |
| Embers: 10% of Full Cowl, gone in 7 days | Last Embers: 75% of the power, gone by using it | owner, 2026-12-24 |
| Pass on at any time | only from 100% mastery | owner, 2026-12-24 |
| United States of Smash as its own move | the 100% Smash | one button less |

## 12. Settings, admin, tests
- Server file `anime_multiverse/oneforall-server.toml`: `oneForAll` (starts off), `power`, `oneHolder`, `holderDays`, `hairDropPercent`, `recoil` (0 to 2), `evolveMinEp`, `passOn`, `embersPercent` (75), `embersFadePerUse` (0.5), `maxClouds`, `flightInPvp`. Game rule `nusmpOneForAll`.
- `/oneforall info|clear|give|holder|recoil|unlock <player>`; `/skilltest` works with any skill.
- Advancements: section 13.

## 13. Its own advancements (owner's rule, 2026-12-24)
Under the My Hero Academia tab, a branch of its own. Names are ours, not lines from the series. The server gives them. They give no power.

| Group | Name | How |
|---|---|---|
| Getting it | **An Odd Snack** | eat the Strand of Hair |
| | **Handed Down** | get it from another player |
| Learning | **Lines of Light** | turn on Full Cowl |
| | **Loose Threads** | open Blackwhip |
| | **Off the Ground** | open Float |
| | **Bad Feeling** | open Danger Sense |
| | **Now You See Me** | open Smokescreen |
| | **Wound Up** | open Fa Jin |
| | **Shift Up** | open Gearshift |
| | **All of Them** | 100% mastery |
| | **Past the Limit** | evolve it |
| Doing | **That Hurt** | get your first Sore Arm |
| | **Head First** | beat a foe with the headbutt |
| | **Through the Wall** | throw a foe into a wall with a Smash |
| | **Street Swinger** | swing 5 times without touching the ground |
| | **Got You** | catch a falling friend with Blackwhip |
| | **Still Standing** | win a fight while Hold Together is on |
| | **Full Spring** | land a hit with Fa Jin at 100% |
| | **All at Once** | do every combo once |
| | **Return to Sender** | send an arrow back with Gearshift |
| Passing on | **Your Turn** | pass One For All on |
| | **Last Spark** | use up Last Embers |
