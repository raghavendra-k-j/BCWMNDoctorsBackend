package sentia.aryamba.clinic_mgmt.core.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileSizeUtils {

    private static final Pattern SIZE_PATTERN = Pattern.compile("^(\\d+(?:\\.\\d+)?)\\s*(KB|MB)$", Pattern.CASE_INSENSITIVE);
    private static final String[] UNITS = {"KB", "MB"};
    private static final float KB_TO_MB = 1 / 1024f;
    private static final float MB_TO_MB = 1;

    /**
     * Converts a byte count into a human-readable string with KB or MB units.
     * Example: 1536 -> "1.5 KB", 3145728 -> "3 MB"
     *
     * @param bytes the size in bytes (non-negative)
     * @return formatted size string with units KB or MB
     * @throws IllegalArgumentException if bytes is negative
     */
    public static String bytesToHumanReadable(long bytes) {
        if (bytes < 0) {
            throw new IllegalArgumentException("Byte value must be non-negative");
        }

        if (bytes == 0) {
            return "0 KB";
        }

        double value = bytes / 1024.0;
        int unitIndex = 0;

        if (value >= 1024) {
            value /= 1024;
            unitIndex = 1;
        }

        if (value % 1 == 0) {
            return String.format("%d %s", (int) value, UNITS[unitIndex]);
        }

        return String.format("%.2f %s", value, UNITS[unitIndex]);
    }

    /**
     * Converts bytes into megabytes.
     * Example: 1048576 -> 1.0
     *
     * @param bytes the size in bytes (non-negative)
     * @return size converted to megabytes
     * @throws IllegalArgumentException if bytes is negative
     */
    public static float bytesToMb(long bytes) {
        if (bytes < 0) {
            throw new IllegalArgumentException("Byte value must be non-negative");
        }
        return bytes / (1024f * 1024f);
    }

    /**
     * Parses a human-readable size string with KB or MB units and converts to megabytes.
     * Example: "1536 KB" -> 1.5, "3 MB" -> 3.0
     *
     * @param str human-readable size string (e.g., "1.5 KB", "3 MB")
     * @return size in megabytes
     * @throws IllegalArgumentException if input is null, empty, or invalid format
     */
    public static float humanReadableToMbFloat(String str) {
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException("Input string cannot be null or empty");
        }

        Matcher matcher = SIZE_PATTERN.matcher(str.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid input format: " + str);
        }

        float value = Float.parseFloat(matcher.group(1));
        String unit = matcher.group(2).toUpperCase();

        return switch (unit) {
            case "KB" -> value * KB_TO_MB;
            case "MB" -> value * MB_TO_MB;
            default -> throw new IllegalArgumentException("Unsupported unit: " + unit);
        };
    }

    /**
     * Parses a human-readable size string with KB or MB units and converts to bytes.
     * Example: "1.5 KB" -> 1536, "3 MB" -> 3145728
     *
     * @param str human-readable size string (e.g., "1.5 KB", "3 MB")
     * @return size in bytes
     * @throws IllegalArgumentException if input is null, empty, or invalid format
     */
    public static long humanReadableToBytes(String str) {
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException("Input string cannot be null or empty");
        }

        Matcher matcher = SIZE_PATTERN.matcher(str.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid input format: " + str);
        }

        float value = Float.parseFloat(matcher.group(1));
        String unit = matcher.group(2).toUpperCase();

        return switch (unit) {
            case "KB" -> (long) (value * 1024);
            case "MB" -> (long) (value * 1024 * 1024);
            default -> throw new IllegalArgumentException("Unsupported unit: " + unit);
        };
    }

    /**
     * Converts a Float megabyte value to bytes.
     * Example: 1.5f -> 1572864 bytes
     *
     * @param mb size in megabytes (not null)
     * @return size in bytes
     * @throws IllegalArgumentException if mb is null
     */
    public static long mbToBytes(Float mb) {
        if (mb == null) {
            throw new IllegalArgumentException("Input value cannot be null");
        }
        return (long) (mb * 1024 * 1024);
    }
}
