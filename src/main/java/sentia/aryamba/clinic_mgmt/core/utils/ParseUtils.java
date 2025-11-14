package sentia.aryamba.clinic_mgmt.core.utils;

import org.apache.commons.lang3.math.NumberUtils;

import java.util.Optional;

/**
 * Utility class for safe parsing of numeric strings.
 */
public final class ParseUtils {

    private ParseUtils() {
        // Prevent instantiation
    }

    /**
     * Safely parse a string to Long, returning null if invalid.
     *
     * @param str the string to parse
     * @return the parsed Long or null if parsing fails
     */
    public static Long toLongOrNull(String str) {
        if (str == null) {
            return null;
        }
        try {
            return NumberUtils.createLong(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Safely parse a string to Long, returning Optional.
     *
     * @param str the string to parse
     * @return Optional containing the parsed Long, or empty if parsing fails
     */
    public static Optional<Long> toLong(String str) {
        return Optional.ofNullable(toLongOrNull(str));
    }

    /**
     * Safely parse a string to Integer, returning null if invalid.
     */
    public static Integer toIntegerOrNull(String str) {
        if (str == null) {
            return null;
        }
        try {
            return NumberUtils.createInteger(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}