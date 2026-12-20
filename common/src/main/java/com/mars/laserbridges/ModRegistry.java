package com.mars.laserbridges;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mars.laserbridges.blocks.laser.LaserBridgeBlock;
import com.mars.laserbridges.blocks.laser.LaserFenceBlock;
import com.mars.laserbridges.blocks.receiver.BridgeAttachedReceiverBlock;
import com.mars.laserbridges.blocks.receiver.FenceAttachedReceiverBlock;
import com.mars.laserbridges.blocks.source.BridgeAttachedSourceBlock;
import com.mars.laserbridges.blocks.source.BridgeSourceBlock;
import com.mars.laserbridges.blocks.source.FenceAttachedSourceBlock;
import com.mars.laserbridges.blocks.source.FenceSourceBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.List;

import static com.mars.laserbridges.Constants.*;
import static com.mars.laserbridges.Constants.MOD_ID;
import static com.mars.laserbridges.Constants.OFF_NAME;

public class ModRegistry {
    public static final HashMap<String, Supplier<Block>> BLOCKS_REG = new HashMap<>();
    public static final HashMap<String, Supplier<BlockItem>> BLOCK_ITEMS_REG = new HashMap<>();
    public static final HashMap<String, Supplier<SoundEvent>> SOUND_EVENTS_REG = new HashMap<>();

