package sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces;



import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

import java.util.List;

public interface FacilityService {
    Page<Facility> searchFacilities(FacilitySearchRequest request);
}

