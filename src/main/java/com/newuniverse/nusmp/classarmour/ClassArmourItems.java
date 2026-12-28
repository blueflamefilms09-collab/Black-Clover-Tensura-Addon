package com.newuniverse.nusmp.classarmour;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.gachaarmour.GachaArmourItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The pieces of the class armours and of the avatar outfits, for players and avatars alike. Drawn like the follower armour (client/gachaarmour); models from docs/previews/avatar_looks/styles/bake_armours.py and tools/armour/build_outfits.py. */
public final class ClassArmourItems {
    private ClassArmourItems() {}

    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(NUSMP.MODID);
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, NUSMP.MODID);
    private static final ArmorItem.Type[] TYPES = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
    private static final Map<String, DeferredItem<Piece>> PIECES = new LinkedHashMap<>();

    static {
        for (ClassArmourRules.Set s : ClassArmourRules.SETS) {
            boolean heavy = s.toughness() >= 2;
            Holder<ArmorMaterial> mat = MATERIALS.register("class_" + s.id(), () -> {
                Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
                for (int i = 0; i < 4; i++) defense.put(TYPES[i], s.points()[i]);
                return new ArmorMaterial(defense, s.enchant(), heavy ? SoundEvents.ARMOR_EQUIP_DIAMOND : SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(heavy ? Items.DIAMOND : s.points()[1] == 7 ? Items.IRON_INGOT : Items.LEATHER),
                        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "class_" + s.id()))), s.toughness(), s.knockback());
            });
            for (int i = 0; i < 4; i++) {
                ArmorItem.Type type = TYPES[i];
                String id = GachaArmourItems.pieceId(s.id(), i);
                PIECES.put(id, REGISTER.register(id, () -> new Piece(mat, type, s)));
            }
        }
    }

    public static void init(IEventBus modBus) {
        MATERIALS.register(modBus);
        REGISTER.register(modBus);
    }

    /** Every piece id, set by set, helmet to boots. */
    public static List<String> ids() { return List.copyOf(PIECES.keySet()); }

    public static ItemStack stack(ClassArmourRules.Set s, int piece) { return new ItemStack(PIECES.get(GachaArmourItems.pieceId(s.id(), piece)).get()); }

    public static void addTo(CreativeModeTab.Output armour) { PIECES.values().forEach(d -> armour.accept(d.get())); }

    public static final class Piece extends GachaArmourItems.GearItem {
        final ClassArmourRules.Set kind;

        Piece(Holder<ArmorMaterial> material, Type type, ClassArmourRules.Set s) {
            super(material, type, new GachaArmourItems.SetDef("class_" + s.id(), s.id(), s.points(), s.toughness(), s.knockback(), s.enchant(), ChatFormatting.GRAY),
                    new Properties().stacksTo(1).durability(type.getDurability(s.durability())).rarity(Rarity.UNCOMMON));
            kind = s;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            super.appendHoverText(stack, ctx, tip, flag);
            if (ClassArmourConfig.strength() <= 0) return;
            tip.add(Component.translatable("tooltip.anime_multiverse.class_armour.full", bonus(1)).withStyle(ChatFormatting.GOLD));
            if (ClassArmourConfig.small() > 0) tip.add(Component.translatable("tooltip.anime_multiverse.class_armour.two", bonus(ClassArmourConfig.small())).withStyle(ChatFormatting.DARK_AQUA));
        }

        private Component bonus(double share) {
            Object[] n = new Object[kind.bonus().count()];
            for (int k = 0; k < n.length; k++) n[k] = new java.text.DecimalFormat("0.#", java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT)).format(kind.bonus().full(k) * share * ClassArmourConfig.strength());
            return Component.translatable("tooltip.anime_multiverse.class_armour." + kind.id(), n);
        }
    }
}
