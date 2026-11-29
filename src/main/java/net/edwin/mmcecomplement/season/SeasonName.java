package net.edwin.mmcecomplement.season;

import java.util.Locale;

/** Script-facing names of Serene Seasons' four main seasons. */
public enum SeasonName {
    SPRING,
    SUMMER,
    AUTUMN,
    WINTER;

    public static SeasonName parse(String value) {
        if (value == null) {
            throw invalid(value);
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            throw invalid(value);
        }
    }

    private static IllegalArgumentException invalid(String value) {
        return new IllegalArgumentException("Unknown season '" + value
            + "'. Expected spring, summer, autumn, or winter.");
    }
}
