package com.totopos.funworld.entity;

import java.util.EnumSet;
import java.util.Optional;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.HatItem;
import com.totopos.funworld.item.TotopoHat;
import com.totopos.funworld.registry.ModItems;
import com.totopos.funworld.registry.ModSounds;
import com.totopos.funworld.registry.ModTags;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.foundation.particle.AirParticleData;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.EventHooks;

/**
 * El totopo: triceratops pasivo y amistoso. Camina, mira a los jugadores, huye si le pegan y
 * puede llevar un sombrero en la ranura de cabeza. Caminar lo cansa (fatiga interna): al
 * cansarse jadea y se queda quieto hasta recuperarse del todo.
 * Con un jetpack de Create Jetpack con aire en el pecho, prefiere volar: cambia a navegación de
 * vuelo y gasta aire del tanque mientras está en el aire (volar no cansa).
 * Se domestica con un diamante. Ya domesticado tiene dos modos: seguir a su dueño (shift + clic
 * derecho con la mano vacía) o autónomo (clic derecho, el modo inicial), en el que pasea solo.
 * Solo su dueño lo monta (clic derecho con la mano vacía estando en modo autónomo): en el suelo
 * camina (y se cansa); con jetpack, salto = despegar/subir, la tecla de bajar = bajar y sin tocar
 * nada se queda flotando. Sombrero y jetpack se quitan con tijeras.
 * Placaje astral ({@link AstralTackleGoal}): carga quieto y se desliza contra enemigos activos (monstruos
 * que persiguen a alguien) y contra quien le pegue; domesticado, además defiende a su dueño y ataca a lo
 * que su dueño ataque. Nunca ataca a jugadores.
 * El totopo verde explosivo es otra entidad: {@link GreenTotopo}.
 */
