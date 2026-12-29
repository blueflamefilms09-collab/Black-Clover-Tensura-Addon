package com.newuniverse.nusmp.skill.pact;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/** The guide book every new deal maker (and every new client under contract) gets once: a vanilla written book that explains the skill from start to finish. */
public final class PactGuide {
    private PactGuide() {}

    private static final String[] MAKER = {
            "SILVER TONGUE\n\nA deal maker. You write a contract, hand it over, and when the other player signs, everything in it changes hands at once.\n\nPress the skill key to open the scroll.",
            "MAKE A DEAL\n\nPick what THEY GIVE and what THEY GET: skills (copy, lend or give), items, a share of an attribute, deal power. Switch on a time limit, no violence, a way out, one time, or a task.\n\nPress Write the book.",
            "THE BOOK\n\nYour name is written in and the book lies in your hand. What you promise is locked away. Hand it over: throw it, or right click it on a player. They read it (right click) and sign or refuse.",
            "SIGNING\n\nThe server checks everything again. If anything is wrong nothing changes. A very bad deal for them shows a warning page first. A deal with a time limit ends by itself and both keep their word.",
            "BREAKING\n\nA partner who breaks a deal is warned once, then the deal breaks: you keep everything and they owe you a debt, paid from a quarter of the magicule they earn. You can never break a deal.",
            "GROWING\n\nEvery signed deal makes you stronger and teaches you: ten deals master Silver Tongue. Only three deals with the same partner count.\n\nThe tricks open on the Tricks page as your mastery grows.",
            "MEPHISTO\n\nMaster Silver Tongue, keep at least ten counted deals and reach 1,000,000 max magicule: it becomes Mephisto, Maestro of Bargains, with War, Law and Stage powers.",
            "THE VOICE\n\nOpen Voice ? on the scroll to pick D'Arby, Akeno or Master Wu, English or Japanese, and the loudness. Admins can test everything with /pact."};

    private static final String[] CLIENT = {
            "CLIENT UNDER CONTRACT\n\nYou signed a deal. This skill shows what you gave and got, and how long it runs.\n\nPress the skill key to open your contracts.",
            "ENDING A DEAL\n\nOnly deals with a way out for you can be ended, or both of you must agree. A broken promise gets one warning, then the deal breaks and you owe a debt.\n\nWhen your last deal is over, this skill leaves you."};

    public static ItemStack book(boolean maker) {
        List<Filterable<Component>> pages = new ArrayList<>();
        for (String p : maker ? MAKER : CLIENT) pages.add(Filterable.passThrough(Component.literal(p)));
        ItemStack b = new ItemStack(Items.WRITTEN_BOOK);
        b.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(maker ? "How Silver Tongue works" : "Your contracts"), "The Silver Tongue", 0, pages, true));
        return b;
    }

    /** Once per player and kind. */
    public static void give(ServerPlayer p, PactStore st, boolean maker) {
        PactStore.Player d = st.player(p.getUUID());
        if (maker ? d.guideMaker : d.guideClient) return;
        if (maker) d.guideMaker = true; else d.guideClient = true;
        st.setDirty();
        p.getInventory().placeItemBackInInventory(book(maker));
        p.displayClientMessage(Component.literal("A guide book is in your inventory."), true);
    }
}
