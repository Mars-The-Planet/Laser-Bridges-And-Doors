package com.mars.laserbridges;

import com.mars.laserbridges.blocks.ILaserGeneratingBlock;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Set;

import static com.mars.laserbridges.Constants.MOD_ID;
import static com.mars.laserbridges.ModRegistry.*;

public class LaserBridges implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitialize() {

        CommonClass.init();

        BLOCKS_REG.forEach((s, blockSupplier) -> Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, s), blockSupplier.get()));
        BLOCK_ITEMS_REG.forEach((s, blockItemSupplier) -> Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, s), blockItemSupplier.get()));
        SOUND_EVENTS_REG.forEach((s, soundEventSupplier) -> Registry.register(BuiltInRegistries.SOUND_EVENT, Identifier.fromNamespaceAndPath(MOD_ID, s), soundEventSupplier.get()));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(BRIDGE_ATTACHED_SOURCE_BLOCK.get()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(FENCE_ATTACHED_SOURCE_BLOCK.get()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(BRIDGE_SOURCE_BLOCK.get()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(FENCE_SOURCE_BLOCK.get()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(BRIDGE_ATTACHED_RECEIVER_BLOCK.get()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(FENCE_ATTACHED_RECEIVER_BLOCK.get()));


        ModRegistry.DISPENSE_BEHAVIOR_TYPES_REG.forEach((name, codecSupplier) ->
                Registry.register(
                        BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE,
                        Identifier.fromNamespaceAndPath(Constants.MOD_ID, name),
                        codecSupplier.get()
                )
        );

        List<Item> dyes = List.of(
                Items.DYE.white(), Items.DYE.orange(), Items.DYE.magenta(), Items.DYE.lightBlue(),
                Items.DYE.yellow(), Items.DYE.lime(), Items.DYE.pink(), Items.DYE.gray(),
                Items.DYE.lightGray(), Items.DYE.cyan(), Items.DYE.purple(), Items.DYE.blue(),
                Items.DYE.brown(), Items.DYE.green(), Items.DYE.red(), Items.DYE.black()
        );

        DefaultItemComponentEvents.MODIFY.register(context -> {
            for (Item dye : dyes) {
                context.modify(dye, (builder, provider, item) -> {
                    Holder<List<DispenseBehavior>> behavior = provider
                            .lookupOrThrow(Registries.DISPENSE_BEHAVIOR)
                            .getOrThrow(ModRegistry.DYE_LASER_SOURCE_KEY);
                    builder.set(DataComponents.DISPENSE_BEHAVIOR, behavior);
                });
            }
        });
    }

    @Override
    public void onInitializeClient() {
        BlockTintSource colorTintSource = new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                DyeColor dye = DyeColor.byId(state.getValue(ILaserGeneratingBlock.COLOR));
                return CommonColors.TEXTURE_TINT_COLORS.pick(dye);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return color(state);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(ILaserGeneratingBlock.COLOR);
            }
        };

        List<BlockTintSource> tintSourceList = List.of(colorTintSource);

        BLOCKS_REG.forEach((name, blockSupplier) -> {
            BlockColorRegistry.register(tintSourceList, blockSupplier.get());
        });
    }
}
