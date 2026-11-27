package net.edwin.mmcecomplement.mixin;

import github.kasuminova.mmce.common.upgrade.MachineUpgrade;
import github.kasuminova.mmce.common.upgrade.SimpleMachineUpgrade;
import github.kasuminova.mmce.common.upgrade.UpgradeType;
import github.kasuminova.mmce.common.machine.component.MachineComponentProxyRegistry;
import github.kasuminova.mmce.common.event.Phase;
import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.common.machine.DynamicMachine;
import hellfirepvp.modularmachinery.common.machine.IOType;
import hellfirepvp.modularmachinery.common.machine.TaggedPositionBlockArray;
import hellfirepvp.modularmachinery.common.util.BlockArray;
import hellfirepvp.modularmachinery.common.util.IBlockStateDescriptor;
import hellfirepvp.modularmachinery.common.crafting.MachineRecipe;
import hellfirepvp.modularmachinery.common.crafting.RecipeRegistry;
import hellfirepvp.modularmachinery.common.crafting.ActiveMachineRecipe;
import hellfirepvp.modularmachinery.common.crafting.helper.RecipeCraftingContext;
import hellfirepvp.modularmachinery.common.lib.RequirementTypesMM;
import hellfirepvp.modularmachinery.common.modifier.RecipeModifier;
import hellfirepvp.modularmachinery.common.tiles.base.TileMultiblockMachineController;
import hellfirepvp.modularmachinery.common.tiles.base.TileMultiblockMachineController.WorkMode;
import hellfirepvp.modularmachinery.common.tiles.base.MachineComponentTile;
import net.edwin.mmcecomplement.attachment.AttachmentController;
import net.edwin.mmcecomplement.event.AttachmentBlockEvents;
import net.edwin.mmcecomplement.attachment.AttachmentCheckCache;
import net.edwin.mmcecomplement.attachment.AttachmentMachine;
import net.edwin.mmcecomplement.attachment.AttachmentModule;
import net.edwin.mmcecomplement.attachment.AttachmentPatternResolver;
import net.edwin.mmcecomplement.attachment.AttachmentResolver;
import net.edwin.mmcecomplement.variant.StorageStructureChecks;
import net.edwin.mmcecomplement.attachment.ModuleRecipeConditionCache;
import net.edwin.mmcecomplement.attachment.ModuleRecipeConditions;
import net.edwin.mmcecomplement.attachment.ModuleRecipeData;
import net.edwin.mmcecomplement.accelerator.AcceleratorHatchLogic;
import net.edwin.mmcecomplement.block.BlockAcceleratorHatch;
import net.edwin.mmcecomplement.block.BlockOverclockHatch;
import hellfirepvp.modularmachinery.common.block.BlockController;
import net.edwin.mmcecomplement.batch.BatchController;
import net.edwin.mmcecomplement.config.ModConfig;
import net.edwin.mmcecomplement.compat.CompatMods;
import net.edwin.mmcecomplement.init.ModBlocks;
import net.edwin.mmcecomplement.overclock.OverclockHatchLogic;
import net.edwin.mmcecomplement.redstoneinterface.RedstoneDataController;
import net.edwin.mmcecomplement.redstoneinterface.RedstoneInterfaceRegistry;
import net.edwin.mmcecomplement.redstoneinterface.RedstoneSignalLogic;
import net.edwin.mmcecomplement.redstoneinterface.RedstoneValueDefinition;
import net.edwin.mmcecomplement.variant.StorageController;
import net.edwin.mmcecomplement.variant.StorageMachine;
import net.edwin.mmcecomplement.variant.StorageItemHandler;
import net.edwin.mmcecomplement.variant.StorageFluidHandler;
import net.edwin.mmcecomplement.compat.mekanism.StorageGasBridge;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.edwin.mmcecomplement.tile.TileBatchHatch;
import net.edwin.mmcecomplement.tile.TileRedstoneControlHatch;
import net.edwin.mmcecomplement.tile.TileRedstoneInterfaceHatch;
import net.edwin.mmcecomplement.tile.TileRedstoneSignalInputHatch;
import net.edwin.mmcecomplement.tile.TileRedstoneSignalOutputHatch;
import net.edwin.mmcecomplement.compat.ae.tile.MEConnectionShareManager;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = TileMultiblockMachineController.class, remap = false)
public abstract class MixinTileMultiblockMachineController
    implements AttachmentController, BatchController, RedstoneDataController,
        StorageController {

    @Unique
    private static final String mmceComplement$NBT_MODULES = "mmceComplementModules";

    @Unique
    private static final String mmceComplement$NBT_STORAGE = "mmceComplementStorage";

    @Unique
    private transient StorageItemHandler mmceComplement$storageInventory;

    @Unique
    private transient NBTTagCompound mmceComplement$pendingStorageNBT;
    @Unique private transient StorageFluidHandler mmceComplement$fluidStorage;
    @Unique private transient Object mmceComplement$gasStorage;
    @Unique private volatile long mmceComplement$storageChangeVersion;
    @Unique private transient NBTTagCompound mmceComplement$pendingFluidNBT;
    @Unique private transient NBTTagCompound mmceComplement$pendingGasNBT;
    @Unique private final net.edwin.mmcecomplement.variant.StorageCapacitySettings mmceComplement$capacitySettings =
        new net.edwin.mmcecomplement.variant.StorageCapacitySettings();

    @Override public net.edwin.mmcecomplement.variant.StorageCapacitySettings mmceComplement$getCapacitySettings() {
        return mmceComplement$capacitySettings;
    }

    @Unique
    private static final String mmceComplement$OVERCLOCK_ENERGY_MODIFIER =
        "mmce_complement:overclock_hatch_energy";

    @Unique
    private static final String mmceComplement$OVERCLOCK_DURATION_MODIFIER =
        "mmce_complement:overclock_hatch_duration";

    @Unique
    private static final String mmceComplement$ACCELERATOR_DURATION_MODIFIER =
        "mmce_complement:accelerator_hatch_duration";

    @Shadow
    protected DynamicMachine foundMachine;

    @Shadow
    protected DynamicMachine parentMachine;

    @Shadow
    protected EnumFacing controllerRotation;

    @Shadow
    protected TaggedPositionBlockArray foundPattern;

    @Shadow
    protected DynamicMachine.ModifierReplacementMap foundReplacements;

    @Shadow
    protected int lastStructureCheckTick;

    @Shadow
    protected WorkMode workMode;

    @Shadow
    protected Map<String, List<MachineUpgrade>> foundUpgrades;

    /** MMCE's casing-color pass, rerun after the attachment pattern is merged. */
    @Shadow
    protected abstract void distributeCasingColor();

    /**
     * Rebuild MMCE's component map after an attachment pattern is merged.
     * The native structure pass updates components before the attachment
     * resolver publishes its combined pattern, so module hatches otherwise
     * remain invisible until a later full structure check.
     */
    @Shadow
    protected abstract void updateComponents();

    @Unique
    private volatile Set<String> mmceComplement$activeModules = Collections.emptySet();

    @Unique
    private final ModuleRecipeConditionCache mmceComplement$moduleRecipeConditionCache =
        new ModuleRecipeConditionCache();

    @Unique
    private List<MachineRecipe> mmceComplement$moduleRecipes =
        Collections.emptyList();

    @Unique
    private volatile List<MachineRecipe> mmceComplement$moduleRecipeCandidates;

    @Unique
    private volatile DynamicMachine mmceComplement$moduleRecipeMachine;

    @Unique
    private int mmceComplement$moduleRecipeRegistrySize = -1;

    @Unique
    private final Map<String, MachineUpgrade> mmceComplement$moduleUpgrades = new LinkedHashMap<>();

    @Unique
    private TaggedPositionBlockArray mmceComplement$mainPattern;

    @Unique
    private TaggedPositionBlockArray mmceComplement$combinedPattern;

    @Unique
    private int mmceComplement$previousStructureCheckTick = -1;

    /** Independent attachment invalidation; MMCE's main structure check is delayed. */
    @Unique
    private final AttachmentCheckCache mmceComplement$attachmentCheckCache =
        new AttachmentCheckCache();

    @Unique
    private DynamicMachine mmceComplement$attachmentContextMachine;

    @Unique
    private EnumFacing mmceComplement$attachmentContextRotation;

    @Unique
    private TaggedPositionBlockArray mmceComplement$attachmentContextPattern;

    @Unique
    private volatile List<StructureBoundingBox> mmceComplement$attachmentBounds =
        Collections.emptyList();

    @Unique
    private DynamicMachine mmceComplement$watchMachine;

    @Unique
    private TaggedPositionBlockArray mmceComplement$watchPattern;

    @Unique
    private Map<String, AttachmentModule> mmceComplement$watchDefinitions;

    @Unique
    private EnumFacing mmceComplement$watchRotation;

    @Unique
    private BlockPos mmceComplement$watchOrigin;

    /** Component rebuilds are only needed after an attachment change. */
    @Unique
    private boolean mmceComplement$attachmentComponentsDirty = true;

    @Unique
    private volatile int mmceComplement$maxBatchTime;

    @Unique
    private final List<BlockPos> mmceComplement$redstoneControlHatches =
        new ArrayList<>();

    @Unique
    private boolean mmceComplement$redstoneControlHatchesInitialized;

    @Unique
    private final List<BlockPos> mmceComplement$redstoneInputHatches =
        new ArrayList<>();

    @Unique
    private final List<BlockPos> mmceComplement$redstoneOutputHatches =
        new ArrayList<>();

    @Unique
    private final Map<String, Integer> mmceComplement$pendingRedstoneOutputs =
        new ConcurrentHashMap<>();

    @Unique
    private volatile boolean mmceComplement$redstoneEventTick;

    /**
     * Treat an active control hatch in the formed structure exactly like
     * redstone power applied directly to the controller.
     */
    @Inject(method = "getStrongPower", at = @At("RETURN"), cancellable = true)
    private void mmceComplement$appendControlHatchPower(
        CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() > 0) {
            return;
        }
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        if (!mmceComplement$redstoneControlHatchesInitialized
            && foundPattern != null) {
            mmceComplement$refreshRedstoneControlHatches(controller);
        }
        if (mmceComplement$redstoneControlHatches.isEmpty()) {
            return;
        }
        World world = controller.getWorld();
        if (world == null) {
            return;
        }
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : mmceComplement$redstoneControlHatches) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            // getTileEntity lazily creates a tile for blocks whose chunk data
            // has not been materialized yet.  The structure can contain
            // third-party blocks (including MMCE ME buses) that are not
            // relevant to this scan; forcing their construction here can
            // expose optional/invalid classes during a controller tick.
            if (!mmceComplement$isBlockAt(world, hatchPos,
                ModBlocks.REDSTONE_CONTROL_HATCH)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(hatchPos);
            if (tile instanceof TileRedstoneControlHatch) {
                int shutdownPower = ((TileRedstoneControlHatch) tile)
                    .getShutdownPower();
                if (shutdownPower > 0) {
                    cir.setReturnValue(shutdownPower);
                    return;
                }
            }
        }
    }

    @Override
    public Set<String> mmceComplement$getActiveAttachmentModules() {
        return mmceComplement$activeModules;
    }

    @Override
    public boolean mmceComplement$isAttachmentModuleActive(String id) {
        return mmceComplement$activeModules.contains(id);
    }

    @Override
    public ModuleRecipeConditions.Failure mmceComplement$getModuleRecipeFailure(
        ModuleRecipeData recipe) {
        return mmceComplement$moduleRecipeConditionCache.get(recipe);
    }

    @Override
    public Iterable<MachineRecipe> mmceComplement$getModuleRecipeCandidates() {
        // CraftTweaker recipe adapters may finish expanding after the first
        // structure snapshot. Refresh once when MMCE's registry generation
        // (represented by its total size) changes, before creating the native
        // search task. Subsequent searches are an O(1) comparison.
        if (foundMachine != null
            && mmceComplement$moduleRecipeRegistrySize
                != RecipeRegistry.registeredRecipeCount()) {
            mmceComplement$moduleRecipeMachine = null;
            mmceComplement$rebuildModuleRecipeConditionCache();
        }
        return mmceComplement$moduleRecipeCandidates;
    }

    /**
     * Use MMCE's native pre-start condition layer, the same short-circuit used
     * by RecipeCheckEvent based smart-interface conditions. RecipeSearchTask,
     * its priority iterable, and context scheduling remain completely native.
     */
    @Inject(method = "checkPreStartResult", at = @At("HEAD"), cancellable = true)
    private void mmceComplement$checkAttachmentRecipeCondition(
        RecipeCraftingContext context,
        CallbackInfoReturnable<RecipeCraftingContext.CraftingCheckResult> cir) {
        ActiveMachineRecipe active = context.getActiveRecipe();
        if (active == null) {
            return;
        }
        MachineRecipe recipe = active.getRecipe();
        if (!(recipe instanceof ModuleRecipeData)) {
            return;
        }
        ModuleRecipeData moduleRecipe = (ModuleRecipeData) recipe;
        if (!ModuleRecipeConditions.hasRestrictions(moduleRecipe)) {
            return;
        }
        ModuleRecipeConditions.Failure failure = ModuleRecipeConditions.evaluate(
            moduleRecipe, mmceComplement$activeModules);
        if (failure == ModuleRecipeConditions.Failure.NONE) {
            return;
        }
        RecipeCraftingContext.CraftingCheckResult result =
            new RecipeCraftingContext.CraftingCheckResult();
        result.addError(failure.getMessage());
        cir.setReturnValue(result);
    }

    @Override
    public int mmceComplement$getMaxBatchTime() {
        return mmceComplement$maxBatchTime;
    }

    @Override
    public int mmceComplement$getRedstone(String name) {
        if (foundMachine == null || name == null || name.isEmpty()) {
            return 0;
        }
        RedstoneValueDefinition definition = RedstoneInterfaceRegistry.get(
            foundMachine.getRegistryName(), name);
        if (definition == null) {
            return 0;
        }
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        World world = controller.getWorld();
        if (world == null) {
            return 0;
        }
        List<Integer> signals = new ArrayList<>();
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : mmceComplement$redstoneInputHatches) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            if (!mmceComplement$isRedstoneInputBlock(world, hatchPos)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(hatchPos);
            if (tile instanceof TileRedstoneSignalInputHatch
                && name.equals(((TileRedstoneSignalInputHatch) tile)
                    .getSelectedName())) {
                signals.add(((TileRedstoneSignalInputHatch) tile)
                    .getReceivedSignalStrength());
            }
        }
        return RedstoneSignalLogic.aggregate(signals, definition.getOperator());
    }

    @Override
    public void mmceComplement$setRedstone(String name, int value) {
        if (!mmceComplement$redstoneEventTick || foundMachine == null
            || name == null || name.isEmpty()
            || RedstoneInterfaceRegistry.get(foundMachine.getRegistryName(), name) == null) {
            return;
        }
        mmceComplement$pendingRedstoneOutputs.put(name,
            RedstoneSignalLogic.clampOutput(value));
    }

    @Inject(method = "onMachineTick", at = @At("HEAD"))
    private void mmceComplement$beginRedstoneEventTick(Phase phase,
                                                       CallbackInfo ci) {
        if (phase == Phase.START) {
            mmceComplement$pendingRedstoneOutputs.clear();
            mmceComplement$redstoneEventTick = true;
        }
    }

    @Inject(method = "onMachineTick", at = @At("RETURN"))
    private void mmceComplement$finishRedstoneEventTick(Phase phase,
                                                        CallbackInfo ci) {
        if (phase != Phase.END) {
            return;
        }
        mmceComplement$redstoneEventTick = false;
        mmceComplement$commitRedstoneOutputs(
            (TileMultiblockMachineController) (Object) this);
    }

    /**
     * MMCE can postpone checkStructure for several seconds.  Attachment
     * modules have their own invalidation path so a placed/replaced block is
     * observed on the next controller tick, with a 40 tick safety fallback.
     */
    @Inject(method = "doRestrictedTick", at = @At("HEAD"))
    private void mmceComplement$pollAttachmentChanges(CallbackInfo ci) {
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        World world = controller.getWorld();
        if (world == null || world.isRemote) {
            return;
        }
        long worldTime = world.getTotalWorldTime();
        boolean contextChanged = mmceComplement$attachmentContextMachine != foundMachine
            || mmceComplement$attachmentContextRotation != controllerRotation
            || mmceComplement$attachmentContextPattern != mmceComplement$mainPattern;
        if (contextChanged) {
            mmceComplement$attachmentCheckCache.reset();
            mmceComplement$attachmentComponentsDirty = true;
            mmceComplement$attachmentContextMachine = foundMachine;
            mmceComplement$attachmentContextRotation = controllerRotation;
            mmceComplement$attachmentContextPattern = mmceComplement$mainPattern;
        }
        mmceComplement$refreshAttachmentsIfDue(controller, worldTime, contextChanged);
    }

    @Inject(method = "onChunkUnload", at = @At("HEAD"))
    private void mmceComplement$unregisterAttachmentIndexOnChunkUnload(
        CallbackInfo ci) {
        AttachmentBlockEvents.unregisterController(
            (AttachmentController) (Object) this);
    }

    /** Run attachment matching synchronously with MMCE's main structure check. */
    @Inject(method = "checkStructure", at = @At("HEAD"))
    private void mmceComplement$restoreMainPatternForCheck(
        CallbackInfoReturnable<Boolean> cir) {
        mmceComplement$previousStructureCheckTick = lastStructureCheckTick;
        if (foundPattern == mmceComplement$combinedPattern) {
            foundPattern = mmceComplement$mainPattern;
        }
    }

    /** Preserve MMCE's check cadence and lifecycle around the storage fallback. */
    @Redirect(method = "checkStructure", at = @At(value = "INVOKE",
        target = "Lhellfirepvp/modularmachinery/common/machine/TaggedPositionBlockArray;"
            + "matches(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;ZLjava/util/Map;)Z",
        remap = false), remap = false)
    private boolean mmceComplement$matchStorageBlockTypesAfterNativeCheck(
        TaggedPositionBlockArray pattern, World world, BlockPos center,
        boolean checkTileBlocks,
        Map<BlockPos, List<BlockArray.BlockInformation>> replacements) {
        if (pattern.matches(world, center, checkTileBlocks, replacements)) {
            return true;
        }
        if (!StorageStructureChecks.isStorageVariant(foundMachine) || world == null) {
            return false;
        }
        return mmceComplement$matchesStorageBlockTypes(pattern, world, center);
    }

    @Inject(method = "checkStructure", at = @At("RETURN"))
    private void mmceComplement$checkAttachmentsAfterMainStructure(
        CallbackInfoReturnable<Boolean> cir) {
        if (lastStructureCheckTick == mmceComplement$previousStructureCheckTick
            || !cir.getReturnValue() || foundMachine == null || foundPattern == null) {
            return;
        }
        TileMultiblockMachineController controller = (TileMultiblockMachineController) (Object) this;
        if (controller.getWorld() == null || controller.getWorld().isRemote) {
            return;
        }
        TaggedPositionBlockArray mainPattern = foundPattern;
        mmceComplement$mainPattern = mainPattern;
        mmceComplement$attachmentContextMachine = foundMachine;
        mmceComplement$attachmentContextRotation = controllerRotation;
        mmceComplement$attachmentContextPattern = mainPattern;
        mmceComplement$refreshAttachmentsNow(controller,
            controller.getWorld().getTotalWorldTime());
    }

    /**
     * Keep the native component scan on the merged pattern even when MMCE
     * invokes updateComponents after restoring the main pattern for a delayed
     * structure check.
     */
    @Inject(method = "updateComponents", at = @At("HEAD"))
    private void mmceComplement$mergeAttachmentsBeforeComponentScan(
        CallbackInfo ci) {
        if (foundPattern == null || foundMachine == null
            || controllerRotation == null) {
            return;
        }
        if (foundPattern != mmceComplement$combinedPattern) {
            if (mmceComplement$mainPattern == null
                || foundPattern != mmceComplement$combinedPattern) {
                mmceComplement$mainPattern = foundPattern;
            }
            mmceComplement$combineActivePatterns();
        }
        mmceComplement$includeComponentTilesInPatternCache();
    }

    @Unique
    private void mmceComplement$includeComponentTilesInPatternCache() {
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        if (foundPattern == null || controller.getWorld() == null) {
            return;
        }
        Map<BlockPos, BlockArray.BlockInformation> tileBlocks =
            foundPattern.getTileBlocksArray();
        TaggedPositionBlockArray mainPattern = mmceComplement$mainPattern;
        for (Map.Entry<BlockPos, BlockArray.BlockInformation> entry
            : foundPattern.getPattern().entrySet()) {
            // The main pattern was already scanned by MMCE.  Only inspect
            // positions introduced by an attachment module.
            if (mainPattern != null
                && mainPattern.getPattern().containsKey(entry.getKey())) {
                continue;
            }
            if (tileBlocks.containsKey(entry.getKey())) {
                continue;
            }
            BlockPos position = controller.getPos().add(entry.getKey());
            if (!controller.getWorld().isBlockLoaded(position)) {
                continue;
            }
            TileEntity tile = controller.getWorld().getTileEntity(position);
            if (tile != null && (tile instanceof MachineComponentTile
                || MachineComponentProxyRegistry.INSTANCE.proxy(tile) != null)) {
                // A module descriptor can have been cached before its addon
                // block was registered as a tile-bearing component.  The
                // native scanner is still able to process this position once
                // it is present in the tile-block subset.
                tileBlocks.put(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Some 1.12 blocks (notably log blocks supplied by older addon versions)
     * report a different metadata value after placement even though their
     * block type is the one selected in the machine definition.  MMCE's normal
     * matcher compares metadata exactly, which made storage-only definitions
     * appear permanently incomplete in those packs.  Keep the normal matcher
     * authoritative and use a storage-specific block-type fallback only when
     * every expected position still contains the declared block type.
     */
    @Inject(method = "matchesRotation", at = @At("RETURN"), cancellable = true)
    private void mmceComplement$matchStorageBlockTypes(
        TaggedPositionBlockArray pattern, DynamicMachine machine,
        EnumFacing rotation, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || !(machine instanceof StorageMachine)
            || !((StorageMachine) (Object) machine).mmceComplement$isStorageVariant()) {
            return;
        }
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        World world = controller.getWorld();
        if (world == null || pattern == null || !mmceComplement$matchesStorageBlockTypes(
            pattern, world, controller.getPos())) {
            return;
        }
        foundPattern = pattern;
        controllerRotation = rotation;
        foundMachine = machine;
        foundReplacements = machine.getModifiersAsMatchingReplacements();
        cir.setReturnValue(true);
    }

    @Unique
    private boolean mmceComplement$matchesStorageBlockTypes(
        TaggedPositionBlockArray pattern, World world, BlockPos center) {
        for (Map.Entry<BlockPos, BlockArray.BlockInformation> entry
            : pattern.getPattern().entrySet()) {
            BlockArray.BlockInformation info = entry.getValue();
            IBlockState actual = world.getBlockState(center.add(entry.getKey()));
            boolean blockMatch = false;
            for (IBlockStateDescriptor descriptor : info.getMatchingStates()) {
                for (IBlockState expected : descriptor.getApplicable()) {
                    boolean sameBlock = expected.getBlock() == actual.getBlock()
                        // Storage controllers have a machine-specific block
                        // instance (and registry id), while the JSON pattern
                        // still declares MMCE's generic blockcontroller.
                        || expected.getBlock() instanceof BlockController
                        && actual.getBlock() instanceof BlockController;
                    boolean sameMeta = expected.getBlock().getMetaFromState(expected)
                        == actual.getBlock().getMetaFromState(actual);
                    String blockName = expected.getBlock().getRegistryName() == null
                        ? "" : expected.getBlock().getRegistryName().toString();
                    // The GreedyCraft livingwood log changes its axis metadata
                    // during placement; keep all other storage components on
                    // MMCE's normal exact block-state semantics.
                    boolean axisMetadataCompat =
                        "gct_additions:livingwood_log".equals(blockName);
                    if (sameBlock && (sameMeta || axisMetadataCompat)) {
                        blockMatch = true;
                        break;
                    }
                }
                if (blockMatch) break;
            }
            if (!blockMatch) return false;
        }
        return true;
    }

    @Inject(method = "updateComponents", at = @At("RETURN"))
    private void mmceComplement$finishAttachmentComponents(CallbackInfo ci) {
        mmceComplement$rebuildSyntheticUpgrades();
        mmceComplement$refreshOverclockHatches(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$refreshAcceleratorHatches(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$refreshBatchHatches(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$refreshRedstoneControlHatches(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$refreshRedstoneInterfaceHatches(
            (TileMultiblockMachineController) (Object) this);
        // Attachment blocks are appended after MMCE's native structure pass.
        // Run the same casing-color propagation once the combined pattern is
        // published so their ColorableMachineTile state matches the machine.
        mmceComplement$distributeCasingColorSync();
        if (CompatMods.isAeItemCompatLoaded()) {
            MEConnectionShareManager.scheduleRefresh(
                (TileMultiblockMachineController) (Object) this);
        }
    }

    @Inject(method = "resetMachine", at = @At("RETURN"))
    private void mmceComplement$resetAttachmentModules(boolean clearData, CallbackInfo ci) {
        mmceComplement$mainPattern = null;
        mmceComplement$combinedPattern = null;
        mmceComplement$attachmentContextMachine = null;
        mmceComplement$attachmentContextRotation = null;
        mmceComplement$attachmentContextPattern = null;
        if (!mmceComplement$attachmentBounds.isEmpty()) {
            mmceComplement$attachmentBounds = Collections.emptyList();
            AttachmentBlockEvents.reindexController(
                (AttachmentController) (Object) this);
        }
        mmceComplement$watchMachine = null;
        mmceComplement$watchPattern = null;
        mmceComplement$watchDefinitions = null;
        mmceComplement$watchRotation = null;
        mmceComplement$watchOrigin = null;
        mmceComplement$attachmentComponentsDirty = true;
        mmceComplement$attachmentCheckCache.reset();
        mmceComplement$moduleRecipeConditionCache.clear();
        mmceComplement$moduleRecipes = Collections.emptyList();
        mmceComplement$moduleRecipeCandidates = null;
        mmceComplement$moduleRecipeMachine = null;
        mmceComplement$moduleRecipeRegistrySize = -1;
        mmceComplement$replaceActiveModules(Collections.emptySet(), true);
        mmceComplement$clearOverclockModifiers(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$clearAcceleratorModifier(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$maxBatchTime = 0;
        mmceComplement$redstoneControlHatches.clear();
        mmceComplement$redstoneControlHatchesInitialized = false;
        mmceComplement$unbindRedstoneInterfaceHatches(
            (TileMultiblockMachineController) (Object) this);
        mmceComplement$redstoneInputHatches.clear();
        mmceComplement$redstoneOutputHatches.clear();
        mmceComplement$pendingRedstoneOutputs.clear();
        mmceComplement$redstoneEventTick = false;
        // A storage controller keeps its contents while the multiblock is
        // temporarily incomplete.  The inventory is hidden by
        // getStorageSlots() in that state, but must remain attached to the
        // controller so rebuilding the structure restores the same contents
        // and breaking the controller can still drop them.
        if (CompatMods.isAeItemCompatLoaded()) {
            MEConnectionShareManager.scheduleClear(
                (TileMultiblockMachineController) (Object) this);
        }
    }

    @Inject(method = "onChunkUnload", at = @At("TAIL"))
    private void mmceComplement$clearMEConnectionShareOnUnload(
        CallbackInfo ci) {
        if (CompatMods.isAeItemCompatLoaded()) {
            MEConnectionShareManager.clear(
                (TileMultiblockMachineController) (Object) this);
        }
    }

    @Inject(method = "invalidate", at = @At("TAIL"))
    private void mmceComplement$clearMEConnectionShareOnInvalidate(
        CallbackInfo ci) {
        AttachmentBlockEvents.unregisterController(
            (AttachmentController) (Object) this);
        if (CompatMods.isAeItemCompatLoaded()) {
            MEConnectionShareManager.clear(
                (TileMultiblockMachineController) (Object) this);
        }
    }

    @Inject(method = "hasMachineUpgrade", at = @At("RETURN"), cancellable = true)
    private void mmceComplement$moduleCountsAsUpgrade(String upgradeName,
                                                       CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && mmceComplement$moduleUpgrades.containsKey(upgradeName)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getMachineUpgrade", at = @At("RETURN"), cancellable = true)
    private void mmceComplement$returnModuleUpgrade(String upgradeName,
                                                     CallbackInfoReturnable<MachineUpgrade[]> cir) {
        MachineUpgrade moduleUpgrade = mmceComplement$moduleUpgrades.get(upgradeName);
        if (moduleUpgrade == null) {
            return;
        }
        MachineUpgrade[] original = cir.getReturnValue();
        for (MachineUpgrade upgrade : original) {
            if (upgrade == moduleUpgrade) {
                return;
            }
        }
        MachineUpgrade[] combined = new MachineUpgrade[original.length + 1];
        System.arraycopy(original, 0, combined, 0, original.length);
        combined[original.length] = moduleUpgrade;
        cir.setReturnValue(combined);
    }

    @Inject(method = "writeCustomNBT", at = @At("RETURN"))
    private void mmceComplement$writeAttachmentModules(NBTTagCompound compound, CallbackInfo ci) {
        compound.setTag("mmceComplementStorageCapacity", mmceComplement$capacitySettings.serializeNBT());
        NBTTagList list = new NBTTagList();
        for (String id : mmceComplement$activeModules) {
            list.appendTag(new NBTTagString(id));
        }
        // Always write the tag, including an empty list. Tile update packets are
        // snapshots, so omitting it would leave an already loaded client with a
        // stale module set after the last active module becomes invalid.
        compound.setTag(mmceComplement$NBT_MODULES, list);
        if (mmceComplement$storageInventory != null) {
            compound.setTag(mmceComplement$NBT_STORAGE,
                mmceComplement$storageInventory.serializeNBT());
        } else if (mmceComplement$pendingStorageNBT != null) {
            compound.setTag(mmceComplement$NBT_STORAGE,
                mmceComplement$pendingStorageNBT.copy());
        }
        if (mmceComplement$fluidStorage != null) compound.setTag("mmceComplementFluid", mmceComplement$fluidStorage.serializeNBT());
        else if (mmceComplement$pendingFluidNBT != null) compound.setTag("mmceComplementFluid", mmceComplement$pendingFluidNBT.copy());
        if (mmceComplement$gasStorage != null) compound.setTag("mmceComplementGas", StorageGasBridge.serialize(mmceComplement$gasStorage));
        else if (mmceComplement$pendingGasNBT != null) compound.setTag("mmceComplementGas", mmceComplement$pendingGasNBT.copy());
    }

    @Inject(method = "readCustomNBT", at = @At("RETURN"))
    private void mmceComplement$readAttachmentModules(NBTTagCompound compound, CallbackInfo ci) {
        mmceComplement$capacitySettings.deserializeNBT(compound.getCompoundTag("mmceComplementStorageCapacity"));
        LinkedHashSet<String> saved = new LinkedHashSet<>();
        NBTTagList list = compound.getTagList(mmceComplement$NBT_MODULES, 8);
        for (int i = 0; i < list.tagCount(); i++) {
            String id = list.getStringTagAt(i).trim();
            // The server is authoritative for active modules. In particular,
            // do not filter a client update through its current foundMachine:
            // during chunk/GUI synchronization that definition may not have
            // been restored yet, which used to permanently discard valid IDs.
            if (!id.isEmpty() && !AttachmentResolver.MAIN.equals(id)) {
                saved.add(id);
            }
        }
        mmceComplement$replaceActiveModules(saved, true);
        mmceComplement$pendingStorageNBT = compound.hasKey(
            mmceComplement$NBT_STORAGE, 10)
            ? compound.getCompoundTag(mmceComplement$NBT_STORAGE) : null;
        mmceComplement$pendingFluidNBT = compound.hasKey("mmceComplementFluid", 10) ? compound.getCompoundTag("mmceComplementFluid") : null;
        mmceComplement$pendingGasNBT = compound.hasKey("mmceComplementGas", 10) ? compound.getCompoundTag("mmceComplementGas") : null;
        if (mmceComplement$fluidStorage != null && mmceComplement$pendingFluidNBT != null) {
            mmceComplement$fluidStorage.deserializeNBT(mmceComplement$pendingFluidNBT);
            mmceComplement$pendingFluidNBT = null;
        }
        if (mmceComplement$gasStorage != null && mmceComplement$pendingGasNBT != null) {
            StorageGasBridge.deserialize(mmceComplement$gasStorage, mmceComplement$pendingGasNBT);
            mmceComplement$pendingGasNBT = null;
        }
        if (mmceComplement$storageInventory != null
            && mmceComplement$isStorageController()) {
            mmceComplement$storageInventory.deserializeNBT(
                mmceComplement$pendingStorageNBT == null
                    ? new NBTTagCompound() : mmceComplement$pendingStorageNBT);
            mmceComplement$pendingStorageNBT = null;
        }
    }

    @Override
    public boolean mmceComplement$isStorageController() {
        DynamicMachine machine = mmceComplement$getStorageMachine();
        return machine instanceof StorageMachine
            && ((StorageMachine) (Object) machine)
                .mmceComplement$isStorageVariant();
    }

    @Override
    public long mmceComplement$getStorageChangeVersion() {
        return mmceComplement$storageChangeVersion;
    }

    @Override
    public void mmceComplement$markStorageChanged() {
        mmceComplement$storageChangeVersion++;
    }

    @Override
    public int mmceComplement$getStorageSlots() {
        // Capacity is exposed to the GUI only while the multiblock is
        // formed.  The backing handler itself remains available while the
        // structure is broken so its contents stay safely sealed in the
        // controller.
        if (!mmceComplement$isStorageController()
            || !((TileMultiblockMachineController) (Object) this)
                .isStructureFormed()) {
            return 0;
        }
        return mmceComplement$getConfiguredStorageSlots();
    }

    @Override
    public int mmceComplement$getConfiguredStorageSlots() {
        DynamicMachine machine = mmceComplement$getStorageMachine();
        if (!(machine instanceof StorageMachine)
            || !((StorageMachine) (Object) machine)
                .mmceComplement$isStorageVariant()) {
            return 0;
        }
        return Math.max(0, mmceComplement$capacitySettings.slots("Item", ((StorageMachine) (Object) machine)
            .mmceComplement$getStorageSlots()));
    }

    @Unique
    private DynamicMachine mmceComplement$getStorageMachine() {
        return foundMachine != null ? foundMachine : parentMachine;
    }

    @Override
    public ItemStackHandler mmceComplement$getStorageInventory() {
        // Entity-join callbacks during overflow drops must see this same live
        // handler while the caller is still committing the new slot count.
        if (mmceComplement$storageInventory != null && mmceComplement$storageInventory.isResizing()) {
            return mmceComplement$storageInventory;
        }
        // Do not use the formed-only public capacity here: this method is
        // also used when the controller is broken or being harvested.
        int slots = mmceComplement$getConfiguredStorageSlots();
        if (slots <= 0) {
            return null;
        }
        if (mmceComplement$storageInventory == null
            || mmceComplement$storageInventory.getSlots() != slots) {
            StorageItemHandler old = mmceComplement$storageInventory;
            World ownerWorld = ((TileEntity) (Object) this).getWorld();
            if (old != null && old.getSlots() > slots && ownerWorld != null
                && !ownerWorld.isRemote) {
                for (int i = slots; i < old.getSlots(); i++) {
                    ItemStack stack = old.getStackInSlot(i);
                    if (stack != null && !stack.isEmpty()) {
                        mmceComplement$dropResizedStorageStack(stack);
                    }
                }
            }
            StorageItemHandler replacement = new StorageItemHandler(
                (TileMultiblockMachineController) (Object) this, slots);
            if (old != null) {
                int copy = Math.min(old.getSlots(), slots);
                for (int i = 0; i < copy; i++) {
                    replacement.setStackInSlot(i, old.getStackInSlot(i).copy());
                }
            }
            mmceComplement$storageInventory = replacement;
            if (mmceComplement$pendingStorageNBT != null) {
                replacement.deserializeNBT(mmceComplement$pendingStorageNBT);
                mmceComplement$pendingStorageNBT = null;
            }
        }
        return mmceComplement$storageInventory;
    }

    @Override public boolean mmceComplement$hasFluidStorage() { DynamicMachine m=mmceComplement$getStorageMachine(); return m instanceof StorageMachine && ((StorageMachine)(Object)m).mmceComplement$hasFluidStorage(); }
    @Override public int mmceComplement$getFluidStorageSlots() { DynamicMachine m=mmceComplement$getStorageMachine(); return m instanceof StorageMachine ? mmceComplement$capacitySettings.slots("Fluid", ((StorageMachine)(Object)m).mmceComplement$getFluidStorageSlots()) : 0; }
    @Override public int mmceComplement$getFluidStorageCapacity() { DynamicMachine m=mmceComplement$getStorageMachine(); return m instanceof StorageMachine ? mmceComplement$capacitySettings.capacity("Fluid", ((StorageMachine)(Object)m).mmceComplement$getFluidStorageCapacity()) : 0; }
    @Override public IFluidHandler mmceComplement$getFluidStorage() {
        if (!mmceComplement$hasFluidStorage()) return null;
        int slots=mmceComplement$getFluidStorageSlots(), cap=mmceComplement$getFluidStorageCapacity();
        if (mmceComplement$fluidStorage==null || mmceComplement$fluidStorage.getSlots()!=slots || mmceComplement$fluidStorage.getCapacity()!=cap) {
            mmceComplement$fluidStorage=new StorageFluidHandler((TileEntity)(Object)this,slots,cap);
            if(mmceComplement$pendingFluidNBT!=null){mmceComplement$fluidStorage.deserializeNBT(mmceComplement$pendingFluidNBT);mmceComplement$pendingFluidNBT=null;}
        }
        return mmceComplement$fluidStorage;
    }
    @Override public IFluidHandler mmceComplement$getFluidTank(int index) { mmceComplement$getFluidStorage(); return mmceComplement$fluidStorage==null ? null : mmceComplement$fluidStorage.getTankInteractionHandler(index); }
    @Override public boolean mmceComplement$hasGasStorage() { DynamicMachine m=mmceComplement$getStorageMachine(); return CompatMods.isMekanismCompatLoaded() && m instanceof StorageMachine && ((StorageMachine)(Object)m).mmceComplement$hasGasStorage(); }
    @Override public int mmceComplement$getGasStorageSlots() { DynamicMachine m=mmceComplement$getStorageMachine(); return m instanceof StorageMachine ? mmceComplement$capacitySettings.slots("Gas", ((StorageMachine)(Object)m).mmceComplement$getGasStorageSlots()) : 0; }
    @Override public int mmceComplement$getGasStorageCapacity() { DynamicMachine m=mmceComplement$getStorageMachine(); return m instanceof StorageMachine ? mmceComplement$capacitySettings.capacity("Gas", ((StorageMachine)(Object)m).mmceComplement$getGasStorageCapacity()) : 0; }
    @Override public Object mmceComplement$getGasStorage() {
        if (!mmceComplement$hasGasStorage()) return null;
        if (mmceComplement$gasStorage==null) { mmceComplement$gasStorage=StorageGasBridge.create((TileEntity)(Object)this,mmceComplement$getGasStorageSlots(),mmceComplement$getGasStorageCapacity()); if(mmceComplement$pendingGasNBT!=null){StorageGasBridge.deserialize(mmceComplement$gasStorage,mmceComplement$pendingGasNBT);mmceComplement$pendingGasNBT=null;} }
        return mmceComplement$gasStorage;
    }

    @Unique
    private void mmceComplement$dropResizedStorageStack(ItemStack stack) {
        World ownerWorld = ((TileEntity) (Object) this).getWorld();
        if (ownerWorld == null || ownerWorld.isRemote || stack == null
            || stack.isEmpty()) return;
        EnumFacing facing = controllerRotation == null
            ? EnumFacing.NORTH : controllerRotation;
        BlockPos front = ((TileEntity) (Object) this).getPos().offset(facing);
        EntityItem entity = new EntityItem(ownerWorld,
            front.getX() + 0.5D, front.getY() + 0.5D, front.getZ() + 0.5D,
            stack.copy());
        entity.motionX = facing.getXOffset() * 0.18D
            + (ownerWorld.rand.nextDouble() - 0.5D) * 0.05D;
        entity.motionY = 0.12D + ownerWorld.rand.nextDouble() * 0.08D;
        entity.motionZ = facing.getZOffset() * 0.18D
            + (ownerWorld.rand.nextDouble() - 0.5D) * 0.05D;
        ownerWorld.spawnEntity(entity);
    }

    @Override
    public void mmceComplement$markAttachmentDirty(BlockPos changedPosition) {
        TileMultiblockMachineController controller =
            (TileMultiblockMachineController) (Object) this;
        World world = controller.getWorld();
        if (world == null || world.isRemote) {
            return;
        }
        // If the machine context is not available yet, retain the dirty flag;
        // the first formed tick will establish the module bounds.
        if (changedPosition == null || foundMachine == null
            || controllerRotation == null) {
            mmceComplement$attachmentComponentsDirty = true;
            mmceComplement$attachmentCheckCache.markDirty();
            return;
        }
        if (mmceComplement$getDefinitions().isEmpty()) {
            return;
        }
        for (StructureBoundingBox bounds : mmceComplement$attachmentBounds) {
            if (bounds.isVecInside(changedPosition)) {
                mmceComplement$attachmentComponentsDirty = true;
                mmceComplement$attachmentCheckCache.markDirty();
                return;
            }
        }
        if (mmceComplement$attachmentBounds.isEmpty()) {
            mmceComplement$attachmentComponentsDirty = true;
            mmceComplement$attachmentCheckCache.markDirty();
        }
    }

    @Override
    public Collection<StructureBoundingBox> mmceComplement$getAttachmentBounds() {
        return mmceComplement$attachmentBounds;
    }

    @Unique
    private void mmceComplement$refreshAttachmentsIfDue(
        TileMultiblockMachineController controller, long worldTime,
        boolean contextChanged) {
        mmceComplement$attachmentCheckCache.observeWorldChange(worldTime, false);
        if (!mmceComplement$attachmentCheckCache.shouldRefresh(
            worldTime, contextChanged)) {
            return;
        }
        mmceComplement$refreshAttachmentsNow(controller, worldTime);
    }

    @Unique
    private void mmceComplement$refreshAttachmentsNow(
        TileMultiblockMachineController controller, long worldTime) {
        if (foundMachine == null || foundPattern == null
            || controllerRotation == null) {
            mmceComplement$attachmentComponentsDirty = true;
            mmceComplement$replaceActiveModules(Collections.emptySet(), false);
            mmceComplement$attachmentCheckCache.markRefreshed(worldTime, true);
            return;
        }
        // checkStructure publishes the native pattern before this method. If
        // a later poll sees the combined pattern, keep the original as the
        // matching base and never append modules to an already combined copy.
        if (mmceComplement$mainPattern == null
            || foundPattern != mmceComplement$combinedPattern) {
            mmceComplement$mainPattern = foundPattern;
        }
        Set<String> previousModules = mmceComplement$activeModules;
        boolean previousPatternWasCombined =
            foundPattern == mmceComplement$combinedPattern
                && mmceComplement$combinedPattern != null;
        mmceComplement$refreshModules(controller);
        mmceComplement$combineActivePatterns();
        boolean patternWasCombined =
            foundPattern == mmceComplement$combinedPattern
                && mmceComplement$combinedPattern != null;
        boolean activeModulesChanged =
            !previousModules.equals(mmceComplement$activeModules);
        boolean componentRefreshNeeded =
            mmceComplement$attachmentComponentsDirty
                || activeModulesChanged
                || previousPatternWasCombined != patternWasCombined;
        if (componentRefreshNeeded) {
            // updateComponents() reads foundPattern, which now contains the
            // merged main + attachment pattern.  Avoid rebuilding the native
            // component map on the 40-tick attachment fallback when nothing
            // relevant changed.
            updateComponents();
            mmceComplement$attachmentComponentsDirty = false;
        }
        if (activeModulesChanged
            || !mmceComplement$moduleRecipeConditionCache.isInitialized()
            || mmceComplement$moduleRecipeMachine != foundMachine
            || mmceComplement$moduleRecipeRegistrySize
                != RecipeRegistry.registeredRecipeCount()) {
            mmceComplement$rebuildModuleRecipeConditionCache();
        }
        mmceComplement$distributeCasingColorSync();
        // An unloaded module area cannot be matched yet. Keep the cache on
        // its normal 40 tick cadence instead of rematching every tick; once
        // the chunk is loaded the next fallback pass observes it within two
        // seconds. Block events still force an immediate pass for loaded
        // replacements.
        mmceComplement$attachmentCheckCache.markRefreshed(
            worldTime, true);
    }

    @Unique
    private void mmceComplement$distributeCasingColorSync() {
        // 与 MMCE 原生染色路径保持一致：异步结构检查不能直接更新世界。
        if (workMode == WorkMode.SYNC) {
            distributeCasingColor();
        } else {
            ModularMachinery.EXECUTE_MANAGER.addSyncTask(this::distributeCasingColor);
        }
    }

    @Unique
    private void mmceComplement$refreshModules(TileMultiblockMachineController controller) {
        Map<String, AttachmentModule> definitions = mmceComplement$getDefinitions();
        if (foundMachine == null || controllerRotation == null || definitions.isEmpty()) {
            boolean hadBounds = !mmceComplement$attachmentBounds.isEmpty();
            mmceComplement$attachmentBounds = Collections.emptyList();
            mmceComplement$watchMachine = foundMachine;
            mmceComplement$watchPattern = foundMachine == null
                ? null : foundMachine.getPattern();
            mmceComplement$watchDefinitions = definitions;
            mmceComplement$watchRotation = controllerRotation;
            mmceComplement$watchOrigin = controller.getPos();
            mmceComplement$replaceActiveModules(Collections.emptySet(), false);
            if (hadBounds) {
                AttachmentBlockEvents.reindexController(
                    (AttachmentController) (Object) controller);
            }
            return;
        }

        BlockPos origin = controller.getPos();
        TaggedPositionBlockArray mainPattern = foundMachine.getPattern();
        boolean refreshWatchRegions = mmceComplement$watchMachine != foundMachine
            || mmceComplement$watchPattern != mainPattern
            || mmceComplement$watchDefinitions != definitions
            || mmceComplement$watchRotation != controllerRotation
            || !origin.equals(mmceComplement$watchOrigin);

        LinkedHashSet<String> matched = new LinkedHashSet<>();
        Map<String, Collection<String>> dependencies = new LinkedHashMap<>();
        Map<String, Collection<String>> conflicts = new LinkedHashMap<>();
        List<StructureBoundingBox> attachmentBounds = refreshWatchRegions
            ? new ArrayList<>() : null;
        for (AttachmentModule module : definitions.values()) {
            dependencies.put(module.getId(), module.getDependencies());
            conflicts.put(module.getId(), module.getConflicts());
            TaggedPositionBlockArray effectivePattern = module.getEffectivePattern(
                mainPattern, definitions);
            TaggedPositionBlockArray pattern = AttachmentPatternResolver.getRotatedPattern(
                effectivePattern, controllerRotation);
            if (pattern == null) {
                continue;
            }
            StructureBoundingBox patternBounds = pattern.getPatternBoundingBox(controller.getPos());
            if (refreshWatchRegions) {
                attachmentBounds.add(patternBounds);
            }
            if (!controller.getWorld().isAreaLoaded(patternBounds)) {
                if (mmceComplement$activeModules.contains(module.getId())) {
                    matched.add(module.getId());
                }
                continue;
            }
            boolean oldState = mmceComplement$activeModules.contains(module.getId());
            // Attachment parts are parsed with the same MMCE structure format as
            // the main machine. They must therefore use the main machine's
            // matching replacements as well (controller replacements,
            // multiblock modifiers, and other position-specific alternatives).
            // Passing null here made a correctly built module fail as soon as
            // one of its entries needed such a replacement.
            if (pattern.matches(controller.getWorld(), controller.getPos(), oldState,
                foundReplacements)) {
                matched.add(module.getId());
            }
        }
        mmceComplement$replaceActiveModules(
            AttachmentResolver.resolve(matched, dependencies, conflicts), false);
        if (refreshWatchRegions) {
            mmceComplement$attachmentBounds = attachmentBounds.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(attachmentBounds);
            mmceComplement$watchMachine = foundMachine;
            mmceComplement$watchPattern = mainPattern;
            mmceComplement$watchDefinitions = definitions;
            mmceComplement$watchRotation = controllerRotation;
            mmceComplement$watchOrigin = origin;
            AttachmentBlockEvents.reindexController(
                (AttachmentController) (Object) controller);
        }
    }

    @Unique
    private Map<String, AttachmentModule> mmceComplement$getDefinitions() {
        if (foundMachine == null) {
            return Collections.emptyMap();
        }
        return ((AttachmentMachine) (Object) foundMachine).mmceComplement$getAttachmentModules();
    }

    @Unique
    private void mmceComplement$combineActivePatterns() {
        if (mmceComplement$mainPattern == null || mmceComplement$activeModules.isEmpty()) {
            mmceComplement$combinedPattern = null;
            foundPattern = mmceComplement$mainPattern;
            return;
        }
        Map<String, AttachmentModule> definitions = mmceComplement$getDefinitions();
        TaggedPositionBlockArray combined = new TaggedPositionBlockArray(mmceComplement$mainPattern);
        for (String id : mmceComplement$activeModules) {
            AttachmentModule module = definitions.get(id);
            if (module == null) {
                continue;
            }
            TaggedPositionBlockArray effectivePattern = module.getEffectivePattern(
                foundMachine.getPattern(), definitions);
            TaggedPositionBlockArray rotated = AttachmentPatternResolver.getRotatedPattern(
                effectivePattern, controllerRotation);
            if (rotated != null) {
                AttachmentPatternResolver.appendPreservingParent(combined, rotated);
            }
        }
        combined.flushTileBlocksCache();
        mmceComplement$combinedPattern = combined;
        foundPattern = combined;
    }

    @Unique
    private void mmceComplement$replaceActiveModules(Set<String> newModules, boolean rebuildUpgrades) {
        boolean changed = !mmceComplement$activeModules.equals(newModules);
        mmceComplement$activeModules = newModules.isEmpty()
            ? Collections.emptySet()
            : Collections.unmodifiableSet(new LinkedHashSet<>(newModules));
        if (rebuildUpgrades) {
            mmceComplement$rebuildSyntheticUpgrades();
        }

        if (changed) {
            TileMultiblockMachineController controller = (TileMultiblockMachineController) (Object) this;
            controller.setSearchRecipeImmediately(true);
            if (controller.getWorld() != null && !controller.getWorld().isRemote) {
                controller.markForUpdateSync();
            }
        }
    }

    @Unique
    private void mmceComplement$rebuildModuleRecipeConditionCache() {
        if (mmceComplement$moduleRecipeMachine != foundMachine) {
            List<MachineRecipe> recipes = new ArrayList<>();
            for (MachineRecipe recipe : RecipeRegistry.getRecipesFor(foundMachine)) {
                recipes.add(recipe);
            }
            mmceComplement$moduleRecipes = Collections.unmodifiableList(recipes);
            mmceComplement$moduleRecipeMachine = foundMachine;
        }
        mmceComplement$moduleRecipeConditionCache.rebuild(
            mmceComplement$moduleRecipes, mmceComplement$activeModules);
        mmceComplement$moduleRecipeRegistrySize =
            RecipeRegistry.registeredRecipeCount();
        if (!mmceComplement$moduleRecipeConditionCache.hasRestrictions()) {
            mmceComplement$moduleRecipeCandidates = null;
            return;
        }
        List<MachineRecipe> candidates = new ArrayList<>(
            mmceComplement$moduleRecipes.size());
        for (MachineRecipe recipe : mmceComplement$moduleRecipes) {
            ModuleRecipeData moduleRecipe = (ModuleRecipeData) (Object) recipe;
            if (!ModuleRecipeConditions.hasRestrictions(moduleRecipe)
                || mmceComplement$moduleRecipeConditionCache.get(moduleRecipe)
                    == ModuleRecipeConditions.Failure.NONE) {
                candidates.add(recipe);
            }
        }
        mmceComplement$moduleRecipeCandidates = candidates.isEmpty()
            ? Collections.emptyList()
            : Collections.unmodifiableList(candidates);
    }

    @Unique
    private void mmceComplement$rebuildSyntheticUpgrades() {
        mmceComplement$removeSyntheticUpgrades();
        Map<String, AttachmentModule> definitions = mmceComplement$getDefinitions();
        for (String id : mmceComplement$activeModules) {
            AttachmentModule module = definitions.get(id);
            if (module == null || !module.isUpgrade()) {
                continue;
            }
            SimpleMachineUpgrade upgrade = new SimpleMachineUpgrade(new UpgradeType(id, id, 1.0F, 1));
            mmceComplement$moduleUpgrades.put(id, upgrade);
            foundUpgrades.computeIfAbsent(id, ignored -> new ArrayList<>()).add(upgrade);
        }
    }

    @Unique
    private void mmceComplement$removeSyntheticUpgrades() {
        for (Map.Entry<String, MachineUpgrade> entry : mmceComplement$moduleUpgrades.entrySet()) {
            List<MachineUpgrade> upgrades = foundUpgrades.get(entry.getKey());
            if (upgrades == null) {
                continue;
            }
            upgrades.remove(entry.getValue());
            if (upgrades.isEmpty()) {
                foundUpgrades.remove(entry.getKey(), upgrades);
            }
        }
        mmceComplement$moduleUpgrades.clear();
    }

    @Unique
    private void mmceComplement$refreshOverclockHatches(
        TileMultiblockMachineController controller) {
        World world = controller.getWorld();
        if (foundPattern == null || world == null) {
            mmceComplement$clearOverclockModifiers(controller);
            return;
        }

        int[] counts = new int[BlockOverclockHatch.OverclockHatchType.values().length];
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : foundPattern.getPattern().keySet()) {
            IBlockState state = world.getBlockState(controllerPos.add(relativePos));
            if (state.getBlock() == ModBlocks.OVERCLOCK_HATCH) {
                counts[BlockOverclockHatch.getTier(state) - 1]++;
            }
        }

        OverclockHatchLogic.Result result = OverclockHatchLogic.getEffectiveMultipliers(
            counts,
            ModConfig.overclockHatch.getEnergyMultipliers(),
            ModConfig.overclockHatch.getDurationMultipliers(),
            ModConfig.overclockHatch.allowStacking);
        mmceComplement$syncPerformanceModifier(controller,
            mmceComplement$OVERCLOCK_ENERGY_MODIFIER,
            RequirementTypesMM.REQUIREMENT_ENERGY,
            IOType.INPUT,
            result.getEnergyMultiplier());
        mmceComplement$syncPerformanceModifier(controller,
            mmceComplement$OVERCLOCK_DURATION_MODIFIER,
            RequirementTypesMM.REQUIREMENT_DURATION,
            IOType.INPUT,
            result.getDurationMultiplier());
    }

    @Unique
    private void mmceComplement$syncPerformanceModifier(
        TileMultiblockMachineController controller,
        String key,
        hellfirepvp.modularmachinery.common.crafting.requirement.type.RequirementType<?, ?> type,
        IOType ioType,
        double multiplier) {
        float expected = (float) Math.min(Math.max(0.0D, multiplier), Float.MAX_VALUE);
        RecipeModifier current = controller.getCustomModifiers().get(key);
        boolean neutral = Float.compare(expected, 1.0F) == 0;
        if ((neutral && current == null)
            || (!neutral && current != null
                && current.getTarget() == type
                && current.getIOTarget() == ioType
                && current.getOperation() == RecipeModifier.OPERATION_MULTIPLY
                && !current.affectsChance()
                && Float.compare(current.getModifier(), expected) == 0)) {
            return;
        }
        if (current != null) {
            controller.removePermanentModifier(key);
        }
        if (!neutral) {
            controller.addPermanentModifier(key,
                new RecipeModifier(type, ioType, expected,
                    RecipeModifier.OPERATION_MULTIPLY, false));
        }
    }

    @Unique
    private void mmceComplement$refreshAcceleratorHatches(
        TileMultiblockMachineController controller) {
        World world = controller.getWorld();
        if (foundPattern == null || world == null) {
            mmceComplement$clearAcceleratorModifier(controller);
            return;
        }

        int[] counts = new int[BlockAcceleratorHatch.AcceleratorHatchType.values().length];
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : foundPattern.getPattern().keySet()) {
            IBlockState state = world.getBlockState(controllerPos.add(relativePos));
            if (state.getBlock() == ModBlocks.ACCELERATOR_HATCH) {
                counts[BlockAcceleratorHatch.getTier(state) - 1]++;
            }
        }

        mmceComplement$syncPerformanceModifier(controller,
            mmceComplement$ACCELERATOR_DURATION_MODIFIER,
            RequirementTypesMM.REQUIREMENT_DURATION,
            IOType.INPUT,
            AcceleratorHatchLogic.getEffectiveDurationMultiplier(
                counts, ModConfig.acceleratorHatch.getDurationMultipliers()));
    }

    @Unique
    private void mmceComplement$refreshRedstoneControlHatches(
        TileMultiblockMachineController controller) {
        mmceComplement$redstoneControlHatches.clear();
        World world = controller.getWorld();
        if (foundPattern == null || world == null) {
            mmceComplement$redstoneControlHatchesInitialized = false;
            return;
        }
        mmceComplement$redstoneControlHatchesInitialized = true;
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : foundPattern.getPattern().keySet()) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            if (mmceComplement$isBlockAt(world, hatchPos,
                ModBlocks.REDSTONE_CONTROL_HATCH)
                && world.getTileEntity(hatchPos)
                    instanceof TileRedstoneControlHatch) {
                mmceComplement$redstoneControlHatches.add(relativePos);
            }
        }
    }

    @Unique
    private static boolean mmceComplement$isBlockAt(World world, BlockPos pos,
                                                     Block block) {
        return block != null && world.getBlockState(pos).getBlock() == block;
    }

    @Unique
    private static boolean mmceComplement$isRedstoneInputBlock(World world,
                                                                 BlockPos pos) {
        return mmceComplement$isBlockAt(world, pos,
            ModBlocks.REDSTONE_SIGNAL_INPUT_HATCH);
    }

    @Unique
    private static boolean mmceComplement$isRedstoneOutputBlock(World world,
                                                                  BlockPos pos) {
        return mmceComplement$isBlockAt(world, pos,
            ModBlocks.REDSTONE_SIGNAL_OUTPUT_HATCH);
    }

    @Unique
    private static boolean mmceComplement$isRedstoneInterfaceBlock(World world,
                                                                    BlockPos pos) {
        return mmceComplement$isRedstoneInputBlock(world, pos)
            || mmceComplement$isRedstoneOutputBlock(world, pos);
    }

    @Unique
    private void mmceComplement$refreshRedstoneInterfaceHatches(
        TileMultiblockMachineController controller) {
        World world = controller.getWorld();
        if (foundPattern == null || foundMachine == null || world == null) {
            mmceComplement$unbindRedstoneInterfaceHatches(controller);
            mmceComplement$redstoneInputHatches.clear();
            mmceComplement$redstoneOutputHatches.clear();
            return;
        }

        List<BlockPos> oldPositions = new ArrayList<>(
            mmceComplement$redstoneInputHatches.size()
                + mmceComplement$redstoneOutputHatches.size());
        oldPositions.addAll(mmceComplement$redstoneInputHatches);
        oldPositions.addAll(mmceComplement$redstoneOutputHatches);
        List<BlockPos> newInputs = new ArrayList<>();
        List<BlockPos> newOutputs = new ArrayList<>();
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : foundPattern.getPattern().keySet()) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            Block block = world.getBlockState(hatchPos).getBlock();
            if (block != ModBlocks.REDSTONE_SIGNAL_INPUT_HATCH
                && block != ModBlocks.REDSTONE_SIGNAL_OUTPUT_HATCH) {
                continue;
            }
            TileEntity tile = world.getTileEntity(hatchPos);
            if (tile instanceof TileRedstoneSignalInputHatch) {
                newInputs.add(relativePos);
                ((TileRedstoneSignalInputHatch) tile).bindToController(controller);
            } else if (tile instanceof TileRedstoneSignalOutputHatch) {
                newOutputs.add(relativePos);
                ((TileRedstoneSignalOutputHatch) tile).bindToController(controller);
            }
        }
        for (BlockPos relativePos : oldPositions) {
            if (newInputs.contains(relativePos) || newOutputs.contains(relativePos)) {
                continue;
            }
            BlockPos hatchPos = controllerPos.add(relativePos);
            if (!mmceComplement$isRedstoneInterfaceBlock(world, hatchPos)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(hatchPos);
            if (tile instanceof TileRedstoneInterfaceHatch) {
                ((TileRedstoneInterfaceHatch) tile)
                    .unbindFromController(controllerPos);
            }
        }
        mmceComplement$redstoneInputHatches.clear();
        mmceComplement$redstoneInputHatches.addAll(newInputs);
        mmceComplement$redstoneOutputHatches.clear();
        mmceComplement$redstoneOutputHatches.addAll(newOutputs);
    }

    @Unique
    private void mmceComplement$unbindRedstoneInterfaceHatches(
        TileMultiblockMachineController controller) {
        World world = controller.getWorld();
        if (world == null) {
            return;
        }
        BlockPos controllerPos = controller.getPos();
        List<BlockPos> positions = new ArrayList<>(
            mmceComplement$redstoneInputHatches.size()
                + mmceComplement$redstoneOutputHatches.size());
        positions.addAll(mmceComplement$redstoneInputHatches);
        positions.addAll(mmceComplement$redstoneOutputHatches);
        for (BlockPos relativePos : positions) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            if (!mmceComplement$isRedstoneInterfaceBlock(world, hatchPos)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(hatchPos);
            if (tile instanceof TileRedstoneInterfaceHatch) {
                ((TileRedstoneInterfaceHatch) tile)
                    .unbindFromController(controllerPos);
            }
        }
    }

    @Unique
    private void mmceComplement$commitRedstoneOutputs(
        TileMultiblockMachineController controller) {
        World world = controller.getWorld();
        if (world == null) {
            return;
        }
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : mmceComplement$redstoneOutputHatches) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            if (!mmceComplement$isRedstoneOutputBlock(world, hatchPos)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(hatchPos);
            if (!(tile instanceof TileRedstoneSignalOutputHatch)) {
                continue;
            }
            TileRedstoneSignalOutputHatch output =
                (TileRedstoneSignalOutputHatch) tile;
            output.setOutputSignal(mmceComplement$pendingRedstoneOutputs
                .getOrDefault(output.getSelectedName(), 0));
        }
    }

    @Unique
    private void mmceComplement$clearOverclockModifiers(
        TileMultiblockMachineController controller) {
        if (controller.getCustomModifiers().containsKey(
            mmceComplement$OVERCLOCK_ENERGY_MODIFIER)) {
            controller.removePermanentModifier(mmceComplement$OVERCLOCK_ENERGY_MODIFIER);
        }
        if (controller.getCustomModifiers().containsKey(
            mmceComplement$OVERCLOCK_DURATION_MODIFIER)) {
            controller.removePermanentModifier(mmceComplement$OVERCLOCK_DURATION_MODIFIER);
        }
    }

    @Unique
    private void mmceComplement$clearAcceleratorModifier(
        TileMultiblockMachineController controller) {
        if (controller.getCustomModifiers().containsKey(
            mmceComplement$ACCELERATOR_DURATION_MODIFIER)) {
            controller.removePermanentModifier(mmceComplement$ACCELERATOR_DURATION_MODIFIER);
        }
    }

    @Unique
    private void mmceComplement$refreshBatchHatches(
        TileMultiblockMachineController controller) {
        // Structure checks run on MMCE's worker pool. World/chunk lookups are
        // main-thread-only in Minecraft 1.12; doing them here can crash while
        // placing a Pattern Provider II (or any other component) as chunks
        // are being rebuilt. Defer the scan to the server executor instead.
        if (controller.getWorld() != null && !controller.getWorld().isRemote) {
            final TileMultiblockMachineController target = controller;
            net.minecraft.server.MinecraftServer server =
                controller.getWorld().getMinecraftServer();
            if (server != null) {
                server.addScheduledTask(() ->
                    mmceComplement$refreshBatchHatchesMainThread(target));
            }
        }
    }

    @Unique
    private void mmceComplement$refreshBatchHatchesMainThread(
        TileMultiblockMachineController controller) {
        World world = controller.getWorld();
        if (foundPattern == null || world == null) {
            mmceComplement$maxBatchTime = 0;
            return;
        }

        int maxTime = 0;
        BlockPos controllerPos = controller.getPos();
        for (BlockPos relativePos : foundPattern.getPattern().keySet()) {
            BlockPos hatchPos = controllerPos.add(relativePos);
            if (!mmceComplement$isBlockAt(world, hatchPos, ModBlocks.BATCH_HATCH)) {
                continue;
            }
            net.minecraft.tileentity.TileEntity tile =
                world.getTileEntity(hatchPos);
            if (tile instanceof TileBatchHatch) {
                maxTime = Math.max(maxTime, ((TileBatchHatch) tile).getMaxBatchTime());
            }
        }
        mmceComplement$maxBatchTime = maxTime;
    }
}
