package com.nightmaresanta.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nightmaresanta.mod.NightmareSantaMod;
import com.nightmaresanta.mod.entity.NightmareSantaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Renders fullbright glowing red eyes ONLY when the Nightmare Santa is attacking!
 */
public class NightmareSantaGlowLayer extends AutoGlowingGeoLayer<NightmareSantaEntity> {
    private static final ResourceLocation GLOW_TEX =
        new ResourceLocation(NightmareSantaMod.MOD_ID, "textures/entity/nightmare_santa_glowmask.png");

    public NightmareSantaGlowLayer(GeoRenderer<NightmareSantaEntity> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, NightmareSantaEntity animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        if (!animatable.isAttackingState()) {
            return; // Eyes flare brightly specifically when attacking!
        }
        RenderType eyesType = RenderType.eyes(GLOW_TEX);
        getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable,
            eyesType, bufferSource.getBuffer(eyesType), partialTick,
            15728640, packedOverlay, 1.0F, 0.25F, 0.25F, 1.0F);
    }
}
