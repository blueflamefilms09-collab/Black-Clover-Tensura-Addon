package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.SkillMsg;
import com.newuniverse.nusmp.quests.NusmpEvents;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.SubordinateHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * An avatar that held something against its maker from its first day, and was then left alone for a very long time, comes for them. It says so a minute before. Until it is over it has no maker
 * (Tensura's pets cannot strike their owner), so its own ticks come from here. It ends when the maker falls, when it is beaten, when it is won over with food and gifts, or after ten minutes.
 * It also keeps what an avatar can do its own: no skill can be copied, stolen or devoured from one.
 * Cost: one look every 10 ticks per hunting avatar; a maker is hunted by one avatar at a time.
 */
public final class AvatarGrudge {
    private AvatarGrudge() {}

    private static final class Hunt { long from, until, nextStep; }

    private static final Map<UUID, Hunt> HUNTS = new HashMap<>();
    static final int WARNING = 1200, LASTS = 12_000;

    static void stop() { HUNTS.clear(); }

    static AvatarRoster.Individual of(CloneEntity c) {
        var t = c.getPersistentData().getCompound(AvatarPathService.TAG);
        return c.getServer() == null || !t.hasUUID("id") ? null : AvatarRoster.get(c.getServer()).find(t.getUUID("owner"), t.getUUID("id"));
    }

    static boolean hunting(CloneEntity c) {
        AvatarRoster.Individual i = of(c);
        return i != null && i.mind.hunting;
    }

    /** Looked at every 5 s while its maker is in the world. */
    static void look(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker) {
        if (!AvatarPathConfig.grudge() || !i.mind.turns(AvatarPathConfig.grudgeMinutes()) || !fair(maker)) return;
        for (AvatarRoster.Individual other : AvatarPathService.owner(maker).avatars.values()) if (other.mind.hunting) return;
        start(c.getServer(), maker, i);
    }

    /** Is this a moment in which a player may be hunted at all? */
    private static boolean fair(ServerPlayer p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && p.level().getDifficulty() != Difficulty.PEACEFUL && !AvatarPossession.possessing(p);
    }

    static void start(MinecraftServer server, ServerPlayer maker, AvatarRoster.Individual i) {
        CloneEntity c = AvatarPathService.loaded(server, maker.getUUID(), i);
        i.mind.hunting = i.mind.warned = true;
        i.mind.before = null;
        i.order = AvatarRecords.Order.FREE;
        i.resume = null;
        AvatarLife.forget(i.id);
        if (c != null) { own(c, i, maker); AvatarPathService.applyOrder(c, i); AvatarPathService.snapshot(c, i); }
        Hunt h = new Hunt();
        h.from = server.overworld().getGameTime() + WARNING;
        h.until = h.from + LASTS;
        HUNTS.put(i.id, h);
        AvatarRoster.get(server).setDirty();
        maker.sendSystemMessage(Component.literal("<" + i.name + "> ").append(SkillMsg.t("avatarpath.grudge." + i.mind.grudge.name().toLowerCase(java.util.Locale.ROOT), i.mind.grudge.line))
                .append(" ").append(SkillMsg.t("avatarpath.grudge.coming", "And then you left me alone. I am coming for you.")).withStyle(ChatFormatting.RED));
        maker.playNotifySound(net.minecraft.sounds.SoundEvents.WARDEN_NEARBY_CLOSER, net.minecraft.sounds.SoundSource.HOSTILE, 1, 0.8f);
    }

    /** Ties a body to its maker, or cuts it loose while it hunts them. */
    static void own(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker) {
        var existence = TensuraStorages.getExistenceFrom(c);
        UUID to = i.mind.hunting ? null : maker.getUUID();
        c.setOwnerUUID(to);
        c.setTame(to != null, false);
        if (to == null || existence.getPermanentOwner() == null) existence.setPermanentOwner(to);
        if (to == null) existence.setTemporaryOwner(null);
        existence.markDirty();
    }

    // ------------------------------------------------------------------ the hunt
    /** Every 10 ticks. */
    static void tick(MinecraftServer server) {
        AvatarRoster roster = AvatarRoster.get(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!roster.knows(p.getUUID())) continue;
            for (AvatarRoster.Individual i : AvatarPathService.owner(p).avatars.values())
                if (i.mind.hunting) { hunt(server, p, i); break; }
        }
    }

    static void hunt(MinecraftServer server, ServerPlayer p, AvatarRoster.Individual i) {
        long now = server.overworld().getGameTime();
        Hunt h = HUNTS.computeIfAbsent(i.id, k -> { Hunt n = new Hunt(); n.from = now + 200; n.until = n.from + LASTS; return n; });      // the server was restarted in between
        CloneEntity c = AvatarPathService.loaded(server, p.getUUID(), i);
        if (!AvatarPathConfig.grudge() || !AvatarPathConfig.enabled() || i.lost() || !i.out) { end(server, p, i, null); return; }
        if (now > h.until) { end(server, p, i, "tired"); return; }
        if (!fair(p) || now < h.from) {
            if (c != null && c.getTarget() == p) SubordinateHelper.removeTarget(c);
            return;
        }
        if (c == null || c.level() != p.level() || c.distanceToSqr(p) > 96 * 96) {
            if (now >= h.nextStep) { h.nextStep = now + 200; approach(p, i, c); }
            return;
        }
        if (c.getTarget() != p && (c.getTarget() == null || c.getRandom().nextInt(6) == 0)) { c.setTarget(p); c.setLastHurtByMob(p); }
        AvatarHands.draw(c);
        AvatarBrain.tick(c, i);
        if (c.getTarget() == null || c.distanceToSqr(p) > 24 * 24) AvatarLife.walk(c, p.blockPosition(), 1.2f);
        if (now % (AvatarRules.SIGNATURE_EVERY * 20) < 10) AvatarCombat.signature(c, i);
        if (now % 100 < 10) { AvatarPathService.snapshot(c, i); AvatarRoster.get(server).setDirty(); }
    }

    /** It arrives about 40 blocks away, on ground that is loaded and out of the player's sight if there is such a place. */
    private static void approach(ServerPlayer p, AvatarRoster.Individual i, CloneEntity c) {
        var held = AvatarPathService.held(p);
        if (held.isEmpty()) return;
        ServerLevel level = p.serverLevel();
        BlockPos to = null;
        for (int k = 0; k < 24 && to == null; k++) {
            double a = p.getRandom().nextDouble() * Math.PI * 2, far = 40 - k;
            int x = net.minecraft.util.Mth.floor(p.getX() + Math.cos(a) * far), z = net.minecraft.util.Mth.floor(p.getZ() + Math.sin(a) * far);
            BlockPos top = level.dimensionType().hasCeiling() ? new BlockPos(x, p.getBlockY(), z) : AvatarHands.surface(level, x, z);
            for (int dy = 0; top != null && dy < 8 && to == null; dy++) for (int s : new int[]{1, -1}) if (AvatarHands.stand(level, top.above(dy * s))) { to = top.above(dy * s); break; }
        }
        if (to == null) return;
        if (c != null) { AvatarPathService.snapshot(c, i); i.out = false; i.generation++; c.discard(); }
        i.out = false;
        if (AvatarPathService.deploy(p, held.get(), i, level, Vec3.atBottomCenterOf(to)))
            p.playNotifySound(net.minecraft.sounds.SoundEvents.WARDEN_NEARBY_CLOSEST, net.minecraft.sounds.SoundSource.HOSTILE, 1, 1);
        else i.out = true;
    }

    /** {@code why}: won, tired, pleased, yields; null = quietly. */
    static void end(MinecraftServer server, ServerPlayer p, AvatarRoster.Individual i, String why) {
        i.mind.hunting = i.mind.warned = false;
        i.mind.neglect = 0;
        i.mind.bond = Math.max(i.mind.bond, "won".equals(why) || "tired".equals(why) ? -20 : 10);
        if ("yields".equals(why) || "pleased".equals(why)) i.mind.grudge = AvatarMind.Grudge.NONE;
        HUNTS.remove(i.id);
        CloneEntity c = AvatarPathService.loaded(server, p.getUUID(), i);
        if (c != null) { own(c, i, p); SubordinateHelper.removeTarget(c); AvatarPathService.applyOrder(c, i); AvatarPathService.snapshot(c, i); }
        AvatarRoster.get(server).setDirty();
        if (why == null) return;
        p.sendSystemMessage(Component.literal("<" + i.name + "> ").append(SkillMsg.t("avatarpath.grudge." + why, switch (why) {
            case "won" -> "Now you know how it feels. We are even.";
            case "tired" -> "You are not worth the chase.";
            case "pleased" -> "...You do care, then. Forget what I said.";
            default -> "You win. I yield. I will hold nothing against you any more.";
        })).withStyle(ChatFormatting.GOLD));
        if (!why.equals("won") && !why.equals("tired")) NusmpEvents.fire(p, "avatarpath.reconciled");
    }

    /** The maker fell while one of theirs was hunting them. */
    static void fell(ServerPlayer p) {
        if (!AvatarRoster.get(p.server).knows(p.getUUID())) return;
        for (AvatarRoster.Individual i : AvatarRoster.list(AvatarPathService.owner(p))) if (i.mind.hunting) end(p.server, p, i, "won");
    }

    // ------------------------------------------------------------------ what an avatar can do stays its own
    /** Is this an avatar, or a maker inside one? Then nobody copies or steals its skills. */
    public static boolean guarded(Entity e) {
        return AvatarPathConfig.skillGuard() && (AvatarPathService.isAvatar(e) || e instanceof ServerPlayer p && AvatarPossession.possessing(p));
    }

    static void register() {
        TensuraSkillEvents.SKILL_PLUNDER.register((victim, thief, steal, skill) -> guarded(victim) ? dev.architectury.event.EventResult.interruptFalse() : dev.architectury.event.EventResult.pass());
    }
}
