package com.totopos.funworld.entity;

import java.util.EnumSet;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.HatItem;
import com.totopos.funworld.item.TotopoHat;
import com.totopos.funworld.registry.ModItems;
import com.totopos.funworld.registry.ModSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * El totopo: triceratops pasivo y amistoso. Camina, mira a los jugadores, huye si le pegan y
 * puede llevar un sombrero en la ranura de cabeza. Caminar lo cansa (fatiga interna): al
 * cansarse jadea y se queda quieto hasta recuperarse del todo.
 * (Jetpack, domesticación y montura llegarán en pasos siguientes.)
 * El totopo verde explosivo es otra entidad: {@link GreenTotopo}.
 */
public class Totopo extends Animal {
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "textures/entity/totopo/clasico.png");

    /** Ticks de caminar acumulados (0 = descansado, Config.FATIGUE_MAX = agotado). */
    private float fatigue;
    /** Se cansó y está descansando: no se mueve hasta que la fatiga vuelva a 0. */
    private boolean tired;
    /** Ticks que faltan para la siguiente pisada mientras camina (0 = suena en cuanto camine). */
    private int stepSoundCooldown;

    public Totopo(EntityType<? extends Totopo> type, Level level) {
        super(type, level);
        // El sombrero siempre se suelta intacto al morir.
        this.setDropChance(EquipmentSlot.HEAD, 2.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // Cansado no se mueve, ni siquiera para huir (sí puede mirar alrededor y flotar).
        this.goalSelector.addGoal(1, new RestWhenTiredGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.4));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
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
        if (!this.level().isClientSide && this.isAlive()) {
            boolean walking = this.isWalking();
            this.tickFatigue(walking);
            if (this.tickStepSound(walking)) {
                this.playSound(ModSounds.TOTOPO_STEP.get(), 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
            }
        }
    }

    /** Camina si va por el suelo moviéndose (no cuenta nadar, caer ni ir montado en algo). */
    private boolean isWalking() {
        return this.onGround() && !this.isInWater() && !this.isPassenger()
                && this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
    }

    /**
     * Un tick de fatiga. Caminando sube 1 por tick; al llegar al máximo se cansa (jadea y se para).
     * Cansado, baja a {@code restRecoveryPerTick} y solo vuelve a moverse al llegar a 0.
     * Quieto sin estar cansado, baja más despacio ({@code idleRecoveryPerTick}).
     */
    public void tickFatigue(boolean walking) {
        int max = Config.FATIGUE_MAX.get();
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

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Fatigue", this.fatigue);
        tag.putBoolean("Tired", this.tired);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fatigue = tag.getFloat("Fatigue");
        this.tired = tag.getBoolean("Tired");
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
            return this.totopo.isTired();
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
     * Shift + clic derecho con la mano vacía: se lo quita y te lo da.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() instanceof HatItem) {
            if (!this.level().isClientSide) {
                ItemStack previous = this.getHat();
                this.setItemSlot(EquipmentSlot.HEAD, held.copyWithCount(1));
                held.consume(1, player);
                giveOrDrop(player, previous);
                this.setPersistenceRequired();
                this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (held.isEmpty() && player.isSecondaryUseActive() && !this.getHat().isEmpty()) {
            if (!this.level().isClientSide) {
                ItemStack hat = this.getHat();
                this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                giveOrDrop(player, hat);
                this.playSound(SoundEvents.ITEM_PICKUP, 0.6F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    private void giveOrDrop(Player player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack)) {
            this.spawnAtLocation(stack);
        }
    }

    // ---------------------------------------------------------------- Animal

    /** Todavía no hay comida ni crianza para los totopos. */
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
