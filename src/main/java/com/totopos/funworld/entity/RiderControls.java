package com.totopos.funworld.entity;

/**
 * Teclas de subir/bajar del jugador que monta un totopo. Solo se leen en el cliente que controla
 * al totopo (ese cliente simula su movimiento y el servidor recibe la posición), así que no hacen
 * falta paquetes propios. El cliente instala la implementación real en {@link #current}.
 */
@FunctionalInterface
public interface RiderControls {
    /** +1 subir (salto), -1 bajar (tecla configurable), 0 nada. */
    int vertical();

    RiderControls NONE = () -> 0;

    /** Implementación activa; en el servidor siempre es {@link #NONE}. */
    final class Holder {
        static RiderControls current = NONE;

        private Holder() {}
    }

    static void install(RiderControls controls) {
        Holder.current = controls;
    }

    static RiderControls current() {
        return Holder.current;
    }
}
