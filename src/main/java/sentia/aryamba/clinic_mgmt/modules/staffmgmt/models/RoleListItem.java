package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleListItem {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    private RoleType type;
    private Boolean isDefault;
    private Boolean isSuperAdmin;
    private String name;
    private String description;
    private Boolean isActive;
    private Long totalStaff;
    private LocalDateTime createdAt;
}
