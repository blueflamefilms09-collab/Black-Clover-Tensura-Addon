package com.newuniverse.nusmp.client.ui.kit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireBootTest {
    @Test
    void everyFrameStaysInItsFillBudget() {
        int worst = 0;
        for (float age = 0; age <= GrimoireBoot.LENGTH; age += 0.25f) {
            int[] n = {0};
            GrimoireBoot.draw((x0, y0, x1, y1, c) -> {
                assertTrue(x1 > x0 && y1 > y0);
                n[0]++;
            }, -56, 0, 400, 240, age);
            worst = Math.max(worst, n[0]);
        }
        assertTrue(worst > 100 && worst < 3000, "worst frame " + worst);
    }
}
