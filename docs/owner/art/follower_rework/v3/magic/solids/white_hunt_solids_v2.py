"""White Hunt has no flat solids any more: the jaw round the field, the three wolves, the crystal, the blizzard, the trails and the marks are WhiteHunt.java and WhiteHuntPack.java (their meshes: v3/magic/models/winter_pack.py). This file keeps the follower's own movement and the places of the marks."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "winterfang/effects/white_hunt.py")
def effect(m, t): pass
solids = effect
