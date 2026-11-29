package net.edwin.mmcecomplement.season;

import hellfirepvp.modularmachinery.common.crafting.helper.ComponentOutputRestrictor;
import hellfirepvp.modularmachinery.common.crafting.helper.ComponentRequirement;
import hellfirepvp.modularmachinery.common.crafting.helper.CraftCheck;
import hellfirepvp.modularmachinery.common.crafting.helper.ProcessingComponent;
import hellfirepvp.modularmachinery.common.crafting.helper.RecipeCraftingContext;
import hellfirepvp.modularmachinery.common.machine.IOType;
import hellfirepvp.modularmachinery.common.machine.MachineComponent;
import hellfirepvp.modularmachinery.common.modifier.RecipeModifier;
import hellfirepvp.modularmachinery.common.util.ResultChance;
import net.edwin.mmcecomplement.compat.jei.season.JEIComponentSeason;
import net.edwin.mmcecomplement.compat.jei.season.SeasonIngredient;

import javax.annotation.Nonnull;
import java.util.List;

/** Non-consuming recipe input that matches the detector's current season. */
public final class RequirementSeason
    extends ComponentRequirement<SeasonIngredient, RequirementTypeSeason> {

    private static final String FAILURE_WRONG_SEASON =
        "craftcheck.failure.mmce_complement.season.mismatch";
    private final SeasonName season;

    public RequirementSeason(String season) {
        this(SeasonName.parse(season));
    }

    public RequirementSeason(SeasonName season) {
        super(ModSeasonTypes.REQUIREMENT, IOType.INPUT);
        this.season = season;
    }

    public SeasonName getSeason() {
        return season;
    }

    @Override
    public boolean isValidComponent(ProcessingComponent<?> component,
                                    RecipeCraftingContext context) {
        MachineComponent<?> machineComponent = component.getComponent();
        return machineComponent.getIOType() == IOType.INPUT
            && ModSeasonTypes.COMPONENT.equals(machineComponent.getComponentType())
            && provider(component) != null;
    }

    @Override
    public boolean startCrafting(ProcessingComponent<?> component,
                                 RecipeCraftingContext context,
                                 ResultChance chance) {
        return true;
    }

    @Nonnull
    @Override
    public CraftCheck finishCrafting(ProcessingComponent<?> component,
                                     RecipeCraftingContext context,
                                     ResultChance chance) {
        return check(component);
    }

    @Nonnull
    @Override
    public CraftCheck canStartCrafting(ProcessingComponent<?> component,
        RecipeCraftingContext context,
        List<ComponentOutputRestrictor> restrictions) {
        return check(component);
    }

    @Override
    public RequirementSeason deepCopy() {
        return (RequirementSeason) new RequirementSeason(season)
            .postDeepCopy(this);
    }

    @Override
    public RequirementSeason deepCopyModified(List<RecipeModifier> modifiers) {
        return deepCopy();
    }

    @Override public void startRequirementCheck(ResultChance chance,
                                                 RecipeCraftingContext context) { }
    @Override public void endRequirementCheck() { }

    @Nonnull
    @Override
    public String getMissingComponentErrorMessage(IOType ioType) {
        return "component.missing.mmce_complement.season.input";
    }

    @Override
    public JEIComponent<SeasonIngredient> provideJEIComponent() {
        return new JEIComponentSeason(season);
    }

    private CraftCheck check(ProcessingComponent<?> component) {
        SeasonProvider provider = provider(component);
        return provider != null && season == provider.getCurrentSeason()
            ? CraftCheck.success() : CraftCheck.failure(FAILURE_WRONG_SEASON);
    }

    private static SeasonProvider provider(ProcessingComponent<?> component) {
        Object provided = component.getProvidedComponent();
        if (provided instanceof SeasonProvider) {
            return (SeasonProvider) provided;
        }
        Object container = component.getComponent().getContainerProvider();
        return container instanceof SeasonProvider ? (SeasonProvider) container : null;
    }
}
