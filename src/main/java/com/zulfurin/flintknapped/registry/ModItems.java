package com.zulfurin.flintknapped.registry;

import com.zulfurin.flintknapped.FlintKnapped;
import com.zulfurin.flintknapped.item.FlintKnifeItem;
import com.zulfurin.flintknapped.item.MakeshiftBrushItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FlintKnapped.MODID);

    public static final DeferredItem<Item> FLINT_SHARD = ITEMS.registerSimpleItem("flint_shard", new Item.Properties());
    public static final DeferredItem<Item> PLANT_FIBER = ITEMS.registerSimpleItem("plant_fiber", new Item.Properties());

    public static final DeferredItem<FlintKnifeItem> FLINT_KNIFE =
            ITEMS.register("flint_knife", () -> new FlintKnifeItem(
                    new Item.Properties().durability(32).attributes(FlintKnifeItem.createAttributes())
            ));

    public static final DeferredItem<MakeshiftBrushItem> MAKESHIFT_BRUSH =
            ITEMS.register("makeshift_brush", () -> new MakeshiftBrushItem(
                    new Item.Properties().durability(16)
            ));

    public static final DeferredItem<AxeItem> FLINT_HATCHET =
            ITEMS.register("flint_hatchet", () -> new AxeItem(
                    ModTiers.FLINT,
                    new Item.Properties().attributes(AxeItem.createAttributes(
                            ModTiers.FLINT,
                            6.0F,
                            -3.0F
                    ))));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

}
