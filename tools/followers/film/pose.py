"""Bakes only the body's movement of a move (and the solid parts named) into a .fx.gz for film.py's solids=.
  python3 -B tools/followers/film/pose.py <move> <out folder> [effect.py] [keep=function,function]"""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")); import bake_fx as b
name, out = sys.argv[1:3]; rest = sys.argv[3:]; keep = [k for a in rest if a.startswith("keep=") for k in a[5:].split(",")]; own = [a for a in rest if not a.startswith("keep=")]; old = b.load
if own: b.E[name] = (os.path.abspath(own[0]), *b.E[name][1:])
def load(p): e = old(p); e.effect = lambda m, t: [getattr(e, k)(m, t) for k in keep]; return e
b.load = load; b.OUT = out; b.bake(name)
