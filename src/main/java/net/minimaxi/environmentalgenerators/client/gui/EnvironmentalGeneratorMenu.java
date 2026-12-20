package net.minimaxi.environmentalgenerators.client.gui;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minimaxi.environmentalgenerators.world.level.block.entity.EnvironmentalGeneratorBE;

public class EnvironmentalGeneratorMenu extends AbstractContainerMenu {
    public static final int BUTTON_OFF = 0;
    public static final int BUTTON_ON = 1;
    public static final int BUTTON_SOUND_ON = 2;
    public static final int BUTTON_SOUND_OFF = 3;
    public static final int BUTTON_PARTICLES_ON = 4;
    public static final int BUTTON_PARTICLES_OFF = 5;

    private final BlockPos pos;
    private final ContainerData data;
    private final Level level;

    // client constructor (called from the MenuType)
    public EnvironmentalGeneratorMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos(), new SimpleContainerData(9));
    }

    // server constructor
    public EnvironmentalGeneratorMenu(int id, Inventory inv, BlockPos pos, ContainerData data) {
        super(ModMenuTypes.ENVIRONMENTAL_GENERATOR_MENU.get(), id);
        checkContainerDataCount(data, 9);
        this.pos = pos;
        this.data = data;
        this.level = inv.player.level();
        addDataSlots(data); // enables automatic syncing
    }

    public BlockPos getPos() { return pos; }

    public int getEnergy() {
        return (data.get(0) & 0xFFFF) | (data.get(1) << 16);
    }

    public int getMaxEnergy() {
        return (data.get(2) & 0xFFFF) | (data.get(3) << 16);
    }

    public boolean isEnabled() {
        return data.get(4) != 0;
    }

    public int getAreaSize() { return data.get(5); }

    public int getEnergyProducedLastWorkingTick() {
        return data.get(6);
    }

    public boolean isSoundON() {
        return data.get(7) != 0;
    }

    public boolean isParticlesON() {
        return data.get(8) != 0;
    }

    // Called on the server when the client presses a button
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (level.getBlockEntity(pos) instanceof EnvironmentalGeneratorBE be) {
            switch(id) {
                case BUTTON_ON:
                    be.setEnabled(true);
                    return true;
                case BUTTON_OFF:
                    be.setEnabled(false);
                    return true;
                case BUTTON_SOUND_ON:
                    be.setSoundON(true);
                    return true;
                case BUTTON_SOUND_OFF:
                    be.setSoundON(false);
                    return true;
                case BUTTON_PARTICLES_ON:
                    be.setParticlesON(true);
                    return true;
                case BUTTON_PARTICLES_OFF:
                    be.setParticlesON(false);
                    return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY; // no item slots
    }

    @Override
    public boolean stillValid(Player player) {
        return level.getBlockEntity(pos) instanceof EnvironmentalGeneratorBE
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}