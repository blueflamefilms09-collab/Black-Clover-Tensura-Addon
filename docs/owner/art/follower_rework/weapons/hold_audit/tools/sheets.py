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
S["b3_edges_and_pairs"] = [("frostfang", "axe blade toward the holder, spikes in front"), ("permafrost_sabre", "curves toward the front (-2.4 %)"), ("black_gunblade_of_envy_coil", "edge toward the holder, barrel in front"),
    ("twin_hook_swords_left", "left half: hook toward the holder"), ("whirling_blades_left", "left half: curves toward the front"), ("twin_swords_of_deflection", "right half (for comparison)"), ("twin_swords_of_deflection_left", "left half: hook toward the holder")]
S["b3_edges_and_pairs"] += [("vassal_projectile__hatchet", "axe blade toward the holder, back spike in front"), ("east_blue_cutlass", "curves toward the front (-1.9 %)"), ("giant_jawblade", "owner question: big teeth toward the holder, small ones in front")]
S["c1_bows"] = [("veilbow", "BACKWARDS: string on the far side"), ("veilbow_pull1", "BACKWARDS, draw step 1"), ("veilbow_pull2", "BACKWARDS, draw step 2"), ("veilbow_pull3", "BACKWARDS, full draw"), ("nightfalls_reach", "modelled a quarter turn round: string beside the hand"), ("legendary_bow__sagittarius", "at rest: right (for comparison)")]
DRAWN = ["arashs_stella_bow", "divine_mercy", "embrasure", "legendary_bow", "silver_eagles_galewing_bow", "spirit_of_boreas", "starforged_aeon_bow", "the_dragons_spirit", "the_reaver", "thornmothers_briar_bow"]
S["c2_bows_drawn"] = [(i + "_pull3", "full draw: bow grip %s blocks in front of the fist (at rest %s)" % (f(D[i + "_pull3"]["tp_right"]["riser_off"]), f(D[i]["tp_right"]["riser_off"]))) for i in DRAWN]
FORMS = sorted(i for i, r in D.items() if i.startswith("legendary_bow_") and "_pull" not in i)
S["c3_bow_forms_drawn"] = [(i + "_pull1", "draw step 1: grip point 0.21 off, bow grip %s from the fist (- = behind)" % f(D[i + "_pull1"]["tp_right"]["riser_off"])) for i in FORMS]
REST = sorted((i for i, r in D.items() if r["class"] == "bow" and r["kind"] != "godb" and "_pull" not in i and i != "veilbow" and r["tp_right"].get("riser_off", 0) >= .07), key=lambda i: -D[i]["tp_right"]["riser_off"])
S["c4_bows_at_rest"] = [(i, "at rest: bow grip %s blocks in front of the fist" % f(D[i]["tp_right"]["riser_off"])) for i in REST]
LOADED = sorted(i for i, r in D.items() if r["class"] == "crossbow" and i.endswith("_charged"))
S["c5_crossbows"] = [(i, "loaded (arm raised): points UP, not at the target") for i in LOADED] + [(i, "unloaded: limbs and string on the far side, back to front") for i in ("dawnpiercer_crossbow", "hyperborean_crossbow", "warlute")]
S["d1_misses_the_grip"] = [("djinn_weapon_dantalion", "shaft 0.32 blocks above the hand"), ("djinn_weapon_camio", "shaft 0.07 blocks below the hand"), ("staff_of_moonlight", "shaft below the hand, the ribbon is in it"), ("djinn_weapon_zagan", "shaft below the hand, the leaves are in it"),
    ("vassal_sewing_set", "hand on the scissors, spool above it"), ("vassal_sewing_set__silk_thread_set", "hand on the scissors, 0.17 blocks off"), ("vassal_sewing_set__ariadnes_thread", "hand on the scissors, 0.22 blocks off"), ("vassal_instrument__guitar", "hand on the loose cable, 0.34 blocks behind the guitar"),
    ("vassal_fan", "hand on the charm cord, 0.11 blocks behind the handle"), ("dragon_force_twin_fangs", "hand between the fangs, 0.15 blocks behind the grips"), ("lokis_scepter", "lies sideways: its item file has no hold values")]
S["d2_misses_the_grip"] = [("djinn_weapon_seere", "held by the tail ribbon, about 0.7 blocks below the real handle"), ("black_sword_greed_shield", "points forward like a sword and cuts through the hand, not worn like a shield"), ("twin_hook_swords", "hand on the rear spike, the green grip is in front of it"), ("twin_hook_swords_left", "hand on the rear spike, the green grip is in front of it"),
    ("fairy_heart_gauntlets", "a PAIR held like a sword: hand in the empty space between the gloves"), ("fairy_glitter_gauntlets", "a PAIR held like a sword: hand in the empty space between the gloves"), ("emberwake_staff", "held at the bare butt, wrapped grip 0.34 to 0.55 in front"), ("starless_orrery", "held at the bare butt, wrapped grip 0.35 to 0.58 in front"),
    ("vassal_scythe", "fist round the rear ornament, wrapped grip starts 0.17 in front"), ("overprotective_halberd", "held at the bare butt, 0.20 from the end of 3.12"), ("aurora_tonic_tray", "fist inside the flask, tray stands on edge"), ("wisp_lantern", "fist inside the cage, carrying ring 0.27 away")]
