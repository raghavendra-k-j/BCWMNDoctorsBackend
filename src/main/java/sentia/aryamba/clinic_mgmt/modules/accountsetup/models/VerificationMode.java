package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;

/**
 * Verification Mode Enum
 * Determines the verification method during account setup
 */
public enum VerificationMode {
    EMAIL,
    PHONE;

    public static VerificationMode fromIdentifierType(IdentifierType identifierType) {
        return switch (identifierType) {
            case EMAIL -> EMAIL;
            case PHONE -> PHONE;
        };
    }
}