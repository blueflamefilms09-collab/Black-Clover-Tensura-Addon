package com.newuniverse.nusmp.devil;

import com.newuniverse.nusmp.devil.dual.DevilOwnership;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/**
 * Why (6.36.0, owner request): a devil that calls a player no longer talks for 30 seconds and is gone. It leaves a Contract Offer, a written book that stays in the inventory for an hour; every 20 minutes
 * a chat line reminds the player ("a contract is waiting"), with an [Open] button. Opening it (right-click the book, the button or {@code /devil offer}) opens the usual signing offer
 * ({@link DevilRituals#callOffer}); {@code /devil offer decline} drops it. Players who already have a devil are called too (the double contract) when their capacity allows it ({@link DevilMerge#capacityRefusal}).
 * State is per player in persistent data (devil id, time made, time of the last reminder), so it survives logout and nothing is static. Cost: nothing between sweeps; the once-a-minute sweep of {@link DevilCalling}
 * reads three tags per player; one chat line per player every 20 minutes; one inventory pass only when an offer is removed. Server side only (no client class).
 */
public final class DevilOfferHold {
    private DevilOfferHold() {}

    static final String ID = "anime_multiverse_devil_held", AT = "anime_multiverse_devil_held_at", REMIND = "anime_multiverse_devil_held_remind", TAG = "anime_multiverse_devil_offer";

    public static boolean holding(ServerPlayer p) { return !p.getPersistentData().getString(ID).isEmpty(); }

    /** A devil leaves its offer: the book, a chat line, the clocks. False when the player already holds one. */
    static boolean hold(ServerPlayer p, WorldDevil d, long now) {
        if (holding(p)) return false;
        CompoundTag t = p.getPersistentData();
        t.putString(ID, d.id());
        t.putLong(AT, now);
        t.putLong(REMIND, now);
        p.getInventory().placeItemBackInInventory(book(d));
        p.sendSystemMessage(Component.literal(cap(d.name()) + " has left you a contract offer. It stays for " + DevilCallingRules.HOLD_MINUTES + " minutes.").withColor(d.color() | 0x404040).withStyle(ChatFormatting.ITALIC));
        p.sendSystemMessage(line(d));
        return true;
    }

    /** The once-a-minute sweep: expiry, the 20 minute reminder, and clearing an offer whose devil was signed meanwhile. */
    static void tick(ServerPlayer p, long now) {
        CompoundTag t = p.getPersistentData();
        String id = t.getString(ID);
        if (id.isEmpty()) return;
        long at = t.getLong(AT);
        if (at > now) { t.putLong(AT, now); t.putLong(REMIND, now); return; }                       // a world that went back in time must not freeze the offer
        WorldDevil d = WorldDevil.byId(id);
        DevilContract c = DevilStore.peek(p);
        boolean signed = c != null && c.hasContract() && id.equals(c.devil);
        if (d == null || signed || DevilCallingRules.heldExpired(at, now) || !DevilConfig.callingOn()) {
            clear(p);
            if (d != null && !signed) p.sendSystemMessage(Component.literal(cap(d.name()) + " grew tired of waiting: the contract offer is gone.").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (c != null && DevilRituals.offerOpen(c, now)) return;                                    // the window is open: no reminder on top of it
        if (!DevilCallingRules.remindDue(t.getLong(REMIND), now)) return;
        t.putLong(REMIND, now);
        p.sendSystemMessage(Component.literal("You have a contract available from " + cap(d.name()) + " (" + DevilCallingRules.minutesLeft(at, now) + " minutes left). Would you like to accept it?").withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(line(d));
    }

    /** Open the held offer: the usual signing offer (30 second window, terms panel). The offer stays held until it is signed, declined or runs out. */
    public static boolean open(ServerPlayer p) {
        String id = p.getPersistentData().getString(ID);
        WorldDevil d = id.isEmpty() ? null : WorldDevil.byId(id);
        if (d == null) { p.sendSystemMessage(Component.literal("No devil has left you an offer.").withStyle(ChatFormatting.RED)); return false; }
        DevilContract c = DevilStore.of(p);
        long now = DevilContracts.time(p);
        if (DevilRituals.offerOpen(c, now)) { p.sendSystemMessage(Component.literal("An offer is already open: [Sign] or [Refuse] it.").withStyle(ChatFormatting.RED)); return false; }
        String full = DevilMerge.capacityRefusal(p, d);
        if (full != null) { p.sendSystemMessage(Component.literal(cap(d.name()) + " cannot be signed now: " + full + ".").withStyle(ChatFormatting.RED)); return false; }
        if (!DevilOwnership.verdict(p.getServer(), d.id(), p.getUUID()).mayTake) { p.sendSystemMessage(Component.literal(cap(d.name()) + " is bound to someone else now.").withStyle(ChatFormatting.RED)); clear(p); return false; }
        return DevilRituals.callOffer(p, d);
    }

    /** {@code /devil offer decline}: the offer is dropped and the book taken back. */
    public static boolean decline(ServerPlayer p) {
        if (!holding(p)) { p.sendSystemMessage(Component.literal("No devil has left you an offer.").withStyle(ChatFormatting.RED)); return false; }
        clear(p);
        p.sendSystemMessage(Component.literal("You turned the contract offer down.").withStyle(ChatFormatting.GRAY));
        return true;
    }

    static void clear(ServerPlayer p) {
        CompoundTag t = p.getPersistentData();
        t.remove(ID); t.remove(AT); t.remove(REMIND);
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.WRITTEN_BOOK) && isOffer(s)) inv.setItem(i, ItemStack.EMPTY);
        }
    }

