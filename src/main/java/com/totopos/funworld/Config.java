package com.totopos.funworld;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Configuración del mod (archivo config/totopos-common.toml).
 * Aquí irán los valores ajustables: velocidad de vuelo, estamina, etc.
 * (La frecuencia de aparición y los biomas están en el biome modifier:
 * data/totopos/neoforge/biome_modifier/add_totopo_spawns.json.)
 */
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue WILD_HAT_CHANCE = BUILDER
            .comment("Probabilidad (0-1) de que un totopo salvaje aparezca con un sombrero puesto.")
            .defineInRange("wildHatChance", 0.3, 0.0, 1.0);

    static final ModConfigSpec SPEC = BUILDER.build();
}
