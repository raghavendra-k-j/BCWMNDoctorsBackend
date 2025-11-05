package sentia.aryamba.clinic_mgmt.modules.usermgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleType;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleListItem {
    private Long id;
    private RoleType type;
    private Boolean isDefault;
    private String name;
    private String description;
    private Boolean isActive;
    private Long totalUsers;
    private LocalDateTime createdAt;
}
