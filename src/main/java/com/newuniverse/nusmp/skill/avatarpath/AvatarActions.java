package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Every button of the Mind Web and most of the command: an action name, the avatar's number (1 = first born) and a word. The server checks all of it
 * again; the client is only asking. At most one action in 4 ticks a player.
 */
public final class AvatarActions {
    private AvatarActions() {}

    /** Set while a menu action runs a skill mode, so the choice on the screen wins over what the player is looking at. Server thread only. */
    static boolean fromMenu;
    private static final Map<UUID, Integer> LAST = new HashMap<>();

    public static void forget(UUID player) { LAST.remove(player); }

    public static void run(ServerPlayer p, String action, int number, String word) {
        var held = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
        if (held.isEmpty() || !AvatarPathConfig.enabled() || !p.isAlive() || p.isSpectator()) return;
        ManasSkillInstance instance = held.get();
        Integer last = LAST.get(p.getUUID());
        if (last != null && p.server.getTickCount() - last < 4 && p.server.getTickCount() >= last) return;
        LAST.put(p.getUUID(), p.server.getTickCount());
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        List<AvatarRoster.Individual> all = AvatarRoster.list(o);
        AvatarRoster.Individual i = number >= 1 && number <= all.size() ? all.get(number - 1) : null;
        if (i != null) o.selected = i.id;
        double mastery = instance.getMaxMastery() <= 0 ? 0 : instance.getMastery() / instance.getMaxMastery();
        if (AvatarPossession.possessing(p) && !action.equals("open") && !action.equals("return") && !action.equals("possess")) {
            AvatarPathService.say(p, "busy_possessing", "Return to your own body first.");
            return;
        }
        switch (action) {
            case "open" -> { send(p, true); return; }
            case "buy" -> AvatarGrowth.buy(p);
            case "cloud" -> { AvatarExtras.openCloud(p); return; }
            case "return" -> {
                AvatarFocus.end(p.server, p.getUUID(), null);
                AvatarPossession.end(p, false);
            }
            case "possess" -> {
                if (AvatarPossession.possessing(p)) AvatarPossession.end(p, false);
                else if (i != null && !i.lost() && i.pendingUntil <= 0) AvatarPossession.start(p, instance, i);
                return;
            }
            case "make" -> {
                for (AvatarRules.Family f : AvatarRules.Family.values())
                    if (f.name().equalsIgnoreCase(word))
                        AvatarPathSkillOps.makeFamily(p, instance, f, price -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.spend(instance, p, price), () -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.practice(instance, p));
            }
            default -> {
                if (i == null) break;
                if (i.lost() || (i.pendingUntil > 0 && !action.equals("vessel"))) {
                    AvatarPathService.say(p, "lost", "%s is gone (%s).", i.name, AvatarPathService.state(i, System.currentTimeMillis()));
                    break;
                }
                switch (action) {
                    case "deploy", "dismiss", "focus" -> {
                        int mode = action.equals("deploy") ? 1 : action.equals("dismiss") ? 2 : 3;
                        fromMenu = true;
                        try { instance.getSkill().onPressed(instance, p, 0, mode); } finally { fromMenu = false; }
                        if (mode == 3) return;                                   // the camera has moved: leave the screen shut
                    }
                    case "name" -> AvatarPathService.rename(p, i, word);
                    case "skill" -> AvatarGrowth.toggle(p, i, word);
                    case "order" -> AvatarPathService.order(p.server, p.getUUID(), i, AvatarRecords.Order.of(word));
                    case "persona" -> {
                        if (!o.bought.contains(AvatarRules.Unlock.PERSONA)) { AvatarPathService.say(p, "need_step", "That needs a ladder step you have not bought."); break; }
                        i.persona = AvatarRecords.Persona.of(word);
                        AvatarPathService.order(p.server, p.getUUID(), i, i.order);
                        if (AvatarPathConfig.personaChat() && i.persona != AvatarRecords.Persona.QUIET) {
                            String key = i.persona.name().toLowerCase(Locale.ROOT);
                            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("<" + i.name + "> ").append(com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.line." + key,
                                    key.equals("calm") ? "I will take care of it, and of myself." : key.equals("proud") ? "Watch me. I do not run." : "Point me at them.")));
                        }
                    }
                    case "evolve" -> AvatarGrowth.evolve(p, i, false);
                    case "trait" -> AvatarGrowth.takeTrait(p, i, parse(word));
                    case "vessel" -> AvatarPathService.vessel(p, i);
                    case "send" -> AvatarExtras.send(p, i);
                    case "take" -> AvatarExtras.take(p, i, parse(word));
                    case "project" -> AvatarExtras.project(p, i, mastery);
                    default -> { }
                }
            }
        }
        AvatarRoster.get(p.server).setDirty();
        send(p, false);
    }

    private static int parse(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    /** One packet to this player with all the screen shows. {@code open} also opens it. */
    static void send(ServerPlayer p, boolean open) {
        var held = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.CREATOR_OF_AVATARS.get().getRegistryName());
        if (held.isEmpty()) return;
        PacketDistributor.sendToPlayer(p, new AvatarPathNet.Web(state(p, held.get()), open));
    }

    static CompoundTag state(ServerPlayer p, ManasSkillInstance instance) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        long now = System.currentTimeMillis();
        CompoundTag t = new CompoundTag();
        String name = TensuraStorages.getExistenceFrom(p).getName();
        t.putString("you", name == null || name.isEmpty() ? p.getGameProfile().getName() : name);
        t.putInt("places", AvatarPathService.places(instance, o));
        t.putLong("karma", o.karma);
        t.putInt("bought", o.bought.size());
        AvatarRules.Unlock next = AvatarRules.next(o.bought);
        t.putLong("next", next == null ? -1 : AvatarPathConfig.price(next));
        t.putString("nextName", next == null ? "" : next.name());
        t.putBoolean("projecting", o.projectUntil > 0);
        t.putInt("cloudSlots", o.bought.contains(AvatarRules.Unlock.CLOUD) ? AvatarPathConfig.cloudSlots() : 0);
        int used = 0;
        for (int n = 0; n < o.cloud.getContainerSize(); n++) if (!o.cloud.getItem(n).isEmpty()) used++;
        t.putInt("cloudUsed", used);
        ListTag list = new ListTag();
        int n = 0;
        for (AvatarRoster.Individual i : o.avatars.values()) {
            n++;
            if (i.id.equals(o.selected)) t.putInt("selected", n);
            CompoundTag a = new CompoundTag();
            a.putString("name", i.name);
            a.putInt("birth", i.birth);
            a.putString("family", i.family);
            a.putString("state", i.lost() ? "lost" : i.pendingUntil > 0 ? "dying" : AvatarFocus.focused(p.getUUID()) && i.id.equals(o.selected) ? "focus" : i.out ? "out" : "stored");
            a.putString("line", AvatarPathService.state(i, now));
            a.putString("order", i.order.name());
            a.putString("persona", i.persona.name());
            a.putInt("stage", AvatarRules.stage(i.evolutions));
            a.put("offer", list(i.offer));
            a.put("traits", list(i.traits));
            a.put("skills", list(AvatarGrowth.pickable(p).stream().filter(id -> AvatarGrowth.wants(i, id)).toList()));
            CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
            if (c != null) {
                a.putFloat("health", c.getHealth() / c.getMaxHealth());
                a.putString("race", RaceAPI.getRaceFrom(c).getRace().map(r -> r.getRaceId().toString()).orElse(""));
                a.putLong("ep", (long) EnergyHelper.getMaxEP(c));
                a.putString("held", c.getMainHandItem().isEmpty() ? "" : c.getMainHandItem().getHoverName().getString());
                a.putString("where", c.level().dimension().location().getPath() + " " + (int) Math.sqrt(c.distanceToSqr(p)) + " m");
            }
            list.add(a);
        }
        t.put("avatars", list);
        t.put("pickable", list(AvatarGrowth.pickable(p)));
        t.putBoolean("possessing", AvatarPossession.possessing(p));
        return t;
    }

    private static ListTag list(List<String> ids) {
        ListTag l = new ListTag();
        ids.forEach(id -> l.add(StringTag.valueOf(id)));
        return l;
    }
}
