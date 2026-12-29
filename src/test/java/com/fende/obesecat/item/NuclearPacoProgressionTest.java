package com.fende.obesecat.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fende.obesecat.world.TacticalNuclearExplosion;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class NuclearPacoProgressionTest {

    @Test
    void verifiesExplosivePacoDetonatesOutsideHitBlockFace() {
        BlockPos hitPos = new BlockPos(10, 64, 20);
        for (Direction face : Direction.values()) {
            Vec3 detonationPos = ExplosivePacoItem.computeBlockFaceDetonationPos(hitPos, face);
            assertEquals(hitPos.relative(face), BlockPos.containing(detonationPos),
                    "Detonation for face " + face + " must sit outside the hit block");
        }

        Vec3 upPos = ExplosivePacoItem.computeBlockFaceDetonationPos(new BlockPos(10, 63, 20), Direction.UP);
        assertEquals(10.5D, upPos.x, 1.0e-6D);
        assertEquals(64.0625D, upPos.y, 1.0e-6D);
        assertEquals(20.5D, upPos.z, 1.0e-6D);

        Vec3 eastPos = ExplosivePacoItem.computeBlockFaceDetonationPos(new BlockPos(10, 64, 20), Direction.EAST);
        assertEquals(11.0625D, eastPos.x, 1.0e-6D);
        assertEquals(64.5D, eastPos.y, 1.0e-6D);
        assertEquals(20.5D, eastPos.z, 1.0e-6D);

        Vec3 downPos = ExplosivePacoItem.computeBlockFaceDetonationPos(new BlockPos(10, 70, 20), Direction.DOWN);
        assertEquals(10.5D, downPos.x, 1.0e-6D);
        assertEquals(69.9375D, downPos.y, 1.0e-6D);
        assertEquals(20.5D, downPos.z, 1.0e-6D);

        Vec3 openPos = ExplosivePacoItem.computeOpenBlockDetonationPos(new BlockPos(10, 64, 20));
        assertEquals(10.5D, openPos.x, 1.0e-6D);
        assertEquals(64.0625D, openPos.y, 1.0e-6D);
        assertEquals(20.5D, openPos.z, 1.0e-6D);
    }

    @Test
    void verifiesExplosivePacoPropertiesAndRecipe() throws Exception {
        Field rangeField = ExplosivePacoItem.class.getDeclaredField("EXPLOSION_RANGE");
        rangeField.setAccessible(true);
        assertEquals(128.0D, (double) rangeField.get(null));

        Field powerField = ExplosivePacoItem.class.getDeclaredField("EXPLOSION_POWER");
        powerField.setAccessible(true);
        assertEquals(4.0F, (float) powerField.get(null), 0.001F);

        Field delayField = ExplosivePacoItem.class.getDeclaredField("BARK_TO_EXPLOSION_DELAY_TICKS");
        delayField.setAccessible(true);
        assertEquals(15, (int) delayField.get(null));

        Field cooldownField = ExplosivePacoItem.class.getDeclaredField("COOLDOWN_TICKS");
        cooldownField.setAccessible(true);
        assertEquals(30, (int) cooldownField.get(null));

        String recipe = Files.readString(Path.of("src/main/resources/data/obesecat/recipe/explosive_paco_transmutation.json"));
        assertTrue(recipe.contains("\"item\": \"obesecat:assault_paco\""));
        assertTrue(recipe.contains("\"item\": \"minecraft:tnt\""));
        assertTrue(recipe.contains("\"id\": \"obesecat:explosive_paco\""));

        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));
        assertTrue(lang.contains("\"item.obesecat.explosive_paco\": \"Explosive Paco\""));
        assertTrue(lang.contains("\"item.obesecat.explosive_paco.caption\""));

        assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/item/explosive_paco.json")));
    }

    @Test
    void verifiesAtomicPacoDoubledCraterAndRecipe() throws Exception {
        // Atomic Paco crater is twice as large (radius 20, max depth 10, scorch 32)
        assertEquals(20, TacticalNuclearExplosion.CRATER_RADIUS);
        assertEquals(10, TacticalNuclearExplosion.CRATER_MAX_DEPTH);
        assertEquals(32, TacticalNuclearExplosion.PERIMETER_SCORCH_RADIUS);

        String recipe = Files.readString(Path.of("src/main/resources/data/obesecat/recipe/atomic_paco_transmutation.json"));
        assertTrue(recipe.contains("\"item\": \"obesecat:explosive_paco\""));
        assertTrue(recipe.contains("\"item\": \"obesecat:trinitite\""));
        assertTrue(recipe.contains("\"id\": \"obesecat:atomic_paco\""));

        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));
        assertTrue(lang.contains("\"item.obesecat.atomic_paco\": \"Atomic Paco\""));
        assertTrue(lang.contains("\"item.obesecat.atomic_paco.caption\""));
    }

    @Test
    void verifiesMirvPacoPropertiesAndRecipe() throws Exception {
        Field rangeField = MirvPacoItem.class.getDeclaredField("EXPLOSION_RANGE");
        rangeField.setAccessible(true);
        assertEquals(512.0D, (double) rangeField.get(null));

        Field delayField = MirvPacoItem.class.getDeclaredField("BARK_TO_EXPLOSION_DELAY_TICKS");
        delayField.setAccessible(true);
        assertEquals(20, (int) delayField.get(null));

        Field cooldownField = MirvPacoItem.class.getDeclaredField("COOLDOWN_TICKS");
        cooldownField.setAccessible(true);
        assertEquals(120, (int) cooldownField.get(null));

        String recipe = Files.readString(Path.of("src/main/resources/data/obesecat/recipe/mirv_paco_transmutation.json"));
        assertTrue(recipe.contains("\"item\": \"obesecat:atomic_paco\""));
        assertTrue(recipe.contains("\"item\": \"minecraft:firework_rocket\""));
        assertTrue(recipe.contains("\"id\": \"obesecat:mirv_paco\""));

        String lang = Files.readString(Path.of("src/main/resources/assets/obesecat/lang/en_us.json"));
        assertTrue(lang.contains("\"item.obesecat.mirv_paco\": \"MIRV Paco\""));
        assertTrue(lang.contains("\"item.obesecat.mirv_paco.caption\""));

        assertTrue(Files.exists(Path.of("src/main/resources/assets/obesecat/models/item/mirv_paco.json")));
    }

    @Test
    void verifiesGuideBooksContainNuclearPacoProgression() throws Exception {
        String assetPaco = Files.readString(Path.of("src/main/resources/assets/obesecat/patchouli_books/guide_book/en_us/entries/companion_entities/paco_line.json"));
        assertTrue(assetPaco.contains("Explosive Paco"));
        assertTrue(assetPaco.contains("Atomic Paco"));
        assertTrue(assetPaco.contains("MIRV Paco"));

        String guideBookContents = Files.readString(Path.of("src/main/java/com/fende/obesecat/item/GuideBookContents.java"));
        assertTrue(guideBookContents.contains("Explosive:§0 Assault + TNT"));
        assertTrue(guideBookContents.contains("Atomic:§0 Explosive + Trinitite"));
        assertTrue(guideBookContents.contains("MIRV:§0 Atomic + Firework Rocket"));
    }

    @Test
    void verifiesHitscanAimingToleranceDeclared() throws Exception {
        java.lang.reflect.Method baseMethod = PacoItem.class.getDeclaredMethod("getHitboxWiggleRoom");
        assertTrue(baseMethod != null);

        java.lang.reflect.Method concussiveMethod = ConcussivePacoItem.class.getDeclaredMethod("getHitboxWiggleRoom");
        assertTrue(concussiveMethod != null);

        java.lang.reflect.Method attackMethod = AttackPacoItem.class.getDeclaredMethod("getHitboxWiggleRoom");
        assertTrue(attackMethod != null);

        java.lang.reflect.Method sniperMethod = SniperPacoItem.class.getDeclaredMethod("getHitboxWiggleRoom");
        assertTrue(sniperMethod != null);
    }
}
