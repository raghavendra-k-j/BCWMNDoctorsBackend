package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientListItem {

    private Long patientId;
    private Long facilityId;
    private Long branchId;

    private String hospitalNo;
    private String name;
    private String profilePictureUrl;

    private LocalDate dob;
    private Integer age;

    private String phone;
    private String email;

    private Boolean isActive;
    private LocalDateTime createdAt;
}
