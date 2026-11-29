package com.totopos.funworld.registry;

import java.util.function.Supplier;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.block.TotopoMicBlock;
import com.totopos.funworld.block.TotopoMicBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Bloques del mod y sus block entities. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TotoposMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TotoposMod.MODID);

    /** El totopo mic: micrófono con atril donde canta un totopo (modelo de totopo_mic.bbmodel). */
    public static final DeferredBlock<TotopoMicBlock> TOTOPO_MIC = BLOCKS.register("totopo_mic",
            () -> new TotopoMicBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.0F)
                    .sound(SoundType.LANTERN)
                    .noOcclusion()));

    @SuppressWarnings("DataFlowIssue")   // build(null): sin data fixer, como todos los mods
    public static final Supplier<BlockEntityType<TotopoMicBlockEntity>> TOTOPO_MIC_ENTITY = BLOCK_ENTITIES.register("totopo_mic",
            () -> BlockEntityType.Builder.of(TotopoMicBlockEntity::new, TOTOPO_MIC.get()).build(null));

    private ModBlocks() {}
}
