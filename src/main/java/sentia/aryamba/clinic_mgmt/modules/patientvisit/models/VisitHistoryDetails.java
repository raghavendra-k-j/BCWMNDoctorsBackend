package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
public class VisitHistoryDetails {

    private Integer visitHistoryId;
    private Integer visitId;


    @NotNull
    private String patientId;
    private Long branchId;


    @NotNull
    private Long doctorId;

    private Integer pregnancyId;
    private Integer appointmentId;
    private String patientStatus;
    private String paymentStatus;
    private Double paymentAmount;

    private LocalDate visitDate;

    private String complaints;

    private String symptoms;
    private String diagnosis;
    private String risks;

    private String planOfManagement;
    private String doctorPrivateNotes;
    private LocalDate followUpDate;

    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;

}
