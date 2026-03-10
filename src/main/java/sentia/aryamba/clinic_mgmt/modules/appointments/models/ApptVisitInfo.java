package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptVisitInfo {
    private Long apptVisitId;
    private Long apptId;
    private VisitInternalCategory visitInternalCategory;
    private Long visitId;
    private String complaints;
    private LocalDateTime createdAt;
}
