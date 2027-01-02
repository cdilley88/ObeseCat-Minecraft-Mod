package com.fende.obesecat;

import com.fende.obesecat.client.AequitasAntimatterOverlay;
import com.fende.obesecat.client.AequitasWorldRenderer;
import com.fende.obesecat.client.FissionFirestormOverlay;
import com.fende.obesecat.client.CowKingRenderer;
import com.fende.obesecat.client.TheCarverRenderer;
import com.fende.obesecat.client.SkeletonKingRenderer;
import com.fende.obesecat.client.model.TheCarverModel;
import com.fende.obesecat.client.TabbyriumRefineryScreen;
import com.fende.obesecat.client.TabbyriumSiloScreen;
import com.fende.obesecat.item.TabbyriumSiloItem;
import com.fende.obesecat.block.entity.TabbyriumSiloBlockEntity;
import com.fende.obesecat.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import com.fende.obesecat.client.GeminiExplosionOverlay;
import com.fende.obesecat.client.BigGeminiExplosionOverlay;
import com.fende.obesecat.client.TacticalExplosionOverlay;
import com.fende.obesecat.client.GeminiFireballRenderer;
import com.fende.obesecat.client.BigGeminiFireballRenderer;
import com.fende.obesecat.client.TacticalFireballRenderer;
import com.fende.obesecat.client.NuclearFlashOverlay;
import com.fende.obesecat.client.IonStormOverlay;
import com.fende.obesecat.client.NightVisionOverlay;
import com.fende.obesecat.client.ParadoxGlitchOverlay;
import com.fende.obesecat.client.ParadoxWorldRenderer;
import com.fende.obesecat.client.PraxisBlizzardOverlay;
import com.fende.obesecat.client.PraxisWorldRenderer;
import com.fende.obesecat.client.ScannerOverlay;
import com.fende.obesecat.client.VeritasHolyOverlay;
import com.fende.obesecat.client.VeritasWorldRenderer;
import com.fende.obesecat.world.ScannerDoritoManager;
import com.fende.obesecat.client.ScannerMobTagRenderer;
import com.fende.obesecat.client.TelemetryOverlay;
import com.fende.obesecat.client.ObeseCatMoonRenderer;
import com.fende.obesecat.client.ObeseCatRenderer;
import com.fende.obesecat.client.ObeseCatTimerOverlay;
import com.fende.obesecat.client.DoritosPawsInputHandler;
import com.fende.obesecat.client.SniperPacoInputHandler;
import com.fende.obesecat.client.TransmutationCubeScreen;
import com.fende.obesecat.client.EchoingBlastChamberScreen;
import com.fende.obesecat.client.CowKingCrownLayer;
import com.fende.obesecat.client.SkeletonKingCrownLayer;
import com.fende.obesecat.client.model.FatManModel;
import com.fende.obesecat.entity.ObeseCat;
import com.fende.obesecat.registry.ModEntities;
import com.fende.obesecat.registry.ModMenus;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@Mod(value = ObeseCatMod.MOD_ID, dist = Dist.CLIENT)
public class ObeseCatModClient {
    public ObeseCatModClient(IEventBus modEventBus) {
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::registerLayerDefinitions);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerGuiLayers);
        modEventBus.addListener(this::registerMenuScreens);
        NeoForge.EVENT_BUS.addListener(SniperPacoInputHandler::onMouseButton);
        NeoForge.EVENT_BUS.addListener(DoritosPawsInputHandler::onClientTick);
        NeoForge.EVENT_BUS.addListener(DoritosPawsInputHandler::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(IonStormOverlay::suppressSkyFlash);
        NeoForge.EVENT_BUS.addListener(GeminiExplosionOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(BigGeminiExplosionOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(TacticalExplosionOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(GeminiFireballRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(BigGeminiFireballRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(TacticalFireballRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(ParadoxWorldRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(ParadoxWorldRenderer::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(ParadoxGlitchOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(ParadoxGlitchOverlay::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(ParadoxGlitchOverlay::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(AequitasWorldRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(AequitasWorldRenderer::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(AequitasAntimatterOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(AequitasAntimatterOverlay::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(AequitasAntimatterOverlay::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(PraxisWorldRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(PraxisWorldRenderer::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(PraxisBlizzardOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(PraxisBlizzardOverlay::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(PraxisBlizzardOverlay::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(VeritasWorldRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(VeritasWorldRenderer::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(VeritasHolyOverlay::onClientTick);
        NeoForge.EVENT_BUS.addListener(VeritasHolyOverlay::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(VeritasHolyOverlay::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(ObeseCatMoonRenderer::onRenderLevelStage);
        NeoForge.EVENT_BUS.register(ScannerMobTagRenderer.class);
        ScannerDoritoManager.setClientLockedTargetSupplier(ScannerOverlay::getLockedTarget);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.TABBYRIUM_SILO.get(),
                    ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "fill"),
                    (stack, clientLevel, livingEntity, seed) -> {
                        int energy = TabbyriumSiloItem.getStoredEnergy(stack);
                        return (float) energy / TabbyriumSiloBlockEntity.CAPACITY;
                    }
            );
        });
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FatManModel.LAYER_LOCATION, FatManModel::createBodyLayer);
        event.registerLayerDefinition(CowKingCrownLayer.LAYER_LOCATION, CowKingCrownLayer::createCrownLayer);
        event.registerLayerDefinition(SkeletonKingCrownLayer.LAYER_LOCATION, SkeletonKingCrownLayer::createCrownLayer);
        event.registerLayerDefinition(TheCarverModel.LAYER_LOCATION, TheCarverModel::createBodyLayer);
    }

    @SuppressWarnings("unchecked")
    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.OBESE_CAT.get(),
                context -> (EntityRenderer<ObeseCat>) (EntityRenderer<?>) new ObeseCatRenderer(context)
        );
        event.registerEntityRenderer(ModEntities.COW_KING.get(), context -> new CowKingRenderer(context));
        event.registerEntityRenderer(ModEntities.THE_CARVER.get(), context -> new TheCarverRenderer(context));
        event.registerEntityRenderer(ModEntities.SKELETON_KING.get(), context -> new SkeletonKingRenderer(context));
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ObeseCatTimerOverlay.ID, ObeseCatTimerOverlay::render);
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, NightVisionOverlay.ID, NightVisionOverlay::render);
        event.registerAbove(NightVisionOverlay.ID, TelemetryOverlay.ID, TelemetryOverlay::render);
        event.registerAbove(TelemetryOverlay.ID, ScannerOverlay.ID, ScannerOverlay::render);
        event.registerAboveAll(FissionFirestormOverlay.ID, FissionFirestormOverlay::render);
        event.registerAboveAll(IonStormOverlay.ID, IonStormOverlay::render);
        event.registerAboveAll(NuclearFlashOverlay.ID, NuclearFlashOverlay::render);
        event.registerAboveAll(GeminiExplosionOverlay.ID, GeminiExplosionOverlay::render);
        event.registerAboveAll(BigGeminiExplosionOverlay.ID, BigGeminiExplosionOverlay::render);
        event.registerAboveAll(TacticalExplosionOverlay.ID, TacticalExplosionOverlay::render);
        event.registerAboveAll(ParadoxGlitchOverlay.ID, ParadoxGlitchOverlay::render);
        event.registerAboveAll(AequitasAntimatterOverlay.ID, AequitasAntimatterOverlay::render);
        event.registerAboveAll(PraxisBlizzardOverlay.ID, PraxisBlizzardOverlay::render);
        event.registerAboveAll(VeritasHolyOverlay.ID, VeritasHolyOverlay::render);
    }

    private void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TRANSMUTATION_CUBE.get(), TransmutationCubeScreen::new);
        event.register(ModMenus.ECHOING_BLAST_CHAMBER.get(), EchoingBlastChamberScreen::new);
        event.register(ModMenus.TABBYRIUM_REFINERY.get(), TabbyriumRefineryScreen::new);
        event.register(ModMenus.TABBYRIUM_SILO.get(), TabbyriumSiloScreen::new);
    }
}
