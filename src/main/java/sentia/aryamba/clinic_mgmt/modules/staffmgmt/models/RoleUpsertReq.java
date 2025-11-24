package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RoleConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Request model for creating or updating roles")
public class RoleUpsertReq {

    @Schema(description = "Role ID for update operations, null for create")
    private Long roleId;

    @NotNull
    @Schema(description = "Type of role, cannot be changed after creation")
    private RoleType type;

    @NotBlank
    @TrimmedSize(max = RoleConst.NAME_MAX_LEN)
    @Schema(description = "Display name of the role", example = "Administrator")
    private String name;

    @NotBlank
    @TrimmedSize(max = RoleConst.DESCRIPTION_MAX_LEN)
    @Schema(description = "Brief description of role purpose", example = "Full system access")
    private String description;

    @NotEmpty
    @Schema(description = "Set of permission identifiers assigned to this role")
    private Set<String> permissionIds;
}
