package net.minimaxi.environmentalgenerators.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minimaxi.environmentalgenerators.ModConfig;
import net.minimaxi.environmentalgenerators.client.VolumeRendererOverlay;
import net.minimaxi.environmentalgenerators.world.level.block.entity.ModBlockEntities;
import net.minimaxi.environmentalgenerators.world.level.block.entity.EnvironmentalGeneratorBE;
import org.jetbrains.annotations.Nullable;

public class EnvironmentalGeneratorBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public static final MapCodec<EnvironmentalGeneratorBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    propertiesCodec(),
                    Codec.INT.fieldOf("tier").forGetter(block -> block.tier)
            ).apply(instance, EnvironmentalGeneratorBlock::new)
    );

    final int tier;

    @Override
    public MapCodec<EnvironmentalGeneratorBlock> codec() {
        return CODEC;
    }

    public EnvironmentalGeneratorBlock(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new EnvironmentalGeneratorBE(blockPos, blockState);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;

        return createTickerHelper(type, ModBlockEntities.ENVIRONMENTAL_GENERATOR_BE.get(), EnvironmentalGeneratorBE::serverTick);
    }

    public int getTier() {
        return tier;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                if(VolumeRendererOverlay.has(level.dimension(), pos)) {
                    VolumeRendererOverlay.remove(level.dimension(), pos);
                } else {
                    VolumeRendererOverlay.set(level.dimension(), pos, getRange());
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof EnvironmentalGeneratorBE) {
            player.openMenu((MenuProvider) blockEntity, pos);
        }
        return InteractionResult.CONSUME;
    }

    public int getRange() {
        return ModConfig.getAreaSizeForTier(tier);
    }
}
