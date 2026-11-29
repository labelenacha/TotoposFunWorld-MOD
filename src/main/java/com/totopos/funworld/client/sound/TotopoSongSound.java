package com.totopos.funworld.client.sound;

import com.totopos.funworld.block.TotopoMicBlockEntity;
import com.totopos.funworld.registry.ModSounds;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * La canción del totopo mic, sonando desde el micrófono (se oye hasta 48 bloques: attenuation_distance en
 * sounds.json; va con el volumen de "Tocadiscos/Bloques musicales"). Cuando el micrófono deja de sonar, o
 * vuelve a empezar la canción, esta se apaga con un fundido corto.
 */
public class TotopoSongSound extends AbstractTickableSoundInstance {
    private static final int FADE_OUT = 20;

    private final TotopoMicBlockEntity mic;
    private final int songId;
    private int fadeOutTicks = -1;

    private TotopoSongSound(TotopoMicBlockEntity mic) {
        super(ModSounds.COVER_VUELVO.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.mic = mic;
        this.songId = mic.getClientSongId();
        Vec3 head = mic.head();
        this.x = head.x;
        this.y = head.y;
        this.z = head.z;
        this.looping = false;
        this.volume = 1.0F;
    }

    @Override
    public void tick() {
        if (this.fadeOutTicks < 0 && (this.mic.isRemoved() || this.mic.getClientSongId() != this.songId)) {
            this.fadeOutTicks = 0;
        }
        if (this.fadeOutTicks >= 0) {
            this.fadeOutTicks++;
            this.volume = Mth.cos(Math.min(1.0F, (float) this.fadeOutTicks / FADE_OUT) * Mth.HALF_PI);
            if (this.fadeOutTicks >= FADE_OUT) {
                this.stop();
            }
        }
    }

    /** Lo llama el micrófono (cliente) al empezar una canción. La música de fondo se calla para no encimarse. */
    public static void start(TotopoMicBlockEntity mic) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(new TotopoSongSound(mic));
    }
}
