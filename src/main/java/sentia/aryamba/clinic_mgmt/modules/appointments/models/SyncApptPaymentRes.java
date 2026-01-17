package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for manual payment synchronization endpoint.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncApptPaymentRes {
    private boolean success;
}
