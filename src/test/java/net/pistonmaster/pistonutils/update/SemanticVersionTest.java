package net.pistonmaster.pistonutils.update;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SemanticVersionTest {
    @ParameterizedTest
    @CsvSource({
        "1, 1.0.0",
        "v1.2, 1.2.0",
        "V1.2.3, 1.2.3",
        "release-1.2.3, 1.2.3",
        "4.0.1-SNAPSHOT, 4.0.1",
        "v1.2.3+build.176, 1.2.3",
        "1.2.3.4, 1.2.3.4"
    })
    void acceptsSupportedVersions(String tag, String expected) {
        assertEquals(expected, SemanticVersion.fromString(tag).toString());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"latest", "v", "1..2", "1.2.", ".2.3", "-1", "release-2.0-beta",
        "v1.2.3-rc.1", "1.2.3+", "1.2.3+a..b", "1.2.3+two words", "1.2147483648.0"})
    void rejectsUnsupportedVersionsConsistently(String value) {
        assertTrue(SemanticVersion.tryParse(value).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> SemanticVersion.fromString(value));
    }

    @Test
    void doesNotShareWritableVersionComponents() {
        int[] parts = {1, 2, 3};
        var version = new SemanticVersion(parts);
        parts[0] = 100;
        version.getVersion()[0] = 200;
        assertEquals("1.2.3", version.toString());
    }

    @Test
    void comparesNumbersAndTreatsEqualVersionsAsNeitherOlderNorNewer() {
        var current = SemanticVersion.fromString("v1.2");
        var same = new SemanticVersion(1, 2, 0);
        var later = SemanticVersion.fromString("1.10.0");
        assertFalse(current.isOlderThan(same));
        assertFalse(current.isNewerThan(same));
        assertEquals(current, same);
        assertEquals(current.hashCode(), same.hashCode());
        assertTrue(later.isNewerThan(current));
        assertTrue(current.isOlderThan(later));
    }
}
