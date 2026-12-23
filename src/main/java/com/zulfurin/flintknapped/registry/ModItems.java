package com.zulfurin.flintknapped.registry;

import com.zulfurin.flintknapped.FlintKnapped;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FlintKnapped.MODID);

    public static final DeferredItem<Item> FLINT_SHARD = ITEMS.registerSimpleItem("flint_shard", new Item.Properties());

    public static void register(IEventBus modEventBus) { ITEMS.register(modEventBus); }

}
