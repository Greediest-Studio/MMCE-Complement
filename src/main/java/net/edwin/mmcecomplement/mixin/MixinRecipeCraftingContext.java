package net.edwin.mmcecomplement.mixin;

import hellfirepvp.modularmachinery.common.crafting.MachineRecipe;
import hellfirepvp.modularmachinery.common.crafting.helper.ProcessingComponent;
import hellfirepvp.modularmachinery.common.crafting.helper.RecipeCraftingContext;
import hellfirepvp.modularmachinery.common.crafting.helper.RequirementComponents;
import hellfirepvp.modularmachinery.common.crafting.helper.ComponentSelectorTag;
import hellfirepvp.modularmachinery.common.crafting.requirement.RequirementInterfaceNumInput;
import hellfirepvp.modularmachinery.common.crafting.requirement.RequirementItem;
import hellfirepvp.modularmachinery.common.lib.ComponentTypesMM;
import hellfirepvp.modularmachinery.common.machine.MachineComponent;
import hellfirepvp.modularmachinery.common.tiles.base.TileMultiblockMachineController;
import hellfirepvp.modularmachinery.common.tiles.TileSmartInterface;
import hellfirepvp.modularmachinery.common.util.SmartInterfaceData;
import hellfirepvp.modularmachinery.common.machine.IOType;
import net.edwin.mmcecomplement.batch.BatchController;
import net.edwin.mmcecomplement.cycle.CycleComponentHandler;
import net.edwin.mmcecomplement.cycle.CycleRuntime;
import net.edwin.mmcecomplement.catalyst.CatalystRuntime;
import net.edwin.mmcecomplement.mechannel.MEChannelReservationLifecycle;
import net.edwin.mmcecomplement.mechannel.RequirementMEChannel;
import net.edwin.mmcecomplement.compat.ae.tile.IMEDataPatternProvider;
import net.edwin.mmcecomplement.compat.CompatMods;
import net.edwin.mmcecomplement.compat.ae.tile.TileMEOutputAssembly;
import net.edwin.mmcecomplement.tile.ItemSourceSmartInterfaceProvider;
import net.edwin.mmcecomplement.tile.TileDataItemInputHatch;
import net.edwin.mmcecomplement.tile.TileItemInputAssemblyHatch;
import net.edwin.mmcecomplement.tile.TileItemOutputAssemblyHatch;
import net.edwin.mmcecomplement.tile.TileSelfCycleAssemblyHatch;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Allows a Batch Hatch to batch recipes that did not opt into normal parallelism. */
@Mixin(value = RecipeCraftingContext.class, remap = false)
public abstract class MixinRecipeCraftingContext implements CatalystRuntime.Context {

    @Unique private int mmceComplement$catalystsUsed;
    @Unique private boolean mmceComplement$hasCycleComponents;
    @Unique private boolean mmceComplement$hasMEChannelRequirements;
    @Unique private boolean mmceComplement$cycleStateActive;
    @Unique private boolean mmceComplement$channelCleanupPending;

    @Override
    public boolean tryAcquireCatalyst(int max) {
        if (max <= 0 || mmceComplement$catalystsUsed >= max) return false;
        mmceComplement$catalystsUsed++;
        return true;
    }

    @Override
    public void releaseCatalyst() {
        if (mmceComplement$catalystsUsed > 0) mmceComplement$catalystsUsed--;
    }

    @Inject(method = {
        "canStartCrafting()Lhellfirepvp/modularmachinery/common/crafting/helper/RecipeCraftingContext$CraftingCheckResult;",
        "canRestartCrafting"
    }, at = @At("HEAD"))
    private void mmceComplement$beginCatalystSelection(
        CallbackInfoReturnable<RecipeCraftingContext.CraftingCheckResult> cir) {
        mmceComplement$catalystsUsed = 0;
    }

    @Shadow
    private TileMultiblockMachineController controller;

    @Shadow
    private Map<Long, Collection<ProcessingComponent<?>>> typeComponents;

    @Shadow
    private Map<Long, List<RequirementComponents>> requirementComponents;

    @Inject(method = "startCrafting(J)V", at = @At("HEAD"))
    private void mmceComplement$beginSelfCycle(long seed, CallbackInfo ci) {
        if (mmceComplement$hasCycleComponents) {
            CycleRuntime.begin((RecipeCraftingContext) (Object) this);
            mmceComplement$cycleStateActive = true;
        }
        if (mmceComplement$hasMEChannelRequirements) {
            mmceComplement$channelCleanupPending = true;
        }
    }

