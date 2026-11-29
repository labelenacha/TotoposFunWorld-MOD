package com.totopos.funworld.entity;

import java.util.EnumSet;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.block.TotopoMicBlockEntity;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Un totopo domesticado que quiere cantar ({@link Totopo#wantsToSing}) va al totopo mic libre más cercano
 * (a {@code mic.searchRadius} bloques o menos), se pone delante con el pico en el micrófono y canta: el
 * micrófono hace sonar la canción y reparte felicidad hasta que todos están felices.
 * Si ya suena otro micrófono cerca, prefiere ir a bailar ({@link DanceAtMicGoal}).
 */
public class SingAtMicGoal extends Goal {
    /** Ticks para llegar al micrófono antes de rendirse. */
    private static final int MAX_TRAVEL_TICKS = 600;
    /** Ticks de espera tras rendirse antes de volver a intentarlo. */
    private static final int RETRY_COOLDOWN = 200;
    /** A esta distancia (bloques) del sitio deja de usar el pathfinding y va en línea recta. */
    private static final double DIRECT_DISTANCE = 2.5;
    /** A esta distancia (bloques) del sitio cuenta como llegado. */
    private static final double ARRIVE_DISTANCE = 0.35;

    private final Totopo totopo;
    @Nullable
    private TotopoMicBlockEntity mic;
    private int travelTicks;
    private int recalcPath;
    private int cooldown;

    public SingAtMicGoal(Totopo totopo) {
        this.totopo = totopo;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if ((this.totopo.tickCount + this.totopo.getId()) % 20 != 0 || !this.totopo.isTame()
                || !this.totopo.wantsToSing() || !this.totopo.canGoToMic()) {
            return false;
        }
        Vec3 pos = this.totopo.position();
        for (TotopoMicBlockEntity near : TotopoMicBlockEntity.findNear(this.totopo.level(), pos, Config.MIC_CALL_RADIUS.get())) {
            if (near.isPlaying()) {
                return false;   // mejor ir a bailar a ese
            }
        }
        for (TotopoMicBlockEntity candidate : TotopoMicBlockEntity.findNear(this.totopo.level(), pos, Config.MIC_SEARCH_RADIUS.get())) {
            if (candidate.reserve(this.totopo)) {
                this.mic = candidate;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        this.travelTicks = 0;
        this.recalcPath = 0;
        this.totopo.setMic(this.mic.getBlockPos(), Totopo.MicRole.NONE);
    }

    @Override
    public boolean canContinueToUse() {
        TotopoMicBlockEntity mic = this.mic;
        if (mic == null || mic.isRemoved() || !mic.isSinger(this.totopo) || !this.totopo.canGoToMic()) {
            return false;
        }
        if (this.totopo.getMicRole() == Totopo.MicRole.SINGING) {
            return mic.isPlaying();   // la canción se acabó: ya está feliz
        }
        return this.travelTicks < MAX_TRAVEL_TICKS && this.totopo.wantsToSing();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        TotopoMicBlockEntity mic = this.mic;
        Vec3 spot = mic.singerSpot();
        double distance = this.totopo.position().subtract(spot).horizontalDistance();
        boolean singing = this.totopo.getMicRole() == Totopo.MicRole.SINGING;
        if (!singing) {
            this.travelTicks++;
            if (distance < ARRIVE_DISTANCE && Math.abs(this.totopo.getY() - spot.y) < 1.5) {
                this.totopo.getNavigation().stop();
                this.totopo.setMic(mic.getBlockPos(), Totopo.MicRole.SINGING);
                this.totopo.faceTowards(mic.center());
                mic.startSong(this.totopo);
                return;
            }
            this.totopo.walkTowards(spot, distance < DIRECT_DISTANCE, --this.recalcPath <= 0);
            if (this.recalcPath <= 0) {
                this.recalcPath = 10;
            }
            return;
        }
        // Cantando: quieto delante del micrófono, mirándolo. Si lo empujan, vuelve a su sitio.
        if (distance > 0.6) {
            this.totopo.walkTowards(spot, true, false);
        } else {
            this.totopo.getNavigation().stop();
            this.totopo.faceTowards(mic.center());
        }
        Vec3 head = mic.head();
        this.totopo.getLookControl().setLookAt(head.x, head.y, head.z);
    }

    @Override
    public void stop() {
        if (this.mic != null) {
            if (this.totopo.getMicRole() != Totopo.MicRole.SINGING && this.travelTicks >= MAX_TRAVEL_TICKS) {
                this.cooldown = RETRY_COOLDOWN;   // no pudo llegar
            }
            this.mic.release(this.totopo);
        }
        this.mic = null;
        this.totopo.setMic(null, Totopo.MicRole.NONE);
        this.totopo.getNavigation().stop();
    }
}
