package com.mars.laserbridges;

import com.google.common.collect.Lists;
import com.mars.deimos.config.DeimosConfig;
import com.mars.deimos.datagen.DeimosRecipeGenerator;
import com.mars.laserbridges.blocks.ILaserGeneratingBlock;
import com.mars.laserbridges.blocks.source.ISourceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import static com.mars.laserbridges.Constants.*;
import static com.mars.laserbridges.Constants.BRIDGE_ATTACHED_SOURCE_BLOCK_NAME;
import static com.mars.laserbridges.Constants.BRIDGE_SOURCE_BLOCK_NAME;
import static com.mars.laserbridges.Constants.FENCE_ATTACHED_SOURCE_BLOCK_NAME;
import static com.mars.laserbridges.Constants.FENCE_SOURCE_BLOCK_NAME;

public class CommonClass {

    public static void init() {

        ModRegistry.RegisterSetup();

        DeimosConfig.init(MOD_ID, LaserBridgesConfig.class);

        // Dispensers dying laser sources
        DefaultDispenseItemBehavior dyeBehavior = new OptionalDispenseItemBehavior() {
            protected ItemStack execute(BlockSource blockSource, ItemStack stack) {
                ServerLevel serverLevel = blockSource.getLevel();
                Direction direction = (Direction)blockSource.getBlockState().getValue(DispenserBlock.FACING);
                BlockPos blockPos = blockSource.getPos().relative(direction);
                BlockState blockState = serverLevel.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (block instanceof ISourceBlock) {
                    Item item = stack.getItem();
                    int col = ((DyeItem) item).getDyeColor().getId();
                    serverLevel.setBlock(blockPos, blockState.setValue(ILaserGeneratingBlock.COLOR, col), 2);
                    stack.shrink(1);
                    serverLevel.gameEvent((Entity)null, GameEvent.BLOCK_CHANGE, blockPos);
                    this.setSuccess(true);
                    return stack;
                }
                return super.execute(blockSource, stack);
            }
        };

        DispenserBlock.registerBehavior(Items.WHITE_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.ORANGE_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.MAGENTA_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.LIGHT_BLUE_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.YELLOW_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.LIME_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.PINK_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.GRAY_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.LIGHT_GRAY_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.CYAN_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.PURPLE_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.BLUE_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.BROWN_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.GREEN_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.RED_DYE, dyeBehavior);
        DispenserBlock.registerBehavior(Items.BLACK_DYE, dyeBehavior);

        // Recipe generation
        String attachedBridgeID = new ResourceLocation(MOD_ID, BRIDGE_ATTACHED_SOURCE_BLOCK_NAME).toString();
        String attachedFenceID = new ResourceLocation(MOD_ID, FENCE_ATTACHED_SOURCE_BLOCK_NAME).toString();
        String bridgeID = new ResourceLocation(MOD_ID, BRIDGE_SOURCE_BLOCK_NAME).toString();
        String fenceID = new ResourceLocation(MOD_ID, FENCE_SOURCE_BLOCK_NAME).toString();

        DeimosRecipeGenerator.createShapedRecipeJson(
                Lists.newArrayList("minecraft:iron_ingot", "minecraft:glass", "minecraft:end_crystal"),
                Lists.newArrayList("IGI", "IEI", "III"), attachedBridgeID);

        DeimosRecipeGenerator.createShapedRecipeJson(
                Lists.newArrayList("minecraft:iron_ingot", "minecraft:end_crystal", "minecraft:glass"),
                Lists.newArrayList("III", "IEG", "III"), attachedFenceID);

        DeimosRecipeGenerator.createItemConvertorJson(attachedBridgeID, attachedFenceID, 1);
        DeimosRecipeGenerator.createItemConvertorJson(attachedFenceID, attachedBridgeID, 1);

        DeimosRecipeGenerator.createShapedRecipeJson(
                Lists.newArrayList(attachedBridgeID, "minecraft:iron_ingot"),
                Lists.newArrayList(" B ", "III", "III"), bridgeID);

        DeimosRecipeGenerator.createShapedRecipeJson(
                Lists.newArrayList("minecraft:iron_ingot", attachedFenceID),
                Lists.newArrayList("II ", "IIF", "II "), fenceID);

        DeimosRecipeGenerator.createItemConvertorJson(bridgeID, fenceID, 1);
        DeimosRecipeGenerator.createItemConvertorJson(fenceID, bridgeID, 1);

        String attachedBridgeReceiverID = new ResourceLocation(MOD_ID, BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME).toString();
        String attachedFenceReceiverID = new ResourceLocation(MOD_ID, FENCE_ATTACHED_RECEIVER_BLOCK_NAME).toString();


        DeimosRecipeGenerator.createShapedRecipeJson(
                Lists.newArrayList("minecraft:iron_ingot", "minecraft:glass", "minecraft:redstone"),
                Lists.newArrayList("IGI", "IEI", "III"), attachedBridgeReceiverID);

        DeimosRecipeGenerator.createShapedRecipeJson(
                Lists.newArrayList("minecraft:iron_ingot", "minecraft:redstone", "minecraft:glass"),
                Lists.newArrayList("III", "IEG", "III"), attachedFenceReceiverID);

        DeimosRecipeGenerator.createItemConvertorJson(attachedBridgeReceiverID, attachedFenceReceiverID, 1);
        DeimosRecipeGenerator.createItemConvertorJson(attachedFenceReceiverID, attachedBridgeReceiverID, 1);
    }
}
