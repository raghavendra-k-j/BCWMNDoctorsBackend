package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;

@Service
@RequiredArgsConstructor
public class FacilityBranchDetailHelper {

    public FacilityBranchDetails buildPatientDetailsFromEntity(FacilityBranch entity) {
        if (entity == null) {
            return null;
        }
        FacilityBranchDetails details = new FacilityBranchDetails();

        // IDs
        details.setBranchId(entity.getBranchId());
       details.setFacilityId(entity.getFacilityId());
        details.setBranchName(entity.getBranchName());
        details.setBranchType(entity.getBranchType());
        details.setBranchAddressLine1(entity.getBranchAddressLine1());
        details.setBranchAddressLandmark(entity.getBranchAddressLandmark());
        details.setBranchCity(entity.getBranchCity());

        details.setBranchState(entity.getBranchState());
        details.setBranchPincode(entity.getBranchPincode());
        details.setBranchCountry(entity.getBranchCountry());
        details.setBranchContactNumber(entity.getBranchContactNumber());
        details.setBranchWebsite(entity.getBranchWebsite());
        details.setBranchEmail(entity.getBranchEmail());

        return details;
    }
}
