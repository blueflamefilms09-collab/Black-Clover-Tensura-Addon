# Film of the Black Thunder Awakening

The mod's own effect (`vfx/client/flow/ThunderAwakening.java`, `ThunderTiger.java`) drawn outside the game by a small software renderer. `../../../docs/owner/fran_race/awakening_film.mp4` was made with it.

In an empty work folder, with `T` = this folder and `R` = the repository:

1. `mkdir -p cls tex; cp $T/{shot.sh,film.sh,parts.txt,skin.png} .; cp $R/src/main/resources/assets/anime_multiverse/textures/particle/{magic_,thunder_,glow_soft}*.png tex/`
2. `F=$R/src/main/java/com/newuniverse/nusmp/vfx/client; javac -d cls $F/follower/{MagicMesh,FollowerFxMesh,FollowerFxData}.java $F/OrderMesh.java $F/flow/Thunder{Awakening,Tiger}.java $T/*.java` (or put the built classes on the path)
3. `./film.sh` (about 4 minutes) or `./shot.sh out.png 3 "-32 8 13.5 0 2.9 0 0" 20 40 48` for stills.

The pictures: `python3 textures.py tex` draws the sigil, the bolt and the tuft, `Paint` the fur and the stripes. The sound: `../gen_awakening_sound.py`.
