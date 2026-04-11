package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

/**
 * Service for retrieving facility environment configuration.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FacilityEnvService {

    // Date & Time Format Defaults
    private static final String DEFAULT_DATE_FORMAT = "DD-MM-YYYY";
    private static final String DEFAULT_DATE_TIME_FORMAT = "DD-MM-YYYY hh:mm A";
    private static final String DEFAULT_TIME_FORMAT = "hh:mm A";
    private static final String DEFAULT_DATE_RANGE_FULL = "DD MMM, YYYY";
    private static final String DEFAULT_DATE_RANGE_SHORT = "DD MMM";

    // Legal Links URL Defaults
    private static final String PRIVACY_POLICY_URL = "/pages/privacy-policy";
    private static final String TERMS_OF_SERVICE_URL = "/pages/terms-of-service";
    private static final String REFUND_POLICY_URL = "/pages/refund-policy";
    private static final String ABOUT_US_URL = "/pages/about-us";
    private static final String CONTACT_US_URL = "/pages/contact-us";

    // Branding Defaults
    private static final String DEVELOPER_BRANDING_NAME = "SentiaCare";
    private static final String DEVELOPER_BRANDING_URL = "https://sentiacare.com/";
    private static final String DEFAULT_CONTACT_EMAIL = "unconfigured@email.com";

    private final FacilityRepo facilityRepo;
    private final AppMessageSource ms;

    /**
     * Retrieves the facility environment configuration for the given facility ID.
     *
     * @param facilityId the ID of the facility
     * @return the facility configuration
     * @throws HttpException if the facility is not found
     */
    public FacilityConfig getFacilityEnv(Long facilityId) {
        var facility = facilityRepo
                .findById(facilityId)
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MError.resource_not_found_title),
                        ms.get(MError.resource_not_found_details, "Facility", facilityId)
                ));

        return buildConfig(facility);
    }

    private FacilityConfig buildConfig(FacilityEntity facility) {
        var config = new FacilityConfig();
        config.setDateFormat(DEFAULT_DATE_FORMAT);
        config.setDateTimeFormat(DEFAULT_DATE_TIME_FORMAT);
        config.setTimeFormat(DEFAULT_TIME_FORMAT);
        config.setDateRangeFormat(buildDateRangeFormat());
        config.setFacilityName(facility.getName());
        config.setLogo(facility.getLogo());
        config.setPrintableName(facility.getPrintableName());
        config.setBrandName(facility.getBrandName());
        config.setDeveloperBrandingName(DEVELOPER_BRANDING_NAME);
        config.setDeveloperBrandingURL(DEVELOPER_BRANDING_URL);
        config.setDefaultContactEmail(StringUtils.defaultIfBlank(facility.getEmail(), DEFAULT_CONTACT_EMAIL));
        config.setAddress(buildAddress(facility));
        config.setLegalLinks(buildLegalLinks());
        return config;
    }

    private FacilityConfig.DateRangeFormat buildDateRangeFormat() {
        return new FacilityConfig.DateRangeFormat(
                DEFAULT_DATE_RANGE_FULL,
                DEFAULT_DATE_RANGE_SHORT,
                DEFAULT_DATE_RANGE_FULL,
                DEFAULT_DATE_RANGE_FULL,
                DEFAULT_DATE_RANGE_FULL
        );
    }

    private FacilityConfig.Address buildAddress(FacilityEntity facility) {
        return new FacilityConfig.Address(
                StringUtils.defaultIfBlank(facility.getAddressLine1(), ""),
                StringUtils.defaultIfBlank(facility.getAddressLandmark(), ""),
                StringUtils.defaultIfBlank(facility.getCity(), ""),
                StringUtils.defaultIfBlank(facility.getState(), ""),
                StringUtils.defaultIfBlank(facility.getPincode(), "")
        );
    }

    private FacilityConfig.LegalLinks buildLegalLinks() {
        return new FacilityConfig.LegalLinks(
                PRIVACY_POLICY_URL,
                TERMS_OF_SERVICE_URL,
                REFUND_POLICY_URL,
                ABOUT_US_URL,
                CONTACT_US_URL
        );
    }
}
