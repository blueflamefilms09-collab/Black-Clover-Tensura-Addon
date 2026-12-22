package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.shishou.system.SystemCastRules;
import com.newuniverse.nusmp.shishou.system.SystemFxRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/**
 * Why (owner, lane shinso-ui, item 4): the System casts' OWN effects, drawn here, one routine per shape of {@link SystemFxRules.Shape}: a ring of flame, converging lines of light, a standing slit, a long slash, a lance, a hexagonal
 * shell, ground ripples, a flash line, a scan, orbiting rings, spinning blades, ghost copies, a spiral of motes, speed streaks. They share one 128 x 128 sprite sheet ({@code textures/vfx/system/fx.png}: dot, ring, streak, flare,
 * made by tools/shishou/gen_system_fx.py) and no effect of the rest of the mod; the Time Magic layer is not touched. The client only draws what the server's packet asked for. Cost: at most
 * {@link SystemFxRules#MAX_LIVE} effects alive, at most {@link SystemFxRules#MAX_QUADS} quads each (every quad is two windings, so 8 vertices), nothing farther than {@link SystemFxRules#RANGE} blocks from the camera, a life of at most
 * {@link SystemFxRules#MAX_LIFE} ticks, no allocation per frame beyond one pose stack; a cast whose style is missing draws nothing.
 */
public final class SystemFxClient {
    private SystemFxClient() {}

    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/vfx/system/fx.png");
    private static final boolean DEBUG = System.getProperty("anime_multiverse.clientshot") != null;
    private static final int DOT = 0, RING = 1, STREAK = 2, FLARE = 3;

    private static final class Live {
        int cast;
        double x, y, z;
        float dx, dy, dz;
        long born;
        SystemFxRules.Style st;
    }

    private static final Live[] LIVE = new Live[SystemFxRules.MAX_LIVE];
    private static int head;
    // the camera's left / up vectors and position of the frame being drawn, and the quad budget of the effect being drawn
    private static float lx, ly, lz, ux, uy, uz;
    private static double camX, camY, camZ;
    private static int budget;
    private static VertexConsumer vc;
    private static Matrix4f mat;

    public static void init() {
        SystemNet.clientFx = SystemFxClient::onFx;
        NeoForge.EVENT_BUS.addListener(SystemFxClient::onStage);
    }

    private static void onFx(SystemNet.Fx f) {
        Minecraft mc = Minecraft.getInstance();
        SystemFxRules.Style st = SystemFxRules.style(f.cast());
        if (mc.level == null || st == null || !finite(f.x(), f.y(), f.z(), f.dx(), f.dy(), f.dz())) return;
        SystemSightOverlay.onFx(f.cast(), f.x(), f.y(), f.z());                                            // the wielder's screen looks (Heavensight sketch, Quick Zone desaturation)
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double ddx = f.x() - cam.x, ddy = f.y() - cam.y, ddz = f.z() - cam.z;
        if (ddx * ddx + ddy * ddy + ddz * ddz > (double) SystemFxRules.RANGE * SystemFxRules.RANGE) return;
        double len = Math.sqrt(f.dx() * f.dx() + f.dy() * f.dy() + f.dz() * f.dz());
        Live l = LIVE[head];
        if (l == null) l = LIVE[head] = new Live();
        head = (head + 1) % LIVE.length;
        l.cast = f.cast(); l.st = st; l.x = f.x(); l.y = f.y(); l.z = f.z();
        l.dx = len < 1e-4 ? 0f : (float) (f.dx() / len); l.dy = len < 1e-4 ? 0f : (float) (f.dy() / len); l.dz = len < 1e-4 ? 1f : (float) (f.dz() / len);
        l.born = mc.level.getGameTime();
        if (DEBUG && f.cast() == SystemCastRules.Cast.FINISHING_FLASH.ordinal())                              // the screenshot run: where the cut starts and which way it points
            com.mojang.logging.LogUtils.getLogger().info("[clientshot] flash fx at {} {} {} dir {} {} {} camera {} {} {}", f.x(), f.y(), f.z(), l.dx, l.dy, l.dz, cam.x, cam.y, cam.z);
    }

