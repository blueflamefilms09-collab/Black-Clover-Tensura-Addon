package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.avatarpath.AvatarPathConfig;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathSkillOps;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.subclass.ICloning;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/**
 * Creator of Avatars (Unique): one mind, many real bodies (docs/owner/handoff/avatars_path). Each body is a Tensura clone ({@link ICloning}); the avatar itself lives in
 * the world's records. Modes (append-only): 0 Make Avatar (opens the workshop), 1 Deploy, 2 Dismiss, 3 Focus/Return, 4 Orders. Sneak and press any but Make to choose which avatar.
 */
public class CreatorOfAvatarsSkill extends NUSkill implements ICloning {
    static final SkillText TEXT = SkillText.of("creator_of_avatars", "Creator of Avatars",
            "Unique. One mind, many real bodies. Make Avatar opens the workshop, where you shape a new person of its own: race, looks, name, weapon and skills, or a beast's heart to shape it around; it wakes up far away. Dismiss stores it whole, wounds and gear; Deploy brings the same one back. A destroyed avatar is gone, and its place opens again only after seven days. Possess puts you inside one: your body waits where you left it, and a blow to it pulls you back. Watch steers one from afar. Orders: follow, hold, guard, retreat. Sneak and press Deploy to choose. Avatar Menu shows your avatars, their quests, a map, the ladder bought with Karma, traits, Cloud and Projection.");

    public static final int MAKE = 0, DEPLOY = 1, DISMISS = 2, FOCUS = 3, ORDERS = 4, WEB = 5;

    public CreatorOfAvatarsSkill() { super(SkillType.UNIQUE, TEXT); }

    protected CreatorOfAvatarsSkill(SkillType type, SkillText text, boolean ultimate) { super(type, text, ultimate); }

    @Override public int getModes(ManasSkillInstance instance) { return 6; }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return "creator_of_avatars." + switch (mode) { case DEPLOY -> "deploy"; case DISMISS -> "dismiss"; case FOCUS -> "focus"; case ORDERS -> "orders"; case WEB -> "mind_web"; default -> "make_avatar"; };
    }

    @Override
    public Component getModeName(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case DEPLOY -> SkillMsg.mode("creator_of_avatars.deploy", "Deploy");
            case DISMISS -> SkillMsg.mode("creator_of_avatars.dismiss", "Dismiss");
            case FOCUS -> SkillMsg.mode("creator_of_avatars.focus", "Possess / Return");
            case ORDERS -> SkillMsg.mode("creator_of_avatars.orders", "Orders");
            case WEB -> SkillMsg.mode("creator_of_avatars.mind_web", "Avatar Menu");
            default -> SkillMsg.mode("creator_of_avatars.make_avatar", "Make Avatar");
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive()) return;
        if (!AvatarPathConfig.enabled()) {
            p.displayClientMessage(SkillMsg.t("avatarpath.off", "Creator of Avatars is switched off on this server."), true);
            return;
        }
        if (instance.onCoolDown(mode)) return;
        AvatarPathSkillOps.press(p, instance, mode, price -> charge(instance, p, mode, price), seconds -> cooldown(instance, mode, seconds * 20), () -> grow(instance, p, 1));
    }

    /** The price of a making from the Mind Web, paid the skill's way. */
    public static boolean spend(ManasSkillInstance instance, ServerPlayer p, double price) {
        return charge(instance, p, MAKE, price);
    }

    public static void practice(ManasSkillInstance instance, ServerPlayer p) {
        grow(instance, p, 1);
    }

    @Override
    public void onCloneTick(CloneEntity clone, LivingEntity owner) {
        AvatarPathSkillOps.cloneTick(clone);
    }

    public static void forget(UUID player) {
        com.newuniverse.nusmp.skill.avatarpath.AvatarActions.forget(player);
    }
}
