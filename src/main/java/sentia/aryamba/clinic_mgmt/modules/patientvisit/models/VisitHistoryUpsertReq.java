package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class VisitHistoryUpsertReq {

    private Integer visitHistoryId;
    private Integer visitId;
    private Integer appointmentId;
    private String consultationMode;




    @NotNull
    private Long patientId;

    @NotNull
    private Integer doctorId;

    private LocalDateTime visitDate;
    private String visitCategeory;

    private String symptoms;
    private String diagnosis;
    private String complaints;
    private String risks;
    private String planOfManagement;
    private String doctorPrivateNotes;
    private LocalDate followUpDate;
    private String paymentStatus;
    private Double paymentAmount;

    private List<PrescriptionReq> prescriptions;
    private List<InvestigationReq> investigations;
}

