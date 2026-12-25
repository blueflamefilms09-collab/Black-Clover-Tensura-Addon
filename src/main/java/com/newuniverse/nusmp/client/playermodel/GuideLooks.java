package com.newuniverse.nusmp.client.playermodel;

import java.util.List;

/**
 * Why (6.44.0, owner, rule 25): the approved looks of {@code npc_skin_guide} (Asta, Noelle, Charlotte), id {@code gd_<old look id>} in {@code looks_guide.json}. Pure table (no game class) so the unit test reads it;
 * {@link PlayerAssets#bcId} asks it first while the client option {@code bossLooks.guideNpcLooks} is on, so the earlier looks are one switch away. Add-only.
 * 7.30.0 (owner): Lucius in his first form and Sinbad without a Djinn; their other forms keep the earlier looks until they are redone.
 * 7.41.0 (owner): the Tower Wizard. The mages of his tower have look ids of their own ({@code wizard.tower.TowerFolk}), because dungeon people still use the earlier ones.
 */
public final class GuideLooks {
    private GuideLooks() {}

    private static final List<String> OLD = List.of("asta", "noelle_silva", "charlotte_roselei",
            "lucius_zogratis", "gs_sinbad_base", "tower_wizard");

    /** The guide look id of an old look id, or null. A short scan, nothing allocated. */
    public static String of(String id) {
        if (id != null) for (String o : OLD) if (o.equals(id)) return "gd_".concat(o);
        return null;
    }

    public static List<String> oldIds() { return OLD; }
}
