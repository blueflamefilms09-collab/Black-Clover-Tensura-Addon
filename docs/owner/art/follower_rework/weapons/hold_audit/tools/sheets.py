"""The contact sheets of REPORT.md (flagged weapons only, at most 12 each): python -B sheets.py [first letters of a sheet name ...]"""
import os, sys
import numpy as np
import render as R
D, OUT = R.D, os.path.join(R.HERE, "..", "renders")
f = lambda x: ("%.2f" % x)


def along(i):
    """Blocks between the hand and the spot the NORMAL model is held at. A dark Djinn model is built on the normal one's coordinates; its own handle finder answers with the ornament under the pommel."""
    b = i[:-5]
    if not i.endswith("_dark"): return D[i]["tp_right"].get("along_off") or 0
    if b == "djinn_weapon_seere": return 0.0                       # the normal Seere is itself held by its tail (sheet d2), the dark one sits on the real handle
    y, z = (R.au.load(R.FILES[k][2])["body"][..., 1] for k in (i, b)); return float((y.min() + D[i]["grip"][0] * np.ptp(y) - z.min() - D[b]["grip"][0] * np.ptp(z)) * D[i]["length"] / np.ptp(y))


OFF = {i: along(i) for i, r in D.items() if r["kind"] == "godb"}


def up(i):
    t = D[i]["tp_right"]; a = OFF[i]
    if t["gap"] > .3: return "hand is EMPTY: nearest part of the weapon %s blocks away" % f(t["gap"])
    w = "held %s blocks too %s, " % (f(abs(a)), "far up, toward the blade or head" if a > 0 else "far down") if abs(a) > .1 else ""
    return w + "whole weapon %s blocks off its place" % f(t["grip_miss"])


def curve(i):
    r = D[i]
    if "bokken" in i: return "round, no edge; curves slightly to the front (%.1f %%)" % r["bow_pct"]
    return "edge toward the holder" + (", and curves toward the front" if r["bow_pct"] < 0 else "") if r["thick_side"] < -.05 else "edge forward, but the blade curves toward its edge (%.1f %%)" % r["bow_pct"]


UP = sorted((i for i, r in D.items() if r["kind"] == "godb"), key=lambda i: -max(D[i]["tp_right"]["gap"] * 9 if D[i]["tp_right"]["gap"] > .3 else 0, abs(OFF[i])))
KAT = sorted(i for i, r in D.items() if r.get("bow_pct") is not None and r["bow_pct"] < -.8 and (r["class"] == "katana" or i in ("wavebreaker", "hellblaze_the_demon_sin", "legendary_sword__wind_king_katana")))
S = {"a%d_upgraded_look" % (n + 1): [(i, up(i)) for i in UP[n * 12:n * 12 + 12]] for n in range(4)}
S["b1_katanas"] = [(i, curve(i)) for i in KAT[:12]]
S["b2_katanas_and_edges"] = [(i, curve(i)) for i in KAT[12:]] + [("time_bender_dadao", "edge toward the holder, thick back in front"), ("krakeblade", "edge toward the holder, spiked back in front"), ("black_gunblade_of_envy", "edge toward the holder, barrel in front")]
S["c_bows"] = [("veilbow", "BACKWARDS: string on the far side"), ("veilbow_pull3", "BACKWARDS, drawn"), ("nightfalls_reach", "modelled a quarter turn round: string beside the hand"), ("legendary_bow__sagittarius", "at rest: right (for comparison)"), ("legendary_bow__sagittarius_pull1", "drawn: jumps 0.21 blocks off the hand (all 8 bow forms do)"), ("legendary_bow_curse_pull1", "drawn: jumps 0.21 blocks off the hand")]
S["d1_misses_the_grip"] = [("djinn_weapon_dantalion", "shaft 0.32 blocks above the hand"), ("djinn_weapon_camio", "shaft 0.07 blocks below the hand"), ("staff_of_moonlight", "shaft below the hand, the ribbon is in it"), ("djinn_weapon_zagan", "shaft below the hand, the leaves are in it"),
    ("vassal_sewing_set", "hand on the scissors, spool above it"), ("vassal_sewing_set__silk_thread_set", "hand on the scissors, 0.17 blocks off"), ("vassal_sewing_set__ariadnes_thread", "hand on the scissors, 0.22 blocks off"), ("vassal_instrument__guitar", "hand on the loose cable, 0.34 blocks behind the guitar"),
    ("vassal_fan", "hand on the charm cord, 0.11 blocks behind the handle"), ("dragon_force_twin_fangs", "hand between the fangs, 0.15 blocks behind the grips"), ("lokis_scepter", "lies sideways: its item file has no hold values")]
S["d2_misses_the_grip"] = [("djinn_weapon_seere", "held by the tail ribbon, about 0.7 blocks below the real handle"), ("black_sword_greed_shield", "points forward like a sword and cuts through the hand, not worn like a shield"), ("twin_hook_swords", "hand on the rear spike, the green grip is in front of it"), ("twin_hook_swords_left", "hand on the rear spike, the green grip is in front of it"),
    ("bastion_aegis", "first person: NOTHING on screen while lowered (all 22 shields)"), ("hylian_hero_shield", "first person: NOTHING on screen while lowered (all 22 shields)")]
S["e_clips_or_size"] = [("valkyrie_drill_lance", "cone swallows arm, body and part of the head (2.0 px in)"), ("fortune_die", "0.6-block cube through arm and body (2.0 px)"), ("aurora_lantern", "through the body (1.3 px), lies on its side"), ("djinn_weapon_buer", "through body (1.0 px) and legs (1.9 px)"), ("djinn_weapon_agares", "thorns through body and legs (1.2 px)"), ("djinn_weapon_focalor", "thorns through body (1.0 px) and legs (1.2 px)"),
    ("vassal_chain__drowsy_chain", "chain end 4.7 px under the ground"), ("djinn_weapon_belial_scythe", "blade 4.0 px under the ground"), ("cantors_cinderstaff", "staff only 0.79 blocks long (staffs: 2.0-2.6)"), ("zephyrs_sigh", "spear only 0.98 blocks long (spears: 2.8-3.6)"), ("demon_slayer_sword", "greatsword only 1.09 blocks long (2.2-3.0)"), ("cairnbreaker_maul", "two-handed maul only 0.98 blocks long")]
HELD = ["the_dragons_truth", "devil_contract", "grimoire_chain", "written_consent", "zogratis_hourglass", "mana_core", "recovery_salve", "spirit_charm", "shroud_of_margins", "communication_magic_device", "vassal_book", "vassal_book__animal_needle_book"]
S["f_left_hand_items"] = [(i, "LEFT hand: %s blocks off its place, gap %s" % (f(D[i]["tp_left"]["grip_miss"]), f(D[i]["tp_left"]["gap"]))) for i in HELD]
S["g_floats_round_the_hand"] = [(i, "vehicle round the fist, nothing to hold") for i in D if i.startswith("vassal_carriage")]
if __name__ == "__main__":
    for n, it in S.items():
        if len(sys.argv) > 1 and not n.startswith(tuple(sys.argv[1:])): continue
        R.sheet(os.path.join(OUT, n + ".png"), n.replace("_", " "), [i + "=" + t for i, t in it], "mesh" if n[0] == "b" else "left" if n[0] == "f" else "", 3 if n[0] == "b" else 2)
