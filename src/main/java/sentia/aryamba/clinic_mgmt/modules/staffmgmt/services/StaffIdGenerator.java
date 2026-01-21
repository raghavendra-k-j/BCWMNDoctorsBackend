package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppIdGenerator;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Service to generate custom 12-digit IDs for Staff and Roles.
 * Delegates to the common AppIdGenerator for the core logic.
 * <p>
 * NOTE: This service is prepared for future use when we migrate Staff/Role 
 * tables from AUTO_INCREMENT to custom IDs. Currently not in active use.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
public class StaffIdGenerator {

    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;
    private final AppIdGenerator appIdGenerator;

    /**
     * Generates a unique 12-digit ID for a new staff member.
     * <p>
     * Code Review: COMPLETED
     */
    public Long generateUniqueStaffId() {
        return appIdGenerator.generateUniqueId(staffRepo::findExistingIdsByIdIn, "Staff");
    }

    /**
     * Generates a unique 12-digit ID for a new role.
     * <p>
     * Code Review: COMPLETED
     */
    public Long generateUniqueRoleId() {
        return appIdGenerator.generateUniqueId(roleRepo::findExistingIdsByIdIn, "Role");
    }
}
