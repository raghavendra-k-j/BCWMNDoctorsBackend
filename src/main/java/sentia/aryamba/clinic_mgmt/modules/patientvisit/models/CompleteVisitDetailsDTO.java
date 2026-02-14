package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompleteVisitDetailsDTO {

   /* // Visit History
    private Integer visitId;
    private LocalDate visitDate;
    private Long branchId;
//    private Integer visitHistoryId;
    private Integer appointmentId;

    private String patientId;
    private Long doctorId;
    private String visitCategory;
    private String consultationMode;

    private String complaints;
    private String symptoms;
    private String diagnosis;
    private String risks;
    private String planOfManagement;
    private String doctorPrivateNotes;

    private Double paymentAmount;
    private String paymentStatus;

    private LocalDate followUpDate;
    private String patientStatus;
    private Long pregnancyId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;*/

    /*private StaffActor creator;
    private StaffActor updater;*/




    private VisitHistoryDTO visitHistoryEntity;
    // Prescription summary
    private List<PrescriptionDetailsDTO> prescriptions;

    // Investigation summary
    private List<InvestigationHistoryDTO> investigations;

    private String patientId;
    private String name;
    private Integer age;
    private String phone;

    private String docName;
    private String docSignature;
    private String docQualification;
    private String docRegistrationNo;

    private LocalDate lmp;
    private LocalDate scanEdd;



}
