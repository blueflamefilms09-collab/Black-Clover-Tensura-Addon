package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;

/**
 * Why (6.27.0, owner): the lines a follower speaks (summon, fall) and its own sprint + right-click interaction ({@link FollowerFlavour} holds the data). Server side only.
 * Cost: one chat message per summon or fall to the owner and players within 24 blocks; one interaction per follower every 30 s: at most one 12-particle burst, up to 3 short effects, and for two cards one
 * entity query in a 16 block box capped at 8 hostile mobs. Nothing ticks.
 */
public final class FollowerPerks {
    private FollowerPerks() {}

    private static ChatFormatting colour(GachaRules.Rarity r) {
        return switch (r) { case SSR -> ChatFormatting.GREEN; case SSSR -> ChatFormatting.LIGHT_PURPLE; case UR -> ChatFormatting.GOLD; case SUR -> ChatFormatting.RED; default -> ChatFormatting.AQUA; };
    }

    /** A line to the owner and the players near the follower. */
    public static void speak(GachaFollowerEntity f, boolean death) {
        if (!NUConfig.FOLLOWER_LINES.get() || !(f.level() instanceof ServerLevel lv)) return;
        FollowerFlavour.Lines l = FollowerFlavour.LINES.get(f.cardInfo().id());
        if (l == null) return;
        Component msg = Component.literal("<" + f.cardInfo().name() + "> ").withStyle(colour(f.cardInfo().rarity())).append(Component.literal(death ? l.death() : l.summon()).withStyle(ChatFormatting.WHITE));
        double r2 = (double) FollowerFlavour.NEAR * FollowerFlavour.NEAR;
        for (ServerPlayer p : lv.players()) if (p.getUUID().equals(f.owner()) || p.distanceToSqr(f) <= r2) p.sendSystemMessage(msg);
    }

    private static ParticleOptions particle(String n) {
        return switch (n) {
            case "crit" -> Fx.options(FxThemes.WORLD, FxOld.CRIT); case "cherry" -> ParticleTypes.CHERRY_LEAVES; case "bubble" -> Fx.options(FxThemes.WORLD, FxOld.BUBBLE); case "flame" -> Fx.options(FxThemes.WORLD, FxOld.FLAME);
            case "cloud" -> Fx.options(FxThemes.WORLD, FxOld.CLOUD); case "heart" -> Fx.options(FxThemes.WORLD, FxOld.HEART); case "portal" -> Fx.options(FxThemes.WORLD, FxOld.PORTAL); case "end_rod" -> Fx.options(FxThemes.WORLD, FxOld.END_ROD);
            case "smoke" -> Fx.options(FxThemes.WORLD, FxOld.SMOKE); case "snow" -> Fx.options(FxThemes.WORLD, FxOld.SNOWFLAKE); case "enchant" -> Fx.options(FxThemes.WORLD, FxOld.ENCHANT); case "crimson" -> Fx.options(FxThemes.WORLD, FxOld.DAMAGE_INDICATOR);
            default -> Fx.options(FxThemes.WORLD, FxOld.HAPPY_VILLAGER); };
    }

    /** Sprint + right-click with an empty hand. Owner only; the follower's own cooldown applies. */
    public static void use(ServerPlayer p, GachaFollowerEntity f) {
        if (!NUConfig.FOLLOWER_PERKS.get() || !(p.level() instanceof ServerLevel lv)) return;
        FollowerFlavour.Perk perk = FollowerFlavour.PERKS.get(f.cardInfo().id());
        if (perk == null) return;
        long now = lv.getGameTime();
        if (!FollowerFlavour.ready(now, f.perkReadyAt())) { p.displayClientMessage(Component.literal(f.cardInfo().name() + " needs a moment.").withStyle(ChatFormatting.GRAY), true); return; }
        f.setPerkReadyAt(now + FollowerFlavour.PERK_COOLDOWN_TICKS);
        for (FollowerFlavour.Eff e : perk.effects()) {
            MobEffect me = BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.parse(e.id()));
            if (me != null) p.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(me), Math.min(e.seconds(), FollowerFlavour.MAX_SECONDS) * 20, e.amp(), true, true));
        }
        if (perk.heal() > 0f) p.heal(perk.heal());
        if (perk.particle().equals("bubble")) p.clearFire();
        if (perk.area().equals("burn") || perk.area().equals("glow")) {
            double r = perk.area().equals("burn") ? 5 : 16;
            int n = 0;
            for (Mob m : lv.getEntitiesOfClass(Mob.class, new AABB(f.blockPosition()).inflate(r), x -> x instanceof Enemy && x.isAlive())) {
                if (n++ >= FollowerFlavour.AREA_CAP) break;
                if (perk.area().equals("burn")) m.igniteForSeconds(3); else m.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 120, 0, true, false));
            }
        }
        lv.sendParticles(particle(perk.particle()), p.getX(), p.getY() + 1.0, p.getZ(), 12, 0.5, 0.6, 0.5, 0.02);
        p.displayClientMessage(Component.literal(f.cardInfo().name() + " " + perk.text() + ".").withStyle(ChatFormatting.AQUA), true);
        FollowerTrust.highFive(p, f);                                                           // the old daily trust gain now comes from the follower's own interaction
    }
}
