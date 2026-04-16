package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.BloodGroup;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.MenstrualCycle;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientUpsertReq {

    private String patientId;

    private Integer visitId;

    private Long facilityId;

    private Long branchId;

    private String regMode;

    @Size(max = PatientConst.HOSPITAL_NO_MAX_LEN)
    private String hospitalNo;

    @NotBlank
    @Size(max = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String name;

    @NotNull
    private Integer ageInYears;
    private Integer ageInMonths;

//    @NotNull
    private LocalDate dob;

    @NotBlank
    @Size(min = EntityConst.PHONE_MIN_LEN, max = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Size(min = EntityConst.PHONE_MIN_LEN, max = EntityConst.PHONE_MAX_LEN)
    private String whatsappNo;

    @Size(min = EntityConst.PHONE_MIN_LEN, max = EntityConst.PHONE_MAX_LEN)
    private String phoneSecondary;

    @Size(min = EntityConst.EMAIL_MIN_LEN, max = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Size(max = EntityConst.OCCUPATION_MAX_LEN)
    private String occupation;

    @NotBlank
    @Size(min = EntityConst.ADDRESS_LINE_MIN_LEN, max = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;

    @Size(min = EntityConst.ADDRESS_LINE_MIN_LEN, max = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine2;

    @NotBlank
    @Size(min = EntityConst.CITY_NAME_MIN_LEN, max = EntityConst.CITY_NAME_MAX_LEN)
    private String city;

   // @NotBlank
    @Size(min = EntityConst.STATE_NAME_MIN_LEN, max = EntityConst.STATE_NAME_MAX_LEN)
    private String state;

   // @NotBlank
    @Size(min = EntityConst.COUNTRY_NAME_MIN_LEN, max = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

   // @NotBlank
    @Size(min = EntityConst.PINCODE_LEN, max = EntityConst.PINCODE_LEN)
    private String pincode;

    @Size(max = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String husbandName;

    @Size(max = EntityConst.OCCUPATION_MAX_LEN)
    private String husbandOccupation;

    private BloodGroup husbandBloodGroup;

    private RhFactor husbandBloodRhFactor;

    private BloodGroup bloodGroup;

    private RhFactor bloodRhFactor;

    private MenstrualCycle menstrualCycle;

    private String riskFactors;

    private String planOfManagement;

    private String basicComments;

    @Size(max = PatientConst.CONSULTANT_INCHARGE_MAX_LEN)
    private String consultantIncharge;

    @Size(max = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String emergencyContactName;

    @Size(max = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String emergencyContactRelationship;

    @Size(min = EntityConst.PHONE_MIN_LEN, max = EntityConst.PHONE_MAX_LEN)
    private String emergencyContactPhone;

    private String maritalStatus;
    private String salutation;
    private String accountCreatedBy;
    private Boolean agree;
    private Boolean authorize;
    private LocalDate regDate;
    private LocalTime regTime;
    private Boolean opPlusPlus;

}
