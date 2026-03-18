package sentia.aryamba.clinic_mgmt.modules.patientoverview.models;

import lombok.Builder;
import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryDto;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class PatientOverViewDTO {


    String patientId;
    Integer ageAnc;
    Integer ageGynae;
    RhFactor rhFactor;
//    private List<PatientMedHistoryDto> medicalHistory;
    private Map<String, List<PatientMedHistoryRiskDTO>> medHisMap;

    private List<ObstetricHistoryDTO> obstetricHistory;

    private List<VisitListItemDTO> visitHistory;
}
