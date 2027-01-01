package com.newuniverse.nusmp.core.magic.profile;

import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.book.GrimoireBook;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.damage.TensuraDamageTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: until 1.92.0 a player who held the grimoires of two attributes that have no hybrid of their own was automatically given a third, "custom" (merged) magic made of the two. The owner removed that
 * feature (1.93.0): two attributes now simply stay two attributes, each with its own grimoire, pages, effects and armour. What cannot simply vanish is what old worlds saved: the 64 skills that
 * cast the merged magics ({@code anime_multiverse:merged_00} .. {@code merged_63}) may sit in a player's saved skill list, and a skill id the registry no longer knows is dropped (or logged) by the skill
 * system on load. So the 64 ids stay registered, as inert {@link RetiredBook}s with no pages, and a player who still holds one has it forgotten at login. The merge generator itself (definitions,
 * commands, syncing, the combined armour and effects) is gone. Nothing of any parent magic was ever altered by it.
 */
public final class RetiredMagic {
    private RetiredMagic() {}

    /** How many merged skills the old feature registered. */
    public static final int SLOTS = 64;

    private static final List<DeferredHolder<ManasSkill, RetiredBook>> ALL = new ArrayList<>();

    /** "merged_07" for slot 7 (the id the old feature used, so saved skills still resolve). */
    public static String pathOf(int slot) { return String.format(java.util.Locale.ROOT, "merged_%02d", slot); }

    /** Called once from NUSkills' static initialiser with its DeferredRegister. */
    public static List<DeferredHolder<ManasSkill, RetiredBook>> registerAll(DeferredRegister<ManasSkill> skills) {
        if (ALL.isEmpty()) for (int k = 0; k < SLOTS; k++) ALL.add(skills.register(pathOf(k), RetiredBook::new));
        return List.copyOf(ALL);
    }

    private static final java.util.Map<String, DeferredHolder<ManasSkill, RetiredBook>> REMOVED = new java.util.LinkedHashMap<>();

    /** The old book ids of the magics the owner had removed ({@link MagicKeys#SUCCESSOR}). */
    public static int registerRemoved(DeferredRegister<ManasSkill> skills) {
        for (String m : new java.util.TreeSet<>(MagicKeys.SUCCESSOR.keySet())) if (!MagicKeys.KEPT_CODE.contains(m)) REMOVED.computeIfAbsent(m, k -> skills.register("book_" + k.toLowerCase(java.util.Locale.ROOT), RetiredBook::new));
        return REMOVED.size();
    }

    /** First of all login listeners: nothing else may meet a removed book. */
    public static void register(IEventBus gameBus) { gameBus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, RetiredMagic::onLogin); }

    /**
     * A grimoire of a removed magic becomes the book of the magic that took over: same cover, leaves, opened pages and mastery. Its owner also gets a Sigil of Affinity, to pick another magic for free,
     * and an owner of Reinforcement gets the four crafted spells. Fused grimoires with a removed parent name the new one. Returns how many books were exchanged.
     */
    public static int swapRemoved(ServerPlayer p) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        int n = 0;
        for (String was0 : new java.util.TreeSet<>(MagicKeys.SUCCESSOR.keySet())) {
            MagicType was = MagicType.valueOf(was0), now = null;
            var old = skills.getSkill(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "book_" + was0.toLowerCase(java.util.Locale.ROOT)));
            if (old.isEmpty()) old = skills.getSkill(com.newuniverse.nusmp.skill.NUSkills.grimoireSkill(was).getRegistryName());
            if (old.isEmpty()) continue;
            var from = old.get();
            com.newuniverse.nusmp.anim.WeaponStore.giveBack(p, from);                          // before its data is copied, or the weapons would exist twice
            List<MagicType> next = new ArrayList<>(List.of(MagicType.byName(was0)));
            next.addAll(com.newuniverse.nusmp.wizard.MagicFlavors.pool());                 // only when a server's unique-skill rule refuses the first one
            for (MagicType m : next) if (takeOver(skills, from, m)) { now = m; break; }
            if (now == null) continue;                                                          // the old book stays, the next login tries again
            skills.forgetSkill(from.getSkillId());
            if (was == MagicType.REINFORCEMENT) com.newuniverse.nusmp.book.CraftedSpells.set(p, null, true);
            p.getInventory().placeItemBackInInventory(com.newuniverse.nusmp.rebirth.RebirthItems.SIGIL_OF_AFFINITY.get().getDefaultInstance());
            p.sendSystemMessage(Component.translatable("anime_multiverse.merge.removed", was.displayName, now.displayName).withStyle(net.minecraft.ChatFormatting.GOLD));
            n++;
        }
        for (var i : List.copyOf(skills.getLearnedSkills())) {
            if (!(i.getSkill() instanceof GrimoireBook) || !i.getOrCreateTag().contains("Fusion")) continue;
            String fusion = i.getOrCreateTag().getString("Fusion"), now = MagicKeys.successorPair(fusion);
            if (now.equals(fusion)) continue;
            i.getOrCreateTag().putString("Fusion", now);
            i.getOrCreateTag().remove("BornName");                                  // named after the old pair
            i.markDirty();
        }
        return n;
    }

    /** True when the player holds the book of {@code now} afterwards, with everything the old one had. */
    private static boolean takeOver(Skills skills, io.github.manasmods.manascore.skill.api.ManasSkillInstance from, MagicType now) {
        GrimoireBook book = com.newuniverse.nusmp.skill.NUSkills.bookFor(now);
        if (book == null) return false;
        if (skills.getSkill(book.getRegistryName()).isPresent()) return true;
        var to = book.createDefaultInstance();
        to.getOrCreateTag().merge(from.getOrCreateTag().copy());
        to.getOrCreateTag().putString("Magic", now.name());
        to.getOrCreateTag().remove("Canon");                                                    // a character bound to the old book
        to.setMastery(from.getMastery());
        return skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(to), (MutableComponent) null);      // free: Tensura refuses a player with too few magicules
    }

    /** A player who still holds one of the retired skills (saved by an older version) has it forgotten. Never throws. */
    static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || ALL.isEmpty()) return;
        try {
            swapRemoved(p);
            Skills skills = SkillAPI.getSkillsFrom(p);
            for (DeferredHolder<ManasSkill, RetiredBook> h : ALL) {
                ResourceLocation id = h.getId();
                skills.getSkill(id).ifPresent(i -> skills.forgetSkill(i.getSkillId()));
            }
        } catch (RuntimeException | LinkageError ex) {
            SafeCast.fault("retired-magic-login", ex);
        }
    }

    /** The inert skill that holds one retired id: no pages, no grimoire, no cast. */
    public static final class RetiredBook extends GrimoireBook {
        public static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/grimoire/merged.png");

        public RetiredBook() { super(MagicType.FLAME, 0xFFB8D8FF, ICON); }

        @Override protected List<BookPage> familyPages() { return List.of(); }

        @Override public ResourceKey<DamageType> damageType() { return TensuraDamageTypes.MAGIC_GENERIC; }

        @Override public String magicId() { return "retired"; }

        @Override public String magicLabel() { return "Retired magic"; }

        @Override public MutableComponent getName() { return Component.translatable("anime_multiverse.merge.retired"); }

        @Override public MutableComponent getSkillDescription() { return Component.translatable("anime_multiverse.merge.retired.description"); }

        @Override protected boolean holdingBook(ServerPlayer p) { return false; }

        @Override protected boolean givesGrimoireItem() { return false; }

        @Override protected boolean universalPages() { return false; }

        @Override protected MagicType summonMagic() { return null; }
    }
}
