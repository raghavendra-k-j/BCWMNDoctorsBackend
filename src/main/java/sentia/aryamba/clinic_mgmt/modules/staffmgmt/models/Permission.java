package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Permission {
    private String permissionId;
    private String name;
    private String description;
    private LinkedHashSet<String> implicitIds;
}
