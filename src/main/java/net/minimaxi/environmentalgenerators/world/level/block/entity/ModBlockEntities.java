package net.minimaxi.environmentalgenerators.world.level.block.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.minimaxi.environmentalgenerators.world.level.block.ModBlocks;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EnvironmentalGenerators.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnvironmentalGeneratorBE>> ENVIRONMENTAL_GENERATOR_BE =
            BLOCK_ENTITIES.register("generator",
                    () -> BlockEntityType.Builder.of(
                            EnvironmentalGeneratorBE::new,
                            ModBlocks.ENVIRONMENTAL_GENERATOR_T1.get(),
                            ModBlocks.ENVIRONMENTAL_GENERATOR_T2.get(),
                            ModBlocks.ENVIRONMENTAL_GENERATOR_T3.get(),
                            ModBlocks.ENVIRONMENTAL_GENERATOR_T4.get()
                    ).build(null)
            );
}
