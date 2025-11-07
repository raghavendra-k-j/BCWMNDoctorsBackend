package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffListItem {
    private Long id;
    private String code;
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private String phone;
    private String profilePictureUrl;
    private String roleName;
    private Boolean isActive;
    private String speciality;
    private String qualification;
    private String registrationNo;
    private LocalDate careerStartDate;
    private LocalDate joinDate;
    private Integer yearsOfExperience;
    private LocalDateTime createdAt;
}