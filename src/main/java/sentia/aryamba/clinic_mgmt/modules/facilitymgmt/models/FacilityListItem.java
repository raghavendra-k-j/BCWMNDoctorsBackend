package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.*;

/*
 * Code Review: COMPLETED
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FacilityListItem {
    private Long facilityId;
    private String name;
    private String type;
    private String phone;
    private String city;
    private Boolean isActive;
}
