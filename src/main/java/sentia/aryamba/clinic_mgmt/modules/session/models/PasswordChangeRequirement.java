package sentia.aryamba.clinic_mgmt.modules.session.models;

public enum PasswordChangeRequirement {

    /**
     * No password change required
     */
    NONE,
    /**
     * First-time login - must set new password
     */
    FIRST_LOGIN,
    /**
     * Suspected security breach or compromise
     */
    SECURITY_CONCERN,
}