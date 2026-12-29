package com.newuniverse.nusmp.skill.pact;

import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.subclass.ISpatialStorage;
import io.github.manasmods.tensura.menu.container.SpatialStorageContainer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Storage the way the Predator does it (owner): Tensura's own spatial storage ({@link ISpatialStorage}: its container, its screen with the scroll bar, its sounds, "SpatialStorage" in the skill's data).
 * Silver Tongue holds 135 places, Mephisto 243, a stack up to 256 (the pack's number; Predator: 63 places, 128). Goods that were already in the old paged chest ({@link PactStore.Player#storage}) are moved in the
 * first time the new storage opens, then the old list is empty, so nothing is lost and nothing is doubled. The container, the screen and the saving are Tensura's: the server decides, the client only draws.
 */
public final class PactSpatial {
    private PactSpatial() {}

    public static final int PLACES = 135, PLACES_ULTIMATE = 243, STACK = 256;

    public static SpatialStorageContainer container(ManasSkillInstance inst, HolderLookup.Provider reg, boolean ultimate) {
        SpatialStorageContainer c = new SpatialStorageContainer(ultimate ? PLACES_ULTIMATE : PLACES, STACK);
        c.fromTag(inst.getOrCreateTag().getList("SpatialStorage", 10), reg);
        return c;
    }

    /** The skill instance that carries the storage: Mephisto, else Silver Tongue, else Client Under Contract. */
    static Optional<ManasSkillInstance> holder(ServerPlayer p) {
        Optional<ManasSkillInstance> m = PactService.makerInstance(p);
        if (m.isPresent()) return m;
        try { return SkillAPI.getSkillsFrom(p).getSkill(NUSkills.CLIENT_UNDER_CONTRACT.get().getRegistryName()); } catch (RuntimeException e) { return Optional.empty(); }
    }

    /** Opens the Tensura storage; false when the player has no deal skill that can hold it (the caller then uses the old chest). */
    static boolean open(ServerPlayer p) {
        Optional<ManasSkillInstance> h = holder(p);
        if (h.isEmpty() || !(h.get().getSkill() instanceof ISpatialStorage s)) return false;
        migrate(p, h.get(), s);
        s.openSpatialStorage(p, h.get());
        return true;
    }

    private static void migrate(ServerPlayer p, ManasSkillInstance inst, ISpatialStorage s) {
        if (p.getServer() == null) return;
        PactStore st = PactStore.get(p.getServer());
        java.util.List<String> old = st.player(p.getUUID()).storage;
        boolean any = false;
        for (int i = 0; i < old.size(); i++) {
            String t = old.get(i);
            if (t == null || t.isEmpty()) continue;
            ItemStack it;
            try { it = ItemStack.parseOptional(p.getServer().registryAccess(), TagParser.parseTag(t)); }
            catch (com.mojang.brigadier.exceptions.CommandSyntaxException | RuntimeException e) { continue; }
            if (it.isEmpty()) { old.set(i, ""); continue; }
            if (s.addItemToSpatialStorage(inst, p, it) || it.isEmpty()) { old.set(i, ""); any = true; }   // leftovers stay in the old list for the next try
        }
        if (any) st.setDirty();
    }
}
