package net.minimaxi.environmentalgenerators.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.minimaxi.environmentalgenerators.client.VolumeRendererOverlay;

public class EnvironmentalGeneratorScreen extends AbstractContainerScreen<EnvironmentalGeneratorMenu> {
    private static final int BG_WIDTH = 156, BG_HEIGHT = 110;

    private static final ResourceLocation BG_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "textures/gui/environmental_generator_bg.png");

    private static final ResourceLocation ENERGY_BAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "textures/gui/energy_bar.png");
    private static final int ENERGY_BAR_HEIGHT = 90,
            ENERGY_BAR_WIDTH = 28,
            ENERGY_BAR_TEX_SIZE = 128,
            BAR_X = 5, BAR_Y = 15;

    private static final int STATUS_BUTTON_WIDTH = 22, STATUS_BUTTON_HEIGHT = 18,
            STATUS_BUTTON_X = BG_WIDTH - STATUS_BUTTON_WIDTH - 5, STATUS_BUTTON_Y = BG_HEIGHT - STATUS_BUTTON_HEIGHT - 5;

    private static final int AREA_BUTTON_WIDTH = 22, AREA_BUTTON_HEIGHT = 18,
            AREA_BUTTON_X = BG_WIDTH - AREA_BUTTON_WIDTH - 5, AREA_BUTTON_Y = STATUS_BUTTON_Y - AREA_BUTTON_HEIGHT - 5;

    private static final int SOUND_BUTTON_WIDTH = 22, SOUND_BUTTON_HEIGHT = 18,
            SOUND_BUTTON_X = BG_WIDTH - SOUND_BUTTON_WIDTH - 5, SOUND_BUTTON_Y = AREA_BUTTON_Y - SOUND_BUTTON_HEIGHT - 5;

    private static final int PARTICLES_BUTTON_WIDTH = 22, PARTICLES_BUTTON_HEIGHT = 18,
            PARTICLES_BUTTON_X = BG_WIDTH - PARTICLES_BUTTON_WIDTH - 5, PARTICLES_BUTTON_Y = SOUND_BUTTON_Y - PARTICLES_BUTTON_HEIGHT - 5;

    private static final Component STATUS_TEXT = Component.translatable("menu.environmentalgenerators.status");
    private static final Component AREA_TEXT = Component.translatable("menu.environmentalgenerators.area_overlay");
    private static final Component SOUND_TEXT = Component.translatable("menu.environmentalgenerators.sound");
    private static final Component PARTICLES_TEXT = Component.translatable("menu.environmentalgenerators.particles");

    private float titleScale = 1.0F;
    private float titleX;

    private int statusTextX;
    private int statusTextY;
    private int areaTextX;
    private int areaTextY;
    private int soundTextX;
    private int soundTextY;
    private int particlesTextX;
    private int particlesTextY;

    private Button statusButton;
    private Button soundButton;
    private Button particlesButton;

    public EnvironmentalGeneratorScreen(EnvironmentalGeneratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = BG_WIDTH;
        this.imageHeight = BG_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();

        int maxTitleWidth = imageWidth - 16; // 8px padding on each side
        int titleWidth = font.width(title); // current width of the title
        titleScale = titleWidth > maxTitleWidth
                ? Math.max((float) maxTitleWidth / titleWidth, 0.5F)
                : 1.0F;

        // to center the title
        titleX = (imageWidth - titleWidth * titleScale) / 2f;

        statusTextX = STATUS_BUTTON_X - font.width(STATUS_TEXT) - 2;
        statusTextY = STATUS_BUTTON_Y + STATUS_BUTTON_HEIGHT / 2 - font.lineHeight / 2;
        areaTextX = AREA_BUTTON_X - font.width(AREA_TEXT) - 2;
        areaTextY = AREA_BUTTON_Y + AREA_BUTTON_HEIGHT / 2 - font.lineHeight / 2;
        soundTextX = SOUND_BUTTON_X - font.width(SOUND_TEXT) - 2;
        soundTextY = SOUND_BUTTON_Y + SOUND_BUTTON_HEIGHT / 2 - font.lineHeight / 2;
        particlesTextX = PARTICLES_BUTTON_X - font.width(PARTICLES_TEXT) - 2;
        particlesTextY = PARTICLES_BUTTON_Y + PARTICLES_BUTTON_HEIGHT / 2 - font.lineHeight / 2;

        // status button
        statusButton = addRenderableWidget(Button.builder(getStatusButtonLabel(), b -> sendButton(
                        menu.isEnabled() ? EnvironmentalGeneratorMenu.BUTTON_OFF : EnvironmentalGeneratorMenu.BUTTON_ON))
                .bounds(leftPos + STATUS_BUTTON_X, topPos + STATUS_BUTTON_Y, STATUS_BUTTON_WIDTH, STATUS_BUTTON_HEIGHT)
                .build());

        // area overlay button
        addRenderableWidget(Button.builder(Component.literal(""), b -> toggleOverlay())
                .bounds(leftPos + AREA_BUTTON_X, topPos + AREA_BUTTON_Y, AREA_BUTTON_WIDTH, AREA_BUTTON_HEIGHT)
                .build());

        // breaking sound button
        soundButton = addRenderableWidget(Button.builder(Component.literal(""), b -> sendButton(
                        menu.isSoundON() ? EnvironmentalGeneratorMenu.BUTTON_SOUND_OFF : EnvironmentalGeneratorMenu.BUTTON_SOUND_ON))
                .bounds(leftPos + SOUND_BUTTON_X, topPos + SOUND_BUTTON_Y, SOUND_BUTTON_WIDTH, SOUND_BUTTON_HEIGHT)
                .build());

        // breaking particles button
        particlesButton = addRenderableWidget(Button.builder(Component.literal(""), b -> sendButton(
                        menu.isParticlesON() ? EnvironmentalGeneratorMenu.BUTTON_PARTICLES_OFF : EnvironmentalGeneratorMenu.BUTTON_PARTICLES_ON))
                .bounds(leftPos + PARTICLES_BUTTON_X, topPos + PARTICLES_BUTTON_Y, PARTICLES_BUTTON_WIDTH, PARTICLES_BUTTON_HEIGHT)
                .build());
    }

    private Component getStatusButtonLabel() {
        return Component.translatable(menu.isEnabled() ? "options.on" : "options.off");
    }

    private Component getSoundButtonLabel() {
        return Component.translatable(menu.isSoundON() ? "options.on" : "options.off");
    }

    private Component getParticlesButtonLabel() {
        return Component.translatable(menu.isParticlesON() ? "options.on" : "options.off");
    }

    private void toggleOverlay() {
        var level = this.minecraft.level;
        if (level == null) return;
        BlockPos pos = menu.getPos();

        if (VolumeRendererOverlay.has(level.dimension(), pos)) {
            VolumeRendererOverlay.remove(level.dimension(), pos);
        } else {
            VolumeRendererOverlay.set(level.dimension(), pos, menu.getAreaSize());
        }
    }

    private void sendButton(int id) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(BG_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int x = leftPos + BAR_X, y = topPos + BAR_Y;

        // empty energy bar
        g.blit(ENERGY_BAR_TEXTURE, x, y,
                0, 0,
                ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT,
                ENERGY_BAR_TEX_SIZE, ENERGY_BAR_TEX_SIZE);

        // full energy bar
        int max = menu.getMaxEnergy();
        int filled = max > 0 ? (int) ((long) ENERGY_BAR_HEIGHT * menu.getEnergy() / max) : 0;
        filled = Math.min(filled, ENERGY_BAR_HEIGHT);
        if (filled > 0) {
            int offset = ENERGY_BAR_HEIGHT - filled;
            g.blit(ENERGY_BAR_TEXTURE,
                    x, y + offset,
                    ENERGY_BAR_WIDTH, offset,
                    ENERGY_BAR_WIDTH, filled,
                    ENERGY_BAR_TEX_SIZE, ENERGY_BAR_TEX_SIZE);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // name of the block, scaled down to fit the background
        g.pose().pushPose();
        g.pose().translate(titleX, titleLabelY, 0);
        g.pose().scale(titleScale, titleScale, 1.0F);
        g.drawString(font, title, 0, 0, 0x404040, false);
        g.pose().popPose();

        // other texts
        g.drawString(font, STATUS_TEXT, statusTextX, statusTextY, 0x404040, false);
        g.drawString(font, AREA_TEXT, areaTextX, areaTextY, 0x404040, false);
        g.drawString(font, SOUND_TEXT, soundTextX, soundTextY, 0x404040, false);
        g.drawString(font, PARTICLES_TEXT, particlesTextX, particlesTextY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        statusButton.setMessage(getStatusButtonLabel());
        soundButton.setMessage(getSoundButtonLabel());
        particlesButton.setMessage(getParticlesButtonLabel());

        int x = leftPos + BAR_X, y = topPos + BAR_Y;
        if (mouseX >= x && mouseX < x + ENERGY_BAR_WIDTH
                && mouseY >= y && mouseY < y + ENERGY_BAR_HEIGHT) {
            g.renderTooltip(font,
                    Component.literal(menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE"),
                    mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }
}