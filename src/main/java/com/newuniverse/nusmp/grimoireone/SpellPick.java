package com.newuniverse.nusmp.grimoireone;

import com.mojang.authlib.GameProfile;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.charset.CharacterSets;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.FreeLearn;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Picking a spell from the spell book or the wheel (owner, 2026-12-28): the chosen page goes onto the ability slot that holds the grimoire, the same place the Tensura mode button changes. The server
 * checks the slot, the page and that the player may use it. Cost: one small packet per pick, at most one every 4 ticks a player.
 */
public final class SpellPick {
    private SpellPick() {}

    public record Pick(int slot, int mode) implements CustomPacketPayload {
        public static final Type<Pick> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "spell_pick"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pick> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pick::slot, ByteBufCodecs.VAR_INT, Pick::mode, Pick::new);
        @Override public Type<Pick> type() { return TYPE; }
    }

    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToServer(Pick.TYPE, Pick.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer p)) return;
            Integer last = LAST.get(p);
            if (last != null && p.tickCount - last < 4 && p.tickCount >= last) return;
            LAST.put(p, p.tickCount);
            pick(p, m.slot(), m.mode());
        }));
    }

    /** The grimoire a slot's skill stands for: the book itself, or the open book of the one Grimoire skill. Null for anything else. */
    public static ManasSkillInstance bookOf(ManasSkillInstance front) {
        if (front == null) return null;
        ManasSkillInstance book = front.getSkill() instanceof OneGrimoireSkill ? OneGrimoireSkill.active(front) : front;
        return book != null && book.getSkill() instanceof GrimoireBook ? book : null;
    }

    /** The first slot of the active preset that holds a grimoire, or -1. Both sides. */
    public static int slot(net.minecraft.world.entity.player.Player p) {
        var a = TensuraStorages.getAbilityFrom(p);
        if (a == null) return -1;
        // shortcut: two grimoires on two slots -> the first one; pick by slot if anyone binds two
        for (int i = 0; i < a.getAbilitySlots().size(); i++) if (bookOf(front(p, i)) != null) return i;
        return -1;
    }

    public static ManasSkillInstance front(net.minecraft.world.entity.player.Player p, int slot) {
        var a = TensuraStorages.getAbilityFrom(p);
        if (a == null || slot < 0 || slot >= a.getAbilitySlots().size()) return null;
        ManasSkill s = a.getAbilitySlot(a.getActivePreset(), slot).getSkill();
        return s == null ? null : SkillAPI.getSkillsFrom(p).getSkill(s.getRegistryName()).orElse(null);
    }

    /** Server. True when the slot now shows that page. */
    public static boolean pick(ServerPlayer p, int slot, int mode) {
        if (!OneGrimoire.pickerEnabled()) return false;
        ManasSkillInstance front = front(p, slot), book = bookOf(front);
        if (book == null || mode < 0 || mode >= book.getModes()) return false;
        GrimoireBook skill = (GrimoireBook) book.getSkill();
        if (CharacterSets.hidden(book, mode) || !skill.usable(book, p, mode)) return false;
        var a = TensuraStorages.getAbilityFrom(p);
        a.setAbilitySlot(a.getActivePreset(), slot, front.getSkill(), mode);
        a.markDirty();
        skill.turnTo(p, book, mode);
        NusmpEvents.fire(p, "grimoire.pick");
        return true;
    }

    static SelfTests.Result selfTest(MinecraftServer server) {
        ServerPlayer p = FakePlayerFactory.get(server.overworld(), new GameProfile(UUID.nameUUIDFromBytes("spell_pick_selftest".getBytes()), "[spell_pick_selftest]"));
        var skills = SkillAPI.getSkillsFrom(p);
        try {
            com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, FreeLearn.of(NUSkills.BOOK_FIRE.get()), Component.empty());
            var a = TensuraStorages.getAbilityFrom(p);
            a.setAbilitySlot(a.getActivePreset(), 0, NUSkills.BOOK_FIRE.get(), 0);
            ManasSkillInstance book = bookOf(front(p, 0));
            if (book == null || slot(p) != 0) return SelfTests.Result.fail("the fire grimoire on slot 1 was not found");
            GrimoireBook fire = (GrimoireBook) book.getSkill();
            int open = -1, shut = -1;
            for (int m = 1; m < book.getModes(); m++) { if (fire.usable(book, p, m)) open = m; else shut = m; }
            if (open < 0 || !pick(p, 0, open) || a.getAbilitySlot(a.getActivePreset(), 0).getMode() != open) return SelfTests.Result.fail("picking page " + open + " did not reach the slot");
            if (shut >= 0 && pick(p, 0, shut)) return SelfTests.Result.fail("a sealed page was picked");
            if (pick(p, 0, book.getModes()) || pick(p, 9, 0) || pick(p, 0, -1)) return SelfTests.Result.fail("a page or slot that is not there was accepted");
            return SelfTests.Result.ok("page " + open + " picked; sealed and missing ones refused");
        } finally {
            var a = TensuraStorages.getAbilityFrom(p);
            a.setAbilitySlot(a.getActivePreset(), 0, io.github.manasmods.tensura.storage.ability.AbilitySlot.getEmpty());
            skills.forgetSkill(NUSkills.BOOK_FIRE.getId());
        }
    }
}
