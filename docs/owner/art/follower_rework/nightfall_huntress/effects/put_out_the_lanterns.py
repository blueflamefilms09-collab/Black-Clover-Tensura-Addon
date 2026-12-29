"""Put Out the Lanterns (line, 46 ticks, 12 to 20): they lay on and draw while the street of lanterns fades in, shoot along it at 10.4, look after the arrow, lower the bow. The magic itself is HuntressMoves.lanterns"""
from night import *
DURATION = 46
def more(t): h = span(t, 9.5, 12, 18, 32); return {"cape": (26 * h, 0, 0), "hair": (18 * h, 0, 0), "ear": (16 * h, 0, 0), "skirt": (10 * h, 0, 0), "mantle": (0, 0, 10 * h), "eclipse": (0, 0, 30 * smooth(t / 40))}
pose, turns = act("huntress_put_out_the_lanterns", ((0, R, 0, 0), (4, ("aim", 0, 0), 0, 0), (9, ("aim", 1, 0), 1, 0), (10, ("aim", 1, 0), 1, 0), (11, ("aim", 1, 0, (60, 60, 0)), 0, 0), (22, ("aim", .8, 0, FREE), 0, 0), (32, ("aim", .4, 0, FREE), 0, 0), (45, R, 0, 0), (46, R, 0, 0)), (10,), DURATION, more)
def effect(m, t): pass
