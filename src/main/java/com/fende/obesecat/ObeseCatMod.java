package com.fende.obesecat;

import com.fende.obesecat.energy.CastItemEnergy;
import com.fende.obesecat.item.ExplosivePacoItem;
import com.fende.obesecat.item.StarterHomeItem;
import com.fende.obesecat.item.SummonItem;
import com.fende.obesecat.registry.ModBlocks;
import com.fende.obesecat.registry.ModBlockEntities;
import com.fende.obesecat.registry.ModCreativeTabs;
import com.fende.obesecat.registry.ModEntities;
import com.fende.obesecat.registry.ModItems;
import com.fende.obesecat.registry.ModRecipeTypes;
import com.fende.obesecat.registry.ModLootTables;
import com.fende.obesecat.registry.ModMenus;
import com.fende.obesecat.registry.ModNetworking;
import com.fende.obesecat.registry.ModSounds;
import com.fende.obesecat.registry.ModVillagerTrades;
import com.fende.obesecat.registry.ModVillagers;
import com.fende.obesecat.world.AequitasSummonManager;
import com.fende.obesecat.world.AtomicFireSphere;
import com.fende.obesecat.world.CowKingFortSpawner;
import com.fende.obesecat.world.CowLevelSafetyManager;
import com.fende.obesecat.world.CrushPunchManager;
import com.fende.obesecat.world.EmberSingularityMagnet;
import com.fende.obesecat.world.HolyExplosionManager;
import com.fende.obesecat.world.LevelEffects;
import com.fende.obesecat.world.LightningStabManager;
import com.fende.obesecat.world.ShellbustStabManager;
import com.fende.obesecat.world.IonStormManager;
import com.fende.obesecat.world.ManhattanBunkerDebug;
import com.fende.obesecat.world.ManhattanBunkerResidentSpawner;
import com.fende.obesecat.world.ManhattanPhysicistSpawner;
import com.fende.obesecat.world.MightySwordBreakManager;
import com.fende.obesecat.world.MrKittysPawsManager;
import com.fende.obesecat.world.NuclearCatExplosion;
import com.fende.obesecat.world.GeminiThermonuclearExplosion;
import com.fende.obesecat.world.BigGeminiThermonuclearExplosion;
import com.fende.obesecat.world.FatManPlutoniumExplosion;
import com.fende.obesecat.world.BigFatManPlutoniumExplosion;
import com.fende.obesecat.world.TacticalNuclearExplosion;
import com.fende.obesecat.world.DarkSwordManager;
import com.fende.obesecat.world.NightVisionMrKittyManager;
import com.fende.obesecat.world.TelemetryDoritoManager;
import com.fende.obesecat.world.ScannerDoritoManager;
import com.fende.obesecat.world.ScannerProjectileHomingManager;
import com.fende.obesecat.world.NightSwordManager;
import com.fende.obesecat.world.PacoBarkBurst;
import com.fende.obesecat.world.ParadoxSummonManager;
import com.fende.obesecat.world.PortableCatChargerManager;
import com.fende.obesecat.world.PraxisSummonManager;
import com.fende.obesecat.world.CyberneticSpreadManager;
import com.fende.obesecat.world.DraconicSpreadManager;
import com.fende.obesecat.world.VeritasSummonManager;
import com.fende.obesecat.world.VisceralSpreadManager;
import com.fende.obesecat.world.SammyCrossManager;
import com.fende.obesecat.world.SniperPacoManager;
import com.fende.obesecat.world.SplitPunchManager;
import com.fende.obesecat.world.StasisSwordManager;
import com.fende.obesecat.world.TinyPlanetProtection;
import com.fende.obesecat.world.ToiletSinkAnimation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ObeseCatMod.MOD_ID)
public class ObeseCatMod {
    private static final Logger LOGGER = LoggerFactory.getLogger(ObeseCatMod.class);
    public static final String MOD_ID = "obesecat";

