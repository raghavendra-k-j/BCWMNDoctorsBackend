package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.TemplateParamsData;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

// A Common Util class for the Messenger Module
@Slf4j
@Component
public class MessengerUtils {
    private static final String TEMPLATE_BASE_PATH = "templates/";

    /// Method to Read the template/*.json file and convert To TemplateParamsData
    public TemplateParamsData loadTemplateParams(String templateKey) throws IOException {
        String templateClasspathPath = TEMPLATE_BASE_PATH + templateKey + ".json";
        Resource resource = new ClassPathResource(templateClasspathPath);
        if (!resource.exists()) {
            throw new FileNotFoundException("Template not found in classpath: " + templateClasspathPath);
        }
        try {
            InputStream is = resource.getInputStream();
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(is, TemplateParamsData.class);
        } catch (Exception e) {
            log.error("Failed to load template JSON from classpath [{}]", templateClasspathPath,e);
            throw e;
        }
    }

    /// Method to fetch the Values based on the ParamsType from DB or Static String or Url
    public List<ParamAndType> resolveParams(List<ParamAndType> templateParams, Object entity) {
        List<ParamAndType> resolvedValues = new ArrayList<>();

        for (ParamAndType param : templateParams) {

            if (param.getVarRef()==ParamType.ENTITY_COLUMN_NAME || param.getVarRef()==ParamType.ENTITY_COLUMN_URL) {
                String fieldName = param.getVarValue();
                Object value = getFieldValue(entity, fieldName);
                ParamAndType updatedParamAndType;
                if (param.getVarRef()==ParamType.ENTITY_COLUMN_URL) {
                    updatedParamAndType = param.toBuilder().varValue(value!=null ? value.toString():"").varRef(ParamType.STATIC_URL).build();
                } else {
                    updatedParamAndType = param.toBuilder().varValue(value!=null ? value.toString():"").build();
                }
                resolvedValues.add(updatedParamAndType);
            } else {
                resolvedValues.add(param); // static
            }
        }
        return resolvedValues;
    }

    // Method to fetch Value from the Entity based on the FieldName
    private Object getFieldValue(Object entity, String fieldName) {
        Class<?> clazz = entity.getClass();

        while (clazz!=null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(entity);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Cannot access field '" + fieldName + "'", e);
            }
        }

        throw new RuntimeException("Field '" + fieldName + "' not found in class hierarchy of " + entity.getClass()
                                                                                                        .getSimpleName());
    }

}
