package com.zulfurin.flintknapped.gameplay;

import com.zulfurin.flintknapped.registry.ModTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class WoodHarvestHandler {

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {

        Player player = event.getEntity();

        if (player.isCreative()) {
            return;
        }

        if (!event.getState().is(ModTags.AXE_REQUIRED)) {
            return;
        }

        if (!canHarvestWood(player)) {
            event.setNewSpeed(0.0F);
        }
    }

    private static boolean canHarvestWood(Player player) {
        return player.getMainHandItem().is(ItemTags.AXES);
    }
}
