package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service.interfaces;

import jakarta.transaction.Transactional;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;

import java.util.List;

public interface ObstetricHistoryCURDService {
    @Transactional
    ObstetricHistory createObstetricHistory(ObstetricHistory patient);


    List<ObstetricHistory> findObstetricHistoryByWomanId(String obsWomanid);
}
