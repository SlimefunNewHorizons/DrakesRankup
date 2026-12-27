package com.drakescraft.rankup.ability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class EquippedTechniqueTest {

    @Test
    void nothingEquippedMeansNoTechnique() {
        assertNull(DragonBallListener.equippedTechnique(null));
        assertNull(DragonBallListener.equippedTechnique(" "));
        assertNull(DragonBallListener.equippedTechnique("ninguna"));
    }

    @Test
    void equippedTechniqueIsKept() {
        assertEquals("MUI", DragonBallListener.equippedTechnique("mui"));
    }
}
