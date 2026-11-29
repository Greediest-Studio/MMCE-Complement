package net.edwin.mmcecomplement.compat.jei.season;

import mezz.jei.api.ingredients.IIngredientHelper;
import net.edwin.mmcecomplement.Tags;
import net.minecraft.client.resources.I18n;

import javax.annotation.Nullable;

public final class SeasonIngredientHelper
    implements IIngredientHelper<SeasonIngredient> {

    public static final SeasonIngredientHelper INSTANCE =
        new SeasonIngredientHelper();

    private SeasonIngredientHelper() { }

    @Nullable
    @Override
    public SeasonIngredient getMatch(Iterable<SeasonIngredient> ingredients,
                                     SeasonIngredient target) {
        for (SeasonIngredient ingredient : ingredients) {
            if (ingredient.getSeason() == target.getSeason()) {
                return ingredient;
            }
        }
        return null;
    }

    @Override
    public String getDisplayName(SeasonIngredient ingredient) {
        return I18n.format("season.mmce_complement."
            + ingredient.getSeason().name().toLowerCase());
    }

    @Override public String getUniqueId(SeasonIngredient ingredient) {
        return ingredient.getSeason().name().toLowerCase();
    }
    @Override public String getWildcardId(SeasonIngredient ingredient) {
        return getUniqueId(ingredient);
    }
    @Override public String getModId(SeasonIngredient ingredient) {
        return Tags.MOD_ID;
    }
    @Override public String getDisplayModId(SeasonIngredient ingredient) {
        return Tags.MOD_NAME;
    }
    @Override public String getResourceId(SeasonIngredient ingredient) {
        return "season/" + getUniqueId(ingredient);
    }
    @Override public SeasonIngredient copyIngredient(SeasonIngredient ingredient) {
        return new SeasonIngredient(ingredient.getSeason());
    }
    @Override public String getErrorInfo(@Nullable SeasonIngredient ingredient) {
        return "MMCE Complement season ingredient";
    }
}
