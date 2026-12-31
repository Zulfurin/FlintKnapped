package com.zulfurin.flintknapped;

import com.mojang.logging.LogUtils;
import com.zulfurin.flintknapped.gameplay.BrushingHandler;
import com.zulfurin.flintknapped.gameplay.CaveVineHarvestHandler;
import com.zulfurin.flintknapped.gameplay.KnappingHandler;
import com.zulfurin.flintknapped.gameplay.WoodHarvestHandler;
import com.zulfurin.flintknapped.registry.ModCreativeTabs;
import com.zulfurin.flintknapped.registry.ModItems;
import com.zulfurin.flintknapped.registry.ModLootModifiers;
import com.zulfurin.flintknapped.registry.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FlintKnapped.MODID)
public class FlintKnapped {

    public static final String MODID = "flintknapped";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FlintKnapped(IEventBus modEventBus) {
        LOGGER.info("Initializing FlintKnapped");

        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        NeoForge.EVENT_BUS.register(KnappingHandler.class);
        NeoForge.EVENT_BUS.register(BrushingHandler.class);
        NeoForge.EVENT_BUS.register(CaveVineHarvestHandler.class);
        NeoForge.EVENT_BUS.register(WoodHarvestHandler.class);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModLootModifiers.register(modEventBus);
    }
}
