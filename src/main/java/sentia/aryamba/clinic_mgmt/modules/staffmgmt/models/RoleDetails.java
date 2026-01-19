package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Detailed model representing a role with comprehensive attributes and allowed permissions.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleDetails {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    private RoleType type;
    private Boolean isDefault;
    private String name;
    private String description;
    private Boolean isActive;
    private Set<String> permissions;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
