package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.neworder.OrderConfig;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import com.newuniverse.nusmp.skill.neworder.OrderRules.BodyShape;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The standing rules of New Order, on the server only and in memory only: logout, death, a new dimension, a restart or losing the skill ends them all and takes every buff away.
 * What each rule does is in {@link NewOrderEffects}.
 * Cost: a player without a rule = one map lookup per tick. A standing rule = one step per second; a field = one search of at most 24 foes per second (the Wall: one small search every second tick for six seconds); at most
 * {@link OrderConfig#maxFields} fields on the whole server.
 */
public final class NewOrderRuntime {
    private NewOrderRuntime() {}

    /** Possessed bodies, fused beings, clones: they do not have one name, so a rule on them holds half as long. */
    static final TagKey<EntityType<?>> NO_SINGLE_NAME = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "no_single_name"));
    private static final ResourceLocation STRONG = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "new_order/strong"),
            SWIFT = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "new_order/swift"), GEAR = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "new_order/gear");
    private static final String PICKED = "nusmp_order_picked";

    static final class Standing {
        int count;                                     // advancement counters of this one rule
        final Rule rule;
        final int slot;
        final long start;
        long end;                                   // = start: until dropped
        long fxKey;
        ManasSkillInstance skill;
        int shape;
        boolean themis;
        double mastery, amount, radius;
        Vec3 at = Vec3.ZERO, look = Vec3.ZERO;
        LivingEntity target, prey;                  // the one the rule is set on; the one a Volley chases
        /** The named weapon itself: another one in the hand does not echo. */
        net.minecraft.world.item.ItemStack weapon = net.minecraft.world.item.ItemStack.EMPTY;
        long next, step = Long.MIN_VALUE;            // when the rule may act again; the last block of air it carried its owner on
        /** The creatures that carry an attribute of this rule right now (Gravity), at most 24. */
        java.util.Set<LivingEntity> touched = java.util.Set.of();
        /** The caught shots, the first one leads. */
        java.util.List<net.minecraft.world.entity.projectile.Projectile> shots = java.util.List.of();

        Standing(Rule rule, int slot, long start, int ticks, long fxKey) {
            this.rule = rule; this.slot = slot; this.start = start; this.end = start + ticks; this.fxKey = fxKey;
        }

        boolean timed() { return end > start; }

        boolean field() {
            return switch (rule) { case VACUUM, SLICK, WORLD, GRAVITY, WALL -> true; default -> false; };
        }

        boolean is(BodyShape b) { return rule == Rule.BODY && shape == b.ordinal(); }
    }

    private static final class Owner {
        final Standing[] slots = new Standing[OrderRules.GREAT_SLOTS + OrderRules.SMALL_SLOTS];
        final long[] rest = new long[slots.length];
        final long[] wait = new long[Rule.values().length];
        ResourceKey<Level> dimension;
        double mastery;

        Standing of(Rule r) { for (Standing s : slots) if (s != null && s.rule == r) return s; return null; }
        boolean[] taken() { boolean[] t = new boolean[slots.length]; for (int i = 0; i < t.length; i++) t[i] = slots[i] != null; return t; }
        boolean empty() { for (Standing s : slots) if (s != null) return false; return true; }
    }

    private static final Map<UUID, Owner> OWNERS = new HashMap<>();
    /** The Worlds of Order that stand, with their owner: the event hooks look here and leave at once when it is empty. At most {@link OrderConfig#maxFields}. */
    static final Map<ServerPlayer, Standing> WORLDS = new java.util.IdentityHashMap<>();
    private static int fields;

    /** Nobody holds a rule or a wait: the event hooks leave at once. */
    static boolean idle() { return OWNERS.isEmpty(); }

    static boolean standing(ServerPlayer p, Rule r) { return get(p, r) != null; }

    static Standing get(LivingEntity e, Rule r) {
        if (OWNERS.isEmpty() || !(e instanceof ServerPlayer p)) return null;
        Owner o = OWNERS.get(p.getUUID());
        return o == null ? null : o.of(r);
    }

    // ------------------------------------------------------------------ setting a rule
    /** The first tick of the hold: a small ring closes round the hand while the rule is spoken. */
    static void speaking(ServerPlayer p, Rule r) { fx(p, p, p.position(), p.position(), r, OrderRules.FX_SPEAK, OrderRules.SPEAK_TICKS, 0.8, p.getRandom().nextLong()); }

    /** Every check, then the price, then the rule. A refused rule costs nothing. */
    static boolean set(ManasSkillInstance i, ServerPlayer p, Rule r, int mode, boolean themis) {
        double mastery = NUSkill.masteryFrac(i);
        long now = p.level().getGameTime();
        if (!OrderRules.open(r, themis, mastery)) return no(p, SkillMsg.t("neworder.locked", "You cannot speak this rule yet."));
        Owner o = OWNERS.computeIfAbsent(p.getUUID(), k -> new Owner());
        if (o.of(r) != null) return false;
        if (com.newuniverse.nusmp.entity.zogratis.SpellSeal.vetoesSkill(i, p)) return no(p, SkillMsg.t("neworder.silenced", "You cannot say the name."));
        if (now < o.wait[r.ordinal()]) return no(p, SkillMsg.t("neworder.wait", "%s cannot be spoken again for %s s.", r.title, seconds(o.wait[r.ordinal()] - now)));
        int slot = OrderRules.slot(r, o.taken(), o.rest, now, OrderRules.smallSlots(themis, mastery));
        if (slot == -1) {
            OrderNet.toClient(p, new OrderNet.Full(r.ordinal()));               // the game asks which rule to drop
            return no(p, SkillMsg.t("neworder.full", "Two rules already stand. Choose one to drop."));
        }
        if (slot == -2) {
            long soonest = Long.MAX_VALUE;
            for (int k = 0; k < o.slots.length; k++) if (o.slots[k] == null && o.rest[k] > now) soonest = Math.min(soonest, o.rest[k]);
            return no(p, SkillMsg.t("neworder.resting", "That seal rests for %s s.", seconds(soonest - now)));
        }

        Standing s = new Standing(r, slot, now, 0, p.getRandom().nextLong());
        s.skill = i;
        s.themis = themis;
        s.mastery = mastery;
        s.shape = NewOrderSkill.shape(i, r);
        s.fxKey = OrderRules.shaped(s.fxKey, s.shape);
        s.at = p.position();
        s.look = p.getViewVector(1.0F);
        Component refused = NewOrderEffects.aim(p, s);
        if (refused != null) return no(p, refused);
        if (s.field() && fields >= OrderConfig.maxFields()) return no(p, SkillMsg.t("neworder.too_many", "Too many rules stand in this world."));

        if (!NUSkill.pay(i, p, mode, DMUtil.cost(OrderRules.flat(r)))) return false;

        boolean vague = s.target != null && s.target.getType().is(NO_SINGLE_NAME);
        s.end = now + (r == Rule.CATCH && s.shots.isEmpty() ? OrderRules.CATCH_WAIT_TICKS : r == Rule.WEAPON && OrderConfig.flagSwords() ? OrderRules.swordTicks(themis, mastery) : OrderRules.ticks(r, themis, mastery, vague));
        o.dimension = p.level().dimension();
        o.mastery = mastery;
        o.slots[slot] = s;
        if (s.field()) fields++;
        if (r == Rule.WORLD) WORLDS.put(p, s);
        if (r == Rule.BODY) body(p, s);
        NewOrderEffects.start(p, s);
        say(p, s, vague);
        tell(p, o);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "neworder.set", r.id());
        if (o.slots[0] != null && o.slots[1] != null) deed(p, "two");
        if (mastery >= 0.25) deed(p, "m25");
        if (mastery >= 0.75) deed(p, "m75");
        if (mastery >= 1.0) deed(p, "m100");
        if (r == Rule.SHOVE) finish(p, o, s);            // done in one stroke: only the seal and the rule rest now
        return true;
    }

    private static void body(ServerPlayer p, Standing s) {
        s.amount = OrderRules.body(BodyShape.values()[s.shape], s.themis, s.mastery) * OrderConfig.bodyPower();
        double gear = OrderConfig.bodyGear() ? OrderConfig.bodyPower() : 0;
        if (s.is(BodyShape.STRONG)) { buff(p, Attributes.ATTACK_DAMAGE, STRONG, s.amount); add(p, Attributes.ATTACK_DAMAGE, OrderRules.sword(s.themis, s.mastery) * gear); }
        if (s.is(BodyShape.TOUGH)) {
            add(p, Attributes.ARMOR, OrderRules.armour(s.themis, s.mastery) * gear);
            add(p, Attributes.ARMOR_TOUGHNESS, OrderRules.toughness(s.themis, s.mastery) * gear);
            add(p, Attributes.KNOCKBACK_RESISTANCE, OrderRules.steady(s.themis, s.mastery) * gear);
        }
        if (s.is(BodyShape.SWIFT)) buff(p, Attributes.MOVEMENT_SPEED, SWIFT, s.amount);
    }

    static void buff(LivingEntity e, Holder<Attribute> attribute, ResourceLocation id, double amount) { buff(e, attribute, id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); }

    /** The plain points a Body adds, like a sword or a suit of armour would. */
    private static void add(ServerPlayer p, Holder<Attribute> attribute, double points) { buff(p, attribute, GEAR, points, AttributeModifier.Operation.ADD_VALUE); }

    static void buff(LivingEntity e, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation how) {
        var a = e.getAttribute(attribute);
        if (a == null) return;
        a.removeModifier(id);
        if (amount != 0) a.addTransientModifier(new AttributeModifier(id, amount, how));
    }

    /** The rule is spoken: everybody within 24 blocks reads it (over the hotbar and in the chat), its owner reads what it gives, and the effect starts. */
    private static void say(ServerPlayer p, Standing s, boolean vague) {
        Component name = s.target != null ? s.target.getDisplayName() : switch (s.rule) {
            case BODY, HAZARD, WEAPON, SANCTUARY, REFUSE -> p.getDisplayName();
            case SLICK -> SkillMsg.t("neworder.name.ground", "Ground");
            case WORLD, GRAVITY -> SkillMsg.t("neworder.name.world", "World");
            case VOLLEY, CATCH -> SkillMsg.t("neworder.name.shot", "Shot");
            default -> SkillMsg.t("neworder.name.air", "Air");
        };
        Component spoken = Component.translatableWithFallback("anime_multiverse.skill.msg.neworder.spoken." + s.rule.id() + (OrderRules.manyWords(s.rule) ? OrderRules.tail(s.rule, s.shape) : ""), OrderRules.spoken(s.rule, s.shape));
        Component line = SkillMsg.t("neworder.set", "%s. From now on: %s.", name, spoken).withStyle(ChatFormatting.GOLD);
        Component chat = !OrderConfig.chatLine() ? null : SkillMsg.t("neworder.imposed", "%s uses %s to impose a new rule: \"%s: %s\"", p.getDisplayName(), s.skill.getSkill().getName(), name, spoken).withStyle(ChatFormatting.GOLD);
        boolean decree = s.themis && s.rule.great;                            // the great rules of Themis are heard by the whole server; their waits (10 s and more) bound it
        if (chat != null && decree) p.server.getPlayerList().broadcastSystemMessage(SkillMsg.t("neworder.decree_title", "GOD-GRADE NEW ORDER").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD).append(SkillMsg.t(s.rule == Rule.WORLD ? "neworder.decree_world" : "neworder.decree",
                s.rule == Rule.WORLD ? " %s rewrites the law of this world: \"%s: %s!\"" : " %s commands, and reality obeys: \"%s: %s!\"", p.getDisplayName(), name, spoken).withStyle(st -> st.withColor(ChatFormatting.GOLD).withBold(false))), false);
        for (ServerPlayer near : SkillTargets.playersAround(p, p.position(), OrderRules.HEAR_BLOCKS)) {
            if (near != p) SkillUtil.actionbar(near, line);
            if (chat != null && !decree) near.sendSystemMessage(chat);
        }
        boolean chained = s.rule == Rule.BIND && OrderConfig.bindChains();
        if (s.rule == Rule.BIND && s.target instanceof ServerPlayer foe)
            SkillUtil.actionbar(foe, (chained ? SkillMsg.t("neworder.chained", "Chains hold you to the ground.") : SkillMsg.t("neworder.bound", "If you move, you will be held.")).withStyle(ChatFormatting.RED));
        Component rule = OrderRules.shapes(s.rule).length == 0 ? SkillMsg.mode("neworder." + s.rule.id(), s.rule.title) : NewOrderSkill.shapeName(s.rule, s.shape), gives = OrderText.gives(s.rule, s.shape, s.themis, s.mastery);
        var mine = s.timed() ? SkillMsg.t("neworder.gives_for", "%s (%s s): %s", rule, seconds(s.end - s.start), gives) : SkillMsg.t("neworder.gives", "%s: %s", rule, gives);
        if (vague) mine.append(" ").append(SkillMsg.t("neworder.vague", "It does not know which name is its own. The rule is weak."));
        SkillUtil.actionbar(p, mine.withStyle(ChatFormatting.GOLD));
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.ENCHANTMENT_TABLE_USE, 0.9F, 0.6F);
        look(p, s, chained || s.rule == Rule.CATCH && s.shots.isEmpty() ? OrderRules.FX_HOLD : OrderRules.FX_START);
    }

    /** The look of a standing rule. What stays is sent again every five seconds, so those who come near later see it too. */
    private static void look(ServerPlayer p, Standing s, int phase) {
        Entity follow = s.target != null ? s.target : s.rule == Rule.CATCH && !s.shots.isEmpty() ? s.shots.get(0) : s.field() || s.rule == Rule.SHOVE || s.rule == Rule.VOLLEY ? null : p;
        Vec3 at = follow == null ? s.at : follow.position();
        fx(p, follow, at, s.rule == Rule.BIND && phase == OrderRules.FX_HOLD ? at.add(0, s.target.getBbHeight(), 0) : at.add(s.look), s.rule, phase, lasts(p, s), s.radius > 0 ? s.radius : 1.1, s.fxKey);
    }

    private static int lasts(ServerPlayer p, Standing s) {
        int left = s.timed() ? (int) (s.end - p.level().getGameTime()) : Integer.MAX_VALUE;
        return OrderConfig.wornRunes() && OrderRules.stays(s.rule) ? Math.min(left, OrderRules.WORN_TICKS + 20) : s.timed() ? left : 60;
    }

    /** Drops the rule and says when its seal is ready again. */
    static void dropSaid(ServerPlayer p, Rule r) {
        Owner o = OWNERS.get(p.getUUID());
        if (drop(p, r)) SkillUtil.actionbar(p, SkillMsg.t("neworder.dropped_ready", "%s no longer stands. Its seal is ready again in %s s.", r.title, OrderRules.slotRestTicks(o.mastery) / 20).withStyle(ChatFormatting.GRAY));
    }

    /** Catch found its shot: the waiting look ends, the ball closes round the shot and the seal counts the hold. */
    static void caught(ServerPlayer p, Standing s) {
        long now = p.level().getGameTime();
        s.end = now + OrderRules.ticks(s.rule, s.themis, s.mastery, false);
        fx(p, null, s.at, s.at, s.rule, OrderRules.FX_END, 1, 0.1, s.fxKey);
        s.fxKey = p.getRandom().nextLong();
        Entity shot = s.shots.get(0);
        fx(p, shot, shot.position(), shot.position(), s.rule, OrderRules.FX_START, (int) (s.end - now), s.radius, s.fxKey);
        tell(p, OWNERS.get(p.getUUID()));
    }

    // ------------------------------------------------------------------ ending
    static boolean drop(ServerPlayer p, Rule r) {
        Owner o = OWNERS.get(p.getUUID());
        Standing s = o == null ? null : o.of(r);
        if (s == null) return false;
        finish(p, o, s);
        return true;
    }

    private static void finish(ServerPlayer p, Owner o, Standing s) {
        long now = p.level().getGameTime();
        o.slots[s.slot] = null;
        o.rest[s.slot] = now + OrderRules.slotRestTicks(o.mastery);
        o.wait[s.rule.ordinal()] = now + s.rule.wait * 20L;
        if (s.field()) fields = Math.max(0, fields - 1);
        if (s.rule == Rule.WORLD) WORLDS.values().remove(s);              // by the rule, not the player: a respawn makes a new player object
        NewOrderEffects.stop(p, s);
        tell(p, o);
        if (s.rule == Rule.BODY) {
            buff(p, Attributes.ATTACK_DAMAGE, STRONG, 0);
            buff(p, Attributes.MOVEMENT_SPEED, SWIFT, 0);
            for (var a : java.util.List.of(Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE)) add(p, a, 0);
        }
        if (s.rule != Rule.SHOVE && (!s.timed() || now < s.end)) fx(p, null, s.at, s.at, s.rule, OrderRules.FX_END, 1, 0.1, s.fxKey);
    }

    /** Ends one standing rule from inside its own effect (a bound foe was held, a wall broke, a thief was thrown back). */
    static void done(ServerPlayer p, Standing s) { Owner o = OWNERS.get(p.getUUID()); if (o != null && o.slots[s.slot] == s) finish(p, o, s); }

    /** Ends every rule of this player (death, logout, another dimension, the skill lost or switched off). The waiting times stay until the server forgets them. */
    static void end(ServerPlayer p) {
        Owner o = OWNERS.get(p.getUUID());
        if (o == null) return;
        for (Standing s : o.slots) if (s != null) finish(p, o, s);
    }

    public static void onLogout(ServerPlayer p) { end(p); }                  // the waits stay: logging out and in is no way round them

    public static void onStopping() { OWNERS.clear(); WORLDS.clear(); fields = 0; }

    /** Admin: ends the rules and forgets every wait. */
    public static void clear(ServerPlayer p) { end(p); OWNERS.remove(p.getUUID()); tell(p, new Owner()); }

    /** The owner's own seals, sent only when one of them changes. */
    private static void tell(ServerPlayer p, Owner o) {
        long now = p.level().getGameTime();
        OrderNet.Seal[] out = new OrderNet.Seal[OrderNet.Seals.COUNT];
        for (int i = 0; i < out.length; i++) {
            Standing s = o.slots[i];
            out[i] = s == null ? new OrderNet.Seal(-1, 0, 0, 0, (int) Math.max(0, o.rest[i] - now)) : new OrderNet.Seal(s.rule.ordinal(), s.shape, s.timed() ? (int) Math.max(0, s.end - now) : 0, (int) (s.end - s.start), 0);
        }
        OrderNet.toClient(p, new OrderNet.Seals(out));
    }

    /** Themis, else New Order, of this player; null when they have neither. */
    static ManasSkillInstance order(ServerPlayer p) {
        var all = SkillAPI.getSkillsFrom(p);
        return all.getSkill(NUSkills.THEMIS.getId()).or(() -> all.getSkill(NUSkills.NEW_ORDER.getId())).orElse(null);
    }

    /** The wheel asks: put this rule on the owner's skill keys, or drop it. */
    public static void pick(ServerPlayer p, int mode, boolean drop, int shape) {
        long now = p.level().getGameTime(), last = p.getPersistentData().getLong(PICKED);
        if (!p.isAlive() || now - last >= 0 && now - last < 4 || mode < 0 || mode >= Rule.values().length || !OrderConfig.enabled(p.level())) return;
        p.getPersistentData().putLong(PICKED, now);
        ManasSkillInstance i = order(p);
        if (i == null || !(i.getSkill() instanceof NewOrderSkill skill)) return;
        Rule r = OrderRules.rule(mode);
        if (drop) { dropSaid(p, r); return; }
        if (OrderRules.passive(r)) { skill.onPressed(i, p, 0, mode + 1); return; }           // says that it is always active
        if (!OrderRules.open(r, skill.themis(), NUSkill.masteryFrac(i))) { no(p, SkillMsg.t("neworder.locked", "You cannot speak this rule yet.")); return; }
        if (shape >= 0 && shape < OrderRules.shapes(r).length && OrderRules.shapeOpen(r, shape, NUSkill.masteryFrac(i))) NewOrderSkill.turn(i, r, shape);
        var ability = TensuraStorages.getAbilityFrom(p);
        if (ability == null) return;
        var keys = ability.getAbilitySlots();
        int put = 0;
        for (int k = 0; k < keys.size(); k++) if (keys.get(k) != null && !keys.get(k).isEmpty() && keys.get(k).getSkill() == skill) { ability.setAbilitySlot(k, skill, mode + 1); put++; }
        if (put == 0) { no(p, SkillMsg.t("neworder.no_key", "Put %s on an ability key first.", skill.getName())); return; }
        ability.markDirty();
        SkillUtil.actionbar(p, skill.getModeName(i, mode + 1).copy().withStyle(ChatFormatting.GOLD));
    }

    public static String info(ServerPlayer p) {
        Owner o = OWNERS.get(p.getUUID());
        if (o == null || o.empty()) return "no rule stands (fields on the server: " + fields + ")";
        long now = p.level().getGameTime();
        StringBuilder b = new StringBuilder();
        for (Standing s : o.slots) if (s != null) b.append(s.rule.title).append(OrderRules.shapes(s.rule).length > 0 ? " (" + OrderRules.shapes(s.rule)[s.shape] + ")" : "")
                .append(!s.timed() ? ", until dropped; " : ", " + seconds(s.end - now) + " s left; ");
        return b.append("fields on the server: ").append(fields).toString();
    }

    // ------------------------------------------------------------------ standing
    public static void onTick(PlayerTickEvent.Post e) {
        if (OWNERS.isEmpty() || !(e.getEntity() instanceof ServerPlayer p)) return;
        Owner o = OWNERS.get(p.getUUID());
        if (o == null || o.empty()) return;
        if (!p.isAlive() || o.dimension != p.level().dimension() || !OrderConfig.enabled(p.level())) { end(p); return; }
        long now = p.level().getGameTime();
        for (Standing s : o.slots) {
            if (s == null) continue;
            if (s.timed() && now >= s.end || !NewOrderEffects.tick(p, s, now)) { finish(p, o, s); continue; }
            if ((now - s.start) % 20 == 0 && now > s.start) NewOrderEffects.second(p, s, now);
            if (OrderRules.stays(s.rule) && now > s.start && (now - s.start) % OrderRules.WORN_TICKS == 0 && OrderConfig.wornRunes()) look(p, s, OrderRules.FX_STAY);
        }
        if ((now + p.getId()) % 20 == 0) upkeep(p, o);
    }

    /** Once a second. When the magicule cannot carry every rule, the newest one ends; the pool never goes under zero. */
    private static void upkeep(ServerPlayer p, Owner o) {
        if (p.isCreative()) return;
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null) return;
        double max = EnergyHelper.getMaxMagicule(p), have = ex.getMagicule(), need = 0;
        for (Standing s : o.slots) if (s != null) need += OrderRules.upkeep(s.rule, max);
        while (need > have) {
            Standing newest = null;
            for (Standing s : o.slots) if (s != null && (newest == null || s.start > newest.start)) newest = s;
            if (newest == null) return;
            need -= OrderRules.upkeep(newest.rule, max);
            finish(p, o, newest);
            SkillUtil.fail(p, SkillMsg.t("neworder.starved", "You have no magicule left to hold %s.", newest.rule.title));
        }
        if (need <= 0) return;
        ex.setMagicule(have - need);
        ex.markDirty();
    }

    // ------------------------------------------------------------------ helpers
    /** For the advancements of New Order (spec_adv.py, tab/mha). */
    static void deed(ServerPlayer p, String what) { com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "neworder.deed", what); }

    static boolean no(ServerPlayer p, Component why) { SkillUtil.fail(p, why); return false; }

    static long seconds(long ticks) { return Math.max(1, (ticks + 19) / 20); }

    /** One packet per effect (for a rule that aims, {@code to} is a point it looks at); rule, phase and the effect's key travel in the seed, so the client can end the right one. */
    static void fx(ServerPlayer p, Entity follow, Vec3 at, Vec3 to, Rule r, int phase, int ticks, double size, long key) {
        ServerLevel level = p.serverLevel();
        VfxSpawn.send(level, new VfxPayload(VfxShape.NEW_ORDER.ordinal(), at, to, OrderRules.colour(r), ticks, (float) size, follow == null ? -1 : follow.getId(), OrderRules.fxSeed(key, r, phase)));
    }
}
