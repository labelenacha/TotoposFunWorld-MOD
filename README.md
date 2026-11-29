# 🦕 Totopos Fun World

Mod de Minecraft que añade a los **totopos**: triceratops tiernos, con la **boca chueca**, que a veces usan **sombrero**.

Los totopos están conectados con el **plano astral**, tienen **energía astral** (siempre positiva) y son **cirujanos astrales**. Pueden caminar, pero caminar los cansa, así que prefieren moverse con su **jetpack**.

En el juego podrás **encontrarlos, domesticarlos, ponerles nombre, montarlos y volar con ellos**.

![Los seis totopos](src/main/resources/totopos/pixelart/totopos_spritesheet.png)

> ⚠️ **En desarrollo.** Ya puedes encontrar totopos en el mundo, domesticarlos con un diamante, ponerles sombreros y jetpack, montarlos, verlos defenderte con su placaje astral y huir del totopo verde. Más abajo están el diseño y los hitos.

---

## Características

### El totopo
- ✅ Mob **pasivo y amistoso**: nunca ataca al jugador. Camina, mira a los jugadores y huye si le pegan.
- ✅ **Sombreros como ropa**: vaquero, charro (mexicano), capitán y cubeta de palomitas. Clic derecho con un sombrero sobre un totopo para ponérselo; clic derecho con **tijeras** para quitárselo. Algunos totopos salvajes ya traen uno puesto.
- ✅ Su rasgo característico: la **boca chueca**.

### El totopo verde 💥
- ✅ Una entidad aparte con el cuerpo del totopo y colores tie-dye, pero con **comportamiento de creeper**: te persigue, se hincha cuando estás cerca y **explota**.
- ✅ Aparece en la oscuridad (de noche o en cuevas) en los mismos biomas con pasto; nunca en pacífico.

### Caminar vs. jetpack
- ✅ Cada totopo tiene un **indicador de fatiga** interno que el jugador no ve. Caminar lo llena. Cuando llega al máximo, el totopo **jadea** y se queda quieto hasta recuperarse del todo.
- ✅ Sus **pasos** suenan al caminar (15 variantes al azar, para que no se repita siempre la misma).
- ✅ Si el totopo está **delante de ti y te mira**, te dice **"arefy love"** (2 variantes; espera unos 20 s antes de repetirlo).
- ✅ **Jetpack de Create Jetpack**: clic derecho con un jetpack (normal o de netherite) sobre un totopo para ponérselo en la espalda; las **tijeras** se lo quitan (primero el sombrero, si lleva). Mientras al tanque le quede **aire a presión** el totopo prefiere **volar**: pasea por el aire, se posa de vez en cuando y suelta aire por las toberas. Cada vez que **despega** suena el arranque del jetpack y, ya en el aire, un **zumbido en bucle** (con fundidos suaves) hasta que aterriza. Volar no lo cansa, gasta 1 de aire por segundo en el aire (configurable) y con el jetpack puesto no se hace daño al caer. Sin aire vuelve a caminar. El tanque se recarga como cualquier tanque de Create (colocándolo y dándole rotación).

### Salvajes y domesticados
- ✅ Los totopos **salvajes** aparecen solos en el mundo, en grupos de 2 a 4, sobre el pasto de llanuras, praderas, sabanas y bosques de flores.
- ✅ Se **domestican dándoles un diamante** (clic derecho con él): salen corazones y queda ligado a ti para siempre.
- ✅ Un totopo domesticado tiene dos modos: **seguir** a su dueño (shift + clic derecho con la mano vacía) o **autónomo** (clic derecho con la mano vacía), en el que anda por su cuenta sin dejar de ser tuyo. Empieza en autónomo. Un aviso en pantalla te dice el modo.
- ✅ En modo seguir va detrás de ti caminando o, si lleva jetpack con aire, **volando**; si se queda a más de 12 bloques, aparece a tu lado. Cansado se para a descansar y luego te alcanza.
- ✅ Solo su dueño le da órdenes, lo monta y le cambia el sombrero o el jetpack.
- ✅ Si alguien te ataca, tu totopo te defiende con un **placaje astral**: carga quieto un segundo (flotando si vuela) y se desliza a toda velocidad contra el enemigo. También ataca a lo que tú ataques y, aunque sea salvaje, a los monstruos que persiguen a alguien y a quien le pegue. Nunca ataca a jugadores ni a creepers.

