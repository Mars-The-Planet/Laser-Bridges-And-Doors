package com.mars.laserbridges;

import com.mars.laserbridges.blocks.ILaserGeneratingBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Set;

import static com.mars.laserbridges.Constants.*;
import static com.mars.laserbridges.ModRegistry.*;

@Mod(Constants.MOD_ID)
public class LaserBridges {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);

    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPES =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, Constants.MOD_ID);

    public LaserBridges(IEventBus eventBus) {
        CommonClass.init();

        BLOCKS_REG.forEach(BLOCKS::register);
        BLOCK_ITEMS_REG.forEach(ITEMS::register);
        SOUND_EVENTS_REG.forEach(SOUND_EVENTS::register);

        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
        SOUND_EVENTS.register(eventBus);

        ModRegistry.DISPENSE_BEHAVIOR_TYPES_REG.forEach((name, codecSupplier) ->
                DISPENSE_BEHAVIOR_TYPES.register(name, codecSupplier)
        );
        DISPENSE_BEHAVIOR_TYPES.register(eventBus);
        eventBus.addListener(LaserBridges::onModifyDefaultComponents);

        eventBus.addListener(this::addCreative);
    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerBlockColours(RegisterColorHandlersEvent.BlockTintSources event) {
            List<BlockTintSource> tintSources = List.of(new BlockTintSource() {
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
            });

            BLOCKS_REG.forEach((s, blockSupplier) -> {
                event.register(tintSources, blockSupplier.get());
            });
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS){
            event.accept(BRIDGE_ATTACHED_SOURCE_BLOCK_ITEM.get());
            event.accept(FENCE_ATTACHED_SOURCE_BLOCK_ITEM.get());
            event.accept(BRIDGE_SOURCE_BLOCK.get());
            event.accept(FENCE_SOURCE_BLOCK.get());
            event.accept(BRIDGE_ATTACHED_RECEIVER_BLOCK.get());
            event.accept(FENCE_ATTACHED_RECEIVER_BLOCK.get());
        }
    }

    @SubscribeEvent
    public static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modifyMatching(
                (item, components) -> components.has(DataComponents.DYE),
                (builder, provider, item) -> {
                    Holder<List<DispenseBehavior>> behavior = provider
                            .lookupOrThrow(Registries.DISPENSE_BEHAVIOR)
                            .getOrThrow(ModRegistry.DYE_LASER_SOURCE_KEY);
                    builder.set(DataComponents.DISPENSE_BEHAVIOR, behavior);
                }
        );
    }
}
