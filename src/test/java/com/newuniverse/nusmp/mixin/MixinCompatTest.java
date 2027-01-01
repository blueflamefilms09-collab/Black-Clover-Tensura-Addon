package com.newuniverse.nusmp.mixin;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MixinCompatTest {
    /** Only one mod can redirect a call: ours on the ability key icon stopped the game next to TR Nightmares (7.43.2, 7.43.3). Use MixinExtras' ModifyExpressionValue or WrapOperation, they stack. */
    @Test
    void noMixinTakesACallForItself() throws Exception {
        try (var files = Files.walk(Path.of("src/main/java"))) {
            var bad = files.filter(f -> f.toString().endsWith(".java")).filter(f -> {
                try { return Files.readString(f).contains("import org.spongepowered.asm.mixin.injection.Redirect;"); }
                catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
            }).toList();
            assertEquals(java.util.List.of(), bad);
        }
    }
}
