package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class VisitHistoryUpsertReq {

    private Integer visitHistoryId;
    private Integer visitId;
    private Integer parentVisitId;
    private String consultationMode;
    private Long branchId;




    @NotNull
    private String patientId;

    @NotNull
    private Integer doctorId;

    private Long apptId;
    private Boolean completeAppt;

    private LocalDate visitDate;
    private LocalTime visitTime;
    private String visitType;
    private String visitCategory;
    private String patientStatus;

    private String symptoms;
    private String diagnosis;
    private String complaints;
    private String risks;
    private String planOfManagement;
    private String doctorPrivateNotes;
    private LocalDate followUpDate;
    private String followUpInstructions;
    private String followUpMode;
    private String followUpUnit;
    private Integer followUpValue;
    private String paymentStatus;
    private Double paymentAmount;

    private List<PrescriptionReq> prescriptions;
    private List<InvestigationReq> investigations;
}

