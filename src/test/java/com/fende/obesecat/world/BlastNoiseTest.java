package com.fende.obesecat.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BlastNoiseTest {
    @Test
    void preservesTerrainSamplesAcrossCoordinatesAndSalts() {
        assertEquals(0.5351468920707703, BlastNoise.sample(42, -721, 521L));
        assertEquals(0.617900013923645, BlastNoise.sample(-30000000, 30000000, 888L));
        assertEquals(0.07245731353759766, BlastNoise.sample(13, 42, 307L));
    }
}
