package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Why (5.33.0): the way a player MAKES a portal. A Gate Sigil is used on the centre block of a ring: the eight blocks round it, on the same level, must be the realm's frame block (dark
 * oak logs for the Witches' Forest, prismarine bricks for the Sea Temple) and the two blocks above the centre must be free. The sigil is spent and a gate opens above the ring for ten
 * minutes, for anyone to step into. Server only; the client just sees the item.
 */
public final class GateSigilItem extends Item {
    private final Realm realm;

    public GateSigilItem(Properties props, Realm realm) {
        super(props);
        this.realm = realm;
    }

    public Realm realm() { return realm; }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level level = c.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.PASS;
        BlockPos centre = c.getClickedPos();
        Block frame = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(realm.frame()));
        boolean ring = RealmRules.ringComplete((dx, dz) -> level.getBlockState(centre.offset(dx, 0, dz)).is(frame));
        if (!ring) {
            p.displayClientMessage(Component.literal("The sigil is cold. It needs a ring of eight " + frame.getName().getString() + " round the block you touch.").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        if (!level.getBlockState(centre.above()).isAir() || !level.getBlockState(centre.above(2)).isAir()) {
            p.displayClientMessage(Component.literal("Something stands in the way above the ring.").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        if (!RealmService.openGate(p, realm, centre)) return InteractionResult.FAIL;
        if (!p.getAbilities().instabuild) c.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatableWithFallback("item.anime_multiverse." + BuiltInRegistries.ITEM.getKey(this).getPath() + ".tip", realm == Realm.WITCHES
                ? "Ring eight dark oak logs round a block, then touch the middle one. A gate to the Witches' Forest opens for ten minutes."
                : "Ring eight prismarine bricks round a block, then touch the middle one. A gate to the Hidden Sea Temple opens for ten minutes.").withStyle(ChatFormatting.GRAY));
    }

    @Override public boolean isFoil(ItemStack stack) { return true; }
}
