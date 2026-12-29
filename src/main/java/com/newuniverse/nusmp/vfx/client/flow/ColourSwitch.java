package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.client.NUShaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

/**
 * The world in two colours for about a second when a great cut lands (owner), and back. The rules are in {@link ScreenColours}. Off with {@code newLooks.colourSwitch}, and with the game's own "Hide Lightning
 * Flashes". Drawn after the level and before the hand and the menus: one copy of the picture and one face a frame, only while it plays. Render thread only.
 */
public final class ColourSwitch {
    private ColourSwitch() {}

    private static volatile boolean on = true;
    private static boolean broken;
    private static ScreenColours now;
    private static int age;
    private static long since = ScreenColours.PAUSE;
    private static TextureTarget copy;

    /** Written by the client config only. */
    public static void set(boolean value) { on = value; }

    static boolean on() { return on && !broken && NUShaders.colourSwitch() != null && !Minecraft.getInstance().options.hideLightningFlash().get(); }
    static boolean playing() { return now != null; }

    /** Starts it if the player is near enough and the last one is long enough ago. */
    static boolean start(ScreenColours c, Vec3 caster, Vec3 foe) {
        var me = Minecraft.getInstance().player;
        if (me == null || !on() || !ScreenColours.may(me.position().distanceTo(caster), me.position().distanceTo(foe), since)) return false;
        now = c; age = 0; since = 0;
        return true;
    }

    /** Each client tick. */
    public static void tick() {
        if (since < ScreenColours.PAUSE) since++;
        if (now != null && (++age >= now.ticks() || !on())) end();
    }

    private static void end() {
        now = null;
        if (copy != null) { copy.destroyBuffers(); copy = null; }
    }

    /** On leaving the world. The pause stays, so that coming back does not start a second one early. */
    public static void clear() { end(); }

    /** {@code /anime_multiverse colourswitch}: to look at it without a spell; the same rules. */
    public static boolean preview() {
        var me = Minecraft.getInstance().player;
        return me != null && start(new ScreenColours(0, ScreenColours.MOST, 0x14040A, 0xF4E4E6), me.position(), me.position());
    }

    public static void draw(float partial) {
        if (now == null) return;
        float k = now.strength(age + partial);
        ShaderInstance sh = NUShaders.colourSwitch();
        if (k < 0.01f || sh == null || broken) return;
        try {
            copyScreen();
            RenderSystem.setShader(() -> sh);
            RenderSystem.setShaderTexture(0, copy.getColorTextureId());
            sh.safeGetUniform("DarkTone").set((now.dark() >> 16 & 255) / 255f, (now.dark() >> 8 & 255) / 255f, (now.dark() & 255) / 255f);
            sh.safeGetUniform("LightTone").set((now.light() >> 16 & 255) / 255f, (now.light() >> 8 & 255) / 255f, (now.light() & 255) / 255f);
            sh.safeGetUniform("Strength").set(k);
            RenderSystem.enableBlend(); RenderSystem.disableDepthTest(); RenderSystem.depthMask(false); RenderSystem.disableCull();
            var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            b.addVertex(-1, -1, 0).setUv(0, 0); b.addVertex(1, -1, 0).setUv(1, 0); b.addVertex(1, 1, 0).setUv(1, 1); b.addVertex(-1, 1, 0).setUv(0, 1);
            BufferUploader.drawWithShader(b.buildOrThrow());
        } catch (RuntimeException | LinkageError e) {
            broken = true;                                            // once: the screen keeps its colours from now on
            LogUtils.getLogger().error("[anime_multiverse] the colour switch could not be drawn and is off until the next start", e);
        } finally {
            RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend(); RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.enableDepthTest();
        }
    }

    private static void copyScreen() {
        var main = Minecraft.getInstance().getMainRenderTarget();
        if (copy == null) copy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        else if (copy.width != main.width || copy.height != main.height) copy.resize(main.width, main.height, Minecraft.ON_OSX);
        GlStateManager._glBindFramebuffer(36008, main.frameBufferId);      // GL_READ_FRAMEBUFFER
        GlStateManager._glBindFramebuffer(36009, copy.frameBufferId);      // GL_DRAW_FRAMEBUFFER
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, copy.width, copy.height, 16384, 9728);   // colour, nearest
        main.bindWrite(false);
    }
}
