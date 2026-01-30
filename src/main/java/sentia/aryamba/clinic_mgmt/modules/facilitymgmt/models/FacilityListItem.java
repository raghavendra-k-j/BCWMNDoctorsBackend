package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityType;
import java.time.LocalDateTime;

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
    private String brandName;
    private FacilityType type;
    private String city;
    private String contactNumber;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
