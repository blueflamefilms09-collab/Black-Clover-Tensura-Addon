package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.relics.Attune;
import com.newuniverse.nusmp.relics.RelicCatalog;
import com.newuniverse.nusmp.relics.Relics;
import com.newuniverse.nusmp.relics.djinn.DjinnItems;
import com.newuniverse.nusmp.relics.djinn.VesselAccess;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The Djinn scene of the CI screenshot run (commit token [shot-djinn]): seals, then every phase of a few Djinns with the HUD panel, light and dark. CI only, client only.
 * In survival: a creative player is never given the Djinn weapon. */
final class DjinnShots {
    private DjinnShots() {}

    private static final String[] DJINNS = {"baal", "amon", "vinea", "zepar", "agares"};
    private static final int STEPS = 14;
    private static int step = -1;

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        if (s < 0) {
            run(mc, p, "gamemode survival @s", "effect give @s minecraft:resistance infinite 4 true", "clear @s", "kill @e[type=!minecraft:player]", "tp @s 150 -60 150 0 0", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear");
            ClientShot.onServer(mc, p, sp -> { for (int i = 0; i < 36; i++) sp.getInventory().items.set(i, i < DjinnItems.allSeals().size() ? new ItemStack(DjinnItems.allSeals().get(i).get()) : ItemStack.EMPTY); });
            return 80;
        }
        if (s == 0) { mc.setScreen(new InventoryScreen(p)); return 40; }
        if (s == 1) { ClientShot.shot(mc, "system_djinn_0_seals"); mc.setScreen(null); return 10; }
        int i = (s - 2) / STEPS;
        if (i >= DJINNS.length) return 0;
        String id = DJINNS[i], n = "system_djinn_" + (i + 1) + "_" + id + "_";
        switch ((s - 2) % STEPS) {
            case 0 -> { mc.options.hideGui = false; ClientShot.onServer(mc, p, DjinnShots::vessel); return 20; }
            case 1 -> { run(mc, p, "multiverse djinn reset " + id, "multiverse djinn grant @s " + id + " bind", "multiverse djinn phase 1"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); return 60; }
            case 2 -> { ClientShot.shot(mc, n + "1_lesser"); run(mc, p, "multiverse djinn phase 2"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 80; }
            case 3 -> { ClientShot.shot(mc, n + "2_half_front"); mc.options.setCameraType(CameraType.FIRST_PERSON); return 15; }
            case 4 -> { ClientShot.shot(mc, n + "3_half_own_view"); run(mc, p, "multiverse djinn phase 3"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 20; }
            case 5 -> { ClientShot.shot(mc, n + "4_full_change"); return 80; }
            case 6 -> { ClientShot.shot(mc, n + "5_full_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); return 15; }
            case 7 -> { ClientShot.shot(mc, n + "6_full_back"); run(mc, p, "multiverse djinn phase 4"); return 40; }
            case 8 -> { ClientShot.shot(mc, n + "7_extreme_charge"); return 28; }
            case 9 -> { ClientShot.shot(mc, n + "8_extreme_cast"); return 60; }
            case 10 -> { run(mc, p, "multiverse djinn phase 0", "multiverse djinn dark on", "multiverse djinn phase 1", "multiverse djinn phase 2", "multiverse djinn phase 3"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 100; }
            case 11 -> { ClientShot.shot(mc, n + "9_dark_full"); run(mc, p, "multiverse djinn phase 0", "multiverse djinn dark off"); return 40; }
            case 12 -> { run(mc, p, "multiverse djinn release"); return 20; }
            default -> { return 5; }
        }
    }

    /** A free vessel, attuned, in the main hand. */
    private static void vessel(ServerPlayer sp) {
        if (VesselAccess.isVessel(sp.getMainHandItem())) return;                                    // one vessel for all: a second copy calls the God of Order
        sp.getInventory().clearContent();
        for (var d : Relics.all()) {
            if (d.isPairHalf()) continue;
            ItemStack stack = RelicCatalog.newStack(d);
            if (!VesselAccess.isVessel(stack)) continue;
            sp.setItemInHand(InteractionHand.MAIN_HAND, stack);
            Attune.bind(sp, stack);
            return;
        }
    }

    private static void run(Minecraft mc, Player p, String... commands) {
        ClientShot.onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), c); });
    }
}
