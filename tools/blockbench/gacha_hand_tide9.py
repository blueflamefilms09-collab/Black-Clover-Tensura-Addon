"""Tidecaller v12: flat, few-tone palette like a good robe set (navy 2 tones, gold 4, teal 2, coral 3, black 3) and the Infernal-style construction
(triangular feather-fan pads, gold collar with neck cut-out, bordered centre ribbon, open skirt halves). Grids typed by hand per face; names x9_* get NO extra shading rule."""
import sys, importlib
_m = sys.modules.get('__main__')
C = _m if hasattr(_m, 'HAND') else importlib.import_module('gacha_characters')
t7 = importlib.import_module('gacha_hand_tide7')
C.LEGEND.update({'A': (22, 40, 86), 'a': (14, 24, 60), 'D': (110, 70, 24), 'Q': (190, 130, 40), 'J': (244, 200, 90), 'K': (255, 240, 170),
                 'U': (30, 120, 150), 'V': (60, 176, 200), 'E': (191, 44, 11), 'F': (244, 99, 53), 'H': (255, 134, 96)})
F4 = ('front', 'back', 'right', 'left')
def chk(rows, w, h=None):
    assert all(len(r) == w for r in rows), (w, [len(r) for r in rows])
    if h: assert len(rows) == h, (h, len(rows))
    return rows
mir = lambda rows: [r[::-1] for r in rows]
def cv(rows, mp=None):
    mp = mp or {}; M = {'N': 'A', 'm': 'A', 'n': 'a', 'G': 'J', 'q': 'Q', 'C': 'K', 'd': 'D', 'T': 'U', 'u': 'V'}; M.update(mp)
    return [''.join(M.get(ch, ch) for ch in r) for r in rows]
