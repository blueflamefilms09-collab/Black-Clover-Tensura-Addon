"""Tidecaller v8 grids: one colour family per piece (navy robe in 3 close tones, gold trim ramp, teal only for the fins/ribbon/accents), open skirt halves with a gap, hat repainted consistently.
Overrides the v6/v7 grids of the same names. One grid per face, drawn row by row."""
import sys, importlib
_m = sys.modules.get('__main__')
C = _m if hasattr(_m, 'HAND') else importlib.import_module('gacha_characters')
importlib.import_module('gacha_hand_tide4'); importlib.import_module('gacha_hand_tide5')
C.LEGEND.update({'N': (30, 52, 108), 'm': (38, 64, 124), 'n': (22, 40, 86)})
F4 = ('front', 'back', 'right', 'left')
def chk(rows, w):
    assert all(len(r) == w for r in rows), (w, [len(r) for r in rows]); return rows
BRIM = chk(["qGGGGGGGGGGGGGGq", "GCNNNNNNNNNNNNCG", "GNNmNNNNNNNNmNNG", "GNNNNNNNmNNNNNNG", "GNNNNNNNNNNNNNNG", "GNmNNNNNNNNNNNNG", "GNNNNNNNNNNNNNNG", "GNNNNmNNNNNNNNNG",
            "GNNNNNNNNNNmNNNG", "GNNNNNNNNNNNNNNG", "GNNNNNNNNNNNNmNG", "GNmNNNNNNNNNNNNG", "GNNNNNNmNNNNNNNG", "GNNmNNNNNNNNmNNG", "GCNNNNNNNNNNNNCG", "qGGGGGGGGGGGGGGq"], 16)
CROWN_F = chk(["NNGNGNGNN", "NNGGGGGNN", "NNNNGNNNN", "NNNNGNNNN", "GGqGGGqGG"], 9)
CROWN_S = chk(["NNNmNNNNN", "NmNNNNNmN", "NNNNNmNNN", "mNNNNNNNm", "GGqGGGqGG"], 9)
CONE = chk(["qGGGq", "NNmNN", "NNNNN", "NmNNN", "NNNmN", "mNNNN", "NNNNm", "GGqGG"], 5)
TAB = chk(["CGGGC", "GTtTG", "GTTTG", "GtTtG", "GTTTG", "GTtTG", "GTTTG", "GtTtG", "BGGGB", "BGhGB", "GTTTG", "GTtTG", "GTtTG", "GtTtG", "GTtTG", "GTTTG", "GTtTG", "GTTTG", "CGGGC", "G.G.G", ".G.G."], 5)
WING2_F = chk(["GCCCCCG", "tTtTtTt", "TuTuTuT", "uTuTuTu", ".u.T.u."], 7)
WING2_S = chk(["GCCCG", "tTtTt", "TuTuT", "uTuTu", ".u.T."], 5)
SK_F = chk(["NNNN", "NmNN", "NNNm", "NNNN", "mNNN", "NNNN", "NNmN", "NNNN", "qGGq", "TtTt", "TTTT", "T.T."], 4)
SK_S = chk(["NNNNN", "NmNNN", "NNNmN", "NNNNN", "mNNNN", "NNNNm", "NNmNN", "NNNNN", "qGGGq", "TtTtT", "TTTTT", "T.T.T"], 5)
C.HAND.update({
 't4_brim': dict({'top': BRIM}, **{f: ["qGGGGGGGGGGGGGGq"] for f in F4}),
 't4_crown': {'front': CROWN_F, 'back': CROWN_S, 'right': CROWN_S, 'left': CROWN_S},
 't4_cone': {f: CONE for f in F4},
 't5_tabard': {'front': TAB, 'back': TAB},
 't5_wing_r2': dict({'front': WING2_F, 'back': WING2_F, 'right': WING2_S, 'left': WING2_S}, top=["GCCCCCG", "GTtttTG", "GtTuTtG", "GTtttTG", "qGGGGGq"]),
 't5_wing_l2': dict({'front': WING2_F, 'back': WING2_F, 'right': WING2_S, 'left': WING2_S}, top=["GCCCCCG", "GTtttTG", "GtTuTtG", "GTtttTG", "qGGGGGq"]),
 't6_skirt_r': {'front': SK_F, 'back': SK_F, 'right': SK_S, 'left': SK_S}, 't6_skirt_l': {'front': SK_F, 'back': SK_F, 'right': SK_S, 'left': SK_S},
})

