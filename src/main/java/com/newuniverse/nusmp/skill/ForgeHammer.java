package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.relics.RelicCatalog;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.UUID;

/**
 * Binding and granting. The first player to hold an unbound Sage-Forge Hammer binds it (UUID in the stack's custom data) and learns
 * both Lord of the Forge and Forge Anvil. The skills are kept after that; they only WORK while the bound hammer is in the main hand.
 * Anyone else holding a bound hammer gets nothing. Cost: one main-hand check per player every 40 ticks.
 * Register on NeoForge.EVENT_BUS (the repo's usual @EventBusSubscriber or the mod constructor).
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = "anime_multiverse")
public final class ForgeHammer {
    private ForgeHammer() {}
    static final String OWNER = "forge_owner", OWNER_NAME = "forge_owner_name";

    public static boolean isHammer(ItemStack s) { return s.is(RelicCatalog.itemOf("sage_forge_hammer").get()); }

    public static UUID owner(ItemStack s) {
        CompoundTag t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return t.hasUUID(OWNER) ? t.getUUID(OWNER) : null;
    }

    public static boolean isOwner(ItemStack s, ServerPlayer p) { return p.getUUID().equals(owner(s)); }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 0 || !NUConfig.FORGE_SKILLS.get()) return;
        ItemStack s = p.getMainHandItem();
        if (!isHammer(s)) return;
        UUID o = owner(s);
        if (o == null) {
            CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putUUID(OWNER, p.getUUID()); t.putString(OWNER_NAME, p.getGameProfile().getName()); });
            p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.forge.bound", "The Sage-Forge Hammer binds itself to you.").withStyle(ChatFormatting.GOLD), false);
            o = p.getUUID();
        }
        if (!o.equals(p.getUUID())) {
            if (p.tickCount % 200 == 0) p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.forge.foreign", "This hammer is bound to %s. An admin can free it: /multiverse forge rebind.", ownerName(s)).withStyle(ChatFormatting.GRAY), true);
            return;
        }
        grant(p);
    }

    static String ownerName(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString(OWNER_NAME);
    }

    /** Learns both skills if missing. Server side only. */
    static void grant(ServerPlayer p) {
        Skills sk = SkillAPI.getSkillsFrom(p);
        if (sk.getSkill(NUSkills.FORGE_LORD.getId()).isEmpty())
            sk.learnSkill(NUSkills.FORGE_LORD.get().createDefaultInstance(), Component.translatableWithFallback("anime_multiverse.forge.granted", "The hammer's will is yours: Lord of the Forge.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (sk.getSkill(NUSkills.FORGE_ANVIL.getId()).isEmpty())
            sk.learnSkill(NUSkills.FORGE_ANVIL.get().createDefaultInstance(), Component.translatableWithFallback("anime_multiverse.forge.anvil", "Forge Anvil takes your second Ultimate slot.").withStyle(ChatFormatting.GRAY));
    }

    /** /multiverse forge rebind <player>: the hammer in that player's main hand is bound to them and the skills granted. Operator only. */
    @SubscribeEvent
    public static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent e) {
        e.getDispatcher().register(net.minecraft.commands.Commands.literal("multiverse").then(net.minecraft.commands.Commands.literal("forge")
            .requires(c -> c.hasPermission(2)).then(net.minecraft.commands.Commands.literal("rebind")
            .then(net.minecraft.commands.Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player()).executes(c -> {
                ServerPlayer p = net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "player");
                ItemStack s = p.getMainHandItem();
                if (!isHammer(s)) { c.getSource().sendFailure(Component.literal(p.getGameProfile().getName() + " is not holding the Sage-Forge Hammer in the main hand.")); return 0; }
                CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putUUID(OWNER, p.getUUID()); t.putString(OWNER_NAME, p.getGameProfile().getName()); });
                grant(p);
                c.getSource().sendSuccess(() -> Component.literal("Hammer bound to " + p.getGameProfile().getName() + "; Lord of the Forge and Forge Anvil granted."), true);
                return 1;
            })))));
    }
}
