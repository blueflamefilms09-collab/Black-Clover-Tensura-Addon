package com.newuniverse.nusmp.client.gacha;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.newuniverse.nusmp.gacha.GachaNet;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Why (6.22.0, owner's Gacha Star spec): a local, client-only presentation of a roll the SERVER already decided. When the Reveal packet arrives and no screen is open, the crystal star assembles in front of the
 * player, a hand reaches in and presses the blue core, and only then the normal result screen opens with that same Reveal (nothing is guessed, nothing is asked of the server, no packet is sent).
 * <p>Timeline (seconds): 0-0.24 motes + jewel, 0.24-0.62 four crystals settle, 0.62-1.15 ready (a click or the auto-press at 1.15 starts the press), press 0-0.18 hand in, 0.18 contact (click sound), 0.42 chime + ripple,
 * 0.42-0.82 aperture, then the result view. A click while pressing skips to the result. Setting off, reduced motion, death, dimension change and a late settings change all finish it at once (result is never lost; a disconnect drops it).
 * <p>Cost: one state object, no entity, no packet; at most ~130 coloured quads per frame in one draw call while it runs (about 1.7 s per roll), nothing when idle.
 */
public final class GachaStarFx {
    private GachaStarFx() {}

    private static GachaNet.Reveal pending;
    private static long startNs;
    private static float pressAt = -1f;
    private static boolean clicked, chimed;
    private static Object level;
    private static CameraType prevCamera;                        // 6.40.0: the view the player had before the third-person animation, restored at the end
    private static float shX, shY, shZ;                          // camera-space shift of the star anchor (third person); zero in first person
    private static final Vector3f P = new Vector3f();
    private static final float READY = 0.92f, AUTO = 1.15f, PRESS_END = 0.82f;
    private static final float R = 0.275f;                       // half of the 0.55 block star

    public static void init() {
        NeoForge.EVENT_BUS.addListener(GachaStarFx::onRender);
        NeoForge.EVENT_BUS.addListener(GachaStarFx::onInput);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { pending = null; prevCamera = null; });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> tick());
    }

    public static boolean active() { return pending != null; }

    /** Starts the presentation; false = not played (setting off, a screen is open, one already runs): the caller opens the result view itself. */
    public static boolean start(GachaNet.Reveal r) {
        Minecraft mc = Minecraft.getInstance();
        if (!GachaStarConfig.animation() || mc.player == null || mc.screen != null) return false;
        if (pending != null) finish();                           // an older one still running: show it now, this one goes straight to the screen
        if (pending != null) return false;
        pending = r; startNs = System.nanoTime(); pressAt = -1f; clicked = false; chimed = false; level = mc.level;
        if (GachaStarConfig.thirdPerson() && prevCamera == null) { prevCamera = mc.options.getCameraType(); if (prevCamera.isFirstPerson()) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); else prevCamera = null; }
        return true;
    }

    private static float now() { return (System.nanoTime() - startNs) / 1.0e9f; }

    private static void finish() {
        GachaNet.Reveal r = pending;
        pending = null;
        restoreCamera();
        if (r != null) GachaClient.openRevealScreen();
    }

    private static void restoreCamera() {
        if (prevCamera != null) { Minecraft.getInstance().options.setCameraType(prevCamera); prevCamera = null; }
    }

    private static void tick() {
        if (pending == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { pending = null; prevCamera = null; return; }
        if (mc.level != level || !mc.player.isAlive() || !GachaStarConfig.animation() || mc.screen != null) { finish(); return; }
        float t = now();
        if (GachaStarConfig.reduced()) { if (t > 0.6f) finish(); return; }
        if (pressAt < 0f && t >= AUTO) pressAt = t;
        if (pressAt >= 0f) {
            float p = t - pressAt;
            if (!clicked && p >= 0.18f) { clicked = true; mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND); mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 0.8f, 1f)); }
            if (!chimed && p >= 0.42f) { chimed = true; mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f, 1.1f)); }
            if (p >= PRESS_END) finish();
        }
    }

    /** A fresh Use / Attack click while the star shows: starts the press early once ready, skips to the result while pressing; never swings or uses an item. */
    private static void onInput(InputEvent.InteractionKeyMappingTriggered e) {
        if (pending == null || !(e.isUseItem() || e.isAttack())) return;
        e.setCanceled(true); e.setSwingHand(false);
        if (GachaStarConfig.reduced()) { finish(); return; }
        float t = now();
        if (pressAt < 0f) { if (t >= READY) pressAt = t; }
        else finish();
    }

    // ---------------------------------------------------------------- drawing (camera space: x right, y up, z forward)
    private static float ease(float x) { x = Mth.clamp(x, 0f, 1f); return x * x * (3f - 2f * x); }
    private static float back(float x) { x = Mth.clamp(x, 0f, 1f) - 1f; return 1f + x * x * (2.7f * x + 1.7f); }

    private static void onRender(RenderLevelStageEvent ev) {
        if (pending == null || ev.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || GachaStarConfig.reduced() && now() > 0.6f) return;
        Camera cam = ev.getCamera();
        Matrix4f mv = ev.getModelViewMatrix();
        Vector3f right = new Vector3f(cam.getLeftVector()).negate(), up = new Vector3f(cam.getUpVector()), look = new Vector3f(cam.getLookVector());
        float t = now();
        shX = shY = shZ = 0f;
        if (cam.isDetached()) {                                   // third person: put the star where it would be in front of the player's eyes, expressed in camera space
            float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(true);
            net.minecraft.world.phys.Vec3 w = mc.player.getEyePosition(pt).add(mc.player.getViewVector(pt).scale(1.1)).add(0, -0.10, 0).subtract(cam.getPosition());
            shX = (float) (w.x * right.x + w.y * right.y + w.z * right.z);
            shY = (float) (w.x * up.x + w.y * up.y + w.z * up.z) + 0.10f;
            shZ = (float) (w.x * look.x + w.y * look.y + w.z * look.z) - 1.1f;
        }
        boolean red = GachaStarConfig.reduced();
        float p = pressAt < 0f ? -1f : t - pressAt;

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Frame f = new Frame(bb, mv, right, up, look);

        float fade = red ? Mth.clamp(1f - Math.abs(t - 0.3f) / 0.3f, 0f, 1f) : Mth.clamp(t / 0.2f, 0f, 1f);
        float contract = p < 0.18f ? 1f : p < 0.30f ? 1f - 0.12f * ease((p - 0.18f) / 0.12f) : 0.88f + 0.12f * ease((p - 0.30f) / 0.3f);
        float sink = p < 0.18f ? 0f : p < 0.24f ? ease((p - 0.18f) / 0.06f) : 1f - ease((p - 0.24f) / 0.18f);
        float ready = red ? 1f : ease((t - 0.62f) / 0.3f);
        float ax = 0f, ay = -0.10f;                                  // anchor: slightly below the crosshair, 1.1 blocks ahead

        // jewel + bezel + bearings + accents
        float bez = 0.046f;
        f.disc(ax, ay, 1.1f, bez * 1.0f, 16, 0xE6B84A, 0.95f * fade, 0f);
        f.disc(ax, ay, 1.1f - 0.0005f, bez * 0.68f, 16, 0x101B3A, 0.95f * fade, 0f);
        float jr = 0.030f * (0.9f + 0.15f * ready);
        f.disc(ax, ay, 1.1f + 0.055f * sink, jr, 14, sink > 0.05f ? 0x5AA8FF : 0x3E86FF, fade, 0f);
        f.disc(ax, ay, 1.1f + 0.055f * sink - 0.001f, jr * 0.45f, 10, 0xE6F6FF, fade * (0.5f + 0.5f * ready), 0f);
        for (int i = 0; i < 4; i++) {
            float a = (float) (Math.PI / 4 + i * Math.PI / 2);
            f.disc(ax + Mth.cos(a) * 0.065f * contract, ay + Mth.sin(a) * 0.065f * contract, 1.1f, 0.009f, 6, 0xE6B84A, fade * ready, 0f);
        }
        for (int s = -1; s <= 1; s += 2) f.quad(ax + s * 0.05f, ay + 0.085f, 1.1f, 0.022f, 0.004f, 0xC9D4E4, fade * ready, 0.35f * s);

        // four crystals (bipyramids), arriving from the cardinal directions with a small overshoot
        float arrive = red ? 1f : back((t - 0.24f) / 0.38f);
        for (int i = 0; i < 4; i++) {
            float a = (float) (i * Math.PI / 2);
            float dx = Mth.cos(a), dy = Mth.sin(a);
            float dist = (0.095f + 0.04f * (1f - Mth.clamp(arrive, 0f, 1f)) * 6f) * contract * (1f + 0.04f * Mth.clamp(arrive - 1f, -1f, 1f));
            float len = R - 0.095f;
            float ca = red ? fade : Mth.clamp((t - 0.24f) / 0.2f, 0f, 1f) * fade;
            f.crystal(ax, ay, dx, dy, dist, len * contract, 0.045f, ca);
        }

        if (!red) {
            // motes rising to the jewel (0 - 0.24 s)
            if (t < 0.4f) for (int i = 0; i < 4; i++) {
                float k = ease(t / 0.24f);
                float a = (float) (i * Math.PI / 2 + 0.6);
                f.quad(ax + Mth.cos(a) * 0.09f * (1f - k), ay - 0.12f * (1f - k) + Mth.sin(a) * 0.03f, 1.1f, 0.008f, 0.008f, 0x7FE8FF, (1f - ease((t - 0.24f) / 0.16f)), 0f);
            }
            // tilted orbit: front half and back half, with a ripple after the press
            float spin = t * 1.6f;
            for (int i = 0; i < 28; i++) {
                float u = i / 28f, a = spin + u * Mth.TWO_PI;
                float ox = Mth.cos(a) * 0.30f, oz = Mth.sin(a) * 0.08f, oy = Mth.cos(a) * 0.09f;
                float rip = p >= 0.3f ? Mth.clamp(1f - Math.abs(((p - 0.3f) / 0.3f) - u) * 8f, 0f, 1f) : 0f;
                f.quad(ax + ox, ay + oy, 1.1f + oz, 0.016f, 0.006f, rip > 0 ? 0xE9F6FF : 0x4FD8FF, fade * ready * (oz < 0 ? 0.35f : 0.8f) * (0.4f + 0.6f * rip + 0.3f * u), 0f);
            }
            // aperture
            if (p >= 0.42f) f.disc(ax, ay, 1.1f + 0.002f, 0.19f * ease((p - 0.42f) / 0.4f), 20, 0xDDF6FF, 0.85f * ease((p - 0.42f) / 0.4f), 0f);

            // the reaching hand: a skin-coloured block from the lower side of the free hand, toward the jewel
            if (p >= 0f) {
                float side = mc.options.mainHand().get() == HumanoidArm.RIGHT ? -1f : 1f;     // the free hand presses: left hand for right-handed play
                float in = p < 0.18f ? ease(p / 0.18f) : 1f - ease((p - 0.18f) / 0.24f);
                float hx = ax + side * (0.28f * (1f - in) + 0.018f), hy = ay - 0.22f * (1f - in) - 0.02f, hz = 1.1f - 0.12f + 0.055f * sink;
                f.quad(hx, hy, hz, 0.026f, 0.05f, 0xC98E63, 0.97f, 0f);
                f.quad(hx + side * 0.01f, hy - 0.09f, hz - 0.005f, 0.02f, 0.06f, 0x3F5FA8, 0.97f, 0f);   // sleeve
            }
        }
        MeshData mesh = bb.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    /** Camera-space drawing helper: everything is placed as (x right, y up, z ahead) and sent through the level's model-view matrix. */
    private record Frame(BufferBuilder bb, Matrix4f mv, Vector3f r, Vector3f u, Vector3f l) {
        void v(float x, float y, float z, int rgb, float a) {
            P.set(r).mul(x + shX).fma(y + shY, u).fma(z + shZ, l);
            mv.transformPosition(P);
            bb.addVertex(P.x, P.y, P.z).setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, (int) (255 * Mth.clamp(a, 0f, 1f)));
        }
        void tri(float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int rgb, float a) {
            v(x1, y1, z1, rgb, a); v(x2, y2, z2, rgb, a); v(x3, y3, z3, rgb, a); v(x3, y3, z3, rgb, a);
        }
        void quad(float cx, float cy, float cz, float hw, float hh, int rgb, float a, float tilt) {
            v(cx - hw, cy - hh + tilt * 0.01f, cz, rgb, a); v(cx + hw, cy - hh - tilt * 0.01f, cz, rgb, a); v(cx + hw, cy + hh - tilt * 0.01f, cz, rgb, a); v(cx - hw, cy + hh + tilt * 0.01f, cz, rgb, a);
        }
        void disc(float cx, float cy, float cz, float rad, int seg, int rgb, float a, float unused) {
            if (a <= 0.01f) return;
            for (int i = 0; i < seg; i += 2) {
                float a0 = i * Mth.TWO_PI / seg, a1 = (i + 1) * Mth.TWO_PI / seg, a2 = (i + 2) * Mth.TWO_PI / seg;
                v(cx, cy, cz, rgb, a); v(cx + Mth.cos(a0) * rad, cy + Mth.sin(a0) * rad, cz, rgb, a);
                v(cx + Mth.cos(a1) * rad, cy + Mth.sin(a1) * rad, cz, rgb, a); v(cx + Mth.cos(a2) * rad, cy + Mth.sin(a2) * rad, cz, rgb, a);
            }
        }
        /** One crystal point: a bipyramid along (dx,dy) starting 'dist' from the centre, tip facing outward, width w. */
        void crystal(float cx, float cy, float dx, float dy, float dist, float len, float w, float a) {
            if (a <= 0.01f) return;
            float px = -dy, py = dx;                                  // tangent
            float bx = cx + dx * dist, by = cy + dy * dist;           // inner tip
            float mx = cx + dx * (dist + len * 0.35f), my = cy + dy * (dist + len * 0.35f);   // widest point
            float tx = cx + dx * (dist + len), ty = cy + dy * (dist + len);                   // outer tip
            float z0 = 1.1f, zt = 0.02f;
            float[] sx = {px * w, 0f, -px * w, 0f}, sy = {py * w, 0f, -py * w, 0f}, sz = {0f, zt, 0f, -zt};
            int[] col = {0x2E7BFF, 0x6AC4FF, 0x1C55D6, 0x9BE3FF};
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                tri(mx + sx[i], my + sy[i], z0 + sz[i], mx + sx[j], my + sy[j], z0 + sz[j], tx, ty, z0, col[i], a);
                tri(mx + sx[i], my + sy[i], z0 + sz[i], mx + sx[j], my + sy[j], z0 + sz[j], bx, by, z0, col[(i + 2) % 4], a);
            }
        }
    }
}
