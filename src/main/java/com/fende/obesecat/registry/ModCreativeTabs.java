package com.fende.obesecat.registry;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static void addItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.OBESE_CAT_SPAWN_EGG.get());
            event.accept(ModItems.COW_KING_SPAWN_EGG.get());
            event.accept(ModItems.SKELETON_KING_SPAWN_EGG.get());
            event.accept(ModItems.MANHATTAN_PHYSICIST_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.PLUTONIUM_CAT_FOOD.get());
            event.accept(ModItems.LITHIUM_DEUTERIDE_CAT_FOOD.get());
            event.accept(ModItems.CHOCOLATE_PUDDING.get());
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.TRINITITE.get());
            event.accept(ModItems.OVERDRIVE_ROD.get());
            event.accept(ModItems.OVERDRIVE_POWDER.get());
            event.accept(ModItems.OPPENHEIMERS_HAT.get());
            event.accept(ModItems.VIRTS_LEG.get());
            event.accept(ModItems.TP_TOME.get());
            event.accept(ModItems.HOLY_KNIGHT_TOKEN.get());
            event.accept(ModItems.WHITE_KNIGHT_SYMBOL.get());
            event.accept(ModItems.ARK_KNIGHT_JEWEL.get());
            event.accept(ModItems.SWORD_SAINT_INSIGNIA.get());
            event.accept(ModItems.COW_LEVEL_PORTAL.get());
            event.accept(ModItems.SKELETON_CROWN.get());
            event.accept(ModItems.CHERCHE.get());
            event.accept(ModItems.SALTY_RAGE.get());
            event.accept(ModItems.CHANTAGE.get());
            event.accept(ModItems.SETIEMSON.get());
            event.accept(ModItems.QUANTUM_SEMICONDUCTOR.get());
            event.accept(ModItems.DIMENSIONAL_SEMICONDUCTOR.get());
            event.accept(ModItems.ATOMIC_SEMICONDUCTOR.get());
            event.accept(ModItems.TABBYRIUM_SHARD.get());
            event.accept(ModItems.TABBYRIUM_CRYSTAL.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.PACO.get());
            event.accept(ModItems.DOMINO.get());
            event.accept(ModItems.CHRONO_DOMINO.get());
            event.accept(ModItems.ATMOSPHERIC_DOMINO.get());
            event.accept(ModItems.CHRONOSPHERIC_DOMINO.get());
            event.accept(ModItems.EMBER.get());
            event.accept(ModItems.DORITO.get());
            event.accept(ModItems.NIGHT_VISION_DORITO.get());
            event.accept(ModItems.TELEMETRY_DORITO.get());
            event.accept(ModItems.SCANNER_DORITO.get());
            event.accept(ModItems.OMNI_VISOR_DORITO.get());
            event.accept(ModItems.DORITOS_PAWS.get());
            event.accept(ModItems.SCULK_DORITOS_PAWS.get());
            event.accept(ModItems.EMBER_SINGULARITY.get());
            event.accept(ModItems.WORMHOLE_EMBER.get());
            event.accept(ModItems.ENIGMA_EMBER.get());
            event.accept(ModItems.TINY_PLANET.get());
            event.accept(ModItems.CONCUSSIVE_PACO.get());
            event.accept(ModItems.ATTACK_PACO.get());
            event.accept(ModItems.ASSAULT_PACO.get());
            event.accept(ModItems.SNIPER_PACO.get());
            event.accept(ModItems.EXPLOSIVE_PACO.get());
            event.accept(ModItems.ATOMIC_PACO.get());
            event.accept(ModItems.MIRV_PACO.get());
            event.accept(ModItems.J_ROBERT_PACOHEIMER.get());
            event.accept(ModItems.HELLHOUND_PACO.get());
            event.accept(ModItems.OPPENHEIMERS_HAT.get());
            event.accept(ModItems.HOLY_SWORD.get());
            event.accept(ModItems.MIGHTY_SWORD.get());
            event.accept(ModItems.DARK_SWORD_BASE.get());
            event.accept(ModItems.DARK_SWORD.get());
            event.accept(ModItems.CURSED_CLEAVER.get());
            event.accept(ModItems.FLAYED_DEMON_HEART.get());
            event.accept(ModItems.BLOODIED_IRON_HOOK.get());
            event.accept(ModItems.SKELETON_CROWN.get());
            event.accept(ModItems.CHERCHE.get());
            event.accept(ModItems.SALTY_RAGE.get());
            event.accept(ModItems.CHANTAGE.get());
            event.accept(ModItems.SETIEMSON.get());
            event.accept(ModItems.STASIS_SWORD.get());
            event.accept(ModItems.SPLIT_PUNCH.get());
            event.accept(ModItems.CRUSH_PUNCH.get());
            event.accept(ModItems.LIGHTNING_STAB.get());
            event.accept(ModItems.HOLY_EXPLOSION.get());
            event.accept(ModItems.SHELLBUST_STAB.get());
            event.accept(ModItems.BLASTAR_PUNCH.get());
            event.accept(ModItems.HELLCRY_PUNCH.get());
            event.accept(ModItems.ICEWOLF_BITE.get());
            event.accept(ModItems.NIGHT_SWORD.get());
            event.accept(ModItems.DARK_KNIGHT_BRACER.get());
            event.accept(ModItems.QUANTUM_SEMICONDUCTOR.get());
            event.accept(ModItems.DIMENSIONAL_SEMICONDUCTOR.get());
            event.accept(ModItems.ATOMIC_SEMICONDUCTOR.get());
            addBoomSticks(event);
            event.accept(ModItems.ION_STORM_STICK.get());
            event.accept(ModItems.SAMMYS_CROSS.get());
            event.accept(ModItems.PARADOX.get());
            event.accept(ModItems.VERITAS.get());
            event.accept(ModItems.PRAXIS.get());
            event.accept(ModItems.AEQUITAS.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.TOILET.get());
            event.accept(ModItems.TRINITITE.get());
            event.accept(ModItems.ECHOING_BLAST_CHAMBER.get());
            event.accept(ModItems.TABBYRIUM_BLOSSOM_SAPLING.get());
            event.accept(ModItems.TABBYRIUM_SPORE_POD.get());
            event.accept(ModItems.TABBYRIUM_CRUST.get());
            event.accept(ModItems.TABBYRIUM_STALK.get());
            event.accept(ModItems.TABBYRIUM_PLANKS.get());
            event.accept(ModItems.TABBYRIUM_CLUSTER.get());
            event.accept(ModItems.TABBYRIUM_REFINERY.get());
            event.accept(ModItems.TABBYRIUM_SILO.get());
            event.accept(ModItems.CREATIVE_TABBYRIUM_SILO.get());
            event.accept(ModItems.PORTABLE_CAT_CHARGER.get());
            event.accept(ModItems.CREATIVE_PORTABLE_CAT_CHARGER.get());
            event.accept(ModItems.NUCLEAR_LIBRARY.get());
            event.accept(ModItems.EMBER_SINGULARITY.get());
            event.accept(ModItems.WORMHOLE_EMBER.get());
            event.accept(ModItems.ENIGMA_EMBER.get());
            event.accept(ModItems.QUANTUM_SEMICONDUCTOR.get());
            event.accept(ModItems.DIMENSIONAL_SEMICONDUCTOR.get());
            event.accept(ModItems.ATOMIC_SEMICONDUCTOR.get());
            event.accept(ModItems.TINY_PLANET.get());
            event.accept(ModItems.TRANSMUTATION_CUBE.get());
            event.accept(ModItems.GUIDE_BOOK.get());
            event.accept(ModItems.NIGHT_VISION_DORITO.get());
            event.accept(ModItems.TELEMETRY_DORITO.get());
            event.accept(ModItems.SCANNER_DORITO.get());
            event.accept(ModItems.OMNI_VISOR_DORITO.get());
            event.accept(ModItems.DORITOS_PAWS.get());
            event.accept(ModItems.SCULK_DORITOS_PAWS.get());
            addBoomSticks(event);
            event.accept(ModItems.EMERGENCY_STARTER_HOME.get());
            event.accept(ModItems.LUXURY_STARTER_HOME.get());
        }
    }

    private static void addBoomSticks(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.BOOM_STICK.get());
        event.accept(ModItems.FIRE_STICK.get());
        event.accept(ModItems.FIRE_BOOM_STICK.get());
        event.accept(ModItems.BIG_FIRE_BOOM_STICK.get());
        event.accept(ModItems.GEMINI_BOOM_STICK.get());
        event.accept(ModItems.BIG_GEMINI_BOOM_STICK.get());
        event.accept(ModItems.FAT_MAN_BOOM_STICK.get());
        event.accept(ModItems.BIG_FAT_MAN_BOOM_STICK.get());
        event.accept(ModItems.MIRV_BOOM_STICK.get());
    }
}
