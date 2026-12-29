from fix import edits
edits('plain.txt',[
("0.62f + 0.40f * light)","0.40f + 0.60f * light)"),
("soil(ROCK, 0.42f) : 0xFFB8AEE0;","soil(ROCK, 0.42f) : 0xFF8A80B0;"),
("if (rnd(e, seed + 7) < 0.45f + 0.5f * hot) pull(m, G[a], G[a + 1], G[a + 2], G[b], G[b + 1], G[b + 2], 0.020f + 0.045f * hot, 0, e % 3 == 0 ? VIOLET : PAPER, e % 2 == 0 ? WHITE : PAPER, 2);",
 "if (rnd(e, seed + 7) < (soil ? 0.42f : 0.55f) + 0.5f * hot) pull(m, G[a], G[a + 1], G[a + 2], G[b], G[b + 1], G[b + 2], (soil ? 0.018f : 0.026f) + 0.045f * hot, 0, soil && hot < 0.5f ? e % 3 == 0 ? VIOLET : PAPER : INK, soil ? e % 2 == 0 ? WHITE : PAPER : VIOLET, 2);"),
("int c = 0xFF4A4080, dark = 0xFF2C2450;","int c = 0xFF2E2654, dark = 0xFF1B1536;"),
("DARK, 16 * i, 16 * e, s == 0 || s == 3 ? 0xFFB0A6D8 : s == 1 || s == 4 ? 0xFF5A5080 : 0xFF8A80B4","GRASS, 16 * i, 16 * e, s == 0 || s == 3 ? 0xFF3A3068 : s == 1 || s == 4 ? 0xFF140E28 : 0xFF241C46"),
("i < 6; i++) { float q = (T - 14)","i < 6; i++) { float q = (T - 14)"),
("m.some(14, 7); i < n; i++) { float q = (t - 0.5f * rnd(i, 555))","m.some(9, 6); i < n; i++) { float q = (t - 0.5f * rnd(i, 555))"),
("float a = TAU * rnd(i, 557), d = p * (0.3f + 1.7f * ease(q));","float a = TAU * (i + rnd(i, 557)) / n, d = p * (0.5f + 1.5f * ease(q));"),
("0.3f + 1.2f * q, sin(a) * d * 0.8f, cos(a) * d, 0.3f + 1.7f * q,","0.5f, sin(a) * d * 0.8f, cos(a) * d, 0.5f,"),
("0.65f, 0.6f * open); line(0, d","0.55f, 0.35f * open); line(0, d"),
("if (q <= 0 || q >= 1) continue; float a = turn + TAU * i / n, R","if (q <= 0 || q >= 1 || mine) continue; float a = turn + TAU * i / n, R"),
])
edits('SpaceFilm.java',[('        if (!first && page.equals("blackout"))','        if (!first && page.equals("rift_burst")) { set(eye, -3.6f, 5.4f + sy, 5.4f + sx); set(fw, 13.1f, -5.3f, -5.4f); }                  // from above, to see into the shaft\n        if (!first && page.equals("crevice_men")) { set(eye, -2.4f, 3.6f, 6.4f); set(fw, 9.6f, -2.9f, -6.4f); }\n        if (!first && page.equals("blackout"))')])
