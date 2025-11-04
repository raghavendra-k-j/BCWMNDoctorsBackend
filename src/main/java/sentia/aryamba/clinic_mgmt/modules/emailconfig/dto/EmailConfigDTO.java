package sentia.aryamba.clinic_mgmt.modules.emailconfig.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class EmailConfigDTO {

    @Schema(description = "id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)

    private Integer id;
    private Integer facility_id;
    private String host;
    private Integer port;
    private String username;
    private String password;
    private String from_email;
    private String display_name;
    private String encryption_type;
    private Integer created_by;
    private LocalDateTime created_date;
    private Integer updated_by;
    private LocalDateTime updated_date;

}
