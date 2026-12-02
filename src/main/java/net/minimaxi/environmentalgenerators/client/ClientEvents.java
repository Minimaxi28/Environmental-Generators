package net.minimaxi.environmentalgenerators.client;

import net.minecraft.client.Minecraft;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = EnvironmentalGenerators.MODID)
public class ClientEvents {
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
        if (Minecraft.getInstance().player == null) return;
        VolumeRendererOverlay.onRenderLevel(event.getCamera());
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        VolumeRendererOverlay.clearAll();
    }
}