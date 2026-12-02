package net.minimaxi.environmentalgenerators.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;

public class EnvironmentalGeneratorScreen extends AbstractContainerScreen<EnvironmentalGeneratorMenu> {
    private static final int BG_WIDTH = 182, BG_HEIGHT = 100;

    private static final ResourceLocation BG_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "textures/gui/environmental_generator_bg.png");

    private static final ResourceLocation ENERGY_BAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "textures/gui/energy_bar.png");
    private static final int ENERGY_BAR_HEIGHT = 90,
            ENERGY_BAR_WIDTH = 28,
            ENERGY_BAR_TEX_SIZE = 128,
            BAR_X = 5, BAR_Y = 5;

    private static final int STATUS_BUTTON_WIDTH = 22, STATUS_BUTTON_HEIGHT = 18,
            STATUS_BUTTON_X = BG_WIDTH - STATUS_BUTTON_WIDTH - 5, STATUS_BUTTON_Y = BG_HEIGHT - STATUS_BUTTON_HEIGHT - 5;

    private static final Component STATUS_TEXT = Component.literal("Status:");
    private int statusTextX;
    private int statusTextY;

    private Button toggleButton;

    public EnvironmentalGeneratorScreen(EnvironmentalGeneratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = BG_WIDTH;
        this.imageHeight = BG_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();

        statusTextX = STATUS_BUTTON_X - font.width(STATUS_TEXT) - 2;
        statusTextY = STATUS_BUTTON_Y + STATUS_BUTTON_HEIGHT / 2 - font.lineHeight / 2;

        toggleButton = addRenderableWidget(Button.builder(getStatusButtonLabel(), b -> sendButton(
                        menu.isEnabled() ? EnvironmentalGeneratorMenu.BUTTON_OFF : EnvironmentalGeneratorMenu.BUTTON_ON))
                .bounds(leftPos + STATUS_BUTTON_X, topPos + STATUS_BUTTON_Y, STATUS_BUTTON_WIDTH, STATUS_BUTTON_HEIGHT)
                .build());
    }

    private Component getStatusButtonLabel() {
        return Component.literal(menu.isEnabled() ? "On" : "Off");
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
        // name of the block
        g.drawString(font, title, titleLabelX + ENERGY_BAR_WIDTH, titleLabelY, 0x404040, false);

        g.drawString(font, STATUS_TEXT, statusTextX, statusTextY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        toggleButton.setMessage(getStatusButtonLabel());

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