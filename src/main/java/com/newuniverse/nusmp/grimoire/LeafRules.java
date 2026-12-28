package com.newuniverse.nusmp.grimoire;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.item.MagicGear;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.GrimoireMagicSkill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * How a grimoire gains a leaf (owner, 2026-12-28). SERVER setting {@code leafUpgradesLikeTheAnime} (default on): the altar and the Sigil of Ascension add no leaf; a four-leaf (or double spade)
 * turns five-leaf (triple spade) through despair: dying with it, by chance. Off = the old altar, sigil and {@code despairChance}. Cost: one roll per player death, nothing else.
 */
public final class LeafRules {
    private LeafRules() {}

    public static final double DEFAULT_DESPAIR = 0.15;

    public static boolean likeTheAnime() {
        try { return NUConfig.LEAVES_LIKE_ANIME.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    public static double despairChance() {
        try { return likeTheAnime() ? NUConfig.DESPAIR_DEATH_CHANCE.get() : NUConfig.DESPAIR_CHANCE.get(); } catch (IllegalStateException notLoaded) { return DEFAULT_DESPAIR; }
    }

    /** The cover after a death, or null when it stays. {@code roll} is a number in [0, 1). */
    public static GrimoireCover afterDeath(GrimoireCover cover, double chance, double roll) {
        GrimoireCover dark = cover == null ? null : cover.despair();
        return dark != null && roll < chance ? dark : null;
    }

    /** Server: darkens the player's grimoire book if the roll says so. The old skill form rolls for itself ({@link GrimoireMagicSkill#onDeath}). */
    public static boolean despair(ServerPlayer p, double roll) {
        var g = GrimoirePages.grimoireOf(p);
        if (g.isEmpty() || g.get().getSkill() instanceof GrimoireMagicSkill) return false;
        GrimoireCover dark = afterDeath(GrimoirePages.coverOf(g.get()), despairChance(), roll);
        if (dark == null) return false;
        MagicGear.setCover(p, g.get(), dark);
        NusmpEvents.fire(p, "grimoire.despair");
        p.server.getPlayerList().broadcastSystemMessage(Component.literal("In " + p.getName().getString() + "'s despair, their grimoire darkens: a " + dark.displayName() + ".")
                .withStyle(ChatFormatting.DARK_RED), false);
        return true;
    }

    /** Lowest priority: a death somebody cancelled never gets here. */
    public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) despair(p, p.getRandom().nextDouble());
    }
}
