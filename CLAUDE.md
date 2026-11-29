# CLAUDE.md — Totopos Fun World (mod de Minecraft)

## Qué es este proyecto

Mod de Minecraft que añade a los **totopos**: triceratops tiernos, con la **boca chueca**, que a veces usan **sombrero**. Están conectados con el **plano astral**, tienen **energía astral** (siempre positiva) y son **cirujanos astrales**. Para moverse prefieren su **jetpack**: pueden caminar, pero caminar los cansa.

El objetivo del mod es que el jugador pueda encontrarlos, domesticarlos, nombrarlos, montarlos y volar con ellos.

## Stack técnico

- **Minecraft 1.21.1** + **NeoForge 21.1.268** (plugin `net.neoforged.moddev` 2.0.148, ModDevGradle).
- Dependencias obligatorias: **Create 6.0.11** (compilamos contra `BacktankUtil`) y **Create Jetpack 5.2.1** (solo en ejecución, desde el maven de Modrinth; necesita Kotlin for Forge y trae flightlib dentro). Versiones en `gradle.properties`, repos en `build.gradle`, dependencias del jugador en `neoforge.mods.toml`.
- **Java 21**, Gradle wrapper incluido.
- Mappings: **Parchment** 2024.11.17 para 1.21.1 (nombres de parámetros legibles).
- Generado desde el MDK oficial de NeoForge; aún conserva los nombres de ejemplo (ver "Estado actual").

### Comandos

```bash
./gradlew build            # compila y genera el .jar en build/libs/
./gradlew runClient        # lanza el cliente de desarrollo
./gradlew runServer        # lanza un servidor dedicado
./gradlew runData          # data generators (modelos, lang, loot tables, tags...)
./gradlew runGameTestServer
./gradlew --refresh-dependencies   # si el IDE pierde dependencias
```

## Estado actual

