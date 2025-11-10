package sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.mapper;

import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.DoctorDetailsRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.responses.DoctorDetailsResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.DoctorDetails;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.FacilityStaff;

import java.time.LocalDate;

@Service
public class DoctorMapper {
    public DoctorDetails toEntity(DoctorDetailsRequestDTO dto, FacilityStaff staff) {
        DoctorDetails entity = new DoctorDetails();
        entity.setDoctorSpeciality(dto.getSpeciality());
        entity.setDoctorQualification(dto.getQualification());
        entity.setDoctorRegistrationNo(dto.getRegistrationNo());
        entity.setDoctorMedicalCertificate(dto.getMedicalCertificate());
        entity.setYearOfExp(dto.getYearsOfExp());
        entity.setCreatedBy(staff.getCreatedBy());
        entity.setUpdatedBy(staff.getUpdatedBy());
        entity.setFacilityId(staff.getFacilityId());
        entity.setBranchId(staff.getBranchId());
        if (dto.getDoctorCareerStartDate()!=null && !dto.getDoctorCareerStartDate().isEmpty()) {
            entity.setCareerStartedDate(LocalDate.parse(dto.getDoctorCareerStartDate()));
        }
        if (dto.getFacilityJoinedDate()!=null && !dto.getFacilityJoinedDate().isEmpty()) {
            entity.setFacilityJoinedDate(LocalDate.parse(dto.getFacilityJoinedDate()));
        }
        return entity;
    }

    public DoctorDetailsResponseDTO toDTO(DoctorDetails entity) {
        DoctorDetailsResponseDTO dto = new DoctorDetailsResponseDTO();
        dto.setDoctorId(entity.getDoctorId());
        dto.setSpeciality(entity.getDoctorSpeciality());
        dto.setQualification(entity.getDoctorQualification());
        dto.setRegistrationNo(entity.getDoctorRegistrationNo());
        dto.setMedicalCertificate(entity.getDoctorMedicalCertificate());
        dto.setYearsOfExp(entity.getYearOfExp());
        if (entity.getCareerStartedDate()!=null) {
            dto.setDoctorCareerStartDate(entity.getCareerStartedDate().toString());
        }
        if (entity.getFacilityJoinedDate()!=null) {
            dto.setFacilityJoinedDate(entity.getFacilityJoinedDate().toString());
        }
        return dto;
    }
}
