package com.newuniverse.nusmp.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.newuniverse.nusmp.item.MagicWeaponItem;
import com.newuniverse.nusmp.item.WeaponClickRules;
import com.newuniverse.nusmp.item.WeaponClicks;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Why: Better Combat drops the use key while a swing winds up or recharges (its mixin cancels the use at the head), so a tap right after a blow was lost. With a magic weapon in the main hand
 * the tap is offered again each tick until the game takes it, for one second at most.
 */
public final class WeaponClickKeeper {
    private WeaponClickKeeper() {}

    private static int pending;

    public static void init() {
        if (!ModList.get().isLoaded("bettercombat")) return;
        NeoForge.EVENT_BUS.addListener((InputEvent.MouseButton.Post e) -> { if (e.getAction() == InputConstants.PRESS && use().matchesMouse(e.getButton())) pressed(); });
        NeoForge.EVENT_BUS.addListener((InputEvent.Key e) -> { if (e.getAction() == InputConstants.PRESS && use().matches(e.getKey(), e.getScanCode())) pressed(); });
        NeoForge.EVENT_BUS.addListener((InputEvent.InteractionKeyMappingTriggered e) -> { if (e.isUseItem()) pending = 0; });      // the game took it
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
    }

    private static KeyMapping use() { return Minecraft.getInstance().options.keyUse; }

    private static boolean weaponInHand() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.screen == null && !mc.player.isUsingItem() && mc.player.getMainHandItem().getItem() instanceof MagicWeaponItem;
    }

    private static void pressed() { pending = weaponInHand() && WeaponClicks.on() ? WeaponClickRules.KEEP_TICKS : 0; }

    private static void tick() {
        if (pending <= 0) return;
        if (!weaponInHand()) { pending = 0; return; }
        pending--;
        if (!use().isDown()) KeyMapping.click(use().getKey());      // a held key is repeated by the game itself
    }
}
