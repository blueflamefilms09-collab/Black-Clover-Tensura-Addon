package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.client.grimoire.GrimoireFloatClient;
import com.newuniverse.nusmp.grimoire.CanonBook;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The grimoire scene of the CI screenshot run (commit token [shot-grimoires]): the book at the hip, opening, open from every side, in the hand and in the inventory. CI only, client only. */
final class GrimoireShots {
    private GrimoireShots() {}

    private static final String[] BOOKS = {"fuegoleon", "yuno", "asta", "mars", "julius", "FLAME:WATER", "ICE:LIGHTNING", "EYE:BRIAR"};
    private static int step = -1, near;

    /** Fills the inventory with 36 of the redrawn books, from number {@code from} on: the named owners' first, then the magics'. */
    private static void great(Player p, int from) {
        var books = new java.util.ArrayList<ItemStack>();
        for (CanonBook c : CanonBook.values()) books.add(GrimoireItem.createCanon(c));
        for (MagicType m : MagicType.values()) {
            var d = com.newuniverse.nusmp.grimoire.CloverDesign.ofMagic(m.name());
            if (d != null && d.great()) books.add(GrimoireItem.createUnbound(GrimoireCover.THREE_LEAF, m, null));
        }
        for (int i = 0; i < 36; i++) p.getInventory().items.set(i, from + i < books.size() ? books.get(from + i) : ItemStack.EMPTY);
    }

