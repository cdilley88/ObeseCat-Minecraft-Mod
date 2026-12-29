package com.fende.obesecat.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ObeseCatMoonRendererTest {

    @Test
    void rendersOnlyInFirstPersonWithSniperPacoUnderNormalSky() {
        assertTrue(ObeseCatMoonRenderer.shouldRenderMoon(true, true, true));
        assertFalse(ObeseCatMoonRenderer.shouldRenderMoon(false, true, true));
        assertFalse(ObeseCatMoonRenderer.shouldRenderMoon(true, false, true));
        assertFalse(ObeseCatMoonRenderer.shouldRenderMoon(true, true, false));
    }

    @Test
    void mapsMoonPhasesToMatchVanillaOrientationWithoutMirroringCat() {
        assertEquals(0, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(0)); // Full Moon
        assertEquals(7, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(1)); // Waning Gibbous -> right-side lit sprite
        assertEquals(6, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(2)); // Third Quarter
        assertEquals(5, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(3)); // Waning Crescent
        assertEquals(4, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(4)); // New Moon
        assertEquals(3, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(5)); // Waxing Crescent -> left-side lit sprite
        assertEquals(2, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(6)); // First Quarter
        assertEquals(1, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(7)); // Waxing Gibbous

        // Wrap-around / negative inputs
        assertEquals(0, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(8));
        assertEquals(1, ObeseCatMoonRenderer.mapMoonPhaseToSpriteIndex(-1));
    }
}
