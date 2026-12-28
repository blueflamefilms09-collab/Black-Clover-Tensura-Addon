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
 * again; the client is only asking. At most 12 actions a second a player.
 */
public final class AvatarActions {
    private AvatarActions() {}

    /** Set while a menu action runs a skill mode, so the choice on the screen wins over what the player is looking at. Server thread only. */
    static boolean fromMenu;
    /** Clicks in the running second: {when it began, how many}. */
    private static final Map<UUID, int[]> CLICKS = new HashMap<>();
    private static final int CLICKS_A_SECOND = 12;
    /** Whose button is being handled, and what it was told: the reply carries it to the screen. Server thread only. */
    private static UUID asking;
    private static net.minecraft.network.chat.Component note;

    public static void forget(UUID player) { CLICKS.remove(player); }

    static void note(ServerPlayer p, net.minecraft.network.chat.Component what) {
        if (p.getUUID().equals(asking)) note = what;
    }

    private static boolean tooFast(ServerPlayer p) {
        int now = p.server.getTickCount();
        int[] c = CLICKS.computeIfAbsent(p.getUUID(), k -> new int[]{now, 0});
        if (now - c[0] >= 20 || now < c[0]) { c[0] = now; c[1] = 0; }
        return ++c[1] > CLICKS_A_SECOND;
    }

    private static void asked(ServerPlayer p, Runnable work) {
        asking = p.getUUID();
        note = null;
        try { work.run(); } finally { asking = null; note = null; }
    }

    public static void run(ServerPlayer p, String action, int number, String word) {
        asked(p, () -> act(p, action, number, word));
    }

