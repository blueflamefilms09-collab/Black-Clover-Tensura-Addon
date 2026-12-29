# Notes: Fenrir icons

- **The art is scripted.** Local Python code (`make_icons.py` with the shared `_kit/icon_kit.py`) draws every pixel. No image model, no online tool, no hand painting.
- Preview only. Nothing in `src/` was changed and nothing was seen in the game.
- The My Hero Academia sets were studied for method only. No drawing of theirs is used.
- He follows the proposed look in `follower_rework/fenrir/`, which waits for the owner's yes. If it changes, change the colours, the small face maps, `face()`, `side()` and `bust()` in `make_icons.py` and run it again.
- **Chain Lash shows Brokenbond**, his real chain weapon (in the game text: a shackle grip, a gold-and-iron chain and a frost crescent fang on the end). The chain comes out of his closed fist and the ice fang is on the far end. The shackle grip is hidden in the fist, and the fang is a small simple version of the model.
- In the start frames of Chain-Breaker's Rage and Gleipnir Breaks the scene and the timing are the same as before. Only the look changed: pink ears, whiter mane, gold plates.
- Checked at 16 px next to the reference sheets, by eye. Rending Pounce is the busiest one at that size.
- To redraw: `python make_icons.py`. It takes about ten seconds.
- Wiring, after the owner's yes: see `_kit/NOTES.md` (still picture plus the moving strip).
