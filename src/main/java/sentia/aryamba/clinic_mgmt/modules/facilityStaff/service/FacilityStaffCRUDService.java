package sentia.aryamba.clinic_mgmt.modules.facilityStaff.service;


import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.FacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.GetFacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.PutFacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.responses.FacilityStaffResponseDTO;

import java.util.List;

public interface FacilityStaffCRUDService {

    @Transactional
    FacilityStaffResponseDTO create(@NotNull FacilityStaffRequestDTO requestDTO);

    List<FacilityStaffResponseDTO> getFacilityStaffs(@Nullable GetFacilityStaffRequestDTO request);

    @Transactional
    FacilityStaffResponseDTO updateFacilityStaff(@NotNull PutFacilityStaffRequestDTO request);
}