    private static boolean finite(float... v) { for (float f : v) if (Float.isNaN(f) || Float.isInfinite(f)) return false; return true; }

    private static void onStage(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        boolean any = false;
        for (Live l : LIVE) if (l != null && l.st != null) { any = true; break; }
        if (!any) return;
        Camera cam = e.getCamera();
        Vec3 cp = cam.getPosition();
        camX = cp.x; camY = cp.y; camZ = cp.z;
        org.joml.Vector3f left = cam.getLeftVector(), up = cam.getUpVector();
        lx = left.x; ly = left.y; lz = left.z; ux = up.x; uy = up.y; uz = up.z;
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = mc.level.getGameTime();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        swords(mc, buffers, now, partial);                                                             // real models first: they use their own render types
        RenderType rt = SafeAdditive.additive(TEX);
        vc = buffers.getBuffer(rt);
        mat = new PoseStack().last().pose();
        for (int i = 0; i < LIVE.length; i++) {
            Live l = LIVE[i];
            if (l == null || l.st == null) continue;
            float age = now - l.born + partial;
            if (DEBUG && l.cast == SystemCastRules.Cast.FINISHING_FLASH.ordinal() && now - l.born < 120) age = Math.min(age, 4f);   // screenshot run only: hold the cut at its bright start while the view turns
            if (age >= l.st.life()) { l.st = null; continue; }
            double ddx = l.x - camX, ddy = l.y - camY, ddz = l.z - camZ;
            if (ddx * ddx + ddy * ddy + ddz * ddz > (double) SystemFxRules.RANGE * SystemFxRules.RANGE) continue;
            budget = SystemFxRules.MAX_QUADS;
            draw(l, age);
        }
        buffers.endBatch(rt);
        vc = null;
    }

