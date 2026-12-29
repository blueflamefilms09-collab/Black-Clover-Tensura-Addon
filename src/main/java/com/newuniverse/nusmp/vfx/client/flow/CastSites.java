package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Fills {@link MagicArt#SITE} from the level for a drawing that asks: the foes, the caster, the ground. Foes are looked for once every ten ticks for each drawing (at most five run at once) and keep their place in the
 * list; in between only their positions are read. Nothing is sent, nothing is made anew per frame. Render thread only.
 */
final class CastSites {
    private CastSites() {}

    /** The skin of the caster of the drawing that is put down now, or null. */
    static ResourceLocation skin;
    private static final int AGAIN = 10;
    private static final Vector3f V = new Vector3f();
    private static final BlockPos.MutableBlockPos UNDER = new BlockPos.MutableBlockPos();
    private static Matrix4f at;
    private static VfxRenderContext now;
    private static final CastSite.Ground GROUND = CastSites::ground;

    /** Radians round the upright axis that turn +x to where a yaw in degrees looks. */
    static float turn(float yaw) { double a = Math.toRadians(yaw); return (float) Math.atan2(-Math.cos(a), -Math.sin(a)); }

    static void fill(VfxInstance inst, VfxRenderContext ctx, int row, int part, float size, Vec3 round, Matrix4f from, Matrix4f back) {
        CastSite s = MagicArt.SITE;
        s.clear();
        skin = null; at = from; now = ctx; s.ground = GROUND; s.shot = inst.shot; s.said = (int) (inst.payload.seed() & 0xFFFF);
        float reach = MagicArts.seek(row, part, size);
        boolean who = MagicArts.caster(row);
        if (reach <= 0 && !who) return;
        LivingEntity caster = caster(inst, ctx);
        if (who && caster != null) wear(s, caster, ctx.partialTick, back, ctx.camPos);
        if (reach <= 0) return;
        if (inst.foesSeen == Integer.MIN_VALUE || inst.age() - inst.foesSeen >= AGAIN) look(inst, ctx, caster, round, Math.min(32, reach));
        for (int i = 0; i < inst.foeCount; i++) {
            Entity e = ctx.level.getEntity(inst.foes[i]);
            if (e != null) { inst.foeAt[i * 3] = Mth.lerp(ctx.partialTick, e.xOld, e.getX()); inst.foeAt[i * 3 + 1] = Mth.lerp(ctx.partialTick, e.yOld, e.getY()); inst.foeAt[i * 3 + 2] = Mth.lerp(ctx.partialTick, e.zOld, e.getZ()); s.high[i] = e.getBbHeight(); s.wide[i] = e.getBbWidth(); }
            back.transformPosition(V.set((float) (inst.foeAt[i * 3] - ctx.camPos.x), (float) (inst.foeAt[i * 3 + 1] - ctx.camPos.y), (float) (inst.foeAt[i * 3 + 2] - ctx.camPos.z)));
            s.x[i] = V.x; s.y[i] = V.y; s.z[i] = V.z;
            s.friend[i] = caster != null && e instanceof Player p && p.isAlliedTo(caster);
            if (e == null) { s.high[i] = 1.8f; s.wide[i] = 0.6f; }                              // gone: its last place
            else s.turn[i] = angle(back, e instanceof LivingEntity l ? Mth.rotLerp(ctx.partialTick, l.yBodyRotO, l.yBodyRot) : e.getYRot());
        }
        s.foes = inst.foeCount;
    }

    /** Who cast it: sent along with an effect of the table, else the one it follows, else who stands at its beginning. */
    private static LivingEntity caster(VfxInstance inst, VfxRenderContext ctx) {
        List<AbstractClientPlayer> all = ctx.level.players();
        if ((SpellLooks.part(inst.payload.seed()) & SpellLooks.EXTRA) != 0) for (int i = 0; i < all.size(); i++) if (SpellLooks.by(inst.payload.seed(), all.get(i).getId())) return all.get(i);
        if (ctx.level.getEntity(inst.payload.followEntity()) instanceof LivingEntity l) return l;
        AbstractClientPlayer near = null;
        double best = 6.25;
        for (int i = 0; i < all.size(); i++) { AbstractClientPlayer p = all.get(i); double d = p.distanceToSqr(inst.payload.from()); if (d < best) { best = d; near = p; } }
        return near;
    }

    private static void look(VfxInstance inst, VfxRenderContext ctx, LivingEntity caster, Vec3 round, float reach) {
        inst.foesSeen = inst.age();
        if (inst.foes == null) { inst.foes = new int[CastSite.MOST]; inst.foeAt = new double[CastSite.MOST * 3]; }
        if (inst.foeCount == CastSite.MOST) return;
        List<LivingEntity> there = ctx.level.getEntitiesOfClass(LivingEntity.class, new AABB(round, round).inflate(reach), e -> e != caster && e.isAlive() && !e.isInvisible() && !e.isSpectator() && !(e instanceof ArmorStand)
                && e.position().distanceToSqr(round) <= (reach + 1) * (reach + 1) && !(caster != null && e instanceof OwnableEntity o && caster.getUUID().equals(o.getOwnerUUID())));
        there.sort(Comparator.comparingDouble(e -> e.distanceToSqr(round)));
        next: for (LivingEntity e : there) {
            for (int i = 0; i < inst.foeCount; i++) if (inst.foes[i] == e.getId()) continue next;
            inst.foes[inst.foeCount++] = e.getId();
            if (inst.foeCount == CastSite.MOST) return;
        }
    }

    private static void wear(CastSite s, LivingEntity e, float partial, Matrix4f back, Vec3 cam) {
        s.caster = true;
        back.transformPosition(V.set((float) (Mth.lerp(partial, e.xOld, e.getX()) - cam.x), (float) (Mth.lerp(partial, e.yOld, e.getY()) - cam.y), (float) (Mth.lerp(partial, e.zOld, e.getZ()) - cam.z)));
        s.cx = V.x; s.cy = V.y; s.cz = V.z;
        float body = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
        s.body = angle(back, body);
        s.head = (float) Math.toRadians(Mth.wrapDegrees(Mth.rotLerp(partial, e.yHeadRotO, e.yHeadRot) - body));
        s.nod = (float) Math.toRadians(e.getViewXRot(partial));
        s.step = e.walkAnimation.position(partial);
        s.stride = Math.min(1, e.walkAnimation.speed(partial));
        s.blow = e.getAttackAnim(partial);
        s.sneaks = e.isCrouching();
        s.slim = e instanceof AbstractClientPlayer p && p.getSkin().model() == PlayerSkin.Model.SLIM;
        skin = e instanceof AbstractClientPlayer p ? p.getSkin().texture() : null;
    }

    /** A yaw in degrees as an angle from +x to +z in the drawing's frame. */
    private static float angle(Matrix4f back, float yaw) {
        double a = Math.toRadians(yaw);
        back.transformDirection(V.set((float) -Math.sin(a), 0, (float) Math.cos(a)));
        return (float) Math.atan2(V.z, V.x);
    }

    /** The colours of the map are brighter than the blocks look, grass and leaves most of all. */
    private static int tone(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, k = g > r && g > b ? 195 : 230;
        return r * k >> 8 << 16 | g * k >> 8 << 8 | b * k >> 8;
    }

    /** The colour of the first block under a point, at most three blocks down; 0 = there is none. */
    private static int ground(float x, float y, float z) {
        at.transformPosition(V.set(x, y, z));
        double wx = V.x + now.camPos.x, wy = V.y + now.camPos.y + 0.1, wz = V.z + now.camPos.z;
        for (int i = 0; i < 4; i++) {
            var block = now.level.getBlockState(UNDER.set(Mth.floor(wx), Mth.floor(wy) - i, Mth.floor(wz)));
            int c = block.isAir() ? 0 : block.getMapColor(now.level, UNDER).col;
            if (c != 0) return tone(c);
        }
        return 0;
    }
}
