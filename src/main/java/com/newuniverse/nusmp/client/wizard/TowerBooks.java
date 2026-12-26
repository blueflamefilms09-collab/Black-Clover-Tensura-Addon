package com.newuniverse.nusmp.client.wizard;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.client.grimoire.GrimoireFloatClient;
import com.newuniverse.nusmp.wizard.tower.TowerFolk;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 7.41.0: the real grimoires of the people of the great tower. Nine stacks, each made once; the drawing is the players' own ({@link GrimoireFloatClient}). Nothing is sent. */
public final class TowerBooks {
    private TowerBooks() {}

    private static final ItemStack[] BOOKS = new ItemStack[TowerFolk.MAGICS.size()];

    /** Called while this person is drawn. {@code who}: the place in {@link TowerFolk#MAGICS}. {@code real} false = one of the earlier looks, which have a book or a staff of their own. */
    public static void carry(LivingEntity e, int who, boolean real, boolean reading, float size) { GrimoireFloatClient.carry(e, real ? book(who) : ItemStack.EMPTY, reading, size); }

    private static ItemStack book(int who) {
        if (BOOKS[who] == null) BOOKS[who] = GrimoireItem.createUnbound(who == TowerFolk.FOUR_LEAVES ? GrimoireCover.FOUR_LEAF : GrimoireCover.THREE_LEAF, MagicType.valueOf(TowerFolk.MAGICS.get(who)), null);
        return BOOKS[who];
    }
}
