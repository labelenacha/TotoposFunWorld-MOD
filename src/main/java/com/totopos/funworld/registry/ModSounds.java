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

    /** Una pisada: 15 variantes (step1-7 de totopo_foot_movement, step8-12 de totopo_move_2, step13-15 de totopo_move_3). */
    public static final Supplier<SoundEvent> TOTOPO_STEP = register("entity.totopo.step");
    /** Jadeo de cansancio (totopo_exhaust.mp3). */
    public static final Supplier<SoundEvent> TOTOPO_EXHAUST = register("entity.totopo.exhaust");
    /** Despegue del jetpack (totopo_jetpak_start.mp3, sin el silencio inicial). */
    public static final Supplier<SoundEvent> TOTOPO_JETPACK_TAKEOFF = register("entity.totopo.jetpack_takeoff");
    /** Jetpack en vuelo, en bucle (totopo_jetpak_continue.mp3 con el final fundido sobre el principio). */
    public static final Supplier<SoundEvent> TOTOPO_JETPACK_LOOP = register("entity.totopo.jetpack_loop");
    /** "Arefy love": cuando el totopo y el jugador se miran de frente (2 variantes). */
    public static final Supplier<SoundEvent> TOTOPO_AREFY_LOVE = register("entity.totopo.arefy_love");
    /** Carga del placaje astral (totopo_charge.mp3, sin el silencio inicial). */
    public static final Supplier<SoundEvent> TOTOPO_CHARGE = register("entity.totopo.charge");
    /** Placaje astral al deslizarse (totopo_attack.mp3, sin silencios al principio y al final). */
    public static final Supplier<SoundEvent> TOTOPO_ATTACK = register("entity.totopo.attack");

    /** La canción del totopo mic: cover de "Vuelvo" (cover_vuelvo.mp3), en streaming y mono para oírse desde el micrófono. */
    public static final Supplier<SoundEvent> COVER_VUELVO = register("music.cover_vuelvo");

    private static Supplier<SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private ModSounds() {}
}
