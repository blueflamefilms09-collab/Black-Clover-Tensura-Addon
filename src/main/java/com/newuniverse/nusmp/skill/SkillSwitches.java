package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;

/**
 * One game rule a skill (animeMultiverseUse...): off = it cannot be pressed, released or toggled, and a toggled one is turned off within a second. Nobody loses the skill. Grimoires have no rule of their own.
 * Cost: once a second a rule read per skill rule, and the learned skills of each player only while at least one rule is off.
 */
public final class SkillSwitches {
    private SkillSwitches() {}

    public static void register() {
        SkillEvents.ACTIVATE_SKILL.register((skill, user, key, mode) -> check(skill.get(), user));
        SkillEvents.RELEASE_SKILL.register((skill, user, key, mode, held) -> check(skill.get(), user));
        SkillEvents.TOGGLE_SKILL.register((skill, user) -> check(skill.get(), user));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> { if (e.getServer().getTickCount() % 20 == 0) second(e.getServer()); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) OrderNet.toClient(p, new OrderNet.Looks(NUGameRules.ownRings(p.level())));
        });
    }

    private static boolean off(ManasSkillInstance i, LivingEntity user) {
        return i != null && user != null && i.getSkill().getRegistryName() != null && !NUGameRules.skillOn(user.level(), i.getSkill().getRegistryName());
    }

    private static EventResult check(ManasSkillInstance i, LivingEntity user) {
        if (!off(i, user)) return EventResult.pass();
        // a toggle that is on may still be switched off
        if (i.isToggled()) { i.setToggled(false); i.onToggleOff(user); i.markDirty(); }
        if (user instanceof ServerPlayer p) p.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback("anime_multiverse.skill_off", "%s is switched off on this server.", i.getSkill().getName()).withStyle(ChatFormatting.RED), true);
        return EventResult.interruptFalse();
    }

    private static Boolean sentRings;

    private static void second(MinecraftServer server) {
        boolean rings = NUGameRules.ownRings(server.overworld());
        if (sentRings == null || sentRings != rings) {
            sentRings = rings;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) OrderNet.toClient(p, new OrderNet.Looks(rings));
        }
        if (!NUGameRules.anySkillOff(server.overworld())) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            var on = new ArrayList<ManasSkillInstance>();
            for (ManasSkillInstance i : SkillAPI.getSkillsFrom(p).getLearnedSkills()) if (i.isToggled() && off(i, p)) on.add(i);
            for (ManasSkillInstance i : on) { i.setToggled(false); i.onToggleOff(p); i.markDirty(); }
        }
    }
}
