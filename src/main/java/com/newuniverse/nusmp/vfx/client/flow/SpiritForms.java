package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Yuno's five spirit forms as they are worn: armour, crown and wings of condensed green wind on the player model as the game has posed it (walking, sneaking, swimming, flying). Zephyr covers the left half and has one wing; Saint has a halo and both;
 * Notos carries his wind as two shells down his back and two over his shoulders. No weapon: the item in the hand stays what it is. Drawn by {@code ModeArmorLayer} in place of the older coat while {@code newLooks.yuno_forms} is on.
 * Cost for a wearer: under 1,000 faces near, under 220 beyond {@link #FAR} blocks or after the third wearer of a frame, none beyond 64. The drawing ({@link SpiritWear}) is in a class of its own, so that a test can count it without the game.
 */
public final class SpiritForms {
    private SpiritForms() {}

    /** From here on the few big pieces are enough (blocks). */
    public static final double FAR = 20;
    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/mode/spirit_forms.png"), SOFT = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/glow_soft.png");
    private static final Matrix4f TO = new Matrix4f(), BACK = new Matrix4f(), FRAME = new Matrix4f(0, 0, -1, 0, 0, -1, 0, 0, -1, 0, 0, 0, 0, 1.5f, 0, 1);      // the frame of the spells (x ahead, y up from the feet, z right) in the player model's own (y down, front -z)
    private static final Vector3f EYE = new Vector3f(), RIGHT = new Vector3f(), UP = new Vector3f();
    private static volatile boolean on = true;

    /** The client option {@code newLooks.yuno_forms}; off = the older coat. */
    public static void set(boolean look) { on = look; }
    public static boolean on() { return on; }

    /**
     * One wearer; the pose stands in the player model's frame. {@code form} 0 Zephyr, 1 Boreas, 2 Euros, 3 Notos, 4 Saint; {@code up} 0..1 how far it has climbed up the body, {@code end} 0..1 how far it has gone again,
     * {@code run} 0..1 how fast the wearer goes, {@code air} 0..1 how much they are flying.
     */
    public static void draw(PoseStack pose, MultiBufferSource buffers, PlayerModel<?> m, int form, float t, float up, float end, float run, float air, boolean far) {
        joint(SpiritFigure.HIP, m.body, 0, 24, 0); joint(SpiritFigure.CHEST, m.body, 0, 24, 0); joint(SpiritFigure.HEAD, m.head, 0, 24, 0);
        joint(SpiritFigure.ARM_R, m.rightArm, -5, 22, 0); joint(SpiritFigure.ARM_L, m.leftArm, 5, 22, 0); joint(SpiritFigure.LEG_R, m.rightLeg, -1.9f, 12, 0); joint(SpiritFigure.LEG_L, m.leftLeg, 1.9f, 12, 0);
        TO.set(pose.last().pose()).mul(FRAME).invertAffine(BACK);
        if (RenderSystem.getProjectionMatrix().m23() == 0) { BACK.transformPosition(EYE.set(0, 0, 1e4f)); RIGHT.set(1, 0, 0); UP.set(0, 1, 0); }       // the picture in the inventory: seen from the front, without a vanishing point
        else { BACK.getTranslation(EYE); var cam = Minecraft.getInstance().gameRenderer.getMainCamera(); RIGHT.set(cam.getLeftVector()).negate(); UP.set(cam.getUpVector()); }
        BACK.transformDirection(RIGHT).normalize(); BACK.transformDirection(UP).normalize();
        MagicMesh mesh = FlowDraw.MESH.begin(EYE.x, EYE.y, EYE.z, RIGHT.x, RIGHT.y, RIGHT.z, UP.x, UP.y, UP.z, 1, 1);
        SpiritWear.body(mesh, form, t, up, end, run, air, m.body.xRot, far);
        put(mesh, buffers);
    }

    /** The armour of one arm before your own eyes; the pose stands where the game draws the arm of an empty hand. */
    public static void arm(PoseStack pose, MultiBufferSource buffers, boolean right, int form, float t) {
        SpiritFigure.set(right ? SpiritFigure.ARM_R : SpiritFigure.ARM_L, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        TO.set(pose.last().pose()).mul(FRAME).invertAffine(BACK).getTranslation(EYE);
        MagicMesh mesh = FlowDraw.MESH.begin(EYE.x, EYE.y, EYE.z, 1, 0, 0, 0, 1, 0, 1, 1);
        SpiritWear.sleeve(mesh, form, right, t);
        put(mesh, buffers);
    }

    /** A joint from the game's own part: its pivot and angles, from y down and front -z to y up and front +z. */
    private static void joint(int j, ModelPart p, float rx, float ry, float rz) { SpiritFigure.set(j, rx, ry, rz, p.x, 24 - p.y, -p.z, p.xRot, -p.yRot, -p.zRot); }

    private static void put(MagicMesh m, MultiBufferSource buffers) {
        for (int pass = 0; pass < 3; pass++) {                                              // the plates, the thin wind, the light: one buffer each
            VertexConsumer to = null;
            for (int i = 0, n = m.quads(); i < n; i++) {
                if (pass != (m.tex[i] == SpiritWear.SHEET ? 0 : m.add[i] ? 2 : 1)) continue;
                if (to == null) to = buffers.getBuffer(pass == 0 ? RenderType.entityTranslucent(SHEET) : pass == 1 ? SafeAdditive.emissive(SOFT) : SafeAdditive.additive(SOFT));
                for (int k = 0; k < 4; k++) {
                    int p = i * 12 + k * 3, u = i * 8 + k * 2;
                    to.addVertex(TO, m.pos[p], m.pos[p + 1], m.pos[p + 2]).setColor(m.col[i * 4 + k]).setUv(m.uv[u], m.uv[u + 1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);      // light of its own: no shade on any side
                }
            }
        }
    }
}
