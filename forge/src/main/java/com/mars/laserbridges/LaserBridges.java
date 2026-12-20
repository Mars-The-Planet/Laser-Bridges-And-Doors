package com.mars.laserbridges;

import com.mars.laserbridges.blocks.ILaserGeneratingBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;

import static com.mars.laserbridges.Constants.MOD_ID;
import static com.mars.laserbridges.ModRegistry.*;

@Mod(Constants.MOD_ID)
public class LaserBridges {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPES =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, MOD_ID);

    public LaserBridges(FMLJavaModLoadingContext context) {
        CommonClass.init();

        var modEventBus = context.getModBusGroup();

        BLOCKS_REG.forEach(BLOCKS::register);
        BLOCK_ITEMS_REG.forEach(ITEMS::register);
        SOUND_EVENTS_REG.forEach(SOUND_EVENTS::register);
        DISPENSE_BEHAVIOR_TYPES_REG.forEach(DISPENSE_BEHAVIOR_TYPES::register);

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        SOUND_EVENTS.register(modEventBus);
        DISPENSE_BEHAVIOR_TYPES.register(modEventBus);

        List<Item> dyes = List.of(
                Items.DYE.white(), Items.DYE.orange(), Items.DYE.magenta(), Items.DYE.lightBlue(),
                Items.DYE.yellow(), Items.DYE.lime(), Items.DYE.pink(), Items.DYE.gray(),
                Items.DYE.lightGray(), Items.DYE.cyan(), Items.DYE.purple(), Items.DYE.blue(),
                Items.DYE.brown(), Items.DYE.green(), Items.DYE.red(), Items.DYE.black()
        );

        for (Item dye : dyes) {
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(
                    BuiltInRegistries.ITEM.getResourceKey(dye).orElseThrow(),
                    (builder, registries, item) -> {
                        Holder<List<DispenseBehavior>> behavior = registries
                                .lookupOrThrow(Registries.DISPENSE_BEHAVIOR)
                                .getOrThrow(ModRegistry.DYE_LASER_SOURCE_KEY);
                        builder.set(DataComponents.DISPENSE_BEHAVIOR, behavior);
                    }
            );
        }

        BuildCreativeModeTabContentsEvent.BUS.addListener(LaserBridges::addCreative);
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerBlockColorHandlers(RegisterColorHandlersEvent.Block event) {
            BLOCKS_REG.forEach((s, blockSupplier) -> event.register(List.of(new BlockTintSource() {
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
            }), blockSupplier.get()));
        }
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(BRIDGE_ATTACHED_SOURCE_BLOCK_ITEM.get());
            event.accept(FENCE_ATTACHED_SOURCE_BLOCK_ITEM.get());
            event.accept(BRIDGE_SOURCE_BLOCK.get());
            event.accept(FENCE_SOURCE_BLOCK.get());
            event.accept(BRIDGE_ATTACHED_RECEIVER_BLOCK.get());
            event.accept(FENCE_ATTACHED_RECEIVER_BLOCK.get());
        }
    }
}