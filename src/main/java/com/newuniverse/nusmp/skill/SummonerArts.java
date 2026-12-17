package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonerArtRules;
import com.newuniverse.nusmp.skill.rules.SummonerArtRules.Art;
import com.newuniverse.nusmp.skill.rules.SummonerSpecials;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.List;

/**
 * Why: the God arts of Summoner of Beginnings (pack file 3) are paid with Spirit Power ({@link SummonerPower#spirit}) and wait. Built here: Grand Muster (a follower of each creature around the target), King's
 * Territory (30 blocks for 30 s: followers hit 30 % harder and use specials twice as fast), All Awaken (every follower in the field uses its special move now, 4 ticks apart; the awakened moves of the pack are not
 * built yet) and the passive Phoenix Pact (a deadly blow leaves you at 50 % health with 3 s of protection; the price is every follower sent home). Descent of Rion is not built yet. The server checks everything:
 * the Ultimate, the God step, the bar, the wait ({@link SummonerArtRules#check}); the command only asks. State is in the player's own data (wait end per art, the territory), so nothing is global and nothing needs cleaning.
 * Cost (rule 11): one cast does at most 12 entity creations (Muster), 24 field writes (All Awaken) or one write (Territory); the cast waits 60 s to 30 min; Phoenix costs one int read per incoming blow on a player.
 * SERVER setting summonerGodSteps (true); false = no arts.
 */
public final class SummonerArts {
    private SummonerArts() {}

    private static final String K_WAIT = "nusmp_art_wait_", K_KT_UNTIL = "nusmp_kt_until", K_KT_X = "nusmp_kt_x", K_KT_Y = "nusmp_kt_y", K_KT_Z = "nusmp_kt_z", K_KT_DIM = "nusmp_kt_dim";

    /** Owners with a King's Territory and the game time they cast it (memory only, at most one per online player). */
    private static final java.util.Map<java.util.UUID, Long> TERRITORIES = new java.util.HashMap<>();

    public static void clear() { TERRITORIES.clear(); }