### Montar y volar
- ✅ Haz **clic derecho con la mano vacía** sobre **tu** totopo en modo autónomo para montarlo (agachado para bajarte). Si estaba en modo seguir, el primer clic lo pasa a autónomo y el segundo lo monta. Los salvajes y los de otros jugadores no se dejan montar.
- ✅ En el suelo camina con **WASD** y se **cansa** igual que solo: agotado no avanza hasta recuperarse.
- ✅ Si lleva **jetpack con aire**, la **barra espaciadora** despega y sube, la tecla **X** baja (se cambia en *Opciones → Controles → Totopos*) y sin tocar nada se queda **flotando**. Al tocar el suelo vuelve a caminar. Sin jetpack, la barra espaciadora es un salto normal.
- ✅ Con el jetpack puesto no hay **daño por caída**. Funciona también en servidores sin `allow-flight`.

### Energía astral
- **Sanación astral**: cada totopo guarda hasta **4 sanaciones**, cada una cura **1 corazón** al jugador, y la reserva se recarga cada **10 minutos**.
- **El mundo astral**: una dimensión nueva, a la que se entra por un **portal**, donde los totopos viven felices en el plano astral.
- Más ideas a futuro: efectos positivos para los jugadores cercanos, partículas astrales e interacciones especiales.

---

## Requisitos

