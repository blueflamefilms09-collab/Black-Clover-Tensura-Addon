package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 6.3.0 Amaterasu, a Mangekyo (and Kamui) mode: black flame on the one creature in your sight. It burns {@link #SECONDS} seconds whatever water does (the flame is lit again every second) and cannot be put out.
 * Server only. Cost: one ray (the Kamui Snipe's) per cast behind a {@link #REST_TICKS}-tick rest; at most {@link #MAX_BURNING} burning creatures server-wide (a new cast is refused beyond that); once a second one pass over them,
 * one damage hit and one effect packet each. State is keyed by the victim's UUID and dropped when it dies, leaves or the time is up.
 */
public final class Amaterasu {
    private Amaterasu() {}
    public static final double RANGE = 48.0, RAW_PER_SECOND = 6.0;
    public static final int SECONDS = 10, REST_TICKS = 600, MAX_BURNING = 64, COLOR = 0xFF0A0A14;

    private record Burn(UUID owner, long until) {}
    private static final Map<UUID, Burn> BURNING = new LinkedHashMap<>();

    /** True when a new flame may be lit (the server-wide cap). */
    public static boolean room(int burning) { return burning < MAX_BURNING; }

    static void cast(ManasSkillInstance i, ServerPlayer p, int cd) {
        if (MangekyoSkill.bits(p) == 0 && !p.isCreative()) { MangekyoSkill.say(p, "Open a Mangekyo eye first."); return; }
        if (i.onCoolDown(cd)) { MangekyoSkill.say(p, "Your eyes are tired (" + i.getCoolDown(cd) + "s)."); return; }
        Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(RANGE));
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        for (LivingEntity t : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(2), t -> t != p && t.isAlive())) {
            var hit = t.getBoundingBox().inflate(0.5).clip(a, b);
            if (hit.isPresent() && a.distanceToSqr(hit.get()) < bd) { bd = a.distanceToSqr(hit.get()); best = t; }
        }
        if (best == null) { MangekyoSkill.say(p, "Nothing in your sight."); return; }
        if (!room(BURNING.size())) { MangekyoSkill.say(p, "Too many black flames burn on this server."); return; }
        BURNING.put(best.getUUID(), new Burn(p.getUUID(), p.serverLevel().getGameTime() + SECONDS * 20L));
        SkillAcquire.once(p, "sharingan.amaterasu", null);
        i.setCoolDown(NUSMP.ticksToSeconds(REST_TICKS), cd);
        p.displayClientMessage(Component.literal("Amaterasu: the black flame will not go out.").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD), true);
    }

    /** Once a second: burn every flame, drop the finished ones. */
    static void tick(net.minecraft.server.MinecraftServer server) {
        if (BURNING.isEmpty()) return;
        Iterator<Map.Entry<UUID, Burn>> it = BURNING.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            LivingEntity t = null; ServerLevel where = null;
            for (ServerLevel l : server.getAllLevels()) if (l.getEntity(en.getKey()) instanceof LivingEntity le) { t = le; where = l; break; }
            if (t == null || !t.isAlive() || where.getGameTime() >= en.getValue().until()) { it.remove(); continue; }
            ServerPlayer owner = server.getPlayerList().getPlayer(en.getValue().owner());
            float raw = (float) RAW_PER_SECOND;
            float dmg = owner != null ? BalanceLaw.damage(owner, t, raw, 0.5) : raw;
            t.setRemainingFireTicks(Math.max(t.getRemainingFireTicks(), 40));
            if (dmg > 0f) t.hurt(owner != null ? where.damageSources().indirectMagic(owner, owner) : where.damageSources().onFire(), dmg);
            VfxSpawn.send(where, VfxShape.FLAME_EXPLOSION, t.position(), t.position().add(0, t.getBbHeight() * 0.5, 0), COLOR, 14, 0.8f);
        }
    }

    public static void register(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> { if (e.getServer().getTickCount() % 20 == 5) tick(e.getServer()); });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> BURNING.clear());
    }
}
