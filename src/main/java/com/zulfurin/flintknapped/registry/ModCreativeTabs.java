package com.zulfurin.flintknapped.registry;

import com.zulfurin.flintknapped.FlintKnapped;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FlintKnapped.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FLINTKNAPPED_TAB =
            CREATIVE_MODE_TABS.register("flintknapped_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.flintknapped"))
                            .icon(() -> ModItems.FLINT_SHARD.get().getDefaultInstance())
                            .displayItems((parameters, output) -> {
                                output.accept(ModItems.FLINT_SHARD.get());
                                output.accept(ModItems.FLINT_KNIFE.get());
                                output.accept(ModItems.FLINT_HATCHET.get());
                                output.accept(ModItems.PLANT_FIBER.get());
                                output.accept(ModItems.MAKESHIFT_BRUSH.get());
                            }).build()
            );

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
