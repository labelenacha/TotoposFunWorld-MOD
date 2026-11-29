package com.totopos.funworld.entity;

import java.util.EnumSet;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.registry.ModSounds;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Placaje astral: el totopo ataca a su objetivo ({@link Totopo#getTarget()}) en cuatro fases.
 * <ol>
 *   <li>{@link Phase#APPROACH}: se acerca (caminando o volando) hasta estar a {@code startDistance}
 *       y verlo.</li>
 *   <li>{@link Phase#WIND_UP}: carga el placaje quieto en su sitio (flotando si va con jetpack),
 *       mirando al objetivo, durante {@code windUpTicks}. Suena {@code entity.totopo.charge}.</li>
 *   <li>{@link Phase#DASH}: se desliza muy rápido hacia el objetivo (sigue su posición) durante como
 *       mucho {@code maxDashTicks}. Suena {@code entity.totopo.attack}; si lo alcanza, le hace daño
 *       y lo empuja.</li>
 *   <li>{@link Phase#RECOVER}: se queda quieto {@code recoverTicks} y vuelve a empezar si el objetivo
 *       sigue vivo.</li>
 * </ol>
 * Quién es el objetivo lo deciden los objetivos de selección de {@link Totopo#registerGoals()}.
 */
public class AstralTackleGoal extends Goal {
    public enum Phase { APPROACH, WIND_UP, DASH, RECOVER }

    private final Totopo totopo;
    private Phase phase = Phase.APPROACH;
    /** Ticks que le quedan a la fase actual (carga, deslizamiento o recuperación). */
    private int phaseTicks;
    /** Ticks hasta volver a pedir camino hacia el objetivo mientras se acerca. */
    private int repathTicks;

    public AstralTackleGoal(Totopo totopo) {
        this.totopo = totopo;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.hasValidTarget();
    }

    @Override
    public boolean canContinueToUse() {
        return this.hasValidTarget();
    }

    private boolean hasValidTarget() {
        LivingEntity target = this.totopo.getTarget();
        return target != null && !this.totopo.isVehicle() && this.totopo.isValidTackleTarget(target);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.phase = Phase.APPROACH;
        this.repathTicks = 0;
    }

    @Override
    public void stop() {
        this.phase = Phase.APPROACH;
        this.totopo.getNavigation().stop();
    }

    public Phase getPhase() {
        return this.phase;
    }

    @Override
    public void tick() {
        LivingEntity target = this.totopo.getTarget();
        if (target == null) {
            return;
        }
        switch (this.phase) {
            case APPROACH -> this.tickApproach(target);
            case WIND_UP -> this.tickWindUp(target);
            case DASH -> this.tickDash(target);
            case RECOVER -> this.tickRecover(target);
        }
    }

    private void tickApproach(LivingEntity target) {
        this.totopo.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double start = Config.TACKLE_START_DISTANCE.get();
        if (this.totopo.distanceToSqr(target) <= start * start && this.totopo.hasLineOfSight(target)) {
            this.totopo.getNavigation().stop();
            this.phase = Phase.WIND_UP;
            this.phaseTicks = Config.TACKLE_WIND_UP_TICKS.get();
            this.totopo.playSound(ModSounds.TOTOPO_CHARGE.get(), 1.0F, 0.95F + this.totopo.getRandom().nextFloat() * 0.1F);
            return;
        }
        if (--this.repathTicks <= 0) {
            this.repathTicks = this.adjustedTickDelay(10);
            this.totopo.getNavigation().moveTo(target, Config.TACKLE_APPROACH_SPEED.get());
        }
    }

    private void tickWindUp(LivingEntity target) {
        this.holdStill();
        Vec3 motion = this.totopo.getDeltaMovement();
        // En el suelo deja actuar la gravedad; volando se queda suspendido en el aire.
        boolean hovering = this.totopo.isJetpackActive() && !this.totopo.onGround();
        this.totopo.setDeltaMovement(0.0, hovering ? 0.0 : motion.y, 0.0);
        this.faceTowards(this.directionTo(target));
        if (--this.phaseTicks <= 0) {
            this.phase = Phase.DASH;
            this.phaseTicks = Config.TACKLE_MAX_DASH_TICKS.get();
            this.totopo.playSound(ModSounds.TOTOPO_ATTACK.get(), 1.0F, 0.95F + this.totopo.getRandom().nextFloat() * 0.1F);
        }
    }

    private void tickDash(LivingEntity target) {
        Vec3 dir = this.directionTo(target);
        if (this.totopo.getBoundingBox().inflate(0.25).intersects(target.getBoundingBox())) {
            this.totopo.tackleHit(target, dir);
            this.totopo.setDeltaMovement(this.totopo.getDeltaMovement().scale(0.2));
            this.startRecover();
            return;
        }
        boolean blocked = this.phaseTicks < Config.TACKLE_MAX_DASH_TICKS.get() && this.totopo.horizontalCollision;
        if (--this.phaseTicks < 0 || blocked) {
            this.startRecover();   // falló: no lo alcanzó a tiempo o chocó con una pared
            return;
        }
        this.holdStill();
        double speed = Config.TACKLE_DASH_SPEED.get();
        Vec3 velocity = dir.scale(speed);
        if (!this.totopo.isJetpackActive() || this.totopo.onGround() && dir.y <= 0.0) {
            // Caminando se desliza por el suelo: sin subir ni bajar por su cuenta (la gravedad sigue).
            velocity = new Vec3(dir.x, 0.0, dir.z).normalize().scale(speed);
            velocity = new Vec3(velocity.x, this.totopo.getDeltaMovement().y, velocity.z);
        }
        this.totopo.setDeltaMovement(velocity);
        this.faceTowards(dir);
    }

    private void tickRecover(LivingEntity target) {
        this.holdStill();
        this.totopo.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (--this.phaseTicks <= 0) {
            this.phase = Phase.APPROACH;
            this.repathTicks = 0;
        }
    }

    private void startRecover() {
        this.phase = Phase.RECOVER;
        this.phaseTicks = Config.TACKLE_RECOVER_TICKS.get();
    }

    /**
     * Que la navegación y el control de movimiento no lo muevan (la velocidad la pone esta fase).
     * Con el control de vuelo, pedir ir a donde ya está además le quita la gravedad: flota.
     */
    private void holdStill() {
        this.totopo.getNavigation().stop();
        this.totopo.getMoveControl().setWantedPosition(this.totopo.getX(), this.totopo.getY(), this.totopo.getZ(), 0.0);
    }

    /** Dirección (normalizada) del centro del totopo al centro del objetivo. */
    private Vec3 directionTo(LivingEntity target) {
        Vec3 from = this.totopo.getBoundingBox().getCenter();
        Vec3 to = target.getBoundingBox().getCenter();
        Vec3 dir = to.subtract(from);
        return dir.lengthSqr() < 1.0E-6 ? Vec3.ZERO : dir.normalize();
    }

    private void faceTowards(@Nullable Vec3 dir) {
        if (dir == null || dir.horizontalDistanceSqr() < 1.0E-6) {
            return;
        }
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
        this.totopo.setYRot(yaw);
        this.totopo.yBodyRot = yaw;
        this.totopo.yHeadRot = yaw;
    }
}
