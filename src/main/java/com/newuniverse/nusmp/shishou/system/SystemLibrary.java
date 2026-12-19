package com.newuniverse.nusmp.shishou.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Why (owner, lane shinso-ui, item 7): the server side of studying a Library book. One packet, one state edit: checks the wielder, the book, the rest of the desk and the Evolution points ({@link SystemLibraryRules#refusal}),
 * spends the points, starts the rest, then rolls once; a success teaches one skill of the book (a bounded gift of the rules), a failure counts toward the pity. Nothing ticks; per-wielder state is the world record's three longs.
 */
final class SystemLibrary {
    private SystemLibrary() {}

    private static void say(ServerPlayer p, String text, ChatFormatting c) { p.displayClientMessage(Component.literal(text).withStyle(c), true); }

    /** The wielder studies book {@code book}. The caller has checked that {@code p} is the wielder and rate limited the press. */
    static void study(ServerPlayer p, int book) {
        MinecraftServer server = p.getServer();
        if (server == null || !(p.level() instanceof ServerLevel sl)) return;
        SystemState s = SystemData.get(server).state();
        long now = sl.getGameTime();
        String why = SystemLibraryRules.refusal(book, s.libLearned(), s.points(), now, s.libReadyAt());
        if (why != null) { say(p, "《" + why + "》", ChatFormatting.GRAY); return; }
        SystemLibraryRules.Book b = SystemLibraryRules.book(book);
        if (!s.spendPoints(SystemLibraryRules.STUDY_COST)) return;
        s.libRest(now + SystemLibraryRules.STUDY_REST_TICKS);
        if (!SystemLibraryRules.teaches(p.getRandom().nextInt(100), s.libFails())) {
            s.libFail();
            s.announce("《The pages of " + b.title() + " blur. Try again later.》");
            say(p, "《The pages of " + b.title() + " blur. Nothing stays.》", ChatFormatting.GRAY);
        } else {
            int k = SystemLibraryRules.pickSkill(s.libLearned(), book, p.getRandom().nextInt(2));
            SystemLibraryRules.Skill sk = b.skill(k);
            s.libLearn(book, k);
            if (sk.kind() == SystemLibraryRules.Kind.POINTS) s.givePoints(sk.value());
            if (sk.kind() == SystemLibraryRules.Kind.MASTERY) SystemService.growMastery(p, sk.value() / 100.0);
            s.announce("《Library: " + sk.name() + " learned from " + b.title() + ".》");
            say(p, "《" + sk.name() + " learned.》", ChatFormatting.GOLD);
            sl.playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8f, 1.2f);
        }
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "shinso.library");                                        // a study try counts for the advancements (rule 24)
        SystemData.get(server).touch();
        SystemService.sendView(p, false, 4);
    }

    /** Library XP: the wielder puts one Evolution point into a learned skill ({@code idx} = book * 2 + skill): +{@link SystemLibraryRules#XP_PER_POINT} XP, the effect grows with the level. Validated here (the packet only carries the index). */
    static void train(ServerPlayer p, int idx) {
        MinecraftServer server = p.getServer();
        if (server == null || idx < 0 || idx >= SystemLibraryRules.SKILLS) return;
        SystemState s = SystemData.get(server).state();
        if ((s.libLearned() >>> idx & 1L) == 0L) { say(p, "《Read the book first.》", ChatFormatting.GRAY); return; }
        int before = SystemLibraryRules.levelOf(s.libXp()[idx]);
        if (s.libXp()[idx] >= SystemLibraryRules.MAX_XP) { say(p, "《That skill is at its highest level.》", ChatFormatting.GRAY); return; }
        if (!s.spendPoints(1)) { say(p, "《Training costs 1 Evolution point (you have " + s.points() + ").》", ChatFormatting.GRAY); return; }
        s.libAddXp(idx, SystemLibraryRules.XP_PER_POINT);
        int after = SystemLibraryRules.levelOf(s.libXp()[idx]);
        SystemLibraryRules.Skill sk = SystemLibraryRules.book(idx / SystemLibraryRules.SKILLS_PER_BOOK).skill(idx % SystemLibraryRules.SKILLS_PER_BOOK);
        if (after > before) { s.announce("《Library: " + sk.name() + " reached level " + after + ".》"); say(p, "《" + sk.name() + " reached level " + after + ".》", ChatFormatting.GOLD); }
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "shinso.library");
        SystemData.get(server).touch();
        SystemService.sendView(p, false, 4);
    }
}
