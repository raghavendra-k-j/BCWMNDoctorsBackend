package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for querying appointment list
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryApptListReq extends PagedReq {

    private List<ApptDerivedStatus> derivedStatuses;
    private List<ApptDerivedPaymentStatus> derivedPaymentStatuses;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;

    private String patientId;
    private Long doctorId;

    private Long createdById;
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
    private String query;
}