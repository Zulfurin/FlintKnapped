package com.zulfurin.flintknapped.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zulfurin.flintknapped.registry.ModItems;
import com.zulfurin.flintknapped.registry.ModTags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class PlantFiberLootModifier extends LootModifier {

    public static final MapCodec<PlantFiberLootModifier> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    LootModifier.codecStart(instance)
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

    private int countCaveVineSegments(LootContext context) {

        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);

        if (origin == null) {
            return 1;
        }

        BlockPos pos = BlockPos.containing(origin).below();

        int segments = 1;
        while (pos.getY() >= context.getLevel().getMinBuildHeight()) {

            BlockState state = context.getLevel().getBlockState(pos);

            if (!state.is(Blocks.CAVE_VINES) && !state.is(Blocks.CAVE_VINES_PLANT)) {
                break;
            }

            segments++;
            pos = pos.below();
        }

        return segments;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {

        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);

        if (state == null || !state.is(ModTags.FIBER_HARVESTABLE)) {
            return generatedLoot;
        }

        if (tool == null || !tool.is(ModItems.FLINT_KNIFE.get())) {
            return generatedLoot;
        }

        int rolls = 1;
        if (state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT)) {
            rolls = countCaveVineSegments(context);
        }

        int fiberCount = 0;
        for (int i = 0; i < rolls; i++) {
            if (context.getRandom().nextFloat() < chance) {
                fiberCount++;
            }
        }

        if (fiberCount > 0) {
            System.out.printf("[FIBER] Rolls: %d | Fiber generated: %d%n", rolls, fiberCount);
            generatedLoot.add(new ItemStack(ModItems.PLANT_FIBER.get(), fiberCount));
        }

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
