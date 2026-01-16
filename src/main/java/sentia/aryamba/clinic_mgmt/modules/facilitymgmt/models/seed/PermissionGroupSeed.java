package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.seed;

import lombok.Data;

/**
 * DTO for permission group seed data.
 */
@Data
public class PermissionGroupSeed {
    private String id;
    private String name;
    private Integer displayOrder;
}
