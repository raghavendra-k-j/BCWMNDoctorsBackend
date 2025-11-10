package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.FacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.repository.ObstetricHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service.interfaces.ObstetricHistoryCURDService;

import java.util.List;

@Service
public class ObstetricHistoryServiceImpl  implements ObstetricHistoryCURDService {

    @Autowired
    ObstetricHistoryRepository obstetricHistoryRepository;
    @Override
    public ObstetricHistory createObstetricHistory(ObstetricHistory obstetricHistory) {
        return obstetricHistoryRepository.save(obstetricHistory);
    }

    @Override
    public List<ObstetricHistory> findObstetricHistoryByWomanId(String obsWomanid) {
        return obstetricHistoryRepository.findByObsWomanid(obsWomanid);
    }


}
