package com.newuniverse.nusmp.relics.djinn;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.UUID;

/**
 * Why (5.36.0): the household link of the Djinn Equip. While an owner is in a Half, Full or Extreme Equip, the household members (at most two) within
 * {@link HouseholdRules#LINK_RADIUS} blocks in the same dimension are lifted by the Djinn's boons ({@link HouseholdRules#linkBoons}); and a member recovers from assimilation faster when the owner is near.
 * Server side, once a second per owner in an Equip: a loop over at most two members and at most four effect applications each, no entity, no packet of its own.
 */
public final class HouseholdLink {
    private HouseholdLink() {}

    private static final int BOON_TICKS = 100;

    public static void pulse(ServerPlayer owner, Djinn d, int phase) {
        MinecraftServer server = owner.getServer();
        if (server == null) return;
        var boons = HouseholdRules.linkBoons(phase);
        if (boons.isEmpty()) return;
        double r2 = HouseholdRules.LINK_RADIUS * HouseholdRules.LINK_RADIUS;
        for (UUID id : DjinnLedger.get(server).household(d)) {
            ServerPlayer m = server.getPlayerList().getPlayer(id);
            if (m == null || m == owner || m.level() != owner.level() || m.distanceToSqr(owner) > r2) continue;
            for (String e : boons) {
                var holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(e));
                if (holder.isPresent()) m.addEffect(new MobEffectInstance(holder.get(), BOON_TICKS, 0, true, true));
            }
        }
    }

    /** Is the owner this lent Djinn came from online, in the same dimension and within the link radius? */
    public static boolean ownerNear(ServerPlayer member, DjinnState s) {
        MinecraftServer server = member.getServer();
        UUID from = s.lentFrom();
        if (server == null || from == null) return false;
        ServerPlayer o = server.getPlayerList().getPlayer(from);
        return o != null && o.level() == member.level() && o.distanceToSqr(member) <= HouseholdRules.LINK_RADIUS * HouseholdRules.LINK_RADIUS;
    }
}