    public static final HashMap<String, Supplier<MapCodec<? extends DispenseBehavior>>> DISPENSE_BEHAVIOR_TYPES_REG = new HashMap<>();
    public static final Supplier<MapCodec<? extends DispenseBehavior>> DYE_LASER_SOURCE_BEHAVIOR =
            Suppliers.memoize(() -> DyeLaserSourceDispenseBehavior.CODEC);
    public static final ResourceKey<List<DispenseBehavior>> DYE_LASER_SOURCE_KEY = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, Constants.DYE_LASER_SOURCE_BEHAVIOR_NAME)
    );

    // BLocks
    public static final Supplier<Block> BRIDGE_ATTACHED_SOURCE_BLOCK = Suppliers.memoize(() ->
            new BridgeAttachedSourceBlock(blockProps(BRIDGE_ATTACHED_SOURCE_BLOCK_NAME).strength(0.8f).noOcclusion().lightLevel((state) -> state.getValue(BlockStateProperties.POWERED) ? LIGHT : 0)));

    public static final Supplier<Block> FENCE_ATTACHED_SOURCE_BLOCK = Suppliers.memoize(() ->
            new FenceAttachedSourceBlock(blockProps(FENCE_ATTACHED_SOURCE_BLOCK_NAME).strength(0.8f).noOcclusion().lightLevel((state) -> state.getValue(BlockStateProperties.POWERED) ? LIGHT : 0)));

    public static final Supplier<Block> BRIDGE_SOURCE_BLOCK = Suppliers.memoize(() ->
            new BridgeSourceBlock(blockProps(BRIDGE_SOURCE_BLOCK_NAME).strength(0.8f).noOcclusion().lightLevel((state) -> LIGHT)));

    public static final Supplier<Block> FENCE_SOURCE_BLOCK = Suppliers.memoize(() ->
            new FenceSourceBlock(blockProps(FENCE_SOURCE_BLOCK_NAME).strength(0.8f).noOcclusion().lightLevel((state) -> LIGHT)));

    public static final Supplier<Block> LASER_BRIDGE_BLOCK = Suppliers.memoize(() ->
            new LaserBridgeBlock(blockProps(LASER_BRIDGE_BLOCK_NAME).strength(-1.0F, 3600000.0F).noOcclusion().lightLevel((state) -> LIGHT)));

    public static final Supplier<Block> LASER_FENCE_BLOCK = Suppliers.memoize(() ->
            new LaserFenceBlock(blockProps(LASER_FENCE_BLOCK_NAME).strength(-1.0F, 3600000.0F).noOcclusion().lightLevel((state) -> LIGHT)));

    public static final Supplier<Block> BRIDGE_ATTACHED_RECEIVER_BLOCK = Suppliers.memoize(() ->
            new BridgeAttachedReceiverBlock(blockProps(BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME).strength(0.8f).noOcclusion().lightLevel((state) -> state.getValue(BlockStateProperties.POWERED) ? LIGHT : 0)));

    public static final Supplier<Block> FENCE_ATTACHED_RECEIVER_BLOCK = Suppliers.memoize(() ->
            new FenceAttachedReceiverBlock(blockProps(FENCE_ATTACHED_RECEIVER_BLOCK_NAME).strength(0.8f).noOcclusion().lightLevel((state) -> state.getValue(BlockStateProperties.POWERED) ? LIGHT : 0)));


    // Items
    public static final Supplier<BlockItem> BRIDGE_ATTACHED_SOURCE_BLOCK_ITEM = Suppliers.memoize(() ->
            new BlockItem(BRIDGE_ATTACHED_SOURCE_BLOCK.get(), itemProps(BRIDGE_ATTACHED_SOURCE_BLOCK_NAME)));

    public static final Supplier<BlockItem> FENCE_ATTACHED_SOURCE_BLOCK_ITEM = Suppliers.memoize(() ->
            new BlockItem(FENCE_ATTACHED_SOURCE_BLOCK.get(), itemProps(FENCE_ATTACHED_SOURCE_BLOCK_NAME)));

    public static final Supplier<BlockItem> BRIDGE_SOURCE_BLOCK_ITEM = Suppliers.memoize(() ->
            new BlockItem(BRIDGE_SOURCE_BLOCK.get(), itemProps(BRIDGE_SOURCE_BLOCK_NAME)));

    public static final Supplier<BlockItem> FENCE_SOURCE_BLOCK_ITEM = Suppliers.memoize(() ->
            new BlockItem(FENCE_SOURCE_BLOCK.get(), itemProps(FENCE_SOURCE_BLOCK_NAME)));

    public static final Supplier<BlockItem> BRIDGE_ATTACHED_RECEIVER_BLOCK_ITEM = Suppliers.memoize(() ->
            new BlockItem(BRIDGE_ATTACHED_RECEIVER_BLOCK.get(), itemProps(BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME)));

    public static final Supplier<BlockItem> FENCE_ATTACHED_RECEIVER_BLOCK_ITEM = Suppliers.memoize(() ->
            new BlockItem(FENCE_ATTACHED_RECEIVER_BLOCK.get(), itemProps(FENCE_ATTACHED_RECEIVER_BLOCK_NAME)));


    // Sound Events
    public static final Supplier<SoundEvent> SOUND_ON = Suppliers.memoize(() ->
            SoundEvent.createFixedRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, ON_NAME), 75f));

    public static final Supplier<SoundEvent> SOUND_OFF = Suppliers.memoize(() ->
            SoundEvent.createFixedRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, OFF_NAME), 75f));

    public static void RegisterSetup() {
        // Blocks
        BLOCKS_REG.put(BRIDGE_ATTACHED_SOURCE_BLOCK_NAME, BRIDGE_ATTACHED_SOURCE_BLOCK);
        BLOCKS_REG.put(LASER_BRIDGE_BLOCK_NAME, LASER_BRIDGE_BLOCK);
        BLOCKS_REG.put(BRIDGE_SOURCE_BLOCK_NAME, BRIDGE_SOURCE_BLOCK);
        BLOCKS_REG.put(FENCE_SOURCE_BLOCK_NAME, FENCE_SOURCE_BLOCK);

        BLOCKS_REG.put(FENCE_ATTACHED_SOURCE_BLOCK_NAME, FENCE_ATTACHED_SOURCE_BLOCK);
        BLOCKS_REG.put(LASER_FENCE_BLOCK_NAME, LASER_FENCE_BLOCK);

        BLOCKS_REG.put(BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME, BRIDGE_ATTACHED_RECEIVER_BLOCK);
        BLOCKS_REG.put(FENCE_ATTACHED_RECEIVER_BLOCK_NAME, FENCE_ATTACHED_RECEIVER_BLOCK);

        // Items
        BLOCK_ITEMS_REG.put(BRIDGE_ATTACHED_SOURCE_BLOCK_NAME, BRIDGE_ATTACHED_SOURCE_BLOCK_ITEM);
        BLOCK_ITEMS_REG.put(FENCE_ATTACHED_SOURCE_BLOCK_NAME, FENCE_ATTACHED_SOURCE_BLOCK_ITEM);
        BLOCK_ITEMS_REG.put(BRIDGE_SOURCE_BLOCK_NAME, BRIDGE_SOURCE_BLOCK_ITEM);
        BLOCK_ITEMS_REG.put(FENCE_SOURCE_BLOCK_NAME, FENCE_SOURCE_BLOCK_ITEM);

        BLOCK_ITEMS_REG.put(BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME, BRIDGE_ATTACHED_RECEIVER_BLOCK_ITEM);
        BLOCK_ITEMS_REG.put(FENCE_ATTACHED_RECEIVER_BLOCK_NAME, FENCE_ATTACHED_RECEIVER_BLOCK_ITEM);

        // Sound Events
        SOUND_EVENTS_REG.put(ON_NAME, SOUND_ON);
        SOUND_EVENTS_REG.put(OFF_NAME, SOUND_OFF);

        DISPENSE_BEHAVIOR_TYPES_REG.put(DYE_LASER_SOURCE_BEHAVIOR_NAME, DYE_LASER_SOURCE_BEHAVIOR);
    }

    // Helper methods
    private static BlockBehaviour.Properties blockProps(String name) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, name));
        return BlockBehaviour.Properties.of().setId(key);
    }

    private static Item.Properties itemProps(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        return new Item.Properties().setId(key);
    }
}