    /** The page id of spell {@code n} of a book. */
    private static String spell(ItemStack b, int n) {
        var book = com.newuniverse.nusmp.skill.NUSkills.bookFor(MagicType.byName(GrimoireItem.data(b).getString("Magic")));
        return book == null ? "" : book.getModeId(null, n);
    }

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++, id = p.getId(), book = s / 10;
        if (s < 0) {
            for (String c : new String[]{"clear @s", "kill @e[type=!minecraft:player]", "tp @s 150 -60 150 0 0", "time set noon", "gamerule doDaylightCycle false"}) mc.player.connection.sendCommand(c);
            mc.options.hideGui = true;
            mc.getWindow().setWindowed(1920, 1080);                              // sharp pictures, the book big in them
            mc.resizeDisplay();
            mc.options.fov().set(36);
            return 80;
        }
        if (book < BOOKS.length) {
            CanonBook canon = CanonBook.byId(BOOKS[book]);
            ItemStack b = canon != null ? GrimoireItem.createCanon(canon) : GrimoireItem.createUnbound(book % 2 == 0 ? GrimoireCover.THREE_LEAF : GrimoireCover.FOUR_LEAF, MagicType.byName(BOOKS[book].split(":")[0]), null);
            if (BOOKS[book].contains(":")) GrimoireItem.setFusion(b, BOOKS[book], "");
            String n = "system_grim_" + book + "_" + BOOKS[book].replace(':', '_') + "_";
            switch (s % 10) {
                case 0 -> { GrimoireFloatClient.receive(id, ItemStack.EMPTY, ""); GrimoireFloatClient.receiveHip(id, b); ClientShot.closeScreen(mc); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); mc.options.fov().set(36); return 50; }
                case 1 -> { ClientShot.shot(mc, n + "0_hip"); GrimoireFloatClient.receive(id, b, spell(b, 0)); return 18; }
                case 2 -> { ClientShot.shot(mc, n + "1_opening"); return 14; }
                case 3 -> { ClientShot.shot(mc, n + "2_pages"); return 40; }
                case 4 -> { ClientShot.shot(mc, n + "3_open"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); return 10; }
                case 5 -> { ClientShot.shot(mc, n + "4_front"); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(70); return 10; }
                case 6 -> {
                    ClientShot.shot(mc, n + new String[]{"5_own_view", "8_pulled_in", "9_pushed_away"}[near]);
                    if (book == 0 && near < 2) {                                 // the first book also as near and as far as the keys = and - can bring it
                        com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.distance(near++ == 0 ? 0.6f : 2f);
                        step--;
                        return 10;
                    }
                    near = 0;
                    com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.distance(1f);
                    GrimoireFloatClient.flip(id, false, spell(b, 1));
                    return 6;
                }
                case 7 -> { ClientShot.shot(mc, n + "6_spell_change"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); mc.options.fov().set(36); GrimoireFloatClient.receive(id, ItemStack.EMPTY, ""); return 5; }
                case 8 -> { ClientShot.shot(mc, n + "7_closing"); return 30; }
                default -> { if (book == 2) mc.player.connection.sendCommand("time set midnight"); return 5; }
            }
        }
        switch (s - 10 * BOOKS.length) {
            case 0 -> {
                mc.player.connection.sendCommand("time set noon");
                MagicType[] all = MagicType.values();
                GrimoireCover[] covers = GrimoireCover.values();
                for (int i = 0; i < 36; i++) {
                    ItemStack b = GrimoireItem.createUnbound(covers[i % covers.length], all[i * 3 % all.length], null);
                    int n = i;
                    net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, b, t -> { t.putInt(GrimoireItem.CONDITION, n / 9); t.putInt("Social", n / 9); t.putInt("LookSeed", n * 7919 + 1); });
                    p.getInventory().items.set(i, b);
                }
                p.setItemInHand(InteractionHand.MAIN_HAND, GrimoireItem.createCanon(CanonBook.byId("fuegoleon")));
                mc.getWindow().setWindowed(1280, 720);                       // a real screen's size: a slot is 48 dots, as most players see it
                mc.options.guiScale().set(3);
                mc.resizeDisplay();
                mc.setScreen(new InventoryScreen(p));
                return 60;
            }
            case 1 -> { ClientShot.shot(mc, "system_grim_9_inventory"); great(p, 0); return 60; }                      // the redrawn covers, then the same books with visual.greatCovers off
            case 2 -> { ClientShot.shot(mc, "system_grim_9_great_a"); great(p, 36); return 60; }
            case 3 -> { ClientShot.shot(mc, "system_grim_9_great_b"); com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.showGreatCovers(false); return 60; }
            case 4 -> { ClientShot.shot(mc, "system_grim_9_great_b_off"); com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.showGreatCovers(true); com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.showClover(false); return 60; }
            case 5 -> { ClientShot.shot(mc, "system_grim_9_great_b_classic"); com.newuniverse.nusmp.grimoire.GrimoireRevampConfig.showClover(true); ClientShot.closeScreen(mc); return 60; }      // the first books of the mod, to compare
            case 6 -> { ClientShot.shot(mc, "system_grim_9_hand_front"); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; mc.options.fov().set(70); return 15; }
            case 7 -> {                                                              // the four crafted Reinforcement spells: the items, their pages in a book, the strongest one cast
                ClientShot.shot(mc, "system_grim_9_hand_own");
                for (int i = 0; i < 36; i++) p.getInventory().items.set(i, i < 4 ? new ItemStack(com.newuniverse.nusmp.item.NUItems.REINFORCEMENT_PAGES.get(i).get()) : ItemStack.EMPTY);
                mc.player.connection.sendCommand("anime_multiverse grimoire crafted @s give all");
                mc.setScreen(new InventoryScreen(p));
                return 40;
            }
            case 8 -> { ClientShot.shot(mc, "system_grim_10_crafted_items"); ClientShot.closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); return 5; }
            case 9, 10, 11, 12 -> {
                int k = s - 10 * BOOKS.length - 9;
                if (k > 0) ClientShot.shot(mc, "system_grim_10_crafted_page_" + k);
                GrimoireFloatClient.receive(id, GrimoireItem.createUnbound(GrimoireCover.FOUR_LEAF, MagicType.FLAME, null), com.newuniverse.nusmp.book.CraftedSpells.Metal.values()[k].pageId());
                return k == 0 ? 80 : 50;
            }
            case 13 -> {
                ClientShot.shot(mc, "system_grim_10_crafted_page_4");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.player.connection.sendCommand("anime_multiverse grimoire show @s FLAME reinforce_hihiirokane");
                return 12;
            }
            default -> { ClientShot.shot(mc, "system_grim_10_crafted_cast"); return 0; }
        }
    }
}
