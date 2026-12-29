"""Bakes the Crimson Sovereign's look with a sword that turns in the fist (group "weapon", pivot in the grip): the nine attacks of CrimsonAMoves need it, the look in the mod has the pivot at the feet. The same as adding "crimson_sovereign" to STAFFS in tools/followers/bake_looks.py, which is what has to happen when this goes into the mod.
  FOLLOWER_OUT=<assets folder> python3 -B crimsona_look.py"""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../../../../../tools/followers")); import bake_looks as b
b.STAFFS = (*b.STAFFS, *(("crimson_sovereign",) if "crimson_sovereign" not in b.STAFFS else ())); b.Look("crimson_sovereign").write()
