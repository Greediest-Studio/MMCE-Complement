package net.edwin.mmcecomplement.season;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import hellfirepvp.modularmachinery.common.crafting.requirement.type.RequirementType;
import hellfirepvp.modularmachinery.common.machine.IOType;
import net.edwin.mmcecomplement.compat.CompatMods;
import net.edwin.mmcecomplement.compat.jei.season.SeasonIngredient;

public final class RequirementTypeSeason
    extends RequirementType<SeasonIngredient, RequirementSeason> {

    @Override
    public RequirementSeason createRequirement(IOType type, JsonObject json) {
        if (type != IOType.INPUT) {
            throw new JsonParseException(
                "The season requirement only supports io-type 'input'.");
        }
        if (!json.has("season") || !json.get("season").isJsonPrimitive()
            || !json.getAsJsonPrimitive("season").isString()) {
            throw new JsonParseException(
                "The season requirement expects a string 'season'.");
        }
        try {
            return new RequirementSeason(json.get("season").getAsString());
        } catch (IllegalArgumentException ex) {
            throw new JsonParseException(ex.getMessage(), ex);
        }
    }

    @Override
    public String requiresModid() {
        return CompatMods.MODID_SERENE_SEASONS;
    }
}
