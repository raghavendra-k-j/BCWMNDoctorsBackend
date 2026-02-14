package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonIgnoreProperties(ignoreUnknown = true)
// DO NOT MODIFY
// A Pojo Class, to convert a Parameter/Variable from templates/*.json file to Java Object.
public class ParamAndType {
    private Integer varId;
    private String varDesc;
    private ParamContentType varType;
    private ParamType varRef;
    private String varValue;
}
