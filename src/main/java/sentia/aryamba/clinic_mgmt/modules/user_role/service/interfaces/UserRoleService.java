package sentia.aryamba.clinic_mgmt.modules.user_role.service.interfaces;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

public interface UserRoleService {
    Page<Facility> searchFacilities(FacilitySearchRequest request);

}
