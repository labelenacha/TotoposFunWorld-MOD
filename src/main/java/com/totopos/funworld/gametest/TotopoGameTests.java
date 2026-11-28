package com.totopos.funworld.gametest;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.entity.TotopoVariant;
import com.totopos.funworld.item.TotopoHat;
import com.totopos.funworld.registry.ModEntities;
import com.totopos.funworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Pruebas automáticas del totopo: ./gradlew runGameTestServer
 * Usan la estructura data/totopos/structure/platform.nbt (plataforma de piedra 5x5).
 */
@GameTestHolder(TotoposMod.MODID)
@PrefixGameTestTemplate(false)
public class TotopoGameTests {
    private static final BlockPos SPOT = new BlockPos(2, 1, 2);

    @GameTest(template = "platform")
    public static void hatCanBePutOnAndTakenOff(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.hat(TotopoHat.VAQUERO)));

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getHat().is(ModItems.hat(TotopoHat.VAQUERO)), "El totopo debería llevar el sombrero vaquero");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "El sombrero debería salir de la mano del jugador");

        player.setShiftKeyDown(true);
        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getHat().isEmpty(), "Agachado + mano vacía debería quitar el sombrero");
        helper.assertTrue(player.getInventory().contains(new ItemStack(ModItems.hat(TotopoHat.VAQUERO))),
                "El sombrero quitado debería volver al inventario");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void puttingANewHatReturnsTheOldOne(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.hat(TotopoHat.CAPITAN)));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.hat(TotopoHat.MEXICANO)));

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getHat().is(ModItems.hat(TotopoHat.MEXICANO)), "Debería llevar el sombrero nuevo");
        helper.assertTrue(player.getInventory().contains(new ItemStack(ModItems.hat(TotopoHat.CAPITAN))),
                "El sombrero anterior debería volver al jugador");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void variantAndHatAreSaved(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setVariant(TotopoVariant.VERDE);
        totopo.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.hat(TotopoHat.PALOMITAS)));
        CompoundTag tag = totopo.saveWithoutId(new CompoundTag());

        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(tag);
        helper.assertTrue(copy.getVariant() == TotopoVariant.VERDE, "La variante debería guardarse en NBT");
        helper.assertTrue(copy.getHat().is(ModItems.hat(TotopoHat.PALOMITAS)), "El sombrero debería guardarse en NBT");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void spawnsInGrassyBiomesOnly(GameTestHelper helper) {
        helper.assertTrue(spawnsIn(helper, Biomes.PLAINS), "Debería aparecer en llanuras");
        helper.assertTrue(spawnsIn(helper, Biomes.MEADOW), "Debería aparecer en praderas");
        helper.assertTrue(spawnsIn(helper, Biomes.SAVANNA), "Debería aparecer en sabanas");
        helper.assertTrue(!spawnsIn(helper, Biomes.DESERT), "No debería aparecer en el desierto");
        helper.assertTrue(!spawnsIn(helper, Biomes.OCEAN), "No debería aparecer en el océano");
        helper.succeed();
    }

    private static boolean spawnsIn(GameTestHelper helper, ResourceKey<Biome> biome) {
        return helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(biome).value()
                .getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
                .anyMatch(data -> data.type == ModEntities.TOTOPO.get());
    }
}
