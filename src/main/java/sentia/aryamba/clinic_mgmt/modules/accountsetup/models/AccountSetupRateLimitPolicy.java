package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Stores the per-action request quotas for both IP and IP-plus-user-agent scopes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupRateLimitPolicy {

    private int hourlyIpMaxRequests;
    private int hourlyFingerprintMaxRequests;
    private int dailyIpMaxRequests;
    private int dailyFingerprintMaxRequests;
}