    public ObeseCatMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModRecipeTypes.RECIPE_TYPES.register(modEventBus);
        ModRecipeTypes.RECIPE_SERIALIZERS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModVillagers.POI_TYPES.register(modEventBus);
        ModVillagers.PROFESSIONS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(ModCreativeTabs::addItems);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(ModNetworking::registerPayloads);

        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                LevelEffects.SERVER.unload(level);
                StarterHomeItem.forgetPreviews(level);
            }
        });
        NeoForge.EVENT_BUS.addListener(NuclearCatExplosion::onLevelTick);
        NeoForge.EVENT_BUS.addListener(GeminiThermonuclearExplosion::onLevelTick);
        NeoForge.EVENT_BUS.addListener(BigGeminiThermonuclearExplosion::onLevelTick);
        NeoForge.EVENT_BUS.addListener(FatManPlutoniumExplosion::onLevelTick);
        NeoForge.EVENT_BUS.addListener(BigFatManPlutoniumExplosion::onLevelTick);
        NeoForge.EVENT_BUS.addListener(TacticalNuclearExplosion::onLevelTick);
        NeoForge.EVENT_BUS.addListener(AtomicFireSphere::onLevelTick);
        NeoForge.EVENT_BUS.addListener(EmberSingularityMagnet::onLevelTick);
        NeoForge.EVENT_BUS.addListener(NightVisionMrKittyManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(TelemetryDoritoManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ScannerDoritoManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ScannerDoritoManager::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(ScannerDoritoManager::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(ScannerProjectileHomingManager::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(ScannerProjectileHomingManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ScannerProjectileHomingManager::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(PacoBarkBurst::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ExplosivePacoItem::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ParadoxSummonManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(PortableCatChargerManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(VeritasSummonManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(PraxisSummonManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(AequitasSummonManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(VisceralSpreadManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(VisceralSpreadManager::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(DraconicSpreadManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(DraconicSpreadManager::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(CyberneticSpreadManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(CyberneticSpreadManager::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(SniperPacoManager::onAttackEntity);
        NeoForge.EVENT_BUS.addListener(SplitPunchManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(CrushPunchManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(LightningStabManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(IonStormManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(HolyExplosionManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ShellbustStabManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(MightySwordBreakManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(DarkSwordManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(NightSwordManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(StasisSwordManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(TinyPlanetProtection::onLevelTick);
        NeoForge.EVENT_BUS.addListener(TinyPlanetProtection::onLivingIncomingDamage);
        NeoForge.EVENT_BUS.addListener(ToiletSinkAnimation::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ModVillagerTrades::addTrades);
        NeoForge.EVENT_BUS.addListener(ModLootTables::addLoot);
        NeoForge.EVENT_BUS.addListener(CowKingFortSpawner::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(CowKingFortSpawner::onLevelTick);
        NeoForge.EVENT_BUS.addListener(CowLevelSafetyManager::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(MrKittysPawsManager::onLivingFall);
        NeoForge.EVENT_BUS.addListener(MrKittysPawsManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(MrKittysPawsManager::onVanillaGameEvent);
        NeoForge.EVENT_BUS.addListener(MrKittysPawsManager::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(MrKittysPawsManager::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(ManhattanBunkerResidentSpawner::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(ManhattanPhysicistSpawner::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(ManhattanBunkerDebug::registerCommands);
        NeoForge.EVENT_BUS.addListener(ManhattanBunkerDebug::onServerStarted);
        NeoForge.EVENT_BUS.addListener(SammyCrossManager::onLivingDeath);

        LOGGER.info("ObeseCat initialized with standalone Manhattan bunker worldgen and custom Manhattan Physicist trades");
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.OBESE_CAT.get(), Cat.createAttributes().build());
        event.put(ModEntities.COW_KING.get(), com.fende.obesecat.entity.CowKing.createAttributes().build());
        event.put(ModEntities.THE_CARVER.get(), com.fende.obesecat.entity.TheCarver.createAttributes().build());
        event.put(ModEntities.SKELETON_KING.get(), com.fende.obesecat.entity.SkeletonKing.createAttributes().build());
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.CAN_OPENER.get(),
                (opener, direction) -> opener.getEnergyStorage(direction)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.CAN_OPENER.get(),
                (opener, direction) -> opener.getItemHandler(direction)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.FOOD_BIN.get(),
                (bin, direction) -> bin.getEnergyStorage()
        );
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, context) -> com.fende.obesecat.item.PortableCatChargerItem.createEnergyStorage(stack),
                ModItems.PORTABLE_CAT_CHARGER.get()
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.CREATIVE_FOOD_BIN.get(),
                (bin, direction) -> bin.getEnergyStorage()
        );
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, context) -> com.fende.obesecat.item.CreativePortableCatChargerItem.createCreativeEnergyStorage(),
                ModItems.CREATIVE_PORTABLE_CAT_CHARGER.get()
        );
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, context) -> CastItemEnergy.createStorage(stack, SummonItem.ENERGY_CAPACITY),
                ModItems.PARADOX.get(), ModItems.VERITAS.get(), ModItems.PRAXIS.get(), ModItems.AEQUITAS.get()
        );
    }
}
