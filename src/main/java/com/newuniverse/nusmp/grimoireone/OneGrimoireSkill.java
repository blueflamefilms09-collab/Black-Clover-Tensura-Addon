package com.newuniverse.nusmp.grimoireone;

import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.ability.TensuraSkill;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * The one "Grimoire" skill: a face over the player's grimoire books. The books stay learned and keep their own pages, unlock bits, mastery and cooldowns (nothing in a save moves);
 * this skill shows the open book's pages as its modes and hands every key press to that book's instance. EXTRA, not Unique: a Unique skill can be refused to a second player.
 */
public class OneGrimoireSkill extends Skill {
    /** Tags on this skill's instance: the open book's skill id, and the book the running key press started on. */
    static final String ACTIVE = "Active", PRESSED = "Pressed", HELD = "Held";

    public OneGrimoireSkill() { super(SkillType.EXTRA); }

    @Override public ResourceLocation getSkillIcon() {
        return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/grimoire/forbidden.png");
    }

    @Override public TensuraSkillInstance createDefaultInstance() {
        return new TensuraSkillInstance(this) {
            @Override public MutableComponent getDisplayName() {
                ManasSkillInstance book = active(this);
                return book == null ? super.getDisplayName() : super.getDisplayName().append(": ").append(book.getDisplayName());
            }
        };
    }

    /** The player's grimoire books, in registry order. */
    static List<ManasSkillInstance> books(Skills skills) {
        List<ManasSkillInstance> out = new ArrayList<>();
        for (ResourceLocation id : NUSkills.allGrimoireSkillIds()) skills.getSkill(id).ifPresent(out::add);
        return out;
    }

    static ManasSkillInstance active(ManasSkillInstance front) {
        if (!front.hasOwningStorage()) return null;
        List<ManasSkillInstance> books = books(front.getOwningStorage());
        CompoundTag t = front.getTag();
        String want = t == null ? "" : t.getString(ACTIVE);
        for (ManasSkillInstance b : books) if (b.getSkillId().toString().equals(want)) return b;
        return books.isEmpty() ? null : books.get(0);
    }

    static void open(ManasSkillInstance front, ManasSkillInstance book) {
        front.getOrCreateTag().putString(ACTIVE, book.getSkillId().toString());
        front.getOrCreateTag().putString(PRESSED, "");
        mirror(front, book);
        front.markDirty();
    }

    /** The menus read this instance, so it carries a copy of the open book's cooldowns and mastery. */
    static void mirror(ManasSkillInstance front, ManasSkillInstance book) {
        if (!book.getCooldownList().equals(front.getCooldownList())) {
            front.setCoolDownList(new ArrayList<>(book.getCooldownList()));
            front.markDirty();
        }
        if (front.getMastery() != book.getMastery()) front.setMastery(book.getMastery());
    }

    private static int pages(ManasSkillInstance front) {
        ManasSkillInstance book = active(front);
        return book == null ? 0 : book.getModes();
    }

    @Override public int getModes(ManasSkillInstance front) {
        if (!front.hasOwningStorage()) return 1;
        return Math.max(1, pages(front) + (books(front.getOwningStorage()).size() > 1 ? 1 : 0));
    }

    @Override public int nextMode(LivingEntity e, ManasSkillInstance front, int mode, boolean reverse) {
        ManasSkillInstance book = active(front);
        if (book == null || !(book.getSkill() instanceof TensuraSkill s)) return 0;
        return OneGrimoireRules.next(mode, book.getModes(), books(front.getOwningStorage()).size() > 1, reverse, m -> s.nextMode(e, book, m, reverse));
    }

    @Override public String getModeId(ManasSkillInstance front, int mode) { return "one_grimoire." + mode; }

    @Override public Component getModeName(ManasSkillInstance front, int mode) {
        ManasSkillInstance book = active(front);
        if (book == null || !(book.getSkill() instanceof TensuraSkill s)) return Component.translatableWithFallback("anime_multiverse.skill.grimoire", "Grimoire");
        if (mode >= book.getModes()) return Component.translatableWithFallback("anime_multiverse.skill.mode.grimoire_next_book", "Next Book");
        return s.getModeName(book, mode);
    }

    @Override public double getMagiculeCost(LivingEntity e, ManasSkillInstance front, int mode) {
        ManasSkillInstance book = active(front);
        return book != null && book.getSkill() instanceof TensuraSkill s && mode < book.getModes() ? s.getMagiculeCost(e, book, mode) : 0;
    }

    @Override public int getMaxHeldTime(ManasSkillInstance front, LivingEntity e) { return 200; }

    @Override public void onPressed(ManasSkillInstance front, LivingEntity e, int key, int mode) {
        ManasSkillInstance book = active(front);
        if (book == null) return;
        if (mode >= book.getModes()) { turn(front, e); return; }
        front.getOrCreateTag().putString(PRESSED, book.getSkillId().toString());
        book.onPressed(e, key, mode);
        mirror(front, book);
    }

    @Override public boolean onHeld(ManasSkillInstance front, LivingEntity e, int heldTicks, int mode) {
        ManasSkillInstance book = pressed(front, mode);
        return book == null || book.onHeld(e, heldTicks, mode);
    }

    @Override public void onRelease(ManasSkillInstance front, LivingEntity e, int heldTicks, int key, int mode) {
        ManasSkillInstance book = pressed(front, mode);
        if (book == null) return;
        book.onRelease(e, heldTicks, key, mode);
        mirror(front, book);
    }

    /** The open book, only when the running press started on it: a press that turned the book (or a book swapped mid-hold) must not cast on release. */
    private static ManasSkillInstance pressed(ManasSkillInstance front, int mode) {
        ManasSkillInstance book = active(front);
        CompoundTag t = front.getTag();
        return book != null && mode < book.getModes() && t != null && book.getSkillId().toString().equals(t.getString(PRESSED)) ? book : null;
    }

    private void turn(ManasSkillInstance front, LivingEntity e) {
        List<ManasSkillInstance> books = books(front.getOwningStorage());
        ManasSkillInstance now = active(front);
        if (now == null || books.size() < 2) return;
        ManasSkillInstance next = books.get((books.indexOf(now) + 1) % books.size());
        open(front, next);
        if (e instanceof ServerPlayer p) p.displayClientMessage(next.getDisplayName().copy().withStyle(ChatFormatting.GOLD), true);
    }

    static ManasSkill self() { return NUSkills.GRIMOIRE.get(); }
}
