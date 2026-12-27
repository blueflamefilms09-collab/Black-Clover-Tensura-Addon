package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.DoublePredicate;
import java.util.function.IntConsumer;

/** The key presses of the skill. The skill class passes in its own price, cooldown and mastery calls. Server thread only. */
public final class AvatarPathSkillOps {
    private AvatarPathSkillOps() {}

    public static void press(ServerPlayer p, ManasSkillInstance instance, int mode, DoublePredicate pay, IntConsumer cooldown, Runnable grow) {
        if (mode == 5) { AvatarActions.send(p, true); return; }
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        List<AvatarRoster.Individual> all = AvatarRoster.list(o);
        boolean menu = AvatarActions.fromMenu;
        if (AvatarPossession.possessing(p)) {                                        // from inside an avatar every mode but the menu is the way back
            AvatarPossession.end(p, false);
            return;
        }
        if (mode == 0) { AvatarActions.send(p, true, true); return; }          // the creation screen: nothing is made until it is confirmed there
        if (all.isEmpty()) { AvatarPathService.say(p, "none", "You have no avatar yet."); return; }
        if (p.isShiftKeyDown() && !menu) { choose(p, o, all); return; }
        if (mode == 3 && AvatarFocus.focused(p.getUUID())) { AvatarFocus.end(p.server, p.getUUID(), null); return; }
        AvatarRoster.Individual looked = mode >= 2 && !menu ? AvatarPathService.lookedAt(p, o) : null;
        AvatarRoster.Individual i = looked != null ? looked : o.selected == null ? all.getFirst() : o.avatars.getOrDefault(o.selected, all.getFirst());
        if (i.mind.hunting) { AvatarPathService.say(p, "refuses", "%s does not listen to you any more.", i.name); return; }
        if (i.pendingUntil > 0) { AvatarPathService.say(p, "lost", "%s is gone (%s).", i.name, AvatarPathService.state(i, System.currentTimeMillis())); return; }
        if (i.lost()) { AvatarPathService.say(p, "lost", "%s is gone (%s).", i.name, AvatarPathService.state(i, System.currentTimeMillis())); return; }
        if (mode == 1) {
            if (i.out) { AvatarPathService.say(p, "already_out", "%s is already out.", i.name); return; }
            Vec3 at = AvatarPathService.spot(p);
            if (at == null) { AvatarPathService.say(p, "no_room", "There is no room beside you."); return; }
            if (AvatarPathService.awake(o) >= AvatarPathConfig.awake(o.god)) { AvatarPathService.say(p, "awake_full", "Only %s avatars can be out at once. Dismiss one first.", AvatarPathConfig.awake(o.god)); return; }
            var price = o.god ? AvatarRules.DEPLOY_X : AvatarRules.DEPLOY_U;
            if (!pay.test(price.of(EnergyHelper.getMaxMagicule(p)))) { poor(p, price.of(EnergyHelper.getMaxMagicule(p))); return; }
            if (!AvatarPathService.deploy(p, instance, i, at)) return;
            cooldown.accept(price.waitSeconds());
            AvatarPathService.say(p, "deployed", "%s stands beside you.", i.name);
        } else if (mode == 3) {
            if (menu) AvatarFocus.start(p, i);                                        // the screen's Watch button: steer from where you stand
            else AvatarPossession.start(p, instance, i);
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

    private static void poor(ServerPlayer p, double price) {
        AvatarPathService.say(p, "no_magicule", "Not enough magicule: %s needed.", Math.round(price));
    }

    static net.minecraft.network.chat.Component orderName(AvatarRecords.Order order) {
        String key = order.name().toLowerCase(java.util.Locale.ROOT);
        return com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.order." + key, order.name().charAt(0) + key.substring(1));
    }

    /** Making a chosen race from the Mind Web: one click, the price and the medium checked first. */
    static void makeFamily(ServerPlayer p, ManasSkillInstance instance, String key, DoublePredicate pay, Runnable grow,
                           double weapon, java.util.function.Consumer<AvatarRoster.Individual> setup) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        int places = AvatarPathService.places(instance, o);
        if (o.avatars.size() >= places) { AvatarPathService.say(p, "full", "No free place (%s of %s used).", o.avatars.size(), places); return; }
        var why = AvatarGrowth.refusal(p, o, key);
        if (why != null) { AvatarPathService.tell(p, why); return; }
        boolean far = AvatarLanding.far(p);
        Vec3 at = AvatarPathService.birth(p);
        if (at == null && far) at = p.position();
        if (at == null) { AvatarPathService.say(p, "no_room", "There is no room beside you."); return; }
        double cost = AvatarRules.makeCost(EnergyHelper.getMaxMagicule(p), o.god);
        if (!pay.test(cost + weapon)) { poor(p, cost + weapon); return; }
        AvatarGrowth.useMedium(p, AvatarRaces.family(key), o.god);
        AvatarRoster.Individual i = AvatarPathService.make(p, instance, at, cost, key, setup);
        grow.run();
        if (far && i.out) {
            AvatarLanding.send(p, i);
            AvatarPathService.say(p, "made_far", "%s is born, far from here. It will wake up in a moment.", i.name);
        } else {
            var body = AvatarPathService.body(p.server, p.getUUID(), i);
            if (body != null) { AvatarPathService.face(body, p.position()); AvatarShow.create(p, body); }
            AvatarPathService.say(p, "made", "%s is born.", i.name);
        }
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

    /** Every 5 seconds each body saves itself into its record, so an unloaded or crashed body is at most that old; every 8 seconds a fighting one strikes. */
    public static void cloneTick(CloneEntity clone) {
        if (clone.tickCount % 20 == 0 && !clone.level().isClientSide && AvatarPathService.isAvatar(clone)) com.newuniverse.nusmp.classarmour.ClassArmourBonus.second(clone);
        boolean save = clone.tickCount % AvatarPathService.SNAPSHOT_EVERY == 0, strike = clone.tickCount % (AvatarRules.SIGNATURE_EVERY * 20) == 0;
        boolean think = (clone.tickCount + clone.getId()) % AvatarBrain.EVERY == 0;
        if (!(save || strike || think) || !clone.isAlive() || !AvatarPathService.isAvatar(clone) || clone.getServer() == null) return;
        var t = clone.getPersistentData().getCompound(AvatarPathService.TAG);
        AvatarRoster roster = AvatarRoster.get(clone.getServer());
        AvatarRoster.Owner o = roster.owner(t.getUUID("owner"), System.currentTimeMillis());
        AvatarRoster.Individual i = o.avatars.get(t.getUUID("id"));
        if (i == null || !AvatarRecords.bodyIsCurrent(i.out, i.generation, t.getInt("gen"))) return;
        var maker = clone.getServer().getPlayerList().getPlayer(t.getUUID("owner"));
        if (i.mind.hunting) return;
        if (think) {
            AvatarBrain.tick(clone, i);
            AvatarLife.think(clone, i, maker);
            if (!clone.isAlive()) return;                                       // it has gone through a portal: the new body carries on
        }
        if (strike) AvatarCombat.signature(clone, i);
        if (save) AvatarGod.expire(clone);
        if (!save) return;
        AvatarGrowth.travel(clone, o, i);
        if (!clone.isStatic()) AvatarPathService.wounds(clone.getServer(), t.getUUID("owner"), i, clone.getHealth() / clone.getMaxHealth());
        AvatarBrain.passives(clone);
        AvatarLife.second(clone, i, maker);
        if (maker != null) AvatarGrudge.look(clone, i, maker);
        if (i.mind.hunting) return;
        AvatarKit.hunger(clone, i);
        AvatarJobs.tick(clone, o, i, maker);
        AvatarQuests.check(maker, i, clone, (net.minecraft.server.level.ServerLevel) clone.level(), clone.blockPosition());
        AvatarPathService.snapshot(clone, i);
        if (!AvatarPathConfig.enabled()) { AvatarPathService.dismiss(clone.getServer(), t.getUUID("owner"), i); return; }
        roster.setDirty();
    }
}
