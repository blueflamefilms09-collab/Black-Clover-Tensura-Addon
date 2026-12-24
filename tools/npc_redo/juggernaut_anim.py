"""Writes the movements of the Juggernaut (7.36.0) for the model of make_juggernaut.py. Game signs: +x swings what hangs below its pivot forward (arms, legs) and tips the tail down, -x leans the body forward.
Run from the repo root:  python tools/npc_redo/juggernaut_anim.py"""
import json, math

OUT = "src/main/resources/assets/anime_multiverse/animations/entity/arc_juggernaut.animation.json"
TAIL = ["tail%d" % i for i in range(1, 6)]
W = lambda t, n=1, p=0.0: math.sin(2 * math.pi * (n * t + p))


def ease(t, keys):
    """Smooth value of a list of (time 0..1, value) keys."""
    if t <= keys[0][0]: return keys[0][1]
    for (a, x), (b, y) in zip(keys, keys[1:]):
        if t <= b:
            u = (t - a) / (b - a); u = u * u * (3 - 2 * u)
            return x + (y - x) * u
    return keys[-1][1]


def tail(t, n=1, amp=7, lift=0):
    return {b: (lift - i, amp * (0.6 + 0.25 * i) * W(t, n, -0.12 * i), 0) for i, b in enumerate(TAIL)}


def idle(t):
    b = W(t)
    p = {"body": (1.2 * b, 1.5 * W(t, 1, .25), 0), "head": (-2 * b, 6 * W(t, 1, .1), 2 * W(t, 2)), "jaw": (-4 - 3 * W(t, 2), 0, 0)}
    for s, k in (("l", 1), ("r", -1)):
        p["arm_" + s] = (3 * b, 0, 3 * k); p["forearm_" + s] = (4 * W(t, 1, .1), 0, 0); p["hand_" + s] = (6 * W(t, 2, .2 * k), 0, 0)
        p["leg_" + s] = (0, 0, 0); p["shin_" + s] = (0, 0, 0)
    p.update(tail(t)); return p, {"body": (0, 0.4 * b, 0)}


def gait(t, leg, arm, lean, bob):
    p = {"body": (lean + 2 * W(t, 2), 5 * W(t), 3 * W(t, 1, .25)), "head": (-lean * 0.8 - 2 * W(t, 2), -5 * W(t), 0), "jaw": (-8, 0, 0)}
    for s, k in (("l", 1), ("r", -1)):
        p["leg_" + s] = (k * leg * W(t), 0, 0); p["shin_" + s] = (-0.7 * leg * max(0, k * W(t, 1, .25)), 0, 0)
        p["arm_" + s] = (-k * arm * W(t) + 6, 0, 4 * k); p["forearm_" + s] = (10 + 8 * W(t, 1, .2 * k), 0, 0); p["hand_" + s] = (-8, 0, 0)
    p.update(tail(t, 1, 9, -4)); return p, {"body": (0, bob * abs(W(t)), 0)}


def attack(t):                                                        # right claw, then left claw, across the body
    p = {"body": (ease(t, [(0, 0), (.2, 8), (.38, -16), (.65, -14), (1, 0)]), ease(t, [(0, 0), (.2, 22), (.4, -20), (.65, 18), (1, 0)]), 0),
         "head": (ease(t, [(0, 0), (.38, 12), (1, 0)]), ease(t, [(0, 0), (.2, -14), (.4, 14), (.65, -12), (1, 0)]), 0), "jaw": (ease(t, [(0, -4), (.3, -26), (.8, -20), (1, -4)]), 0, 0)}
    p["arm_r"] = (ease(t, [(0, 0), (.2, -50), (.38, 88), (.6, 40), (1, 0)]), 0, ease(t, [(0, 0), (.2, -45), (.38, 18), (1, 0)]))
    p["forearm_r"] = (ease(t, [(0, 0), (.2, 40), (.38, 4), (1, 0)]), 0, 0)
    p["arm_l"] = (ease(t, [(0, 0), (.4, -45), (.6, 88), (.8, 35), (1, 0)]), 0, ease(t, [(0, 0), (.4, 45), (.6, -18), (1, 0)]))
    p["forearm_l"] = (ease(t, [(0, 0), (.4, 40), (.6, 4), (1, 0)]), 0, 0)
    p["leg_l"] = (ease(t, [(0, 0), (.4, 16), (1, 0)]), 0, 0); p["leg_r"] = (ease(t, [(0, 0), (.4, -14), (1, 0)]), 0, 0)
    p.update(tail(t, 1, 14, -6)); return p, {}


def cast(t):                                                          # low, claws spread, the back open: Rend, Mark, Charge, Wall Crawl, Spine Shot
    q = 1.5 * W(t, 3)
    p = {"body": (-20 + q, 0, 0), "head": (24, 4 * W(t, 2), 0), "jaw": (-26 - 3 * W(t, 3), 0, 0)}
    for s, k in (("l", 1), ("r", -1)):
        p["arm_" + s] = (10 + q, 0, 42 * k); p["forearm_" + s] = (22, 0, 10 * k); p["hand_" + s] = (-18 + 3 * q, 0, 0)
        p["leg_" + s] = (18, 0, 8 * k); p["shin_" + s] = (-26, 0, 0)
    p.update(tail(t, 2, 6, -16)); return p, {"body": (0, -4, 0)}


