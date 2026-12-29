package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.puff;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mineral Magic, one drawing for every spell: raw many-coloured minerals in dark host rock, grown out of the body and the ground. */
final class MineralSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "mineral_spire", "lance_volley", "laevateinn",
        "ore_shard_shot", "mineral_assault", "ore_sight", "talos_doll", "heavy_armored_titan", "geode_burst", "talos_doll_army", "colossal_ore_fist", "ultimate_mineral"};
    private static final int BOLT = 0, ROW = 1, GARDEN = 2, DOMAIN = 3, GUARD = 4, SPIRE = 5, HARPE = 6, LAEVA = 7, SHARD = 8, ASSAULT = 9, SIGHT = 10, DOLL = 11, TITAN = 12, GEODE = 13, ARMY = 14, FIST = 15, ULTIMATE = 16;
    private static final int KIT = picture("magic_kit_mineral");
    private static final PaintFigure TALOS = new PaintFigure("mineral_talos", KIT), SUIT = new PaintFigure("mineral_titan", KIT), KNUCKLE = new PaintFigure("mineral_fist", KIT),
        BLADE = new PaintFigure("mineral_blade", KIT), KNIFEA = new PaintFigure("mineral_harpea", KIT), KNIFEB = new PaintFigure("mineral_harpeb", KIT), KNIFEC = new PaintFigure("mineral_harpec", KIT),
        NODULE = new PaintFigure("mineral_geode", KIT);
    /** Tiles of the sheet: the five minerals and pyrite, host rock, rock with every mineral in it, ore of one mineral (8 + colour), pale quartz. */
    private static final int AZ = 0, TEAL = 1, VIO = 2, AMB = 3, ROSE = 4, BRASS = 5, HOST = 6, MIXED = 7, ORE = 8, PALE = 14;
    private static final int[] GLOW = {0xFF3C82E8, 0xFF2AB8B0, 0xFF5C70D8, 0xFF2496C8, 0xFF54C8E4, 0xFF9CC0D0};
    private static final int[] LIGHT = {0xFFB8E0FF, 0xFFBCFFF2, 0xFFD0D8FF, 0xFFB0ECFF, 0xFFD4F8FF, 0xFFF0FCFF};
    private static final int DUST0 = 0xFF4A4452, DUST1 = 0xFFB4ACB8, SHADOW = 0xFF100C18;
    private static final float[] B = new float[9], Q = new float[20];
    private static final int[] C = new int[4];

    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == GUARD; }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 190 ? 170 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ parts
    /** One face of the sheet: corners are already in Q's x, y, z; a piece of tile {@code t}, lit by {@code k}. */
    private static void skin(MagicMesh m, int t, float k, float u0, float u1, float v0, float v1) {
        float x = t % 8 * 64 + 1, y = 384 + t / 8 * 64 + 1;
        int col = 0xFF000000 | (int) (255 * clamp(k)) * 0x010101;
        for (int c = 0; c < 4; c++) {
            Q[c * 5 + 3] = (x + 62 * (c == 1 || c == 2 ? u1 : u0)) / 512f; Q[c * 5 + 4] = (y + 62 * (c < 2 ? v1 : v0)) / 512f; C[c] = col;
        }
        m.face(KIT, false, Q, C);
    }
    private static float lit(float x, float y, float z) { return 0.76f + 0.30f * (x * 0.40f + y * 0.82f + z * 0.41f); }
    private static void corner(int c, float x, float y, float z) { Q[c * 5] = x; Q[c * 5 + 1] = y; Q[c * 5 + 2] = z; }

    /** A cube of rock or ore: middle, size, turn. Only the sides that look at you. */
    private static void block(MagicMesh m, int tile, float x, float y, float z, float w, float h, float d, float yaw, float pitch, float roll) {
        if (w < 0.03f || h < 0.03f || d < 0.03f) return;
        float cp = cos(pitch), sp = sin(pitch), cr = cos(roll), sr = sin(roll), cy = cos(yaw), sy = sin(yaw);
        B[0] = cr * cy; B[1] = sr; B[2] = -cr * sy;
        B[3] = -sr * cp * cy + sp * sy; B[4] = cr * cp; B[5] = sr * cp * sy + sp * cy;
        B[6] = sr * sp * cy + cp * sy; B[7] = -cr * sp; B[8] = -sr * sp * sy + cp * cy;
        for (int f = 0; f < 6; f++) {
            int a = f / 2, iu = a == 0 ? 2 : 0, iv = a == 1 ? 2 : 1; float s = f % 2 == 0 ? 1 : -1;
            float ha = (a == 0 ? w : a == 1 ? h : d) / 2, su = iu == 0 ? w : d, sv = iv == 1 ? h : d;
            float nx = B[a * 3] * s, ny = B[a * 3 + 1] * s, nz = B[a * 3 + 2] * s, cx = x + nx * ha, cyy = y + ny * ha, cz = z + nz * ha;
            if (nx * (m.eye(0) - cx) + ny * (m.eye(1) - cyy) + nz * (m.eye(2) - cz) <= 0) continue;
            for (int c = 0; c < 4; c++) {
                float p = (c == 1 || c == 2 ? 1 : -1) * su / 2, q = (c < 2 ? 1 : -1) * sv / 2;
                corner(c, cx + B[iu * 3] * p + B[iv * 3] * q, cyy + B[iu * 3 + 1] * p + B[iv * 3 + 1] * q, cz + B[iu * 3 + 2] * p + B[iv * 3 + 2] * q);
            }
            skin(m, tile, lit(nx, ny, nz), 0, clamp(Math.max(0.6f, su * 1.4f)), 0, clamp(Math.max(0.6f, sv * 1.4f)));
        }
    }

    /** A raw crystal: five sides from a foot, narrow below, a blunt point above. d = the way it grows (any length), {@code len} long, {@code r} thick. */
    private static void crystal(MagicMesh m, int tile, float x, float y, float z, float dx, float dy, float dz, float len, float r, float turn) {
        if (len < 0.08f || r < 0.015f) return;
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 1e-4f) return; dx /= l; dy /= l; dz /= l;
        float ux, uy, uz; if (Math.abs(dy) > 0.9f) { ux = 0; uy = -dz; uz = dy; } else { ux = dz; uy = 0; uz = -dx; }
        l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= l; uy /= l; uz /= l;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
        float h = len * 0.7f, sx = x + dx * h, sy = y + dy * h, sz = z + dz * h, tx = x + dx * len, ty = y + dy * len, tz = z + dz * len;
        for (int k = 0; k < 5; k++) {
            float a = turn + k * TAU / 5, b = a + TAU / 5, mid = a + TAU / 10;
            float nx = ux * cos(mid) + vx * sin(mid), ny = uy * cos(mid) + vy * sin(mid), nz = uz * cos(mid) + vz * sin(mid);
            float ax = ux * cos(a) + vx * sin(a), ay = uy * cos(a) + vy * sin(a), az = uz * cos(a) + vz * sin(a);
            float bx = ux * cos(b) + vx * sin(b), by = uy * cos(b) + vy * sin(b), bz = uz * cos(b) + vz * sin(b);
            float shade = lit(nx, ny, nz) + (k % 2 == 0 ? 0.08f : -0.08f);
            if (nx * (m.eye(0) - x - dx * h / 2 - nx * r) + ny * (m.eye(1) - y - dy * h / 2 - ny * r) + nz * (m.eye(2) - z - dz * h / 2 - nz * r) > 0) {
                corner(0, x + ax * r * 0.76f, y + ay * r * 0.76f, z + az * r * 0.76f); corner(1, x + bx * r * 0.76f, y + by * r * 0.76f, z + bz * r * 0.76f);
                corner(2, sx + bx * r, sy + by * r, sz + bz * r); corner(3, sx + ax * r, sy + ay * r, sz + az * r);
                skin(m, tile, shade, 0, 1, 0.2f, 1);
            }
            float c = 0.8f, s = 0.6f, px = nx * c + dx * s, py = ny * c + dy * s, pz = nz * c + dz * s;
            if (px * (m.eye(0) - sx - nx * r) + py * (m.eye(1) - sy - ny * r) + pz * (m.eye(2) - sz - nz * r) > 0) {
                corner(0, sx + ax * r, sy + ay * r, sz + az * r); corner(1, sx + bx * r, sy + by * r, sz + bz * r); corner(2, tx, ty, tz); corner(3, tx, ty, tz);
                skin(m, tile, lit(px, py, pz) + 0.06f, 0, 1, 0, 0.45f);
            }
        }
    }
    /** A broken-off piece in flight, pointed at both ends (four sides each). */
    private static void shard(MagicMesh m, int tile, float x, float y, float z, float dx, float dy, float dz, float len, float r, float turn) {
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 1e-4f || len < 0.08f) return; dx /= l; dy /= l; dz /= l;
        float ux, uy, uz; if (Math.abs(dy) > 0.9f) { ux = 0; uy = -dz; uz = dy; } else { ux = dz; uy = 0; uz = -dx; }
        l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= l; uy /= l; uz /= l;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
        for (int k = 0; k < 4; k++) {
            float a = turn + k * PI / 2, b = a + PI / 2, mid = a + PI / 4;
            float nx = ux * cos(mid) + vx * sin(mid), ny = uy * cos(mid) + vy * sin(mid), nz = uz * cos(mid) + vz * sin(mid);
            for (int e = -1; e <= 1; e += 2) {
                float px = nx + dx * e * r * 2 / len, py = ny + dy * e * r * 2 / len, pz = nz + dz * e * r * 2 / len;
                if (px * (m.eye(0) - x - nx * r * 0.6f) + py * (m.eye(1) - y - ny * r * 0.6f) + pz * (m.eye(2) - z - nz * r * 0.6f) <= 0) continue;
                corner(0, x + (ux * cos(a) + vx * sin(a)) * r, y + (uy * cos(a) + vy * sin(a)) * r, z + (uz * cos(a) + vz * sin(a)) * r);
                corner(1, x + (ux * cos(b) + vx * sin(b)) * r, y + (uy * cos(b) + vy * sin(b)) * r, z + (uz * cos(b) + vz * sin(b)) * r);
                corner(2, x + dx * e * len / 2, y + dy * e * len / 2, z + dz * e * len / 2); corner(3, x + dx * e * len / 2, y + dy * e * len / 2, z + dz * e * len / 2);
                skin(m, tile, lit(px, py, pz) + (k % 2 == 0 ? 0.08f : -0.06f), 0, 1, 0, 1);
            }
        }
    }
    /** A four-pointed glint. */
    private static void glint(MagicMesh m, float x, float y, float z, float s, int colour, float on) {
        if (on < 0.05f || s < 0.03f) return;
        for (int k = 0; k < 4; k++) { float a = k * PI / 2; m.streak(STREAK, true, x, y, z, (float) Math.cos(a) * s * (k % 2 == 0 ? 0.65f : 0), k % 2 == 1 ? sin(a) * s : 0, k % 2 == 0 ? (float) Math.cos(a) * s * 0.75f : 0, s * 0.14f, alpha(0xFFFFFFFF, on), alpha(colour, 0)); }
        m.sprite(SOFT, true, x, y, z, s * 0.45f, 0, alpha(colour, 0.7f * on));
    }
    /** A crystal that sprouts from the ground with a lean outward along angle {@code a}. */
    private static void sprout(MagicMesh m, int tile, float x, float y, float z, float a, float lean, float len, float r, float grow) {
        if (grow <= 0) return;
        crystal(m, tile, x, y - 0.08f, z, cos(a) * lean, 1, sin(a) * lean, len * grow, r * Math.min(1, grow * 1.6f), a * 3);
    }
    /** A knot of minerals in a lump of host rock: {@code n} crystals of two colours. */
    private static void cluster(MagicMesh m, float x, float y, float z, float size, float grow, int colour, int n, int seed) {
        if (grow <= 0.02f) return;
        float g = Math.min(1, grow * 1.5f);
        block(m, MIXED, x, y + size * 0.09f * g, z, size * 0.62f * g, size * 0.26f * g, size * 0.62f * g, seed, 0.1f, -0.08f);
        sprout(m, colour % 6, x, y, z, seed * 2.4f, 0.12f, size, size * 0.19f, grow);
        for (int k = 1; k < n; k++) {
            float a = seed * 2.4f + k * TAU / (n - 1);
            sprout(m, (colour + (k % 2) * 2) % 6, x + cos(a) * size * 0.2f, y, z + sin(a) * size * 0.2f, a, 0.55f + 0.4f * rnd(k, seed), size * (0.42f + 0.3f * rnd(k, seed + 3)), size * 0.12f, clamp(grow * 1.25f - 0.08f * k));
        }
    }
    /** Cubes of ore thrown up; they fall back on the ground. {@code e} 0..1. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float high, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.4f + salt, q = reach * (0.3f + 0.7f * rnd(i, salt)) * ease(e * 1.2f), s = size * (0.6f + 0.8f * rnd(i, salt + 1)) * smooth((1 - e) * 4);
            float py = Math.max(ground + s / 2, y + high * (0.35f + 0.65f * rnd(i, salt + 2)) * (4 * e - 3.6f * e * e));
            block(m, i % 3 == 0 ? HOST : i % 3 == 1 ? ORE + i % 5 : i % 6, x + cos(a) * q, py, z + sin(a) * q, s, s, s, a + e * 4, e * 6 + i, e * 3);
        }
    }
    /** Splinters of mineral that burst from a point all round and fall. */
    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float len, float e, int many, int salt, int colour, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float u = 0.9f - 1.4f * (i + 0.5f) / n, a = i * 2.39996f + salt, s = (float) Math.sqrt(1 - u * u), d = reach * (0.55f + 0.55f * rnd(i, salt)) * ease(e * 1.3f);
            float dx = cos(a) * s, dz = sin(a) * s, l = len * (0.6f + 0.7f * rnd(i, salt + 4)) * smooth((1 - e) * 3);
            shard(m, (colour + i) % 5, x + dx * d, Math.max(ground + 0.12f, y + u * d - 0.9f * reach * e * e), z + dz * d, dx, u - 1.2f * e, dz, l, l * 0.17f, i + e * 7);
        }
    }
    /** Dust rolling out over the ground. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * TAU / n + rnd(i, salt), q = r * (0.35f + 0.65f * ease(e)) * (0.85f + 0.3f * rnd(i, salt + 1));
            puff(m, x + cos(a) * q, y + size * 0.4f, z + sin(a) * q, size * (0.55f + 0.7f * e), DUST0, DUST1, 0.75f * smooth(1 - e) * smooth(e * 8), i + salt, e * 30);
        }
    }
    /** A seam of mineral in the ground from a to b, jagged, grown as far as {@code grow}. */
    private static void vein(MagicMesh m, float x0, float z0, float x1, float z1, float y, float wide, int colour, float grow, int seed, float on) {
        if (grow <= 0 || on <= 0.02f) return;
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), sx = -dz / l, sz = dx / l;
        int n = 5; float px = x0, pz = z0, pw = wide * on;
        for (int i = 1; i <= n; i++) {
            float f = Math.min(i / (float) n, grow), j = i == n ? 0 : (rnd(i, seed) - 0.5f) * l * 0.16f, x = x0 + dx * f + sx * j, z = z0 + dz * f + sz * j, w = wide * on * (1 - 0.75f * i / n);
            corner(0, px - sx * pw, y, pz - sz * pw); corner(1, px + sx * pw, y, pz + sz * pw); corner(2, x + sx * w, y, z + sz * w); corner(3, x - sx * w, y, z - sz * w);
            skin(m, colour, 1, 0.1f, 0.9f, 0, 1);
            m.point(px, y + 0.03f, pz, pw * 2.2f, alpha(GLOW[colour], 0.45f * on)); m.point(x, y + 0.03f, z, w * 2.2f, alpha(GLOW[colour], 0.45f * on)); m.blade(RIBBON, true, 1, 0, sx, 0, sz);
            px = x; pz = z; pw = w;
            if (i / (float) n >= grow) break;
        }
    }
    /** A ribbon of one mineral's light along a straight line. */
    private static void wake(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wide, int colour, float on) {
        if (on < 0.03f) return;
        m.streak(RIBBON, false, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, wide, alpha(GLOW[colour], 0), alpha(GLOW[colour], 0.95f * on));
        m.streak(STREAK, true, x0 + (x1 - x0) * 0.3f, y0 + (y1 - y0) * 0.3f, z0 + (z1 - z0) * 0.3f, (x1 - x0) * 0.7f, (y1 - y0) * 0.7f, (z1 - z0) * 0.7f, wide * 0.35f, alpha(LIGHT[colour], 0), alpha(LIGHT[colour], on));
    }
    /** What every cast does at the feet: stones of ore punch up in a ring round the caster and fall back. */
    private static void flourish(MagicMesh m, float t, float dur, float p, int colour) {
        float e = t / dur, up = ease(t / 4) * (1 - smooth((e - 0.65f) / 0.35f)), g = -1;
        for (int k = 0, n = m.some(9, 6); k < n; k++) {
            float a = k * TAU / n + 0.3f, q = 1.15f + 0.25f * (k % 2);
            sprout(m, k % 3 == 0 ? HOST : (colour + k % 2 * 2) % 6, cos(a) * q, g, sin(a) * q, a, 0.65f, 0.75f + 0.45f * (k % 2), 0.17f, up);
            vein(m, cos(a) * 0.45f, sin(a) * 0.45f, cos(a) * (q + 0.6f), sin(a) * (q + 0.6f), g + 0.02f, 0.05f, (colour + k % 2 * 2) % 6, ease(t / 5), k, 1 - e);
        }
        chips(m, 0, g, 0, 1.9f, 1.3f, 0.18f, e, 10, 5 + colour, g);
    }

    // ------------------------------------------------------------------ 0 Mineral Bolt: a fluted drill-lance bored out along the look, two seams of light wound round its way
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 1.8f + 1.9f * t), on = 1 - smooth((t - dur + 4) / 4);
        float spin = t * 0.9f, big = 1 + head / 26;                                             // far off it is still a great lance
        if (head > 2) {
            shard(m, AZ, head, 0, 0, 1, 0, 0, 4.2f * on * big, 0.7f * on * big, spin);
            for (int k = 0; k < 4; k++) { float a = spin + k * PI / 2; shard(m, k % 2 == 0 ? TEAL : PALE, head - 1.2f, cos(a) * 1.15f * big, sin(a) * 1.15f * big, 1, cos(a) * 0.22f, sin(a) * 0.22f, 2.2f * on * big, 0.32f * on * big, a); }
            glint(m, head + 2.1f * big, 0, 0, 0.9f * big, LIGHT[AZ], on);
        }
        // the two seams that wind behind it
        float tail = Math.max(1.2f, head - 14);
        for (int s = 0; s < 2; s++) {
            int n = m.some(20, 10);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(tail, head - 0.8f, f), a = x * 0.8f - t * 0.5f + s * PI, q = 1.45f - 0.6f * f; m.point(x, cos(a) * q, sin(a) * q, 0.24f * f + 0.02f, alpha(GLOW[s == 0 ? TEAL : VIO], on * smooth(f * 2.5f))); }
            m.ribbon(RIBBON, false, 2, -t * 0.2f);
        }
        // the tunnel it bores: every few blocks a turning ring of broken rock left to widen
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float x = 2.4f + i * 3.6f, age = t - (x - 1.8f) / 1.9f; if (age < 0 || age > 9 || x > len) continue;
            float q = 0.8f + 1.0f * ease(age / 9), size = 0.34f * (1 - age / 9) * on;
            for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + i * 0.5f + age * 0.12f; block(m, k % 2 == 0 ? ORE + AZ : k % 3 == 0 ? TEAL : HOST, x, cos(a) * q, sin(a) * q, size, size, size, a, age * 0.4f, a); }
        }
        // the collar it bores out of: flutes standing round the line of the cast
        float c = ease(t / 3) * (1 - smooth((t - 7) / 5));
        for (int k = 0, n = m.some(8, 6); k < n; k++) {
            float a = k * TAU / n + t * 0.25f, q = 1.3f + t * 0.08f;
            crystal(m, k % 2 == 0 ? AZ : HOST, 1.7f + t * 0.25f, cos(a) * q, sin(a) * q, 1, -cos(a) * 0.35f - sin(a) * 0.55f, -sin(a) * 0.35f + cos(a) * 0.55f, 1.5f * c, 0.24f * c, a);
        }
        sparks(m, 1.8f, 0, 0, 2.6f, t / 9, m.some(14, 7), 3, LIGHT[AZ], GLOW[TEAL]);
    }

    // ------------------------------------------------------------------ 6 Harpe: a fan of hooked knives stands up over the shoulders, then all fly at once
    private static void harpe(MagicMesh m, float t, float dur, float len) {
        float fade = 1 - smooth((t - dur + 4) / 4), go = Math.max(0, t - 3), near = own(m) ? 1 - smooth(go / 6) : 0, made = ease(t / 3) * (1 - 0.45f * near);
        for (int k = 0, n = m.some(11, 7); k < n; k++) {
            float f = n == 1 ? 0 : k / (n - 1f) * 2 - 1, spread = f * 0.36f;                  // the server throws its five over 40 degrees
            float along = 2.4f + go * (k % 2 == 0 ? 1.8f : 1.55f), side = f * 2.2f * (1 - smooth(go / 7)) + sin(spread) * along, up = 1.6f * (1 - f * f) * (1 - smooth(go / 9)) - 0.1f * (k % 2) + 0.5f * near;
            float x = cos(spread) * along + 1.6f * near, size = (k % 2 == 0 ? 0.105f : 0.08f) * made * fade;
            if (along > len + 2) continue;
            PaintFigure.rest();
            (k % 3 == 0 ? KNIFEA : k % 3 == 1 ? KNIFEB : KNIFEC).draw(m, x, up, side, size, PI / 2 - spread * smooth(go / 6 + 0.3f), -1.35f * (1 - smooth(go / 5)) - 0.12f + sin(go * 0.7f + k) * 0.1f, -99, 99, .1f, 0xFFFFFFFF);
            int c = k % 3 == 0 ? AZ : k % 3 == 1 ? VIO : AMB;
            float back = Math.min(x - 1.0f, go * 1.7f);
            if (back > 0.3f) wake(m, x - 0.8f - back, up, side - sin(spread) * back, x - 0.8f, up, side, k % 2 == 0 ? 0.24f : 0.16f, c, fade);
            if (t > 2 && t < 6) glint(m, x + 1, up, side, 0.5f, LIGHT[c], 1 - Math.abs(t - 4) / 2);
        }
        sparks(m, 1.8f, 0.4f, 0, 2.6f, (t - 2) / 9, m.some(16, 8), 8, LIGHT[VIO], GLOW[AMB]);
    }

    // ------------------------------------------------------------------ 8 Ore Shard Shot: a block of ore at the shoulder cracks and one long splinter leaves it
    private static void oreShard(MagicMesh m, float t, float dur, float len) {
        float crack = smooth((t - 1.5f) / 5), mine = 1 - smooth((t - 9) / 5), made = ease(t / 2);
        float bx = 1.6f, by = 0.15f, bz = 1.35f;
        if (mine > 0) for (int k = 0; k < 8; k++) {                                            // the block in eight parts that fly apart
            float a = (k & 1) * 2 - 1, b = (k >> 1 & 1) * 2 - 1, c = (k >> 2) * 2 - 1, q = 0.2f + crack * 0.85f, s = 0.4f * made * mine;
            block(m, k % 3 == 0 ? AMB : k % 3 == 1 ? TEAL : MIXED, bx + a * q * 0.7f, by + b * q - crack * crack * 0.7f, bz + c * q, s, s, s, crack * 3 * a, crack * 4 * b, crack * 2 * c);
        }
        float flare = ease(t / 4) * (1 - smooth((t - 6) / 6));                                  // its own flare: two claws of splinters thrown wide to the sides
        for (int i = -3; i <= 3 && flare > 0; i++) {
            if (i == 0) continue;
            float side = Math.signum(i), a = 0.3f * (Math.abs(i) - 2), q = 0.9f + 1.0f * ease(t / 8);
            crystal(m, Math.abs(i) == 2 ? TEAL : BRASS, 1.9f, sin(a) * q, side * cos(a) * q, 0.55f, sin(a), side * cos(a), (Math.abs(i) == 2 ? 1.8f : 1.2f) * flare, 0.22f * flare, i);
        }
        float x = 1.8f + 1.6f * Math.max(0, t - 1), on = 1 - smooth((t - dur + 4) / 4), in = ease((t - 1) / 3), z = bz * (1 - in), y = by * (1 - in);
        if (x < len + 1.5f) {
            float big = 1 + x / 26;                                                             // grows as it goes
            shard(m, TEAL, x, y, z, 1, 0, 0, 4.0f * on * made * big, 0.85f * on * made * big, t * 0.6f);
            for (int k = 0; k < 4; k++) { float a = t * 0.8f + k * PI / 2, q = 1.35f * big * in; shard(m, k % 2 == 0 ? TEAL : BRASS, x - 0.7f, y + cos(a) * q, z + sin(a) * q, 1, cos(a) * 0.2f, sin(a) * 0.2f, 1.8f * on * made * big, 0.3f * on * big, a); }
            shard(m, BRASS, x - 0.5f, y + 0.34f, z + 0.18f, 1, 0.1f, 0.06f, 1.7f * on * made, 0.16f * on, -t * 0.6f);
            shard(m, BRASS, x - 0.9f, y - 0.32f, z - 0.2f, 1, -0.1f, -0.06f, 1.3f * on * made, 0.13f * on, t);
            wake(m, Math.max(1.4f, x - 9), y, z, x - 1.6f, y, z, 0.75f * big, TEAL, on);
            for (int side = -1; side <= 1; side += 2) wake(m, Math.max(1.4f, x - 7), y - 0.2f, z + side * 1.9f * big, x - 0.6f, y, z + side * 0.25f, 0.35f * big, BRASS, on);
            glint(m, x + 1.6f * big, y, z, 0.65f * big, LIGHT[TEAL], on * made);
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                                       // splinters peeling off to both sides
            float born = 1 + i * 0.6f, age = t - born; if (age < 0 || age > 10) continue;
            float at = 1.8f + 1.6f * (born - 1) + age * 0.35f, side = i % 2 == 0 ? 1 : -1, q = 0.6f + age * 0.3f, s = 1.2f * (1 - age / 10);
            if (at < len) shard(m, i % 3 == 0 ? TEAL : BRASS, at, -age * age * 0.012f + (i % 4 < 2 ? 0.25f : -0.25f), side * q, 1, 0, side * 0.6f, s, s * 0.24f, age + i);
        }
        puff(m, bx, by, bz, 0.6f + crack, DUST0, DUST1, 0.7f * (1 - smooth(t / 10)), 4, t);
    }

    // ------------------------------------------------------------------ 13 Geode Burst, thrown: a lumpy geode tumbles out with light in its seam
    /** Is the picture seen by the one it stands round? */
    private static boolean own(MagicMesh m) { return Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.6f; }
    private static void geodeFlight(MagicMesh m, float t, float dur, float len) {
        float x = 1.9f + 1.6f * t, on = x < len + 1 ? 1 - smooth((t - dur + 3) / 3) : 0, made = ease(t / 3), arc = sin(PI * clamp((x - 1.9f) / Math.max(1, len - 1.9f))) * 1.4f;
        boolean own = own(m); float near = own ? 1 - smooth((x - 3) / 9) : 0, z = (own ? 1.9f : 1.1f) * (1 - (own ? smooth(t / 9) : ease(t / 6))), y = 0.3f + arc - 1.5f * near;
        if (on > 0) {
            PaintFigure.rest(); PaintFigure.bend(1, 0, 0, -0.13f); PaintFigure.bend(2, 0, 0, 0.13f);
            float big = (1 + x / 30) * made * on * (own ? 0.3f + 0.7f * smooth((x - 2) / 8) : 1);
            NODULE.draw(m, x, y, z, 0.15f * big, PI / 2, t * 0.55f, -99, 99, .1f, 0xFFFFFFFF);
            m.halo(x, y, z, 1.9f * big, 1.9f * big, alpha(GLOW[VIO], 0.55f * on));
            for (int k = 0; k < 6; k++) { float a = k * TAU / 6 - t * 0.45f, q = 1.25f * big; crystal(m, k % 3 == 0 ? VIO : k % 3 == 1 ? AZ : ROSE, x - 0.2f, y + cos(a) * q, z + sin(a) * q, -0.35f, cos(a), sin(a), 0.95f * big, 0.24f * big, a); }
            glint(m, x + 0.3f, y + 0.55f, z, 0.55f, LIGHT[VIO], on * (0.5f + 0.5f * sin(t * 1.7f)));
        }
        for (int s = 0; s < 3; s++) {                                                          // three threads of light spun off it
            int n = m.some(14, 8); float tail = Math.max(1.9f, x - 7);
            if (on <= 0 || x - tail < 0.5f) break;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, at = mix(tail, x - 0.5f, f), a = at * 1.3f - t * 0.6f + s * TAU / 3, q = 2.2f - 1.2f * f; m.point(at, y + cos(a) * q, z + sin(a) * q, 0.18f * f + 0.07f, alpha(GLOW[s == 0 ? VIO : s == 1 ? AZ : ROSE], on * f)); }
            m.ribbon(RIBBON, false, 1, -t * 0.2f);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float born = i * 0.9f, age = t - born; if (age < 0 || age > 9) continue;
            float at = 1.9f + 1.6f * born, a = i * 2.4f, s = 1.2f * (1 - age / 9);
            if (at < len) shard(m, i % 2 == 0 ? VIO : AZ, at, 0.3f + cos(a) * (0.9f + age * 0.14f), sin(a) * (0.9f + age * 0.14f), 0.4f, cos(a), sin(a), s, s * 0.26f, age);
        }
        float c = own ? 0 : 1 - smooth(t / 8);
        for (int k = 0, n = m.some(7, 5); k < n; k++) { float a = k * TAU / n + t * 0.4f, q = 0.9f + t * 0.16f; block(m, k % 2 == 0 ? ORE + VIO : HOST, 1.9f, cos(a) * q, sin(a) * q, 0.3f * c, 0.3f * c, 0.3f * c, a, t * 0.3f, a); }
    }

    // ------------------------------------------------------------------ 1 Mineral Manifestation: blades of crystal break out one after another along the look
    private static void row(MagicMesh m, float t, float dur) {
        float sink = smooth((t - dur + 10) / 10);
        vein(m, 0.7f, 0, 10.2f, 0, 0.03f, 0.16f, VIO, clamp(t / 16), 7, 1 - sink);
        for (int k = 1; k <= 8; k++) {
            float born = k * 2, age = t - born; if (age < -1) continue;
            float x = k * 1.2f, z = (k % 2 == 0 ? 1.35f : -1.35f), g = ease((age + 1) / 3) * (1 - sink), h = 1.7f + k * 0.32f;
            int c = k % 5;
            block(m, ORE + c, x, 0.14f * g, z * 0.75f, 1.1f * g, 0.38f * g, 1.1f * g, k, 0.12f, 0.1f);
            float side = Math.signum(z);
            crystal(m, c, x - 0.15f, -0.1f, z * 0.6f, 0.45f, 1, side * 0.45f, h * g, 0.4f * g, k);
            crystal(m, (c + 2) % 5, x - 0.35f, -0.1f, z * 1.15f, 0.3f, 0.75f, side * 1.0f, h * 0.85f * g, 0.3f * g, k * 2);
            crystal(m, (c + 1) % 5, x - 0.1f, -0.1f, -z * 0.35f, 0.55f, 0.75f, -side * 0.8f, h * 0.55f * g, 0.19f * g, k * 3);
            chips(m, x, 0, z, 1.3f, 1.2f, 0.16f, age / 12, 5, k, 0);
            if (age >= 0 && age < 5) { glint(m, x + h * 0.38f, h * 0.8f, z, 0.65f, LIGHT[c], 1 - age / 5); puff(m, x, 0.3f, z, 0.5f + age * 0.12f, DUST0, DUST1, 0.6f * (1 - age / 5), k, t); }
        }
        float s = ease(t / 3) * (1 - smooth((t - 14) / 8));                                   // two fangs of it at the caster's sides
        for (int i = -1; i <= 1; i += 2) { sprout(m, TEAL, 0.5f, 0, i * 1.25f, 0.5f * i, 0.35f, 1.5f, 0.2f, s); sprout(m, AMB, 0.05f, 0, i * 1.55f, 1.2f * i, 0.5f, 0.9f, 0.14f, s); }
    }

    // ------------------------------------------------------------------ 9 Mineral Assault: square pillars of ore ram up out of the ground all at once and toss the rock
    private static void assault(MagicMesh m, float t, float dur) {
        float sink = smooth((t - dur + 8) / 8);
        for (int i = 0; i < 9; i++) {
            float x = i == 8 ? 8.8f : 2.0f + (i / 2) * 1.75f + (i % 2) * 0.7f, z = i == 8 ? 0 : (i % 2 == 0 ? 1 : -1) * (0.9f + i / 2 * 0.36f + rnd(i, 4) * 0.3f);
            float g = ease((t - x * 0.22f) / 2.5f) * (1 - sink), h = (i == 8 ? 4.4f : 1.8f + 1.2f * rnd(i, 9) + i * 0.24f) * g, w = i == 8 ? 1.1f : 0.74f;
            if (h < 0.05f) continue;
            float roll = (z > 0 ? -0.16f : z < 0 ? 0.16f : 0);
            block(m, HOST, x, h * 0.14f, z, w * 1.35f, h * 0.28f, w * 1.35f, 0.3f * i, 0, 0);
            block(m, ORE + i % 5, x, h * 0.42f, z - sin(roll) * 0.1f, w, h * 0.34f, w, 0.3f * i + 0.4f, 0, roll);
            block(m, i % 5, x, h * 0.68f, z - sin(roll) * 0.2f, w * 0.86f, h * 0.24f, w * 0.86f, 0.3f * i + 0.2f, 0, roll);
            block(m, (i + 3) % 5, x, h * 0.9f, z - sin(roll) * 0.3f, w * 0.64f, h * 0.24f, w * 0.64f, 0.3f * i + 0.8f, 0, roll);
            sprout(m, i % 5, x, h * 0.98f, z - sin(roll) * 0.3f, i * 2.4f, 0.15f, 0.8f, w * 0.26f, g);
            sprout(m, (i + 2) % 5, x, h * 0.3f, z, (z >= 0 ? 1.57f : -1.57f) + (i % 3 - 1) * 0.5f, 1.3f, 0.75f, 0.14f, g);
        }
        float e = (t - 1) / 18;
        for (int k = 0; k < 4; k++) chips(m, 1.8f + k * 2.1f, 0, 0, 2.0f, 3.4f, 0.3f, e, 5, k * 7, 0);
        for (int k = 0; k < 4; k++) dust(m, 1.8f + k * 2.1f, 0, 0, 1.4f, 0.55f, t / 16, 4, k * 3);
        for (int k = 0; k < 3; k++) vein(m, 0.6f, (k - 1) * 0.4f, 9.4f, (k - 1) * 2.6f, 0.03f, 0.09f, k == 0 ? AMB : k == 1 ? BRASS : ROSE, clamp(t / 4), k, 1 - sink);
    }

    // ------------------------------------------------------------------ 2 Mineral Field: a garden of seams and small growths between the three spires
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 14) / 14);
        for (int k = 0; k < 9; k++) {
            float a = k * TAU / 9 + 0.2f, x = cos(a) * r, z = sin(a) * r;
            vein(m, cos(a) * 0.4f, sin(a) * 0.4f, x, z, 0.03f, 0.12f, k % 5, ease((t - 1) / 14), k * 3, on);
            vein(m, x * 0.55f, z * 0.55f, cos(a + 0.55f) * r * 0.92f, sin(a + 0.55f) * r * 0.92f, 0.035f, 0.06f, (k + 2) % 5, ease((t - 10) / 14), k * 5, on);
        }
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float a = i * 2.39996f, q = r * (0.22f + 0.74f * (float) Math.sqrt((i + 0.5f) / n)), g = ease((t - 3 - q * 2) / 7) * on, pulse = 1 + 0.14f * Math.max(0, sin((t - q * 3) * TAU / 24));
            cluster(m, cos(a) * q, 0, sin(a) * q, (0.95f + 0.75f * rnd(i, 7)) * pulse, g, i % 5, i % 3 == 0 ? 3 : 2, i);
            if (i % 3 == 0) glint(m, cos(a) * q, 1.15f * g, sin(a) * q, 0.3f, LIGHT[i % 5], g * Math.max(0, sin(t * 0.21f + i * 1.7f)));
        }
        float beat = frac(t / 24);                                                             // the shards the spires pulse, a ring of them running out
        for (int i = 0, n = m.some(16, 9); i < n; i++) {
            float a = i * TAU / n + (int) (t / 24), q = 0.6f + r * ease(beat);
            shard(m, i % 5, cos(a) * q, 0.5f + 0.7f * sin(PI * beat), sin(a) * q, cos(a), 0.2f, sin(a), 0.85f * (1 - beat) * on * smooth(t / 4), 0.14f, i);
        }
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.05f, beat, alpha(GLOW[AZ], on));
    }

    // ------------------------------------------------------------------ 3 Mineral Domain: three rings of great crystals erupt outward, then draw the foes' magic home
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float sink = smooth((t - dur + 9) / 9);
        for (int ring = 0; ring < 3; ring++) {
            int n = m.some(ring == 0 ? 8 : ring == 1 ? 11 : 13, 6); float q = r * (ring == 0 ? 0.3f : ring == 1 ? 0.6f : 0.93f), born = ring * 3.5f, g = ease((t - born) / 5) * (1 - sink);
            if (g <= 0) continue;
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + ring * 0.4f + (rnd(i, ring) - 0.5f) * 0.2f, x = cos(a) * q, z = sin(a) * q, h = (ring == 0 ? 0.95f : ring == 1 ? 1.9f : 3.3f) * (0.75f + 0.5f * rnd(i, ring + 3));
                int c = (i + ring * 2) % 5;
                sprout(m, c, x, 0, z, a, ring == 0 ? 0.7f : 0.45f, h, h * 0.14f, g);
                sprout(m, (c + 1) % 5, x + cos(a + 2.2f) * 0.4f, 0, z + sin(a + 2.2f) * 0.4f, a + 0.9f, 0.7f, h * 0.5f, h * 0.09f, g);
                if (i % 2 == 0) block(m, ORE + c, x, 0.14f * g, z, 0.75f * g, 0.3f * g, 0.75f * g, a, 0.1f, 0.1f);
            }
        }
        for (int k = 0; k < 8; k++) vein(m, cos(k * TAU / 8) * 0.5f, sin(k * TAU / 8) * 0.5f, cos(k * TAU / 8 + 0.25f) * r, sin(k * TAU / 8 + 0.25f) * r, 0.03f, 0.14f, k % 5, ease(t / 8), k, 1 - sink);
        float drain = span(t, 14, 19, dur - 8, dur - 2);                                        // streams drawn back into him
        for (int k = 0; k < 7 && drain > 0; k++) {
            float a = k * TAU / 7 + 0.7f, x = cos(a) * r * 0.9f, z = sin(a) * r * 0.9f; int n = 14;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, s = 1 - f; m.point(x * s + cos(a + 1.57f) * sin(PI * f) * 1.2f, 1.2f * s + 0.5f * f + sin(PI * f) * 0.5f, z * s + sin(a + 1.57f) * sin(PI * f) * 1.2f, 0.02f + 0.09f * s * drain, alpha(GLOW[k % 5], drain * smooth(f * 5) * smooth(s * 4))); }
            m.ribbon(RIBBON, false, 2, -t * 0.12f);
            float f = frac(t * 0.07f + k * 0.37f), s = 1 - f;
            shard(m, k % 5, x * s + cos(a + 1.57f) * sin(PI * f) * 1.2f, 1.2f * s + 0.5f * f + sin(PI * f) * 0.5f, z * s + sin(a + 1.57f) * sin(PI * f) * 1.2f, -x, 0.4f, -z, 0.6f * drain * s, 0.12f, t * 0.4f);
        }
        dust(m, 0, 0, 0, r * 0.9f, 0.7f, t / 18, 12, 2);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r, t / 11, GLOW[VIO]);
    }
    /** The resonance round his body: a ring of splinters that widens and rises over heads. */
    private static void resonance(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, q = 1.1f + p * 0.5f * ease(e), on = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float a = i * TAU / n + e * 2.2f;
            shard(m, i % 5, cos(a) * q, 0.2f + 1.2f * ease(e) + 0.25f * sin(a * 3 + t * 0.3f), sin(a) * q, -sin(a) * 0.4f, 1, cos(a) * 0.4f, 0.65f * on * ease(t / 3), 0.11f * on, a);
        }
        ripple(m, 0, -0.4f, 0, 0, 1, 0, q * 1.25f, e * 1.3f, GLOW[AZ]); ripple(m, 0, 0.3f, 0, 0, 1, 0, q, e * 1.6f - 0.15f, GLOW[ROSE]);
        splinters(m, 0, 0.2f, 0, p * 1.4f, 0.45f, e, 18, 3, 1, -1);
    }

    // ------------------------------------------------------------------ 4 Mineral Guard (Nemean Armor): ore climbs the body: greaves, a breast of plates and a mane of crystal
    private static void armour(MagicMesh m, float t, float dur) {
        float end = smooth((t - dur + 8) / 8), on = 1 - end;
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.52f, in = ease((t - 2 - i % 3) / 7), q = mix(2.2f, 0.34f, in), c = cos(a), s = sin(a);
            block(m, i % 2 == 0 ? AMB : BRASS, c * q, 1.13f * in, s * q, 0.14f * on, 0.46f * on, 0.34f * on, -a, 0, 0);                  // breast and back plates
            block(m, HOST, c * q * 0.93f, 0.78f * in, s * q * 0.93f, 0.12f * on, 0.18f * on, 0.3f * on, -a, 0, 0);                    // belt
            block(m, i % 2 == 0 ? ORE + AMB : ORE + TEAL, c * q, 0.56f * in, s * q, 0.1f * on, 0.3f * on, 0.26f * on, -a, 0, 0);      // skirt
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, in = ease((t - 1) / 6); block(m, ORE + BRASS, cos(a) * 0.29f, 0.22f * in, sin(a) * 0.29f, 0.12f * on, 0.42f * on * in, 0.26f * on, -a, 0, 0); sprout(m, AMB, cos(a) * 0.34f, 0.34f, sin(a) * 0.34f, a, 1.0f, 0.34f, 0.07f, in * on); }
        for (int i = 0; i < 8; i++) {                                                           // the fan of crystal that opens behind him, parted so his head shows
            int k = i / 2; float a = (i % 2 * 2 - 1) * (0.62f + k * 0.42f) * ease((t - 8) / 9), l = (1.3f - k * 0.14f) * ease((t - 8 - k * 1.5f) / 6) * on;
            crystal(m, k % 3 == 0 ? AMB : k % 3 == 1 ? TEAL : VIO, -0.5f - 0.03f * k, 1.0f + cos(a) * 0.25f, sin(a) * 0.3f, -0.22f, cos(a), sin(a), l, 0.15f * on, a);
        }
        float mane = ease((t - 7) / 6) * on;                                                    // the lion's mane
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float a = i * TAU / n, c = cos(a), s = sin(a), l = (i % 2 == 0 ? 0.85f : 0.55f) * (1 + 0.05f * sin(t * 0.2f + i));
            crystal(m, i % 2 == 0 ? AMB : i % 4 == 1 ? BRASS : ROSE, c * 0.32f, 1.34f, s * 0.32f, c, i % 2 == 0 ? -0.12f : 0.34f, s, l * mane, 0.13f * mane, a);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                                         // the ground gives it up
            float a = i * TAU / n + 0.2f, g = ease(t / 5) * (1 - smooth((t - 14) / 10));
            sprout(m, i % 3 == 0 ? HOST : i % 3 == 1 ? AMB : TEAL, cos(a) * 1.5f, 0, sin(a) * 1.5f, a + PI, 0.45f, 1.25f, 0.2f, g);
            vein(m, cos(a) * 2.2f, sin(a) * 2.2f, cos(a) * 0.3f, sin(a) * 0.3f, 0.03f, 0.07f, AMB, ease(t / 8), i, 1 - smooth((t - 20) / 12));
        }
        chips(m, 0, 0, 0, 1.8f, 1.6f, 0.17f, t / 20, 10, 2, 0);
        chips(m, 0, 0.4f, 0, 1.9f, 1.2f, 0.18f, (t - dur + 8) / 8, 14, 6, 0);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.2f, (t - 8) / 12, GLOW[AMB]);
        glint(m, 0.45f, 1.2f, 0.35f, 0.5f, LIGHT[AMB], span(t, 9, 11, 12, 18));
        for (int i = 0; i < 3; i++) { float f = frac(t / 30 + i * 0.33f), a = i * 2.1f + (int) (t / 30 + i * 0.33f); glint(m, cos(a) * 0.55f, 0.5f + f, sin(a) * 0.55f, 0.22f, LIGHT[AMB], on * smooth(t / 12) * Math.max(0, sin(f * PI) - 0.4f)); }
    }

    // ------------------------------------------------------------------ 5 Crystal Spire: one great amethyst spire rams up, the ground cracks to the reach of its pulse
    private static void spireBirth(MagicMesh m, float t, float dur, float p) {
        float g = -1, s = Math.min(1.5f, p), stay = 1 - smooth((t - dur + 8) / 8), up = ease(t / 6) * stay;
        crystal(m, VIO, 0, g - 0.1f, 0, 0, 1, 0, 5.0f * s * up * (1 - 0.8f * smooth((t - 7) / 7)), 0.62f * s * up, t * 0.02f);      // it sinks into the real one
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.4f; sprout(m, i % 2 == 0 ? AZ : ROSE, cos(a) * 0.55f * s, g, sin(a) * 0.55f * s, a, 0.3f, 2.7f * s, 0.27f * s, ease((t - 2 - i) / 6) * stay); }
        for (int i = 0, n = m.some(10, 7); i < n; i++) {
            float a = i * TAU / n, q = 1.9f * s, c = ease((t - 4) / 6) * stay;
            sprout(m, i % 2 == 0 ? VIO : TEAL, cos(a) * q, g, sin(a) * q, a, 0.8f, 1.2f * s, 0.18f * s, c);
            block(m, ORE + VIO, cos(a) * q * 0.62f, g + 0.14f * c, sin(a) * q * 0.62f, 0.5f * c, 0.34f * c, 0.5f * c, a, 0.3f, 0.2f);
        }
        for (int k = 0; k < 8; k++) vein(m, 0, 0, cos(k * TAU / 8 + 0.2f) * 3.4f * s, sin(k * TAU / 8 + 0.2f) * 3.4f * s, g + 0.03f, 0.13f, k % 2 == 0 ? VIO : AZ, ease(t / 6), k, stay);
        chips(m, 0, g, 0, 3.2f * s, 3.0f, 0.26f, t / 22, 18, 4, g);
        dust(m, 0, g, 0, 2.6f * s, 0.6f, t / 18, 9, 6);
        ripple(m, 0, g + 0.15f, 0, 0, 1, 0, 3.4f * s, (t - 3) / 12, GLOW[VIO]);
        glint(m, 0, g + 4.0f * s * up, 0, 1.2f, LIGHT[VIO], span(t, 5, 7, 9, 12));
    }
    /** The spire's pulse, as often as it beats (every 24 ticks): shards jab out of the ground to the edge of its reach. */
    private static boolean falls(float dur) { return dur > 25 && dur < 27; }

    /** A spire comes apart: its splinters fly, the rest drops as ore round its foot. */
    private static void spireEnd(MagicMesh m, float t, float dur, float p, int colour) {
        float e = t / dur, g = -1;
        splinters(m, 0, 0.9f * p, 0, 2.2f * p, 1.0f, e, 14, 5, colour, g);
        chips(m, 0, 0, 0, 1.8f * p, 1.8f, 0.26f, e, 12, 4, g);
        dust(m, 0, g, 0, 1.5f * p, 0.5f, e, 7, 6);
        ripple(m, 0, g + 0.15f, 0, 0, 1, 0, 2.0f * p, e * 1.5f, GLOW[colour]);
    }

    /** What a thrown lance sends: 16 ticks the mark of the cast, 14 a body it goes through, 26 its end; the 22 as it leaves the hand are the flight's job. */
    private static void lance(MagicMesh m, float t, float dur, float p, int colour) {
        if (dur > 21 && dur < 23) return;
        if (dur > 15 && dur < 25) { flourish(m, t, dur, p, colour); return; }
        boolean end = dur > 25; float e = clamp(t / (end ? 20 : dur)), k = end ? 1 : 0.7f;
        splinters(m, 0, 0.1f, 0, 2.2f * k, 1.0f * k, e, end ? 14 : 9, 5, colour, -1);
        chips(m, 0, 0, 0, 1.7f * k, 1.2f, 0.22f * k, e, end ? 10 : 6, 3, -1);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 1.9f * k, e * 1.6f, GLOW[colour]);
        glint(m, 0, 0.2f, 0, 1.3f * k, LIGHT[colour], span(t, 0, 1, 3, 8));
    }

    private static void spirePulse(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), up = ease(e * 2.5f) * (1 - smooth((e - 0.5f) / 0.4f));
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = i * TAU / n, q = r * (i % 2 == 0 ? 1 : 0.72f); sprout(m, i % 2 == 0 ? VIO : AZ, cos(a) * q, 0, sin(a) * q, a, 0.55f, 1.8f, 0.26f, up); }
        ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.1f, e, GLOW[VIO]);
    }
    /** A spire of the garden breaking ground: a tall knot of mixed colours. */
    private static void gardenBirth(MagicMesh m, float t, float dur, float p) {
        float g = -1, stay = 1 - smooth((t - dur + 7) / 7), up = ease(t / 6) * stay;
        cluster(m, 0, g, 0, 3.0f * Math.min(1.4f, p), up, TEAL, 6, 3);
        chips(m, 0, g, 0, 2.2f, 2.2f, 0.22f, t / 20, 10, 9, g);
        dust(m, 0, g, 0, 1.6f, 0.45f, t / 15, 6, 1);
        glint(m, 0, g + 3.0f * up, 0, 0.8f, LIGHT[TEAL], span(t, 4, 6, 9, 14));
    }

    // ------------------------------------------------------------------ 7 Laevateinn: a great sword of ore is raised and swept over the cone before him
    private static void laevateinn(MagicMesh m, float t, float dur) {
        float swing = smooth((t - 4) / 7), made = ease(t / 4), gone = smooth((t - dur + 9) / 7), size = 0.069f * made * (1 - gone);
        float th = mix(-1.75f, 1.25f, swing), tip = mix(-0.75f, 0.16f, swing), y = mix(1.9f, 0.7f, swing);
        float hx = cos(th) * 0.7f, hz = sin(th) * 0.7f;
        PaintFigure.rest();
        BLADE.draw(m, hx, y, hz, size, PI / 2 - th, tip, -99, 99, .1f, 0xFFFFFFFF);
        float cut = span(t, 4.5f, 7, 13, 22);
        if (cut > 0) {
            int n = m.some(18, 10);
            for (int i = 0; i < n; i++) {                                                       // a flat sweep of light: bright at its rim, gone inward
                for (int c = 0; c < 4; c++) {
                    float f = (i + (c == 1 || c == 2 ? 1 : 0)) / (float) n, a = mix(-1.3f, th, f), q = c < 2 ? 7.1f : mix(6.8f, 3.4f, f);
                    corner(c, cos(a) * q, mix(1.7f, y, f), sin(a) * q); Q[c * 5 + 3] = 0.5f; Q[c * 5 + 4] = 0.5f;
                    C[c] = alpha(blend(GLOW[AZ], GLOW[VIO], f), c < 2 ? 0.85f * cut * f : 0);
                }
                m.face(SOFT, false, Q, C);
            }
            for (int i = 0; i <= n; i++) { float f = i / (float) n, a = mix(-1.3f, th, f); m.point(cos(a) * 7.1f, mix(1.7f, y, f), sin(a) * 7.1f, 0.001f + 0.16f * f * cut, alpha(LIGHT[AZ], cut * f)); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                        // splinters flung off its point
            float a = mix(-1.2f, 1.2f, (i + 0.5f) / n), born = 4 + 7 * (i + 0.5f) / n, age = t - born; if (age < 0 || age > 10) continue;
            float q = 6.0f + age * 0.28f;
            shard(m, i % 5, cos(a) * q, 1.3f + age * 0.14f - age * age * 0.02f + rnd(i, 2), sin(a) * q, -sin(a), 0.3f, cos(a), 0.8f * (1 - age / 10), 0.14f, age);
        }
        float crack = ease((t - 8) / 4) * (1 - gone);                                           // where the cone ends the ground splits and bristles
        for (int i = 0, n = m.some(11, 7); i < n && t > 8; i++) {
            float a = mix(-1.05f, 1.05f, i / (n - 1f)), x = cos(a) * 6.6f, z = sin(a) * 6.6f;
            sprout(m, i % 5, x, 0, z, a, 0.7f, 1.2f + 0.7f * rnd(i, 3), 0.23f, ease((t - 8 - Math.abs(i - n / 2f) * 0.4f) / 4) * (1 - gone));
            vein(m, cos(a) * 1.2f, sin(a) * 1.2f, x, z, 0.03f, 0.07f, i % 5, crack, i, 1 - gone);
        }
        dust(m, 4.0f, 0, 0, 3.0f, 0.55f, (t - 9) / 15, 7, 8);
        glint(m, cos(th) * 6.4f, y + 0.4f, sin(th) * 6.4f, 1.1f, LIGHT[PALE % 5], span(t, 3, 5, 9, 13));
        if (gone > 0 && gone < 1) for (int i = 0; i < 12; i++) { float q = 1 + i * 0.5f; block(m, i % 3 == 0 ? HOST : i % 5, hx + cos(th) * q, y * (1 - gone * gone) + rnd(i, 4) * 0.4f, hz + sin(th) * q, 0.34f * (1 - gone), 0.34f * (1 - gone), 0.34f * (1 - gone), i + gone * 3, gone * 4, i); }
    }

    // ------------------------------------------------------------------ 10 Ore Sight: seams run out through the ground, open into watching crystals, a hum answers
    private static void sight(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 10) / 10);
        for (int k = 0; k < 7; k++) {
            float a = k * TAU / 7, x = cos(a) * r, z = sin(a) * r, g = ease(t / 9); int c = k % 5;
            vein(m, cos(a) * 0.45f, sin(a) * 0.45f, x, z, 0.04f, 0.2f, c, g, k * 7, on);
            vein(m, x * 0.45f, z * 0.45f, cos(a + 0.45f) * r * 0.8f, sin(a + 0.45f) * r * 0.8f, 0.045f, 0.09f, c, ease((t - 4) / 9), k * 9, on);
            float eye = ease((t - 7) / 5) * on, bob = 0.12f * sin(t * 0.3f + k);
            block(m, ORE + c, x, 0.14f * eye, z, 0.55f * eye, 0.3f * eye, 0.55f * eye, a, 0, 0);
            shard(m, c, x, 1.55f * eye + bob, z, 0, 1, 0, 1.0f * eye, 0.26f * eye, t * 0.12f + k);              // a lodestone hanging over each seam end
            wake(m, x, 0.2f, z, x, 1.2f * eye + bob, z, 0.09f, c, eye);
            glint(m, x, 1.55f + bob, z, 0.55f, LIGHT[c], span(t, 9 + k, 12 + k, 16 + k, 22 + k));
        }
        for (int i = 0; i < 3; i++) { float e = frac(t / 14 - i * 0.33f); if (t > i * 4) ripple(m, 0, 0.15f + i * 0.03f, 0, 0, 1, 0, r * 1.1f, e, alpha(GLOW[i == 0 ? AMB : i == 1 ? TEAL : VIO], on)); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.39996f, q = r * (0.2f + 0.7f * rnd(i, 1)), f = frac(t / 22 + rnd(i, 2)); shard(m, i % 5, cos(a) * q, 0.1f + f * 1.8f, sin(a) * q, 0, 1, 0, 0.3f * sin(f * PI) * on * smooth(t / 6), 0.07f, a + t * 0.2f); }
    }

    // ------------------------------------------------------------------ 11 Talos Doll: ore flows up into a doll of his shape that stands where he was
    private static void doll(MagicMesh m, float x, float z, float size, float yaw, float t, float grown, float fall, float punch, float g) {
        if (grown <= 0 || fall >= 1) return;
        PaintFigure.rest();
        if (punch != 0) { PaintFigure.bend(2, -1.6f * Math.max(0, punch), 0, 0); PaintFigure.bend(3, -1.6f * Math.max(0, -punch), 0, 0); PaintFigure.bend(4, -0.4f * punch, 0, 0); PaintFigure.bend(5, 0.4f * punch, 0, 0); }
        TALOS.draw(m, x, g - fall * 0.6f, z, size, yaw, 0, -99, 40 * size * grown * (1 - fall) + fall * 0.6f, 0.12f, 0xFFFFFFFF);
    }
    private static void talos(MagicMesh m, float t, float dur) {
        float g = -1, grown = ease(t / 9), fall = smooth((t - dur + 12) / 12);
        doll(m, 0, 0, 0.066f, PI / 2, t, grown, fall, 0, g);
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                        // the cubes that pour up into it
            float e = clamp((t - i * 0.35f) / 8), a = i * 2.39996f + e * 2; if (e >= 1) continue;
            float q = mix(1.7f, 0.2f, e), s = 0.2f * (1 - e * 0.5f);
            block(m, i % 3 == 0 ? HOST : i % 3 == 1 ? ORE + TEAL : ORE + VIO, cos(a) * q, g + 2.0f * e * rnd(i, 3) + 0.1f, sin(a) * q, s, s, s, a, e * 5, i);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6; sprout(m, i % 2 == 0 ? TEAL : VIO, cos(a) * 0.95f, g, sin(a) * 0.95f, a, 0.55f, 0.75f, 0.13f, ease(t / 6) * (1 - fall)); vein(m, cos(a) * 2.0f, sin(a) * 2.0f, 0, 0, g + 0.02f, 0.08f, i % 2 == 0 ? TEAL : VIO, ease(t / 8), i, 1 - fall); }
        dust(m, 0, g, 0, 1.6f, 0.45f, t / 16, 8, 2);
        ripple(m, 0, g + 0.1f, 0, 0, 1, 0, 3.0f, (t - 6) / 14, GLOW[TEAL]);
        glint(m, 0.45f, g + 1.7f, 0, 0.6f, LIGHT[AMB], span(t, 9, 11, 14, 20));
        chips(m, 0, g + 0.9f, 0, 1.6f, 1.0f, 0.2f, (t - dur + 11) / 11, 14, 8, g);
    }

    // ------------------------------------------------------------------ 14 Talos Doll Army: a ring of dolls rises round him and punches outward together, twice a second
    private static void army(MagicMesh m, float t, float dur, float r) {
        float fall = smooth((t - dur + 10) / 10), hit = frac((t - 2) / 10);
        int n = m.some(6, 4);
        for (int i = 0; i < n; i++) {
            float a = (i + 0.5f) * TAU / n, grown = ease((t - i % 3) / 8), lunge = t > 9 ? sin(PI * clamp(hit * 2.2f)) : 0, q = r * 0.52f + lunge * 0.55f, x = cos(a) * q, z = sin(a) * q;
            doll(m, x, z, 0.06f, PI / 2 - a, t, grown, fall, lunge * (((int) ((t - 2) / 10) + i) % 2 == 0 ? 1 : -1), 0);
            sprout(m, i % 2 == 0 ? TEAL : VIO, cos(a + 0.52f) * r * 0.55f, 0, sin(a + 0.52f) * r * 0.55f, a + 0.52f, 0.5f, 0.8f, 0.15f, grown * (1 - fall));
            if (t > 9 && fall < 0.5f) {                                                         // the blow: a fist of ore thrown on ahead to the edge of the field
                float fly = clamp((hit - 0.12f) / 0.45f), fq = mix(q + 0.6f, r, ease(fly)), s = 0.42f * (1 - smooth((hit - 0.5f) / 0.25f)) * smooth(fly * 6);
                block(m, ORE + i % 5, cos(a) * fq, 1.05f, sin(a) * fq, s, s, s, -a, 0, 0);
                wake(m, cos(a) * (q + 0.3f), 1.05f, sin(a) * (q + 0.3f), cos(a) * fq, 1.05f, sin(a) * fq, 0.16f, i % 5, s * 2.4f);
                glint(m, cos(a) * r, 1.05f, sin(a) * r, 0.6f, LIGHT[i % 5], span(hit, 0.4f, 0.5f, 0.55f, 0.75f));
            }
        }
        for (int k = 0; k < 8; k++) vein(m, cos(k * TAU / 8) * 0.6f, sin(k * TAU / 8) * 0.6f, cos(k * TAU / 8 + 0.2f) * r, sin(k * TAU / 8 + 0.2f) * r, 0.03f, 0.1f, k % 2 == 0 ? TEAL : VIO, ease(t / 8), k, 1 - fall);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r, hit * 1.4f, alpha(GLOW[TEAL], 1 - fall));
        dust(m, 0, 0, 0, r * 0.62f, 0.45f, t / 14, 9, 3);
        chips(m, 0, 0.8f, 0, r, 1.4f, 0.22f, (t - dur + 10) / 10, 18, 5, 0);
    }

    // ------------------------------------------------------------------ 12 Heavy Armored Titan: a suit of ore many times his size builds up round him
    private static void titan(MagicMesh m, float t, float dur) {
        float build = smooth(t / 22), fall = smooth((t - dur + 16) / 16), size = 0.064f, top = 7.2f * build * (1 - fall);
        PaintFigure.rest();
        float breath = sin(t * 0.12f), stamp = t > 26 ? Math.max(0, sin(t * TAU / 40)) : 0;
        PaintFigure.bend(5, 0.02f * breath, 0, 0);                                              // torso
        PaintFigure.bend(6, -0.32f - 0.25f * stamp - 0.04f * breath, 0, 0.10f + 0.03f * breath); PaintFigure.bend(8, -0.32f - 0.25f * stamp - 0.04f * breath, 0, -0.10f - 0.03f * breath);
        PaintFigure.bend(7, -0.75f - 0.45f * stamp, 0, 0); PaintFigure.bend(9, -0.75f - 0.45f * stamp, 0, 0);
        if (top > 0.05f && (Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.6f)) for (int i = -1; i <= 1; i += 2) for (int k = 0; k < 3; k++) sprout(m, k, 3.2f + 0.7f * k, 0, i * (2.3f + 0.2f * k), i * 1.57f, 0.5f, (1.7f - 0.35f * k) * build * (1 - fall), 0.2f, 1);
        else if (top > 0.05f) SUIT.draw(m, -0.1f, 0, 0, size, PI / 2, 0, -99, top, 0.25f, 0xFFFFFFFF);
        for (int i = 0, n = m.some(22, 12); i < n; i++) {                                       // rock climbing into it as it builds
            float e = clamp((t - i * 0.8f) / 9), a = i * 2.39996f + e * 2.4f; if (e <= 0 || e >= 1) continue;
            float q = mix(3.4f, 1.0f, e), s = 0.45f * (1 - e * 0.6f);
            block(m, i % 3 == 0 ? ORE + i % 5 : HOST, cos(a) * q, 0.2f + 5.0f * e * rnd(i, 3), sin(a) * q, s, s, s, a, e * 5, i);
        }
        for (int i = 0; i < 2; i++) {
            float z = i == 0 ? 1.3f : -1.3f;
            for (int k = 0; k < 4; k++) sprout(m, (k + i) % 5, 0.2f + cos(k * PI / 2 + 0.7f) * 0.9f, 0, z + sin(k * PI / 2 + 0.7f) * 0.7f, k * PI / 2 + 0.7f, 0.6f, 0.9f, 0.16f, ease((t - 4) / 8) * (1 - fall));
        }
        for (int k = 0; k < 8; k++) vein(m, cos(k * TAU / 8) * 0.5f, sin(k * TAU / 8) * 0.5f, cos(k * TAU / 8 + 0.2f) * 3.8f, sin(k * TAU / 8 + 0.2f) * 3.8f, 0.03f, 0.12f, k % 5, ease(t / 10), k, 1 - smooth((t - 40) / 20));
        dust(m, 0, 0, 0, 3.0f, 0.8f, t / 26, 12, 4);
        dust(m, 0, 0, 0, 2.6f, 0.7f, (t - dur + 16) / 16, 10, 7);
        ripple(m, 0, 0.12f, 0, 0, 1, 0, 4.2f, (t - 20) / 14, GLOW[AMB]);
        chips(m, 0, 2.5f, 0, 3.6f, 1.5f, 0.42f, (t - dur + 16) / 16, 26, 3, 0);
        glint(m, 0.6f, 5.3f, 0, 1.4f, LIGHT[AMB], span(t, 22, 25, 29, 37));
    }

    // ------------------------------------------------------------------ 15 Colossal Ore Fist: a fist as big as a house bursts past him and ploughs the lane
    private static void fist(MagicMesh m, float t, float dur) {
        float go = smooth((t - 1) / 13), x = mix((Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.6f) ? 9.5f : 5.6f, 14.6f, go), y = mix(-0.8f, 2.95f, ease(t / 4)), made = 0.45f + 0.55f * ease(t / 4), gone = smooth((t - dur + 12) / 9), size = 0.092f * made * (1 - gone);
        PaintFigure.rest();
        KNUCKLE.draw(m, x, y, 0, size, PI / 2, -0.06f, -99, 99, .1f, 0xFFFFFFFF);
        chips(m, own(m) ? 8.5f : 3.6f, 0, 0, 3.0f, 2.6f, 0.45f, t / 14, 14, 4, 0);
        float back = Math.min(x, 10);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 0.5f; wake(m, x - back, y + cos(a) * 1.9f, sin(a) * 2.3f, x - 3.4f, y + cos(a) * 1.9f, sin(a) * 2.3f, 0.4f, i % 5, (1 - smooth((t - 11) / 8))); }
        for (int i = 0; i < 14; i++) {                                                          // the lane torn open on both sides
            float at = 1.6f + i / 2 * 2.1f + i % 2 * 0.6f, z = i % 2 == 0 ? 2.4f : -2.4f, born = at * 0.7f, g = ease((t - born) / 3) * (1 - smooth((t - dur + 12) / 12));
            sprout(m, i % 5, at, 0, z, i % 2 == 0 ? 1.2f : -1.2f, 0.75f, 1.0f + 0.8f * rnd(i, 1), 0.24f, g);
            block(m, HOST, at, 0.16f * g, z, 0.8f * g, 0.34f * g, 0.7f * g, i, 0.2f, 0.2f);
            chips(m, at, 0, z, 1.4f, 2.0f, 0.3f, (t - born) / 16, 2, i, 0);
        }
        for (int k = 0; k < 3; k++) { vein(m, 0.5f, 0, 15.8f, (k - 1) * 1.4f, 0.03f, 0.14f, k == 0 ? AMB : k == 1 ? BRASS : AZ, go, k, 1 - gone); dust(m, 3.5f + k * 4.5f, 0, 0, 2.0f, 0.75f, (t - 1 - k * 2.5f) / 18, 6, k); }
        float e = (t - 13) / 16;                                                                // the end of the drive
        splinters(m, 16.2f, 2.0f, 0, 4.2f, 1.2f, e, 20, 2, 0, 0);
        ripple(m, 17.2f, 2.2f, 0, 1, 0, 0, 4.0f, e * 1.3f, GLOW[AMB]); ripple(m, 14.5f, 0.15f, 0, 0, 1, 0, 3.2f, e, GLOW[BRASS]);
        glint(m, 17.4f, 2.4f, 0, 2.0f, LIGHT[AMB], span(t, 12, 14, 16, 22));
        if (gone > 0) chips(m, x - 0.5f, y - 0.4f, 0, 2.8f, 0.8f, 0.6f, (t - dur + 12) / 12, 26, 11, 0);
    }

    // ------------------------------------------------------------------ the impacts of the thrown things
    private static void shardHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = -1, up = ease(t / 3) * (1 - smooth((e - 0.6f) / 0.4f));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n; sprout(m, i % 2 == 0 ? TEAL : BRASS, cos(a) * 1.15f, g, sin(a) * 1.15f, a, 0.75f, i % 2 == 0 ? 3.4f : 2.2f, 0.42f, up); }
        sprout(m, TEAL, 0, g, 0, 1, 0.08f, 4.6f, 0.6f, up);                                    // one great splinter stands over its head
        splinters(m, 0, 0.6f, 0, 3.4f, 1.3f, e, 16, 5, TEAL, g);
        chips(m, 0, 0, 0, 2.6f, 2.4f, 0.32f, e, 12, 2, g);
        ripple(m, 0, g + 0.15f, 0, 0, 1, 0, 3.0f, e * 1.4f, GLOW[TEAL]);
        ripple(m, 0, 0.6f, 0, 1, 0, 0, 2.6f, e * 2.2f, GLOW[BRASS]);
        glint(m, 0, 1.2f, 0, 2.4f, LIGHT[TEAL], span(t, 0, 1, 3, 9));
    }
    private static void geodeHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = -1, reach = Math.min(5, 3 * p), open = ease((t - 1) / 4), stay = 1 - smooth((e - 0.65f) / 0.35f);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, -1.25f * open); PaintFigure.bend(2, 0, 0, 1.25f * open);
        NODULE.draw(m, 0, 0.9f - 0.9f * smooth((t - 2) / 7), 0, 0.165f * stay, PI / 2 + 0.5f, 0, -99, 99, .1f, 0xFFFFFFFF);
        for (int i = 0; i < 5; i++) { float a = i * 2.4f; sprout(m, i % 2 == 0 ? VIO : AZ, cos(a) * 0.4f, g + 0.5f, sin(a) * 0.4f, a, i == 0 ? 0.05f : 0.6f, i == 0 ? 4.6f : 3.0f, i == 0 ? 0.62f : 0.36f, ease((t - 2) / 4) * stay); }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                        // its crystals sprayed out to the edge of the blast, where they stick
            float a = i * 2.39996f, q = reach * (i % 3 == 0 ? 0.6f : 0.95f), f = ease((t - 1) / 7), x = cos(a) * q * f, z = sin(a) * q * f, y = mix(0.3f, g + 0.3f, f) + sin(PI * f) * (1.2f + rnd(i, 3));
            if (f < 0.999f) { shard(m, i % 2 == 0 ? VIO : i % 4 == 1 ? AZ : ROSE, x, y, z, cos(a), cos(PI * f) * 1.6f, sin(a), 1.7f * smooth(f * 5), 0.32f, a); wake(m, x * 0.6f, y * 0.7f + 0.1f, z * 0.6f, x, y, z, 0.11f, i % 2 == 0 ? VIO : AZ, 1 - f); }
            else sprout(m, i % 2 == 0 ? VIO : i % 4 == 1 ? AZ : ROSE, x, g, z, a, 0.55f, i % 2 == 0 ? 2.2f : 1.5f, 0.32f, stay);
        }
        chips(m, 0, 0, 0, reach * 0.7f, 1.5f, 0.26f, e, 10, 6, g);
        dust(m, 0, g, 0, reach * 0.65f, 0.5f, e * 1.5f, 7, 5);
        ripple(m, 0, g + 0.15f, 0, 0, 1, 0, reach * 1.1f, (t - 1) / 11, GLOW[VIO]);
        glint(m, 0, 1.2f, 0, 2.8f, LIGHT[VIO], span(t, 0, 1, 4, 10));
    }

    // ------------------------------------------------------------------ the frames
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case BOLT -> bolt(m, t, dur, len);
            case HARPE -> harpe(m, t, dur, len);
            case SHARD -> oreShard(m, t, dur, len);
            case GEODE -> geodeFlight(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case ROW -> row(m, t, dur);
            case ASSAULT -> assault(m, t, dur);
            case GARDEN -> garden(m, t, dur, r);
            case DOMAIN -> domain(m, t, dur, r);
            case GUARD -> armour(m, t, dur);
            case SPIRE -> spirePulse(m, t, dur, r);
            case LAEVA -> laevateinn(m, t, dur);
            case SIGHT -> sight(m, t, dur, r);
            case TITAN -> titan(m, t, dur);
            case ARMY -> army(m, t, dur, r);
            case FIST -> fist(m, t, dur);
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /**
     * The mineral book sends one shape both for the stones at the caster's feet on every cast (weak) and for its blows and growths (strong), so the strength sent says which this is.
     */
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case SPIRE -> { if (p < 0.8f) flourish(m, t, dur, p, VIO); else if (falls(dur)) spireEnd(m, t, dur, p, VIO); else spireBirth(m, t, dur, p); }
            case GARDEN -> { if (p < 0.8f) flourish(m, t, dur, p, TEAL); else if (falls(dur)) spireEnd(m, t, dur, p, TEAL); else gardenBirth(m, t, dur, p); }
            case DOMAIN -> { if (p < 1.5f) flourish(m, t, dur, p, VIO); else resonance(m, t, dur, p); }
            case SHARD -> { if (p < 0.55f) flourish(m, t, dur, p, TEAL); else shardHit(m, t, dur, p); }
            case GEODE -> { if (p < 0.9f) flourish(m, t, dur, p, VIO); else geodeHit(m, t, dur, p); }
            case BOLT -> lance(m, t, dur, p, AZ);
            case HARPE -> lance(m, t, dur, p, AMB);
            case ASSAULT -> flourish(m, t, dur, p, BRASS);
            case SIGHT -> flourish(m, t, dur, p, AMB);
            case TITAN -> flourish(m, t, dur, p, AMB);
            case ARMY -> flourish(m, t, dur, p, TEAL);
            case DOLL -> talos(m, t, dur);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ Ultimate: Vein Eruption
    /** Ore veins crawl over the whole field (0..170) and studs push up along them; at 170 every vein erupts, ring after ring, then the spikes break. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float e = t - 170, gone = 1 - smooth((t - dur + 8) / 7), g = 0.03f, reach = ease((t - 4) / 120);
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, px = 0, pz = 0; int c = i % 5;
            for (int j = 1; j <= 3; j++) { float q = reach * 3 - (j - 1); if (q <= 0) break; float aj = a + (j % 2 == 0 ? -0.16f : 0.16f), x = cos(aj) * r * j / 3, z = sin(aj) * r * j / 3;
                vein(m, px, pz, x, z, g, 0.6f + 0.4f * smooth((t - 130) / 40), c, Math.min(1, q), i * 5 + j, gone * (0.7f + 0.3f * sin(t * (t > 130 ? 0.9f : 0.25f) - j))); px = x; pz = z;
                if (q >= 1 && e < 0 && far(m, x, 0.3f, z) > 2) sprout(m, c, x, g, z, aj, 0.5f, 1.5f + 1.2f * smooth((t - 130) / 40), 0.3f, pop((t - 40 * j) / 8)); } }
        if (e < 0) return;
        for (int k = 0; k < 3; k++) { float b = e - 4 * k; if (b < 0) continue; int n = 6 + 3 * k; float o = r * (0.3f + 0.3f * k), up = pop(b / 4) * (1 - smooth((e - 34) / 6));
            for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f) / n + 0.7f * k, x = cos(a) * o, z = sin(a) * o; if (far(m, x, 1.5f, z) < 2.5f) continue;
                if (up > 0.03f) { sprout(m, (i + k) % 5, x, g, z, a, 0.18f, (7.0f - 1.3f * k) * (0.8f + 0.4f * rnd(i, k)), 0.75f - 0.12f * k, up); sprout(m, HOST, x + cos(a) * 0.6f, g, z + sin(a) * 0.6f, a, 1.0f, 1.5f, 0.3f, up); sprout(m, (i + k + 2) % 5, x - cos(a + 1.3f) * 0.6f, g, z - sin(a + 1.3f) * 0.6f, a + 2.5f, 0.7f, 2.0f, 0.22f, up);
                    if (b < 12) glint(m, x, g + 3.5f - k, z, 1.0f, LIGHT[(i + k) % 5], sin(PI * clamp(b / 12))); }
                if (e > 34) chips(m, x, g + 2, z, 1.6f, 1.2f, 0.3f, (e - 34) / 24, 5, i + 20 * k, g); }
            dust(m, 0, g + 0.2f, 0, o, 0.9f, b / 24, 10, 60 + k); }
    }
    private static float far(MagicMesh m, float x, float y, float z) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z; return (float) Math.sqrt(dx * dx + dy * dy + dz * dz); }
    private static float pop(float k) { k = clamp(k) - 1; return 1 + k * k * (2.7f * k + 1.7f); }
}
