package com.newuniverse.nusmp.sound;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NUSounds {
    private NUSounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NUSMP.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_WORD = register("zagred_word");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_SEAL = register("zagred_seal");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_FALL = register("zagred_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_SHATTER = register("zagred_shatter");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_HEAL = register("zagred_heal");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_OVERWRITE = register("zagred_overwrite");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZAGRED_PHASE = register("zagred_phase");

    /** 7.46.0: the Gacha menu, in the order of client.gacha.menu.GachaSounds. */
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> GACHA = java.util.stream.Stream.of("tab", "open", "spin", "star", "step", "land", "flip", "win_low", "win_sr", "win_ssr", "win_sssr", "win_ur", "win_sur", "win_ex", "menu_music")
            .collect(java.util.stream.Collectors.toUnmodifiableMap(n -> n, n -> register("gacha." + n)));

    /** 7.51.0: the Veldanava hall (client.nameless.hall); names as HallLife and HallScreen ask for them. */
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> HALL = java.util.stream.Stream.of("music", "rumble", "candle", "wing", "flutter", "breath", "tap", "sneeze", "stand", "hover", "choose", "refuse", "gift")
            .collect(java.util.stream.Collectors.toUnmodifiableMap(n -> n, n -> register("veldanava." + n)));

    /** The staff moves (tools/gen_staff_sounds.py); names as staffs.StaffFx asks for them. */
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> STAFF = java.util.Arrays.stream(com.newuniverse.nusmp.staffs.StaffFx.SOUNDS)
            .collect(java.util.stream.Collectors.toUnmodifiableMap(n -> n, n -> register("staff." + n)));

    /** The acted Djinn equips (tools/audio/djinn_act_sounds.py): one sound for a whole step, timed to the picture. Keys: <djinn>_half, _full, _off, _charge (the Extreme Magic gathers) and _strike. */
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> DJINN_ACTS = new java.util.HashMap<>();

    static {
        for (String d : new String[]{"baal", "vinea", "amon", "focalor", "zagan", "zepar"}) for (String step : new String[]{"half", "full", "off", "charge", "strike"}) DJINN_ACTS.put(d + "_" + step, register("djinn." + d + "_" + step));
    }

    /** The skills of the Black Cat race. */
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> BLACK_CAT = com.newuniverse.nusmp.blackcat.BlackCatRules.SOUNDS.stream().collect(java.util.stream.Collectors.toUnmodifiableMap(n -> n, n -> register("black_cat." + n)));

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
