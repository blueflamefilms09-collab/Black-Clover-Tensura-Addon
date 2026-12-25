"""Tidecaller v7: Infernal-Sorcerer structure (wide chest block, long hanging tabard, layered wing shoulders, split skirt halves) merged with the Aquamancer hat and fins. Own shapes, colours, pixels; one grid per face, drawn row by row.
Extra letters: q mid gold, d dark gold, C cream highlight."""
import sys, importlib
_m = sys.modules.get('__main__')
C = _m if hasattr(_m, 'HAND') else importlib.import_module('gacha_characters')
importlib.import_module('gacha_hand_tide4')
C.LEGEND.update({'q': (190, 130, 40), 'd': (118, 74, 26), 'C': (255, 240, 170)})
F4 = ('front', 'back', 'right', 'left')
_tab = ["CGGGC", "GTtTG", "GTTTG", "GtTtG", "GTTTG", "GTtTG", "GTTTG", "GtTtG", "BGGGB", "BGhGB", "GTTTG", "GTtTG", "GTPTG", "GPTPG", "GTPTG", "GTTTG", "GTtTG", "GTTTG", "CGGGC", "G.G.G", ".G.G."]
_chest_f = ["qGGGGGGGGq", "NNmNNNNmNN", "NmNNNNNNmN", "NNNNmNNNNN", "NNmNNNNmNN", "NNNNNNNNNN", "mNNNmNNNNm", "NNmNNNNmNN", "NNNNNNNNNN", "NmNNNmNNNN", "kBBBBBBBBk", "bbbbbbbbbb"]
_chest_b = ["qGGGGGGGGq", "NNNNTTNNNN", "NmNNGTNNmN", "NNNNTTNNNN", "NNmNGTNNNN", "NNNNTTNmNN", "mNNNGTNNNm", "NNNNTTNNNN", "NNmNGTNNmN", "NNNNTTNNNN", "kBBBBBBBBk", "bbbbbbbbbb"]
_chest_s = ["qGGGGq", "NNmNNN", "NNNNNN", "NmNNNN", "NNNNmN", "NNNNNN", "mNNNNN", "NNNmNN", "NNNNNN", "NNmNNN", "kBBBBk", "bbbbbb"]
_wing_f = ["CGGGGGC", "tTtTtTt", "TuTuTuT", "uTuTuTu", ".T.u.T."]
_wing_s = ["CGGGC", "tTtTt", "TuTuT", "uTuTu", ".T.u."]
_wing_t = ["CGGGGGC", "GTtttTG", "GtTuTtG", "GTtttTG", "qGGGGGq"]
_wing2_f = ["GCCCCCG", "PtPtPtP", "tTtTtTt", "TuTuTuT", ".u.T.u."]
_wing2_s = ["GCCCG", "PtPtP", "tTtTt", "TuTuT", ".u.T."]
_skirt = ["NNNNN", "NmNNN", "NNNmN", "NNNNN", "mNNNN", "NNNNm", "NNmNN", "NNNNN", "qGGGq", "TtTtT", "TTTTT", "T.T.T"]
_boot = ["....", "....", "....", "....", "....", "....", "....", "CGqG", "tTTt", "nNNn", "NmNN", "GqGq"]
C.HAND.update({
 't5_chest': {'front': _chest_f, 'back': _chest_b, 'right': _chest_s, 'left': _chest_s},
 't5_tabard': {'front': _tab, 'back': _tab},
 't5_wing_r1': dict({'front': _wing_f, 'back': _wing_f, 'right': _wing_s, 'left': _wing_s}, top=_wing_t),
 't5_wing_l1': dict({'front': _wing_f, 'back': _wing_f, 'right': _wing_s, 'left': _wing_s}, top=_wing_t),
 't5_wing_r2': dict({'front': _wing2_f, 'back': _wing2_f, 'right': _wing2_s, 'left': _wing2_s}, top=_wing_t),
 't5_wing_l2': dict({'front': _wing2_f, 'back': _wing2_f, 'right': _wing2_s, 'left': _wing2_s}, top=_wing_t),
 't5_skirt_r': {f: _skirt for f in F4}, 't5_skirt_l': {f: _skirt for f in F4},
 't4_boot_r': {f: _boot for f in F4}, 't4_boot_l': {f: _boot for f in F4},
})
