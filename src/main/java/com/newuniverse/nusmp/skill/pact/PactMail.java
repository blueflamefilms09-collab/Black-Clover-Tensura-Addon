package com.newuniverse.nusmp.skill.pact;

import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Things that wait for a player who was offline (a returned item, a lent skill that comes back, a skill that has to go). Delivered at login, at most 200 of them, nothing is ever dropped silently. */
public final class PactMail {
    private PactMail() {}

    public static CompoundTag forget(String skillId) { CompoundTag t = new CompoundTag(); t.putString("op", "forget_skill"); t.putString("id", skillId); return t; }
    public static CompoundTag skill(String skillId, String snapshot) { CompoundTag t = new CompoundTag(); t.putString("op", "give_skill"); t.putString("id", skillId); t.putString("snap", snapshot); return t; }
    public static CompoundTag item(String snbt) { CompoundTag t = new CompoundTag(); t.putString("op", "give_item"); t.putString("snbt", snbt); return t; }

    /** Hands over what waits. Returns how many things were delivered. */
    public static int deliver(ServerPlayer p, PactStore.Player data) {
        if (data.pending.isEmpty()) return 0;
        List<CompoundTag> todo = List.copyOf(data.pending);
        data.pending.clear();
        int n = 0;
        for (CompoundTag t : todo) {
            try {
                ResourceLocation id = ResourceLocation.tryParse(t.getString("id"));
                switch (t.getString("op")) {
                    case "give_item" -> {
                        ItemStack s = ItemStack.parseOptional(p.registryAccess(), net.minecraft.nbt.TagParser.parseTag(t.getString("snbt")));
                        if (!s.isEmpty()) { p.getInventory().placeItemBackInInventory(s); n++; }
                    }
                    case "give_skill" -> {
                        ManasSkill sk = id == null ? null : SkillAPI.getSkillRegistry().get(id);
                        var skills = SkillAPI.getSkillsFrom(p);
                        if (sk != null && skills.getSkill(id).isEmpty() && skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(PactGoods.restore(sk, t.getString("snap"))), PactGoods.SkillMsgs.back(sk.getName()))) n++;
                    }
                    case "forget_skill" -> {
                        if (id != null) { SkillAPI.getSkillsFrom(p).forgetSkill(id); n++; }
                    }
                    default -> { }
                }
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException | RuntimeException bad) { /* a broken entry is dropped, the rest still comes */ }
        }
        return n;
    }

    /** Gives an item now when the player is online, else keeps it for the next login. */
    public static void giveOrKeep(net.minecraft.server.MinecraftServer server, PactStore store, java.util.UUID who, ItemStack stack) {
        if (stack.isEmpty()) return;
        ServerPlayer p = server.getPlayerList().getPlayer(who);
        if (p != null) { p.getInventory().placeItemBackInInventory(stack); return; }
        PactStore.Player data = store.player(who);
        if (data.pending.size() < 200) { data.pending.add(item(stack.saveOptional(server.registryAccess()).toString())); store.setDirty(); }
    }
}
