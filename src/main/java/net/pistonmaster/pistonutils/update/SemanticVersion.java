package net.pistonmaster.pistonutils.update;

import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;

public class SemanticVersion {
    private static final Pattern VERSION = Pattern.compile(
            "(?:v|release-)?([0-9]+(?:\\.[0-9]+)*+)(?:-snapshot)?(?:\\+[a-z0-9-]+(?:\\.[a-z0-9-]+)*+)?",
            Pattern.CASE_INSENSITIVE);

    private final int[] version;

    public SemanticVersion(int[] version) {
        this.version = Arrays.copyOf(version, Math.max(3, version.length));
    }

    public int[] getVersion() {
        return version.clone();
    }

    public SemanticVersion(int major, int minor, int patch) {
        this(new int[]{major, minor, patch});
    }

    /** Parse a numeric release or a local snapshot without guessing which digits form the version. */
    public static Optional<SemanticVersion> tryParse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        var matcher = VERSION.matcher(value);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        try {
            var parts = Arrays.stream(matcher.group(1).split("\\.")).mapToInt(Integer::parseInt).toArray();
            return Optional.of(new SemanticVersion(parts));
        } catch (NumberFormatException ignored) {
            // A component exceeds the range supported by the public int[] representation.
            return Optional.empty();
        }
    }

    public static SemanticVersion fromString(String version) {
        return tryParse(version).orElseThrow(() -> new IllegalArgumentException("Unsupported version"));
    }

    public boolean isNewerThan(SemanticVersion otherVersion) {
        return Arrays.compare(version, otherVersion.version) > 0;
    }

    public boolean isOlderThan(SemanticVersion otherVersion) {
        return Arrays.compare(version, otherVersion.version) < 0;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SemanticVersion that && Arrays.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(version);
    }

    @Override
    public String toString() {
        return String.join(".", Arrays.stream(version)
                .mapToObj(String::valueOf)
                .toArray(String[]::new));
    }
}
