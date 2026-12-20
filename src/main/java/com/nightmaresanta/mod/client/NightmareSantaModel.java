package com.nightmaresanta.mod.client;

import com.nightmaresanta.mod.NightmareSantaMod;
import com.nightmaresanta.mod.entity.NightmareSantaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightmareSantaModel extends GeoModel<NightmareSantaEntity> {
    @Override
    public ResourceLocation getModelResource(NightmareSantaEntity entity) {
        return new ResourceLocation(NightmareSantaMod.MOD_ID, "geo/nightmare_santa.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(NightmareSantaEntity entity) {
        return new ResourceLocation(NightmareSantaMod.MOD_ID, "textures/entity/nightmare_santa.png");
    }

    @Override
    public ResourceLocation getAnimationResource(NightmareSantaEntity entity) {
        return new ResourceLocation(NightmareSantaMod.MOD_ID, "animations/nightmare_santa.animation.json");
    }
}
