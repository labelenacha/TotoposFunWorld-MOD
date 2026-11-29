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
        BUILDER.comment("\"Arefy love\": el totopo lo dice cuando está delante del jugador y ambos se miran.").push("arefyLove");
    }

    public static final ModConfigSpec.DoubleValue AREFY_LOVE_DISTANCE = BUILDER
            .comment("Distancia máxima (bloques) entre el totopo y el jugador.")
            .defineInRange("distance", 8.0, 1.0, 64.0);

    public static final ModConfigSpec.IntValue AREFY_LOVE_COOLDOWN = BUILDER
            .comment("Ticks mínimos entre dos \"arefy love\" del mismo totopo (se suma un extra al azar de hasta la mitad).")
            .defineInRange("cooldown", 400, 20, 72000);

    static {
        BUILDER.pop();
        BUILDER.comment("Fatiga interna del totopo: sube al caminar; al llegar al máximo se queda quieto",
                "hasta recuperarse del todo. El jugador no la ve.").push("fatigue");
    }

    public static final ModConfigSpec.IntValue FATIGUE_MAX = BUILDER
            .comment("Ticks de caminar (20 ticks = 1 segundo) hasta que el totopo se cansa.",
                    "Se multiplica según su felicidad (sección happiness).")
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
        BUILDER.comment("Felicidad interna del totopo (0-8, el jugador no la ve). Solo baja en los domesticados (los salvajes",
                "viven felices para siempre), poco a poco como el hambre",
                "del jugador: más rápido cuanto más se mueve. Feliz aguanta más caminando; triste, menos.",
                "Con la felicidad baja quiere cantar (en el totopo mic) hasta tenerla al máximo.").push("happiness");
    }

    public static final ModConfigSpec.IntValue HAPPINESS_TICKS_PER_POINT_IDLE = BUILDER
            .comment("Ticks quieto (o descansando) para perder un punto de felicidad (12000 = 10 minutos).")
            .defineInRange("ticksPerPointIdle", 12000, 20, 10_000_000);

    public static final ModConfigSpec.IntValue HAPPINESS_TICKS_PER_POINT_WALKING = BUILDER
            .comment("Ticks caminando para perder un punto de felicidad (4800 = 4 minutos).")
            .defineInRange("ticksPerPointWalking", 4800, 20, 10_000_000);

    public static final ModConfigSpec.IntValue HAPPINESS_TICKS_PER_POINT_FLYING = BUILDER
            .comment("Ticks volando con el jetpack para perder un punto de felicidad (7200 = 6 minutos).")
            .defineInRange("ticksPerPointFlying", 7200, 20, 10_000_000);

    public static final ModConfigSpec.IntValue HAPPINESS_SING_THRESHOLD = BUILDER
            .comment("Con esta felicidad o menos, el totopo quiere cantar (y sigue queriendo hasta llegar a 8).")
            .defineInRange("singThreshold", 2, 0, 7);

    public static final ModConfigSpec.DoubleValue HAPPINESS_SAD_WALK_MULTIPLIER = BUILDER
            .comment("Multiplicador de maxFatigue con felicidad 0 (aguanta menos caminando).")
            .defineInRange("sadWalkMultiplier", 0.6, 0.05, 10.0);

    public static final ModConfigSpec.DoubleValue HAPPINESS_HAPPY_WALK_MULTIPLIER = BUILDER
            .comment("Multiplicador de maxFatigue con felicidad 8 (aguanta más caminando).",
                    "Entre medias se interpola: con felicidad 4 y los valores por defecto, x1.05.")
            .defineInRange("happyWalkMultiplier", 1.5, 0.05, 10.0);

    static {
        BUILDER.pop();
        BUILDER.comment("Totopo mic: un totopo domesticado triste va a cantar al micrófono; los demás totopos cercanos",
                "bailan en corro alrededor. Al que canta y a los que bailan les sube la felicidad; la canción",
                "termina cuando todos la tienen al máximo.").push("mic");
    }

    public static final ModConfigSpec.DoubleValue MIC_SEARCH_RADIUS = BUILDER
            .comment("Distancia máxima (bloques) a la que un totopo que quiere cantar busca un micrófono libre.")
            .defineInRange("searchRadius", 32.0, 2.0, 128.0);

    public static final ModConfigSpec.DoubleValue MIC_CALL_RADIUS = BUILDER
            .comment("Distancia máxima (bloques) desde el micrófono a la que la canción llama a los totopos a bailar.")
            .defineInRange("callRadius", 32.0, 2.0, 128.0);

    public static final ModConfigSpec.DoubleValue MIC_DANCE_RADIUS = BUILDER
            .comment("Distancia (bloques) del que canta al corro de los que bailan. Si no caben, se forma otro",
                    "anillo 1,7 bloques más afuera.")
            .defineInRange("danceRadius", 2.0, 1.0, 16.0);

    public static final ModConfigSpec.IntValue MIC_HAPPINESS_INTERVAL = BUILDER
            .comment("Cada cuántos ticks cantando o bailando sube un punto la felicidad (600 = 30 segundos;",
                    "de 0 a 8 son 4 minutos, y la canción dura 4,5).")
            .defineInRange("happinessIntervalTicks", 600, 1, 72000);

    static {
        BUILDER.pop();
        BUILDER.comment("Jetpack (de Create Jetpack) que el totopo lleva en la ranura del pecho.",
                "Con aire en el tanque vuela; sin aire vuelve a caminar.").push("jetpack");
    }

    public static final ModConfigSpec.IntValue JETPACK_AIR_PER_SECOND = BUILDER
            .comment("Aire del tanque que gasta el totopo por cada segundo en el aire.",
                    "Un jetpack lleno sin encantar tiene 900 de aire (15 minutos de vuelo con 1).")
            .defineInRange("airPerSecond", 1, 0, 900);

    public static final ModConfigSpec.IntValue JETPACK_TAKEOFF_SOUND_COOLDOWN = BUILDER
            .comment("Ticks mínimos entre dos sonidos de despegue, para que los saltitos no lo repitan",
                    "(el sonido dura ~2 s = 40 ticks).")
            .defineInRange("takeoffSoundCooldown", 40, 0, 1200);

    static {
        BUILDER.pop();
        BUILDER.comment("Montar al totopo (clic derecho con la mano vacía). En el suelo camina y se cansa;",
                "con jetpack con aire, salto = subir volando y la tecla de bajar (X por defecto) = bajar.").push("riding");
    }

    public static final ModConfigSpec.DoubleValue RIDDEN_WALK_SPEED = BUILDER
            .comment("Multiplicador de la velocidad al caminar montado (sobre su velocidad normal).")
            .defineInRange("walkSpeedMultiplier", 1.0, 0.1, 10.0);

    public static final ModConfigSpec.DoubleValue RIDDEN_FLY_ACCELERATION = BUILDER
            .comment("Aceleración horizontal volando montado (bloques/tick²). Velocidad máxima ≈ valor / 0.09.")
            .defineInRange("flyAcceleration", 0.05, 0.001, 1.0);

    public static final ModConfigSpec.DoubleValue RIDDEN_FLY_VERTICAL_SPEED = BUILDER
            .comment("Velocidad al subir o bajar volando montado (bloques/tick).")
            .defineInRange("flyVerticalSpeed", 0.4, 0.05, 2.0);

    static {
        BUILDER.pop();
        BUILDER.comment("Totopo domesticado (con un diamante) en modo seguir: va detrás de su dueño.",
                "Si se queda a más de 12 bloques, se teletransporta junto a él.").push("follow");
    }

    public static final ModConfigSpec.DoubleValue FOLLOW_START_DISTANCE = BUILDER
            .comment("Distancia (bloques) al dueño a partir de la cual el totopo empieza a seguirlo.")
            .defineInRange("startDistance", 6.0, 2.0, 11.0);

    public static final ModConfigSpec.DoubleValue FOLLOW_STOP_DISTANCE = BUILDER
            .comment("Distancia (bloques) al dueño a la que el totopo deja de acercarse.")
            .defineInRange("stopDistance", 3.0, 1.0, 10.0);

    public static final ModConfigSpec.DoubleValue FOLLOW_SPEED = BUILDER
            .comment("Multiplicador de velocidad al seguir al dueño (caminando o volando).")
            .defineInRange("speedMultiplier", 1.2, 0.1, 5.0);

    static {
        BUILDER.pop();
        BUILDER.comment("Placaje astral: el totopo carga quieto en su sitio y luego se desliza contra el enemigo.",
                "Ataca a monstruos que persiguen a alguien y a quien le pegue (nunca a jugadores);",
                "domesticado, defiende a su dueño y ataca a lo que su dueño ataque.").push("astralTackle");
    }

    public static final ModConfigSpec.DoubleValue TACKLE_START_DISTANCE = BUILDER
            .comment("Distancia (bloques) al enemigo a la que deja de acercarse y empieza a cargar.")
            .defineInRange("startDistance", 7.0, 1.0, 32.0);

    public static final ModConfigSpec.DoubleValue TACKLE_APPROACH_SPEED = BUILDER
            .comment("Multiplicador de velocidad al acercarse al enemigo (caminando o volando).")
            .defineInRange("approachSpeed", 1.2, 0.1, 5.0);

    public static final ModConfigSpec.IntValue TACKLE_WIND_UP_TICKS = BUILDER
            .comment("Ticks que carga quieto antes de deslizarse (el sonido de carga dura ~24 ticks).")
            .defineInRange("windUpTicks", 24, 1, 200);

    public static final ModConfigSpec.DoubleValue TACKLE_DASH_SPEED = BUILDER
            .comment("Velocidad del deslizamiento (bloques/tick).")
            .defineInRange("dashSpeed", 1.1, 0.1, 4.0);

    public static final ModConfigSpec.IntValue TACKLE_MAX_DASH_TICKS = BUILDER
            .comment("Ticks máximos de deslizamiento; si no lo alcanza en ese tiempo, falla.")
            .defineInRange("maxDashTicks", 12, 1, 100);

    public static final ModConfigSpec.DoubleValue TACKLE_DAMAGE = BUILDER
            .comment("Daño del placaje (2 = un corazón).")
            .defineInRange("damage", 6.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue TACKLE_KNOCKBACK = BUILDER
            .comment("Fuerza del empujón al enemigo (0 = sin empujón).")
            .defineInRange("knockback", 0.8, 0.0, 5.0);

    public static final ModConfigSpec.IntValue TACKLE_RECOVER_TICKS = BUILDER
            .comment("Ticks que se queda quieto tras el placaje antes de volver a atacar.")
            .defineInRange("recoverTicks", 30, 0, 1200);

    static {
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();
}
