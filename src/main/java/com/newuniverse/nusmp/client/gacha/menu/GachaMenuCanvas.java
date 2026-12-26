package com.newuniverse.nusmp.client.gacha.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.NUShaders;
import com.newuniverse.nusmp.client.relics.hand.HandItemRenderer;
import com.newuniverse.nusmp.client.gacha.GachaArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** The game half of {@link GachaCanvas}: gathers the quads of one picture into one draw call, and lets the game draw its own items and long texts in between. A new card face is read from disk at most once per frame, so opening the followers does not make the game stutter. */
public final class GachaMenuCanvas implements GachaCanvas {
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    private static final Set<AbstractTexture> SMOOTH = Collections.newSetFromMap(new WeakHashMap<>());

    private final Minecraft mc = Minecraft.getInstance();
    private GuiGraphics g;
    private Matrix4f pose;
    private BufferBuilder buffer;
    private String open;
    private float s, ox, oy;
    private boolean read;           // a card face was read from disk in this frame

    public void begin(GuiGraphics g, float s, float ox, float oy) { this.g = g; this.s = s; this.ox = ox; this.oy = oy; read = false; g.flush(); pose = new Matrix4f(g.pose().last().pose()); }
    public void end() { flush(); RenderSystem.enableDepthTest(); }

