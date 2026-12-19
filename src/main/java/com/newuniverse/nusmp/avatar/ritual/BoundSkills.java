package com.newuniverse.nusmp.avatar.ritual;

import com.newuniverse.nusmp.avatar.AvatarSoulForgeConfig;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/**
 * Why: the Genesis Core was far too strong. A creator could forge any Unique or Ultimate skill into an Avatar for a small tax and then copy the skill off the
 * Avatar (Predator, Mimicry, ...), so a core bought every skill in the game. Now the skill a creator gives an Avatar is BOUND to that creator for good: it
 * is written on the player (it survives death) and the creator can never unlock that same skill themselves, however it comes (copying, eating, a card, a
 * book). The Avatar still has it and uses it; only the creator's own copy is refused. Server only, two small list reads per unlock, nothing per tick.
 * Setting {@code boundSkills = false} restores the old behaviour (nothing is deleted; the written list stays and is simply not read).
 */
public final class BoundSkills {
    private BoundSkills() {}

    static final String KEY = "nusmp_avatar_bound";
    private static boolean done;

    /** Registers the unlock veto once. */
    public static synchronized void register() {
        if (done) return;
        done = true;
        SkillEvents.UNLOCK_SKILL.register((instance, owner, message) ->
                owner instanceof ServerPlayer sp && AvatarSoulForgeConfig.boundSkills() && instance != null && isBound(sp, instance.getSkillId().toString())
                        ? EventResult.interruptFalse() : EventResult.pass());
    }

    private static ListTag list(Player p, boolean create) {
        var pd = p.getPersistentData();
        if (!pd.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) { if (!create) return new ListTag(); pd.put(Player.PERSISTED_NBT_TAG, new net.minecraft.nbt.CompoundTag()); }
        var root = pd.getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains(KEY, Tag.TAG_LIST)) { if (!create) return new ListTag(); root.put(KEY, new ListTag()); }
        return root.getList(KEY, Tag.TAG_STRING);
    }

    /** Binds the chosen skills (empty or null ids are ignored). */
    public static void bind(ServerPlayer p, String... ids) {
        for (String id : ids) {
            if (id == null || id.isBlank()) continue;
            String low = id.strip().toLowerCase(Locale.ROOT);
            if (!isBound(p, low)) list(p, true).add(StringTag.valueOf(low));
        }
    }

    public static boolean isBound(Player p, String id) {
        if (id == null) return false;
        ListTag l = list(p, false);
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(id.toLowerCase(Locale.ROOT))) return true;
        return false;
    }
}
