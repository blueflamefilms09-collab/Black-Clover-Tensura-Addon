package com.newuniverse.nusmp.gachaarmour;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why (ART-2 wiring phase 5): the seven approved armour sets of the UR / SUR Gacha followers as real wearable items, 28 pieces (helmet = "_hood", chest = the set id, "_leggings", "_boots", the
 * naming {@code ArmorEngravings} already uses so the engravings come with the set). A player wears them as the same 3D armour the followers show (client/gachaarmour); the item data is plain
 * vanilla armour (defence, toughness, durability) plus a tooltip. No recipes or drops yet (creative tab and /give); no ticks, no packets, no state.
 */
public final class GachaArmourItems {
    private GachaArmourItems() {}

    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(NUSMP.MODID);
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, NUSMP.MODID);

    /** A set: the follower card id (its armour geo), the set id (the chest piece's registry path), defence points (helmet..boots), toughness, knockback resistance, enchantability, tooltip colour. */
    public record SetDef(String npc, String set, int[] points, float toughness, float knockback, int enchant, ChatFormatting colour) {}

    // Balance review (docs/owner/art/gacha_gear_balance.md): light sets 16-17 points, medium 20, heavy 22; none above the Boss Core Aegis (24) or Lucifero's armour (21 with 3.5 toughness)
    // except the heavy Bastion Plate, which stays under the Aegis; the sets cost netherite, so the light ones are not worse than the trophy-only Trophy Plate (16).
    private static final List<SetDef> FIRST = List.of(
            new SetDef("ember_archmage", "cinder_regalia", new int[]{3, 7, 5, 2}, 2.0f, 0f, 30, ChatFormatting.GOLD),
            new SetDef("winterfang", "frost_hunter", new int[]{3, 8, 6, 3}, 2.5f, 0f, 25, ChatFormatting.AQUA),
            new SetDef("hollow_star", "starweaver_vestments", new int[]{3, 7, 5, 2}, 2.0f, 0f, 30, ChatFormatting.LIGHT_PURPLE),
            new SetDef("last_bulwark", "bastion_plate", new int[]{4, 8, 7, 3}, 3.5f, 0.1f, 15, ChatFormatting.YELLOW),
            new SetDef("crimson_sovereign", "crimson_king", new int[]{3, 8, 6, 3}, 3.0f, 0.05f, 25, ChatFormatting.RED),
            new SetDef("veil_empress", "imperial_veil", new int[]{3, 7, 5, 2}, 2.0f, 0f, 30, ChatFormatting.LIGHT_PURPLE),
            new SetDef("fenrir", "fenrir_bindings", new int[]{3, 6, 5, 2}, 1.5f, 0f, 20, ChatFormatting.AQUA));
    /** The seven, then the sets of the other followers ({@link FollowerArmourRules}), in the order of the registry and the creative tab. */
    public static final List<SetDef> SETS = java.util.stream.Stream.concat(FIRST.stream(), FollowerArmourRules.ALL.stream().filter(FollowerArmourRules.Worn::isNew).map(w -> new SetDef(w.card(), w.set(),
            FollowerArmourRules.points(w), FollowerArmourRules.toughness(w), FollowerArmourRules.knockback(w), FollowerArmourRules.enchant(w), ChatFormatting.GRAY))).toList();

    /** Set by the client's setting {@code followers.newArmour}: the seven sets look like what their followers wear now. The other sets have no other look. */
    public static volatile boolean newLooks = true;

    private static final ArmorItem.Type[] TYPES = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
    private static final Map<String, DeferredItem<GearItem>> GEAR = new LinkedHashMap<>();

    /** The registry path of a piece (0 helmet .. 3 boots) of a set. */
    public static String pieceId(String set, int piece) {
        return switch (piece) { case 0 -> set + "_hood"; case 1 -> set; case 2 -> set + "_leggings"; default -> set + "_boots"; };
    }

    static {
        for (SetDef s : SETS) {
            FollowerArmourRules.Worn w = FollowerArmourRules.of(s.npc());
            Rarity rarity = !w.isNew() ? Rarity.EPIC : switch (w.rank()) { case "SR" -> Rarity.UNCOMMON; case "SSR" -> Rarity.RARE; default -> Rarity.EPIC; };
            DeferredHolder<ArmorMaterial, ArmorMaterial> mat = MATERIALS.register("gacha_" + s.set(), () -> material(s));
            for (int i = 0; i < 4; i++) {
                ArmorItem.Type type = TYPES[i];
                String id = pieceId(s.set(), i);
                GEAR.put(id, REGISTER.register(id, () -> new GearItem(mat, type, s, new Item.Properties().stacksTo(1).durability(type.getDurability(FollowerArmourRules.durability(w))).rarity(rarity))));
            }
        }
    }

    private static ArmorMaterial material(SetDef s) {
        Map<ArmorItem.Type, Integer> defense = Util.make(new EnumMap<>(ArmorItem.Type.class), m -> { for (int i = 0; i < 4; i++) m.put(TYPES[i], s.points()[i]); });
        return new ArmorMaterial(defense, s.enchant(), SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(FollowerArmourRules.netherite(FollowerArmourRules.of(s.npc())) ? net.minecraft.world.item.Items.NETHERITE_INGOT : net.minecraft.world.item.Items.DIAMOND),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "gacha_" + s.set()))), s.toughness(), s.knockback());
    }

    public static void init(IEventBus modBus) {
        MATERIALS.register(modBus);
        REGISTER.register(modBus);
    }

    public static Item piece(String id) { return GEAR.get(id).get(); }

    /** A piece (0 helmet .. 3 boots) of a follower's set. */
    public static ItemStack stack(String set, int piece) { return new ItemStack(piece(pieceId(set, piece))); }

    /** Every registered piece id, set by set. */
    public static List<String> ids() { return new ArrayList<>(GEAR.keySet()); }

    /** The creative tab (armour tab). */
    public static void addTo(CreativeModeTab.Output armour) { for (DeferredItem<GearItem> d : GEAR.values()) armour.accept(d.get()); }

    /** One piece: an ordinary armour item whose worn texture is the follower's own 128 x 128 armour sheet. */
    public static class GearItem extends ArmorItem {
        private final SetDef set;
        private final FollowerArmourRules.Worn worn;

        public GearItem(Holder<ArmorMaterial> material, Type type, SetDef set, Properties p) {
            super(material, type, p);
            this.set = set;
            worn = FollowerArmourRules.of(set.npc());
        }

        /** What two and four pieces of the set do. */
        public List<com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus> bonuses() { return worn == null ? List.of() : worn.bonuses(); }

        /** Drawn as what the follower wears (client/gacha/FollowerArmourModel), not as the cubes of before. */
        public boolean followerLook() { return worn != null && (worn.isNew() || newLooks); }

        public SetDef set() { return set; }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/entity/gacha/" + (followerLook() ? "worn/" + set.npc() + ".png" : set.npc() + "_armour.png"));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.translatable("item.anime_multiverse." + set.set() + ".desc").withStyle(set.colour()));
            com.newuniverse.nusmp.classarmour.ClassArmourBonus.words(bonuses(), tip);
        }
    }
}
