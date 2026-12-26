"""0.54: the spell-casting body animations (docs/cast_animation_guide.md) as a Blockbench / GeckoLib style .animation.json for the player.

    python3 tools/gen_cast_animations.py        ->  src/main/resources/assets/anime_multiverse/animations/player/cast.animation.json

Bones are the player template's: head, body, right_arm, left_arm, right_leg, left_leg. Angles are the PLAYER MODEL'S OWN rotations in degrees
(xRot, yRot, zRot as in vanilla's HumanoidModel, the same convention as docs/grimoire_sword_draw.md): arm X -90 points straight forward and
-180 straight up; the LEFT arm swings out to its side with a NEGATIVE Z, the RIGHT arm with a POSITIVE Z; a positive Y turns an arm or the body
toward the player's right. Times are seconds (20 ticks = 1 s). Positions are pixels, Y up (the client turns them into the model's down-positive Y).
The summoned grimoire floats at the RIGHT hand, so the LEFT arm does the gestures and the right arm stays near the book.

How the client applies them (client/CastAnimClient): arms REPLACE the vanilla pose with the keyframes (blended in over 3 ticks, out over the last
4); the body, head and legs ADD to the vanilla pose (so walking and looking still show); a body position moves the whole figure (rise / sink).
Loops (chant, mana zone) close: the last key equals the first.
"""
import json
import os
import sys

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "anime_multiverse", "animations", "player", "cast.animation.json")

REST = (0, 0, 0)


def pose(**bones):
    """{bone: (rx, ry, rz)} or {bone: ((rx, ry, rz), (px, py, pz))}."""
    return bones


def clip(length, loop, keys):
    """keys: [(time, pose)] -> a Blockbench animation. A bone is animated from the first key that mentions it; each key may leave bones out."""
    bones = {}
    for t, p in keys:
        for bone, v in p.items():
            rot, pos = (v if isinstance(v[0], (tuple, list)) else (v, None))
            b = bones.setdefault(bone, {"rotation": {}, "position": {}})
            b["rotation"]["%.2f" % t] = list(rot)
            if pos is not None:
                b["position"]["%.2f" % t] = list(pos)
    out = {}
    for bone, ch in bones.items():
        e = {}
        if ch["rotation"]:
            e["rotation"] = ch["rotation"]
        if ch["position"]:
            e["position"] = ch["position"]
        out[bone] = e
    return {"loop": loop, "animation_length": length, "bones": out}


# the chant pose: the left palm raised forward and up over the book, the body leaning in, a combat stance
CHANT = dict(body=((6, 10, 0), (0, -0.5, 0)), left_arm=(-110, 0, -10), right_arm=(-30, 0, 0), left_leg=(-8, 0, 0), right_leg=(6, 0, 0))

