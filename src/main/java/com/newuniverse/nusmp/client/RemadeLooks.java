package com.newuniverse.nusmp.client;

import com.newuniverse.nusmp.client.heroweapon.HeroClientConfig;
import net.minecraft.client.Minecraft;

import java.io.BufferedReader;
import java.util.HashSet;
import java.util.Set;

/**
 * Why: the big redesign (tools/weaponkit/port_all.py) gave 359 items a new plain mesh, but some of them also have an older upgraded mesh (weapon_meshes/up, weapon_meshes_vu) that is drawn
 * first. The ids in {@code remade_weapons.txt} skip those, unless {@code vassalForms.classicKatanas} asks for the old looks. Read once per resource reload; one hash lookup per draw.
 */
public final class RemadeLooks {
    private RemadeLooks() {}

    private static final String[] STATES = {"_pull1", "_pull2", "_pull3", "_charged", "_spent"};
    private static Set<String> ids;

    static void clear() { ids = null; }

    /** True while this mesh id (an item or one of its draw states) is drawn with its new look. */
    public static boolean on(String meshId) {
        if (HeroClientConfig.classicKatanas()) return false;
        if (ids == null) ids = load();
        return ids.contains(meshId);
    }

    private static Set<String> load() {
        Set<String> out = new HashSet<>();
        try (BufferedReader in = Minecraft.getInstance().getResourceManager().openAsReader(DemonSlayerRenderer.rl("remade_weapons.txt"))) {
            for (String line; (line = in.readLine()) != null; ) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                out.add(line);
                for (String s : STATES) out.add(line + s);
            }
        } catch (java.io.IOException ex) {
            com.mojang.logging.LogUtils.getLogger().error("[anime_multiverse] remade_weapons.txt could not be read; older upgraded looks may show", ex);
        }
        return out;
    }
}
