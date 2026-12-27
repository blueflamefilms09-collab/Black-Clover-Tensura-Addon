package com.newuniverse.nusmp.mixin;

import com.mojang.serialization.DynamicLike;
import com.newuniverse.nusmp.migrate.OldNames;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** A world saved before 7.50.0 has this mod's game rules under their old names: read them from there when the new name is not saved yet. */
@Mixin(GameRules.class)
public abstract class GameRulesOldNamesMixin {
    @Shadow @Final private Map<GameRules.Key<?>, GameRules.Value<?>> rules;

    @Inject(method = "loadFromTag", at = @At("TAIL"), require = 0)
    private void anime_multiverse$oldNames(DynamicLike<?> saved, CallbackInfo ci) {
        com.newuniverse.nusmp.NUGameRules.readOldSwitches(name -> name == null ? null : saved.get(name).asString().result().orElse(null));
        this.rules.forEach((key, value) -> {
            String old = OldNames.oldRule(key.getId());
            if (old == null || saved.get(key.getId()).asString().result().isPresent()) return;
            saved.get(old).asString().result().ifPresent(text -> {
                if (value instanceof GameRules.BooleanValue b) b.set(Boolean.parseBoolean(text), null);
                else if (value instanceof GameRules.IntegerValue i) i.tryDeserialize(text);
            });
        });
    }
}
