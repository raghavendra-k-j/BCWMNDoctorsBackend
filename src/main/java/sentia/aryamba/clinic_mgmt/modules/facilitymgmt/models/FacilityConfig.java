package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FacilityConfig {

    private String dateFormat;
    private String dateTimeFormat;
    private String timeFormat;
    private DateRangeFormat dateRangeFormat;
    private String brandLogoName;
    private String brandName;
    private String developerBrandingName;
    private String developerBrandingURL;
    private String defaultContactEmail;
    private Map<String, String> address;
    private Map<String, String> legalLinks;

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

}
