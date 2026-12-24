package com.zulfurin.flintknapped.registry;

import com.mojang.serialization.MapCodec;
import com.zulfurin.flintknapped.FlintKnapped;
import com.zulfurin.flintknapped.loot.PlantFiberLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModLootModifiers {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>>
            LOOT_MODIFIERS = DeferredRegister.create(
            NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
            FlintKnapped.MODID
    );

    public static final Supplier<MapCodec<PlantFiberLootModifier>>
            PLANT_FIBER = LOOT_MODIFIERS.register(
            "plant_fiber",
            () -> PlantFiberLootModifier.CODEC
    );

    public static void register(IEventBus modEventBus) {
        LOOT_MODIFIERS.register(modEventBus);
    }
}
