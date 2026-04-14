package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Defines how block duration escalates after repeated rate-limit violations.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupBackoffPolicy {

    private int fixedAttempts;
    private long fixedIntervalSeconds;
    private long exponentialBaseSeconds;
    private long exponentialMaxSeconds;
}
