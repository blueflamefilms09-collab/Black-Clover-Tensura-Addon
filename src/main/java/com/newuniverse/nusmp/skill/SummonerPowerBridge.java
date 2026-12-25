package com.newuniverse.nusmp.skill;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** The small public door of the package-private power code for the Hell Mode package (it lives in another package): is the mod hitting itself right now, and what is a follower's hit times a power. */
public final class SummonerPowerBridge {
    private SummonerPowerBridge() {}

    public static boolean isStriking() { return SummonerPower.isStriking(); }

    /** The follower's number for a blow of {@code power} times its hit (BalanceLaw and the swarm share included), or -1 when {@code who} is not a follower with fight numbers. */
    public static float hit(LivingEntity who, LivingEntity victim, double power) {
        if (!(who instanceof Mob m)) return -1f;
        ServerPlayer owner = SummonerPower.ownerOf(m);
        if (owner == null) return -1f;
        return SummonerPower.hitValue(m, owner, victim, m.getAttributeValue(Attributes.ATTACK_DAMAGE) * power, power);
    }
}
