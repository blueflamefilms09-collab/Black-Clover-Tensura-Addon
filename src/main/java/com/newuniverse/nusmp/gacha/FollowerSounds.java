package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.sound.NUSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The sounds of the followers' magic: one event for every move with an effect of its own ({@code follower.<move>}, as long as the move, charge and hit in one file) and a few small ones. The server plays them, so everyone near
 * hears the same: one packet per cast to those within earshot. SERVER {@code followerSounds=false} = the stock sounds as before. Sources and licences: docs/owner/art/follower_rework/v3/sounds/LICENCES.md.
 */
public final class FollowerSounds {
    private FollowerSounds() {}

    public static final List<String> SMALL = List.of("bow_draw", "bow_loose", "bow_feather_draw", "bow_feather_loose", "bow_void_draw", "bow_void_loose", "bow_veil_draw", "bow_veil_loose", "tree_vanish",
            "bow_briar_draw", "bow_briar_loose", "bow_rain_draw", "bow_rain_loose", "bow_raven_draw", "bow_raven_loose", "harpoon_draw", "harpoon_loose");
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> EVENTS = new LinkedHashMap<>();

    /** Before the registers are attached to the mod bus. */
    public static void init() {
        if (!EVENTS.isEmpty()) return;
        for (FollowerFx.Move m : FollowerFx.moves()) if (!m.id().equals("wtree_the_tree_goes_home")) add(m.id());      // that one is the end of another move and has "tree_vanish"
        SMALL.forEach(FollowerSounds::add);
    }

    private static void add(String id) {
        ResourceLocation at = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "follower." + id);
        EVENTS.put(id, NUSounds.SOUNDS.register(at.getPath(), () -> SoundEvent.createVariableRangeEvent(at)));
    }

    /** False = there is none (or the setting is off): the caller plays what it played before. */
    public static boolean play(ServerLevel level, Vec3 at, String id, float volume) {
        var e = NUConfig.FOLLOWER_SOUNDS.get() ? EVENTS.get(id) : null;
        if (e == null) return false;
        level.playSound(null, at.x, at.y, at.z, e.get(), SoundSource.PLAYERS, volume, 1f);
        return true;
    }
}
