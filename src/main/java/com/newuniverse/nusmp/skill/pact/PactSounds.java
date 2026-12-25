package com.newuniverse.nusmp.skill.pact;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The recorded voice lines (English only for now): three voices x three moments (signed, warning, done), made with ElevenLabs from library voices and played to the one player they are for. A line without a recording
 * is chat text only. Sound events {@code anime_multiverse:pact.<id>}; files in sounds/pact/. Server driven, one packet to one player, volume from the player's own setting.
 */
public final class PactSounds {
    private PactSounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NUSMP.MODID);
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> EVENTS = new LinkedHashMap<>();

    static {
        for (String v : new String[]{"gent", "lady", "elder"})
            for (String e : new String[]{"signed", "warning", "done"}) {
                String id = "pact_" + v + "_" + e;
                ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "pact." + id);
                EVENTS.put(id, SOUNDS.register("pact." + id, () -> SoundEvent.createVariableRangeEvent(rl)));
            }
    }

    public static boolean has(String id) { return EVENTS.containsKey(id); }

    public static void play(ServerPlayer p, String id, int volumePercent) {
        var h = EVENTS.get(id);
        if (h == null || volumePercent <= 0) return;
        p.playNotifySound(h.get(), SoundSource.VOICE, Math.max(0.05f, Math.min(1f, volumePercent / 100f)), 1.0f);
    }
}
