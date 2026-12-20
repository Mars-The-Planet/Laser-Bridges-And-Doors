package com.mars.laserbridges;

import com.google.common.collect.Lists;
import com.mars.deimos.config.DeimosConfig;
import com.mars.deimos.datagen.DeimosRecipeGenerator;
import net.minecraft.resources.Identifier;

import static com.mars.laserbridges.Constants.*;
import static com.mars.laserbridges.Constants.BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME;
import static com.mars.laserbridges.Constants.FENCE_ATTACHED_RECEIVER_BLOCK_NAME;

public class CommonClass {

    public static void init() {

        ModRegistry.RegisterSetup();

        DeimosConfig.init(MOD_ID, LaserBridgesConfig.class);

        // Recipe generation
        DeimosRecipeGenerator.registerProvider((existing, ops) -> {
            String attachedBridgeID = Identifier.fromNamespaceAndPath(MOD_ID, BRIDGE_ATTACHED_SOURCE_BLOCK_NAME).toString();
            String attachedFenceID = Identifier.fromNamespaceAndPath(MOD_ID, FENCE_ATTACHED_SOURCE_BLOCK_NAME).toString();
            String bridgeID = Identifier.fromNamespaceAndPath(MOD_ID, BRIDGE_SOURCE_BLOCK_NAME).toString();
            String fenceID = Identifier.fromNamespaceAndPath(MOD_ID, FENCE_SOURCE_BLOCK_NAME).toString();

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

            String attachedBridgeReceiverID = Identifier.fromNamespaceAndPath(MOD_ID, BRIDGE_ATTACHED_RECEIVER_BLOCK_NAME).toString();
            String attachedFenceReceiverID = Identifier.fromNamespaceAndPath(MOD_ID, FENCE_ATTACHED_RECEIVER_BLOCK_NAME).toString();

            DeimosRecipeGenerator.createShapedRecipeJson(
                    Lists.newArrayList("minecraft:iron_ingot", "minecraft:glass", "minecraft:redstone"),
                    Lists.newArrayList("IGI", "IEI", "III"), attachedBridgeReceiverID);

            DeimosRecipeGenerator.createShapedRecipeJson(
                    Lists.newArrayList("minecraft:iron_ingot", "minecraft:redstone", "minecraft:glass"),
                    Lists.newArrayList("III", "IEG", "III"), attachedFenceReceiverID);

            DeimosRecipeGenerator.createItemConvertorJson(attachedBridgeReceiverID, attachedFenceReceiverID, 1);
            DeimosRecipeGenerator.createItemConvertorJson(attachedFenceReceiverID, attachedBridgeReceiverID, 1);
        });

    }
}
