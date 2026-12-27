package com.newuniverse.nusmp.client.nameless.hall;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** The parts that move in the Veldanava hall (head, jaw, neck, stands): squares with their place in parts.png, five numbers per corner (x y z u v). Made in Blender by tools/veldanava_ui/hall/hall.py, never edited by hand. No game class. */
final class HallMesh {
    private HallMesh() {}

    private static final String[] FILES = {"parts", "guests"};
    private static Map<String, float[]> parts;

    /** Empty when the file cannot be read: the hall is then shown without its dragon, the skills still work. */
    static Map<String, float[]> parts() {
        if (parts != null) return parts;
        Map<String, float[]> m = new HashMap<>();
        for (String file : FILES) try (var raw = HallMesh.class.getResourceAsStream("/assets/anime_multiverse/veldanava_menu/" + file + ".bin")) {
            if (raw != null) {
                DataInputStream in = new DataInputStream(new BufferedInputStream(raw));
                for (int n = in.readInt(); n > 0; n--) { String name = in.readUTF(); float[] f = new float[in.readInt() * 20]; for (int i = 0; i < f.length; i++) f[i] = in.readFloat(); m.put(name, f); }
            }
        } catch (IOException e) { /* that file's parts stay away */ }
        return parts = m;
    }
}
