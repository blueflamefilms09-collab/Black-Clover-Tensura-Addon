package com.newuniverse.nusmp.relics.order;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.relics.RelicCatalog;
import com.newuniverse.nusmp.relics.RelicDef;
import com.newuniverse.nusmp.relics.RelicSlot;
import com.newuniverse.nusmp.relics.Relics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.UUID;

/**
 * The self-test {@code relic.order.worn_sync} (CI server smoke test): the Order takes a worn duplicate while the wearer has a chest open. The game syncs only the open menu, and a client with a
 * menu open ignores slot packets of its own inventory menu, so the removal must reach it by the packet that writes straight into the inventory (container id -2).
 */
final class OrderSyncSelfTests {
    private OrderSyncSelfTests() {}

    private static final int HEAD = Inventory.INVENTORY_SIZE + 3, HEAD_MENU_SLOT = 5;

    static void register() { SelfTests.register("relic.order.worn_sync", OrderSyncSelfTests::wornSync); }

    static SelfTests.Result wornSync(MinecraftServer server) {
        UniqueLedger ledger = UniqueLedger.get(server);
        RelicDef def = Relics.all().stream().filter(d -> d.slot() == RelicSlot.HEAD && !d.isAdopted() && OrderRelics.unique(d) && ledger.entry(d.id()) == null).findFirst().orElse(null);
        if (def == null) return SelfTests.Result.fail("every unique head relic is in the ledger already");
        ItemStack copy = new ItemStack(RelicCatalog.itemOf(def.id()).get());
        long tick = server.overworld().getGameTime();
        FakePlayer p = SelfTests.player(server.overworld(), "relic_order", 0, 200, 0);
        ServerGamePacketListenerImpl before = p.connection;
        ItemStack[] client = {copy.copy()};                                                  // what the wearer's own client shows on the head
        try {
            new ServerGamePacketListenerImpl(server, new Connection(PacketFlow.SERVERBOUND), p, CommonListenerCookie.createInitial(p.getGameProfile(), false)) {      // puts itself on the player
                @Override
                public void send(Packet<?> packet, PacketSendListener listener) {
                    if (packet instanceof ClientboundContainerSetSlotPacket s && s.getContainerId() == ClientboundContainerSetSlotPacket.PLAYER_INVENTORY && s.getSlot() == HEAD) client[0] = s.getItem();
                }
            };
            ledger.adopt(def.id(), UUID.randomUUID(), Spot.player(p), tick, true);            // the valid copy is another one
            p.getInventory().setItem(HEAD, copy.copy());
            p.inventoryMenu.sendAllDataToRemote();
            p.containerMenu = ChestMenu.threeRows(97, p.getInventory(), new SimpleContainer(27));

            RelicScanner.Job j = RelicScanner.forPlayer(RelicScanner.Run.STRIP, p);           // what the Order runs on a holder; a stand-in is not in the player list
            RelicScanner.runAll(server, j, tick);
            if (j.removedIds.size() != 1 || !p.getInventory().getItem(HEAD).isEmpty()) return SelfTests.Result.fail(def.id() + ": the worn duplicate was not taken (" + j.removedIds + ")");
            if (!client[0].isEmpty()) return SelfTests.Result.fail(def.id() + ": taken on the server, but the wearer's client still shows it");

            // the same item put on again must be sent again: the server's note of what the client has must say "empty" too
            boolean[] sent = {false};
            p.containerMenu = p.inventoryMenu;
            p.inventoryMenu.setSynchronizer(new ContainerSynchronizer() {
                @Override public void sendInitialData(AbstractContainerMenu m, NonNullList<ItemStack> all, ItemStack carried, int[] data) {}

                @Override public void sendSlotChange(AbstractContainerMenu m, int slot, ItemStack s) { sent[0] |= slot == HEAD_MENU_SLOT && !s.isEmpty(); }

                @Override public void sendCarriedChange(AbstractContainerMenu m, ItemStack s) {}

                @Override public void sendDataChange(AbstractContainerMenu m, int id, int value) {}
            });
            p.getInventory().setItem(HEAD, copy.copy());
            p.inventoryMenu.broadcastChanges();
            if (!sent[0]) return SelfTests.Result.fail(def.id() + ": put on again after the visit, the wearer's client is not told");
            return SelfTests.Result.ok(def.id() + ": taken off the head with a chest open, the wearer's client shows it empty");
        } finally {
            p.connection = before;
            p.containerMenu = p.inventoryMenu;
            p.getInventory().clearContent();
            ledger.lose(def.id());
        }
    }
}
