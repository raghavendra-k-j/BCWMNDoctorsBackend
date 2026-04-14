package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryItem;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompleteGynaecologyVisitDetails {

    VisitHeaderDetails visitHeaderEntity;
    List<DiagnosisEntity> diagnosisEntityList;
    List<DiagnosisFollowupEntity> diagnosisFollowupEntityList;
    ExaminationDetails examinationDetails;
    GynaecologyDetails gynaecologyDetails;
    Map<MedHistoryCategory, List<PatientMedHistoryItem>> medicalHistoryByCategory;
    List<PrescriptionDetailsEntity> prescriptionDetailsEntities;
    List<InvestigationHistoryEntity> investigationHistoryEntity;

   /* private String patientId;
    private String name;
    private Integer age;
    private String  phoneNumber;
    private LocalDate dob;
//    private String gender;

    private String doctorQualification;
    private String doctorRegistrationNo;*/

}
