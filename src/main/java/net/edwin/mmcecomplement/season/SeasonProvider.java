package net.edwin.mmcecomplement.season;

/** Thread-safe season snapshot exposed by a detector hatch. */
public interface SeasonProvider {
    SeasonName getCurrentSeason();
}
