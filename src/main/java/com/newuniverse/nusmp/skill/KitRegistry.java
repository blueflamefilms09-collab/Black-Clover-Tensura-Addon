package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.kit.KitCatalog;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why: registers every skill of the follower kits ({@link KitCatalog}) from its data rows, called once from {@link NUSkills} by one appended line. A new character is a new catalog row and needs no code here.
 * The ids are save keys (an id is never renamed); a registered id is automatically covered by /skilltest and the game rule animeMultiverseAdminSkillTest (docs/owner/admin_skill_testing.md).
 */
public final class KitRegistry {
    private KitRegistry() {}

    /** Row id -> holder, in table order. */
    public static final Map<String, DeferredHolder<ManasSkill, ? extends NUSkill>> HOLDERS = new LinkedHashMap<>();

    /** Registers the skills; returns how many. */
    static int registerAll(DeferredRegister<ManasSkill> reg) {
        for (Kit k : KitCatalog.ALL) {
            for (Row r : k.rows()) {
                if (r.kind() == Kind.EXTRA) HOLDERS.put(r.id(), reg.register(r.id(), () -> new KitExtraSkill(k, r)));
                else HOLDERS.put(r.id(), reg.register(r.id(), () -> new KitUniqueSkill(k, r)));
            }
        }
        return HOLDERS.size();
    }
}
