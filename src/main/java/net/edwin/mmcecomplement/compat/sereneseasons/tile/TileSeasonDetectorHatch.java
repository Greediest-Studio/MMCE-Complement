package net.edwin.mmcecomplement.compat.sereneseasons.tile;

import hellfirepvp.modularmachinery.common.crafting.ComponentType;
import hellfirepvp.modularmachinery.common.machine.IOType;
import hellfirepvp.modularmachinery.common.machine.MachineComponent;
import hellfirepvp.modularmachinery.common.tiles.base.MachineComponentTile;
import hellfirepvp.modularmachinery.common.tiles.base.TileColorableMachineComponent;
import net.edwin.mmcecomplement.season.ModSeasonTypes;
import net.edwin.mmcecomplement.season.SeasonName;
import net.edwin.mmcecomplement.season.SeasonProvider;
import net.minecraft.util.ITickable;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;

/** Server-thread snapshot boundary for the optional Serene Seasons API. */
public final class TileSeasonDetectorHatch extends TileColorableMachineComponent
    implements MachineComponentTile, SeasonProvider, ITickable {

    private volatile SeasonName currentSeason;
    private final MachineComponent<SeasonProvider> component =
        new MachineComponent<SeasonProvider>(IOType.INPUT) {
            @Override
            public ComponentType getComponentType() {
                return ModSeasonTypes.COMPONENT;
            }

            @Override
            public SeasonProvider getContainerProvider() {
                return TileSeasonDetectorHatch.this;
            }
        };

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        long time = world.getTotalWorldTime();
        if (currentSeason != null && time % 20L != 0L) {
            return;
        }
        ISeasonState state = SeasonHelper.getSeasonState(world);
        currentSeason = state == null || state.getSeason() == null
            ? null : SeasonName.parse(state.getSeason().name());
    }

    @Override
    public MachineComponent<SeasonProvider> provideComponent() {
        return component;
    }

    @Override
    public SeasonName getCurrentSeason() {
        return currentSeason;
    }
}
