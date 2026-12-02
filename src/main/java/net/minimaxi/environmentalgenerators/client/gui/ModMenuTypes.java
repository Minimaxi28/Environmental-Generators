package net.minimaxi.environmentalgenerators.client.gui;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, EnvironmentalGenerators.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<EnvironmentalGeneratorMenu>> ENVIRONMENTAL_GENERATOR_MENU =
            MENUS.register("environmental_generator",
                    () -> IMenuTypeExtension.create(EnvironmentalGeneratorMenu::new));
}
