package com.totopos.funworld.entity;

import com.totopos.funworld.TotoposMod;

import net.minecraft.resources.ResourceLocation;

/**
 * Variantes de cuerpo del totopo. Solo cambian la textura: los sombreros son equipo aparte
 * (ver {@link com.totopos.funworld.item.TotopoHat}).
 */
public enum TotopoVariant {
    CLASICO("clasico", 3),
    VERDE("verde", 1);

    private final String id;
    /** Peso relativo al aparecer de forma natural. */
    private final int weight;
    private final ResourceLocation texture;

    TotopoVariant(String id, int weight) {
        this.id = id;
        this.weight = weight;
        this.texture = ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "textures/entity/totopo/" + id + ".png");
    }

    public String id() {
        return id;
    }

    public int weight() {
        return weight;
    }

    public ResourceLocation texture() {
        return texture;
    }

    public static TotopoVariant byId(String id) {
        for (TotopoVariant v : values()) {
            if (v.id.equals(id)) {
                return v;
            }
        }
        return CLASICO;
    }

    public static TotopoVariant byOrdinal(int ordinal) {
        TotopoVariant[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : CLASICO;
    }
}
