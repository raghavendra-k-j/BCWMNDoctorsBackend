package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.util.Map;

@NoArgsConstructor
@Getter
@Setter
public class MedicalHistoryDataUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private MedicalHistoryData existingMedicalHistoryData;
    private Map<Integer, MedicalHistoryData> existingMedicalHistoryDataList;

}