CLIPS = {
    # every page while the key is held: the hand rises and gathers, a slow breathing loop
    "cast_chant": clip(1.0, True, [
        (0.00, CHANT),
        (0.50, dict(body=((4, 8, 0), (0, -0.3, 0)), left_arm=(-100, 0, -14), right_arm=(-28, 0, 0), left_leg=(-8, 0, 0), right_leg=(6, 0, 0))),
        (1.00, CHANT),
    ]),
    # HAND OUT: the palm shoots forward (bolts, rays, spears)
    "cast_release_thrust": clip(0.8, False, [
        (0.00, dict(body=(6, 25, 0), left_arm=(-110, 0, -10), right_arm=(-30, 0, 0))),
        (0.05, dict(body=(-4, -15, 0), left_arm=(-95, -10, 0), right_arm=(-28, 0, 0))),
        (0.15, dict(body=(-6, -20, 0), left_arm=(-98, -10, 0), right_arm=(-26, 0, 0))),
        (0.25, dict(body=(4, -8, 0), left_arm=(-70, 0, 10), right_arm=(-18, 0, 0))),
        (0.80, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    # HAND TO THE SIDE: the arm crosses the chest and is flung out to the left side (slashes, arcs, waves)
    "cast_release_sweep": clip(0.9, False, [
        (0.00, dict(body=(6, 30, 0), left_arm=(-80, 60, 0), right_arm=(-30, 0, 0))),
        (0.10, dict(body=(0, -25, 0), left_arm=(-80, -70, 0), right_arm=(-26, 0, 0))),
        (0.25, dict(body=(0, -25, 0), left_arm=(-78, -72, 0), right_arm=(-26, 0, 0))),
        (0.40, dict(body=(3, -10, 0), left_arm=(-60, -30, -6), right_arm=(-14, 0, 0))),
        (0.90, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    "cast_release_side": clip(0.9, False, [
        (0.00, dict(body=(4, 14, 0), left_arm=(-110, 0, -10), right_arm=(-30, 0, 0))),
        (0.08, dict(body=(0, -18, 0), left_arm=(-12, -8, -88), right_arm=(-26, 0, 6))),
        (0.30, dict(body=(0, -20, 0), left_arm=(-10, -8, -92), right_arm=(-24, 0, 8))),
        (0.50, dict(body=(2, -8, 0), left_arm=(-8, 0, -60), right_arm=(-14, 0, 4))),
        (0.90, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    # HAND UP: the palm is thrown straight up over the head (lightning, pillars, falling stars, summons from above)
    "cast_release_up": clip(0.9, False, [
        (0.00, dict(body=(6, 10, 0), left_arm=(-110, 0, -10), right_arm=(-30, 0, 0))),
        (0.08, dict(body=((-9, 0, 0), (0, 0.6, 0)), left_arm=(-172, 0, -8), right_arm=(-26, 0, 0))),
        (0.30, dict(body=((-10, 0, 0), (0, 0.6, 0)), left_arm=(-178, 0, -6), right_arm=(-24, 0, 0))),
        (0.50, dict(body=(-3, 0, 0), left_arm=(-140, 0, -8), right_arm=(-16, 0, 0))),
        (0.90, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    # BOTH HANDS UP then driven down (zones: meteorites, pillars, domes); a small rise on the wind-up, a crouch on the contact
    "cast_release_slam": clip(1.1, False, [
        (0.00, dict(body=((-12, 0, 0), (0, 2, 0)), left_arm=(-170, 0, -6), right_arm=(-170, 0, 6))),
        (0.15, dict(body=((-12, 0, 0), (0, 2, 0)), left_arm=(-172, 0, -6), right_arm=(-172, 0, 6))),
        (0.22, dict(body=((20, 0, 0), (0, -2, 0)), left_arm=(-40, 0, -4), right_arm=(-40, 0, 4))),
        (0.50, dict(body=((20, 0, 0), (0, -2, 0)), left_arm=(-40, 0, -4), right_arm=(-40, 0, 4))),
        (0.75, dict(body=((8, 0, 0), (0, -1, 0)), left_arm=(-20, 0, -8), right_arm=(-20, 0, 8))),
        (1.10, dict(body=(REST, REST), left_arm=REST, right_arm=REST)),
    ]),
    # the overcharge hold: arms spread to the sides, palms open, the chest lifted, the legs hanging, a slow hover bob
    "cast_mana_zone": clip(1.6, True, [
        (0.00, dict(body=((-8, 0, 0), (0, 2, 0)), left_arm=(-30, 0, -70), right_arm=(-30, 0, 70), left_leg=(10, 0, 0), right_leg=(4, 0, 0))),
        (0.40, dict(body=((-8, 0, 0), (0, 3, 0)), left_arm=(-32, 0, -72), right_arm=(-32, 0, 72), left_leg=(10, 0, 0), right_leg=(4, 0, 0))),
        (0.80, dict(body=((-8, 0, 0), (0, 2, 0)), left_arm=(-30, 0, -70), right_arm=(-30, 0, 70), left_leg=(10, 0, 0), right_leg=(4, 0, 0))),
        (1.20, dict(body=((-8, 0, 0), (0, 1, 0)), left_arm=(-28, 0, -68), right_arm=(-28, 0, 68), left_leg=(10, 0, 0), right_leg=(4, 0, 0))),
        (1.60, dict(body=((-8, 0, 0), (0, 2, 0)), left_arm=(-30, 0, -70), right_arm=(-30, 0, 70), left_leg=(10, 0, 0), right_leg=(4, 0, 0))),
    ]),
    # the finisher: chant pose, a breath in, an explosive spread to both sides, a hold, a slow settle
    "cast_signature": clip(1.6, False, [
        (0.00, CHANT),
        (0.40, CHANT),
        (0.60, dict(body=((-10, 0, 0), (0, 0.5, 0)), left_arm=(-60, 0, -40), right_arm=(-60, 0, 40), left_leg=REST, right_leg=REST)),
        (0.70, dict(body=((-14, 0, 0), (0, 1.5, 0)), left_arm=(-30, 0, -95), right_arm=(-30, 0, 95), left_leg=(6, 0, 0), right_leg=(6, 0, 0))),
        (1.00, dict(body=((-14, 0, 0), (0, 1.5, 0)), left_arm=(-30, 0, -95), right_arm=(-30, 0, 95), left_leg=(6, 0, 0), right_leg=(6, 0, 0))),
        (1.60, dict(body=(REST, REST), left_arm=REST, right_arm=REST, left_leg=REST, right_leg=REST)),
    ]),
    # Sealing Magic: form a sphere between both hands, then squeeze the hands together around it.
    "seal_crush": clip(1.1, False, [
        (0.00, dict(body=(6, 0, 0), left_arm=(-90, 0, -28), right_arm=(-90, 0, 28))),
        (0.15, dict(body=(2, 0, 0), left_arm=(-82, 0, -24), right_arm=(-82, 0, 24))),
        (0.40, dict(body=(-3, 0, 0), left_arm=(-72, 0, -18), right_arm=(-72, 0, 18))),
        (0.68, dict(body=(4, 0, 0), left_arm=(-58, 0, -10), right_arm=(-58, 0, 10))),
        (0.82, dict(body=(10, 0, 0), left_arm=(-42, 0, -5), right_arm=(-42, 0, 5))),
        (1.10, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    # Weapon-gated pages use a distinct release pose; the held weapon arm leads the motion.
    "cast_weapon_sword": clip(0.85, False, [
        (0.00, dict(body=(4, 18, 0), left_arm=(-105, 0, -10), right_arm=(-35, 0, 4))),
        (0.12, dict(body=(-5, -22, 0), left_arm=(-98, -8, 0), right_arm=(-115, -12, 8))),
        (0.32, dict(body=(-2, -28, 0), left_arm=(-75, -5, 6), right_arm=(-105, -8, 8))),
        (0.55, dict(body=(3, -8, 0), left_arm=(-82, 0, -6), right_arm=(-70, 0, 0))),
        (0.85, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    "cast_weapon_heavy": clip(1.0, False, [
        (0.00, dict(body=((-10, 0, 0), (0, 1, 0)), left_arm=(-160, 0, -8), right_arm=(-160, 0, 8))),
        (0.20, dict(body=((-12, 0, 0), (0, 2, 0)), left_arm=(-170, 0, -8), right_arm=(-170, 0, 8))),
        (0.38, dict(body=((16, 0, 0), (0, -2, 0)), left_arm=(-45, 0, -5), right_arm=(-45, 0, 5))),
        (0.62, dict(body=((10, 0, 0), (0, -1, 0)), left_arm=(-32, 0, -4), right_arm=(-32, 0, 4))),
        (1.00, dict(body=(REST, REST), left_arm=REST, right_arm=REST)),
    ]),
    "cast_weapon_katana": clip(0.75, False, [
        (0.00, dict(body=(4, 18, 0), left_arm=(-102, 0, -8), right_arm=(-35, 0, 2))),
        (0.10, dict(body=(2, -30, 0), left_arm=(-95, -8, -12), right_arm=(-120, -15, 20))),
        (0.28, dict(body=(0, -55, 0), left_arm=(-82, -12, -22), right_arm=(-105, -18, 28))),
        (0.48, dict(body=(4, -20, 0), left_arm=(-74, 0, -8), right_arm=(-78, 0, 8))),
        (0.75, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    "cast_weapon_dance": clip(1.0, False, [
        (0.00, dict(body=(4, 20, 0), left_arm=(-95, 0, -35), right_arm=(-35, 0, 12))),
        (0.16, dict(body=(0, -30, 0), left_arm=(-72, -12, -70), right_arm=(-65, 12, 55))),
        (0.38, dict(body=(2, 35, 0), left_arm=(-58, 12, -75), right_arm=(-82, -12, 65))),
        (0.64, dict(body=(0, -12, 0), left_arm=(-80, 0, -38), right_arm=(-62, 0, 30))),
        (1.00, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
    # the chant broke off, the page was sealed, or the spell fizzled: the hand drops, the body flinches back
    "cast_fail": clip(0.5, False, [
        (0.00, dict(body=(6, 10, 0), left_arm=(-110, 0, -10), right_arm=(-30, 0, 0))),
        (0.10, dict(body=(-6, 0, 0), left_arm=(0, 0, -5), right_arm=(-10, 0, 0))),
        (0.50, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
}


# ----------------------------------------------------------------------------------------------------------------------------------
# 1.43.0 (Kiato, Butoh dance): eight looping dance moves for butoh.DanceChoreographer. Why separate: they are loops that blend into each
# other, so every one closes (the last key equals the first) and is eased by baking smoothstep sub-keys, because the client samples
# keyframes linearly. The client turns the arms and legs; body and head are written too so the clip is a complete pose for a later renderer
# (and for Blockbench), the way the older clips are. Names are "dance_<move>", the same strings as butoh.DanceMove.
# ----------------------------------------------------------------------------------------------------------------------------------
DANCE_BONES = ("head", "body", "left_arm", "right_arm", "left_leg", "right_leg")
DANCE_STEPS = 4          # smoothstep sub-keys between two story poses


def _v(x):
    return list(x)


def _lerp3(a, b, k):
    return [a[i] + (b[i] - a[i]) * k for i in range(3)]


def _norm(p):
    """{bone: rot3} or {bone: (rot3, pos3)} -> {bone: (rot3, pos3)} with every bone present (rest where the key leaves it out)."""
    out = {}
    for bone in DANCE_BONES:
        v = p.get(bone, (0, 0, 0))
        rot, pos = (v if isinstance(v[0], (tuple, list)) else (v, (0, 0, 0)))
        out[bone] = (_v(rot), _v(pos))
    return out


def dance(length, story):
    """story: [(time, pose)] of the main poses, first at 0. The loop is closed (a key at `length` equal to the first), and each span is
    eased with smoothstep sub-keys so the move starts and ends softly and flows into the next clip."""
    poses = [(t, _norm(p)) for t, p in story]
    poses.append((length, poses[0][1]))
    keys = []
    for (t0, p0), (t1, p1) in zip(poses, poses[1:]):
        for s in range(DANCE_STEPS):
            k = s / DANCE_STEPS
            e = k * k * (3 - 2 * k)
            keys.append((t0 + (t1 - t0) * k, {b: (_lerp3(p0[b][0], p1[b][0], e), _lerp3(p0[b][1], p1[b][1], e)) for b in DANCE_BONES}))
    keys.append((length, poses[-1][1]))
    return clip(length, True, keys)


DANCE_CLIPS = {
    # SWAY: the weight rolls from one hip to the other, the arms drift like weed in a current
    "dance_sway": dance(1.6, [
        (0.0, dict(head=(0, 6, 3), body=((2, 12, 4), (0.6, 0, 0)), left_arm=(-35, 0, -40), right_arm=(-20, 0, 65), left_leg=(-6, 0, 4), right_leg=(5, 0, 6))),
        (0.8, dict(head=(0, -6, -3), body=((2, -12, -4), (-0.6, 0, 0)), left_arm=(-20, 0, -65), right_arm=(-35, 0, 40), left_leg=(5, 0, -6), right_leg=(-6, 0, -4))),
    ]),
    # SPIN: arms thrown wide and pulled in on the turn, the feet crossing under the body
    "dance_spin": dance(1.0, [
        (0.0, dict(head=(0, 0, 0), body=((3, 0, 0), (0, 0, 0)), left_arm=(-15, 0, -88), right_arm=(-15, 0, 88), left_leg=(-14, 0, 6), right_leg=(10, 0, -6))),
        (0.25, dict(head=(0, 10, 0), body=((4, 70, 0), (0, 0.6, 0)), left_arm=(-60, 0, -35), right_arm=(-60, 0, 35), left_leg=(8, 0, -4), right_leg=(-12, 0, 4))),
        (0.5, dict(head=(0, 0, 0), body=((3, 140, 0), (0, 0, 0)), left_arm=(-15, 0, -88), right_arm=(-15, 0, 88), left_leg=(-14, 0, 6), right_leg=(10, 0, -6))),
        (0.75, dict(head=(0, -10, 0), body=((4, 210, 0), (0, 0.6, 0)), left_arm=(-60, 0, -35), right_arm=(-60, 0, 35), left_leg=(8, 0, -4), right_leg=(-12, 0, 4))),
    ]),
    # RIPPLE: a wave travels through the arms, one rising as the other falls, then back
    "dance_ripple": dance(1.4, [
        (0.0, dict(head=(-4, 0, 0), body=((0, 8, 0), (0, 0, 0)), left_arm=(-150, 0, -22), right_arm=(-30, 0, 16), left_leg=(-5, 0, 0), right_leg=(4, 0, 0))),
        (0.35, dict(head=(0, 0, 4), body=((3, 0, 0), (0, -0.4, 0)), left_arm=(-95, 0, -40), right_arm=(-95, 0, 40), left_leg=(0, 0, 0), right_leg=(0, 0, 0))),
        (0.7, dict(head=(-4, 0, 0), body=((0, -8, 0), (0, 0, 0)), left_arm=(-30, 0, -16), right_arm=(-150, 0, 22), left_leg=(4, 0, 0), right_leg=(-5, 0, 0))),
        (1.05, dict(head=(0, 0, -4), body=((3, 0, 0), (0, -0.4, 0)), left_arm=(-95, 0, -40), right_arm=(-95, 0, 40), left_leg=(0, 0, 0), right_leg=(0, 0, 0))),
    ]),
    # CROUCH WAVE: sunk low with the legs apart, one arm sweeping over the other like a swell
    "dance_crouch_wave": dance(1.2, [
        (0.0, dict(head=(8, 0, 0), body=((18, 0, 0), (0, -5, 0)), left_arm=(-60, 20, -30), right_arm=(-20, 0, 50), left_leg=(-34, 0, -14), right_leg=(-30, 0, 14))),
        (0.4, dict(head=(8, 0, 0), body=((22, 8, 0), (0, -6, 0)), left_arm=(-100, -30, -12), right_arm=(-55, -20, 28), left_leg=(-36, 0, -16), right_leg=(-32, 0, 16))),
        (0.8, dict(head=(8, 0, 0), body=((18, -8, 0), (0, -5, 0)), left_arm=(-20, 0, -50), right_arm=(-60, -20, 30), left_leg=(-30, 0, -14), right_leg=(-34, 0, 14))),
    ]),
    # LUNGE FEINT: a long step in, the strike arm shown, and snatched back before it lands
    "dance_lunge_feint": dance(1.1, [
        (0.0, dict(head=(0, 0, 0), body=((4, 0, 0), (0, 0, 0)), left_arm=(10, 0, -30), right_arm=(-30, 0, 18), left_leg=(8, 0, -3), right_leg=(-6, 0, 3))),
        (0.3, dict(head=(-4, 0, 0), body=((12, -15, 0), (0, -2, 0)), left_arm=(25, 0, -35), right_arm=(-85, 0, 8), left_leg=(-36, 0, -4), right_leg=(26, 0, 4))),
        (0.5, dict(head=(-4, 0, 0), body=((14, -18, 0), (0, -2.5, 0)), left_arm=(28, 0, -38), right_arm=(-90, 0, 6), left_leg=(-38, 0, -4), right_leg=(28, 0, 4))),
        (0.8, dict(head=(2, 0, 0), body=((-4, 6, 0), (0, 0, 0)), left_arm=(-20, 0, -55), right_arm=(-40, 0, 40), left_leg=(6, 0, -3), right_leg=(-5, 0, 3))),
    ]),
    # FOLD: the arms close across the chest like a shutting fan, the body gathers in, then opens out
    "dance_fold": dance(1.5, [
        (0.0, dict(head=(10, 0, 0), body=((14, 0, 0), (0, -2, 0)), left_arm=(-72, 42, -8), right_arm=(-72, -42, 8), left_leg=(-14, 0, 6), right_leg=(-14, 0, -6))),
        (0.6, dict(head=(-6, 0, 0), body=((-8, 0, 0), (0, 1, 0)), left_arm=(-30, 0, -72), right_arm=(-30, 0, 72), left_leg=(4, 0, -4), right_leg=(4, 0, 4))),
        (1.05, dict(head=(4, 0, 0), body=((6, 0, 0), (0, -1, 0)), left_arm=(-55, 25, -20), right_arm=(-55, -25, 20), left_leg=(-8, 0, 3), right_leg=(-8, 0, -3))),
    ]),
    # DRIFT: slow and loose, the arms trailing low and wide as if carried by the tide, a small step either way
    "dance_drift": dance(1.8, [
        (0.0, dict(head=(2, 8, 0), body=((3, 10, 2), (0.3, 0, 0)), left_arm=(-12, 10, -34), right_arm=(-26, -10, 48), left_leg=(10, 0, -2), right_leg=(-12, 0, 2))),
        (0.9, dict(head=(2, -8, 0), body=((3, -10, -2), (-0.3, 0, 0)), left_arm=(-26, 10, -48), right_arm=(-12, -10, 34), left_leg=(-12, 0, -2), right_leg=(10, 0, 2))),
    ]),
    # RISE: up on the toes, the arms lifting overhead like smoke, then sinking back to the sides
    "dance_rise": dance(1.3, [
        (0.0, dict(head=(-4, 0, 0), body=((0, 0, 0), (0, 0, 0)), left_arm=(-30, 0, -20), right_arm=(-30, 0, 20), left_leg=(2, 0, 0), right_leg=(2, 0, 0))),
        (0.5, dict(head=(-14, 0, 0), body=((-10, 0, 0), (0, 1.5, 0)), left_arm=(-172, 0, -12), right_arm=(-168, 0, 12), left_leg=(6, 0, 0), right_leg=(6, 0, 0))),
        (0.85, dict(head=(-8, 0, 0), body=((-4, 0, 0), (0, 0.8, 0)), left_arm=(-110, 0, -30), right_arm=(-105, 0, 30), left_leg=(4, 0, 0), right_leg=(4, 0, 0))),
    ]),
}

CLIPS.update(DANCE_CLIPS)


# ----------------------------------------------------------------------------------------------------------------------------------
# Fire casting (docs/magic/fire_casting.md): the casting styles of Magna, Mereoleona and Leopold. The server starts these clips at the moment the effect it times
# (anim/CastAnim.FIRE_*): the contact keyframe of the bat swing is at 0.40 s = tick 8 (firecast.FireCastRules.SWING_IMPACT_TICK, where the server tests the swing and
# launches the spell), the punches land at 0.10 s, the charge loops until the key is released. Run with --append-fire: only these clips are added, every other clip
# stays exactly as it is on disk. The bat is held in the RIGHT hand: the right arm leads the swing (a two-handed grip: the left arm follows).
# ----------------------------------------------------------------------------------------------------------------------------------
FIRE_CLIPS = {
    # MAGNA: the bat rests on the shoulder, the weight loads back, the body whips round (contact at 0.40 s), follow-through over the shoulder, settle
    "fire_bat_swing": clip(0.8, False, [
        (0.00, dict(body=(2, 20, 0), right_arm=(-150, 10, 30), left_arm=(-100, 0, -20), left_leg=(-6, 0, 0), right_leg=(6, 0, 0))),
        (0.20, dict(body=(0, 42, 0), right_arm=(-170, 25, 40), left_arm=(-120, 10, -26), left_leg=(-8, 0, 0), right_leg=(8, 0, 0))),
        (0.34, dict(body=(-2, 0, 0), right_arm=(-100, 0, 10), left_arm=(-95, -5, -12))),
        (0.40, dict(body=(-6, -48, 0), right_arm=(-85, -35, 2), left_arm=(-88, -20, -6), left_leg=(8, 0, 0), right_leg=(-8, 0, 0))),
        (0.55, dict(body=(-4, -58, 0), right_arm=(-110, -60, -10), left_arm=(-100, -40, -10))),
        (0.80, dict(body=REST, right_arm=REST, left_arm=REST, left_leg=REST, right_leg=REST)),
    ]),
    # MEREOLEONA: two quick straight punches, alternating; the contact is at 0.10 s
    "fire_punch_a": clip(0.4, False, [
        (0.00, dict(body=(0, 14, 0), right_arm=(-30, 0, 6), left_arm=(-60, 0, -10))),
        (0.10, dict(body=(-3, -22, 0), right_arm=(-92, -8, 4), left_arm=(-40, 0, -14))),
        (0.18, dict(body=(-3, -24, 0), right_arm=(-94, -8, 4), left_arm=(-40, 0, -14))),
        (0.40, dict(body=REST, right_arm=REST, left_arm=REST)),
    ]),
    "fire_punch_b": clip(0.4, False, [
        (0.00, dict(body=(0, -14, 0), left_arm=(-30, 0, -6), right_arm=(-60, 0, 10))),
        (0.10, dict(body=(-3, 22, 0), left_arm=(-92, 8, -4), right_arm=(-40, 0, 14))),
        (0.18, dict(body=(-3, 24, 0), left_arm=(-94, 8, -4), right_arm=(-40, 0, 14))),
        (0.40, dict(body=REST, right_arm=REST, left_arm=REST)),
    ]),
    # the finisher: the fist draws back, drives through with the whole body, holds while the flame leaves it
    "fire_punch_finisher": clip(0.9, False, [
        (0.00, dict(body=(2, 30, 0), right_arm=(-40, 20, 20), left_arm=(-70, 0, -20), left_leg=(-10, 0, 0), right_leg=(10, 0, 0))),
        (0.12, dict(body=(4, 44, 0), right_arm=(-20, 40, 28), left_arm=(-80, 0, -24), left_leg=(-12, 0, 0), right_leg=(12, 0, 0))),
        (0.20, dict(body=(-8, -30, 0), right_arm=(-96, -10, 2), left_arm=(-36, 0, -16), left_leg=(10, 0, 0), right_leg=(-10, 0, 0))),
        (0.50, dict(body=(-8, -32, 0), right_arm=(-98, -10, 2), left_arm=(-36, 0, -16), left_leg=(10, 0, 0), right_leg=(-10, 0, 0))),
        (0.90, dict(body=REST, right_arm=REST, left_arm=REST, left_leg=REST, right_leg=REST)),
    ]),
    # LEOPOLD: both hands wind a spiral in front of the chest (loops while the key is held), then the release drives it forward
    "fire_charge": clip(1.2, True, [
        (0.00, dict(body=((4, 0, 0), (0, -0.4, 0)), left_arm=(-72, 18, -22), right_arm=(-72, -18, 22), left_leg=(-8, 0, 0), right_leg=(8, 0, 0))),
        (0.30, dict(body=((5, 4, 0), (0, -0.6, 0)), left_arm=(-84, 24, -28), right_arm=(-64, -10, 18), left_leg=(-8, 0, 0), right_leg=(8, 0, 0))),
        (0.60, dict(body=((4, 0, 0), (0, -0.4, 0)), left_arm=(-72, 18, -22), right_arm=(-72, -18, 22), left_leg=(-8, 0, 0), right_leg=(8, 0, 0))),
        (0.90, dict(body=((5, -4, 0), (0, -0.6, 0)), left_arm=(-64, 10, -18), right_arm=(-84, -24, 28), left_leg=(-8, 0, 0), right_leg=(8, 0, 0))),
        (1.20, dict(body=((4, 0, 0), (0, -0.4, 0)), left_arm=(-72, 18, -22), right_arm=(-72, -18, 22), left_leg=(-8, 0, 0), right_leg=(8, 0, 0))),
    ]),
    "fire_charge_release": clip(0.8, False, [
        (0.00, dict(body=((6, 0, 0), (0, -0.6, 0)), left_arm=(-72, 18, -22), right_arm=(-72, -18, 22))),
        (0.08, dict(body=(-8, 0, 0), left_arm=(-96, 4, -6), right_arm=(-96, -4, 6))),
        (0.30, dict(body=(-8, 0, 0), left_arm=(-98, 4, -6), right_arm=(-98, -4, 6))),
        (0.50, dict(body=(2, 0, 0), left_arm=(-70, 0, -10), right_arm=(-70, 0, 10))),
        (0.80, dict(body=REST, left_arm=REST, right_arm=REST)),
    ]),
}


CLIPS.update(FIRE_CLIPS)


def append_fire():
    """Adds (or refreshes) only the fire_* clips in the existing file and leaves every other clip exactly as it is on disk."""
    path = os.path.normpath(OUT)
    with open(path) as f:
        data = json.load(f)
    data["animations"].update(FIRE_CLIPS)
    with open(path, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("appended", len(FIRE_CLIPS), "fire clips to", path)


def append_dance():
    """Adds (or refreshes) only the dance_* clips in the existing file and leaves every other clip exactly as it is on disk."""
    path = os.path.normpath(OUT)
    with open(path) as f:
        data = json.load(f)
    data["animations"].update(DANCE_CLIPS)
    with open(path, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("appended", len(DANCE_CLIPS), "dance clips to", path)

# ---- 3.71.0: the Saiyan power-up (saiyan.SaiyanFormEngine plays it when a form starts; 46 ticks = SaiyanLook.BURST_TICKS, the burst lands at tick 22-25 with the flash) ----
# Rest -> crouch with the fists drawn back -> the arms pull in and the whole body trembles harder -> a snap open (arms out, chest up) timed with the flash -> hold while the
# tremor dies away -> settle into a power stance. Every span is eased with smoothstep sub-keys every 0.05 s (the client interpolates linearly), the tremor is keyed in, and the first and
# last poses are close to rest, so the engine's fade in (3 ticks) and fade out (6 ticks) join it to the walking pose without a pop. Run with --append-saiyan: only this clip is added.
SAIYAN_BONES = ("body", "left_arm", "right_arm", "left_leg", "right_leg")
SAIYAN_STEP = 0.05


def _sp(body=((0, 0, 0), (0, 0, 0)), la=(0, 0, -5), ra=(0, 0, 5), ll=(0, 0, 0), rl=(0, 0, 0)):
    return {"body": (list(body[0]), list(body[1])), "left_arm": (list(la), [0, 0, 0]), "right_arm": (list(ra), [0, 0, 0]),
            "left_leg": (list(ll), [0, 0, 0]), "right_leg": (list(rl), [0, 0, 0])}


def _smooth(x):
    x = max(0.0, min(1.0, x))
    return x * x * (3 - 2 * x)


def _tremor(t):
    """Degrees of shake at time t: grows while the energy gathers, peaks at the burst, dies away."""
    if t < 0.35:
        return 0.0
    if t < 1.0:
        return 3.5 * _smooth((t - 0.35) / 0.65)
    if t < 1.25:
        return 3.5 + 1.5 * _smooth((t - 1.0) / 0.25)
    if t < 2.0:
        return 5.0 * (1.0 - _smooth((t - 1.25) / 0.75))
    return 0.0


def saiyan_charge():
    import math
    story = [
        (0.00, _sp()),
        (0.35, _sp(body=((12, 0, 0), (0, -1.6, 0)), la=(18, 0, -14), ra=(18, 0, 14), ll=(-9, 0, 0), rl=(9, 0, 0))),                    # the crouch, fists drawn back
        (0.70, _sp(body=((11, 0, 0), (0, -1.4, 0)), la=(-42, 20, -26), ra=(-42, -20, 26), ll=(-9, 0, 0), rl=(9, 0, 0))),               # the arms start to draw in
        (1.00, _sp(body=((10, 0, 0), (0, -1.2, 0)), la=(-78, 34, -40), ra=(-78, -34, 40), ll=(-9, 0, 0), rl=(9, 0, 0))),               # the flex: elbows out, fists to the chest
        (1.25, _sp(body=((-10, 0, 0), (0, 0.9, 0)), la=(-14, 0, -80), ra=(-14, 0, 80), ll=(-5, 0, 0), rl=(5, 0, 0))),                   # the snap open: chest up, arms thrown out, a little rise
        (1.65, _sp(body=((-7, 0, 0), (0, 0.6, 0)), la=(-10, 0, -66), ra=(-10, 0, 66), ll=(-4, 0, 0), rl=(4, 0, 0))),                    # the hold
        (2.30, _sp(body=((0, 0, 0), (0, 0, 0)), la=(2, 0, -16), ra=(2, 0, 16), ll=(0, 0, 0), rl=(0, 0, 0))),                            # settles into the power stance
    ]
    length = story[-1][0]
    keys = []
    steps = int(round(length / SAIYAN_STEP))
    for n in range(steps + 1):
        t = round(n * SAIYAN_STEP, 2)
        for (t0, p0), (t1, p1) in zip(story, story[1:]):
            if t0 <= t <= t1:
                k = _smooth((t - t0) / (t1 - t0))
                pose = {b: (_lerp3(p0[b][0], p1[b][0], k), _lerp3(p0[b][1], p1[b][1], k)) for b in SAIYAN_BONES}
                break
        a = _tremor(t)
        if a > 0:
            for i, b in enumerate(("left_arm", "right_arm", "body")):
                ph = i * 2.1
                rot = list(pose[b][0])
                rot[0] += a * 0.55 * math.sin(t * 44.0 + ph)
                rot[1] += a * 0.35 * math.sin(t * 38.0 + ph + 1.0)
                rot[2] += a * 0.55 * math.sin(t * 41.0 + ph + 2.0)
                pose[b] = (rot, pose[b][1])
        keys.append((t, pose))
    return clip(length, False, keys)


SAIYAN_CLIPS = {"saiyan_charge": saiyan_charge()}
CLIPS.update(SAIYAN_CLIPS)


def append_saiyan():
    """Adds (or refreshes) only the saiyan_* clips in the existing file and leaves every other clip exactly as it is on disk."""
    path = os.path.normpath(OUT)
    with open(path) as f:
        data = json.load(f)
    data["animations"].update(SAIYAN_CLIPS)
    with open(path, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("appended", len(SAIYAN_CLIPS), "saiyan clips to", path)


# ---- 5.25.0: the Djinn weapon acts, the Djinn magic and the Extreme Magic (relics.djinn.weapon.DjinnAnim picks the clip; DjinnWeaponActs and DjinnEngine play it) ----
# One-shots on the right (main) arm; every first and last pose is near rest so the 3-tick fade in and the 6-tick fade out join the walk pose without a pop.
def _story(story, step=0.05):
    keys = []
    length = story[-1][0]
    for n in range(int(round(length / step)) + 1):
        t = round(n * step, 2)
        for (t0, p0), (t1, p1) in zip(story, story[1:]):
            if t0 <= t <= t1:
                k = _smooth((t - t0) / (t1 - t0))
                keys.append((t, {b: (_lerp3(p0[b][0], p1[b][0], k), _lerp3(p0[b][1], p1[b][1], k)) for b in SAIYAN_BONES}))
                break
    return clip(length, False, keys)


def djinn_clips():
    z = (0, 0, 0)
    return {
        "djinn_thrust": _story([(0.00, _sp()), (0.20, _sp(body=((0, 14, 0), z), la=(10, 0, -12), ra=(-20, 0, 18), ll=(0, 0, 0), rl=(8, 0, 0))),
                                (0.38, _sp(body=((6, -18, 0), (0, -0.4, 0)), la=(-30, 0, -22), ra=(-92, -6, 2), ll=(-10, 0, 0), rl=(10, 0, 0))),
                                (0.70, _sp(body=((4, -10, 0), z), la=(-20, 0, -18), ra=(-86, -4, 2), ll=(-8, 0, 0), rl=(8, 0, 0))), (1.05, _sp())]),
        "djinn_slash": _story([(0.00, _sp()), (0.22, _sp(body=((-4, 18, 0), z), la=(0, 0, -20), ra=(-150, 0, 24), ll=(0, 0, 0), rl=(0, 0, 0))),
                               (0.40, _sp(body=((10, -26, 0), (0, -0.5, 0)), la=(-24, 0, -30), ra=(-46, -30, -10), ll=(-8, 0, 0), rl=(8, 0, 0))),
                               (0.75, _sp(body=((6, -14, 0), z), la=(-10, 0, -20), ra=(-30, -20, 0))), (1.10, _sp())]),
        "djinn_spin": _story([(0.00, _sp()), (0.15, _sp(body=((8, 0, 0), (0, -0.8, 0)), la=(0, 0, -60), ra=(0, 0, 60))),
                              (0.45, _sp(body=((6, 180, 0), z), la=(-10, 0, -80), ra=(-10, 0, 80))), (0.75, _sp(body=((4, 360, 0), z), la=(-10, 0, -70), ra=(-10, 0, 70))),
                              (1.05, _sp())]),
        "djinn_slam": _story([(0.00, _sp()), (0.30, _sp(body=((-8, 0, 0), (0, 0.6, 0)), la=(-160, 0, -10), ra=(-160, 0, 10))),
                              (0.46, _sp(body=((18, 0, 0), (0, -1.4, 0)), la=(-40, 0, -8), ra=(-40, 0, 8), ll=(-10, 0, 0), rl=(10, 0, 0))),
                              (0.85, _sp(body=((14, 0, 0), (0, -1.2, 0)), la=(-34, 0, -8), ra=(-34, 0, 8), ll=(-10, 0, 0), rl=(10, 0, 0))), (1.25, _sp())]),
        "djinn_raise": _story([(0.00, _sp()), (0.30, _sp(body=((-6, 0, 0), z), la=(-30, 0, -24), ra=(-150, 0, 12))),
                               (0.65, _sp(body=((-8, 0, 0), (0, 0.4, 0)), la=(-40, 0, -34), ra=(-168, 0, 8))), (0.95, _sp(body=((6, 0, 0), z), la=(-20, 0, -16), ra=(-74, 0, 4))),
                               (1.25, _sp())]),
        "djinn_dash": _story([(0.00, _sp()), (0.18, _sp(body=((26, 0, 0), (0, -1.0, 0)), la=(30, 0, -20), ra=(30, 0, 20), ll=(-18, 0, 0), rl=(20, 0, 0))),
                              (0.55, _sp(body=((30, 0, 0), (0, -1.2, 0)), la=(40, 0, -24), ra=(40, 0, 24), ll=(-22, 0, 0), rl=(24, 0, 0))), (0.90, _sp())]),
        "djinn_extreme_charge": _story([(0.00, _sp()), (0.50, _sp(body=((-4, 0, 0), (0, 0.5, 0)), la=(-120, 0, -30), ra=(-120, 0, 30))),
                                        (1.20, _sp(body=((-10, 0, 0), (0, 1.0, 0)), la=(-168, 0, -14), ra=(-168, 0, 14))), (2.00, _sp(body=((-12, 0, 0), (0, 1.2, 0)), la=(-172, 0, -10), ra=(-172, 0, 10)))]),
        "djinn_extreme_release": _story([(0.00, _sp(body=((-12, 0, 0), (0, 1.2, 0)), la=(-172, 0, -10), ra=(-172, 0, 10))),
                                         (0.25, _sp(body=((22, 0, 0), (0, -1.4, 0)), la=(-70, 0, -12), ra=(-70, 0, 12), ll=(-10, 0, 0), rl=(10, 0, 0))),
                                         (0.80, _sp(body=((14, 0, 0), (0, -1.0, 0)), la=(-60, 0, -16), ra=(-60, 0, 16))), (1.30, _sp())]),
    }


DJINN_CLIPS = djinn_clips()
CLIPS.update(DJINN_CLIPS)


def append_djinn():
    path = os.path.normpath(OUT)
    with open(path) as f:
        data = json.load(f)
    data["animations"].update(DJINN_CLIPS)
    with open(path, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("appended", len(DJINN_CLIPS), "djinn clips to", path)


# ---- One For All body moves (python tools/gen_cast_animations.py --append-ofa). Rotations in degrees: arm x -90 = straight ahead, left arm z - / right arm z + = out to the side, leg x - = kick forward, head x + = nod. ----
def _ofa(*keys):
    """keys = (time, {bone: (x, y, z)}); a bone left out of a key is at rest there. Every clip starts and ends near rest by the engine's fades."""
    used = sorted({b for _, p in keys for b in p})
    return {"loop": False, "animation_length": keys[-1][0],
            "bones": {b: {"rotation": {"%.2f" % t: list(p.get(b, (0, 0, 0))) for t, p in keys}} for b in used}}


def _strike(back, hit, hold=0.35, length=0.55):
    return _ofa((0.0, back), (0.10, back), (0.18, hit), (hold, hit), (length, {}))


OFA_CLIPS = {
    "ofa_punch": _strike({"right_arm": (25, 30, 15), "left_arm": (-70, -20, 0), "left_leg": (-20, 0, 0), "right_leg": (20, 0, 0)},
                         {"right_arm": (-92, -8, 0), "left_arm": (35, 0, -20), "left_leg": (-30, 0, 0), "right_leg": (28, 0, 0)}),
    "ofa_kick": _strike({"right_leg": (40, 0, 0), "left_arm": (-20, 0, -40), "right_arm": (-20, 0, 40)},
                        {"right_leg": (-100, 0, 0), "left_arm": (-50, 0, -55), "right_arm": (35, 0, 45)}),
    "ofa_uppercut": _strike({"right_arm": (30, 0, 10), "left_arm": (-60, -20, 0), "left_leg": (-35, 0, 0), "right_leg": (30, 0, 0)},
                            {"right_arm": (-170, -10, 0), "left_arm": (20, 0, -20), "left_leg": (-10, 0, 0), "right_leg": (10, 0, 0)}),
    "ofa_headbutt": _strike({"head": (-35, 0, 0), "left_arm": (-20, 0, -25), "right_arm": (-20, 0, 25)},
                            {"head": (50, 0, 0), "left_arm": (45, 0, -30), "right_arm": (45, 0, 30), "right_leg": (30, 0, 0), "left_leg": (-20, 0, 0)}),
    # the finger flick: the arm goes out level and cocks the finger, then snaps and recoils up
    "ofa_flick": _ofa((0.0, {"right_arm": (-90, -10, 0), "left_arm": (-55, 45, 0)}), (0.20, {"right_arm": (-92, -10, 0), "left_arm": (-60, 45, 0)}),
                      (0.25, {"right_arm": (-125, 5, 20), "left_arm": (-40, 30, 0)}), (0.45, {"right_arm": (-100, -5, 5), "left_arm": (-50, 40, 0)}), (0.65, {})),
    "ofa_axe": _ofa((0.0, {"right_leg": (-145, 0, 0), "left_arm": (-150, 0, -25), "right_arm": (-150, 0, 25)}), (0.15, {"right_leg": (-150, 0, 0), "left_arm": (-160, 0, -25), "right_arm": (-160, 0, 25)}),
                    (0.28, {"right_leg": (-20, 0, 0), "left_arm": (30, 0, -35), "right_arm": (30, 0, 35)}), (0.55, {"right_leg": (-10, 0, 0)}), (0.70, {})),
    "ofa_spin": _ofa((0.0, {"left_arm": (-30, 0, -60), "right_arm": (-30, 0, 60)}), (0.12, {"right_leg": (-95, 40, 30), "left_arm": (0, 0, -95), "right_arm": (0, 0, 95)}),
                     (0.28, {"right_leg": (-30, 0, 95), "left_arm": (0, 0, -95), "right_arm": (0, 0, 95)}), (0.42, {"right_leg": (60, -30, 40), "left_arm": (-20, 0, -70), "right_arm": (-20, 0, 70)}), (0.60, {})),
    "ofa_whip": _strike({"right_arm": (-150, 0, 40), "left_arm": (-20, 0, -15)}, {"right_arm": (-85, -15, 0), "left_arm": (20, 0, -25), "left_leg": (-22, 0, 0), "right_leg": (20, 0, 0)}, 0.45, 0.65),
    "ofa_lash": _strike({"left_arm": (-160, 0, -45), "right_arm": (-160, 0, 45)}, {"left_arm": (-70, 20, 0), "right_arm": (-70, -20, 0), "left_leg": (-28, 0, 0), "right_leg": (26, 0, 0)}, 0.45, 0.70),
    "ofa_hold": _ofa((0.0, {}), (0.15, {"left_arm": (-85, 15, 0), "right_arm": (-95, -15, 0), "left_leg": (-25, 0, -8), "right_leg": (22, 0, 8)}),
                     (0.90, {"left_arm": (-78, 15, 0), "right_arm": (-88, -15, 0), "left_leg": (-25, 0, -8), "right_leg": (22, 0, 8)}), (1.10, {})),
    "ofa_smoke": _strike({"left_arm": (-90, 45, 0), "right_arm": (-90, -45, 0)}, {"left_arm": (-30, 0, -75), "right_arm": (-30, 0, 75)}, 0.45, 0.65),
    "ofa_smoke_big": _ofa((0.0, {"left_arm": (-100, 55, 0), "right_arm": (-100, -55, 0)}), (0.30, {"left_arm": (-95, 60, 0), "right_arm": (-95, -60, 0), "head": (20, 0, 0)}),
                          (0.42, {"left_arm": (0, 0, -125), "right_arm": (0, 0, 125), "head": (-20, 0, 0), "left_leg": (0, 0, -14), "right_leg": (0, 0, 14)}),
                          (0.75, {"left_arm": (0, 0, -115), "right_arm": (0, 0, 115), "left_leg": (0, 0, -14), "right_leg": (0, 0, 14)}), (1.00, {})),
    "ofa_load": _ofa((0.0, {}), (0.20, {"left_arm": (15, 0, -28), "right_arm": (15, 0, 28), "left_leg": (-15, 0, -12), "right_leg": (15, 0, 12), "head": (15, 0, 0)}),
                     (0.60, {"left_arm": (10, 0, -32), "right_arm": (10, 0, 32), "left_leg": (-15, 0, -12), "right_leg": (15, 0, 12), "head": (15, 0, 0)}), (0.80, {})),
    "ofa_burst": _strike({"left_leg": (-45, 0, 0), "right_leg": (40, 0, 0)}, {"left_arm": (55, 0, -18), "right_arm": (55, 0, 18), "left_leg": (35, 0, 0), "right_leg": (-35, 0, 0)}, 0.50, 0.70),
    "ofa_gear": _strike({"left_arm": (-55, 30, 0), "right_arm": (-55, -30, 0)}, {"left_arm": (-55, 30, 0), "right_arm": (25, 0, 20), "head": (10, 0, 0)}),
    "ofa_catch": _strike({"right_arm": (-30, 0, 30)}, {"right_arm": (-90, 10, 35), "left_arm": (-90, -10, -35)}, 0.55, 0.75),
    "ofa_point": _strike({"right_arm": (-30, 0, 15)}, {"right_arm": (-95, -5, 0), "left_arm": (10, 0, -15)}, 0.40, 0.60),
    "ofa_feint": _strike({"left_arm": (-40, 0, -30), "right_arm": (-40, 0, 30)}, {"left_arm": (40, 0, -35), "right_arm": (-70, -30, 0), "left_leg": (-40, 0, 0), "right_leg": (35, 0, 0)}, 0.45, 0.65),
    "ofa_dash": _strike({"right_arm": (-40, 0, 0)}, {"right_arm": (-175, 0, 0), "left_arm": (25, 0, -10), "left_leg": (20, 0, 0), "right_leg": (12, 0, 0)}, 0.55, 0.75),
}


def append_ofa():
    """Adds (or refreshes) only the ofa_* clips; every other clip stays exactly as it is on disk."""
    path = os.path.normpath(OUT)
    with open(path) as f:
        data = json.load(f)
    data["animations"].update(OFA_CLIPS)
    with open(path, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("appended", len(OFA_CLIPS), "One For All clips to", path)


# ---- Half-Cold Half-Hot (python tools/gen_cast_animations.py --append-hchh). Right arm is ice, left arm is fire. ----
HCHH_CLIPS = {
    # crouch, stamp the right foot, then ride low on the ice with the arms out
    "hchh_path": clip(1.3, False, [(0.00, pose()), (0.15, pose(body=((10, 0, 0), (0, -3, 0)), right_leg=(-65, 0, 0), left_leg=(15, 0, 0), right_arm=(-35, 0, 30), left_arm=(-35, 0, -30))),
        (0.28, pose(body=((28, 0, 0), (0, -5, 0)), right_leg=(-30, 0, 0), left_leg=(35, 0, 0), right_arm=(40, 0, 60), left_arm=(20, 0, -70), head=(-15, 0, 0))),
        (1.00, pose(body=((28, 0, 0), (0, -5, 0)), right_leg=(-30, 0, 0), left_leg=(35, 0, 0), right_arm=(45, 0, 70), left_arm=(25, 0, -75), head=(-15, 0, 0))), (1.30, pose(body=(REST, REST)))]),
    # drop to a knee, hand to the ground, then heave the wall up overhead
    "hchh_wall": clip(1.0, False, [(0.00, pose()), (0.18, pose(body=((35, 0, 0), (0, -6, 0)), right_arm=(-25, 0, 10), left_arm=(30, 0, -35), right_leg=(-75, 0, 0), left_leg=(40, 0, 0), head=(-25, 0, 0))),
        (0.40, pose(body=((-12, 0, 0), (0, 2, 0)), right_arm=(-172, 0, 12), left_arm=(30, 0, -40), right_leg=(12, 0, 0), left_leg=(-18, 0, 0), head=(-20, 0, 0))),
        (0.70, pose(body=((-12, 0, 0), (0, 2, 0)), right_arm=(-172, 0, 12), left_arm=(30, 0, -40), right_leg=(12, 0, 0), left_leg=(-18, 0, 0), head=(-20, 0, 0))), (1.00, pose(body=(REST, REST)))]),
    "hchh_grip": _strike({"right_arm": (-40, 0, 25)}, {"right_arm": (-90, -5, 0), "left_arm": (15, 0, -20), "left_leg": (-25, 0, 0), "right_leg": (22, 0, 0)}, 0.55, 0.75),
    "hchh_stream": _ofa((0.0, {"left_arm": (-30, 0, -20)}), (0.15, {"left_arm": (-92, 8, 0), "right_arm": (15, 0, 25), "left_leg": (-22, 0, -6), "right_leg": (20, 0, 6)}),
                        (1.40, {"left_arm": (-92, 8, 0), "right_arm": (15, 0, 25), "left_leg": (-22, 0, -6), "right_leg": (20, 0, 6)}), (1.60, {})),
    # dash: thrown forward flat, the left hand and both feet firing behind
    "hchh_jet": clip(0.8, False, [(0.00, pose(body=((15, 0, 0), (0, -3, 0)), left_arm=(-60, 0, -15), right_leg=(-25, 0, 0), left_leg=(20, 0, 0))),
        (0.12, pose(body=((50, 0, 0), (0, -1, 0)), left_arm=(75, 0, -25), right_arm=(-100, 0, 8), right_leg=(35, 0, 0), left_leg=(55, 0, 0), head=(-40, 0, 0))),
        (0.55, pose(body=((50, 0, 0), (0, -1, 0)), left_arm=(75, 0, -25), right_arm=(-100, 0, 8), right_leg=(35, 0, 0), left_leg=(55, 0, 0), head=(-40, 0, 0))), (0.80, pose(body=(REST, REST)))]),
    # launch: coil deep, then push off with the flames: arms driven down, chest up, one knee tucked
    "hchh_launch": clip(1.5, False, [(0.00, pose(body=((30, 0, 0), (0, -7, 0)), left_arm=(-55, 0, -20), right_arm=(-55, 0, 20), right_leg=(-60, 0, 0), left_leg=(30, 0, 0))),
        (0.14, pose(body=((-10, 0, 0), (0, 3, 0)), left_arm=(12, 0, -40), right_arm=(12, 0, 40), right_leg=(-60, 0, 0), left_leg=(25, 0, 0), head=(-20, 0, 0))),
        (1.10, pose(body=((-6, 0, 0), (0, 2, 0)), left_arm=(18, 0, -55), right_arm=(10, 0, 50), right_leg=(-45, 0, 0), left_leg=(18, 0, 0), head=(-10, 0, 0))), (1.50, pose(body=(REST, REST)))]),
    "hchh_warm": _ofa((0.0, {}), (0.20, {"left_arm": (-55, 45, 0), "right_arm": (-55, -45, 0), "head": (20, 0, 0)}), (0.75, {"left_arm": (-55, 45, 0), "right_arm": (-55, -45, 0), "head": (20, 0, 0)}), (0.95, {})),
}


def append_hchh():
    """Adds (or refreshes) only the hchh_* clips."""
    path = os.path.normpath(OUT)
    with open(path) as f:
        data = json.load(f)
    data["animations"].update(HCHH_CLIPS)
    with open(path, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("appended", len(HCHH_CLIPS), "Half-Cold Half-Hot clips to", path)


def main():
    if "--append-hchh" in sys.argv:
        append_hchh()
        return
    if "--append-ofa" in sys.argv:
        append_ofa()
        return
    if "--append-dance" in sys.argv:
        append_dance()
        return
    if "--append-fire" in sys.argv:
        append_fire()
        return
    if "--append-djinn" in sys.argv:
        append_djinn()
        return
    if "--append-saiyan" in sys.argv:
        append_saiyan()
        return
    data = {"format_version": "1.8.0", "animations": CLIPS}
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", newline="\n") as f:
        json.dump(data, f, indent=1)
        f.write("\n")
    print("wrote", os.path.normpath(OUT), len(CLIPS), "clips")


if __name__ == "__main__":
    main()
