package com.newuniverse.nusmp.client.geo;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;

import static org.junit.jupiter.api.Assertions.*;

/** Every One For All body move the server can name exists as a one-shot clip. */
class OfaPoseClipTest {
    @Test
    void everyPoseExists() throws Exception {
        GeoAnim a;
        try (Reader r = new FileReader(new File("src/main/resources/assets/anime_multiverse/animations/player/cast.animation.json"))) {
            a = GeoAnim.parse(JsonParser.parseReader(r).getAsJsonObject());
        }
        for (String name : "punch kick uppercut headbutt flick axe spin whip lash hold smoke smoke_big load burst gear catch point feint dash".split(" ")) {
            GeoAnim.Clip c = a.clip("ofa_" + name);
            assertNotNull(c, name);
            assertFalse(c.loop, name);
        }
    }
}
