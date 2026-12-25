package com.newuniverse.nusmp.skill;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.skill.rules.SummonRules.Card;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.rules.SummonerFightRules;
import com.newuniverse.nusmp.skill.rules.SummonerPowerRules;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/**
 * Why: the pack's power numbers ({@link SummonerPowerRules}, 6.75.0) were not connected to the creatures: a follower hit like a plain mob and never grew with its owner's EP. This class is the one
 * place where they are connected (rule 9: the server decides, nothing here touches the client). When a follower is made, {@link #stamp} writes into its own persistent data the rank it fights with, the
 * owner's tier, fight mastery and class, and sets its health from the owner's EP (the attribute stays under Minecraft's limit, the rest becomes damage reduction, at most 80 %). When it hits,
 * {@link #hit} takes the raw number of its rank and command, runs it through {@code BalanceLaw.damage} with the God class for the Ultimate, applies the swarm share (the first six followers on one target in full, the
 * rest at 35 %), never goes below what the creature did before, and for a player target keeps the whole army under 40 % of max health a second. The damage source has the follower as direct source and the owner as
 * the one who caused it, so kills and drops count for the owner. All of it sits behind the SERVER setting summonerRealFighters (false = the old plain hit); a creature made before the setting was on keeps its old hit.
 * Cost (rule 11): a hit is one BalanceLaw call, one map lookup and one hurt; no scan, no packet of its own; the swarm table is bounded ({@link SummonerFightRules.Swarm#MAX_ENTRIES}).
 */
public final class SummonerPower {
    private SummonerPower() {}

    /** Persistent-data keys on a follower (all optional: a follower without {@link #K_RANK} fights the old way). */
    public static final String K_RANK = "nusmp_sp_rank", K_TIER = "nusmp_sp_tier", K_MASTERY = "nusmp_sp_mastery", K_CLASS = "nusmp_sp_class", K_REDUCE = "nusmp_sp_reduce", K_GUEST = "nusmp_sp_guest", K_STEP = "nusmp_sp_step", K_SPIRIT = "nusmp_spirit";

    private static final SummonerFightRules.Swarm SWARM = new SummonerFightRules.Swarm();

    /** Called when the server stops, so a new world starts clean. */
    public static void clear() { SWARM.clear(); SummonerWards.clear(); SummonerArts.clear(); }

    /** True for a follower a cast called (it fights, but does not take a card slot). */
    public static boolean isGuest(Mob m) { return m.getPersistentData().getBoolean(K_GUEST); }

