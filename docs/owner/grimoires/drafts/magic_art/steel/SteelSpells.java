package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Steel Magic (Klaus Lunettes): dark polished steel. Every spell is its own forged thing: white-hot quarrels, a lance that comes back, a cannon, a drill, a castle wall, a coffin, a cage of blades,
 * saw gears, a chariot. The solid things are blocky Blender models (models.py), weapons point along +y, things with a face have it to +z.
 */
final class SteelSpells extends MagicArt {
    private static final String[] PAGES = {"steel_shot", "returning_lance", "obsidian_shot", "steel_spikes", "iron_maiden", "klaus_piercing_lance", "klaus_castle_wall", "klaus_spiral_lance", "klaus_thunder_arrow",
        "steel_needle", "steel_strike", "lance_vault", "steel_chariot", "steel_coffin", "restraining_steel", "steel_plating", "lance_downpour", "steel_blade_storm", "thousand_lances"};
    private static final int SHOT = 0, RETURNING = 1, CANNON = 2, SPIKES = 3, MAIDEN = 4, PIERCE = 5, CASTLE = 6, SPIRAL = 7, THUNDER = 8, NEEDLE = 9, STRIKE = 10, VAULT = 11, CHARIOT = 12, COFFIN = 13, BARS = 14,
        PLATING = 15, DOWNPOUR = 16, STORM = 17, THOUSAND = 18;
    private static final int KIT = NAMES.length - 1;
    private static final float PI = (float) Math.PI, TAU = 2 * PI;
    private static final PaintFigure LANCE = new PaintFigure("steel_lance", KIT), PIERCER = new PaintFigure("steel_piercer", KIT), RETURNER = new PaintFigure("steel_returner", KIT), DRILL = new PaintFigure("steel_drill", KIT),
        GEAR = new PaintFigure("steel_gear", KIT), BALL = new PaintFigure("steel_ball", KIT), BARREL = new PaintFigure("steel_barrel", KIT), WALL = new PaintFigure("steel_wall", KIT), GATE = new PaintFigure("steel_gate", KIT),
        TOWER = new PaintFigure("steel_tower", KIT), FIST = new PaintFigure("steel_fist", KIT), CAR = new PaintFigure("steel_chariot", KIT), LID = new PaintFigure("steel_lid", KIT), SHELL = new PaintFigure("steel_shell", KIT),
        FANG = new PaintFigure("steel_fang", KIT), BAR = new PaintFigure("steel_bar", KIT), PLATE = new PaintFigure("steel_plate", KIT), ARROW = new PaintFigure("steel_arrow", KIT), BOW = new PaintFigure("steel_bow", KIT),
        DART = new PaintFigure("steel_dart", KIT), PIN = new PaintFigure("steel_pin", KIT);

    private static final int DARK = 0xFF232A35, MID = 0xFF5A6675, LIGHT = 0xFFC2CEDB, SHINE = 0xFFF4F8FC, HOT = 0xFFFFC878, HOT1 = 0xFFFF7A2A, WHITE = 0xFFFFFFFF, VOLT = 0xFFFFE14A, VOLTDEEP = 0xFF8A6A00,
        SKY = 0xFFBFD8F4, DUST = 0xFF6F675C, PALEDUST = 0xFFCFC6B8;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** A figure that thins out: {@code k} 1 = whole; under it the sheet's own pixel order lets it come apart. */
    private static int tone(float k) { return (k >= 1 ? 255 : (int) (19 * clamp(k))) << 24 | 0xFFFFFF; }

