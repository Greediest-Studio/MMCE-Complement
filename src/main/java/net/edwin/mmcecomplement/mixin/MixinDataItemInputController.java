package net.edwin.mmcecomplement.mixin;

import hellfirepvp.modularmachinery.common.crafting.helper.ProcessingComponent;
import hellfirepvp.modularmachinery.common.machine.DynamicMachine;
import hellfirepvp.modularmachinery.common.tiles.TileSmartInterface;
import hellfirepvp.modularmachinery.common.tiles.base.TileMultiblockMachineController;
import hellfirepvp.modularmachinery.common.util.SmartInterfaceData;
import hellfirepvp.modularmachinery.common.util.SmartInterfaceType;
import net.edwin.mmcecomplement.compat.ae.tile.IMEDataPatternProvider;
import net.edwin.mmcecomplement.tile.TileDataItemInputHatch;
import net.edwin.mmcecomplement.tile.TileItemInputAssemblyHatch;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Registers ME data-pattern interfaces and combined data input hatches. */
@Mixin(value = TileMultiblockMachineController.class, remap = false)
public abstract class MixinDataItemInputController {

    @Inject(method = "checkAndAddComponents", at = @At("HEAD"))
    private void mmceComplement$preparePatternProviderBinding(
        BlockPos relativePos, BlockPos controllerPos,
        Map<Long, Map<TileEntity, ProcessingComponent<?>>> found,
        CallbackInfo ci) {
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        BlockPos realPos = controllerPos.add(relativePos);
        if (!controller.getWorld().isBlockLoaded(realPos)) {
            return;
        }
        TileEntity tile = controller.getWorld().getTileEntity(realPos);
        if (!(tile instanceof IMEDataPatternProvider)) {
            return;
        }
        IMEDataPatternProvider dataProvider =
            (IMEDataPatternProvider) tile;
        String selectedType = dataProvider.getSelectedInterfaceType();
        if (selectedType == null) {
            return;
        }
        DynamicMachine machine = controller.getFoundMachine();
        if (machine == null || machine.smartInterfaceTypesIsEmpty()) {
            return;
        }
        SmartInterfaceType selected =
            machine.getSmartInterfaceType(selectedType);
        if (selected == null) {
            dataProvider.resetUnsupportedSelectionForController(
                controller.getPos());
            return;
        }
        TileSmartInterface.SmartInterfaceProvider primary =
            dataProvider.getPrimaryDataProvider();
        SmartInterfaceData current =
            primary.getMachineData(controller.getPos());
        if (current == null || !selectedType.equals(current.getType())) {
            primary.addMachineData(controller.getPos(),
                machine.getRegistryName(), selectedType,
                current == null ? selected.getDefaultValue()
                    : current.getValue(), true);
        }
    }

    @Inject(method = "checkAndAddComponents", at = @At("RETURN"))
    private void mmceComplement$registerDataItemInterface(
        BlockPos relativePos, BlockPos controllerPos,
        Map<Long, Map<TileEntity, ProcessingComponent<?>>> found,
        CallbackInfo ci) {
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        BlockPos realPos = controllerPos.add(relativePos);
        if (!controller.getWorld().isBlockLoaded(realPos)) {
            return;
        }
        TileEntity tile = controller.getWorld().getTileEntity(realPos);
        if (tile instanceof IMEDataPatternProvider) {
            registerPatternProviderInterface(controller,
                (IMEDataPatternProvider) tile);
        } else if (tile instanceof TileDataItemInputHatch
            && !(tile instanceof TileItemInputAssemblyHatch)) {
            registerSharedDataInputInterface(controller,
                ((TileDataItemInputHatch) tile).getDataProvider());
        }
    }

    /**
     * MMCE's native registration enforces one provider per type. Data-pattern
     * providers need their own smart-interface entry as well, since recipe
     * matching pairs each value with the provider's item-input chamber.
     */
    private static void registerPatternProviderInterface(
        TileMultiblockMachineController controller,
        IMEDataPatternProvider provider) {
        DynamicMachine machine = controller.getFoundMachine();
        if (machine == null || machine.smartInterfaceTypesIsEmpty()) {
            return;
        }
        TileSmartInterface.SmartInterfaceProvider primary =
            provider.getPrimaryDataProvider();
        SmartInterfaceData current =
            primary.getMachineData(controller.getPos());
        String selectedType = provider.getSelectedInterfaceType();
        if (selectedType != null
            && !machine.hasSmartInterfaceType(selectedType)) {
            return;
        }
        String type = selectedType;
        if (type == null && current != null
            && machine.hasSmartInterfaceType(current.getType())) {
            type = current.getType();
        }
        if (type == null || machine.getSmartInterfaceType(type) == null) {
            type = machine.getFilteredType(
                    controller.getFoundSmartInterfaces().values())
                .values().stream().sorted()
                .map(SmartInterfaceType::getType).findFirst().orElse(null);
        }
        if (type == null) {
            type = machine.getFirstSmartInterfaceType()
                .map(SmartInterfaceType::getType).orElse(null);
        }
        if (type == null) {
            return;
        }
        SmartInterfaceType selected = machine.getSmartInterfaceType(type);
        if (current == null || !type.equals(current.getType())) {
            primary.addMachineData(controller.getPos(),
                machine.getRegistryName(), type,
                current == null ? selected.getDefaultValue()
                    : current.getValue(), true);
        }
        SmartInterfaceData binding =
            primary.getMachineData(controller.getPos());
        Map<TileSmartInterface.SmartInterfaceProvider, String> registered =
            controller.getFoundSmartInterfaces();
        if (binding != null && type.equals(binding.getType())) {
            registered.put(primary, type);
        } else {
            registered.remove(primary);
        }
    }

    /**
     * MMCE's native registration filters out a type already claimed by
     * another interface. Data input assemblies and data pattern providers
     * intentionally share that type; their recipe-group components keep the
     * values separate, so both physical providers must remain registered.
     */
    private static void registerSharedDataInputInterface(
        TileMultiblockMachineController controller,
        TileDataItemInputHatch.DataItemInterfaceProvider provider) {
        DynamicMachine machine = controller.getFoundMachine();
        if (machine == null || machine.smartInterfaceTypesIsEmpty()) {
            return;
        }
        Map<TileSmartInterface.SmartInterfaceProvider, String> registered =
            controller.getFoundSmartInterfaces();
        SmartInterfaceData current =
            provider.getMachineData(controller.getPos());
        String type = current == null ? registered.get(provider)
            : current.getType();
        if (type == null || machine.getSmartInterfaceType(type) == null) {
            type = machine.getFirstSmartInterfaceType()
                .map(SmartInterfaceType::getType).orElse(null);
        }
        if (type == null) {
            return;
        }
        SmartInterfaceType selected = machine.getSmartInterfaceType(type);
        provider.addMachineData(controller.getPos(),
            machine.getRegistryName(), type,
            current == null ? selected.getDefaultValue() : current.getValue(),
            true);
        SmartInterfaceData binding =
            provider.getMachineData(controller.getPos());
        if (binding != null && type.equals(binding.getType())) {
            registered.put(provider, type);
        } else {
            registered.remove(provider);
        }
    }
}
