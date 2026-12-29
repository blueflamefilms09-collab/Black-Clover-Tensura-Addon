package com.newuniverse.nusmp.wizard;

import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.charset.CharacterSets;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.wizard.TowerChoice.Gift;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;

/** 7.25.0: what Fate pays back with a grimoire, kept in the player's profile. {@code mana/Heritage} reads the two bonuses; the mastery one runs on play time, so it waits while the player is offline. */
public final class TowerGift {
    private TowerGift() {}

    private static final String SECTION = "tower", BIG = "fate_big", PERCENT = "boost_percent", UNTIL = "boost_until";

    /** More mastery (0.1 = +10 %) while the gift runs, and the gift of the Crimson Lions (exam.SquadGifts). */
    public static double mastery(Player p) {
        if (!(p instanceof ServerPlayer sp)) return 0;
        return com.newuniverse.nusmp.exam.SquadGifts.mastery(sp) + (MultiverseConfig.get(MultiverseConfig.TOWER_FATE_GIFT) ? running(sp, MultiverseProfile.section(p, SECTION)) / 100.0 : 0);
    }

    /** More EP gained, for good. */
    public static double epGain(Player p) { return hadBig(p) && MultiverseConfig.get(MultiverseConfig.TOWER_FATE_GIFT) ? TowerChoice.BIG_EP : 0; }

    static boolean hadBig(Player p) { return MultiverseProfile.section(p, SECTION).getBoolean(BIG); }

    private static int running(ServerPlayer p, CompoundTag t) { return playTime(p) < t.getInt(UNTIL) ? t.getInt(PERCENT) : 0; }

    private static int playTime(ServerPlayer p) { return p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)); }

    /** One roll, for the grimoire that just arrived. */
    static void roll(ServerPlayer p, MagicType magic) { give(p, TowerChoice.gift(p.getRandom().nextInt(100), hadBig(p)), magic); }

    /** Gives this gift. {@code magic}: the grimoire the medium gift opens a page in. */
    static void give(ServerPlayer p, Gift gift, MagicType magic) {
        CompoundTag t = MultiverseProfile.section(p, SECTION);
        String page = null;
        if (gift == Gift.BIG) t.putBoolean(BIG, true);
        else if (running(p, t) <= gift.percent) {                       // a stronger one that still runs is kept
            t.putInt(PERCENT, gift.percent);
            t.putInt(UNTIL, playTime(p) + gift.hours * 72000);
        }
        MultiverseProfile.putSection(p, SECTION, t);
        if (gift == Gift.MEDIUM) page = openPage(p, magic);
        String text = switch (gift) {
            case SMALL -> "Fate smiles: +10 % mastery for one hour of play.";
            case MEDIUM -> "Fate laughs with you: +25 % mastery for three hours of play" + (page == null ? "." : ", and a page opens early: " + page + ".");
            case BIG -> "Fate has a favourite today: you gain 5 % more EP from now on, for good.";
        };
        p.sendSystemMessage(Component.literal(text).withStyle(gift == Gift.BIG ? ChatFormatting.GOLD : ChatFormatting.GREEN, ChatFormatting.BOLD));
        NusmpEvents.fire(p, "tower.fate", gift.id());
    }

    /** Opens the first closed page of that grimoire; its name, or null when there is none. */
    private static String openPage(ServerPlayer p, MagicType magic) {
        var skill = SkillAPI.getSkillsFrom(p).getSkill(NUSkills.grimoireSkillFor(magic).getRegistryName());
        if (skill.isEmpty() || !(skill.get().getSkill() instanceof GrimoireBook book)) return null;
        for (int m = 1; m < book.familyCount(); m++) {
            if (GrimoireBook.isUnlocked(skill.get(), m) || CharacterSets.hidden(skill.get(), m) || book.pageBlock(p, skill.get(), m) != null) continue;
            GrimoireBook.unlock(skill.get(), m);
            NusmpEvents.fire(p, "page.unlocked", book.page(m).id());
            return book.page(m).name();
        }
        return null;
    }

    /** Admin: forgets every gift, the one-time big one too. */
    static void clear(ServerPlayer p) { MultiverseProfile.putSection(p, SECTION, null); }

    /** Admin: what this player has now. */
    static String status(ServerPlayer p) {
        CompoundTag t = MultiverseProfile.section(p, SECTION);
        int percent = running(p, t);
        return (percent == 0 ? "no mastery gift running" : "+" + percent + " % mastery for " + (t.getInt(UNTIL) - playTime(p)) / 1200 + " more minutes of play") + (t.getBoolean(BIG) ? ", +5 % EP for good" : ", no big gift yet");
    }
}
