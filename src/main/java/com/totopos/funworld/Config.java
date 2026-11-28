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

    public static final ModConfigSpec.IntValue STEP_SOUND_INTERVAL = BUILDER
            .comment("Cada cuántos ticks suena una pisada mientras el totopo camina (20 ticks = 1 segundo).")
            .defineInRange("stepSoundInterval", 15, 1, 1200);

    static {
        BUILDER.comment("Fatiga interna del totopo: sube al caminar; al llegar al máximo se queda quieto",
                "hasta recuperarse del todo. El jugador no la ve.").push("fatigue");
    }

    public static final ModConfigSpec.IntValue FATIGUE_MAX = BUILDER
            .comment("Ticks de caminar (20 ticks = 1 segundo) hasta que el totopo se cansa.")
            .defineInRange("maxFatigue", 300, 20, 72000);

    public static final ModConfigSpec.DoubleValue FATIGUE_REST_RECOVERY = BUILDER
            .comment("Fatiga que recupera por tick mientras descansa cansado (300 / 1.5 = 10 s de descanso).")
            .defineInRange("restRecoveryPerTick", 1.5, 0.01, 1000.0);

    public static final ModConfigSpec.DoubleValue FATIGUE_IDLE_RECOVERY = BUILDER
            .comment("Fatiga que recupera por tick cuando está quieto sin estar cansado.",
                    "Es más lenta que caminar para que, paseando, acabe cansándose.")
            .defineInRange("idleRecoveryPerTick", 0.25, 0.0, 1000.0);

    static {
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();
}