    /**
     * Writes the fight numbers into a follower that is about to be added: its rank, the owner's tier, fight mastery and class, and its health. Does nothing with the setting off or without a
     * Summoner skill (then the follower keeps its old numbers).
     */
    static void stamp(ServerPlayer owner, Mob mob, SummonSpecies species, Tier tier, int synthesisRank) {
        if (!NUConfig.summonerRealFighters() || species == null) return;
        try {
            ManasSkillInstance inst = SummonerSkill.holder(owner);
            if (inst == null) return;
            double mf = NUSkill.masteryFrac(inst);
            UltimateClass cls = inst.getSkill() instanceof NUSkill s ? s.ultimateClass() : null;
            boolean growth = SummonerPowerRules.godStep(tier, mf) >= 4;
            int rank = SummonerFightRules.fightRank(SummonerFightRules.speciesRank(species) + Math.max(0, Math.min(3, synthesisRank)), tier, mf, growth);   // each Synthesis lifts the card one rank
            var data = mob.getPersistentData();
            data.putInt(K_RANK, rank);
            data.putInt(K_TIER, tier.ordinal());
            data.putInt(K_STEP, SummonerPowerRules.godStep(tier, mf));
            data.putDouble(K_MASTERY, SummonerPowerRules.fightMastery(tier, mf));
            data.putInt(K_CLASS, tier.ultimate() && cls != null ? cls.ordinal() : -1);
            AttributeInstance hp = mob.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) {
                double scale = BalanceLaw.epScale(owner, tier.ultimate() ? cls : null);
                SummonerFightRules.HealthPlan plan = SummonerFightRules.healthPlan(rank, 0, scale, hp.getBaseValue());
                hp.setBaseValue(Math.min(SummonerPowerRules.HP_ATTRIBUTE_CAP, plan.attribute() * hellPower(owner)));   // Hell Mode: the strength of the followers goes into their health too
                mob.setHealth(mob.getMaxHealth());
                if (plan.reduction() > 0) data.putDouble(K_REDUCE, plan.reduction());
            }
        } catch (RuntimeException ignored) {
            // an owner whose numbers cannot be read keeps the old creature
        }
    }

    /** What a follower's blow does to {@code target}: the damage in HP, or a negative number when this follower has no fight numbers (use the old hit). */
    public static float hitValue(Mob follower, ServerPlayer owner, LivingEntity target, double todaysHit, double abilityMult) {
        var data = follower.getPersistentData();
        if (!NUConfig.summonerRealFighters() || !data.contains(K_RANK)) return -1f;
        int rank = data.getInt(K_RANK), clsIdx = data.getInt(K_CLASS);
        UltimateClass cls = clsIdx >= 0 && clsIdx < UltimateClass.values().length ? UltimateClass.values()[clsIdx] : null;
        Tier tier = Tier.values()[Math.max(0, Math.min(Tier.values().length - 1, data.getInt(K_TIER)))];
        abilityMult *= hellPower(owner) * SummonerPassives.damageFactor(owner, follower) * SummonerMoveRunner.powerFactor(follower);   // Marching Order and the stars of Veteran Cards (read from the once-a-second cache)
        if (SummonerArts.inTerritory(owner, follower)) abilityMult *= com.newuniverse.nusmp.skill.rules.SummonerArtRules.TERRITORY_DAMAGE;   // King's Territory: +30 % for followers inside
        double raw = SummonerPowerRules.rawHit(tier, rank, Summons.commandOf(follower), abilityMult, NUConfig.summonerArmyPower());
        float scaled = BalanceLaw.damage(owner, target, (float) raw, data.getDouble(K_MASTERY), cls);   // K_CLASS is only written for an Ultimate tier, so a Unique's follower reads the plain law
        long now = follower.level().getGameTime();
        double share = SWARM.share(target.getUUID(), now, tier);
        double fin = SummonerPowerRules.finalHit(scaled, todaysHit, share);
        int step = NUConfig.summonerGodSteps() && data.contains(K_STEP) ? data.getInt(K_STEP) : -1;
        if (step >= 0 && !(target instanceof Player)) fin = godStepHit(follower, owner, target, fin, step, now);   // 6.76.0: the God steps (never against players)
        if (target instanceof Player p) {
            fin = SWARM.take(p.getUUID(), now, fin, p.getMaxHealth() * SummonerFightRules.PLAYER_SHARE_PER_SECOND);
            fin = BalanceLaw.cap(p, (float) fin);   // last, so "never weaker than today" cannot get around the limit on players
        }
        return (float) Math.max(0.0, fin);
    }

    /** The owner of a follower when they are online, else null. */
    static ServerPlayer ownerOf(Mob m) {
        var d = m.getPersistentData();
        return d.hasUUID(SummonerSkill.OWNER_KEY) && m.level().getServer() != null ? m.level().getServer().getPlayerList().getPlayer(d.getUUID(SummonerSkill.OWNER_KEY)) : null;
    }

    /** A special move's blow: {@code mult} times the creature's hit, through the same power path as its normal blow. False when it did no damage or the creature has no fight numbers. */
    static boolean special(Mob follower, ServerPlayer owner, LivingEntity target, double mult) {
        float amount = hitValue(follower, owner, target, follower.getAttributeValue(Attributes.ATTACK_DAMAGE) * mult, mult);
        return amount >= 0f && strike(follower, owner, target, amount);
    }

    /** Mira's Reflect: while it lasts, 50 % of each of the next five hits goes back to whoever struck. Returns nothing; the blow itself is not changed. */
    public static void reflectBack(Mob m, DamageSource source, float amount) {
        var d = m.getPersistentData();
        long now = m.level().getGameTime();
        boolean full = d.getLong(SummonerSpecialRunner.K_REFLECT_FULL) > now;            // Mira's Total Reflect: everything goes back for a while
        int left = d.getInt(SummonerSpecialRunner.K_REFLECT);
        if (!full && (left <= 0 || now > d.getLong(SummonerSpecialRunner.K_REFLECT_UNTIL))) return;
        ServerPlayer owner = ownerOf(m);
        if (owner == null || !(source.getEntity() instanceof LivingEntity attacker) || attacker == owner || attacker == m || !SkillTargets.isFoe(owner, attacker)) return;
        float back;
        if (full) {
            back = com.newuniverse.nusmp.skill.rules.SummonerSpecials.reflected(amount, 1.0);
            if (attacker instanceof Player) back = com.newuniverse.nusmp.skill.rules.SummonerSpecials.reflectedAgainstPlayer(back, attacker.getMaxHealth());
        } else {
            d.putInt(SummonerSpecialRunner.K_REFLECT, left - 1);
            back = com.newuniverse.nusmp.skill.rules.SummonerSpecials.reflected(amount, 0.5);
        }
        if (back > 0f) strike(m, owner, attacker, back);
    }

    /**
     * Rocanel's Absorption: half of every magic, projectile or explosion blow it takes goes into a store (never more than 15 of its own hits) instead of hurting it. Returns what is left of the blow.
     * The store is fired by its awakened move. (The pack's "10 % chance to reset its limit" is read as: one soak in ten does not use up room in the store.)
     */
    public static float soak(Mob m, DamageSource src, float amount) {
        var d = m.getPersistentData();
        if (!(m instanceof com.newuniverse.nusmp.skill.summon.SummonBeast b) || b.species() != com.newuniverse.nusmp.skill.rules.SummonSpecies.ROCANEL || !d.contains(K_RANK) || !NUConfig.summonerSpecials() || !(amount > 0f)) return amount;
        if (!(src.is(net.minecraft.world.damagesource.DamageTypes.MAGIC) || src.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC) || src.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) || src.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION))) return amount;
        double limit = m.getAttributeValue(Attributes.ATTACK_DAMAGE) * com.newuniverse.nusmp.skill.rules.SummonerSpecials.STORE_LIMIT_MULT;
        double[] r = com.newuniverse.nusmp.skill.rules.SummonerSpecials.soak(amount, d.getDouble(SummonerSpecialRunner.K_STORE), limit);
        boolean free = m.getRandom().nextDouble() < com.newuniverse.nusmp.skill.rules.SummonerSpecials.SOAK_RESET_CHANCE;   // "10 % chance to reset its limit": this soak does not use up the store's room
        d.putDouble(SummonerSpecialRunner.K_STORE, free ? d.getDouble(SummonerSpecialRunner.K_STORE) + 0.0 : r[1]);
        return (float) Math.max(0.0, amount - r[0]);
    }

    /** Hayate's Instant Kill on a weak, non-boss, non-player foe: a blow that is surely deadly, still dealt as the follower's own (kill credit goes to the owner). */
    static boolean finish(Mob follower, ServerPlayer owner, LivingEntity target) {
        com.newuniverse.nusmp.quests.NusmpEvents.fire(owner, "summoner.verdict");   // advancements
        return strike(follower, owner, target, target.getHealth() * 10.0f + 10.0f);
    }

    static double epOf(LivingEntity e) { return ep(e); }

    /** Hell Mode's power factor of the owner (0.70 to 1.25 and more), worked out once a second and kept in the player's data; 1 when Hell Mode is off. */
    static double hellPower(ServerPlayer owner) {
        double h = owner.getPersistentData().getDouble("nusmp_hell_power");
        return h > 0 && NUConfig.summonerHellMode() ? h : 1.0;
    }

    private static double ep(LivingEntity e) {
        try { return EnergyHelper.getMaxEP(e); } catch (RuntimeException | LinkageError ex) { return 0.0; }
    }

    /**
     * The God steps of the Ultimate on one hit (docs: pack file 3): the hit ignores a share of armour and Resistance (20 % per step up to all of it), Crushing Presence takes a share of max health once a second
     * for the whole army, Divine Verdict ends a weaker, beaten foe. Never against a boss for the last two, never against a player at all.
     */
    private static double godStepHit(Mob follower, ServerPlayer owner, LivingEntity target, double fin, int step, long now) {
        double hit = fin;
        double armor = SummonerFightRules.armorFactor(fin, target.getArmorValue(), target.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        var res = target.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
        double left = armor * SummonerFightRules.resistFactor(res == null ? -1 : res.getAmplifier());
        hit *= SummonerFightRules.pierceScale(left, SummonerPowerRules.pierce(step));
        boolean boss = BalanceLaw.isBoss(target);
        double ownerEp = ep(owner), targetEp = ep(target);
        double frac = SummonerPowerRules.shred(step, ownerEp, targetEp, boss, false);
        if (frac > 0.0 && SWARM.claimShred(target.getUUID(), now)) hit += frac * target.getMaxHealth();
        double share = target.getMaxHealth() > 0 ? target.getHealth() / target.getMaxHealth() : 1.0;
        if (SummonerPowerRules.verdict(step, ownerEp, targetEp, share, boss, false)) hit = Math.max(hit, target.getHealth() * 10.0 + 10.0);
        return hit;
    }

    // ---------------------------------------------------------------- Spirit Power (the bar of the God arts)
    /** Spirit Power of a player now (0 for a player without the Ultimate). Saved with the player. */
    public static int spirit(ServerPlayer p) { return Math.max(0, p.getPersistentData().getInt(K_SPIRIT)); }

    /** The God step of a player (-1 without the Ultimate). */
    static int stepOf(ServerPlayer p) {
        try {
            ManasSkillInstance inst = SummonerSkill.holder(p);
            if (inst == null || !(inst.getSkill() instanceof NUSkill n)) return -1;
            return SummonerPowerRules.godStep(n.tier(inst, p), NUSkill.masteryFrac(inst));
        } catch (RuntimeException e) { return -1; }
    }

    /** Takes {@code cost} from the bar (never below 0). */
    static void spend(ServerPlayer p, int cost) { p.getPersistentData().putInt(K_SPIRIT, Math.max(0, spirit(p) - Math.max(0, cost))); }

    /** Adds to the bar, never above the bar's size for the player's step. Returns the new value. */
    static int addSpirit(ServerPlayer p, int gain, int step) {
        int max = SummonerPowerRules.spiritMax(step), now = Math.min(max, spirit(p) + Math.max(0, gain));
        p.getPersistentData().putInt(K_SPIRIT, now);
        return now;
    }

    /** A death: when a follower of an Ultimate owner dealt the last blow, the owner's Spirit Power grows (60 for a foe of their own strength, much less for weak ones, 500 for a boss). */
    public static void onKill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (!NUConfig.summonerGodSteps() || !NUConfig.summonerRealFighters() || event.getEntity().level().isClientSide) return;
        if (!(event.getSource().getDirectEntity() instanceof Mob m) || !m.getPersistentData().contains(K_RANK)) return;
        ServerPlayer owner = ownerOf(m);
        if (owner == null || event.getEntity() == owner) return;
        SummonerHell.onKill(owner, event.getEntity());   // Hell Mode points (a follower's kill)
        SummonerPassives.onKill(owner, m);
        SummonerMoveRunner.onKill(owner, m);
        int step = stepOf(owner);
        if (step < 0) return;
        LivingEntity dead = event.getEntity();
        int gain = SummonerPowerRules.spiritGain(ep(owner), ep(dead), BalanceLaw.isBoss(dead));
        if (gain <= 0) return;
        int before = spirit(owner), now = addSpirit(owner, gain, step);
        if (now != before && owner.tickCount - owner.getPersistentData().getInt("nusmp_spirit_msg") >= 20) {
            owner.getPersistentData().putInt("nusmp_spirit_msg", owner.tickCount);
            owner.displayClientMessage(Component.literal("Spirit Power " + now + " / " + SummonerPowerRules.spiritMax(step)), true);
        }
    }

    private static boolean striking;

    /** True while the mod itself is hitting for a follower (so the Tensura-damage conversion leaves the blow alone). */
    public static boolean isStriking() { return striking; }

    /** Hits {@code target} for a follower: the follower is the direct source, its owner the one who caused it. True when the target took damage. */
    public static boolean strike(Mob follower, ServerPlayer owner, LivingEntity target, float amount) {
        var types = follower.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        DamageSource src = new DamageSource(types.getHolderOrThrow(DamageTypes.MOB_ATTACK), follower, owner);
        boolean hit;
        striking = true;
        try { hit = target.hurt(src, amount); } finally { striking = false; }
        if (hit) follower.setLastHurtMob(target);
        return hit;
    }

    // ---------------------------------------------------------------- admin (rule 21 / 23)
    /** {@code /multiverse summoner guest <species>} (permission 2): a fighting follower of the species, as a cast would call it. */
    private static int adminGuest(CommandSourceStack src, String id) {
        if (!(src.getEntity() instanceof ServerPlayer p)) { src.sendFailure(Component.literal("Players only.")); return 0; }
        SummonSpecies s = SummonSpecies.byId(id == null ? "" : id.toLowerCase(Locale.ROOT));
        if (s == null) { src.sendFailure(Component.literal("Unknown follower: " + id)); return 0; }
        ManasSkillInstance inst = SummonerSkill.holder(p);
        Tier tier = inst != null && inst.getSkill() instanceof NUSkill n ? n.tier(inst, p) : Tier.BASE;
        Summons.guest(p, s, tier);
        src.sendSuccess(() -> Component.literal("Called " + s.id + " as a fighting follower (tier " + tier + ")."), true);
        return 1;
    }

    /** {@code /multiverse summoner power} (permission 2): shows what a follower of each rank would hit for against a 100 HP zombie-like target. */
    private static int adminPower(CommandSourceStack src) {
        if (!(src.getEntity() instanceof ServerPlayer p)) { src.sendFailure(Component.literal("Players only.")); return 0; }
        ManasSkillInstance inst = SummonerSkill.holder(p);
        if (inst == null) { src.sendFailure(Component.literal("You do not hold the Summoner.")); return 0; }
        Tier tier = inst.getSkill() instanceof NUSkill n ? n.tier(inst, p) : Tier.BASE;
        double mf = NUSkill.masteryFrac(inst);
        int step = SummonerPowerRules.godStep(tier, mf);
        int top = SummonerPowerRules.topRank(tier, mf);
        double fm = SummonerPowerRules.fightMastery(tier, mf);
        String msg = "Summoner power: tier " + tier + ", top rank " + "HGFEDCBAS".charAt(Math.max(0, Math.min(8, top))) + ", God step " + step + ", fight mastery " + String.format(Locale.ROOT, "%.2f", fm)
                + ", armyPower " + NUConfig.summonerArmyPower() + ", realFighters " + NUConfig.summonerRealFighters() + ", active " + Summons.owned(p).size() + "/" + NUConfig.summonerMaxActive();
        src.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** The admin branch of {@code /multiverse summoner ...} (added next to the card menu command: the two merge under the same literal). */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("summoner")
                .then(Commands.literal("guest").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("species", StringArgumentType.word())
                                .suggests((c, b) -> { for (SummonSpecies s : SummonSpecies.values()) b.suggest(s.id); return b.buildFuture(); })
                                .executes(c -> adminGuest(c.getSource(), StringArgumentType.getString(c, "species")))))
                .then(Commands.literal("ready").requires(s -> s.hasPermission(2)).executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    int n = SummonerSpecialRunner.resetCooldowns(p);
                    c.getSource().sendSuccess(() -> Component.literal("Special moves ready again on " + n + " follower(s)."), true);
                    return n;
                }))
                .then(Commands.literal("spirit").requires(s -> s.hasPermission(2))
                        .executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            int step = stepOf(p);
                            c.getSource().sendSuccess(() -> Component.literal("Spirit Power " + spirit(p) + " / " + SummonerPowerRules.spiritMax(step) + " (God step " + step + ")"), false);
                            return 1;
                        })
                        .then(Commands.literal("set").then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 5000)).executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            p.getPersistentData().putInt(K_SPIRIT, Math.min(SummonerPowerRules.spiritMax(Math.max(0, stepOf(p))), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "amount")));
                            c.getSource().sendSuccess(() -> Component.literal("Spirit Power is now " + spirit(p)), true);
                            return 1;
                        }))))
                .then(Commands.literal("blessings").executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    SummonerBlessings.refresh(p);
                    c.getSource().sendSuccess(() -> SummonerBlessings.describe(p), false);
                    return 1;
                }))
                .then(Commands.literal("awaken").requires(s -> s.hasPermission(2)).executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    int n = SummonerSpecialRunner.awakenAll(p, 4, 24);
                    c.getSource().sendSuccess(() -> Component.literal("Awakened moves queued on " + n + " follower(s)."), true);
                    return n;
                }))
                .then(Commands.literal("nest").executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    c.getSource().sendSuccess(() -> Component.literal("You have " + SummonerNests.count(p) + " nest(s) (Tsubame builds them). Use: nest go <number>"), false);
                    return 1;
                }).then(Commands.literal("go").then(Commands.argument("number", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 10)).executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    Component m = SummonerNests.go(p, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "number"));
                    p.displayClientMessage(m, false);
                    return 1;
                }))))
                .then(Commands.literal("book").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("give").then(Commands.argument("card", StringArgumentType.word()).then(Commands.argument("count", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 90)).executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            int ok = GrimoireServer.adminGive(p, StringArgumentType.getString(c, "card"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "count"));
                            if (ok == 0) c.getSource().sendFailure(Component.literal("Unknown card."));
                            else c.getSource().sendSuccess(() -> Component.literal("Cards added to your book."), true);
                            return ok;
                        }))))
                        .then(Commands.literal("clear").executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            GrimoireServer.adminClear(p);
                            c.getSource().sendSuccess(() -> Component.literal("Your book is empty."), true);
                            return 1;
                        })))
                .then(Commands.literal("grimoire").executes(c -> {
                    if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                    GrimoireServer.open(p);
                    return 1;
                }))
                .then(Commands.literal("hell").requires(s -> s.hasPermission(2))
                        .executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            var inst = SummonerSkill.holder(p);
                            if (inst == null) { c.getSource().sendFailure(Component.literal("You do not hold the Summoner.")); return 0; }
                            var st = com.newuniverse.nusmp.skill.summon.hell.HellMode.state(p, inst);
                            c.getSource().sendSuccess(() -> Component.literal("Hell Mode level " + st.level() + ", growth " + (int) Math.round(com.newuniverse.nusmp.skill.summon.hell.HellRules.growth(st.level()) * 100) + " %, followers " + (int) Math.round(com.newuniverse.nusmp.skill.summon.hell.HellRules.power(st.level()) * 100) + " %"), false);
                            return 1;
                        })
                        .then(Commands.literal("set").then(Commands.argument("level", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 5000)).executes(c -> {
                            if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
                            com.newuniverse.nusmp.skill.summon.hell.HellMode.setLevel(p, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "level"));
                            c.getSource().sendSuccess(() -> Component.literal("Hell Mode level set."), true);
                            return 1;
                        }))))
                .then(Commands.literal("power").requires(s -> s.hasPermission(2)).executes(c -> adminPower(c.getSource())));
    }

    /** The card a species counts as for the stat reflection and the card cap (spirits count as Wraith, the rest as Beast; no guest is a Stone). */
    static Card cardOf(SummonSpecies s) {
        return switch (s) {
            case ELLIE, OKIYOSAN -> Card.WRAITH;
            case ROCANEL, MIRA -> Card.STONE;
            default -> Card.BEAST;
        };
    }
}
