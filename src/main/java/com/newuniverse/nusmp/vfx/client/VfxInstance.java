package com.newuniverse.nusmp.vfx.client;

import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** One running effect on the client. */
public final class VfxInstance {
    public final VfxPayload payload;
    public final VfxShape shape;
    public final AbstractVfxLayer layer;
    public final int color;
    public final int duration;
    public final float power;
    public final long seed;
    private final Vec3 followOffsetFrom, followOffsetTo;
    private int age;
    /** The foes a spell's own drawing asked for ({@code CastSites}): their ids, always in the same place, their last feet (x, y, z), how many, and when they were last looked for. */
    public int[] foes;
    public double[] foeAt;
    public int foeCount, foesSeen = Integer.MIN_VALUE;
    /** Which one of a volley a spell's own drawing is: 0, 1, ... in the order the server sent them in one tick. */
    public int shot;

    VfxInstance(VfxPayload payload, AbstractVfxLayer layer, int color, int duration, ClientLevel level) {
        this.payload = payload;
        this.shape = payload.shapeType();
        this.layer = layer;
        this.color = color;
        this.duration = Math.max(1, duration);
        this.power = (payload.power() <= 0 ? 1 : payload.power()) * scaleFor(shape);
        this.seed = payload.seed();
        Entity e = payload.followEntity() >= 0 ? level.getEntity(payload.followEntity()) : null;
        this.followOffsetFrom = e == null ? null : payload.from().subtract(e.position());
        this.followOffsetTo = e == null ? null : payload.to().subtract(e.position());
    }

    /**
     * 0.57: the owner wanted the new magics' effects three times bigger: cast and impact shapes (FX1 / FX3 of the new attributes)
     * draw at 3x, zone shapes (FX2, power = radius) at 1.5x so the sigil stays readable next to the real area.
     */
    static float scaleFor(VfxShape s) {
        String n = s == null ? "" : s.name();
        if (n.endsWith("_FX1") || n.endsWith("_FX3")) return 3.0f;
        if (n.endsWith("_FX2")) return 1.5f;
        return 1f;
    }

    public int age() { return age; }
    void tick() { age++; }
    /** 1.27.0: ends the effect at the next tick (its layer threw while drawing, or a newer one took its place). */
    public void expire() { age = duration; }
    public boolean done() { return age >= duration; }

    /** 0..1 progress, smooth between ticks. */
    public float progress(float partialTick) { return Math.min(1f, (age + partialTick) / duration); }
    public float ageTicks(float partialTick) { return age + partialTick; }

    /** A fresh random with this effect's seed (same pattern on every client). */
    public RandomSource random() { return RandomSource.create(seed); }

    /** Start point; if following an entity, moves with it. */
    public Vec3 from(VfxRenderContext ctx) { return follow(ctx, payload.from(), followOffsetFrom); }
    public Vec3 to(VfxRenderContext ctx) { return follow(ctx, payload.to(), followOffsetTo); }

    /** 0.45: the body yaw (degrees) of the followed living entity, or NaN when nothing living is followed. */
    public float followYaw(VfxRenderContext ctx) {
        if (payload.followEntity() < 0 || ctx.level == null) return Float.NaN;
        Entity e = ctx.level.getEntity(payload.followEntity());
        if (!(e instanceof net.minecraft.world.entity.LivingEntity le)) return Float.NaN;
        return net.minecraft.util.Mth.lerp(ctx.partialTick, le.yBodyRotO, le.yBodyRot);
    }

    private Vec3 follow(VfxRenderContext ctx, Vec3 fixed, Vec3 offset) {
        if (offset == null) return fixed;
        Entity e = ctx.level.getEntity(payload.followEntity());
        return e == null ? fixed : e.getPosition(ctx.partialTick).add(offset);
    }
}
