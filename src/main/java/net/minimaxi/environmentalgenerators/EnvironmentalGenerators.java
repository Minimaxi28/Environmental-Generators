package net.minimaxi.environmentalgenerators;

import net.minimaxi.environmentalgenerators.recipe.ModRecipes;
import net.minimaxi.environmentalgenerators.client.gui.EnvironmentalGeneratorScreen;
import net.minimaxi.environmentalgenerators.client.gui.ModMenuTypes;
import net.minimaxi.environmentalgenerators.world.item.ModItems;
import net.minimaxi.environmentalgenerators.world.level.block.ModBlocks;
import net.minimaxi.environmentalgenerators.world.level.block.entity.ModBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;

@Mod(EnvironmentalGenerators.MODID)
public class EnvironmentalGenerators {
    public static final String MODID = "environmentalgenerators";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EnvironmentalGenerators(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);

        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, ModConfig.SPEC);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.ENVIRONMENTAL_GENERATOR_BE.get(),
                (be, side) -> be.getEnergyStorage()
        );
    }

    @EventBusSubscriber(modid = EnvironmentalGenerators.MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.ENVIRONMENTAL_GENERATOR_MENU.get(), EnvironmentalGeneratorScreen::new);
        }
    }
}