S["d3_misses_the_grip"] = [("vassal_instrument", "hand in the violin's body, neck starts 0.34 in front"), ("vassal_instrument__humming_fairy_lyre", "hand at the pot-shaped body, 0.06 outside it"), ("vassal_instrument__instrument_zero", "fist inside the hoop and strings, neck 0.59 in front"), ("vassal_sewing_set__spider_wire_set", "hand 0.04 below the thimble end, spool 0.12 above"),
    ("sword_crystal", "hand on the blade, short red grip 0.11 behind"), ("the_dagger_of_many_daggers", "hand on the pommel ring, grip 0.03 to 0.19 in front"), ("bottle_blade", "hand on the bottom of the bottle, neck 0.22 in front"), ("caesars_gladius", "hand on the pommel, grip 0.05 to 0.20 in front"),
    ("twin_swords_of_deflection", "hand on the pommel, grip 0.02 to 0.23 in front"), ("twin_swords_of_deflection_left", "hand on the pommel, grip 0.02 to 0.23 in front"), ("weapon_of_resurgence", "hand behind the pommel, grip 0.08 to 0.30 in front"), ("kusanagi_the_grass_cutter", "hand on the pommel gem, grip 0.04 to 0.30 in front")]
S["d4_misses_the_grip"] = [("legendary_sword__meteor_sword", "hand on the pommel, grip 0.05 to 0.22 in front"), ("legendary_sword__assassin_sword", "hand on the pommel gem, grip 0.05 to 0.25 in front"), ("legendary_sword__flash_sword", "hand at the pommel, grip 0.01 to 0.21 in front"), ("legendary_sword__phoenix_sword", "hand at the pommel, grip 0.01 to 0.21 in front"),
    ("djinn_weapon_belial_scythe_dark", "NO 3D MODEL: the flat icon, turned twice, 0.21 beside the hand")]
BODY = ["valkyrie_drill_lance", "fortune_die", "recovery_salve", "aurora_lantern", "djinn_weapon_agares", "djinn_weapon_focalor", "communication_magic_device", "the_dragons_truth", "djinn_weapon_buer", "mana_method_rune_stone", "shroud_of_margins", "spirit_charm", "written_consent"]
through = lambda i: (i, "goes %s px into the body, %s px into the legs" % (D[i]["tp_right"]["torso"], D[i]["tp_right"]["legs"]))
S["e_clips_or_size"] = [through(i) for i in BODY[:12]]
S["e2_body_and_ground"] = [through(BODY[12])] + [(i, "end %.1f px under the ground" % -D[i]["tp_right"]["ground"]) for i in ("djinn_weapon_belial_scythe", "djinn_weapon_shax_dark", "djinn_weapon_vassago", "vassal_chain", "vassal_chain__drowsy_chain", "vassal_chain__hydra_chain", "vassal_chain__idle_chain", "vassal_chain__long_afternoon", "vassal_chain__orochi_chain", "vassal_scythe__demon_dragon_scythe", "vassal_scythe__scythe_zero")]
SHORT = ["cantors_cinderstaff", "zephyrs_sigh", "seraph_wing_halberd", "cairnbreaker_maul", "death_gaze", "elders_spear", "sunbrand", "dark_master_staff", "brokenbond"]
LONG = ["djinn_weapon_" + n for n in "alloces amdusias barbatos decarabia glasya_labolas gusion haagenti marchosias murmur shax sitri valefor vepar zepar".split()] + ["primordial_hearth_blade", "shishou_form_daggers", "spell_forged_rapier"]
SIZE = [(i, "%.2f long, class %s to %s" % (D[i]["length"], *D[i]["range"])) for i in SHORT + LONG if i != "djinn_weapon_barbatos"]
S["e3_size"], S["e4_size"], S["e5_size"] = SIZE[:12], SIZE[12:24], SIZE[24:]
HELD = ["the_dragons_truth", "devil_contract", "grimoire_chain", "written_consent", "zogratis_hourglass", "mana_core", "recovery_salve", "spirit_charm", "shroud_of_margins", "communication_magic_device", "vassal_book", "vassal_book__animal_needle_book",
    "anti_bird_charm", "bond_thread", "book_of_mispells", "chronicle_sigil", "circlet_of_quickened_thought", "fortune_die", "mana_method_rune_stone", "vassal_book__library_tome", "vassal_book__pipe_book", "vassal_book__revised_edition", "viola_of_moonlit_spirits"]
S["f_left_hand_items"] = [(i, "LEFT hand: %s blocks off its place, gap %s" % (f(D[i]["tp_left"]["grip_miss"]), f(D[i]["tp_left"]["gap"]))) for i in HELD[:12]]
S["f2_left_hand_items"] = [(i, "LEFT hand: %s blocks off its place, gap %s" % (f(D[i]["tp_left"]["grip_miss"]), f(D[i]["tp_left"]["gap"]))) for i in HELD[12:]]
S["g_floats_round_the_hand"] = [(i, "vehicle round the fist, nothing to hold") for i in D if i.startswith("vassal_carriage")]
SH = sorted(i for i, r in D.items() if "own" in r)
note = lambda i: "shows %.1f %%; with height %d and push -10: %.0f %%; raised %.0f %%" % (100 * D[i]["fp_right"]["cover"], D[i]["own"]["y"][0], 100 * D[i]["own"]["cover"][0], 100 * D[i]["fp_right"]["cover_raised"])
S["h1_shields_first_person"], S["h2_shields_first_person"] = [(i, note(i)) for i in SH[:12]], [(i, note(i)) for i in SH[12:]]
assert max(map(len, S.values())) <= 12
if __name__ == "__main__":
    for n, it in S.items():
        if len(sys.argv) > 1 and not n.startswith(tuple(sys.argv[1:])): continue
        R.sheet(os.path.join(OUT, n + ".png"), n.replace("_", " "), [i + "=" + t for i, t in it], "mesh" if n[0] == "b" else "shield" if n[0] == "h" else "left" if n[0] == "f" else "", 3 if n[0] == "b" else 2)
