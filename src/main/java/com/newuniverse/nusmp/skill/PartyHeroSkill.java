package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.PartyTable.Def;
import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;
import com.newuniverse.nusmp.skill.rules.PartyWeapons;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Allen's party (pack file 6): one class for every hero's skills; what a skill does is the data in {@link PartyTable} (one move per mode). The party system works only with Hell Mode on for now (owner):
 * every press asks the server setting summonerHellMode first. Every hit goes through {@link SkillDamage} (so BalanceLaw and the Ultimate class caps apply), a move hits at most {@link #FOE_CAP} foes
 * and {@link PartyTable#MAX_HITS} times each, and every move has a cooldown of at least {@link PartyTable#MIN_COOLDOWN} s. State per player lives in the player's own data, nothing ticks.
 * Cost: one cast = at most 16 x 6 hits and one small foe query; nothing between casts.
 */
public class PartyHeroSkill extends NUSkill {
    static final int FOE_CAP = 16;
    static final String K_BUFF_UNTIL = "nusmp_party_buff_until", K_BUFF_MUL = "nusmp_party_buff_mul", K_WEAK_UNTIL = "nusmp_party_weak_until", K_MIGHT = "nusmp_party_might", K_KARMA = "nusmp_party_karma", K_PARRY = "nusmp_party_parry", K_PARRY_MUL = "nusmp_party_parry_mul", K_PRAYER = "nusmp_party_prayer";

    protected final Def def;

    public PartyHeroSkill(Def def) {
        super(def.tier() == 0 ? SkillType.EXTRA : def.tier() == 1 ? SkillType.UNIQUE : SkillType.ULTIMATE, SkillText.of(def.id(), def.name(), def.desc()), def.tier() == 2);
        this.def = def;
    }

    @Override public UltimateClass ultimateClass() { return def.cls() == null ? null : UltimateClass.valueOf(def.cls()); }
    @Override public int getModes(ManasSkillInstance instance) { return ms().length; }
    /** Without this ManasCore leaves the wheel on the first move, so a player only ever saw one. */
    @Override public int nextMode(LivingEntity entity, ManasSkillInstance instance, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), getModes(instance)); }
    @Override public String getModeId(ManasSkillInstance instance, int mode) { return "party." + def.id() + "." + move(mode).id(); }
    @Override public Component getModeName(ManasSkillInstance instance, int mode) { return SkillMsg.mode("party." + def.id() + "." + move(mode).id(), move(mode).name()); }

    /** The move list: the reworked one, or the old one when the server setting partyRework is off. */
    protected Move[] ms() { return NUConfig.partyRework() ? def.moves() : def.oldMoves(); }

    private Move move(int mode) { return ms()[Math.floorMod(mode, ms().length)]; }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!NUConfig.summonerHellMode()) { SkillUtil.fail(p, SkillMsg.t("party.off", "Party skills work only while Hell Mode is on.")); return; }
        Move mv = move(mode);
        int m = Math.floorMod(mode, ms().length);
        if (instance.onCoolDown(m)) { SkillUtil.fail(p, SkillMsg.t("party.cooldown", "Still recovering.")); return; }
        PartyWeapons.Weapon need = NUConfig.partyWeapons() ? PartyWeapons.needed(def.hero(), mv.id()) : null;
        if (need != null && !holds(p.getMainHandItem(), need) && !holds(p.getOffhandItem(), need)) { SkillUtil.fail(p, SkillMsg.t("party.weapon", "%s needs %s in your hand.", mv.name(), need.say)); return; }
        Component lock = locked(instance, p, mv);
        if (lock != null) { SkillUtil.fail(p, lock); return; }
        if (!payFor(instance, p, m)) return;
        // measured before the hit: a foe this cast kills can no longer be looked up, and its meteor would land far behind it
        Vec3 spot = mv.num("target", 0) > 0 || mv.kind() == Kind.STRIKE ? PartyFx.strikePoint(p, mv.num("target", mv.range())) : p.position();
        Boolean own = custom(instance, p, mv);
        if (!(own != null ? own : run(this, instance, p, mv))) { SkillUtil.fail(p, SkillMsg.t("party.nothing", "Nothing to use it on.")); return; }
        cooldown(instance, m, Math.max(PartyTable.MIN_COOLDOWN, mv.cooldown()) * 20);
        fx(p, mv, spot);
        PartySounds.play(p, def.hero(), mv.id());
        grow(instance, p, 0.5 + 0.5 * def.tier());
    }

    private static boolean holds(ItemStack s, PartyWeapons.Weapon w) {
        if (s.isEmpty()) return false;
        var i = s.getItem();
        boolean kind = switch (w) {
            case SWORD -> i instanceof SwordItem; case AXE -> i instanceof AxeItem; case BOW -> i instanceof BowItem || i instanceof CrossbowItem;
            case SPEAR -> i instanceof TridentItem; case STAFF -> false;
        };
        return kind || PartyWeapons.named(w, BuiltInRegistries.ITEM.getKey(i).getPath());
    }

    // ------------------------------------------------------------------------------------------------------- hooks for a hero with its own kit (KrenaSkill); the defaults are the shared behaviour
    /** A reason the move cannot be used yet (shown to the player), or null. */
    protected Component locked(ManasSkillInstance instance, ServerPlayer p, Move mv) { return null; }
    /** Pays the cast; false = not paid. */
    protected boolean payFor(ManasSkillInstance instance, ServerPlayer p, int mode) { return pay(instance, p, mode, 60.0 + 20.0 * def.tier()); }
    /** A move the shared code does not know: true/false = done/nothing happened, null = run the shared move. */
    protected Boolean custom(ManasSkillInstance instance, ServerPlayer p, Move mv) { return null; }
    /** The cast look; {@code spot} = where a move thrown at a place was aimed. */
    protected void fx(ServerPlayer p, Move mv, Vec3 spot) {
        if (NUConfig.partyMagic() && PartyFx.sendOwn(p, def.hero(), mv, spot)) return;
        SkillUtil.castVfx(p, 0xFF000000 | (def.hero().hashCode() & 0xFFFFFF) | 0x404040);
    }

    // ------------------------------------------------------------------------------------------------------- the passives (the skill's toggle in the Tensura menu, like the Veldanava skills)
    @Override public boolean canBeToggled(ManasSkillInstance instance, LivingEntity entity) { return def.passives().length > 0; }
    @Override public boolean canTick(ManasSkillInstance instance, LivingEntity entity) { return true; }

    @Override
    public void onToggleOn(ManasSkillInstance instance, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer p)) return;
        applyPassives(p, true);
        StringBuilder names = new StringBuilder();
        for (PartyTable.Passive q : def.passives()) names.append(names.length() == 0 ? "" : ", ").append(q.name());
        p.displayClientMessage(Component.literal(def.name() + " passives on: " + names).withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    public void onToggleOff(ManasSkillInstance instance, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer p)) return;
        applyPassives(p, false);
        p.displayClientMessage(Component.literal(def.name() + " passives off").withStyle(ChatFormatting.GRAY), true);
    }

    @Override
    public void onForgetSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onForgetSkill(instance, entity);
        if (entity instanceof ServerPlayer p) applyPassives(p, false);
    }

    /** Once a second while the skill is toggled on (and Hell Mode is on): the passives are refreshed, so the conditional ones (low health, in water) follow the player. Cost: at most 4 attribute checks and 4 effect refreshes per owner per second. */
    @Override
    public void onTick(ManasSkillInstance instance, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !p.isAlive()) return;
        applyPassives(p, instance.isToggled() && NUConfig.summonerHellMode());
    }

    private ResourceLocation modId(PartyTable.Passive q) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "party/" + def.id() + "/" + q.id()); }

    private static Holder<Attribute> attr(String key) {
        return switch (key) {
            case "attack_damage" -> Attributes.ATTACK_DAMAGE; case "movement_speed" -> Attributes.MOVEMENT_SPEED; case "max_health" -> Attributes.MAX_HEALTH; case "armor" -> Attributes.ARMOR;
            case "knockback_resistance" -> Attributes.KNOCKBACK_RESISTANCE; case "attack_speed" -> Attributes.ATTACK_SPEED; case "luck" -> Attributes.LUCK; default -> null;
        };
    }

    private static Holder<MobEffect> effect(String key) {
        return switch (key) {
            case "regeneration" -> MobEffects.REGENERATION; case "fire_resistance" -> MobEffects.FIRE_RESISTANCE; case "night_vision" -> MobEffects.NIGHT_VISION; case "water_breathing" -> MobEffects.WATER_BREATHING;
            case "jump_boost" -> MobEffects.JUMP; case "slow_falling" -> MobEffects.SLOW_FALLING; case "resistance" -> MobEffects.DAMAGE_RESISTANCE; default -> null;
        };
    }

    private static boolean condition(String cond, ServerPlayer p) {
        return switch (cond) { case "LOW_HP" -> p.getHealth() < p.getMaxHealth() * 0.35f; case "WATER" -> p.isInWaterOrBubble(); default -> true; };
    }

    /** Adds (on = true and the condition holds) or removes the skill's passives. Attribute modifiers are transient: they leave with the player's session and come back with the next tick. */
    private void applyPassives(ServerPlayer p, boolean on) {
        for (PartyTable.Passive q : def.passives()) {
            boolean active = on && condition(q.cond(), p);
            if (q.kind().equals("ATTR")) {
                Holder<Attribute> h = attr(q.key()); if (h == null) continue;
                AttributeInstance ai = p.getAttribute(h); if (ai == null) continue;
                ResourceLocation id = modId(q);
                if (active) {
                    boolean flat = q.key().equals("armor") || q.key().equals("knockback_resistance") || q.key().equals("luck");
                    AttributeModifier old = ai.getModifier(id);
                    if (old == null || old.amount() != q.amount()) ai.addOrUpdateTransientModifier(new AttributeModifier(id, q.amount(), flat ? AttributeModifier.Operation.ADD_VALUE : AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                } else if (ai.getModifier(id) != null) ai.removeModifier(id);
            } else if (active) {
                Holder<MobEffect> h = effect(q.key()); if (h == null) continue;
                p.addEffect(new MobEffectInstance(h, q.key().equals("night_vision") ? 260 : 60, (int) q.amount(), true, false, false));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------- the moves

    protected static boolean run(NUSkill skill, ManasSkillInstance inst, ServerPlayer p, Move mv) {
        CompoundTag d = p.getPersistentData();
        long now = p.level().getGameTime();
        double mastery = masteryFrac(inst);
        switch (mv.kind()) {
            case BUFF -> {
                int ticks = (int) (mv.num("dur", 10) * 20);
                List<ServerPlayer> who = mv.has("team") ? allies(p, 12) : List.of(p);
                for (ServerPlayer a : who) {
                    CompoundTag t = a.getPersistentData();
                    t.putLong(K_BUFF_UNTIL, now + ticks); t.putDouble(K_BUFF_MUL, mv.power());
                    t.putLong(K_WEAK_UNTIL, mv.has("weak") ? now + ticks + (long) (mv.num("weak", 5) * 20) : 0L);
                    if (mv.has("speed")) a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1, false, false));
                    if (mv.has("resist")) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 0, false, false));
                }
                return true;
            }
            case MIGHT -> {
                float cost = (float) mv.num("cost", 0);
                if (cost > 0) { float c = Math.min(p.getMaxHealth() * cost, p.getHealth() - 1.0f); if (c > 0) p.setHealth(p.getHealth() - c); }
                d.putDouble(K_MIGHT, mv.power());
                return true;
            }
            case PARRY -> {                       // Riposte: for a moment the next blow taken is turned back (see onHurt)
                d.putLong(K_PARRY, now + (long) (mv.num("dur", 1.5) * 20)); d.putDouble(K_PARRY_MUL, mv.power());
                return true;
            }
            case PRAYER -> {                      // Last Prayer: allies near you survive one deadly blow, back at half health
                for (ServerPlayer a : allies(p, mv.range())) a.getPersistentData().putLong(K_PRAYER, now + (long) (mv.num("dur", 60) * 20));
                int back = markFallen(p);             // and a true revive: allies who fell in the last 60 s within 24 blocks come back when they respawn
                if (back > 0) p.displayClientMessage(Component.literal("Last Prayer: " + back + " fallen ally" + (back > 1 ? "s" : "") + " will rise when they respawn."), true);
                return true;
            }
            case SHIELD -> {
                int ticks = (int) (mv.num("dur", 10) * 20);
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ticks, Math.max(0, (int) (mv.power() / 4.0) - 1), false, false));
                if (mv.has("resist")) p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 0, false, false));
                return true;
            }
            case HEAL, CLEANSE -> {
                List<ServerPlayer> who = new ArrayList<>(); who.add(p);
                if (mv.has("team") || mv.has("one")) {
                    ServerPlayer best = null; double bd = 1e9;
                    for (ServerPlayer a : allies(p, mv.range())) { if (a == p) continue; if (mv.has("team")) who.add(a); else if (a.distanceToSqr(p) < bd) { bd = a.distanceToSqr(p); best = a; } }
                    if (best != null) { who.clear(); who.add(best); }
                }
                for (ServerPlayer a : who) {
                    if (mv.kind() == Kind.HEAL) {
                        if (mv.has("regen")) a.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (mv.num("dur", 10) * 20), 2, false, false));
                        else a.heal((float) (a.getMaxHealth() * mv.power()));
                        if (mv.has("resist")) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, (int) (mv.num("dur", 10) * 20), 0, false, false));
                    } else {
                        List<Holder<MobEffect>> bad = new ArrayList<>();
                        for (MobEffectInstance e : a.getActiveEffects()) if (!e.getEffect().value().isBeneficial()) bad.add(e.getEffect());
                        for (Holder<MobEffect> h : bad) a.removeEffect(h);
                        if (mv.has("heal")) a.heal((float) (a.getMaxHealth() * mv.power()));
                    }
                }
                return true;
            }
            case MARK -> {
                List<LivingEntity> foes = SkillTargets.foes(p, p.position(), mv.range());
                if (foes.isEmpty()) return false;
                for (int i = 0; i < Math.min(FOE_CAP, foes.size()); i++) foes.get(i).addEffect(new MobEffectInstance(MobEffects.GLOWING, (int) (mv.num("glow", 10) * 20), 0, false, false));
                return true;
            }
            default -> { }
        }
        // the attacking kinds
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1.0F);
        List<LivingEntity> targets = new ArrayList<>();
        Vec3 center = p.position();
        switch (mv.kind()) {
            case STRIKE -> { LivingEntity t = SkillTargets.lookFoe(p, mv.range()); if (t != null) targets.add(t); }
            case AREA -> {
                if (mv.has("target")) { LivingEntity t = SkillTargets.lookFoe(p, mv.num("target", 30)); center = t != null ? t.position() : DMUtil.lookPoint(p, mv.num("target", 30)); }
                else if (mv.has("arc")) center = p.position().add(look.x * 2, 0, look.z * 2);
                targets = SkillTargets.foes(p, center, mv.range());
            }
            case LINE -> {
                double len = mv.range();
                for (LivingEntity e : SkillTargets.foes(p, eye.add(look.scale(len / 2)), len / 2 + 2)) {
                    Vec3 to = e.getBoundingBox().getCenter().subtract(eye); double along = to.dot(look);
                    if (along < 0 || along > len || to.subtract(look.scale(along)).length() > 1.8) continue;
                    targets.add(e);
                    if (targets.size() >= (mv.has("pierce5") ? 5 : FOE_CAP)) break;
                }
            }
            case DASH -> {
                Vec3 end = mv.has("back") ? backPoint(p, mv.range()) : dashPoint(p, p, mv.range());
                Vec3 dir = end.subtract(p.position());
                for (LivingEntity e : SkillTargets.foes(p, p.position().add(dir.scale(0.5)), dir.length() / 2 + 2)) {
                    Vec3 to = e.position().subtract(p.position()); double len = dir.length(); if (len < 0.01) break;
                    double along = to.dot(dir) / len; if (along < -1 || along > len + 1 || to.subtract(dir.scale(along / len)).length() > 2.2) continue;
                    targets.add(e);
                }
                p.teleportTo(end.x, end.y, end.z);
                if (targets.isEmpty()) return true;                                  // a plain dash is allowed
            }
            default -> { }
        }
        if (targets.isEmpty()) return false;
        double mul = 1.0;
        if (mv.has("karma")) { float lost = 1.0f - p.getHealth() / p.getMaxHealth(); mul = 1.0 + Math.min(1.5, lost * 2.5); }
        if (p.isInWater() && skill instanceof PartyHeroSkill ph && ph.def.hero().equals("igunomas")) mul *= 1.3;
        int hits = Math.min(PartyTable.MAX_HITS, Math.max(1, mv.hits()));
        int n = 0; boolean any = false;
        for (LivingEntity e : targets) {
            if (n++ >= FOE_CAP) break;
            double raw = mv.power() * mul * (mv.has("undead") ? (e.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD) ? 1.5 : 0.0) : 1.0)
                    * (mv.has("undeadx2") && e.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD) ? 2.0 : 1.0);
            if (mv.has("noboss") && e.getMaxHealth() > 400f) raw *= 0.5;
            for (int i = 0; i < hits; i++) if (raw > 0 && SkillDamage.hit(p, e, raw, mastery, SkillDamage.Kind.ATTACK, inst) > 0f) any = true;
            if (raw > 0 && now < d.getLong(DogoraSkill.K_DUAL) && SkillDamage.hit(p, e, raw * 0.5, mastery, SkillDamage.Kind.ATTACK, inst) > 0f) any = true;   // Dogora's second axe
            if (raw > 0 && now < d.getLong(DogoraSkill.K_KAGU)) e.igniteForSeconds(4);                                                                              // Kagutsuchi
            if (mv.has("chain") && raw > 0) {       // Arcane Chain: the bolt jumps to the nearest foes of the first one (at most 2 more, 6 blocks)
                int jumps = (int) mv.num("chain", 3) - 1;
                for (LivingEntity j : SkillTargets.foes(p, e.position(), 6.0)) { if (j == e || jumps-- <= 0) continue; if (SkillDamage.hit(p, j, raw * 0.7, mastery, SkillDamage.Kind.ATTACK, inst) > 0f) any = true; }
            }
            if (mv.num("ignite", 0) > 0) e.igniteForSeconds((float) mv.num("ignite", 0));
            int dur = (int) (mv.num("dur", 4) * 20);
            if (mv.has("slow")) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dur, 1));
            if (mv.has("weak")) e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, dur, 1));
            if (mv.has("poison")) e.addEffect(new MobEffectInstance(MobEffects.POISON, dur + 60, 0));
            if (mv.has("blind")) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
            if (mv.has("freeze")) { int t = e.getMaxHealth() > 200f ? 10 : 40; e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, t, 6)); any = true; }
            if (mv.has("knock")) { Vec3 away = e.position().subtract(p.position()).normalize().scale(1.2); e.push(away.x, 0.35, away.z); e.hurtMarked = true; }
            if (mv.has("lift")) { e.push(0, 0.7, 0); e.hurtMarked = true; }
            if (mv.has("pull")) { Vec3 to = p.position().subtract(e.position()).normalize().scale(1.1); e.push(to.x, 0.2, to.z); e.hurtMarked = true; }
            if (mv.has("breakshield")) { e.removeEffect(MobEffects.ABSORPTION); e.removeEffect(MobEffects.DAMAGE_RESISTANCE); }
            if (mv.has("teamboost")) any = true;
        }
        if (mv.has("selfheal")) p.heal((float) (p.getMaxHealth() * mv.num("selfheal", 0.1)));
        if (mv.has("teamboost")) for (ServerPlayer a : allies(p, 12)) a.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, (int) (mv.num("dur", 10) * 20), 0, false, false));
        return any || !targets.isEmpty();
    }

    // ---------------------------------------------------------------- Last Prayer: a real revive
    /** Where and when a player last fell (at most 64 entries, entries older than 90 s are dropped). Server thread only. */
    private record Fall(long tick, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, Vec3 at) {}
    private static final java.util.Map<java.util.UUID, Fall> FALLS = new java.util.HashMap<>(), RISE = new java.util.HashMap<>();

    public static void onPartyDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer d) || d.level().isClientSide) return;
        long now = d.server.overworld().getGameTime();
        FALLS.values().removeIf(f -> now - f.tick() > 1800); RISE.values().removeIf(f -> now - f.tick() > 1800);
        if (FALLS.size() < 64) FALLS.put(d.getUUID(), new Fall(now, d.level().dimension(), d.position()));
    }

    private static int markFallen(ServerPlayer caster) {
        long now = caster.server.overworld().getGameTime(); int n = 0;
        for (var en : new java.util.ArrayList<>(FALLS.entrySet())) {
            Fall f = en.getValue();
            if (now - f.tick() > 1200 || f.dim() != caster.level().dimension() || f.at().distanceToSqr(caster.position()) > 24 * 24 || en.getKey().equals(caster.getUUID())) continue;
            RISE.put(en.getKey(), new Fall(now, f.dim(), f.at())); FALLS.remove(en.getKey()); n++;
        }
        return n;
    }

    /** The prayed-for player respawns: back where they fell, at half health. */
    public static void onPartyRespawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide) return;
        Fall f = RISE.remove(p.getUUID());
        if (f == null || p.server.overworld().getGameTime() - f.tick() > 1800) return;
        var level = p.server.getLevel(f.dim());
        if (level == null) return;
        p.teleportTo(level, f.at().x, f.at().y, f.at().z, p.getYRot(), p.getXRot());
        p.setHealth(p.getMaxHealth() * 0.5f);
        p.displayClientMessage(Component.literal("A prayer brings you back.").withStyle(ChatFormatting.GOLD), true);
    }

    /** The end of a dash for {@code mover} (the caster, or what they ride) along the caster's look. */
    static Vec3 dashPoint(ServerPlayer p, net.minecraft.world.entity.Entity mover, double range) {
        Vec3 hit = DMUtil.lookPoint(p, range);
        return new Vec3(hit.x, com.newuniverse.nusmp.skill.rules.DashRules.footY(hit.y, p.getEyeY() - mover.getY(), mover.getY()), hit.z);
    }

    private static Vec3 backPoint(ServerPlayer p, double dist) {
        Vec3 look = p.getViewVector(1.0F); Vec3 flat = new Vec3(look.x, 0, look.z);
        return flat.lengthSqr() < 1.0e-4 ? p.position() : p.position().subtract(flat.normalize().scale(dist));
    }

    private static List<ServerPlayer> allies(ServerPlayer p, double r) {
        List<ServerPlayer> out = new ArrayList<>(); out.add(p);
        for (ServerPlayer o : p.serverLevel().players()) if (o != p && o.isAlive() && o.distanceToSqr(p) <= r * r && out.size() < 8) out.add(o);
        return out;
    }

    /** Every hit by a player who holds a party buff: the buff's multiplier while it lasts, 75 % after a Limit Break's weakness, and the stored Might once. */
    public static void onOutgoingDamage(LivingIncomingDamageEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || p.level().isClientSide) return;
        CompoundTag d = p.getPersistentData();
        if (!d.contains(K_BUFF_UNTIL) && !d.contains(K_MIGHT)) return;                    // the cheap exit
        long now = p.level().getGameTime();
        if (d.contains(K_MIGHT)) { double m = d.getDouble(K_MIGHT); d.remove(K_MIGHT); e.setAmount((float) (e.getAmount() * Math.max(1.0, m))); }
        if (now < d.getLong(K_BUFF_UNTIL)) e.setAmount((float) (e.getAmount() * Math.max(1.0, d.getDouble(K_BUFF_MUL))));
        else if (now < d.getLong(K_WEAK_UNTIL)) e.setAmount(e.getAmount() * 0.75f);
    }

    /** A blow on a player who holds Riposte (turned back x the move's power) or Last Prayer (one deadly blow is cancelled, the player is back at half health). Cost: two data reads per hit on a player. */
    public static void onHurt(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide) return;
        CompoundTag d = p.getPersistentData();
        if (!d.contains(K_PARRY) && !d.contains(K_PRAYER)) return;
        long now = p.level().getGameTime();
        if (now < d.getLong(K_PARRY) && e.getSource().getEntity() instanceof LivingEntity src && src != p) {
            float back = (float) (e.getAmount() * Math.max(1.0, d.getDouble(K_PARRY_MUL)));
            d.remove(K_PARRY); e.setCanceled(true); src.hurt(p.damageSources().playerAttack(p), back);
            return;
        }
        if (now < d.getLong(K_PRAYER) && e.getAmount() >= p.getHealth()) { d.remove(K_PRAYER); e.setCanceled(true); p.setHealth(p.getMaxHealth() * 0.5f); }
    }

    /** Admin: forget every buff. */
    public static void clear(ServerPlayer p) { for (String k : new String[]{K_BUFF_UNTIL, K_BUFF_MUL, K_WEAK_UNTIL, K_MIGHT, K_KARMA, K_PARRY, K_PRAYER}) p.getPersistentData().remove(k); }
}
