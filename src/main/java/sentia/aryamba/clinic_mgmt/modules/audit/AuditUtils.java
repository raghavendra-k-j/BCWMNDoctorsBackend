package sentia.aryamba.clinic_mgmt.modules.audit;

import jakarta.persistence.Column;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class AuditUtils {

    /**
     * Compares two entities and returns a list of changes between them.
     * Example: compareEntities(oldStaff, newStaff) returns list of changed fields like email, phone, etc.
     */
    public static <T> List<AuditValue> compareEntities(T oldEntity, T newEntity) {
        // Return null if entities are invalid or same instance
        if (oldEntity == null || newEntity == null || oldEntity == newEntity) {
            return null;
        }

        List<AuditValue> auditRequestColumnData = new ArrayList<>();

        // Get all fields including inherited ones from superclasses
        List<Field> fields = getAllFields(oldEntity.getClass());

        for (Field field : fields) {
            try {
                // Make private fields accessible for reflection
                field.setAccessible(true);

                // Skip fields marked with ignore annotation
                AuditUtilParam auditUtilParam = field.getAnnotation(AuditUtilParam.class);
                if (auditUtilParam != null && auditUtilParam.ignore()) {
                    continue;
                }

                // Skip fields without Column annotation
                Column column = field.getAnnotation(Column.class);
                if (column == null) {
                    continue;
                }

                // Get field values from both entities
                Object oldValue = field.get(oldEntity);
                Object newValue = field.get(newEntity);

                // Skip if both values are null
                if (oldValue == null && newValue == null) {
                    continue;
                }

                // Check if values are different
                if (oldValue == null || !oldValue.equals(newValue)) {
                    // Get column name from annotation or field name
                    String columnName = getColumnAnnotationName(field);

                    // Create audit entry for this change
                    AuditValue auditData = new AuditValue();
                    auditData.setColumnName(columnName);
                    auditData.setOldValue(oldValue != null ? oldValue.toString() : null);
                    auditData.setNewValue(newValue != null ? newValue.toString() : null);

                    auditRequestColumnData.add(auditData);
                }
            } catch (IllegalAccessException e) {
                log.error("Error accessing field for update {}: {}", field.getName(), e.getMessage());
            }
        }

        return auditRequestColumnData;
    }

    /**
     * Generates audit data for a deleted entity with all field values as old values and null as new values.
     * Example: getDeleteAuditData(staff) returns list of all staff fields marked as deleted.
     */
    public static List<AuditValue> getDeleteAuditData(Object obj) {
        // Return null if object is null
        if (obj == null) {
            return null;
        }

        List<AuditValue> auditRequestColumnData = new ArrayList<>();

        // Get all fields including inherited ones from superclasses
        List<Field> fields = getAllFields(obj.getClass());

        for (Field field : fields) {
            try {
                // Make private fields accessible for reflection
                field.setAccessible(true);

                // Skip fields marked with ignore annotation
                AuditUtilParam auditUtilParam = field.getAnnotation(AuditUtilParam.class);
                if (auditUtilParam != null && auditUtilParam.ignore()) {
                    continue;
                }

                // Skip fields without Column annotation
                Column column = field.getAnnotation(Column.class);
                if (column == null) {
                    continue;
                }

                // Get column name from annotation or field name
                String columnName = getColumnAnnotationName(field);

                // Get current field value
                Object value = field.get(obj);

                // Create audit entry marking field as deleted
                AuditValue auditData = new AuditValue();
                auditData.setColumnName(columnName);
                auditData.setOldValue(value != null ? value.toString() : null);
                auditData.setNewValue(null);

                auditRequestColumnData.add(auditData);
            } catch (IllegalAccessException e) {
                log.error("Error accessing field for delete {}: {}", field.getName(), e.getMessage());
            }
        }

        return auditRequestColumnData;
    }

    /**
     * Checks if two values are different, handling null cases properly.
     * Example: isChanged("old", "new") returns true, isChanged(null, null) returns false.
     */
    public static boolean isChanged(Object oldValue, Object newValue) {
        // Both null means no change
        if (oldValue == null && newValue == null) {
            return false;
        }
        // One is null or values are different
        return oldValue == null || !oldValue.equals(newValue);
    }

    // Collects all fields from class hierarchy including superclasses
    private static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = clazz;

        // Traverse up the inheritance hierarchy
        while (current != null && current != Object.class) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }

        return fields;
    }

    // Gets column name from Column annotation or defaults to field name
    private static String getColumnAnnotationName(Field field) {
        Column column = field.getAnnotation(Column.class);
        if (column != null && !column.name().isEmpty()) {
            return column.name();
        }
        return field.getName();
    }
}
