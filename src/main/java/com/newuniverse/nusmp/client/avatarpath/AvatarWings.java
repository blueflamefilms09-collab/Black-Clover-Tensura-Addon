package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.client.aura.AuraRender;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The daemon's wings: arm, forearm, thumb claw and four finger bones, with skin the fingers stretch and fold. One wing is built once and drawn twice (mirrored), 202 quads a daemon.
 * The shapes and the beat are those of docs/previews/avatar_looks/styles/make_wings.py. A pose is five numbers: raise and sweep of the shoulder, bend of the elbow, turn of the wrist (degrees), spread of the fingers (0 to 1).
 */
final class AvatarWings {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/entity/avatar/daemon_wings.png");
    private static final int[] FINGERS = {19, 18, 15, 12}, SKIN_TOP = {0, 12, 23}, SKIN_TALL = {12, 11, 9};
    private static final float WEDGE = 32;
    private static final float[] FOLD = {-22, -52, 100, -140, .5f}, OPEN = {38, -20, -22, 14, 1}, UP = {66, -38, -18, 10, .92f}, DOWN = {4, 4, -12, 4, 1}, GLIDE = {30, -24, -20, 16, 1};

    /** Where one daemon's wings are now. */
    private static final class Now {
        final float[] rest = FOLD.clone();
        float flapping, beat;
        long last, busyUntil;
    }

    private static final Map<LivingEntity, Now> NOW = new WeakHashMap<>();
    private static final float[] POSE = new float[5];
    private static ModelPart root, sweep, arm, armSkin, fore, foreSkin, hand;
    private static final ModelPart[] finger = new ModelPart[4], fingerSkin = new ModelPart[3];

    private AvatarWings() {}