| Componente | Versión |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 |
| Java | 21 |
| Mappings | Parchment 2024.11.17 |
| [Create](https://modrinth.com/mod/create) | 6.0.11 (obligatorio) |
| [Create Jetpack](https://modrinth.com/mod/create-jetpack) | 5.2.1 (obligatorio; necesita [Kotlin for Forge](https://modrinth.com/mod/kotlin-for-forge)) |

Para jugar hay que instalar también Create, Create Jetpack y Kotlin for Forge. En desarrollo Gradle los descarga solo.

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
- Estos PNG son conceptos. Las texturas reales son **UV maps** del modelo 3D y están en `assets/totopos/textures/entity/totopo/` (`clasico.png`, `verde.png` y `hat/<sombrero>.png`).
- Los modelos 3D están en `src/main/resources/totopos/modelos/*.bbmodel` (Blockbench, formato "Modded Entity"): `totopo` y un modelo por sombrero.
- El código Java de los modelos (`client/model/TotopoMeshes.java`) se **genera** a partir de esos archivos: después de editar un modelo en Blockbench, ejecuta `python3 tools/bbmodel_to_java.py`.
- Las traducciones van en `assets/totopos/lang/`: `es_mx.json` y `en_us.json`, siempre al día las dos.

## Convenciones

- Todo se registra con `DeferredRegister`.
- El código de cliente (renderers, modelos, keybinds) va aparte, solo en `Dist.CLIENT`.
- El estado persistente se guarda en NBT (`addAdditionalSaveData` / `readAdditionalSaveData`). Lo que el cliente necesita ver se sincroniza con `SynchedEntityData`.
- Los valores ajustables (velocidad de vuelo, estamina, tasa de spawn) van en `Config` (`ModConfigSpec`).
- Mejor usar data generators que escribir JSON a mano.
- El código y los registros se nombran en inglés (`totopo`, `jetpack`, `stamina`). Los comentarios y la documentación pueden ir en español.

## Hitos de desarrollo

Marca cada hito con `[x]` cuando esté conseguido.

- [x] **Hito 1 — Modelo 3D en Blockbench**
  - [x] Modelar el totopo en Blockbench a partir del pixel art (`frente`, `lado`, `atras`): joroba escalonada, gola redondeada, cara alargada y boca chueca.
  - [x] Hacer la textura como UV map del modelo (`clasico` y `verde`).
  - [x] Modelar los 4 sombreros (vaquero, mexicano, capitán, palomitas) como modelos aparte, con su textura.
  - [x] Pasar los modelos a Java para NeoForge/Mojmap (`tools/bbmodel_to_java.py`).
- [x] **Hito 2 — El totopo en el mundo, partiendo de un mob existente**
  - [x] Entidad `Totopo` basada en los animales vanilla (`Animal`, como la vaca): atributos, IA, renderer con animación y huevo de spawn.
  - [x] Aparece de forma natural en biomas con pasto (llanuras, praderas, sabanas, bosque de flores).
  - [x] Pestaña "Totopos" en el inventario creativo con el huevo generador y los sombreros.
  - [x] Sombreros que se ponen y se quitan como ropa (ranura de cabeza, como el casco de Steve).
  - [x] Totopo verde como entidad aparte con comportamiento de creeper (explota si te acercas), con su propio huevo.
  - [x] Pruebas automáticas (`./gradlew runGameTestServer`).
- [x] **Hito 3 — Fatiga interna (sin jetpack)**
  - [x] El totopo se mueve **caminando**; el jetpack todavía no se usa.
  - [x] Cada totopo tiene su **propio indicador de fatiga**, interno. El jugador no lo ve: no hay barra ni HUD.
  - [x] La fatiga sube mientras camina. Al llegar al **máximo**, el totopo se cansa y **se queda quieto** (ni siquiera huye).
  - [x] Descansando, la fatiga baja. Solo cuando se ha **recuperado del todo** vuelve a moverse.
  - [x] Se guarda al salir del mundo y se ajusta en `config/totopos-common.toml` (`maxFatigue`, `restRecoveryPerTick`, `idleRecoveryPerTick`).
- [x] **Hito 4 — Sonidos de fatiga y movimiento**
  - [x] `totopo_foot_movement.mp3` cortado en 7 pisadas (`assets/totopos/sounds/totopo/step1-7.ogg`): mientras camina suena una al azar cada 15 ticks (¾ s), ajustable con `stepSoundInterval`.
  - [x] `totopo_exhaust.mp3` → `exhaust.ogg`: suena cuando se cansa.
  - [x] Convertidos a `.ogg` mono, registrados como `SoundEvent` (`ModSounds` + `sounds.json`) y con subtítulos.
- [x] **Hito 5 — Jetpack (con Create y Create Jetpack)**
  - [x] Decisión: usar **Create** + **[Create Jetpack](https://modrinth.com/mod/create-jetpack)** como dependencias obligatorias (frente a Create Stuff 'N Additions, que no tiene código abierto).
  - [x] Proyecto actualizado a **Minecraft 1.21.1 / NeoForge 21.1.268** (Create 6 no existe para 1.21) y dependencias descargadas por Gradle.
  - [x] El jetpack se pone en la **ranura del pecho** (clic derecho) y se quita agachado con la mano vacía (primero el sombrero); se dibuja acostado sobre el lomo.
  - [x] Con **aire** en el tanque el totopo **prefiere volar** (navegación de vuelo, se posa de vez en cuando); gasta aire en el aire (`airPerSecond`) y sin aire vuelve a caminar. Volar no cansa y con jetpack no hay daño por caída.
  - [x] Partículas de aire de Create en las toberas.
  - [x] Sonido de despegue: `totopo_jetpak_start.mp3` → `jetpack_takeoff.ogg` (sin el silencio inicial), con espera para no repetirse (`takeoffSoundCooldown`).
  - [x] Pruebas automáticas del jetpack (18 pruebas en total).
- [x] **Hito 6 — Domesticación con diamante y modo seguir**
  - [x] Clic derecho con un **diamante** sobre un totopo salvaje lo **domestica** y queda ligado a ese jugador (su dueño).
  - [x] Ya domesticado, **shift + clic derecho** activa el **modo seguir** (*follow*): el totopo va detrás de su dueño (volando si tiene jetpack con aire; se teletransporta si se queda lejos). Distancias y velocidad en `config/totopos-common.toml` (sección `follow`).
  - [x] Otro **clic derecho** lo pasa al **modo autónomo**: deja de seguirlo y anda por su cuenta, pero **sigue domesticado**.
  - [x] Para no chocar con los controles anteriores: solo el dueño monta al totopo (clic derecho en modo autónomo) y el sombrero y el jetpack se quitan con **tijeras**.
  - [x] Se guarda al salir del mundo. Pruebas automáticas (29 en total).
- [x] **Hito 7 — Placaje astral**
  - [x] Nuevo ataque de los totopos contra los enemigos: el **placaje astral**.
  - [x] Si alguien **ataca a su dueño**, el totopo lo defiende embistiendo al atacante con un placaje astral.
- [ ] **Hito 8 — Sanación astral**
  - [ ] Cada totopo tiene una reserva de **4 sanaciones astrales**.
  - [ ] Cada sanación **cura 1 corazón** del jugador.
  - [ ] La reserva se **recarga cada 10 minutos**.
- [ ] **Hito 9 — El mundo astral**
  - [ ] Nueva **dimensión**: el mundo de los totopos, donde viven felices en el plano astral.
  - [ ] Se llega a ella por un **portal**.
- [ ] **Hito 10 — Totopos de los aldeanos**
  - [ ] Los **aldeanos** también pueden **domesticar totopos**: toman diamantes y se los dan a un totopo salvaje.
  - [ ] Los aldeanos tienen cierta **probabilidad de aparecer ya con un totopo domesticado**.
  - [ ] Por eso en las **aldeas** se pueden encontrar totopos ya domesticados por aldeanos.
- [ ] **Hito 11 — Bayas totopiales**
  - [ ] Las **bayas totopiales** sustituyen al diamante para domesticar totopos (también para los aldeanos del Hito 10).
  - [ ] Las bayas salen de **arbustos totopiales**.
  - [ ] Los arbustos totopiales crecen de forma natural en ciertos biomas (por decidir).
- [ ] **Hito 12 — La frase del tesoro**
  - [ ] De vez en cuando, con cierta probabilidad, el totopo dice una frase: *"Arefy, tienes que saber que el tesoro está en…"*.
  - [ ] Justo después de decirla, **despega con el jetpack**.
  - [ ] Pendiente: **grabar el audio** de la frase.
- [x] **Hito 13 — El totopo mic**
  - [x] **Felicidad:** cada totopo tiene un **contador interno de felicidad** de **0 a 8** (como la fatiga, el jugador no lo ve). Se guarda al salir del mundo.
  - [x] Solo los **domesticados** pierden felicidad: los **salvajes viven felices para siempre**, porque son salvajes.
  - [x] La felicidad **baja poco a poco**, a un ritmo parecido al **hambre del jugador**: igual que el jugador acumula agotamiento al moverse y pierde un punto de hambre cada cierto tiempo, el totopo va perdiendo puntos de felicidad (más rápido cuanto más se mueve). El ritmo se ajusta en `config/totopos-common.toml`.
  - [x] Con la felicidad **alta**, el totopo puede **caminar durante más tiempo** antes de cansarse (la felicidad alarga el aguante frente a la fatiga del Hito 3).
  - [ ] Cuando la felicidad **baja** y está cerca de 0 (**1 o 2** de 8), el totopo **quiere cantar** para recuperarla. (Ya sabe que quiere cantar —`wantsToSing`, hasta volver a 8—; falta que vaya al micrófono.)
  - [x] **El totopo mic:** un **bloque** que se coloca en el mundo. No es un cubo: es un **atril** con el **micrófono** en la parte de arriba (modelo propio en Blockbench). Se fabrica con barrotes de hierro, un fragmento de amatista y 3 lingotes de hierro, y está en la pestaña "Totopos".
  - [x] Solo los **totopos domesticados** pueden **ocupar** el micrófono. Un totopo que quiere cantar va hasta un totopo mic, lo ocupa y empieza a sonar una **canción preestablecida**.
  - [x] La canción (cover de *"Vuelvo"*, `cover_vuelvo.mp3`) **llama** a los totopos que estén a **32 bloques** o menos.
  - [x] **La danza:** se ponen en **corro alrededor del que canta, a unos 2 bloques**, mirándolo. Cuando entra el **bombo** (~0:59) empiezan a **golpear el suelo con las patas delanteras**: un golpe de bombo, una pata; el siguiente, la otra, y así alternando. Los golpes del bombo se detectan con `tools/song_kicks.py`.
  - [x] Mientras dura la canción, **sube la felicidad** del totopo que canta y la de **todos los que bailan** (+1 cada 30 s).
  - [x] La canción **se acaba** cuando los totopos (el que canta y los que bailan) ya tienen la **felicidad al máximo** (8). Si termina antes, vuelve a empezar.

### Más adelante

- [x] Renombrar el MDK → `totopos`
- [x] Sombreros (vaquero, mexicano, capitán, palomitas)
- [x] Totopo verde explosivo
- [x] Spawn natural de totopos salvajes
- [x] Domesticación con diamante; modos seguir y autónomo (Hito 6)
- [x] Montar y controlar el vuelo
- [x] Placaje astral (Hito 7)
- [ ] Sanación astral (Hito 8)
- [ ] Mundo astral con portal (Hito 9)
- [ ] Totopos de los aldeanos (Hito 10)
- [ ] Bayas y arbustos totopiales (Hito 11)
- [ ] La frase del tesoro (Hito 12)
- [x] Felicidad y el totopo mic: canción y danza (Hito 13)
- [ ] Energía astral (efectos y partículas)

---

## Licencia de los mappings

El MDK usa por defecto los nombres oficiales de Mojang para los métodos y campos de Minecraft, y esos nombres tienen su propia licencia. Puedes consultarla en el propio archivo de mappings o en la copia de referencia: <https://github.com/NeoForged/NeoForm/blob/main/Mojang.md>

## Recursos

- Documentación de NeoForge: <https://docs.neoforged.net/>
- Discord de NeoForged: <https://discord.neoforged.net/>
