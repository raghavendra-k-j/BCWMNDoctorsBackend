package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class FacilityBranchService {

    private final FacilityRepo facilityRepo;
    private final BranchRepo branchRepo;
    private final FacilityDetailHelper facilityDetailHelper;

    public FacilityBranch getFacilityBranch(Long facilityId, Long branchId) {

        // Get the facility details
        var facilityEntityOpt = facilityRepo.findById(facilityId);
        if (facilityEntityOpt.isEmpty()) {
            throw HttpException.notFound("Facility not found with id: " + facilityId);
        }
        var facilityEntity = facilityEntityOpt.get();


        // Get the branch details
        var branchEntityOpt = branchRepo.findByFacilityIdAndBranchId(facilityId, branchId);
        if (branchEntityOpt.isEmpty()) {
            throw HttpException.notFound("Branch not found with id: " + branchId + " for facility id: " + facilityId);
        }
        var branchEntity = branchEntityOpt.get();

        // Map to FacilityBranch model
        return facilityDetailHelper.buildFacilityBranch(facilityEntity, branchEntity);
    }

    public FacilityConfig getFacilityEnv(Long facilityId) {
        // Get the facility details
        var facilityEntityOpt = facilityRepo.findById(facilityId);
        if (facilityEntityOpt.isEmpty()) {
            throw HttpException.notFound("Facility not found with id: " + facilityId);
        }
        var facilityEntity = facilityEntityOpt.get();

        // Build the date range format
        FacilityConfig.DateRangeFormat dateRangeFormat = new FacilityConfig.DateRangeFormat();
        dateRangeFormat.setSingleDay("DD MMM, YYYY");
        dateRangeFormat.setSameYearStart("DD MMM");
        dateRangeFormat.setSameYearEnd("DD MMM, YYYY");
        dateRangeFormat.setDifferentYearStart("DD MMM, YYYY");
        dateRangeFormat.setDifferentYearEnd("DD MMM, YYYY");

        // Build the address map
        Map<String, String> address = new HashMap<>();
        address.put("line1", facilityEntity.getAddressLine1() != null ? facilityEntity.getAddressLine1() : "");
        address.put("line2", facilityEntity.getAddressLandmark() != null ? facilityEntity.getAddressLandmark() : "");
        address.put("city", facilityEntity.getCity() != null ? facilityEntity.getCity() : "");
        address.put("state", facilityEntity.getState() != null ? facilityEntity.getState() : "");
        address.put("pincode", facilityEntity.getPincode() != null ? facilityEntity.getPincode() : "");

        // Build the legal links map
        Map<String, String> legalLinks = new HashMap<>();
        legalLinks.put("privacyPolicy", "/pages/privacy-policy");
        legalLinks.put("termsOfService", "/pages/terms-of-service");
        legalLinks.put("refundPolicy", "/pages/refund-policy");
        legalLinks.put("aboutUs", "/pages/about-us");
        legalLinks.put("contactUs", "/pages/contact-us");

        // Build the FacilityEnv object
        FacilityConfig facilityEnv = new FacilityConfig();
        facilityEnv.setDateFormat("DD-MM-YYYY");
        facilityEnv.setDateTimeFormat("DD-MM-YYYY hh:mm A");
        facilityEnv.setTimeFormat("hh:mm A");
        facilityEnv.setDateRangeFormat(dateRangeFormat);
        facilityEnv.setBrandLogoName(facilityEntity.getName());
        facilityEnv.setBrandName(facilityEntity.getName());
        facilityEnv.setDeveloperBrandingName("SentiaCare");
        facilityEnv.setDeveloperBrandingURL("https://sentiacare.com/");
        facilityEnv.setDefaultContactEmail(facilityEntity.getEmail() != null ? facilityEntity.getEmail() : "info@aryamba.com");
        facilityEnv.setAddress(address);
        facilityEnv.setLegalLinks(legalLinks);

        return facilityEnv;
    }


}