    /** Foes cannot teleport out of an active territory (a hostile player only during the first 5 seconds). One map test for everybody else. */
    private static void blockTeleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent e) {
        if (TERRITORIES.isEmpty() || !(e.getEntity() instanceof LivingEntity who) || who.level().isClientSide || who.getServer() == null) return;
        long now = who.level().getGameTime();
        for (var it = TERRITORIES.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer owner = who.getServer().getPlayerList().getPlayer(en.getKey());
            if (owner == null || owner.getPersistentData().getLong(K_KT_UNTIL) <= now) { if (owner == null || owner.level().getGameTime() >= owner.getPersistentData().getLong(K_KT_UNTIL)) it.remove(); continue; }
            if (who == owner || who.isAlliedTo(owner) || SkillTargets.isOwnedBy(who, owner.getUUID()) || !inTerritory(owner, who)) continue;
            if (who instanceof ServerPlayer sp && (now - en.getValue() > 100L || !owner.canHarmPlayer(sp))) continue;   // a hostile player may teleport after 5 seconds
            e.setCanceled(true);
            return;
        }
    }

    public static void onEnderTeleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity e) { blockTeleport(e); }
    public static void onPearlTeleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl e) { blockTeleport(e); }
    public static void onChorusTeleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent.ChorusFruit e) { blockTeleport(e); }

    static long waitLeft(ServerPlayer p, Art a) {
        long end = p.getPersistentData().getLong(K_WAIT + a.ordinal());
        long left = end - p.level().getGameTime();
        return left > 40_000L ? 0L : left;   // a clock that went backwards (new world) never locks an art for long
    }

    private static void startWait(ServerPlayer p, Art a) { p.getPersistentData().putLong(K_WAIT + a.ordinal(), p.level().getGameTime() + a.waitTicks); }

    /** Admin: every art ready again. */
    static void resetWaits(ServerPlayer p) { for (Art a : Art.values()) p.getPersistentData().putLong(K_WAIT + a.ordinal(), 0L); }

    /** The cast. Returns a message for the player (success or the reason it did not work). */
    static Component cast(ServerPlayer p, String id) {
        if (!NUConfig.summonerGodSteps()) return Component.literal("The God arts are switched off on this server.");
        Art art = SummonerArtRules.byId(id);
        if (art == null) return Component.literal("Unknown God art. Try: grand_muster, kings_territory, all_awaken, phoenix_pact, descent_of_rion.");
        int step = SummonerPower.stepOf(p), spirit = SummonerPower.spirit(p);
        switch (SummonerArtRules.check(art, step, spirit, waitLeft(p, art))) {
            case NO_ULTIMATE: return Component.literal("Only Summoner of Beginnings has God arts.");
            case PASSIVE: return Component.literal("Phoenix Pact is a passive: it answers a deadly blow by itself once the bar holds " + art.cost + ".");
            case STEP_TOO_LOW: return Component.literal(art.id + " needs God step " + art.requiredStep() + " (you are at " + step + ").");
            case WAITING: return Component.literal(art.id + " is still waiting: " + (waitLeft(p, art) / 20) + " s.");
            case NOT_ENOUGH_SPIRIT: return Component.literal("Spirit Power " + spirit + " / " + art.cost + " needed.");
            default: break;
        }
        ManasSkillInstance inst = SummonerSkill.holder(p);
        Tier tier = inst != null && inst.getSkill() instanceof NUSkill n ? n.tier(inst, p) : Tier.ULTIMATE;
        long now = p.level().getGameTime();
        String done;
        switch (art) {
            case GRAND_MUSTER -> {
                int room = Math.min(SummonerArtRules.MUSTER_MAX, NUConfig.summonerMaxActive() - Summons.owned(p).size());
                if (room <= 0) return Component.literal("No room for more followers (summonerMaxActive " + NUConfig.summonerMaxActive() + ").");
                LivingEntity look = SkillTargets.lookFoe(p, 32.0);
                Vec3 center = look != null ? look.position() : p.position();
                int n = Summons.muster(p, tier, room, center);
                if (n <= 0) return Component.literal("Nobody answered the muster.");
                done = "Grand Muster: " + n + " followers answer.";
            }
            case KINGS_TERRITORY -> {
                var d = p.getPersistentData();
                d.putLong(K_KT_UNTIL, now + SummonerArtRules.TERRITORY_TICKS);
                d.putDouble(K_KT_X, p.getX()); d.putDouble(K_KT_Y, p.getY()); d.putDouble(K_KT_Z, p.getZ());
                d.putString(K_KT_DIM, p.level().dimension().location().toString());
                TERRITORIES.put(p.getUUID(), now);
                SkillFx.ring(p.serverLevel(), p.position(), SummonerArtRules.TERRITORY_RADIUS, 0xFFE860);
                done = "King's Territory: 30 blocks for 30 seconds.";
            }
            case ALL_AWAKEN -> {
                int awakened = SummonerSpecialRunner.awakenAll(p, SummonerArtRules.AWAKEN_GAP_TICKS, SummonerArtRules.AWAKEN_MAX), i = awakened;
                for (Mob m : Summons.owned(p)) {                       // followers without an awakened move yet use their special move instead
                    if (i >= SummonerArtRules.AWAKEN_MAX) break;
                    var d = m.getPersistentData();
                    if (!d.contains(SummonerPower.K_RANK) || d.getLong(SummonerSpecialRunner.K_AWAKE_AT) > 0) continue;
                    d.putLong(SummonerSpecialRunner.K_CD, 0L);
                    d.putLong(SummonerSpecialRunner.K_FORCE, now + (long) i * SummonerArtRules.AWAKEN_GAP_TICKS);
                    i++;
                }
                if (i == 0) return Component.literal("You have no fighting followers out.");
                done = "All Awaken: " + awakened + " awakened moves and " + (i - awakened) + " special moves start now.";
            }
            case DESCENT_OF_RION -> {
                if (Summons.rion(p, tier) == null) return Component.literal("No room for Rion (summonerMaxActive " + NUConfig.summonerMaxActive() + ").");
                done = "Descent of Rion: the old God comes for 45 seconds.";
            }
            default -> { return Component.literal(art.id + " is not available."); }
        }
        SummonerPower.spend(p, art.cost);
        startWait(p, art);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "summoner.art", art.id);   // advancements
        return Component.literal(done);
    }

    // ---------------------------------------------------------------- King's Territory
    /** True when {@code e} stands inside the owner's King's Territory right now (same dimension, within 30 blocks of where it was cast). */
    static boolean inTerritory(ServerPlayer owner, Entity e) {
        var d = owner.getPersistentData();
        if (d.getLong(K_KT_UNTIL) <= owner.level().getGameTime() || !e.level().dimension().location().toString().equals(d.getString(K_KT_DIM))) return false;
        double dx = e.getX() - d.getDouble(K_KT_X), dy = e.getY() - d.getDouble(K_KT_Y), dz = e.getZ() - d.getDouble(K_KT_Z);
        return dx * dx + dy * dy + dz * dz <= SummonerArtRules.TERRITORY_RADIUS * SummonerArtRules.TERRITORY_RADIUS;
    }

    // ---------------------------------------------------------------- Phoenix Pact (passive)
    /** A blow on a player: when it is deadly and the Pact is ready, it is refused, the player stands at half health with 3 s of protection, and every follower goes home. */
    public static void onIncomingDamage(LivingIncomingDamageEvent e) {
        if (e.getEntity() instanceof ServerPlayer rp && !rp.level().isClientSide && rp.getPersistentData().getLong(SummonerMoveRunner.K_REVIVE_UNTIL) > 0 && SummonerMoveRunner.catchesDeath(rp, e)) return;   // Quatro's Phoenix Feather, Solwing's Second Sunrise
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide || !NUConfig.summonerGodSteps()) return;
        if (p.getPersistentData().getInt(SummonerPower.K_SPIRIT) < Art.PHOENIX_PACT.cost) return;   // the cheap exit for everybody else
        if (e.getAmount() < p.getHealth() + p.getAbsorptionAmount()) return;
        try {
            int step = SummonerPower.stepOf(p);
            if (!SummonerArtRules.phoenixCatches(e.getAmount(), p.getHealth() + p.getAbsorptionAmount(), step, SummonerPower.spirit(p), waitLeft(p, Art.PHOENIX_PACT))) return;
            e.setCanceled(true);
            p.setHealth((float) (p.getMaxHealth() * SummonerArtRules.PHOENIX_HEALTH));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SummonerArtRules.PHOENIX_PROTECT_TICKS, 4, true, true));
            p.getPersistentData().putLong("nusmp_blessing_penalty_until", p.level().getGameTime() + 6000L);   // the price: half of the blessings are gone for 5 minutes
            int sent = Summons.recall(p);
            SummonerPower.spend(p, Art.PHOENIX_PACT.cost);
            startWait(p, Art.PHOENIX_PACT);
            p.displayClientMessage(Component.literal("Phoenix Pact: you rise at half health. " + sent + " followers were sent home."), false);
        } catch (RuntimeException ignored) { /* never break a hit */ }
    }

    // ---------------------------------------------------------------- command
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("summoner")
                .then(Commands.literal("art")
                        .then(Commands.literal("reset").requires(s -> s.hasPermission(2)).executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            resetWaits(p);
                            c.getSource().sendSuccess(() -> Component.literal("All God arts are ready again."), true);
                            return 1;
                        }))
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c, b) -> { for (Art a : Art.values()) b.suggest(a.id); return b.buildFuture(); })
                                .executes(c -> {
                                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                                    Component msg = cast(p, StringArgumentType.getString(c, "name"));
                                    p.displayClientMessage(msg, false);
                                    return 1;
                                })));
    }
}
