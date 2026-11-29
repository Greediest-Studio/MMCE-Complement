package net.edwin.mmcecomplement.compat.jei.season;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.edwin.mmcecomplement.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** Displays the matching tile from the hatch's four-season panel. */
public final class SeasonIngredientRenderer
    implements IIngredientRenderer<SeasonIngredient> {

    private static final ResourceLocation SEASON_PANEL = new ResourceLocation(
        Tags.MOD_ID, "textures/blocks/overlay_season_detector_hatch.png");
    private static final int PANEL_SIZE = 16;
    private static final int TILE_SIZE = 5;
    private static final int ICON_SIZE = 10;
    private static final int ICON_INSET = (16 - ICON_SIZE) / 2;

    public static final SeasonIngredientRenderer INSTANCE =
        new SeasonIngredientRenderer();

    private SeasonIngredientRenderer() { }

    @Override
    public void render(Minecraft minecraft, int x, int y,
                       @Nullable SeasonIngredient ingredient) {
        if (ingredient == null) return;

        final int u;
        final int v;
        switch (ingredient.getSeason()) {
            case SPRING:
                u = 2;
                v = 2;
                break;
            case SUMMER:
                u = 9;
                v = 2;
                break;
            case AUTUMN:
                u = 9;
                v = 9;
                break;
            case WINTER:
                u = 2;
                v = 9;
                break;
            default:
                return;
        }

        GlStateManager.color(1F, 1F, 1F, 1F);
        minecraft.getTextureManager().bindTexture(SEASON_PANEL);
        Gui.drawScaledCustomSizeModalRect(x + ICON_INSET, y + ICON_INSET,
            u, v, TILE_SIZE, TILE_SIZE, ICON_SIZE, ICON_SIZE, PANEL_SIZE, PANEL_SIZE);
    }

    @Override
    public List<String> getTooltip(Minecraft minecraft,
        SeasonIngredient ingredient, ITooltipFlag tooltipFlag) {
        if (ingredient == null) return Collections.emptyList();
        return Collections.singletonList(I18n.format(
            "jei.mmce_complement.season.required",
            I18n.format("season.mmce_complement."
                + ingredient.getSeason().name().toLowerCase())));
    }

}
