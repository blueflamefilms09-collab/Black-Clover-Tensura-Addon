package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/**
 * What a player keeps of the exam, inside the profile ({@code tower.exam}): known, passed, reason, squad, best (points), hands (bits, until a squad is picked), next (game time of the next try), last (the last
 * rival), casts, paid (the stars were given), road ({@link EmptyRoad}).
 */
public final class ExamBook {
    private ExamBook() {}

    public static CompoundTag read(Player p) { return MultiverseProfile.section(p, "tower").getCompound("exam"); }

    static void write(ServerPlayer p, Consumer<CompoundTag> change) {
        CompoundTag all = MultiverseProfile.section(p, "tower"), exam = all.getCompound("exam").copy();
        change.accept(exam);
        all.put("exam", exam);
        MultiverseProfile.putSection(p, "tower", all);
    }

    public static boolean passed(Player p) { return read(p).getBoolean("passed"); }

    /** The squad whose hand was taken ({@code SquadStyle} id), or empty. */
    public static String squad(Player p) { return read(p).getString("squad"); }

    /** Not a knight yet: only a label, nothing is locked. */
    public static boolean applicant(Player p) {
        CompoundTag t = ExamConfig.enabled() ? read(p) : null;
        return t != null && t.getBoolean("known") && !t.getBoolean("passed");
    }

    /** Whoever had a grimoire before there was an exam counts as a knight. */
    static void meet(ServerPlayer p) {
        if (!ExamConfig.enabled() || read(p).getBoolean("known")) return;
        boolean old = GrimoirePages.grimoireOf(p).isPresent();
        write(p, t -> {
            t.putBoolean("known", true);
            if (old) { t.putBoolean("passed", true); t.putString("reason", "old"); }
        });
    }

    static void countCast(ServerPlayer p) {
        int need = ExamConfig.get(ExamConfig.MIN_CASTS), have = read(p).getInt("casts");
        if (have < need) write(p, t -> t.putInt("casts", have + 1));
    }
}
