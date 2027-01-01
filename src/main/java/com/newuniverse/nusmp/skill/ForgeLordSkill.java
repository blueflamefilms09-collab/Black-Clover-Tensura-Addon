package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.UltimateClass;
import dev.architectury.networking.NetworkManager;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.subclass.IRefining;
import io.github.manasmods.tensura.ability.subclass.IResearcherEnchanter;
import io.github.manasmods.tensura.ability.subclass.ISynthesisSeparation;
import io.github.manasmods.tensura.menu.UncraftingMenu;
import io.github.manasmods.tensura.menu.container.SpatialStorageContainer;
import io.github.manasmods.tensura.network.s2c.OpenDegenerateMenuPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

import java.util.List;

/**
 * Lord of the Forge (Ultimate, class LORD): the real skill of the Sage-Forge Hammer. It rebuilds the crafting side of
 * Degenerate (uncraft, enchant synthesis/separation, ore separation), Godly Craftsman (vault, crafting grid, instant smelt,
 * enchant + engraving library) and Great Sage / Raphael (refining) by implementing Tensura's own interfaces, so the menus,
 * anti-dupe rules and blacklists are Tensura's, not copies.
 * Works only while: Forge Anvil is learned (the second Ultimate slot), the hammer is in the main hand, and the hammer is bound to this player.
 * Cost: a press = one skill lookup + one item check; the refining tick only runs Tensura's own refining tick.
 */
public class ForgeLordSkill extends NUSkill implements ISynthesisSeparation, IResearcherEnchanter, IRefining<ForgeLordSkill> {
    @Override protected int[] nameColors() { return new int[]{0xFFD04A, 0xFF8A2A, 0xFFF3C0}; }

    static final SkillText TEXT = SkillText.of("forge_lord", "Lord of the Forge",
            "The Sage-Forge Hammer's will. Hold the hammer in your main hand and use a mode: Vault (storage, a crafting grid and an instant smelt), Reforge (turn an item back into its parts), Refine (refine items, 10 s rest), Engrave (put an engraving on a weapon, 10 s rest) and Separate (split ore and cleanse yourself). Needs Forge Anvil, which takes the second Ultimate slot. No rest longer than ten seconds.");

