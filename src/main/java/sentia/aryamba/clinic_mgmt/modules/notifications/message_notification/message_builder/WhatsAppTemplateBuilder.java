package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WhatsAppTemplateBuilder {

    private final MessengerParams messengerParams;
    private final Map<String, Object> root = new HashMap<>();
    private final Map<String, Object> template = new HashMap<>();
    private final List<Map<String, Object>> components = new ArrayList<>();

    public WhatsAppTemplateBuilder(MessengerParams messengerParams) {
        this.messengerParams = messengerParams;
    }

    public Map<String, Object> build() {

        buildRoot();
        buildTemplate();
        buildComponents();

        template.put("components", components);
        root.put("template", template);

        return root;
    }

    private void buildRoot() {
        root.put("messaging_product", "whatsapp");
        root.put("recipient_type", "individual");
        root.put("to", messengerParams.getReceiverPhoneNumber());
        root.put("type", "template");
    }

    private void buildTemplate() {
        template.put("name", messengerParams.getTemplateName());
        template.put("language", Map.of("code", "en"));
    }

    private void buildComponents() {

        ComponentAssembler assembler = new ComponentAssembler(messengerParams);

        components.addAll(assembler.assemble());
    }
}

class ComponentAssembler {

    private final MessengerParams messengerParams;
    private final List<Map<String, Object>> bodyParams = new ArrayList<>();
    private final List<Map<String, Object>> buttonComponents = new ArrayList<>();
    private Map<String, Object> headerComponent;
    private int buttonIndex = 0;

    public ComponentAssembler(MessengerParams messengerParams) {
        this.messengerParams = messengerParams;
    }

    public List<Map<String, Object>> assemble() {

        for (ParamAndType param : messengerParams.getBodyParams()) {

            switch (param.getVarType()) {

                case TEXT:
                    bodyParams.add(Map.of("type", "text", "text", resolveValue(param)));
                    break;

                case MEDIA_DOCUMENT:
                    headerComponent = buildDocumentHeader(resolveValue(param),"document.pdf");
                    break;

                case BUTTON:
                    buttonComponents.add(buildUrlButton(resolveValue(param)));
                    break;
            }
        }

        List<Map<String, Object>> finalComponents = new ArrayList<>();

        if (headerComponent!=null) {
            finalComponents.add(headerComponent);
        }

        if (!bodyParams.isEmpty()) {
            finalComponents.add(Map.of("type", "body", "parameters", bodyParams));
        }

        finalComponents.addAll(buttonComponents);

        return finalComponents;
    }

    private Map<String, Object> buildDocumentHeader(String link,String documentName) {

        Map<String, Object> document = new HashMap<>();
        document.put("link", link);
        document.put("filename", documentName); //Todo documentName to be added

        Map<String, Object> parameter = new HashMap<>();
        parameter.put("type", "document");
        parameter.put("document", document);

        return Map.of("type", "header", "parameters", List.of(parameter));
    }

    private Map<String, Object> buildUrlButton(String value) {

        Map<String, Object> parameter = Map.of("type", "text", "text", value);

        Map<String, Object> button = new HashMap<>();
        button.put("type", "button");
        button.put("sub_type", "url");
        button.put("index", String.valueOf(buttonIndex++));
        button.put("parameters", List.of(parameter));

        return button;
    }

    private String resolveValue(ParamAndType param) {

        if (ParamType.ENTITY_COLUMN_NAME==param.getVarRef()) {
            return fetchFromEntity(param.getVarValue());
        }

        return param.getVarValue();
    }

    private String fetchFromEntity(String fieldName) {
        return fieldName;
    }
}

