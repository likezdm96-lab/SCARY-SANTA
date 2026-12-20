package com.nightmaresanta.mod.registry;

import com.nightmaresanta.mod.NightmareSantaMod;
import com.nightmaresanta.mod.entity.NightmareSantaEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NightmareSantaMod.MOD_ID);

    public static final RegistryObject<EntityType<NightmareSantaEntity>> NIGHTMARE_SANTA =
        ENTITIES.register("nightmare_santa", () ->
            EntityType.Builder.of(NightmareSantaEntity::new, MobCategory.MONSTER)
                .sized(1.1f, 2.5f)
                .clientTrackingRange(64)
                .build(new ResourceLocation(NightmareSantaMod.MOD_ID, "nightmare_santa").toString())
        );
}
