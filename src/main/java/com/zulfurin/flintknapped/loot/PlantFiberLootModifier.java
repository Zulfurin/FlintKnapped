package com.zulfurin.flintknapped.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zulfurin.flintknapped.gameplay.CaveVineHarvestHandler;
import com.zulfurin.flintknapped.registry.ModItems;
import com.zulfurin.flintknapped.registry.ModTags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class PlantFiberLootModifier extends LootModifier {

    public static final MapCodec<PlantFiberLootModifier> CODEC =
            RecordCodecBuilder.mapCodec(
                    instance -> LootModifier.codecStart(instance)
                            .and(Codec.floatRange(0.0F, 1.0F)
                                    .fieldOf("chance")
                                    .forGetter(modifier -> modifier.chance))
                            .apply(instance, PlantFiberLootModifier::new)
            );

    private final float chance;

    public PlantFiberLootModifier(LootItemCondition[] conditions, float chance) {
        super(conditions);
        this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);

        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);

        if (state == null || !state.is(ModTags.FIBER_HARVESTABLE)) {
            return generatedLoot;
        }

        boolean knifeHarvested = tool != null && tool.is(ModItems.FLINT_KNIFE.get());

        boolean caveVine = CaveVineHarvestHandler.isCaveVine(state);

        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);

        boolean cascadingHarvest = false;

        if (caveVine && origin != null) {
            BlockPos pos = BlockPos.containing(origin);
            cascadingHarvest = CaveVineHarvestHandler.isActiveHarvest(context.getLevel(), pos);

            if (knifeHarvested) {
                CaveVineHarvestHandler.consumeMarker(context.getLevel(), pos);
                CaveVineHarvestHandler.markNextSegment(context.getLevel(), pos);
            }
        }

        if (!knifeHarvested && !cascadingHarvest) {
            return generatedLoot;
        }

        if (context.getRandom().nextFloat() < chance) {
            generatedLoot.add(new ItemStack(ModItems.PLANT_FIBER.get()));
        }

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
