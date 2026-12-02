package net.minimaxi.environmentalgenerators;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minimaxi.environmentalgenerators.world.level.block.ModBlocks;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EnvironmentalGenerators.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ENVIRONMENTAL_GENERATORS =
            CREATIVE_MODE_TABS.register(EnvironmentalGenerators.MODID, () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable("creativetab.environmentalgenerators.title"))
                            .icon(() -> new ItemStack(ModBlocks.ENVIRONMENTAL_GENERATOR_T1.get()))
                            .displayItems((parameters, output) -> {
                                ModBlocks.BLOCKS.getEntries().forEach(entry -> {
                                    output.accept(entry.get());
                                });
                            })
                            .build()
            );
}
