package com.totopos.funworld.client.renderer;

import com.totopos.funworld.client.model.ModModelLayers;
import com.totopos.funworld.client.model.TotopoModel;
import com.totopos.funworld.entity.Totopo;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TotopoRenderer extends MobRenderer<Totopo, TotopoModel<Totopo>> {
    public TotopoRenderer(EntityRendererProvider.Context context) {
        super(context, new TotopoModel<>(context.bakeLayer(ModModelLayers.TOTOPO)), 0.7F);
        this.addLayer(new TotopoHatLayer(this, context.getModelSet()));
        this.addLayer(new TotopoJetpackLayer(this, context.getItemRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(Totopo totopo) {
        return Totopo.TEXTURE;
    }
}
