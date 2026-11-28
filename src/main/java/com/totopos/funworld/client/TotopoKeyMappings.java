package com.totopos.funworld.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.totopos.funworld.entity.RiderControls;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/** Teclas del mod (configurables en Opciones → Controles → Totopos). */
public final class TotopoKeyMappings {
    public static final String CATEGORY = "key.categories.totopos";

    /** Bajar volando montado en un totopo con jetpack. Subir es la tecla de salto. */
    public static final KeyMapping DESCEND = new KeyMapping("key.totopos.descend",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);

    static void register(RegisterKeyMappingsEvent event) {
        event.register(DESCEND);
    }

    /** Teclas de subir/bajar que lee el totopo montado (solo en este cliente). */
    static void installRiderControls() {
        RiderControls.install(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.screen != null) {
                return 0;
            }
            if (minecraft.options.keyJump.isDown()) {
                return 1;
            }
            return DESCEND.isDown() ? -1 : 0;
        });
    }

    private TotopoKeyMappings() {}
}
