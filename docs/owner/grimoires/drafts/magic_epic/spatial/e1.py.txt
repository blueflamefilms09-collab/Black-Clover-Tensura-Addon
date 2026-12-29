from fix import edits
edits('plain.txt',[
("slab(m, 4, 2, 0.17f, 9,","slab(m, 4, 2, -0.17f, 9,"),
("slab(m, 4, 4, -0.40f *","slab(m, 4, 4, 0.40f *"),
("(j - land) / (float) nv), 1.10f * light + 0.16f)","(j - land + 0.6f) / nv), 0.62f + 0.40f * light)"),
("up = 0.16f * power * (1.6f + 2.2f * rnd(i, seed + 4))","up = 0.10f * power * (1.2f + 1.8f * rnd(i, seed + 4))"),
("int c = y > m.eye(1) - 0.1f ? bright(ground, 1.05f) : sky; flat(m, x, y, z, alpha(c, strong));","float over = y - m.eye(1); int c = over > 0.7f ? bright(deep(sky), 0.92f) : over > -0.1f ? bright(ground, 1.05f) : sky; flat(m, x, y, z, alpha(c, strong));"),
("int k = b == 0 ? Y > m.eye(1) - 0.05f ? bright(ground, 1.05f) : bright(sky, 1.02f)","int k = b == 0 ? Y > m.eye(1) + 0.8f ? bright(deep(sky), 0.90f) : Y > m.eye(1) - 0.05f ? bright(ground, 1.05f) : bright(sky, 1.02f)"),
("(0.62f + 0.75f * land) * (1 - off), turn, l *","(0.80f + 0.85f * land) * (1 - off), turn, l *"),
("0.34f * p, t);","0.25f * p, t);"),
("L, -0.42f + 0.95f * out, -0.42f + 1.25f * out","L, -0.42f + 1.15f * out, -0.42f + 1.75f * out"),
("1.06f : 0.80f) * (1 + 0.20f * (rnd(i + 4 * part, 540 + d) - 0.5f))","1.04f : 0.88f) * (1 - 0.06f * i) * (1 + 0.09f * (rnd(i + 4 * part, 540 + d) - 0.5f))"),
("s == 0 || s == 3 ? 0xFFFFFFFF : s == 1 || s == 4 ? 0xFF8A80B8 : 0xFFD0C6FF","s == 0 || s == 3 ? 0xFFB0A6D8 : s == 1 || s == 4 ? 0xFF5A5080 : 0xFF8A80B4"),
("man(m, g, 0.335f * len, -0.85f * p, 0.93f, 0.37f, 1.30f * p, up, 0.335f * len + 1.6f, g + 0.15f, -0.2f, false, t, 1);","man(m, g, 0.34f * len, -1.35f * p, 0.30f, 0.95f, 1.30f * p, up, 0.34f * len + 0.7f, g + 0.35f, 0.9f, false, t, 1);"),
("float X = foe + (k == 1 ? -1.0f : 0.35f) * p, Z = side * (k == 1 ? 0.75f : 1.15f) * p,","float X = foe + (k == 1 ? 0.95f : -0.15f) * p, Z = side * (k == 1 ? 0.75f : 1.25f) * p,"),
("seen ? DARK : WHITEN, 20 + 14 * u, 30 + 14 * v, seen ? bright(c, 0.75f + 0.45f * ny + 0.2f * nx) : VIOLET","seen ? GRASS : WHITEN, 20 + 10 * u, 30 + 10 * v, seen ? bright(c, 0.62f + 0.55f * ny - 0.35f * nx + 0.12f * nz) : VIOLET"),
("int c = 0xFF8878C8, dark = 0xFF6E62A6;","int c = 0xFF4A4080, dark = 0xFF2C2450;"),
("g = seen ? 0 : 0.030f;","g = seen ? 0 : 0.022f;"),
("py = floor - 0.95f * s + 0.80f * out","py = floor - 0.90f * s + 0.92f * out"),
])
s=open('plain.txt').read(); a=s.index("        for (int k = 0; k < 4; k++) { float r0 = 1 - 0.19f * k"); b=s.index("        px(m, -1.1f, g + 0.02f, -gap * 0.3f")
s=s[:a]+'''        for (int k = 0; k < 4; k++) { for (int i = 0; i < 4; i++) for (int o = 0; o < 2; o++) { float r = 1.05f - 0.20f * (k + o), y = i == 0 || i == 3 ? 0.02f : h * (0.97f - 0.07f * (k + o)) * (i == 1 ? 1 : 0.92f), z = gap * r * (i == 0 ? -1 : i == 1 ? -0.8f : i == 2 ? 0.66f : 1); px(m, -0.28f * (k + o), g + y, z, WHITEN, 0, 0, bright(y < 0.1f ? soil(k == 0 ? LOAM : k == 1 ? CLAY : ROCK, 0.9f - 0.15f * k) : blend(deep(sky), NIGHT, 0.35f + 0.18f * k), (o == 0 ? 1.05f : 0.5f) * (i > 1 ? 0.75f : 1))); } m.net(KIT, false, 2); }
'''+s[b:]
open('plain.txt','w').write(s)
p=open('patch22.py').read(); a="o == 0 ? v * w * 3.6f + 0.05f * end : o == 1 ? -v * w * 3.2f - 0.05f * end"; assert a in p; p=p.replace(a,"o == 0 ? v * w + 0.22f * end : o == 1 ? -v * w - 0.18f * end"); open('patch22.py','w').write(p)
