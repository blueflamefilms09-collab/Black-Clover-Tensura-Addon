package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.SummonerBlessingRules;
import com.newuniverse.nusmp.skill.rules.SummonerBlessingRules.Stat;
import com.newuniverse.nusmp.skill.rules.SummonerPowerRules;
import com.newuniverse.nusmp.skill.rules.SummonerRules;
import com.newuniverse.nusmp.skill.rules.SummonerRules.Family;
import com.newuniverse.nusmp.skill.rules.Tier;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Why: the heart of Allen's skill is that every card he holds makes HIM stronger (pack files 2 and 3). This class gives the Summoner player that blessing as attribute modifiers: health, attack, armour, speed,
 * max magicules and magicule regeneration, each close to its top value ({@link SummonerBlessingRules}). There is no card book in the mod yet (it comes with the grimoire screen), so for now the cards held are
 * one card per card type the player has opened (the type's first rank); with Growth (the mastered Ultimate) the points double. When the book exists only {@link #cardsHeld} changes.
 * It is refreshed once every five seconds per player from the player tick, uses transient modifiers (nothing is saved, nothing to clean up on logout) and removes them at once when the setting is off or the
 * skill is gone. SERVER setting summonerCardBlessings (true). Cost (rule 11): six attribute reads and at most six modifier writes per player every 100 ticks; no packets of its own.
 */
public final class SummonerBlessings {
    private SummonerBlessings() {}

    private static ResourceLocation id(String n) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "summoner_blessing_" + n); }

    private static final ResourceLocation[] IDS = {id("health"), id("attack"), id("armour"), id("speed"), id("max_magicule"), id("magicule_regen"), id("luck")};

    private static Holder<Attribute> attribute(Stat s) {
        return switch (s) {
            case HEALTH -> Attributes.MAX_HEALTH;
            case ATTACK -> Attributes.ATTACK_DAMAGE;
            case ARMOUR -> Attributes.ARMOR;
            case SPEED -> Attributes.MOVEMENT_SPEED;
            case MAX_MAGICULE -> TensuraAttributes.MAX_MAGICULE;
            case MAGICULE_REGEN -> TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER;
            case LUCK -> Attributes.LUCK;
        };
    }

    private static AttributeModifier.Operation operation(Stat s) {
        return switch (s) {
            case ARMOUR, LUCK -> AttributeModifier.Operation.ADD_VALUE;
            case HEALTH, ATTACK, SPEED -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            default -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        };
    }

    /** The rank index of the card held for each type (-1 = none): one per opened type, the type's first rank (the Angel only for the Ultimate). */
    static int[] cardsHeld(ManasSkillInstance inst, boolean ultimate) {
        int level = SummonerRules.summoningLevel(NUSkill.masteryFrac(inst));
        int[] ranks = new int[Family.values().length];
        for (Family f : Family.values()) ranks[f.ordinal()] = (ultimate || f.level <= level) && (ultimate || f != Family.ANGEL) ? f.firstRank() : -1;
        return ranks;
    }

    /** The blessing of each stat now for this player (indexed by {@link Stat#ordinal()}); all zero without the skill or with the setting off. */
    public static double[] current(ServerPlayer p) {
        double[] out = new double[Stat.values().length];
        if (!NUConfig.summonerCardBlessings() || !com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.on(SummonerPassives.offMask(p), com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.P.OPEN_BOOK)) return out;   // Open Book: the passive that gives the blessings
        ManasSkillInstance inst = SummonerSkill.holder(p);
        if (inst == null || !(inst.getSkill() instanceof NUSkill n)) return out;
        Tier tier = n.tier(inst, p);
        boolean growth = SummonerPowerRules.godStep(tier, NUSkill.masteryFrac(inst)) >= 4;
        double[] pts = GrimoireServer.bookPoints(p, growth);                                  // the cards in the grimoire book; an empty book falls back to the stand-in below
        if (pts == null) pts = SummonerBlessingRules.points(cardsHeld(inst, tier.ultimate()), growth);
        double keep = (p.level().getGameTime() < p.getPersistentData().getLong("nusmp_blessing_penalty_until") ? 0.5 : 1.0) * (SummonerPassives.firstActive(p) ? 2.0 : 1.0);   // First Summoner doubles, a Phoenix Pact halves   // after a Phoenix Pact half of the blessings are gone for 5 minutes
        for (Stat s : Stat.values()) out[s.ordinal()] = SummonerBlessingRules.bonus(s, pts[s.ordinal()]) * keep;
        return out;
    }

    /** Puts the blessing on the player (or takes it off). Called every 100 ticks. */
    public static void refresh(ServerPlayer p) {
        double[] now = current(p);
        for (Stat s : Stat.values()) set(p, attribute(s), IDS[s.ordinal()], now[s.ordinal()], operation(s));
    }

    private static void set(ServerPlayer p, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attribute);
        if (inst == null) return;
        AttributeModifier cur = inst.getModifier(id);
        if (!(Math.abs(amount) > 1.0e-6)) {
            if (cur != null) inst.removeModifier(id);
            return;
        }
        if (cur != null && Math.abs(cur.amount() - amount) < 1.0e-4 && cur.operation() == op) return;
        if (cur != null) inst.removeModifier(id);
        inst.addTransientModifier(new AttributeModifier(id, amount, op));
    }

    /** {@code /multiverse summoner blessings}: what the cards give right now (the player's own numbers). */
    static Component describe(ServerPlayer p) {
        double[] b = current(p);
        StringBuilder sb = new StringBuilder("Card blessings: ");
        for (Stat s : Stat.values()) sb.append(s.name().toLowerCase(java.util.Locale.ROOT)).append(' ').append(String.format(java.util.Locale.ROOT, s == Stat.ARMOUR || s == Stat.LUCK ? "+%.1f" : "+%.0f%%", s == Stat.ARMOUR || s == Stat.LUCK ? b[s.ordinal()] : b[s.ordinal()] * 100.0)).append(s == Stat.LUCK ? "" : ", ");
        return Component.literal(sb.toString());
    }
}
