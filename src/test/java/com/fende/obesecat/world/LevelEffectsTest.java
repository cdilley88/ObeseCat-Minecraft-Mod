package com.fende.obesecat.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LevelEffectsTest {
    record World(String dimension) {}
    record Effect(World world, int id) {}

    @Test
    void unloadingReleasesOnlyThatInstanceAcrossQueuesAndAllowsReuse() {
        LevelEffects<World> effects = new LevelEffects<>();
        List<Effect> casts = effects.createList(Effect::world);
        List<Effect> blasts = effects.createList(Effect::world);
        World old = new World("overworld");
        World reopened = new World("overworld");
        World nether = new World("nether");
        casts.addAll(List.of(new Effect(old, 1), new Effect(nether, 2), new Effect(old, 3)));
        blasts.addAll(List.of(new Effect(reopened, 4), new Effect(old, 5)));

        effects.unload(old);
        effects.unload(old);
        assertEquals(List.of(new Effect(nether, 2)), casts);
        assertEquals(List.of(new Effect(reopened, 4)), blasts);

        casts.add(new Effect(reopened, 6));
        effects.unload(reopened);
        assertTrue(blasts.isEmpty());
        assertEquals(List.of(new Effect(nether, 2)), casts);
        effects.unload(nether);
        assertTrue(casts.isEmpty());
    }
}