    private static void build() {
        MeshDefinition mesh = new MeshDefinition();
        Set<Direction> front = Set.of(Direction.NORTH);           // skins are flat and drawn from both sides: one face, or the two would flicker
        PartDefinition s = mesh.getRoot().addOrReplaceChild("sweep", CubeListBuilder.create(), PartPose.offset(1.2f, 3.5f, 2.6f));
        PartDefinition a = s.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(0, 53).addBox(-.5f, -1, -1, 8, 2, 2), PartPose.ZERO);
        a.addOrReplaceChild("skin", CubeListBuilder.create().texOffs(0, 44).addBox(0, 0, .3f, 7, 9, 0, front), PartPose.ZERO);
        PartDefinition f = a.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(0, 53).addBox(-.5f, -.75f, -.75f, 10.5f, 1.5f, 1.5f).addBox(9.1f, -1, -1, 1.9f, 2, 2), PartPose.offset(7, 0, 0));
        f.addOrReplaceChild("skin", CubeListBuilder.create().texOffs(0, 32).addBox(0, 0, .5f, 10, 12, 0, front), PartPose.ZERO);
        f.addOrReplaceChild("claw", CubeListBuilder.create().texOffs(0, 59).addBox(0, -.5f, -.5f, 3, 1, 1), PartPose.offsetAndRotation(10, 0, 0, 0, 0, -62 * Mth.DEG_TO_RAD));
        PartDefinition h = f.addOrReplaceChild("hand", CubeListBuilder.create(), PartPose.offset(10, 0, 0));
        for (int k = 0; k < 4; k++) {
            float l = FINGERS[k];
            PartDefinition g = h.addOrReplaceChild("finger" + k, CubeListBuilder.create().texOffs(0, 53).addBox(0, -.5f, -.5f, l * .55f, 1, 1).addBox(l * .5f, -.35f, -.35f, l * .42f, .7f, .7f)
                    .texOffs(0, 59).addBox(l * .9f, -.4f, -.4f, 1.8f, .8f, .8f), PartPose.offset(0, 0, .22f * k));
            if (k < 3) g.addOrReplaceChild("skin", CubeListBuilder.create().texOffs(0, SKIN_TOP[k]).addBox(0, 0, .1f, l, SKIN_TALL[k], 0, front), PartPose.ZERO);
        }
        root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        sweep = root.getChild("sweep");
        arm = sweep.getChild("arm");
        armSkin = arm.getChild("skin");
        fore = arm.getChild("fore");
        foreSkin = fore.getChild("skin");
        hand = fore.getChild("hand");
        for (int k = 0; k < 4; k++) {
            finger[k] = hand.getChild("finger" + k);
            if (k < 3) fingerSkin[k] = finger[k].getChild("skin");
        }
    }

    /** {@code still}: the creation screen's body, which only breathes. {@code cape}: something hangs on the back, so the wings start behind it. */
    static void draw(LivingEntity e, boolean still, boolean cape, ModelPart body, PoseStack pose, MultiBufferSource buffers, int light) {
        if (root == null) build();
        move(e, still);
        sweep.yRot = POSE[1] * Mth.DEG_TO_RAD;
        arm.zRot = -POSE[0] * Mth.DEG_TO_RAD;
        fore.zRot = -POSE[2] * Mth.DEG_TO_RAD;
        hand.zRot = -POSE[3] * Mth.DEG_TO_RAD;
        float step = 3 + (WEDGE - 3) * POSE[4], stretch = Mth.sin(step * Mth.DEG_TO_RAD) / Mth.cos(step * Mth.DEG_TO_RAD) / (float) Math.tan(WEDGE * Mth.DEG_TO_RAD);
        for (int k = 0; k < 4; k++) finger[k].zRot = step * k * Mth.DEG_TO_RAD;
        for (ModelPart skin : fingerSkin) skin.yScale = stretch;
        armSkin.yScale = foreSkin.yScale = .12f + .88f * POSE[4];
        pose.pushPose();
        body.translateAndRotate(pose);
        if (cape) pose.translate(0, 0, 1.3f / 16);
        var to = buffers.getBuffer(AuraRender.cutout(TEXTURE));
        root.render(pose, to, light, OverlayTexture.NO_OVERLAY);
        pose.scale(-1, 1, 1);
        root.render(pose, to, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Folded on the ground, beating in the air and in a fight (and once in a while to stretch), spread when it falls. */
    private static void move(LivingEntity e, boolean still) {
        Now n = NOW.computeIfAbsent(e, k -> new Now());
        long now = Util.getMillis();
        float dt = Math.min(.1f, (now - n.last) / 1000f);
        n.last = now;
        boolean air = !still && !e.onGround() && !e.isInWater() && !e.isPassenger(), glide = air && e.getY() - e.yo < -.15;
        if (!still && (e.swinging || e.hurtTime > 0)) n.busyUntil = now + 1500;
        boolean flap = !glide && (air || now < n.busyUntil) || !still && (now + e.getId() * 977L) % 9000 < 1450;
        float[] rest = glide ? GLIDE : now < n.busyUntil ? OPEN : FOLD;
        float ease = 1 - (float) Math.exp(-7 * dt), breath = Mth.sin(now % 2200 / 2200f * Mth.TWO_PI) * .5f + .5f;
        for (int k = 0; k < 5; k++) n.rest[k] += (rest[k] - n.rest[k]) * ease;
        n.flapping += ((flap ? 1 : 0) - n.flapping) * ease;
        n.beat = n.flapping < .02f ? 0 : (n.beat + dt / .72f) % 1;
        float lift = n.beat > .4f ? Mth.sin(Mth.PI * (n.beat - .4f) / .6f) : 0;
        float a = beat(n.beat), b = beat(n.beat - .07f), c = beat(n.beat - .14f);
        for (int k = 0; k < 5; k++) {
            float at = k < 2 ? a : k == 2 ? b : c, beating = DOWN[k] + (UP[k] - DOWN[k]) * at - lift * (k == 2 ? 26 : k == 3 ? 16 : k == 4 ? .2f : 0);
            float resting = n.rest[k] + breath * (k < 2 ? 3 : k == 4 ? .06f : -3 * (k == 2 ? 1 : -1));
            POSE[k] = resting + (beating - resting) * n.flapping;
        }
        POSE[4] = Mth.clamp(POSE[4], 0, 1);
    }

    /** The shoulder through one beat: a hard pull down (40 %), then a slower lift; 1 = up. */
    private static float beat(float t) {
        t = Mth.positiveModulo(t, 1f);
        return (float) (t < .4f ? 1 - Mth.smoothstep(t / .4f) : Mth.smoothstep((t - .4f) / .6f));
    }
}
