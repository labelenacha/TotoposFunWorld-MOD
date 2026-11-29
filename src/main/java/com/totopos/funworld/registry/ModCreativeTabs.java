package com.totopos.funworld.registry;

import java.util.function.Supplier;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.item.TotopoHat;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Pestaña "Totopos" del inventario creativo. */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TotoposMod.MODID);

    public static final Supplier<CreativeModeTab> TOTOPOS = TABS.register("totopos", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.totopos"))
            .icon(() -> new ItemStack(ModItems.TOTOPO_SPAWN_EGG.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.TOTOPO_SPAWN_EGG.get());
                output.accept(ModItems.GREEN_TOTOPO_SPAWN_EGG.get());
                for (TotopoHat hat : TotopoHat.values()) {
                    output.accept(ModItems.hat(hat));
                }
                output.accept(ModItems.TOTOPO_MIC.get());
            })
            .build());

    private ModCreativeTabs() {}
}