    /** Dimension Sword: four real Shinso swords (the item's own model) hang point-down in a fan, then tip forward and fly. ponytail: at most 3 casts drawn (12 models) within 24 blocks. */
    private static void swords(Minecraft mc, MultiBufferSource.BufferSource buffers, long now, float partial) {
        int casts = 0;
        net.minecraft.world.item.ItemStack sword = null;
        for (Live l : LIVE) {
            if (l == null || l.st == null || l.st.shape() != SystemFxRules.Shape.BLADE || casts >= 3) continue;
            float p = (now - l.born + partial) / l.st.life();
            double ox = l.x - camX, oy = l.y - camY, oz = l.z - camZ;
            if (p >= 1f || ox * ox + oy * oy + oz * oz > 576) continue;
            casts++;
            if (sword == null) sword = new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.shishou.ShishouItems.SHISHOU.get());
            float rx = -l.dz, rz = l.dx, rl = (float) Math.sqrt(rx * rx + rz * rz);
            if (rl > 1e-4f) { rx /= rl; rz /= rl; } else { rx = 1f; rz = 0f; }
            float launch = Math.max(0f, Math.min(1f, (p - 0.25f) * 1.5f)), tip = Math.min(1f, launch * 3f);
            float scale = 2.2f * Math.min(1f, p * 6f) * (p > 0.85f ? (1f - p) / 0.15f : 1f);                     // grows in, shrinks out
            double th = launch * 8.0;                                                                              // slow and close (owner): 8 blocks over about 30 ticks, so the flight reads
            for (int i = 0; i < 4; i++) {
                double sp = i - 1.5;
                PoseStack pose = new PoseStack();
                pose.translate(ox + l.dx * (0.6 + th) + rx * sp * 1.7, oy + 0.6 - Math.abs(sp) * 0.18 + l.dy * th, oz + l.dz * (0.6 + th) + rz * sp * 1.7);
                pose.mulPose(com.mojang.math.Axis.YP.rotation((float) Math.atan2(l.dx, l.dz)));
                pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90f * tip));
                pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(135f));                                       // the FIXED-frame model points to local +x at -135, so 135 turns it tip-down (seen in the screenshot run)
                pose.scale(scale, scale, scale);
                mc.getItemRenderer().renderStatic(sword, net.minecraft.world.item.ItemDisplayContext.FIXED, 0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, i);
            }
        }
        if (casts > 0) buffers.endBatch();
    }

    // ---------------------------------------------------------------- the quads
    private static float cr(int rgb) { return ((rgb >> 16) & 255) / 255f; }
    private static float cg(int rgb) { return ((rgb >> 8) & 255) / 255f; }
    private static float cb(int rgb) { return (rgb & 255) / 255f; }

    private static void emit(float x, float y, float z, float u, float v, int rgb, float a) {
        vc.addVertex(mat, x, y, z).setColor(cr(rgb), cg(rgb), cb(rgb), Math.max(0f, Math.min(1f, a))).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0f, 0f, 1f);
    }

    /** One quad (both windings) from four corners given in order; {@code sprite} picks the quarter of the sheet. */
    private static void quad4(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int sprite, int rgb, float a) {
        if (budget <= 0 || a <= 0.01f) return;
        budget--;
        float u0 = (sprite % 2) * 0.5f, v0 = (sprite / 2) * 0.5f, u1 = u0 + 0.5f, v1 = v0 + 0.5f;
        emit(x0, y0, z0, u0, v1, rgb, a); emit(x1, y1, z1, u1, v1, rgb, a); emit(x2, y2, z2, u1, v0, rgb, a); emit(x3, y3, z3, u0, v0, rgb, a);
        emit(x3, y3, z3, u0, v0, rgb, a); emit(x2, y2, z2, u1, v0, rgb, a); emit(x1, y1, z1, u1, v1, rgb, a); emit(x0, y0, z0, u0, v1, rgb, a);
    }

    /** A camera-facing quad at a world point, half size {@code hw} x {@code hh}, turned by {@code rot} radians. */
    private static void bb(double wx, double wy, double wz, float hw, float hh, float rot, int sprite, int rgb, float a) {
        float px = (float) (wx - camX), py = (float) (wy - camY), pz = (float) (wz - camZ);
        float c = (float) Math.cos(rot), s = (float) Math.sin(rot);
        float ax = (lx * c + ux * s) * hw, ay = (ly * c + uy * s) * hw, az = (lz * c + uz * s) * hw;
        float bx = (-lx * s + ux * c) * hh, by = (-ly * s + uy * c) * hh, bz = (-lz * s + uz * c) * hh;
        quad4(px - ax - bx, py - ay - by, pz - az - bz, px + ax - bx, py + ay - by, pz + az - bz, px + ax + bx, py + ay + by, pz + az + bz, px - ax + bx, py - ay + by, pz - az + bz, sprite, rgb, a);
    }

    /** A ribbon from one world point to another, {@code w} wide, turned to face the camera. */
    private static void line(double x0, double y0, double z0, double x1, double y1, double z1, float w, int sprite, int rgb, float a) {
        float ax = (float) (x0 - camX), ay = (float) (y0 - camY), az = (float) (z0 - camZ), bx = (float) (x1 - camX), by = (float) (y1 - camY), bz = (float) (z1 - camZ);
        float dx = bx - ax, dy = by - ay, dz = bz - az;
        float mx = (ax + bx) * 0.5f, my = (ay + by) * 0.5f, mz = (az + bz) * 0.5f;
        float px = dy * mz - dz * my, py = dz * mx - dx * mz, pz = dx * my - dy * mx;               // direction x (to the camera, which is minus the midpoint)
        float len = (float) Math.sqrt(px * px + py * py + pz * pz);
        if (len < 1e-5f) return;
        float k = w * 0.5f / len;
        px *= k; py *= k; pz *= k;
        quad4(ax - px, ay - py, az - pz, bx - px, by - py, bz - pz, bx + px, by + py, bz + pz, ax + px, ay + py, az + pz, sprite, rgb, a);
    }

    /** A horizontal quad (a ring on the ground) centred on a world point. */
    private static void flat(double wx, double wy, double wz, float r, int sprite, int rgb, float a) {
        float px = (float) (wx - camX), py = (float) (wy - camY), pz = (float) (wz - camZ);
        quad4(px - r, py, pz - r, px + r, py, pz - r, px + r, py, pz + r, px - r, py, pz + r, sprite, rgb, a);
    }

    private static float ease(float p) { float q = 1f - p; return 1f - q * q * q; }

    private static float rnd(int i) { int h = i * 0x9E3779B1; h ^= h >>> 15; h *= 0x85EBCA6B; h ^= h >>> 13; return (h & 0xFFFF) / 65535f; }

    // ---------------------------------------------------------------- the shapes
    private static void draw(Live l, float age) {
        SystemFxRules.Style st = l.st;
        float p = SystemFxRules.progress(age, st.life()), a = SystemFxRules.fade(p), size = st.size();
        int A = st.colourA(), B = st.colourB();
        double ox = l.x, oy = l.y, oz = l.z;
        float dx = l.dx, dy = l.dy, dz = l.dz;
        float rx = -dz, rz = dx;                                                                          // a horizontal vector at a right angle to the look direction
        float rl = (float) Math.sqrt(rx * rx + rz * rz);
        if (rl > 1e-4f) { rx /= rl; rz /= rl; } else { rx = 1f; rz = 0f; }
        switch (st.shape()) {
            case RING_BURST -> {                                                                          // Inferno Burst: a ring of flame spreads over the ground, sparks rise from it
                float r = size * ease(p);
                flat(ox, oy - 0.9, oz, r, RING, A, a);
                bb(ox, oy, oz, r * 0.5f, r * 0.5f, age * 0.3f, FLARE, B, a * (1f - p));
                for (int i = 0; i < 12; i++) {
                    double ang = i * Math.PI / 6 + age * 0.05;
                    bb(ox + Math.cos(ang) * r, oy - 0.7 + p * 2.0 * (0.6 + rnd(i)), oz + Math.sin(ang) * r, 0.35f * (1f - p), 0.5f * (1f - p), 0f, DOT, i % 2 == 0 ? A : B, a);
                }
            }
            case CONVERGE -> {                                                                            // Convergence: five lines of light fall onto one point ahead
                double tx = ox + dx * 10, ty = oy + dy * 10, tz = oz + dz * 10;
                float rad = size * (1f - ease(p)) + 0.2f;
                for (int i = 0; i < 5; i++) {
                    double ang = i * Math.PI * 2 / 5 + 0.6;
                    line(tx + Math.cos(ang) * rad, ty + 1.5 + Math.sin(ang) * rad, tz + Math.sin(ang * 0.5) * rad, tx, ty, tz, 0.22f, STREAK, i % 2 == 0 ? A : B, a);
                }
                bb(tx, ty, tz, 0.4f + 2.2f * p, 0.4f + 2.2f * p, age * 0.2f, FLARE, A, a);
                bb(tx, ty, tz, 3.2f * p, 3.2f * p, 0f, RING, B, a * p);
            }
            case SLIT -> {                                                                                // Dimension Jump: a tall tear in the air opens and closes where he stood
                float h = size * (0.4f + 0.6f * (float) Math.sin(Math.min(1f, p * 1.2f) * Math.PI));
                for (int i = 0; i < 3; i++) bb(ox, oy + 0.2, oz, 0.16f + 0.1f * i, h * (1.4f - 0.3f * i), (float) Math.PI / 2f, FLARE, i == 0 ? A : B, a);
                bb(ox, oy + 0.2, oz, 0.5f + p, 0.5f + p, 0f, RING, B, a * 0.7f);
                flat(ox, oy - 0.85, oz, 1.4f * ease(p), RING, A, a);
            }
            case BLADE -> {                                                                               // Dimension Sword: one long diagonal cut across the view, sparks left on it
                double sx = ox + dx * 1.5 - rx * 4, sy = oy + 2.0, sz = oz + dz * 1.5 - rz * 4;
                double ex = ox + dx * size + rx * 4, ey = oy - 1.0 + dy * size, ez = oz + dz * size + rz * 4;
                double t = ease(Math.min(1f, p * 2.2f));
                double cx = sx + (ex - sx) * t, cy = sy + (ey - sy) * t, cz = sz + (ez - sz) * t;
                line(sx, sy, sz, cx, cy, cz, 0.55f * (1f - p), STREAK, B, a);
                line(sx, sy, sz, cx, cy, cz, 0.2f, STREAK, A, a);
            }
            case LANCE -> {                                                                               // Core Pierce: one white lance flies out and a ring opens where it ends
                double ex = ox + dx * size, ey = oy + dy * size, ez = oz + dz * size;
                double t = Math.min(1f, p * 3f);
                line(ox + dx * 0.8, oy + dy * 0.8, oz + dz * 0.8, ox + dx * (0.8 + (size - 0.8) * t), oy + dy * (0.8 + (size - 0.8) * t), oz + dz * (0.8 + (size - 0.8) * t), 0.32f, STREAK, A, a);
                bb(ex, ey, ez, 0.8f + 2.4f * p, 0.8f + 2.4f * p, age * 0.4f, FLARE, B, a * (float) t);
                bb(ex, ey, ez, 3f * p, 3f * p, 0f, RING, A, a * (float) t);
            }
            case SHELL -> {                                                                               // Guardian Armour: a shell of six plates turns round him and settles
                float r = size * (1.4f - 0.4f * ease(p));
                for (int i = 0; i < 6; i++) {
                    double ang = i * Math.PI / 3 + age * 0.08;
                    for (int k = 0; k < 2; k++) bb(ox + Math.cos(ang) * r, oy - 0.2 + 0.9 * k, oz + Math.sin(ang) * r, 0.5f, 0.6f, (float) ang, FLARE, k == 0 ? A : B, a * 0.9f);
                }
                bb(ox, oy + 0.2, oz, r * 1.1f, r * 1.1f, age * 0.1f, RING, A, a * 0.6f);
                flat(ox, oy - 0.9, oz, r, RING, B, a);
            }
            case RIPPLE -> {                                                                              // Quick Zone: two slow ripples spread over the ground
                for (int k = 0; k < 2; k++) {
                    float pp = Math.max(0f, p - k * 0.25f), r = size * ease(Math.min(1f, pp * 1.3f));
                    flat(ox, oy - 0.88 + k * 0.02, oz, r, RING, k == 0 ? A : B, a * (1f - pp));
                }
                for (int i = 0; i < 16; i++) { double ang = i * Math.PI / 8 - age * 0.04; float r = size * ease(p); bb(ox + Math.cos(ang) * r, oy - 0.6, oz + Math.sin(ang) * r, 0.22f, 0.22f, 0f, DOT, i % 2 == 0 ? A : B, a); }
            }
            case FLASH_LINE -> {                                                                          // Finishing Flash: one thick white cut through everything, a bright core, a cross flare at the root and a burst at the far end
                double ex = ox + dx * size, ey = oy + dy * size, ez = oz + dz * size;
                float w = 0.45f + 1.1f * (1f - p);
                line(ox, oy, oz, ex, ey, ez, w, STREAK, A, a);
                line(ox, oy, oz, ex, ey, ez, w * 0.45f, STREAK, B, a);
                line(ox, oy, oz, ex, ey, ez, 0.14f, STREAK, 0xFFFFFF, a);
                bb(ox + dx * 1.5, oy + dy * 1.5, oz + dz * 1.5, 3.4f * (1f - p) + 0.8f, 3.4f * (1f - p) + 0.8f, 0f, FLARE, A, a);
                if (DEBUG) { bb(ex, ey, ez, 1.2f, 1.2f, 0f, DOT, 0xFF2020, 1f); bb(ox, oy, oz, 1.2f, 1.2f, 0f, DOT, 0x20FF20, 1f); }          // screenshot run only: red = far end, green = start
                bb(ex, ey, ez, 4.2f * (1f - p) + 0.6f, 4.2f * (1f - p) + 0.6f, age * 0.1f, FLARE, A, a);
                for (int i = 1; i <= 6; i++) bb(ox + dx * size * i / 7, oy + dy * size * i / 7, oz + dz * size * i / 7, 0.9f, 0.9f, age * 0.2f, FLARE, B, a * 0.8f);
            }
            case SCAN -> {                                                                                // Shinso Sensory: frames of light travel forward and a vertical sweep reads what they pass
                for (int k = 0; k < 3; k++) {
                    float d = (2f + 7f * ease(Math.max(0f, p - k * 0.12f))) * size / 3f;
                    bb(ox + dx * d, oy + dy * d, oz + dz * d, 0.9f + 0.3f * d, 0.9f + 0.3f * d, (float) (Math.PI / 4), RING, k == 1 ? B : A, a * (1f - 0.25f * k));
                }
                float sw = (float) Math.sin(age * 0.5f) * 3f;
                line(ox + dx * 5 + rx * sw, oy - 1.5, oz + dz * 5 + rz * sw, ox + dx * 5 + rx * sw, oy + 2.5, oz + dz * 5 + rz * sw, 0.14f, STREAK, B, a);
            }
            case EYE -> {                                                                                 // Heavenly Eye (clip: "white spikes / tendrils shoot through the air"): white spikes radiate from the wielder, not an eye
                float open = ease(Math.min(1f, p * 2.5f));
                for (int k = 0; k < 10; k++) {
                    double ang = k * Math.PI / 5 + 0.3, up = Math.sin(k * 1.7) * 0.5;
                    double rr = size * (0.6 + 0.4 * rnd(k)) * open;
                    line(ox, oy, oz, ox + Math.cos(ang) * rr * 1.2 * (dx * 0 + 1), oy + up * rr * 0.4, oz + Math.sin(ang) * rr * 1.2, 0.07f, STREAK, k % 2 == 0 ? A : B, a);
                }
                bb(ox, oy, oz, 0.5f * size / 3f, 0.5f * size / 3f, 0f, FLARE, A, a * 0.8f);
            }
            case DOME -> {                                                                                // Slow Shield: rings settle slowly round him and slow streaks hang in the air
                for (int k = 0; k < 3; k++) {
                    float rr = size * (1f - 0.25f * k) * (0.7f + 0.3f * (float) Math.sin(age * 0.08f + k));
                    bb(ox, oy - 0.8f + 0.7f * k, oz, rr, rr, (float) (Math.PI / 4), RING, k == 1 ? B : A, a * 0.8f);
                }
                for (int k = 0; k < 6; k++) {
                    double ang = k * Math.PI / 3 + age * 0.03;
                    line(ox + Math.cos(ang) * size * 0.8, oy + 2.2, oz + Math.sin(ang) * size * 0.8, ox + Math.cos(ang) * size * 0.8, oy - 0.8, oz + Math.sin(ang) * size * 0.8, 0.05f, STREAK, B, a * 0.6f);
                }
            }
            case ORBITS -> {                                                                              // Parallel Thought: two rings of motes circle him, one tilted against the other
                for (int k = 0; k < 2; k++) for (int i = 0; i < 6; i++) {
                    double ang = i * Math.PI / 3 + age * (k == 0 ? 0.2 : -0.17);
                    double r = size * (1f + 0.15f * k);
                    double yy = k == 0 ? Math.sin(ang) * 0.4 : Math.cos(ang) * 0.7;
                    bb(ox + Math.cos(ang) * r, oy + 0.2 + yy + k * 0.5, oz + Math.sin(ang * (k == 0 ? 1 : 1)) * r * (k == 0 ? 1.0 : 0.6), 0.28f, 0.28f, 0f, DOT, k == 0 ? A : B, a);
                }
                bb(ox, oy + 0.3, oz, 0.7f + 0.2f * (float) Math.sin(age * 0.3f), 0.7f + 0.2f * (float) Math.sin(age * 0.3f), age * 0.1f, FLARE, A, a * 0.8f);
            }
            case BLADES_SPIN -> {                                                                         // Form Transformation: three blades turn round him, then fold in
                float r = size * (1f - 0.4f * ease(p));
                for (int i = 0; i < 3; i++) {
                    double ang = i * Math.PI * 2 / 3 + age * 0.35;
                    double cx = ox + Math.cos(ang) * r, cz = oz + Math.sin(ang) * r;
                    line(cx - Math.sin(ang) * 0.9, oy + 0.2, cz + Math.cos(ang) * 0.9, cx + Math.sin(ang) * 0.9, oy + 0.2, cz - Math.cos(ang) * 0.9, 0.3f, STREAK, i == 0 ? A : B, a);
                    bb(cx, oy + 0.2, cz, 0.35f, 0.35f, 0f, FLARE, A, a);
                }
                flat(ox, oy - 0.9, oz, r, RING, B, a * 0.7f);
            }
            case GHOSTS -> {                                                                              // Doppelganger Creation: three pale copies stand round him for a moment
                for (int i = 0; i < 3; i++) {
                    double ang = i * Math.PI * 2 / 3 + 0.5;
                    double gx = ox + Math.cos(ang) * size, gz = oz + Math.sin(ang) * size;
                    float pulse = 0.7f + 0.3f * (float) Math.sin(age * 0.4f + i);
                    line(gx, oy - 0.9, gz, gx, oy + 0.9, gz, 0.6f, STREAK, A, a * 0.6f * pulse);
                    bb(gx, oy + 1.15, gz, 0.3f, 0.3f, 0f, DOT, B, a * pulse);
                    bb(gx, oy + 0.2, gz, 0.9f, 0.9f, 0f, FLARE, A, a * 0.5f);
                }
            }
            case MOTE_SPIRAL -> {                                                                         // Skill Taker: motes spiral in from ahead and into him
                for (int i = 0; i < 14; i++) {
                    float t = (i / 14f + p) % 1f;
                    double ang = t * 9.0 + i;
                    float r = size * (1f - t) * 0.5f;
                    double cx = ox + dx * size * (1f - t) + Math.cos(ang) * r * rx, cz = oz + dz * size * (1f - t) + Math.cos(ang) * r * rz;
                    bb(cx, oy + dy * size * (1f - t) + Math.sin(ang) * r, cz, 0.22f, 0.22f, 0f, DOT, i % 3 == 0 ? B : A, a * (0.4f + 0.6f * t));
                }
                bb(ox, oy + 0.3, oz, 1.2f * p, 1.2f * p, age * 0.3f, FLARE, B, a);
            }
            case STREAKS -> {                                                                             // High-Speed Thought: speed lines rush past him
                for (int i = 0; i < 10; i++) {
                    float t = (rnd(i) + p * 1.5f) % 1f, side = (rnd(i + 20) - 0.5f) * 5f, hgt = (rnd(i + 40) - 0.2f) * 2.6f;
                    double cx = ox + dx * (size - t * size * 1.4) + rx * side, cz = oz + dz * (size - t * size * 1.4) + rz * side, cy = oy - 0.5 + hgt;
                    line(cx, cy, cz, cx + dx * 2.2, cy, cz + dz * 2.2, 0.1f, STREAK, i % 2 == 0 ? A : B, a * 0.8f);
                }
                bb(ox, oy + 0.3, oz, 1.5f * ease(p), 1.5f * ease(p), 0f, RING, A, a);
            }
        }
    }
}
