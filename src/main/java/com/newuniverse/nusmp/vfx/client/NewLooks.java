package com.newuniverse.nusmp.vfx.client;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.client.flow.MagicScreen;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Which magics this client draws in their new look: every art in spell_arts.txt, always; only the unfinished ones ({@link #WAIT}) have a switch and are off. Looks only. */
public final class NewLooks {
    private NewLooks() {}

    /** Built, but not the standard yet: spells that are hard to see, no pictures from the real game so far, or the owner's word is still open (time). Every other new look is on (owner, 29 December). */
    static final java.util.Set<String> WAIT = java.util.Set.of("time", "body", "curse_warding", "soul_corpse", "switching", "permeation", "kotodama", "creation", "ice_wedge",
            "fire", "crystal", "corundum", "bronze", "copy", "mineral", "demon_beast");

    public static final ModConfigSpec SPEC;
    private static final Map<String, ModConfigSpec.BooleanValue> ARTS = new LinkedHashMap<>();
    private static final ModConfigSpec.BooleanValue SCREEN, COLOURS, FORMS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("newLooks");
        for (String art : SpellArts.arts()) if (WAIT.contains(art)) ARTS.put(art, b.comment("The spells of this magic in their new look (" + art + "), still being finished. Damage, cost and range are the same. Takes effect with the next spell, no restart.").define(art, false));
        FORMS = b.comment("Yuno's five spirit forms (Zephyr, Boreas, Euros, Notos, Saint) as green armour of wind with crowns and wings, on everybody near you and on your own arms. Off = the older cloth coat. Looks only; the weapons are the same either way.").define("yuno_forms", true);
        SCREEN = b.comment("The screen darkens a little (at most a quarter, less than half a second) and shakes when a spell in its new look strikes near you. Off = the screen stays still.").define("screenEffects", true);
        COLOURS = b.comment("The world turns to two colours for about a second and back when a great cut in its new look lands near you (at most once in 3 seconds). Off = it keeps its colours. The game's own \"Hide Lightning Flashes\" turns it off too.").define("colourSwitch", true);
        b.pop();
        SPEC = b.build();
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC, "anime_multiverse/new-looks-2-client.toml");      // 2: the first file keeps "false" for the looks that are on now
        com.newuniverse.nusmp.vfx.client.flow.SealCracks.init(modBus);
        modBus.addListener((ModConfigEvent.Loading e) -> { if (e.getConfig().getSpec() == SPEC) apply(); });
        modBus.addListener((ModConfigEvent.Reloading e) -> { if (e.getConfig().getSpec() == SPEC) apply(); });
    }

    /** The settings to where the effects read them. */
    public static void apply() {
        var on = new HashSet<String>(SpellArts.arts()); on.removeAll(WAIT);       // the finished looks have no switch back (owner, 29 December)
        ARTS.forEach((art, v) -> { if (v.get()) on.add(art); });
        SpellArts.show(on);
        com.newuniverse.nusmp.vfx.client.flow.SpiritForms.set(FORMS.get());
        MagicScreen.set(SCREEN.get());
        com.newuniverse.nusmp.vfx.client.flow.ColourSwitch.set(COLOURS.get());
    }
}
