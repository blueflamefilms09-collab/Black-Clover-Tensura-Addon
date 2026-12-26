package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxTextures;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.wizard.ArrivalShape;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Set;

/** 7.56.0: the grimoire of the tower, made of light ({@link ArrivalShape}). from = the player it chose (followed), to = the shelf, colour = the magic's, power = 1 + the cover's place in {@link GrimoireCover}. */
public class GrimoireArrivalLayer extends AbstractVfxLayer {
    private static final int VERTICES = 4 * ArrivalShape.MAX;
    private static final GrimoireCover[] COVERS = GrimoireCover.values();

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.GRIMOIRE_ARRIVAL); }
    @Override public int defaultDuration(VfxShape s) { return 100; }
    @Override public int hardVertexCap(VfxShape s) { return VERTICES; }
    @Override public int vertexBudget(VfxShape s) { return VERTICES; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Entity e = ctx.level.getEntity(inst.payload.followEntity());
        Vec3 eye = e == null ? inst.payload.from().add(0, 1.62, 0) : e.getEyePosition(ctx.partialTick), shelf = inst.payload.to();
        double yaw = Math.toRadians(e == null ? 0 : e.getViewYRot(ctx.partialTick));
        GrimoireCover cover = COVERS[Math.floorMod(Math.round(inst.power) - 1, COVERS.length)];
        Vector3f at = new Vector3f();
        ArrivalShape.draw(inst.ageTicks(ctx.partialTick), inst.duration, new double[]{shelf.x, shelf.y, shelf.z}, new double[]{eye.x, eye.y, eye.z}, new double[]{-Math.sin(yaw), Math.cos(yaw)},
                inst.color, cover.kingdom.ordinal(), cover.tier, ctx.detail < .5f ? 2 : 1, (x, y, z, size, argb, glow) ->
                        buf.billboard(ctx, glow ? VfxTextures.GLOW_SOFT : VfxTextures.GLOW, VfxBlend.ADD, at.set((float) (x - ctx.camPos.x), (float) (y - ctx.camPos.y), (float) (z - ctx.camPos.z)), (float) size * (glow ? 2f : 2.6f), 0f, argb));
    }
}
