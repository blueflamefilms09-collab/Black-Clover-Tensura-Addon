package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Forge Anvil (Ultimate): intentionally empty. It exists to fill the second Ultimate slot the Sage-Forge Hammer costs.
 * Lord of the Forge refuses to work without it (ForgeRules.canUse). No modes, no cost, no tick, nothing on press.
 */
public class ForgeAnvilSkill extends NUSkill {
    @Override protected int[] nameColors() { return new int[]{0xFF9A3A, 0xFFD04A}; }

    static final SkillText TEXT = SkillText.of("forge_anvil", "Forge Anvil",
            "The anvil half of the Sage-Forge Hammer. It does nothing alone, but Lord of the Forge cannot work without it. Takes one Ultimate slot.");

    public ForgeAnvilSkill() { super(SkillType.ULTIMATE, TEXT, true); }

    @Override public int getModes(ManasSkillInstance instance) { return 1; }
    @Override public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (entity instanceof net.minecraft.server.level.ServerPlayer p)
            SkillUtil.actionbar(p, SkillMsg.t("forge_anvil.idle", "The anvil holds the hammer's second slot. Use Lord of the Forge."));
    }
}
