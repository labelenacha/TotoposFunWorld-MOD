package com.totopos.funworld;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.totopos.funworld.entity.GreenTotopo;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.registry.ModBlocks;
import com.totopos.funworld.registry.ModCreativeTabs;
import com.totopos.funworld.registry.ModEntities;
import com.totopos.funworld.registry.ModItems;
import com.totopos.funworld.registry.ModSounds;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

/**
 * Clase principal del mod Totopos Fun World.
 * El valor de {@link #MODID} debe coincidir con {@code mod_id} en gradle.properties.
 * Lo que es solo de cliente (renderers, modelos) vive en {@code client.TotoposClient}.
 */
@Mod(TotoposMod.MODID)
public class TotoposMod {
    public static final String MODID = "totopos";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TotoposMod(IEventBus modEventBus, ModContainer modContainer) {
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlocks.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);

        modEventBus.addListener(TotoposMod::registerAttributes);
        modEventBus.addListener(TotoposMod::registerSpawnPlacements);
        modEventBus.addListener(TotoposMod::addToVanillaTabs);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TOTOPO.get(), Totopo.createAttributes().build());
        event.put(ModEntities.GREEN_TOTOPO.get(), GreenTotopo.createAttributes().build());
    }

    /**
     * Reglas de aparición natural. En qué biomas aparecen lo deciden los biome modifiers de
     * data/totopos/neoforge/biome_modifier/.
     *  - Totopo: como los animales de granja, sobre bloques de pasto y con luz.
     *  - Totopo verde: como un creeper, en la oscuridad (de noche o en cuevas) y nunca en pacífico.
     */
    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.TOTOPO.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GREEN_TOTOPO.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** Además de la pestaña propia, los huevos aparecen junto a los demás huevos generadores. */
    private static void addToVanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.TOTOPO_SPAWN_EGG.get());
            event.accept(ModItems.GREEN_TOTOPO_SPAWN_EGG.get());
        }
    }
}
