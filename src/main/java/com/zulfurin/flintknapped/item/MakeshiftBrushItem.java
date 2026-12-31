package com.zulfurin.flintknapped.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MakeshiftBrushItem extends BrushItem {

    private static final int BRUSH_DURATION = 24;
    private static final int TARGET_GRACE_TICKS = 2;

    private static class BrushingProgress {
        private final BlockPos target;
        private int validTicks = 0;
        private int invalidTicks = 0;

        private BrushingProgress(BlockPos target) {
            this.target = target;
        }
    }

    private final Map<UUID, BrushingProgress> brushingTargets = new HashMap<>();

    public void clearPlayerProgress(UUID playerId) {
        brushingTargets.remove(playerId);
    }

    public void clearAllProgress() {
        brushingTargets.clear();
    }

    public boolean hasPlayerProgress(UUID playerId) {
        return brushingTargets.containsKey(playerId);
    }

    public MakeshiftBrushItem(Properties properties) {
        super(properties);
    }

    private boolean canBrushBlock(
            Level level,
            Player player,
            BlockPos target
    ) {
        return player.mayBuild()
                && level.mayInteract(player, target);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {

        if (!context.getLevel()
                .getBlockState(context.getClickedPos())
                .is(Blocks.GRAVEL)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();

        if (player == null
                || !canBrushBlock(
                context.getLevel(),
                player,
                context.getClickedPos()
        )) {
            return InteractionResult.PASS;
        }

        if (!context.getLevel().isClientSide()) {
            brushingTargets.put(
                    player.getUUID(),
                    new BrushingProgress(
                            context.getClickedPos().immutable()
                    )
            );
        }

        return super.useOn(context);
    }

    @Override
    public void onUseTick(
            Level level,
            LivingEntity entity,
            ItemStack stack,
            int remainingUseDuration
    ) {
        if (!(entity instanceof Player player)) {
            entity.stopUsingItem();
            return;
        }

        if (level.isClientSide()) {
            super.onUseTick(level, entity, stack, remainingUseDuration);
            return;
        }

        UUID playerId = player.getUUID();
        BrushingProgress progress = brushingTargets.get(playerId);

        if (progress == null
                || !level.getBlockState(progress.target).is(Blocks.GRAVEL)) {
            brushingTargets.remove(playerId);
            player.stopUsingItem();
            return;
        }

        BlockPos target = progress.target;

        HitResult hit = player.pick(
                player.blockInteractionRange(),
                1.0F,
                false
        );

        boolean validTarget =
                hit instanceof BlockHitResult blockHit
                        && hit.getType() == HitResult.Type.BLOCK
                        && blockHit.getBlockPos().equals(target);

        if (!validTarget) {
            progress.invalidTicks++;

            if (progress.invalidTicks > TARGET_GRACE_TICKS) {
                brushingTargets.remove(playerId);
                player.stopUsingItem();
            }

            return;
        }

        progress.invalidTicks = 0;
        progress.validTicks++;

        // Preserve vanilla brushing effects.
        super.onUseTick(level, entity, stack, remainingUseDuration);

        if (progress.validTicks >= BRUSH_DURATION) {

            if (!canBrushBlock(level, player, target)) {
                brushingTargets.remove(playerId);
                player.stopUsingItem();
                return;
            }

            BlockEvent.BreakEvent breakEvent =
                    new BlockEvent.BreakEvent(
                            level,
                            target,
                            level.getBlockState(target),
                            player
                    );

            if (NeoForge.EVENT_BUS.post(breakEvent).isCanceled()) {
                brushingTargets.remove(playerId);
                player.stopUsingItem();
                return;
            }

            if (level.destroyBlock(target, false, player)) {

                Block.popResource(
                        level,
                        target,
                        new ItemStack(Items.FLINT)
                );

                stack.hurtAndBreak(
                        1,
                        player,
                        LivingEntity.getSlotForHand(
                                player.getUsedItemHand()
                        )
                );
            }

            brushingTargets.remove(playerId);
            player.stopUsingItem();
        }
    }

    @Override
    public void releaseUsing(
            ItemStack stack,
            Level level,
            LivingEntity entity,
            int timeLeft
    ) {
        if (!level.isClientSide()) {
            brushingTargets.remove(entity.getUUID());
        }

        super.releaseUsing(stack, level, entity, timeLeft);
    }
}
