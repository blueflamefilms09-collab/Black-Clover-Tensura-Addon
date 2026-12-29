"""Ragnarok Hunt without its blocks: the storm wolf's head stays, whole to the end, and sinks back into the storm. Gleipnir, the mane, the claws, the breath, the ice and the snow are RagnarokHunt.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "fenrir/effects/ragnarok_hunt.py", ("# 1 Gleipnir on", "# 3 the heart"), ("# 4 the hunt", "if s > .02"), ("if s > .02", None))
def fade(m, a):
    """everything drawn after this is only `a` there"""
    plain = getattr(type(m), "tint", None)      # the preview sheet has none and draws no fading
    if plain: m.tint = lambda *q, **k: plain(m, *q, **k) & 0xFFFFFF | int(255 * a) << 24
# RagnarokHunt.java works out the same place, turn and size (its `head`, the array `baked`): keep both alike. Here he looks down into the ring at no one; the game turns this whole head to the real foes (RagnarokHunt.hang)
def effect(m, t):
    if not 10 < t < 64.5: return
    g, go, snap = back((t - 10) / 7), (lambda x: x * x * (3 - 2 * x))(clamp((t - 57.5) / 6.5)), clamp((t - 53) / 4) ** 2 * (1 - ease((t - 57) / 5)); k = 3.3 * clamp(g) * (1 - .45 * go)
    if k < .15: return
    r = Rig(m, (0, 0, 0), math.degrees(.2443 * sin(t * .06)), math.degrees(-.86 - .2 * snap), k)
    r.at = V(0, 9.7 + 2 * (1 - clamp(g)) + .15 * sin(t * .08) + 3.4 * go, .2) + r.f * (1.2 * (g - 1) + 2 * snap) - r.dir((0, 2.85, 1.7)) * k
    if t > 62.5: fade(m, 1 - clamp((t - 62.5) / 2))      # the cloud (`swallow`) hides it by then
    strike = max(min(clamp((t - s + 5.5) / 3), 1 - clamp((t - s - 1) / 6)) for s in (20, 27, 34, 41, 48, 55)); howl = clamp((t - 23) / 3) * (1 - clamp((t - 33) / 5)); jaw = 16 + 14 * max(strike, howl); jaw += (3 - jaw) * (clamp((t - 56) / 1.2))      # open before the breath comes
    head(r, jaw); r.box((0, 2.6, 1.1), (.6, .58, .34), FURM)
    for q in (-1, 1): m.glow(r.p((q * .37, 3.01, 2.25)), .6 * (1 - go), 0xFF58E0FF, .5 * (1 - go))
solids = effect
