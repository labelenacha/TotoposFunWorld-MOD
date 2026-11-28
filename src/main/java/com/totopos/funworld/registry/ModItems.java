package com.totopos.funworld.registry;

import java.util.EnumMap;
import java.util.Map;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.HatItem;
import com.totopos.funworld.item.TotopoHat;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TotoposMod.MODID);

    /** Huevo generador: gris totopo con manchas naranjas (el color de la boca). */
    public static final DeferredItem<DeferredSpawnEggItem> TOTOPO_SPAWN_EGG = ITEMS.registerItem("totopo_spawn_egg",
            props -> new DeferredSpawnEggItem(ModEntities.TOTOPO, 0xAABAC4, 0xD67630, props));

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
