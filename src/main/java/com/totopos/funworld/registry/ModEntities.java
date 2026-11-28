package com.totopos.funworld.registry;

import java.util.function.Supplier;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.entity.GreenTotopo;
import com.totopos.funworld.entity.Totopo;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, TotoposMod.MODID);

    // Caja de colisión: el modelo mide ~1.5 bloques de largo y ~1.7 de alto (hasta la cabeza).
    public static final Supplier<EntityType<Totopo>> TOTOPO = ENTITY_TYPES.register("totopo",
            () -> EntityType.Builder.of(Totopo::new, MobCategory.CREATURE)
                    .sized(1.25F, 1.7F)
                    .eyeHeight(1.4F)
                    // Asiento del jinete: sobre el lomo, delante del jetpack (+z = hacia la cabeza).
                    .passengerAttachments(new Vec3(0.0, 1.2, 0.3))
                    .clientTrackingRange(10)
                    .build("totopo"));

    /** Mismo cuerpo que el totopo, pero hostil como un creeper (por eso es MONSTER). */
    public static final Supplier<EntityType<GreenTotopo>> GREEN_TOTOPO = ENTITY_TYPES.register("green_totopo",
            () -> EntityType.Builder.of(GreenTotopo::new, MobCategory.MONSTER)
                    .sized(1.25F, 1.7F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(8)
                    .build("green_totopo"));

    private ModEntities() {}
}
