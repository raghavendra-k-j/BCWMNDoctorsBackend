package sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class EmailTemplateDTO {

    @Schema(description = "email_temp_id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer email_temp_id;
    private Integer facility_id;
    private Integer notification_id;
    private String email_temp_subject;
    private String email_temp_body_html;
    private String email_temp_placeholders;
    private Integer created_by;
    private LocalDateTime created_date;
    private Integer updated_by;
    private LocalDateTime updated_date;

}
