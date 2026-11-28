package com.totopos.funworld.client.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.TotopoHat;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

public final class ModModelLayers {
    public static final ModelLayerLocation TOTOPO = new ModelLayerLocation(id("totopo"), "main");

    public static final Map<TotopoHat, ModelLayerLocation> HATS = new EnumMap<>(TotopoHat.class);
    public static final Map<TotopoHat, Supplier<LayerDefinition>> HAT_DEFINITIONS = new EnumMap<>(TotopoHat.class);

    static {
        for (TotopoHat hat : TotopoHat.values()) {
            HATS.put(hat, new ModelLayerLocation(id("totopo"), "hat_" + hat.id()));
        }
        HAT_DEFINITIONS.put(TotopoHat.VAQUERO, TotopoMeshes::createHatVaqueroLayer);
        HAT_DEFINITIONS.put(TotopoHat.MEXICANO, TotopoMeshes::createHatMexicanoLayer);
        HAT_DEFINITIONS.put(TotopoHat.CAPITAN, TotopoMeshes::createHatCapitanLayer);
        HAT_DEFINITIONS.put(TotopoHat.PALOMITAS, TotopoMeshes::createHatPalomitasLayer);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, path);
    }

    private ModModelLayers() {}
}
