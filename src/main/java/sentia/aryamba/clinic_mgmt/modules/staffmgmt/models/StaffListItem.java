package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
public class StaffListItem {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long staffId;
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
    private Integer yearsOfExperience;
    private LocalDateTime createdAt;
}