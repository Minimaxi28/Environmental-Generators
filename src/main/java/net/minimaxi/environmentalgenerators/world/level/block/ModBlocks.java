package net.minimaxi.environmentalgenerators.world.level.block;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;

import net.minecraft.world.level.block.Block;
import net.minimaxi.environmentalgenerators.world.item.ModItems;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.createBlocks(EnvironmentalGenerators.MODID);

    public static DeferredHolder<Block, Block> ENVIRONMENTAL_GENERATOR_T1 = registerBlock("environmental_generator_t1", () -> new EnvironmentalGeneratorBlock(
            BlockBehaviour.Properties.of().strength(1.0F, 1.0F).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel((blockState) -> blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE) ? 9 : 0)
            , 1
    ));

    public static DeferredHolder<Block, Block> ENVIRONMENTAL_GENERATOR_T2 = registerBlock("environmental_generator_t2", () -> new EnvironmentalGeneratorBlock(
            BlockBehaviour.Properties.of().strength(1.0F, 1.0F).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel((blockState) -> blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE) ? 9 : 0)
            , 2
    ));

    public static DeferredHolder<Block, Block> ENVIRONMENTAL_GENERATOR_T3 = registerBlock("environmental_generator_t3", () -> new EnvironmentalGeneratorBlock(
            BlockBehaviour.Properties.of().strength(1.0F, 1.0F).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel((blockState) -> blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE) ? 9 : 0)
            , 3
    ));

    public static DeferredHolder<Block, Block> ENVIRONMENTAL_GENERATOR_T4 = registerBlock("environmental_generator_t4", () -> new EnvironmentalGeneratorBlock(
            BlockBehaviour.Properties.of().strength(1.0F, 1.0F).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel((blockState) -> blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE) ? 9 : 0)
            , 4
    ));

    public static <T extends Block> DeferredHolder<Block, T> registerBlock(String name, Supplier<T> block) {
        DeferredHolder<Block, T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredHolder<Item, BlockItem> registerBlockItem(String name, DeferredHolder<Block, T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
