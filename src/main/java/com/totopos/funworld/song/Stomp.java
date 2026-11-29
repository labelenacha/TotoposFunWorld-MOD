package com.totopos.funworld.song;

/**
 * La danza del totopo mic: con cada golpe de bombo de {@link CoverVuelvo#KICKS} el totopo golpea el suelo con
 * una pata delantera, alternando: golpe 0 = pata derecha, golpe 1 = izquierda, golpe 2 = derecha...
 * Antes de que entre el bombo no pisa. La pata se levanta justo antes del golpe y cae exactamente en él.
 */
public final class Stomp {
    public static final int RIGHT = 0;
    public static final int LEFT = 1;
    /** Lo más que tarda en levantar la pata antes del golpe (s). */
    private static final float LIFT_SECONDS = 0.26F;
    /** Parte del levantamiento que sube (el resto es la caída rápida sobre el golpe). */
    private static final float RISE = 0.65F;
    /** Lo que dura el rebote del cuerpo tras cada golpe (s). */
    private static final float IMPACT_SECONDS = 0.15F;

    /** Índice del primer golpe posterior a {@code seconds} ({@code KICKS.length} si ya no quedan). */
    public static int nextKick(float seconds) {
        float[] kicks = CoverVuelvo.KICKS;
        int lo = 0;
        int hi = kicks.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (kicks[mid] <= seconds) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /** Pata que golpea con el golpe {@code kick}. */
    public static int legForKick(int kick) {
        return kick % 2 == 0 ? RIGHT : LEFT;
    }

    /**
     * Cuánto tiene levantada la pata {@code leg} (0 = apoyada, 1 = arriba del todo) a los {@code seconds}
     * segundos de canción: sube antes de su golpe y cae justo en él.
     */
    public static float legLift(float seconds, int leg) {
        float[] kicks = CoverVuelvo.KICKS;
        int next = nextKick(seconds);
        if (next >= kicks.length || legForKick(next) != leg) {
            return 0.0F;
        }
        float previous = next > 0 ? kicks[next - 1] : Float.NEGATIVE_INFINITY;
        float lift = Math.min(LIFT_SECONDS, (kicks[next] - previous) * 0.8F);
        float p = (seconds - (kicks[next] - lift)) / lift;
        if (p <= 0.0F) {
            return 0.0F;
        }
        if (p < RISE) {
            return (float) Math.sin(p / RISE * Math.PI / 2.0);
        }
        return (float) Math.cos((p - RISE) / (1.0F - RISE) * Math.PI / 2.0);
    }

    /** Rebote tras el último golpe (1 justo al golpear, baja a 0 en {@link #IMPACT_SECONDS}). */
    public static float impact(float seconds) {
        int next = nextKick(seconds);
        if (next == 0) {
            return 0.0F;
        }
        float since = seconds - CoverVuelvo.KICKS[next - 1];
        return since >= IMPACT_SECONDS ? 0.0F : 1.0F - since / IMPACT_SECONDS;
    }

    private Stomp() {}
}
