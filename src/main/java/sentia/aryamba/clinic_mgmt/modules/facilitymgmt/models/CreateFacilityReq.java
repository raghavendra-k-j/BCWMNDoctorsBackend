package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Data;

@Data
public class CreateFacilityReq {
    private String name;
    private String adminEmail;
    private String adminPassword;
}
