package com.totopos.funworld.entity;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.HatItem;
import com.totopos.funworld.item.TotopoHat;
import com.totopos.funworld.registry.ModItems;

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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * El totopo: triceratops pasivo y amistoso. Por ahora camina, mira a los jugadores, huye si
 * le pegan y puede llevar un sombrero en la ranura de cabeza.
 * (Jetpack, cansancio, domesticación y montura llegarán en pasos siguientes.)
 * El totopo verde explosivo es otra entidad: {@link GreenTotopo}.
 */
public class Totopo extends Animal {
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "textures/entity/totopo/clasico.png");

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
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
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
