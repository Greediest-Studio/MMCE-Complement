package net.edwin.mmcecomplement.compat.ae2s.mixin.mekeng;

import com.mekeng.github.common.me.inventory.impl.GasInventory;
import mekanism.api.gas.GasTank;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Restores the getter used by MMCE against AppliedCompatibility's record accessor. */
@Mixin(value = GasInventory.class, remap = false)
public abstract class MixinGasInventory {
    // 旧版类与 AppliedCompatibility 的 record 都保留此字段。
    @Shadow @Final private GasTank[] tanks;

    // Return the existing tanks: copying or replacing them would disconnect
    // MMCE's capacity checks from the inventories, callbacks and saved contents.
    // Preserve a future upstream implementation if it supplies this getter.
    @Unique(silent = true)
    public GasTank[] getTanks() {
        return tanks;
    }
}
