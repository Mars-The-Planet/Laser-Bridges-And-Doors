package com.mars.laserbridges;

import com.mars.laserbridges.blocks.ILaserGeneratingBlock;
import com.mars.laserbridges.blocks.source.ISourceBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class DyeLaserSourceDispenseBehavior implements DispenseBehavior {
    public static final DyeLaserSourceDispenseBehavior INSTANCE = new DyeLaserSourceDispenseBehavior();
    public static final MapCodec<DyeLaserSourceDispenseBehavior> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource blockSource, ItemStack itemStack) {
        DyeColor dye = itemStack.get(DataComponents.DYE);
        if (dye == null) {
            return DispenseResult.failure();
        }

        ServerLevel serverLevel = blockSource.level();
        Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        BlockPos blockPos = blockSource.pos().relative(direction);
        BlockState blockState = serverLevel.getBlockState(blockPos);

        if (blockState.getBlock() instanceof ISourceBlock sourceBlock) {
            int col = dye.getId();
//            if (blockState.getValue(ILaserGeneratingBlock.COLOR) == col) {
//                return DispenseResult.failure();
//            }

            BlockState newBS = blockState.setValue(ILaserGeneratingBlock.COLOR, col);
            serverLevel.setBlock(blockPos, newBS, Block.UPDATE_ALL);

            int redstonePower = serverLevel.getBestNeighborSignal(blockPos);
            if (newBS.getValue(ISourceBlock.POWERED) || redstonePower > 0) {
                sourceBlock.generateBridge(serverLevel, redstonePower, blockPos, newBS);
            }

            itemStack.shrink(1);
            serverLevel.gameEvent(null, GameEvent.BLOCK_CHANGE, blockPos);
            return DispenseResult.success(itemStack);
        }

        return DispenseResult.failure();
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return CODEC;
    }
}
