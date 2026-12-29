package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BiConsumer;

/** Why: one skill of the Black Cat race as a named entry with an icon in Tensura's menu; the rules are in {@code blackcat.BlackCatArts}. {@code press} null = passive, always on from its rank. */
public class BlackCatArtSkill extends NUSkill {
    private final BiConsumer<ServerPlayer, ManasSkillInstance> press;

    BlackCatArtSkill(SkillType type, SkillText text, BiConsumer<ServerPlayer, ManasSkillInstance> press) {
        super(type, text, false);
        this.press = press;
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (press != null && entity instanceof ServerPlayer player && player.isAlive()) press.accept(player, instance);
    }

    /** Starts the wait. */
    public static void rest(ManasSkillInstance instance, int seconds) { cooldown(instance, 0, seconds * 20); instance.markDirty(); }
}
