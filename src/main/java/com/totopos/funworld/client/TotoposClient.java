package com.totopos.funworld.client;

import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.client.model.ModModelLayers;
import com.totopos.funworld.client.model.TotopoMeshes;
import com.totopos.funworld.client.renderer.GreenTotopoRenderer;
import com.totopos.funworld.client.renderer.TotopoRenderer;
import com.totopos.funworld.item.TotopoHat;
import com.totopos.funworld.registry.ModEntities;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.totopos.funworld.client.sound.TotopoJetpackLoopSound;
import com.totopos.funworld.client.sound.TotopoSongSound;
import com.totopos.funworld.block.TotopoMicBlockEntity;

/** Punto de entrada solo de cliente: modelos, renderers y teclas. */
@Mod(value = TotoposMod.MODID, dist = Dist.CLIENT)
public class TotoposClient {
    public TotoposClient(IEventBus modEventBus) {
        modEventBus.addListener(TotoposClient::registerLayers);
        modEventBus.addListener(TotoposClient::registerRenderers);
        modEventBus.addListener(TotopoKeyMappings::register);
        TotopoKeyMappings.installRiderControls();
        NeoForge.EVENT_BUS.addListener(TotopoJetpackLoopSound::onEntityTick);
        TotopoMicBlockEntity.songStartedHook = TotopoSongSound::start;
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.TOTOPO, TotopoMeshes::createTotopoLayer);
        for (TotopoHat hat : TotopoHat.values()) {
            event.registerLayerDefinition(ModModelLayers.HATS.get(hat), ModModelLayers.HAT_DEFINITIONS.get(hat));
        }
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TOTOPO.get(), TotopoRenderer::new);
        event.registerEntityRenderer(ModEntities.GREEN_TOTOPO.get(), GreenTotopoRenderer::new);
    }
}
