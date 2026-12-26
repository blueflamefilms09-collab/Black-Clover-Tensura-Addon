package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** Which moves have flowing magic over their solid shapes. A move that is not named here is drawn as before. */
public final class MagicMoves {
    private MagicMoves() {}

    /** Adds the magic of a move at a moment (ticks). False = this move has none. */
    public static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "totality_path_of_totality" -> PathOfTotality.draw(m, t);
            case "primordial_first_fire_breath" -> FirstFire.draw(m, t);
            case "heavenpiercer_breach_of_heaven" -> BreachOfHeaven.draw(m, t);
            case "wtree_the_tree_still_stands" -> TreeStillStands.draw(m, t);
            case "firstdawn_lotus_of_first_light" -> LotusOfFirstLight.draw(m, t);
            default -> { return false; }
        }
        return true;
    }
}
