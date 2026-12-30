package com.fende.obesecat.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TheCarverReworkTest {

    @Test
    @DisplayName("Ritual consumes only the Anvil with zero terrain/catalyst destruction and keeps the Cursed Cleaver")
    void testNonDestructiveRitual() throws Exception {
        String cleaver = Files.readString(Path.of("src/main/java/com/fende/obesecat/item/CursedCleaverItem.java"));
        assertTrue(cleaver.contains("Blocks.SCULK_CATALYST"), "Must require Sculk Catalyst beneath anvil");
        assertTrue(cleaver.contains("level.destroyBlock(pos, false)"), "Must consume only the Anvil");
        assertTrue(cleaver.contains("Level.ExplosionInteraction.NONE"), "Blast must not destroy terrain or catalyst");
        assertFalse(cleaver.contains(".shrink("), "Cursed Cleaver must not be consumed");
        assertFalse(cleaver.contains("spreadSculkAround"), "Must not overwrite surrounding terrain with sculk");
        assertFalse(cleaver.contains("Blocks.SCULK)"), "Must not place sculk blocks");
    }

    @Test
    @DisplayName("The Carver has Warden-sized hitbox, Diablo 1 relentless spacing AI, and preserves loot drops")
    void testWardenScaleAndDiabloAI() throws Exception {
        String entities = Files.readString(Path.of("src/main/java/com/fende/obesecat/registry/ModEntities.java"));
        assertTrue(entities.contains(".sized(1.3F, 2.95F)"), "Hitbox must match Warden height/width");

        String carver = Files.readString(Path.of("src/main/java/com/fende/obesecat/entity/TheCarver.java"));
        assertTrue(carver.contains("Attributes.MOVEMENT_SPEED, 0.31D"));
        assertTrue(carver.contains("Attributes.ATTACK_DAMAGE, 28.0D"));
        assertTrue(carver.contains("Attributes.KNOCKBACK_RESISTANCE, 0.95D"));
        assertTrue(carver.contains("Attributes.STEP_HEIGHT, 1.5D"));
        assertTrue(carver.contains("new MeleeAttackGoal(this, 1.0D, true)"));
        assertTrue(carver.contains("SoundEvents.WARDEN_STEP"));
        assertFalse(carver.contains("TheCarverMeatHookGoal"), "Meat Hook must be removed for spacing gameplay");
        assertFalse(carver.contains("MobEffects.MOVEMENT_SPEED"), "Enrage must keep steady relentless pace");

        assertTrue(carver.contains("ModItems.FLAYED_DEMON_HEART.get()"));
        assertTrue(carver.contains("ModItems.BLOODIED_IRON_HOOK.get()"));
        assertTrue(carver.contains("ModItems.ATOMIC_SEMICONDUCTOR.get()"));
    }

    @Test
    @DisplayName("Custom HierarchicalModel with 3D cleaver and 256x128 non-blank texture are wired cleanly")
    void testModelRendererAndTexture() throws Exception {
        String model = Files.readString(Path.of("src/main/java/com/fende/obesecat/client/model/TheCarverModel.java"));
        assertTrue(model.contains("extends HierarchicalModel<TheCarver>"));
        assertTrue(model.contains("ModelPart::resetPose"));
        for (String part : new String[]{"\"belly\"", "\"apron\"", "\"jaw\"", "\"right_horn\"", "\"left_horn\"", "\"cleaver\""}) {
            assertTrue(model.contains(part), "Missing custom model part: " + part);
        }
        assertTrue(model.contains("LayerDefinition.create(mesh, 256, 128)"));

        String renderer = Files.readString(Path.of("src/main/java/com/fende/obesecat/client/TheCarverRenderer.java"));
        assertFalse(renderer.contains("ItemInHandLayer"), "3D cleaver is part of model; ItemInHandLayer must be removed");
        assertTrue(renderer.contains("poseStack.scale(1.05F, 1.05F, 1.05F)"));

        Path tex = Path.of("src/main/resources/assets/obesecat/textures/entity/the_carver.png");
        assertTrue(Files.exists(tex), "Missing texture: " + tex);
        BufferedImage img = ImageIO.read(tex.toFile());
        assertNotNull(img);
        assertEquals(256, img.getWidth());
        assertEquals(128, img.getHeight());
        int crimson = 0;
        int iron = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int argb = img.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                if (r > 100 && r > g * 1.6 && r > b * 1.6) crimson++;
                if (Math.abs(r - g) < 20 && Math.abs(g - b) < 20 && r > 60) iron++;
            }
        }
        assertTrue(crimson > 1000, "Expected substantial crimson demon flesh/blood pixels, got " + crimson);
        assertTrue(iron > 500, "Expected substantial forged iron/steel pixels, got " + iron);
    }
}
