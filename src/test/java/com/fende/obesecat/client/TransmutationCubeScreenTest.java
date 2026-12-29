package com.fende.obesecat.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class TransmutationCubeScreenTest {

    @Test
    void guiTextureExistsAndIs256x256Png() throws Exception {
        Path texturePath = Path.of("src/main/resources/assets/obesecat/textures/gui/transmutation_cube.png");
        assertTrue(Files.exists(texturePath), "transmutation_cube.png GUI atlas must exist");

        byte[] bytes = Files.readAllBytes(texturePath);
        assertTrue(bytes.length > 24, "PNG file must contain header and IHDR chunk");
        assertEquals((byte) 0x89, bytes[0]);
        assertEquals((byte) 0x50, bytes[1]);
        assertEquals((byte) 0x4E, bytes[2]);
        assertEquals((byte) 0x47, bytes[3]);

        int width = ByteBuffer.wrap(bytes, 16, 4).getInt();
        int height = ByteBuffer.wrap(bytes, 20, 4).getInt();
        assertEquals(256, width, "GUI atlas width must be 256");
        assertEquals(256, height, "GUI atlas height must be 256");
    }

    @Test
    void selectsExpectedButtonSpritesAndBoundsAnimationAlphas() {
        assertEquals(4, TransmutationCubeScreen.selectButtonSpriteV(false, false));
        assertEquals(28, TransmutationCubeScreen.selectButtonSpriteV(true, false));
        assertEquals(52, TransmutationCubeScreen.selectButtonSpriteV(false, true));
        assertEquals(76, TransmutationCubeScreen.selectButtonSpriteV(true, true));

        for (int t = 0; t <= 120; t++) {
            float alpha = TransmutationCubeScreen.computePulseAlpha(t);
            assertTrue(alpha >= 0.40F && alpha <= 0.90F, "Pulse alpha out of range: " + alpha);
        }

        assertEquals(0.0F, TransmutationCubeScreen.computeFlashAlpha(0.0F), 0.0001F);
        assertEquals(0.0F, TransmutationCubeScreen.computeFlashAlpha(-3.0F), 0.0001F);
        float maxFlash = TransmutationCubeScreen.computeFlashAlpha(12.0F);
        assertTrue(maxFlash > 0.60F && maxFlash <= 0.66F, "Unexpected peak flash alpha: " + maxFlash);
    }
}
