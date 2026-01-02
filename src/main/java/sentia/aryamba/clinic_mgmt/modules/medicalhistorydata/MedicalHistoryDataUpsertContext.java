package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.util.Map;

@NoArgsConstructor
@Getter
@Setter
public class MedicalHistoryDataUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private MedicalHistoryData existingMedicalHistoryData;
    private Map<Long, MedicalHistoryData> existingMedicalHistoryDataList;

}
