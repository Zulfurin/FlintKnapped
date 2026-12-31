package com.zulfurin.flintknapped.mixin;

import com.zulfurin.flintknapped.registry.ModItems;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @ModifyConstant(
            method = "aiStep",
            constant = @Constant(floatValue = 0.2F),
            require = 2,
            allow = 2
    )
    private float flintknapped$modifyItemUseSlowdown(float original) {

        LocalPlayer player = (LocalPlayer) (Object) this;

        if (player.getUseItem().is(ModItems.MAKESHIFT_BRUSH.get())) {
            return 1.0F;
        }

        return original;
    }
}
