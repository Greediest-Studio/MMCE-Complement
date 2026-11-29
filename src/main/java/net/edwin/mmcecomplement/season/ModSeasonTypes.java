package net.edwin.mmcecomplement.season;

import net.edwin.mmcecomplement.Tags;
import net.minecraft.util.ResourceLocation;

/** Registry entries installed only when Serene Seasons is available. */
public final class ModSeasonTypes {
    public static final ComponentTypeSeason COMPONENT;
    public static final RequirementTypeSeason REQUIREMENT;

    static {
        ResourceLocation id = new ResourceLocation(Tags.MOD_ID, "season");
        COMPONENT = new ComponentTypeSeason();
        COMPONENT.setRegistryName(id);
        REQUIREMENT = new RequirementTypeSeason();
        REQUIREMENT.setRegistryName(id);
    }

    private ModSeasonTypes() { }
}
