package com.newuniverse.nusmp.skill.pact;

import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The Storage mode of Silver Tongue (135 slots; Mephisto 243, and it takes over the old content) and of Client Under Contract: the goods that wait for you. Opens as a chest of up to 6 rows; pressing the mode again shows
 * the next page. The content lives in {@link PactStore.Player#storage} (one SNBT string per slot), is written back on every change, and exists once per player (keyed by UUID), so nothing can be duplicated by two screens.
 * Deviation from the pack, said plainly: a slot holds a normal stack (64), not 256 / 512; that needs its own slot class and menu.
 */
final class PactStorage {
    private PactStorage() {}

    static int slots(ServerPlayer p) { return PactService.isUltimate(p) ? 243 : 135; }

    static void open(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        PactStore st = PactStore.get(server);
        PactStore.Player data = st.player(p.getUUID());
        int total = slots(p);
        while (data.storage.size() < total) data.storage.add("");
        int pages = (total + 53) / 54;
        int page = Math.floorMod(data.storagePage, pages);
        data.storagePage = (page + 1) % pages;
        int start = page * 54, size = Math.min(54, total - start);
        SimpleContainer c = new SimpleContainer(size);
        for (int i = 0; i < size; i++) c.setItem(i, read(server, data.storage.get(start + i)));
        c.addListener(cont -> {
            for (int i = 0; i < size; i++) data.storage.set(start + i, write(server, cont.getItem(i)));
            st.setDirty();
        });
        Component title = Component.literal("Storage " + (page + 1) + "/" + pages);
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> size == 54 ? ChestMenu.sixRows(id, inv, c) : ChestMenu.threeRows(id, inv, c), title));
    }

    private static ItemStack read(MinecraftServer server, String s) {
        if (s == null || s.isEmpty()) return ItemStack.EMPTY;
        try { return ItemStack.parseOptional(server.registryAccess(), TagParser.parseTag(s)); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException | RuntimeException e) { return ItemStack.EMPTY; }
    }

    private static String write(MinecraftServer server, ItemStack s) {
        return s.isEmpty() ? "" : s.saveOptional(server.registryAccess()).toString();
    }
}
