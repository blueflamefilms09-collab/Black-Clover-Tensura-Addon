"""White Hunt without its blocks: the fangs round the field and the three ice wolves stay; they run on into the storm at the end instead of bursting. The crystal, the blizzard, the trails and the marks are WhiteHunt.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "winterfang/effects/white_hunt.py", ("if g > .05 and brk < .97: wolf(", None), ("# 3 the heart", "for x, z in FOES"), ("for x, z in FOES", None), ("for q in (-1, 1): fang(m, V(x + q * .5", None))
def fade(m, a):
    """everything drawn after this is only `a` there"""
    plain = getattr(type(m), "tint", None)      # the preview sheet has none and draws no fading
    if plain: m.tint = lambda *q, **k: plain(m, *q, **k) & 0xFFFFFF | int(255 * a) << 24
_e = effect
def effect(m, t):
    _e(m, t)
    for k in range(3):                       # WhiteHunt.java follows the same path (its `path`): keep both alike
        a = -.056 * t + tau * k / 3 + .5; g = ease((t - 12 - 3 * k) / 7); left = 1 - clamp((t - 66.5 - k) / 1.5); g *= 1 - .3 * ease((t - 63 - k) / 4)      # snow closes over it first (`trail`), then it goes at once
        if left < 1: fade(m, left)
        if g > .05 and left > .02: wolf(m, V(cos(a) * 10.1, 0, sin(a) * 10.1), math.degrees(math.atan2(sin(a), -cos(a))), t * .62 + k * 2, 1.5 * g, 0.)
solids = effect
