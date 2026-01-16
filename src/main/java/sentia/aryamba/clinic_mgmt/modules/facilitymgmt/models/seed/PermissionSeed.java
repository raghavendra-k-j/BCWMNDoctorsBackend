package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.seed;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for permission seed data.
 */
@Data
public class PermissionSeed {
    private String id;
    private String name;
    private String description;
    private String groupId;
    private Integer displayOrder;
    private List<String> requires = new ArrayList<>();
}
