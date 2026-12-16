package net.edwin.mmcecomplement.compat.ae.tile;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

/** GUI mirror without a tile owner or world notifications. */
final class AssemblyDisplayInventory extends ItemStackHandler {
    AssemblyDisplayInventory(int slots) {
        super(slots);
    }

    @Override
    public synchronized ItemStack getStackInSlot(int slot) {
        return super.getStackInSlot(slot);
    }

    @Override
    public synchronized void setStackInSlot(int slot, ItemStack stack) {
        super.setStackInSlot(slot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return Integer.MAX_VALUE;
    }
}
