package net.edwin.mmcecomplement.compat.jei.season;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** Compact color swatch used in MMCE's recipe layout. */
public final class SeasonIngredientRenderer
    implements IIngredientRenderer<SeasonIngredient> {

    public static final SeasonIngredientRenderer INSTANCE =
        new SeasonIngredientRenderer();

    private SeasonIngredientRenderer() { }

    @Override
    public void render(Minecraft minecraft, int x, int y,
                       @Nullable SeasonIngredient ingredient) {
        if (ingredient == null) return;
        Gui.drawRect(x, y, x + 16, y + 16, color(ingredient));
        String initial = ingredient.getSeason().name().substring(0, 1);
        minecraft.fontRenderer.drawStringWithShadow(initial,
            x + 8 - minecraft.fontRenderer.getStringWidth(initial) / 2,
            y + 4, 0xFFFFFF);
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

    private static int color(SeasonIngredient ingredient) {
        switch (ingredient.getSeason()) {
            case SPRING: return 0xFF5B9F48;
            case SUMMER: return 0xFFE4B83F;
            case AUTUMN: return 0xFFC96832;
            case WINTER:
            default: return 0xFF5596B8;
        }
    }
}
