package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.avatar.AvatarSoulForgeConfig;
import com.newuniverse.nusmp.avatar.item.GenesisCoreItem;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.avatarpath.AvatarGod;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * The Soul Forge turns a mastered Unique Skill into its Ultimate. The player gives part of their own soul to a Genesis Core (use it: it costs health and then carries their name),
 * brings it to the forge with the offering of that skill, and uses the forge. With {@code evolveAtForge} off skills evolve by themselves at full mastery, as before.
 * Cost: nothing per tick beyond the 5 s evolution look that was there already; one inventory look per use of the forge.
 */
public final class SoulForgeEvolution {
    private SoulForgeEvolution() {}

    private static final String SOUL = "nusmpSoul", SOUL_NAME = "nusmpSoulName", TOLD = "nusmp_forge_told";
    /** The player standing at a forge while it works. Server thread only, never kept between calls. */
    private static ServerPlayer at;
    private static boolean heard;
    /** The one skill chosen on the Soul Forge screen, null = the first that is ready. */
    private static ResourceLocation only;

    /** What a skill asks for besides the soul: an item and how many. */
    record Offering(Item item, int count) {}

    // ------------------------------------------------------------------ the core
    /** Draws part of the player's soul into one empty core of the stack. */
    public static boolean imbue(ServerPlayer p, ItemStack stack) {
        if (soul(stack) != null) {
            p.displayClientMessage(SkillMsg.t("forge.core_full", "This core already carries a soul. Take it to a Soul Forge.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return false;
        }
        float cost = AvatarSoulForgeConfig.soulHealth();
        if (!p.hasInfiniteMaterials()) {
            if (p.getHealth() <= cost) {
                p.displayClientMessage(SkillMsg.t("forge.too_weak", "You are too weak to give up a part of your soul (%s hearts).", (int) Math.ceil(cost / 2)).withStyle(ChatFormatting.RED), true);
                return false;
            }
            p.setHealth(p.getHealth() - cost);
        }
        ItemStack core = stack.split(1);
        fill(core, p.getUUID(), p.getGameProfile().getName());
        if (!p.getInventory().add(core)) p.drop(core, false);
        com.newuniverse.nusmp.avatar.ritual.RitualFx.emerge(p.serverLevel(), p.position(), 0xFF7FE8FF);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5f, 0.8f);
        p.displayClientMessage(SkillMsg.t("forge.imbued", "A part of your soul now sleeps in the core.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
        NusmpEvents.fire(p, "forge.soul_core");
        return true;
    }

    static void fill(ItemStack core, UUID owner, String name) {
        CustomData.update(DataComponents.CUSTOM_DATA, core, t -> {
            t.putUUID(SOUL, owner);
            t.putString(SOUL_NAME, name);
        });
        core.set(DataComponents.ITEM_NAME, SkillMsg.t("forge.core_name", "Genesis Core (part of %s's soul)", name));
    }

    /** Whose soul a core carries, or null. */
    static UUID soul(ItemStack s) {
        CompoundTag t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return t.hasUUID(SOUL) ? t.getUUID(SOUL) : null;
    }

    public static boolean isSoulCore(ItemStack s) { return GenesisCoreItem.is(s) && soul(s) != null; }

    // ------------------------------------------------------------------ the forge
    /** A player uses the forge: evolves the first of their mastered skills whose price they carry, else says what is missing. */
    public static boolean use(ServerPlayer p, BlockPos forge) {
        if (!AvatarSoulForgeConfig.evolveAtForge()) return false;
        if (!com.newuniverse.nusmp.NUGameRules.skillEvolution(p.level())) {
            p.displayClientMessage(SkillMsg.t("forge.off", "Skills do not evolve on this server.").withStyle(ChatFormatting.RED), true);
            return true;
        }
        heard = false;
        if (!forge(p, forge, null) && !heard)
            p.sendSystemMessage(SkillMsg.t("forge.nothing", "The Soul Forge finds no skill that is ready. Master a Unique Skill that has an Ultimate form to 100%% first.").withStyle(ChatFormatting.GRAY));
        return true;
    }

    /** Evolves {@code skill} (null: the first that is ready) if every condition is met, and takes its price. True when it did. */
    static boolean forge(ServerPlayer p, BlockPos forge, ResourceLocation skill) {
        at = p;
        only = skill;
        boolean done;
        try {
            done = SkillEvolution.check(p) || AvatarGod.tryEvolve(p);
        } finally {
            at = null;
            only = null;
        }
        if (done) {
            var level = p.serverLevel();
            com.newuniverse.nusmp.avatar.ritual.RitualFx.emerge(level, net.minecraft.world.phys.Vec3.atBottomCenterOf(forge.above()), 0xFFC9A0FF);
            level.playSound(null, forge, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1f, 0.7f);
            NusmpEvents.fire(p, "forge.evolved");
        }
        return done;
    }

    /** The screen's button: a part of the soul into the first empty core the player carries. */
    static boolean give(ServerPlayer p) {
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (EMPTY.test(p.getInventory().getItem(k))) return imbue(p, p.getInventory().getItem(k));
        return false;
    }

    private static final Predicate<ItemStack> EMPTY = s -> GenesisCoreItem.is(s) && soul(s) == null;
    static int souls(ServerPlayer p) { return count(p, own(p)); }
    static int empties(ServerPlayer p) { return count(p, EMPTY); }
    static int offered(ServerPlayer p, Offering o) { return count(p, plain(o)); }

    private static boolean needsForge(ManasSkill ult) {
        return AvatarSoulForgeConfig.evolveAtForge() && ult instanceof Skill s && s.getType() == Skill.SkillType.ULTIMATE;
    }

    /** May this skill evolve now? Away from the forge an Ultimate never does, and the player is told once per skill where to go. Takes nothing. */
    public static boolean ready(ServerPlayer p, ManasSkill base, ManasSkill ult) {
        if (at == p && only != null && !only.equals(base.getRegistryName())) return false;      // another skill was chosen on the screen
        if (!needsForge(ult)) return true;
        Offering o = offering(base.getRegistryName().getPath());
        if (at != p) {
            CompoundTag told = p.getPersistentData().getCompound(TOLD);
            String key = base.getRegistryName().toString();
            if (!told.getBoolean(key)) {
                told.putBoolean(key, true);
                p.getPersistentData().put(TOLD, told);
                p.sendSystemMessage(SkillMsg.t("forge.where", "%s is ready to become %s. Give a part of your soul to a Genesis Core (use it), then use a Soul Forge carrying it and %s x %s.",
                        base.getName(), ult.getName(), o.count, o.item.getDescription()).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            return false;
        }
        if (p.hasInfiniteMaterials() || count(p, own(p)) >= 1 && count(p, plain(o)) >= o.count) return true;
        heard = true;
        p.sendSystemMessage(SkillMsg.t("forge.needs", "%s -> %s needs: a Genesis Core with your own soul (%s/1) and %s (%s/%s).", base.getName(), ult.getName(),
                Math.min(1, count(p, own(p))), o.item.getDescription(), Math.min(o.count, count(p, plain(o))), o.count).withStyle(ChatFormatting.LIGHT_PURPLE));
        return false;
    }

    /** Takes the price, once the Ultimate is really learned. */
    public static void pay(ServerPlayer p, ManasSkill base, ManasSkill ult) {
        if (at != p || !needsForge(ult) || p.hasInfiniteMaterials()) return;
        Offering o = offering(base.getRegistryName().getPath());
        take(p, own(p), 1);
        take(p, plain(o), o.count);
    }

    private static Predicate<ItemStack> own(ServerPlayer p) { return s -> GenesisCoreItem.is(s) && p.getUUID().equals(soul(s)); }

    private static Predicate<ItemStack> plain(Offering o) { return s -> s.is(o.item) && soul(s) == null; }

    private static int count(ServerPlayer p, Predicate<ItemStack> what) {
        int n = 0;
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (what.test(p.getInventory().getItem(k))) n += p.getInventory().getItem(k).getCount();
        return n;
    }

    private static void take(ServerPlayer p, Predicate<ItemStack> what, int n) {
        for (int k = 0; k < p.getInventory().getContainerSize() && n > 0; k++) {
            ItemStack s = p.getInventory().getItem(k);
            if (!what.test(s)) continue;
            int some = Math.min(n, s.getCount());
            s.shrink(some);
            n -= some;
        }
    }

    /** The offering of a skill, from the server file ("skill=item*count", "*" for every other skill). */
    static Offering offering(String skill) {
        Offering any = new Offering(Items.NETHER_STAR, 1);
        for (String line : AvatarSoulForgeConfig.offerings()) {
            int eq = line.indexOf('='), star = line.lastIndexOf('*');
            if (eq < 0) continue;
            String key = line.substring(0, eq).trim();
            if (!key.equals(skill) && !key.equals("*")) continue;
            Offering o = parse(line.substring(eq + 1, star > eq ? star : line.length()).trim(), star > eq ? line.substring(star + 1).trim() : "1");
            if (o == null) continue;
            if (key.equals(skill)) return o;
            any = o;
        }
        return any;
    }

    private static Offering parse(String item, String count) {
        try {
            var found = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(item));
            return found.map(i -> new Offering(i, Math.max(1, Integer.parseInt(count)))).orElse(null);
        } catch (RuntimeException bad) {
            return null;                                                       // a typo in the server file falls back to the default offering
        }
    }

    /** Every skill of this player that waits for the forge, for the admin command. */
    public static List<String> waiting(ServerPlayer p) {
        List<String> out = new ArrayList<>();
        for (var s : SkillAPI.getSkillsFrom(p).getLearnedSkills())
            if (s.isMastered(p) && s.getSkill() instanceof Skill k && k.getType() == Skill.SkillType.UNIQUE) {
                Offering o = offering(s.getSkillId().getPath());
                out.add(s.getSkillId().getPath() + ": " + o.count + "x " + BuiltInRegistries.ITEM.getKey(o.item));
            }
        return out;
    }

    /** Admin and test: puts a filled core and the offering of each mastered skill into the player's bag. */
    public static void supply(ServerPlayer p) {
        for (var s : SkillAPI.getSkillsFrom(p).getLearnedSkills()) {
            if (!s.isMastered(p) || !(s.getSkill() instanceof Skill k) || k.getType() != Skill.SkillType.UNIQUE) continue;
            Offering o = offering(s.getSkillId().getPath());
            p.getInventory().add(new ItemStack(o.item, o.count));
        }
        ItemStack core = com.newuniverse.nusmp.avatar.item.AvatarItems.coreStack();
        fill(core, p.getUUID(), p.getGameProfile().getName());
        p.getInventory().add(core);
    }
}
