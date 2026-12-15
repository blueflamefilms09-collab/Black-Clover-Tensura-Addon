package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.gacha.GachaService;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Unlimited Gacha (Unique, 6.11.0): the Gift of the anime, as a custom skill. Modes: Roll (tap one, sneak ten), Summon (the follower picked in the Collection), Collection (the screen), Recall. The work is {@link GachaService}.
 */
public class UnlimitedGachaSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("unlimited_gacha", "Unlimited Gacha",
            "Unique. Draw from the mana around you. Every roll costs magicule and gives an item from the whole mod, Tensura and the world, or, from single S rank up, a loyal follower. The richer the mana where you stand, the higher the rarity can climb, from Error to triple S.");
    private static final String[] IDS = {"roll", "summon", "collection", "recall"};
    private static final String[] NAMES = {"Roll", "Summon", "Collection", "Recall"};

    public UnlimitedGachaSkill() { super(SkillType.UNIQUE, TEXT, false); }

    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return "unlimited_gacha." + IDS[Math.floorMod(mode, IDS.length)]; }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { int m = Math.floorMod(mode, IDS.length); return SkillMsg.mode("unlimited_gacha." + IDS[m], NAMES[m]); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (e instanceof ServerPlayer p && p.isAlive()) GachaService.press(p, Math.floorMod(mode, IDS.length));
    }
}
