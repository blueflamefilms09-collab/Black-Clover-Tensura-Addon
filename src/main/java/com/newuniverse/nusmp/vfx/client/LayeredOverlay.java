package com.newuniverse.nusmp.vfx.client;

import com.newuniverse.nusmp.vfx.LayeredFamilies;
import com.newuniverse.nusmp.vfx.RobloxMath;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** 5.18.0: draws the layered flipbook of an impact's element family on top of its old drawing (kept), behind {@code vfx.layeredFlipbooks}. 4 quads (8 for fire), bounded by the 100-quad activation cap. */
public final class LayeredOverlay {
    private LayeredOverlay() {}

    public static void draw(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (!RobloxMath.layered()) return;
        if (com.newuniverse.nusmp.vfx.client.flow.FlowDraw.takes(inst)) return;      // flowing magic has no flat picture laid over it
        String fam = LayeredFamilies.family(inst.shape.name());
        if (fam == null) return;
        Vec3 from = inst.from(ctx), to = inst.to(ctx);
        Vec3 at = from.distanceToSqr(to) > 0.25 ? to : from;
        float size = Mth.clamp(4.5f * inst.power, 2f, 18f);
        float t = Mth.clamp(inst.progress(ctx.partialTick) * 1.0f, 0f, 1f);
        RobloxStyle.layeredFamily(buf, ctx, fam, (float) at.x, (float) at.y + size * 0.4f, (float) at.z, size, t, inst.color, 0.85f * (1f - t * t));
        if (inst.age() == 0) VfxShake.add(at, LayeredFamilies.shake(fam) * Math.min(inst.power, 2f), 8);
    }
}
