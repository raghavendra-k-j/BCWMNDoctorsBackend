package sentia.aryamba.clinic_mgmt.modules.patient.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UpsertPatientRegReq {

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
    private LocalDateTime TAC_acceptedat;
    private Integer  woman_isactive;
    private LocalDateTime  inactivated_at;
    private String  inactivated_reason;
}
