package com.newuniverse.nusmp.skill.migration;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

/** The chat component of a skill migration notice: hover shows how the skill works now, a click runs the entry's command (server side, the player's own permission). */
public final class SkillMigrationNotice {
    private SkillMigrationNotice() {}

    public static MutableComponent of(SkillMigrations.Entry e) {
        return Component.literal(SkillMigrations.line(e)).withStyle(s -> s.withColor(ChatFormatting.GOLD)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, e.command()))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(e.how()).withStyle(ChatFormatting.WHITE))));
    }
}
