package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.blackcat.BlackCatAwakening;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Why: the Black Celestial Tiger's intrinsic black lightning. This is only the skill slot (three modes, waits, icon); the rules are in {@link BlackCatAwakening}. */
public class BlackThunderSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("black_thunder_awakening", "Black Thunder Awakening",
            "Intrinsic. Awaken the black lightning: speed, power and arcs on every hit. While awakened: Blackbolt Step and Thunder Fang.");

    public BlackThunderSkill() { super(SkillType.INTRINSIC, TEXT, false); }

    @Override public int getModes(ManasSkillInstance instance) { return 3; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), 3); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return mode == 1 ? "black_thunder.step" : mode == 2 ? "black_thunder.fang" : "black_thunder.awaken"; }

    @Override
    public Component getModeName(ManasSkillInstance i, int mode) {
        return mode == 1 ? SkillMsg.mode("black_thunder.step", "Blackbolt Step") : mode == 2 ? SkillMsg.mode("black_thunder.fang", "Thunder Fang") : SkillMsg.mode("black_thunder.awaken", "Awaken");
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (entity instanceof ServerPlayer player && player.isAlive()) BlackCatAwakening.press(player, instance, mode);
    }

    /** Starts a mode's wait (ticks). */
    public static void rest(ManasSkillInstance instance, int mode, int ticks) { cooldown(instance, mode, ticks); instance.markDirty(); }
}
