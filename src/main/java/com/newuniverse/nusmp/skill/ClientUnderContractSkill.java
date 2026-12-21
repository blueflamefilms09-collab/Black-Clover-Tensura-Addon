package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.pact.PactConfig;
import com.newuniverse.nusmp.skill.pact.PactNet;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Client Under Contract: the skill of the partner. Whoever signs a deal and is no deal maker gets it by himself and loses it with his last deal (the server does that in PactService). Costs nothing, can always be read.
 * Modes: 0 My Contracts, 1 Borrowed, 2 Storage, 3 End a Deal. Nobody has it together with Silver Tongue or Mephisto.
 */
public class ClientUnderContractSkill extends NUSkill implements io.github.manasmods.tensura.ability.subclass.ISpatialStorage {
    static final SkillText TEXT = SkillText.of("client_under_contract", "Client Under Contract",
            "Extra. You signed a deal. This skill shows what you gave, what you got and how long it runs, and lets you end the deals that have a way out for you. It leaves you with your last deal.");

    public ClientUnderContractSkill() { super(SkillType.EXTRA, TEXT, false); }

    @Override public int getModes(ManasSkillInstance instance) { return 4; }

    @Override
    public String getModeId(ManasSkillInstance instance, int mode) {
        return "client_under_contract." + switch (mode) { case 1 -> "borrowed"; case 2 -> "storage"; case 3 -> "end_deal"; default -> "my_contracts"; };
    }

    @Override
    public Component getModeName(ManasSkillInstance instance, int mode) {
        return switch (mode) {
            case 1 -> SkillMsg.mode("client_under_contract.borrowed", "Borrowed");
            case 2 -> SkillMsg.mode("client_under_contract.storage", "Storage");
            case 3 -> SkillMsg.mode("client_under_contract.end_deal", "End a Deal");
            default -> SkillMsg.mode("client_under_contract.my_contracts", "My Contracts");
        };
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer p) || !p.isAlive() || !PactConfig.enabled()) return;
        PactNet.open(p, mode == 3 ? 2 : mode == 2 ? 3 : 1, false);     // pages: 1 the list, 2 the list with End, 3 storage
    }

    /** Storage like the Predator's (owner): Tensura's own spatial storage, see {@link PactSpatial}. */
    @Override
    public io.github.manasmods.tensura.menu.container.SpatialStorageContainer getSpatialStorage(ManasSkillInstance instance, net.minecraft.core.HolderLookup.Provider registries) {
        return com.newuniverse.nusmp.skill.pact.PactSpatial.container(instance, registries, false);
    }
}
