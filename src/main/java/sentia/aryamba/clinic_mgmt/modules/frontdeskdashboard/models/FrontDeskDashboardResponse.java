package sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FrontDeskDashboardResponse {

    private long todaysAppointments;
    private long confirmationPending;
    private long checkedInPatients;
    private double todaysRevenue;
}
