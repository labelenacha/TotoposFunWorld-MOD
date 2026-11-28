package com.totopos.funworld.gametest;

import com.totopos.funworld.Config;
import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.entity.GreenTotopo;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;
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
    public static void hatIsSaved(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.hat(TotopoHat.PALOMITAS)));
        CompoundTag tag = totopo.saveWithoutId(new CompoundTag());

        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(tag);
        helper.assertTrue(copy.getHat().is(ModItems.hat(TotopoHat.PALOMITAS)), "El sombrero debería guardarse en NBT");
        helper.succeed();
    }

    /** Con un jugador a menos de 3 bloques, el totopo verde se hincha y explota (como un creeper). */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void greenTotopoExplodesWhenPlayerIsClose(GameTestHelper helper) {
        GreenTotopo green = helper.spawn(ModEntities.GREEN_TOTOPO.get(), new BlockPos(1, 1, 1));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(helper.absoluteVec(new Vec3(3.5, 1.0, 3.5)));
        green.setTarget(player);
        helper.succeedWhen(() -> helper.assertTrue(!green.isAlive(), "El totopo verde todavía no ha explotado"));
    }


    // ---------------------------------------------------------------- fatiga

    @GameTest(template = "platform")
    public static void walkingRaisesFatigue(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), new BlockPos(1, 1, 1));
        Vec3 start = totopo.position();
        Vec3 target = helper.absoluteVec(new Vec3(3.5, 1.0, 3.5));
        // Control de movimiento directo: el pathfinding de la plataforma de prueba no sirve para un mob tan ancho.
        helper.runAfterDelay(2, () -> totopo.getMoveControl().setWantedPosition(target.x, target.y, target.z, 1.0));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(totopo.position().distanceTo(start) > 0.3, "El totopo debería haber caminado");
            helper.assertTrue(totopo.getFatigue() > 0.0F, "Caminar debería subir la fatiga (fatiga=" + totopo.getFatigue() + ")");
            helper.succeed();
        });
    }

    @GameTest(template = "platform")
    public static void tiredTotopoOnlyMovesAfterFullRecovery(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        int max = Config.FATIGUE_MAX.get();
        for (int i = 0; i < max - 1; i++) {
            totopo.tickFatigue(true);
        }
        helper.assertTrue(!totopo.isTired(), "No debería cansarse antes del máximo");
        totopo.tickFatigue(true);
        helper.assertTrue(totopo.isTired(), "Al llegar al máximo debería cansarse");

        totopo.tickFatigue(false);
        helper.assertTrue(totopo.isTired() && totopo.getFatigue() > 0.0F, "Debería seguir cansado mientras se recupera");
        int ticks = 0;
        while (totopo.isTired() && ticks++ < 100_000) {
            totopo.tickFatigue(false);
        }
        helper.assertTrue(!totopo.isTired() && totopo.getFatigue() == 0.0F, "Solo deja de estar cansado al recuperarse del todo");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void tiredTotopoStaysStill(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), new BlockPos(1, 1, 1));
        for (int i = 0; i < Config.FATIGUE_MAX.get(); i++) {
            totopo.tickFatigue(true);
        }
        Vec3 start = totopo.position();
        Vec3 target = helper.absoluteVec(new Vec3(3.5, 1.0, 3.5));
        // Le pedimos moverse igual que en walkingRaisesFatigue (que sí camina): cansado no debe hacerlo.
        helper.runAfterDelay(2, () -> totopo.getMoveControl().setWantedPosition(target.x, target.y, target.z, 1.0));
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(totopo.isTired(), "Debería seguir cansado");
            helper.assertTrue(totopo.position().distanceTo(start) < 0.3, "Cansado no debería moverse");
            helper.succeed();
        });
    }

    @GameTest(template = "platform")
    public static void stepSoundPlaysAtIntervals(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        int interval = Config.STEP_SOUND_INTERVAL.get();
        int plays = 0;
        for (int tick = 0; tick < interval * 4; tick++) {
            if (totopo.tickStepSound(true)) {
                plays++;
                helper.assertTrue(tick % interval == 0, "La pisada debería sonar cada " + interval + " ticks (sonó en el tick " + tick + ")");
            }
        }
        helper.assertTrue(plays == 4, "En " + (interval * 4) + " ticks caminando deberían sonar 4 pisadas, sonaron " + plays);
        for (int tick = 0; tick < interval * 2; tick++) {
            helper.assertTrue(!totopo.tickStepSound(false), "Quieto no deberían sonar pisadas");
        }
        helper.assertTrue(totopo.tickStepSound(true), "Al volver a caminar, la primera pisada suena enseguida");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void fatigueIsSaved(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        for (int i = 0; i < Config.FATIGUE_MAX.get(); i++) {
            totopo.tickFatigue(true);
        }
        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(totopo.saveWithoutId(new CompoundTag()));
        helper.assertTrue(copy.isTired() && copy.getFatigue() == totopo.getFatigue(), "La fatiga debería guardarse en NBT");
        helper.succeed();
    }

    // ---------------------------------------------------------------- spawn

    @GameTest(template = "platform")
    public static void spawnsInGrassyBiomesOnly(GameTestHelper helper) {
        helper.assertTrue(spawnsIn(helper, Biomes.PLAINS), "Debería aparecer en llanuras");
        helper.assertTrue(spawnsIn(helper, Biomes.MEADOW), "Debería aparecer en praderas");
        helper.assertTrue(spawnsIn(helper, Biomes.SAVANNA), "Debería aparecer en sabanas");
        helper.assertTrue(!spawnsIn(helper, Biomes.DESERT), "No debería aparecer en el desierto");
        helper.assertTrue(!spawnsIn(helper, Biomes.OCEAN), "No debería aparecer en el océano");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void greenTotopoSpawnsAsMonsterInGrassyBiomes(GameTestHelper helper) {
        helper.assertTrue(spawnsIn(helper, Biomes.PLAINS, MobCategory.MONSTER, ModEntities.GREEN_TOTOPO.get()),
                "El totopo verde debería aparecer en llanuras como monstruo");
        helper.assertTrue(!spawnsIn(helper, Biomes.DESERT, MobCategory.MONSTER, ModEntities.GREEN_TOTOPO.get()),
                "El totopo verde no debería aparecer en el desierto");
        helper.assertTrue(!spawnsIn(helper, Biomes.PLAINS, MobCategory.CREATURE, ModEntities.GREEN_TOTOPO.get()),
                "El totopo verde no debería contar como animal pacífico");
        helper.succeed();
    }

    private static boolean spawnsIn(GameTestHelper helper, ResourceKey<Biome> biome) {
        return spawnsIn(helper, biome, MobCategory.CREATURE, ModEntities.TOTOPO.get());
    }

    private static boolean spawnsIn(GameTestHelper helper, ResourceKey<Biome> biome, MobCategory category, EntityType<?> type) {
        return helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(biome).value()
                .getMobSettings().getMobs(category).unwrap().stream()
                .anyMatch(data -> data.type == type);
    }
}
