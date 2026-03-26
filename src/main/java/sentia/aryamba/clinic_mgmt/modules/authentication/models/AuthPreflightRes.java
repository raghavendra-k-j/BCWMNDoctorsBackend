package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for auth preflight check.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthPreflightRes {
    private Boolean accountSetupCompleted;
    private Boolean isActive;
}