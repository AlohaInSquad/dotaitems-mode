package com.example.dotaitems;

import com.example.dotaitems.item.BlinkDaggerItem;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class DotaItemsMod implements ModInitializer {

    public static final Item BLINK_DAGGER = new BlinkDaggerItem(
            new Item.Properties().durability(BlinkDaggerItem.DURABILITY)
    );

    @Override
    public void onInitialize() {
        Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation("dotaitems", "blink_dagger"),
                BLINK_DAGGER
        );

        System.out.println("Dota Items Mod initialized!");
    }
}
