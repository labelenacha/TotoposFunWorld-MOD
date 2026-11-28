package com.totopos.funworld;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.registry.ModCreativeTabs;
import com.totopos.funworld.registry.ModEntities;
import com.totopos.funworld.registry.ModItems;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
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
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);

        modEventBus.addListener(TotoposMod::registerAttributes);
        modEventBus.addListener(TotoposMod::registerSpawnPlacements);
        modEventBus.addListener(TotoposMod::addToVanillaTabs);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TOTOPO.get(), Totopo.createAttributes().build());
    }

    /**
     * Reglas de aparición natural: igual que los animales de granja, sobre bloques de pasto y con luz.
     * En qué biomas aparecen lo decide data/totopos/neoforge/biome_modifier/add_totopo_spawns.json.
     */
    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.TOTOPO.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** Además de la pestaña propia, el huevo aparece junto a los demás huevos generadores. */
    private static void addToVanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.TOTOPO_SPAWN_EGG.get());
        }
    }
}
