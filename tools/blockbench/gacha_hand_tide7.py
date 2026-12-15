"""Tidecaller v9 grids (own pixels). Three materials only, like a good robe set should have: navy robe ramp, gold ornament ramp, teal ribbon/legging ramp;
plus coral shoulder pads (4-tone ramp) and black boots (4-tone ramp). Layout rules studied in a winged-mantle robe (gold yoke with neck cut-out, open skirt halves with an
inner-edge trim, centre ribbon, hem trim); every grid redrawn here. Hat kept, trident redrawn so it reads as a Poseidon trident."""
import sys, importlib
_m = sys.modules.get('__main__')
C = _m if hasattr(_m, 'HAND') else importlib.import_module('gacha_characters')
importlib.import_module('gacha_hand_tide6')
C.LEGEND.update({'N': (30, 52, 108), 'n': (22, 40, 86),
                 'e': (150, 62, 62), 'r': (206, 98, 84), 'R': (244, 134, 106), 'o': (255, 188, 150),      # coral ramp
                 'v': (14, 14, 18), 'z': (30, 30, 38), 'y': (48, 48, 60), 'w': (72, 72, 90)})              # black ramp
F4 = ('front', 'back', 'right', 'left')
def chk(rows, w, h=None):
    assert all(len(r) == w for r in rows), (w, [len(r) for r in rows])
    if h: assert len(rows) == h, (h, len(rows))
    return rows
