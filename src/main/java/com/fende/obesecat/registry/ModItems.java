package com.fende.obesecat.registry;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.item.AequitasItem;
import com.fende.obesecat.item.AssaultPacoItem;
import com.fende.obesecat.item.AtomicPacoItem;
import com.fende.obesecat.item.TabbyriumRefineryItem;
import com.fende.obesecat.item.TabbyriumSiloItem;
import com.fende.obesecat.item.CreativeTabbyriumSiloItem;
import com.fende.obesecat.item.AttackPacoItem;
import com.fende.obesecat.item.BigFireBoomStickItem;
import com.fende.obesecat.item.BoomStickItem;
import com.fende.obesecat.item.GeminiBoomStickItem;
import com.fende.obesecat.item.BigGeminiBoomStickItem;
import com.fende.obesecat.item.FatManBoomStickItem;
import com.fende.obesecat.item.BigFatManBoomStickItem;
import com.fende.obesecat.item.MirvBoomStickItem;
import com.fende.obesecat.item.GuideBookItem;
import com.fende.obesecat.item.CaptionedItem;
import com.fende.obesecat.item.ChocolatePuddingItem;
import com.fende.obesecat.item.PortableCatChargerItem;
import com.fende.obesecat.item.CowLevelPortalItem;
import com.fende.obesecat.item.CreativePortableCatChargerItem;
import com.fende.obesecat.item.CrushPunchSwordItem;
import com.fende.obesecat.item.ConcussivePacoItem;
import com.fende.obesecat.item.DominoItem;
import com.fende.obesecat.item.ChronoDominoItem;
import com.fende.obesecat.item.AtmosphericDominoItem;
import com.fende.obesecat.item.ChronosphericDominoItem;
import com.fende.obesecat.item.CursedCleaverItem;
import com.fende.obesecat.item.DarkSwordBaseItem;
import com.fende.obesecat.item.DarkSwordItem;
import com.fende.obesecat.item.DoritoItem;
import com.fende.obesecat.item.DoritosPawsItem;
import com.fende.obesecat.item.EmberItem;
import com.fende.obesecat.item.EmberSingularityItem;
import com.fende.obesecat.item.EnigmaEmberItem;
import com.fende.obesecat.item.EchoingBlastChamberItem;
import com.fende.obesecat.item.ExplosivePacoItem;
import com.fende.obesecat.item.FoilCaptionedItem;
import com.fende.obesecat.item.SkeletonCrownItem;
import com.fende.obesecat.item.FireBoomStickItem;
import com.fende.obesecat.item.FireStickItem;
import com.fende.obesecat.item.HellhoundPacoItem;
import com.fende.obesecat.item.MirvPacoItem;
import com.fende.obesecat.item.HolyExplosionSwordItem;
import com.fende.obesecat.item.HolySwordItem;
import com.fende.obesecat.item.MightySwordItem;
import com.fende.obesecat.item.MightySwordBreakItem;
import com.fende.obesecat.world.MightySwordBreakManager;
import com.fende.obesecat.item.ShellbustStabSwordItem;
import com.fende.obesecat.item.JRobertPacoheimerItem;
import com.fende.obesecat.item.IonStormStickItem;
import com.fende.obesecat.item.LightningStabSwordItem;
import com.fende.obesecat.item.MrKittysPawsItem;
import com.fende.obesecat.item.ManhattanPhysicistSpawnEggItem;
import com.fende.obesecat.item.NightVisionDoritoItem;
import com.fende.obesecat.item.NightVisionMrKittyItem;
import com.fende.obesecat.item.TelemetryDoritoItem;
import com.fende.obesecat.item.NightSwordItem;
import com.fende.obesecat.item.NuclearCatFoodItem;
import com.fende.obesecat.item.OverdrivePowderItem;
import com.fende.obesecat.item.OverdriveRodItem;
import com.fende.obesecat.item.PacoItem;
import com.fende.obesecat.item.ParadoxItem;
import com.fende.obesecat.item.PraxisItem;
import com.fende.obesecat.item.VeritasItem;
import com.fende.obesecat.item.ScannerDoritoItem;
import com.fende.obesecat.item.OmniVisorDoritoItem;
import com.fende.obesecat.item.SculkDoritosPawsItem;
import com.fende.obesecat.item.SniperPacoItem;
import com.fende.obesecat.item.SplitPunchSwordItem;
import com.fende.obesecat.item.StasisSwordItem;
import com.fende.obesecat.item.StarterHomeItem;
import com.fende.obesecat.item.TinyPlanetItem;
import com.fende.obesecat.item.TransmutationCubeItem;
import com.fende.obesecat.item.WormholeEmberItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ObeseCatMod.MOD_ID);

    public static final DeferredItem<SpawnEggItem> OBESE_CAT_SPAWN_EGG = ITEMS.registerItem(
            "obese_cat_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.OBESE_CAT, 0xD66B24, 0xFFF1D6, properties)
    );

    public static final DeferredItem<SpawnEggItem> COW_KING_SPAWN_EGG = ITEMS.registerItem(
            "cow_king_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.COW_KING, 0x8B6914, 0xFFD700, properties)
    );

    public static final DeferredItem<SpawnEggItem> SKELETON_KING_SPAWN_EGG = ITEMS.registerItem(
            "skeleton_king_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.SKELETON_KING, 0xC1C1C1, 0x48D1CC, properties)
    );

    public static final DeferredItem<ManhattanPhysicistSpawnEggItem> MANHATTAN_PHYSICIST_SPAWN_EGG = ITEMS.registerItem(
            "manhattan_physicist_spawn_egg",
            ManhattanPhysicistSpawnEggItem::new,
            new Item.Properties().stacksTo(64)
    );
    public static final DeferredItem<NuclearCatFoodItem> PLUTONIUM_CAT_FOOD = ITEMS.registerItem(
            "plutonium_cat_food",
            properties -> new NuclearCatFoodItem(properties, 1),
            new Item.Properties().rarity(Rarity.RARE)
    );

    public static final DeferredItem<NuclearCatFoodItem> LITHIUM_DEUTERIDE_CAT_FOOD = ITEMS.registerItem(
            "lithium_deuteride_cat_food",
            properties -> new NuclearCatFoodItem(properties, 3),
            new Item.Properties().rarity(Rarity.EPIC)
    );

    public static final DeferredItem<PacoItem> PACO = ITEMS.registerItem(
            "paco",
            PacoItem::new,
            new Item.Properties().stacksTo(1)
    );

    public static final DeferredItem<DominoItem> DOMINO = ITEMS.registerItem(
            "domino",
            DominoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<EmberItem> EMBER = ITEMS.registerItem(
            "ember",
            EmberItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<DoritoItem> DORITO = ITEMS.registerItem(
            "dorito",
            DoritoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );
    public static final DeferredItem<DoritoItem> MR_KITTY = DORITO;

    public static final DeferredItem<CaptionedItem> VIRTS_LEG = ITEMS.registerItem(
            "virts_leg",
            properties -> new CaptionedItem(properties, "item.obesecat.virts_leg.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> TP_TOME = ITEMS.registerItem(
            "tp_tome",
            properties -> new CaptionedItem(properties, "item.obesecat.tp_tome.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CowLevelPortalItem> COW_LEVEL_PORTAL = ITEMS.registerItem(
            "cow_level_portal",
            CowLevelPortalItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<NightVisionDoritoItem> NIGHT_VISION_DORITO = ITEMS.registerItem(
            "night_vision_dorito",
            NightVisionDoritoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<NightVisionDoritoItem> NIGHT_VISION_MR_KITTY = NIGHT_VISION_DORITO;

    public static final DeferredItem<TelemetryDoritoItem> TELEMETRY_DORITO = ITEMS.registerItem(
            "telemetry_dorito",
            TelemetryDoritoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<ScannerDoritoItem> SCANNER_DORITO = ITEMS.registerItem(
            "scanner_dorito",
            ScannerDoritoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<OmniVisorDoritoItem> OMNI_VISOR_DORITO = ITEMS.registerItem(
            "omni_visor_dorito",
            OmniVisorDoritoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<DoritosPawsItem> DORITOS_PAWS = ITEMS.registerItem(
            "doritos_paws",
            DoritosPawsItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<DoritosPawsItem> MR_KITTYS_PAWS = DORITOS_PAWS;

    public static final DeferredItem<SculkDoritosPawsItem> SCULK_DORITOS_PAWS = ITEMS.registerItem(
            "sculk_doritos_paws",
            SculkDoritosPawsItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<EmberSingularityItem> EMBER_SINGULARITY = ITEMS.registerItem(
            "ember_singularity",
            EmberSingularityItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<WormholeEmberItem> WORMHOLE_EMBER = ITEMS.registerItem(
            "wormhole_ember",
            WormholeEmberItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<EnigmaEmberItem> ENIGMA_EMBER = ITEMS.registerItem(
            "enigma_ember",
            EnigmaEmberItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<TinyPlanetItem> TINY_PLANET = ITEMS.registerItem(
            "tiny_planet",
            TinyPlanetItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<TransmutationCubeItem> TRANSMUTATION_CUBE = ITEMS.registerItem(
            "transmutation_cube",
            TransmutationCubeItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<ParadoxItem> PARADOX = ITEMS.registerItem(
            "paradox",
            ParadoxItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<VeritasItem> VERITAS = ITEMS.registerItem(
            "veritas",
            VeritasItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<PraxisItem> PRAXIS = ITEMS.registerItem(
            "praxis",
            PraxisItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<AequitasItem> AEQUITAS = ITEMS.registerItem(
            "aequitas",
            AequitasItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> SAMMYS_CROSS = ITEMS.registerItem(
            "sammy_cross",
            properties -> new CaptionedItem(properties, "item.obesecat.sammy_cross.caption"),
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
    );

    public static final DeferredItem<StarterHomeItem> EMERGENCY_STARTER_HOME = ITEMS.registerItem(
            "emergency_starter_home",
            properties -> new StarterHomeItem(properties, "emergencystarterhome", "item.obesecat.emergency_starter_home.caption", false, 6),
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<StarterHomeItem> LUXURY_STARTER_HOME = ITEMS.registerItem(
            "luxury_starter_home",
            properties -> new StarterHomeItem(properties, "luxurystarterhome", "item.obesecat.luxury_starter_home.caption", true, 0),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<ConcussivePacoItem> CONCUSSIVE_PACO = ITEMS.registerItem(
            "concussive_paco",
            ConcussivePacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<AttackPacoItem> ATTACK_PACO = ITEMS.registerItem(
            "attack_paco",
            AttackPacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<AssaultPacoItem> ASSAULT_PACO = ITEMS.registerItem(
            "assault_paco",
            AssaultPacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<SniperPacoItem> SNIPER_PACO = ITEMS.registerItem(
            "sniper_paco",
            SniperPacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE).craftRemainder(Items.SPYGLASS)
    );

    public static final DeferredItem<JRobertPacoheimerItem> J_ROBERT_PACOHEIMER = ITEMS.registerItem(
            "j_robert_pacoheimer",
            JRobertPacoheimerItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<ExplosivePacoItem> EXPLOSIVE_PACO = ITEMS.registerItem(
            "explosive_paco",
            ExplosivePacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<AtomicPacoItem> ATOMIC_PACO = ITEMS.registerItem(
            "atomic_paco",
            AtomicPacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<MirvPacoItem> MIRV_PACO = ITEMS.registerItem(
            "mirv_paco",
            MirvPacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<HellhoundPacoItem> HELLHOUND_PACO = ITEMS.registerItem(
            "hellhound_paco",
            HellhoundPacoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<HolySwordItem> HOLY_SWORD = ITEMS.registerItem(
            "holy_sword",
            HolySwordItem::new,
            skillSwordProperties(Rarity.UNCOMMON)
    );

    public static final DeferredItem<MightySwordItem> MIGHTY_SWORD = ITEMS.registerItem(
            "mighty_sword",
            MightySwordItem::new,
            skillSwordProperties(Rarity.UNCOMMON)
    );

    public static final DeferredItem<DarkSwordBaseItem> DARK_SWORD_BASE = ITEMS.registerItem(
            "dark_sword_base",
            DarkSwordBaseItem::new,
            skillSwordProperties(Rarity.UNCOMMON)
    );

    public static final DeferredItem<DarkSwordItem> DARK_SWORD = ITEMS.registerItem(
            "dark_sword",
            DarkSwordItem::new,
            skillSwordProperties(Rarity.UNCOMMON)
    );

    public static final DeferredItem<CursedCleaverItem> CURSED_CLEAVER = ITEMS.registerItem(
            "cursed_cleaver",
            CursedCleaverItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> FLAYED_DEMON_HEART = ITEMS.registerItem(
            "flayed_demon_heart",
            properties -> new CaptionedItem(properties, "item.obesecat.flayed_demon_heart.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> BLOODIED_IRON_HOOK = ITEMS.registerItem(
            "bloodied_iron_hook",
            properties -> new CaptionedItem(properties, "item.obesecat.bloodied_iron_hook.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<SkeletonCrownItem> SKELETON_CROWN = ITEMS.registerItem(
            "skeleton_crown",
            SkeletonCrownItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<FoilCaptionedItem> CHERCHE = ITEMS.registerItem(
            "cherche",
            properties -> new FoilCaptionedItem(properties, "item.obesecat.cherche.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<FoilCaptionedItem> SALTY_RAGE = ITEMS.registerItem(
            "salty_rage",
            properties -> new FoilCaptionedItem(properties, "item.obesecat.salty_rage.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<FoilCaptionedItem> CHANTAGE = ITEMS.registerItem(
            "chantage",
            properties -> new FoilCaptionedItem(properties, "item.obesecat.chantage.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<FoilCaptionedItem> SETIEMSON = ITEMS.registerItem(
            "setiemson",
            properties -> new FoilCaptionedItem(properties, "item.obesecat.setiemson.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> HOLY_KNIGHT_TOKEN = ITEMS.registerItem(
            "holy_knight_token",
            properties -> new CaptionedItem(properties, "item.obesecat.holy_knight_token.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> WHITE_KNIGHT_SYMBOL = ITEMS.registerItem(
            "white_knight_symbol",
            properties -> new CaptionedItem(properties, "item.obesecat.white_knight_symbol.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> DARK_KNIGHT_BRACER = ITEMS.registerItem(
            "dark_knight_bracer",
            properties -> new CaptionedItem(properties, "item.obesecat.dark_knight_bracer.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> ARK_KNIGHT_JEWEL = ITEMS.registerItem(
            "ark_knight_jewel",
            properties -> new CaptionedItem(properties, "item.obesecat.ark_knight_jewel.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> SWORD_SAINT_INSIGNIA = ITEMS.registerItem(
            "sword_saint_insignia",
            properties -> new CaptionedItem(properties, "item.obesecat.sword_saint_insignia.caption"),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<CaptionedItem> QUANTUM_SEMICONDUCTOR = ITEMS.registerItem(
            "quantum_semiconductor",
            properties -> new CaptionedItem(properties, "item.obesecat.quantum_semiconductor.caption"),
            new Item.Properties().rarity(Rarity.EPIC)
    );

    public static final DeferredItem<CaptionedItem> DIMENSIONAL_SEMICONDUCTOR = ITEMS.registerItem(
            "dimensional_semiconductor",
            properties -> new CaptionedItem(properties, "item.obesecat.dimensional_semiconductor.caption"),
            new Item.Properties().rarity(Rarity.EPIC)
    );

    public static final DeferredItem<CaptionedItem> ATOMIC_SEMICONDUCTOR = ITEMS.registerItem(
            "atomic_semiconductor",
            properties -> new CaptionedItem(properties, "item.obesecat.atomic_semiconductor.caption"),
            new Item.Properties().rarity(Rarity.EPIC)
    );

    public static final DeferredItem<Item> OPPENHEIMERS_HAT = ITEMS.registerSimpleItem(
            "oppenheimers_hat",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<IonStormStickItem> ION_STORM_STICK = ITEMS.registerItem(
            "ion_storm_stick", IonStormStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<BoomStickItem> BOOM_STICK = ITEMS.registerItem(
            "boom_stick",
            BoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<FireStickItem> FIRE_STICK = ITEMS.registerItem(
            "fire_stick",
            FireStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<FireBoomStickItem> FIRE_BOOM_STICK = ITEMS.registerItem(
            "fire_boom_stick",
            FireBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<BigFireBoomStickItem> BIG_FIRE_BOOM_STICK = ITEMS.registerItem(
            "big_fire_boom_stick",
            BigFireBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<GeminiBoomStickItem> GEMINI_BOOM_STICK = ITEMS.registerItem(
            "gemini_boom_stick",
            GeminiBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<BigGeminiBoomStickItem> BIG_GEMINI_BOOM_STICK = ITEMS.registerItem(
            "big_gemini_boom_stick",
            BigGeminiBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<FatManBoomStickItem> FAT_MAN_BOOM_STICK = ITEMS.registerItem(
            "fat_man_boom_stick",
            FatManBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<BigFatManBoomStickItem> BIG_FAT_MAN_BOOM_STICK = ITEMS.registerItem(
            "big_fat_man_boom_stick",
            BigFatManBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<MirvBoomStickItem> MIRV_BOOM_STICK = ITEMS.registerItem(
            "mirv_boom_stick",
            MirvBoomStickItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.registerItem(
            "guide_book",
            GuideBookItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<ChronoDominoItem> CHRONO_DOMINO = ITEMS.registerItem(
            "chrono_domino",
            ChronoDominoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<AtmosphericDominoItem> ATMOSPHERIC_DOMINO = ITEMS.registerItem(
            "atmospheric_domino",
            AtmosphericDominoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<ChronosphericDominoItem> CHRONOSPHERIC_DOMINO = ITEMS.registerItem(
            "chronospheric_domino",
            ChronosphericDominoItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<StasisSwordItem> STASIS_SWORD = ITEMS.registerItem(
            "stasis_sword",
            StasisSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<SplitPunchSwordItem> SPLIT_PUNCH = ITEMS.registerItem(
            "split_punch",
            SplitPunchSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<CrushPunchSwordItem> CRUSH_PUNCH = ITEMS.registerItem(
            "crush_punch",
            CrushPunchSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<LightningStabSwordItem> LIGHTNING_STAB = ITEMS.registerItem(
            "lightning_stab",
            LightningStabSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<HolyExplosionSwordItem> HOLY_EXPLOSION = ITEMS.registerItem(
            "holy_explosion",
            HolyExplosionSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<ShellbustStabSwordItem> SHELLBUST_STAB = ITEMS.registerItem(
            "shellbust_stab",
            ShellbustStabSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<MightySwordBreakItem> BLASTAR_PUNCH = ITEMS.registerItem(
            "blastar_punch",
            properties -> new MightySwordBreakItem(properties, MightySwordBreakManager.Skill.BLASTAR_PUNCH,
                    "item.obesecat.blastar_punch.caption"),
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<MightySwordBreakItem> HELLCRY_PUNCH = ITEMS.registerItem(
            "hellcry_punch",
            properties -> new MightySwordBreakItem(properties, MightySwordBreakManager.Skill.HELLCRY_PUNCH,
                    "item.obesecat.hellcry_punch.caption"),
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<MightySwordBreakItem> ICEWOLF_BITE = ITEMS.registerItem(
            "icewolf_bite",
            properties -> new MightySwordBreakItem(properties, MightySwordBreakManager.Skill.ICEWOLF_BITE,
                    "item.obesecat.icewolf_bite.caption"),
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<NightSwordItem> NIGHT_SWORD = ITEMS.registerItem(
            "night_sword",
            NightSwordItem::new,
            skillSwordProperties(Rarity.RARE)
    );

    public static final DeferredItem<Item> DARK_SWORD_BLADE_GFX = ITEMS.registerSimpleItem(
            "dark_sword_blade_gfx", new Item.Properties().stacksTo(1));

    // Internal billboard items carrying the Night Sword skull and rising blade art.
    public static final DeferredItem<Item> NIGHT_SWORD_SKULL_GFX = ITEMS.registerSimpleItem(
            "night_sword_skull_gfx", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> NIGHT_SWORD_STAB_GFX = ITEMS.registerSimpleItem(
            "night_sword_stab_gfx", new Item.Properties().stacksTo(1));

    // Internal display-only item for the falling Blastar Punch meteor.
    public static final DeferredItem<Item> BLASTAR_PUNCH_GFX = ITEMS.registerSimpleItem(
            "blastar_punch_gfx", new Item.Properties().stacksTo(1));

    // Internal display-only item for the Icewolf Bite snowstorm manifestation.
    public static final DeferredItem<Item> ICEWOLF_BITE_GFX = ITEMS.registerSimpleItem(
            "icewolf_bite_gfx", new Item.Properties().stacksTo(1));

    // Internal billboard item carrying the full-resolution summon art.
    public static final DeferredItem<Item> PARADOX_GFX = ITEMS.registerSimpleItem(
            "paradox_gfx",
            new Item.Properties().stacksTo(1)
    );
    public static final DeferredItem<Item> VERITAS_GFX = ITEMS.registerSimpleItem(
            "veritas_gfx",
            new Item.Properties().stacksTo(1)
    );
    public static final DeferredItem<Item> PRAXIS_GFX = ITEMS.registerSimpleItem(
            "praxis_gfx",
            new Item.Properties().stacksTo(1)
    );
    public static final DeferredItem<Item> AEQUITAS_GFX = ITEMS.registerSimpleItem(
            "aequitas_gfx",
            new Item.Properties().stacksTo(1)
    );

    // Internal display-only item — carries the SplitPunchGFX texture for the cast ItemDisplay entity.
    public static final DeferredItem<Item> SPLIT_PUNCH_GFX = ITEMS.registerSimpleItem(
            "split_punch_gfx",
            new Item.Properties().stacksTo(1)
    );

    // Internal display-only item — carries the CrushPunch texture for the cast ItemDisplay entity.
    public static final DeferredItem<Item> CRUSH_PUNCH_GFX = ITEMS.registerSimpleItem(
            "crush_punch_gfx",
            new Item.Properties().stacksTo(1)
    );

    // Internal display-only items for the three-frame Shellbust Stab impact animation.
    public static final DeferredItem<Item> SHELLBUST_STAB_GFX_1 = ITEMS.registerSimpleItem(
            "shellbust_stab_gfx_1", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> SHELLBUST_STAB_GFX_2 = ITEMS.registerSimpleItem(
            "shellbust_stab_gfx_2", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> SHELLBUST_STAB_GFX_3 = ITEMS.registerSimpleItem(
            "shellbust_stab_gfx_3", new Item.Properties().stacksTo(1));
    // Internal display-only items for the six-frame Hellcry Punch ground-stab animation.
    public static final DeferredItem<Item> HELLCRY_PUNCH_GFX_1 = ITEMS.registerSimpleItem(
            "hellcry_punch_gfx_1", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> HELLCRY_PUNCH_GFX_2 = ITEMS.registerSimpleItem(
            "hellcry_punch_gfx_2", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> HELLCRY_PUNCH_GFX_3 = ITEMS.registerSimpleItem(
            "hellcry_punch_gfx_3", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> HELLCRY_PUNCH_GFX_4 = ITEMS.registerSimpleItem(
            "hellcry_punch_gfx_4", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> HELLCRY_PUNCH_GFX_5 = ITEMS.registerSimpleItem(
            "hellcry_punch_gfx_5", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> HELLCRY_PUNCH_GFX_6 = ITEMS.registerSimpleItem(
            "hellcry_punch_gfx_6", new Item.Properties().stacksTo(1));

    public static final DeferredItem<BlockItem> TOILET = ITEMS.register(
            "toilet",
            () -> new BlockItem(ModBlocks.TOILET.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CHOCOLATE_PUDDING = ITEMS.register(
            "chocolate_pudding",
            () -> new ChocolatePuddingItem(ModBlocks.CHOCOLATE_PUDDING.get(), new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<BlockItem> TRINITITE = ITEMS.register(
            "trinitite",
            () -> new BlockItem(ModBlocks.TRINITITE.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> NUCLEAR_LIBRARY = ITEMS.register(
            "nuclear_library",
            () -> new BlockItem(ModBlocks.NUCLEAR_LIBRARY.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> ECHOING_BLAST_CHAMBER = ITEMS.register(
            "echoing_blast_chamber",
            () -> new EchoingBlastChamberItem(ModBlocks.ECHOING_BLAST_CHAMBER.get(), new Item.Properties().rarity(Rarity.EPIC))
    );

    // Tabbyrium Items & Blocks
    public static final DeferredItem<Item> TABBYRIUM_SHARD = ITEMS.registerItem(
            "tabbyrium_shard",
            Item::new,
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> TABBYRIUM_CRYSTAL = ITEMS.registerItem(
            "tabbyrium_crystal",
            Item::new,
            new Item.Properties().rarity(Rarity.RARE)
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_BLOSSOM_SAPLING = ITEMS.registerSimpleBlockItem(
            "tabbyrium_blossom_sapling",
            ModBlocks.TABBYRIUM_BLOSSOM_SAPLING
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_SPORE_POD = ITEMS.registerSimpleBlockItem(
            "tabbyrium_spore_pod",
            ModBlocks.TABBYRIUM_SPORE_POD
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_CRUST = ITEMS.registerSimpleBlockItem(
            "tabbyrium_crust",
            ModBlocks.TABBYRIUM_CRUST
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_STALK = ITEMS.registerSimpleBlockItem(
            "tabbyrium_stalk",
            ModBlocks.TABBYRIUM_STALK
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_PLANKS = ITEMS.registerSimpleBlockItem(
            "tabbyrium_planks",
            ModBlocks.TABBYRIUM_PLANKS
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_CLUSTER = ITEMS.registerSimpleBlockItem(
            "tabbyrium_cluster",
            ModBlocks.TABBYRIUM_CLUSTER
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_REFINERY = ITEMS.register(
            "tabbyrium_refinery",
            () -> new TabbyriumRefineryItem(ModBlocks.TABBYRIUM_REFINERY.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> TABBYRIUM_SILO = ITEMS.register(
            "tabbyrium_silo",
            () -> new TabbyriumSiloItem(ModBlocks.TABBYRIUM_SILO.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> CREATIVE_TABBYRIUM_SILO = ITEMS.register(
            "creative_tabbyrium_silo",
            () -> new CreativeTabbyriumSiloItem(ModBlocks.CREATIVE_TABBYRIUM_SILO.get(), new Item.Properties().rarity(Rarity.EPIC))
    );

    // Compatibility items
    public static final DeferredItem<BlockItem> CAN_OPENER = ITEMS.register(
            "can_opener",
            () -> new TabbyriumRefineryItem(ModBlocks.CAN_OPENER.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> FOOD_BIN = ITEMS.register(
            "food_bin",
            () -> new TabbyriumSiloItem(ModBlocks.FOOD_BIN.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<PortableCatChargerItem> PORTABLE_CAT_CHARGER = ITEMS.registerItem(
            "portable_cat_charger",
            PortableCatChargerItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<BlockItem> CREATIVE_FOOD_BIN = ITEMS.register(
            "creative_food_bin",
            () -> new CreativeTabbyriumSiloItem(ModBlocks.CREATIVE_FOOD_BIN.get(), new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final DeferredItem<CreativePortableCatChargerItem> CREATIVE_PORTABLE_CAT_CHARGER = ITEMS.registerItem(
            "creative_portable_cat_charger",
            CreativePortableCatChargerItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<OverdriveRodItem> OVERDRIVE_ROD = ITEMS.registerItem(
            "overdrive_rod",
            OverdriveRodItem::new,
            new Item.Properties().rarity(Rarity.EPIC)
    );

    public static final DeferredItem<OverdrivePowderItem> OVERDRIVE_POWDER = ITEMS.registerItem(
            "overdrive_powder",
            OverdrivePowderItem::new,
            new Item.Properties().rarity(Rarity.EPIC)
    );

    // Visceral Trait Block Items
    public static final DeferredItem<BlockItem> VISCERAL_TISSUE = ITEMS.register(
            "visceral_tissue",
            () -> new BlockItem(ModBlocks.VISCERAL_TISSUE.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_VEIN = ITEMS.register(
            "visceral_vein",
            () -> new BlockItem(ModBlocks.VISCERAL_VEIN.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_CATALYST = ITEMS.register(
            "visceral_catalyst",
            () -> new BlockItem(ModBlocks.VISCERAL_CATALYST.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> VISCERAL_BRICKS = ITEMS.register(
            "visceral_bricks",
            () -> new BlockItem(ModBlocks.VISCERAL_BRICKS.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_BRICK_STAIRS = ITEMS.register(
            "visceral_brick_stairs",
            () -> new BlockItem(ModBlocks.VISCERAL_BRICK_STAIRS.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_BRICK_SLAB = ITEMS.register(
            "visceral_brick_slab",
            () -> new BlockItem(ModBlocks.VISCERAL_BRICK_SLAB.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_BRICK_WALL = ITEMS.register(
            "visceral_brick_wall",
            () -> new BlockItem(ModBlocks.VISCERAL_BRICK_WALL.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_BONE_PILLAR = ITEMS.register(
            "visceral_bone_pillar",
            () -> new BlockItem(ModBlocks.VISCERAL_BONE_PILLAR.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_GLAND = ITEMS.register(
            "visceral_gland",
            () -> new BlockItem(ModBlocks.VISCERAL_GLAND.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    // Visceral Dragon's Blood Tree & Wood Set Items
    public static final DeferredItem<BlockItem> VISCERAL_SAPLING = ITEMS.register(
            "visceral_sapling",
            () -> new BlockItem(ModBlocks.VISCERAL_SAPLING.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> VISCERAL_LEAVES = ITEMS.register(
            "visceral_leaves",
            () -> new BlockItem(ModBlocks.VISCERAL_LEAVES.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_LOG = ITEMS.register(
            "visceral_log",
            () -> new BlockItem(ModBlocks.VISCERAL_LOG.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_WOOD = ITEMS.register(
            "visceral_wood",
            () -> new BlockItem(ModBlocks.VISCERAL_WOOD.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> STRIPPED_VISCERAL_LOG = ITEMS.register(
            "stripped_visceral_log",
            () -> new BlockItem(ModBlocks.STRIPPED_VISCERAL_LOG.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> STRIPPED_VISCERAL_WOOD = ITEMS.register(
            "stripped_visceral_wood",
            () -> new BlockItem(ModBlocks.STRIPPED_VISCERAL_WOOD.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_PLANKS = ITEMS.register(
            "visceral_planks",
            () -> new BlockItem(ModBlocks.VISCERAL_PLANKS.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_STAIRS = ITEMS.register(
            "visceral_stairs",
            () -> new BlockItem(ModBlocks.VISCERAL_STAIRS.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_SLAB = ITEMS.register(
            "visceral_slab",
            () -> new BlockItem(ModBlocks.VISCERAL_SLAB.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_FENCE = ITEMS.register(
            "visceral_fence",
            () -> new BlockItem(ModBlocks.VISCERAL_FENCE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_FENCE_GATE = ITEMS.register(
            "visceral_fence_gate",
            () -> new BlockItem(ModBlocks.VISCERAL_FENCE_GATE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_DOOR = ITEMS.register(
            "visceral_door",
            () -> new BlockItem(ModBlocks.VISCERAL_DOOR.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_TRAPDOOR = ITEMS.register(
            "visceral_trapdoor",
            () -> new BlockItem(ModBlocks.VISCERAL_TRAPDOOR.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_BUTTON = ITEMS.register(
            "visceral_button",
            () -> new BlockItem(ModBlocks.VISCERAL_BUTTON.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> VISCERAL_PRESSURE_PLATE = ITEMS.register(
            "visceral_pressure_plate",
            () -> new BlockItem(ModBlocks.VISCERAL_PRESSURE_PLATE.get(), new Item.Properties())
    );

    // Draconic Trait Block Items (Gothic Metal, Dragon Scales & Ironwood Baobab)
    public static final DeferredItem<BlockItem> DRACONIC_SCALES = ITEMS.register(
            "draconic_scales",
            () -> new BlockItem(ModBlocks.DRACONIC_SCALES.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_VEIN = ITEMS.register(
            "draconic_vein",
            () -> new BlockItem(ModBlocks.DRACONIC_VEIN.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_CATALYST = ITEMS.register(
            "draconic_catalyst",
            () -> new BlockItem(ModBlocks.DRACONIC_CATALYST.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> DRACONIC_BRICKS = ITEMS.register(
            "draconic_bricks",
            () -> new BlockItem(ModBlocks.DRACONIC_BRICKS.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_BRICK_STAIRS = ITEMS.register(
            "draconic_brick_stairs",
            () -> new BlockItem(ModBlocks.DRACONIC_BRICK_STAIRS.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_BRICK_SLAB = ITEMS.register(
            "draconic_brick_slab",
            () -> new BlockItem(ModBlocks.DRACONIC_BRICK_SLAB.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_BRICK_WALL = ITEMS.register(
            "draconic_brick_wall",
            () -> new BlockItem(ModBlocks.DRACONIC_BRICK_WALL.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_PILLAR = ITEMS.register(
            "draconic_pillar",
            () -> new BlockItem(ModBlocks.DRACONIC_PILLAR.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_LANTERN = ITEMS.register(
            "draconic_lantern",
            () -> new BlockItem(ModBlocks.DRACONIC_LANTERN.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> DRACONIC_SAPLING = ITEMS.register(
            "draconic_sapling",
            () -> new BlockItem(ModBlocks.DRACONIC_SAPLING.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> DRACONIC_LEAVES = ITEMS.register(
            "draconic_leaves",
            () -> new BlockItem(ModBlocks.DRACONIC_LEAVES.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_LOG = ITEMS.register(
            "draconic_log",
            () -> new BlockItem(ModBlocks.DRACONIC_LOG.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_WOOD = ITEMS.register(
            "draconic_wood",
            () -> new BlockItem(ModBlocks.DRACONIC_WOOD.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> STRIPPED_DRACONIC_LOG = ITEMS.register(
            "stripped_draconic_log",
            () -> new BlockItem(ModBlocks.STRIPPED_DRACONIC_LOG.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> STRIPPED_DRACONIC_WOOD = ITEMS.register(
            "stripped_draconic_wood",
            () -> new BlockItem(ModBlocks.STRIPPED_DRACONIC_WOOD.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_PLANKS = ITEMS.register(
            "draconic_planks",
            () -> new BlockItem(ModBlocks.DRACONIC_PLANKS.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_STAIRS = ITEMS.register(
            "draconic_stairs",
            () -> new BlockItem(ModBlocks.DRACONIC_STAIRS.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_SLAB = ITEMS.register(
            "draconic_slab",
            () -> new BlockItem(ModBlocks.DRACONIC_SLAB.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_FENCE = ITEMS.register(
            "draconic_fence",
            () -> new BlockItem(ModBlocks.DRACONIC_FENCE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_FENCE_GATE = ITEMS.register(
            "draconic_fence_gate",
            () -> new BlockItem(ModBlocks.DRACONIC_FENCE_GATE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_DOOR = ITEMS.register(
            "draconic_door",
            () -> new BlockItem(ModBlocks.DRACONIC_DOOR.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_TRAPDOOR = ITEMS.register(
            "draconic_trapdoor",
            () -> new BlockItem(ModBlocks.DRACONIC_TRAPDOOR.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_BUTTON = ITEMS.register(
            "draconic_button",
            () -> new BlockItem(ModBlocks.DRACONIC_BUTTON.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> DRACONIC_PRESSURE_PLATE = ITEMS.register(
            "draconic_pressure_plate",
            () -> new BlockItem(ModBlocks.DRACONIC_PRESSURE_PLATE.get(), new Item.Properties())
    );

    // Cybernetic Trait Block Items (Lab PCBs, Composite Tiles & White Composite Plastic-Wood Tree)
    public static final DeferredItem<BlockItem> CYBERNETIC_PCB = ITEMS.register(
            "cybernetic_pcb",
            () -> new BlockItem(ModBlocks.CYBERNETIC_PCB.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_WIRING = ITEMS.register(
            "cybernetic_wiring",
            () -> new BlockItem(ModBlocks.CYBERNETIC_WIRING.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_CATALYST = ITEMS.register(
            "cybernetic_catalyst",
            () -> new BlockItem(ModBlocks.CYBERNETIC_CATALYST.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_BRICKS = ITEMS.register(
            "cybernetic_bricks",
            () -> new BlockItem(ModBlocks.CYBERNETIC_BRICKS.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_BRICK_STAIRS = ITEMS.register(
            "cybernetic_brick_stairs",
            () -> new BlockItem(ModBlocks.CYBERNETIC_BRICK_STAIRS.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_BRICK_SLAB = ITEMS.register(
            "cybernetic_brick_slab",
            () -> new BlockItem(ModBlocks.CYBERNETIC_BRICK_SLAB.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_BRICK_WALL = ITEMS.register(
            "cybernetic_brick_wall",
            () -> new BlockItem(ModBlocks.CYBERNETIC_BRICK_WALL.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_PILLAR = ITEMS.register(
            "cybernetic_pillar",
            () -> new BlockItem(ModBlocks.CYBERNETIC_PILLAR.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_LANTERN = ITEMS.register(
            "cybernetic_lantern",
            () -> new BlockItem(ModBlocks.CYBERNETIC_LANTERN.get(), new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_SAPLING = ITEMS.register(
            "cybernetic_sapling",
            () -> new BlockItem(ModBlocks.CYBERNETIC_SAPLING.get(), new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_LEAVES = ITEMS.register(
            "cybernetic_leaves",
            () -> new BlockItem(ModBlocks.CYBERNETIC_LEAVES.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_LOG = ITEMS.register(
            "cybernetic_log",
            () -> new BlockItem(ModBlocks.CYBERNETIC_LOG.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_WOOD = ITEMS.register(
            "cybernetic_wood",
            () -> new BlockItem(ModBlocks.CYBERNETIC_WOOD.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> STRIPPED_CYBERNETIC_LOG = ITEMS.register(
            "stripped_cybernetic_log",
            () -> new BlockItem(ModBlocks.STRIPPED_CYBERNETIC_LOG.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> STRIPPED_CYBERNETIC_WOOD = ITEMS.register(
            "stripped_cybernetic_wood",
            () -> new BlockItem(ModBlocks.STRIPPED_CYBERNETIC_WOOD.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_PLANKS = ITEMS.register(
            "cybernetic_planks",
            () -> new BlockItem(ModBlocks.CYBERNETIC_PLANKS.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_STAIRS = ITEMS.register(
            "cybernetic_stairs",
            () -> new BlockItem(ModBlocks.CYBERNETIC_STAIRS.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_SLAB = ITEMS.register(
            "cybernetic_slab",
            () -> new BlockItem(ModBlocks.CYBERNETIC_SLAB.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_FENCE = ITEMS.register(
            "cybernetic_fence",
            () -> new BlockItem(ModBlocks.CYBERNETIC_FENCE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_FENCE_GATE = ITEMS.register(
            "cybernetic_fence_gate",
            () -> new BlockItem(ModBlocks.CYBERNETIC_FENCE_GATE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_DOOR = ITEMS.register(
            "cybernetic_door",
            () -> new BlockItem(ModBlocks.CYBERNETIC_DOOR.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_TRAPDOOR = ITEMS.register(
            "cybernetic_trapdoor",
            () -> new BlockItem(ModBlocks.CYBERNETIC_TRAPDOOR.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_BUTTON = ITEMS.register(
            "cybernetic_button",
            () -> new BlockItem(ModBlocks.CYBERNETIC_BUTTON.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> CYBERNETIC_PRESSURE_PLATE = ITEMS.register(
            "cybernetic_pressure_plate",
            () -> new BlockItem(ModBlocks.CYBERNETIC_PRESSURE_PLATE.get(), new Item.Properties())
    );
    private ModItems() {
    }

    private static Item.Properties skillSwordProperties(Rarity rarity) {
        return new Item.Properties()
                .stacksTo(1)
                .rarity(rarity)
                .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4F))
                .component(DataComponents.TOOL, SwordItem.createToolProperties());
    }
}


