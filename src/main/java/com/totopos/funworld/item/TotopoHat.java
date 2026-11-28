package com.totopos.funworld.item;

import com.totopos.funworld.TotoposMod;

import net.minecraft.resources.ResourceLocation;

/**
 * Sombreros que puede llevar un totopo. Cada uno tiene su modelo 3D
 * (totopos/modelos/hat_&lt;id&gt;.bbmodel) y su textura de entidad.
 */
public enum TotopoHat {
    VAQUERO("vaquero"),
    MEXICANO("mexicano"),
    CAPITAN("capitan"),
    PALOMITAS("palomitas");

    private final String id;
    private final ResourceLocation texture;

    TotopoHat(String id) {
        this.id = id;
        this.texture = ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "textures/entity/totopo/hat/" + id + ".png");
    }

    public String id() {
        return id;
    }

    /** Textura que usa el modelo del sombrero sobre el totopo. */
    public ResourceLocation texture() {
        return texture;
    }
}
