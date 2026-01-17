package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.TemplateParamsData;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

// A Common Util class for the Messenger Module
@Slf4j
@Component
public class MessengerUtils {

    /// Method to Read the template/*.json file and convert To TemplateParamsData
    public TemplateParamsData loadTemplateParams(String path) throws IOException {
        try {
            Resource resource = new ClassPathResource(path);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(resource.getInputStream(), TemplateParamsData.class);
        } catch (Exception e) {
            log.error("Error when creating template data from the Json [{}]", path);
            throw e;
        }
    }

    /// Method to fetch the Values based on the ParamsType from DB or Static String or Url
    public List<ParamAndType> resolveParams(List<ParamAndType> templateParams, Object entity) {
        List<ParamAndType> resolvedValues = new ArrayList<>();

        for (ParamAndType param : templateParams) {

            if (param.getType()==ParamType.ENTITY_COLUMN_NAME || param.getType()==ParamType.ENTITY_COLUMN_URL) {
                String fieldName = param.getValue();
                Object value = getFieldValue(entity, fieldName);
                ParamAndType updatedParamAndType;
                if (param.getType()==ParamType.ENTITY_COLUMN_URL) {
                    updatedParamAndType = param.toBuilder().value(value!=null ? value.toString():"").type(ParamType.STATIC_URL).build();
                } else {
                    updatedParamAndType = param.toBuilder().value(value!=null ? value.toString():"").build();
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
        try {
            Field field = entity.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(entity);
        } catch (Exception e) {
            throw new RuntimeException("Field '" + fieldName + "' not found in " + entity.getClass().getSimpleName());
        }
    }
}
