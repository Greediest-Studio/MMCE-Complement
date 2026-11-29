package net.edwin.mmcecomplement.season;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SeasonNameTest {
    @Test
    void acceptsScriptNamesWithoutCaseSensitivity() {
        assertEquals(SeasonName.SPRING, SeasonName.parse("spring"));
        assertEquals(SeasonName.SUMMER, SeasonName.parse(" SUMMER "));
        assertEquals(SeasonName.AUTUMN, SeasonName.parse("Autumn"));
        assertEquals(SeasonName.WINTER, SeasonName.parse("winter"));
    }

    @Test
    void rejectsSubSeasonsAndUnknownNames() {
        assertThrows(IllegalArgumentException.class,
            () -> SeasonName.parse("early_spring"));
        assertThrows(IllegalArgumentException.class,
            () -> SeasonName.parse("rainy"));
        assertThrows(IllegalArgumentException.class,
            () -> SeasonName.parse(null));
    }
}
