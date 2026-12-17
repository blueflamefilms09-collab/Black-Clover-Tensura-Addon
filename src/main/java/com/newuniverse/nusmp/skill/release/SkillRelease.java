package com.newuniverse.nusmp.skill.release;

import com.newuniverse.nusmp.elite.hub.Currency;
import com.newuniverse.nusmp.shishou.ShishouConfig;
import com.newuniverse.nusmp.shishou.system.SystemService;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Why (owner, 7.x): lets a player let go of one of this mod's skills for stellar gold coins (price by tier, {@link SkillReleaseRules}). The shop lady calls {@link #release}; {@code /multiverse shishou release <skill>}
 * calls it too. Server side only, the player's own skills only, this mod's namespace only, the wallet is charged before the skill is forgotten and never charged when it cannot be forgotten. One skill lookup per use.
 */
public final class SkillRelease {
    private SkillRelease() {}

    /** The price of a held skill in bronze coins, or -1 when it cannot be released (not held, not this mod's). */
    public static long quote(ServerPlayer p, ResourceLocation id) {
        if (!"anime_multiverse".equals(id.getNamespace())) return -1L;
        Skills sk;
        try { sk = SkillAPI.getSkillsFrom(p); } catch (RuntimeException e) { return -1L; }
        ManasSkillInstance inst = sk == null ? null : sk.getSkill(id).orElse(null);
        if (inst == null) return -1L;
        return SkillReleaseRules.priceBronze(tier(inst), ShishouConfig.releaseScalePercent());
    }

    private static int tier(ManasSkillInstance inst) {
        if (inst.getSkill() instanceof Skill s) {
            return switch (s.getType().name()) { case "EXTRA" -> 1; case "UNIQUE" -> 2; case "ULTIMATE" -> 3; default -> 0; };
        }
        return 0;
    }

    /** Releases the skill and returns the message for the player. */
    public static String release(ServerPlayer p, ResourceLocation id) {
        if (!ShishouConfig.releaseEnabled()) return "Skill release is switched off on this server.";
        long price = quote(p, id);
        if (price < 0L) return "You do not hold " + id + " (only skills of this mod can be released).";
        if (SkillReleaseRules.blocked(id.getPath(), SystemService.wielder(p))) return "Shishou's wielder keeps the Shinso System; give up the sword first.";
        if (price > 0L && !Currency.charge(p, price)) return "That costs " + price / SkillReleaseRules.STELLAR + " stellar gold coins worth of money (" + price + " bronze); you do not have it.";
        Skills sk = SkillAPI.getSkillsFrom(p);
        sk.forgetSkill(id, Component.literal("You let go of " + id.getPath().replace('_', ' ') + ".").withStyle(ChatFormatting.GRAY));
        return "Released " + id.getPath().replace('_', ' ') + (price > 0L ? " for " + price + " bronze coins." : ".");
    }
}
