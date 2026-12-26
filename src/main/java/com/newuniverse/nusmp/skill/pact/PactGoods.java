package com.newuniverse.nusmp.skill.pact;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * What changes hands, on the server: items (taken from the inventory, put into a stack the deal holds), skills (copy / lend / give through ManasCore's own learn and forget) and attributes (modifiers on both
 * players while a deal runs). Everything here only runs on the server thread, for the players that are online; whatever cannot be done to somebody who is offline is queued in {@link PactStore.Player#pending}
 * and done at his next login ({@link PactMail}).
 */
public final class PactGoods {
    private PactGoods() {}

    // ------------------------------------------------------------------ items

    public static ItemStack stackOf(ServerPlayer p, PactGood g) {
        if (g.extra().isEmpty()) {          // "bring me 64 diamonds": only the kind of item and the count are written, any stack of it will do
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(g.id()) == null ? ResourceLocation.withDefaultNamespace("air") : ResourceLocation.tryParse(g.id()));
            return new ItemStack(item, (int) Math.max(1, Math.min(2048, g.amount())));
        }
        try {
            CompoundTag t = TagParser.parseTag(g.extra());
            ItemStack s = ItemStack.parseOptional(p.registryAccess(), t);
            return s;
        } catch (CommandSyntaxException | RuntimeException bad) {
            return ItemStack.EMPTY;
        }
    }

    /** Makes the item good the desk asks for: the stack in the slot, with the count asked (never more than the stack holds). Null when the slot is empty. */
    public static PactGood itemFromSlot(ServerPlayer p, int slot, int count) {
        if (slot < 0 || slot >= p.getInventory().getContainerSize()) return null;
        ItemStack s = p.getInventory().getItem(slot);
        if (s.isEmpty()) return null;
        int n = Math.max(1, Math.min(count, s.getCount()));
        ItemStack one = s.copyWithCount(n);
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(one.getItem()).toString();
        return PactGood.item(id, n, one.saveOptional(p.registryAccess()).toString());
    }

    /** An exact template (a stack the maker wrote with its enchantments) must match in components too; a plain "kind of item" template (no components) matches any stack of that item. */
    static boolean same(ItemStack s, ItemStack template) {
        return template.getComponentsPatch().isEmpty() ? ItemStack.isSameItem(s, template) : ItemStack.isSameItemSameComponents(s, template);
    }

    /** How many of this stack the inventory holds (same item and same components). */
    public static int count(ServerPlayer p, ItemStack template) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (same(s, template)) n += s.getCount();
        return n;
    }

    public static boolean hasItem(ServerPlayer p, PactGood g) {
        ItemStack t = stackOf(p, g);
        return !t.isEmpty() && count(p, t) >= t.getCount();
    }

    /** Takes the stack out of the inventory. Call only after {@link #hasItem}. */
    public static boolean takeItem(ServerPlayer p, PactGood g) {
        ItemStack t = stackOf(p, g);
        if (t.isEmpty() || count(p, t) < t.getCount()) return false;
        int left = t.getCount();
        for (ItemStack s : p.getInventory().items) {
            if (left <= 0) break;
            if (!same(s, t)) continue;
            int take = Math.min(left, s.getCount());
            s.shrink(take);
            left -= take;
        }
        p.getInventory().setChanged();
        return left <= 0;
    }

    public static int freeSlots(ServerPlayer p) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.isEmpty()) n++;
        return n;
    }

    /** Slots an item good needs (one for each full stack and one for the rest). */
    public static int slotsNeeded(ServerPlayer p, PactGood g) {
        ItemStack t = stackOf(p, g);
        return t.isEmpty() ? 1 : (t.getCount() + t.getMaxStackSize() - 1) / Math.max(1, t.getMaxStackSize());
    }

    public static void giveItem(ServerPlayer p, PactGood g) {
        ItemStack t = stackOf(p, g);
        if (!t.isEmpty()) p.getInventory().placeItemBackInInventory(t);
    }

    // ------------------------------------------------------------------ skills

    public static ResourceLocation skillId(PactGood g) { return ResourceLocation.tryParse(g.id()); }

    public static ManasSkill skill(PactGood g) {
        ResourceLocation id = skillId(g);
        return id == null ? null : SkillAPI.getSkillRegistry().get(id);
    }

    /** The skills that may be traded: Tensura's own kinds (common, extra, unique, ultimate), never the two deal skills, the partner's skill, or one on the owner's list. */
    public static boolean tradeable(ManasSkill sk) {
        if (!(sk instanceof Skill s)) return false;
        ResourceLocation id = sk.getRegistryName();
        if (id == null) return false;
        Skill.SkillType t = s.getType();
        if (t != Skill.SkillType.COMMON && t != Skill.SkillType.EXTRA && t != Skill.SkillType.UNIQUE && t != Skill.SkillType.ULTIMATE) return false;
        String path = id.getPath();
        if (com.newuniverse.nusmp.blackclover.GrimoireGuard.blocksCopy(id)) return false;                       // a grimoire stays with its mage
        if (path.equals("silver_tongue") || path.equals("mephisto") || path.equals("client_under_contract") || path.equals("creator_of_avatars") || path.equals("god_of_avatars")) return false;   // the avatars are bound to their owner
        return !PactConfig.isProtected(id.toString()) && !PactConfig.isProtected(path);
    }

    public static PactRules.Rank rank(ManasSkill sk) {
        if (!(sk instanceof Skill s)) return PactRules.Rank.COMMON;
        Skill.SkillType t = s.getType();
        if (t == Skill.SkillType.ULTIMATE) return PactRules.Rank.ULTIMATE;
        if (t == Skill.SkillType.UNIQUE) return PactRules.Rank.UNIQUE;
        if (t == Skill.SkillType.EXTRA) return PactRules.Rank.EXTRA;
        return PactRules.Rank.COMMON;
    }

    public static PactRules.Rank rank(String skillId) {
        ResourceLocation id = ResourceLocation.tryParse(skillId);
        ManasSkill sk = id == null ? null : SkillAPI.getSkillRegistry().get(id);
        return sk == null ? PactRules.Rank.COMMON : rank(sk);
    }

    public static boolean owns(ServerPlayer p, PactGood g) {
        ResourceLocation id = skillId(g);
        return id != null && SkillAPI.getSkillsFrom(p).getSkill(id).isPresent();
    }

    /** A saved copy of a skill instance (its mastery and its own data), so it can be given back as it was. */
    public static String snapshot(ManasSkillInstance i) {
        CompoundTag t = new CompoundTag();
        t.putDouble("m", i.getMastery());
        t.put("d", i.getOrCreateTag().copy());
        return t.toString();
    }

    public static ManasSkillInstance restore(ManasSkill sk, String snap) {
        ManasSkillInstance inst = sk.createDefaultInstance();
        if (snap == null || snap.isEmpty()) return inst;
        try {
            CompoundTag t = TagParser.parseTag(snap);
            inst.setMastery(t.getDouble("m"));
            inst.getOrCreateTag().merge(t.getCompound("d"));
        } catch (CommandSyntaxException | RuntimeException bad) { /* the plain skill is still a skill */ }
        return inst;
    }

    /**
     * Moves a skill from one player to the other the way the good says. Returns the snapshot to keep in the deal ("" when nothing has to be kept), or null when it could not be done (nothing changed).
     * COPY: the receiver learns a copy. LEND and GIVE: the giver loses it and the receiver learns it with the mastery it had; LEND keeps the snapshot so it can go back.
     */
    public static String deliverSkill(ServerPlayer from, ServerPlayer to, PactGood g) {
        ManasSkill sk = skill(g);
        if (sk == null) return null;
        Skills fs = SkillAPI.getSkillsFrom(from), ts = SkillAPI.getSkillsFrom(to);
        Optional<ManasSkillInstance> src = fs.getSkill(sk.getRegistryName());
        if (src.isEmpty()) return null;
        String snap = snapshot(src.get());
        boolean had = ts.getSkill(sk.getRegistryName()).isPresent();
        if (!had) {
            ManasSkillInstance copy = restore(sk, snap);
            if (!ts.learnSkill(copy, SkillMsgs.got(sk.getName()))) return null;
        }
        if (g.how() != PactRules.How.COPY) fs.forgetSkill(sk.getRegistryName());
        return (had ? "had:" : "") + snap;
    }

    /** The end of a lend or a copy: the receiver gives it up, the giver gets a lent one back as it was. */
    public static void returnSkill(ServerPlayer receiverOrNull, ServerPlayer giverOrNull, PactGood g, String kept, PactStore.Player receiverPending, PactStore.Player giverPending) {
        ManasSkill sk = skill(g);
        if (sk == null) return;
        boolean had = kept.startsWith("had:");
        String snap = had ? kept.substring(4) : kept;
        if (!had) {
            if (receiverOrNull != null) SkillAPI.getSkillsFrom(receiverOrNull).forgetSkill(sk.getRegistryName());
            else if (receiverPending != null) receiverPending.pending.add(PactMail.forget(sk.getRegistryName().toString()));
        }
        if (g.how() == PactRules.How.LEND) {
            if (giverOrNull != null) {
                Skills gs = SkillAPI.getSkillsFrom(giverOrNull);
                if (gs.getSkill(sk.getRegistryName()).isEmpty()) gs.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(restore(sk, snap)), SkillMsgs.back(sk.getName()));
            } else if (giverPending != null) giverPending.pending.add(PactMail.skill(sk.getRegistryName().toString(), snap));
        }
    }

    // ------------------------------------------------------------------ attributes

    public static Holder<Attribute> attribute(PactGood.Attr a) {
        return switch (a) {
            case HEALTH -> Attributes.MAX_HEALTH;
            case ARMOR -> Attributes.ARMOR;
            case TOUGHNESS -> Attributes.ARMOR_TOUGHNESS;
            case ATTACK -> Attributes.ATTACK_DAMAGE;
            case SPEED -> Attributes.MOVEMENT_SPEED;
            case LUCK -> Attributes.LUCK;
            case MAGICULE -> TensuraAttributes.MAX_MAGICULE;
            case AURA -> TensuraAttributes.MAX_AURA;
            case MAGICULE_REGEN -> TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER;
            case AURA_REGEN -> TensuraAttributes.AURA_REGENERATION_MULTIPLIER;
            case MAGIC_DEFENCE -> TensuraAttributes.MAGIC_RESISTANCE;
            case SPIRITUAL_HEALTH -> TensuraAttributes.MAX_SPIRITUAL_HEALTH;
        };
    }

    /** The giver's own base value of an attribute (0 when he has none). */
    public static double baseValue(ServerPlayer p, PactGood.Attr a) {
        try {
            AttributeInstance i = p.getAttribute(attribute(a));
            return i == null ? 0.0 : Math.max(0.0, i.getBaseValue());
        } catch (RuntimeException | LinkageError noTensura) {
            return 0.0;
        }
    }

    /** The prefix of every modifier id this system writes, so reconcile can tell its own from everybody else's. */
    public static final String NS = "anime_multiverse";
    public static final String PREFIX = "pact/";

    public static ResourceLocation modifierId(PactDeal d, int side, int index) {
        return ResourceLocation.fromNamespaceAndPath(NS, PREFIX + d.number().toLowerCase(java.util.Locale.ROOT) + "_" + side + "_" + index);
    }

    /** Puts a modifier on a player (replacing an old one of the same id only when the amount changed). */
    public static void setModifier(ServerPlayer p, Holder<Attribute> attr, ResourceLocation id, double amount) {
        try {
            AttributeInstance inst = p.getAttribute(attr);
            if (inst == null) return;
            AttributeModifier now = inst.getModifier(id);
            if (!(Math.abs(amount) > 1.0e-9)) { if (now != null) inst.removeModifier(id); return; }
            if (now != null && now.amount() == amount) return;
            if (now != null) inst.removeModifier(id);
            inst.addPermanentModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        } catch (RuntimeException | LinkageError noTensura) { /* an attribute that is not there is not traded */ }
    }

    /** Takes off every modifier of this system that is not in the wanted set. */
    public static void removeOthers(ServerPlayer p, java.util.Set<ResourceLocation> wanted) {
        try {
            for (var holder : net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.holders().toList()) {
                AttributeInstance inst = p.getAttribute(holder);
                if (inst == null) continue;
                for (AttributeModifier m : java.util.List.copyOf(inst.getModifiers())) {
                    ResourceLocation id = m.id();
                    if (id.getNamespace().equals(NS) && id.getPath().startsWith(PREFIX) && !wanted.contains(id)) inst.removeModifier(id);
                }
            }
        } catch (RuntimeException | LinkageError ignored) { /* nothing to remove */ }
    }

    /** Text pieces. */
    static final class SkillMsgs {
        static net.minecraft.network.chat.MutableComponent got(Object name) { return com.newuniverse.nusmp.skill.SkillMsg.t("pact.skill_got", "A deal gives you %s.", name); }
        static net.minecraft.network.chat.MutableComponent back(Object name) { return com.newuniverse.nusmp.skill.SkillMsg.t("pact.skill_back", "%s comes back to you.", name); }
    }

    /** True when this registry name is one of the deal skills. */
    public static boolean isDealSkill(ManasSkill sk) {
        return sk == NUSkills.SILVER_TONGUE.get() || sk == NUSkills.MEPHISTO.get();
    }
}
