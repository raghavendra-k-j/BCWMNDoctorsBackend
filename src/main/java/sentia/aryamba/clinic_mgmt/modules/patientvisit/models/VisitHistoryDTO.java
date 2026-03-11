package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;

import java.time.LocalDate;
import java.time.LocalTime;

@Setter
@Getter
public class VisitHistoryDTO {

    private Integer visitHistoryId;
    private Long branchId;
    private String consultationMode;
    private String visitType;
    private String visitCategory;
    private Integer visitId;
    private Integer parentVisitId;
    private LocalDate visitDate;
    private LocalTime visitTime;
    private String patientStatus;
    private Integer appointmentId;
    private String patientId;
    private Integer pregnancyId;
    private Long doctorId;
    private String visitPatientStatus;
    private String doctorName;
    private String complaints;
    private String symptoms;
    private String diagnosis;
    private String risks;
    private String planOfManagement;
    private String doctorPrivateNotes;
    private LocalDate followupDate;
    private String followUpInstructions;
    private String followUpMode;
    private String followUpUnit;
    private Integer followUpValue;
    private Double paymentAmount;
    private String paymentStatus;


    public VisitHistoryDTO toDTO(VisitHistoryEntity entity) {
        if (entity == null)
            return null;

        VisitHistoryDTO dto = new VisitHistoryDTO();
        dto.setVisitHistoryId(entity.getVisitHistoryId());
        dto.setDoctorName(entity.getDoctorName());
        dto.setDiagnosis(entity.getDiagnosis());
        dto.setComplaints(entity.getComplaints());
        dto.setBranchId(entity.getBranchId());
        dto.setAppointmentId(entity.getAppointmentId());
        dto.setConsultationMode(entity.getConsultationMode());
        dto.setDoctorPrivateNotes(entity.getDoctorPrivateNotes());
        dto.setFollowupDate(entity.getFollowupDate());
        dto.setFollowUpMode(entity.getFollowupMode());
        dto.setFollowUpInstructions(entity.getFollowupInstruction());
        dto.setFollowUpUnit(entity.getFollowupUnit());
        dto.setFollowUpValue(entity.getFollowupValue());
        dto.setPatientId(entity.getPatientId());
        dto.setPaymentAmount(entity.getPaymentAmount());
        dto.setPaymentStatus(entity.getPaymentStatus());
        dto.setPlanOfManagement(entity.getPlanOfManagement());
        dto.setPregnancyId(entity.getPregnancyId());
        dto.setRisks(entity.getRisks());
        dto.setSymptoms(entity.getSymptoms());
        dto.setVisitCategory(entity.getVisitCategory());
        dto.setVisitType(entity.getVisitType());
        dto.setVisitTime(entity.getVisitTime());
        dto.setVisitDate(entity.getVisitDate());
        dto.setVisitId(entity.getVisitId());
        dto.setPatientStatus(entity.getVisitPatientStatus());
        dto.setParentVisitId(entity.getParentVisitId());

        return  dto;
    }

}
