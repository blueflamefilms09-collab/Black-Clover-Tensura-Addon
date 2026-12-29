package com.newuniverse.nusmp.spirithold;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.book.SpiritBond;
import com.newuniverse.nusmp.book.SpiritSlots;
import com.newuniverse.nusmp.multiverse.MultiverseSync;
import com.newuniverse.nusmp.multiverse.SpiritLordSkill;
import com.newuniverse.nusmp.relics.djinn.Bonds;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.magic.Element;
import io.github.manasmods.tensura.ability.magic.spiritual.SpiritualMagic;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (owner): "the characters that have spirits shouldn't have their spells, the summons, or anything unless they actually acquire the spirit". The one question every spirit page, summon and form asks.
 * The answer is written into the grimoire instance (which the game syncs) once a second and only when it changed, so the client's page list agrees without a packet of its own.
 */
public final class SpiritHold {
    private SpiritHold() {}

    /** Instance tag: 1 = the spirit answers this player, 2 = it does not and its pages are shut. Absent = not asked yet or the setting is off. */
    private static final String GATE = "SpiritGate";
    private static final int HELD = 1, SHUT = 2;

    // ---------------------------------------------------------------- the question
    /** Does this player really hold that spirit? */
    public static boolean held(ServerPlayer p, Spirit s) {
        UUID owner = SpiritSlots.get(p.getServer()).owner(s.title);
        return SpiritHoldRules.held(p.getUUID().equals(owner), owner != null, s.title.equals(SpiritLordSkill.bondedType(p)), tensuraSpirit(p, s));
    }

    /** {@link #held}, or always yes when the server turned the rule off: what a summon and a spirit cast ask. */
    public static boolean open(ServerPlayer p, Spirit s) { return !SpiritHoldConfig.gate() || held(p, s); }

    /** A Tensura spirit of the element, any level. */
    public static boolean tensuraSpirit(Player p, Spirit s) {
        var spirits = TensuraStorages.getSpiritFrom(p);
        return spirits != null && spirits.getSpiritLevel(Element.valueOf(s.element)) != null;
    }

    /** Is this page of this grimoire shut because its spirit is missing? Works on both sides. */
    public static boolean shut(ManasSkillInstance i, GrimoireBook book, int mode) { return i.getOrCreateTag().getInt(GATE) == SHUT && spiritOf(book, mode) != null; }

    /** The spirit a page belongs to, or null. */
    public static Spirit spiritOf(GrimoireBook book, int mode) {
        if (book.getRegistryName() == null || book.page(mode) == null) return null;
        return SpiritHoldRules.ofPage(book.getRegistryName().getPath(), book.page(mode).id());
    }

    /** The last answer the server wrote (for the client's own page list). */
    public static boolean answered(ManasSkillInstance i) { return i.getOrCreateTag().getInt(GATE) == HELD; }

    // ---------------------------------------------------------------- the answer, kept in the grimoire
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 3) refresh(p);
    }

    /** Four look-ups per second and player; writes only when an answer changed. */
    public static void refresh(ServerPlayer p) {
        var skills = SkillAPI.getSkillsFrom(p);
        for (Spirit s : Spirit.values()) {
            ManasSkillInstance i = skills.getSkill(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, s.book)).orElse(null);
            if (i == null) continue;
            int now = held(p, s) ? HELD : SpiritHoldConfig.gate() ? SHUT : 0;
            if (i.getOrCreateTag().getInt(GATE) == now) continue;
            if (now == 0) i.getOrCreateTag().remove(GATE); else i.getOrCreateTag().putInt(GATE, now);
            i.markDirty();
            MultiverseSync.markDirty(p);
        }
    }

    // ---------------------------------------------------------------- how to get it (one text for messages, menus and scrolls)
    public static MutableComponent how(Spirit s) {
        return Component.translatableWithFallback("anime_multiverse.spirit_hold.how",
                "Needs the spirit %s. Win a contract with a spirit of its element the Tensura way, or find its Spirit Scroll: clearing a dungeon has a small chance to leave one behind.", s.title);
    }

    public static void explain(ServerPlayer p, Spirit s) {
        p.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.spirit_hold.silent", "%s does not answer you. ", s.title).append(how(s)).withStyle(ChatFormatting.GRAY), false);
    }

    /** The line put in front of a shut page's description, or null. {@code key} is the page's lang key. */
    public static Component line(Player p, String key) {
        String[] part = key.split("\\.");                              // anime_multiverse.page.book_wind.sylphs_breath
        if (part.length != 4) return null;
        Spirit s = SpiritHoldRules.ofPage(part[2], part[3]);
        if (s == null || p == null) return null;
        ManasSkillInstance i = SkillAPI.getSkillsFrom(p).getSkill(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, s.book)).orElse(null);
        return i != null && i.getOrCreateTag().getInt(GATE) == SHUT ? how(s) : null;
    }

    // ---------------------------------------------------------------- gaining and losing one
    /** Binds the spirit exactly as the first Spirit Dive does, without the Spirit Charm. Returns why not, or null when it is done ("" = the player was already told). */
    public static Component bind(ServerPlayer p, Spirit s) {
        SpiritSlots slots = SpiritSlots.get(p.getServer());
        UUID owner = slots.owner(s.title);
        if (p.getUUID().equals(owner)) return refusal("mine", "%s already answers you.", s);
        if (owner != null) return refusal("taken", "%s has already chosen another mage.", s);
        if (SpiritBond.bonded(p) && !s.title.equals(SpiritLordSkill.bondedType(p))) return refusal("other", "Another spirit is bound to you; %s stays away.", s);
        if (Bonds.refuse(p, Bonds.Kind.SPIRIT, "a spirit bond")) return Component.empty();
        if (!slots.claim(s.title, p.getUUID())) return refusal("taken", "%s has already chosen another mage.", s);
        SpiritBond.bond(p, s.title);
        refresh(p);
        MultiverseSync.markDirty(p);
        return null;
    }

    private static Component refusal(String key, String text, Spirit s) { return Component.translatableWithFallback("message.anime_multiverse.spirit_hold." + key, text, s.title); }

    /** Admin: the spirit leaves this player for good: slot, bond, Spirit Lord skill and the Tensura spirit of the element. False when they did not hold it. */
    public static boolean take(ServerPlayer p, Spirit s) {
        if (!held(p, s)) return false;
        if (s.title.equals(SpiritLordSkill.bondedType(p))) {
            if (SpiritLordSkill.instance(p).isPresent()) SkillAPI.getSkillsFrom(p).forgetSkill(NUSkills.SPIRIT_LORD.getId());
            SpiritBond.forget(p);
        }
        SpiritSlots slots = SpiritSlots.get(p.getServer());
        if (p.getUUID().equals(slots.owner(s.title))) slots.release(s.title);
        var spirits = TensuraStorages.getSpiritFrom(p);
        if (tensuraSpirit(p, s)) {                                      // Tensura can only clear all levels at once: put the others back
            Map<Element, SpiritualMagic.SpiritLevel> keep = new EnumMap<>(Element.class);
            for (Element e : Element.values()) if (e != Element.valueOf(s.element) && spirits.getSpiritLevel(e) != null) keep.put(e, spirits.getSpiritLevel(e));
            spirits.clearSpiritLevel();
            keep.forEach(spirits::setSpiritLevel);
            spirits.markDirty();
        }
        refresh(p);
        MultiverseSync.markDirty(p);
        return true;
    }
}