# ---- v8b: structure studied in the winged-mantle robe (gold yoke, broad bordered ribbon, flared open skirt halves, long feather-fan wings)
TAB = chk(["CGGGC", "CTTTC", "CTtTC", "CuTTC", "CTTtC", "CTTTC", "CtTuC", "CTTTC", "BGGGB", "BGhGB", "CTTTC", "CuTTC", "CTTtC", "CTTTC", "CtTuC", "CTTTC", "CTtTC", "CTTuC", "CGGGC", "G.G.G", ".G.G."], 5)
CH_F = chk(["CGGGGGGGGC", "qGGGqqGGGq", "NqGGGGGGqN", "NNqqGGqqNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "kBBBBBBBBk", "bbbbbbbbbb"], 10)
CH_B = chk(["CGGGGGGGGC", "qGGGGGGGGq", "qGqGGGGqGq", "NqNqGGqNqN", "NNNNqqNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "NNNNNNNNNN", "kBBBBBBBBk", "bbbbbbbbbb"], 10)
CH_S = chk(["CGGGGC", "qGGGGq", "NqGGqN", "NNNNNN", "NNNNNN", "NNNNNN", "NNNNNN", "NNNNNN", "NNNNNN", "NNNNNN", "kBBBBk", "bbbbbb"], 6)
SKR_F = chk(["NNNNG", "NNNNq", "NNNNG", "NNNNG", "NNNNq", "NNNNG", "NNNNG", "NNNNq", "NNNNG", "NNNNG", "qGGGG", "GqG.G"], 5)
SKL_F = [r[::-1] for r in SKR_F]
SK_S2 = chk(["NNNNN", "NNNNN", "NNNNN", "NNNNN", "NNNNN", "NNNNN", "NNNNN", "NNNNN", "NNNNN", "NNNNN", "qGGGq", "GqG.G"], 5)
WF1 = chk(["CGGGGGGC", "tTtTtTtT", "TuTTuTTu", "uTTuTTuT", ".T.u.T.u"], 8)
WF2 = chk(["GCCCCCCG", "tTtTtTtT", "TuTTuTTu", "TTuTTuTT", ".u.T.u.T"], 8)
WT = chk(["CGGGGGGC", "GTtttTTG", "GtTuuTtG", "GTtttTTG", "qGGGGGGq"], 8)
C.HAND.update({
 't5_tabard': {'front': TAB, 'back': TAB},
 't5_chest': {'front': CH_F, 'back': CH_B, 'right': CH_S, 'left': CH_S},
 't6_skirt_r': {'front': SKR_F, 'back': SKL_F, 'right': SK_S2, 'left': SK_S2}, 't6_skirt_l': {'front': SKL_F, 'back': SKR_F, 'right': SK_S2, 'left': SK_S2},
 't5_wing_r1': dict({'front': WF1, 'back': WF1, 'right': WING2_S, 'left': WING2_S}, top=WT), 't5_wing_l1': dict({'front': WF1, 'back': WF1, 'right': WING2_S, 'left': WING2_S}, top=WT),
 't5_wing_r2': dict({'front': WF2, 'back': WF2, 'right': WING2_S, 'left': WING2_S}, top=WT), 't5_wing_l2': dict({'front': WF2, 'back': WF2, 'right': WING2_S, 'left': WING2_S}, top=WT),
})
