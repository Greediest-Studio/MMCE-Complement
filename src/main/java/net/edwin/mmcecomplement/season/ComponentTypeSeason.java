package net.edwin.mmcecomplement.season;

import hellfirepvp.modularmachinery.common.crafting.ComponentType;
import net.edwin.mmcecomplement.compat.CompatMods;

public final class ComponentTypeSeason extends ComponentType {
    @Override
    public String requiresModid() {
        return CompatMods.MODID_SERENE_SEASONS;
    }
}
