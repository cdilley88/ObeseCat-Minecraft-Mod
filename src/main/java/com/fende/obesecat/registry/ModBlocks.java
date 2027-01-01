package com.fende.obesecat.registry;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.block.AtomicFireBlock;
import com.fende.obesecat.block.ChocolatePuddingBlock;
import com.fende.obesecat.block.CreativeTabbyriumSiloBlock;
import com.fende.obesecat.block.CyberneticCatalystBlock;
import com.fende.obesecat.block.CyberneticLeavesBlock;
import com.fende.obesecat.block.CyberneticLogBlock;
import com.fende.obesecat.block.CyberneticPcbBlock;
import com.fende.obesecat.block.CyberneticSaplingBlock;
import com.fende.obesecat.block.CyberneticWiringBlock;
import com.fende.obesecat.block.DraconicCatalystBlock;
import com.fende.obesecat.block.DraconicLeavesBlock;
import com.fende.obesecat.block.DraconicLogBlock;
import com.fende.obesecat.block.DraconicSaplingBlock;
import com.fende.obesecat.block.DraconicScalesBlock;
import com.fende.obesecat.block.DraconicVeinBlock;
import com.fende.obesecat.block.EchoingBlastChamberBlock;
import com.fende.obesecat.block.NuclearLibraryBlock;
import com.fende.obesecat.block.TabbyriumBlossomSaplingBlock;
import com.fende.obesecat.block.TabbyriumClusterBlock;
import com.fende.obesecat.block.TabbyriumCrustBlock;
import com.fende.obesecat.block.TabbyriumRefineryBlock;
import com.fende.obesecat.block.TabbyriumSiloBlock;
import com.fende.obesecat.block.TabbyriumSporePodBlock;
import com.fende.obesecat.block.TabbyriumStalkBlock;
import com.fende.obesecat.block.ToiletBlock;
import com.fende.obesecat.block.TrinititeBlock;
import com.fende.obesecat.block.VisceralCatalystBlock;
import com.fende.obesecat.block.VisceralLeavesBlock;
import com.fende.obesecat.block.VisceralLogBlock;
import com.fende.obesecat.block.VisceralSaplingBlock;
import com.fende.obesecat.block.VisceralTissueBlock;
import com.fende.obesecat.block.VisceralVeinBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ObeseCatMod.MOD_ID);

    public static final DeferredBlock<AtomicFireBlock> ATOMIC_FIRE = BLOCKS.register(
            "atomic_fire",
            () -> new AtomicFireBlock()
    );

    public static final DeferredBlock<ToiletBlock> TOILET = BLOCKS.register(
            "toilet",
            () -> new ToiletBlock()
    );

    public static final DeferredBlock<ChocolatePuddingBlock> CHOCOLATE_PUDDING = BLOCKS.register(
            "chocolate_pudding",
            () -> new ChocolatePuddingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE))
    );

    public static final DeferredBlock<TrinititeBlock> TRINITITE = BLOCKS.register(
            "trinitite",
            () -> new TrinititeBlock()
    );

    public static final DeferredBlock<NuclearLibraryBlock> NUCLEAR_LIBRARY = BLOCKS.register(
            "nuclear_library",
            () -> new NuclearLibraryBlock()
    );

    public static final DeferredBlock<EchoingBlastChamberBlock> ECHOING_BLAST_CHAMBER = BLOCKS.register(
            "echoing_blast_chamber",
            () -> new EchoingBlastChamberBlock()
    );

    // Tabbyrium System
    public static final DeferredBlock<TabbyriumBlossomSaplingBlock> TABBYRIUM_BLOSSOM_SAPLING = BLOCKS.register(
            "tabbyrium_blossom_sapling",
            () -> new TabbyriumBlossomSaplingBlock()
    );

    public static final DeferredBlock<TabbyriumSporePodBlock> TABBYRIUM_SPORE_POD = BLOCKS.register(
            "tabbyrium_spore_pod",
            () -> new TabbyriumSporePodBlock()
    );

    public static final DeferredBlock<TabbyriumCrustBlock> TABBYRIUM_CRUST = BLOCKS.register(
            "tabbyrium_crust",
            () -> new TabbyriumCrustBlock()
    );

    public static final DeferredBlock<TabbyriumStalkBlock> TABBYRIUM_STALK = BLOCKS.register(
            "tabbyrium_stalk",
            () -> new TabbyriumStalkBlock()
    );

    public static final DeferredBlock<Block> TABBYRIUM_PLANKS = BLOCKS.register(
            "tabbyrium_planks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD))
    );

    public static final DeferredBlock<TabbyriumClusterBlock> TABBYRIUM_CLUSTER = BLOCKS.register(
            "tabbyrium_cluster",
            () -> new TabbyriumClusterBlock(BlockBehaviour.Properties.of()
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST_CLUSTER)
                    .lightLevel(state -> state.getValue(TabbyriumClusterBlock.AGE) * 3 + 2)
                    .noOcclusion())
    );

    public static final DeferredBlock<TabbyriumRefineryBlock> TABBYRIUM_REFINERY = BLOCKS.register(
            "tabbyrium_refinery",
            () -> new TabbyriumRefineryBlock()
    );

    public static final DeferredBlock<TabbyriumSiloBlock> TABBYRIUM_SILO = BLOCKS.register(
            "tabbyrium_silo",
            () -> new TabbyriumSiloBlock()
    );

    public static final DeferredBlock<CreativeTabbyriumSiloBlock> CREATIVE_TABBYRIUM_SILO = BLOCKS.register(
            "creative_tabbyrium_silo",
            () -> new CreativeTabbyriumSiloBlock()
    );

    // Compatibility Registrations
    public static final DeferredBlock<TabbyriumRefineryBlock> CAN_OPENER = BLOCKS.register(
            "can_opener",
            () -> new TabbyriumRefineryBlock()
    );

    public static final DeferredBlock<TabbyriumSiloBlock> FOOD_BIN = BLOCKS.register(
            "food_bin",
            () -> new TabbyriumSiloBlock()
    );

    public static final DeferredBlock<CreativeTabbyriumSiloBlock> CREATIVE_FOOD_BIN = BLOCKS.register(
            "creative_food_bin",
            () -> new CreativeTabbyriumSiloBlock()
    );

    // Visceral Trait (Terraria Crimson–inspired organic tissue, veins & building set)
    public static final DeferredBlock<VisceralTissueBlock> VISCERAL_TISSUE = BLOCKS.register(
            "visceral_tissue",
            () -> new VisceralTissueBlock()
    );

    public static final DeferredBlock<VisceralVeinBlock> VISCERAL_VEIN = BLOCKS.register(
            "visceral_vein",
            () -> new VisceralVeinBlock()
    );

    public static final DeferredBlock<VisceralCatalystBlock> VISCERAL_CATALYST = BLOCKS.register(
            "visceral_catalyst",
            () -> new VisceralCatalystBlock()
    );

    public static final DeferredBlock<Block> VISCERAL_BRICKS = BLOCKS.register(
            "visceral_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_HYPHAE)
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.BONE_BLOCK)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<StairBlock> VISCERAL_BRICK_STAIRS = BLOCKS.register(
            "visceral_brick_stairs",
            () -> new StairBlock(VISCERAL_BRICKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(VISCERAL_BRICKS.get()))
    );

    public static final DeferredBlock<SlabBlock> VISCERAL_BRICK_SLAB = BLOCKS.register(
            "visceral_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(VISCERAL_BRICKS.get()))
    );

    public static final DeferredBlock<WallBlock> VISCERAL_BRICK_WALL = BLOCKS.register(
            "visceral_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(VISCERAL_BRICKS.get()))
    );

    public static final DeferredBlock<RotatedPillarBlock> VISCERAL_BONE_PILLAR = BLOCKS.register(
            "visceral_bone_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.BONE_BLOCK)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<Block> VISCERAL_GLAND = BLOCKS.register(
            "visceral_gland",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.FROGLIGHT)
                    .lightLevel(state -> 15))
    );

    // Visceral Dragon's Blood Tree & Wood Set
    public static final DeferredBlock<VisceralSaplingBlock> VISCERAL_SAPLING = BLOCKS.register(
            "visceral_sapling",
            () -> new VisceralSaplingBlock()
    );

    public static final DeferredBlock<VisceralLeavesBlock> VISCERAL_LEAVES = BLOCKS.register(
            "visceral_leaves",
            () -> new VisceralLeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.AZALEA_LEAVES)
                    .noOcclusion()
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_VISCERAL_LOG = BLOCKS.register(
            "stripped_visceral_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.NETHER_WOOD))
    );

    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_VISCERAL_WOOD = BLOCKS.register(
            "stripped_visceral_wood",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.NETHER_WOOD))
    );

    public static final DeferredBlock<VisceralLogBlock> VISCERAL_LOG = BLOCKS.register(
            "visceral_log",
            () -> new VisceralLogBlock(() -> STRIPPED_VISCERAL_LOG.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_HYPHAE)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.NETHER_WOOD))
    );

    public static final DeferredBlock<VisceralLogBlock> VISCERAL_WOOD = BLOCKS.register(
            "visceral_wood",
            () -> new VisceralLogBlock(() -> STRIPPED_VISCERAL_WOOD.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_HYPHAE)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.NETHER_WOOD))
    );

    public static final DeferredBlock<Block> VISCERAL_PLANKS = BLOCKS.register(
            "visceral_planks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.NETHER_WOOD))
    );

    public static final DeferredBlock<StairBlock> VISCERAL_STAIRS = BLOCKS.register(
            "visceral_stairs",
            () -> new StairBlock(VISCERAL_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(VISCERAL_PLANKS.get()))
    );

    public static final DeferredBlock<SlabBlock> VISCERAL_SLAB = BLOCKS.register(
            "visceral_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(VISCERAL_PLANKS.get()))
    );

    public static final DeferredBlock<FenceBlock> VISCERAL_FENCE = BLOCKS.register(
            "visceral_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(VISCERAL_PLANKS.get()))
    );

    public static final DeferredBlock<FenceGateBlock> VISCERAL_FENCE_GATE = BLOCKS.register(
            "visceral_fence_gate",
            () -> new FenceGateBlock(WoodType.CRIMSON, BlockBehaviour.Properties.ofFullCopy(VISCERAL_PLANKS.get()))
    );

    public static final DeferredBlock<DoorBlock> VISCERAL_DOOR = BLOCKS.register(
            "visceral_door",
            () -> new DoorBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(3.0F)
                    .sound(SoundType.NETHER_WOOD)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<TrapDoorBlock> VISCERAL_TRAPDOOR = BLOCKS.register(
            "visceral_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(3.0F)
                    .sound(SoundType.NETHER_WOOD)
                    .noOcclusion())
    );

    public static final DeferredBlock<ButtonBlock> VISCERAL_BUTTON = BLOCKS.register(
            "visceral_button",
            () -> new ButtonBlock(BlockSetType.CRIMSON, 30, BlockBehaviour.Properties.of()
                    .noCollission()
                    .strength(0.5F)
                    .sound(SoundType.NETHER_WOOD)
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<PressurePlateBlock> VISCERAL_PRESSURE_PLATE = BLOCKS.register(
            "visceral_pressure_plate",
            () -> new PressurePlateBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .forceSolidOn()
                    .noCollission()
                    .strength(0.5F)
                    .sound(SoundType.NETHER_WOOD)
                    .pushReaction(PushReaction.DESTROY))
    );

    // Draconic Trait (Dragon Scales, Dark Demonic Steel & Gothic Metal Masonry)
    public static final DeferredBlock<DraconicScalesBlock> DRACONIC_SCALES = BLOCKS.register(
            "draconic_scales",
            () -> new DraconicScalesBlock()
    );

    public static final DeferredBlock<DraconicVeinBlock> DRACONIC_VEIN = BLOCKS.register(
            "draconic_vein",
            () -> new DraconicVeinBlock()
    );

    public static final DeferredBlock<DraconicCatalystBlock> DRACONIC_CATALYST = BLOCKS.register(
            "draconic_catalyst",
            () -> new DraconicCatalystBlock()
    );

    public static final DeferredBlock<Block> DRACONIC_BRICKS = BLOCKS.register(
            "draconic_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.5F, 12.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<StairBlock> DRACONIC_BRICK_STAIRS = BLOCKS.register(
            "draconic_brick_stairs",
            () -> new StairBlock(DRACONIC_BRICKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(DRACONIC_BRICKS.get()))
    );

    public static final DeferredBlock<SlabBlock> DRACONIC_BRICK_SLAB = BLOCKS.register(
            "draconic_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(DRACONIC_BRICKS.get()))
    );

    public static final DeferredBlock<WallBlock> DRACONIC_BRICK_WALL = BLOCKS.register(
            "draconic_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(DRACONIC_BRICKS.get()))
    );

    public static final DeferredBlock<RotatedPillarBlock> DRACONIC_PILLAR = BLOCKS.register(
            "draconic_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.5F, 12.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<Block> DRACONIC_LANTERN = BLOCKS.register(
            "draconic_lantern",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(state -> 15))
    );

    // Draconic Ironwood Baobab Tree & Wood Set
    public static final DeferredBlock<DraconicSaplingBlock> DRACONIC_SAPLING = BLOCKS.register(
            "draconic_sapling",
            () -> new DraconicSaplingBlock()
    );

    public static final DeferredBlock<DraconicLeavesBlock> DRACONIC_LEAVES = BLOCKS.register(
            "draconic_leaves",
            () -> new DraconicLeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.25F)
                    .randomTicks()
                    .sound(SoundType.AZALEA_LEAVES)
                    .noOcclusion()
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_DRACONIC_LOG = BLOCKS.register(
            "stripped_draconic_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_DRACONIC_WOOD = BLOCKS.register(
            "stripped_draconic_wood",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<DraconicLogBlock> DRACONIC_LOG = BLOCKS.register(
            "draconic_log",
            () -> new DraconicLogBlock(() -> STRIPPED_DRACONIC_LOG.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<DraconicLogBlock> DRACONIC_WOOD = BLOCKS.register(
            "draconic_wood",
            () -> new DraconicLogBlock(() -> STRIPPED_DRACONIC_WOOD.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> DRACONIC_PLANKS = BLOCKS.register(
            "draconic_planks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.DEEPSLATE_TILES))
    );

    public static final DeferredBlock<StairBlock> DRACONIC_STAIRS = BLOCKS.register(
            "draconic_stairs",
            () -> new StairBlock(DRACONIC_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(DRACONIC_PLANKS.get()))
    );

    public static final DeferredBlock<SlabBlock> DRACONIC_SLAB = BLOCKS.register(
            "draconic_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(DRACONIC_PLANKS.get()))
    );

    public static final DeferredBlock<FenceBlock> DRACONIC_FENCE = BLOCKS.register(
            "draconic_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(DRACONIC_PLANKS.get()))
    );

    public static final DeferredBlock<FenceGateBlock> DRACONIC_FENCE_GATE = BLOCKS.register(
            "draconic_fence_gate",
            () -> new FenceGateBlock(WoodType.CRIMSON, BlockBehaviour.Properties.ofFullCopy(DRACONIC_PLANKS.get()))
    );

    public static final DeferredBlock<DoorBlock> DRACONIC_DOOR = BLOCKS.register(
            "draconic_door",
            () -> new DoorBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(4.0F, 10.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<TrapDoorBlock> DRACONIC_TRAPDOOR = BLOCKS.register(
            "draconic_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(4.0F, 10.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .noOcclusion())
    );

    public static final DeferredBlock<ButtonBlock> DRACONIC_BUTTON = BLOCKS.register(
            "draconic_button",
            () -> new ButtonBlock(BlockSetType.CRIMSON, 30, BlockBehaviour.Properties.of()
                    .noCollission()
                    .strength(0.8F)
                    .sound(SoundType.METAL)
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<PressurePlateBlock> DRACONIC_PRESSURE_PLATE = BLOCKS.register(
            "draconic_pressure_plate",
            () -> new PressurePlateBlock(BlockSetType.CRIMSON, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .forceSolidOn()
                    .noCollission()
                    .strength(0.8F)
                    .sound(SoundType.METAL)
                    .pushReaction(PushReaction.DESTROY))
    );

    // Cybernetic Trait (Futuristic Laboratory PCBs, Composite Tiles & Nanite Conduit Masonry)
    public static final DeferredBlock<CyberneticPcbBlock> CYBERNETIC_PCB = BLOCKS.register(
            "cybernetic_pcb",
            () -> new CyberneticPcbBlock()
    );

    public static final DeferredBlock<CyberneticWiringBlock> CYBERNETIC_WIRING = BLOCKS.register(
            "cybernetic_wiring",
            () -> new CyberneticWiringBlock()
    );

    public static final DeferredBlock<CyberneticCatalystBlock> CYBERNETIC_CATALYST = BLOCKS.register(
            "cybernetic_catalyst",
            () -> new CyberneticCatalystBlock()
    );

    public static final DeferredBlock<Block> CYBERNETIC_BRICKS = BLOCKS.register(
            "cybernetic_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(3.5F, 12.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<StairBlock> CYBERNETIC_BRICK_STAIRS = BLOCKS.register(
            "cybernetic_brick_stairs",
            () -> new StairBlock(CYBERNETIC_BRICKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_BRICKS.get()))
    );

    public static final DeferredBlock<SlabBlock> CYBERNETIC_BRICK_SLAB = BLOCKS.register(
            "cybernetic_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_BRICKS.get()))
    );

    public static final DeferredBlock<WallBlock> CYBERNETIC_BRICK_WALL = BLOCKS.register(
            "cybernetic_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_BRICKS.get()))
    );

    public static final DeferredBlock<RotatedPillarBlock> CYBERNETIC_PILLAR = BLOCKS.register(
            "cybernetic_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(3.5F, 12.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<Block> CYBERNETIC_LANTERN = BLOCKS.register(
            "cybernetic_lantern",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 15))
    );

    // Cybernetic White Composite Plastic-Wood Tree & Building Set
    public static final DeferredBlock<CyberneticSaplingBlock> CYBERNETIC_SAPLING = BLOCKS.register(
            "cybernetic_sapling",
            () -> new CyberneticSaplingBlock()
    );

    public static final DeferredBlock<CyberneticLeavesBlock> CYBERNETIC_LEAVES = BLOCKS.register(
            "cybernetic_leaves",
            () -> new CyberneticLeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.25F)
                    .randomTicks()
                    .sound(SoundType.AZALEA_LEAVES)
                    .noOcclusion()
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CYBERNETIC_LOG = BLOCKS.register(
            "stripped_cybernetic_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.BAMBOO_WOOD))
    );

    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CYBERNETIC_WOOD = BLOCKS.register(
            "stripped_cybernetic_wood",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.BAMBOO_WOOD))
    );

    public static final DeferredBlock<CyberneticLogBlock> CYBERNETIC_LOG = BLOCKS.register(
            "cybernetic_log",
            () -> new CyberneticLogBlock(() -> STRIPPED_CYBERNETIC_LOG.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.BAMBOO_WOOD))
    );

    public static final DeferredBlock<CyberneticLogBlock> CYBERNETIC_WOOD = BLOCKS.register(
            "cybernetic_wood",
            () -> new CyberneticLogBlock(() -> STRIPPED_CYBERNETIC_WOOD.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.BAMBOO_WOOD))
    );

    public static final DeferredBlock<Block> CYBERNETIC_PLANKS = BLOCKS.register(
            "cybernetic_planks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.BAMBOO_WOOD))
    );

    public static final DeferredBlock<StairBlock> CYBERNETIC_STAIRS = BLOCKS.register(
            "cybernetic_stairs",
            () -> new StairBlock(CYBERNETIC_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_PLANKS.get()))
    );

    public static final DeferredBlock<SlabBlock> CYBERNETIC_SLAB = BLOCKS.register(
            "cybernetic_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_PLANKS.get()))
    );

    public static final DeferredBlock<FenceBlock> CYBERNETIC_FENCE = BLOCKS.register(
            "cybernetic_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_PLANKS.get()))
    );

    public static final DeferredBlock<FenceGateBlock> CYBERNETIC_FENCE_GATE = BLOCKS.register(
            "cybernetic_fence_gate",
            () -> new FenceGateBlock(WoodType.BAMBOO, BlockBehaviour.Properties.ofFullCopy(CYBERNETIC_PLANKS.get()))
    );

    public static final DeferredBlock<DoorBlock> CYBERNETIC_DOOR = BLOCKS.register(
            "cybernetic_door",
            () -> new DoorBlock(BlockSetType.BAMBOO, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(3.5F, 8.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<TrapDoorBlock> CYBERNETIC_TRAPDOOR = BLOCKS.register(
            "cybernetic_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.BAMBOO, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(3.5F, 8.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final DeferredBlock<ButtonBlock> CYBERNETIC_BUTTON = BLOCKS.register(
            "cybernetic_button",
            () -> new ButtonBlock(BlockSetType.BAMBOO, 30, BlockBehaviour.Properties.of()
                    .noCollission()
                    .strength(0.6F)
                    .sound(SoundType.BAMBOO_WOOD)
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<PressurePlateBlock> CYBERNETIC_PRESSURE_PLATE = BLOCKS.register(
            "cybernetic_pressure_plate",
            () -> new PressurePlateBlock(BlockSetType.BAMBOO, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .forceSolidOn()
                    .noCollission()
                    .strength(0.6F)
                    .sound(SoundType.BAMBOO_WOOD)
                    .pushReaction(PushReaction.DESTROY))
    );

    private ModBlocks() {
    }
}
