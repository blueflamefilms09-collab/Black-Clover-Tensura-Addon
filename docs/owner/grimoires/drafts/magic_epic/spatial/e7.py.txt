from fix import edits
edits('plain.txt',[
 # a piece of land seen from behind: loam, then stone, not black
 ("private static float gcx, gcy, gcz, dusk;","private static boolean raw, bare;                                           // raw = the back of a piece is broken earth and stone instead of night; bare = boxes without the violet outline\n    private static float gcx, gcy, gcz, dusk;"),
 ("boolean rag = face &&","if (raw && !face) { col = soil ? soil(j + q / 2 == 0 ? LOAM : (i + j + q) % 3 == 0 ? CLAY : ROCK, (0.50f + 0.45f * rnd(i + q % 2 + 7 * (j + q / 2), seed + 8)) * (0.85f + 0.25f * X)) : blend(NIGHT, 0xFF4A3F7A, 0.7f * rnd(i + q % 2 + 7 * (j + q / 2), seed + 8)); } boolean rag = face &&"),
 ("face ? soil ? GRASS : WHITEN : soil ? STONE : DARK, u, v,","face ? soil ? GRASS : WHITEN : soil ? raw ? GRASS : STONE : raw ? WHITEN : DARK, u, v,"),
 ("boolean seen = dot(m, mx + nx * e, my + ny * e, mz + nz * e, nx, ny, nz) > 0;","boolean seen = dot(m, mx + nx * e, my + ny * e, mz + nz * e, nx, ny, nz) > 0; if (bare && !seen) continue;"),
 ("    /** A dark man who drags","""    /** A small block tree on a piece of land; {@code nx, ny, nz} = where its top points. */
    private static void tree(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float sx, float sy, float sz, float s) {
        if (s < 0.1f) return; bare = true; bone(m, -99, x, y, z, x + nx * 1.5f * s, y + ny * 1.5f * s, z + nz * 1.5f * s, sx, sy, sz, 0.15f * s, 0.15f * s, soil(0xFF6B4A2C, 1.1f)); bone(m, -99, x + nx * 0.9f * s, y + ny * 0.9f * s, z + nz * 0.9f * s, x + nx * 1.75f * s, y + ny * 1.75f * s, z + nz * 1.75f * s, sx, sy, sz, 0.72f * s, 0.72f * s, bright(ground, 0.74f)); bone(m, -99, x + nx * 1.75f * s, y + ny * 1.75f * s, z + nz * 1.75f * s, x + nx * 2.2f * s, y + ny * 2.2f * s, z + nz * 2.2f * s, sx, sy, sz, 0.42f * s, 0.42f * s, bright(ground, 0.92f)); bare = false;
    }
    /** A dark man who drags"""),
 # sphere: the foe and the land over him are to be seen, the torn turf only stands round the foot
 ("mix(cy + 1.4f * R, cy + 0.70f * R, hang)","mix(cy + 0.9f * R, cy + 0.56f * R, hang)"),("turn = 0.7f + 0.035f * t, W = 0.78f * R","turn = 1.25f + 0.022f * t, W = 0.64f * R"),
 ("            slab(m, 4, 4, -0.42f * hang, 9, 0.12f, 0.12f, 1.0f, 701);\n","            raw = true; slab(m, 4, 4, -0.40f * hang, 9, 0.12f, 0.12f, 1.25f, 701); raw = false;\n"),
 ("float tx = c * 0.58f * W, tz = s * 0.58f * W, h = 1.25f * hang * (1 - drop); if (h > 0.2f) { bone(m, -9, tx, y + 0.05f, tz, tx, y - h, tz, c, 0, s, 0.09f, 0.09f, soil(0xFF6B4A2C, 1.1f)); bone(m, -9, tx, y - h * 0.62f, tz, tx, y - h * 1.02f, tz, c, 0, s, 0.40f, 0.40f, bright(ground, 0.86f)); bone(m, -9, tx, y - h * 1.0f, tz, tx, y - h * 1.28f, tz, c, 0, s, 0.22f, 0.22f, bright(ground, 1.02f)); }",
  "tree(m, c * 0.70f * W, y, s * 0.70f * W, 0, -1, 0, c, 0, s, 0.62f * hang * (1 - drop)); tree(m, -c * 0.62f * W - s * 0.3f, y, -s * 0.62f * W + c * 0.3f, 0, -1, 0, c, 0, s, 0.42f * hang * (1 - drop)); for (int i = 0; i < 3; i++) clod(m, cos(turn + 1.7f + i) * W * 0.6f, y - 0.05f, sin(turn + 1.7f + i) * W * 0.6f, 0.15f * hang, turn, 3 * i + 2);"),
 ("L = R * (0.72f + 0.42f * rnd(k, 712)), w = R * 0.44f","L = R * (0.30f + 0.26f * rnd(k, 712)), w = R * 0.42f"),
 ("if (t < dur - 1.5f) slab(m, 3, 3, -0.24f","raw = true; if (t < dur - 1.5f) slab(m, 3, 3, -0.24f"),
 ("1.02f, 714 + 5 * k); }","1.02f, 714 + 5 * k); raw = false; }"),
 # ultimate
 ("        dusk = 0.55f;\n","        dusk = 0.55f; raw = true;\n"),
 (" * 0.20f * own * (1 - fall), an ="," * 0.36f * own * (1 - fall), an ="),
 ("half = 0.349f * (0.98f + 0.16f * rnd(k, 744))","half = 0.349f * (1.06f + 0.14f * rnd(k, 744))"),
 ("            slab(m, 4, 5, -R * 0.058f","""            if (fall < 0.6f) { for (int j = 2; j <= 4; j += 2) for (int i = 0; i < 4; i++) for (int o = 0; o < 2; o++) { int A = 3 * (j * 7 + i), B = A + 3; float in = 0.10f + 0.05f * o; pull(m, G[A] - c * in, G[A + 1], G[A + 2] - s * in, G[B] - c * in, G[B + 1], G[B + 2] - s * in, (o == 0 ? 0.20f : 0.035f) * own, 0, o == 0 ? INK : VIOLET, o == 0 ? soil(LOAM, 0.6f) : WHITE, 1); }
                int A = 3 * (7 + 1 + k % 3), B = A + 21; float ex = G[B] - G[A], ey = G[B + 1] - G[A + 1], ez = G[B + 2] - G[A + 2], l = (float) Math.sqrt(ex * ex + ey * ey + ez * ez), nr = -ey / l, ny = (c * ex + s * ez) / l; tree(m, (G[A] + G[B]) / 2, (G[A + 1] + G[B + 1]) / 2, (G[A + 2] + G[B + 2]) / 2, c * nr, ny, s * nr, -s, 0, c, (0.9f + 0.7f * rnd(k, 754)) * smooth(own * 4)); }
            slab(m, 4, 5, -R * 0.058f"""),
 ("        dusk = 0;\n    }\n    /** Pieces of the sky","        dusk = 0; raw = false;\n    }\n    /** Pieces of the sky"),
 ("w = R * (0.13f + 0.08f * rnd(k, 764))","w = R * (0.16f + 0.08f * rnd(k, 764))"),("tip = 0.5f + 1.5f * own * rnd(k, 765)","tip = -0.25f + 0.7f * rnd(k, 765) + 1.2f * (1 - own)"),
 # gate strike
 ("-0.25f, -0.50f * p, L, -0.25f + 0.55f * out, -0.50f * p - 0.95f * out,","-0.25f, 0.48f * p, L, -0.25f + 0.55f * out, 0.48f * p + 1.15f * out,"),
])
s=open('plain.txt').read(); 
s=s.replace("3, 2, 0.5f, 0, 0.10f, 0.35f, 0.95f, 768 + 5 * k); }\n        dusk = 0;","3, 2, 0.5f, 0, 0.10f, 0.35f, 0.95f, 768 + 5 * k); }\n        dusk = 0;"); open('plain.txt','w').write(s)
edits('SpaceFilm.java',[("fw[1] += .42f * sm((t - 100) / 50)","fw[1] += .75f * sm((t - 105) / 45)")])
