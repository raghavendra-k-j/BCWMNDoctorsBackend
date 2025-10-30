package sentia.aryamba.clinic_mgmt.modules.user_role.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Setter
@Getter
public class UserRoleDTO {

    @Schema(description = "role_id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)

    private Integer role_id;
    private Integer facility_id;
    private Integer branch_id;
    private String role_name;
    private String role_description;
    private Integer is_active;
    private LocalDateTime inactivated_at;
    private Integer created_by;
    private LocalDateTime created_at;
    private Integer updated_by;
    private LocalDateTime updated_at;
}
