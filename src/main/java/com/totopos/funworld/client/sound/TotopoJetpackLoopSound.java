package com.totopos.funworld.client.sound;

import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.registry.ModSounds;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Zumbido del jetpack en bucle mientras el totopo vuela. Sigue al totopo y hace crossfade:
 * <ul>
 *   <li>con el despegue: arranca {@link #FADE_IN} ticks antes de que acabe el sonido de despegue
 *       (~2 s) y sube con un fundido de igual potencia mientras el despegue se apaga;</li>
 *   <li>entre vueltas del bucle: el propio .ogg ya tiene el final fundido sobre el principio
 *       (0,5 s, curva qsin), así que la repetición no se nota;</li>
 *   <li>al aterrizar: baja con un fundido de {@link #FADE_OUT} ticks en vez de cortarse.</li>
 * </ul>
 */
public class TotopoJetpackLoopSound extends AbstractTickableSoundInstance {
    /** Duración del sonido de despegue (jetpack_takeoff.ogg ≈ 2,04 s). */
    private static final int TAKEOFF_TICKS = 41;
    private static final int FADE_IN = 10;
    private static final int FADE_OUT = 8;
    /** Ticks en el aire a los que arranca el bucle: encimado con el final del despegue. */
    public static final int START_AIR_TICKS = TAKEOFF_TICKS - FADE_IN;
    private static final float MAX_VOLUME = 0.7F;

    private final Totopo totopo;
    private int fadeInTicks;
    private int fadeOutTicks = -1;

    public TotopoJetpackLoopSound(Totopo totopo) {
        super(ModSounds.TOTOPO_JETPACK_LOOP.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.totopo = totopo;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.x = totopo.getX();
        this.y = totopo.getY();
        this.z = totopo.getZ();
    }

    /** Arranca en silencio y sube con el fundido (si no, el motor de sonido lo descartaría). */
    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.totopo.isRemoved()) {
            this.stop();
            return;
        }
        this.x = this.totopo.getX();
        this.y = this.totopo.getY();
        this.z = this.totopo.getZ();

        if (this.fadeOutTicks < 0 && this.totopo.getJetpackAirTicks() == 0) {
            this.fadeOutTicks = 0;   // aterrizó (o se quedó sin aire)
        }
        if (this.fadeOutTicks >= 0) {
            this.fadeOutTicks++;
            float t = Math.min(1.0F, (float) this.fadeOutTicks / FADE_OUT);
            this.volume = this.fadedInVolume() * Mth.cos(t * Mth.HALF_PI);
            if (this.fadeOutTicks >= FADE_OUT) {
                this.stop();
            }
        } else {
            this.fadeInTicks++;
            this.volume = this.fadedInVolume();
        }
    }

    /** Volumen del fundido de entrada (igual potencia: seno de 0 a 90°). */
    private float fadedInVolume() {
        float t = Math.min(1.0F, (float) this.fadeInTicks / FADE_IN);
        return MAX_VOLUME * Mth.sin(t * Mth.HALF_PI);
    }

    /** Evento de tick de entidad (cliente): arranca un bucle por vuelo, a los START_AIR_TICKS en el aire. */
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Totopo totopo && totopo.level().isClientSide
                && totopo.getJetpackAirTicks() == START_AIR_TICKS) {
            Minecraft.getInstance().getSoundManager().play(new TotopoJetpackLoopSound(totopo));
        }
    }
}