    // Degenerate's and Godly Craftsman's defaults (see SKILLS_DIGEST.md §1.1, §2.3)
    static final List<String> ENGRAVINGS = List.of("tensura:dead_end_rainbow", "tensura:holy_coat", "tensura:magic_interference", "tensura:tsukumogami",
            "tensura:barrier_piercing", "tensura:breathing_support", "tensura:crushing", "tensura:energy_steal", "tensura:elemental_boost",
            "tensura:elemental_resistance", "tensura:energy_protection", "tensura:holy_weapon", "tensura:intangibility", "tensura:magic_weapon",
            "tensura:magicule_absorption", "tensura:magic_capacity", "tensura:magic_protection", "tensura:severance", "tensura:slotting",
            "tensura:soul_eater", "tensura:spiritual_protection", "tensura:severance_protection", "tensura:sturdy", "tensura:swift");
    static final List<String> SPECIAL = List.of("tensura:dead_end_rainbow", "tensura:holy_coat", "tensura:magic_interference", "tensura:tsukumogami",
            "tensura:enervation", "tensura:lethargy", "tensura:sealing", "tensura:stagnation", "tensura:ruination", "tensura:vitality",
            "tensura:vigor", "tensura:transcendence", "tensura:growth", "tensura:restoration");
    static final List<String> NO_BONUS = List.of("minecraft:aqua_affinity", "minecraft:channeling", "minecraft:flame", "minecraft:infinity",
            "minecraft:mending", "minecraft:silk_touch", "minecraft:binding_curse", "minecraft:vanishing_curse");
    static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));

    public ForgeLordSkill() { super(SkillType.ULTIMATE, TEXT, true); }

    @Override public UltimateClass ultimateClass() { return UltimateClass.LORD; }
    @Override public int getModes(ManasSkillInstance instance) { return ForgeRules.MODES; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int mode, boolean reverse) { return ForgeRules.nextMode(mode, reverse); }
    @Override public String getModeId(ManasSkillInstance i, int mode) {
        return switch (mode) { case 0 -> "forge_lord.vault"; case 1 -> "forge_lord.reforge"; case 2 -> "forge_lord.refine";
            case 3 -> "forge_lord.engrave"; default -> "forge_lord.separate"; };
    }

    // ------------------------------------------------------------------ the press
    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive() || !NUConfig.FORGE_SKILLS.get()) return;
        ForgeRules.Verdict v = ForgeRules.canUse(hasAnvil(p), ForgeHammer.isHammer(p.getMainHandItem()), ForgeHammer.isOwner(p.getMainHandItem(), p));
        if (v != ForgeRules.Verdict.OK) { SkillUtil.fail(p, refusal(v)); return; }
        if (instance.onCoolDown(mode)) { SkillUtil.fail(p, SkillMsg.t("forge_lord.cooldown", "The forge is still cooling.")); return; }
        double price = price(instance, p, ForgeRules.mpCost(mode));
        if (!charge(instance, p, mode, price)) return;
        boolean ok = switch (mode) {
            case ForgeRules.VAULT -> { openSpatialStorage(p, instance); yield true; }
            case ForgeRules.REFORGE -> openReforge(p);
            case ForgeRules.REFINE -> { openRefiningMenu(p, instance); yield true; }
            case ForgeRules.ENGRAVE -> { IResearcherEnchanter.addSelectedEnchantments(p, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY, this, true); openEnchantingMenu(p, instance); yield true; }
            default -> separate(p, instance);
        };
        if (!ok) { SkillUtil.refund(p, price); return; }
        // shortcut: the cooldown starts when a menu OPENS, even if the player closes it unused; upgrade by charging on PlayerContainerEvent.Close when the menu changed something
        cooldown(instance, mode, ForgeRules.masteredTicks((int) (ForgeRules.cooldownTicks(mode) * NUConfig.FORGE_COOLDOWN_SCALE.get()), masteryFrac(instance)));
        p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6f, 1.3f);
        grow(instance, p, 1);
    }

    static boolean hasAnvil(ServerPlayer p) {
        return SkillAPI.getSkillsFrom(p).getSkill(NUSkills.FORGE_ANVIL.getId()).isPresent();
    }

    private static Component refusal(ForgeRules.Verdict v) {
        return switch (v) {
            case NO_ANVIL -> SkillMsg.t("forge_lord.no_anvil", "Lord of the Forge needs Forge Anvil: the hammer's power fills two Ultimate slots.");
            case NO_HAMMER -> SkillMsg.t("forge_lord.no_hammer", "Hold the Sage-Forge Hammer in your main hand.");
            default -> SkillMsg.t("forge_lord.not_owner", "This hammer answers only to its bound smith.");
        };
    }

    // ------------------------------------------------------------------ Degenerate's uncrafting menu (the same sequence DegenerateSkill runs)
    private boolean openReforge(ServerPlayer p) {
        p.closeContainer();
        p.nextContainerCounter();                              // needs the access transformer in HAMMER_MASTER.md §6
        int id = p.containerCounter;
        NetworkManager.sendToPlayer(p, new OpenDegenerateMenuPayload(OpenDegenerateMenuPayload.MenuType.CRAFTING, id, p.getId(), NUSkills.FORGE_LORD.getId()));
        p.containerMenu = new UncraftingMenu(id, p.getInventory(), this);
        p.initMenu(p.containerMenu);
        NeoForge.EVENT_BUS.post(new PlayerContainerEvent.Open(p, p.containerMenu));
        return true;
    }

    // ------------------------------------------------------------------ Degenerate's Separate, block half (x2 ore, x3 mastered) + self-cleanse in air
    private boolean separate(ServerPlayer p, ManasSkillInstance instance) {
        BlockHitResult hit = p.level().clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(5)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.BLOCK) { SkillUtil.cleanse(p); return true; }
        ServerLevel lvl = p.serverLevel();
        BlockPos pos = hit.getBlockPos();
        BlockState st = lvl.getBlockState(pos);
        if (!st.is(ORES) || !p.mayUseItemAt(pos, hit.getDirection(), p.getMainHandItem())) {
            SkillUtil.fail(p, SkillMsg.t("forge_lord.separate.none", "Nothing here to separate."));
            return false;
        }
        int times = ForgeRules.separateMultiplier(instance.isMastered(p));
        List<ItemStack> drops = Block.getDrops(st, lvl, pos, lvl.getBlockEntity(pos), p, ItemStack.EMPTY);
        for (int k = 0; k < times; k++) for (ItemStack d : drops) Block.popResource(lvl, pos, d.copy());
        lvl.setBlock(pos, st.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || st.getBlock().getDescriptionId().contains("deepslate") ? Blocks.DEEPSLATE.defaultBlockState()
                : st.is(BlockTags.NETHER_CARVER_REPLACEABLES) ? Blocks.NETHERRACK.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
        return true;
    }

    // ------------------------------------------------------------------ refining runs on Tensura's tick
    @Override public boolean canTick(ManasSkillInstance instance, LivingEntity entity) { return true; }
    @Override public void onTick(ManasSkillInstance instance, LivingEntity entity) {
        if (entity instanceof ServerPlayer p) onRefiningTick(instance, p);
    }

    // ------------------------------------------------------------------ Tensura interface settings
    @Override public int getMaximumBonusLevel() { return ForgeRules.BONUS_LEVELS; }
    @Override public List<String> getSeparateBlacklistEnchantments() { return ENGRAVINGS; }
    @Override public List<String> getSynthesisBlacklistEnchantments() { return ENGRAVINGS; }
    @Override public List<String> getBonusLevelBlackListEnchantments() { return concat(NO_BONUS, SPECIAL, ENGRAVINGS); }
    @Override public List<String> getBlacklistEnchantments() { return SPECIAL; }
    @Override public List<String> getBlackListBonusLevelEnchantments() { return ENGRAVINGS; }
    @Override public float getCurseChancePerEngraving() { return ForgeRules.CURSE_CHANCE; }
    @Override public boolean isAllowedToCopyEnchantments(LivingEntity e, ItemStack s) { return !s.isEmpty(); } // Godly Craftsman: any item, not only books

    @Override
    public SpatialStorageContainer getSpatialStorage(ManasSkillInstance instance, HolderLookup.Provider reg) {
        SpatialStorageContainer c = new SpatialStorageContainer(54, 256);   // Godly Craftsman's size
        c.fromTag(instance.getOrCreateTag().getList("SpatialStorage", 10), reg);
        return c;
    }

    /** Forgetting the skill drops the vault on the ground instead of deleting it. */
    @Override
    public void onForgetSkill(ManasSkillInstance instance, LivingEntity entity) {
        super.onForgetSkill(instance, entity);
        if (entity instanceof net.minecraft.world.entity.player.Player p && !p.level().isClientSide()) dropAllItems(instance, p);
    }

    @SafeVarargs
    private static List<String> concat(List<String>... ls) {
        return java.util.Arrays.stream(ls).flatMap(List::stream).distinct().toList();
    }
}
