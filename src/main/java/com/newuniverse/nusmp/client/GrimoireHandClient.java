package com.newuniverse.nusmp.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.charter.CharterGrimoireItem;
import com.newuniverse.nusmp.client.ui.theme.UiThemeOptions;
import com.newuniverse.nusmp.wizard.GrimoireSummonsItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 7.17.0 (player request): a size setting for grimoires held in FIRST person (client setting visual.grimoireHandScale, 1 = as before). Only the hand transform is touched: the pose is scaled about the usual
 * hand spot and vanilla's own transform follows, so nothing else changes. Client only; one translate and one scale per frame, no allocation.
 */
public final class GrimoireHandClient {
    private GrimoireHandClient() {}

    public static void init(IEventBus modBus) { modBus.addListener(GrimoireHandClient::registerExtensions); }

    static void registerExtensions(RegisterClientExtensionsEvent e) {
        IClientItemExtensions ext = new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                float s = UiThemeOptions.grimoireHandScale();
                if (s != 1f) {
                    float side = arm == HumanoidArm.RIGHT ? 1f : -1f;
                    pose.translate(side * 0.56f, -0.52f, -0.72f);        // about where a held item sits in first person
                    pose.scale(s, s, s);
                    pose.translate(side * -0.56f, 0.52f, 0.72f);
                }
                return false;                                            // vanilla's own transform still runs
            }
        };
        List<Item> items = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM)
            if ((item instanceof GrimoireItem || item instanceof CharterGrimoireItem || item instanceof GrimoireSummonsItem) && !e.isItemRegistered(item)) items.add(item);
        if (!items.isEmpty()) ClientExt.register(e, ext, items.toArray(new Item[0]));
    }
}
