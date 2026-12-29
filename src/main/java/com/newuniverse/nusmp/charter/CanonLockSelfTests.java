package com.newuniverse.nusmp.charter;

import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.charset.CharacterSetConfig;
import com.newuniverse.nusmp.charset.CharacterSets;
import com.newuniverse.nusmp.grimoire.CanonBook;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.thread.RougeUnlock;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;

import java.util.UUID;

/** Why: the CI server proves the one-of-one lock of the character grimoires on a lock of its own (the world's is not touched) and Rouge's page on a loose Thread book. */
public final class CanonLockSelfTests {
    private CanonLockSelfTests() {}

    public static void register() {
        SelfTests.register("canonlock.world", CanonLockSelfTests::world);
        SelfTests.register("canonlock.rouge", CanonLockSelfTests::rouge);
    }

    private static Result world(MinecraftServer server) {
        if (!CharterConfig.oneOfOne()) return Result.fail("charter.oneOfOne does not default to true");
        CharterTable.Boss dante = CanonLock.bossOf(CanonBook.DANTE);
        if (dante == null) return Result.fail("no boss drops Dante's grimoire");
        UUID a = new UUID(1, 1), b = new UUID(2, 2);
        ModWorldDropData d = new ModWorldDropData();
        d.markDropped(dante.id(), b, "Bram");
        if (!d.markMaster("dante", a, "Ayla") || d.markMaster("dante", b, "Bram")) return Result.fail("the first player who binds is not the only master");
        if (!d.handDrop(dante.id(), d.master("dante")) || d.handDrop(dante.id(), d.master("dante"))) return Result.fail("the drop claim does not follow the master once");
        ModWorldDropData back = ModWorldDropData.load(d.save(new CompoundTag(), server.registryAccess()), server.registryAccess());
        if (back.master("dante") == null || !a.equals(back.master("dante").id()) || !a.equals(back.claim(dante.id()).id())) return Result.fail("the lock did not survive a save");
        if (CanonLockRules.mayBind(true, back.master("dante"), b) || !CanonLockRules.mayBind(true, back.master("dante"), a)) return Result.fail("the wrong player may bind");
        back.clearMaster("dante", "the self-test");
        if (back.master("dante") != null) return Result.fail("the lock could not be released");
        return Result.ok("first binder wins, the boss drop follows, saved, loaded and released");
    }

    private static Result rouge(MinecraftServer server) {
        GrimoireBook book = NUSkills.BOOK_THREAD.get();
        ManasSkillInstance i = book.createDefaultInstance();
        int m = -1;
        for (int k = 0; k < book.familyCount(); k++) if (RougeUnlock.PAGE.equals(book.page(k).id())) m = k;
        if (m < 0) return Result.fail("the Thread book has no Rouge page");
        if (RougeUnlock.block(i, book.page(m)) == null) return Result.fail("Rouge does not wait for the Witch Queen");
        GrimoireBook.unlock(i, m);
        if (CharacterSetConfig.enabled() && CharacterSetConfig.basicHidesSignatures() && !CharacterSets.hidden(i, m)) return Result.fail("a basic Thread grimoire shows Rouge without a win");
        i.getOrCreateTag().putString("Canon", "vanessa");
        if (!RougeUnlock.isOpen(i)) return Result.fail("Vanessa lost a Rouge she already had");
        i.getOrCreateTag().remove("Canon");
        RougeUnlock.stamp(i);
        if (!RougeUnlock.isOpen(i) || RougeUnlock.block(i, book.page(m)) != null) return Result.fail("a won Rouge is not open in a basic Thread grimoire");
        return Result.ok("Rouge waits for the Queen, a win opens her in a basic grimoire, and who had her keeps her");
    }
}
