package com.totopos.funworld.registry;

import java.util.function.Supplier;

import com.totopos.funworld.TotoposMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sonidos del mod. Los archivos y sus variantes se declaran en assets/totopos/sounds.json. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, TotoposMod.MODID);

    /** Una pisada (7 variantes cortadas de totopo_foot_movement.mp3). */
    public static final Supplier<SoundEvent> TOTOPO_STEP = register("entity.totopo.step");
    /** Jadeo de cansancio (totopo_exhaust.mp3). */
    public static final Supplier<SoundEvent> TOTOPO_EXHAUST = register("entity.totopo.exhaust");
    /** Despegue del jetpack (totopo_jetpak_start.mp3, sin el silencio inicial). */
    public static final Supplier<SoundEvent> TOTOPO_JETPACK_TAKEOFF = register("entity.totopo.jetpack_takeoff");

    private static Supplier<SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private ModSounds() {}
}
