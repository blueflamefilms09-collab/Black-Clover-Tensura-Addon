package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

/** Why (6.30.0): the server smoke test's view of the Sanctuary sections (key prefix {@code section.}): the layout is sane and every door names a real realm. */
public final class SectionSelfTests {
    private SectionSelfTests() {}

    public static void register() { SelfTests.register("section.layout", SectionSelfTests::layout); }

    private static SelfTests.Result layout(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (SectionRules.Section s : SectionRules.ALL) {
            if (!s.town() && Realm.byId(s.realm()) == null) bad.add(s.id() + " names no realm: " + s.realm());
            if (Math.hypot(s.cx(), s.cz()) - s.radius() < 200) bad.add(s.id() + " is too near the hub");
        }
        if (server.getLevel(com.newuniverse.nusmp.labyrinth.Labyrinth.SANCTUARY_DIMENSION) == null) bad.add("the Sanctuary is not loaded");
        return bad.isEmpty() ? SelfTests.Result.ok(SectionRules.ALL.size() + " sections") : SelfTests.Result.fail(String.join("; ", bad));
    }
}
