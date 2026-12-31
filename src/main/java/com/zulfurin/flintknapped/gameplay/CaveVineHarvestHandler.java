package com.zulfurin.flintknapped.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class CaveVineHarvestHandler {

    private static final int MARKER_LIFETIME = 20;

    private record VineKey(ServerLevel level, BlockPos pos) {
    }

    private static final Map<VineKey, Long> PENDING = new HashMap<>();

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
}