- `mod_id=totopos` · `mod_name=Totopos Fun World` · paquete base `com.totopos.funworld`.
- Clase principal: `TotoposMod` (constante `MODID`); configuración en `Config` (aún sin valores).
- Si se cambia el `mod_id`, hay que cambiarlo a la vez en `gradle.properties`, `TotoposMod.MODID` y la carpeta `src/main/resources/assets/<mod_id>/`.
- Entidad `Totopo` (`entity/`): pasiva, camina, textura `clasico`.
- Fatiga (Hito 3) en `Totopo.tickFatigue`: sube 1/tick caminando; al máximo se cansa (`RestWhenTiredGoal` bloquea MOVE) y suena `entity.totopo.exhaust`; vuelve a moverse al llegar a 0. Valores en `Config` (sección `fatigue`). Pasos por intervalos: `tickStepSound` (cada `stepSoundInterval` ticks caminando; `playStepSound` vanilla anulado) → `entity.totopo.step` (7 variantes en `assets/totopos/sounds/totopo/`).
- Felicidad (Hito 13, primera parte) en `Totopo.tickHappiness`: entero 0-8 (`MAX_HAPPINESS`, empieza en 8, interno, solo servidor). Solo baja en domesticados: los salvajes viven felices para siempre (si no está domesticado, `tickHappiness` la deja en 8). Como el hambre: acumula desgaste `1/ticksPerPoint` por tick según `Activity` (WALKING 4800, FLYING 7200, IDLE 12000 ticks por punto; `double` con margen) y pierde un punto al llegar a 1. `getMaxFatigue()` = `maxFatigue` × interpolación de `sadWalkMultiplier` (0) a `happyWalkMultiplier` (8): feliz aguanta más caminando. `wantsToSing` se activa con felicidad ≤ `singThreshold` (2) y solo se apaga al volver a 8; `addHappiness` es para el canto/danza del totopo mic (aún sin implementar). NBT `Happiness`/`HappinessExhaustion`/`WantsToSing` (sin `Happiness` en el NBT → 8). Valores en `Config` (sección `happiness`). Modelo del micrófono: `totopos/modelos/totopo_mic.bbmodel` (Java Block, textura 32×32 embebida `totopos:block/totopo_mic`, ~19,5 px de alto, cabeza a ~17 px = boca del totopo, inclinado hacia el norte).
- Totopo mic (Hito 13): bloque `block/TotopoMicBlock` (`FACING` hacia quien lo coloca = hacia donde se inclina el micrófono; forma de 20 px de alto; receta barrotes+amatista+3 hierro) + `TotopoMicBlockEntity`. Modelo/textura GENERADOS desde `totopo_mic.bbmodel` con `python3 tools/bbmodel_to_block_json.py`. Servidor: `LOADED` (micrófonos cargados por mundo, para buscarlos), `reserve`/`release`/`startSong`/`stopSong`, corro `joinDance`/`danceSpot(slot)` (anillos a `mic.danceRadius` + 1,7·k, totopos a 1,7 entre sí, sin nadie ±60° hacia el micrófono), cada `happinessIntervalTicks` +1 al que canta y a los que bailan (`giveHappiness`), para cuando todos llegan a 8; si la canción termina antes, `songId++` y vuelve a empezar. El estado de la canción no se guarda en disco. Cliente: solo recibe `Playing`/`SongId`; al ver un `songId` nuevo llama a `songStartedHook` (= `client/sound/TotopoSongSound.start`, sonido `music.cover_vuelvo`, RECORDS, stream, mono, attenuation 48, calla la música de fondo) y cuenta sus propios ticks (`getClientSongSeconds`), que es el reloj del baile. IA (prioridad 4, `FollowOwner` pasó a 5 y los paseos a 6): `SingAtMicGoal` (domesticado con `wantsToSing`, micrófono libre a ≤ `mic.searchRadius`; si ya suena uno cerca, prefiere bailar) y `DanceAtMicGoal` (cualquier totopo a ≤ `mic.callRadius` de un micrófono que suena). Estado sincronizado `DATA_MIC_POS`/`DATA_MIC_ROLE` (`MicRole` NONE/SINGING/DANCING). Baile: `song/Stomp` con `song/CoverVuelvo.KICKS` (GENERADO por `python3 tools/song_kicks.py`: HPSS + picos de 40-130 Hz, +25 ms de ataque; bombo del 58,7 s al 261 s): golpe par = pata derecha, impar = izquierda, la pata sube antes y cae en el golpe; `TotopoModel.animateMic` (el que canta solo cabecea). Pruebas del micrófono en batches propios (la llamada de 32 bloques alcanza a las pruebas vecinas).
- Jetpack (Hito 5, opción "Create obligatorio"): el totopo lleva un jetpack de **Create Jetpack** en la ranura CHEST (clic derecho con él; las tijeras quitan primero el sombrero y luego el jetpack). Se reconocen por la etiqueta `totopos:totopo_jetpacks` (`ModTags`), no por sus clases. `Totopo.tickJetpack`: con aire (`BacktankUtil`) cambia `navigation`/`moveControl` a `FlyingPathNavigation`/`FlyingMoveControl` (se posa solo cuando no tiene destino), gasta `jetpack.airPerSecond` cada segundo en el aire y sin aire vuelve a caminar. Con jetpack activo no se queda a descansar y no recibe daño por caída. Partículas `AirParticleData` de Create en las toberas. Al despegar (pasa de suelo a aire con el jetpack activo, `tickTakeoff`) suena `entity.totopo.jetpack_takeoff` (`sounds/totopo/jetpack_takeoff.ogg`, de `totopos/sounds/totopo_jetpak_start.mp3` sin el silencio inicial), con espera `jetpack.takeoffSoundCooldown`. `client/renderer/TotopoJetpackLayer` dibuja el modelo de objeto del jetpack acostado sobre el lomo.
- Domesticación (Hito 6): `Totopo` extiende `TamableAnimal`. Diamante sobre uno salvaje → `tameBy` (dueño, corazones, empieza autónomo; respeta `EventHooks.onAnimalTame`). Modo seguir = `DATA_FOLLOWING` (sincronizado, NBT `Following`): dueño con mano vacía, shift + clic = seguir; clic = autónomo si seguía, o montar si ya era autónomo. `FollowOwnerWhenFollowingGoal` (prioridad 4) copia `FollowOwnerGoal` pero pide `getNavigation()` en cada tick (la vanilla guarda la del constructor y el jetpack la cambia); `canFlyToOwner` = jetpack activo. Valores en `Config` (sección `follow`). Solo el dueño cambia el equipo de un totopo domesticado (`isOwner` compara UUID, sirve con jugadores de prueba). Mensajes en la barra de acción (`entity.totopos.totopo.tamed/following/autonomous`).
- Montura (`Totopo`, sección "montura"): clic derecho con la mano vacía (sin agacharse) sobre tu totopo en modo autónomo lo monta (solo el dueño); `getControllingPassenger` devuelve al jugador. Asiento en `ModEntities` (`passengerAttachments(0, 1.2, 0.3)`, +z = cabeza). El cliente del jinete simula el movimiento (`tickRidden`/`getRiddenInput`/`travel`) y el servidor solo recibe la posición, así que las teclas se leen en cliente sin paquetes: `entity/RiderControls` (interfaz común) ← `client/TotopoKeyMappings` (salto = subir, `key.totopos.descend` = X = bajar). `tickRiddenFlight`: con jetpack activo el salto despega y vuela (flota sin teclas) hasta tocar suelo; sin jetpack es salto normal. Cansado en el suelo no avanza; `isWalking` mide por posición (montado, la velocidad en el servidor es 0). En servidor, montado con jetpack activo, `getDefaultGravity` = 0 para que vanilla no eche al jugador por "vehículo flotando". Valores en `Config` (sección `riding`).
- Sonidos nuevos: pisadas `step1-15` (8-12 de `totopo_move_2.mp3`, 13-15 de `totopo_move_3.mp3`). `entity.totopo.jetpack_loop`: `client/sound/TotopoJetpackLoopSound` (tickable, sigue al totopo) arranca cuando `getJetpackAirTicks()` (contador de cliente) llega a `START_AIR_TICKS` = fin del despegue − fundido; fundido de entrada/salida de igual potencia, y el `.ogg` tiene el final cruzado con el principio (0,5 s qsin) para que el bucle no tenga costura. `entity.totopo.arefy_love` (2 variantes): `tickArefyLove` en servidor cuando el jugador más cercano y el totopo se miran (`isFacingEachOther`: totopo mira ±25°, está delante del jugador ±35°), con espera `arefyLove.cooldown`.
- Placaje astral (Hito 7): `entity/AstralTackleGoal` (prioridad 2, MOVE+LOOK) ataca a `getTarget()` en fases APPROACH (se acerca hasta `astralTackle.startDistance` y verlo) → WIND_UP (quieto `windUpTicks`, flotando si vuela; suena `entity.totopo.charge`) → DASH (velocidad `dashSpeed` hacia el objetivo, siguiéndolo, hasta `maxDashTicks` o chocar con pared; suena `entity.totopo.attack`; al tocarlo `Totopo.tackleHit`: daño `damage` + empujón) → RECOVER (`recoverTicks`) → repite. "Quieto" = `navigation.stop()` + `moveControl.setWantedPosition(posición actual, 0)` (con `FlyingMoveControl` eso además quita la gravedad). Objetivos (`targetSelector`): `OwnerHurtByTargetGoal`, `OwnerHurtTargetGoal`, `HurtByTargetGoal` (ignora jugadores) y enemigos activos (`Enemy` con `getTarget() != null`). `isValidTackleTarget` excluye jugadores, totopos, creepers (y totopos verdes), ghasts, soportes de armadura, al dueño y sus mascotas; `setTarget` lo aplica a toda la IA. `PanicGoal` bajó a prioridad 3. Montado se borra el objetivo. Sonidos: `charge.ogg` (de `totopo_charge.mp3` sin 0,55 s de silencio, +6 dB, ~1,2 s = `windUpTicks` 24) y `attack.ogg` (de `totopo_attack.mp3`, 0,19-1,25 s).
- Entidad `GreenTotopo` (`green_totopo`): mismo modelo con textura `verde`, pero hostil: extiende `Creeper` (persigue, se hincha y explota cerca del jugador). Categoría MONSTER, aparece en la oscuridad en los mismos biomas con pasto.
- Sombreros como equipo (`item/TotopoHat`, `HatItem`): van en la ranura HEAD del totopo; clic derecho para ponerlo, tijeras (`c:tools/shear`) para quitarlo. `client/renderer/TotopoHatLayer` copia la pose de la cabeza al modelo del sombrero.
- Modelos fuente en `src/main/resources/totopos/modelos/*.bbmodel` (Blockbench, Modded Entity). `client/model/TotopoMeshes.java` es GENERADO: tras editar un modelo, ejecutar `python3 tools/bbmodel_to_java.py`.
- Spawn natural: `data/totopos/neoforge/biome_modifier/add_totopo_spawns.json` + tag `data/totopos/tags/worldgen/biome/spawns_totopo.json` (llanuras, praderas, sabanas, bosque de flores); requiere bloque de pasto (`Animal::checkAnimalSpawnRules`).
- Pestaña creativa "Totopos" con huevo generador y sombreros. Pruebas: `./gradlew runGameTestServer` (`gametest/TotopoGameTests`). Ojo: en la plantilla `platform` la piedra queda en y = 1 relativa (el marco la sube una casilla); para pruebas donde la entidad se desplaza, aparecerla en y = 2 (en y = 1 está dentro de la piedra).
- Arte de referencia y pixel art en `src/main/resources/totopos/` (no forma parte de los assets del juego todavía):
  - Fotos/imágenes de referencia (`*.jpg`, `*.webp`).
  - `pixelart/`: 6 variantes × 3 vistas (`frente`, `lado`, `atras`) en `.ase` (fuente con capas, LibreSprite) y `.png` exportado, más `totopos_spritesheet`.
  - Variantes: **clasico, palomitas, vaquero, capitan, verde, mexicano**.
  - Estos PNG son conceptos/sprites; la textura real de la entidad debe ser un UV map que corresponda al modelo 3D (ver "Arte").

