package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.DoublePredicate;
import java.util.function.IntConsumer;

/** The key presses of the skill. The skill class passes in its own price, cooldown and mastery calls. Server thread only. */
public final class AvatarPathSkillOps {
    private AvatarPathSkillOps() {}

    /** Game time of the first press of Make Avatar, waiting for the second. */
    private static final Map<UUID, Long> CONFIRM = new HashMap<>();
    private static final int CONFIRM_TICKS = 200;

    public static void forget(UUID player) { CONFIRM.remove(player); }

    public static void press(ServerPlayer p, ManasSkillInstance instance, int mode, DoublePredicate pay, IntConsumer cooldown, Runnable grow) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        List<AvatarRoster.Individual> all = AvatarRoster.list(o);
        if (mode == 0) { make(p, instance, o, all.size(), pay, cooldown, grow); return; }
        if (all.isEmpty()) { AvatarPathService.say(p, "none", "You have no avatar yet."); return; }
        if (p.isShiftKeyDown()) { choose(p, o, all); return; }
        if (mode == 3 && AvatarFocus.focused(p.getUUID())) { AvatarFocus.end(p.server, p.getUUID(), null); return; }
        AvatarRoster.Individual looked = mode >= 2 ? AvatarPathService.lookedAt(p, o) : null;
        AvatarRoster.Individual i = looked != null ? looked : o.selected == null ? all.getFirst() : o.avatars.getOrDefault(o.selected, all.getFirst());
        if (i.lost()) { AvatarPathService.say(p, "lost", "%s is gone (%s).", i.name, AvatarPathService.state(i, System.currentTimeMillis())); return; }
        if (mode == 1) {
            if (i.out) { AvatarPathService.say(p, "already_out", "%s is already out.", i.name); return; }
            Vec3 at = AvatarPathService.spot(p);
            if (at == null) { AvatarPathService.say(p, "no_room", "There is no room beside you."); return; }
            if (AvatarPathService.awake(o) >= AvatarPathConfig.awake()) { AvatarPathService.say(p, "awake_full", "Only %s avatars can be out at once. Dismiss one first.", AvatarPathConfig.awake()); return; }
            if (!pay.test(AvatarRules.DEPLOY_U.of(EnergyHelper.getMaxMagicule(p)))) return;
            if (!AvatarPathService.deploy(p, instance, i, at)) return;
            cooldown.accept(AvatarRules.DEPLOY_U.waitSeconds());
            AvatarPathService.say(p, "deployed", "%s stands beside you.", i.name);
        } else if (mode == 3) {
            AvatarFocus.start(p, i);
        } else if (mode == 4) {
            AvatarPathService.order(p.server, p.getUUID(), i, i.order.next());
            AvatarPathService.say(p, "order", "%s: %s", i.name, AvatarPathSkillOps.orderName(i.order));
        } else {
            if (!i.out) { AvatarPathService.say(p, "already_stored", "%s is already stored.", i.name); return; }
            AvatarPathService.dismiss(p.server, p.getUUID(), i);
            cooldown.accept(AvatarRules.DISMISS_WAIT_SECONDS);
            AvatarPathService.say(p, "dismissed", "%s is stored.", i.name);
        }
    }

    static net.minecraft.network.chat.Component orderName(AvatarRecords.Order order) {
        String key = order.name().toLowerCase(java.util.Locale.ROOT);
        return com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.order." + key, order.name().charAt(0) + key.substring(1));
    }

    private static void make(ServerPlayer p, ManasSkillInstance instance, AvatarRoster.Owner o, int used, DoublePredicate pay, IntConsumer cooldown, Runnable grow) {
        int places = AvatarPathService.places(instance);
        if (used >= places) { AvatarPathService.say(p, "full", "No free place (%s of %s used).", used, places); return; }
        double cost = AvatarRules.makeCost(EnergyHelper.getMaxMagicule(p), false);
        long now = p.level().getGameTime();
        Long first = CONFIRM.get(p.getUUID());
        if (first == null || now - first > CONFIRM_TICKS) {
            CONFIRM.put(p.getUUID(), now);
            AvatarPathService.say(p, "preview", "New avatar: Human, %s magicule. Press again within 10 s to make it.", Math.round(cost));
            return;
        }
        CONFIRM.remove(p.getUUID());
        Vec3 at = AvatarPathService.spot(p);
        if (at == null) { AvatarPathService.say(p, "no_room", "There is no room beside you."); return; }
        if (!pay.test(cost)) return;
        AvatarRoster.Individual i = AvatarPathService.make(p, instance, at, cost);
        cooldown.accept(10);
        grow.run();
        AvatarPathService.say(p, "made", "%s is born.", i.name);
    }

    /** Sneak press: the next avatar becomes the chosen one. */
    private static void choose(ServerPlayer p, AvatarRoster.Owner o, List<AvatarRoster.Individual> all) {
        int at = 0;
        for (int n = 0; n < all.size(); n++) if (all.get(n).id.equals(o.selected)) at = n + 1;
        AvatarRoster.Individual i = all.get(at % all.size());
        o.selected = i.id;
        AvatarRoster.get(p.server).setDirty();
        AvatarPathService.say(p, "chosen", "Chosen: %s (%s)", i.name, AvatarPathService.state(i, System.currentTimeMillis()));
    }

    /** Every 5 seconds each body saves itself into its record, so an unloaded or crashed body is at most that old. */
    public static void cloneTick(CloneEntity clone) {
        if (clone.tickCount % AvatarPathService.SNAPSHOT_EVERY != 0 || !clone.isAlive() || !AvatarPathService.isAvatar(clone) || clone.getServer() == null) return;
        var t = clone.getPersistentData().getCompound(AvatarPathService.TAG);
        AvatarRoster roster = AvatarRoster.get(clone.getServer());
        AvatarRoster.Individual i = roster.find(t.getUUID("owner"), t.getUUID("id"));
        if (i == null || !AvatarRecords.bodyIsCurrent(i.out, i.generation, t.getInt("gen"))) return;
        AvatarPathService.snapshot(clone, i);
        if (!AvatarPathConfig.enabled()) { AvatarPathService.dismiss(clone.getServer(), t.getUUID("owner"), i); return; }
        roster.setDirty();
    }
}
