package com.mars.laserbridges.blocks.receiver;

import com.mars.laserbridges.blocks.ILaserGeneratingBlock;
import com.mars.laserbridges.blocks.laser.AbstractLaserBlock;
import com.mars.laserbridges.blocks.source.ISourceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;

public interface IReceiverBlock extends ILaserGeneratingBlock {

    default void updateState(Block blockInstance, BlockState state, Level lvl, BlockPos pos) {
        Direction facing = state.getValue(ILaserGeneratingBlock.FACING);
        AttachFace face = state.getValue(ILaserGeneratingBlock.FACE);
        Direction dir = switch (face) {
            case CEILING -> Direction.DOWN;
            case FLOOR -> Direction.UP;
            default -> facing;
        };

        int currentColor = state.getValue(ILaserGeneratingBlock.COLOR);
        int newColor = currentColor;
        boolean powered = state.getValue(ILaserGeneratingBlock.POWERED);

        BlockPos checkPos = pos.relative(dir);
        BlockState checkState = lvl.getBlockState(checkPos);
        Block checkBlock = checkState.getBlock();

        boolean shouldPowered = false;

        if (checkBlock instanceof AbstractLaserBlock || (checkBlock instanceof ISourceBlock && checkState.getValue(ILaserGeneratingBlock.POWERED))) {
            Direction laserFacing = checkState.getValue(ILaserGeneratingBlock.FACING);
            AttachFace laserFace = checkState.getValue(ILaserGeneratingBlock.FACE);
            Direction laserDir = switch (laserFace) {
                case CEILING -> Direction.DOWN;
                case FLOOR -> Direction.UP;
                default -> laserFacing;
            };
            int laserColor = checkState.getValue(ILaserGeneratingBlock.COLOR);

            // Is laser pointing directly into the receiver?
            if (laserDir == dir.getOpposite()) {
                shouldPowered = true;
                newColor = laserColor;
            }
        }

        if (powered != shouldPowered || currentColor != newColor) {
            lvl.setBlock(pos, state.setValue(POWERED, shouldPowered).setValue(COLOR, newColor), Block.UPDATE_ALL);

            if (powered != shouldPowered) {
                lvl.updateNeighborsAt(pos, blockInstance);
                lvl.updateNeighborsAt(pos.relative(dir.getOpposite()), blockInstance);
            }
        }
    }

    default InteractionResult handleUseItemOn(ItemStack stack, BlockState state, Level lvl, BlockPos pos, Player player) {
        Item item = stack.getItem();
        if (item instanceof DyeItem) {
            int col = stack.get(DataComponents.DYE).getId();
            stack.consume(1, player);
            player.awardStat(Stats.ITEM_USED.get(item));
            lvl.setBlock(pos, state.setValue(COLOR, col), 3);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    default boolean handleIsSignalSource() {
        return true;
    }

    default int handleGetSignal(BlockState state, Direction direction) {
        Direction facing = state.getValue(ILaserGeneratingBlock.FACING);

        if (direction == facing.getOpposite()) {
            return 0;
        }

        return state.getValue(POWERED) ? 15 : 0;
    }
}
