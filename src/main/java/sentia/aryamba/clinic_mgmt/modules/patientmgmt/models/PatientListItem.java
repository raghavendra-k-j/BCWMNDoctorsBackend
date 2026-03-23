package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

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
public class PatientListItem {

    @JsonSerialize(using = ToStringSerializer.class)
    private String patientId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;

    private String hospitalNo;

    private String name;

    private String salutation;

    private String profilePictureUrl;

    private LocalDate dob;

    private Integer ageInYears;

    private Integer ageInMonths;

    private String phone;

    private String email;

    private Boolean hasRisks;

    private Boolean isActive;

    private LocalDateTime createdAt;
}