    static boolean isOffer(ItemStack s) {
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        return cd != null && !cd.copyTag().getString(TAG).isEmpty();
    }

    /** Right-click on the offer book (server side): the book does not open, the offer does. */
    static void onUse(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !e.getItemStack().is(Items.WRITTEN_BOOK) || !isOffer(e.getItemStack())) return;
        e.setCanceled(true);
        if (!holding(p)) { clear(p); return; }                                                      // a stale book (another world, an old offer): it goes
        open(p);
    }

    /** Admin test ({@code /devil offer give <player> <devil>}): leave the offer at once (replaces a held one). 1 = done, 0 = unknown devil. */
    static int adminGive(ServerPlayer p, String devilId, net.minecraft.commands.CommandSourceStack src) {
        WorldDevil d = WorldDevil.byId(devilId);
        if (d == null) { src.sendFailure(Component.literal("Unknown devil: " + devilId)); return 0; }
        clear(p);
        hold(p, d, DevilContracts.time(p));
        src.sendSuccess(() -> Component.literal("Left a contract offer from " + d.name() + " for " + p.getName().getString() + "."), true);
        return 1;
    }

    /** Admin test ({@code /devil offer age <player> <minutes>}): make the held offer that many minutes old, to test the reminder (20) and the expiry (60) without waiting. */
    static int adminAge(ServerPlayer p, int minutes, net.minecraft.commands.CommandSourceStack src) {
        if (!holding(p)) { src.sendFailure(Component.literal(p.getName().getString() + " holds no offer.")); return 0; }
        long now = DevilContracts.time(p), back = minutes * 1200L;
        p.getPersistentData().putLong(AT, Math.max(1, now - back));
        p.getPersistentData().putLong(REMIND, Math.max(1, now - back));
        src.sendSuccess(() -> Component.literal("The offer is now " + minutes + " minutes old; the next sweep (under a minute) reminds or expires it."), true);
        return 1;
    }

    private static MutableComponent line(WorldDevil d) {
        MutableComponent l = Component.literal("  ");
        l.append(Component.literal("[Open]").withStyle(s -> s.withColor(ChatFormatting.DARK_RED).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/devil offer"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Hear the offer and read its terms.")))));
        l.append(Component.literal("   "));
        l.append(Component.literal("[Decline]").withStyle(s -> s.withColor(ChatFormatting.GRAY).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/devil offer decline"))));
        return l;
    }

    private static ItemStack book(WorldDevil d) {
        String text = cap(d.name()) + ", " + d.title() + " (" + d.world().label + ")\n\nA " + d.tier().key() + " devil of " + d.attribute().key().replace('_', ' ')
                + " offers you a contract.\n\nPrice: " + DevilRituals.priceText(d) + "\n\nRight-click this book to hear the offer, or type /devil offer. It fades after " + DevilCallingRules.HOLD_MINUTES + " minutes.";
        ItemStack b = new ItemStack(Items.WRITTEN_BOOK);
        b.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Contract Offer"), "The Devil", 0, List.of(Filterable.passThrough(Component.literal(text))), true));
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG, d.id());
        b.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return b;
    }

    private static String cap(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
}
