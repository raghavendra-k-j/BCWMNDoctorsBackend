package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Interface for session user details.
 * Code Review: COMPLETED
 */
public interface SessionUser {
    /**
     * Returns the user type.
     */
    UserType getUserType();
}