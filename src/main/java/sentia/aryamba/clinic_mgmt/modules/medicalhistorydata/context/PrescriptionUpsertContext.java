package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.util.Map;

@NoArgsConstructor
@Getter
@Setter
public class PrescriptionUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private PrescriptionDetailsEntity existingPrescription;
    private Map<Integer, PrescriptionDetailsEntity> existingPrescriptionList;
}