mir = lambda rows: [r[::-1] for r in rows]
# --- hat (same navy as the robe, no stray tones)
BRIM = chk(["qGGGGGGGGGGGGGGq", "GCNNNNNNNNNNNNCG"] + ["GNNNNNNNNNNNNNNG"] * 12 + ["GCNNNNNNNNNNNNCG", "qGGGGGGGGGGGGGGq"], 16, 16)
CROWN_F = chk(["CNNNCNNNC", "GNNNGNNNG", "NGNNGNNGN", "NNGGGGGNN", "GGqGGGqGG"], 9, 5)      # Poseidon trident: three tines, curved outer arms, crossbar, shaft into the band
CROWN_S = chk(["NNNNNNNNN"] * 4 + ["GGqGGGqGG"], 9, 5)
CONE = chk(["qGGGq"] + ["NNNNN"] * 6 + ["GGqGG"], 5, 8)
# --- chest block: gold yoke with a neck cut-out and drips, bare below (the inner robe shows)
CH_F = chk(["CGq....qGC", "GCCG..GCCG", "GCCCGGCCCG", "qGCCCCCCGq", "qGGCCCCGGq", "G.GGqqGG.G", "qq..GG..qq", "..qq..qq..", "..........", "..........", "..........", ".........."], 10, 12)
CH_B = chk(["CCCCCCCCCC", "GCCCCCCCCG", "GqqdCCdqqG", "qqqqGGqqqq", "qCqq..qqCq", "G.CG..GC.G", "q..G..G..q", "...q..q...", "...G..G...", "...C..C...", "..........", ".........."], 10, 12)
CH_S = chk(["CGGGGC", "qGGGGq", "GqGGqG", "qG..Gq", "G....G", "q....q"] + ["......"] * 6, 6, 12)
# --- inner robe (8x12x4): navy, belt (dark gold band + buckle) so a belt reads as a belt
IN_F = chk(["NNNNNNNN"] * 8 + ["NNNNNNNN", "qqqGGqqq", "qqGCCGqq", "NNNNNNNN"], 8, 12)
IN_B = chk(["NNNNNNNN"] * 9 + ["qqqqqqqq", "qqqqqqqq", "NNNNNNNN"], 8, 12)
IN_S = chk(["NNNN"] * 9 + ["qqqq", "qqqq", "NNNN"], 4, 12)
# --- centre ribbon (teal, bordered): same as the accepted v8b layout
TAB = chk(["CGGGC", "CTTTC", "CTuTC", "CuTTC", "CTTuC", "CTTTC", "CuTTC", "CTTTC", "qGGGq", "qGCGq", "CTTTC", "CuTTC", "CTTuC", "CTTTC", "CTuTC", "CTTTC", "CTuTC", "CTTuC", "CGGGC", "G.G.G", ".G.G."], 5, 21)
# --- sleeves: gold shoulder rows, navy, gold cuff
SL_F = chk(["CCCq", "qCGC", "CCCC", "NNGG", "NNNN", "NNNN", "NNNN", "NnNN", "NNNN", "nNNN", "CCGq", "...."], 4, 12)
SL_S = chk(["GCGC", "CGGG", "CqCC", "CCGG", "NNNN", "NNNN", "NNNN", "NNNN", "NNNN", "NNNn", "CCCq", "...."], 4, 12)
# --- skirt halves: only the inner-edge trim shows from the front (legs show), navy back/sides with hem trim
SKR_F = chk(["...NG", "...Nq", "...NC", "...NG", "...Nq", "....G", "....C", "....C", "....G", ".....", ".....", "....."], 5, 12)
SKL_F = mir(SKR_F)
SK_B = chk(["NNNNN", "NNNNN", "NNNNN", "GNNNN", "CNNNN", "CNNNN", "GNNNN", "qNNNN", "qNNNN", "qNNNN", "GNNNN", "CGGq."], 5, 12)
SK_S = chk(["NNNNN"] * 9 + ["NNNNG", "NNNNq", "GCGq."], 5, 12)
# --- coral shoulder pads (feather fans): own coral ramp, light on the leading edge
WF1 = chk(["oooRRooo", "RrRRrRRR", "rRRerRRe", "eRrReRre", ".e.r.e.r"], 8, 5)
WF2 = chk(["ooRRRRoo", "RRrRRrRR", "rRRerRRe", "RrReRrRe", ".r.e.r.e"], 8, 5)
WS = chk(["ooRRr", "RrRRr", "rRReR", "eRrRe", ".e.r."], 5, 5)
WT = chk(["oooooooo", "oRRrrRRo", "oRrerRro", "oRRrrRRo", "rRRRRRRr"], 8, 5)
# --- leggings (teal, one ramp) and boots (black, cuff of gold)
LEG = chk(["TTTT", "TTTT", "TTTu", "TTTT", "uTTT", "TTTT", "TTTT", "TuTT", "TTTT", "TTTT", "uTTT", "TTTT"], 4, 12)
BO_F = chk(["qGGq", "zwyz", "zyyz", "zzyz", "zzzz", "vzzv", "vvvv"], 4, 7)
BO_S = chk(["qGGq", "zyzz", "zzyz", "zzzz", "zyzz", "vzzv", "vvvv"], 4, 7)
C.HAND.update({
 't4_brim': dict({'top': BRIM}, **{f: ["qGGGGGGGGGGGGGGq"] for f in F4}),
 't4_crown': {'front': CROWN_F, 'back': CROWN_S, 'right': CROWN_S, 'left': CROWN_S},
 't4_cone': {f: CONE for f in F4},
 't5_chest': {'front': CH_F, 'back': CH_B, 'right': CH_S, 'left': CH_S},
 't7_inner': {'front': IN_F, 'back': IN_B, 'right': IN_S, 'left': IN_S},
 't5_tabard': {'front': TAB, 'back': TAB},
 't4_sleeve_r': {'front': SL_F, 'back': SL_F, 'right': SL_S, 'left': SL_S}, 't4_sleeve_l': {'front': SL_F, 'back': SL_F, 'right': SL_S, 'left': SL_S},
 't6_skirt_r': {'front': SKR_F, 'back': SK_B, 'right': SK_S, 'left': SK_S}, 't6_skirt_l': {'front': SKL_F, 'back': mir(SK_B), 'right': SK_S, 'left': SK_S},
 't5_wing_r1': dict({'front': WF1, 'back': WF1, 'right': WS, 'left': WS}, top=WT), 't5_wing_l1': dict({'front': WF1, 'back': WF1, 'right': WS, 'left': WS}, top=WT),
 't5_wing_r2': dict({'front': WF2, 'back': WF2, 'right': WS, 'left': WS}, top=WT), 't5_wing_l2': dict({'front': WF2, 'back': WF2, 'right': WS, 'left': WS}, top=WT),
 't7_leg_r': {f: LEG for f in F4}, 't7_leg_l': {f: LEG for f in F4},
 't4_boot_r': {'front': BO_F, 'back': BO_F, 'right': BO_S, 'left': BO_S}, 't4_boot_l': {'front': BO_F, 'back': BO_F, 'right': BO_S, 'left': BO_S},
})
