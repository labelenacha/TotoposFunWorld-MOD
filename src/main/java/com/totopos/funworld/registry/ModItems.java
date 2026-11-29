package com.totopos.funworld.registry;

import java.util.EnumMap;
import java.util.Map;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.HatItem;
import com.totopos.funworld.item.TotopoHat;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TotoposMod.MODID);

    /** Huevo generador: gris totopo con manchas naranjas (el color de la boca). */
    public static final DeferredItem<DeferredSpawnEggItem> TOTOPO_SPAWN_EGG = ITEMS.registerItem("totopo_spawn_egg",
            props -> new DeferredSpawnEggItem(ModEntities.TOTOPO, 0xAABAC4, 0xD67630, props));

    /** Huevo del totopo verde: verde lima con manchas azules (sus colores tie-dye). */
    public static final DeferredItem<DeferredSpawnEggItem> GREEN_TOTOPO_SPAWN_EGG = ITEMS.registerItem("green_totopo_spawn_egg",
            props -> new DeferredSpawnEggItem(ModEntities.GREEN_TOTOPO, 0x76CC56, 0x5492CC, props));

    /** El totopo mic como objeto (se coloca como bloque). */
    public static final DeferredItem<BlockItem> TOTOPO_MIC = ITEMS.registerSimpleBlockItem("totopo_mic", ModBlocks.TOTOPO_MIC);

    private static final Map<TotopoHat, DeferredItem<HatItem>> HATS = new EnumMap<>(TotopoHat.class);

    static {
        for (TotopoHat hat : TotopoHat.values()) {
            HATS.put(hat, ITEMS.registerItem("hat_" + hat.id(),
                    props -> new HatItem(hat, props), new Item.Properties().stacksTo(1)));
        }
    }

    public static HatItem hat(TotopoHat hat) {
        return HATS.get(hat).get();
    }

    private ModItems() {}
}
