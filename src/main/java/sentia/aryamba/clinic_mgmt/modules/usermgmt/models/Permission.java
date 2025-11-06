package sentia.aryamba.clinic_mgmt.modules.usermgmt.models;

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
    private String id;
    private String name;
    private String description;
    private LinkedHashSet<String> implicitIds;
}
