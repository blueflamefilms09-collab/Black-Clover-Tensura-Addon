package com.newuniverse.nusmp.client;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** 7.41.0: an item of NUItems with a mesh and a builtin/entity model is drawn by nobody, so invisible, unless it is on {@code WeaponRenderer.BASE_WEAPONS} (it happened to the Moonblades and to the four Nameless weapons). */
class WeaponListTest {
    private static final String A = "src/main/resources/assets/anime_multiverse/", J = "src/main/java/com/newuniverse/nusmp/";

    @Test
    void everyMeshWeaponIsDrawn() throws Exception {
        String renderer = read(J + "client/WeaponRenderer.java");
        List<String> invisible = new ArrayList<>();
        int seen = 0;
        Matcher m = Pattern.compile("\\b([A-Z][A-Z_0-9]+) =\\s*[\\w.]+\\(\\s*\"([a-z_0-9]+)\"").matcher(read(J + "item/NUItems.java"));
        while (m.find()) {
            File model = new File(A + "models/item/" + m.group(2) + ".json");
            if (!model.isFile() || !new File(A + "weapon_meshes/" + m.group(2) + ".txt").isFile() || !read(model.getPath()).contains("builtin/entity")) continue;
            seen++;
            if (!Pattern.compile("NUItems\\." + m.group(1) + "\\b").matcher(renderer).find()) invisible.add(m.group(2));
        }
        assertTrue(seen > 30, "found only " + seen);
        assertEquals(List.of(), invisible);
    }

    private static String read(String path) throws Exception { return Files.readString(new File(path).toPath()); }
}
