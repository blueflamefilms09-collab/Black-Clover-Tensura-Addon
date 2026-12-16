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
            "Unique. The Gift in its first, clumsy form: draw from the mana around you. Every roll costs magicule (double at this stage) and gives an item from the whole mod, Tensura and the world, or, from single S rank up, a loyal follower. "
                    + "At this stage the best you can draw is single S, you can command two followers and they are weaker. Master it and it evolves into the Ultimate, where the whole ladder opens, ten-rolls cost little and followers grow stronger.");
    static final SkillText ULTIMATE_TEXT = SkillText.of("unlimited_gacha_ultimate", "Unlimited Gacha, Unbound",
            "Ultimate. The Gift unbound: the whole rarity ladder from Error to Genesis is open, a ten-roll costs only three rolls' price, up to six followers answer you (two of the highest ranks) and they fight stronger. "
                    + "Mana density still decides how high a place can give.");
    private static final String[] IDS = {"roll", "summon", "collection", "recall"};
    private static final String[] NAMES = {"Roll", "Summon", "Collection", "Recall"};

    private final String modePrefix;

    public UnlimitedGachaSkill() { super(SkillType.UNIQUE, TEXT, false); modePrefix = "unlimited_gacha"; }

    /** The Ultimate stage (id unlimited_gacha_ultimate): the same four modes, the stage numbers come from GachaStageRules. */
    protected UnlimitedGachaSkill(boolean ultimateStage) { super(SkillType.ULTIMATE, ULTIMATE_TEXT, true); modePrefix = "unlimited_gacha_ultimate"; }

    public static UnlimitedGachaSkill ultimate() { return new UnlimitedGachaSkill(true); }

    @Override public int getModes(ManasSkillInstance i) { return IDS.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), IDS.length); }
    @Override public String getModeId(ManasSkillInstance i, int mode) { return modePrefix + "." + IDS[Math.floorMod(mode, IDS.length)]; }
    @Override public Component getModeName(ManasSkillInstance i, int mode) { int m = Math.floorMod(mode, IDS.length); return SkillMsg.mode(modePrefix + "." + IDS[m], NAMES[m]); }

    @Override
    public void onPressed(ManasSkillInstance i, LivingEntity e, int key, int mode) {
        if (e instanceof ServerPlayer p && p.isAlive()) GachaService.press(p, Math.floorMod(mode, IDS.length));
    }
}
