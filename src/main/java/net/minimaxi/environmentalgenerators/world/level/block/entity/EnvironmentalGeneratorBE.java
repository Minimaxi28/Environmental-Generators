package net.minimaxi.environmentalgenerators.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minimaxi.environmentalgenerators.ModConfig;
import net.minimaxi.environmentalgenerators.recipe.GeneratorRecipes;
import net.minimaxi.environmentalgenerators.client.gui.EnvironmentalGeneratorMenu;
import net.minimaxi.environmentalgenerators.world.level.block.EnvironmentalGeneratorBlock;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

public class EnvironmentalGeneratorBE extends BlockEntity implements MenuProvider {
    private final GeneratorEnergy energyStorage;
    private boolean enabled = true;
    private final int tier;
    private int energyProducedLastWorkingTick;
    private boolean soundON = true;
    private boolean particlesON = true;

    public EnvironmentalGeneratorBE(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.ENVIRONMENTAL_GENERATOR_BE.get(), pPos, pBlockState);
        this.tier = pBlockState.getBlock() instanceof EnvironmentalGeneratorBlock block ? block.getTier() : 1;
        this.energyStorage = new GeneratorEnergy(ModConfig.getEnergyStorageForTier(this.tier));
    }

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() & 0xFFFF;
                case 1 -> energyStorage.getEnergyStored() >>> 16;
                case 2 -> energyStorage.getMaxEnergyStored() & 0xFFFF;
                case 3 -> energyStorage.getMaxEnergyStored() >>> 16;
                case 4 -> enabled ? 1 : 0;
                case 5 -> getAreaSize();
                case 6 -> getEnergyProducedLastWorkingTick();
                case 7 -> soundON ? 1 : 0;
                case 8 -> particlesON ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) { /* server-authoritative, nothing to do */ }

        @Override
        public int getCount() {
            return 9;
        }
    };

    private class GeneratorEnergy extends EnergyStorage {
        GeneratorEnergy(int capacity) {
            super(capacity, 0, Integer.MAX_VALUE);
        }

        int generate(int amount) {
            int before = this.energy;
            this.energy = Math.min(this.capacity, this.energy + amount);
            int added = this.energy - before;
            if (added != 0) setChanged();
            return added;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int extracted = super.extractEnergy(toExtract, simulate);
            if (extracted > 0 && !simulate) setChanged();
            return extracted;
        }
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            setChanged();
        }
    }

    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new EnvironmentalGeneratorMenu(containerId, inventory, worldPosition, data);
    }

    /* custom particles
    private static SimpleParticleType eatingParticle = ParticleTypes.CRIT;
    */

    private int getTickRate() {
        return ModConfig.getGenerationTickRateForTier(tier);
    }

    private int getAreaSize() {
        return ModConfig.getAreaSizeForTier(tier);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energyStorage", energyStorage.serializeNBT(registries));
        tag.putBoolean("enabled", enabled);
        tag.putBoolean("soundON", soundON);
        tag.putBoolean("particlesON", particlesON);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energyStorage")) energyStorage.deserializeNBT(registries, tag.get("energyStorage"));
        if (tag.contains("enabled")) enabled = tag.getBoolean("enabled");
        if (tag.contains("soundON")) soundON = tag.getBoolean("soundON");
        if (tag.contains("particlesON")) particlesON = tag.getBoolean("particlesON");
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, EnvironmentalGeneratorBE be) {
        if (!be.enabled) {
            if (blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE)) {
                level.setBlock(blockPos, blockState.setValue(EnvironmentalGeneratorBlock.ACTIVE, false), Block.UPDATE_ALL);
            }
            pushPower(level, blockPos, be);
            return;
        }

        if (level.getGameTime() % be.getTickRate() == 0) {
            int room = be.energyStorage.getMaxEnergyStored() - be.energyStorage.getEnergyStored();

            if (room > 0) {
                // for custom particles
                // List<BlockPos> blockPosToEat = new ArrayList<>();
                // for breaking sounds per block type
                // Map<Block, BlockPos> soundsToPlay = new HashMap<>();

                long energyToGenerate = 0;

                int aS = be.getAreaSize();

                for (BlockPos pos : BlockPos.betweenClosed(blockPos.offset(-aS, -aS, -aS), blockPos.offset(aS, aS, aS))) {
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) continue;
                    if (pos.equals(blockPos)) continue;

                    GeneratorRecipes.Entry entry = GeneratorRecipes.getEntry(level, state);
                    if (entry == null) continue;

                    if (entry.decayChance() > 0.0F) {
                        if (energyToGenerate + entry.energy() > room) continue;

                        if(level.random.nextFloat() * 100.0F < entry.decayChance()) {
                            // for custom particles
                            //blockPosToEat.add(pos.immutable());

                            // for breaking sounds per block type
                            // soundsToPlay.putIfAbsent(state.getBlock(), pos.immutable());

                            boolean sound = be.getSoundON();
                            boolean particles = be.getParticlesON();

                            if(sound && particles) {
                                level.levelEvent(2001, pos, Block.getId(state));
                            } else if (sound) {
                                level.playSound(null, pos, state.getSoundType().getBreakSound(),
                                        SoundSource.BLOCKS, 1.0F, 1.0F);
                            } else if (particles) {
                                if(level instanceof ServerLevel sl) {
                                    sl.sendParticles(
                                            new net.minecraft.core.particles.BlockParticleOption(
                                                    ParticleTypes.BLOCK, state),
                                            pos.getX() + 0.5,
                                            pos.getY() + 0.5,
                                            pos.getZ() + 0.5,
                                            10,
                                            0.25,
                                            0.25,
                                            0.25,
                                            0.05
                                    );
                                }
                            }

                            Block replacement = entry.pickReplacement(level.random);
                            if (replacement == null) {
                                level.removeBlock(pos, false);
                            } else {
                                level.setBlock(pos, replacement.defaultBlockState(), Block.UPDATE_ALL);
                            }
                        }
                    }
                    energyToGenerate += entry.energy();
                }
                /* for breaking sounds per block type
                for (Map.Entry<Block, BlockPos> e : soundsToPlay.entrySet()) {
                    SoundType soundType = e.getKey().defaultBlockState().getSoundType();
                    level.playSound(null, blockPos, soundType.getBreakSound(), SoundSource.BLOCKS,
                            (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
                }*/

                int energyGenerated = be.energyStorage.generate((int) Math.min(energyToGenerate, room));
                be.setEnergyProducedLastWorkingTick(energyGenerated);

                if(energyGenerated > 0) {
                    if (!blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE)) {
                        level.setBlock(blockPos, blockState.setValue(EnvironmentalGeneratorBlock.ACTIVE, true), Block.UPDATE_ALL);
                    }
                    /* custom particles
                    if (level instanceof ServerLevel serverLevel) {
                        for (BlockPos pos : blockPosToEat) {
                            serverLevel.sendParticles(
                                    eatingParticle,
                                    pos.getX() + 0.5,
                                    pos.getY() + 0.5,
                                    pos.getZ() + 0.5,
                                    5,
                                    0.25, 0.25, 0.25,
                                    0.02);
                        }
                    }*/
                } else {
                    if (blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE)) {
                        level.setBlock(blockPos, blockState.setValue(EnvironmentalGeneratorBlock.ACTIVE, false), Block.UPDATE_ALL);
                    }
                }
            } else {
                if (blockState.getValue(EnvironmentalGeneratorBlock.ACTIVE)) {
                    level.setBlock(blockPos, blockState.setValue(EnvironmentalGeneratorBlock.ACTIVE, false), Block.UPDATE_ALL);
                }
            }
        }

        pushPower(level, blockPos, be);
    }

    private static void pushPower(Level level, BlockPos blockPos, EnvironmentalGeneratorBE be) {
        for (Direction dir : Direction.values()) {
            IEnergyStorage target = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK, blockPos.relative(dir), dir.getOpposite());
            if (target != null && target.canReceive()) {
                int offered = be.energyStorage.extractEnergy(Integer.MAX_VALUE, true);
                int accepted = target.receiveEnergy(offered, false);
                be.energyStorage.extractEnergy(accepted, false);
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    public void setEnergyProducedLastWorkingTick(int energy) {
        this.energyProducedLastWorkingTick = energy;
    }

    public int getEnergyProducedLastWorkingTick() {
        return energyProducedLastWorkingTick;
    }

    public void setSoundON(boolean soundON) {
        if (this.soundON != soundON) {
            this.soundON = soundON;
            setChanged();
        }
    }

    public boolean getSoundON() {
        return soundON;
    }

    public void setParticlesON(boolean particlesON) {
        if (this.particlesON != particlesON) {
            this.particlesON = particlesON;
            setChanged();
        }
    }

    public boolean getParticlesON() {
        return particlesON;
    }
}
