package com.totopos.funworld.entity;

import java.util.EnumSet;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.block.TotopoMicBlockEntity;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Cuando un totopo canta en un totopo mic, los demás totopos a {@code mic.callRadius} bloques o menos (salvajes
 * o domesticados) van a bailar: cada uno toma un hueco del corro alrededor del que canta
 * ({@link TotopoMicBlockEntity#danceSpot}), se queda mirándolo y pisa con las patas delanteras al ritmo del
 * bombo (la animación es de cliente: {@code TotopoModel} con {@link com.totopos.funworld.song.Stomp}).
 * Mientras baila, el micrófono le da felicidad.
 */
public class DanceAtMicGoal extends Goal {
    private static final double DIRECT_DISTANCE = 2.5;
    private static final double ARRIVE_DISTANCE = 0.4;
    /** Ya bailando, si lo empujan más de esto vuelve a su hueco. */
    private static final double DRIFT_DISTANCE = 1.0;

    private final Totopo totopo;
    @Nullable
    private TotopoMicBlockEntity mic;
    private int slot;
    private int recalcPath;

    public DanceAtMicGoal(Totopo totopo) {
        this.totopo = totopo;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if ((this.totopo.tickCount + this.totopo.getId()) % 20 != 0 || !this.totopo.canGoToMic()) {
            return false;
        }
        for (TotopoMicBlockEntity near : TotopoMicBlockEntity.findNear(this.totopo.level(), this.totopo.position(),
                Config.MIC_CALL_RADIUS.get())) {
            if (near.isPlaying() && !near.isSinger(this.totopo)) {
                this.mic = near;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        this.slot = this.mic.joinDance(this.totopo);
        this.recalcPath = 0;
        this.totopo.setMic(this.mic.getBlockPos(), Totopo.MicRole.NONE);
    }

    @Override
    public boolean canContinueToUse() {
        return this.mic != null && !this.mic.isRemoved() && this.mic.isPlaying() && this.totopo.canGoToMic();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        TotopoMicBlockEntity mic = this.mic;
        Vec3 spot = mic.danceSpot(this.slot);
        double distance = this.totopo.position().subtract(spot).horizontalDistance();
        boolean dancing = this.totopo.getMicRole() == Totopo.MicRole.DANCING;
        if (distance < ARRIVE_DISTANCE || dancing && distance < DRIFT_DISTANCE) {
            if (!dancing) {
                this.totopo.setMic(mic.getBlockPos(), Totopo.MicRole.DANCING);
            }
            this.totopo.getNavigation().stop();
            this.totopo.faceTowards(mic.singerSpot());
            Vec3 singer = mic.singerSpot();
            this.totopo.getLookControl().setLookAt(singer.x, singer.y + 1.0, singer.z);
            return;
        }
        if (dancing) {
            this.totopo.setMic(mic.getBlockPos(), Totopo.MicRole.NONE);
        }
        boolean recalc = --this.recalcPath <= 0;
        if (recalc) {
            this.recalcPath = 10;
        }
        this.totopo.walkTowards(spot, distance < DIRECT_DISTANCE, recalc);
    }

    @Override
    public void stop() {
        if (this.mic != null) {
            this.mic.leaveDance(this.totopo);
        }
        this.mic = null;
        this.totopo.setMic(null, Totopo.MicRole.NONE);
        this.totopo.getNavigation().stop();
    }
}
