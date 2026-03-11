package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Setter
@Getter
public class VisitHistoryDetails {

    private Integer visitHistoryId;
    private Integer visitId;
    private Integer parentVisitId;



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
    private LocalTime visitTime;
    private String visitCategory;
    private String visitType;

    private String complaints;

    private String symptoms;
    private String diagnosis;
    private String risks;

    private String planOfManagement;
    private String doctorPrivateNotes;
    private LocalDate followUpDate;
    private String followUpInstructions;
    private String followUpMode;
    private String followUpUnit;
    private Integer followUpValue;

    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;

}
