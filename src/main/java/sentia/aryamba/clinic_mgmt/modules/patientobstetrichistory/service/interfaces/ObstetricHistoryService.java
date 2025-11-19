package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service.interfaces;

import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

public interface ObstetricHistoryService {
    ObstetricHistoryDetails createObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req);
}
