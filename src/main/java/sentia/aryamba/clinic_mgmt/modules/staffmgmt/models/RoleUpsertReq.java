package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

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

/**
 * Dto Model for Creating/Updating Role
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleUpsertReq {

    private Long roleId;

    @NotNull
    private RoleType type;

    @NotBlank
    @TrimmedSize(max = RoleConst.NAME_MAX_LEN)
    private String name;

    @TrimmedSize(max = RoleConst.DESCRIPTION_MAX_LEN)
    private String description;

    @NotEmpty
    private Set<String> permissionIds;
}