def big(t):                                                           # rears up, then comes down with both arms (the release lies at 0.8): Ash Stomp, Rebirth Shell, Immune Frenzy
    u = ease(t, [(0, 0), (.5, 1), (.7, 1), (.8, -0.6), (1, 0)])
    p = {"body": (24 * u, 0, 0), "head": (14 * u, 0, 0), "jaw": (-6 - 26 * abs(u), 0, 0)}
    for s, k in (("l", 1), ("r", -1)):
        p["arm_" + s] = (ease(t, [(0, 0), (.55, 135), (.72, 140), (.8, 40), (1, 0)]), 0, ease(t, [(0, 0), (.55, 24), (.8, 10), (1, 0)]) * k); p["forearm_" + s] = (18 * u, 0, 0); p["hand_" + s] = (12 * u, 0, 0)
        p["leg_" + s] = ((26 if s == "r" else -4) * max(0, u), 0, 0); p["shin_" + s] = ((-30 if s == "r" else 0) * max(0, u), 0, 0)
    p.update(tail(t, 1, 5, 10 * u)); return p, {"body": (0, 3 * u, 0)}


def hurt(t):
    u = ease(t, [(0, 0), (.25, 1), (1, 0)])
    p = {"body": (10 * u, 6 * u, 0), "head": (16 * u, -10 * u, 0), "jaw": (-22 * u, 0, 0), "arm_l": (-14 * u, 0, 12 * u), "arm_r": (-14 * u, 0, -12 * u)}
    p.update(tail(t, 1, 8 * u)); return p, {}


def shell(t):                                                         # curls up: the Rebirth Shell
    u = ease(t, [(0, 0), (.3, 1), (.75, 1), (.88, -0.5), (1, 0)])
    p = {"body": (-46 * u, 0, 0), "head": (-30 * u, 0, 0), "jaw": (-20 * max(0, -u), 0, 0)}
    for s, k in (("l", 1), ("r", -1)):
        p["arm_" + s] = (70 * u, 0, -16 * k * u); p["forearm_" + s] = (46 * u, 0, 0); p["leg_" + s] = (34 * max(0, u), 0, 0); p["shin_" + s] = (-52 * max(0, u), 0, 0)
    p.update({b: (6 * u, 26 * u, 0) for b in TAIL}); return p, {"body": (0, -9 * max(0, u), 0)}


def death(t):
    f = ease(t, [(0, 0), (.45, .35), (.7, 1), (1, 1)])
    p = {"body": (ease(t, [(0, 0), (.2, 22), (.45, 6), (.7, -58), (1, -60)]), 0, 8 * f), "head": (ease(t, [(0, 0), (.2, 34), (.7, 20), (1, 6)]), 12 * f, 0), "jaw": (ease(t, [(0, -4), (.2, -34), (1, -14)]), 0, 0)}
    for s, k in (("l", 1), ("r", -1)):
        p["arm_" + s] = (ease(t, [(0, 0), (.2, -30), (.7, 60), (1, 58)]), 0, 26 * k * f); p["leg_" + s] = (40 * f, 0, 10 * k * f); p["shin_" + s] = (-60 * f, 0, 0)
    p.update({b: (4 * f, 5 * f, 0) for b in TAIL}); return p, {"body": (0, -17 * f, 0)}


def spawn(t):                                                         # tears itself out of the wall
    u = 1 - ease(t, [(0, 0), (.6, .35), (.85, 1), (1, 1)])
    p, m = idle(t)
    p["body"] = (-40 * u, 14 * W(t, 3) * u, 0); p["head"] = (-24 * u, 0, 10 * W(t, 4) * u); p["jaw"] = (-6 - 28 * ease(t, [(0, 0), (.7, 0), (.85, 1), (1, 0)]), 0, 0)
    for s, k in (("l", 1), ("r", -1)): p["arm_" + s] = (120 * u * (1 if s == "l" else .7), 0, 3 * k)
    return p, {"body": (0, -10 * u, 0)}


CLIPS = [("idle", idle, 3.2, True), ("walk", lambda t: gait(t, 26, 20, -4, 1), 1.0, True), ("run", lambda t: gait(t, 44, 38, -16, 2), 0.56, True), ("attack", attack, 1.0, False), ("cast", cast, 1.2, True),
         ("cast_big", big, 2.0, False), ("hurt", hurt, 0.45, False), ("transform", shell, 2.0, False), ("death", death, 2.6, False), ("spawn", spawn, 1.8, False)]


def main():
    out = {}
    for name, fn, length, loop in CLIPS:
        n = max(8, round(length * 14)); bones = {}
        for i in range(n + 1):
            rot, mov = fn(i / n); key = "%.2f" % (length * i / n)
            for what, d in (("rotation", rot), ("position", mov)):
                for b, v in d.items(): bones.setdefault(b, {}).setdefault(what, {})[key] = [round(float(x), 2) + 0.0 for x in v]
        out[name] = {**({"loop": True} if loop else {}), "animation_length": length, "bones": bones}
    json.dump({"format_version": "1.8.0", "animations": out}, open(OUT, "w", encoding="utf8"), separators=(",", ":"))


if __name__ == "__main__": main()
