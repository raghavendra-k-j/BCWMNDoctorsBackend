package sentia.aryamba.clinic_mgmt.modules.appointments.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptFilterStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPaymentFilterStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryApptListReq extends PagedReq {
    private List<ApptFilterStatus> statusFilters;
    private List<ApptPaymentFilterStatus> paymentStatusFilters;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private String patientId;
    private Long doctorId;
    private Long createdById;
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
}
