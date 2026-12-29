package com.newuniverse.nusmp.vfx.client.follower;

import com.newuniverse.nusmp.skill.CecileKit;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** Every party effect has its file with the length the server sends, stays under the face limit, and every move of every party hero has one. */
class PartyFxTest {
    @Test
    void everyEffectHasItsFileAndStaysSmall() throws IOException {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/PartyFx.java"));
        Matcher table = Pattern.compile("TABLE = \"([^\"]+)\"").matcher(src);
        assertTrue(table.find());
        StringBuilder whole = new StringBuilder(table.group(1));
        for (Matcher more = Pattern.compile("\\+ \"( [^\"]+)\"").matcher(src); more.find(); ) whole.append(more.group(1));
        String all = " " + whole;
        FollowerFxMesh mesh = new FollowerFxMesh();
        for (String e : whole.toString().split(" ")) {
            String id = "party_" + e.split(":")[0];
            FollowerFxData d;
            try (var in = Files.newInputStream(Path.of("src/main/resources/assets/anime_multiverse/party_fx", id + ".fx.gz"))) { d = FollowerFxData.read(in); }
            assertEquals(Integer.parseInt(e.split(":")[1]), d.ticks, id);
            for (int t = 0; t <= d.ticks; t++) {
                mesh.begin(0f, 2f, -6f, 1f);
                mesh.play(d, t, Math.max(1f, d.target), 0f);
                assertTrue(mesh.quads() <= FollowerFxMesh.MAX_QUADS, id + " at " + t + ": " + mesh.quads());
            }
        }
        for (int tier = 0; tier < 3; tier++) for (var m : CecileKit.forTier(tier)) {
            String own = CecileKit.magic(m.id());
            if (own == null) assertEquals("element_bolt", m.id(), "no effect for " + m.id());
            else assertTrue(all.contains(own.substring("party_".length()) + ":"), own);
        }
        for (int tier = 0; tier < 3; tier++) for (var m : com.newuniverse.nusmp.skill.DogoraKit.forTier(tier)) assertTrue(all.contains(com.newuniverse.nusmp.skill.DogoraKit.magic(m.id(), tier).substring("party_".length()) + ":"), m.id());
        for (int tier = 0; tier < 3; tier++) for (var m : com.newuniverse.nusmp.skill.KrenaKit.forTier(tier)) assertTrue(all.contains(com.newuniverse.nusmp.skill.KrenaKit.magic(m.id(), tier).substring("party_".length()) + ":"), m.id());
        for (var def : com.newuniverse.nusmp.skill.PartyTable.ALL) if (!java.util.Set.of("krena", "dogora", "cecile").contains(def.hero())) for (var m : def.moves()) assertTrue(all.contains(" " + def.hero() + "_" + m.id() + ":"), def.hero() + " " + m.id());
        for (int tier = 0; tier < 3; tier++) for (var m : com.newuniverse.nusmp.skill.KeelKit.forTier(tier)) assertTrue(all.contains(" keel_" + m.id() + ":"), m.id());
    }
}
