package com.totopos.funworld.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/**
 * Totopo verde: se ve como un totopo, pero se comporta como un creeper.
 * Persigue al jugador, se hincha cuando lo tiene cerca (~3 bloques) y explota; si el jugador
 * se aleja a tiempo, se desinfla. Todo el comportamiento se hereda de {@link Creeper}
 * (incluido encenderlo con mechero y que le tenga miedo a los gatos).
 */
public class GreenTotopo extends Creeper {
    public GreenTotopo(EntityType<? extends GreenTotopo> type, Level level) {
        super(type, level);
    }
}
