package com.totopos.funworld.registry;

import com.totopos.funworld.TotoposMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    /** Jetpacks que el totopo puede llevar en el pecho (los de Create Jetpack). */
    public static final TagKey<Item> TOTOPO_JETPACKS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "totopo_jetpacks"));

    private ModTags() {}
}
