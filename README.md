# 🦕 Totopos Fun World

Mod de Minecraft que añade a los **totopos**: triceratops tiernos, con la **boca chueca**, que a veces usan **sombrero**.

Los totopos están conectados con el **plano astral**, tienen **energía astral** (siempre positiva) y son **cirujanos astrales**. Pueden caminar, pero caminar los cansa, así que prefieren moverse con su **jetpack**.

En el juego podrás **encontrarlos, domesticarlos, ponerles nombre, montarlos y volar con ellos**.

![Los seis totopos](src/main/resources/totopos/pixelart/totopos_spritesheet.png)

> ⚠️ **En desarrollo.** Por ahora el mod es solo el esqueleto: todavía no tiene entidades, items ni registros. Más abajo están el diseño y la hoja de ruta.

---

## Características (planeadas)

### El totopo
- Mob **pasivo y amistoso**: nunca ataca al jugador.
- **6 variantes**: `clasico`, `palomitas`, `vaquero`, `capitan`, `verde` y `mexicano`. Algunas llevan sombrero.
- Su rasgo característico: la **boca chueca**.

### Caminar vs. jetpack
- Caminar gasta **estamina**. Cuando el totopo se cansa, camina más lento o se para a descansar.
- Volar con el **jetpack** no lo cansa (o casi nada), así que lo prefiere para los trayectos largos. Al volar suelta partículas y suena el jetpack.

### Salvajes y domesticados
- Los totopos **salvajes** aparecen solos en el mundo (los biomas aún están por decidir).
- Se **domestican y se nombran** con una **etiqueta de nombre (Name Tag)**.
- Un totopo domesticado **sigue a su dueño**, puede **sentarse** y **no desaparece** con el tiempo.

### Montar y volar
- Haz **clic derecho con la mano vacía** sobre tu totopo para montarlo.
- Vuela con **WASD** para la dirección, **salto** para subir y una **tecla configurable** para bajar.
- Mientras vuelas con él no recibes **daño por caída**.

### Energía astral *(ideas a futuro)*
- Curar o dar efectos positivos a los jugadores cercanos, partículas astrales e interacciones especiales.

---

## Requisitos

| Componente | Versión |
|---|---|
| Minecraft | 1.21 |
| NeoForge | 21.0.167 |
| Java | 21 |
| Mappings | Parchment 2024.11.10 |

El proyecto se generó a partir del MDK oficial de NeoForge (ModDevGradle `net.neoforged.moddev` 2.0.148) e incluye el Gradle wrapper.

## Compilar y ejecutar

```bash
./gradlew build            # compila y genera el .jar en build/libs/
./gradlew runClient        # abre el cliente de desarrollo
./gradlew runServer        # arranca un servidor dedicado
./gradlew runData          # data generators (modelos, lang, loot tables, tags...)
./gradlew runGameTestServer
```

Si el IDE (IntelliJ IDEA o Eclipse) pierde dependencias, ejecuta `./gradlew --refresh-dependencies`. `./gradlew clean` borra lo compilado sin tocar tu código.

## Estructura del proyecto

- `mod_id`: `totopos` · nombre: **Totopos Fun World** · paquete base: `com.totopos.funworld`
- Clase principal: `TotoposMod` (constante `MODID`). Configuración: `Config`.
- Si cambias el `mod_id`, cámbialo también en `gradle.properties`, en `TotoposMod.MODID` y en el nombre de la carpeta `src/main/resources/assets/<mod_id>/`.

### Arte
- Las referencias y el pixel art están en `src/main/resources/totopos/` (todavía no son assets del juego):
  - fotos e imágenes de referencia (`*.jpg`, `*.webp`);
  - `pixelart/`: 6 variantes × 3 vistas (`frente`, `lado`, `atras`), cada una como `.ase` (la fuente con capas, editada en **LibreSprite**) y como `.png` exportado, más `totopos_spritesheet`.
- Estos PNG son conceptos. La textura real de la entidad tiene que ser un **UV map** que encaje con el modelo 3D. Va en `assets/totopos/textures/entity/totopo/<variante>.png`.
- Los modelos de entidad se hacen en Java (`EntityModel` / `LayerDefinition`). Se pueden diseñar en **Blockbench** y exportar como "Modded Entity".
- Las traducciones van en `assets/totopos/lang/`: `es_mx.json` y `en_us.json`, siempre al día las dos.

## Convenciones

- Todo se registra con `DeferredRegister`.
- El código de cliente (renderers, modelos, keybinds) va aparte, solo en `Dist.CLIENT`.
- El estado persistente se guarda en NBT (`addAdditionalSaveData` / `readAdditionalSaveData`). Lo que el cliente necesita ver se sincroniza con `SynchedEntityData`.
- Los valores ajustables (velocidad de vuelo, estamina, tasa de spawn) van en `Config` (`ModConfigSpec`).
- Mejor usar data generators que escribir JSON a mano.
- El código y los registros se nombran en inglés (`totopo`, `jetpack`, `stamina`). Los comentarios y la documentación pueden ir en español.

## Hoja de ruta

- [x] 1. Renombrar el MDK → `totopos`
- [ ] 2. Entidad `Totopo` básica que camina, con modelo, textura y huevo de spawn
- [ ] 3. Variantes (6) y sombreros
- [ ] 4. Vuelo con jetpack + sistema de cansancio
- [ ] 5. Domesticación y nombre con Name Tag; seguir al dueño, sentarse
- [ ] 6. Montar y controlar el vuelo
- [ ] 7. Spawn natural de totopos salvajes
- [ ] 8. Energía astral (efectos y partículas)

---

## Licencia de los mappings

El MDK usa por defecto los nombres oficiales de Mojang para los métodos y campos de Minecraft, y esos nombres tienen su propia licencia. Puedes consultarla en el propio archivo de mappings o en la copia de referencia: <https://github.com/NeoForged/NeoForm/blob/main/Mojang.md>

## Recursos

- Documentación de NeoForge: <https://docs.neoforged.net/>
- Discord de NeoForged: <https://discord.neoforged.net/>
