package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSaga;

/**
 * Why: Jean du Vix, the necromancer who found the floating island years ago and guides the group up to it (the quest to the Nameless island). He is a plain record for the ONE shared NPC entity
 * ({@code anime_multiverse:arc_npc}): no class, renderer or registration of his own. His look is the BASE player-model skin {@code jean_du_vix} (playermodel/looks_nameless.json, made by
 * tools/npc_skin_kit/jean_du_vix.py --base); armour and weapon are added later. His words are the dialogue file {@code arc/dialogue/jean_du_vix.json}. The quest itself (the favour and the
 * way up) is not built yet. Source of the character: the English wiki (ten-ken.fandom.com, Jean du Vix) and the owner's reference pictures.
 */
public final class JeanDuVix {
    private JeanDuVix() {}

    /** The roster key, the dialogue file name and the look id. */
    public static final String ID = "jean_du_vix";

    /** Violet for his name (soul-fire), amber for his eyes. */
    public static final ArcCharacter CHARACTER = ArcCharacter.npc(ID, "Jean du Vix").title("Dark Master of the Dead").source("Reincarnated as a Sword").saga(ArcSaga.ALLIES)
            .colors(0xC890FF, 0xFFB030).magic("soul_corpse").stats(0, 0, 0.25, 0).build();

    public static void registerAll() { ArcRoster.register(CHARACTER); }
}
