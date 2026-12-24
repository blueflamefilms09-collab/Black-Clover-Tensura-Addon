package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.avatarpath.AvatarGod;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathConfig;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import net.minecraft.world.entity.LivingEntity;

/** God of Avatars (Ultimate, class GOD): Creator of Avatars evolved. The same avatars, stronger, with five more modes. Modes (append-only): 6 Legion, 7 Barrage, 8 Body Swap, 9 Two Faces, 10 Convergence. */
public class GodOfAvatarsSkill extends CreatorOfAvatarsSkill {
    static final SkillText GOD_TEXT = SkillText.of("god_of_avatars", "God of Avatars",
            "Ultimate. Creator of Avatars evolved. Twelve places, six out at once, far stronger bodies, any dimension. Legion calls every avatar to your side, Barrage fires all their powers at your target, Body Swap trades places with one, Two Faces sets a Hero and a Demon King. No mind control, fear or soul attack reaches you or them.");

    public static final int LEGION = 6, BARRAGE = 7, SWAP = 8, TWO_FACES = 9, CONVERGE = 10;

    public GodOfAvatarsSkill() { super(SkillType.ULTIMATE, GOD_TEXT, true); }

    @Override public UltimateClass ultimateClass() { return UltimateClass.GOD; }

    @Override public int getModes(ManasSkillInstance instance) { return 11; }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case LEGION -> "god_of_avatars.legion";
            case BARRAGE -> "god_of_avatars.barrage";
            case SWAP -> "god_of_avatars.body_swap";
            case TWO_FACES -> "god_of_avatars.two_faces";
            case CONVERGE -> "god_of_avatars.convergence";
            default -> super.getModeId(instance, mode);
        };
    }

    @Override
    public Component getModeName(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case LEGION -> SkillMsg.mode("god_of_avatars.legion", "Legion");
            case BARRAGE -> SkillMsg.mode("god_of_avatars.barrage", "Barrage");
            case SWAP -> SkillMsg.mode("god_of_avatars.body_swap", "Body Swap");
            case TWO_FACES -> SkillMsg.mode("god_of_avatars.two_faces", "Two Faces");
            case CONVERGE -> SkillMsg.mode("god_of_avatars.convergence", "Convergence");
            default -> super.getModeName(instance, mode);
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (mode < LEGION) { super.onPressed(instance, entity, slot, mode); return; }
        if (!(entity instanceof ServerPlayer p) || !p.isAlive() || !AvatarPathConfig.enabled() || instance.onCoolDown(mode)) return;
        AvatarGod.press(p, instance, mode, price -> charge(instance, p, mode, price), seconds -> cooldown(instance, mode, seconds * 20), () -> grow(instance, p, 1));
    }
}
