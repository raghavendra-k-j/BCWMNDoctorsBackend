package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;

import java.util.List;

@Setter
@Getter
public class CompleteMedicalHistoryDataDetails {


    List<MedicalHistoryDataDetails> medicalHistoryDataDetailsList;
    List<PrescriptionDetailsDTO> prescriptionDetailsDTOList;

}
