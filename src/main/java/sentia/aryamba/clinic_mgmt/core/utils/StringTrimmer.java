package sentia.aryamba.clinic_mgmt.core.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;

public class StringTrimmer {

    /**
     * Trims all String fields in the given object and its nested objects.
     * Supports Collections, Maps, and recursive nested structures.
     *
     * @param obj The object to trim
     * @param <T> Type of the object
     * @return The same object with all strings trimmed
     * @throws StringTrimmerException if reflection operation fails
     */
    public static <T> T trimAllStrings(T obj) {
        if (obj == null) {
            return null;
        }
        try {
            trimAllStringsRecursive(obj);
        } catch (IllegalAccessException e) {
            throw new StringTrimmerException("Failed to trim strings in object: " + obj.getClass().getName(), e);
        }
        return obj;
    }

    private static void trimAllStringsRecursive(Object obj) throws IllegalAccessException {
        if (obj == null || isPrimitiveOrWrapper(obj.getClass())) {
            return;
        }

        if (obj instanceof Collection) {
            for (Object item : (Collection<?>) obj) {
                trimAllStringsRecursive(item);
            }
            return;
        }

        if (obj instanceof Map) {
            for (Object value : ((Map<?, ?>) obj).values()) {
                trimAllStringsRecursive(value);
            }
            return;
        }

        Class<?> clazz = obj.getClass();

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
                    field.set(obj, ((String) fieldValue).trim());
                } else if (!isPrimitiveOrWrapper(fieldValue.getClass())) {
                    trimAllStringsRecursive(fieldValue);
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
