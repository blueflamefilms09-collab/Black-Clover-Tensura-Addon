package com.newuniverse.nusmp.skill.rules;

import com.newuniverse.nusmp.audio.MobSoundSet;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SummonVoicesTest {
    @Test
    void everySpeciesHasARealVoiceAndTheTableNamesNoStranger() {
        var ids = Arrays.stream(SummonSpecies.values()).map(s -> s.id).collect(Collectors.toSet());
        for (String id : ids) assertTrue(MobSoundSet.has(SummonVoices.family(id)), id);
        for (String id : SummonVoices.named()) assertTrue(ids.contains(id), "no species " + id);
    }
}
