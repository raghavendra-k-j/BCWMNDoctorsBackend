package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryApptsReq extends PagedReq {
    private String searchQuery;
    private List<SortCriteria> sort;

    private Long doctorId;
    private String patientId;
    private List<ApptStatus> statuses;
    private List<ApptPaymentStatus> paymentStatuses;
    private Boolean isFreeAppointment;

    private LocalDateTime slotStartsAt;
    private LocalDateTime slotEndsAt;

    private LocalDateTime createdAtFrom;
    private LocalDateTime createdAtTo;
}
