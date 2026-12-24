package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.neworder.OrderConfig;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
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
            SWIFT = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "new_order/swift");
    static final String QUIET = "OrderQuiet";
    private static final String PICKED = "nusmp_order_picked";

    static final class Standing {
        final Rule rule;
        final int slot;
        final long start;
        long end;                                   // = start: until dropped
        final long fxKey;
        ManasSkillInstance skill;
        int shape;
        boolean themis;
        double mastery, amount, radius;
        Vec3 at = Vec3.ZERO, look = Vec3.ZERO;
        LivingEntity target;
        /** The named weapon itself: another one in the hand does not echo. */
        net.minecraft.world.item.ItemStack weapon = net.minecraft.world.item.ItemStack.EMPTY;
        long next, footingSince;                    // when the rule may act again; since when it carries its owner
        double lastY;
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
        if (r == Rule.REBEL && !OrderConfig.rebel()) return no(p, SkillMsg.t("neworder.rebel_off", "Rebel is switched off on this server."));
        long quiet = i.getOrCreateTag().getLong(QUIET);
        if (now < quiet && quiet - now <= OrderRules.REBEL_QUIET_TICKS) return no(p, SkillMsg.t("neworder.quiet", "New Order is quiet for %s s.", seconds(quiet - now)));
        if (com.newuniverse.nusmp.entity.zogratis.SpellSeal.vetoesSkill(i, p)) return no(p, SkillMsg.t("neworder.silenced", "You cannot say the name."));
        if (now < o.wait[r.ordinal()]) return no(p, SkillMsg.t("neworder.wait", "%s cannot be spoken again for %s s.", r.title, seconds(o.wait[r.ordinal()] - now)));
        int slot = OrderRules.slot(r, o.taken(), o.rest, now, OrderRules.smallSlots(themis, mastery));
        if (slot == -1) return no(p, SkillMsg.t("neworder.full", "Two rules already stand. Choose one to drop."));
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
        s.at = p.position();
        s.look = p.getViewVector(1.0F);
        Component refused = NewOrderEffects.aim(p, s);
        if (refused != null) return no(p, refused);
        if (s.field() && fields >= OrderConfig.maxFields()) return no(p, SkillMsg.t("neworder.too_many", "Too many rules stand in this world."));

        if (!NUSkill.pay(i, p, mode, DMUtil.cost(OrderRules.flat(r)))) return false;

        boolean vague = s.target != null && s.target.getType().is(NO_SINGLE_NAME);
        s.end = now + OrderRules.ticks(r, mastery, vague);
        o.dimension = p.level().dimension();
        o.mastery = mastery;
        o.slots[slot] = s;
        if (s.field()) fields++;
        if (r == Rule.WORLD) WORLDS.put(p, s);
        if (r == Rule.BODY) body(p, s);
        NewOrderEffects.start(p, s);
        say(p, s, vague);
        tell(p, o);
        if (r == Rule.VOLLEY || r == Rule.SHOVE) finish(p, o, s);            // done in one stroke: only the seal and the rule rest now
        return true;
    }

    private static void body(ServerPlayer p, Standing s) {
        s.amount = (s.themis && s.is(BodyShape.STRONG) ? OrderRules.THEMIS_STRONG : OrderRules.body(BodyShape.values()[s.shape], s.mastery)) * OrderConfig.bodyPower();
        if (s.is(BodyShape.STRONG)) buff(p, Attributes.ATTACK_DAMAGE, STRONG, s.amount);
        if (s.is(BodyShape.SWIFT)) buff(p, Attributes.MOVEMENT_SPEED, SWIFT, s.amount);
    }

    static void buff(LivingEntity e, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        var a = e.getAttribute(attribute);
        if (a == null) return;
        a.removeModifier(id);
        if (amount != 0) a.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /** The rule is spoken: everybody within 24 blocks reads it over the hotbar, and the effect starts. */
    private static void say(ServerPlayer p, Standing s, boolean vague) {
        Component name = s.target != null ? s.target.getDisplayName() : switch (s.rule) {
            case BODY, HAZARD, WEAPON, REBEL, SANCTUARY, REFUSE -> p.getDisplayName();
            case SLICK -> SkillMsg.t("neworder.name.ground", "Ground");
            case WORLD, GRAVITY -> SkillMsg.t("neworder.name.world", "World");
            case VOLLEY, CATCH -> SkillMsg.t("neworder.name.shot", "Shot");
            default -> SkillMsg.t("neworder.name.air", "Air");
        };
        Component spoken = s.rule == Rule.WORLD ? NewOrderSkill.shapeName(s.rule, s.shape) : Component.translatableWithFallback("anime_multiverse.skill.msg.neworder.spoken." + s.rule.id(), s.rule.spoken);
        Component line = SkillMsg.t("neworder.set", "%s. From now on: %s.", name, spoken).withStyle(ChatFormatting.GOLD);
        for (ServerPlayer near : SkillTargets.playersAround(p, p.position(), OrderRules.HEAR_BLOCKS)) SkillUtil.actionbar(near, line);
        if (s.rule == Rule.BIND && s.target instanceof ServerPlayer foe) SkillUtil.actionbar(foe, SkillMsg.t("neworder.bound", "If you move, you will be held.").withStyle(ChatFormatting.RED));
        if (vague) SkillUtil.actionbar(p, SkillMsg.t("neworder.vague", "It does not know which name is its own. The rule is weak.").withStyle(ChatFormatting.GRAY));
        SkillFx.sound(p.serverLevel(), p.position(), SoundEvents.ENCHANTMENT_TABLE_USE, 0.9F, 0.6F);
        Entity follow = s.target != null ? s.target : s.rule == Rule.CATCH ? s.shots.get(0) : s.field() || s.rule == Rule.SHOVE || s.rule == Rule.VOLLEY ? null : p;
        Vec3 at = follow == null ? s.at : follow.position();
        fx(p, follow, at, at.add(s.look), s.rule, OrderRules.FX_START, s.timed() ? (int) (s.end - s.start) : 60, s.radius > 0 ? s.radius : 1.1, s.fxKey);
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
        if (s.rule == Rule.BODY) { buff(p, Attributes.ATTACK_DAMAGE, STRONG, 0); buff(p, Attributes.MOVEMENT_SPEED, SWIFT, 0); }
        if (s.rule != Rule.SHOVE && s.rule != Rule.VOLLEY && (!s.timed() || now < s.end)) fx(p, null, s.at, s.at, s.rule, OrderRules.FX_END, 1, 0.1, s.fxKey);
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
            out[i] = s == null ? new OrderNet.Seal(-1, 0, 0, (int) Math.max(0, o.rest[i] - now)) : new OrderNet.Seal(s.rule.ordinal(), s.timed() ? (int) Math.max(0, s.end - now) : 0, (int) (s.end - s.start), 0);
        }
        OrderNet.toClient(p, new OrderNet.Seals(out));
    }

    /** The wheel asks: put this rule on the owner's skill keys, or drop it. */
    public static void pick(ServerPlayer p, int mode, boolean drop) {
        long now = p.level().getGameTime(), last = p.getPersistentData().getLong(PICKED);
        if (!p.isAlive() || now - last >= 0 && now - last < 4 || mode < 0 || mode >= Rule.values().length || !OrderConfig.enabled(p.level())) return;
        p.getPersistentData().putLong(PICKED, now);
        var all = SkillAPI.getSkillsFrom(p);
        ManasSkillInstance i = all.getSkill(NUSkills.THEMIS.getId()).or(() -> all.getSkill(NUSkills.NEW_ORDER.getId())).orElse(null);
        if (i == null || !(i.getSkill() instanceof NewOrderSkill skill)) return;
        Rule r = OrderRules.rule(mode);
        if (drop) { if (drop(p, r)) SkillUtil.actionbar(p, SkillMsg.t("neworder.dropped", "%s no longer stands.", r.title).withStyle(ChatFormatting.GRAY)); return; }
        if (!OrderRules.open(r, skill.themis(), NUSkill.masteryFrac(i))) { no(p, SkillMsg.t("neworder.locked", "You cannot speak this rule yet.")); return; }
        var ability = TensuraStorages.getAbilityFrom(p);
        if (ability == null) return;
        var keys = ability.getAbilitySlots();
        int put = 0;
        for (int k = 0; k < keys.size(); k++) if (keys.get(k) != null && !keys.get(k).isEmpty() && keys.get(k).getSkill() == skill) { ability.setAbilitySlot(k, skill, mode); put++; }
        if (put == 0) { no(p, SkillMsg.t("neworder.no_key", "Put %s on an ability key first.", skill.getName())); return; }
        ability.markDirty();
        SkillUtil.actionbar(p, skill.getModeName(i, mode).copy().withStyle(ChatFormatting.GOLD));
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
    static boolean no(ServerPlayer p, Component why) { SkillUtil.fail(p, why); return false; }

    static long seconds(long ticks) { return Math.max(1, (ticks + 19) / 20); }

    /** One packet per effect (for a rule that aims, {@code to} is a point it looks at); rule, phase and the effect's key travel in the seed, so the client can end the right one. */
    static void fx(ServerPlayer p, Entity follow, Vec3 at, Vec3 to, Rule r, int phase, int ticks, double size, long key) {
        ServerLevel level = p.serverLevel();
        VfxSpawn.send(level, new VfxPayload(VfxShape.NEW_ORDER.ordinal(), at, to, OrderRules.colour(r), ticks, (float) size, follow == null ? -1 : follow.getId(), OrderRules.fxSeed(key, r, phase)));
    }
}
