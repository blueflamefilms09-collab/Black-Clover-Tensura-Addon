"""The solid shapes that stay under the flowing magic: the approved effect with some of its lines taken out. Used by the *_solids.py files here with tools/followers/film/pose.py <move> <out> <file> keep=solids."""
import os, re, sys, types
import bake_fx
ART = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..")
def ready(path):
    """the source of an art file, changed the way bake_fx.py does it"""
    src = open(path, encoding="utf8").read()
    for old, new in bake_fx.PATCH.get(os.path.basename(path), ()): src = src.replace(old, new)
    return src.replace(bake_fx.PLATE_FN, bake_fx.PLATE_FN + "\n    return m.plate(pts, colour, lit)")
def helpers(src, folder):
    for name in re.findall(r"^from (\w+) import \*", src, re.M):
        path = os.path.join(folder, name + ".py")
        if name in sys.modules or not os.path.isfile(path): continue
        own = ready(path); helpers(own, folder); m = types.ModuleType(name); m.__file__ = path; sys.modules[name] = m; exec(compile(own, path, "exec"), m.__dict__)
def cut(into, path, *gone):
    """runs the effect file without the lines from the one that starts with a (after spaces) up to the one that starts with b, for each pair in gone (b None = only that line)"""
    path = os.path.normpath(os.path.join(ART, path)); lines = ready(path).split("\n"); sys.path.insert(0, os.path.dirname(path)); helpers("\n".join(lines), os.path.dirname(path))
    for a, b in gone:
        i = next(n for n, l in enumerate(lines) if l.strip().startswith(a)); j = i + 1 if b is None else next(n for n in range(i + 1, len(lines)) if lines[n].strip().startswith(b)); lines[i:j] = [""]
    into["__file__"] = path; exec(compile("\n".join(lines), path, "exec"), into)
