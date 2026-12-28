package com.newuniverse.nusmp.client;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The big redesign (tools/weaponkit/port_all.py): every listed item has its new mesh and skins and its old look, kept for vassalForms.classicKatanas; the new meshes stay small and face outward. */
class RemadeWeaponsTest {
    /** 7.54.0: the old looks are in the add-on Classic Looks. */
    private static final Path OLD = Path.of("src/classic/resources/assets/anime_multiverse");
    private static final Path A = Path.of("src/main/resources/assets/anime_multiverse"), MESH = A.resolve("weapon_meshes"), SKIN = A.resolve("textures/entity/weapon");

    @Test
    void everyRemadeItemHasItsNewAndItsOldLook() throws IOException {
        List<String> ids = Files.readAllLines(A.resolve("remade_weapons.txt")).stream().map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList(), bad = new ArrayList<>();
        assertEquals(392, ids.size());          // 356 and the 36 dark Djinn weapons; 359 recipes; the two Moonblades keep the approved pair, the Valkyrie Drill Lance its original look
        for (String id : ids) {
            for (Path p : new Path[]{MESH.resolve(id + ".txt"), OLD.resolve("weapon_meshes/classic_relic/" + id + ".txt"), SKIN.resolve(id + ".png"), SKIN.resolve(id + "_glow.png"), OLD.resolve("textures/entity/weapon/classic_relic/" + id + ".png"),
                    OLD.resolve("textures/entity/weapon/classic_relic/" + id + "_glow.png")}) if (!Files.exists(p) && !(id.equals("vassal_carriage") && Files.exists(A.resolve(OLD.relativize(p))) && p.startsWith(OLD))) bad.add(p + " is missing");      // the ridden carriage keeps its old model in the main mod
            if (Files.exists(A.resolve("weapon_meshes_sz/" + id + ".txt"))) bad.add(id + ": a thickened copy of the old mesh would be drawn instead of the new one");
            for (String s : new String[]{"", "_pull1", "_pull2", "_pull3", "_charged", "_spent"}) {
                if (!s.isEmpty() && (Files.exists(SKIN.resolve(id + s + ".png")) || Files.exists(SKIN.resolve(id + s + "_glow.png")))) bad.add(id + s + ": a skin of the old look would be drawn on the new mesh");
                Path p = MESH.resolve(id + s + ".txt");
                if (!Files.exists(p)) continue;
                int quads = 0, inward = 0;
                boolean blender = false;
                List<String> orbits = new ArrayList<>();
                for (String line : Files.readAllLines(p)) {
                    String[] v = line.split(" ");
                    if (v[0].equals("orbit")) orbits.add(v[1]);
                    if (v[0].equals("sand")) for (int n = 3; n < 4 + 2 * Integer.parseInt(v[1]); n++) orbits.add("" + n);      // the hourglass: its slices and stream (HourglassSand)
                    boolean smooth = v[0].equals("qn");                      // a Blender mesh: a normal per corner
                    if (!smooth && !v[0].equals("q")) continue;
                    if (smooth) blender = true;
                    quads++;
                    if (Integer.parseInt(v[1]) > 2 && !orbits.contains(v[1])) bad.add(id + s + ": turning layer " + v[1] + " has no orbit line");
                    double[][] c = new double[4][3];
                    for (int k = 0; k < 4; k++) for (int a = 0; a < 3; a++) c[k][a] = Double.parseDouble(v[2 + (smooth ? 8 : 5) * k + a]);
                    double dot = 0;
                    for (int a = 0; a < 3; a++) {
                        int b = (a + 1) % 3, d = (a + 2) % 3;
                        dot += ((c[2][b] - c[0][b]) * (c[3][d] - c[1][d]) - (c[2][d] - c[0][d]) * (c[3][b] - c[1][b])) * (smooth ? Double.parseDouble(v[7 + a]) + Double.parseDouble(v[15 + a]) + Double.parseDouble(v[23 + a]) + Double.parseDouble(v[31 + a]) : Double.parseDouble(v[22 + a]));
                    }
                    if (dot < -1e-2) inward++;
                }
                int most = id.equals("elsdocia") ? 4300 : blender ? 2800 : 1500;      // 2800: the budget of tools/blender/bl_lib.py; elsdocia is the kept original with a new clover, half of the 9235 quads drawn before
                if (quads == 0 || quads > most) bad.add(id + s + ": " + quads + " quads (1 to " + most + ")");
                if (inward > 0) bad.add(id + s + ": " + inward + " quads face inward");
            }
        }
        assertEquals(List.of(), bad);
    }
}
