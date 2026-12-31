package com.zulfurin.flintknapped.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class ModTiers {

    public static final Tier FLINT = new SimpleTier(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            40,
            2.5F,
            0.0F,
            15,
            () -> Ingredient.of(ModItems.FLINT_SHARD.get())
    );
}
