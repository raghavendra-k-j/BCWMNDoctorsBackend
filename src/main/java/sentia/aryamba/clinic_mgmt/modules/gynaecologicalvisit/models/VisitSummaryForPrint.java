package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.GynaecologyEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class VisitSummaryForPrint {

//    private VisitHeaderEntity visitHeaderEntity;

//    private List<InvestigationHistoryEntity> investigationHistoryEntities;

    private LocalDate visitDate;
    private LocalTime visitTime;
    private String consultationMode;

    private String presentComplaints;

    private String scans;
    private String labs;
    private String remarks;

    private LocalDate followUpDate;
    private String followUpMode;
    private String followUpInstruction;
    private String followUpUnit;
    private Integer followUpValue;



    private String patientId;
    private String name;
    private Integer age;
    private String phone;

    private String docName;
    private String docSignature;
    private String docQualification;
    private String docRegistrationNo;

    private List<DiagnosisEntity> diagnosisEntityList;
    private List<PrescriptionDetailsEntity> prescriptionDetailsEntityList;

}
