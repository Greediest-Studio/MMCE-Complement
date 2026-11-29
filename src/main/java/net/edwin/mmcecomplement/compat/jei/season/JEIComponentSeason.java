package net.edwin.mmcecomplement.compat.jei.season;

import hellfirepvp.modularmachinery.common.crafting.helper.ComponentRequirement;
import hellfirepvp.modularmachinery.common.integration.recipe.RecipeLayoutPart;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.edwin.mmcecomplement.season.SeasonName;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.awt.Point;
import java.util.Collections;
import java.util.List;

public final class JEIComponentSeason
    extends ComponentRequirement.JEIComponent<SeasonIngredient> {

    private final SeasonName season;

    public JEIComponentSeason(SeasonName season) {
        this.season = season;
    }

    @Override public Class<SeasonIngredient> getJEIRequirementClass() {
        return SeasonIngredient.class;
    }
    @Override public List<SeasonIngredient> getJEIIORequirements() {
        return Collections.singletonList(new SeasonIngredient(season));
    }
    @Override @SideOnly(Side.CLIENT)
    public RecipeLayoutPart<SeasonIngredient> getLayoutPart(Point offset) {
        return new Layout(offset);
    }
    @Override @SideOnly(Side.CLIENT)
    public void onJEIHoverTooltip(int slotIndex, boolean input,
        SeasonIngredient ingredient, List<String> tooltip) { }

    private static final class Layout extends RecipeLayoutPart<SeasonIngredient> {
        private Layout(Point offset) { super(offset); }
        @Override public int getComponentWidth() { return 18; }
        @Override public int getComponentHeight() { return 18; }
        @Override public Class<SeasonIngredient> getLayoutTypeClass() {
            return SeasonIngredient.class;
        }
        @Override public IIngredientRenderer<SeasonIngredient>
        provideIngredientRenderer() { return SeasonIngredientRenderer.INSTANCE; }
        @Override public int getRendererPaddingX() { return 1; }
        @Override public int getRendererPaddingY() { return 1; }
        @Override public int getMaxHorizontalCount() { return 1; }
        @Override public int getComponentHorizontalGap() { return 0; }
        @Override public int getComponentVerticalGap() { return 0; }
        @Override public int getComponentHorizontalSortingOrder() { return 450; }
        @Override public boolean canBeScaled() { return false; }
        @Override public void drawBackground(Minecraft minecraft) {
            new RecipeLayoutPart.Item(getOffset()).drawBackground(minecraft);
        }
    }
}
