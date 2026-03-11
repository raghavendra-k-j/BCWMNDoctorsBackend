package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.SmsParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.WhatsappParam;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


/**
 * Service for building notification contexts for different channels
 * Email: Object -> Thymeleaf Context (key-value pairs)
 * SMS: Object -> Map<String, String> (var1, var2, var3... based on position)
 * Whatsapp: Object -> List<Map<String, String>> (each map has "type" and "text" based on position)
 * Code Review: COMPLETED
 */
@Service
@Validated
@Slf4j
public class NotificationContextBuilder {

    // Cache for reflection performance
    private final Map<Class<?>, List<Field>> fieldCache = new ConcurrentHashMap<>();


    /**
     * Build Thymeleaf Context for email templates by scanning the object graph for fields annotated with @EmailParam.
     * Code Review: COMPLETED
     */
    public Context buildEmailContext(@NotNull Object rootObject) {
        Context context = new Context();
        traverseObject(rootObject, (field, value) -> {
            if (field.isAnnotationPresent(EmailParam.class)) {
                EmailParam annotation = field.getAnnotation(EmailParam.class);
                // Use annotation name if provided, otherwise use field name
                String variableName = annotation.name().isEmpty() ? field.getName() : annotation.name();
                context.setVariable(variableName, value);
                return true;
            }
            return false;
        });
        return context;
    }

    public Map<String, String> buildSmsContext(@NotNull Object rootObject) {
        Map<String, String> smsContext = new LinkedHashMap<>();
        Map<Integer, String> positionMap = new TreeMap<>();

        traverseObject(rootObject, (field, value) -> {
            if (field.isAnnotationPresent(SmsParam.class)) {
                SmsParam annotation = field.getAnnotation(SmsParam.class);
                int position = annotation.position();
                String stringValue = value != null ? value.toString() : "";
                positionMap.put(position, stringValue);
                return true;
            }
            return false;
        });

        // Convert position map to var1, var2, var3... format
        int varIndex = 1;
        for (String value : positionMap.values()) {
            smsContext.put("var" + varIndex++, value);
        }

        return smsContext;
    }

    public List<Map<String, String>> buildWhatsappContext(@NotNull Object rootObject) {
        Map<Integer, Map<String, String>> positionMap = new TreeMap<>();

        traverseObject(rootObject, (field, value) -> {
            if (field.isAnnotationPresent(WhatsappParam.class)) {
                WhatsappParam annotation = field.getAnnotation(WhatsappParam.class);
                int position = annotation.position();
                String type = annotation.type();
                String stringValue = value != null ? value.toString() : "";

                Map<String, String> param = new HashMap<>();
                param.put("type", type);
                param.put("text", stringValue);
                positionMap.put(position, param);
                return true;
            }
            return false;
        });

        return new ArrayList<>(positionMap.values());
    }

    // Unified traversal logic with custom field processing
    private void traverseObject(Object rootObject, FieldProcessor processor) {
        Deque<Object> objectsToScan = new ArrayDeque<>();
        objectsToScan.push(rootObject);

        // IdentityHashMap tracks object instances, not equality
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());

        while (!objectsToScan.isEmpty()) {
            Object currentObject = objectsToScan.pop();

            if (visited.contains(currentObject)) {
                continue;
            }

            visited.add(currentObject);

            for (Field field : getFields(currentObject.getClass())) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(currentObject);

                    // Let processor handle field-specific logic
                    if (processor.processField(field, value)) {
                        continue;
                    }

                    // Handle nested objects (including collections and arrays)
                    if (field.isAnnotationPresent(NestedNotificationObject.class) && value != null) {
                        addToScanQueue(value, objectsToScan);
                    }

                } catch (IllegalAccessException e) {
                    log.error("Failed to access field: {} on class: {}", field.getName(), currentObject.getClass().getName(), e);
                }
            }
        }
    }

    // Handle collections, arrays, and single objects
    private void addToScanQueue(Object value, Deque<Object> queue) {
        if (value instanceof Collection) {
            ((Collection<?>) value).forEach(queue::push);
        } else if (value.getClass().isArray()) {
            Arrays.stream((Object[]) value).forEach(queue::push);
        } else {
            queue.push(value);
        }
    }

    // Cache fields to avoid repeated reflection calls
    private List<Field> getFields(Class<?> clazz) {
        return fieldCache.computeIfAbsent(clazz, c -> {
            List<Field> fields = new ArrayList<>();
            Class<?> current = c;
            // Traverse inheritance hierarchy
            while (current != null && current != Object.class) {
                fields.addAll(Arrays.asList(current.getDeclaredFields()));
                current = current.getSuperclass();
            }
            return fields;
        });
    }

    // Functional interface for field processing strategy
    @FunctionalInterface
    private interface FieldProcessor {
        // Returns true if field was processed, false to continue checking
        boolean processField(Field field, Object value);
    }
}