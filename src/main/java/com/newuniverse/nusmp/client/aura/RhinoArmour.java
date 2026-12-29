package com.newuniverse.nusmp.client.aura;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.geo.GeoAnim;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.geo.GeoModels;
import com.newuniverse.nusmp.client.geo.GeoSpec;
import com.newuniverse.nusmp.client.prop.PropDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Rhinoceros Armor (Vetto) in its new look ({@code newLooks.beast}): a rhinoceros of amber mana round the wearer, who is seen through its flank. Its plates close from the feet up, it steps with the
 * wearer and lowers its head at a run, and at the end the plates drift off. One translucent pass: vanilla sorts the quads of {@code entityTranslucent} back to front when the batch is drawn, so nothing is
 * sorted here. At most {@link #FACES} faces for each wearer (489 near + 5 of light, 376 from {@link #MIDDLE} blocks, 82 from {@link #FAR}), as far as {@link PlayerAuraLayer} draws auras. Nothing is allocated per frame.
 */
final class RhinoArmour {
    private RhinoArmour() {}

    static final int MIDDLE = 16, FAR = 32, FACES = 494;
    /** Ticks: the plates close, they drift off (the lengths of the two clips). */
    static final float CLOSE = 12f, OPEN = 11f;
    /** Vanilla's leg swing: one full step for this much of limbSwing. */
    static final float STRIDE = (float) (Math.PI * 2 / 0.6662);

    private static final GeoSpec[] LOD = {GeoSpec.of("spirit", "rhino_armor"), GeoSpec.of("spirit", "rhino_armor_lod1"), GeoSpec.of("spirit", "rhino_armor_lod2")};
    private static final GeoSpec LIGHT = GeoSpec.of("spirit", "rhino_armor_light");

    static int lod(double distanceSqr) { return distanceSqr < MIDDLE * MIDDLE ? 0 : distanceSqr < FAR * FAR ? 1 : 2; }

    /** How much of the walk is seen: half a walking pace shows all of it; the run takes over from a little above it, so no pose ever jumps. */
    static float walk(float speed) { return Math.min(1f, speed * 2f) * (1f - run(speed)); }
    static float run(float speed) { return Math.max(0f, Math.min(1f, (speed - 0.88f) / 0.12f)); }

    static void paint(AuraContext c) {
        GeoAnim clips = GeoModels.animations(LOD[0].animations());
        if (clips == null) return;
        PoseStack pose = c.pose();
        int lod = lod(Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(c.player()));
        boolean closing = c.t() < CLOSE, opening = !closing && c.left() < OPEN;
        GeoAnim.Clip base = clips.clip(closing ? "appear" : opening ? "vanish" : "idle"), walk = clips.clip("walk"), run = clips.clip("charge");
        if (base == null || walk == null || run == null) return;
        float time = base.time((closing ? c.t() : opening ? OPEN - c.left() : c.t() - CLOSE) / 20f), step = c.limbSwing() / STRIDE;
        float speed = Math.min(1f, c.limbSwingAmount()), w = walk(speed), r = run(speed);
        GeoDraw.drawBlended(pose, c.buffers().getBuffer(AuraRender.translucent(LOD[lod].texture())), GeoModels.model(LOD[lod].model()), base, time,
                walk, walk.time(step * walk.length), w, run, run.time(step * run.length), r, PropDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, AuraRender.alpha(0xFFFFFFFF, c.fade()));
        // a streak of light runs over the shoulders and the rump of one that stands still near you
        GeoAnim light = lod > 0 || closing || opening || speed > 0.1f ? null : GeoModels.animations(LIGHT.animations());
        GeoAnim.Clip streak = light == null ? null : light.clip("idle");
        if (streak != null) GeoDraw.draw(pose, c.buffers().getBuffer(AuraRender.additive(LIGHT.texture())), GeoModels.model(LIGHT.model()), streak, time, GeoDraw.Space.PLAYER,
                PropDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, AuraRender.alpha(0xFFFFFFFF, c.fade()));
    }
}
