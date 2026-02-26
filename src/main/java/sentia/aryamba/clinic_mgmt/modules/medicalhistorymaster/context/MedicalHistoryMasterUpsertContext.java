package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class MedicalHistoryMasterUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private MedicalHistoryMaster existingMedicalHistoryMaster;
}
