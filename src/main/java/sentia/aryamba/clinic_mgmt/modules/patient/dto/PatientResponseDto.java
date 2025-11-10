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
    public static PatientDTO toDTO(Patient patient) {
        if (patient == null) return null;

        PatientDTO dto = new PatientDTO();
        dto.setAuto_id(patient.getAutoId());
        dto.setWoman_id(patient.getWomanId());
        dto.setFacility_id(patient.getBranchId());
        dto.setBranch_id(patient.getBranchId());
        dto.setUser_id(patient.getUserId());
        dto.setWoman_name(patient.getWomanName());
        dto.setPhoto_url(patient.getPhotoUrl());
        dto.setHospital_no(patient.getHospitalNo());

        dto.setDob(patient.getDob());
        dto.setAge(patient.getAge());
        dto.setOccupation(patient.getOccupation());
        dto.setAddress_line1(patient.getAddressLine1());
        dto.setAddress_line2(patient.getAddressLine2());
        dto.setPincode(patient.getPincode());
        dto.setCity(patient.getCity());

        dto.setState(patient.getState());
        dto.setCountry(patient.getCountry());
        dto.setPhone_primary(patient.getPhonePrimary());
        dto.setPhone_secondary(patient.getPhoneSecondary());
        dto.setWhatsapp_no(patient.getWhatsappNo());
        dto.setEmail(patient.getEmail());
        dto.setBlood_group(patient.getBloodGroup());


        dto.setBlood_rh_factor(patient.getBloodRhFactor());
        dto.setHusband_name(patient.getHusbandName());
        dto.setHusband_occupation(patient.getHusbandOccupation());
        dto.setHusband_blood_group(patient.getHusbandBloodGroup());
        dto.setEmergency_contact_no(patient.getEmergencyContactNo());
        dto.setEmergency_contact_name(patient.getEmergencyContactName());
        dto.setEmergency_relationship(patient.getEmergencyRelationship());

        dto.setAllergies(patient.getAllergies());
        dto.setReg_risk_factors(patient.getRegRiskFactors());
        dto.setWoman_allrisks(patient.getWomanAllrisks());
        dto.setPlan_of_management(patient.getPlanOfManagement());
        dto.setPregnancy_status(patient.getPregnancyStatus());
        dto.setMenstural_cycle(patient.getMensturalCycle());
        dto.setWeight(patient.getWeight());
        dto.setHeight(patient.getHeight());
        dto.setBasic_comments(patient.getBasicComments());
        dto.setConsultant_incharge(patient.getConsultantIncharge());

        dto.setWoman_TAC_accept(patient.getWomanTACAccept());
        dto.setTAC_acceptedat(patient.getTACAcceptedat());
        dto.setWoman_isactive(patient.getWomanIsactive());
        dto.setInactivated_at(patient.getInactivatedAt());
        dto.setInactivated_reason(patient.getInactivatedReason());


        dto.setCreated_by(patient.getCreatedBy());
        dto.setCreated_at(patient.getCreatedAt());
        dto.setUpdated_by(patient.getUpdatedBy());
        dto.setUpdated_at(patient.getUpdatedAt());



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
        patient.setMensturalCycle(dto.getMenstural_cycle());
        patient.setWeight(dto.getWeight());
        patient.setHeight(dto.getHeight());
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