## Diseño del juego

### Entidad `Totopo`

- Mob pasivo y amistoso; nunca hostil hacia el jugador.
- Los sombreros (vaquero, capitán, mexicano, palomitas) son equipo, no variantes de cuerpo.
- **Excepción:** el totopo **verde** es una entidad aparte (`GreenTotopo`) con comportamiento de creeper: explota si el jugador se acerca (decisión de diseño de la autora).
- **Boca chueca** como rasgo visual fijo del modelo.

### Movimiento: caminar vs. jetpack

- Puede **caminar** y **volar con jetpack**.
- **Cansancio:** caminar consume una barra de energía/estamina; al estar cansado camina más lento o se detiene a descansar. Por eso la IA **prefiere volar**.
- Volar con jetpack no cansa (o cansa mucho menos). Partículas/sonido de jetpack mientras vuela.
- IA sugerida: navegación tipo vuelo (`FlyingPathNavigation`/`FlyingMoveControl`) para desplazamientos largos, caminar solo para trayectos cortos.

### Salvajes y domesticados

- **Salvajes:** aparecen de forma natural en el mundo (spawn configurado con biome modifiers de NeoForge; biomas por decidir).
- **Domesticación:** dándole un **diamante** a un totopo salvaje (antes se pensó en la Name Tag). Al domesticarlo queda ligado al jugador (owner UUID, `TamableAnimal`).
- **Nombre:** se le puede asignar un nombre con la Name Tag, que se muestra sobre la entidad.
- Un totopo domesticado tiene modo seguir (va tras su dueño) y modo autónomo (pasea solo); no desaparece (despawn).

