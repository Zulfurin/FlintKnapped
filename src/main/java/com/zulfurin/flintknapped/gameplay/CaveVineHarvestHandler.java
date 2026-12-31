package com.zulfurin.flintknapped.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;

public class CaveVineHarvestHandler {

    private static final int MARKER_LIFETIME = 20;

    private record VineKey(ServerLevel level, BlockPos pos) {
    }

    private static final Map<VineKey, Long> PENDING = new HashMap<>();
    private static final ThreadLocal<VineKey> ACTIVE_HARVEST = new ThreadLocal<>();

    public static boolean isCaveVine(BlockState state) {
        return state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT);
    }

    public static void markNextSegment(ServerLevel level, BlockPos pos) {
        BlockPos next = pos.below();

        if (isCaveVine(level.getBlockState(next))) {
            PENDING.put(new VineKey(level, next), level.getGameTime() + MARKER_LIFETIME);
        }
    }

    public static boolean consumeMarker(ServerLevel level, BlockPos pos) {
        Long expiration = PENDING.remove(new VineKey(level, pos));
        return expiration != null && level.getGameTime() <= expiration;
    }

    public static boolean isActiveHarvest(ServerLevel level, BlockPos pos) {
        return new VineKey(level, pos).equals(ACTIVE_HARVEST.get());
    }

    public static boolean destroyHarvestedSegment(ServerLevel level, BlockPos pos, boolean dropBlock) {
        VineKey previous = ACTIVE_HARVEST.get();

        ACTIVE_HARVEST.set(new VineKey(level, pos));

        try {
            boolean destroyed = level.destroyBlock(pos, dropBlock);

            if (destroyed) {
                markNextSegment(level, pos);
            }

            return destroyed;
        } finally {
            if (previous == null) {
                ACTIVE_HARVEST.remove();
            } else {
                ACTIVE_HARVEST.set(previous);
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        PENDING.entrySet().removeIf(entry -> entry.getKey().level().getGameTime() > entry.getValue());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
        ACTIVE_HARVEST.remove();
    }
}
