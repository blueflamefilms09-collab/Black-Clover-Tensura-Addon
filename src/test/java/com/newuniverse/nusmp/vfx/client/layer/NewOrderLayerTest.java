package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.vfx.client.OrderMesh;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Every effect of New Order is really drawn, and never hits its limit (a full mesh silently leaves shapes out). */
class NewOrderLayerTest {
    static float size(Rule r, int phase) {
        if (phase == OrderRules.FX_SPEAK) return 0.8f;
        if (phase == OrderRules.FX_HIT) return r == Rule.GIANT ? 3f : 1.2f;
        return switch (r) { case WORLD -> 48f; case SANCTUARY -> 16f; case GRAVITY -> 10f; case VACUUM -> 24f; case SLICK -> 5f; case WEAPON -> 5f; case WALL -> 2.5f; case CATCH -> 0.6f; default -> 1.1f; };
    }

    @Test
    void everySceneIsDrawnAndUnderItsLimit() {
        NewOrderLayer layer = new NewOrderLayer();
        StringBuilder most = new StringBuilder();
        for (Rule r : Rule.values()) for (int phase : new int[]{OrderRules.FX_START, OrderRules.FX_HIT, OrderRules.FX_SPEAK, OrderRules.FX_HOLD, OrderRules.FX_STAY}) for (int shape = 0; shape < Math.max(1, OrderRules.shapes(r).length); shape++) {
            if (phase == OrderRules.FX_HIT && !java.util.Set.of(Rule.BIND, Rule.GIANT, Rule.WORLD, Rule.REBEL, Rule.WEAPON, Rule.REFUSE, Rule.FOOTING).contains(r)) continue;      // the server sends no blow for the others
            if (phase == OrderRules.FX_HOLD && r != Rule.BIND && r != Rule.CATCH) continue;                                                                                                                                      // only these two hold or wait
            int max = 0;
            for (float age = 0.5f; age < 60; age += 1.5f) for (Vector3f at : new Vector3f[]{new Vector3f(0.1f, -1.6f, 0.1f), new Vector3f(3, -1.6f, 7), new Vector3f(20, 6, -25), new Vector3f(5, -8, 70)}) for (float out : new float[]{1f, 0.4f}) {
                layer.mesh().begin(1f);
                layer.scene(r, phase, at, phase == OrderRules.FX_HOLD ? new Vector3f(0, 1.8f, 0) : new Vector3f(0, 0, 1), size(r, phase), age, Math.min(1f, age / 8f), out, OrderRules.colour(r), 1f, OrderRules.fxSeed(OrderRules.shaped(99, shape), r, phase));
                max = Math.max(max, layer.mesh().quads());
            }
            assertTrue(max > 0, r + "/" + shape + " draws nothing in phase " + phase);
            assertTrue(max < OrderMesh.MAX_QUADS, r + " fills the mesh in phase " + phase);
            most.append(r).append('/').append(phase).append('=').append(max).append(' ');
        }
        for (int phase : new int[]{OrderRules.FX_HIT, OrderRules.FX_HOLD}) {                                     // flagSwords=false keeps the old look
            layer.mesh().begin(1f);
            layer.scene(Rule.WEAPON, phase, new Vector3f(3, -1.6f, 7), new Vector3f(0, 0, 1), 1.1f, 5f, 1f, 1f, OrderRules.colour(Rule.WEAPON), 1f, OrderRules.fxSeed(99, Rule.WEAPON, phase));
            assertTrue(layer.mesh().quads() > 0, "the old weapon look is gone in phase " + phase);
        }
        System.out.println(most);
    }
}
