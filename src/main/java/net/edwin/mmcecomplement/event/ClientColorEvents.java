package net.edwin.mmcecomplement.event;

import hellfirepvp.modularmachinery.common.block.BlockDynamicColor;
import net.edwin.mmcecomplement.Tags;
import net.edwin.mmcecomplement.compat.CompatMods;
import net.edwin.mmcecomplement.init.ModBlocks;
import net.edwin.mmcecomplement.init.ModItems;
import net.edwin.mmcecomplement.block.BlockMachineSignalCable;
import net.edwin.mmcecomplement.item.ItemBlockMachineSignalCable;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Registers block/item color handlers for MMCE Complement machine components.
 *
 * <p>Our hatch blocks use MMCE's tint-indexed model parent, but because they
 * are declared in another mod namespace we must register color handlers on the
 * client ourselves to apply TileColorableMachineComponent's casing color.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
@SideOnly(Side.CLIENT)
public final class ClientColorEvents {

    private ClientColorEvents() {}

    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        if (CompatMods.isFluxCompatLoaded()) {
            registerBlock(event, ModBlocks.FLUX_INPUT_HATCH);
            registerBlock(event, ModBlocks.FLUX_OUTPUT_HATCH);
        }
        if (CompatMods.isMMCEAddonsLoaded()) {
            registerBlock(event, ModBlocks.CONFIGURABLE_BIOME_PROVIDER);
            registerBlock(event, ModBlocks.CONFIGURABLE_DIMENSION_PROVIDER);
        }
        registerBlock(event, ModBlocks.SEASON_DETECTOR_HATCH);
        registerBlock(event, ModBlocks.MACHINE_GLASS);
        registerBlock(event, ModBlocks.BLOCK_CASING);
        registerBlock(event, ModBlocks.THREAD_HATCH);
        registerBlock(event, ModBlocks.OVERCLOCK_HATCH);
        registerBlock(event, ModBlocks.ACCELERATOR_HATCH);
        registerBlock(event, ModBlocks.BATCH_HATCH);
        registerBlock(event, ModBlocks.REDSTONE_CONTROL_HATCH);
        registerBlock(event, ModBlocks.REDSTONE_SIGNAL_INPUT_HATCH);
        registerBlock(event, ModBlocks.REDSTONE_SIGNAL_OUTPUT_HATCH);
        registerBlock(event, ModBlocks.MACHINE_SIGNAL_INPUT_HATCH);
        registerBlock(event, ModBlocks.MACHINE_SIGNAL_OUTPUT_HATCH);
        if (ModBlocks.MACHINE_SIGNAL_CABLE_VARIANTS != null) {
            for (BlockMachineSignalCable cable : ModBlocks.MACHINE_SIGNAL_CABLE_VARIANTS) {
                registerBlock(event, cable);
            }
        } else {
            registerBlock(event, ModBlocks.MACHINE_SIGNAL_CABLE);
        }
        registerBlock(event, ModBlocks.LIQUID_ENERGIZER_HATCH);
        registerBlock(event, ModBlocks.DATA_INPUT_ASSEMBLY_HATCH);
        registerBlock(event, ModBlocks.INPUT_ASSEMBLY_HATCH);
        registerBlock(event, ModBlocks.OUTPUT_ASSEMBLY_HATCH);
        registerBlock(event, ModBlocks.SELF_CYCLE_ASSEMBLY_HATCH);
        registerBlock(event, ModBlocks.FILTERED_ITEM_OUTPUT_HATCH);
        registerBlock(event, ModBlocks.FILTERED_FLUID_OUTPUT_HATCH);
        registerBlock(event, ModBlocks.QUAD_FLUID_INPUT_HATCH_TINY);
        registerBlock(event, ModBlocks.QUAD_FLUID_OUTPUT_HATCH_TINY);
        registerBlock(event, ModBlocks.NINE_FLUID_INPUT_HATCH_NORMAL);
        registerBlock(event, ModBlocks.NINE_FLUID_OUTPUT_HATCH_NORMAL);
        registerBlock(event, ModBlocks.ME_ENERGY_INPUT_BUS);
        registerBlock(event, ModBlocks.ME_ENERGY_OUTPUT_BUS);
        registerBlock(event, ModBlocks.ME_MANA_INPUT_BUS);
        registerBlock(event, ModBlocks.ME_MANA_OUTPUT_BUS);
        registerBlock(event, ModBlocks.ME_ORE_DICT_INPUT_BUS);
        registerBlock(event, ModBlocks.ME_ITEM_INVENTORY_INPUT_BUS);
        registerBlock(event, ModBlocks.ME_FLUID_INVENTORY_INPUT_BUS);
        registerBlock(event, ModBlocks.ME_GAS_INVENTORY_INPUT_BUS);
        registerBlock(event, ModBlocks.ME_INPUT_ASSEMBLY);
        registerBlock(event, ModBlocks.ME_INVENTORY_INPUT_ASSEMBLY);
        registerBlock(event, ModBlocks.ME_OUTPUT_ASSEMBLY);
        registerBlock(event, ModBlocks.ME_FULL_EXPOSURE_ASSEMBLY);
        registerBlock(event, ModBlocks.ME_CHANNEL_INPUT_HATCH);
        registerBlock(event, ModBlocks.ME_CONNECTION_SHARE_HATCH);
        registerBlock(event, ModBlocks.AE_STORAGE_ACCESS_PORT);
        registerBlock(event, ModBlocks.STORAGE_INTERACTION_ASSEMBLY);
        registerBlock(event, ModBlocks.ME_DATA_PATTERN_PROVIDER);
        registerBlock(event, ModBlocks.ME_DATA_PATTERN_PROVIDER_II);
        registerBlock(event, ModBlocks.ME_PATTERN_PROVIDER_II);
    }

    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        if (CompatMods.isFluxCompatLoaded()) {
            registerItem(event, ModBlocks.FLUX_INPUT_HATCH);
            registerItem(event, ModBlocks.FLUX_OUTPUT_HATCH);
        }
        if (CompatMods.isMMCEAddonsLoaded()) {
            registerItem(event, ModBlocks.CONFIGURABLE_BIOME_PROVIDER);
            registerItem(event, ModBlocks.CONFIGURABLE_DIMENSION_PROVIDER);
        }
        registerItem(event, ModBlocks.SEASON_DETECTOR_HATCH);
        registerItem(event, ModBlocks.MACHINE_GLASS);
        registerItem(event, ModBlocks.BLOCK_CASING);
        registerItem(event, ModBlocks.THREAD_HATCH);
        registerItem(event, ModBlocks.OVERCLOCK_HATCH);
        registerItem(event, ModBlocks.ACCELERATOR_HATCH);
        registerItem(event, ModBlocks.BATCH_HATCH);
        registerItem(event, ModBlocks.REDSTONE_CONTROL_HATCH);
        registerItem(event, ModBlocks.REDSTONE_SIGNAL_INPUT_HATCH);
        registerItem(event, ModBlocks.REDSTONE_SIGNAL_OUTPUT_HATCH);
        registerItem(event, ModBlocks.MACHINE_SIGNAL_INPUT_HATCH);
        registerItem(event, ModBlocks.MACHINE_SIGNAL_OUTPUT_HATCH);
        if (ModItems.MACHINE_SIGNAL_CABLE_ITEMS != null) {
            for (ItemBlockMachineSignalCable cable : ModItems.MACHINE_SIGNAL_CABLE_ITEMS) {
                if (cable != null) {
                    event.getItemColors().registerItemColorHandler(
                        (stack, tintIndex) -> cable.getColorFromItemstack(stack, tintIndex), cable);
                }
            }
        }
        registerItem(event, ModBlocks.LIQUID_ENERGIZER_HATCH);
        registerItem(event, ModBlocks.DATA_INPUT_ASSEMBLY_HATCH);
        registerItem(event, ModBlocks.INPUT_ASSEMBLY_HATCH);
        registerItem(event, ModBlocks.OUTPUT_ASSEMBLY_HATCH);
        registerItem(event, ModBlocks.SELF_CYCLE_ASSEMBLY_HATCH);
        registerItem(event, ModBlocks.FILTERED_ITEM_OUTPUT_HATCH);
        registerItem(event, ModBlocks.FILTERED_FLUID_OUTPUT_HATCH);
        registerItem(event, ModBlocks.QUAD_FLUID_INPUT_HATCH_TINY);
        registerItem(event, ModBlocks.QUAD_FLUID_OUTPUT_HATCH_TINY);
        registerItem(event, ModBlocks.NINE_FLUID_INPUT_HATCH_NORMAL);
        registerItem(event, ModBlocks.NINE_FLUID_OUTPUT_HATCH_NORMAL);
        registerItem(event, ModBlocks.ME_ENERGY_INPUT_BUS);
        registerItem(event, ModBlocks.ME_ENERGY_OUTPUT_BUS);
        registerItem(event, ModBlocks.ME_MANA_INPUT_BUS);
        registerItem(event, ModBlocks.ME_MANA_OUTPUT_BUS);
        registerItem(event, ModBlocks.ME_ORE_DICT_INPUT_BUS);
        registerItem(event, ModBlocks.ME_ITEM_INVENTORY_INPUT_BUS);
        registerItem(event, ModBlocks.ME_FLUID_INVENTORY_INPUT_BUS);
        registerItem(event, ModBlocks.ME_GAS_INVENTORY_INPUT_BUS);
        registerItem(event, ModBlocks.ME_INPUT_ASSEMBLY);
        registerItem(event, ModBlocks.ME_INVENTORY_INPUT_ASSEMBLY);
        registerItem(event, ModBlocks.ME_OUTPUT_ASSEMBLY);
        registerItem(event, ModBlocks.ME_FULL_EXPOSURE_ASSEMBLY);
        registerItem(event, ModBlocks.ME_CHANNEL_INPUT_HATCH);
        registerItem(event, ModBlocks.ME_CONNECTION_SHARE_HATCH);
        registerItem(event, ModBlocks.AE_STORAGE_ACCESS_PORT);
        registerItem(event, ModBlocks.STORAGE_INTERACTION_ASSEMBLY);
        registerItem(event, ModBlocks.ME_DATA_PATTERN_PROVIDER);
        registerItem(event, ModBlocks.ME_DATA_PATTERN_PROVIDER_II);
        registerItem(event, ModBlocks.ME_PATTERN_PROVIDER_II);
    }

    private static void registerBlock(ColorHandlerEvent.Block event, Block block) {
        if (block == null) {
            return;
        }
        if (!(block instanceof BlockDynamicColor)) {
            return;
        }
        BlockDynamicColor dynamic = (BlockDynamicColor) block;
        event.getBlockColors().registerBlockColorHandler(
                (state, world, pos, tintIndex) -> dynamic.getColorMultiplier(state, world, pos, tintIndex),
                block);
    }

    private static void registerItem(ColorHandlerEvent.Item event, Block block) {
        if (block == null) {
            return;
        }
        if (!(block instanceof BlockDynamicColor)) {
            return;
        }
        BlockDynamicColor dynamic = (BlockDynamicColor) block;
        Item item = Item.getItemFromBlock(block);
        event.getItemColors().registerItemColorHandler((stack, tintIndex) -> {
            IBlockAccess world = null;
            BlockPos pos = null;
            return dynamic.getColorMultiplier(block.getDefaultState(), world, pos, tintIndex);
        }, item);
    }
}
