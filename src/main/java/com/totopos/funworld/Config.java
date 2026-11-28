package com.totopos.funworld;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Configuración del mod (archivo config/totopos-common.toml).
 * Aquí irán los valores ajustables: velocidad de vuelo, estamina, tasa de spawn, etc.
 */
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static final ModConfigSpec SPEC = BUILDER.build();
}
