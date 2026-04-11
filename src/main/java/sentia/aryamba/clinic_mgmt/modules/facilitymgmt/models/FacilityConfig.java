package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Configuration details required to load the initial details of the facility.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FacilityConfig {

    // Date and Time Formats
    private String dateFormat;
    private String dateTimeFormat;
    private String timeFormat;
    private DateRangeFormat dateRangeFormat;

    // Branding and Contact Information
    private String facilityName;
    private String logo;
    private String printableName;
    private String brandName;

    // Developer Information
    private String developerBrandingName;
    private String developerBrandingURL;

    // Default Contact Email
    private String defaultContactEmail;

    // Facility Address and Legal Links
    private Address address;
    private LegalLinks legalLinks;

    @AllArgsConstructor
    @Setter
    @Getter
    @NoArgsConstructor
    public static class DateRangeFormat {
        private String singleDay;
        private String sameYearStart;
        private String sameYearEnd;
        private String differentYearStart;
        private String differentYearEnd;
    }

    @AllArgsConstructor
    @Setter
    @Getter
    @NoArgsConstructor
    public static class Address {
        private String line1;
        private String line2;
        private String city;
        private String state;
        private String pincode;
    }

    @AllArgsConstructor
    @Setter
    @Getter
    @NoArgsConstructor
    public static class LegalLinks {
        private String privacyPolicy;
        private String termsOfService;
        private String refundPolicy;
        private String aboutUs;
        private String contactUs;
    }
}
