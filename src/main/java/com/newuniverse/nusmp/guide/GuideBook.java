package com.newuniverse.nusmp.guide;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/**
 * The Multiverse Guide: a plain vanilla written book (so it opens in any client without our screens) whose pages are lang keys
 * {@code anime_multiverse.guidebook.page1..PAGES}. The crafting recipe (data/.../recipe/multiverse_guide_book.json) lists the same keys;
 * GuideBookPagesTest keeps the two in step. Server side, one stack built on demand: no ticking, no packets.
 */
public final class GuideBook {
    private GuideBook() {}

    /** Number of pages; the recipe and the lang file must carry exactly this many. */
    public static final int PAGES = 9;
    public static final String TITLE = "The Multiverse Guide";
    public static final String AUTHOR = "Multiverse of Anime";

    public static ItemStack create() {
        List<Filterable<Component>> pages = new ArrayList<>();
        for (int i = 1; i <= PAGES; i++) pages.add(Filterable.passThrough(Component.translatable("anime_multiverse.guidebook.page" + i)));
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(TITLE), AUTHOR, 0, pages, true));
        return book;
    }

    /** Gives the book (inventory, else dropped at the feet) and awards the advancement. */
    public static void give(ServerPlayer p) {
        ItemStack book = create();
        if (!p.getInventory().add(book)) p.drop(book, false);
        AdvancementHolder adv = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "start/guidebook"));
        if (adv != null) p.getAdvancements().award(adv, "read");
        p.sendSystemMessage(Component.translatable("anime_multiverse.guidebook.given"));
    }

    /** Admin: /multiverse guidebook give [player] | reset <player> (forgets the one-time stamp so the next login gives the book again). */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("guidebook").requires(s -> s.hasPermission(2))
                .then(Commands.literal("give")
                        .executes(c -> { give(c.getSource().getPlayerOrException()); return 1; })
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> { give(EntityArgument.getPlayer(c, "player")); return 1; })))
                .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> {
                                    EntityArgument.getPlayer(c, "player").getPersistentData().remove(com.newuniverse.nusmp.compat.StarterWiki.GIVEN_KEY);
                                    return 1;
                                })));
    }
}
