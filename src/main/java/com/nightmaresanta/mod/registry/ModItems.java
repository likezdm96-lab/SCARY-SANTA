package com.nightmaresanta.mod.registry;

import com.nightmaresanta.mod.NightmareSantaMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, NightmareSantaMod.MOD_ID);

    public static final RegistryObject<Item> NIGHTMARE_SANTA_SPAWN_EGG =
        ITEMS.register("nightmare_santa_spawn_egg", () ->
            new ForgeSpawnEggItem(ModEntities.NIGHTMARE_SANTA, 0x7A1216, 0xFF1A1A, new Item.Properties())
        );
}
