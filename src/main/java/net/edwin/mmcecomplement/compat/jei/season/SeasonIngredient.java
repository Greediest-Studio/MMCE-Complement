package net.edwin.mmcecomplement.compat.jei.season;

import net.edwin.mmcecomplement.season.SeasonName;

/** Dedicated JEI value type for a main-season recipe condition. */
public final class SeasonIngredient {
    private final SeasonName season;

    public SeasonIngredient(SeasonName season) {
        this.season = season;
    }

    public SeasonName getSeason() {
        return season;
    }
}
