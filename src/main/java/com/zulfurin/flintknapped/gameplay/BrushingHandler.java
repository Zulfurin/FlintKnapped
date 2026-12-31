package com.zulfurin.flintknapped.gameplay;

import com.zulfurin.flintknapped.item.MakeshiftBrushItem;
import com.zulfurin.flintknapped.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class BrushingHandler {

    @SubscribeEvent
    public static void onPlayerLogout(
            PlayerEvent.PlayerLoggedOutEvent event
    ) {
        ModItems.MAKESHIFT_BRUSH.get()
                .clearPlayerProgress(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ModItems.MAKESHIFT_BRUSH.get().clearAllProgress();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {

        Player player = event.getEntity();

        if (player.level().isClientSide()) {
            return;
        }

        MakeshiftBrushItem brush = ModItems.MAKESHIFT_BRUSH.get();

        if (!brush.hasPlayerProgress(player.getUUID())) {
            return;
        }

        if (!player.isAlive()
                || !player.isUsingItem()
                || !player.getUseItem().is(brush)) {

            brush.clearPlayerProgress(player.getUUID());
        }
    }
}
