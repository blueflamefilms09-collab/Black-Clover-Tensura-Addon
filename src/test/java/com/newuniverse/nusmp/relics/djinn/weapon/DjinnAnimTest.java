package com.newuniverse.nusmp.relics.djinn.weapon;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** 5.25.0: every clip the Djinn acts can play exists in cast.animation.json, and every act shape maps to one. */
class DjinnAnimTest {
    private static final List<String> CLIPS = List.of(DjinnAnim.THRUST, DjinnAnim.SLASH, DjinnAnim.SPIN, DjinnAnim.SLAM, DjinnAnim.RAISE, DjinnAnim.DASH,
            DjinnAnim.EXTREME_CHARGE, DjinnAnim.EXTREME_RELEASE);

    @Test
    void everyClipIsInTheAnimationFile() throws IOException {
        String json = Files.readString(Path.of("src", "main", "resources", "assets", "anime_multiverse", "animations", "player", "cast.animation.json"));
        for (String c : CLIPS) assertTrue(json.contains("\"" + c + "\""), "missing clip " + c);
    }

    @Test
    void everyActShapeMapsToAClip() {
        for (ActLibrary.Kind k : ActLibrary.Kind.values()) assertTrue(CLIPS.contains(DjinnAnim.forAct("some_generic_act", k)), "no clip for " + k);
        assertEquals(DjinnAnim.SLASH, DjinnAnim.forAct("unknown", null));
        assertEquals(DjinnAnim.SPIN, DjinnAnim.forAct("cyclone_sweep", null));
    }
}
