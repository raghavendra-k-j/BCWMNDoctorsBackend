package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

@Service
@Slf4j
@RequiredArgsConstructor
public class FacilityBranchService {

    private final FacilityRepo facilityRepo;
    private final AppMessageSource ms;

    public FacilityConfig getFacilityEnv(Long facilityId) {
        // Find facility entity or throw not found exception
        var facilityEntity = facilityRepo
                .findById(facilityId)
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MError.resource_not_found_title),
                        ms.get(MError.resource_not_found_details, "Facility", facilityId)
                ));

        // Static format strings, placed inline for clarity
        var dateRangeFormat = new FacilityConfig.DateRangeFormat(
                "DD MMM, YYYY",
                "DD MMM",
                "DD MMM, YYYY",
                "DD MMM, YYYY",
                "DD MMM, YYYY"
        );

        var address = new FacilityConfig.Address(
                StringUtils.defaultIfBlank(facilityEntity.getAddressLine1(), ""),
                StringUtils.defaultIfBlank(facilityEntity.getAddressLandmark(), ""),
                StringUtils.defaultIfBlank(facilityEntity.getCity(), ""),
                StringUtils.defaultIfBlank(facilityEntity.getState(), ""),
                StringUtils.defaultIfBlank(facilityEntity.getPincode(), "")
        );

        var legalLinks = new FacilityConfig.LegalLinks(
                "/pages/privacy-policy",
                "/pages/terms-of-service",
                "/pages/refund-policy",
                "/pages/about-us",
                "/pages/contact-us"
        );

        var facilityEnv = new FacilityConfig();
        facilityEnv.setDateFormat("DD-MM-YYYY");
        facilityEnv.setDateTimeFormat("DD-MM-YYYY hh:mm A");
        facilityEnv.setTimeFormat("hh:mm A");
        facilityEnv.setDateRangeFormat(dateRangeFormat);
        facilityEnv.setBrandLogoName(facilityEntity.getName());
        facilityEnv.setBrandName(facilityEntity.getName());
        facilityEnv.setDeveloperBrandingName("SentiaCare");
        facilityEnv.setDeveloperBrandingURL("https://sentiacare.com/");
        facilityEnv.setDefaultContactEmail(StringUtils.defaultIfBlank(facilityEntity.getEmail(), "unconfigured@email.com"));
        facilityEnv.setAddress(address);
        facilityEnv.setLegalLinks(legalLinks);
        return facilityEnv;
    }
}
