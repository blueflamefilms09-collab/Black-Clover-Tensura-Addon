package com.newuniverse.nusmp.grimoireone;

import com.mojang.authlib.GameProfile;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.skill.FreeLearn;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Keeps the one Grimoire skill on whoever holds a book (server), and tells the menus which skills it stands in for. Only with the setting grimoire.singleSkill; without it every grimoire is its own skill with its own icon. */
public final class OneGrimoire {
    private OneGrimoire() {}

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ONE_SKILL, PICKER;
    private static final ModConfigSpec CLIENT_SPEC;
    /** CLIENT: the starred spells of the wheel, "book_fire/page_id". */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> STARRED;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("grimoire");
        ONE_SKILL = b.comment("Show all of a player's grimoires as ONE Grimoire skill. false = every grimoire is its own skill with its own name and icon (nothing in a save changes either way). Until 7.67.0 this was called oneSkill and was on.").define("singleSkill", false);
        PICKER = b.comment("The spell book and spell wheel keys may set the spell on your grimoire's slot. false = only the Tensura mode button, as before.").define("spellPicker", true);
        b.pop();
        SPEC = b.build();
        ModConfigSpec.Builder c = new ModConfigSpec.Builder();
        STARRED = c.comment("Spells on your spell wheel (right-click a spell in the spell book).").defineListAllowEmpty("starredSpells", List.of(), () -> "", o -> o instanceof String);
        CLIENT_SPEC = c.build();
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/grimoire-server.toml");
        container.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC, "anime_multiverse/spell-picker-client.toml");
        modBus.addListener(SpellPick::register);
        SelfTests.register("grimoire.pick", SpellPick::selfTest);
        NeoForge.EVENT_BUS.addListener(OneGrimoire::onTick);
        SelfTests.register("grimoire.one", OneGrimoire::selfTest);
        SelfTests.register("grimoire.shop", OneGrimoire::shop);
    }

    public static boolean pickerEnabled() { try { return PICKER.get(); } catch (IllegalStateException notLoaded) { return true; } }

    public static void saveStarred(List<String> starred) { STARRED.set(starred); CLIENT_SPEC.save(); }

    static boolean enabled() { try { return ONE_SKILL.get(); } catch (IllegalStateException notLoaded) { return false; } }

    /** Once every 5 ticks per player: one lookup, and a walk over the registered grimoire ids once a second (the same walk GrimoireGuard does). */
    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 5 != 2) return;
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (p.tickCount % 20 == 2) sync(p, skills, enabled());
        ManasSkillInstance front = skills.getSkill(OneGrimoireSkill.self().getRegistryName()).orElse(null);
        ManasSkillInstance book = front == null ? null : OneGrimoireSkill.active(front);
        if (book != null) OneGrimoireSkill.mirror(front, book);
    }

    /** With the add-on "Tensura RPG System": its shops must not offer a grimoire ({@code mixin/SkillShopBlacklistMixin}), and still offer what is not one. */
    private static SelfTests.Result shop(net.minecraft.server.MinecraftServer server) {
        if (!net.neoforged.fml.ModList.get().isLoaded("tensurarpg")) return SelfTests.Result.ok("skipped: the RPG System is not installed");
        try {
            var blocked = Class.forName("com.japaeditor.tensuraevolution.core.ShopSkillBlacklist").getMethod("blocked", ResourceLocation.class);
            boolean book = (boolean) blocked.invoke(null, NUSkills.BOOK_FIRE.get().getRegistryName()), other = (boolean) blocked.invoke(null, ResourceLocation.fromNamespaceAndPath("tensura", "coercion"));
            return book && !other ? SelfTests.Result.ok("the shops refuse a grimoire and still sell Coercion") : SelfTests.Result.fail("blocked: a grimoire " + book + ", Coercion " + other);
        } catch (ReflectiveOperationException | LinkageError ex) { return SelfTests.Result.fail("the shop's blacklist was not found: " + ex); }
    }

    static void sync(ServerPlayer p, Skills skills, boolean on) {
        ResourceLocation id = OneGrimoireSkill.self().getRegistryName();
        List<ManasSkillInstance> books = on ? OneGrimoireSkill.books(skills) : List.of();
        ManasSkillInstance front = skills.getSkill(id).orElse(null);
        if (books.isEmpty()) {
            if (front != null) skills.forgetSkill(id);
            return;
        }
        if (front == null) {
            com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, FreeLearn.of(OneGrimoireSkill.self()), Component.translatableWithFallback("anime_multiverse.grimoire.one", "Your grimoires are one skill now: Grimoire."));
            front = skills.getSkill(id).orElse(null);
            if (front == null) return;
            OneGrimoireSkill.open(front, books.get(0));
        }
        follow(p, front, books);
    }

    /** Taking another of your grimoires into a hand opens it. */
    private static void follow(ServerPlayer p, ManasSkillInstance front, List<ManasSkillInstance> books) {
        String held = "";
        for (var s : new net.minecraft.world.item.ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) {
            if (held.isEmpty() && GrimoireItem.isOwnedBy(s, p.getUUID())) held = GrimoireItem.data(s).getString("Magic");
        }
        var tag = front.getOrCreateTag();
        if (held.equals(tag.getString(OneGrimoireSkill.HELD))) return;
        tag.putString(OneGrimoireSkill.HELD, held);
        front.markDirty();
        if (held.isEmpty()) return;
        ResourceLocation want = NUSkills.grimoireSkillFor(MagicType.byName(held)).getRegistryName();
        for (ManasSkillInstance b : books) if (b.getSkillId().equals(want)) OneGrimoireSkill.open(front, b);
    }

    private static volatile Set<ResourceLocation> hidden;

    /** What a skill list shows: without the books the one Grimoire skill stands in for, when the player has that skill (the server's setting reaches the client that way). */
    public static Collection<ManasSkillInstance> visible(Collection<ManasSkillInstance> learned) {
        if (learned.stream().noneMatch(i -> i.getSkill() instanceof OneGrimoireSkill)) return learned;
        Set<ResourceLocation> h = hidden;
        if (h == null) {
            h = new HashSet<>(NUSkills.allGrimoireSkillIds());
            for (var s : List.of(NUSkills.PAGE_CHRONO_STASIS, NUSkills.PAGE_CHRONO_STASIS_GRIGORA, NUSkills.PAGE_TIME_ACCELERATION, NUSkills.PAGE_TIME_REVERSAL, NUSkills.PAGE_STOLEN_TIME)) h.add(s.getId());
            hidden = h;
        }
        Set<ResourceLocation> ids = h;
        return learned.stream().filter(i -> !ids.contains(i.getSkillId())).toList();
    }

    private static SelfTests.Result selfTest(MinecraftServer server) {
        ServerPlayer p = FakePlayerFactory.get(server.overworld(), new GameProfile(UUID.nameUUIDFromBytes("one_grimoire_selftest".getBytes()), "[one_grimoire_selftest]"));
        Skills skills = SkillAPI.getSkillsFrom(p);
        ResourceLocation front = NUSkills.GRIMOIRE.getId(), fire = NUSkills.BOOK_FIRE.getId(), wind = NUSkills.BOOK_WIND.getId();
        try {
            com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, FreeLearn.of(NUSkills.BOOK_FIRE.get()), Component.empty());
            com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, FreeLearn.of(NUSkills.BOOK_WIND.get()), Component.empty());
            sync(p, skills, true);
            ManasSkillInstance g = skills.getSkill(front).orElse(null);
            if (g == null) return SelfTests.Result.fail("the Grimoire skill was not learned beside two books");
            ManasSkillInstance first = OneGrimoireSkill.active(g);
            if (first == null || g.getModes() != first.getModes() + 1) return SelfTests.Result.fail("the pages of the open book plus Next Book are not the modes");
            g.onPressed(p, 0, first.getModes());
            ManasSkillInstance second = OneGrimoireSkill.active(g);
            if (second == null || second.getSkillId().equals(first.getSkillId())) return SelfTests.Result.fail("Next Book did not turn the book");
            var shown = visible(skills.getLearnedSkills());
            if (shown.stream().anyMatch(i -> i.getSkillId().equals(fire) || i.getSkillId().equals(wind))) return SelfTests.Result.fail("a book is still listed");
            sync(p, skills, false);
            if (skills.getSkill(front).isPresent()) return SelfTests.Result.fail("the Grimoire skill stayed beside books that are their own skills");
            var own = visible(skills.getLearnedSkills()).stream().map(ManasSkillInstance::getSkillId).toList();
            if (!own.contains(fire) || !own.contains(wind) || own.size() != 2) return SelfTests.Result.fail("two grimoires should be listed as two skills, but the list is " + own);
            sync(p, skills, true);
            skills.forgetSkill(fire);
            skills.forgetSkill(wind);
            sync(p, skills, true);
            if (skills.getSkill(front).isPresent()) return SelfTests.Result.fail("the Grimoire skill stayed with no book left");
            return SelfTests.Result.ok("two books are two skills; as one skill it turned, hid both and left with them");
        } finally {
            skills.forgetSkill(front);
            skills.forgetSkill(fire);
            skills.forgetSkill(wind);
        }
    }
}
