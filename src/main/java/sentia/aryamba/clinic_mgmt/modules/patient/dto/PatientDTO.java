package sentia.aryamba.clinic_mgmt.modules.patient.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
public class PatientDTO {

    @Schema(description = "auto_id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer  auto_id;
    private String  woman_id;
    private Integer  facility_id;
    private Integer  branch_id;
    private String  user_id;
    private String  woman_name;
    private String  photo_url;
    private String  hospital_no;
    private LocalDate dob;
    private Integer  age;
    private String  occupation;
    private String  address_line1;
    private String  address_line2;
    private Integer  pincode;
    private String  city;
    private String  state;
    private String  country;
    private String  phone_primary;
    private String  phone_secondary;
    private String  whatsapp_no;
    private String  email;
    private Integer  blood_group;
    private Integer  blood_rh_factor;
    private String  husband_name;
    private String  husband_occupation;
    private Integer  husband_blood_group;
    private String  emergency_contact_name;
    private String  emergency_contact_no;
    private String  emergency_relationship;
    private String  allergies;
    private String  reg_risk_factors;
    private String  woman_allrisks;
    private String  plan_of_management;
    private Integer  pregnancy_status;
    private String  menstural_cycle;
    private String  height;
    private String  weight;
    private String  basic_comments;
    private String  consultant_incharge;
    private Integer  woman_TAC_accept;
    private LocalDateTime  TAC_acceptedat;
    private Integer  woman_isactive;
    private LocalDateTime  inactivated_at;
    private String  inactivated_reason;
    private String  created_by;
    private LocalDateTime created_at;
    private String  updated_by;
    private LocalDateTime  updated_at;

}