    /** A weapon with its grip at x y z pointing along d, turned by {@code spin} about itself; {@code size} blocks a unit of its model. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float spin, float size, float k) {
        if (size <= 0.001f || k <= 0.03f) return;
        float l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        PaintFigure.rest(); PaintFigure.bend(0, 0, spin, 0);
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), (float) Math.acos(Math.max(-1, Math.min(1, dy / l))), -99, 99, 0.1f, tone(k));
    }

    /** A thing that stands on the ground at {@code floor}, its face turned to {@code yaw}, grown up out of it by {@code up} 0..1. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float floor, float z, float size, float yaw, float high, float up, float k) {
        if (up <= 0.02f || k <= 0.03f) return;
        float sunk = high * (1 - up);
        PaintFigure.rest();
        f.draw(m, x, floor - sunk, z, size, yaw, 0, sunk, 99, 0.04f, tone(k));
    }

    /** Sparks as off a grindstone: short hot lines that fly and fall. */
    private static void grind(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float size, float t, int many, int salt, float on) {
        if (on <= 0.03f) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(t * 0.11f + rnd(i, salt)), a = i * 2.4f + salt, w = 0.45f + 0.5f * rnd(i, salt + 1), dx = vx + cos(a) * w, dy = vy + sin(a) * w * 0.8f - 1.1f * f, dz = vz + sin(a * 1.7f) * w, d = size * f;
            m.streak(SOFT, false, x + dx * d, y + dy * d + 0.3f * d, z + dz * d, -dx * 0.22f * size, -dy * 0.22f * size, -dz * 0.22f * size, 0.045f * size, alpha(blend(0xFFFFF2C8, HOT1, f), on * (1 - f)), alpha(HOT1, 0));
        }
    }

    /** Splinters of steel that burst from a point and fall; {@code e} 0..1. */
    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float s) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, up = rnd(i, salt), d = reach * (0.35f + 0.75f * rnd(i, salt + 3)) * ease(e), px = x + cos(a) * d, py = y + up * reach * 0.8f * ease(e) - reach * 0.9f * e * e, pz = z + sin(a) * d,
                q = s * (1 - e * e), b = a * 3 + e * 9;
            point3(m, px, py, pz, cos(b) * q * 2.2f, sin(b * 0.7f) * q * 2.2f, sin(b) * q * 2.2f, q * 0.55f, q * 0.2f, 0.35f, 0.35f, 3, b, DARK, SHINE, 1);
        }
    }

    /** Clods of the ground thrown up. */
    private static void clods(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float s) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.3f + 0.8f * rnd(i, salt)) * ease(e);
            box(m, x + cos(a) * d, y + reach * (0.3f + rnd(i, salt + 1)) * e * (1 - e) * 2.2f, z + sin(a) * d, s * (1 - e * 0.7f), 0, 0, 0, s * (1 - e * 0.7f), 0, 0, 0, s * (1 - e * 0.7f), 0xFF33241A, 0xFF8A6A4A, 1);
        }
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float e, int seed, float t) {
        if (e > 0 && e < 1) puff(m, x, y, z, r * (0.6f + 0.8f * e), DUST, PALEDUST, 0.55f * (1 - e), seed, t);
    }

    private static void crack(MagicMesh m, float x, float z, float r, float turn, float left) { m.sign(CRACK, false, x, 0.02f, z, 0, 1, 0, r, turn, alpha(0xFF15100E, left)); }

    /** A band of cold steel light from one point to another, thick at its head. */
    private static void trail(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wide, int rgb, float left) {
        if (left < 0.03f) return;
        m.streak(SOFT, false, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, wide, alpha(rgb, 0), alpha(rgb, 0.8f * left));
        m.streak(RIBBON, false, x0 + (x1 - x0) * 0.35f, y0 + (y1 - y0) * 0.35f, z0 + (z1 - z0) * 0.35f, (x1 - x0) * 0.65f, (y1 - y0) * 0.65f, (z1 - z0) * 0.65f, wide * 0.35f, alpha(SHINE, 0), alpha(SHINE, 0.9f * left));
    }

    /** A glint of light on polished steel: a small star. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        if (left < 0.03f) return;
        m.sprite(SPARK, true, x, y, z, r, turn, alpha(SHINE, left)); m.sprite(SPARK, true, x, y, z, r * 0.55f, turn + 0.8f, alpha(SHINE, left));
    }

    /** How far right of the line a flying thing still is at x: it leaves past the shoulder and closes on the aim. */
    private static float side(float x, float wide) { return wide * (1 - smooth((x - 2) / 17)); }

    // ------------------------------------------------------------------ the casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case SPIKES -> spikes(m, t, dur, len);                                                         // sent from the feet along the ground
            case SHOT -> shot(m, t, dur, len, p);
            case RETURNING -> returning(m, t, dur, len, p);
            case CANNON -> cannon(m, t, dur, len, p);
            case PIERCE -> pierce(m, t, dur, len, p);
            case SPIRAL -> spiral(m, t, dur, len, p);
            case THUNDER -> thunder(m, t, dur, len, p);
            case NEEDLE -> needle(m, t, dur, len, p);
            case STRIKE -> strike(m, t, dur, len, p);
            case VAULT -> vaultUp(m, t, dur, len, p);
            case CHARIOT -> chariot(m, t, dur, len, p);
            case STORM -> storm(m, t, dur, len, p);
            case THOUSAND -> thousand(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Blazing Steel Shot: a white-hot quarrel as long as a man, a four-bladed star of molten steel round its head, leaves a six-sided forge flash past the shoulder and burns a hot streak behind it. Sent three times. */
    private void shot(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 0.6f, x = Math.min(L, 1.4f + 2.1f * t), left = 1 - smooth((t - dur + 1.2f) / 1.2f), size = 0.16f * k, z = side(x, 2.8f * k), y = side(x, 0.5f * k);
        float open = clamp(t / 5f), z0 = side(1.4f, 2.8f * k), y0 = side(1.4f, 0.5f * k);
        if (t < 6) {
            hoop(m, 1.6f, y0, z0, 1, 0, 0, (0.45f + 1.25f * ease(open)) * k, 0.13f * k * (1 - open), 0.06f * k, 0.5f, 6, HOT1, HOT, 1 - open * open);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, r0 = (0.4f + 1.2f * open) * k, r1 = r0 + 1.0f * k * (1 - open); m.streak(SPARK, false, 1.6f, y0 + cos(a) * r0, z0 + sin(a) * r0, 0, cos(a) * (r1 - r0), sin(a) * (r1 - r0), 0.16f * k, alpha(HOT1, 1 - open), alpha(0xFFFFF2C8, 1 - open)); }
            m.light(1.6f, y0, z0, 1.3f * k, HOT, 1 - open);
        }
        float tail = Math.max(0.9f, x - 11), zt = side(tail, 2.8f * k), yt = side(tail, 0.5f * k);
        m.streak(SOFT, false, tail, yt, zt, x - tail, y - yt, z - zt, 0.8f * k, alpha(HOT1, 0), alpha(HOT1, 0.85f * left));
        m.streak(RIBBON, false, tail, yt, zt, x - tail - 0.4f, y - yt, z - zt, 0.3f * k, alpha(HOT, 0), alpha(0xFFFFF2C8, left));
        put(m, DART, x, y, z, 1, 0, 0, t * 1.1f, size, left);
        for (int i = 0; i < 4; i++) {                                                               // what tells it from right behind: the molten vanes turning
            float a = i * PI / 2 + t * 0.9f, c = cos(a), d = sin(a);
            point3(m, x + 0.3f * k, y + c * 0.2f * k, z + d * 0.2f * k, -0.9f * k, c * 1.15f * k, d * 1.15f * k, 0.22f * k * left, 0.07f * k, 0.25f, 0.35f, 4, a, HOT1, 0xFFFFF2C8, left);
        }
        hoop(m, x - 0.3f, y, z, 1, 0, 0, 0.75f * k, 0.07f * k, 0.04f * k, t * 0.6f, 6, HOT1, 0xFFFFF2C8, left);
        m.light(x + 1.2f * k, y, z, 1.2f * k, HOT, 0.9f * left);
        for (int i = 0, n = m.some(18, 6); i < n; i++) {                                             // beads of molten steel drop off it
            float f = frac(t * 0.09f + i * 0.137f), bx = x - 0.5f - f * 5f; if (bx < 0.9f) continue;
            float a = i * 2.4f, r = 0.2f + 0.7f * f, q = 0.11f * k * (1 - f);
            box(m, bx, side(bx, 0.5f * k) + cos(a) * r - 1.1f * f * f, side(bx, 2.8f * k) + sin(a) * r, q, 0, 0, 0, q, 0, 0, 0, q, HOT1, 0xFFFFE6A0, left);
        }
    }

    /** Returning Lance: a lance with a point at both ends and two swept blades spins like a wheel as it flies, on a chain that pays out from the hand - so it comes home. */
    private void returning(MagicMesh m, float t, float dur, float L, float p) {
        // the way home is sent as a second cast that ends at the caster's eye: stop 4.6 short, so the point never enters the view
        float k = p / 1.4f, x = Math.max(1.8f, Math.min(L - 4.6f * k, 1.8f + 1.8f * t)), left = 1 - smooth((t - dur + 2) / 2), spin = t * 1.25f, z = side(x, 2.0f);
        float open = clamp(t / 4f);
        if (open < 1) hoop(m, 1.3f, 0, side(1.3f, 2.0f), 1, 0, 0, (0.4f + 1.3f * ease(open)) * k, 0.09f * k * (1 - open), 0.06f * k, spin, m.some(18, 10), DARK, LIGHT, 1 - open);
        for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(mix(0.5f, x - 1.3f * k, f), -0.5f * (1 - f) - 0.45f * sin(f * PI) * k + 0.09f * sin(f * 19 - t * 1.6f) * sin(f * PI), side(mix(0.5f, x - 1.3f * k, f), 2.0f) * smooth(f * 4) + 0.35f * (1 - f), 0.26f * k, alpha(0xFF8C9AAE, left)); }
        m.ribbon(CHAIN, false, Math.max(1, Math.round((x - 1.3f) / 0.75f)), 0);
        put(m, RETURNER, x, 0, z, 1, 0, 0, spin, 0.135f * k, left);
        for (int c = 0; c < 2; c++) {                                                              // the wheel the blades draw in the air
            for (int i = 0; i <= 12; i++) { float f = i / 12f, a = spin + c * PI - (1 - f) * 2.6f, r = 2.4f * k; m.point(x - 0.55f * k - (1 - f) * 2.2f, cos(a) * r, z + sin(a) * r, 0.45f * k * f, alpha(blend(0xFF4E78B8, SHINE, f), f * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        trail(m, Math.max(0.8f, x - 7), 0, side(Math.max(0.8f, x - 7), 2.0f), x - 1, 0, z, 0.5f * k, SKY, left);
        glint(m, x + 2.6f * k, 0, z, 0.8f * k, t * 0.2f, left);
    }

    /** Steel Cannon: a forged cannon on two toothed wheels stands out beside the shoulder, roars, and throws a banded ball of steel that bursts on what it meets. */
    private void cannon(MagicMesh m, float t, float dur, float L, float p) {
        float k = p, fire = 4, out = span(t, 0, 2.5f, 13, 17), kick = t < fire ? 0 : 0.6f * (float) Math.exp(-(t - fire) * 0.45f);
        float bx = 0.7f - kick, by = -0.55f, bz = 2.7f * k;
        put(m, BARREL, bx, by, bz, 1, 0.09f, -0.85f, 0, 0.088f * k * (0.6f + 0.4f * ease(t / 3)), out);
        for (int i = -1; i <= 1; i += 2) if (out > 0.03f) {                                        // the wheels it rests on
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -kick * 2);
            GEAR.draw(m, bx + 0.9f + i * 0.32f * k, by - 0.5f, bz - 0.38f * k + i * 0.76f * k, 0.042f * k, 0.42f, 0, -99, 99, 0.1f, tone(out));
        }
        float muzzle = bx + 2.15f * k, my = by + 0.23f, mz = bz - 1.83f * k, f = clamp((t - fire) / 7f);
        if (t >= fire && f < 1) {
            m.light(muzzle, my, mz, 2.2f * k * (1 - f), HOT, 1 - f);
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9, r = 0.35f + 1.3f * ease(f); m.streak(FLAME, false, muzzle, my, mz, 1.6f * ease(f) + 0.4f, cos(a) * r * k, sin(a) * r * k, 0.45f * k * (1 - f), alpha(0xFFFFE6A0, 1 - f), alpha(HOT1, 0)); }
            hoop(m, muzzle + 0.8f * f, my, mz, 1, 0, 0, (0.6f + 1.4f * ease(f)) * k, 0.14f * k * (1 - f), 0.07f, f, m.some(16, 10), MID, SHINE, 1 - f);
        }
        float e = clamp((t - fire) / 18f);
        if (t >= fire) for (int i = 0; i < 6; i++) { float a = i * 1.9f; puff(m, muzzle + 0.3f + e * (0.5f + 0.35f * i), my + cos(a) * 0.7f * ease(e) + 0.6f * e, mz + sin(a) * 0.9f * ease(e), (0.45f + 0.5f * e) * k, 0xFF4A4A50, 0xFFC8CCD2, 0.85f * (1 - e), i, t); }
        float hit = fire + Math.max(1, (L - muzzle) / 1.8f), x = Math.min(L, muzzle + 0.4f + 1.8f * (t - fire)), go = smooth((x - 3) / 9f);
        float y = mix(my, 0, go), z = mix(mz, 0, go);
        if (t >= fire && t < hit) {
            trail(m, Math.max(muzzle, x - 6), y, z, x, y, z, 0.85f * k, 0xFFB8C2CC, 1);
            PaintFigure.rest(); BALL.draw(m, x, y, z, 0.12f * k, t * 0.5f, t * 0.7f, -99, 99, 0.1f, WHITE);
            hoop(m, x - 0.5f, y, z, 1, 0, 0, 1.3f * k, 0.09f * k, 0.04f, t, m.some(14, 8), MID, SHINE, 1);
            for (int c = 0; c < 3; c++) { float a = t * 0.6f + c * TAU / 3; m.streak(RIBBON, false, x - 3.6f, y + cos(a) * 1.35f * k, z + sin(a) * 1.35f * k, 2.8f, -cos(a) * 0.15f, -sin(a) * 0.15f, 0.12f * k, alpha(SHINE, 0), alpha(SHINE, 0.9f)); }
        }
        float h = clamp((t - hit) / Math.max(4, dur - hit));
        if (t >= hit && h < 1) {
            float g = 1 - smooth((h - 0.6f) / 0.4f);
            m.light(L, 0, 0, 3.0f * k, HOT, clamp(1 - h * 2.2f));
            ripple(m, L - 0.2f, 0, 0, 1, 0, 0, 4.0f * k, h * 1.5f, SHINE); ripple(m, L - 0.5f, 0, 0, 1, 0, 0, 2.8f * k, h * 1.2f, HOT);
            splinters(m, L, 0, 0, 3.6f * k, h, 20, 5, 0.34f * k);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, d = 2.4f * k * ease(h); rock(m, L + 0.3f * ease(h), cos(a) * d + 0.3f * h - 1.4f * h * h, sin(a) * d, 0.55f * k * (1 - h * h), i + h * 7, DARK, LIGHT); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6; puff(m, L - 0.2f, cos(a) * 1.7f * ease(h), sin(a) * 1.7f * ease(h), (0.6f + 0.6f * h) * k, 0xFF4A4A50, 0xFFC8CCD2, 0.8f * (1 - h), i + 9, t); }
            grind(m, L - 0.3f, 0, 0, -0.8f, 0.2f, 0, 2.8f * k, t, 24, 9, g * (1 - h));
        }
    }

    /** Blazing Piercing Lance: a very long lance with a wide guard, hot with its own speed, punches past the shoulder and through, leaving rings of heated air behind it. */
    private void pierce(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 1.5f, size = 0.102f * k * (0.35f + 0.65f * ease(t / 2.5f)), tip = Math.min(L, 7.6f * k + 2.3f * Math.max(0, t - 1.5f)), left = 1 - smooth((t - dur + 3) / 3), guard = tip - 68 * size;
        float open = clamp(t / 5f), z = side(Math.max(guard, 1), 1.5f), z0 = side(1.2f, 1.5f);
        if (open < 1) {
            ripple(m, 1.0f, 0, z0, 1, 0, 0, 2.4f * k, open, HOT1);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8, r = 0.6f + 1.5f * ease(open); m.streak(FLAME, false, 1.1f, cos(a) * r * k, z0 + sin(a) * r * k, -0.3f, cos(a) * 0.9f * (1 - open), sin(a) * 0.9f * (1 - open), 0.3f * k * (1 - open), alpha(0xFFFFE6A0, 1 - open), alpha(HOT1, 0)); }
        }
        for (int i = 1; i < 10; i++) {                                                             // rings of heated air where it has been
            float at = i * 3.0f, age = (tip - at) / 2.3f; if (age < 0 || at > L) continue;
            float e = age / 9f; if (e < 1) hoop(m, at, 0, side(at, 1.5f), 1, 0, 0, (0.7f + 1.3f * ease(e)) * k, 0.14f * k * (1 - e), 0.04f, i, m.some(14, 8), HOT1, HOT, (1 - e) * left);
        }
        trail(m, 0.8f, 0, side(0.8f, 1.5f), Math.max(0.9f, guard), 0, z, 0.55f * k, HOT1, left);
        put(m, PIERCER, guard, 0, z, 1, 0, -(z - side(tip, 1.5f)) / Math.max(1, tip - guard), t * 0.5f, size, left);
        float zt = side(tip, 1.5f);
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring(f * 3.8f * k, (0.12f + 1.15f * f) * k, alpha(blend(0xFFFFF2C8, HOT1, f * 1.5f), (i == 8 ? 0 : 0.85f * (1 - f)) * left)); }
        m.turned(FLAME, false, tip + 0.4f, 0, zt, -1, 0, 0, 12, 3, 1.2f, -t * 0.17f, t * 0.04f, 0.15f, EVEN);
        m.light(tip, 0, zt, 1.2f * k, HOT, left);
        for (int c = 0; c < 3; c++) { float a = c * TAU / 3 + t * 0.9f; m.streak(RIBBON, false, tip - 7, cos(a) * 1.25f * k, zt + sin(a) * 1.25f * k, 5.4f, -cos(a) * 0.4f, -sin(a) * 0.4f, 0.11f * k, alpha(HOT1, 0), alpha(HOT, left)); }
        grind(m, tip - 0.2f, 0, zt, -1.0f, 0.1f, 0, 2.0f * k, t, 18, 11, left);
    }

    /** Violent Spiral Lance: a drill as big as a man winds up beside the shoulder and grinds forward, three white threads of torn air wound round it. */
    private void spiral(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 2f, size = 0.103f * k * (0.35f + 0.65f * ease(t / 3f)), tip = Math.min(L + 0.6f, 7.6f * k + 1.9f * Math.max(0, t - 3)), foot = tip - 60 * size, left = 1 - smooth((t - dur + 2.5f) / 2.5f), spin = t * 1.1f;
        float open = clamp(t / 6f), z = side(Math.max(1.5f, foot), 2.0f);
        if (open < 1) {
            hoop(m, 1.2f, 0, side(1.2f, 2.0f), 1, 0, 0, (1.0f + 1.3f * ease(open)) * k, 0.15f * k * (1 - open * open), 0.09f * k, spin, m.some(22, 12), DARK, SHINE, 1 - open * open);
            grind(m, 1.4f, 0, side(1.4f, 2.0f), -0.2f, 0, 0, 2.4f * k, t, 26, 2, 1 - open);
        }
        put(m, DRILL, foot, 0, z, 1, 0, 0, spin, size, left);
        if (left > 0.03f) {                                                                        // the toothed wheel that drives it
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -spin * 0.8f);
            GEAR.draw(m, foot - 2 * size, 0, z, 0.075f * k * (0.35f + 0.65f * ease(t / 3f)), PI / 2, 0, -99, 99, 0.1f, tone(left));
        }
        int n = m.some(24, 12);
        for (int c = 0; c < 3; c++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, x = mix(Math.max(0.9f, foot - 6), tip - 0.6f, f), a = c * TAU / 3 + spin * 1.0f - x * 0.8f, r = (x > foot ? mix(1.7f, 0.35f, clamp((x - foot) / (tip - foot))) : mix(2.3f, 1.7f, f)) * k;
                float zz = x > foot ? z : side(x, 2.0f);
                m.point(x, cos(a) * r, zz + sin(a) * r, 0.14f * k * smooth(f * 3) * (1 - f * f * 0.6f), alpha(blend(SKY, SHINE, f), 0.85f * left * smooth(f * 4)));
            }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        for (int i = 1; i < 6; i++) { float at = i * 4.0f, age = (tip - at) / 1.9f; if (age > 0 && age < 8 && at < L) ripple(m, at, 0, side(at, 2.0f), 1, 0, 0, 2.6f * k, age / 8f, SHINE); }
        grind(m, tip - 0.1f, 0, z, -0.9f, 0.2f, 0, 2.3f * k, t, 22, 4, left * clamp((t - 3) / 2f));
        m.light(tip, 0, z, 0.8f * k, SKY, 0.8f * left);
    }

    /** Thunder Arrow: a steel launcher spreads its limbs, and a great winged arrow leaves it wrapped in lightning, crossing the whole field at once; feathers and bolts hang in its wake. */
    private void thunder(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 1.2f, loose = 3, go = clamp((t - loose) / 8f), left = 1 - smooth((t - dur + 4) / 4), bow = span(t, 0, 1.5f, 6, 9);
        float nock = 4.0f * k - 0.5f * smooth(t / loose), x = t < loose ? nock : mix(nock, Math.max(nock, L - 4.4f * k), go * (2 - go) * 0.5f + go * 0.5f);
        for (int s = -1; s <= 1; s += 2) put(m, BOW, 2.6f, -0.3f, 0, 1, 0, 0, s * 0.66f, 0.072f * k * (0.6f + 0.4f * ease(t / 2)), bow);                 // its limbs stand out to both sides
        if (t < loose + 1) {                                                                        // the four bowstrings drawn back to the nock
            float a = 0.072f * k, back = 2.6f - 16 * a, pull = t < loose ? x - 28 * size(k) : back;
            for (int c = 0; c < 4; c++) { float sz = (c < 2 ? 1 : -1) * 41 * a * cos(0.66f), sy = (c == 0 || c == 3 ? 1 : -1) * 41 * a * sin(0.66f); m.streak(RIBBON, false, back, sy - 0.3f, sz, pull - back, -sy, -sz, 0.06f, VOLT, SHINE); }
        }
        float flap = 0.45f * sin(t * 1.3f) - 0.1f, wings = 1 - smooth((t - dur + 4) / 4);
        if (wings > 0.03f) {
            PaintFigure.rest(); PaintFigure.bend(1, 0, flap, 0); PaintFigure.bend(2, 0, -flap, 0);
            ARROW.draw(m, x, 0, 0, size(k), PI / 2, PI / 2, -99, 99, 0.1f, tone(wings));
        }
        if (t >= loose) {
            float end = x + 4.4f * k, from = 1.6f, on = left;
            for (int c = 0; c < 2; c++) arc(m, from, 0, 0, Math.max(from + 0.5f, end), 0, 0, Math.min(34, (int) (L * 0.9f)), (0.9f + 0.7f * c) * k, (0.13f - 0.05f * c) * k, (int) (t / 2) * 3 + c * 11, 1, on, VOLTDEEP, VOLT, WHITE);
            trail(m, from, 0, 0, end, 0, 0, 0.55f * k, VOLT, left);
            for (int i = 0, n = m.some(16, 6); i < n; i++) {                                        // steel feathers left in the wake
                float at = 3 + (L - 4) * (i + 0.5f) / n; if (at > x) continue;
                float age = clamp((t - loose - 0.2f * i) / 10f), a = i * 2.4f, r = (0.5f + 1.2f * ease(age)) * k;
                point3(m, at, cos(a) * r - 1.4f * age * age, sin(a) * r, -0.7f * k, 0.25f * sin(a + t * 0.4f), 0.25f * cos(a + t * 0.3f), 0.14f * k * (1 - age), 0.03f, 0.45f, 0.18f, 4, a + t * 0.3f, 0xFF8EA2C4, WHITE, 1);
            }
        }
        for (int i = 0; i < 3; i++) { int s = (int) (t / 2) * 5 + i; float a = rnd(i, s) * TAU, r = (1.0f + 0.8f * rnd(i, s + 1)) * k; arc(m, x, 0, 0, x - 1.2f * rnd(i, s + 2), cos(a) * r, sin(a) * r, 7, 0.45f * k, 0.05f * k, s, 1, left, VOLTDEEP, VOLT, WHITE); }
        if (t >= loose && t < loose + 6) { float e = (t - loose) / 6f; ripple(m, 2.6f, 0, 0, 1, 0, 0, 2.6f * k, e, VOLT); m.light(2.6f, 0, 0, 1.8f * k, VOLT, 1 - e); }
        m.light(x + 4 * k, 0, 0, 1.2f * k, VOLT, left);
    }
    private static float size(float k) { return 0.092f * k; }

    /** Steel Needle: one great needle, eye and all, flies askew past the shoulder to the end of the line, pulling a thick thread that whips behind it and leaves cross-stitches in the air. */
    private void needle(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 1.2f, grow = ease(t / 2), size = 0.105f * k * (0.4f + 0.6f * grow), tip = Math.min(L + 0.5f, 7.8f * k + 3.4f * Math.max(0, t - 2)), foot = tip - 45 * size, left = 1 - smooth((t - dur + 5) / 5);
        float open = clamp(t / 7f), z = side(Math.max(1.5f, foot), 1.8f), eyex = foot - 24 * size * 0.5f, ahead = 1 - smooth((tip - 8) / 8);
        if (open < 1) { glint(m, 1.8f, 0, side(1.8f, 1.8f), 2.2f * k * (1 - open), t * 0.1f, 1 - open); ripple(m, 1.8f, 0, side(1.8f, 1.8f), 1, 0, 0, 2.4f * k, open, SHINE); }
        put(m, PIN, foot + 0.8f * size, 0, z, 1, 0.22f * ahead, -0.42f * ahead, t * 0.25f, size, left);
        m.streak(SOFT, false, foot, 0, z, tip - foot, 0, side(tip, 1.8f) - z, 0.55f * k, alpha(SKY, 0.1f * left), alpha(SKY, 0.65f * left));
        for (int o = 0; o < 2; o++) {                                                              // the thread it pulls, dark under light
            for (int i = 0; i <= 18; i++) { float f = i / 18f, x = mix(0.9f, Math.max(1, eyex), f); m.point(x, 0.9f * sin(x * 0.95f - t * 0.8f) * sin(f * PI), side(x, 1.8f) + 0.9f * cos(x * 0.95f - t * 0.8f) * sin(f * PI), (o == 0 ? 0.19f : 0.09f) * k, alpha(o == 0 ? 0xFF3C5478 : 0xFFF4F8FF, left * (0.35f + 0.65f * f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 1; i <= 6; i++) {                                                             // the stitches left behind, high and low by turns
            float at = 2.2f + (L - 3) * i / 7f, age = t - 2 - (at - 7.8f) / 3.4f; if (tip < at || age < 0) continue;
            float e = age / 12f; if (e >= 1) continue;
            float a = (0.3f + 0.4f * ease(e * 3)) * k, sy = (i % 2 == 0 ? 0.55f : -0.35f) * k, sz = side(at, 1.8f) + (i % 2 == 0 ? -0.7f : 0.7f) * k, fade = (1 - e * e) * left;
            for (int c = -1; c < 2; c += 2) {
                m.streak(RIBBON, false, at, sy - a, sz - c * a, 0, 2 * a, c * 2 * a, 0.15f * k, alpha(0xFF3C5478, fade), alpha(0xFF3C5478, fade));
                m.streak(RIBBON, false, at - 0.02f, sy - a * 0.9f, sz - c * a * 0.9f, 0, 1.8f * a, c * 1.8f * a, 0.07f * k, alpha(WHITE, fade), alpha(SHINE, fade));
            }
        }
        glint(m, tip + 0.2f, 0, z, 1.3f * k, t * 0.3f, left);
        float h = clamp((t - 3) / 10f); if (h > 0 && h < 1) { splinters(m, L, 0, 0, 2.6f * k, h, 11, 3, 0.26f * k); ripple(m, L, 0, 0, 1, 0, 0, 2.6f * k, h, SHINE); glint(m, L, 0, 0, 2.6f * k * (1 - h), 0.4f, 1 - h); }
    }

    /** Steel Strike: a gauntlet as big as a shield swings out past the right shoulder and lands a punch that breaks a ring of plate and dirt out of the air. */
    private void strike(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 0.875f, s = ease(t / 4f), left = 1 - smooth((t - dur + 5) / 5), back = smooth((t - 7) / 7f);
        float x = mix(0.2f, L - 1.3f, s) - 1.0f * back, y = mix(-0.75f, 0.05f, s), z = 2.0f * k * (1 - s) * (1 - s) + 1.1f * sin(s * PI) * k + 0.75f * s;
        float dz = -0.95f + 0.4f * s, dy = 0.18f * (1 - s);
        put(m, FIST, x, y, z, 1, dy, dz, 1.15f, 0.108f * k * (0.7f + 0.3f * ease(t / 2)), left);
        for (int i = 0; i <= 10; i++) { float f = i / 10f, q = s * f; m.point(mix(0.0f, L - 1.4f, q), mix(-0.75f, -0.15f, q), 1.7f * k * (1 - q) * (1 - q) + 0.45f * sin(q * PI) * k, 0.55f * k * f, alpha(blend(MID, SHINE, f), 0.75f * f * (1 - smooth((t - 4) / 4)))); }
        m.ribbon(SOFT, false, 0, 0.5f);
        for (int c = -1; c <= 1; c++) { float q = c * 0.42f * k; trail(m, Math.max(0.2f, x - 2.6f), y + q, z + 0.3f + q * 0.4f, x - 0.4f, y + q, z, 0.06f * k, SKY, 1 - smooth((t - 4) / 3)); }
        float h = clamp((t - 3.5f) / 10f);
        if (h > 0 && h < 1) {
            float at = L - 0.1f;
            m.light(at, -0.1f, 0, 1.8f * k, HOT, clamp(1 - h * 2.6f));
            ripple(m, at, -0.1f, 0, 1, 0, 0, 2.4f * k, h, SHINE); ripple(m, at - 0.35f, -0.1f, 0, 1, 0, 0, 1.6f * k, h * 1.3f, MID);
            for (int i = 0, n = m.some(10, 5); i < n; i++) {                                        // plates broken off flying outward
                float a = i * TAU / n + 0.2f, d = (0.5f + 1.7f * ease(h)) * k, q = 0.24f * k * (1 - h * h), c = cos(a), e = sin(a);
                box(m, at + 0.4f * ease(h), -0.1f + c * d - 0.8f * h * h, e * d, q * 0.25f, 0, 0, 0, c * q, e * q, 0, -e * q * 0.6f, c * q * 0.6f, DARK, SHINE, 1);
            }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(SPARK, false, at, -0.1f + cos(a) * 0.4f, sin(a) * 0.4f, 0.2f, cos(a) * 2.2f * k * ease(h), sin(a) * 2.2f * k * ease(h), 0.13f * k * (1 - h), alpha(SHINE, 0), alpha(WHITE, 1 - h)); }
            clods(m, at, -1.5f, 0, 1.8f * k, h, 8, 3, 0.11f * k);
        }
    }

    /** Lance Vault, the take-off: a long lance is planted and the leap swings over it in a great arc of air. */
    private void vaultUp(MagicMesh m, float t, float dur, float L, float p) {
        float e = smooth(t / (0.85f * dur)), left = 1 - smooth((t - dur + 4) / 4), ground = -1.55f, foot = Math.min(3.2f, 0.45f * L + 0.8f), lean = -0.75f + 1.55f * e, long_ = 3.9f;
        float ux = sin(lean), uy = cos(lean), size = long_ / 54f;
        put(m, LANCE, foot + ux * long_ * 0.78f, ground + uy * long_ * 0.78f, 1.05f, -ux, -uy, 0, t * 0.1f, size * 1.25f, left);
        if (t < 9) { float h = t / 9f; ripple(m, foot, ground + 0.05f, 1.05f, 0, 1, 0, 1.6f, h, SHINE); clods(m, foot, ground, 1.05f, 1.3f, h, 8, 1, 0.1f); dust(m, foot, ground + 0.3f, 1.05f, 0.7f, h, 2, t); }
        for (int s = -1; s <= 1; s++) {                                                            // the arc of the leap
            for (int i = 0; i <= 16; i++) { float f = i / 16f * e, x = L * f, y = -0.5f + 2.6f * f * (1 - f) * 2 - 0.4f * f; m.point(x, y + s * 0.3f, 1.0f * sin(f * PI) + s * 0.25f, (s == 0 ? 0.26f : 0.08f) * smooth(i / 8f), alpha(s == 0 ? SKY : SHINE, left * (i / 16f))); }
            m.ribbon(s == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
    }

    /** Steel Chariot: a war chariot with bladed wheels and a ram tears along the line, throwing sparks from both rims, and falls apart into plates at its end. */
    private void chariot(MagicMesh m, float t, float dur, float L, float p) {
        float k = p, e = clamp(t / (0.72f * dur)), x = mix(2.6f, Math.max(2.6f, L + 3.5f), e * 0.75f + e * e * 0.25f), left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), ground = -1.0f, size = 0.095f * k;
        float roll = x / (8 * size);
        if (left > 0.03f) {
            PaintFigure.rest(); PaintFigure.bend(1, roll, 0, 0); PaintFigure.bend(2, roll, 0, 0);
            CAR.draw(m, x, ground + 1 * size, 0, size * (0.6f + 0.4f * ease(t / 2)), PI / 2, 0, -99, 99, 0.1f, tone(left));
        }
        for (int s = -1; s <= 1; s += 2) {
            float z = s * 12.5f * size;
            trail(m, 0.6f, ground + 0.08f, z, x - 0.3f, ground + 0.08f, z, 0.13f * k, HOT1, 1 - smooth((t - dur + 4) / 4));
            grind(m, x - 0.6f, ground + 0.15f, z, -1.1f, 0.5f, s * 0.2f, 1.8f * k, t + s, 16, 6 + s, left);
            trail(m, Math.max(0.5f, x - 5), ground + 1.0f * k, s * 1.4f * k, x - 0.5f, ground + 1.0f * k, s * 1.4f * k, 0.09f * k, SKY, left);
        }
        for (int i = 0; i < 7; i++) { float at = 1.6f + (L - 1) * i / 7f, age = clamp((t - i * 0.9f) / 8f); if (x > at) dust(m, at, ground + 0.3f, (i % 2 == 0 ? 0.6f : -0.6f) * k, 0.55f * k, age, i, t); }
        float h = clamp((t - 0.7f * dur) / (0.3f * dur)); if (h > 0) { splinters(m, x, ground + 0.7f, 0, 2.2f * k, h, 14, 8, 0.2f * k); ripple(m, x + 1.2f, ground + 0.05f, 0, 0, 1, 0, 2.4f * k, h, SHINE); }
    }

    /** Steel Blade Storm: seven toothed steel wheels spin out in a wide fan, each dragging the curve it cut. */
    private void storm(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 2.25f, left = 1 - smooth((t - dur + 4) / 4), go = ease(t / (0.8f * dur));
        float open = clamp(t / 6f);
        if (open < 1) { ripple(m, 1.6f, -0.2f, 0, 1, 0, 0, 2.6f * k, open, SHINE); grind(m, 1.6f, -0.2f, 0, 0.3f, 0, 0, 2.0f * k, t, 24, 12, 1 - open); }
        for (int i = 0; i < 7; i++) {
            float side = (i - 3) / 3f, a = side * 0.9f, d = 1.6f + Math.max(0, L - 1.6f) * go * (1 - 0.14f * ((i * 3) % 4)), x = cos(a) * d * 0.98f, z = sin(a) * d, y = -0.45f + 0.5f * ((i % 3) - 1) * go;
            float size = (i % 2 == 0 ? 0.052f : 0.041f) * k * (0.4f + 0.6f * ease(t / 3)), tip = i % 2 == 0 ? -0.55f : 0.35f;
            if (left > 0.03f) {
                PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * (i % 2 == 0 ? 1.3f : -1.3f) + i);
                GEAR.draw(m, x, y, z, size, PI / 2 - a * 0.6f, tip, -99, 99, 0.1f, tone(left));
            }
            for (int j = 0; j <= 9; j++) { float f = j / 9f, q = d * (0.25f + 0.75f * f), b = a * (0.3f + 0.7f * f * f); m.point(cos(b) * q, mix(-0.4f, y, f), sin(b) * q, 0.3f * k * f * f, alpha(blend(MID, SHINE, f), left * f * 0.8f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            for (int c = 0; c < 2; c++) {                                                          // the edge of its spin
                for (int j = 0; j <= 7; j++) { float f = j / 7f, g = t * 1.1f + c * PI + i + f * 2.2f, r = 17 * size; m.point(x + 0.3f * r * sin(g), y + r * cos(g), z + r * sin(g), 0.07f * k * sin(f * PI), alpha(SHINE, left * f)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
    }

    /** Thousand Lances: pages shed from the grimoire and lance after lance slides out of the air round the shoulders, then all of them turn in on one point. Sent once for each of the five. */
    private void thousand(MagicMesh m, float t, float dur, float L, float p) {
        float k = p / 0.6f, seed = frac(L * 0.37f) * TAU, left = 1 - smooth((t - dur + 2) / 2);
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                                              // loose pages
            float e = clamp((t - i * 0.4f) / 8f); if (e <= 0 || e >= 1) continue;
            float a = seed + i * 1.9f, r = 0.4f + 1.3f * ease(e), px = 1.2f + 0.5f * e, py = cos(a) * r * 0.7f, pz = sin(a) * r, g = a + t * 0.7f, q = 0.2f * k * (1 - e * e);
            box(m, px, py, pz, q * 0.04f, 0, 0, 0, cos(g) * q, sin(g) * q, 0, -sin(g) * q * 0.72f, cos(g) * q * 0.72f, 0xFFC8B890, 0xFFFFFCE8, 1);
        }
        for (int i = 0; i < 3; i++) {
            float wait = i * 1.4f, u = clamp((t - wait - 2.5f) / (dur - wait - 4.5f)), in = ease((t - wait) / 3f); if (t < wait) continue;
            float a = seed + i * 2.2f, oy = (0.6f + 1.0f * Math.abs(cos(a))) * (i == 1 ? -0.25f : 1), oz = (i == 0 ? -2.4f : i == 1 ? 2.4f : sin(a) < 0 ? -1.7f : 1.7f) * k;
            float w = u * u * 0.7f + u * 0.3f, x = 0.9f + (L - 0.9f) * w, bulge = 1 + 0.6f * sin(PI * w), y = oy * (1 - w) * bulge, z = oz * (1 - w) * bulge;
            float dx = L - 0.9f, dw = PI * 0.6f * cos(PI * w) * (1 - w) - bulge, dy = u <= 0 ? 0 : oy * dw, dz = u <= 0 ? 0 : oz * dw;
            float size = 0.064f * k * in, l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), back = 30 * size / l;
            put(m, LANCE, x - dx * back, y - dy * back, z - dz * back, dx, dy, dz, t * 0.6f + i, size, left);
            if (u > 0.02f) { float v = Math.max(0, w - 0.3f), b2 = 1 + 0.6f * sin(PI * v); trail(m, 0.9f + (L - 0.9f) * v, oy * (1 - v) * b2, oz * (1 - v) * b2, x, y, z, 0.32f * k, SKY, left); }
            if (t - wait < 5) { float e = (t - wait) / 5f; hoop(m, 0.8f, oy, oz, 1, 0, 0, 0.2f + 0.6f * ease(e), 0.05f * (1 - e), 0.03f, e * 3, 8, MID, SHINE, 1 - e); }
        }
        float h = clamp((t - 0.72f * dur) / (0.28f * dur)); if (h > 0) { splinters(m, L, 0, 0, 1.6f * k, h, 8, 2, 0.14f * k); ripple(m, L, 0, 0, 1, 0, 0, 1.8f * k, h, SHINE); }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case SPIKES -> spikes(m, t, dur, r);                                                           // the same row, for the preview's ground
            case MAIDEN -> maiden(m, t, dur, r);
            case CASTLE -> castle(m, t, dur, r);
            case VAULT -> vaultDown(m, t, dur, r);
            case COFFIN -> coffin(m, t, dur, r);
            case BARS -> bars(m, t, dur, r);
            case PLATING -> plating(m, t, dur);
            case DOWNPOUR -> downpour(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Steel Spikes: along the line, three abreast, long flat blades of steel rip out of the ground one after another, higher the farther they go. */
    private void spikes(MagicMesh m, float t, float dur, float r) {
        float sink = smooth((t - dur + 7) / 7);
        int n = m.some(11, 6);
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, x = 1.0f + (r - 1.2f) * f, born = f * 3.2f, g = clamp((t - born) / 2.2f), over = g < 1 ? g : 1 + 0.16f * (float) Math.exp(-(t - born - 2.2f) * 0.6f) * cos((t - born) * 2);
            if (g <= 0) continue;
            float high = (1.9f + 2.9f * f) * over * (1 - sink);
            for (int c = -1; c <= 1; c++) {
                if (c != 0 && m.detail() < 0.45f) continue;
                float h = high * (c == 0 ? 1.05f : 0.7f + 0.2f * rnd(i, c + 4)), z = c * (0.75f + 1.05f * f) + (rnd(i, c + 9) - 0.5f) * 0.3f, lx = 0.22f + 0.2f * rnd(i, c + 2), lz = c * 0.34f + (rnd(i, c + 6) - 0.5f) * 0.2f;
                if (h > 0.05f) {
                    point3(m, x + c * 0.14f, -0.05f, z, lx * h, h, lz * h, c == 0 ? 0.68f : 0.5f, c == 0 ? 0.46f : 0.34f, 0.2f, 0.3f, 4, 0.5f + 0.5f * rnd(i, c), 0xFF1A2130, 0xFFDCE8F6, 1);
                    m.streak(RIBBON, false, x + c * 0.14f + lx * h * 0.45f, h * 0.45f, z + lz * h * 0.45f, lx * h * 0.55f, h * 0.55f, lz * h * 0.55f, 0.1f, alpha(SHINE, 0.4f * (1 - sink)), alpha(WHITE, 1 - sink));
                }
            }
            if (i % 2 == 0) { crack(m, x, 0, 1.0f, i * 1.7f, 1 - sink); clods(m, x, 0, 0, 1.1f, clamp((t - born) / 9f), 5, i, 0.1f); }
            float e = clamp((t - born) / 8f); if (e < 1) { dust(m, x, 0.3f, i % 2 == 0 ? 0.7f : -0.7f, 0.45f, e, i, t); glint(m, x + 0.3f * high, high, 0, 0.45f * (1 - e), i, 1 - e); }
        }
        float h = clamp((t - 2) / 8f); if (h > 0 && h < 1) grind(m, r * 0.85f, 0.6f, 0, 0, 0.8f, 0, 2.2f, t, 22, 7, 1 - h);
    }

    /** Iron Maiden: eight curved blades burst from the ground round the one held, snap shut over their head like a fist, and two spiked bands lock the cage. */
    private void maiden(MagicMesh m, float t, float dur, float r) {
        float k = r, up = ease(t / 4f), shut = (float) Math.pow(clamp((t - 4) / 4f), 2), out = smooth((t - dur + 8) / 8), c = shut * (1 - out), size = 0.074f * k, left = 1 - smooth((t - dur + 4) / 4);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + PI / 8, x = cos(a) * 1.72f * k, z = sin(a) * 1.72f * k, sunk = 3.3f * k * (1 - up * (1 - out * 0.8f));
            PaintFigure.rest();
            PaintFigure.bend(1, mix(0.34f, -0.04f, c), 0, 0); PaintFigure.bend(2, mix(0.2f, -0.55f, c), 0, 0); PaintFigure.bend(3, mix(0.1f, -0.85f, c), 0, 0);
            FANG.draw(m, x, -sunk, z, size * (i % 2 == 0 ? 1.04f : 0.94f), (float) Math.atan2(cos(a), sin(a)), 0, sunk, 99, 0.05f, tone(left));
        }
        float lock = clamp((t - 7) / 2.5f), off = clamp((t - dur + 9) / 7f);
        if (lock > 0 && off < 1) for (int b = 0; b < 2; b++) {
            float y = (0.62f + 0.85f * b) * k - 0.8f * off * off * k, q = (b == 0 ? 1.66f : 1.42f) * k * (1 + 0.6f * (1 - ease(lock)) + 0.5f * off);
            hoop(m, 0, y, 0, 0, 1, 0, q, 0.055f * k, 0.085f * k, 0, m.some(24, 12), DARK, LIGHT, lock * (1 - off));
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + b * 0.3f; point3(m, cos(a) * q, y, sin(a) * q, -cos(a) * 0.45f * k, 0, -sin(a) * 0.45f * k, 0.08f * k, 0.05f * k, 0.2f, 1, 4, 0, MID, SHINE, lock * (1 - off)); }
        }
        float h = clamp((t - 8) / 8f);
        if (h > 0 && h < 1) {
            m.light(0, 2.3f * k, 0, 1.4f * k, HOT, clamp(1 - h * 2.2f));
            ripple(m, 0, 2.3f * k, 0, 0, 1, 0, 2.2f * k, h, SHINE);
            grind(m, 0, 2.3f * k, 0, 0, 0.5f, 0, 1.6f * k, t, 24, 3, 1 - h);
        }
        float crown = ease((t - 8) / 3f) * (1 - out);
        if (crown > 0.02f) for (int i = 0, n = m.some(8, 5); i < n; i++) {                                // a crown of spikes where the blades meet
            float a = i * TAU / n, l = (i % 2 == 0 ? 0.85f : 0.55f) * crown * k;
            point3(m, cos(a) * 0.35f * k, 2.55f * k, sin(a) * 0.35f * k, cos(a) * l * 0.55f, l, sin(a) * l * 0.55f, 0.13f * k, 0.09f * k, 0.3f, 0.5f, 4, a, 0xFF10141B, 0xFF9AAAC0, 1);
        }
        crack(m, 0, 0, 2.5f * k, 0.6f, (1 - out) * up);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * 1.9f * k, 0.25f, sin(a) * 1.9f * k, 0.5f * k, clamp(t / 10f), i, t); }
        clods(m, 0, 0, 0, 2.4f * k, clamp(t / 12f), 10, 4, 0.11f * k);
    }

    /** Steel Castle's Armored Wall: eight lengths of rampart rise one after another, the gate where you look, with four steel towers; at the end they sink back into the ground. */
    private void castle(MagicMesh m, float t, float dur, float r) {
        float chord = 2 * r * sin(PI / 8), size = chord / 40f, d = r * cos(PI / 8);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8, born = 0.9f * (i < 5 ? i : 8 - i), g = ease((t - born) / 7f), down = smooth((t - dur + 16 - born) / 11f), up = g * (1 - down), jolt = 0.06f * size * 10 * Math.max(0, 1 - Math.abs(t - born - 8) / 2);
            float x = cos(a) * d, z = sin(a) * d;
            rise(m, i == 0 ? GATE : WALL, x, jolt, z, size, (float) Math.atan2(cos(a), sin(a)), 24.5f * size, up, 1);
            float e = clamp((t - born) / 14f), e2 = clamp((t - dur + 16 - born) / 14f);
            if (e < 1) { dust(m, x * 1.05f, 0.3f, z * 1.05f, size * 9, e, i, t); clods(m, x, 0, z, size * 18, e, 4, i, size * 1.1f); }
            if (e2 > 0) dust(m, x * 1.05f, 0.3f, z * 1.05f, size * 9, e2, i + 8, t);
        }
        for (int i = 0; i < 4; i++) {
            float a = (2 * i + 1) * TAU / 8, born = 4 + i, up = ease((t - born) / 9f) * (1 - smooth((t - dur + 13 - born) / 10f)), x = cos(a) * r * 1.02f, z = sin(a) * r * 1.02f;
            rise(m, TOWER, x, 0, z, size * 0.92f, -a + PI / 4, 45 * size * 0.92f, up, 1);
            float flash = clamp((t - born - 8) / 10f); if (flash > 0 && flash < 1) glint(m, x, 43 * size * 0.92f, z, 0.7f * (1 - flash), flash * 3, 1 - flash);
        }
        float held = span(t, 8, 14, dur - 18, dur - 10);
        for (int k = 0; k < 2; k++) {                                                              // a glint runs round the ramparts
            float a = t * 0.085f + k * PI;
            for (int i = 0; i <= 10; i++) { float f = i / 10f, b = a - (1 - f) * 0.9f; m.point(cos(b) * r * 1.0f, 15.6f * size, sin(b) * r * 1.0f, 0.09f * f, alpha(SHINE, held * f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            glint(m, cos(a) * r, 15.6f * size, sin(a) * r, 0.4f, t * 0.1f, held);
        }
        float h = clamp((t - 6) / 12f); if (h > 0 && h < 1) ripple(m, 0, 0.06f, 0, 0, 1, 0, r * 1.45f, h, SHINE);
    }

    /** Lance Vault, the landing: the lance drives down beside you and the ground throws a crown of broken steel plates out to the edge of the blow. */
    private void vaultDown(MagicMesh m, float t, float dur, float r) {
        float fall = clamp(t / 4f), left = 1 - smooth((t - dur + 10) / 10), size = 0.068f, y = mix(6.5f, 40 * size, fall * fall), quiver = t > 4 ? 0.07f * (float) Math.exp(-(t - 4) * 0.25f) * sin(t * 2.2f) : 0;
        float x = 1.35f, z = 1.35f;
        put(m, LANCE, x + quiver, y, z, quiver * 0.4f, -1, 0, t * 0.05f, size, left);
        if (t < 6) trail(m, x, y + 5, z, x, y + 0.6f, z, 0.3f, SKY, 1 - smooth((t - 3) / 3));
        float h = clamp((t - 4) / 12f), up = ease((t - 4) / 4f);
        if (t >= 4) {
            crack(m, 0, 0, r * 0.95f, 0.3f, left); crack(m, 0, 0, r * 0.6f, 2.1f, left);
            for (int i = 0, n = m.some(14, 8); i < n; i++) {
                float a = i * TAU / n, d = r * (0.3f + 0.55f * up), hi = (0.95f + 0.45f * (i % 2)) * up * left, c = cos(a), s = sin(a);
                if (hi > 0.05f) point3(m, c * d, -0.1f, s * d, c * hi * 0.85f, hi, s * hi * 0.85f, 0.4f, 0.34f, 0.3f, 0.3f, 4, 0.6f, 0xFF0C0F15, 0xFF8494AA, 1);
            }
            if (h < 1) {
                ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 1.05f, h, SHINE); ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 0.7f, h * 1.4f, SKY);
                m.light(x, 0.3f, z, 1.8f, HOT, clamp(1 - h * 2.5f));
                clods(m, 0, 0, 0, r * 0.95f, h, 16, 6, 0.13f);
                for (int i = 0; i < 7; i++) { float a = i * TAU / 7; dust(m, cos(a) * r * 0.75f * ease(h), 0.35f, sin(a) * r * 0.75f * ease(h), 0.75f, h, i, t); }
                grind(m, x, 0.2f, z, 0, 0.6f, 0, 1.8f, t, 16, 2, 1 - h);
            }
        }
    }

    /** Steel Coffin: the lid with its cross and slit eyes and the riveted shell behind slam together round the one held, bolts drive home, and at the end it goes down into the earth. */
    private void coffin(MagicMesh m, float t, float dur, float r) {
        float k = r * 1.08f, size = 0.059f * k, shut = (float) Math.pow(clamp((t - 1.5f) / 4f), 2.4f), up = ease(t / 2.5f), down = smooth((t - dur + 10) / 9f), gap = (1 - shut) * 2.0f * k, shake = t > 5.5f && t < 10 ? 0.06f * sin(t * 6) * (10 - t) / 4.5f : 0;
        float sunk = 49 * size * (down + 0.3f * (1 - up)), yaw = -PI / 2, floor = -sunk;
        if (down < 0.98f) {
            PaintFigure.rest(); LID.draw(m, -gap + shake, floor, 0, size, yaw, -0.0f, sunk, 99, 0.04f, WHITE);
            PaintFigure.rest(); SHELL.draw(m, gap + shake, floor, 0, size, yaw, 0, sunk, 99, 0.04f, WHITE);
        }
        for (int c = 0; c < 2; c++) {                                                               // two chains drawn tight round it
            float y = (0.55f + 1.35f * c) * k - sunk, wrap = ease((t - 5 - c) / 5f); if (wrap <= 0 || y < 0) continue;
            for (int i = 0; i <= 16; i++) { float a = i / 16f * TAU * wrap + c * 2.2f; m.point(cos(a) * 0.82f * k, y + (c == 0 ? 0.45f : -0.4f) * cos(a) * k, sin(a) * 0.82f * k, 0.15f * k, DARK); }
            m.ribbon(CHAIN, false, m.some(8, 5), 0);
        }
        float pin = ease((t - 5) / 4f) * (1 - down);
        if (pin > 0.02f) for (int i = 0; i < 4; i++) {                                              // guy chains from stakes in the ground to its head
            float a = i * PI / 2 + PI / 4, x = cos(a) * 2.5f * k, z = sin(a) * 2.5f * k, top = 2.85f * k;
            for (int j = 0; j <= 6; j++) { float f = j / 6f * pin; m.point(x * (1 - f * 0.86f), top * f - 0.25f * sin(PI * f), z * (1 - f * 0.86f), 0.16f * k, 0xFF8C9AAE); }
            m.ribbon(CHAIN, false, m.some(5, 3), 0);
            point3(m, x * 1.04f, -0.15f, z * 1.04f, x * 0.12f, 0.75f * k, z * 0.12f, 0.17f * k, 0.12f * k, 0.3f, 1, 4, a, DARK, SHINE, 1);
        }
        float bolt = ease((t - 7) / 3f);
        if (bolt > 0.02f && down < 0.6f) for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 2; i++) {          // long bolts driven home through its sides
            float y = (0.7f + 1.0f * i) * k - sunk, z = s * ((0.72f + 0.9f * (1 - bolt)) * k);
            point3(m, 0, y, z + s * 0.45f * k, 0, 0, -s * 0.55f * k, 0.13f * k, 0.1f * k, 0.25f, 1, 6, 0, DARK, LIGHT, 1);
            box(m, 0, y, z + s * 0.47f * k, 0.17f * k, 0, 0, 0, 0.17f * k, 0, 0, 0, 0.07f * k, 0xFF10141B, MID, 1);
        }
        float h = clamp((t - 5.5f) / 9f);
        if (h > 0 && h < 1) {
            m.light(0, 1.4f * k, 0, 2.0f * k, HOT, clamp(1 - h * 2.6f));
            ripple(m, 0, 0.07f, 0, 0, 1, 0, 2.6f * k, h, SHINE);
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) grind(m, 0, (0.4f + 0.95f * i) * k, s * 0.65f * k, 0, 0.1f, s * 0.9f, 1.3f * k, t, 7, i + s + 4, 1 - h);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8; dust(m, cos(a) * 1.5f * k * ease(h), 0.25f, sin(a) * 1.5f * k * ease(h), 0.55f * k, h, i, t); }
        }
        float sig = span(t, 9, 13, dur - 14, dur - 9); if (sig > 0) glint(m, -0.55f * k, 2.55f * k, 0, 0.35f * k * (0.8f + 0.2f * sin(t)), t * 0.07f, sig);
        crack(m, 0, 0, 1.7f * k, 1.3f, up * (1 - smooth((t - dur + 3) / 3)));
        if (down > 0) for (int i = 0; i < 5; i++) { float a = i * TAU / 5; dust(m, cos(a) * 0.9f * k, 0.25f, sin(a) * 0.9f * k, 0.6f * k, down, i + 3, t); }
    }

    /** Restraining Steel: two rings of spear-headed bars shoot up, and at each blow a heavy rail drops down over them and hammers the cage tight. */
    private void bars(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 9) / 9);
        float clamp20 = t % 20, jolt = t > 18 && clamp20 < 5 ? (1 - clamp20 / 5f) : 0, size = 0.056f;
        for (int ring = 0; ring < 2; ring++) {
            int all = ring == 0 ? 14 : 8, n = m.some(all, all / 2 + 1);
            float q = r * (ring == 0 ? 0.93f : 0.5f);
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + ring * 0.35f, born = ring * 1.5f + (i % 3) * 0.9f, up = ease((t - born) / 4f) * (1 - out), x = cos(a) * q, z = sin(a) * q;
                if (up <= 0.02f) continue;
                float lean = 0.1f, high = 43 * size * (ring == 0 ? 1.05f : 0.92f), y = -high * (1 - up) + 0.1f * jolt;
                put(m, BAR, x, y, z, -cos(a) * lean, 1, -sin(a) * lean, 0, size * (ring == 0 ? 1.05f : 0.92f), 1);
                if (i % 2 == 0) { float e = clamp((t - born) / 9f); if (e < 1) { clods(m, x, 0, z, 0.9f, e, 3, i + ring * 20, 0.09f); dust(m, x, 0.25f, z, 0.4f, e, i, t); } }
            }
            float drop = ease((t - 5 - 2 * ring) / 4f);
            if (drop > 0 && out < 1) {
                float y = mix(4.5f, ring == 0 ? 1.55f : 1.15f, drop) - 0.35f * jolt - 1.6f * out, qq = q * (1 - 0.1f * (ring == 0 ? 1.55f : 1.15f) / 1.6f);
                hoop(m, 0, y, 0, 0, 1, 0, qq, 0.08f, 0.1f, ring * 0.3f, m.some(32, 16), DARK, LIGHT, (1 - out) * drop);
                hoop(m, 0, 0.45f, 0, 0, 1, 0, q * 0.975f, 0.06f, 0.06f, 0, m.some(32, 16), DARK, MID, (1 - out) * drop);
                if (jolt > 0) for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + ring + (int) (t / 20); glint(m, cos(a) * qq, y, sin(a) * qq, 0.55f * jolt, a, jolt); grind(m, cos(a) * qq, y, sin(a) * qq, 0, 0.3f, 0, 0.9f, t, 6, i, jolt); }
            }
        }
        crack(m, 0, 0, r * 1.05f, 0.9f, (1 - out) * ease(t / 6f));
        float h = clamp(t / 10f); if (h < 1) ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 1.15f, h, SHINE);
        float beat = t > 18 ? clamp(clamp20 / 7f) : 1; if (beat < 1) ripple(m, 0, 0.1f, 0, 0, 1, 0, r, beat, SKY);
    }

    /** Steel Plating: six heavy plates rise whirling from the ground, slam in round the body one over another with a ring of sparks, then loosen and drop away. */
    private void plating(MagicMesh m, float t, float dur) {
        float in = (float) Math.pow(clamp((t - 9) / 6f), 2), off = smooth((t - dur + 14) / 13f), turn = ease(t / 15f) * 3.4f;
        for (int i = 0; i < 6; i++) {
            boolean chest = i % 2 == 0;
            float born = i * 0.7f, up = ease((t - born) / 7f), a = i * TAU / 6 + turn + off * 0.8f, q = mix(1.75f, chest ? 0.43f : 0.5f, in) + 1.3f * off, y = mix(-0.6f, chest ? 1.08f : 0.56f, up) + 0.25f * sin(t * 0.5f + i) * (1 - in) - 1.2f * off * off;
            float size = mix(0.05f, chest ? 0.033f : 0.029f, in);
            if (up <= 0.02f) continue;
            PaintFigure.rest(); PLATE.draw(m, cos(a) * q, y, sin(a) * q, size, (float) Math.atan2(cos(a), sin(a)), 0.3f * off, -99, 99, 0.1f, tone(1 - smooth((off - 0.5f) * 2)));
            if (in < 1) { for (int j = 0; j <= 8; j++) { float f = j / 8f, b = a - (1 - f) * 1.5f; m.point(cos(b) * q, mix(0.05f, y, f), sin(b) * q, 0.1f * f, alpha(SHINE, f * up * (1 - in))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        float h = clamp((t - 15) / 9f);
        if (h > 0 && h < 1) {
            ripple(m, 0, 0.85f, 0, 0, 1, 0, 1.9f, h, SHINE); ripple(m, 0, 0.08f, 0, 0, 1, 0, 2.6f, h, LIGHT);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + turn + 0.5f; grind(m, cos(a) * 0.6f, 0.9f, sin(a) * 0.6f, cos(a), 0.3f, sin(a), 1.1f, t, 6, i, 1 - h); }
        }
        float held = span(t, 16, 20, dur - 16, dur - 10);
        if (held > 0) {
            for (int c = 0; c < 2; c++) hoop(m, 0, 0.1f + 0.06f * c, 0, 0, 1, 0, 0.95f + 0.28f * c, 0.035f, 0.02f, t * 0.02f * (c == 0 ? 1 : -1), c == 0 ? 6 : 12, MID, SHINE, held);
            float g = frac(t / 16f), a = t * 0.19f; glint(m, cos(a) * 0.6f, 0.4f + 0.9f * g, sin(a) * 0.6f, 0.3f * sin(g * PI), a, held);
        }
    }

    /** Lance Downpour: toothed wheels turn high in the air and drop lances in ranks; they stand quivering in the ground until they crumble. */
    private void downpour(MagicMesh m, float t, float dur, float r) {
        float sky = span(t, 0, 5, dur - 8, dur), high = 8.2f;
        for (int i = 0; i < 3; i++) {
            float a = i * PI + 0.5f, q = i == 0 ? 0 : r * 0.9f, x = i == 0 ? 0 : cos(a) * q, z = i == 0 ? 0 : sin(a) * q, size = (i == 0 ? r * 0.56f : r * 0.31f) / 17f, y = high + (i == 0 ? 0.2f : -0.2f);
            if (sky <= 0.03f) continue;
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * (i == 0 ? 0.08f : -0.145f));
            GEAR.draw(m, x, y, z, size * (0.4f + 0.6f * ease(t / 6f)), 0, PI / 2, -99, 99, 0.1f, tone(sky) & 0xFF000000 | 0xE4F0FF);
            hoop(m, x, y - 0.4f, z, 0, 1, 0, size * 19, 0.05f, 0.03f, t * 0.05f, m.some(14, 8), DARK, LIGHT, sky);
        }
        for (int wave = 0; wave < 5; wave++) {
            float lands = wave * 12 + 4.5f;
            if (lands > dur - 3) break;
            float age = t - lands; if (age < -5 || age > 13) continue;
            for (int i = 0, n = m.some(6, 3); i < n; i++) {
                float a = i * 2.39996f + wave * 1.3f, d = r * 0.92f * (float) Math.sqrt((i + 0.6f) / n), x = cos(a) * d, z = sin(a) * d, late = i * 0.35f, e = age - late, size = 0.078f;
                if (e < -5) continue;
                float lx = 0.14f * (rnd(i, wave) - 0.5f), lz = 0.14f * (rnd(i, wave + 7) - 0.5f);
                float y = e < 0 ? mix(36 * size, high, -e / 5f) : 36 * size - 0.1f, fade = 1 - smooth((e - 7) / 5f);
                float q = e > 0 ? 0.06f * (float) Math.exp(-e * 0.3f) * sin(e * 2.4f) : 0;
                put(m, LANCE, x, y, z, lx + q, -1, lz, i, size, Math.min(fade, 1 - smooth((t - dur + 5) / 5)));
                if (e < 0) trail(m, x - lx * 2, y + 3.5f, z - lz * 2, x, y + 0.3f, z, 0.16f, SKY, 1);
                else if (e < 7) {
                    float h = e / 7f; ripple(m, x, 0.07f, z, 0, 1, 0, 1.3f, h, SHINE); crack(m, x, z, 0.75f, a, 1 - h);
                    clods(m, x, 0, z, 0.9f, h, 3, i + wave * 9, 0.08f); if (i % 2 == 0) { grind(m, x, 0.15f, z, 0, 0.7f, 0, 1.0f, t, 6, i, 1 - h); dust(m, x, 0.3f, z, 0.45f, h, i, t); }
                }
            }
        }
        float h = clamp(t / 10f); if (h < 1) ripple(m, 0, 0.06f, 0, 0, 1, 0, r, h, SKY);
        hoop(m, 0, 0.06f, 0, 0, 1, 0, r, 0.06f, 0.03f, -t * 0.03f, m.some(36, 18), MID, LIGHT, sky);
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case PIERCE -> pierceHit(m, t, dur, p);
            case SPIRAL -> spiralHit(m, t, dur, p);
            case THUNDER -> thunderHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Where the piercing lance stops: the hot steel splits into a star of needles. */
    private void pierceHit(MagicMesh m, float t, float dur, float p) {
        float k = p / 0.58f, e = clamp(t / dur), left = 1 - smooth((e - 0.55f) / 0.45f), out = ease(t / 5f);
        m.light(0, 0, 0, 2.2f * k, HOT, clamp(1 - e * 2.6f));
        for (int i = 0, n = m.some(16, 9); i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = (0.25f + 0.9f * out) * k, l = (i % 2 == 0 ? 1.7f : 1.0f) * out * k;
            point3(m, x * d, y * d, z * d, x * l, y * l, z * l, 0.27f * k * left, 0.05f * k, 0.25f, 0.6f, 4, i, i % 2 == 0 ? HOT1 : DARK, i % 2 == 0 ? 0xFFFFF2C8 : SHINE, 1);
        }
        if (left > 0.02f) point3(m, 0, -0.8f, 0, 0, 4.4f * k * out, 0, 0.42f * k * left, 0.1f * k * left, 0.3f, 0.35f, 4, 0.5f, HOT1, 0xFFFFF2C8, 1);
        ripple(m, 0, 0, 0, 1, 0, 0, 2.6f * k, e * 1.4f, HOT1); ripple(m, 0, 0, 0, 0, 1, 0, 2.0f * k, e * 1.2f, SHINE);
        grind(m, 0, 0, 0, 0, 0.3f, 0, 2.2f * k, t, 24, 13, left * (1 - e));
        splinters(m, 0, 0, 0, 2.2f * k, e, 10, 4, 0.16f * k);
    }

    /** Where the drill ends: the torn steel winds up out of the ground in a twisting column that throws everything into the air. */
    private void spiralHit(MagicMesh m, float t, float dur, float p) {
        float k = p / 1.2f, e = clamp(t / dur), left = 1 - smooth((e - 0.6f) / 0.4f), rise = ease(t / 9f), ground = -0.95f;
        for (int s = 0; s < 3; s++) {
            int n = m.some(9, 5);
            for (int i = 0; i < n; i++) {
                float f = (i + 0.5f) / n; if (f > rise * 1.2f) continue;
                float a = s * TAU / 3 + f * 5.2f + t * 0.45f, r = (0.45f + 0.95f * f) * k, y = ground + 4.4f * k * f, q = 0.36f * k * left * (1 - 0.3f * f);
                point3(m, cos(a) * r, y, sin(a) * r, -sin(a) * 1.4f * k, 0.8f * k, cos(a) * 1.4f * k, q, q * 0.35f, 0.4f, 0.4f, 4, a, DARK, SHINE, 1);
            }
            for (int i = 0; i <= 16; i++) { float f = i / 16f * Math.min(1, rise * 1.2f), a = s * TAU / 3 + f * 6.5f + t * 0.45f + 0.7f, r = (0.5f + 1.1f * f) * k; m.point(cos(a) * r, ground + 4.8f * k * f, sin(a) * r, 0.11f * k * sin(PI * i / 16f), alpha(blend(SKY, SHINE, f), left)); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        float open = clamp(t / 10f);
        if (open < 1) { ripple(m, 0, ground + 0.08f, 0, 0, 1, 0, 2.8f * k, open, SHINE); m.light(0, ground + 0.6f, 0, 1.8f * k, HOT, 1 - open); clods(m, 0, ground, 0, 2.2f * k, open, 14, 6, 0.12f * k); }
        m.sign(CRACK, false, 0, ground + 0.02f, 0, 0, 1, 0, 2.0f * k, 0.4f, alpha(0xFF15100E, left));
        grind(m, 0, ground + 2.4f * k * rise, 0, 0, 0.8f, 0, 1.8f * k, t, 20, 3, left);
    }

    /** Where the Thunder Arrow ends: a pillar of lightning from the sky, a ring of bolts along the ground and a burst of steel feathers. */
    private void thunderHit(MagicMesh m, float t, float dur, float p) {
        float k = p / 1.9f, e = clamp(t / dur), left = 1 - smooth((e - 0.6f) / 0.4f), ground = -0.95f;
        int s = (int) (t / 2);
        for (int c = 0; c < 2; c++) arc(m, (c - 0.5f) * 0.5f, 8 * k, 0, 0, ground, 0, 14, 1.1f * k, (0.2f - 0.07f * c) * k, s * 7 + c, ease(t / 3f), left * (1 - smooth((e - 0.45f) / 0.3f)), VOLTDEEP, VOLT, WHITE);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + rnd(i, s) * 0.6f, r = (1.4f + 1.6f * ease(e * 2)) * k; arc(m, 0, ground + 0.15f, 0, cos(a) * r, ground + 0.15f, sin(a) * r, 8, 0.6f * k, 0.08f * k, s * 3 + i, 1, left, VOLTDEEP, VOLT, WHITE); }
        m.light(0, 0, 0, 2.6f * k, VOLT, clamp(1 - e * 1.8f));
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float x = way(i, n, 0), y = Math.abs(way(i, n, 1)), z = way(i, n, 2), d = (0.5f + 2.2f * ease(e * 1.5f)) * k;
            point3(m, x * d, y * d - 1.2f * e * e, z * d, x * 0.8f * k, y * 0.8f * k, z * 0.8f * k, 0.16f * k * (1 - e), 0.03f, 0.45f, 0.18f, 4, i + t * 0.4f, 0xFF8EA2C4, WHITE, 1);
        }
        ripple(m, 0, ground + 0.08f, 0, 0, 1, 0, 3.4f * k, e * 1.5f, VOLT); ripple(m, 0, 0, 0, 1, 0, 0, 2.4f * k, e * 2f, SHINE);
        splinters(m, 0, 0, 0, 2.8f * k, e, 10, 9, 0.18f * k);
        m.sign(CRACK, false, 0, ground + 0.02f, 0, 0, 1, 0, 2.4f * k, 0.9f, alpha(0xFF201808, left));
    }
}
