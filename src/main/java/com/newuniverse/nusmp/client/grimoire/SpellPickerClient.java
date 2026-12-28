package com.newuniverse.nusmp.client.grimoire;

import com.mojang.blaze3d.platform.InputConstants;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.charset.CharacterSets;
import com.newuniverse.nusmp.grimoireone.OneGrimoire;
import com.newuniverse.nusmp.grimoireone.SpellPick;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** The keys of the spell book (press) and the spell wheel (hold), and what the two screens read. It decides nothing: the server checks every pick. */
public final class SpellPickerClient {
    private SpellPickerClient() {}

    // G and H are shared with Saiyan flight and the Djinn Rukh key, which do nothing for anyone else
    static final KeyMapping BOOK = new KeyMapping("key.anime_multiverse.spell_book", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.anime_multiverse");
    static final KeyMapping WHEEL = new KeyMapping("key.anime_multiverse.spell_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.anime_multiverse");

    /** One page as the screens show it: {@code open} = it can be picked; {@code key} names it in the star list. */
    record Spell(int mode, String key, String name, boolean open) {}

    record Book(int slot, String title, int current, List<Spell> spells) {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> { e.register(BOOK); e.register(WHEEL); });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            while (BOOK.consumeClick()) open(mc, false);
            while (WHEEL.consumeClick()) open(mc, true);
        });
    }

    private static void open(Minecraft mc, boolean wheel) {
        if (mc.screen != null || mc.player == null) return;
        Book b = read();
        if (b != null) mc.setScreen(wheel ? new SpellWheelScreen(b) : new SpellBookScreen(b));
    }

    /** For the client screenshot run. */
    public static boolean openForShot(boolean wheel) { open(Minecraft.getInstance(), wheel); return Minecraft.getInstance().screen != null; }

    static Book read() {
        var p = Minecraft.getInstance().player;
        if (p == null) return null;
        int slot = SpellPick.slot(p);
        if (slot < 0) return null;
        ManasSkillInstance book = SpellPick.bookOf(SpellPick.front(p, slot));
        GrimoireBook skill = (GrimoireBook) book.getSkill();
        List<Spell> spells = new ArrayList<>();
        String id = book.getSkillId().getPath();
        for (int m = 0; m < book.getModes(); m++) {
            if (CharacterSets.hidden(book, m) || GrimoireBook.STRIKE_ID.equals(skill.getModeId(book, m))) continue;
            spells.add(new Spell(m, id + "/" + skill.getModeId(book, m), skill.getModeName(book, m).getString(), skill.usable(book, p, m)));
        }
        var a = TensuraStorages.getAbilityFrom(p);
        return new Book(slot, book.getDisplayName().getString(), a.getAbilitySlot(a.getActivePreset(), slot).getMode(), spells);
    }

    static void pick(Book b, Spell s) {
        PacketDistributor.sendToServer(new SpellPick.Pick(b.slot(), s.mode()));
        Minecraft.getInstance().setScreen(null);
    }

    static List<String> starred() { return new ArrayList<>(OneGrimoire.STARRED.get()); }
}
