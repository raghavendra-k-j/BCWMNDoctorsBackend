package sentia.aryamba.clinic_mgmt.modules.patient.dto;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

import java.time.LocalDateTime;


@Getter
@Setter
public class PatientResponseDto {


    private PatientResponseDto() {}

    // Entity → DTO
    public static PatientDTO toDTO(Patient userRole) {
        if (userRole == null) return null;

        PatientDTO dto = new PatientDTO();
        dto.setWoman_id(userRole.getWomanId());
        dto.setFacility_id(userRole.getBranchId());
        dto.setBranch_id(userRole.getBranchId());
        dto.setUser_id(userRole.getUserId());
        dto.setWoman_name(userRole.getWomanName());
        dto.setPhoto_url(userRole.getPhotoUrl());
        dto.setHospital_no(userRole.getHospitalNo());

        dto.setDob(userRole.getDob());
        dto.setAge(userRole.getAge());
        dto.setOccupation(userRole.getOccupation());
        dto.setAddress_line1(userRole.getAddressLine1());
        dto.setAddress_line2(userRole.getAddressLine2());
        dto.setPincode(userRole.getPincode());
        dto.setCity(userRole.getCity());

        dto.setState(userRole.getState());
        dto.setCountry(userRole.getCountry());
        dto.setPhone_primary(userRole.getPhonePrimary());
        dto.setPhone_secondary(userRole.getPhoneSecondary());
        dto.setWhatsapp_no(userRole.getWhatsappNo());
        dto.setEmail(userRole.getEmail());
        dto.setBlood_group(userRole.getBloodGroup());


        dto.setBlood_rh_factor(userRole.getBloodRhFactor());
        dto.setHusband_name(userRole.getHusbandName());
        dto.setHusband_occupation(userRole.getHusbandOccupation());
        dto.setHusband_blood_group(userRole.getHusbandBloodGroup());
        dto.setEmergency_contact_no(userRole.getEmergencyContactNo());
        dto.setEmergency_contact_name(userRole.getEmergencyContactName());
        dto.setEmergency_relationship(userRole.getEmergencyRelationship());

        dto.setAllergies(userRole.getAllergies());
        dto.setReg_risk_factors(userRole.getRegRiskFactors());
        dto.setWoman_allrisks(userRole.getWomanAllrisks());
        dto.setPlan_of_management(userRole.getPlanOfManagement());
        dto.setPregnancy_status(userRole.getPregnancyStatus());
        dto.setBasic_comments(userRole.getBasicComments());
        dto.setConsultant_incharge(userRole.getConsultantIncharge());

        dto.setWoman_TAC_accept(userRole.getWomanTACAccept());
        dto.setTAC_acceptedat(userRole.getTACAcceptedat());
        dto.setWoman_isactive(userRole.getWomanIsactive());
        dto.setInactivated_at(userRole.getInactivatedAt());
        dto.setInactivated_reason(userRole.getInactivatedReason());


        dto.setCreated_by(userRole.getCreatedBy());
        dto.setCreated_at(userRole.getCreatedAt());
        dto.setUpdated_by(userRole.getUpdatedBy());
        dto.setUpdated_at(userRole.getUpdatedAt());



        return dto;
    }

    // DTO → Entity
    public static Patient toEntity(PatientDTO dto, boolean isCreate) {
        if (dto == null) return null;

        Patient patient = new Patient();

       // Only set ID if it's NOT a create operation

        if (!isCreate) {
            patient.setAutoId(dto.getAuto_id());
        }else
            patient.setAutoId(0);

        patient.setWomanId(dto.getWoman_id());
        patient.setFacilityId(dto.getFacility_id());
        patient.setBranchId(dto.getBranch_id());
        patient.setUserId(dto.getUser_id());
        patient.setWomanName(dto.getWoman_name());
        patient.setPhotoUrl(dto.getPhoto_url());
        patient.setHospitalNo(dto.getHospital_no());

        patient.setDob(dto.getDob());
        patient.setAge(dto.getAge());
        patient.setOccupation(dto.getOccupation());
        patient.setAddressLine1(dto.getAddress_line1());
        patient.setAddressLine2(dto.getAddress_line2());
        patient.setPincode(dto.getPincode());
        patient.setCity(dto.getCity());

        patient.setState(dto.getState());
        patient.setCountry(dto.getCountry());
        patient.setPhonePrimary(dto.getPhone_primary());
        patient.setPhoneSecondary(dto.getPhone_secondary());
        patient.setWhatsappNo(dto.getWhatsapp_no());
        patient.setEmail(dto.getEmail());
        patient.setBloodGroup(dto.getBlood_group());


        patient.setBloodRhFactor(dto.getBlood_rh_factor());
        patient.setHusbandName(dto.getHusband_name());
        patient.setHusbandOccupation(dto.getHusband_occupation());
        patient.setHusbandBloodGroup(dto.getHusband_blood_group());
        patient.setEmergencyContactNo(dto.getEmergency_contact_no());
        patient.setEmergencyContactName(dto.getEmergency_contact_name());
        patient.setEmergencyRelationship(dto.getEmergency_relationship());

        patient.setAllergies(dto.getAllergies());
        patient.setRegRiskFactors(dto.getReg_risk_factors());
        patient.setWomanAllrisks(dto.getWoman_allrisks());
        patient.setPlanOfManagement(dto.getPlan_of_management());
        patient.setPregnancyStatus(dto.getPregnancy_status());
        patient.setBasicComments(dto.getBasic_comments());
        patient.setConsultantIncharge(dto.getConsultant_incharge());

        patient.setWomanTACAccept(dto.getWoman_TAC_accept());
        patient.setTACAcceptedat(dto.getTAC_acceptedat());
        patient.setWomanIsactive(dto.getWoman_isactive());
        patient.setInactivatedAt(dto.getInactivated_at());
        patient.setInactivatedReason(dto.getInactivated_reason());


        patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());

        return patient;
    }
}
