package com.newuniverse.nusmp.client.ui;

import com.newuniverse.nusmp.multiverse.MenuCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** The client half of {@code /multiverse menu}: the screens that need nothing from the server. */
public final class MenuDoors {
    private MenuDoors() {}

    public static void register() { MenuCommand.clientOpen = MenuDoors::open; }

    private static void open(String name) {
        Minecraft mc = Minecraft.getInstance(); if (mc.player == null) return;
        Screen s = switch (name) {
            case "hub" -> new com.newuniverse.nusmp.client.hub.MultiverseHubScreen(null);
            case "codex" -> new CodexScreen(null);
            case "wiki" -> new com.newuniverse.nusmp.client.ui.codex.WikiBookScreen(null, "");
            case "compat" -> new com.newuniverse.nusmp.client.compat.CompatCodexScreen(null);
            case "engravings" -> { com.newuniverse.nusmp.client.engraving.EngravingCodexClient.open(); yield null; }
            case "kingdoms" -> new com.newuniverse.nusmp.client.multiverse.FourKingdomsScreen(null);
            case "status" -> new com.newuniverse.nusmp.client.multiverse.MultiverseStatusScreen(null);
            case "beasts" -> new com.newuniverse.nusmp.client.multiverse.MultiverseStatusScreen(null, true);
            case "gacha_pool" -> new com.newuniverse.nusmp.client.gacha.GachaPoolScreen(null);
            case "summoner" -> new com.newuniverse.nusmp.client.summoner.SummonerScreen();
            case "weapon_book" -> new com.newuniverse.nusmp.client.heroweapon.forms.WeaponBookScreen();
            case "order_wheel" -> { com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(false); yield null; }
            case "order_book" -> { com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(true); yield null; }
            case "system_edit" -> new com.newuniverse.nusmp.client.mega.system.SystemEditScreen(null);
            case "system_stats" -> new com.newuniverse.nusmp.client.mega.system.SystemStatsScreen(null);
            case "cloak_table" -> new com.newuniverse.nusmp.client.cloak.CloakScreen(net.minecraft.client.Minecraft.getInstance().player.blockPosition());
            case "gui_size" -> new GuiSizeScreen(null, null);
            case "gui_move" -> new com.newuniverse.nusmp.client.ui.move.GuiMoveScreen(null);
            default -> null;
        };
        if (s != null) mc.setScreen(s);
    }
}
