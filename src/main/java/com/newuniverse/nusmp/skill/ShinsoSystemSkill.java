package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.shishou.system.SystemService;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Shinso System (Unique, 6.7.0): the announcer inside Shishou, "Announce-san". Given to the sword's wielder with the sword. Two modes: System (opens the Self-Evolution screen: status, skills, Evolution points) and
 * Potential Release (the sword's big temporary surge; used at low health it wakes the System Lady). The work is {@link SystemService}; this class is the registration and the names.
 */
public class ShinsoSystemSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("shinso_system", "Shinso System",
            "Unique. The announcer inside Shishou, who tells you every level and every new skill. Mode System opens her screen: your rank, the Evolution points the sword earns from magic stones, and the skills they buy. Mode Potential Release (the anime's Unleash Potential) is the sword's great surge: strength, resistance and speed for 30 seconds at the price of mana and durability. Used at a quarter of your health, it wakes her for the first time.");
    private static final String[] IDS = {"system", "potential_release"};
    private static final String[] NAMES = {"System", "Potential Release"};

    public ShinsoSystemSkill() { super(SkillType.UNIQUE, TEXT, false); }

    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return "shinso." + IDS[Math.floorMod(mode, IDS.length)]; }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { int m = Math.floorMod(mode, IDS.length); return SkillMsg.mode("shinso." + IDS[m], NAMES[m]); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (e instanceof ServerPlayer p && p.isAlive()) SystemService.press(p, Math.floorMod(mode, IDS.length));
    }
}
