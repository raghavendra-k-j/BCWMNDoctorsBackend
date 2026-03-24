package sentia.aryamba.clinic_mgmt.modules.session.models;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Interface for session user details.
 * Implemented by StaffSessionUser and PatientSessionUser to enable polymorphic handling.
 * Code Review: COMPLETED
 */
public interface SessionUser {
    /**
     * Returns the user type.
     */
    UserType getUserType();
}