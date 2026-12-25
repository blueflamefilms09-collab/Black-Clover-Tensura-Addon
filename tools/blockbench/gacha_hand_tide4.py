"""Tidecaller v6: hand-drawn faces for the merged Electromancer-structure + Aquamancer-fins design (own shapes/colours). One grid per face, drawn row by row.
Letters: N navy, n navy dark, m navy fold, T teal, t teal light, u teal dark, P pearl, p pearl shade, G gold, g gold dark, B/b/k/h leather, . transparent."""
import sys, importlib
_m = sys.modules.get('__main__')
C = _m if hasattr(_m, 'HAND') else importlib.import_module('gacha_characters')
C.LEGEND.update({'N': (30, 52, 108), 'n': (16, 28, 64), 'm': (46, 76, 142), 'T': (36, 140, 168), 't': (110, 214, 228), 'u': (20, 90, 120), 'P': (238, 244, 250), 'p': (170, 196, 214),
                 'G': (244, 200, 90), 'g': (176, 130, 50), 'B': (104, 66, 38), 'b': (66, 40, 24), 'k': (150, 106, 66), 'h': (30, 20, 14)})
F4 = ('front', 'back', 'right', 'left')
BRIM_TOP = ["GGGGGGGGGGGGGGGG", "GPTTTTTTTTTTTTPG", "GTTtTTTTTTTTtTTG", "GTTTTTTtTTTTTTTG", "GTTTTTTTTTTTTTTG", "GTtTTTTTTTTTTtTG", "GTTTTTTTTTTTTTTG", "GTTTtTTTTTTTTTTG",
            "GTTTTTTTTTTtTTTG", "GTTTTTTTTTTTTTTG", "GTtTTTTTTTTTTtTG", "GTTTTTTTTTTTTTTG", "GTTTTTTtTTTTTTTG", "GTTtTTTTTTTTtTTG", "GPTTTTTTTTTTTTPG", "GGGGGGGGGGGGGGGG"]
_crown_f = ["NNNNGNNNN", "NNNGGGNNN", "TTNGNGNTT", "TTTNGNTTT", "GGgGGGgGG"]
_crown_s = ["NNNNNNNNN", "NmmNNNNNN", "TTNNNNNTT", "TTTTNNTTT", "GgGGGGGgG"]
_cone = ["ttttt", "tTTTt", "TTTTT", "TTNTT", "TNNNT", "NNNNN", "NNmNN", "GGgGG"]
_coat_front = ["NNNNNNNN", "NmNNNNmN", "NNG..GNN", "NmG..GmN", "NNG..GNN", "NNP..PNN", "NmP..PmN", "NNP..PNN", "NNG..GNN", "NNP..PNN", "NmP..PmN", "NNP..PNN", "TtG..GtT", "TTP..PTT", "T.T..T.T"]
_coat_back = ["NNNNNNNN", "NNNmNNNN", "NNNNNNmN", "NmNNNNNN", "NNNnnNNN", "NNNnnNNN", "NNNnnNmN", "NmNnnNNN", "NNNnnNNN", "NNNnnNNN", "NNNnnNNm", "NNmnnNNN", "TtTtTtTt", "TTPTTPTT", "T.TT.TT."]
_coat_r = ["NNNN", "NmNN", "NNNN", "NNNm", "NNNN", "mNNN", "NNNN", "NNmN", "NNNN", "NNNN", "NmNN", "NNNN", "TtTT", "TPTT", "T.T."]
_coat_l = ["NNNN", "NNmN", "NNNN", "mNNN", "NNNN", "NNNm", "NNNN", "NmNN", "NNNN", "NNNN", "NNmN", "NNNN", "TTtT", "TTPT", ".T.T"]
_inner = ["TTTTTTTT", "tttttttt", "TTTTTTTT", "nnnnnnnn", "tttttttt", "TTTTTTTT", "tttttttt", "nnnnnnnn", "TTTTTTTT", "tttttttt", "TTTTTTTT", "nnnnnnnn"]
_leg = ["NNNN", "NmNN", "NNNN", "NNNm", "NNNN", "NNNN", "mNNN", "NNNN", "NNmN", "NNNN", "NNNN", "NNNN"]
_boot = ["....", "....", "....", "....", "....", "....", "....", "GGgG", "tTTt", "nNNn", "NmNN", "GnGn"]
_sleeve = ["NNNN", "NmNN", "NNNN", "NNNm", "NNNN", "mNNN", "NNNN", "NNmN", "GGgG", "tTTt", "TttT", "T.tT"]
_shoulder = ["PPPP", "pPPp", "GgGG"]
_ribbon = ["GGGGG", "PtTtP", "tnTnt", "tnTnt", "TntnT", "TnTnT", "TnTnT", "TnuTn", "unTnu", "unTnu", "u.Tn.", ".n.u."]
C.HAND.update({
 't4_brim': dict({'top': BRIM_TOP}, **{f: ["GGGGPGGGGGGPGGGG"] for f in F4}),
 't4_crown': {'front': _crown_f, 'back': _crown_s, 'right': _crown_s, 'left': _crown_s},
 't4_cone': {f: _cone for f in F4},
 't4_coat': {'front': _coat_front, 'back': _coat_back, 'right': _coat_r, 'left': _coat_l},
 't4_inner': {'front': _inner},
 't4_leg_r': {f: _leg for f in F4}, 't4_leg_l': {f: _leg for f in F4},
 't4_boot_r': {f: _boot for f in F4}, 't4_boot_l': {f: _boot for f in F4},
 't4_belt': {'front': ["BBBGGBBB", "bBBGhBBb"], 'back': ["kBkBBkBB", "bbbbbbbb"], 'right': ["kBkB", "bbbb"], 'left': ["BkBk", "bbbb"]},
 't4_sleeve_r': {f: _sleeve for f in F4}, 't4_sleeve_l': {f: _sleeve for f in F4},
 't4_shoulder_r': dict({f: _shoulder for f in F4}, top=["PGGP", "GppG", "GppG", "PGGP"]),
 't4_shoulder_l': dict({f: _shoulder for f in F4}, top=["PGGP", "GppG", "GppG", "PGGP"]),
 't4_ribbon_r': {'front': _ribbon, 'back': _ribbon}, 't4_ribbon_l': {'front': _ribbon, 'back': _ribbon},
})
