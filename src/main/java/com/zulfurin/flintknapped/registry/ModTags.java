
package com.zulfurin.flintknapped.registry;

import com.zulfurin.flintknapped.FlintKnapped;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static final TagKey<Block> KNAPPING_SURFACES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(FlintKnapped.MODID, "knapping_surfaces"));
    public static final TagKey<Block> FIBER_HARVESTABLE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(FlintKnapped.MODID, "fiber_harvestable"));
    public static final TagKey<Block> AXE_REQUIRED = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(FlintKnapped.MODID, "axe_required"));

}
