package com.newuniverse.nusmp.entity.veldanava.skills;

import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.book.GrimoireBook;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 5.84.0 (owner): Solomon is no longer limited to copying what somebody just cast. The Spell Library lets the owner PICK any replayable spell of any grimoire of the mod's grimoire system and cast it free
 * (the same replay as Grand Spell Copy, so every limit of {@link SolomonCasts#replay} holds). Sneak + press = the next spell of the book; sneak + press while looking up = the first spell of the next book;
 * a plain press = cast the chosen spell. The choice is stored in the player's own data. The list is built once per server run from the registry (spells that need a held weapon are left out), sorted by book id.
 * Cost: a press is one registry-list lookup; the list is built once (a few thousand short strings) and never changes while the game runs.
 * Not included: Tensura's own magics and TR Nightmares (their casts are not grimoire pages, so no safe free cast exists for them yet).
 */
final class SolomonLibrary {
    private SolomonLibrary() {}

    static final String TAG = "nusmp_solomon_library";
    private static List<String> all;
    private static List<Integer> bookStarts;

    private static synchronized void build() {
        if (all != null) return;
        List<GrimoireBook> books = new ArrayList<>();
        for (ManasSkill s : SkillAPI.getSkillRegistry()) if (s instanceof GrimoireBook b && b.getRegistryName() != null) books.add(b);
        books.sort(Comparator.comparing(b -> b.getRegistryName().toString()));
        List<String> out = new ArrayList<>();
        List<Integer> starts = new ArrayList<>();
        for (GrimoireBook b : books) {
            List<BookPage> pages = b.pages();
            int first = out.size();
            for (int k = 0; k < pages.size(); k++) {
                String spell = SolomonCasts.spell(b.getRegistryName().toString(), k);
                if (pages.get(k) != null && pages.get(k).weaponTag() == null) out.add(spell);
            }
            if (out.size() > first) starts.add(first);
        }
        bookStarts = starts;
        all = out;
    }

    /** True: the chosen spell was cast (cost kept). False: the choice moved or nothing could be cast (cost given back, no cooldown). */
    static boolean press(ServerPlayer p) {
        build();
        if (all.isEmpty()) { Component c = Component.literal("No grimoire spell is available."); p.displayClientMessage(c.copy().withStyle(ChatFormatting.RED), true); return false; }
        String cur = p.getPersistentData().getString(TAG);
        int at = Math.max(0, all.indexOf(cur));
        if (cur.isEmpty() || p.isShiftKeyDown()) {
            if (!cur.isEmpty()) at = p.getXRot() < -60f ? nextBook(at) : (at + 1) % all.size();
            p.getPersistentData().putString(TAG, all.get(at));
            String name = SolomonCasts.nameOf(all.get(at));
            Object[] parts = SolomonCasts.split(all.get(at));
            p.displayClientMessage(Component.literal("Spell Library: " + (name.isEmpty() ? "?" : name) + "  [" + (parts == null ? "?" : parts[0]) + ", " + (at + 1) + "/" + all.size() + "]  - press to cast, sneak + press for the next").withStyle(ChatFormatting.GOLD), true);
            return false;
        }
        if (!SolomonCasts.replay(p, cur)) { p.displayClientMessage(Component.literal("The chosen spell found nothing to act on.").withStyle(ChatFormatting.RED), true); return false; }
        return true;
    }

    private static int nextBook(int at) {
        for (int s : bookStarts) if (s > at) return s;
        return 0;
    }
}
