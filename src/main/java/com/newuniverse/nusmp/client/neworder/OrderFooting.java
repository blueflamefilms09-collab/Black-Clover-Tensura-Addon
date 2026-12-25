package com.newuniverse.nusmp.client.neworder;

import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Footing: the air carries the local player like Frost Walker's ice would. It holds one height, the last one they stood on. Walking off an edge keeps that height; a jump in the air makes a new step under the feet and
 * jumps again; sneaking lets go. A drop of one block or less is walked down as always. The server only says that the rule stands (the seals) and forgives the fall. Cost: two small box checks a tick while it stands.
 */
final class OrderFooting {
    private OrderFooting() {}

    private static double level = Double.NaN;
    private static boolean jumped;

    static void init() {
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Pre e) -> { if (e.getEntity() instanceof LocalPlayer p) before(p); });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity() instanceof LocalPlayer p) after(p); });
    }

    private static boolean stands() {
        for (int i = 0; i < OrderNet.Seals.COUNT; i++) if (OrderClient.seal(i).rule() == Rule.FOOTING.ordinal()) return true;
        return false;
    }

    /** The air does not carry who flies, rides, swims, climbs or sneaks. */
    private static boolean carries(LocalPlayer p) {
        return stands() && !p.getAbilities().flying && !p.isFallFlying() && !p.isPassenger() && !p.isSpectator() && !p.isInWater() && !p.isInLava() && !p.onClimbable() && !p.input.shiftKeyDown;
    }

    private static void before(LocalPlayer p) {
        boolean press = p.input != null && p.input.jumping && !jumped;
        jumped = p.input != null && p.input.jumping;
        if (p.input == null || !carries(p)) { level = Double.NaN; return; }
        Vec3 v = p.getDeltaMovement();
        if (!p.level().noCollision(p, p.getBoundingBox().move(0, -0.05, 0))) { level = p.getY(); return; }           // real ground
        if (Double.isNaN(level) || p.getY() < level - 0.01) level = Mth.floor(p.getY());
        if (press && !p.onGround() && p.getY() > level + 0.5 && !p.getAbilities().mayfly) {                               // a new step under the feet, and up again
            level = Math.max(level, Mth.floor(p.getY()));
            p.jumpFromGround();
            return;
        }
        if (v.y > 0 || p.getY() + v.y > level + 1.0E-4) return;
        boolean ground = !p.level().noCollision(p, p.getBoundingBox().move(0, level - p.getY() - 1.0, 0)), water = !p.level().getFluidState(BlockPos.containing(p.getX(), level - 0.5, p.getZ())).isEmpty();
        if (ground && !water) return;                                                                                        // stairs and small drops
        p.setDeltaMovement(v.x, level - p.getY(), v.z);
        p.setOnGround(true);
    }

    private static void after(LocalPlayer p) {
        if (Double.isNaN(level) || Math.abs(p.getY() - level) > 1.0E-3 || p.getDeltaMovement().y > 0 || !carries(p)) return;
        p.setOnGround(true);
        p.resetFallDistance();
        p.setDeltaMovement(p.getDeltaMovement().multiply(1, 0, 1));
    }
}
