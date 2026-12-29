#!/usr/bin/env python3
"""Puts the six approved models into the mod (run gen.py and build.js first). The models they replace are kept as summon_<id> (drawn when the client setting summoner.newModels is off) the first time."""
import os, shutil, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
sys.path[:0] = [os.path.join(ROOT, "docs/owner/summoner_pack/creature_designer"), os.path.join(ROOT, "tools/creature_voxel")]
from skin_render import geo_quads
from build_parts import portrait
RES = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse")
for i in ("mousey", "denka", "hopper", "amaebi", "chappy", "jack"):
    for kind, suf in (("geo", ".geo.json"), ("animations", ".animation.json"), ("textures", ".png"), ("textures", "_glowmask.png")):
        new, old = os.path.join(RES, kind, "entity", "summon_%s_new%s" % (i, suf)), os.path.join(RES, kind, "entity", "summon_%s%s" % (i, suf))
        if not os.path.exists(old): shutil.copyfile(new, old)
        shutil.copyfile(os.path.join(HERE, "summon_%s%s" % (i, suf)), new)
    q = geo_quads(os.path.join(RES, "geo/entity/summon_%s_new.geo.json" % i), Image.open(os.path.join(RES, "textures/entity/summon_%s_new.png" % i)).convert("RGBA"))
    portrait(q).save(os.path.join(RES, "textures/gui/summoner/portrait", i + ".png")); print("installed", i)
