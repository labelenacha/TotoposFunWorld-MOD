package com.totopos.funworld.gametest;

import com.totopos.funworld.Config;
import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.entity.AstralTackleGoal;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.entity.GreenTotopo;
import com.totopos.funworld.item.TotopoHat;
import com.totopos.funworld.registry.ModEntities;
import com.totopos.funworld.registry.ModItems;
import com.totopos.funworld.block.TotopoMicBlock;
import com.totopos.funworld.block.TotopoMicBlockEntity;
import com.totopos.funworld.registry.ModBlocks;
import com.totopos.funworld.song.CoverVuelvo;
import com.totopos.funworld.song.Stomp;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.armor.BacktankUtil;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getHat().isEmpty(), "Las tijeras deberían quitar el sombrero");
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
        int max = totopo.getMaxFatigue();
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
        for (int i = 0; i < totopo.getMaxFatigue(); i++) {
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
        for (int i = 0; i < totopo.getMaxFatigue(); i++) {
            totopo.tickFatigue(true);
        }
        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(totopo.saveWithoutId(new CompoundTag()));
        helper.assertTrue(copy.isTired() && copy.getFatigue() == totopo.getFatigue(), "La fatiga debería guardarse en NBT");
        helper.succeed();
    }

    // ---------------------------------------------------------------- felicidad

    @GameTest(template = "platform")
    public static void newTotopoIsFullyHappy(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        helper.assertTrue(totopo.getHappiness() == Totopo.MAX_HAPPINESS, "Un totopo nuevo debería tener la felicidad al máximo");
        helper.assertTrue(!totopo.wantsToSing(), "Feliz no debería querer cantar");
        helper.succeed();
    }

    /** Pierde un punto justo al acumular los ticks configurados, y caminando antes que quieto. */
    @GameTest(template = "platform")
    public static void happinessDecaysFasterWhenWalking(GameTestHelper helper) {
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Totopo walker = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        walker.tameBy(owner);
        int walkTicks = Config.HAPPINESS_TICKS_PER_POINT_WALKING.get();
        for (int i = 0; i < walkTicks - 1; i++) {
            walker.tickHappiness(Totopo.Activity.WALKING);
        }
        helper.assertTrue(walker.getHappiness() == 8, "No debería perder el punto antes de tiempo");
        walker.tickHappiness(Totopo.Activity.WALKING);
        helper.assertTrue(walker.getHappiness() == 7, "Debería perder un punto tras " + walkTicks + " ticks caminando (felicidad=" + walker.getHappiness() + ")");

        Totopo idle = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        idle.tameBy(owner);
        for (int i = 0; i < walkTicks; i++) {
            idle.tickHappiness(Totopo.Activity.IDLE);
        }
        helper.assertTrue(idle.getHappiness() == 8, "Quieto la felicidad baja más despacio que caminando");
        helper.succeed();
    }

    /** Los salvajes viven felices para siempre: no pierden felicidad y, si la tenían baja, vuelven a 8. */
    @GameTest(template = "platform")
    public static void wildTotopoStaysHappyForever(GameTestHelper helper) {
        Totopo wild = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        for (int i = 0; i < Config.HAPPINESS_TICKS_PER_POINT_WALKING.get() * 3; i++) {
            wild.tickHappiness(Totopo.Activity.WALKING);
        }
        helper.assertTrue(wild.getHappiness() == Totopo.MAX_HAPPINESS, "Un totopo salvaje no debería perder felicidad");
        wild.setHappiness(1);
        wild.tickHappiness(Totopo.Activity.IDLE);
        helper.assertTrue(wild.getHappiness() == Totopo.MAX_HAPPINESS && !wild.wantsToSing(),
                "Un totopo salvaje vuelve a estar feliz y no quiere cantar");
        helper.succeed();
    }

    /** Quiere cantar al bajar a 2 y no deja de querer hasta volver a 8. */
    @GameTest(template = "platform")
    public static void lowHappinessMakesTotopoWantToSingUntilFull(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        int threshold = Config.HAPPINESS_SING_THRESHOLD.get();
        totopo.setHappiness(threshold + 1);
        helper.assertTrue(!totopo.wantsToSing(), "Por encima del umbral todavía no quiere cantar");
        totopo.addHappiness(-1);
        helper.assertTrue(totopo.wantsToSing(), "Con felicidad " + threshold + " debería querer cantar");
        totopo.setHappiness(Totopo.MAX_HAPPINESS - 1);
        helper.assertTrue(totopo.wantsToSing(), "Sigue queriendo cantar hasta tener la felicidad al máximo");
        totopo.addHappiness(5);
        helper.assertTrue(totopo.getHappiness() == Totopo.MAX_HAPPINESS, "La felicidad no pasa de 8");
        helper.assertTrue(!totopo.wantsToSing(), "Con la felicidad al máximo deja de querer cantar");
        totopo.setHappiness(-3);
        helper.assertTrue(totopo.getHappiness() == 0, "La felicidad no baja de 0");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void happyTotopoWalksLongerBeforeTiring(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        int happyMax = totopo.getMaxFatigue();
        totopo.setHappiness(1);
        int sadMax = totopo.getMaxFatigue();
        helper.assertTrue(happyMax > sadMax, "Feliz debería aguantar más caminando (feliz=" + happyMax + ", triste=" + sadMax + ")");
        for (int i = 0; i < sadMax; i++) {
            totopo.tickFatigue(true);
        }
        helper.assertTrue(totopo.isTired(), "Triste debería cansarse a los " + sadMax + " ticks");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void happinessIsSaved(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setHappiness(2);
        totopo.addHappiness(3);
        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(totopo.saveWithoutId(new CompoundTag()));
        helper.assertTrue(copy.getHappiness() == 5 && copy.wantsToSing(), "La felicidad y las ganas de cantar deberían guardarse en NBT");

        CompoundTag old = totopo.saveWithoutId(new CompoundTag());
        old.remove("Happiness");
        Totopo legacy = ModEntities.TOTOPO.get().create(helper.getLevel());
        legacy.load(old);
        helper.assertTrue(legacy.getHappiness() == Totopo.MAX_HAPPINESS, "Un totopo guardado sin felicidad empieza feliz");
        helper.succeed();
    }

    // ---------------------------------------------------------------- jetpack (Create Jetpack)

    private static ItemStack jetpack(int air) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("create_jetpack", "jetpack")));
        stack.set(AllDataComponents.BACKTANK_AIR, air);
        return stack;
    }

    @GameTest(template = "platform")
    public static void createJetpackIsATotopoJetpack(GameTestHelper helper) {
        helper.assertTrue(Totopo.isJetpack(jetpack(0)), "El jetpack de Create Jetpack debería estar en totopos:totopo_jetpacks");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void jetpackCanBePutOnAndTakenOff(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, jetpack(BacktankUtil.maxAirWithoutEnchants()));

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(Totopo.isJetpack(totopo.getJetpack()), "El totopo debería llevar el jetpack en el pecho");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "El jetpack debería salir de la mano del jugador");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getJetpack().isEmpty(), "Las tijeras deberían quitar el jetpack");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void hatComesOffBeforeJetpack(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.hat(TotopoHat.VAQUERO)));
        totopo.setItemSlot(EquipmentSlot.CHEST, jetpack(100));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getHat().isEmpty() && !totopo.getJetpack().isEmpty(), "Primero se quita el sombrero");
        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.getJetpack().isEmpty(), "Después el jetpack");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void jetpackWithAirActivatesFlight(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setItemSlot(EquipmentSlot.CHEST, jetpack(100));
        totopo.tickJetpack();
        helper.assertTrue(totopo.isJetpackActive(), "Con aire en el tanque debería pasar a modo vuelo");

        totopo.setItemSlot(EquipmentSlot.CHEST, jetpack(0));
        totopo.tickJetpack();
        helper.assertTrue(!totopo.isJetpackActive(), "Sin aire debería volver a caminar");
        helper.succeed();
    }

    @GameTest(template = "platform", timeoutTicks = 100)
    public static void flyingConsumesAir(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), new BlockPos(2, 4, 2));
        totopo.setItemSlot(EquipmentSlot.CHEST, jetpack(100));
        // Le pedimos volar hacia un punto en el aire (sin destino se posaría en el suelo).
        Vec3 sky = helper.absoluteVec(new Vec3(2.5, 6.0, 2.5));
        helper.onEachTick(() -> {
            if (totopo.isJetpackActive() && totopo.getNavigation().isDone()) {
                totopo.getNavigation().moveTo(sky.x, sky.y, sky.z, 1.0);
            }
        });
        helper.succeedWhen(() -> helper.assertTrue(BacktankUtil.getAir(totopo.getJetpack()) < 100,
                "Volando debería gastar aire (aire=" + BacktankUtil.getAir(totopo.getJetpack())
                        + ", activo=" + totopo.isJetpackActive() + ", suelo=" + totopo.onGround()
                        + ", ticks=" + totopo.tickCount + ", vivo=" + totopo.isAlive() + ")"));
    }

    @GameTest(template = "platform")
    public static void takeoffSoundPlaysOnceWhenLeavingTheGround(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        helper.assertTrue(!totopo.tickTakeoff(false, false), "Sin jetpack activo no suena al dejar el suelo");
        totopo.tickTakeoff(true, true);
        helper.assertTrue(totopo.tickTakeoff(true, false), "Debería sonar al despegar con el jetpack");
        helper.assertTrue(!totopo.tickTakeoff(true, false), "Volando no debería repetirse");
        // Un saltito justo después: aterriza y vuelve a despegar dentro de la espera.
        totopo.tickTakeoff(true, true);
        helper.assertTrue(!totopo.tickTakeoff(true, false), "Dentro de la espera no debería repetirse");
        int cooldown = Config.JETPACK_TAKEOFF_SOUND_COOLDOWN.get();
        for (int i = 0; i < cooldown; i++) {
            totopo.tickTakeoff(true, true);
        }
        helper.assertTrue(totopo.tickTakeoff(true, false), "Pasada la espera, un nuevo despegue vuelve a sonar");
        helper.succeed();
    }

    // ---------------------------------------------------------------- "arefy love"

    @GameTest(template = "platform")
    public static void arefyLoveNeedsBothLookingAtEachOther(GameTestHelper helper) {
        Vec3 totopo = new Vec3(0, 1.4, 0);
        Vec3 player = new Vec3(0, 1.6, 4);          // jugador 4 bloques al sur
        Vec3 south = new Vec3(0, 0, 1);
        Vec3 north = new Vec3(0, 0, -1);
        Vec3 east = new Vec3(1, 0, 0);
        helper.assertTrue(Totopo.isFacingEachOther(totopo, south, player, north), "Se miran de frente: debería sonar");
        helper.assertTrue(!Totopo.isFacingEachOther(totopo, east, player, north), "El totopo mira a otro lado: no suena");
        helper.assertTrue(!Totopo.isFacingEachOther(totopo, south, player, south), "El jugador le da la espalda: no suena");
        helper.assertTrue(!Totopo.isFacingEachOther(totopo, north, player, north), "El totopo le da la espalda: no suena");
        helper.succeed();
    }

    // ---------------------------------------------------------------- montar

    @GameTest(template = "platform")
    public static void emptyHandMountsTheTotopo(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.tameBy(player);

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getVehicle() == totopo, "Clic derecho con la mano vacía debería montar al totopo");
        helper.assertTrue(totopo.getControllingPassenger() == player, "El jinete debería controlar al totopo");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void sneakingWithEmptyHandDoesNotMount(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.tameBy(player);
        player.setShiftKeyDown(true);

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!player.isPassenger(), "Agachado (modo seguir) no debería montarlo");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void onlyTheOwnerCanMount(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.mobInteract(stranger, InteractionHand.MAIN_HAND);
        helper.assertTrue(!stranger.isPassenger(), "Un totopo salvaje no debería dejarse montar");

        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.tameBy(owner);
        totopo.mobInteract(stranger, InteractionHand.MAIN_HAND);
        helper.assertTrue(!stranger.isPassenger(), "El totopo de otro jugador no debería dejarse montar");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void followingTotopoIsNotMountedButSwitchedToAutonomous(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.tameBy(player);
        totopo.setFollowing(true);

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!totopo.isFollowing() && !player.isPassenger(), "El primer clic solo lo pasa a modo autónomo");
        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getVehicle() == totopo, "El segundo clic (ya autónomo) lo monta");
        helper.succeed();
    }

    // ---------------------------------------------------------------- domesticación

    @GameTest(template = "platform")
    public static void diamondTamesAWildTotopo(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 2));

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.isTame() && totopo.isOwner(player), "El diamante debería domesticarlo para ese jugador");
        helper.assertTrue(!totopo.isFollowing(), "Recién domesticado empieza en modo autónomo");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Debería gastar un diamante");

        totopo.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Ya domesticado no debería gastar más diamantes");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void ownerSwitchesBetweenFollowAndAutonomous(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.tameBy(owner);

        owner.setShiftKeyDown(true);
        totopo.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(totopo.isFollowing(), "Shift + clic derecho debería activar el modo seguir");

        owner.setShiftKeyDown(false);
        totopo.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(!totopo.isFollowing() && totopo.isTame(), "Clic derecho lo pasa a autónomo sin dejar de ser suyo");

        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        stranger.setShiftKeyDown(true);
        totopo.mobInteract(stranger, InteractionHand.MAIN_HAND);
        helper.assertTrue(!totopo.isFollowing(), "Otro jugador no debería poder darle órdenes");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void wildTotopoCannotFollow(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setFollowing(true);
        helper.assertTrue(!totopo.isFollowing(), "Un totopo salvaje no tiene modo seguir");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void tamingAndModeAreSaved(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        totopo.tameBy(owner);
        totopo.setFollowing(true);
        CompoundTag tag = totopo.saveWithoutId(new CompoundTag());

        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(tag);
        helper.assertTrue(copy.isOwner(owner) && copy.isFollowing(), "Dueño y modo seguir deberían guardarse en NBT");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void strangerCannotTakeEquipmentFromATamedTotopo(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.hat(TotopoHat.VAQUERO)));
        totopo.tameBy(helper.makeMockPlayer(GameType.SURVIVAL));
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        stranger.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));

        totopo.mobInteract(stranger, InteractionHand.MAIN_HAND);
        helper.assertTrue(!totopo.getHat().isEmpty(), "Solo el dueño debería poder quitarle el sombrero");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void riddenJumpTakesOffOnlyWithJetpack(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        // Sin jetpack: salto normal en el suelo, sin volar.
        helper.assertTrue(totopo.tickRiddenFlight(false, true, 1), "Sin jetpack, el salto debería ser un salto normal");
        helper.assertTrue(!totopo.isRiddenFlying(), "Sin jetpack no debería volar");
        // Con jetpack: el salto despega y sigue volando aunque suelte la tecla (flota).
        helper.assertTrue(!totopo.tickRiddenFlight(true, true, 1), "Con jetpack no salta: despega");
        helper.assertTrue(totopo.isRiddenFlying(), "Con jetpack, el salto debería despegar");
        totopo.tickRiddenFlight(true, false, 0);
        helper.assertTrue(totopo.isRiddenFlying(), "En el aire sin tocar nada debería seguir volando (flotando)");
        totopo.tickRiddenFlight(true, false, -1);
        helper.assertTrue(totopo.isRiddenFlying(), "Bajando sigue volando");
        totopo.tickRiddenFlight(true, true, 0);
        helper.assertTrue(!totopo.isRiddenFlying(), "Al tocar el suelo deja de volar");
        // Si se acaba el aire en pleno vuelo, cae.
        totopo.tickRiddenFlight(true, true, 1);
        totopo.tickRiddenFlight(false, false, 1);
        helper.assertTrue(!totopo.isRiddenFlying(), "Sin aire deja de volar");
        helper.succeed();
    }

    @GameTest(template = "platform")
    public static void jetpackIsSaved(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        totopo.setItemSlot(EquipmentSlot.CHEST, jetpack(321));
        Totopo copy = ModEntities.TOTOPO.get().create(helper.getLevel());
        copy.load(totopo.saveWithoutId(new CompoundTag()));
        helper.assertTrue(Totopo.isJetpack(copy.getJetpack()) && BacktankUtil.getAir(copy.getJetpack()) == 321,
                "El jetpack y su aire deberían guardarse en NBT");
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

    // ---------------------------------------------------------------- placaje astral

    @GameTest(template = "platform")
    public static void tackleNeverTargetsPlayersCreepersOrTotopos(GameTestHelper helper) {
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), SPOT);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(!totopo.isValidTackleTarget(player), "Nunca debería atacar a un jugador");
        helper.assertTrue(!totopo.isValidTackleTarget(helper.spawn(EntityType.CREEPER, 0, 1, 0)), "Ni a un creeper");
        helper.assertTrue(!totopo.isValidTackleTarget(helper.spawn(ModEntities.GREEN_TOTOPO.get(), 4, 1, 0)), "Ni a un totopo verde");
        helper.assertTrue(!totopo.isValidTackleTarget(helper.spawn(ModEntities.TOTOPO.get(), 0, 1, 4)), "Ni a otro totopo");
        helper.assertTrue(totopo.isValidTackleTarget(helper.spawn(EntityType.ZOMBIE, 4, 1, 4)), "A un zombi sí");

        totopo.setTarget(player);
        helper.assertTrue(totopo.getTarget() == null, "setTarget debería rechazar a un jugador");
        helper.succeed();
    }

    @GameTest(template = "platform", timeoutTicks = 100)
    public static void tackleChargesInPlaceThenHitsTheEnemy(GameTestHelper helper) {
        // y = 2: el marco de pruebas coloca la plataforma una casilla más arriba (su piedra queda en y = 1).
        Totopo totopo = helper.spawn(ModEntities.TOTOPO.get(), new BlockPos(0, 2, 2));
        // Vindicador sin IA: no se mueve ni se quema con el sol (así solo le baja la vida el placaje).
        Mob enemy = helper.spawn(EntityType.VINDICATOR, new BlockPos(4, 2, 2));
        enemy.setNoAi(true);
        float fullHealth = enemy.getHealth();
        totopo.setTarget(enemy);
        Vec3 start = totopo.position();

        helper.startSequence()
                .thenExecuteAfter(Config.TACKLE_WIND_UP_TICKS.get() / 2, () -> {
                    helper.assertTrue(totopo.getTacklePhase() == AstralTackleGoal.Phase.WIND_UP,
                            "A mitad de la carga debería estar cargando, no " + totopo.getTacklePhase());
                    helper.assertTrue(totopo.position().subtract(start).horizontalDistance() < 0.1,
                            "Mientras carga debería quedarse en su sitio");
                    helper.assertTrue(enemy.getHealth() == fullHealth, "Aún no debería haberle hecho daño");
                })
                .thenWaitUntil(() -> helper.assertTrue(enemy.getHealth() < fullHealth, "El placaje debería hacerle daño"))
                .thenSucceed();
    }

    private static boolean spawnsIn(GameTestHelper helper, ResourceKey<Biome> biome) {
        return spawnsIn(helper, biome, MobCategory.CREATURE, ModEntities.TOTOPO.get());
    }

    private static boolean spawnsIn(GameTestHelper helper, ResourceKey<Biome> biome, MobCategory category, EntityType<?> type) {
        return helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(biome).value()
                .getMobSettings().getMobs(category).unwrap().stream()
                .anyMatch(data -> data.type == type);
    }
    // ---------------------------------------------------------------- totopo mic
    // Cada prueba en su propio batch: la canción llama a los totopos a 32 bloques y las pruebas de un mismo
    // batch se colocan más cerca que eso.

    /** Micrófono en (2, 2, 0) mirando al sur: el que canta se pone en (2.5, 2, 2.35). */
    private static final BlockPos MIC = new BlockPos(2, 2, 0);

    private static TotopoMicBlockEntity placeMic(GameTestHelper helper) {
        helper.setBlock(MIC, ModBlocks.TOTOPO_MIC.get().defaultBlockState().setValue(TotopoMicBlock.FACING, Direction.SOUTH));
        return helper.getBlockEntity(MIC);
    }

    private static Vec3 relative(GameTestHelper helper, Vec3 absolute) {
        return absolute.subtract(Vec3.atLowerCornerOf(helper.absolutePos(BlockPos.ZERO)));
    }

    /** Domesticado, triste y delante del micrófono: lo ocupa y empieza la canción. */
    private static Totopo sadSinger(GameTestHelper helper, TotopoMicBlockEntity mic) {
        Totopo singer = helper.spawn(ModEntities.TOTOPO.get(), relative(helper, mic.singerSpot()));
        singer.tameBy(helper.makeMockPlayer(GameType.SURVIVAL));
        singer.setHappiness(2);
        return singer;
    }

    @GameTest(template = "platform", batch = "mic_sing", timeoutTicks = 100)
    public static void sadTamedTotopoSingsAtMic(GameTestHelper helper) {
        TotopoMicBlockEntity mic = placeMic(helper);
        Totopo singer = sadSinger(helper, mic);
        helper.succeedWhen(() -> {
            helper.assertTrue(mic.isPlaying(), "Debería sonar la canción");
            helper.assertTrue(singer.getMicRole() == Totopo.MicRole.SINGING && mic.isSinger(singer),
                    "El totopo debería estar cantando en el micrófono");
        });
    }

    @GameTest(template = "platform", batch = "mic_happy", timeoutTicks = 60)
    public static void happyTotopoDoesNotSing(GameTestHelper helper) {
        TotopoMicBlockEntity mic = placeMic(helper);
        Totopo happy = helper.spawn(ModEntities.TOTOPO.get(), relative(helper, mic.singerSpot()));
        happy.tameBy(helper.makeMockPlayer(GameType.SURVIVAL));
        helper.runAfterDelay(50, () -> {
            helper.assertTrue(!mic.isPlaying() && happy.getMicRole() == Totopo.MicRole.NONE,
                    "Un totopo feliz no debería ponerse a cantar");
            helper.succeed();
        });
    }

    /** Cada reparto da +1; con todos al máximo la canción se acaba y el que cantaba deja el micrófono. */
    @GameTest(template = "platform", batch = "mic_end", timeoutTicks = 100)
    public static void songEndsWhenEveryoneIsHappy(GameTestHelper helper) {
        TotopoMicBlockEntity mic = placeMic(helper);
        Totopo singer = sadSinger(helper, mic);
        helper.succeedWhen(() -> {
            if (mic.isPlaying() && singer.getHappiness() < Totopo.MAX_HAPPINESS) {
                mic.giveHappiness();
            }
            helper.assertTrue(singer.getHappiness() == Totopo.MAX_HAPPINESS, "El que canta debería llegar a felicidad 8");
            helper.assertTrue(!mic.isPlaying(), "Con todos felices la canción debería acabarse");
            helper.assertTrue(singer.getMicRole() == Totopo.MicRole.NONE && !singer.wantsToSing(),
                    "El totopo debería dejar el micrófono sin ganas de cantar");
        });
    }

    /** Otro totopo (salvaje) va a su hueco del corro, a 2 bloques del que canta, y baila. */
    @GameTest(template = "platform", batch = "mic_dance", timeoutTicks = 200)
    public static void otherTotopoDancesAroundSinger(GameTestHelper helper) {
        TotopoMicBlockEntity mic = placeMic(helper);
        Totopo singer = sadSinger(helper, mic);
        Totopo dancer = helper.spawn(ModEntities.TOTOPO.get(), new Vec3(1.5, 2.0, 4.0));
        helper.succeedWhen(() -> {
            helper.assertTrue(dancer.getMicRole() == Totopo.MicRole.DANCING, "El otro totopo debería estar bailando");
            helper.assertTrue(mic.activeDancers().contains(dancer), "El micrófono debería contarlo entre los que bailan");
            double toSinger = dancer.position().subtract(singer.position()).horizontalDistance();
            helper.assertTrue(Math.abs(toSinger - 2.0) < 0.8, "Debería bailar a unos 2 bloques del que canta (está a " + toSinger + ")");
        });
    }

    /** Los huecos del corro no se encimen, quedan a 2 bloques (o en anillos más afuera) y dejan libre el micrófono. */
    @GameTest(template = "platform")
    public static void danceSpotsFormARing(GameTestHelper helper) {
        Vec3 singer = new Vec3(0.0, 0.0, 0.0);
        Vec3 mic = new Vec3(0.0, 0.0, -TotopoMicBlockEntity.SINGER_DISTANCE);
        List<Vec3> spots = new ArrayList<>();
        for (int slot = 0; slot < 20; slot++) {
            Vec3 spot = TotopoMicBlockEntity.danceSpot(singer, mic, slot, 2.0);
            helper.assertTrue(spot.distanceTo(singer) >= 2.0 - 1.0E-6, "Hueco " + slot + " demasiado cerca del que canta");
            helper.assertTrue(spot.distanceTo(mic) >= 1.5, "Hueco " + slot + " encima del micrófono");
            for (Vec3 other : spots) {
                helper.assertTrue(spot.distanceTo(other) >= 1.6, "Hueco " + slot + " encimado con otro");
            }
            spots.add(spot);
        }
        helper.assertTrue(Math.abs(spots.get(0).distanceTo(singer) - 2.0) < 1.0E-6, "El primer anillo debería estar a 2 bloques");
        helper.assertTrue(spots.get(0).z > 0.0, "El primer hueco queda detrás del que canta, lejos del micrófono");
        helper.succeed();
    }

    /** Antes del bombo nadie pisa; luego cada golpe cae con una pata, alternando derecha e izquierda. */
    @GameTest(template = "platform")
    public static void stompAlternatesLegsOnEachKick(GameTestHelper helper) {
        float[] kicks = CoverVuelvo.KICKS;
        helper.assertTrue(kicks.length > 100 && kicks[0] > 50.0F, "El bombo entra pasado el minuto");
        helper.assertTrue(Stomp.legLift(10.0F, Stomp.RIGHT) == 0.0F && Stomp.legLift(10.0F, Stomp.LEFT) == 0.0F,
                "Antes del bombo no debería pisar");
        for (int i = 0; i < 6; i++) {
            int leg = Stomp.legForKick(i);
            int other = 1 - leg;
            float before = kicks[i] - 0.06F;
            helper.assertTrue(Stomp.legLift(before, leg) > 0.2F, "Antes del golpe " + i + " debería levantar la pata " + leg);
            helper.assertTrue(Stomp.legLift(before, other) == 0.0F, "Antes del golpe " + i + " la otra pata va apoyada");
            helper.assertTrue(Stomp.legLift(kicks[i] + 0.001F, leg) == 0.0F, "En el golpe " + i + " la pata ya cayó");
            helper.assertTrue(Stomp.impact(kicks[i] + 0.01F) > 0.5F, "El golpe " + i + " hace rebotar al totopo");
        }
        helper.assertTrue(Stomp.legForKick(0) != Stomp.legForKick(1), "Golpes seguidos usan patas distintas");
        helper.succeed();
    }
}
