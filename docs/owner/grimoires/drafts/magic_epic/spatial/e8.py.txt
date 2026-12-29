from fix import edits
edits('plain.txt',[
 ("L = R * (0.52f + 0.20f * rnd(k, 743)), half","L = mix(R * (0.52f + 0.20f * rnd(k, 743)), hinge - 2.7f, Math.min(1, 1.6f * fall)), half"),
 ("r = R * mix(0.52f, 0.16f + 0.14f * rnd(k, 762), own), y = R","r = R * mix(0.52f, 0.16f + 0.14f * rnd(k, 762), own) + R * 0.26f * Math.min(1, 2 * fall), y = R"),
 ("        dusk = 0.7f; for (int k = 0; k < 6; k++)","        dusk = 0.7f; raw = true; for (int k = 0; k < 6; k++)"),
 ("768 + 5 * k); }\n        dusk = 0;","768 + 5 * k); }\n        dusk = 0; raw = false;"),
 ("cos(a) * R * 0.25f, sin(a) * R * 0.25f, cos(b) * R * 0.45f, sin(b) * R * 0.45f, 0, 4.2f, 0.34f","cos(a) * R * 0.46f, sin(a) * R * 0.46f, cos(b) * R * 0.52f, sin(b) * R * 0.52f, 0, 3.7f, 0.32f"),
 ("own = h * (0.55f + 0.9f * rnd(k, seed + 1)), rr = r * (0.90f + 0.2f * rnd(k, seed + 2)), half = 0.349f * 1.02f;","own = h * (0.55f + 1.0f * rnd(k, seed + 1)), rr = r * (0.84f + 0.34f * rnd(k, seed + 2)), half = 0.349f * (0.85f + 0.4f * rnd(k, seed + 20)); raw = true;"),
 ("(j - 0.9f) * wide * (0.9f + 0.3f * rnd(i + 4 * k, seed + 3))","(j - 0.9f) * wide * (0.7f + 0.8f * rnd(i + 4 * k + 40 * j, seed + 3))"),
 ("(j == 1 ? own * (0.8f + 0.4f * rnd(i + 4 * k, seed + 4)) : 0)","(j == 1 ? own * (0.6f + 0.8f * rnd(i + 4 * k, seed + 4)) : 0)"),
 ("slab(m, 3, 2, -0.42f, 9, 0.05f, 0.45f * (1 - q), k % 2 == 0 ? 1.05f : 0.9f, seed + 5 + 3 * k); }","slab(m, 3, 2, -0.50f, 9, 0.12f, 0.45f * (1 - q), k % 2 == 0 ? 1.05f : 0.9f, seed + 5 + 3 * k); raw = false; }"),
 ("bright(ground, 0.74f)); bone(","bright(ground, 0.52f)); bone("),("sx, sy, sz, 0.42f * s, 0.42f * s, bright(ground, 0.92f))","sx, sy, sz, 0.42f * s, 0.42f * s, bright(ground, 0.66f))"),
 ("(0.9f + 0.7f * rnd(k, 754)) * smooth(own * 4)); }","(0.9f + 0.7f * rnd(k, 754)) * smooth(own * 4)); for (int i = 0; i < 2; i++) { A = 3 * ((1 + 2 * i) * 7 + (k + 2 * i) % 3 + 1); clod(m, G[A], G[A + 1], G[A + 2], (0.45f + 0.35f * rnd(k + 9 * i, 755)) * smooth(own * 4), 0.4f * k, 3 * k + 2); } }"),
])