### Montar y volar

- Solo su dueño puede **montar** a un totopo domesticado (clic derecho con la mano vacía, en modo autónomo).
- Con el jugador encima, el totopo **vuela con su jetpack**: el jugador controla dirección con WASD y subir/bajar (p. ej. salto = subir, tecla configurable = bajar). Se necesita sincronizar el input del pasajero con el servidor.
- Montado, el cansancio de caminar aplica igual: en suelo se cansa, volando no.
- Sin daño por caída mientras se vuela con el totopo.

### Energía astral (por desarrollar)

- Temática central: energía astral positiva y cirugía astral. Ideas a futuro: curar/dar efectos positivos al jugador cercano, partículas astrales, interacciones especiales. No implementar mecánicas no pedidas sin confirmarlo.

## Arte y assets

- Modelos de entidad en Java (`EntityModel` / `LayerDefinition`), diseñables con **Blockbench** (exportar como "Modded Entity" para NeoForge/Mojmap).
- Texturas en `assets/<mod_id>/textures/entity/totopo/<variante>.png`.
- El pixel art se edita en **LibreSprite**; los `.ase` son la fuente de verdad, los `.png` son exportaciones.
- Textos traducibles en `assets/<mod_id>/lang/` — mantener `es_mx.json` (o `es_es.json`) y `en_us.json` en paralelo.

## Convenciones de código

- Registrar todo con `DeferredRegister` (entidades, items, sonidos, huevos de spawn, atributos).
- Separar lógica común y de cliente: renderers, modelos y keybinds solo en clases/eventos de cliente (`Dist.CLIENT`).
- Estado de la entidad persistente en `addAdditionalSaveData` / `readAdditionalSaveData`; estado visible en cliente vía `SynchedEntityData`.
- Valores ajustables (velocidad de vuelo, duración de la estamina, tasa de spawn) en `Config` (ModConfigSpec).
- Preferir data generators (`runData`) a JSON escritos a mano cuando sea razonable.
- Nombres de código y registros en inglés (`totopo`, `jetpack`, `stamina`); comentarios y docs pueden ir en español.

## Hoja de ruta sugerida

1. Renombrar MDK → `totopos`.
2. Entidad `Totopo` básica que camina, con modelo, textura y huevo de spawn.
3. Variantes (6) y sombreros.
4. Vuelo con jetpack + sistema de cansancio.
5. Domesticación y nombre con Name Tag; seguir al dueño, sentarse.
6. Montar y controlar el vuelo.
7. Spawn natural de totopos salvajes.
8. Energía astral (efectos y partículas).
