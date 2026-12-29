package com.newuniverse.nusmp.thread;

import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.book.CharacterSpells;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.grimoire.CanonBook;
import com.newuniverse.nusmp.multiverse.MultiverseSync;
import com.newuniverse.nusmp.quests.NusmpEvents;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.Collection;
import java.util.UUID;

/**
 * Why (owner): Rouge is won, not trained. The page opens only by a roll when the Witch Queen is beaten: every fighter with a Thread grimoire rolls once per victory (15%, or 30% with Vanessa's grimoire).
 * A win is kept with the player (it survives death and a new grimoire) and is copied onto the Thread book's skill tag, which the client receives, so the page also shows in a basic Thread grimoire.
 * Who had the page open before keeps it: nothing here closes a page. {@code thread.rougeFromWitchQueen = false} restores the old way (Vanessa only, by casts and mastery).
 * Cost: at most eight rolls per victory; one tag read per second for a player who has the Thread book.
 */
public final class RougeUnlock {
    private RougeUnlock() {}

    public static final String PAGE = "rouge";
    private static final String WON = "RougeWon", FLAG = "nusmp_rouge_won";

    public enum Outcome { NO_THREAD, ALREADY_OPEN, WON, LOST }

    /** The Queen granted Rouge to this Thread book's owner. Safe on both sides. */
    public static boolean won(ManasSkillInstance i) {
        CompoundTag t = i.getTag();
        return t != null && t.getBoolean(WON);
    }

    /** What the page waits for, or null when the Queen has nothing to do with it. */
    public static String block(ManasSkillInstance i, BookPage page) {
        return page != null && PAGE.equals(page.id()) && ThreadConfig.rougeFromWitchQueen() && !won(i) ? "the favour of the Witch Queen (defeat her in the Witches' Forest)" : null;
    }

    private static int mode(ManasSkillInstance i) {
        if (i.getSkill() instanceof GrimoireBook b) for (int m = 0; m < b.familyCount(); m++) if (PAGE.equals(b.page(m).id())) return m;
        return -1;
    }

    public static boolean isOpen(ManasSkillInstance i) {
        int m = mode(i);
        return m >= 0 && GrimoireBook.isUnlocked(i, m);
    }

    /** Marks this Thread book as won and opens the page. */
    public static void stamp(ManasSkillInstance i) {
        i.getOrCreateTag().putBoolean(WON, true);
        GrimoireBook.unlock(i, mode(i));
    }

    /** Once a second from the Thread book: a new Thread grimoire of a player who won Rouge gets her back. */
    public static void tick(ManasSkillInstance i, ServerPlayer p) {
        if (!won(i) && p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(FLAG)) stamp(i);
    }

    private static void remember(ServerPlayer p, boolean on) {
        CompoundTag kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (on) kept.putBoolean(FLAG, true); else kept.remove(FLAG);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
    }

    /** Opens Rouge for good. False when the player has no Thread grimoire. */
    public static boolean open(ServerPlayer p) {
        ManasSkillInstance i = RougeManager.threadBook(p).orElse(null);
        if (i == null) return false;
        remember(p, true);
        stamp(i);
        MultiverseSync.markDirty(p);
        NusmpEvents.fire(p, "page.unlocked", PAGE);
        return true;
    }

    /** Admin: closes Rouge again, also for a player who had her the old way. */
    public static boolean close(ServerPlayer p) {
        remember(p, false);
        ManasSkillInstance i = RougeManager.threadBook(p).orElse(null);
        if (i == null) return false;
        i.getOrCreateTag().remove(WON);
        GrimoireBook.relock(i, mode(i));
        RougeManager.dismiss(p.getUUID());
        MultiverseSync.markDirty(p);
        return true;
    }

    public static double chance(ServerPlayer p) {
        return RougeRules.chance(CharacterSpells.characterOf(p) == CanonBook.VANESSA, ThreadConfig.rougeChance(), ThreadConfig.rougeChanceVanessa());
    }

    /** One roll for one player, with the message of its outcome. */
    public static Outcome roll(ServerPlayer p) {
        ManasSkillInstance i = RougeManager.threadBook(p).orElse(null);
        if (i == null) return Outcome.NO_THREAD;
        if (isOpen(i)) return Outcome.ALREADY_OPEN;
        if (!RougeRules.wins(p.getRandom().nextDouble(), chance(p))) {
            p.sendSystemMessage(Component.translatableWithFallback("message.anime_multiverse.rouge.lost", "A red thread brushes your hand and slips away. Rouge did not choose you this time. Defeat the Witch Queen again to try once more.").withStyle(ChatFormatting.GRAY));
            return Outcome.LOST;
        }
        open(p);
        p.sendSystemMessage(Component.translatableWithFallback("message.anime_multiverse.rouge.won", "The red thread of fate ties itself to your finger. Rouge has chosen you: her page is open in your grimoire for good.").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1.2f);
        return Outcome.WON;
    }

    /** The Witch Queen fell: everybody who fought her and is online rolls once. */
    public static void queenFell(MinecraftServer server, Collection<UUID> fighters) {
        if (!ThreadConfig.rougeFromWitchQueen()) return;
        for (UUID id : fighters) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) roll(p);
        }
    }
}
