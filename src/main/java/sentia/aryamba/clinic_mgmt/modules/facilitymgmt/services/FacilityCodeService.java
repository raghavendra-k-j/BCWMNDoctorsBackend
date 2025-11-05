package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FacilityCodeService {

    public String generateFacilityCode(Long id) {
        return "FAC-" + String.format("%06d", id);
    }

    public String generateBranchCode(Long id) {
        return "BR-" + String.format("%06d", id);
    }

}
