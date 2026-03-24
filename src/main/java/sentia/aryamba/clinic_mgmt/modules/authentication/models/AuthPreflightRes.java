package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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