    @Inject(method = "finishCrafting(J)V", at = @At("RETURN"))
    private void mmceComplement$clearSelfCycle(long seed, CallbackInfo ci) {
        mmceComplement$clearExtensionState();
    }

    @Inject(method = {"reset", "resetAll"}, at = @At("HEAD"))
    private void mmceComplement$clearResetSelfCycle(
        CallbackInfoReturnable<RecipeCraftingContext> cir) {
        mmceComplement$catalystsUsed = 0;
        mmceComplement$clearExtensionState();
    }

    @Inject(method = "destroy", at = @At("HEAD"))
    private void mmceComplement$clearDestroyedSelfCycle(CallbackInfo ci) {
        mmceComplement$clearExtensionState();
    }

    @Unique
    private void mmceComplement$clearExtensionState() {
        RecipeCraftingContext context = (RecipeCraftingContext) (Object) this;
        if (mmceComplement$cycleStateActive) {
            CycleRuntime.clear(context);
            mmceComplement$cycleStateActive = false;
        }
        if (mmceComplement$channelCleanupPending) {
            MEChannelReservationLifecycle.release(context);
            mmceComplement$channelCleanupPending = false;
        }
    }

    @Redirect(
        method = "canStartCrafting()Lhellfirepvp/modularmachinery/common/crafting/helper/RecipeCraftingContext$CraftingCheckResult;",
        at = @At(value = "INVOKE",
            target = "Lhellfirepvp/modularmachinery/common/crafting/MachineRecipe;isParallelized()Z"))
    private boolean mmceComplement$enableBatchParallelism(MachineRecipe recipe) {
        return recipe.isParallelized()
            || controller instanceof BatchController
            && ((BatchController) controller).mmceComplement$getMaxBatchTime() > 0;
    }

