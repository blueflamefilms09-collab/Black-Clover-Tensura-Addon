package com.newuniverse.nusmp.client.avatarpath;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.client.geo.GeoModelData;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AvatarHairTest {
    private static GeoModelData model(String file) throws Exception {
        return GeoModelData.parse(file, JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/geo/entity/" + file + ".geo.json"))).getAsJsonObject());
    }

    /** The seven long styles swing bare-headed, under a hat and round a circlet; back hair lifts away from the body, braids on the chest lift forward. */
    @Test
    void longHairHasJointsThatMoveAwayFromTheBody() throws Exception {
        for (String cut : new String[]{"long", "ponytail", "high_ponytail", "twin_tails", "hime_cut", "twin_braids", "side_braid"})
            for (String root : new String[]{"x_head", "head_hat", "head_band"}) {
                var joints = AvatarHair.joints(model("pmx_avatar_cut_" + cut).view(b -> b.name.equals(root)));
                assertTrue(!joints.isEmpty() && joints.size() <= 16, cut + " " + root + " " + joints.size());
                for (var j : joints) assertTrue(!j.bone().cubes.isEmpty() && j.place() < j.length() && (j.place() == 0) == j.bone().parent.equals(root), j.bone().name);
                for (int k = 0; k < 24; k++) {
                    AvatarHair.pose(joints, k * .26f, 1, 1, 0, 0, k * .26f);
                    for (var j : joints) assertTrue(j.how() == 'f' ? j.bone().rx >= 0 : j.bone().rx <= 0, j.bone().name + " swings into the body: " + j.bone().rx);
                }
                AvatarHair.pose(joints, 0, 0, 0, -40, 0, 0);
                for (var j : joints) if (j.place() == 0 && j.how() == 'b') assertTrue(j.bone().rx <= -40, "looking up pushes " + j.bone().name + " into the back");
            }
    }

    @Test
    void harpyFeathersHaveTheirAngles() throws Exception {
        GeoModelData m = model("avatar_harpy_feathers");
        for (String b : new String[]{"sweep", "arm", "fore", "hand"}) assertTrue(m.bones.containsKey(b), b);
        int feathers = 0;
        for (String b : m.bones.keySet()) if (b.startsWith("feather_")) { feathers++; assertEquals(4, b.split("_").length, b); }
        assertEquals(16, feathers);
    }
}
