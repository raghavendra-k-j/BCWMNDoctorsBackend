package sentia.aryamba.clinic_mgmt.modules.appointments.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class QueryApptsSpecs {
    private List<SortCriteria> sort;
    private Integer pageNumber;
    private Integer pageSize;
    private String searchQuery;

    private Long facilityId;
    private Long branchId;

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