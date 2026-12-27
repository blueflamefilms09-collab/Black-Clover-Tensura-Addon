# Preview film of the new Black Thunder Awakening (a draft, not in the mod)

Drawn outside the game by a small software renderer. `cat/Awakening.java` is the effect, `cat/Tiger.java` the sculpted head; both only need a mesh like the followers' `MagicMesh`.

1. `python3 mesh.py <repo with MagicMesh.java>` writes `cat/ThunderMesh.java` (MagicMesh plus one free face and five pictures). Not committed: in the mod the effect should use `MagicMesh` itself.
2. Copy `textures/particle/magic_*.png` and `glow_soft.png` into `tex/`, run `python3 textures.py tex`.
3. `javac -d cls cat/*.java CatFilm.java Cat.java`, then `java -cp cls cat.Tests` paints fur and stripes.
4. `./film.sh` (about 4 minutes) or `./shot.sh out.png 3 "-32 8 13.5 0 2.9 0 0" 20 40 48` for stills.
