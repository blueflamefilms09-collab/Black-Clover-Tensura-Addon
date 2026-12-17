package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.boss.BossRegistry;
import com.newuniverse.nusmp.boss.rules.BossIdentity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why (CC Goku, step 6): "Goku is the strongest boss in the mod" has to be checked against EVERY boss, not only the arc roster ({@code GokuOmega.rivals} used to read {@code ArcRoster.bosses()} alone, which
 * misses Lucius, Dante, Vanica, Zenon, the Devil Avatar, Goliath, the Charybdis Spawn, the God of Order, the Floor Warden and the labyrinth guardians). This reads the stat line of every entity type of the mod
 * that is a boss (the boss registry, the {@code anime_multiverse:boss} tag, the Floor Warden) from its default attributes, once, for the rivals list; and it lists the bosses that are alive in the loaded levels
 * (EP, health, damage) for the admin command, which also reaches the labyrinth guardians that borrow a body and only carry a tag. Server side only; nothing per tick.
 */
public final class GokuBossAudit {
    private GokuBossAudit() {}

    private static volatile List<GokuOmegaMath.Sheet> cached;

    /** The stat line (health, attack; speed and armour 0) of every boss entity type of the mod that has default attributes, except Goku and the ids on {@code strongerThanGoku}. Cached once it is not empty. */
    public static List<GokuOmegaMath.Sheet> typeSheets() {
        List<GokuOmegaMath.Sheet> c = cached;
        if (c != null) return c;
        List<GokuOmegaMath.Sheet> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try {
            for (var e : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
                ResourceLocation key = e.getKey().location();
                EntityType<?> type = e.getValue();
                if (!BossRegistry.NAMESPACE.equals(key.getNamespace())) continue;
                boolean boss = BossRegistry.isBoss(key.getNamespace(), key.getPath()) || type.is(BossIdentity.BOSS_TAG) || key.getPath().contains("floor_warden");
                if (!boss || GokuBoss.ID.equals(key.getPath()) || CcGokuRules.listed(GokuBossConfig.strongerThanGoku(), key.toString()) || !seen.add(key.getPath())) continue;
                AttributeSupplier sup;
                try {
                    @SuppressWarnings("unchecked") EntityType<? extends LivingEntity> lt = (EntityType<? extends LivingEntity>) type;
                    sup = DefaultAttributes.getSupplier(lt);
                } catch (RuntimeException | LinkageError notLiving) {
                    continue;
                }
                if (sup == null) continue;
                double hp = sup.hasAttribute(Attributes.MAX_HEALTH) ? sup.getBaseValue(Attributes.MAX_HEALTH) : 0.0;
                double atk = sup.hasAttribute(Attributes.ATTACK_DAMAGE) ? sup.getBaseValue(Attributes.ATTACK_DAMAGE) : 0.0;
                if (hp > 0.0) out.add(new GokuOmegaMath.Sheet(key.getPath(), hp, atk, 0.0, 0.0));
            }
        } catch (RuntimeException | LinkageError unreadable) {
            return List.of();                                              // not cached: read again at the next call
        }
        List<GokuOmegaMath.Sheet> done = List.copyOf(out);
        if (!done.isEmpty()) cached = done;
        return done;
    }

    /** A boss that is alive now: its id, base EP, maximum health and attack. */
    public record Live(String id, double ep, double health, double attack) {}

    /** Every boss alive in the loaded levels (a boss identity of the mod, Goku left out). At most {@code limit} rows. One pass over the loaded entities of each level, only when an admin asks. */
    public static List<Live> live(MinecraftServer server, int limit) {
        List<Live> out = new ArrayList<>();
        for (ServerLevel sl : server.getAllLevels()) {
            for (var ent : sl.getAllEntities()) {
                if (out.size() >= limit) return out;
                if (!(ent instanceof LivingEntity le) || le instanceof GokuBoss || !BossIdentity.isBoss(le)) continue;
                ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(le.getType());
                double atk = le.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 0.0 : le.getAttributeValue(Attributes.ATTACK_DAMAGE);
                out.add(new Live(key == null ? "?" : key.getPath(), TensuraBridge.baseMaxEp(le), le.getMaxHealth(), atk));
            }
        }
        return out;
    }

    /** Test seam: forget the cache (a settings change in a test). */
    static void forget() { cached = null; }
}
