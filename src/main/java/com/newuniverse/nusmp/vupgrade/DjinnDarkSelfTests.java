package com.newuniverse.nusmp.vupgrade;

import com.newuniverse.nusmp.mesh.MeshText;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.client.vupgrade.godb.UpgradeMath;
import com.newuniverse.nusmp.client.vupgrade.godb.UpgradeSpec;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.particle.fx.FxCatalog;
import com.newuniverse.nusmp.particle.fx.UpgradeParticleAlias;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponItems;
import com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponRules;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Why: the visual upgrade of the 36 dark Djinn weapons (release 1.108.0, slice djinn_dark_weapons) is mostly files, and a file missing from the jar is only noticed by a player. The self-test
 * {@code visual.djinn_dark_weapons} (run by the CI server smoke test; it touches no client class, so it runs on the dedicated server) walks the 36 rows of the {@link Djinn} roster and checks,
 * inside the booted mod, that the dark weapon item of each is registered, that its data table, its mesh (as many quads as its light weapon has: it is the same model), its two skins and its icon are in the jar,
 * that every particle layer names 'fx' or one of the mod's own particles and that the old upgraded meshes stay in the add-on Classic Looks. The tables are read by {@code client/vupgrade/godb}.
 */
public final class DjinnDarkSelfTests {
    private DjinnDarkSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("visual.djinn_dark_weapons", DjinnDarkSelfTests::run);
    }

    private static SelfTests.Result run(MinecraftServer server) throws IOException {
        int n = 0;
        StringBuilder sb = new StringBuilder();
        for (Djinn d : Djinn.values()) {
            String id = DjinnWeaponRules.itemPath(d, true);
            if (!BuiltInRegistries.ITEM.getKey(DjinnWeaponItems.item(d, true, false)).getPath().equals(id)) return SelfTests.Result.fail(id + ": the dark weapon item is not registered under that id");
            String table = text("/assets/anime_multiverse/visual_upgrade/" + id + ".json");
            if (table == null) return SelfTests.Result.fail(id + ": the data table is not in the jar");
            UpgradeSpec s = UpgradeSpec.parse(JsonParser.parseString(table).getAsJsonObject());
            if (!s.item().equals(id)) return SelfTests.Result.fail(id + ": the table names " + s.item());
            int body = GodBSelfTests.quads("/assets/anime_multiverse/weapon_meshes/" + id + ".txt"), light = GodBSelfTests.quads("/assets/anime_multiverse/weapon_meshes/" + DjinnWeaponRules.itemPath(d, false) + ".txt");
            if (body <= 0 || body != light) return SelfTests.Result.fail(id + ": the dark weapon has " + body + " quads, its light one " + light);
            for (String f : new String[]{"entity/weapon/" + id, "entity/weapon/" + id + "_glow", "item/" + id}) {
                if (!exists("/assets/anime_multiverse/textures/" + f + ".png")) return SelfTests.Result.fail(id + ": " + f + ".png is missing");
            }
            if (exists("/assets/anime_multiverse/weapon_meshes/" + s.mesh() + ".txt")) return SelfTests.Result.fail(id + ": the old upgraded mesh is back in the main jar (it belongs to the add-on Classic Looks)");
            for (UpgradeSpec.Layer l : s.layers()) {
                String p = l.particle();
                if (!p.equals("fx") && !(p.startsWith("anime_multiverse:") && FxCatalog.has(UpgradeParticleAlias.resolve(p)))) return SelfTests.Result.fail(id + ": the particle layer " + l.kind() + " names '" + l.particle() + "', not the mod's own particle (fx)");
            }
            if (!UpgradeMath.meshFor(true, true, true, id, s.mesh()).equals(s.mesh())) return SelfTests.Result.fail(id + ": the switch does not pick the upgraded mesh");
            if (!UpgradeMath.meshFor(false, true, true, id, s.mesh()).equals(id)) return SelfTests.Result.fail(id + ": visual.upgrade=false does not fall back to the old mesh");
            if (!UpgradeMath.meshFor(true, false, true, id, s.mesh()).equals(id) || !UpgradeMath.meshFor(true, true, false, id, s.mesh()).equals(id)) return SelfTests.Result.fail(id + ": a missing table or mesh does not fall back");
            n++;
            if (n <= 3) sb.append(d.id()).append(' ').append(body).append(' ');
        }
        return SelfTests.Result.ok(n + " dark Djinn weapons: item, table, mesh with the quads of the light one, skins, icon and the fx particle layers present, the fallback holds (first: " + sb.toString().trim() + ")");
    }

    private static boolean exists(String path) {
        try (InputStream in = DjinnDarkSelfTests.class.getResourceAsStream(path)) {
            return in != null;
        } catch (IOException e) {
            return false;
        }
    }

    private static String text(String path) throws IOException {
        try (InputStream in = DjinnDarkSelfTests.class.getResourceAsStream(path)) {
            if (in == null) return null;
            try (BufferedReader r = MeshText.reader(in)) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append('\n');
                return sb.toString();
            }
        }
    }
}
