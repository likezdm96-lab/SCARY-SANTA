package com.nightmaresanta.mod.client;

import com.nightmaresanta.mod.entity.NightmareSantaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NightmareSantaRenderer extends GeoEntityRenderer<NightmareSantaEntity> {
    public NightmareSantaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new NightmareSantaModel());
        this.shadowRadius = 0.7f;
        this.addRenderLayer(new NightmareSantaGlowLayer(this));
    }
}
