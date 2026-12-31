package com.zulfurin.flintknapped.mixin;

import com.zulfurin.flintknapped.gameplay.CaveVineHarvestHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.GrowingPlantBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GrowingPlantBlock.class)
public abstract class GrowingPlantBlockMixin {

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean flintknapped$handleVineDestruction(ServerLevel level, BlockPos pos, boolean dropBlock) {
        boolean knifeHarvested = CaveVineHarvestHandler.isCaveVine(level.getBlockState(pos)) && CaveVineHarvestHandler.consumeMarker(level, pos);

        if (!knifeHarvested) {
            return level.destroyBlock(pos, dropBlock);
        }

        return CaveVineHarvestHandler.destroyHarvestedSegment(level, pos, dropBlock);
    }
}
