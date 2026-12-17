"""Tidecaller v11 grids: own hand-drawn pixels on the Infernal-style cube layout (7-wide feather-fan pads, 5-wide skirt halves). Coral pads, gold trim, navy robe, teal ribbon. Overrides tide7 names."""
import sys, importlib
_m = sys.modules.get('__main__')
C = _m if hasattr(_m, 'HAND') else importlib.import_module('gacha_characters')
t7 = importlib.import_module('gacha_hand_tide7'); chk = t7.chk
WF1 = chk(["ooRRRoo", "RrRRrRR", "rRReRRe", "eRrReRr", ".e.r.e."], 7, 5)
WF2 = chk(["oRRRRRo", "RRrRRrR", "rRRerRR", "RrReRrR", ".r.e.r."], 7, 5)
WT = chk(["ooooooo", "oRRrrRo", "oRrerRo", "oRRrrRo", "rRRRRRr"], 7, 5)
WS = t7.WS
C.HAND.update({
 't5_wing_r1': dict({'front': WF1, 'back': WF1, 'right': WS, 'left': WS}, top=WT), 't5_wing_l1': dict({'front': WF1, 'back': WF1, 'right': WS, 'left': WS}, top=WT),
 't5_wing_r2': dict({'front': WF2, 'back': WF2, 'right': WS, 'left': WS}, top=WT), 't5_wing_l2': dict({'front': WF2, 'back': WF2, 'right': WS, 'left': WS}, top=WT),
})