public class Totopo extends TamableAnimal {
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "textures/entity/totopo/clasico.png");

    /** Vuela con el jetpack (lleva uno con aire). Sincronizado para las partículas del cliente. */
    private static final EntityDataAccessor<Boolean> DATA_JETPACK_ACTIVE =
            SynchedEntityData.defineId(Totopo.class, EntityDataSerializers.BOOLEAN);
    /** Domesticado y en modo seguir (si no, modo autónomo). */
    private static final EntityDataAccessor<Boolean> DATA_FOLLOWING =
            SynchedEntityData.defineId(Totopo.class, EntityDataSerializers.BOOLEAN);
    /** Totopo mic al que va, en el que canta o alrededor del que baila. Sincronizado para la animación del baile. */
    private static final EntityDataAccessor<Optional<BlockPos>> DATA_MIC_POS =
            SynchedEntityData.defineId(Totopo.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    /** Qué hace en el micrófono ({@link MicRole}). */
    private static final EntityDataAccessor<Byte> DATA_MIC_ROLE =
            SynchedEntityData.defineId(Totopo.class, EntityDataSerializers.BYTE);

    // Navegación y control de movimiento para cada modo; se intercambian al encender/apagar el jetpack.
    private final PathNavigation groundNavigation;
    private final MoveControl groundMoveControl;
    private final PathNavigation flyingNavigation;
    private final MoveControl flyingMoveControl;

    /** Ticks de caminar acumulados (0 = descansado, Config.FATIGUE_MAX = agotado). */
    private float fatigue;
    /** Se cansó y está descansando: no se mueve hasta que la fatiga vuelva a 0. */
    private boolean tired;
    /** Estaba en el suelo el tick anterior (para detectar el despegue). */
    private boolean wasOnGround = true;
    /** Ticks que faltan para poder volver a sonar el despegue. */
    private int takeoffSoundCooldown;
    /** Cliente: ticks seguidos en el aire con el jetpack activo (0 en el suelo). Arranca/para el sonido en bucle. */
    private int jetpackAirTicks;
    /** Servidor: ticks que faltan para poder volver a decir "arefy love". */
    private int arefyLoveCooldown;
    /** Montado: el jinete lo tiene volando (solo en el cliente que lo controla). */
    private boolean riddenFlying;
    /** Montado: tecla vertical de este tick (+1 subir, -1 bajar, 0 nada). Solo en el cliente que lo controla. */
    private int riddenVertical;
    /** Posición horizontal del tick anterior, para saber si camina (también montado: ver isWalking). */
    private double lastX = Double.NaN;
    private double lastZ = Double.NaN;
    /** Ticks que faltan para la siguiente pisada mientras camina (0 = suena en cuanto camine). */
    private int stepSoundCooldown;
    /** Placaje astral (se guarda para poder consultar su fase en las pruebas). */
    private AstralTackleGoal tackleGoal;

    /** Felicidad máxima (y la inicial). */
    public static final int MAX_HAPPINESS = 8;
    /** Felicidad interna, de 0 a {@link #MAX_HAPPINESS}. */
    private int happiness = MAX_HAPPINESS;
    /** Desgaste acumulado hacia el siguiente punto de felicidad perdido (0-1), como el agotamiento del hambre. */
    private double happinessExhaustion;
    /** Quiere cantar: empieza al bajar a {@code singThreshold} y dura hasta volver a la felicidad máxima. */
    private boolean wantsToSing;

    /** Lo que hace el totopo en un tick, para el desgaste de felicidad. */
    public enum Activity { IDLE, WALKING, FLYING }

    public Totopo(EntityType<? extends Totopo> type, Level level) {
        super(type, level);
        // El sombrero siempre se suelta intacto al morir.
        this.setDropChance(EquipmentSlot.HEAD, 2.0F);
        // El jetpack también (conserva el aire que le quede).
        this.setDropChance(EquipmentSlot.CHEST, 2.0F);

        this.groundNavigation = this.navigation;
        this.groundMoveControl = this.moveControl;
        FlyingPathNavigation flying = new FlyingPathNavigation(this, level);
        flying.setCanOpenDoors(false);
        flying.setCanFloat(true);
        flying.setCanPassDoors(true);
        this.flyingNavigation = flying;
        // hoversInPlace = false: sin destino apaga el impulso y baja a posarse (como un loro).
        this.flyingMoveControl = new FlyingMoveControl(this, 10, false);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_JETPACK_ACTIVE, false);
        builder.define(DATA_FOLLOWING, false);
        builder.define(DATA_MIC_POS, Optional.empty());
        builder.define(DATA_MIC_ROLE, (byte) 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FLYING_SPEED, 0.4);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // Cansado no se mueve, ni siquiera para huir (sí puede mirar alrededor y flotar).
        this.goalSelector.addGoal(1, new RestWhenTiredGoal(this));
        // Placaje astral contra su objetivo (lo eligen los objetivos de targetSelector de abajo).
        this.tackleGoal = new AstralTackleGoal(this);
        this.goalSelector.addGoal(2, this.tackleGoal);
        // Huye si le pega algo a lo que no va a placar (p. ej. un jugador).
        this.goalSelector.addGoal(3, new PanicGoal(this, 1.4));
        // Totopo mic: domesticado y triste va a cantar; si alguien canta cerca, va a bailar al corro.
        this.goalSelector.addGoal(4, new SingAtMicGoal(this));
        this.goalSelector.addGoal(4, new DanceAtMicGoal(this));
        // Domesticado en modo seguir: va detrás de su dueño (caminando o volando).
        this.goalSelector.addGoal(5, new FollowOwnerWhenFollowingGoal(this));
        // Con jetpack activo pasea volando; si no, caminando.
        this.goalSelector.addGoal(6, new JetpackWanderGoal(this));
        this.goalSelector.addGoal(6, new WalkWanderGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        // Domesticado: defiende a su dueño y ataca a lo que su dueño ataca.
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        // Responde a quien le pegue, salvo jugadores.
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this, Player.class));
        // Enemigos activos: monstruos que están persiguiendo a alguien.
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                e -> e instanceof Enemy && ((Mob) e).getTarget() != null));
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        RandomSource random = level.getRandom();
        // Los totopos salvajes a veces ya traen sombrero.
        boolean wild = spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION;
        if (wild && random.nextDouble() < Config.WILD_HAT_CHANCE.get()) {
            TotopoHat[] hats = TotopoHat.values();
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.hat(hats[random.nextInt(hats.length)])));
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    // ---------------------------------------------------------------- fatiga y sonidos

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (this.isJetpackActive() && !this.onGround()) {
                this.spawnJetpackParticles();
                this.jetpackAirTicks++;
            } else {
                this.jetpackAirTicks = 0;
            }
        } else if (this.isAlive()) {
            this.tickJetpack();
            this.tickArefyLove();
            boolean walking = this.isWalking();
            this.lastX = this.getX();
            this.lastZ = this.getZ();
            this.tickHappiness(walking ? Activity.WALKING
                    : this.isJetpackActive() && !this.onGround() ? Activity.FLYING : Activity.IDLE);
            this.tickFatigue(walking);
            if (this.tickStepSound(walking)) {
                this.playSound(ModSounds.TOTOPO_STEP.get(), 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
            }
        }
    }

    /**
     * Camina si va por el suelo moviéndose (no cuenta nadar, caer ni ir montado en algo).
     * Se mide con la posición y no con la velocidad porque, montado, el servidor solo recibe la
     * posición que manda el cliente del jinete (su velocidad ahí es 0).
     */
    private boolean isWalking() {
        double dx = this.getX() - this.lastX;
        double dz = this.getZ() - this.lastZ;
        return this.onGround() && !this.isInWater() && !this.isPassenger()
                && dx * dx + dz * dz > 1.0E-4 && dx * dx + dz * dz < 4.0;   // < 4: no contar teletransportes
    }

    /**
     * Un tick de fatiga. Caminando sube 1 por tick; al llegar al máximo ({@link #getMaxFatigue}, que
     * depende de la felicidad) se cansa (jadea y se para).
     * Cansado, baja a {@code restRecoveryPerTick} y solo vuelve a moverse al llegar a 0.
     * Quieto sin estar cansado, baja más despacio ({@code idleRecoveryPerTick}).
     */
    public void tickFatigue(boolean walking) {
        int max = this.getMaxFatigue();
        if (this.tired) {
            this.fatigue = Math.max(0.0F, this.fatigue - Config.FATIGUE_REST_RECOVERY.get().floatValue());
            if (this.fatigue <= 0.0F) {
                this.tired = false;
            }
        } else if (walking) {
            this.fatigue += 1.0F;
            if (this.fatigue >= max) {
                this.fatigue = max;
                this.becomeTired();
            }
        } else {
            this.fatigue = Math.max(0.0F, this.fatigue - Config.FATIGUE_IDLE_RECOVERY.get().floatValue());
        }
    }

    private void becomeTired() {
        this.tired = true;
        this.getNavigation().stop();
        this.playSound(ModSounds.TOTOPO_EXHAUST.get(), 1.0F, 1.0F);
    }

    public boolean isTired() {
        return this.tired;
    }

    public float getFatigue() {
        return this.fatigue;
    }

    /** Ticks de caminar hasta cansarse: {@code maxFatigue} por el multiplicador de felicidad. */
    public int getMaxFatigue() {
        return Math.max(1, Math.round(Config.FATIGUE_MAX.get() * this.getWalkEnduranceMultiplier()));
    }

    // ---------------------------------------------------------------- felicidad

    /**
     * Un tick de felicidad: como el hambre del jugador, acumula desgaste según lo que hace (más caminando,
     * algo menos volando, poco quieto) y cada vez que el desgaste llega a 1 pierde un punto.
     * Solo los domesticados pierden felicidad: los salvajes viven felices para siempre.
     */
    public void tickHappiness(Activity activity) {
        if (!this.isTame()) {
            if (this.happiness < MAX_HAPPINESS) {
                this.setHappiness(MAX_HAPPINESS);
            }
            this.happinessExhaustion = 0.0;
            return;
        }
        if (this.happiness <= 0) {
            this.happinessExhaustion = 0.0;
            return;
        }
        int ticksPerPoint = switch (activity) {
            case WALKING -> Config.HAPPINESS_TICKS_PER_POINT_WALKING.get();
            case FLYING -> Config.HAPPINESS_TICKS_PER_POINT_FLYING.get();
            case IDLE -> Config.HAPPINESS_TICKS_PER_POINT_IDLE.get();
        };
        this.happinessExhaustion += 1.0 / ticksPerPoint;
        // Margen: sumar 1/n n veces puede quedarse un pelo por debajo de 1.
        if (this.happinessExhaustion >= 1.0 - 1.0E-9) {
            this.happinessExhaustion = Math.max(0.0, this.happinessExhaustion - 1.0);
            this.setHappiness(this.happiness - 1);
        }
    }

    public int getHappiness() {
        return this.happiness;
    }

    /**
     * Cambia la felicidad (se limita a 0-8). Al bajar a {@code singThreshold} o menos empieza a querer
     * cantar, y deja de querer solo al volver al máximo.
     */
    public void setHappiness(int happiness) {
        this.happiness = Math.clamp(happiness, 0, MAX_HAPPINESS);
        if (this.happiness <= Config.HAPPINESS_SING_THRESHOLD.get()) {
            this.wantsToSing = true;
        } else if (this.happiness >= MAX_HAPPINESS) {
            this.wantsToSing = false;
        }
    }

    /** Suma (o resta, si es negativo) felicidad: lo usarán el canto y la danza del totopo mic. */
    public void addHappiness(int amount) {
        this.setHappiness(this.happiness + amount);
    }

    /** Quiere cantar para recuperar la felicidad (desde {@code singThreshold} hasta volver a 8). */
    public boolean wantsToSing() {
        return this.wantsToSing;
    }

    /**
     * Cuánto aguanta caminando según su felicidad: interpola entre {@code sadWalkMultiplier} (felicidad 0)
     * y {@code happyWalkMultiplier} (felicidad 8).
     */
    public float getWalkEnduranceMultiplier() {
        double sad = Config.HAPPINESS_SAD_WALK_MULTIPLIER.get();
        double happy = Config.HAPPINESS_HAPPY_WALK_MULTIPLIER.get();
        return (float) (sad + (happy - sad) * this.happiness / MAX_HAPPINESS);
    }

    /**
     * Pisadas por intervalos: mientras camina suena una cada {@code stepSoundInterval} ticks
     * (la primera en cuanto empieza a caminar). Devuelve true en el tick en que toca sonar.
     * Cada pisada elige al azar una de las 7 variantes de sounds.json.
     */
    public boolean tickStepSound(boolean walking) {
        if (!walking) {
            this.stepSoundCooldown = 0;
            return false;
        }
        if (this.stepSoundCooldown > 0) {
            this.stepSoundCooldown--;
            return false;
        }
        this.stepSoundCooldown = Config.STEP_SOUND_INTERVAL.get() - 1;
        return true;
    }

    /** Vanilla pondría un sonido en cada pisada; las del totopo van por intervalos (tickStepSound). */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    // ---------------------------------------------------------------- totopo mic

    /** Qué hace en el totopo mic: nada (o va de camino), cantar o bailar en su hueco del corro. */
    public enum MicRole { NONE, SINGING, DANCING }

    /** Totopo mic al que va, en el que canta o alrededor del que baila (null si ninguno). Cliente y servidor. */
    @Nullable
    public BlockPos getMicPos() {
        return this.entityData.get(DATA_MIC_POS).orElse(null);
    }

    public MicRole getMicRole() {
        return MicRole.values()[this.entityData.get(DATA_MIC_ROLE)];
    }

    public void setMic(@Nullable BlockPos pos, MicRole role) {
        this.entityData.set(DATA_MIC_POS, Optional.ofNullable(pos));
        this.entityData.set(DATA_MIC_ROLE, (byte) (pos == null ? MicRole.NONE : role).ordinal());
    }

    /** Puede ir al micrófono (a cantar o a bailar): no lo montan, no está cansado ni peleando. */
    public boolean canGoToMic() {
        return this.isAlive() && !this.isVehicle() && !this.isPassenger() && !this.isTired()
                && this.getTarget() == null && !this.isBaby();
    }

    /** Gira cuerpo, cabeza y mirada hacia {@code target} de golpe (para quedarse de frente al cantar o bailar). */
    public void faceTowards(Vec3 target) {
        double dx = target.x - this.getX();
        double dz = target.z - this.getZ();
        if (dx * dx + dz * dz < 1.0E-4) {
            return;
        }
        float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.yRotO = yaw;
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    /**
     * Va hacia {@code spot}: de cerca ({@code direct}) en línea recta con el control de movimiento (el
     * pathfinding solo llega al centro del bloque); de lejos, con la navegación, recalculando si {@code recalc}.
     */
    void walkTowards(Vec3 spot, boolean direct, boolean recalc) {
        if (direct) {
            this.getNavigation().stop();
            this.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 1.0);
        } else if (recalc) {
            this.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.0);
        }
    }

    // ---------------------------------------------------------------- jetpack

    public ItemStack getJetpack() {
        return this.getItemBySlot(EquipmentSlot.CHEST);
    }

    public static boolean isJetpack(ItemStack stack) {
        return stack.is(ModTags.TOTOPO_JETPACKS);
    }

    /** Lleva un jetpack y le queda aire en el tanque. */
    public boolean canUseJetpack() {
        ItemStack jetpack = this.getJetpack();
        return isJetpack(jetpack) && BacktankUtil.hasAirRemaining(jetpack);
    }

    /** Está en modo vuelo (navegación de vuelo). Funciona en cliente y servidor. */
    public boolean isJetpackActive() {
        return this.entityData.get(DATA_JETPACK_ACTIVE);
    }

    /**
     * Servidor, cada tick: enciende o apaga el modo vuelo según quede aire y, mientras está en el
     * aire, gasta {@code airPerSecond} cada segundo. Al acabarse el aire vuelve a caminar.
     */
    public void tickJetpack() {
        boolean canFly = this.canUseJetpack() && !this.isPassenger();
        if (this.isVehicle()) {
            // Montado manda el jinete: que la IA no lo lleve a ningún lado ni le quite la gravedad.
            this.navigation.stop();
            if (this.getTarget() != null) {
                this.setTarget(null);
            }
            if (this.isNoGravity()) {
                this.setNoGravity(false);
            }
        }
        if (canFly != this.isJetpackActive()) {
            this.setJetpackActive(canFly);
        }
        if (this.tickTakeoff(canFly, this.onGround())) {
            this.playSound(ModSounds.TOTOPO_JETPACK_TAKEOFF.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (canFly && !this.onGround() && !this.isInWater() && this.tickCount % 20 == 0) {
            int cost = Config.JETPACK_AIR_PER_SECOND.get();
            if (cost > 0) {
                BacktankUtil.consumeAir(this, this.getJetpack(), cost);
            }
        }
    }

    /**
     * Despegue: con el jetpack activo pasa de estar en el suelo a estar en el aire. Devuelve true en el
     * tick en que toca sonar; tras sonar espera {@code takeoffSoundCooldown} ticks antes de repetirlo.
     */
    public boolean tickTakeoff(boolean jetpackActive, boolean onGround) {
        boolean takeoff = jetpackActive && this.wasOnGround && !onGround && !this.isInWater();
        this.wasOnGround = onGround;
        if (this.takeoffSoundCooldown > 0) {
            this.takeoffSoundCooldown--;
            return false;
        }
        if (takeoff) {
            this.takeoffSoundCooldown = Config.JETPACK_TAKEOFF_SOUND_COOLDOWN.get();
            return true;
        }
        return false;
    }

    /** Cliente: ticks seguidos volando con el jetpack (lo usa el sonido en bucle). */
    public int getJetpackAirTicks() {
        return this.jetpackAirTicks;
    }

    private void setJetpackActive(boolean active) {
        this.navigation.stop();
        this.navigation = active ? this.flyingNavigation : this.groundNavigation;
        this.moveControl = active ? this.flyingMoveControl : this.groundMoveControl;
        if (!active) {
            this.setNoGravity(false);
        }
        this.entityData.set(DATA_JETPACK_ACTIVE, active);
    }

    /** Aire a presión saliendo de las dos toberas, que apuntan hacia la cola. */
    private void spawnJetpackParticles() {
        float yaw = this.yBodyRot * ((float) Math.PI / 180.0F);
        Vec3 back = new Vec3(Math.sin(yaw), 0.0, -Math.cos(yaw));   // hacia la cola
        Vec3 side = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
        Vec3 nozzles = this.position().add(back.scale(0.67)).add(0.0, 1.7, 0.0);
        for (int i = -1; i <= 1; i += 2) {
            Vec3 p = nozzles.add(side.scale(0.31 * i));
            Vec3 d = back.scale(0.6).add(0.0, -0.4, 0.0);
            this.level().addParticle(new AirParticleData(0.0F, 0.01F), p.x, p.y, p.z, d.x, d.y, d.z);
        }
    }

    /** Con el jetpack puesto no se hace daño al caer (aterriza frenando con el aire). */
    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        if (isJetpack(this.getJetpack())) {
            return false;
        }
        return super.causeFallDamage(fallDistance, multiplier, source);
    }

    /** Pasea volando mientras el jetpack está activo. */
    static class JetpackWanderGoal extends WaterAvoidingRandomFlyingGoal {
        private final Totopo totopo;

        JetpackWanderGoal(Totopo totopo) {
            super(totopo, 1.0);
            this.totopo = totopo;
        }

        @Override
        public boolean canUse() {
            return this.totopo.isJetpackActive() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.totopo.isJetpackActive() && super.canContinueToUse();
        }
    }

    /** Pasea caminando cuando no tiene jetpack activo. */
    static class WalkWanderGoal extends WaterAvoidingRandomStrollGoal {
        private final Totopo totopo;

        WalkWanderGoal(Totopo totopo) {
            super(totopo, 1.0);
            this.totopo = totopo;
        }

        @Override
        public boolean canUse() {
            return !this.totopo.isJetpackActive() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.totopo.isJetpackActive() && super.canContinueToUse();
        }
    }

    // ---------------------------------------------------------------- "arefy love"

    /**
     * Servidor: si el jugador más cercano y el totopo se miran de frente (el totopo está delante del
     * jugador y lo mira), dice "arefy love". Luego espera {@code arefyLove.cooldown} (+ azar).
     */
    private void tickArefyLove() {
        if (this.arefyLoveCooldown > 0) {
            this.arefyLoveCooldown--;
            return;
        }
        if (this.tickCount % 5 != 0 || this.tired || this.isVehicle()) {
            return;
        }
        Player player = this.level().getNearestPlayer(this, Config.AREFY_LOVE_DISTANCE.get());
        if (player == null || player.isSpectator() || !this.hasLineOfSight(player)) {
            return;
        }
        if (isFacingEachOther(this.getEyePosition(), this.getViewVector(1.0F),
                player.getEyePosition(), player.getViewVector(1.0F))) {
            this.playSound(ModSounds.TOTOPO_AREFY_LOVE.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
            int cooldown = Config.AREFY_LOVE_COOLDOWN.get();
            this.arefyLoveCooldown = cooldown + this.random.nextInt(cooldown / 2 + 1);
        }
    }

    /** El totopo mira al jugador (±25°) y está delante de él, dentro de su vista (±35°). */
    public static boolean isFacingEachOther(Vec3 totopoEye, Vec3 totopoLook, Vec3 playerEye, Vec3 playerLook) {
        Vec3 toPlayer = playerEye.subtract(totopoEye);
        if (toPlayer.lengthSqr() < 1.0E-6) {
            return false;
        }
        toPlayer = toPlayer.normalize();
        boolean totopoLooksAtPlayer = totopoLook.normalize().dot(toPlayer) > Math.cos(Math.toRadians(25.0));
        boolean inFrontOfPlayer = playerLook.normalize().dot(toPlayer.scale(-1.0)) > Math.cos(Math.toRadians(35.0));
        return totopoLooksAtPlayer && inFrontOfPlayer;
    }

    // ---------------------------------------------------------------- placaje astral

    /**
     * Puede ser objetivo del placaje: está vivo y no es un jugador (nunca ataca jugadores), otro totopo,
     * su dueño ni algo de su dueño; tampoco creepers (ni totopos verdes: explotarían), ghasts ni soportes
     * de armadura.
     */
    public boolean isValidTackleTarget(LivingEntity target) {
        if (target == this || !target.isAlive() || target instanceof Player || target instanceof Totopo
                || target instanceof Creeper || target instanceof Ghast || target instanceof ArmorStand) {
            return false;
        }
        if (this.isTame()) {
            LivingEntity owner = this.getOwner();
            if (target == owner) {
                return false;
            }
            if (target instanceof TamableAnimal pet && pet.isTame() && this.getOwnerUUID() != null
                    && this.getOwnerUUID().equals(pet.getOwnerUUID())) {
                return false;
            }
        }
        return true;
    }

    /** Tampoco la IA vanilla (p. ej. los objetivos de dueño) puede apuntarle a un objetivo no válido. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target != null && !this.isValidTackleTarget(target) ? null : target);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return this.isValidTackleTarget(target);
    }

    /** El placaje lo alcanzó: daño {@code astralTackle.damage} y empujón en la dirección del deslizamiento. */
    void tackleHit(LivingEntity target, Vec3 direction) {
        DamageSource source = this.damageSources().mobAttack(this);
        if (target.hurt(source, Config.TACKLE_DAMAGE.get().floatValue())) {
            double knockback = Config.TACKLE_KNOCKBACK.get();
            if (knockback > 0.0 && direction.horizontalDistanceSqr() > 1.0E-6) {
                target.knockback(knockback, -direction.x, -direction.z);
            }
            this.setLastHurtMob(target);
            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, target, source);
            }
        }
    }

    /** Fase del placaje astral (APPROACH también cuando no está atacando). */
    public AstralTackleGoal.Phase getTacklePhase() {
        return this.tackleGoal.getPhase();
    }

    // ---------------------------------------------------------------- guardado

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Fatigue", this.fatigue);
        tag.putBoolean("Tired", this.tired);
        tag.putBoolean("Following", this.isFollowing());
        tag.putInt("Happiness", this.happiness);
        tag.putDouble("HappinessExhaustion", this.happinessExhaustion);
        tag.putBoolean("WantsToSing", this.wantsToSing);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fatigue = tag.getFloat("Fatigue");
        this.tired = tag.getBoolean("Tired");
        this.setFollowing(tag.getBoolean("Following"));
        // Los totopos guardados antes de existir la felicidad empiezan felices.
        if (tag.contains("Happiness")) {
            this.happiness = Math.clamp(tag.getInt("Happiness"), 0, MAX_HAPPINESS);
            this.happinessExhaustion = tag.getDouble("HappinessExhaustion");
            this.wantsToSing = tag.getBoolean("WantsToSing");
        }
    }

    /** Mientras está cansado ocupa el control de movimiento para que ningún otro objetivo lo mueva. */
    static class RestWhenTiredGoal extends Goal {
        private final Totopo totopo;

        RestWhenTiredGoal(Totopo totopo) {
            this.totopo = totopo;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            // Con el jetpack activo no se queda tirado: prefiere volar (y volando se recupera).
            return this.totopo.isTired() && !this.totopo.isJetpackActive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.totopo.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.totopo.getNavigation().stop();
            // Por si algo le pidió moverse sin pasar por la navegación: quedarse donde está, velocidad 0.
            this.totopo.getMoveControl().setWantedPosition(this.totopo.getX(), this.totopo.getY(), this.totopo.getZ(), 0.0);
        }
    }

    // ---------------------------------------------------------------- sombreros

    public ItemStack getHat() {
        return this.getItemBySlot(EquipmentSlot.HEAD);
    }

    /**
     * Clic derecho con un sombrero: se lo pone (devuelve el anterior si tenía uno).
     * Clic derecho con un jetpack de Create Jetpack: se lo pone en el pecho (igual, devuelve el anterior).
     * Clic derecho con tijeras: le quita el sombrero o, si no tiene, el jetpack.
     * Clic derecho con un diamante sobre un totopo salvaje: lo domestica.
     * Su dueño, con la mano vacía: shift + clic = modo seguir; clic = modo autónomo (si lo seguía)
     * o montarlo (si ya estaba en modo autónomo).
     * El equipo de un totopo domesticado solo lo cambia su dueño.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = this.level().isClientSide;
        boolean mayManage = !this.isTame() || this.isOwner(player);

        if (held.getItem() instanceof HatItem && mayManage) {
            if (!client) {
                ItemStack previous = this.getHat();
                this.setItemSlot(EquipmentSlot.HEAD, held.copyWithCount(1));
                held.consume(1, player);
                giveOrDrop(player, previous);
                this.setPersistenceRequired();
                this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(client);
        }

        if (isJetpack(held) && mayManage) {
            if (!client) {
                ItemStack previous = this.getJetpack();
                this.setItemSlot(EquipmentSlot.CHEST, held.copyWithCount(1));
                held.consume(1, player);
                giveOrDrop(player, previous);
                this.setPersistenceRequired();
                this.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(client);
        }

        if (held.is(Tags.Items.TOOLS_SHEAR) && mayManage) {
            EquipmentSlot slot = !this.getHat().isEmpty() ? EquipmentSlot.HEAD
                    : !this.getJetpack().isEmpty() ? EquipmentSlot.CHEST : null;
            if (slot != null) {
                if (!client) {
                    ItemStack removed = this.getItemBySlot(slot);
                    this.setItemSlot(slot, ItemStack.EMPTY);
                    giveOrDrop(player, removed);
                    held.hurtAndBreak(1, player, getSlotForHand(hand));
                    this.playSound(SoundEvents.SHEEP_SHEAR, 0.8F, 1.0F);
                }
                return InteractionResult.sidedSuccess(client);
            }
        }

        if (held.is(Items.DIAMOND) && !this.isTame()) {
            if (!client) {
                held.consume(1, player);
                if (EventHooks.onAnimalTame(this, player)) {
                    // Otro mod canceló la domesticación: humo, como un lobo que no acepta el hueso.
                    this.level().broadcastEntityEvent(this, (byte) 6);
                } else {
                    this.tameBy(player);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                    player.displayClientMessage(Component.translatable("entity.totopos.totopo.tamed", this.getDisplayName()), true);
                }
            }
            return InteractionResult.sidedSuccess(client);
        }

        if (held.isEmpty() && this.isTame() && this.isOwner(player)) {
            if (player.isSecondaryUseActive()) {
                // Shift + clic: modo seguir.
                if (!client) {
                    this.setFollowing(true);
                    player.displayClientMessage(Component.translatable("entity.totopos.totopo.following", this.getDisplayName()), true);
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (this.isFollowing()) {
                // Clic mientras lo sigue: pasa a modo autónomo.
                if (!client) {
                    this.setFollowing(false);
                    player.displayClientMessage(Component.translatable("entity.totopos.totopo.autonomous", this.getDisplayName()), true);
                }
                return InteractionResult.sidedSuccess(client);
            }
            // Clic en modo autónomo: montarlo.
            if (!this.isVehicle() && !this.isBaby()) {
                if (!client) {
                    player.setYRot(this.getYRot());
                    player.setXRot(this.getXRot());
                    player.startRiding(this);
                }
                return InteractionResult.sidedSuccess(client);
            }
        }

        return super.mobInteract(player, hand);
    }

    // ---------------------------------------------------------------- domesticación

    /** Lo domestica para este jugador; empieza en modo autónomo. */
    public void tameBy(Player player) {
        this.tame(player);
        this.setFollowing(false);
        this.navigation.stop();
        this.setTarget(null);
        this.setPersistenceRequired();
    }

    /**
     * Es su dueño. Compara el UUID (y no {@link #isOwnedBy}, que busca al dueño en el mundo y falla
     * si el jugador no está cargado en él).
     */
    public boolean isOwner(Player player) {
        return this.isTame() && player.getUUID().equals(this.getOwnerUUID());
    }

    /** Domesticado y en modo seguir. */
    public boolean isFollowing() {
        return this.entityData.get(DATA_FOLLOWING);
    }

    public void setFollowing(boolean following) {
        this.entityData.set(DATA_FOLLOWING, following && this.isTame());
        if (!following) {
            this.navigation.stop();
        }
    }

    /** Con el jetpack activo vuela hacia el dueño (y puede teletransportarse sobre hojas). */
    @Override
    protected boolean canFlyToOwner() {
        return this.isJetpackActive();
    }

    /**
     * Como {@code FollowOwnerGoal} de vanilla, pero solo en modo seguir y pidiendo la navegación en cada
     * tick: la de vanilla se guarda la del constructor y el totopo la cambia al encender el jetpack.
     */
    static class FollowOwnerWhenFollowingGoal extends Goal {
        private final Totopo totopo;
        @Nullable
        private LivingEntity owner;
        private int timeToRecalcPath;
        private float oldWaterCost;

        FollowOwnerWhenFollowingGoal(Totopo totopo) {
            this.totopo = totopo;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.totopo.isFollowing() || this.totopo.unableToMoveToOwner() || this.totopo.isVehicle()) {
                return false;
            }
            LivingEntity owner = this.totopo.getOwner();
            double start = Config.FOLLOW_START_DISTANCE.get();
            if (owner == null || this.totopo.distanceToSqr(owner) < start * start) {
                return false;
            }
            this.owner = owner;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.owner == null || !this.owner.isAlive() || !this.totopo.isFollowing()
                    || this.totopo.unableToMoveToOwner() || this.totopo.isVehicle()) {
                return false;
            }
            if (this.totopo.getNavigation().isDone() && !this.totopo.shouldTryTeleportToOwner()) {
                return false;
            }
            double stop = Config.FOLLOW_STOP_DISTANCE.get();
            return this.totopo.distanceToSqr(this.owner) > stop * stop;
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
            this.oldWaterCost = this.totopo.getPathfindingMalus(PathType.WATER);
            this.totopo.setPathfindingMalus(PathType.WATER, 0.0F);
        }

        @Override
        public void stop() {
            this.owner = null;
            this.totopo.getNavigation().stop();
            this.totopo.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
        }

        @Override
        public void tick() {
            boolean teleport = this.totopo.shouldTryTeleportToOwner();
            if (!teleport) {
                this.totopo.getLookControl().setLookAt(this.owner, 10.0F, (float) this.totopo.getMaxHeadXRot());
            }
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = this.adjustedTickDelay(10);
                if (teleport) {
                    this.totopo.tryToTeleportToOwner();
                } else {
                    this.totopo.getNavigation().moveTo(this.owner, Config.FOLLOW_SPEED.get());
                }
            }
        }
    }

    // ---------------------------------------------------------------- montura

    /** El jugador montado lo controla (Mob por defecto solo deja controlar a otros mobs). */
    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    /** Montado: mira hacia donde mira el jinete y lee sus teclas de subir/bajar. */
    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(player.getXRot() * 0.5F);
        this.setRot(this.getYRot(), this.getXRot());
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();

        if (this.level().isClientSide) {
            int vertical = RiderControls.current().vertical();
            boolean jumpFromGround = this.tickRiddenFlight(this.isJetpackActive(), this.onGround(), vertical);
            if (jumpFromGround) {
                this.jumpFromGround();
            }
        }
    }

    /**
     * Estado de vuelo montado. Con jetpack con aire, subir despega y deja al totopo volando hasta que
     * vuelve a tocar el suelo sin subir; sin jetpack (o sin aire), subir en el suelo es un salto normal.
     * Devuelve true cuando toca saltar.
     */
    public boolean tickRiddenFlight(boolean jetpackActive, boolean onGround, int vertical) {
        this.riddenVertical = vertical;
        if (!jetpackActive) {
            this.riddenFlying = false;
            return vertical > 0 && onGround && !this.isTired();
        }
        if (vertical > 0) {
            this.riddenFlying = true;
        } else if (onGround) {
            this.riddenFlying = false;
        }
        return false;
    }

    public boolean isRiddenFlying() {
        return this.riddenFlying;
    }

    /** WASD del jinete: hacia atrás y de lado va más lento. Cansado en el suelo no se mueve. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        if (this.isTired() && !this.riddenFlying) {
            return Vec3.ZERO;
        }
        float strafe = player.xxa * 0.5F;
        float forward = player.zza;
        if (forward < 0.0F) {
            forward *= 0.25F;
        }
        return new Vec3(strafe, 0.0, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) (this.getAttributeValue(Attributes.MOVEMENT_SPEED) * Config.RIDDEN_WALK_SPEED.get());
    }

    /**
     * Volando montado: aceleración horizontal según WASD, velocidad vertical según las teclas
     * (sin tocar nada se queda flotando) y sin gravedad. En el suelo, el movimiento normal.
     */
    @Override
    public void travel(Vec3 travelVector) {
        if (this.riddenFlying && this.isAlive() && this.isVehicle() && this.isControlledByLocalInstance()) {
            this.moveRelative(Config.RIDDEN_FLY_ACCELERATION.get().floatValue(), travelVector);
            Vec3 motion = this.getDeltaMovement();
            double targetY = this.riddenVertical * Config.RIDDEN_FLY_VERTICAL_SPEED.get();
            double y = motion.y + (targetY - motion.y) * 0.3;
            this.setDeltaMovement(motion.x, y, motion.z);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.91, 1.0, 0.91));
            this.resetFallDistance();
            this.calculateEntityAnimation(false);
            return;
        }
        super.travel(travelVector);
    }

    /**
     * En el servidor, montado con el jetpack activo, la gravedad cuenta como 0: el servidor no simula
     * al totopo montado (lo hace el cliente del jinete), pero vanilla echa a quien deja un vehículo
     * "flotando" en un servidor sin allow-flight, y con gravedad 0 no lo considera ilegal.
     * En el cliente la gravedad es la normal (la usa el movimiento por el suelo).
     */
    @Override
    protected double getDefaultGravity() {
        if (!this.level().isClientSide && this.isVehicle() && this.isJetpackActive()) {
            return 0.0;
        }
        return super.getDefaultGravity();
    }

    /** Al bajarse, el jinete deja de controlar el vuelo. */
    @Override
    protected void removePassenger(net.minecraft.world.entity.Entity passenger) {
        super.removePassenger(passenger);
        this.riddenFlying = false;
        this.riddenVertical = 0;
    }

    private void giveOrDrop(Player player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack)) {
            this.spawnAtLocation(stack);
        }
    }

    // ---------------------------------------------------------------- Animal

    /** Todavía no hay comida ni crianza para los totopos (el diamante domestica, pero no es comida). */
    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }
}
