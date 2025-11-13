package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class CreateFacilityReq {
    private String name;
    private String adminEmail;
    private String adminPassword;

    public void normalize() {
        StringUtils.trimToNull(name);
        StringUtils.trimToNull(adminEmail);
        StringUtils.trimToNull(adminPassword);
    }

}