# hat
BRIM = cv(t7.BRIM); CROWN_F = cv(t7.CROWN_F); CROWN_S = cv(t7.CROWN_S); CONE = cv(t7.CONE)
# chest block (gold collar, neck cut-out, bare below)
CH_F = chk(["KJQ....QJK", "JKKJ..JKKJ", "JKKKJJKKKJ", "QJ.KKKK.KQ", "QJJ.KK.KJQ", "J..J..J..J", "QQ......QQ", "..QQ..QQ..", "..........", "..........", "..........", ".........."], 10, 12)
CH_B = chk(["KKKKKKKKKK", "JKKKKKKKKJ", "JQQDKKDQQJ", "QQQQJJQQQQ", "QKQQ..QQKQ", "J.KJ..JK.J", "Q..J..J..Q", "...Q..Q...", "...J..J...", "...K..K...", "..........", ".........."], 10, 12)
CH_S = chk(["KJJJJK", "JKKKKJ", "JKKKKJ", "QJJJJQ", "QKJJKQ", "K....K", "KQ..QK", ".....Q", "......", "......", "......", "......"], 6, 12)
IN_F = cv(t7.IN_F); IN_B = cv(t7.IN_B); IN_S = cv(t7.IN_S)
TAB = chk(["KVVVK", "KVVUK", "JUUUJ", "KUUUK", "KUUUJ", "KVVUJ", "KUUUK", "KVVVJ", "JUUUK", "KVUUJ", "KUVUK", "KVUUK", "KVVVK", "KVVVK", "KVVVK", "KVVUK", "KVVVK", "KUUUK", "KVVUJ", "KVVVJ", "JKKJJ"], 5, 21)
SL_F = chk(["KKKQ", "QKJK", "KKKK", "AAKK", "AAAA", "AAAA", "AAAA", "AaAA", "aAAA", "aaaa", "KKJQ", "...."], 4, 12)
SL_S = chk(["JKJK", "KJJJ", "KQKK", "KKKK", "AAAA", "AAAA", "AAAA", "AAAA", "AAAA", "aAAA", "KKKQ", "...."], 4, 12)
SKR_F = chk(["AQ...", "AJ...", "AK...", "AJ...", "AQ...", "J....", "K....", "K....", "J....", ".....", ".....", "....."], 5, 12)
SKR_F = mir(SKR_F)   # inner edge is the right column of the right half (same convention as the earlier versions)
SK_B = chk(["aaaaA", "AAAAA", "AAAAA", "JAAAa", "KaaAA", "KAAAA", "JAAAA", "QAAAa", "QAAAA", ".QAAA", ".JAAA", "..KJQ"], 5, 12)
SK_S = chk(["AAAAA", "AAAAA", "AAAAA", "aaaAA", "AAAaA", "AAAAA", "AAAAA", "aAaAA", "AAAAA", "AAAAJ", "AAAAQ", "JKJQ."], 5, 12)
# coral feather-fan pads: a triangle that tapers, mottled top
WF = chk(["HHEHHHH", "FHFHH..", "FHH....", "H......", "......."], 7, 5)
WB = chk(["HHHHHHH", "..HHFHH", "....HEH", "......H", "......."], 7, 5)
WS = chk(["HHHHH", ".....", ".....", ".....", "....."], 5, 5)
WT = chk(["HHHHHHH", "HHEEHHH", "HEEEEFH", "HHEEHEH", "HHHHEHH"], 7, 5)
WF2 = chk(["HHEHHHH", "FHFHH..", "FHH....", "H......", "......."], 7, 5)
LEG = cv(t7.LEG); BO_F = cv(t7.BO_F); BO_S = cv(t7.BO_S)
cor = lambda rows: [''.join({'K': 'H', 'J': 'H', 'Q': 'F', 'D': 'E'}.get(c, c) for c in r) for r in rows]
CH_F, CH_B, CH_S = cor(CH_F), cor(CH_B), cor(CH_S)
SL_F = cor(SL_F[:4]) + SL_F[4:]; SL_S = cor(SL_S[:4]) + SL_S[4:]
mk = lambda f, b, s: {'front': f, 'back': b, 'right': s, 'left': s}
C.HAND.update({
 'x9_brim': dict({'top': BRIM}, **{f: ["QJJJJJJJJJJJJJJQ"] for f in F4}),
 'x9_crown': mk(CROWN_F, CROWN_S, CROWN_S), 'x9_cone': {f: CONE for f in F4},
 'x9_inner': mk(IN_F, IN_B, IN_S), 'x9_chest': mk(CH_F, CH_B, CH_S), 'x9_tabard': {'front': TAB, 'back': TAB},
 'x9_sleeve_r': mk(SL_F, SL_F, SL_S), 'x9_sleeve_l': mk(SL_F, SL_F, SL_S),
 'x9_skirt_r': mk(SKR_F, SK_B, SK_S), 'x9_skirt_l': mk(mir(SKR_F), mir(SK_B), SK_S),
 'x9_wing_r1': dict(mk(WF, WB, WS), top=WT, bottom=['.......']*5), 'x9_wing_l1': dict(mk(WF, WB, WS), top=WT, bottom=['.......']*5),
 'x9_wing_r2': dict(mk(WF2, WB, WS), top=WT, bottom=['.......']*5), 'x9_wing_l2': dict(mk(WF2, WB, WS), top=WT, bottom=['.......']*5),
 'x9_leg_r': {f: LEG for f in F4}, 'x9_leg_l': {f: LEG for f in F4},
 'x9_boot_r': mk(BO_F, BO_F, BO_S), 'x9_boot_l': mk(BO_F, BO_F, BO_S),
})

# v15: ONE skinny pad per side (3 tall)
WF3 = chk(["HHEHHHH", "FHFHH..", "FHH...."], 7, 3); WB3 = chk(["HHHHHHH", "..HHFHH", "....HEH"], 7, 3); WS3 = chk(["HHHHH", "HHFHH", "....."], 5, 3)
for _n in ('x9_wing_r2', 'x9_wing_l2'):
    C.HAND[_n] = dict(mk(WF3, WB3, WS3), top=WT, bottom=['.......'] * 5)
# v15b: the left pad is the exact mirror image of the right pad (same size, same design)
C.HAND['x9_wing_l2'] = dict(mk(mir(WF3), mir(WB3), mir(WS3)), top=mir(WT), bottom=['.......'] * 5)
