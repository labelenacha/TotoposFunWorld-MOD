package com.totopos.funworld;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Clase principal del mod Totopos Fun World.
 * El valor de {@link #MODID} debe coincidir con {@code mod_id} en gradle.properties.
 */
@Mod(TotoposMod.MODID)
public class TotoposMod {
    public static final String MODID = "totopos";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TotoposMod(IEventBus modEventBus, ModContainer modContainer) {
        // Aquí se registrarán los DeferredRegister (entidades, items, sonidos...) en modEventBus.

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