    private static void act(ServerPlayer p, String action, int number, String word) {
        var held = AvatarPathService.held(p);
        if (held.isEmpty() || !AvatarPathConfig.enabled() || !p.isAlive() || p.isSpectator()) return;
        ManasSkillInstance instance = held.get();
        if (tooFast(p)) return;
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        List<AvatarRoster.Individual> all = AvatarRoster.list(o);
        AvatarRoster.Individual i = number >= 1 && number <= all.size() ? all.get(number - 1) : null;
        if (i != null) o.selected = i.id;
        double mastery = instance.getMaxMastery() <= 0 ? 0 : instance.getMastery() / instance.getMaxMastery();
        if (AvatarPossession.possessing(p) && !action.equals("open") && !action.equals("workshop") && !action.equals("refresh") && !action.equals("map") && !action.equals("return") && !action.equals("possess")) {
            AvatarPathService.say(p, "busy_possessing", "Return to your own body first.");
            return;
        }
        switch (action) {
            case "open" -> { send(p, true); return; }
            case "workshop" -> { send(p, true, !AvatarPossession.possessing(p)); return; }
            case "refresh" -> { send(p, false); return; }
            case "map" -> {
                CompoundTag t = state(p, instance);
                AvatarMap.add(p, o.selected == null ? null : o.avatars.get(o.selected), t);
                PacketDistributor.sendToPlayer(p, new AvatarPathNet.Web(t, false));
                return;
            }
            case "power" -> {
                int mode = parse(word);
                if (o.god && mode >= 6 && mode <= 10) instance.getSkill().onPressed(instance, p, 0, mode);
            }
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
                String key = AvatarRaces.find(word);
                if (key != null) AvatarPathSkillOps.makeFamily(p, instance, key, price -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.spend(instance, p, price), () -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.practice(instance, p), 0, one -> { });
            }
            default -> {
                if (i == null) break;
                if (i.mind.hunting) { AvatarPathService.say(p, "refuses", "%s does not listen to you any more.", i.name); break; }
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
                    case "hair", "eyes", "height", "build", "cut", "outfit", "main", "trim", "hat" -> restyle(p, o, i, action, parse(word));
                    case "lend" -> { int from = parse(word); if (from >= 1 && from <= all.size()) AvatarGod.lend(p, instance, i, all.get(from - 1)); }
                    case "order" -> { if (AvatarRecords.Order.of(word) != AvatarRecords.Order.BASE) AvatarPathService.order(p.server, p.getUUID(), i, AvatarRecords.Order.of(word)); }
                    case "base" -> base(p, i, parse(word));
                    case "persona" -> {
                        if (!o.bought.contains(AvatarRules.Unlock.PERSONA)) { AvatarPathService.say(p, "need_step", "That needs a ladder step you have not bought."); break; }
                        i.persona = AvatarRecords.Persona.of(word);
                        AvatarPathService.order(p.server, p.getUUID(), i, i.resume != null ? i.resume : i.order);
                        if (AvatarPathConfig.personaChat() && i.persona != AvatarRecords.Persona.QUIET) {
                            String key = i.persona.name().toLowerCase(Locale.ROOT);
                            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("<" + i.name + "> ").append(com.newuniverse.nusmp.skill.SkillMsg.t("avatarpath.line." + key,
                                    key.equals("calm") ? "I will take care of it, and of myself." : key.equals("proud") ? "Watch me. I do not run." : "Point me at them.")));
                        }
                    }
                    case "evolve" -> AvatarGrowth.evolve(p, i, false, word);
                    case "quest" -> { if (AvatarPathConfig.quests()) AvatarQuests.assign(p.server, i); }
                    case "trait" -> AvatarGrowth.takeTrait(p, i, parse(word));
                    case "arm" -> {
                        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
                        int code = Math.max(0, parse(word)), weapon = AvatarLooks.weapon(AvatarLooks.weaponType(code), AvatarLooks.weaponTier(code));
                        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); break; }
                        double price = Math.max(500, AvatarPathConfig.weaponPrice(weapon));
                        if (!com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.spend(instance, p, price)) { AvatarPathService.say(p, "no_magicule", "Not enough magicule: %s needed.", Math.round(price)); break; }
                        i.weapon = weapon;
                        AvatarKit.arm(c, i.family, weapon);
                        i.mind.please(3);
                        AvatarArts.learn(c, i);
                        AvatarPathService.snapshot(c, i);
                        AvatarPathService.say(p, "armed", "%s now carries: %s", i.name, c.getMainHandItem().getHoverName());
                    }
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

    /** "Build me a base", where its maker looks or stands. {@code style} 0 to 4, anything else is the avatar's taste. */
    static void base(ServerPlayer p, AvatarRoster.Individual i, int style) {
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (c == null) { AvatarPathService.say(p, "need_out", "%s must be out beside you.", i.name); return; }
        var hit = p.pick(40, 1, false);
        var where = hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK ? net.minecraft.core.BlockPos.containing(hit.getLocation()) : p.blockPosition().relative(p.getDirection(), 12);
        AvatarPathService.say(p, "base", "%s", AvatarBase.request(p, c, i, style < 0 || style >= AvatarHouse.STYLES ? -1 : style, where));
    }

    /** The creation screen's Create button. Every choice is checked here; looks count only once Customize is bought. */
    public static void create(ServerPlayer p, AvatarPathNet.Create c) {
        asked(p, () -> born(p, c));
    }

    private static void born(ServerPlayer p, AvatarPathNet.Create c) {
        var held = AvatarPathService.held(p);
        if (held.isEmpty() || !AvatarPathConfig.enabled() || !p.isAlive() || p.isSpectator() || AvatarPossession.possessing(p)) return;
        if (tooFast(p)) return;
        ManasSkillInstance instance = held.get();
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        boolean custom = custom(o);
        String key = AvatarRaces.find(c.family());
        AvatarEssence essence = AvatarEssence.of(c.essence());
        int strength = essence == null ? 0 : essence.strength(p);
        if (essence != null && strength == 0) { AvatarPathService.tell(p, essence.needs()); send(p, false); return; }
        if (key != null) AvatarPathSkillOps.makeFamily(p, instance, key, price -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.spend(instance, p, price),
                        () -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.practice(instance, p), AvatarPathConfig.weaponPrice(c.weapon()), i -> {
            choices(p, i, c, custom);
            if (essence == null) return;
            i.essence = essence.name();
            i.essenceStrength = strength;
            essence.take(p, strength);
        });
        send(p, false);
    }

    /** May looks be changed? */
    private static boolean custom(AvatarRoster.Owner o) {
        return AvatarPathConfig.free() || o.bought.contains(AvatarRules.Unlock.CUSTOMIZE);
    }

    static void choices(ServerPlayer p, AvatarRoster.Individual i, AvatarPathNet.Create c, boolean custom) {
        String name = AvatarRecords.cleanName(c.name());
        if (name != null) i.name = name;                      // left blank: the name it was given at birth stays
        if (custom) {
            i.hair = Math.floorMod(c.hair(), AvatarLooks.HAIR_NAMES.length);
            i.eyes = Math.floorMod(c.eyes(), AvatarLooks.EYE_NAMES.length);
            i.style = c.style();
            if (AvatarLooks.isSize(c.size())) i.size = c.size();
            if (AvatarLooks.isSize(c.build())) i.build = c.build();
        }
        i.weapon = AvatarLooks.weapon(AvatarLooks.weaponType(c.weapon()), AvatarLooks.weaponTier(c.weapon()));
        List<String> mine = AvatarGrowth.pickable(p);
        i.chosen = true;
        c.skills().stream().filter(mine::contains).distinct().forEach(id -> { if (AvatarGrowth.roomFor(i, id)) i.skills.add(id); });
    }

    private static int parse(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    /** One packet to this player with all the screen shows. {@code open} also opens it. */
    static void send(ServerPlayer p, boolean open) { send(p, open, false); }

    public static void send(ServerPlayer p, boolean open, boolean creator) {
        var held = AvatarPathService.held(p);
        if (held.isEmpty()) return;
        CompoundTag t = state(p, held.get());
        if (creator) t.putBoolean("creator", true);
        PacketDistributor.sendToPlayer(p, new AvatarPathNet.Web(t, open));
    }

    static CompoundTag state(ServerPlayer p, ManasSkillInstance instance) {
        AvatarRoster.Owner o = AvatarPathService.owner(p);
        long now = System.currentTimeMillis();
        CompoundTag t = new CompoundTag();
        String name = TensuraStorages.getExistenceFrom(p).getName();
        t.putString("you", name == null || name.isEmpty() ? p.getGameProfile().getName() : name);
        t.putInt("places", AvatarPathService.places(instance, o));
        t.putBoolean("god", o.god);
        t.putLong("karma", o.karma);
        t.putInt("bought", o.bought.size());
        AvatarRules.Unlock next = AvatarRules.next(o.bought);
        t.putLong("next", next == null ? -1 : AvatarPathConfig.price(next));
        t.putString("nextName", next == null ? "" : next.name());
        t.putBoolean("projecting", o.projectUntil > 0);
        t.putInt("cloudSlots", o.bought.contains(AvatarRules.Unlock.CLOUD) ? AvatarPathConfig.cloudSlots(o.god) : 0);
        int used = 0;
        for (int n = 0; n < o.cloud.getContainerSize(); n++) if (!o.cloud.getItem(n).isEmpty()) used++;
        t.putInt("cloudUsed", used);
        ListTag cloud = new ListTag();
        for (int k = 0; k < t.getInt("cloudSlots"); k++) {
            var item = o.cloud.getItem(k);
            CompoundTag c = new CompoundTag();
            if (!item.isEmpty()) {
                c.putString("id", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem()).toString());
                c.putInt("n", item.getCount());
            }
            cloud.add(c);
        }
        t.put("cloud", cloud);
        if (note != null && p.getUUID().equals(asking)) t.putString("note", net.minecraft.network.chat.Component.Serializer.toJson(note, p.registryAccess()));
        List<String> mine = AvatarGrowth.pickable(p);
        ListTag list = new ListTag();
        int n = 0;
        for (AvatarRoster.Individual i : o.avatars.values()) {
            n++;
            if (i.id.equals(o.selected)) t.putInt("selected", n);
            CompoundTag a = new CompoundTag();
            a.putString("name", i.name);
            a.putInt("hair", i.hair);
            a.putInt("eyes", i.eyes);
            a.putIntArray("style", i.style.ints());
            a.putInt("size", i.size);
            a.putInt("build", i.build);
            a.putInt("birth", i.birth);
            a.putString("family", i.family);
            a.putString("state", i.lost() ? "lost" : i.pendingUntil > 0 ? "dying" : AvatarFocus.focused(p.getUUID()) && i.id.equals(o.selected) ? "focus" : i.out ? "out" : "stored");
            a.putString("line", AvatarPathService.state(i, now));
            a.putString("order", i.order.name());
            a.putString("persona", i.persona.name());
            a.putInt("stage", AvatarRules.stage(i.evolutions));
            a.put("offer", list(i.offer));
            a.put("traits", list(i.traits));
            a.put("skills", list(mine.stream().filter(id -> AvatarGrowth.wants(i, id)).toList()));
            CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
            if (c != null) {
                a.put("abilities", list(io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(c).getLearnedSkills().stream().map(s -> s.getSkillId().toString()).sorted().limit(64).toList()));
                a.putFloat("health", c.getHealth() / c.getMaxHealth());
                a.putString("race", RaceAPI.getRaceFrom(c).getRace().map(r -> r.getRaceId().toString()).orElse(""));
                a.put("next", list(AvatarGrowth.next(c)));
                a.putLong("ep", (long) EnergyHelper.getMaxEP(c));
                a.putString("held", c.getMainHandItem().isEmpty() ? "" : c.getMainHandItem().getHoverName().getString());
                a.putString("where", c.level().dimension().location().getPath() + " " + (int) Math.sqrt(c.distanceToSqr(p)) + " m");
            }
            see(p, c, i, a);
            AvatarMind m = i.mind;
            a.putString("first", m.first.displayName);
            a.putString("second", m.second.displayName);
            a.putString("feeling", m.feeling());
            a.putBoolean("hunting", m.hunting);
            a.putInt("weapon", i.weapon);
            a.putIntArray("drives", m.drives.clone());
            a.putIntArray("needs", new int[]{(int) m.needs[0], (int) m.needs[1], (int) m.needs[2], (int) m.needs[3]});
            a.putInt("level", m.level());
            a.putString("busy", AvatarLife.doing(i));
            if (m.hasHome()) a.putString("home", AvatarHouse.NAMES[m.homeStyle] + ", " + net.minecraft.core.BlockPos.of(m.home).toShortString() +  (m.built < AvatarHouse.plan(m.homeStyle).size() ? " (" + m.built * 100 / AvatarHouse.plan(m.homeStyle).size() + "%)" : ""));
            a.putBoolean("mayBase", AvatarPathConfig.bases());
            if (m.hasHome() && m.wished && m.built < AvatarHouse.plan(m.homeStyle).size()) a.putInt("base", AvatarBase.percent(m));
            AvatarEssence of = AvatarEssence.of(i.essence);
            a.putString("familyName", of == null ? AvatarRaces.name(i.family) : of.title);
            AvatarQuests.Quest q = AvatarQuests.of(i.quest);
            if (q != null) {
                a.putString("quest", AvatarQuests.line(q).getString());
                a.putString("questHint", AvatarQuests.hint(q).getString());
            }
            a.putInt("questsDone", i.questsDone);
            a.putLong("questWait", Math.max(0, i.questAt - now) / 1000);
            list.add(a);
        }
        t.put("avatars", list);
        t.putBoolean("painted", AvatarPathConfig.painted());
        t.putBoolean("custom", custom(o));
        t.putBoolean("free", AvatarPathConfig.free());
        ListTag essences = new ListTag();
        for (AvatarEssence e : AvatarEssence.values()) {
            if (!e.exists()) continue;
            CompoundTag x = new CompoundTag();
            x.putString("id", e.name());
            x.putString("name", e.title);
            x.putInt("have", e.strength(p));
            x.putInt("parts", e.parts);
            essences.add(x);
        }
        t.put("essences", essences);
        t.putInt("uniqueLimit", AvatarPathConfig.uniqueLimit());
        t.put("uniques", list(mine.stream().filter(id -> AvatarGrowth.unique(io.github.manasmods.manascore.skill.api.SkillAPI.getSkillRegistry().get(net.minecraft.resources.ResourceLocation.parse(id)))).toList()));
        t.putBoolean("second", AvatarPathConfig.birthTraits() || o.bought.contains(AvatarRules.Unlock.SECOND));
        t.putBoolean("traitChoice", o.bought.contains(AvatarRules.Unlock.TRAIT_CHOICE));
        long[] prices = new long[AvatarLooks.QUALITIES.length];
        for (int k = 0; k < prices.length; k++) prices[k] = Math.round(AvatarPathConfig.weaponPrice(AvatarLooks.weapon(0, k)));
        t.putLongArray("weaponPrices", prices);
        t.putLong("cost", Math.round(AvatarRules.makeCost(EnergyHelper.getMaxMagicule(p), o.god)));
        t.put("defaults", list(mine.stream().filter(id -> AvatarPathConfig.shared().contains(id)).toList()));
        ListTag races = new ListTag();
        for (String key : AvatarRaces.keys()) {
            AvatarRules.Family f = AvatarRaces.family(key);
            CompoundTag r = new CompoundTag();
            r.putString("key", key);
            r.putString("id", AvatarRaces.id(key));
            r.putString("mediumOf", f.name());
            r.putString("name", AvatarRaces.name(key));
            r.putBoolean("ok", AvatarGrowth.refusal(p, o, key) == null);
            r.putInt("medium", AvatarPathConfig.free() || f == AvatarRules.Family.HUMAN ? 0 : AvatarRules.mediumCount(f, o.god));
            r.putLong("ep", AvatarPathConfig.free() ? 0 : (long) AvatarRules.makeNeedsEp(f, o.god));
            r.put("abilities", list(AvatarGrowth.raceSkills(p, key)));
            races.add(r);
        }
        t.put("races", races);
        t.put("pickable", list(mine));
        t.putBoolean("possessing", AvatarPossession.possessing(p));
        return t;
    }

    /** Where each one is, what it is fighting, and whether an enemy is near (one box query per loaded body). */
    private static void see(ServerPlayer p, CloneEntity c, AvatarRoster.Individual i, CompoundTag a) {
        net.minecraft.core.BlockPos at = c != null ? c.blockPosition() : net.minecraft.core.BlockPos.of(i.pos);
        if (!i.out || !(c != null ? c.level().dimension().location().toString() : i.dimension).equals(p.level().dimension().location().toString())) return;
        a.putInt("dx", at.getX() - p.getBlockX());
        a.putInt("dz", at.getZ() - p.getBlockZ());
        if (c == null) return;
        a.putString("doing", c.isStatic() ? "steered" : c.getTarget() != null ? "fighting" : c.isUsingItem() ? "eating" : c.getDeltaMovement().horizontalDistanceSqr() > 0.0009 ? "walking" : "resting");
        if (c.getTarget() != null) a.putString("sees", c.getTarget().getName().getString());
        a.putBoolean("danger", !c.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(12), m -> m instanceof net.minecraft.world.entity.monster.Enemy).isEmpty());
    }

    private static void restyle(ServerPlayer p, AvatarRoster.Owner o, AvatarRoster.Individual i, String what, int choice) {
        if (!custom(o)) AvatarPathService.say(p, "need_customize", "Unlock Customize first.");
        else restyle(p, i, what, choice);
    }

    /** One choice of its looks, brought into range; who may ask is checked before. */
    static void restyle(ServerPlayer p, AvatarRoster.Individual i, String what, int choice) {
        if (what.equals("hair")) i.hair = Math.floorMod(choice, AvatarLooks.HAIR_NAMES.length);
        else if (what.equals("eyes")) i.eyes = Math.floorMod(choice, AvatarLooks.EYE_NAMES.length);
        else if (AvatarLooks.Style.PARTS.contains(what)) i.style = i.style.with(AvatarLooks.Style.PARTS.indexOf(what), choice);
        else if (what.equals("height")) i.size = AvatarLooks.SIZES[Math.floorMod(choice, AvatarLooks.SIZES.length)];
        else i.build = AvatarLooks.SIZES[Math.floorMod(choice, AvatarLooks.SIZES.length)];
        AvatarRoster.get(p.server).setDirty();
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (c != null) {
            AvatarPathService.dress(c, i);
            AvatarPathService.snapshot(c, i);
        }
    }

    private static ListTag list(List<String> ids) {
        ListTag l = new ListTag();
        ids.forEach(id -> l.add(StringTag.valueOf(id)));
        return l;
    }
}