    /**
     * MMCE stores components in a map keyed by TileEntity, so two components
     * from the same block and recipe group would overwrite one another. Add
     * each missing component directly to the recipe context.
     */
    @Inject(
        method = "updateComponents",
        at = @At(value = "INVOKE",
            target = "Lhellfirepvp/modularmachinery/common/crafting/helper/RecipeCraftingContext;updateRequirementComponents()V"))
    private void mmceComplement$addCombinedHatchComponents(
        Map<Long, Map<TileEntity, ProcessingComponent<?>>> components,
        CallbackInfo ci) {
        boolean hasCycleComponents = false;
        for (Map.Entry<Long, Map<TileEntity, ProcessingComponent<?>>> entry
            : components.entrySet()) {
            Collection<ProcessingComponent<?>> original =
                typeComponents.get(entry.getKey());
            List<ProcessingComponent<?>> expanded = null;
            for (Map.Entry<TileEntity, ProcessingComponent<?>> componentEntry
                : entry.getValue().entrySet()) {
                if (componentEntry.getKey()
                    instanceof TileSelfCycleAssemblyHatch) {
                    hasCycleComponents = true;
                    expanded = mmceComplement$copyForExpansion(
                        expanded, original);
                    TileSelfCycleAssemblyHatch hatch =
                        (TileSelfCycleAssemblyHatch) componentEntry.getKey();
                    expanded.add(new ProcessingComponent<>(
                        hatch.getItemOutputProvider(),
                        hatch.getItemOutputProvider().getContainerProvider(),
                        componentEntry.getValue().getTag()));
                    expanded.add(new ProcessingComponent<>(
                        hatch.getFluidProvider(),
                        hatch.getFluidProvider().getContainerProvider(),
                        componentEntry.getValue().getTag()));
                    expanded.add(new ProcessingComponent<>(
                        hatch.getFluidOutputProvider(),
                        hatch.getFluidOutputProvider().getContainerProvider(),
                        componentEntry.getValue().getTag()));
                    continue;
                }
                if (componentEntry.getKey() instanceof TileItemOutputAssemblyHatch) {
                    TileItemOutputAssemblyHatch hatch =
                        (TileItemOutputAssemblyHatch) componentEntry.getKey();
                    expanded = mmceComplement$copyForExpansion(
                        expanded, original);
                    expanded.add(new ProcessingComponent<>(
                        hatch.getFluidProvider(), hatch,
                        componentEntry.getValue().getTag()));
                    continue;
                }
                if (CompatMods.isAeGasCompatLoaded()
                    && componentEntry.getKey() instanceof TileMEOutputAssembly) {
                    TileMEOutputAssembly hatch =
                        (TileMEOutputAssembly) componentEntry.getKey();
                    ProcessingComponent<?> registered = componentEntry.getValue();
                    ComponentSelectorTag tag = registered.getTag();
                    expanded = mmceComplement$copyForExpansion(expanded, original);
                    if (registered.getComponent().getComponentType() != ComponentTypesMM.COMPONENT_ITEM) {
                        MachineComponent.ItemBus item = hatch.provideComponent();
                        expanded.add(new ProcessingComponent<>(item, item.getContainerProvider(), tag));
                    }
                    for (MachineComponent<?> component : hatch.provideComponents()) {
                        long groupId = component.getGroupID();
                        if (component != registered.getComponent()
                            && (groupId < 0 || groupId == entry.getKey())) {
                            expanded.add(mmceComplement$wrapComponent(component, tag));
                        }
                    }
                    continue;
                }
                if (componentEntry.getKey()
                    instanceof IMEDataPatternProvider) {
                    IMEDataPatternProvider provider =
                        (IMEDataPatternProvider) componentEntry.getKey();
                    TileSmartInterface.SmartInterfaceProvider primary =
                        provider.getPrimaryDataProvider();
                    expanded = mmceComplement$copyForExpansion(
                        expanded, original);
                    expanded.removeIf(existing ->
                        existing.getProvidedComponent() == primary
                            || existing.getComponent() == primary);
                    MachineComponent<?> itemComponent =
                        provider.getPatternInputComponentForGroup(
                            entry.getKey());
                    if (itemComponent != null) {
                        expanded.add(new ProcessingComponent(itemComponent,
                            itemComponent.getContainerProvider(),
                            componentEntry.getValue().getTag()));
                    }
                    SmartInterfaceData binding = primary.getMachineData(
                        controller.getPos());
                    if (binding == null
                        || controller.getFoundMachine() == null
                        || !controller.getFoundMachine()
                            .hasSmartInterfaceType(binding.getType())) {
                        continue;
                    }
                    TileSmartInterface.SmartInterfaceProvider data =
                        provider.getDataProviderForGroup(entry.getKey());
                    if (data != null) {
                        expanded.add(new ProcessingComponent<>(data, data,
                            componentEntry.getValue().getTag()));
                    }
                    continue;
                }
                if (!(componentEntry.getKey()
                    instanceof TileDataItemInputHatch)) {
                    continue;
                }
                TileDataItemInputHatch hatch =
                    (TileDataItemInputHatch) componentEntry.getKey();
                TileDataItemInputHatch.DataItemInterfaceProvider provider =
                    hatch.getDataProvider();
                // The plain item input assembly intentionally has no smart
                // data channel, but it still exposes the hybrid fluid tanks.
                // Do not let that marker suppress registration of its fluid
                // component when an item and fluid requirement share a hatch.
                if (!(componentEntry.getKey() instanceof TileItemInputAssemblyHatch)) {
                    expanded = mmceComplement$copyForExpansion(
                        expanded, original);
                    expanded.add(new ProcessingComponent<>(provider, provider,
                        componentEntry.getValue().getTag()));
                }
                expanded = mmceComplement$copyForExpansion(expanded, original);
                expanded.add(new ProcessingComponent<>(
                    hatch.getFluidProvider(), hatch,
                    componentEntry.getValue().getTag()));
            }
            if (expanded != null) {
                typeComponents.put(entry.getKey(), expanded);
            }
        }
        mmceComplement$hasCycleComponents = hasCycleComponents;
    }

    @Unique
    private static <T> ProcessingComponent<T> mmceComplement$wrapComponent(
        MachineComponent<T> component, ComponentSelectorTag tag) {
        return new ProcessingComponent<>(component, component.getContainerProvider(), tag);
    }

    /** Prefers a numeric interface backed by the item-input source in its group. */
    @Inject(method = "updateRequirementComponents", at = @At("RETURN"))
    private void mmceComplement$prioritizeDataItemComponents(CallbackInfo ci) {
        boolean hasMEChannelRequirements = false;
        for (List<RequirementComponents> group : requirementComponents.values()) {
            for (RequirementComponents entry : group) {
                if (entry.requirement() instanceof RequirementMEChannel) {
                    hasMEChannelRequirements = true;
                }
                boolean hasCycleComponent = false;
                boolean hasOrdinaryComponent = false;
                for (ProcessingComponent<?> component : entry.components()) {
                    if (component.getProvidedComponent()
                        instanceof CycleComponentHandler) {
                        hasCycleComponent = true;
                    } else {
                        hasOrdinaryComponent = true;
                    }
                    if (hasCycleComponent && hasOrdinaryComponent) {
                        break;
                    }
                }
                if (hasCycleComponent && hasOrdinaryComponent) {
                    entry.components().sort((left, right) ->
                        Integer.compare(cyclePriority(left),
                            cyclePriority(right)));
                }
                if (!(entry.requirement()
                    instanceof RequirementInterfaceNumInput)) {
                    continue;
                }
                ItemSourcePriority.prioritize(entry.components(),
                    itemSourcesForGroup(group, entry.components()));
            }
        }
        mmceComplement$hasMEChannelRequirements = hasMEChannelRequirements;
    }

