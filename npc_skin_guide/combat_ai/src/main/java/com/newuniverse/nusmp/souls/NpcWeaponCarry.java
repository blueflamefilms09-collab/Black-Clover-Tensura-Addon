package com.newuniverse.nusmp.souls;

import com.newuniverse.nusmp.anim.SwordDraw;
import com.newuniverse.nusmp.anim.SwordDrawPayload;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * An NPC that draws its weapon when a fight starts and puts it away when the fight is over, with the SAME body animation the player has
 * ({@code SwordDrawClient}: 24 ticks, the weapon appears on tick 12). The player's helper needs a ServerPlayer and a grimoire page; the packet under it only needs an
 * entity id, and {@code PlayerModelMixin} poses every PlayerModel. So the NPC sends that packet itself. It never sneaks: nothing here sets a pose or presses a key.
 */
public final class NpcWeaponCarry {
    private final Mob mob;
    private final int style;
    private ItemStack stowed = ItemStack.EMPTY;
    private int clock = -1;
    private boolean drawing;

    /** @param style SwordDraw.ANTI_MAGIC, SWORD_MAGIC, YAMI or GENERIC */
    public NpcWeaponCarry(Mob mob, int style) { this.mob = mob; this.style = style; }

    public boolean armed() { return clock < 0 && stowed.isEmpty(); }
    /** For a layer that shows the sheathed weapon on the hip or back: send it to clients with your own synched data. */
    public ItemStack stowed() { return stowed; }

    /** Once, when the NPC gets its equipment: from then on it walks around with empty hands. */
    public void startStowed() { if (clock < 0 && stowed.isEmpty()) swap(false); }
    public void draw() { if (clock < 0 && !stowed.isEmpty()) begin(true); }
    public void stow() { if (clock < 0 && stowed.isEmpty() && !mob.getMainHandItem().isEmpty()) begin(false); }

    private void begin(boolean out) {
        drawing = out;
        clock = 0;
        PacketDistributor.sendToPlayersTrackingEntity(mob, new SwordDrawPayload(mob.getId(), out ? style : style | SwordDraw.REVERSE));
        mob.playSound(out ? SoundEvents.ARMOR_EQUIP_IRON.value() : SoundEvents.ARMOR_EQUIP_LEATHER.value(), .8F, out ? 1.2F : .9F);
    }

    /** Every server tick. */
    public void tick() {
        if (clock < 0) return;
        if (++clock == SwordDraw.GIVE_TICK) swap(drawing);
        if (clock >= SwordDraw.DURATION) clock = -1;
    }

    private void swap(boolean out) {
        if (out && mob.getMainHandItem().isEmpty()) { mob.setItemSlot(EquipmentSlot.MAINHAND, stowed); stowed = ItemStack.EMPTY; }
        else if (!out && stowed.isEmpty()) { stowed = mob.getMainHandItem().copy(); mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY); }
    }

    /** Call first in die(): the weapon is back in the hand, so the normal drop rules apply and it can neither vanish nor double. */
    public void handBack() { clock = -1; swap(true); }

    public void save(CompoundTag tag, HolderLookup.Provider reg) { if (!stowed.isEmpty()) tag.put("SoulsStowed", stowed.save(reg)); }
    public void load(CompoundTag tag, HolderLookup.Provider reg) { clock = -1; stowed = tag.contains("SoulsStowed") ? ItemStack.parseOptional(reg, tag.getCompound("SoulsStowed")) : ItemStack.EMPTY; }
}
