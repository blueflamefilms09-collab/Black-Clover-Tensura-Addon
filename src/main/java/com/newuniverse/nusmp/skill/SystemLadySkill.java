package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.shishou.system.SystemService;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * The System Lady (Ultimate, 6.7.0; GOD class since 6.25.0): what the Shinso System becomes after her farewell in the Lich fight. Four modes: System, Potential Release, Authority Transfer (she acts for the wielder for 30 seconds, once a day) and
 * Consolidation (scrap unused skills for Evolution points), then the casts of the nodes you own (Inferno Burst, Convergence, Dimension Jump, Dimension Sword, Core Pierce, Guardian Armour), paid in Authority. The Shinso System stays too (nothing is replaced). The work is {@link SystemService}.
 */
public class SystemLadySkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("system_lady", "The System Lady",
            "Ultimate. She gave everything once, and what she left behind is stronger: the System with Consolidation (scrap skills you do not use for Evolution points), Heavensight and the Library, and Authority Transfer: for 30 seconds, once a day, she acts for you, striking the strongest foes around you with everything you have unlocked and pulling you out if you fall below a tenth of your health.");
    private static final int BASE = 4;                                                                          // the four modes of 6.7.0; the node casts follow (7.x), appended so a saved mode index stays right
    private static final String[] IDS = {"system", "potential_release", "authority", "consolidation", "inferno_burst", "convergence", "dimension_jump", "dimension_sword", "core_pierce", "guardian_armour", "quick_zone", "finishing_flash"};
    private static final String[] NAMES = {"System", "Potential Release", "Authority Transfer", "Consolidation", "Inferno Burst", "Convergence", "Dimension Jump", "Dimension Sword", "Core Pierce", "Guardian Armour", "Quick Zone", "Finishing Flash"};

    public SystemLadySkill() { super(SkillType.ULTIMATE, TEXT, true); }
    @Override public UltimateClass ultimateClass() { return UltimateClass.GOD; }

    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return "system_lady." + IDS[Math.floorMod(mode, IDS.length)]; }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { int m = Math.floorMod(mode, IDS.length); return SkillMsg.mode("system_lady." + IDS[m], NAMES[m]); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (!(e instanceof ServerPlayer p) || !p.isAlive()) return;
        int m = Math.floorMod(mode, IDS.length);
        if (m < BASE) SystemService.press(p, m); else SystemService.cast(p, m - BASE);
    }
}
