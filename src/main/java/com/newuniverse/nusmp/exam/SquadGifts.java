package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.beastwill.BeastRank;
import com.newuniverse.nusmp.beastwill.BeastWillDrops;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * The small gift of the squad whose hand was taken ({@code exam.squad}, not the player squads). Numbers: docs/owner/wizard_tower_pack/data/squad_gifts.json. Aqua Deer and Coral Peacock give something for the
 * Mystic's tasks and coin, which are not in the mod yet: their gifts wait.
 */
public final class SquadGifts {
    private SquadGifts() {}

    private static final String MASTERY = "giftMastery", HUB = "giftHub";
    private static final int MASTERY_TICKS = 15 * 1200, HUB_TICKS = 24000;

    /** 1 = as written, 0 = no gifts. */
    private static double strength() { return ExamConfig.enabled() && ExamConfig.get(ExamConfig.GIFTS) ? ExamConfig.get(ExamConfig.GIFT_PERCENT) / 100.0 : 0; }

    private static boolean of(Player p, String squad) { return p instanceof ServerPlayer && strength() > 0 && ExamBook.squad(p).equals(squad); }

    private static void used(ServerPlayer p) { NusmpEvents.fireOnce(p, "exam.gift"); }

    /** What the {@code nth} kill of a mission counts. {@code victim}: null when nobody died for it (a test). */
    public static int kills(ServerPlayer p, LivingEntity victim, int nth) {
        if (strength() <= 0) return 1;
        String squad = ExamBook.squad(p);
        if (squad.isEmpty()) return 1;
        BeastRank rank = victim != null && squad.equals("silver_eagle") ? BeastWillDrops.rankOf(victim) : null;
        boolean strong = rank != null && rank.atLeast(BeastRank.A);
        int n = ExamRules.giftKills(squad, nth, strong, p.getHealth() / p.getMaxHealth(), strength());
        if (n > 1) used(p);
        return n;
    }

    /** More stars for a mission that took {@code took} of its {@code limit} ticks. */
    public static int stars(ServerPlayer p, long took, long limit) {
        if (!of(p, "golden_dawn") || limit <= 0 || took * 2 > limit) return 0;
        used(p);
        return (int) Math.round(strength());
    }

    /** Multiplies the time of a mission that is taken. */
    public static double time(ServerPlayer p) {
        if (!of(p, "blue_rose_maidens")) return 1;
        used(p);
        return 1 + 0.5 * strength();
    }

    /** A mission is done: two gifts begin now. */
    public static void missionDone(ServerPlayer p) {
        boolean lion = of(p, "crimson_lion_kings");
        if (!lion && !of(p, "purple_orca")) return;
        ExamBook.write(p, t -> { if (lion) t.putInt(MASTERY, playTime(p) + MASTERY_TICKS); else t.putLong(HUB, ExamDirector.now(p) + HUB_TICKS); });
        used(p);
    }

    private static int playTime(ServerPlayer p) { return p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)); }

    /** More mastery (0.1 = +10 %) while the lions' gift runs. */
    public static double mastery(ServerPlayer p) { return of(p, "crimson_lion_kings") && playTime(p) < ExamBook.read(p).getInt(MASTERY) ? 0.1 * strength() : 0; }

    /** What the Hub takes off its prices (0.05 = 5 %) while the orca's gift runs. */
    public static double discount(ServerPlayer p) {
        long left = of(p, "purple_orca") ? ExamBook.read(p).getLong(HUB) - ExamDirector.now(p) : 0;
        return left > 0 && left <= HUB_TICKS ? 0.05 * strength() : 0;
    }
}
