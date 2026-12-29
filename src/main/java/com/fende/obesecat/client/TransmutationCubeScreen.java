package com.fende.obesecat.client;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.inventory.TransmutationCubeMenu;
import com.fende.obesecat.recipe.TransmutationInput;
import com.fende.obesecat.registry.ModRecipeTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class TransmutationCubeScreen extends AbstractContainerScreen<TransmutationCubeMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "textures/gui/transmutation_cube.png");

    private static final int ATLAS_SIZE = 256;
    private static final int BUTTON_U = 178;
    private static final int BUTTON_W = 76;
    private static final int BUTTON_H = 20;
    private static final int BUTTON_V_NORMAL = 4;
    private static final int BUTTON_V_HOVER = 28;
    private static final int BUTTON_V_READY = 52;
    private static final int BUTTON_V_READY_HOVER = 76;

    private static final int SIGIL_U = 178;
    private static final int SIGIL_V = 104;
    private static final int SIGIL_W = 46;
    private static final int SIGIL_H = 74;

    private static final int TITLE_GOLD = 0xFFE8CA7E;
    private static final int LABEL_PARCHMENT = 0xFFB8A689;
    private static final int BUTTON_TEXT_NORMAL = 0xFFE6CFA0;
    private static final int BUTTON_TEXT_READY = 0xFFFFF0BE;
    private static final int TRANSMUTE_FLASH_DURATION = 12;

    private int animTicks = 0;
    private int transmuteFlashTicks = 0;
    private boolean recipeReady = false;

    public TransmutationCubeScreen(TransmutationCubeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 224;
        inventoryLabelY = 127;
    }

    static int selectButtonSpriteV(boolean hovered, boolean recipeReady) {
        if (recipeReady) {
            return hovered ? BUTTON_V_READY_HOVER : BUTTON_V_READY;
        }
        return hovered ? BUTTON_V_HOVER : BUTTON_V_NORMAL;
    }

    static float computePulseAlpha(float ageTicks) {
        float wave = 0.5F + 0.5F * Mth.sin(ageTicks * 0.14F);
        return Mth.clamp(0.40F + wave * 0.50F, 0.0F, 1.0F);
    }

    static float computeFlashAlpha(float remainingTicks) {
        if (remainingTicks <= 0.0F) {
            return 0.0F;
        }
        return Mth.clamp(remainingTicks / (float) TRANSMUTE_FLASH_DURATION, 0.0F, 1.0F) * 0.65F;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ArcaneTransmuteButton(
                leftPos + 50,
                topPos + 99,
                BUTTON_W,
                BUTTON_H,
                Component.translatable("container.obesecat.transmutation_cube.transmute")
        ));
        updateRecipeReadyState();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        animTicks++;
        if (transmuteFlashTicks > 0) {
            transmuteFlashTicks--;
        }
        updateRecipeReadyState();
    }

    private void updateRecipeReadyState() {
        if (minecraft == null || minecraft.level == null) {
            recipeReady = false;
            return;
        }
        TransmutationInput input = TransmutationInput.copyOf(menu.getCubeInventory());
        recipeReady = minecraft.level.getRecipeManager()
                .getRecipeFor(ModRecipeTypes.TRANSMUTATION.get(), input, minecraft.level)
                .isPresent();
    }

    private void sendTransmuteRequest() {
        if (minecraft != null && minecraft.gameMode != null) {
            if (recipeReady) {
                transmuteFlashTicks = TRANSMUTE_FLASH_DURATION;
            }
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, TransmutationCubeMenu.TRANSMUTE_BUTTON_ID);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, ATLAS_SIZE, ATLAS_SIZE);

        if (recipeReady) {
            float pulse = computePulseAlpha(animTicks + partialTick);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, pulse);
            graphics.blit(TEXTURE, leftPos + 9, topPos + 19, SIGIL_U, SIGIL_V, SIGIL_W, SIGIL_H, ATLAS_SIZE, ATLAS_SIZE);
            graphics.blit(TEXTURE, leftPos + 121, topPos + 19, SIGIL_U, SIGIL_V, SIGIL_W, SIGIL_H, ATLAS_SIZE, ATLAS_SIZE);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();

            int glowAlpha = Mth.clamp((int) (pulse * 120.0F), 0, 255);
            int glowColor = (glowAlpha << 24) | 0xF0C25B;
            graphics.renderOutline(leftPos + 59, topPos + 18, 58, 74, glowColor);
        }

        if (transmuteFlashTicks > 0) {
            float flash = computeFlashAlpha(transmuteFlashTicks - partialTick);
            int flashAlpha = Mth.clamp((int) (flash * 255.0F), 0, 255);
            if (flashAlpha > 0) {
                int flashColor = (flashAlpha << 24) | 0xFFE394;
                graphics.fill(leftPos + 61, topPos + 19, leftPos + 115, topPos + 91, flashColor);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int titleX = (imageWidth - font.width(title)) / 2;
        graphics.drawString(font, title, titleX, 6, TITLE_GOLD, true);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, LABEL_PARCHMENT, true);
    }

    private final class ArcaneTransmuteButton extends AbstractButton {
        ArcaneTransmuteButton(int x, int y, int width, int height, Component message) {
            super(x, y, width, height, message);
        }

        @Override
        public void onPress() {
            sendTransmuteRequest();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int spriteV = selectButtonSpriteV(isHoveredOrFocused(), recipeReady);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blit(TEXTURE, getX(), getY(), BUTTON_U, spriteV, BUTTON_W, BUTTON_H, ATLAS_SIZE, ATLAS_SIZE);
            int color = recipeReady ? BUTTON_TEXT_READY : BUTTON_TEXT_NORMAL;
            graphics.drawCenteredString(font, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, color);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            defaultButtonNarrationText(narrationElementOutput);
        }
    }
}
