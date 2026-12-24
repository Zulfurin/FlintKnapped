package com.zulfurin.flintknapped.gameplay;

import com.zulfurin.flintknapped.registry.ModItems;
import com.zulfurin.flintknapped.registry.ModSounds;
import com.zulfurin.flintknapped.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KnappingHandler {

    private static final int REQUIRED_STRIKES = 2;
    private static final int STRIKE_INTERVAL = 5;
    private static final int GRACE_PERIOD = 6;
    private static final int CONVERSION_DELAY = 5;

    private record PendingConversion(ServerLevel level, Direction face, Vec3 hitLocation, long completionTick) {
    }

    private record KnappingProgress(BlockPos target, int strikes, long lastStrikeTick) {
    }

    private static final Map<UUID, KnappingProgress> PROGRESS = new HashMap<>();
    private static final Map<UUID, PendingConversion> PENDING_CONVERSIONS = new HashMap<>();

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {

        if (event.getLevel().isClientSide()) {
            return;
        }

        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }

        if (!event.getItemStack().is(Items.FLINT)) {
            return;
        }

        BlockState blockState = event.getLevel().getBlockState(event.getPos());

        if (!blockState.is(ModTags.KNAPPING_SURFACES)) {
            return;
        }

        UUID playerId = event.getEntity().getUUID();

        if (PENDING_CONVERSIONS.containsKey(playerId)) {
            return;
        }

        BlockPos target = event.getPos();
        long currentTick = event.getLevel().getGameTime();

        KnappingProgress progress = PROGRESS.get(playerId);

        // Enforce the interval between all strikes.
        if (progress != null && currentTick - progress.lastStrikeTick() < STRIKE_INTERVAL) {
            return;
        }

        // Reset expired progress or progress on another block.
        if (progress == null || !progress.target().equals(target) || currentTick - progress.lastStrikeTick() > STRIKE_INTERVAL + GRACE_PERIOD) {
            progress = new KnappingProgress(target, 0, currentTick);
        }

        int strikes = progress.strikes() + 1;
        event.getEntity().swing(event.getHand(), true);

        SoundEvent sound = strikes >= REQUIRED_STRIKES
                ? ModSounds.KNAPPING_SNAP.get()
                : ModSounds.KNAPPING_STRIKE.get();

        event.getLevel().playSound(
                null,
                target,
                sound,
                SoundSource.BLOCKS,
                1.0F,
                1.0F
        );

        if (strikes >= REQUIRED_STRIKES) {

            if (!event.getEntity().isCreative()) {
                event.getItemStack().shrink(1);
            }

            PENDING_CONVERSIONS.put(playerId, new PendingConversion(
                    (ServerLevel) event.getLevel(),
                    event.getFace(),
                    event.getHitVec().getLocation(),
                    currentTick + CONVERSION_DELAY
            ));

            PROGRESS.put(playerId, new KnappingProgress(target, 0, currentTick));
        } else {
            PROGRESS.put(playerId, new KnappingProgress(target, strikes, currentTick));
        }
    }

    private static void spawnShard(PendingConversion conversion) {

        Direction face = conversion.face();
        Vec3 hitLocation = conversion.hitLocation();

        // Offset the spawn position outside the block.
        Vec3 spawnPosition = hitLocation.add(
                face.getStepX() * 0.15,
                face.getStepY() * 0.15,
                face.getStepZ() * 0.15
        );

        // Create the dropped shard.
        ItemEntity shard = new ItemEntity(
                conversion.level(),
                spawnPosition.x,
                spawnPosition.y,
                spawnPosition.z,
                new ItemStack(ModItems.FLINT_SHARD.get())
        );

        // Give the shard outward velocity.
        shard.setDeltaMovement(
                face.getStepX() * 0.12,
                face.getStepY() * 0.12 + 0.08,
                face.getStepZ() * 0.12
        );

        shard.setDefaultPickUpDelay();
        conversion.level().addFreshEntity(shard);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {

        long currentTick = event.getServer().overworld().getGameTime();
        PROGRESS.values().removeIf(progress -> currentTick - progress.lastStrikeTick() > STRIKE_INTERVAL + GRACE_PERIOD);

        PENDING_CONVERSIONS.values().removeIf(conversion -> {

            if (conversion.level().getGameTime()
                    < conversion.completionTick()) {
                return false;
            }

            spawnShard(conversion);
            return true;
        });
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PROGRESS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PENDING_CONVERSIONS.values().forEach(KnappingHandler::spawnShard);
        PENDING_CONVERSIONS.clear();
        PROGRESS.clear();
    }
}
