package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import lombok.*;

/**
 * Response DTO for auth preflight check.
 * Returns account setup status and active status if account exists.
 * Null response indicates account does not exist.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthPreflightRes {

    /**
     * Whether the account setup is completed.
     */
    private Boolean accountSetupCompleted;

    /**
     * Whether the account is active.
     */
    private Boolean isActive;
}