    private static boolean art(String t) { return t.startsWith("card:") || t.startsWith("back:") || t.startsWith("icon:"); }
    private static ResourceLocation tex(String t) {
        return TEX.computeIfAbsent(t, k -> k.startsWith("card:") ? GachaArt.face(k.substring(5)) : k.startsWith("back:") ? GachaArt.back(Integer.parseInt(k.substring(5))) : k.startsWith("icon:") ? ResourceLocation.parse(k.substring(5)) : ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/" + (k.indexOf('/') < 0 ? "gacha/menu/" : "") + k + ".png"));
    }
    /** The face if it is loaded or may be read now, else the back of a card until its turn comes. */
    private String ready(String t) {
        if (!t.startsWith("card:")) return t;
        TextureManager m = mc.getTextureManager(); ResourceLocation r = tex(t);
        if (m.getTexture(r, null) != null) return t;
        if (read) return "back:3";
        read = true; flush(); m.getTexture(r); return t;
    }
    @Override public void warm(String t) { ready(t); }

    @Override public void quad(String t, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) {
        t = ready(t);
        if (!t.equals(open)) { flush(); open = t; buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); }
        boolean straight = art(t);
        corner(x[0], y[0], u0, v0, c0, add, straight); corner(x[1], y[1], u0, v1, c1, add, straight); corner(x[2], y[2], u1, v1, c2, add, straight); corner(x[3], y[3], u1, v0, c3, add, straight);
    }
    private void corner(float x, float y, float u, float v, int c, boolean add, boolean straight) {
        int a = c >>> 24; float k = straight ? 1 : a / 255f;
        buffer.addVertex(pose, ox + x * s, oy + y * s, 0).setUv(u, v).setColor(Math.round((c >> 16 & 255) * k), Math.round((c >> 8 & 255) * k), Math.round((c & 255) * k), add ? 1 : a);
    }
    private void flush() {
        if (buffer == null) return;
        MeshData m = buffer.build(); boolean straight = art(open), icon = open.startsWith("icon:"); ResourceLocation r = tex(open); buffer = null; open = null;
        if (m == null) return;
        ShaderInstance ink = NUShaders.gachaInk();
        RenderSystem.disableDepthTest(); RenderSystem.enableBlend(); RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.setShaderTexture(0, r);
        if (straight) { if (!icon) smooth(r); RenderSystem.defaultBlendFunc(); RenderSystem.setShader(GameRenderer::getPositionTexColorShader); }
        else {
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            if (ink != null) RenderSystem.setShader(() -> ink); else RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        }
        BufferUploader.drawWithShader(m); RenderSystem.defaultBlendFunc();
    }
    /** Nearer squares hide farther ones by the depth buffer, which is emptied first: nothing drawn before can cut into the model. */
    @Override public void mesh(String t, float[] m, int n, int[] rgb) {
        flush(); if (n <= 0) return;
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < n * 4; i++) { int o = i * 5; b.addVertex(pose, ox + m[o] * s, oy + m[o + 1] * s, 90 - 2 * m[o + 2]).setUv(m[o + 3], m[o + 4]).setColor(rgb[i >> 2] | 0xFF000000); }
        MeshData d = b.build(); if (d == null) return;
        RenderSystem.enableDepthTest(); RenderSystem.depthMask(true); RenderSystem.clear(256, Minecraft.ON_OSX); RenderSystem.disableBlend(); RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, tex(t)); RenderSystem.setShader(GameRenderer::getPositionTexColorShader); BufferUploader.drawWithShader(d); RenderSystem.enableBlend(); RenderSystem.disableDepthTest();
    }
    /** The cards are 1024 pixels wide and shown at a tenth of that: smaller copies of the picture (made by the graphics card, once) keep them clean. The picture itself is not changed. */
    private void smooth(ResourceLocation r) {
        AbstractTexture t = mc.getTextureManager().getTexture(r);
        if (!SMOOTH.add(t)) return;
        RenderSystem.bindTexture(t.getId());
        RenderSystem.texParameter(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAX_LEVEL, 5); RenderSystem.texParameter(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAX_LOD, 5);
        RenderSystem.texParameter(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR_MIPMAP_LINEAR); RenderSystem.texParameter(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
        GL30.glGenerateMipmap(GL30.GL_TEXTURE_2D);
    }

    @Override public void item(Object o, float cx, float cy, float size) {
        if (!(o instanceof ItemStack st) || st.isEmpty() || size <= 0) return;
        flush(); RenderSystem.enableDepthTest(); float k = size / 16 * s; var p = g.pose();
        p.pushPose(); p.translate(ox + cx * s, oy + cy * s, 100 - 150 * k); p.scale(k, k, k); g.renderItem(st, -8, -8); p.popPose(); g.flush();      // -150: the game lifts items by 150, which would grow with the size and cut through tooltips
    }
    /** The box around a model, found by letting the game draw it once into this instead of the screen. */
    private static final class Box implements VertexConsumer {
        final float[] b;
        Box(float[] b) { this.b = b; }
        @Override public VertexConsumer addVertex(float x, float y, float z) { b[0] = Math.min(b[0], x); b[1] = Math.min(b[1], y); b[2] = Math.min(b[2], z); b[3] = Math.max(b[3], x); b[4] = Math.max(b[4], y); b[5] = Math.max(b[5], z); return this; }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer setUv(float u, float v) { return this; }
        @Override public VertexConsumer setUv1(int u, int v) { return this; }
        @Override public VertexConsumer setUv2(int u, int v) { return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
    }
    /** A model's box, and whether it stands upright by itself (a worn relic) or is a thing to grip (a weapon: a blade points up). */
    private record Shape(float[] box, boolean upright) {}
    private final Map<ItemStack, Shape> shapes = new java.util.IdentityHashMap<>();
    private boolean model(ItemStack st, PoseStack p, MultiBufferSource to) {
        if (HandItemRenderer.show(st, p, to)) return true;
        mc.getItemRenderer().renderStatic(st, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, p, to, mc.level, 0); return false;
    }
    private Shape shape(ItemStack st) {
        return shapes.computeIfAbsent(st, k -> {
            float[] b = {9, 9, 9, -9, -9, -9}; boolean up;
            try { up = model(st, new PoseStack(), type -> new Box(b)); } catch (RuntimeException e) { return new Shape(null, false); }
            return new Shape(b[3] - b[0] > .01f && b[3] - b[0] < 16 && b[4] - b[1] < 16 ? b : null, up);
        });
    }
    /** The broad side is turned to the viewer, a weapon leans a little, all of them sway, and every model is brought to the same size, whatever its length. */
    @Override public void held(Object o, float cx, float cy, float size, double t) {
        if (!(o instanceof ItemStack st) || st.isEmpty() || size <= 0) return;
        Shape sh = shape(st); float[] b = sh.box();
        if (b == null) { item(o, cx, cy, size * .6f); return; }
        float w = b[3] - b[0], h = b[4] - b[1], d = b[5] - b[2], wide = Math.max(w, d), big = Math.max(h, wide), slim = Math.min(1, big / Math.max(.01f, Math.min(h, wide)) - 1), k = Math.min(size * (.68f + .32f * slim) / big, size * .76f / wide) * s;
        flush(); RenderSystem.enableDepthTest(); RenderSystem.depthMask(true); var p = g.pose(); p.pushPose(); p.translate(ox + cx * s, oy + cy * s, 100 + Math.min(250, big * k / 2)); p.scale(k, -k, k);
        if (!sh.upright()) p.mulPose(Axis.ZP.rotationDegrees(-28 * slim));
        p.mulPose(Axis.YP.rotationDegrees((!sh.upright() && d > w ? 90 : 0) + 32 * (float) Math.sin(t * .9))); p.translate(-(b[0] + b[3]) / 2, -(b[1] + b[4]) / 2, -(b[2] + b[5]) / 2);
        Lighting.setupFor3DItems(); model(st, p, g.bufferSource()); g.flush(); p.popPose();
    }
    @Override public void plain(String t, float x, float y, float size, int argb) {
        flush(); float k = size / 9 * s; var p = g.pose();
        p.pushPose(); p.translate(ox + x * s, oy + y * s, 0); p.scale(k, k, 1); RenderSystem.disableDepthTest(); g.drawString(mc.font, t, 0, 0, argb, true); g.flush(); p.popPose();
    }
    @Override public float plainWidth(String t, float size) { return mc.font.width(t) * size / 9; }
    @Override public void clip(float x, float y, float w, float h) { flush(); g.enableScissor((int) Math.floor(ox + x * s), (int) Math.floor(oy + y * s), (int) Math.ceil(ox + (x + w) * s), (int) Math.ceil(oy + (y + h) * s)); }
    @Override public void unclip() { flush(); g.disableScissor(); }
    @Override public float pixels() { return s * (float) mc.getWindow().getGuiScale(); }
}