    @Unique
    private static List<Object> itemSourcesForGroup(
        List<RequirementComponents> group,
        List<ProcessingComponent<?>> numericCandidates) {
        List<Object> sources = new ArrayList<>();
        ComponentSelectorTag selector = numericCandidates.isEmpty()
            ? null : numericCandidates.get(0).getTag();
        for (RequirementComponents requirement : group) {
            if (!(requirement.requirement() instanceof RequirementItem)
                || requirement.requirement().getActionType() != IOType.INPUT) {
                continue;
            }
            for (ProcessingComponent<?> component : requirement.components()) {
                if (!Objects.equals(selector, component.getTag())) {
                    continue;
                }
                // Native item components expose their actual inventory through
                // the component, while synthetic providers may expose a
                // source directly as the provided value. Keep both forms so
                // source affinity remains compatible with either contract.
                addSource(sources,
                    component.getComponent().getContainerProvider());
                addSource(sources, component.getProvidedComponent());
            }
        }
        return sources;
    }

    @Unique
    private static void addSource(List<Object> sources, Object source) {
        source = resolveSource(source);
        if (source != null && !containsIdentity(sources, source)) {
            sources.add(source);
        }
    }

    @Unique
    private static Object resolveSource(Object candidate) {
        if (candidate instanceof ItemSourceSmartInterfaceProvider) {
            return ((ItemSourceSmartInterfaceProvider) candidate)
                .getItemSource();
        }
        return candidate;
    }

    @Unique
    private static boolean containsIdentity(List<Object> values,
                                            Object candidate) {
        for (Object value : values) {
            if (value == candidate) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static final class ItemSourcePriority {
        private ItemSourcePriority() { }

        static void prioritize(List<ProcessingComponent<?>> candidates,
                               List<Object> itemSources) {
            if (itemSources.isEmpty() || candidates.size() < 2) {
                return;
            }
            boolean hasAssociatedCandidate = false;
            for (ProcessingComponent<?> candidate : candidates) {
                if (sourceOrder(candidate, itemSources) != Integer.MAX_VALUE) {
                    hasAssociatedCandidate = true;
                    break;
                }
            }
            if (hasAssociatedCandidate) {
                candidates.removeIf(candidate ->
                    sourceOrder(candidate, itemSources) == Integer.MAX_VALUE);
            }
            candidates.sort((left, right) -> Integer.compare(
                sourceOrder(left, itemSources),
                sourceOrder(right, itemSources)));
        }

        private static int sourceOrder(ProcessingComponent<?> candidate,
                                       List<Object> itemSources) {
            int providedOrder = sourceOrder(
                resolveSource(candidate.getProvidedComponent()), itemSources);
            if (providedOrder != Integer.MAX_VALUE) {
                return providedOrder;
            }
            return sourceOrder(resolveSource(
                candidate.getComponent().getContainerProvider()), itemSources);
        }

        private static int sourceOrder(Object source,
                                       List<Object> itemSources) {
            if (source == null) {
                return Integer.MAX_VALUE;
            }
            for (int index = 0; index < itemSources.size(); index++) {
                if (itemSources.get(index) == source) {
                    return index;
                }
            }
            return Integer.MAX_VALUE;
        }
    }

    @Unique
    private static List<ProcessingComponent<?>> mmceComplement$copyForExpansion(
        List<ProcessingComponent<?>> expanded,
        Collection<ProcessingComponent<?>> original) {
        if (expanded != null) {
            return expanded;
        }
        return original == null ? new ArrayList<>()
            : new ArrayList<>(original);
    }

    private static int cyclePriority(ProcessingComponent<?> component) {
        Object provided = component.getProvidedComponent();
        if (!(provided instanceof CycleComponentHandler)) return 1;
        return 0;
    }
}
