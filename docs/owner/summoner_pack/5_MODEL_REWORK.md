# Redesign of the followers that are in the mod

Look at `images/before_after.png` first: top row = today, bottom row = made with the creature designer.

I drew all 12 current models. What is wrong with them:

| Follower | Today | New |
|---|---|---|
| Hatch | upright, a box for a head, parts float beside it | real hornet, 6 legs, 4 clear wings, stinger. **Ready** |
| Tsubame | thin flat sticks as wings | feathered wings in 3 pieces, forked tail, red throat. **Ready** |
| Dradra | black and grey, the story says **red**; tiny flat wings | red dragon with skin wings, long neck and tail. **Ready** |
| Genbu | stepped pyramid with two sticks | turtle with a round shell and flippers. **Ready** |
| Hayate | short neck, box legs | wolf with jointed legs, mane, bushy tail. **Ready** |
| Cerorin | heads stuck to the body | three necks that move one by one. **Ready** |
| Rocanel, Mira | one box per limb, both look the same | Rocanel rough stone with horns, Mira polished mirror metal with sword and crystals. **Ready** |
| Solarin | stacked rings, stick arms | bean with leaf arms and a flower. **Ready** |
| **Merus** | good idea; face, hair and wings are flat | humanoid, see below |
| **Ellie** | hair is two large blocks | humanoid, see below |
| **Okiyosan** | one solid column | humanoid, see below |

Rank S is ready too: Luvanka, Quatro, Pectan, Onuba, Macris, Magra. So are Orochi, Griff, Finny, Tacos, Alipon, Spidey, Ageha, Hawk, Kabuko, Mapo and Uwabami. For every other follower, see `creature_designer/ALL_MODELS.md`.

## People and dolls

**Merus, Ellie, Okiyosan, Gurahan and Rion are ready now** (`images/people_new.png`). The text below is only for new people. Okiyosan became light-haired with a headband and candles, because that is how she looks in the story.

Read there `00_START_HERE.md`, `01_SKINS.md` and, for hair and cloth, `02_ARMOUR.md`. In short: paint the base skin with a colour ramp, put hair and clothes on the second layer, then add a few real 3D parts.

| Follower | Skin | 3D parts | Extra |
|---|---|---|---|
| Merus | warm skin, soft gold hair, white cloth with folds, gold bands | hair tips, belt, halo, two feather wings (the same three-piece wing as `bird`) | Merus S: six wings |
| Ellie | porcelain white, fine lines at the joints, blue dress with a white collar | two long hair tails in 4 pieces each that swing, ribbon, skirt in 2 layers | head tilts slowly, then jerks |
| Okiyosan | white face, red lips, pale kimono with a pattern at the hem | long black hair in front and behind, wide sleeves, two candles with flames | floats 2 pixels above the ground |
| Gurahan | old bone, dark cracks, burning eyes | ribs, red cloak in 5 strips, large sword, flames at the shoulders | 5 to 7 times player size |
| Rion | old skin, white beard | beard in 3 pieces, wide robe, 5 stone seals that break | the parts appear one by one |

Humanoids must keep their current file names and animation names, so the code does not change.

## Non-humans: use `creature_designer/`

Read `creature_designer/CREATURE_GUIDE.md`. The ready files are in `creature_designer/ready_models/assets/...` with the mod's own paths.

## Order

1. Copy in the nine ready ones behind the setting `summoner.models = new | old`. Build. Show the owner pictures from the game.
2. Merus, Ellie, Okiyosan (ready).
3. Rank S, then the own creatures of file 4.
4. Ranks A to C, then the small ones.

After each group: show pictures, wait for the owner's yes.
