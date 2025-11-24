package sentia.aryamba.clinic_mgmt.core.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class StringTrimmer {

    /**
     * Trims all String fields in the given object and its nested objects.
     * If a string is empty or whitespace only, it remains an empty string "".
     * Collections and Maps are skipped.
     *
     * @param obj The object to trim
     * @param <T> Type of the object
     * @return The same object with strings trimmed
     */
    public static <T> T trimAllStringsToEmpty(T obj) {
        return processTrim(obj, false);
    }

    /**
     * Trims all String fields in the given object and its nested objects.
     * If a string is empty or whitespace only, it is set to NULL.
     * Collections and Maps are skipped.
     *
     * @param obj The object to trim
     * @param <T> Type of the object
     * @return The same object with strings trimmed or nulled
     */
    public static <T> T trimAllStringsToNull(T obj) {
        return processTrim(obj, true);
    }

    private static <T> T processTrim(T obj, boolean toNull) {
        if (obj == null) {
            return null;
        }
        try {
            trimAllStringsRecursive(obj, toNull);
        } catch (IllegalAccessException e) {
            throw new StringTrimmerException("Failed to trim strings in object: " + obj.getClass().getName(), e);
        }
        return obj;
    }

    private static void trimAllStringsRecursive(Object obj, boolean toNull) throws IllegalAccessException {
        if (obj == null || isPrimitiveOrWrapper(obj.getClass())) {
            return;
        }

        Class<?> clazz = obj.getClass();

        // Skip standard Java classes (Lists, Maps, Dates, etc.)
        if (clazz.getName().startsWith("java.") || clazz.getName().startsWith("javax.")) {
            return;
        }

        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }

                field.setAccessible(true);
                Object fieldValue = field.get(obj);

                if (fieldValue == null) {
                    continue;
                }

                if (fieldValue instanceof String) {
                    String trimmed = ((String) fieldValue).trim();

                    if (toNull && trimmed.isEmpty()) {
                        field.set(obj, null);
                    } else {
                        field.set(obj, trimmed);
                    }
                } else if (!isPrimitiveOrWrapper(fieldValue.getClass())) {
                    // Recursive call for nested custom objects
                    trimAllStringsRecursive(fieldValue, toNull);
                }
            }
            clazz = clazz.getSuperclass();
        }
    }

    private static boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() ||
                clazz == Boolean.class ||
                clazz == Character.class ||
                clazz == Byte.class ||
                clazz == Short.class ||
                clazz == Integer.class ||
                clazz == Long.class ||
                clazz == Float.class ||
                clazz == Double.class;
    }

    public static class StringTrimmerException extends RuntimeException {
        public StringTrimmerException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}