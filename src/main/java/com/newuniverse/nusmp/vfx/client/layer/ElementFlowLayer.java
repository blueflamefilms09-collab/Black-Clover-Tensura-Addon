package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.ElementFlow;
import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.flow.FlowDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Set;

/** Sand, Mist, Magma, Explosion, Storm, Steel and Sword Magic (SAND_FX1 .. SWORD_FX3), drawn by {@link FlowDraw}. visual.flowingMagic off = the general shapes their books borrowed before, sent on from here. */
public final class ElementFlowLayer extends AbstractVfxLayer {
    @Override public Set<VfxShape> shapes() { Set<VfxShape> s = EnumSet.range(VfxShape.SAND_FX1, VfxShape.STORM_FX3); s.addAll(EnumSet.range(VfxShape.STEEL_FX1, VfxShape.SWORD_FX3)); return s; }
    @Override public int defaultDuration(VfxShape s) { return s.name().endsWith("1") ? 14 : s.name().endsWith("2") ? 80 : 26; }
    @Override public int defaultColor(VfxShape s) {
        return switch (s) {
            case SAND_FX1, SAND_FX2, SAND_FX3 -> 0xFFD8B878;
            case MIST_FX1, MIST_FX2, MIST_FX3 -> 0xFFC8D2E0;
            case MAGMA_FX1, MAGMA_FX2, MAGMA_FX3 -> 0xFFE0451A;
            case EXPLOSION_FX1, EXPLOSION_FX2, EXPLOSION_FX3 -> 0xFFFF8C1A;
            case STEEL_FX1, STEEL_FX2, STEEL_FX3 -> 0xFFB8C2CC;
            case SWORD_FX1, SWORD_FX2, SWORD_FX3 -> 0xFFD8E2FF;
            default -> 0xFF96D7FF;
        };
    }
    @Override public int hardVertexCap(VfxShape s) { return FlowDraw.has(s) ? FlowDraw.CAP : super.hardVertexCap(s); }
    @Override public int vertexBudget(VfxShape s) { return FlowDraw.has(s) ? FlowDraw.CAP : super.vertexBudget(s); }
    @Override public int planCost(VfxInstance inst, double distance) { return FlowDraw.takes(inst) ? FlowDraw.planCostTrio(distance) : super.planCost(inst, distance); }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (FlowDraw.render(inst, ctx, buf)) return;                                    // visual.flowingMagic; off = what onTick sends
    }

    /** Off: the shape the page asked for, a field again at every pulse. */
    @Override
    public void onTick(VfxInstance inst) {
        int every = ElementFlow.every(inst.seed), age = inst.age();
        if (SolidSpells.flowing() || (every == 0 ? age != 0 : age % every != 0)) return;
        VfxShape before = ElementFlow.before(inst.shape, inst.seed);
        if (before == inst.shape) return;                                               // something this look adds: nothing was there before
        VfxPayload p = inst.payload;
        Minecraft mc = Minecraft.getInstance();
        Entity e = p.followEntity() < 0 || mc.level == null ? null : mc.level.getEntity(p.followEntity());
        Vec3 from = e == null ? p.from() : e.position(), to = e == null ? p.to() : from.add(0, 1, 0);
        boolean area = inst.shape.name().endsWith("2");                                 // an area is sent with its radius, the older ones read a third of it
        VfxPayload old = new VfxPayload(before.ordinal(), from, to, inst.color, every > 0 ? Math.max(10, every + 6) : inst.duration, area ? p.power() / 3 : p.power(), -1, mc.level == null ? 0 : mc.level.random.nextLong());
        mc.tell(() -> VfxManager.get().spawn(old));                                     // not now: the list of effects is being walked
    }
}
